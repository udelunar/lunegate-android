package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.data.network.error.NetworkFailure
import com.eurekup.lunegate.domain.error.DomainFailure
import com.eurekup.lunegate.domain.model.Atmosphere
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
internal class AddAtmosphereTest {
    private val themesRepository: ThemesRepository = mock()
    private val getCurrentHouse: GetCurrentHouse = mock()
    private val getUuid: GetUuid = mock()
    private val uploadAtmosphereImage: UploadAtmosphereImage = mock()

    private val addAtmosphere: AddAtmosphere =
        AddAtmosphere(themesRepository, getCurrentHouse, getUuid, uploadAtmosphereImage)

    @DisplayName("Failure responses")
    @Nested
    inner class FailureResponses {
        @Test
        fun `should returns Failure when no Params`() {
            val expected = fakeMissingParameterFailure()

            val either = addAtmosphere()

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

            val either = addAtmosphere(fakeAtmosphere())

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

            val either = addAtmosphere(fakeAtmosphere())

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
            When calling themesRepository.addAtmosphere(
                userID = any(),
                houseId = any(),
                atmosphere = any()
            ) `it returns` Left(expected)

            val either = addAtmosphere(fakeAtmosphere())

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(Failure.GenericFailure::class.java)
            assertEquals(result.data, expected.data)
        }
    }

    @DisplayName("Failure responses for Upload Atmosphere image")
    @Nested
    inner class FailureUploadAtmosphereResponses {
        @Test
        fun `should return FirebaseFailure when themesRepository adds atmosphere with not valid id`() {
            val fakeUuid = fakeUserID()
            val fakeHouseID = fakeHouseID()
            val fakeEmptyAtmosphereId = fakeEmptyAtmosphereId()
            val expected = NetworkFailure.FirebaseFailure("atmosphereId $fakeEmptyAtmosphereId")

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling getCurrentHouse() `it returns` Right(fakeHouseID)
            When calling themesRepository.addAtmosphere(
                userID = any(),
                houseId = any(),
                atmosphere = any()
            ) `it returns` Right(fakeEmptyAtmosphereId)

            val either = addAtmosphere(fakeAtmosphere())

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(NetworkFailure.FirebaseFailure::class.java)
            assertEquals(result.data, expected.message)
        }

        @Test
        fun `should return Failure when uploadAtmosphereImage fails`() {
            val fakeUuid = fakeUserID()
            val fakeHouseID = fakeHouseID()
            val fakeAtmosphereId = fakeAtmosphereId()
            val params = fakeAtmosphere().apply {
                atmosphere.image = "content:"
            }
            val expected = fakeGenericFailure()

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling getCurrentHouse() `it returns` Right(fakeHouseID)
            When calling themesRepository.addAtmosphere(
                userID = any(),
                houseId = any(),
                atmosphere = any()
            ) `it returns` Right(fakeAtmosphereId)
            When calling uploadAtmosphereImage(any()) `it returns` Left(expected)

            val either = addAtmosphere(params)

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(Failure.GenericFailure::class.java)
            assertEquals(result.data, expected.data)
        }

        @Test
        fun `should return true when themesRepository adds atmosphere with not valid image`() {
            val fakeUuid = fakeUserID()
            val fakeHouseID = fakeHouseID()
            val fakeAtmosphereId = fakeAtmosphereId()
            val params = fakeAtmosphere().apply {
                atmosphere.image = "content:"
            }
            val imageUrl = ""
            val expected = DataFailure.UploadingImage("empty imageUrl")

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling getCurrentHouse() `it returns` Right(fakeHouseID)
            When calling themesRepository.addAtmosphere(
                userID = any(),
                houseId = any(),
                atmosphere = any()
            ) `it returns` Right(fakeAtmosphereId)
            When calling uploadAtmosphereImage(any()) `it returns` Right(imageUrl)

            val either = addAtmosphere(params)

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(DataFailure.UploadingImage::class.java)
            assertEquals(result.data, expected.message)
        }
    }

    @DisplayName("Success responses")
    @Nested
    inner class SuccessResponses {
        @Test
        fun `should return true when themesRepository adds atmosphere with not valid image`() {
            val fakeUuid = fakeUserID()
            val fakeHouseID = fakeHouseID()
            val fakeAtmosphereId = fakeAtmosphereId()
            val expected = success()

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling getCurrentHouse() `it returns` Right(fakeHouseID)
            When calling themesRepository.addAtmosphere(
                userID = any(),
                houseId = any(),
                atmosphere = any()
            ) `it returns` Right(fakeAtmosphereId)

            val either = addAtmosphere(fakeAtmosphere())

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Right::class.java)
            val result = either.r()
            assertEquals(result, expected)
        }

        @Test
        fun `should return true when uploadAtmosphereImage with not valid image`() {
            val fakeUuid = fakeUserID()
            val fakeHouseID = fakeHouseID()
            val fakeAtmosphereId = fakeAtmosphereId()
            val params = fakeAtmosphere().apply {
                atmosphere.image = "content:"
            }
            val imageUrl = "gs:"
            val expected = success()

            When calling getUuid() `it returns` Right(fakeUuid)
            When calling getCurrentHouse() `it returns` Right(fakeHouseID)
            When calling themesRepository.addAtmosphere(
                userID = any(),
                houseId = any(),
                atmosphere = any()
            ) `it returns` Right(fakeAtmosphereId)
            When calling uploadAtmosphereImage(any()) `it returns` Right(imageUrl)

            val either = addAtmosphere(params)

            assertThat(either).isNotNull
            assertThat(either).isInstanceOf(Right::class.java)
            val result = either.r()
            assertEquals(result, expected)
        }
    }

    private fun fakeAtmosphere() =
        AddAtmosphere.Params.forAtmosphere(
            atmosphere = Atmosphere(
                id = null,
                image = "",
                name = "fakeName",
                active = false,
                blinds = null,
                heating = null,
                cooler = null,
                security = null,
                days = emptyList(),
            )
        )

    private fun fakeHouseID(): HouseID = "fakeHouseID"
    private fun fakeUserID(): UserID = "fakeUserID"
    private fun fakeAtmosphereId() = "fakeAtmosphereId"
    private fun fakeEmptyAtmosphereId() = ""
    private fun fakeMissingParameterFailure() =
        DomainFailure.MissingParameter("missing atmosphere param")

    private fun fakeGenericFailure() = Failure.GenericFailure(code = "0", data = "fake error")
    private fun success() = true
}
