package com.github.enteraname74.soulsearching.domain.model

/**
 * Compatibility between the app and the Cloudy instance it syncs with.
 */
enum class CloudCompatibility {
    Compatible,

    /**
     * The Cloudy instance requires a newer version of the app.
     */
    AppOutdated,

    /**
     * The Cloudy instance is too old for this version of the app.
     */
    CloudOutdated,
}
