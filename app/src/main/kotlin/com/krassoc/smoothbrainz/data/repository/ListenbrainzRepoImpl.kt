package com.krassoc.smoothbrainz.data.repository

import android.content.Context
import com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.PlaylistList
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

import com.krassoc.smoothbrainz.model.data.UserSettingsLB
import com.krassoc.smoothbrainz.model.repo.IListenbrainzRepo
import com.krassoc.smoothbrainz.model.services.IListenBrainzAPI
import com.krassoc.smoothbrainz.model.services.IListenbrainzPreferenceService
import com.krassoc.smoothbrainz.model.services.ILocalFileStorage
import kotlinx.serialization.SerializationException

@Singleton
class ListenbrainzRepoImpl (
    private val context: Context,
    private val lbPrefs: IListenbrainzPreferenceService,
    private val localFileStore: ILocalFileStorage,
    private val lbAPI: IListenBrainzAPI,
    ) : IListenbrainzRepo {

    override val userSettings: Flow<UserSettingsLB> = lbPrefs.userSettings

    override suspend fun setUserAccount(token: String, username: String) {
        forceRefreshPlaylists (token, username)
    }

    suspend fun forceRefreshPlaylists(token: String, username: String) {
        lbPrefs.setUserAccount(token, username)

        // clear out local storage
        localFileStore.deleteFiles(context, "json")

        // get user playlists
        val b1 = lbAPI.getUserPlaylistsRaw(username, token,0, 0)

        // get created for playlists
        val b2 = lbAPI.getCreatedForYouPlaylistsRaw(username, token, 0, 0)

        if (b1.isSuccess && b2.isSuccess) {
            val p1 = b1.getOrNull()
            val p2 = b2.getOrNull()

            if (!p1.isNullOrEmpty() && !p2.isNullOrEmpty()) {

                try {
                    // cast to json
                    val playlist1 = Json.decodeFromString<PlaylistList>(p1)
                    val playlist2 = Json.decodeFromString<PlaylistList>(p2)

                    // update playlists in local storage
                    localFileStore.writeToFile(context, "userPlaylist.json",      p1)
                    localFileStore.writeToFile(context, "createdForPlaylist.json",p2)

                    // update playlist in LB Preferences
                    lbPrefs.setPlaylistsLastUpdated()

                } catch (exception: SerializationException) {
                    //println("Unable to parse the API response")
                } catch (exception: IllegalArgumentException) {
                    //println("Invalid input data")
                }

            }
        }
    }
}
