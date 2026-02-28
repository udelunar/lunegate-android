package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.SecurityRepository
import com.nhaarman.mockitokotlin2.mock
import com.rocket.android.core.data.network.test.utils.l
import com.rocket.android.core.data.network.test.utils.r
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import org.amshove.kluent.When
import org.amshove.kluent.`it returns`
import org.amshove.kluent.calling
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
internal class ChangeSecurityCodeTest {
    private val securityRepository: SecurityRepository = mock()
    private val getUuid: GetUuid = mock()
    private val getCurrentHouse: GetCurrentHouse = mock()

    private val changeSecurityCode: ChangeSecurityCode =
        ChangeSecurityCode(securityRepository, getUuid, getCurrentHouse)

    @DisplayName("Failure responses")
    @Nested
    inner class FailureResponses {
        @Test
        fun `should returns Failure when no Params`() {
            val expected = fakeMissingParameterFailure()

            val either = changeSecurityCode()

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(DomainFailure.MissingParameter::class.java)
            assertEquals(result.data, expected.message)
        }

        @Test
        fun `should return Failure when getUserId returns Failure`() {
            val expected = fakeGenericFailure()

            When calling getUuid() `it returns` Left(expected)

            val either = changeSecurityCode(fakeCode())

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(Failure.GenericFailure::class.java)
            assertEquals(result.data, expected.data)
        }

        @Test
        fun `should return Failure when getCurrentHouseId returns Failure`() {
            val fakeUuid = fakeUserID()
            val expected = fakeGenericFailure()

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling getCurrentHouse() `it returns` Left(expected)

            val either = changeSecurityCode(fakeCode())

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(Failure.GenericFailure::class.java)
            assertEquals(result.data, expected.data)
        }


    }

    @DisplayName("Success responses")
    @Nested
    inner class SuccessResponses {
        @Test
        fun `should return true when securityRepository saves security code`() {
            val fakeCode = fakeCode()
            val fakeUuid = fakeUserID()
            val fakeHouseId = fakeHouseId()
            val expected = success()

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling getCurrentHouse() `it returns` Right(fakeHouseId)
            When calling securityRepository.updateSecurityCode(
                fakeUuid,
                fakeHouseId,
                fakeCode.oldCode,
                fakeCode.newCode
            ) `it returns` Right(expected)

            val either = changeSecurityCode(fakeCode)

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Right::class.java)
            val result = either.r()
            assertEquals(result, expected)
        }
    }

    private fun fakeCode() = ChangeSecurityCode.Params.forCode("fakeOldCode", "fakeNewCode")
    private fun fakeUserID(): UserID = "fakeUserID"
    private fun fakeHouseId(): HouseID = "fakeHouseId"
    private fun fakeMissingParameterFailure() =
        DomainFailure.MissingParameter("turn off code")

    private fun fakeGenericFailure() = Failure.GenericFailure(code = "0", data = "fake error")
    private fun success() = true
}