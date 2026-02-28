package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.data.audio.VoiceActionManager
import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.VoiceActionType
import com.eurekup.lunegate.domain.model.VoiceRecognizeStatus
import com.eurekup.lunegate.domain.usecases.base.BaseFlowUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class VoiceActionRecognize(
    private val voiceActionManager: VoiceActionManager
) : BaseFlowUseCase<VoiceRecognizeStatus, VoiceActionRecognize.Params>() {

    override fun run(params: Params?): Flow<Either<Failure, VoiceRecognizeStatus>> {
        return when (params) {
            is Params -> {
                voiceActionManager.recognizeAndPersistVoiceAction(params.voiceAction)
            }
            else -> {
                flow { Left(DomainFailure.MissingParameter("missing voiceAction param")) }
            }
        }
    }

    class Params private constructor(val voiceAction: VoiceActionType) {
        companion object {
            fun forAction(voiceAction: VoiceActionType): Params {
                return Params(voiceAction)
            }
        }
    }
}
