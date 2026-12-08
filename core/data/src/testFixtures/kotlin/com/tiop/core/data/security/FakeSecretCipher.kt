package com.tiop.core.data.security

/** A [SecretCipher] that wraps the secret in « encrypted(...) », for the tests of other modules. */
class FakeSecretCipher : SecretCipher {
    override suspend fun encrypt(secret: String): String = "encrypted($secret)"

    override suspend fun decrypt(encrypted: String): String? =
        encrypted.removePrefix("encrypted(").removeSuffix(")").takeIf { it != encrypted }
}
