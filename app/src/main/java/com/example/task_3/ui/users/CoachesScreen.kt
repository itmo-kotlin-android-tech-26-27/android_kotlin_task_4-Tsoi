package com.example.task_3.ui.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.task_3.R
import com.example.task_3.domain.SportsSection
import com.example.task_3.domain.SportsUser
import com.example.task_3.ui.ActionState
import com.example.task_3.ui.components.ActionError
import com.example.task_3.ui.components.AppButton
import com.example.task_3.ui.components.AppHeader
import com.example.task_3.ui.theme.AppDimens

@Composable
fun CoachesScreen(
    users: List<SportsUser>,
    sections: List<SportsSection>,
    action: ActionState,
    onBack: () -> Unit,
    onAdd: (String, String, String) -> Unit,
    onAssign: (String, Long, Boolean) -> Unit,
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var assigning by rememberSaveable { mutableStateOf<Long?>(null) }
    Scaffold(topBar = { AppHeader(stringResource(R.string.manage_coaches), onBack = onBack) }) {
        padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(AppDimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(AppDimens.spaceNormal),
        ) {
            item { AppButton(stringResource(R.string.add_coach), { adding = true }) }
            items(users.filterNot { it.isAdmin }, key = { it.id }) { coach ->
                val assignedSections = sections.filter { section ->
                    section.coaches.any { it.id == coach.id }
                }
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(AppDimens.spaceNormal),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceSmall),
                    ) {
                        Text(coach.name, style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.login_format, coach.login))
                        Text(
                            if (assignedSections.isEmpty())
                                stringResource(R.string.no_assigned_sections)
                            else assignedSections.joinToString { it.name }
                        )
                        OutlinedButton(onClick = { assigning = coach.id }, enabled = !action.busy) {
                            Text(stringResource(R.string.section_assignments))
                        }
                    }
                }
            }
        }
    }
    if (adding) CoachAccountEditor(action, { adding = false }, onAdd)
    users
        .firstOrNull { it.id == assigning }
        ?.let { coach ->
            AlertDialog(
                onDismissRequest = { if (!action.busy) assigning = null },
                title = { Text(coach.name) },
                text = {
                    Column(
                        Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceSmall),
                    ) {
                        Text(stringResource(R.string.assignment_hint))
                        if (sections.isEmpty()) Text(stringResource(R.string.sections_empty_title))
                        sections.forEach { section ->
                            val assigned = section.coaches.any { it.id == coach.id }
                            val inUse = section.groups.any { it.coachId == coach.id }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    assigned,
                                    onCheckedChange = { onAssign(section.id, coach.id, it) },
                                    enabled = !action.busy && (!assigned || !inUse),
                                )
                                Column {
                                    Text(section.name)
                                    if (inUse)
                                        Text(
                                            stringResource(R.string.reassign_groups_first),
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                }
                            }
                        }
                        ActionError(action)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { assigning = null }, enabled = !action.busy) {
                        Text(stringResource(R.string.done))
                    }
                },
            )
        }
}
