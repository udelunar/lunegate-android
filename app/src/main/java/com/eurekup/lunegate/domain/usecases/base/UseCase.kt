package com.eurekup.lunegate.domain.usecases.base

import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.usecase.UseCase
import com.rocket.core.domain.usecase.UseCaseFlow
import com.rocket.core.domain.usecase.UseCaseSuspend

abstract class BaseUseCase<out Type, in Params> :
    UseCase<Either<Failure, Type>, Params>()

abstract class BaseFlowUseCase<out Type, in Params> :
    UseCaseFlow<Either<Failure, Type>, Params>()

abstract class BaseSuspendUseCase<out Type, in Params> :
    UseCaseSuspend<Either<Failure, Type>, Params>()

object None
