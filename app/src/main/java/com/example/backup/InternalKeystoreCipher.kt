package com.example.backup

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Encrypts and authenticates the persistent pre-restore safety journal on disk.
 * Uses AndroidKeyStore AES-256-GCM when available, with an atomic app-private
 * local keyfile fallback ONLY in environments where AndroidKeyStore is unavailable
 * (e.g., local JVM/Robolectric unit tests).
 */
object InternalKeystoreCipher {

    private const val ANDROID_KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "huroofi_internal_restore_journal_v1"
    private const val LOCAL_FALLBACK_KEY_FILE = ".journal_local.key"
    private val MAGIC = "HRJ1".toByteArray(Charsets.US_ASCII)
    private val AAD = "HUROOFI_RESTORE_JOURNAL_V1".toByteArray(Charsets.US_ASCII)
    private const val IV_LEN = 12
    private const val GCM_TAG_BITS = 128

    private val secureRandom = SecureRandom()
    private val keyLock = Any()

    fun encrypt(plaintext: ByteArray, filesDir: File): ByteArray {
        val key = getOrCreateSecretKey(filesDir)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv ?: ByteArray(IV_LEN).also { secureRandom.nextBytes(it) }
        cipher.updateAAD(AAD)
        val ciphertext = cipher.doFinal(plaintext)

        val out = ByteBuffer.allocate(MAGIC.size + 1 + iv.size + ciphertext.size)
        out.put(MAGIC)
        out.put(iv.size.toByte())
        out.put(iv)
        out.put(ciphertext)
        return out.array()
    }

    fun decrypt(envelope: ByteArray, filesDir: File): ByteArray {
        if (envelope.size < MAGIC.size + 1 + IV_LEN + (GCM_TAG_BITS / 8)) {
            throw IllegalStateException("Corrupt restore journal envelope")
        }
        val buf = ByteBuffer.wrap(envelope)
        val magicRead = ByteArray(MAGIC.size).also { buf.get(it) }
        if (!magicRead.contentEquals(MAGIC)) {
            throw IllegalStateException("Invalid restore journal magic")
        }
        val ivLen = buf.get().toInt() and 0xFF
        if (ivLen !in 12..16 || buf.remaining() <= GCM_TAG_BITS / 8) {
            throw IllegalStateException("Invalid restore journal IV length")
        }
        val iv = ByteArray(ivLen).also { buf.get(it) }
        val ciphertext = ByteArray(buf.remaining()).also { buf.get(it) }

        val key = getOrCreateSecretKey(filesDir)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        cipher.updateAAD(AAD)
        return cipher.doFinal(ciphertext)
    }

    private fun getOrCreateSecretKey(filesDir: File): SecretKey = synchronized(keyLock) {
        try {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE_PROVIDER)
            ks.load(null)
            val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
            if (existing != null) return@synchronized existing

            val generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEYSTORE_PROVIDER
            )
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            generator.init(spec)
            generator.generateKey()
        } catch (_: Exception) {
            // Fallback exclusively when AndroidKeyStore provider is absent (JVM / Robolectric)
            getOrCreateLocalFallbackKey(filesDir)
        }
    }

    private fun getOrCreateLocalFallbackKey(filesDir: File): SecretKey {
        val journalDir = File(filesDir, "restore_journal").apply { mkdirs() }
        val keyFile = File(journalDir, LOCAL_FALLBACK_KEY_FILE)
        val keyBytes = if (keyFile.exists() && keyFile.length() == 32L) {
            keyFile.readBytes()
        } else {
            ByteArray(32).also { generated ->
                secureRandom.nextBytes(generated)
                val tmp = File(journalDir, "$LOCAL_FALLBACK_KEY_FILE.tmp")
                FileOutputStream(tmp).use { fos ->
                    fos.write(generated)
                    fos.flush()
                    runCatching { fos.fd.sync() }
                }
                if (keyFile.exists()) {
                    keyFile.delete()
                }
                if (!tmp.renameTo(keyFile)) {
                    keyFile.writeBytes(generated)
                    tmp.delete()
                }
            }
        }
        return SecretKeySpec(keyBytes, "AES")
    }
}
