package com.example.task_3.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.task_3.R
import com.example.task_3.domain.MAX_LOGIN_LENGTH
import com.example.task_3.domain.MAX_NAME_LENGTH
import com.example.task_3.domain.MAX_PASSWORD_LENGTH
import com.example.task_3.domain.MIN_LOGIN_LENGTH
import com.example.task_3.domain.MIN_PASSWORD_LENGTH
import com.example.task_3.ui.ActionState
import com.example.task_3.ui.theme.AppDimens

@Composable
fun NameEditor(
    title: String,
    action: ActionState,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    includeLocation: Boolean = false,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    val openedRevision = remember { action.revision }
    LaunchedEffect(action.revision) { if (action.revision != openedRevision) onDismiss() }
    AlertDialog(
        onDismissRequest = { if (!action.busy) onDismiss() },
        title = { Text(title) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppDimens.spaceSmall),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(MAX_NAME_LENGTH) },
                    label = { Text(stringResource(R.string.name_label)) },
                    singleLine = true,
                    enabled = !action.busy,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (includeLocation)
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it.take(MAX_NAME_LENGTH) },
                        label = { Text(stringResource(R.string.location_label)) },
                        singleLine = true,
                        enabled = !action.busy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                ActionError(action)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name, location) },
                enabled =
                    !action.busy &&
                        name.isNotBlank() &&
                        (!includeLocation || location.isNotBlank()),
            ) {
                Text(stringResource(if (action.busy) R.string.saving else R.string.add))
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
fun DeleteConfirmation(
    title: String,
    message: String,
    action: ActionState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val openedRevision = remember { action.revision }
    LaunchedEffect(action.revision) { if (action.revision != openedRevision) onDismiss() }
    AlertDialog(
        onDismissRequest = { if (!action.busy) onDismiss() },
        title = { Text(title) },
        text = {
            Column {
                Text(message)
                ActionError(action)
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !action.busy) {
                Text(stringResource(R.string.delete))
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
fun ActionError(action: ActionState) {
    actionErrorMessage(action.error)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

@Composable
internal fun actionErrorMessage(messageId: Int?): String? =
    when (messageId) {
        null -> null
        R.string.invalid_login -> stringResource(messageId, MIN_LOGIN_LENGTH, MAX_LOGIN_LENGTH)
        R.string.invalid_password ->
            stringResource(messageId, MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH)
        else -> stringResource(messageId)
    }
