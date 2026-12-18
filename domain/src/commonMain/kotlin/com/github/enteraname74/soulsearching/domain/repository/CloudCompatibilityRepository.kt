package com.github.enteraname74.soulsearching.domain.repository

import com.github.enteraname74.soulsearching.domain.model.CloudCompatibility
import com.github.enteraname74.soulsearching.domain.model.SoulResult

interface CloudCompatibilityRepository {
    /**
     * Ask the Cloudy instance if it can be used with this version of the app.
     * Throws if the instance cannot be reached.
     */
    suspend fun check(): CloudCompatibility

    suspend fun safeCheck(): SoulResult<CloudCompatibility> = SoulResult.runCatching {
        check()
    }
}
