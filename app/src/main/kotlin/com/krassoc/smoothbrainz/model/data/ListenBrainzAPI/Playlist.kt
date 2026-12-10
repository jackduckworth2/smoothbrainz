package com.krassoc.smoothbrainz.model.data.ListenBrainzAPI

data class Playlist (
    val id        :   String? = null,
    val annotation:   String? = null,
    val creator:      String? = null,
    val date:         String? = null,
    val identifier:   String? = null,
    val title:        String? = null,
    val createdFor:   String? = null,
    val public:       Boolean? = null,
    val expiresAt:    String? = null,
    val source_patch: String? = null,
    )