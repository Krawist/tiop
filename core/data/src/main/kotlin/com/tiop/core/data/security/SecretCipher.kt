package com.tiop.core.data.security

/** Encrypts a secret, such as an API key, with a key of the Android Keystore that never leaves the phone. */
interface SecretCipher {
    /** Returns [secret] encrypted, as text to store. */
    suspend fun encrypt(secret: String): String

    /** Returns the secret [encrypted] by [encrypt], or `null` when it cannot be read back, its key being gone. */
    suspend fun decrypt(encrypted: String): String?
}
