package com.eurekup.lunegate.domain.usecases

import kotlin.time.Duration
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.test.runBlockingTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
internal class DoWaitTest {
    private val doWait: DoWait = DoWait()

    @ExperimentalTime
    @DisplayName("Success")
    @Nested
    inner class Success {
        @Test
        fun `should wait default time (3s)`() = runBlockingTest {
            val startTime = System.currentTimeMillis()
            doWait()
            val stopTime = System.currentTimeMillis()
            assertEquals(Duration.seconds(DoWait.DEFAULT_TIME).inWholeSeconds,
                Duration.milliseconds(stopTime - startTime).inWholeSeconds)
        }

        @Test
        fun `should wait param time (in sec)`() = runBlockingTest {
            val waitTime = 1L
            val startTime = System.currentTimeMillis()
            doWait(DoWait.Params.forTime(waitTime))
            val stopTime = System.currentTimeMillis()
            assertEquals(Duration.seconds(waitTime).inWholeSeconds,
                Duration.milliseconds(stopTime - startTime).inWholeSeconds)
        }
    }
}