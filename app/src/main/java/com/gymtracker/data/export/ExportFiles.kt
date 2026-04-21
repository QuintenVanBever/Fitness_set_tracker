package com.gymtracker.data.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** Writes export content to app's files/exports/ and returns a sharable intent. */
object ExportFiles {

    private fun ensureDir(context: Context): File {
        val dir = File(context.filesDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun writeJson(context: Context, content: String, fileName: String): Uri {
        val file = File(ensureDir(context), fileName)
        file.writeText(content)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun writeCsv(context: Context, content: String, fileName: String): Uri =
        writeJson(context, content, fileName)

    fun shareIntent(uri: Uri, mimeType: String): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
