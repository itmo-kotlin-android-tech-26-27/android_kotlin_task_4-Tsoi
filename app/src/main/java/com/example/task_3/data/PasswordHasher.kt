package com.example.task_3.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject

data class PasswordDigest(val hash: String, val salt: String)

class PasswordHasher @Inject constructor() {
    fun create(password: String): PasswordDigest {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        return PasswordDigest(encode(derive(password, salt)), encode(salt))
    }

    fun matches(password: String, hash: String, salt: String): Boolean =
        MessageDigest.isEqual(
            Base64.decode(hash, Base64.NO_WRAP),
            derive(password, Base64.decode(salt, Base64.NO_WRAP)),
        )

    private fun derive(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun encode(value: ByteArray): String = Base64.encodeToString(value, Base64.NO_WRAP)

    private companion object {
        const val SALT_BYTES = 16
        const val KEY_BITS = 256
        const val ITERATIONS = 600_000
    }
}
