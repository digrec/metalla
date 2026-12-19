package com.digrec.metalla.features.home

import app.cash.turbine.test
import com.digrec.metalla.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Created by Dejan Igrec */
class HomeViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        viewModel = HomeViewModel(mainDispatcherRule.dispatcherProvider)
    }

    @Test
    fun `uiState should initially have Home Screen title`() = runTest {
        viewModel.uiState.test {
            assertEquals(HomeUiState(title = "Home Screen"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
