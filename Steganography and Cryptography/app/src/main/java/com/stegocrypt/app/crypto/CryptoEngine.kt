package com.stegocrypt.app.crypto

import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import java.security.SecureRandom

object CryptoEngine {
    private const val ALGORITHM = "AES/GCM/NoPadding"
    private const val KEY_ALGORITHM = "AES"
    private const val KEY_DERIVATION = "PBKDF2WithHmacSHA256"
    private const val KEY_LENGTH = 256
    private const val ITERATIONS = 600_000
    private const val GCM_TAG_LENGTH = 128
    private const val SALT_SIZE = 16
    private const val IV_SIZE = 12

    fun encrypt(plaintext: ByteArray, password: String): ByteArray {
        val salt = SecureRandom().generateSeed(SALT_SIZE)
        val iv = SecureRandom().generateSeed(IV_SIZE)
        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
        val ciphertext = cipher.doFinal(plaintext)
        return salt + iv + ciphertext
    }

    fun decrypt(data: ByteArray, password: String): ByteArray? {
        return try {
            val salt = data.copyOfRange(0, SALT_SIZE)
            val iv = data.copyOfRange(SALT_SIZE, SALT_SIZE + IV_SIZE)
            val ciphertext = data.copyOfRange(SALT_SIZE + IV_SIZE, data.size)
            val key = deriveKey(password, salt)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
            cipher.doFinal(ciphertext)
        } catch (_: Exception) {
            null
        }
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance(KEY_DERIVATION)
        return SecretKeySpec(factory.generateSecret(spec).encoded, KEY_ALGORITHM)
    }
}
