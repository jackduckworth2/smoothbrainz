package com.krassoc.smoothbrainz.model.repo

import kotlinx.coroutines.flow.Flow
import com.krassoc.smoothbrainz.model.data.UserSettingsLB
interface IListenbrainzRepo {
    val userSettings: Flow<UserSettingsLB>
    suspend fun setUserAccount(token: String, username: String)
    //suspend fun setUserPlaylists (lastUpdated: Long, ids: List<String>)
    //suspend fun setCreatedForPlaylists (lastUpdated: Long, ids: List<String>)
}
