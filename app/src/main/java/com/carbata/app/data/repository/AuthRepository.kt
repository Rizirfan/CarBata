package com.carbata.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.carbata.app.data.local.dao.UserDao
import com.carbata.app.data.local.entity.UserEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("auth_prefs")

@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    @ApplicationContext private val context: Context
) {
    private val USER_ID = longPreferencesKey("user_id")
    private val USER_NAME = stringPreferencesKey("user_name")
    private val USER_EMAIL = stringPreferencesKey("user_email")
    private val USER_ROLE = stringPreferencesKey("user_role")

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        (prefs[USER_ID] ?: 0L) > 0L
    }

    val currentUserName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USER_NAME] ?: ""
    }

    val currentUserRole: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USER_ROLE] ?: ""
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val user = userDao.getUserByEmail(email)
            ?: return Result.failure(Exception("User not found"))
        if (user.passwordHash != password) {
            return Result.failure(Exception("Invalid password"))
        }
        saveSession(user)
        return Result.success(user)
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private suspend fun saveSession(user: UserEntity) {
        context.dataStore.edit { prefs ->
            prefs[USER_ID] = user.id
            prefs[USER_NAME] = user.name
            prefs[USER_EMAIL] = user.email
            prefs[USER_ROLE] = user.role
        }
    }
}
