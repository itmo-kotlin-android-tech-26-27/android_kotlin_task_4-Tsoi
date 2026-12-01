package com.example.task_3.ui.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.task_3.R
import com.example.task_3.domain.MAX_LOGIN_LENGTH
import com.example.task_3.domain.MAX_NAME_LENGTH
import com.example.task_3.domain.MAX_PASSWORD_LENGTH
import com.example.task_3.domain.MIN_PASSWORD_LENGTH
import com.example.task_3.domain.SportsUser
import com.example.task_3.ui.ActionState
import com.example.task_3.ui.components.ActionError
import com.example.task_3.ui.theme.AppDimens

@Composable
fun CoachAccountEditor(
    action: ActionState,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var login by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val revision = remember { action.revision }
    LaunchedEffect(action.revision) { if (action.revision != revision) onDismiss() }
    AlertDialog(
        onDismissRequest = { if (!action.busy) onDismiss() },
        title = { Text(stringResource(R.string.add_coach)) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppDimens.spaceSmall),
            ) {
                OutlinedTextField(
                    name,
                    { name = it.take(MAX_NAME_LENGTH) },
                    label = { Text(stringResource(R.string.full_name)) },
                    singleLine = true,
                    enabled = !action.busy,
                )
                OutlinedTextField(
                    login,
                    { login = it.take(MAX_LOGIN_LENGTH) },
                    label = { Text(stringResource(R.string.login_label)) },
                    singleLine = true,
                    enabled = !action.busy,
                )
                OutlinedTextField(
                    password,
                    { password = it.take(MAX_PASSWORD_LENGTH) },
                    label = { Text(stringResource(R.string.password_label)) },
                    singleLine = true,
                    enabled = !action.busy,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                )
                Text(stringResource(R.string.password_length_hint, MIN_PASSWORD_LENGTH))
                ActionError(action)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name, login, password) },
                enabled =
                    !action.busy &&
                        name.isNotBlank() &&
                        login.isNotBlank() &&
                        password.length >= MIN_PASSWORD_LENGTH,
            ) {
                Text(stringResource(R.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !action.busy) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
fun CoachSelectionDialog(
    title: String,
    coaches: List<SportsUser>,
    action: ActionState,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit,
    includeGroupName: Boolean = false,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    val revision = remember { action.revision }
    LaunchedEffect(action.revision) { if (action.revision != revision) onDismiss() }
    AlertDialog(
        onDismissRequest = { if (!action.busy) onDismiss() },
        title = { Text(title) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppDimens.spaceSmall),
            ) {
                if (includeGroupName)
                    OutlinedTextField(
                        name,
                        { name = it.take(MAX_NAME_LENGTH) },
                        label = { Text(stringResource(R.string.name_label)) },
                        singleLine = true,
                        enabled = !action.busy,
                    )
                if (coaches.isEmpty()) Text(stringResource(R.string.assign_coach_first))
                coaches.forEach { coach ->
                    Row(
                        Modifier.fillMaxWidth()
                            .selectable(
                                selected == coach.id,
                                enabled = !action.busy,
                                onClick = { selected = coach.id },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected == coach.id, onClick = null)
                        Text(coach.name)
                    }
                }
                ActionError(action)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selected?.let { onSave(name, it) } },
                enabled =
                    !action.busy && selected != null && (!includeGroupName || name.isNotBlank()),
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !action.busy) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}
