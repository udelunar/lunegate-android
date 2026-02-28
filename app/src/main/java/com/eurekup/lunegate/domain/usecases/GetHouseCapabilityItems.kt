package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Capability
import com.eurekup.lunegate.domain.model.CapabilityItem
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge

class GetHouseCapabilityItems(
    private val getHouseEnabledCapabilities: GetHouseEnabledCapabilities,
    private val getHouseEnabledCapabilitiesStream: GetHouseEnabledCapabilitiesStream,
    private val getHouseHeating: GetHouseHeatingStream,
    private val getHouseCooler: GetHouseCoolerStream,
    private val getHouseBlinds: GetHouseBlindsStream,
    private val getHouseSecurity: GetHouseSecurityStream
) : BaseFlowUseCase<List<CapabilityItem>?, None>() {

    @ExperimentalCoroutinesApi
    override fun run(params: None?): Flow<Either<Failure, List<CapabilityItem>?>> {
        return capabilitiesList()
    }

    @Suppress("SpreadOperator")
    @ExperimentalCoroutinesApi
    private fun capabilitiesList(): Flow<Either<Failure, List<CapabilityItem>?>> {
        val enabledCapabilities = getHouseEnabledCapabilities().fold(
            { emptyList() },
            { it ?: emptyList() }
        )

        val enabled = mutableListOf<Flow<CapabilityItem?>>().apply {
            if (enabledCapabilities.contains(Capability.HEATING)) add(getHeating())
            if (enabledCapabilities.contains(Capability.COOLER)) add(getCooler())
            if (enabledCapabilities.contains(Capability.BLIND)) add(getBlinds())
            if (enabledCapabilities.contains(Capability.SECURE)) add(getSecurity())
        }

        return merge(*enabled.toTypedArray()).run {
            val capabilityItems = mutableMapOf<Capability, CapabilityItem>()
            map { capability ->
                Right(
                    capability?.let {
                        capabilityItems.apply {
                            if (it.capability != Capability.NONE) put(
                                it.capability,
                                it
                            )
                        }.run {
                            values.toList()
                        }
                    }
                )
            }
        }
    }

    @Suppress("SpreadOperator")
    @ExperimentalCoroutinesApi
    private fun capabilitiesStream(): Flow<Either<Failure, List<CapabilityItem>?>> {
        return getHouseEnabledCapabilitiesStream().map { either ->
            either.fold(
                { emptyList() },
                {
                    it?.let { enabledCapabilities ->
                        mutableListOf<Flow<CapabilityItem?>>().apply {
                            if (enabledCapabilities.contains(Capability.HEATING)) add(getHeating())
                            if (enabledCapabilities.contains(Capability.COOLER)) add(getCooler())
                            if (enabledCapabilities.contains(Capability.BLIND)) add(getBlinds())
                            if (enabledCapabilities.contains(Capability.SECURE)) add(getSecurity())
                        }
                    }
                }
            )
        }.map {
            val capabilityItems = mutableMapOf<Capability, CapabilityItem>()
            it?.let { enabled ->
                merge(*enabled.toTypedArray()).run {
                    map { capability ->
                        capability?.let {
                            capabilityItems.apply {
                                if (it.capability != Capability.NONE) put(
                                    it.capability,
                                    it
                                )
                            }
                        }
                    }
                }
            } ?: DomainFailure.NoData("")

            Right(capabilityItems.values.toList())
        }
    }

    private fun getHeating(): Flow<CapabilityItem?> =
        getHouseHeating().map { either ->
            either.fold(
                { null },
                {
                    CapabilityItem(
                        capability = Capability.HEATING,
                        active = it?.active
                    )
                }
            )
        }

    private fun getCooler(): Flow<CapabilityItem?> =
        getHouseCooler().map { either ->
            either.fold(
                { null },
                {
                    CapabilityItem(
                        capability = Capability.COOLER,
                        active = it?.active
                    )
                }
            )
        }

    private fun getBlinds(): Flow<CapabilityItem?> =
        getHouseBlinds().map { either ->
            either.fold(
                { null },
                {
                    CapabilityItem(
                        capability = Capability.BLIND,
                        status = it?.all
                    )
                }
            )
        }

    private fun getSecurity(): Flow<CapabilityItem?> =
        getHouseSecurity().map { either ->
            either.fold(
                { null },
                {
                    CapabilityItem(
                        capability = Capability.SECURE,
                        active = it?.active
                    )
                }
            )
        }
}
