package com.example.util

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Environment
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

sealed interface ApkDownloadState {
    data object Idle : ApkDownloadState
    data class Downloading(val progressPercent: Int, val downloadedBytes: Long, val totalBytes: Long) : ApkDownloadState
    data class Completed(val downloadId: Long) : ApkDownloadState
    data class Failed(val reason: String) : ApkDownloadState
}

class ApkDownloader(private val context: Context) {

    fun startOfficialDownload(url: String, versionName: String): Flow<ApkDownloadState> = flow {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://")) {
            emit(ApkDownloadState.Failed("Official APK URL must use HTTPS and be published by an Admin."))
            return@flow
        }

        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val fileName = "Free_Fire_Tournament_v${versionName.replace(Regex("[^a-zA-Z0-9._-]"), "_")}.apk"
        val request = DownloadManager.Request(Uri.parse(trimmed)).apply {
            setTitle("Free Fire Tournament v$versionName")
            setDescription("Downloading official mobile APK update")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            setAllowedOverMetered(true)
            setAllowedOverRoaming(false)
        }

        val downloadId = try {
            downloadManager.enqueue(request)
        } catch (e: Exception) {
            emit(ApkDownloadState.Failed(e.localizedMessage ?: "Failed to enqueue APK download"))
            return@flow
        }

        var active = true
        while (active) {
            val query = DownloadManager.Query().setFilterById(downloadId)
            var cursor: Cursor? = null
            try {
                cursor = downloadManager.query(query)
                if (cursor != null && cursor.moveToFirst()) {
                    val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                    val downloadedIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                    val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                    val reasonIdx = cursor.getColumnIndex(DownloadManager.COLUMN_REASON)

                    val status = if (statusIdx >= 0) cursor.getInt(statusIdx) else DownloadManager.STATUS_FAILED
                    val downloaded = if (downloadedIdx >= 0) cursor.getLong(downloadedIdx) else 0L
                    val total = if (totalIdx >= 0) cursor.getLong(totalIdx) else -1L
                    val percent = if (total > 0) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else 0

                    when (status) {
                        DownloadManager.STATUS_SUCCESSFUL -> {
                            emit(ApkDownloadState.Completed(downloadId))
                            active = false
                        }
                        DownloadManager.STATUS_FAILED -> {
                            val code = if (reasonIdx >= 0) cursor.getInt(reasonIdx) else -1
                            emit(ApkDownloadState.Failed("Download failed (code $code). Verify official URL."))
                            active = false
                        }
                        else -> {
                            emit(ApkDownloadState.Downloading(percent, downloaded, total))
                        }
                    }
                } else {
                    emit(ApkDownloadState.Failed("Download cancelled"))
                    active = false
                }
            } finally {
                cursor?.close()
            }
            if (active) delay(300L)
        }
    }

    fun openDownloadsFolder() {
        val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openExternalReleaseUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://")) return false
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    }
}
