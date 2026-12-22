package com.krassoc.smoothbrainz.model.data

/**
 * Class summarizing user listenbrainz account  data
 */
data class UserSettingsLB(
    val token:                          String?,
    val username:                       String?,
    val userPlaylistsLastUpdated:       Long,  // Epoch millisecs, 0 if null
    val createdForPlaylistsLastUpdated: Long,  // Epoch millisecs, 0 if null
)
