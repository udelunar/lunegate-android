package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.data.nfc.NfcWrapper
import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.eurekup.lunegate.domain.usecases.base.None
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either

class ReadNfcCode(
    private val nfcWrapper: NfcWrapper
) : BaseUseCase<String, None>() {

    override fun run(params: None?): Either<Failure, String> = nfcWrapper.readCode()
}
