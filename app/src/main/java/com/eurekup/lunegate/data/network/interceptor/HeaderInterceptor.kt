package com.eurekup.lunegate.data.network.interceptor

import com.rocket.core.data.network.commons.interceptor.BaseHeaderInterceptor

class HeaderInterceptor : BaseHeaderInterceptor() {
    override var headersMap: Map<String, String>
        get() = mutableMapOf(
            METADATA_FLAVOR_HEADER to METADATA_FLAVOR_VALUE
        ).toMap()
        set(_) {}

    companion object HeaderConstants {
        const val METADATA_FLAVOR_HEADER = "Metadata-Flavor"
        const val METADATA_FLAVOR_VALUE = "Google"
    }
}
