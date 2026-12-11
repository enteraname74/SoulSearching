package com.github.enteraname74.soulsearching.repository.repositoryimpl

import com.github.enteraname74.soulsearching.domain.model.CloudCompatibility
import com.github.enteraname74.soulsearching.domain.repository.CloudCompatibilityRepository
import com.github.enteraname74.soulsearching.repository.datasource.CloudCompatibilityRemoteDataSource

class CloudCompatibilityRepositoryImpl(
    private val remoteDataSource: CloudCompatibilityRemoteDataSource,
) : CloudCompatibilityRepository {
    override suspend fun check(): CloudCompatibility = remoteDataSource.check()
}
