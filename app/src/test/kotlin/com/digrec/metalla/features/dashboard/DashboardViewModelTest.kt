package com.digrec.metalla.features.dashboard

import app.cash.turbine.test
import com.digrec.metalla.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Created by Dejan Igrec */
class DashboardViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setUp() {
        viewModel = DashboardViewModel(mainDispatcherRule.dispatcherProvider)
    }

    @Test
    fun `uiState should initially have Dashboard Screen title`() = runTest {
        viewModel.uiState.test {
            assertEquals(DashboardUiState(title = "Dashboard Screen"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
