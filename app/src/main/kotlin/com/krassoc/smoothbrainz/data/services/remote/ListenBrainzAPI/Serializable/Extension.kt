package com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Extension(
    @SerialName("https://musicbrainz.org/doc/jspf#playlist")
    val httpsMusicbrainzOrgdocjspfplaylist: HttpsMusicbrainzOrgdocjspfplaylist? = null
)