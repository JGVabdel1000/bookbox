package be.he2b.remise1.ui.login

data class LoginUiState(
    val email: String = "",
    val emailError: String? = null,
    val isValid: Boolean = false,
)