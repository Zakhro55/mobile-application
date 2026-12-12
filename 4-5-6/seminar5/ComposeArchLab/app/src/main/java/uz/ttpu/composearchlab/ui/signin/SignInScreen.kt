package uz.ttpu.composearchlab.ui.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SignInRoute() {
    val viewModel: SignInViewModel = viewModel()
    val uiState = viewModel.uiState.value
    val snackbarHostState = remember { SnackbarHostState() }

    // Task 8 bug: after rotation the same Snackbar appeared again. The ViewModel
    // survived the rotation and still held the Error state, and the recreated
    // composition ran this LaunchedEffect again for that state.
    // Task 9 fix: "the Snackbar was shown" is an event too, so we report it with
    // onErrorShown() and the ViewModel resets Error to SignedOut (shown exactly once).
    LaunchedEffect(uiState) {
        if (uiState is SignInUiState.Error) {
            snackbarHostState.showSnackbar(uiState.message)
            viewModel.onErrorShown()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        SignInScreen(uiState, viewModel::onSignIn, Modifier.padding(innerPadding))
    }
}

@Composable
fun SignInScreen(
    uiState: SignInUiState,
    onSignIn: (email: String, password: String) -> Unit,
    modifier: Modifier = Modifier
) {
    // The typed text is UI-element state, so the screen keeps it itself.
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (uiState) {
            is SignInUiState.SignedIn -> Text("Welcome, ${uiState.email}")

            SignInUiState.InProgress -> {
                SignInForm(email, { email = it }, password, { password = it }, false) {
                    onSignIn(email, password)
                }
                CircularProgressIndicator()
            }

            SignInUiState.SignedOut, is SignInUiState.Error ->
                SignInForm(email, { email = it }, password, { password = it }, true) {
                    onSignIn(email, password)
                }
        }
    }
}

@Composable
private fun SignInForm(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    enabled: Boolean,
    onSignInClick: () -> Unit
) {
    OutlinedTextField(value = email, onValueChange = onEmailChange, label = { Text("Email") })
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text("Password") },
        visualTransformation = PasswordVisualTransformation()
    )
    Button(onClick = onSignInClick, enabled = enabled) {
        Text("Sign in")
    }
}

@Preview(showBackground = true)
@Composable
fun SignInSignedOutPreview() {
    SignInScreen(SignInUiState.SignedOut, { _, _ -> })
}

@Preview(showBackground = true)
@Composable
fun SignInInProgressPreview() {
    SignInScreen(SignInUiState.InProgress, { _, _ -> })
}

@Preview(showBackground = true)
@Composable
fun SignInErrorPreview() {
    SignInScreen(SignInUiState.Error("Wrong email or password"), { _, _ -> })
}

@Preview(showBackground = true)
@Composable
fun SignInSignedInPreview() {
    SignInScreen(SignInUiState.SignedIn("student@ttpu.uz"), { _, _ -> })
}
