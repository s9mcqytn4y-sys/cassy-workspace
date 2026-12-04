package com.azuredevid.cassy.shared

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout

/** Bounded I/O shared by native clients. Mutation retries and credentials stay in platform repositories. */
fun HttpClientConfig<*>.configureCassyTimeouts() {
    install(HttpTimeout) {
        connectTimeoutMillis = 10_000L
        requestTimeoutMillis = 20_000L
        socketTimeoutMillis = 20_000L
    }
}
