package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.UserID
import com.nhaarman.mockitokotlin2.any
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
internal class ChangeCurrentHouseTest {
    private val getUuid: GetUuid = mock()
    private val saveUserSession: SaveUserSession = mock()
    private val checkUserSession: CheckUserSession = mock()

    private val changeCurrentHouse: ChangeCurrentHouse =
        ChangeCurrentHouse(getUuid, saveUserSession, checkUserSession)

    @DisplayName("Failure responses")
    @Nested
    inner class FailureResponses {
        @Test
        fun `should returns Failure when no Params`() {
            val expected = fakeMissingParameterFailure()

            val either = changeCurrentHouse()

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

            val either = changeCurrentHouse(fakeParamHouseID())

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(Failure.GenericFailure::class.java)
            assertEquals(result.data, expected.data)
        }

        @Test
        fun `should return Failure when saveUserSession returns Failure`() {
            val fakeUuid = fakeUserID()
            val expected = fakeGenericFailure()

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling saveUserSession(any()) `it returns` Left(expected)

            val either = changeCurrentHouse(fakeParamHouseID())

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(Failure.GenericFailure::class.java)
            assertEquals(result.data, expected.data)
        }

        @Test
        fun `should return Failure when checkUserSession returns Failure`() {
            val fakeUuid = fakeUserID()
            val fakeSaved = success()
            val expected = fakeGenericFailure()

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling saveUserSession(any()) `it returns` Right(fakeSaved)
            When calling checkUserSession() `it returns` Left(expected)

            val either = changeCurrentHouse(fakeParamHouseID())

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
        fun `should return true when themesRepository adds atmosphere with not valid image`() {
            val fakeUuid = fakeUserID()
            val fakeSaved = success()
            val expected = success()

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling saveUserSession() `it returns` Right(fakeSaved)
            When calling checkUserSession() `it returns` Right(expected)

            val either = changeCurrentHouse(fakeParamHouseID())

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Right::class.java)
            val result = either.r()
            assertEquals(result, expected)
        }
    }

    private fun fakeParamHouseID() = ChangeCurrentHouse.Params.forHouse("fakeHouseID")
    private fun fakeUserID(): UserID = "fakeUserID"
    private fun fakeMissingParameterFailure() =
        DomainFailure.MissingParameter("missing houseId param")

    private fun fakeGenericFailure() = Failure.GenericFailure(code = "0", data = "fake error")
    private fun success() = true
}