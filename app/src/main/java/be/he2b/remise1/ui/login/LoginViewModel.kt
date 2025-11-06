package be.he2b.remise1.ui.login
import android.util.Patterns
import androidx.lifecycle.ViewModel
import be.he2b.remise1.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
class LoginViewModel : ViewModel() {


    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _uiState.update { current ->
            current.copy(
                email = newEmail,
                emailError = null,
                isValid = false,
            )
        }
    }

    fun onLoginClicked() {
        val email = _uiState.value.email
        val isValid = isValidEmail(email)

        _uiState.update { current ->
            if (isValid) {
                current.copy(
                    emailError = null,
                    isValid = true
                )
            } else {
                current.copy(
                    emailError = R.string.email_error.toString(),
                    isValid = false
                )
            }
        }
    }


    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}