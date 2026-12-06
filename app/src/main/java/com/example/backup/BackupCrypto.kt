package com.example.backup

import androidx.annotation.VisibleForTesting
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import java.util.Arrays
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Self-contained cross-device portable encryption for `.huroofi` backup files.
 * - Uses PBKDF2WithHmacSHA256 (per-backup random 16-byte salt) -> 256-bit AES key
 * - Uses AES/GCM/NoPadding (per-backup random 12-byte IV/nonce + 128-bit auth tag)
 * - Binds the entire binary header via AAD so header tampering fails authentication
 * - Enforces hard bounds on envelope size and decompressed GZIP size (anti zip-bomb)
 */
object BackupCrypto {

    private val MAGIC = "HUROOFI_BK".toByteArray(Charsets.US_ASCII) // 10 bytes
    const val FORMAT_VERSION = 1
    private const val HEADER_FLAGS: Byte = 0
    private const val SALT_LEN = 16
    private const val IV_LEN = 12
    private const val GCM_TAG_BITS = 128
    private const val KEY_LEN_BITS = 256
    const val DEFAULT_PBKDF2_ITERATIONS = 120_000
    private const val MIN_PBKDF2_ITERATIONS = 10_000
    private const val MAX_PBKDF2_ITERATIONS = 250_000

    const val MAX_ENVELOPE_BYTES = 24 * 1024 * 1024 // 24 MB
    const val MAX_DECOMPRESSED_JSON_BYTES = 48 * 1024 * 1024 // 48 MB
    private const val HEADER_FIXED_SIZE = 10 + 4 + 1 + 4 + 1 + SALT_LEN + 1 + IV_LEN + 4 // 53 bytes

    private val secureRandom = SecureRandom()

    fun compressUtf8Json(jsonBytes: ByteArray): ByteArray {
        val baos = ByteArrayOutputStream()
        GZIPOutputStream(baos).use { gzip ->
            gzip.write(jsonBytes)
        }
        return baos.toByteArray()
    }

