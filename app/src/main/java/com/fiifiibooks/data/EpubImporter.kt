
package com.fiifiibooks.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.util.UUID

class EpubImporter(private val context: Context) {

    fun importBook(uri: Uri): Book? {
        return try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            val fileName = getFileName(uri)
                ?: "Livre sans titre.epub"

            if (!fileName.lowercase().endsWith(".epub")) {
                return null
            }

            val title = fileName
                .removeSuffix(".epub")
                .removeSuffix(".EPUB")

            Book(
                id = UUID.randomUUID().toString(),
                title = title,
                author = "Auteur inconnu",
                uri = uri
            )
        } catch (error: Exception) {
            null
        }
    }

    private fun getFileName(uri: Uri): String? {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val column = cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )

                if (column >= 0) {
                    return cursor.getString(column)
                }
            }
        }

        return null
    }
}
