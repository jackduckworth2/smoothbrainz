package com.krassoc.smoothbrainz.ui.settingsListenbrainz.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

import com.krassoc.smoothbrainz.model.repo.IListenbrainzRepo
import com.krassoc.smoothbrainz.model.services.IListenBrainzAPI

class SettingsListenbrainzViewModel (
    private val listenbrainzRepo: IListenbrainzRepo,
    private val listenbrainzAPI : IListenBrainzAPI

) : ViewModel() {
    val settingsLBUiState: StateFlow<SettingsListenbrainzUiState> =
        listenbrainzRepo.userSettings
            .map { userSettings ->
                SettingsListenbrainzUiState.Success(
                    settings = UserEditableLBSettings(
                        token = userSettings.token,
                        username = userSettings.username,
                    ),
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = WhileSubscribed(5.seconds.inWholeMilliseconds),
                initialValue = SettingsListenbrainzUiState.Loading,
            )

    fun updateToken(token: String, username: String) {
        if ( (settingsLBUiState.value is SettingsListenbrainzUiState.Success) )
            if ((settingsLBUiState.value as SettingsListenbrainzUiState.Success).settings.token == token)
                return
        viewModelScope.launch {
            listenbrainzRepo.setUserAccount(token, username)
        }
    }

    suspend fun verifyToken(token: String) : Result<com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.TokenValidation> {
        return listenbrainzAPI.verifyToken(token)
    }
}

/**
 * Represents the settings which the user can edit within the app.
 */
data class UserEditableLBSettings(
    val token: String?,
    val username: String?,
)

sealed interface SettingsListenbrainzUiState {
    data object Loading : SettingsListenbrainzUiState
    data class Success(val settings: UserEditableLBSettings) : SettingsListenbrainzUiState
}
