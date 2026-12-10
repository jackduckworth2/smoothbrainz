package com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable

import kotlinx.serialization.Serializable

import com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.TokenValidation as TokenValidationEntity

@Serializable
data class TokenValidation(
    val code: Int = 0,
    val message: String = "",
    val user_name: String? = null,
    val valid: Boolean = false
)

fun TokenValidation.toEntity() =
    TokenValidationEntity(
        valid = valid,
        username = user_name
    )