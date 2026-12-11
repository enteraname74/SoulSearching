package com.github.enteraname74.soulsearching.repository.datasource

import com.github.enteraname74.soulsearching.domain.model.CloudCompatibility

interface CloudCompatibilityRemoteDataSource {
    suspend fun check(): CloudCompatibility
}
