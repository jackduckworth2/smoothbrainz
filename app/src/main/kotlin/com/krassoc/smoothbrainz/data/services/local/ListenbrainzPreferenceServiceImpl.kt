package com.krassoc.smoothbrainz.data.services.local

import android.content.Context
import androidx.core.content.edit
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

import com.krassoc.smoothbrainz.model.data.UserSettingsLB
import com.krassoc.smoothbrainz.model.services.IListenbrainzPreferenceService

class ListenbrainzPreferenceServiceImpl(
    private val context: Context
) : IListenbrainzPreferenceService {
    private val prefs = context.getSharedPreferences("_listenbrainzSettings", Context.MODE_PRIVATE)
    private val _settingsFlow = MutableStateFlow(loadSettings())
    override val userSettings: Flow<UserSettingsLB> = _settingsFlow.asStateFlow()
    private fun loadSettings(): UserSettingsLB {
        val token                          = prefs.getString("listenBrainzToken", null)
        val username                       = prefs.getString("listenBrainzUsername", null)
        val userPlaylistsLastUpdated       = prefs.getLong("userPlaylistsLastUpdated", 0)
        val createdForPlaylistsLastUpdated = prefs.getLong("createdForPlaylistsLastUpdated", 0)
        return UserSettingsLB(
            token,
            username,
            userPlaylistsLastUpdated,
            createdForPlaylistsLastUpdated,
        )
    }
    override suspend fun setUserAccount(token: String, username: String) {
        if ( (token != _settingsFlow.value.token) || (username != _settingsFlow.value.username)) {
            _settingsFlow.value = UserSettingsLB(
                token,
                username,
                0L,
                0L,
            )
            prefs.edit { putString("listenBrainzToken", token) }
            prefs.edit { putString("listenBrainzUsername", username) }
        }
    }
    override suspend fun setPlaylistsLastUpdated () {
        val lastUpdated     = Clock.System.now().toEpochMilliseconds()
        _settingsFlow.value = UserSettingsLB(
            _settingsFlow.value.token,
            _settingsFlow.value.username,
            lastUpdated,
            lastUpdated,
        )
        prefs.edit { putLong("userPlaylistsLastUpdated", lastUpdated) }
        prefs.edit { putLong("userPlaylistsLastUpdated", lastUpdated) }
    }
    override suspend fun setUserPlaylistsLastUpdated () {
        val lastUpdated     = Clock.System.now().toEpochMilliseconds()
        _settingsFlow.value = UserSettingsLB(
            _settingsFlow.value.token,
            _settingsFlow.value.username,
            lastUpdated,
            _settingsFlow.value.createdForPlaylistsLastUpdated,
        )
        prefs.edit { putLong("userPlaylistsLastUpdated", lastUpdated) }
    }
    override suspend fun setCreatedForPlaylistsLastUpdated () {
        val lastUpdated     = Clock.System.now().toEpochMilliseconds()
        _settingsFlow.value = UserSettingsLB(
            _settingsFlow.value.token,
            _settingsFlow.value.username,
            _settingsFlow.value.userPlaylistsLastUpdated,
            lastUpdated,
        )
        prefs.edit { putLong("userPlaylistsLastUpdated", lastUpdated) }
    }
}