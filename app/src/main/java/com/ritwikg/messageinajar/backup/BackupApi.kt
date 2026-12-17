package com.ritwikg.messageinajar.backup

import com.ritwikg.messageinajar.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Base64

/** Thin client for the backup server (server/ in this repo). Everything sent is already encrypted. */
class BackupApi(private val baseUrl: String = BASE_URL) {

    class HttpException(val code: Int) : IOException("HTTP $code")

    class Blob(val data: ByteArray, val version: Long)

    @Serializable private data class NewAccount(val id: String, val auth: String)
    @Serializable private data class PasswordSetupBody(val salt: String, val iterations: Int, val auth: String, val wrapped: String)
    @Serializable data class PasswordParams(val salt: String, val iterations: Int)
    @Serializable private data class LoginBody(val auth: String)
    @Serializable private data class LoginReply(val wrapped: String)
    @Serializable private data class PingReply(val status: String)

    /** Returns false if the account already exists (e.g. backup turned off and on again). */
    suspend fun createAccount(keys: BackupCrypto.Keys): Boolean {
        val r = call("POST", "/v1/accounts", json(NewAccount.serializer(), NewAccount(keys.accountId, b64(keys.authKey))))
        return when (r.code) {
            201 -> true
            409 -> false
            else -> throw HttpException(r.code)
        }
    }

    /** True only if the server answers "received" for this account. */
    suspend fun ping(keys: BackupCrypto.Keys): Boolean = try {
        val r = call("POST", "/v1/accounts/${keys.accountId}/ping", auth = keys, timeoutMillis = 5_000)
        r.code == 200 && format.decodeFromString(PingReply.serializer(), String(r.body)).status == "received"
    } catch (e: IOException) {
        false
    } catch (e: kotlinx.serialization.SerializationException) {
        false
    }

    suspend fun deleteAccount(keys: BackupCrypto.Keys) {
        val r = call("DELETE", "/v1/accounts/${keys.accountId}", auth = keys)
        if (r.code != 204 && r.code != 401) throw HttpException(r.code) // 401: already gone
    }

    /** Null if there is no backup yet. */
    suspend fun download(keys: BackupCrypto.Keys): Blob? {
        val r = call("GET", "/v1/accounts/${keys.accountId}/backup", auth = keys)
        return when (r.code) {
            200 -> Blob(r.body, r.version ?: 0)
            404 -> null
            else -> throw HttpException(r.code)
        }
    }

    /** Returns the new version, or null if another phone wrote since [expectedVersion]. */
    suspend fun upload(keys: BackupCrypto.Keys, data: ByteArray, expectedVersion: Long): Long? {
        val r = call(
            "PUT", "/v1/accounts/${keys.accountId}/backup", data, "application/octet-stream",
            auth = keys, headers = mapOf("If-Match" to "\"$expectedVersion\""),
        )
        return when (r.code) {
            200 -> r.version
            409 -> null
            else -> throw HttpException(r.code)
        }
    }

    suspend fun setPassword(keys: BackupCrypto.Keys, setup: BackupCrypto.PasswordSetup) {
        val body = PasswordSetupBody(b64(setup.salt), setup.iterations, b64(setup.authKey), b64(setup.wrappedCode))
        val r = call("PUT", "/v1/accounts/${keys.accountId}/password", json(PasswordSetupBody.serializer(), body), auth = keys)
        if (r.code != 204) throw HttpException(r.code)
    }

    suspend fun removePassword(keys: BackupCrypto.Keys) {
        val r = call("DELETE", "/v1/accounts/${keys.accountId}/password", auth = keys)
        if (r.code != 204) throw HttpException(r.code)
    }

    /** Null if the account has no password. */
    suspend fun passwordParams(accountId: String): PasswordParams? {
        val r = call("GET", "/v1/accounts/$accountId/password")
        return when (r.code) {
            200 -> format.decodeFromString(PasswordParams.serializer(), String(r.body))
            404 -> null
            else -> throw HttpException(r.code)
        }
    }

    /** The wrapped recovery code, or null if the password is wrong. 429 = too many tries. */
    suspend fun passwordLogin(accountId: String, auth: ByteArray): ByteArray? {
        val r = call("POST", "/v1/accounts/$accountId/password/login", json(LoginBody.serializer(), LoginBody(b64(auth))))
        return when (r.code) {
            200 -> unb64(format.decodeFromString(LoginReply.serializer(), String(r.body)).wrapped)
            401 -> null
            else -> throw HttpException(r.code)
        }
    }

    // ---- plumbing ----

    private class Reply(val code: Int, val body: ByteArray, val version: Long?)

    private fun <T> json(serializer: kotlinx.serialization.KSerializer<T>, value: T) =
        format.encodeToString(serializer, value).toByteArray()

    private suspend fun call(
        method: String,
        path: String,
        body: ByteArray? = null,
        contentType: String = "application/json",
        auth: BackupCrypto.Keys? = null,
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Int? = null,
    ): Reply = withContext(Dispatchers.IO) {
        val conn = URL(baseUrl + path).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = method
            conn.connectTimeout = timeoutMillis ?: 15_000
            conn.readTimeout = timeoutMillis ?: 30_000
            conn.setRequestProperty("Accept", "application/json, application/octet-stream")
            auth?.let { conn.setRequestProperty("Authorization", "Bearer ${b64(it.authKey)}") }
            headers.forEach { (k, v) -> conn.setRequestProperty(k, v) }
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", contentType)
                conn.setFixedLengthStreamingMode(body.size)
                conn.outputStream.use { it.write(body) }
            }
            val code = conn.responseCode
            val stream = if (code < 400) conn.inputStream else conn.errorStream
            val bytes = stream?.use { it.readBytes() } ?: ByteArray(0)
            val version = conn.getHeaderField("ETag")?.trim('"')?.toLongOrNull()
            Reply(code, bytes, version)
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        val BASE_URL: String = BuildConfig.BACKUP_URL
        private val format = Json { ignoreUnknownKeys = true }
        private fun b64(raw: ByteArray) = Base64.getUrlEncoder().withoutPadding().encodeToString(raw)
        private fun unb64(text: String) = Base64.getUrlDecoder().decode(text)
    }
}
