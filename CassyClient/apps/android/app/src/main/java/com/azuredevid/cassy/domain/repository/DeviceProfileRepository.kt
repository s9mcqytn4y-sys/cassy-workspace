package com.azuredevid.cassy.domain.repository

/** What the owner set for this tablet: its role (`pos`, `kds`, `backoffice`, `queue_display`) and store flags. */
data class DeviceProfile(val role: String, val features: Map<String, Boolean> = emptyMap())

/** The device profile endpoint denied the current binding. */
class DeviceBindingRejected : IllegalStateException()

interface DeviceProfileRepository {
    /** Reads the binding and flags. A rejected binding is reported as [DeviceBindingRejected]. */
    suspend fun profile(): Result<DeviceProfile>
}
