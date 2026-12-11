package com.azuredevid.cassy.domain.model

import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.Base64
import kotlinx.serialization.Serializable

@Serializable
data class StaffIdentity(
    val userId: String,
    val fullName: String,
    val email: String = "",
    val role: String,
    val storeId: String,
    val storeSlug: String,
    val storeName: String
)

@Serializable
data class OfflinePinVerifier(
    val verifier: String = "",
    val updatedAt: String = "",
    val expiresAt: String = ""
) {
    /** Older stored verifiers and malformed timestamps require a new online login. */
    fun isValidAt(now: Instant): Boolean = try {
        verifier.isNotBlank() && now.isBefore(Instant.parse(expiresAt))
    } catch (_: DateTimeParseException) {
        false
    }
}

@Serializable
data class StoredCookie(
    val name: String,
    val value: String,
    val domain: String? = null,
    val path: String? = null,
    val expiresAtEpochMillis: Long? = null,
    val secure: Boolean = false,
    val httpOnly: Boolean = false
)

@Serializable
data class StoredSession(
    val accessToken: String = "",
    val accessTokenExpiresAt: String = "",
    val sessionExpiresAt: String = "",
    val staff: StaffIdentity? = null,
    val permissions: List<String> = emptyList(),
    val pinChangeRequired: Boolean = false,
    val deviceCredential: String? = null,
    val offlinePinVerifier: OfflinePinVerifier? = null,
    val cookies: List<StoredCookie> = emptyList()
) {
    val isAuthenticated: Boolean
        get() = accessToken.isNotBlank() && staff != null && staff.storeSlug.isNotBlank()

    /** Returns the current staff session's device authorization for offline actions. */
    fun validOfflineVerifier(now: Instant = Instant.now()): OfflinePinVerifier? =
        offlinePinVerifier?.takeIf {
            isAuthenticated && !pinChangeRequired && !deviceCredential.isNullOrBlank() && it.isValidAt(now)
        }
}

/**
 * Local salted SHA-256 PIN verifier stored inside Tink-encrypted [StoredSession] so an authenticated
 * Owner or Manager can authorize Edge Server Mode even when cloud internet connectivity is down.
 */
object LocalPinVerifier {
    private const val PREFIX = "local-sha256:"

    fun create(pin: String, expiresAt: String): OfflinePinVerifier {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.getUrlEncoder().withoutPadding().encodeToString(salt)
        val digestB64 = hash(salt, pin.trim())
        return OfflinePinVerifier(
            verifier = "$PREFIX$saltB64$$digestB64",
            updatedAt = System.currentTimeMillis().toString(),
            expiresAt = expiresAt
        )
    }

    fun verify(pin: String, storedVerifier: OfflinePinVerifier?, now: Instant = Instant.now()): Boolean {
        val cleanPin = pin.trim()
        if (cleanPin.length != 6 || !cleanPin.all { it.isDigit() }) return false
        if (storedVerifier == null || !storedVerifier.isValidAt(now)) return false
        val raw = storedVerifier.verifier.trim()
        if (!raw.startsWith(PREFIX)) return false
        val parts = raw.removePrefix(PREFIX).split('$')
        if (parts.size != 2) return false
        return runCatching {
            val salt = Base64.getUrlDecoder().decode(parts[0])
            val expected = Base64.getUrlDecoder().decode(parts[1])
            val actual = Base64.getUrlDecoder().decode(hash(salt, cleanPin))
            MessageDigest.isEqual(expected, actual)
        }.getOrDefault(false)
    }

    private fun hash(salt: ByteArray, pin: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val digest = md.digest(pin.encodeToByteArray())
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
    }
}
