package com.krassoc.smoothbrainz.model.services

import android.content.Context

interface ILocalFileStorage {
    suspend fun writeToFile(context: Context, filename: String, data: String) : Boolean
    suspend fun readFromFile(context: Context, filename: String): String?
    suspend fun fileExists(context: Context, filename: String): Boolean
    suspend fun deleteFile(context: Context, filename: String): Boolean
    suspend fun deleteFiles(context: Context, suffix: String): Boolean
    suspend fun listFiles(context: Context, suffix: String): List<String>
}