    fun decompressUtf8JsonBounded(compressed: ByteArray): ByteArray {
        val bais = ByteArrayInputStream(compressed)
        return try {
            GZIPInputStream(bais).use { gzip ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = gzip.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_DECOMPRESSED_JSON_BYTES) {
                        throw BackupValidationException(
                            BackupValidationError.DECOMPRESSION_LIMIT_EXCEEDED,
                            "Decompressed backup exceeded $MAX_DECOMPRESSED_JSON_BYTES bytes limit"
                        )
                    }
                    out.write(buf, 0, read)
                }
                out.toByteArray()
            }
        } catch (e: BackupValidationException) {
            throw e
        } catch (e: Exception) {
            throw BackupValidationException(
                BackupValidationError.CORRUPT_HEADER,
                "Backup compression stream is invalid",
                e
            )
        }
    }

    fun encryptEnvelope(
        compressedPayload: ByteArray,
        password: CharArray,
        iterations: Int = DEFAULT_PBKDF2_ITERATIONS
    ): ByteArray {
        if (password.isEmpty() || password.all { it.isWhitespace() }) {
            throw BackupValidationException(
                BackupValidationError.EMPTY_PASSWORD,
                "Password cannot be blank"
            )
        }
        if (compressedPayload.size > MAX_ENVELOPE_BYTES - HEADER_FIXED_SIZE - 32) {
            throw BackupValidationException(
                BackupValidationError.FILE_TOO_LARGE,
                "Backup exceeds maximum supported file size"
            )
        }

        val salt = ByteArray(SALT_LEN).also { secureRandom.nextBytes(it) }
        val iv = ByteArray(IV_LEN).also { secureRandom.nextBytes(it) }
        var keyBytes: ByteArray? = null
        val passwordCopy = password.copyOf()
        return try {
            keyBytes = deriveAesKey(passwordCopy, salt, iterations)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val keySpec = SecretKeySpec(keyBytes, "AES")
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))

            val estimatedCipherLen = compressedPayload.size + (GCM_TAG_BITS / 8)
            val header = buildHeader(
                formatVersion = FORMAT_VERSION,
                iterations = iterations,
                salt = salt,
                iv = iv,
                cipherLen = estimatedCipherLen
            )
            cipher.updateAAD(header)
            val cipherBytes = cipher.doFinal(compressedPayload)
            if (cipherBytes.size != estimatedCipherLen) {
                throw IllegalStateException("Unexpected GCM ciphertext length")
            }
            ByteArray(header.size + cipherBytes.size).also { out ->
                System.arraycopy(header, 0, out, 0, header.size)
                System.arraycopy(cipherBytes, 0, out, header.size, cipherBytes.size)
            }
        } finally {
            Arrays.fill(passwordCopy, '\u0000')
            keyBytes?.let { Arrays.fill(it, 0.toByte()) }
        }
    }

    fun decryptEnvelope(
        envelopeBytes: ByteArray,
        password: CharArray
    ): ByteArray {
        if (password.isEmpty()) {
            throw BackupValidationException(
                BackupValidationError.EMPTY_PASSWORD,
                "Password is required"
            )
        }
        if (envelopeBytes.size > MAX_ENVELOPE_BYTES) {
            throw BackupValidationException(
                BackupValidationError.FILE_TOO_LARGE,
                "Backup file exceeds maximum supported size"
            )
        }
        if (envelopeBytes.size < HEADER_FIXED_SIZE + (GCM_TAG_BITS / 8)) {
            throw BackupValidationException(
                BackupValidationError.CORRUPT_HEADER,
                "Backup file is truncated or not a valid .huroofi archive"
            )
        }

        val buf = ByteBuffer.wrap(envelopeBytes)
        val magicRead = ByteArray(MAGIC.size)
        buf.get(magicRead)
        if (!magicRead.contentEquals(MAGIC)) {
            throw BackupValidationException(
                BackupValidationError.CORRUPT_HEADER,
                "Invalid .huroofi magic signature"
            )
        }
        val version = buf.int
        if (version != FORMAT_VERSION) {
            throw BackupValidationException(
                BackupValidationError.UNSUPPORTED_FORMAT_VERSION,
                "Unsupported backup format version: $version"
            )
        }
        val flags = buf.get()
        if (flags != HEADER_FLAGS) {
            throw BackupValidationException(
                BackupValidationError.CORRUPT_HEADER,
                "Unsupported header flags: $flags"
            )
        }
        val iterations = buf.int
        if (iterations !in MIN_PBKDF2_ITERATIONS..MAX_PBKDF2_ITERATIONS) {
            throw BackupValidationException(
                BackupValidationError.CORRUPT_HEADER,
                "Invalid KDF iteration count"
            )
        }
        val saltLen = buf.get().toInt() and 0xFF
        if (saltLen != SALT_LEN) {
            throw BackupValidationException(BackupValidationError.CORRUPT_HEADER, "Invalid salt length")
        }
        val salt = ByteArray(saltLen).also { buf.get(it) }

        val ivLen = buf.get().toInt() and 0xFF
        if (ivLen != IV_LEN) {
            throw BackupValidationException(BackupValidationError.CORRUPT_HEADER, "Invalid IV length")
        }
        val iv = ByteArray(ivLen).also { buf.get(it) }

        val cipherLen = buf.int
        val remaining = buf.remaining()
        if (cipherLen <= GCM_TAG_BITS / 8 || cipherLen > MAX_ENVELOPE_BYTES || cipherLen != remaining) {
            throw BackupValidationException(
                BackupValidationError.CORRUPT_HEADER,
                "Ciphertext length mismatch"
            )
        }

        val headerBytes = envelopeBytes.copyOfRange(0, HEADER_FIXED_SIZE)
        val cipherBytes = ByteArray(cipherLen).also { buf.get(it) }

        var keyBytes: ByteArray? = null
        val passwordCopy = password.copyOf()
        return try {
            keyBytes = deriveAesKey(passwordCopy, salt, iterations)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val keySpec = SecretKeySpec(keyBytes, "AES")
            cipher.init(Cipher.DECRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.updateAAD(headerBytes)
            cipher.doFinal(cipherBytes)
        } catch (e: AEADBadTagException) {
            throw BackupValidationException(
                BackupValidationError.WRONG_PASSWORD_OR_TAMPERED,
                "Incorrect password or modified backup file",
                e
            )
        } catch (e: BackupValidationException) {
            throw e
        } catch (e: Exception) {
            throw BackupValidationException(
                BackupValidationError.WRONG_PASSWORD_OR_TAMPERED,
                "Failed decrypting backup archive",
                e
            )
        } finally {
            Arrays.fill(passwordCopy, '\u0000')
            keyBytes?.let { Arrays.fill(it, 0.toByte()) }
        }
    }

    /**
     * Reads bounded bytes from a SAF InputStream, rejecting oversized/unrecognized streams early.
     */
    fun readBoundedBackupStream(inputStream: InputStream): ByteArray {
        val out = ByteArrayOutputStream()
        val chunk = ByteArray(8192)
        var total = 0
        while (true) {
            val read = inputStream.read(chunk)
            if (read <= 0) break
            total += read
            if (total > MAX_ENVELOPE_BYTES) {
                throw BackupValidationException(
                    BackupValidationError.FILE_TOO_LARGE,
                    "Selected file exceeds maximum allowed backup size (24 MB)"
                )
            }
            if (out.size() == 0 && read >= MAGIC.size) {
                val head = chunk.copyOfRange(0, MAGIC.size)
                if (!head.contentEquals(MAGIC)) {
                    throw BackupValidationException(
                        BackupValidationError.CORRUPT_HEADER,
                        "Selected file is not a valid Huroofi backup"
                    )
                }
            }
            out.write(chunk, 0, read)
        }
        val bytes = out.toByteArray()
        if (bytes.size < HEADER_FIXED_SIZE) {
            throw BackupValidationException(
                BackupValidationError.CORRUPT_HEADER,
                "Backup file is incomplete"
            )
        }
        return bytes
    }

    /**
     * Parses header metadata (version, salt, iv) cleanly for security inspection & uniqueness verification.
     */
    fun inspectEnvelopeHeader(envelopeBytes: ByteArray): EnvelopeHeaderInfo {
        if (envelopeBytes.size < HEADER_FIXED_SIZE) {
            throw BackupValidationException(BackupValidationError.CORRUPT_HEADER, "Header truncated")
        }
        val buf = ByteBuffer.wrap(envelopeBytes)
        val magicRead = ByteArray(MAGIC.size).also { buf.get(it) }
        if (!magicRead.contentEquals(MAGIC)) {
            throw BackupValidationException(BackupValidationError.CORRUPT_HEADER, "Invalid magic")
        }
        val version = buf.int
        val flags = buf.get()
        val iterations = buf.int
        val saltLen = buf.get().toInt() and 0xFF
        if (saltLen != SALT_LEN) throw BackupValidationException(BackupValidationError.CORRUPT_HEADER, "Invalid salt len")
        val salt = ByteArray(saltLen).also { buf.get(it) }
        val ivLen = buf.get().toInt() and 0xFF
        if (ivLen != IV_LEN) throw BackupValidationException(BackupValidationError.CORRUPT_HEADER, "Invalid iv len")
        val iv = ByteArray(ivLen).also { buf.get(it) }
        val cipherLen = buf.int
        return EnvelopeHeaderInfo(
            formatVersion = version,
            flags = flags,
            iterations = iterations,
            salt = salt,
            iv = iv,
            cipherLength = cipherLen
        )
    }

    private fun buildHeader(
        formatVersion: Int,
        iterations: Int,
        salt: ByteArray,
        iv: ByteArray,
        cipherLen: Int
    ): ByteArray {
        val bb = ByteBuffer.allocate(HEADER_FIXED_SIZE)
        bb.put(MAGIC)
        bb.putInt(formatVersion)
        bb.put(HEADER_FLAGS)
        bb.putInt(iterations)
        bb.put(salt.size.toByte())
        bb.put(salt)
        bb.put(iv.size.toByte())
        bb.put(iv)
        bb.putInt(cipherLen)
        return bb.array()
    }

    internal fun deriveAesKey(password: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        return derivePbkdf2HmacSha256(password, salt, iterations, KEY_LEN_BITS)
    }

    internal fun derivePbkdf2HmacSha256(
        password: CharArray,
        salt: ByteArray,
        iterations: Int,
        keyLenBits: Int
    ): ByteArray {
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val spec = PBEKeySpec(password, salt, iterations, keyLenBits)
            try {
                factory.generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
            }
        } catch (_: NoSuchAlgorithmException) {
            derivePbkdf2HmacSha256Pure(password, salt, iterations, keyLenBits / 8)
        }
    }

    /**
     * Exact RFC 8018 PBKDF2-HMAC-SHA256 implementation using JCA HmacSHA256 (supported since API 1),
     * used when PBKDF2WithHmacSHA256 SecretKeyFactory is unavailable (Android API 24-25).
     */
    @VisibleForTesting
    internal fun derivePbkdf2HmacSha256Pure(
        password: CharArray,
        salt: ByteArray,
        iterations: Int,
        keyLenBytes: Int
    ): ByteArray {
        require(iterations >= 1) { "Iterations must be >= 1" }
        require(keyLenBytes >= 1) { "Key length must be >= 1" }

        val encodedBuf = Charsets.UTF_8.encode(CharBuffer.wrap(password))
        val passwordBytes = ByteArray(encodedBuf.remaining())
        encodedBuf.get(passwordBytes)
        if (encodedBuf.hasArray()) {
            Arrays.fill(encodedBuf.array(), 0.toByte())
        }

        val mac = Mac.getInstance("HmacSHA256")
        val derived = ByteArray(keyLenBytes)
        val blockSaltInput = ByteArray(salt.size + 4)
        System.arraycopy(salt, 0, blockSaltInput, 0, salt.size)

        var u = ByteArray(0)
        var t = ByteArray(0)
        try {
            val macKeySpec = if (passwordBytes.isEmpty()) {
                SecretKeySpec(ByteArray(64), "HmacSHA256")
            } else {
                SecretKeySpec(passwordBytes, "HmacSHA256")
            }
            mac.init(macKeySpec)

            val macLen = mac.macLength
            val blockCount = (keyLenBytes + macLen - 1) / macLen
            var offset = 0

            for (blockIndex in 1..blockCount) {
                blockSaltInput[salt.size] = (blockIndex ushr 24).toByte()
                blockSaltInput[salt.size + 1] = (blockIndex ushr 16).toByte()
                blockSaltInput[salt.size + 2] = (blockIndex ushr 8).toByte()
                blockSaltInput[salt.size + 3] = blockIndex.toByte()

                u = mac.doFinal(blockSaltInput)
                t = u.copyOf()

                for (iter in 2..iterations) {
                    u = mac.doFinal(u)
                    for (j in t.indices) {
                        t[j] = (t[j].toInt() xor u[j].toInt()).toByte()
                    }
                }

                val copyLen = minOf(macLen, keyLenBytes - offset)
                System.arraycopy(t, 0, derived, offset, copyLen)
                offset += copyLen
                Arrays.fill(u, 0.toByte())
                Arrays.fill(t, 0.toByte())
            }
            return derived
        } finally {
            Arrays.fill(passwordBytes, 0.toByte())
            Arrays.fill(blockSaltInput, 0.toByte())
            Arrays.fill(u, 0.toByte())
            Arrays.fill(t, 0.toByte())
        }
    }

    data class EnvelopeHeaderInfo(
        val formatVersion: Int,
        val flags: Byte,
        val iterations: Int,
        val salt: ByteArray,
        val iv: ByteArray,
        val cipherLength: Int
    )
}
