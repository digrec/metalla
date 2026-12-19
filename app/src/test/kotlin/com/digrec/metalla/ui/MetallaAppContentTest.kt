package com.digrec.metalla.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.digrec.metalla.core.ui.theme.MetallaTheme
import com.digrec.metalla.ui.navigation.MetallaDestination
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MetallaAppContentTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun displaysFallbackTitleAndSlotContentWhenDestinationIsNull() {
        composeTestRule.setContent {
            MetallaTheme {
                MetallaAppContent(
                    currentDestination = null,
                    onNavigate = {},
                ) {
                    Text(text = "Slot Body")
                }
            }
        }

        composeTestRule.onNodeWithText("Metalla").assertIsDisplayed()
        composeTestRule.onNodeWithText("Slot Body").assertIsDisplayed()
        composeTestRule.onNode(navItem("Home")).assertIsDisplayed().assertIsNotSelected()
        composeTestRule.onNode(navItem("Dashboard")).assertIsDisplayed().assertIsNotSelected()
        composeTestRule.onNode(navItem("Settings")).assertIsDisplayed().assertIsNotSelected()
    }

    @Test
    fun clickingNavigationItemsDispatchesExpectedDestinations() {
        val navigated = mutableListOf<MetallaDestination>()

        composeTestRule.setContent {
            MetallaTheme {
                MetallaAppContent(
                    currentDestination = null,
                    onNavigate = { navigated += it },
                ) {}
            }
        }

        composeTestRule.onNode(navItem("Dashboard")).performClick()
        composeTestRule.onNode(navItem("Settings")).performClick()
        composeTestRule.onNode(navItem("Home")).performClick()

        assertEquals(
            listOf(
                MetallaDestination.Dashboard,
                MetallaDestination.Settings,
                MetallaDestination.Home,
            ),
            navigated,
        )
    }

    @Test
    fun updatesSelectionAndRenderedScreenWhenSwitchingTabs() {
        composeTestRule.setContent {
            MetallaTheme {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()

                MetallaAppContent(
                    currentDestination = backStackEntry?.destination,
                    onNavigate = { navController.navigate(it) },
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = MetallaDestination.Home,
                        modifier = Modifier.padding(innerPadding),
                    ) {
                        composable<MetallaDestination.Home> { Text("Home Body") }
                        composable<MetallaDestination.Dashboard> { Text("Dashboard Body") }
                        composable<MetallaDestination.Settings> { Text("Settings Body") }
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("Metalla").assertDoesNotExist()
        composeTestRule.onNode(topBarTitle("Home")).assertIsDisplayed()
        composeTestRule.onNodeWithText("Home Body").assertIsDisplayed()
        composeTestRule.onNode(navItem("Home")).assertIsSelected()
        composeTestRule.onNode(navItem("Dashboard")).assertIsNotSelected()
        composeTestRule.onNode(navItem("Settings")).assertIsNotSelected()

        composeTestRule.onNode(navItem("Dashboard")).performClick()
        composeTestRule.onNode(topBarTitle("Dashboard")).assertIsDisplayed()
        composeTestRule.onNodeWithText("Dashboard Body").assertIsDisplayed()
        composeTestRule.onNode(navItem("Dashboard")).assertIsSelected()
        composeTestRule.onNode(navItem("Home")).assertIsNotSelected()

        composeTestRule.onNode(navItem("Settings")).performClick()
        composeTestRule.onNode(topBarTitle("Settings")).assertIsDisplayed()
        composeTestRule.onNodeWithText("Settings Body").assertIsDisplayed()
        composeTestRule.onNode(navItem("Settings")).assertIsSelected()
        composeTestRule.onNode(navItem("Dashboard")).assertIsNotSelected()
    }

    private fun navItem(label: String) = hasText(label) and hasClickAction()

    private fun topBarTitle(label: String) = hasText(label) and !hasClickAction()
}
