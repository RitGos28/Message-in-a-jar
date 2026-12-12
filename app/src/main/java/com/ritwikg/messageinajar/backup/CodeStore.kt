package com.ritwikg.messageinajar.backup

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import com.google.android.gms.auth.blockstore.Blockstore
import com.google.android.gms.auth.blockstore.DeleteBytesRequest
import com.google.android.gms.auth.blockstore.RetrieveBytesRequest
import com.google.android.gms.auth.blockstore.StoreBytesData
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Where the recovery code lives on the phone.
 * - Locally: encrypted with a key in the Android keystore (never leaves this phone).
 * - Block Store: Google's end-to-end encrypted store (needs a screen lock), restored to a
 *   new Android phone set up from a backup of this one. Best effort: may be unavailable.
 */
class CodeStore(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun hasLocal(): Boolean = prefs.contains(KEY_CODE)

    fun loadLocal(): ByteArray? {
        val stored = prefs.getString(KEY_CODE, null) ?: return null
        return try {
            val raw = Base64.decode(stored, Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, keystoreKey(create = false) ?: return null, GCMParameterSpec(128, raw, 0, 12))
            cipher.doFinal(raw, 12, raw.size - 12)
        } catch (e: Exception) {
            Log.w(TAG, "local code unreadable", e)
            null
        }
    }

    fun saveLocal(code: ByteArray) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, keystoreKey(create = true))
        val raw = cipher.iv + cipher.doFinal(code)
        prefs.edit().putString(KEY_CODE, Base64.encodeToString(raw, Base64.NO_WRAP)).apply()
    }

    fun clearLocal() {
        prefs.edit().clear().apply()
    }

    suspend fun saveToBlockStore(code: ByteArray) = bestEffortTask("store") {
        val client = Blockstore.getClient(app)
        val cloud = runCatching { client.isEndToEndEncryptionAvailable.await() }.getOrDefault(false)
        client.storeBytes(
            StoreBytesData.Builder()
                .setKey(BLOCKSTORE_KEY)
                .setBytes(code)
                .setShouldBackupToCloud(cloud)
                .build()
        ).await()
    }

    suspend fun loadFromBlockStore(): ByteArray? = bestEffortTask("retrieve") {
        val result = Blockstore.getClient(app)
            .retrieveBytes(RetrieveBytesRequest.Builder().setKeys(listOf(BLOCKSTORE_KEY)).build())
            .await()
        result.blockstoreDataMap[BLOCKSTORE_KEY]?.bytes
    }

    suspend fun clearBlockStore() = bestEffortTask("delete") {
        Blockstore.getClient(app)
            .deleteBytes(DeleteBytesRequest.Builder().setKeys(listOf(BLOCKSTORE_KEY)).build())
            .await()
    }

    private fun keystoreKey(create: Boolean): SecretKey? {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(KEYSTORE_ALIAS, null) as? SecretKey)?.let { return it }
        if (!create) return null
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(KEYSTORE_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }

    private suspend fun <T> bestEffortTask(what: String, block: suspend () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "block store $what failed", e)
        null
    }

    companion object {
        private const val TAG = "MessageInAJar"
        const val PREFS = "backup_key" // excluded from Android auto-backup in res/xml
        private const val KEY_CODE = "code"
        private const val KEYSTORE_ALIAS = "miaj_backup_code"
        private const val BLOCKSTORE_KEY = "miaj_recovery_code"
    }
}

internal suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        val e = task.exception
        when {
            e != null -> cont.resumeWithException(e)
            task.isCanceled -> cont.cancel()
            else -> @Suppress("UNCHECKED_CAST") cont.resume(task.result as T)
        }
    }
}
