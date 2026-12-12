package com.ritwikg.messageinajar.backup

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * End-to-end encryption for backups. The recovery code is the only root secret:
 * the account id, the server auth key and the data key are all derived from it,
 * so the code alone restores everything. The optional password only unlocks a
 * copy of the code that the server keeps encrypted.
 */
object BackupCrypto {
    private const val CODE_BYTES = 15          // 120 bits -> 24 base32 characters
    private const val FORMAT_V1: Byte = 1
    const val PBKDF2_ITERATIONS = 600_000      // OWASP 2023+ for PBKDF2-HMAC-SHA256
    private val random = SecureRandom()

    class Keys(val accountId: String, val authKey: ByteArray, val dataKey: ByteArray)

    class PasswordSetup(
        val salt: ByteArray,
        val iterations: Int,
        val authKey: ByteArray,
        val wrappedCode: ByteArray,
    )

    fun newCode(): ByteArray = ByteArray(CODE_BYTES).also(random::nextBytes)

    /** "ABCD-EFGH-…" in 6 groups of 4. */
    fun formatCode(code: ByteArray): String = Base32.encode(code).chunked(4).joinToString("-")

    /** Accepts any case, spaces or dashes, and common look-alikes (0 for O, 1 for I, 8 for B; none of 0, 1, 8 is in the alphabet). Null if not a code. */
    fun parseCode(input: String): ByteArray? {
        val clean = input.uppercase()
            .filter { it.isLetterOrDigit() }
            .map { when (it) { '0' -> 'O'; '1' -> 'I'; '8' -> 'B'; else -> it } }
            .joinToString("")
        if (clean.length != 24) return null
        return Base32.decode(clean)?.takeIf { it.size == CODE_BYTES }
    }

    fun keys(code: ByteArray): Keys {
        val prk = hkdfExtract("miaj-v1".toByteArray(), code)
        val id = Base32.encode(hkdfExpand(prk, "account-id", 10)).lowercase()
        return Keys(id, hkdfExpand(prk, "server-auth", 32), hkdfExpand(prk, "backup-data", 32))
    }

    /** Readable form of the account id for the password restore screen. */
    fun formatId(id: String): String = id.chunked(4).joinToString("-")

    fun parseId(input: String): String? =
        input.lowercase().filter { it.isLetterOrDigit() }.takeIf { Regex("[a-z2-7]{16}").matches(it) }

    fun encryptBackup(keys: Keys, plain: ByteArray): ByteArray =
        seal(keys.dataKey, plain, "miaj-backup-v1:${keys.accountId}")

    /** Throws [javax.crypto.AEADBadTagException] if the data or key is wrong. */
    fun decryptBackup(keys: Keys, sealed: ByteArray): ByteArray =
        open(keys.dataKey, sealed, "miaj-backup-v1:${keys.accountId}")

    fun passwordSetup(code: ByteArray, password: CharArray, iterations: Int = PBKDF2_ITERATIONS): PasswordSetup {
        val salt = ByteArray(16).also(random::nextBytes)
        val (auth, kek) = passwordKeys(password, salt, iterations)
        val id = keys(code).accountId
        return PasswordSetup(salt, iterations, auth, seal(kek, code, "miaj-password-v1:$id"))
    }

    /** The key sent to the server to fetch the wrapped code. */
    fun passwordAuth(password: CharArray, salt: ByteArray, iterations: Int): Pair<ByteArray, ByteArray> =
        passwordKeys(password, salt, iterations)

    fun unwrapCode(kek: ByteArray, accountId: String, wrapped: ByteArray): ByteArray =
        open(kek, wrapped, "miaj-password-v1:$accountId")

    // ---- internals ----

    /** (server auth key, key-encryption key), both from one slow PBKDF2 run. */
    private fun passwordKeys(password: CharArray, salt: ByteArray, iterations: Int): Pair<ByteArray, ByteArray> {
        val spec = PBEKeySpec(password, salt, iterations, 256)
        val master = try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
        val prk = hkdfExtract("miaj-password-v1".toByteArray(), master)
        return hkdfExpand(prk, "password-auth", 32) to hkdfExpand(prk, "password-kek", 32)
    }

    private fun seal(key: ByteArray, plain: ByteArray, aad: String): ByteArray {
        val nonce = ByteArray(12).also(random::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, nonce))
        cipher.updateAAD(aad.toByteArray())
        return byteArrayOf(FORMAT_V1) + nonce + cipher.doFinal(plain)
    }

    private fun open(key: ByteArray, sealed: ByteArray, aad: String): ByteArray {
        require(sealed.size > 1 + 12 + 16 && sealed[0] == FORMAT_V1) { "not a v1 blob" }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, sealed, 1, 12))
        cipher.updateAAD(aad.toByteArray())
        return cipher.doFinal(sealed, 13, sealed.size - 13)
    }

    private fun hmac(key: ByteArray, data: ByteArray): ByteArray =
        Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec(key, "HmacSHA256")) }.doFinal(data)

    private fun hkdfExtract(salt: ByteArray, ikm: ByteArray) = hmac(salt, ikm)

    private fun hkdfExpand(prk: ByteArray, info: String, length: Int): ByteArray {
        require(length <= 32)
        return hmac(prk, info.toByteArray() + byteArrayOf(1)).copyOf(length)
    }
}

/** RFC 4648 base32, no padding. */
internal object Base32 {
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

    fun encode(data: ByteArray): String {
        val out = StringBuilder()
        var buffer = 0
        var bits = 0
        for (b in data) {
            buffer = (buffer shl 8) or (b.toInt() and 0xFF)
            bits += 8
            while (bits >= 5) {
                out.append(ALPHABET[(buffer shr (bits - 5)) and 31])
                bits -= 5
            }
        }
        if (bits > 0) out.append(ALPHABET[(buffer shl (5 - bits)) and 31])
        return out.toString()
    }

    fun decode(text: String): ByteArray? {
        val out = java.io.ByteArrayOutputStream()
        var buffer = 0
        var bits = 0
        for (c in text) {
            val v = ALPHABET.indexOf(c)
            if (v < 0) return null
            buffer = (buffer shl 5) or v
            bits += 5
            if (bits >= 8) {
                out.write((buffer shr (bits - 8)) and 0xFF)
                bits -= 8
            }
        }
        return out.toByteArray()
    }
}
