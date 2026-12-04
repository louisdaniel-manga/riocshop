package com.example.riocshop.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.riocshop.data.remote.AuthApi
import com.example.riocshop.data.remote.dto.LoginRequestDto
import com.example.riocshop.domain.model.AppError
import com.example.riocshop.domain.model.DataResult
import com.example.riocshop.domain.model.User
import com.example.riocshop.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val dataStore: DataStore<Preferences>
) : AuthRepository {

    override val currentUser: Flow<User?> = dataStore.data.map { prefs ->
        val id = prefs[Keys.ID] ?: return@map null
        User(
            id = id,
            username = prefs[Keys.USERNAME].orEmpty(),
            firstName = prefs[Keys.FIRST_NAME].orEmpty(),
            lastName = prefs[Keys.LAST_NAME].orEmpty(),
            email = prefs[Keys.EMAIL].orEmpty(),
            image = prefs[Keys.IMAGE].orEmpty()
        )
    }

    override suspend fun login(username: String, password: String): DataResult<User> {
        val result = safeCall { api.login(LoginRequestDto(username.trim(), password)) }
        return when (result) {
            is DataResult.Success -> {
                val dto = result.data
                dataStore.edit { prefs ->
                    prefs[Keys.ID] = dto.id
                    prefs[Keys.USERNAME] = dto.username
                    prefs[Keys.FIRST_NAME] = dto.firstName
                    prefs[Keys.LAST_NAME] = dto.lastName
                    prefs[Keys.EMAIL] = dto.email
                    prefs[Keys.IMAGE] = dto.image
                    prefs[Keys.TOKEN] = dto.accessToken.ifEmpty { dto.token }
                }
                DataResult.Success(
                    User(dto.id, dto.username, dto.firstName, dto.lastName, dto.email, dto.image)
                )
            }
            // dummyjson répond 400 quand les identifiants sont faux
            is DataResult.Failure ->
                if (result.error == AppError.Http(400)) DataResult.Failure(AppError.InvalidCredentials)
                else result
        }
    }

    override suspend fun logout() {
        dataStore.edit { it.clear() }
    }

    private object Keys {
        val ID = intPreferencesKey("id")
        val USERNAME = stringPreferencesKey("username")
        val FIRST_NAME = stringPreferencesKey("first_name")
        val LAST_NAME = stringPreferencesKey("last_name")
        val EMAIL = stringPreferencesKey("email")
        val IMAGE = stringPreferencesKey("image")
        val TOKEN = stringPreferencesKey("token")
    }
}