package com.eurekup.lunegate.domain.validator

class NotEmptyValidator : Validator<String>() {
    override fun validate(data: String?) = !data.isNullOrEmpty()
}
