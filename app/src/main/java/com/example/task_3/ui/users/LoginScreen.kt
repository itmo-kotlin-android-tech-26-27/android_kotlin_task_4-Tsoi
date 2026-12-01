package com.example.task_3.ui.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.task_3.R
import com.example.task_3.domain.MAX_LOGIN_LENGTH
import com.example.task_3.domain.MAX_PASSWORD_LENGTH
import com.example.task_3.domain.UserRole
import com.example.task_3.ui.ActionState
import com.example.task_3.ui.components.ActionError
import com.example.task_3.ui.components.AppHeader
import com.example.task_3.ui.theme.AppDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    action: ActionState,
    onLogin: (String, String, UserRole) -> Unit,
    onClearError: () -> Unit,
) {
    var role by rememberSaveable { mutableStateOf(UserRole.COACH) }
    var login by rememberSaveable(role) { mutableStateOf("") }
    var password by remember(role) { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val canLogin = !action.busy && login.isNotBlank() && password.isNotEmpty()
    Scaffold(topBar = { AppHeader(stringResource(R.string.login_title), showBrand = true) }) {
        padding ->
        Column(
            Modifier.fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(AppDimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(AppDimens.spaceNormal),
        ) {
            Text(stringResource(R.string.login_as), style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                UserRole.entries.reversed().forEachIndexed { index, option ->
                    SegmentedButton(
                        selected = role == option,
                        onClick = {
                            role = option
                            onClearError()
                        },
                        shape = SegmentedButtonDefaults.itemShape(index, UserRole.entries.size),
                        enabled = !action.busy,
                    ) {
                        Text(
                            stringResource(
                                if (option == UserRole.ADMIN) R.string.role_admin
                                else R.string.role_coach
                            )
                        )
                    }
                }
            }
            OutlinedTextField(
                login,
                {
                    login = it.take(MAX_LOGIN_LENGTH)
                    onClearError()
                },
                label = { Text(stringResource(R.string.login_label)) },
                singleLine = true,
                enabled = !action.busy,
                keyboardOptions =
                    KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                password,
                {
                    password = it.take(MAX_PASSWORD_LENGTH)
                    onClearError()
                },
                label = { Text(stringResource(R.string.password_label)) },
                singleLine = true,
                enabled = !action.busy,
                visualTransformation =
                    if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showPassword = !showPassword }) {
                        Text(
                            stringResource(
                                if (showPassword) R.string.hide_password else R.string.show_password
                            )
                        )
                    }
                },
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                keyboardActions =
                    KeyboardActions(onDone = { if (canLogin) onLogin(login, password, role) }),
                modifier = Modifier.fillMaxWidth(),
            )
            ActionError(action)
            Button(
                onClick = { onLogin(login, password, role) },
                enabled = canLogin,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(if (action.busy) R.string.logging_in else R.string.log_in))
            }
            Text(
                stringResource(R.string.account_admin_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
