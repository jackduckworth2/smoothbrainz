package com.krassoc.smoothbrainz.model.services

import kotlinx.coroutines.flow.Flow
import com.krassoc.smoothbrainz.model.data.UserSettingsLB

interface IListenbrainzPreferenceService {
    val userSettings: Flow<UserSettingsLB>
    suspend fun setUserAccount(token: String, username: String)
    suspend fun setPlaylistsLastUpdated ()
    suspend fun setUserPlaylistsLastUpdated ()
    suspend fun setCreatedForPlaylistsLastUpdated ()
}