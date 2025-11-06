package be.he2b.remise1.ui.login

import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner


@RunWith(RobolectricTestRunner::class)
class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        viewModel = LoginViewModel()
    }

    @Test
    fun validEmail_shouldSetIsValidTrue() {
        viewModel.onEmailChange("63009@he2b.be")

        viewModel.onLoginClicked()

        val state = viewModel.uiState.value
        Assert.assertTrue(state.isValid)
        Assert.assertNull(state.emailError)
    }

    @Test
    fun invalidEmail_shouldShowError() {
        viewModel.onEmailChange("grgrgzgzgr")

        viewModel.onLoginClicked()

        val state = viewModel.uiState.value
        Assert.assertFalse(state.isValid)
        Assert.assertNotNull(state.emailError)
    }
}