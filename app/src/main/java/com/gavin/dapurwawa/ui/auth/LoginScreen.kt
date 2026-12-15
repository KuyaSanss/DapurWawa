package com.gavin.dapurwawa.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gavin.dapurwawa.ui.account.accountFieldColors
import com.gavin.dapurwawa.ui.components.PillButton
import com.gavin.dapurwawa.ui.discover.DiscoverColors
import com.gavin.dapurwawa.ui.theme.DapurWawaTheme
import androidx.compose.ui.tooling.preview.Preview

/** Stateful: ambil form dari ViewModel, lalu teruskan ke [LoginContent]. */
@Composable
fun LoginScreen(
    onSignedIn: () -> Unit,
    onGuest: () -> Unit,
    showGuestOption: Boolean = true,
    viewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory),
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    LoginContent(
        form = form,
        showGuestOption = showGuestOption,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onToggleMode = viewModel::toggleMode,
        onSubmit = { if (viewModel.submit()) onSignedIn() },
        onGuest = {
            viewModel.continueAsGuest()
            onGuest()
        },
    )
}

/** Stateless: hanya menggambar halaman Login / Create account dari [form]. Dipakai juga oleh Preview. */
@Composable
fun LoginContent(
    form: LoginFormState,
    showGuestOption: Boolean,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onToggleMode: () -> Unit,
    onSubmit: () -> Unit,
    onGuest: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var showPassword by rememberSaveable { mutableStateOf(false) }

    fun submit() {
        focusManager.clearFocus()
        onSubmit()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DiscoverColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DiscoverColors.AccentSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = DiscoverColors.Accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.size(10.dp))
            Text("Dapur Wawa", color = DiscoverColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(36.dp))
        Text(
            text = if (form.isSignUp) "Create your\naccount" else "Welcome\nback",
            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Bold,
            color = DiscoverColors.Ink,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (form.isSignUp) "Save favorite recipes, upload your own, and track the tools in your kos."
            else "Sign in to see your favorites, recipes and cooking tools.",
            fontSize = 14.sp,
            color = DiscoverColors.InkMuted,
        )

        Spacer(Modifier.height(28.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (form.isSignUp) {
                OutlinedTextField(
                    value = form.name,
                    onValueChange = onNameChange,
                    label = { Text("Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = accountFieldColors(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            OutlinedTextField(
                value = form.email,
                onValueChange = onEmailChange,
                label = { Text("Email") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = accountFieldColors(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = form.password,
                onValueChange = onPasswordChange,
                label = { Text("Password") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = accountFieldColors(),
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showPassword) "Hide password" else "Show password",
                            tint = DiscoverColors.InkMuted,
                        )
                    }
                },
                supportingText = if (form.isSignUp) {
                    { Text("At least 6 characters") }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        form.error?.let {
            Text(
                text = it,
                color = DiscoverColors.Missing,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 10.dp),
            )
        }

        Spacer(Modifier.height(20.dp))
        PillButton(
            text = if (form.isSignUp) "Create account" else "Sign in",
            onClick = { submit() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = if (form.isSignUp) "Already have an account? " else "Don't have an account? ",
                fontSize = 13.sp,
                color = DiscoverColors.InkMuted,
            )
            Text(
                text = if (form.isSignUp) "Sign in" else "Create one",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = DiscoverColors.Accent,
                modifier = Modifier.clickable(onClick = onToggleMode),
            )
        }

        if (showGuestOption) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HorizontalDivider(Modifier.weight(1f), color = DiscoverColors.Line)
                Text("or", fontSize = 12.sp, color = DiscoverColors.InkMuted, modifier = Modifier.padding(horizontal = 12.dp))
                HorizontalDivider(Modifier.weight(1f), color = DiscoverColors.Line)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DiscoverColors.Surface)
                    .border(1.dp, DiscoverColors.Line, RoundedCornerShape(14.dp))
                    .clickable(onClick = onGuest)
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Continue as guest", color = DiscoverColors.Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("Browse recipes without an account", color = DiscoverColors.InkMuted, fontSize = 12.sp)
            }
        }
    }
}


// Preview: buka panel Split / Design di Android Studio. Klik bagian mana pun untuk lompat ke kodenya.

@Preview(name = "Login - Sign in", showBackground = true, heightDp = 850)
@Composable
private fun LoginSignInPreview() {
    DapurWawaTheme {
        LoginContent(
            form = LoginFormState(email = "dava@example.com"),
            showGuestOption = true,
            onNameChange = {}, onEmailChange = {}, onPasswordChange = {},
            onToggleMode = {}, onSubmit = {}, onGuest = {},
        )
    }
}

@Preview(name = "Login - Create account (error)", showBackground = true, heightDp = 850)
@Composable
private fun LoginSignUpPreview() {
    DapurWawaTheme {
        LoginContent(
            form = LoginFormState(
                isSignUp = true,
                name = "Dava",
                email = "dava@example.com",
                password = "abc",
                error = "Password must be at least 6 characters.",
            ),
            showGuestOption = true,
            onNameChange = {}, onEmailChange = {}, onPasswordChange = {},
            onToggleMode = {}, onSubmit = {}, onGuest = {},
        )
    }
}

@Preview(name = "Login - opened from guest", showBackground = true, heightDp = 700)
@Composable
private fun LoginFromGuestPreview() {
    DapurWawaTheme {
        LoginContent(
            form = LoginFormState(),
            showGuestOption = false,
            onNameChange = {}, onEmailChange = {}, onPasswordChange = {},
            onToggleMode = {}, onSubmit = {}, onGuest = {},
        )
    }
}
