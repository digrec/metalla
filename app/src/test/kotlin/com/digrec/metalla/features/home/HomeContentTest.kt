package com.digrec.metalla.features.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.digrec.metalla.core.ui.theme.MetallaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeContentTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun displaysTitleFromUiState() {
        composeTestRule.setContent {
            MetallaTheme {
                HomeContent(
                    uiState = HomeUiState(title = "Portfolio Overview"),
                    onAction = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Portfolio Overview").assertIsDisplayed()
    }
}
