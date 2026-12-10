package com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable

import kotlinx.serialization.Serializable

@Serializable
data class AdditionalMetadata(
    val algorithm_metadata: AlgorithmMetadata? = null,
    val expires_at:         String? = null
)