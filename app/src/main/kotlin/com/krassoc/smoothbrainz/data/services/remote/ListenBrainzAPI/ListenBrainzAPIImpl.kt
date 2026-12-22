package com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI

import io.ktor.client.call.body

import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.URLBuilder
import io.ktor.http.URLProtocol
import kotlin.time.Clock
import kotlinx.serialization.SerializationException

import com.krassoc.smoothbrainz.model.services.IListenBrainzAPI
import com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable.PlaylistList as PlaylistListSerializable
import com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable.TokenValidation as TokenValidationSerializable
import com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.Serializable.toEntity
import com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.PlaylistList
import com.krassoc.smoothbrainz.model.data.ListenBrainzAPI.TokenValidation
import com.krassoc.smoothbrainz.model.repo.INetworkMonitor
import io.ktor.http.Parameters
import io.ktor.http.parameters

/*
Maybe I'm stupid duh but it looks like kotlin doesn't let you access string resources outside of
Composable functions which is completely fucking insane
    <string name="listenbrainz_base_url">https://api.listenbrainz.org</string>
    <string name="listenbrainz_base_api_version">1</string>
    <string name="listenbrainz_base_app_name">com.krassoc.smoothbrainz</string>
    <string name="listenbrainz_base_app_version">1.0</string>
    <string name="listenbrainz_base_app_email">kevin@18ballymac.com</string>
 */
private const val BASE_URL    = "api.listenbrainz.org"
private const val API_VERSION = "1"
private const val APP_NAME    = "com.krassoc.smoothbrainz"
private const val APP_VERSION = "1.0"
private const val APP_EMAIL   = "kevin@18ballymac.com"

