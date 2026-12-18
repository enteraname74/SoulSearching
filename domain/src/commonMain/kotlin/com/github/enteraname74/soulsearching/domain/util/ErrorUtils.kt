package com.github.enteraname74.soulsearching.domain.util

inline fun safeBlock(block: () -> Unit) {
    try {
        block()
    } catch (_: Throwable) {
        // no-op
    }
}
