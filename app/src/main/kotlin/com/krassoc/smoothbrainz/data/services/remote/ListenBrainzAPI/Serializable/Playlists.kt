package com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable

import kotlinx.serialization.Serializable

@Serializable
data class Playlists(
    val playlist: Playlist
)
