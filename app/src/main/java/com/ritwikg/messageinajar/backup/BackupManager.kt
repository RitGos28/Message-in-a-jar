package com.ritwikg.messageinajar.backup

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ritwikg.messageinajar.data.JarRepository
import com.ritwikg.messageinajar.update.AppUpdate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/** Everything backup does, in one place. All calls are safe to make from the main thread. */
class BackupManager(
    context: Context,
    private val jars: JarRepository,
    private val api: BackupApi = BackupApi(),
) {
    private val app = context.applicationContext
    private val codes = CodeStore(app)
    private val prefs = app.getSharedPreferences("backup_state", Context.MODE_PRIVATE)
    private val lock = Mutex()

    data class Status(val enabled: Boolean, val lastBackup: Long?, val hasPassword: Boolean)

    sealed class Failure(message: String) : Exception(message) {
        class WrongCode : Failure("wrong code")
        class WrongPassword : Failure("wrong password")
        class TooManyTries : Failure("too many tries")
        class NoBackupFound : Failure("no backup")
        class Offline : Failure("offline until updated")
    }

    private val _status = MutableStateFlow(readStatus())
    val status: StateFlow<Status> = _status.asStateFlow()

    /** Turns backup on: new recovery code, new account, first upload. Returns the code to show once. */
    suspend fun enable(): String = lock.withLock {
        requireOnline()
        withContext(Dispatchers.IO) {
            var code: ByteArray
            do {
                code = BackupCrypto.newCode()
            } while (!api.createAccount(BackupCrypto.keys(code)))
            remember(code)
            syncLocked(code)
            BackupCrypto.formatCode(code)
        }
    }

    /** Uploads now (merging in anything another phone added first). */
    suspend fun syncNow() = lock.withLock {
        requireOnline()
        withContext(Dispatchers.IO) { syncLocked(codes.loadLocal() ?: return@withContext) }
    }

    /** One ping with this phone's account ID; false if there is no reply. */
    suspend fun ping(): Boolean = withContext(Dispatchers.IO) {
        codes.loadLocal()?.let { api.ping(BackupCrypto.keys(it)) } ?: false
    }

    /** Restores with a typed or Block Store code; returns how many notes were added. */
    suspend fun restore(code: ByteArray): Int = lock.withLock {
        requireOnline()
        withContext(Dispatchers.IO) {
            val keys = BackupCrypto.keys(code)
            val blob = try {
                api.download(keys)
            } catch (e: BackupApi.HttpException) {
                throw if (e.code == 401) Failure.WrongCode() else e
            } ?: throw Failure.NoBackupFound()
            val added = jars.merge(BackupPayload.fromBytes(BackupCrypto.decryptBackup(keys, blob.data)))
            val hasPassword = try {
                api.passwordParams(keys.accountId) != null
            } catch (e: java.io.IOException) {
                false
            }
            prefs.edit().putLong(KEY_VERSION, blob.version).putBoolean(KEY_HAS_PASSWORD, hasPassword).apply()
            remember(code)
            syncLocked(code) // push this phone's own notes back up too
            added
        }
    }

    /** Restore with account ID + password: fetches the encrypted recovery code, then restores. */
    suspend fun restoreWithPassword(accountIdInput: String, password: CharArray): Int {
        val id = BackupCrypto.parseId(accountIdInput) ?: throw Failure.WrongPassword()
        val code = withContext(Dispatchers.Default) {
            val params = call { api.passwordParams(id) } ?: throw Failure.WrongPassword()
            val salt = java.util.Base64.getUrlDecoder().decode(params.salt)
            val (auth, kek) = BackupCrypto.passwordAuth(password, salt, params.iterations)
            val wrapped = call { api.passwordLogin(id, auth) } ?: throw Failure.WrongPassword()
            BackupCrypto.unwrapCode(kek, id, wrapped)
        }
        return restore(code)
    }

    suspend fun setPassword(password: CharArray) = lock.withLock {
        withContext(Dispatchers.Default) {
            val code = codes.loadLocal() ?: return@withContext
            val setup = BackupCrypto.passwordSetup(code, password)
            api.setPassword(BackupCrypto.keys(code), setup)
            prefs.edit().putBoolean(KEY_HAS_PASSWORD, true).apply()
        }
        refresh()
    }

    suspend fun removePassword() = lock.withLock {
        withContext(Dispatchers.IO) {
            val code = codes.loadLocal() ?: return@withContext
            api.removePassword(BackupCrypto.keys(code))
            prefs.edit().putBoolean(KEY_HAS_PASSWORD, false).apply()
        }
        refresh()
    }

    /** Turns backup off and deletes the account and backup from the server. Notes on the phone stay. */
    suspend fun disableAndDelete() = lock.withLock {
        withContext(Dispatchers.IO) {
            codes.loadLocal()?.let { api.deleteAccount(BackupCrypto.keys(it)) }
            codes.clearLocal()
            codes.clearBlockStore()
            prefs.edit().clear().apply()
            WorkManager.getInstance(app).cancelUniqueWork(WORK)
        }
        refresh()
    }

    fun recoveryCode(): String? = codes.loadLocal()?.let(BackupCrypto::formatCode)

    fun accountId(): String? = codes.loadLocal()?.let { BackupCrypto.formatId(BackupCrypto.keys(it).accountId) }

    /** A code saved by Block Store on a previous phone, if this one has no backup yet. */
    suspend fun codeFromPreviousPhone(): ByteArray? = if (codes.hasLocal()) null else codes.loadFromBlockStore()

    // ---- internals ----

    /** Deleting a backup and password changes still work offline; only notes stop moving. */
    private fun requireOnline() {
        if (AppUpdate.isOffline(app)) throw Failure.Offline()
    }

    private suspend fun remember(code: ByteArray) {
        codes.saveLocal(code)
        codes.saveToBlockStore(code)
        schedule()
        refresh()
    }

    private suspend fun syncLocked(code: ByteArray) {
        val keys = BackupCrypto.keys(code)
        repeat(3) {
            val remote = api.download(keys)
            val remoteNotes = remote?.let {
                BackupPayload.fromBytes(BackupCrypto.decryptBackup(keys, it.data)).also { p -> jars.merge(p) }.notes
            }
            val local = BackupPayload.of(jars.allPersonalNotes())
            if (remote != null && remoteNotes?.map { it.createdAt }?.toSet() == local.notes.map { it.createdAt }.toSet()) {
                markBackedUp(remote.version) // nothing new either way
                return
            }
            val version = api.upload(keys, BackupCrypto.encryptBackup(keys, local.toBytes()), remote?.version ?: 0)
            if (version != null) {
                markBackedUp(version)
                return
            }
            // Another phone wrote in between: download, merge and try again.
        }
        throw BackupApi.HttpException(409)
    }

    private fun markBackedUp(version: Long) {
        prefs.edit().putLong(KEY_LAST, System.currentTimeMillis()).putLong(KEY_VERSION, version).apply()
        refresh()
    }

    private fun schedule() {
        val request = PeriodicWorkRequestBuilder<BackupWorker>(1, TimeUnit.DAYS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.UNMETERED)
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()
        WorkManager.getInstance(app).enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    private fun readStatus() = Status(
        enabled = codes.hasLocal(),
        lastBackup = prefs.getLong(KEY_LAST, 0).takeIf { it > 0 },
        hasPassword = prefs.getBoolean(KEY_HAS_PASSWORD, false),
    )

    private fun refresh() {
        _status.value = readStatus()
    }

    private suspend fun <T> call(block: suspend () -> T): T = try {
        block()
    } catch (e: BackupApi.HttpException) {
        throw if (e.code == 429) Failure.TooManyTries() else e
    }

    companion object {
        const val WORK = "backup"
        private const val KEY_LAST = "last_backup"
        private const val KEY_VERSION = "version"
        private const val KEY_HAS_PASSWORD = "has_password"
    }
}
