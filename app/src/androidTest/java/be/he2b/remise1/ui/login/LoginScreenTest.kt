package be.he2b.remise1.ui.login

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import be.he2b.remise1.util.TestTags
import be.he2b.remise1.ui.navigation.AppNavHost
import org.junit.Rule
import org.junit.Test


class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun enteringInvalidEmail_showsErrorMessage() {
        composeTestRule.setContent {
            LoginScreen(onLoginSuccess = {}, viewModel = LoginViewModel())
        }

        composeTestRule.onNodeWithTag(TestTags.EMAIL_FIELD).performTextInput("fefefefef")
        composeTestRule.onNodeWithTag(TestTags.LOGIN_BUTTON).performClick()

        composeTestRule.onNodeWithTag(TestTags.ERROR_FIELD).assertIsDisplayed()
    }


    @Test
    fun enteringValidEmail_navigatesToMainScreen() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            AppNavHost(navController = navController)
        }
        composeTestRule.onNodeWithTag(TestTags.EMAIL_FIELD).performTextInput("63009@he2b.be")
        composeTestRule.onNodeWithTag(TestTags.LOGIN_BUTTON).performClick()

        composeTestRule.onNodeWithTag(TestTags.HE2B_LOGO).assertIsDisplayed()
    }
}