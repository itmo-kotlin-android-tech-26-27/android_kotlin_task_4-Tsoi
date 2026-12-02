package com.example.task_3.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class UserPreferences @Inject constructor(private val store: DataStore<Preferences>) {
    val selectedUserId: Flow<Long?> = store.data.map { it[SELECTED_USER_ID] }

    suspend fun selectUser(userId: Long?) {
        store.edit { preferences ->
            preferences.remove(LEGACY_SELECTED_USER_ID)
            if (userId == null) preferences.remove(SELECTED_USER_ID)
            else preferences[SELECTED_USER_ID] = userId
        }
    }

    private companion object {
        val SELECTED_USER_ID = longPreferencesKey("authenticated_user_id")
        val LEGACY_SELECTED_USER_ID = longPreferencesKey("selected_user_id")
    }
}
