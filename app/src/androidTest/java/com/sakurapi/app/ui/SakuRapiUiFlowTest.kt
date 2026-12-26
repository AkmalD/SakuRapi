package com.sakurapi.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sakurapi.app.ui.screens.beranda.BerandaScreen
import com.sakurapi.app.ui.screens.beranda.BerandaUiState
import com.sakurapi.app.ui.theme.SakuRapiTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SakuRapiUiFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun berandaScreen_displaysHeroBudgetAndOpensBudgetDialogCallback() {
        var budgetDialogOpened = false

        composeRule.setContent {
            SakuRapiTheme(darkTheme = false) {
                BerandaScreen(
                    uiState = BerandaUiState(
                        monthLabel = "Desember 2026",
                        budgetLimit = 7_500_000L,
                        hasBudgetSet = true,
                        totalIncome = 12_500_000L,
                        totalExpense = 4_350_000L,
                        remainingBudget = 3_150_000L,
                        usedPercentage = 58,
                        progressFraction = 0.58f,
                    ),
                    isDarkMode = false,
                    onToggleTheme = {},
                    onNavigateToTab = {},
                    onNavigateToCatat = {},
                    onNavigateToLaporan = {},
                    onOpenBudgetDialog = { budgetDialogOpened = true },
                    onCloseBudgetDialog = {},
                    onBudgetInputChange = {},
                    onSaveBudget = {},
                )
            }
        }

        composeRule.onNodeWithText("SakuRapi").assertIsDisplayed()
        composeRule.onNodeWithText("Rp 3.150.000").assertIsDisplayed()
        composeRule.onNodeWithText("58% terpakai").assertIsDisplayed()
        composeRule.onNodeWithText("Rp 12.500.000").assertIsDisplayed()
        composeRule.onNodeWithText("Rp 4.350.000").assertIsDisplayed()

        composeRule.onNodeWithText("Rp 3.150.000").performClick()
        assertTrue(budgetDialogOpened)
    }
}
