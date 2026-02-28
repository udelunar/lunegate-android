package com.eurekup.lunegate.domain.validator

class LengthValidator(val min: Int, val max: Int = Int.MAX_VALUE) : Validator<String>() {
    override fun validate(data: String?): Boolean {
        val length = data?.length ?: 0
        return when {
            min < max -> length in min..max
            min == max -> length == min
            else -> false
        }

    }
}