//@Singleton
class ListenBrainzAPIImpl (
    val networkMonitor: INetworkMonitor,
    //private val userSettings: IListenbrainzRepo, // Circular dependency!
) : IListenBrainzAPI {
    private val userAgent:                      String = "$APP_NAME/$APP_VERSION ( $APP_EMAIL )" //User-Agent: YourAppName/1.0 ( your-email@example.com )
    private var rateToken:                      String? = null
    private var ratelimitRemaining:             Int?   = null
    private var ratelimitLimit:                 Int?   = null
    private var ratelimitReset:                 Long?  = null // Epoch millisecs, nullable
    override suspend fun verifyToken(token: String) : Result<TokenValidation> {
        val url                   = buildUrl("validate-token")
        return try {
            val httpResponse = getHttpResponse (url, token)
            val res : TokenValidationSerializable = httpResponse.body<TokenValidationSerializable>()
            if (res.valid) {
                //checkNewRateLimit (httpResponse.headers)
            }
            Result.success(res.toEntity())
        } catch (e: RedirectResponseException) { //3xx
            Result.failure(Exception("RedirectResponseException $e"))
        } catch (e: ClientRequestException) {    //4xx
            Result.failure(Exception("ClientRequestException $e"))
        } catch (e: ServerResponseException) {   //5xx
            Result.failure(Exception("ServerResponseException $e"))
        } catch (e: SerializationException) {
            Result.failure(Exception("SerializationException  $e"))
        } catch (e: Exception) {
            Result.failure(Exception("Exception $e"))
        }
    }
    override suspend fun getUserPlaylists (username: String, token: String, offset: Int, count: Int) : Result<PlaylistList> {
        return getPlaylists (username, token, offset, count, false)
    }
    override suspend fun getUserPlaylistsRaw (username: String, token: String, offset: Int, count: Int) : Result<String> {
        return getPlaylistsRaw (username, token, offset, count, false)
    }
    override suspend fun getCreatedForYouPlaylists (username: String, token: String, offset: Int, count: Int) : Result<PlaylistList> {
        return getPlaylists (username, token, offset, count, true)
    }
    override suspend fun getCreatedForYouPlaylistsRaw (username: String, token: String, offset: Int, count: Int) : Result<String> {
        return getPlaylistsRaw (username, token, offset, count, true)
    }
    private suspend fun getPlaylists (username: String, token: String, offset: Int, count: Int, createdForYou: Boolean) : Result<PlaylistList> {
        val request = if (createdForYou) listOf("user", username, "playlists", "createdfor") else listOf("user", username, "playlists")
        val params  = parameters {
            append("offset", offset.toString())
            append("count", count.toString())
        }
        val url     = buildUrl(request, params)
        return try {
            val httpResponse = getHttpResponse(url, token)
            if (httpResponse.status.value == 200) {
                checkNewRateLimit (token, httpResponse.headers)  // store x-rate limit details
            }
            val res : PlaylistListSerializable = httpResponse.body<PlaylistListSerializable>()
            Result.success(res.toEntity())
        } catch (e: RedirectResponseException) { //3xx
            Result.failure(Exception("RedirectResponseException $e"))
        } catch (e: ClientRequestException) {    //4xx
            Result.failure(Exception("ClientRequestException $e"))
        } catch (e: ServerResponseException) {   //5xx
            Result.failure(Exception("ServerResponseException $e"))
        } catch (e: SerializationException) {
            Result.failure(Exception("SerializationException  $e"))
        } catch (e: Exception) {
            Result.failure(Exception("Exception $e"))
        }
    }
    private suspend fun getPlaylistsRaw (username: String, token: String, offset: Int, count: Int, createdForYou: Boolean) : Result<String> {
        val request = if (createdForYou) listOf("user", username, "playlists", "createdfor") else listOf("user", username, "playlists")
        val params  = parameters {
            append("offset", offset.toString())
            append("count", count.toString())
        }
        val url     = buildUrl(request, params)
        return try {
            val httpResponse = getHttpResponse(url, token)
            if (httpResponse.status.value == 200) {
                checkNewRateLimit (token, httpResponse.headers)  // store x-rate limit details
            }
            Result.success(httpResponse.body())
        } catch (e: RedirectResponseException) { //3xx
            Result.failure(Exception("RedirectResponseException $e"))
        } catch (e: ClientRequestException) {    //4xx
            Result.failure(Exception("ClientRequestException $e"))
        } catch (e: ServerResponseException) {   //5xx
            Result.failure(Exception("ServerResponseException $e"))
        } catch (e: SerializationException) {
            Result.failure(Exception("SerializationException  $e"))
        } catch (e: Exception) {
            Result.failure(Exception("Exception $e"))
        }
    }
    private suspend fun getHttpResponse (url: Url, token: String) : HttpResponse {
        val httpClient            = networkMonitor.httpClient
        return httpClient.get(url) {
            headers {
                append(HttpHeaders.Authorization, "Token $token")
                append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                append(HttpHeaders.Accept, ContentType.Application.Json.toString())
                append(HttpHeaders.UserAgent, userAgent)
            }
        }
    }
    private fun buildUrl (request: String) : Url {
        return buildUrl (listOf(request), Parameters.Empty)
    }
    private fun buildUrl (request: List<String>, params: Parameters) : Url {
        val urlBuilder = URLBuilder(
            protocol     = URLProtocol.HTTPS,
            host         = BASE_URL,
            pathSegments = listOf(API_VERSION) + request,
            parameters   = params
        )
        return urlBuilder.build() //.toString()
    }
    private suspend fun checkNewRateLimit (token: String, headers: Headers) {
        val limitStr     = headers["X-RateLimit-Limit"]
        val remainingStr = headers["X-RateLimit-Remaining"]
        val resetInStr   = headers["X-RateLimit-Reset-In"]
        val resetStr     = headers["X-RateLimit-Reset"]
        if ( (limitStr != null) &&  (remainingStr != null) &&  (resetInStr != null) &&  (resetStr != null) ) {
            val limit      = limitStr.toIntOrNull()
            val remaining  = remainingStr.toIntOrNull()
            val resetIn    = resetInStr.toIntOrNull()
            val reset      = resetStr.toLongOrNull()
            if ( (limit != null) &&  (remaining != null) &&  (resetIn != null) &&  (reset != null) ) {
                updateRateLimit (token, remaining, limit, reset, resetIn)
            }
        }
    }
    suspend fun updateRateLimit(token: String, remaining: Int, limit: Int, reset: Long, resetIn: Int) {
        val ratelimitReset2 = reset * 1000
        val now = Clock.System.now().toEpochMilliseconds()
        val ratelimitReset1 = now + (resetIn * 1000)

        rateToken          = token
        ratelimitRemaining = remaining
        ratelimitLimit     = limit
        ratelimitReset     = ratelimitReset1 // Epoch millisecs, nullable
    }
}
