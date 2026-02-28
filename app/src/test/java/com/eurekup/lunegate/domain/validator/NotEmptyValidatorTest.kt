package com.eurekup.lunegate.domain.validator

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
internal class NotEmptyValidatorTest {

    private val validator: NotEmptyValidator = NotEmptyValidator()

    @Test
    fun `should validate if text is not empty`() {
        val text = "VALID"
        assertEquals(true, validator.validate(text))
    }

    @Test
    fun `should fail validation if text is empty`() {
        val text = ""
        assertEquals(false, validator.validate(text))
    }

    @Test
    fun `should fail validation if text is null`() {
        val text = null
        assertEquals(false, validator.validate(text))
    }
}