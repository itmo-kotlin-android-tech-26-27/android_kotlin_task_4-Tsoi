package com.example.task_3.ui.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.task_3.R
import com.example.task_3.domain.SportsUser
import com.example.task_3.ui.ActionState
import com.example.task_3.ui.components.AppButton
import com.example.task_3.ui.components.AppHeader
import com.example.task_3.ui.components.NameEditor
import com.example.task_3.ui.theme.AppDimens

@Composable
fun UserPicker(users: List<SportsUser>, action: ActionState, onSelect: (Long) -> Unit) {
    Scaffold(topBar = { AppHeader(stringResource(R.string.choose_user), showBrand = true) }) {
        padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(AppDimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(AppDimens.spaceNormal),
        ) {
            items(users, key = { it.id }) { user ->
                OutlinedButton(
                    onClick = { onSelect(user.id) },
                    enabled = !action.busy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(AppDimens.spaceSmall)) {
                        Text(user.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(
                                if (user.isAdmin) R.string.role_admin else R.string.role_coach
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CoachesScreen(
    users: List<SportsUser>,
    action: ActionState,
    onBack: () -> Unit,
    onAdd: (String) -> Unit,
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = { AppHeader(stringResource(R.string.coaches_title), onBack = onBack) }) {
        padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(AppDimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(AppDimens.spaceNormal),
        ) {
            item { AppButton(stringResource(R.string.add_coach), { adding = true }) }
            items(users.filterNot { it.isAdmin }, key = { it.id }) { user ->
                Text(user.name, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
    if (adding)
        NameEditor(
            stringResource(R.string.add_coach),
            action,
            { adding = false },
            { name, _ -> onAdd(name) },
        )
}
