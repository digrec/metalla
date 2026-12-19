package com.digrec.metalla.features.dashboard

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.digrec.metalla.core.ui.theme.MetallaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DashboardContentTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun displaysTitleFromUiState() {
        composeTestRule.setContent {
            MetallaTheme {
                DashboardContent(
                    uiState = DashboardUiState(title = "Market Dashboard"),
                    onAction = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Market Dashboard").assertIsDisplayed()
    }
}
