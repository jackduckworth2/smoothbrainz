package com.krassoc.smoothbrainz.model.data.ListenBrainzAPI

import com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.Playlist

data class PlaylistList(
    val count:         Int,
    val offset:        Int,
    val playlistCount: Int,
    val playlists:     List<Playlist>
)