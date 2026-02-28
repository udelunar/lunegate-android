package com.eurekup.lunegate.domain.validator

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
internal class LengthValidatorTest {

    private lateinit var validator: LengthValidator

    @Test
    fun `should validate if text is between min and default max length`() {
        val text = "VALID"
        validator = LengthValidator(min = 2)
        assertEquals(true, validator.validate(text))
    }

    @Test
    fun `should validate if text is between min and specific max length`() {
        val text = "VALID"
        validator = LengthValidator(min = 2, max = 5)
        assertEquals(true, validator.validate(text))
    }

    @Test
    fun `should validate if text is exactly min and max length`() {
        val text = "VALID"
        validator = LengthValidator(min = 5, max = 5)
        assertEquals(true, validator.validate(text))
    }

    @Test
    fun `should fail validation if text is less than min length`() {
        val text = "N"
        validator = LengthValidator(min = 2)
        assertEquals(false, validator.validate(text))
    }

    @Test
    fun `should fail validation if text is not between min and default max length`() {
        val text = "NOT VALID"
        validator = LengthValidator(min = 2, max = 5)
        assertEquals(false, validator.validate(text))
    }

    @Test
    fun `should fail validation if min is bigger than max length`() {
        val text = "ANY"
        validator = LengthValidator(min = 5, max = 2)
        assertEquals(false, validator.validate(text))
    }
}