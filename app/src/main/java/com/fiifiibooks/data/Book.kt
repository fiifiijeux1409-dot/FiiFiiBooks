
package com.fiifiibooks.data

import android.net.Uri

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val uri: Uri,
    val coverUri: Uri? = null,
    val currentChapter: Int = 0,
    val currentProgress: Float = 0f,
    val isFavorite: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis()
)
