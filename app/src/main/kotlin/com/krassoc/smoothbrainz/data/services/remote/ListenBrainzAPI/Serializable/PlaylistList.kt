package com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable

import kotlinx.serialization.Serializable

import com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.PlaylistList as PlaylistListEntity
import com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.Playlist as PlaylistEntity

@Serializable
data class PlaylistList(
    val count:          Int,
    val offset:         Int,
    val playlist_count: Int,
    val playlists:      List<Playlists>
)

fun PlaylistList.toEntity() : PlaylistListEntity {
    return PlaylistListEntity(
        count = count,
        offset = offset,
        playlistCount = playlist_count,
        playlists = playlists.map { it.playlist.toEntity() },
    )
}
