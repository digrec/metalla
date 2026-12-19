package com.digrec.metalla.features.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.digrec.metalla.core.ui.theme.MetallaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsContentTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun displaysAppVersionFromUiState() {
        composeTestRule.setContent {
            MetallaTheme {
                SettingsContent(
                    uiState = SettingsUiState(appVersion = "v0.1-debug+1"),
                    onAction = {},
                )
            }
        }

        composeTestRule.onNodeWithText("v0.1-debug+1").assertIsDisplayed()
    }
}
