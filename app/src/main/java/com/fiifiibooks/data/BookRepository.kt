
package com.fiifiibooks.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

class BookRepository(context: Context) {

    private val preferences = context.getSharedPreferences(
        "fiifiibooks_library",
        Context.MODE_PRIVATE
    )

    fun getBooks(): List<Book> {
        val json = preferences.getString("books", "[]") ?: "[]"
        val array = JSONArray(json)
        val books = mutableListOf<Book>()

        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)

            books.add(
                Book(
                    id = item.getString("id"),
                    title = item.getString("title"),
                    author = item.optString("author", "Auteur inconnu"),
                    uri = Uri.parse(item.getString("uri")),
                    coverUri = item.optString("coverUri")
                        .takeIf { it.isNotBlank() }
                        ?.let { Uri.parse(it) },
                    currentChapter = item.optInt("currentChapter", 0),
                    currentProgress = item.optDouble("currentProgress", 0.0).toFloat(),
                    isFavorite = item.optBoolean("isFavorite", false),
                    dateAdded = item.optLong("dateAdded", 0L)
                )
            )
        }

        return books
    }

    fun saveBooks(books: List<Book>) {
        val array = JSONArray()

        books.forEach { book ->
            val item = JSONObject().apply {
                put("id", book.id)
                put("title", book.title)
                put("author", book.author)
                put("uri", book.uri.toString())
                put("coverUri", book.coverUri?.toString() ?: "")
                put("currentChapter", book.currentChapter)
                put("currentProgress", book.currentProgress.toDouble())
                put("isFavorite", book.isFavorite)
                put("dateAdded", book.dateAdded)
            }

            array.put(item)
        }

        preferences.edit()
            .putString("books", array.toString())
            .apply()
    }

    fun addBook(book: Book) {
        val books = getBooks().toMutableList()

        if (books.none { it.uri == book.uri }) {
            books.add(book)
            saveBooks(books)
        }
    }

    fun removeBook(bookId: String) {
        saveBooks(getBooks().filterNot { it.id == bookId })
    }

    fun updateBook(updatedBook: Book) {
        val books = getBooks().map { book ->
            if (book.id == updatedBook.id) updatedBook else book
        }

        saveBooks(books)
    }
}
