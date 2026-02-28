package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.HouseID
import com.eurekup.lunegate.domain.model.UserID
import com.eurekup.lunegate.domain.repository.ThemesRepository
import com.nhaarman.mockitokotlin2.mock
import com.rocket.android.core.data.network.test.utils.l
import com.rocket.android.core.data.network.test.utils.r
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import org.amshove.kluent.When
import org.amshove.kluent.`it returns`
import org.amshove.kluent.any
import org.amshove.kluent.calling
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
internal class ActivateAtmosphereTest {
    private val themesRepository: ThemesRepository = mock()
    private val getCurrentHouse: GetCurrentHouse = mock()
    private val getUuid: GetUuid = mock()

    private val activateAtmosphere: ActivateAtmosphere =
        ActivateAtmosphere(themesRepository, getCurrentHouse, getUuid)

    @DisplayName("Failure responses")
    @Nested
    inner class FailureResponses {
        @Test
        fun `should returns Failure when no Params`() {
            val expected = fakeMissingParameterFailure()
            val either = activateAtmosphere()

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

            val either = activateAtmosphere(fakeAtmosphere())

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

            val either = activateAtmosphere(fakeAtmosphere())

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(Failure.GenericFailure::class.java)
            assertEquals(result.data, expected.data)
        }

        @Test
        fun `should return Failure when themesRepository returns Failure`() {
            val fakeUuid = fakeUserID()
            val fakeHouseID = fakeHouseID()
            val expected = fakeGenericFailure()

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling getCurrentHouse() `it returns` Right(fakeHouseID)
            When calling themesRepository.selectAtmosphere(
                userID = any(),
                houseId = any(),
                atmosphereId = any(),
                active = any()
            ) `it returns` Left(expected)

            val either = activateAtmosphere(fakeAtmosphere())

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
        fun `should return Boolean when themesRepository returns success`() {
            val fakeUuid = fakeUserID()
            val fakeHouseID = fakeHouseID()
            val expected = success()

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling getCurrentHouse() `it returns` Right(fakeHouseID)
            When calling themesRepository.selectAtmosphere(
                userID = any(),
                houseId = any(),
                atmosphereId = any(),
                active = any()
            ) `it returns` Right(expected)

            val either = activateAtmosphere(fakeAtmosphere())

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Right::class.java)
            val result = either.r()
            assertEquals(result, expected)
        }
    }

    private fun fakeAtmosphere() =
        ActivateAtmosphere.Params.forAtmosphere(atmosphereId = "", active = true)

    private fun fakeHouseID(): HouseID = "fakeHouseID"
    private fun fakeUserID(): UserID = "fakeUserID"
    private fun fakeMissingParameterFailure() =
        DomainFailure.MissingParameter("missing atmosphere param")

    private fun fakeGenericFailure() = Failure.GenericFailure(code = "0", data = "fake error")
    private fun success() = true
}
