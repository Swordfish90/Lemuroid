package com.swordfish.lemuroid.lib.core

import android.content.Context
import android.content.Intent
import com.swordfish.lemuroid.lib.library.CoreID
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Streaming
import retrofit2.http.Url
import java.io.InputStream
import java.util.zip.ZipInputStream

interface CoreUpdater {
    fun openStoreAction(context: Context): Intent?

    fun downloadCores(
        context: Context,
        coreIDs: List<CoreID>,
    ): Flow<CoreProgress>

    data class CoreProgress(
        val completed: Int,
        val total: Int,
    )

    interface CoreManagerApi {
        @GET
        @Streaming
        suspend fun downloadFile(
            @Url url: String,
        ): Response<InputStream>

        @GET
        @Streaming
        suspend fun downloadZip(
            @Url url: String,
        ): Response<ZipInputStream>
    }
}
