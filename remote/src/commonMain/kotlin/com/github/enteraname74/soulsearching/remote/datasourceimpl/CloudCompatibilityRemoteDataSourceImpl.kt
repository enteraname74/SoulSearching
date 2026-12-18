package com.github.enteraname74.soulsearching.remote.datasourceimpl

import com.github.enteraname74.soulsearching.domain.model.CloudCompatibility
import com.github.enteraname74.soulsearching.remote.ext.bodyOrNull
import com.github.enteraname74.soulsearching.remote.ext.withUrl
import com.github.enteraname74.soulsearching.remote.resource.CompatibilityResource
import com.github.enteraname74.soulsearching.repository.datasource.CloudCompatibilityRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.CloudPreferencesDataSource
import io.ktor.client.HttpClient
import io.ktor.client.plugins.resources.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable

class CloudCompatibilityRemoteDataSourceImpl(
    private val client: HttpClient,
    private val cloudPreferencesDataSource: CloudPreferencesDataSource,
) : CloudCompatibilityRemoteDataSource {
    override suspend fun check(): CloudCompatibility {
        val response = client
            .withUrl(cloudPreferencesDataSource.getUrl())
            .get(CompatibilityResource())

        val version = response.bodyOrNull<CloudyVersion>()?.let { parseVersion(it.version) }

        return when {
            // Upgrade required, the app is outdated
            response.status == HttpStatusCode.UpgradeRequired -> CloudCompatibility.AppOutdated
            // Instances older than the compatibility route do not know it.
            response.status == HttpStatusCode.NotFound -> CloudCompatibility.CloudOutdated
            !response.status.isSuccess() -> throw Exception(response.bodyAsText())
            /*
            Cannot parse version from the backend, default on cloud outdated.
            Also, if the cloudy version is below the min supported version, cloud is outdated
             */
            version == null || version < MIN_SUPPORTED_CLOUDY_VERSION -> CloudCompatibility.CloudOutdated
            else -> CloudCompatibility.Compatible
        }
    }

    @Serializable
    data class CloudyVersion(
        val version: String,
    )

    // "0.18.0", "0.18.0-beta" -> 0.18.0
    private fun parseVersion(raw: String): KotlinVersion? {
        val parts = raw.substringBefore('-').split('.').map { it.toIntOrNull() ?: return null }
        return KotlinVersion(
            major = parts.getOrElse(0) { 0 },
            minor = parts.getOrElse(1) { 0 },
            patch = parts.getOrElse(2) { 0 })
    }

    private companion object {
        val MIN_SUPPORTED_CLOUDY_VERSION: KotlinVersion = KotlinVersion(0, 4, 0)
    }
}
