package com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable

import kotlinx.serialization.Serializable

@Serializable
data class AlgorithmMetadata(
    val source_patch: String? = null
)