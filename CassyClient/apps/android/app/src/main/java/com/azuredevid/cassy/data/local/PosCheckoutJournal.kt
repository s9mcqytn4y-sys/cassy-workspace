package com.azuredevid.cassy.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.azuredevid.cassy.core.security.AeadCipher
import com.azuredevid.cassy.domain.model.CreatePosOrderInput
import com.azuredevid.cassy.domain.model.InitiatePosPaymentInput
import java.security.MessageDigest
import java.util.Base64
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val Context.posCheckoutDataStore by preferencesDataStore("pos_checkout")

@Serializable
internal data class PendingPosCheckout(
    val order: CreatePosOrderInput? = null,
    val payment: InitiatePosPaymentInput? = null
) {
    val key: String get() = order?.idempotencyKey ?: requireNotNull(payment).idempotencyKey
}

/** Saves the exact POS request before sending it. A new sale cannot replace an unresolved request. */
class PosCheckoutJournal internal constructor(
    private val store: DataStore<Preferences>,
    private val cipher: AeadCipher
) {
    constructor(context: Context, cipher: AeadCipher) : this(context.applicationContext.posCheckoutDataStore, cipher)

    internal fun observePending(scope: String) = store.data.map { it[storageKey(scope)] != null }

    internal suspend fun read(scope: String): PendingPosCheckout? = store.data.first()[storageKey(scope)]
        ?.let { stored ->
            val plaintext = cipher.decrypt(Base64.getDecoder().decode(stored), associatedData(scope))
            Json.decodeFromString<PendingPosCheckout>(plaintext.decodeToString())
        }

    internal suspend fun write(scope: String, next: PendingPosCheckout, replaceKey: String? = null): Boolean {
        val key = storageKey(scope)
        var written = false
        store.edit { prefs ->
            val previous = prefs[key]
            if (previous != null) {
                val plaintext = cipher.decrypt(Base64.getDecoder().decode(previous), associatedData(scope))
                if (Json.decodeFromString<PendingPosCheckout>(plaintext.decodeToString()).key != replaceKey) {
                    return@edit
                }
            } else if (replaceKey != null) {
                return@edit
            }
            val plaintext = Json.encodeToString(PendingPosCheckout.serializer(), next).encodeToByteArray()
            prefs[key] = Base64.getEncoder().encodeToString(cipher.encrypt(plaintext, associatedData(scope)))
            written = true
        }
        return written
    }

    internal suspend fun clear(scope: String, expectedKey: String): Boolean {
        val key = storageKey(scope)
        var cleared = false
        store.edit { prefs ->
            val previous = prefs[key]
            if (previous == null) {
                cleared = true
                return@edit
            }
            val plaintext = cipher.decrypt(Base64.getDecoder().decode(previous), associatedData(scope))
            if (Json.decodeFromString<PendingPosCheckout>(plaintext.decodeToString()).key == expectedKey) {
                prefs.remove(key)
                cleared = true
            }
        }
        return cleared
    }

    private fun storageKey(scope: String) = stringPreferencesKey(
        Base64.getUrlEncoder().withoutPadding().encodeToString(
            MessageDigest.getInstance("SHA-256").digest(scope.encodeToByteArray())
        )
    )

    private fun associatedData(scope: String) = "cassy-pos-checkout:$scope".encodeToByteArray()
}
