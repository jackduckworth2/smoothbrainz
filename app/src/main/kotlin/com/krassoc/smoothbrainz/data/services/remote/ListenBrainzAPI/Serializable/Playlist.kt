package com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable

import kotlinx.serialization.Serializable

import com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.Playlist as PlaylistEntity

@Serializable
data class Playlist(
    val annotation: String? = null,
    val creator:    String? = null,
    val date:       String? = null,
    val extension:  Extension? = null,
    val identifier: String? = null,
    val title:      String? = null,
    //val track: List<Any>
)


fun Playlist.toEntity() : PlaylistEntity {
    val regex       = """playlist/([a-f0-9\-]+)""".toRegex()
    val matchResult = identifier?.let { regex.find(it) }
    val id          = matchResult?.groupValues?.get(1)

    return PlaylistEntity(
        id           = id,
        annotation   = annotation,
        creator      = creator,
        date         = date,
        identifier   = identifier,
        title        = title,
        createdFor   = extension?.httpsMusicbrainzOrgdocjspfplaylist?.created_for,
        public       = extension?.httpsMusicbrainzOrgdocjspfplaylist?.public,
        //collaborators = extension.collaborators,
        expiresAt    = extension?.httpsMusicbrainzOrgdocjspfplaylist?.additional_metadata?.expires_at,
        source_patch = extension?.httpsMusicbrainzOrgdocjspfplaylist?.additional_metadata?.algorithm_metadata?.source_patch,
    )
}