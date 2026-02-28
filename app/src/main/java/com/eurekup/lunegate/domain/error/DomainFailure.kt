package com.eurekup.lunegate.domain.error

import com.rocket.core.domain.error.Failure

sealed class DomainFailure(val message: String? = null) : Failure.FeatureFailure(message) {

    class MissingParameter(val msg: String?) : DomainFailure(msg)
    class NoData(val msg: String?) : DomainFailure(msg)

    // Capabilities
    object NoCapabilities : DomainFailure()

    // Houses
    object NoMoreHouses : DomainFailure()

    // Security
    object IncorrectSecurityCode : DomainFailure()
    object SameSecurityCode : DomainFailure()
}
