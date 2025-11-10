package be.he2b.remise1.ui.login

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import be.he2b.remise1.util.TestTags
import be.he2b.remise1.R
import be.he2b.remise1.ui.theme.Remise1Theme


@Composable
fun LoginScreen(
    onLoginSuccess: ()-> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    if (uiState.isValid) onLoginSuccess()

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextField(
                value = uiState.email,
                onValueChange = { viewModel.onEmailChange(it) },
                label = { Text(stringResource(R.string.email_label)) },
                isError = uiState.emailError != null,
                singleLine = true,
                modifier = Modifier.testTag(TestTags.EMAIL_FIELD),
            )

            if (uiState.emailError != null) {
                Text(
                    text = stringResource(R.string.email_error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .testTag(TestTags.ERROR_FIELD)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.onLoginClicked() },
                modifier = Modifier.testTag(TestTags.LOGIN_BUTTON),
            ) {
                Text(stringResource(R.string.login_button))
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    Remise1Theme {
        LoginScreen(
            onLoginSuccess = {}
        )
    }
}