package com.azuredevid.cassy.data.repository

import androidx.datastore.core.DataStore
import com.azuredevid.cassy.data.local.OfflinePricingSnapshot
import com.azuredevid.cassy.data.local.OfflinePricingStore
import com.azuredevid.cassy.domain.repository.DeviceBindingRejected
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KtorDeviceProfileRepositoryTest {
    @Test
    fun `only access denial is treated as a rejected binding`() = runTest {
        val settings = object : ServerSettingsRepository {
            override fun getBaseUrl() = "https://cassy.test"
            override fun setBaseUrl(url: String) = Unit
        }
        val cases = listOf(
            Triple(HttpStatusCode.Unauthorized, """{"code":"DEVICE_INVALID"}""", true),
            Triple(HttpStatusCode.Unauthorized, "", false),
            Triple(HttpStatusCode.Forbidden, "<html>Forbidden</html>", false),
            Triple(HttpStatusCode.ServiceUnavailable, "", false)
        )
        for ((status, body, rejected) in cases) {
            HttpClient(MockEngine { respond(body, status) }).use { client ->
                val repo = KtorDeviceProfileRepository(client, settings, { "device-fixture" })
                val result = repo.profile()
                assertTrue(result.isFailure)
                assertEquals(rejected, result.exceptionOrNull() is DeviceBindingRejected)
            }
        }
    }

    @Test
    fun `offline enabled device fetches full catalog and retains pricing snapshot`() = runTest {
        val snapshot = MutableStateFlow(OfflinePricingSnapshot())
        val store = OfflinePricingStore(object : DataStore<OfflinePricingSnapshot> {
            override val data: Flow<OfflinePricingSnapshot> = snapshot
            override suspend fun updateData(transform: suspend (OfflinePricingSnapshot) -> OfflinePricingSnapshot): OfflinePricingSnapshot {
                val updated = transform(snapshot.value)
                snapshot.value = updated
                return updated
            }
        })
        val client = HttpClient(MockEngine { request ->
            assertEquals("/api/v1/device/catalog", request.url.encodedPath)
            respond("""{"device_role":"pos","device_prefix":"POS1","catalog_version":"catalog-v1","catalog":{"store":{"slug":"fixture"},"products":[{"id":"coffee","variants":[{"price":15000,"is_default":true}]}]}}""",
                headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        try {
            val settings = object : ServerSettingsRepository {
                override fun getBaseUrl() = "https://cassy.test"
                override fun setBaseUrl(url: String) = Unit
            }
            val repo = KtorDeviceProfileRepository(client, settings, { "device-fixture" }, store, Dispatchers.Unconfined, { 1000L })
            assertTrue(repo.profile().isSuccess)
            assertTrue(store.current().isUsable)
            assertEquals(15000L, store.current().prices["coffee"])
            assertEquals("fixture", store.current().storeSlug)
        } finally {
            client.close()
        }
    }
}
