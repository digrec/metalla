package com.digrec.metalla.features.settings

import app.cash.turbine.test
import com.digrec.metalla.BuildConfig
import com.digrec.metalla.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Created by Dejan Igrec */
class SettingsViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        viewModel = SettingsViewModel(mainDispatcherRule.dispatcherProvider)
    }

    @Test
    fun `uiState should initially have appVersion matching BuildConfig`() = runTest {
        viewModel.uiState.test {
            assertEquals(
                SettingsUiState(
                    appVersion = "v${BuildConfig.VERSION_NAME}+${BuildConfig.VERSION_CODE}",
                ),
                awaitItem(),
            )
            cancelAndIgnoreRemainingEvents()
        }
    }
}
