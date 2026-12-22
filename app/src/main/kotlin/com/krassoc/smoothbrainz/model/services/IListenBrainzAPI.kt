package com.krassoc.smoothbrainz.model.services

import com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.PlaylistList
import com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.TokenValidation
interface IListenBrainzAPI {
    suspend fun verifyToken (token: String) : Result<TokenValidation>
    suspend fun getUserPlaylists (username: String, token: String, offset: Int, count: Int) : Result<PlaylistList>
    suspend fun getUserPlaylistsRaw (username: String, token: String, offset: Int, count: Int) : Result<String>
    suspend fun getCreatedForYouPlaylists (username: String, token: String, offset: Int, count: Int) : Result<PlaylistList>
    suspend fun getCreatedForYouPlaylistsRaw (username: String, token: String, offset: Int, count: Int) : Result<String>
}
