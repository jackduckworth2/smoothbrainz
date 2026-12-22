package com.krassoc.smoothbrainz.data.repository

import android.content.Context

import com.krassoc.smoothbrainz.model.services.ILocalFileStorage
import kotlinx.io.IOException
import java.io.File

class LocalFileStorageImpl : ILocalFileStorage {
    override suspend fun writeToFile(context: Context, filename: String, data: String) : Boolean {
        try {
            context.openFileOutput(filename, Context.MODE_PRIVATE).use {
                it.write(data.toByteArray(Charsets.UTF_8))
            }
        } catch (e: IOException) {
            //e.printStackTrace();
            return false
        }
        return true
    }

    override suspend fun readFromFile(context: Context, filename: String): String? {
        if (fileExists(context, filename)) {
            try {
                return context.openFileInput(filename).bufferedReader(Charsets.UTF_8).use {
                    it.readText()
                }
            } catch (e: IOException) {
                //e.printStackTrace();
            }
        }
        return null
    }

    override suspend fun fileExists(context: Context, filename: String): Boolean {
        val file = File(context.filesDir, filename)
        return (file.exists())
    }

    override suspend fun deleteFile(context: Context, filename: String): Boolean {
        return context.deleteFile(filename)
    }

    override suspend fun deleteFiles(context: Context, suffix: String): Boolean {
        try {
            val fileList = context.fileList().filter {it.endsWith(suffix)}
            fileList.forEach { context.deleteFile(it) }
            return true
        } catch (e: IOException) {
            //e.printStackTrace();
        }
        return false
    }

    override suspend fun listFiles(context: Context, suffix: String): List<String> {
        return (context.fileList().filter {it.endsWith(suffix)}).toList()
    }

}