package com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable

import kotlinx.serialization.Serializable

@Serializable
data class HttpsMusicbrainzOrgdocjspfplaylist(
    val additional_metadata: AdditionalMetadata? = null,
    val created_for:         String? = null,
    val creator:             String? = null,
    val last_modified_at:    String? = null,
    val public:              Boolean = false,
    val collaborators:       List<String> = emptyList(),
)
