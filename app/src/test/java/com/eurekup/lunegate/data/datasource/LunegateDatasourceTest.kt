package com.eurekup.lunegate.data.datasource

import com.eurekup.lunegate.data.network.interceptor.HeaderInterceptor
import com.eurekup.lunegate.data.network.service.ApiService
import com.rocket.android.core.data.network.error.NetworkFailure
import com.rocket.android.core.data.network.test.mockserver.MockWebServerTest
import com.rocket.android.core.data.network.test.utils.l
import com.rocket.core.data.network.commons.di.createApiClient
import com.rocket.core.data.network.commons.interceptor.BaseHeaderInterceptor
import com.rocket.core.domain.functional.Either
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class LunegateDatasourceTest : MockWebServerTest() {
    private lateinit var sut: LunegateDatasource

    private lateinit var headerInterceptor: BaseHeaderInterceptor
    private lateinit var apiService: ApiService

    @BeforeEach
    override fun init() {
        super.init()
        initDI()
    }

    override fun configureOkHttpClient(headerInterceptor: BaseHeaderInterceptor?) {
        super.configureOkHttpClient(headerInterceptor)
        configureDatasource()
    }

    override fun configureNetworkTimeout() {
        super.configureNetworkTimeout()
        configureDatasource()
    }

    override fun configureUnknownHost() {
        super.configureUnknownHost()
        configureDatasource()
    }

    override fun configureNetworkException() {
        super.configureNetworkException()
        configureDatasource()
    }

    private fun initDI() {
        headerInterceptor = HeaderInterceptor()
        configureOkHttpClient(headerInterceptor)
        configureDatasource()
    }

    private fun configureDatasource() {
        apiService = createApiClient(
            okHttpClient = okHttpClient,
            baseUrl = baseEndpoint
        )

        sut = LunegateDatasource(
            apiService = apiService,
            crashLogger = testCoreDataNetworkProvider.crashLogger
        )
    }

    @DisplayName("Test requests with base api responses")
    @Nested
    inner class ObjectResponses {
        /*
        @Test
        fun `server response object successfully`() {
            enqueueMockResponse(200, "json/getFakesObjectResponse.json")

            val either = sut.getAll()

            assertNotNull(either)
            assertThat(either).isInstanceOf(Either.Right::class.java)
            val result = either.r()
            assertThat(result).isInstanceOf(ApiResponse.SimpleListFake::class.java)
        }

        @Test
        fun `server response empty 204 successfully`() {
            enqueueMockResponse(204, "json/emptyFakeResponse.json")

            val either = sut.saveElement(fakeApiRequestSimpleFake())

            assertNotNull(either)
            assertThat(either).isInstanceOf(Either.Right::class.java)
            val result = either.r()
            assertNull(result)
        }

        @Test
        fun `server response error with 200 with error data`() {
            enqueueMockResponse(200, "json/errorResponse.json")
            val expectedErrorCode = "ERR-001"
            val expectedErrorMessage = "Error message"

            val either = sut.getAll()

            assertNotNull(either)
            assertThat(either).isInstanceOf(Either.Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(NetworkFailure.ServerFailure::class.java)
            with(result as? NetworkFailure.ServerFailure?) {
                assertNotNull(this?.code)
                assertEquals(expectedErrorCode, this?.code)
                assertNotNull(this?.data)
                assertEquals(expectedErrorMessage, this?.data)
            }
        }

        @Test
        fun `server response error 400`() {
            enqueueMockResponse(400, "json/emptyFakeResponse.json")
            val expectedErrorCode = "400"

            val either = sut.saveElement(fakeApiRequestSimpleFake())

            assertNotNull(either)
            assertThat(either).isInstanceOf(Either.Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(NetworkFailure.ServerFailure::class.java)
            with(result as? NetworkFailure.ServerFailure?) {
                assertNotNull(this?.code)
                assertEquals(expectedErrorCode, this?.code)
            }
        }

        @Test
        fun `server response error 400 with simple error data`() {
            enqueueMockResponse(400, "json/errorResponse.json")
            val expectedErrorCode = "ERR-001"
            val expectedErrorMessage = "Error message"

            val either = sut.getAll()

            assertNotNull(either)
            assertThat(either).isInstanceOf(Either.Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(NetworkFailure.ServerFailure::class.java)
            with(result as? NetworkFailure.ServerFailure?) {
                assertNotNull(this?.code)
                assertEquals(expectedErrorCode, this?.code)
                assertEquals(expectedErrorMessage, this?.data)
            }
        }

        @Test
        fun `server response error 400 with complex error data`() {
            enqueueMockResponse(400, "json/errorComplexResponse.json")
            val expectedErrorCode = "ERR-001"
            val expectedErrorMessage = "Error message"

            val either = sut.getAll()

            assertNotNull(either)
            assertThat(either).isInstanceOf(Either.Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(NetworkFailure.ServerFailure::class.java)
            with(result as? NetworkFailure.ServerFailure?) {
                assertNotNull(this?.code)
                assertEquals(expectedErrorCode, this?.code)
                with(this?.data as ApiResponse.ApiError) {
                    assertNotNull(this)
                    assertEquals(expectedErrorMessage, this.description)
                }
            }
        }
        */
    }

    @DisplayName("Check requests network exceptions")
    @Nested
    inner class NetworkExceptions {
        @Test
        fun `fails due to NoConnectionException if no connected`() {
            configureNetworkDisconnected()

            val fakeUserId = "fakeUserId"
            val fakeCode = "fakeCode"
            val either = sut.requestForInvitation(fakeUserId, fakeCode)

            assertNotNull(either)
            assertThat(either).isInstanceOf(Either.Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(NetworkFailure.NoInternetConnection::class.java)
        }

        @Test
        fun `fails due to SocketTimeoutException if timeout`() {
            configureNetworkTimeout()

            val fakeUserId = "fakeUserId"
            val fakeCode = "fakeCode"
            val either = sut.requestForInvitation(fakeUserId, fakeCode)

            assertNotNull(either)
            assertThat(either).isInstanceOf(Either.Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(NetworkFailure.Timeout::class.java)
        }

        @Test
        fun `fails due to UnknownHostException if unknown host`() {
            configureUnknownHost()

            val fakeUserId = "fakeUserId"
            val fakeCode = "fakeCode"
            val either = sut.requestForInvitation(fakeUserId, fakeCode)

            assertNotNull(either)
            assertThat(either).isInstanceOf(Either.Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(NetworkFailure.UnknownHost::class.java)
        }

        @Test
        fun `fails due to Exception if other network exception`() {
            configureNetworkException()

            val fakeUserId = "fakeUserId"
            val fakeCode = "fakeCode"
            val httpExceptionCode = "-401"
            val either = sut.requestForInvitation(fakeUserId, fakeCode)

            assertNotNull(either)
            assertThat(either).isInstanceOf(Either.Left::class.java)
            val result = either.l()
            assertThat(result).isInstanceOf(NetworkFailure.ServerFailure::class.java)
            assertEquals(httpExceptionCode, (result as NetworkFailure.ServerFailure).code)
        }
    }
}
