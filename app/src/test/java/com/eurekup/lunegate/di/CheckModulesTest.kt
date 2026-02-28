package com.eurekup.lunegate.di

import android.content.Context
import android.speech.SpeechRecognizer
import com.google.android.gms.location.GeofencingClient
import com.nhaarman.mockitokotlin2.mock
import org.junit.Test
import org.junit.experimental.categories.Category
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.category.CheckModuleTest
import org.koin.test.check.checkModules

@Category(CheckModuleTest::class)
class CheckModulesTest : KoinTest {
    private var context: Context = mock()
    private val mocks = module(override = true) {
        single<GeofencingClient> { mock() }
        single<SpeechRecognizer> { mock() }
    }

    @Test
    fun checkAllModules() = checkModules {
        androidContext(context)
        modules(baseModules + mocks)
    }
}
