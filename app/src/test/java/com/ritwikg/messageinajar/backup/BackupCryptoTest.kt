package com.ritwikg.messageinajar.backup

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.AEADBadTagException

class BackupCryptoTest {
    private val fastIterations = 1_000 // real value is slow by design; the maths is the same

    @Test
    fun codeFormatsAndParsesBack() {
        repeat(50) {
            val code = BackupCrypto.newCode()
            val text = BackupCrypto.formatCode(code)
            assertTrue(text, Regex("([A-Z2-7]{4}-){5}[A-Z2-7]{4}").matches(text))
            assertArrayEquals(code, BackupCrypto.parseCode(text))
            assertArrayEquals(code, BackupCrypto.parseCode(" " + text.lowercase().replace("-", " ") + " "))
        }
    }

    @Test
    fun parseForgivesLookAlikesAndRejectsJunk() {
        val code = BackupCrypto.newCode()
        val text = BackupCrypto.formatCode(code).replace('O', '0').replace('I', '1')
        assertArrayEquals(code, BackupCrypto.parseCode(text))
        assertNull(BackupCrypto.parseCode("ABCD-EFGH"))
        assertNull(BackupCrypto.parseCode(""))
    }

    @Test
    fun keysAreStableAndSeparate() {
        val code = BackupCrypto.newCode()
        val a = BackupCrypto.keys(code)
        val b = BackupCrypto.keys(code.copyOf())
        assertEquals(a.accountId, b.accountId)
        assertTrue(Regex("[a-z2-7]{16}").matches(a.accountId))
        assertArrayEquals(a.authKey, b.authKey)
        assertArrayEquals(a.dataKey, b.dataKey)
        assertNotEquals(a.authKey.toList(), a.dataKey.toList())
        assertNotEquals(a.accountId, BackupCrypto.keys(BackupCrypto.newCode()).accountId)
        assertEquals(a.accountId, BackupCrypto.parseId(BackupCrypto.formatId(a.accountId).uppercase()))
    }

    @Test
    fun backupRoundTripsAndDetectsTampering() {
        val keys = BackupCrypto.keys(BackupCrypto.newCode())
        val plain = "hello jar".toByteArray()
        val sealed = BackupCrypto.encryptBackup(keys, plain)
        assertArrayEquals(plain, BackupCrypto.decryptBackup(keys, sealed))
        // Fresh nonce every time.
        assertNotEquals(sealed.toList(), BackupCrypto.encryptBackup(keys, plain).toList())

        sealed[sealed.size - 1] = (sealed[sealed.size - 1] + 1).toByte()
        assertThrows(AEADBadTagException::class.java) { BackupCrypto.decryptBackup(keys, sealed) }

        val other = BackupCrypto.keys(BackupCrypto.newCode())
        assertThrows(AEADBadTagException::class.java) {
            BackupCrypto.decryptBackup(other, BackupCrypto.encryptBackup(keys, plain))
        }
    }

    @Test
    fun passwordUnwrapsTheCode() {
        val code = BackupCrypto.newCode()
        val id = BackupCrypto.keys(code).accountId
        val setup = BackupCrypto.passwordSetup(code, "correct horse".toCharArray(), fastIterations)

        val (auth, kek) = BackupCrypto.passwordAuth("correct horse".toCharArray(), setup.salt, setup.iterations)
        assertArrayEquals(setup.authKey, auth)
        assertArrayEquals(code, BackupCrypto.unwrapCode(kek, id, setup.wrappedCode))

        val (wrongAuth, wrongKek) = BackupCrypto.passwordAuth("wrong".toCharArray(), setup.salt, setup.iterations)
        assertNotEquals(setup.authKey.toList(), wrongAuth.toList())
        assertThrows(AEADBadTagException::class.java) { BackupCrypto.unwrapCode(wrongKek, id, setup.wrappedCode) }
        // The wrapped code never contains the code in the clear.
        assertTrue(setup.wrappedCode.toList().windowed(code.size).none { it == code.toList() })
    }

    @Test
    fun base32MatchesRfc4648() {
        assertEquals("MZXW6YTBOI", Base32.encode("foobar".toByteArray()))
        assertArrayEquals("foobar".toByteArray(), Base32.decode("MZXW6YTBOI"))
    }
}
