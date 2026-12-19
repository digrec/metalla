package com.digrec.metalla.di

import org.junit.Test
import org.koin.android.test.verify.androidVerify
import org.koin.core.annotation.KoinExperimentalAPI

class KoinModulesTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `verify Koin dependency graph`() {
        appModule.androidVerify()
    }
}
