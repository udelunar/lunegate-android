package com.eurekup.lunegate.domain.usecases.base

import com.rocket.core.domain.functional.Either

suspend inline fun <L, R, C> Either<L, R>.folds(
    ifLeft: suspend (L) -> C,
    ifRight: suspend (R) -> C
): C = when (this) {
    is Either.Left -> ifLeft(l)
    is Either.Right -> ifRight(r)
}

suspend inline fun <L, R, C> Either<L, R>.maps(f: suspend (R) -> C): Either<L, C> =
    folds({ Either.Left(it) }, { Either.Right(f(it)) })

suspend inline fun <L, R, C> Either<L, R>.mapLefts(f: suspend (L) -> C): Either<C, R> =
    folds({ Either.Left(f(it)) }, { Either.Right(it) })