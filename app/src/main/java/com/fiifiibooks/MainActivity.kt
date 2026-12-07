
package com.fiifiibooks

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import com.fiifiibooks.data.Book
import com.fiifiibooks.data.BookRepository
import com.fiifiibooks.data.EpubContent
import com.fiifiibooks.data.EpubImporter
import com.fiifiibooks.data.EpubReader
import com.fiifiibooks.ui.LibraryScreen
import com.fiifiibooks.ui.ReaderScreen
import com.fiifiibooks.ui.theme.FiiFiiBooksTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = BookRepository(this)
        val importer = EpubImporter(this)
        val epubReader = EpubReader(this)

        setContent {
            FiiFiiBooksTheme {

                val books = remember {
                    mutableStateListOf<Book>().apply {
                        addAll(repository.getBooks())
                    }
                }

                var selectedBook by remember {
                    mutableStateOf<Book?>(null)
                }

                var epubContent by remember {
                    mutableStateOf<EpubContent?>(null)
                }

                var chapterIndex by remember {
                    mutableIntStateOf(0)
                }

                fun closeReader() {
                    selectedBook = null
                    epubContent = null
                    chapterIndex = 0
                }

                BackHandler(
                    enabled = selectedBook != null
                ) {
                    closeReader()
                }

                val epubPicker = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->

                    if (uri != null) {
                        val book = importer.importBook(uri)

                        if (book != null) {
                            repository.addBook(book)

                            books.clear()
                            books.addAll(repository.getBooks())

                            Toast.makeText(
                                this,
                                "Livre ajouté !",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                this,
                                "Impossible d'importer ce fichier EPUB.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }

                val currentBook = selectedBook
                val currentContent = epubContent

                if (currentBook != null && currentContent != null &&
                    currentContent.chapters.isNotEmpty()
                ) {
                    ReaderScreen(
                        bookTitle = currentContent.title,
                        chapter = currentContent.chapters[chapterIndex],
                        chapterIndex = chapterIndex,
                        totalChapters = currentContent.chapters.size,
                        onBack = { closeReader() },
                        onPreviousChapter = {
                            if (chapterIndex > 0) {
                                chapterIndex--

                                val updated = currentBook.copy(
                                    currentChapter = chapterIndex
                                )

                                repository.updateBook(updated)
                                selectedBook = updated
                            }
                        },
                        onNextChapter = {
                            if (chapterIndex < currentContent.chapters.lastIndex) {
                                chapterIndex++

                                val updated = currentBook.copy(
                                    currentChapter = chapterIndex
                                )

                                repository.updateBook(updated)
                                selectedBook = updated
                            }
                        }
                    )
                } else {
                    LibraryScreen(
                        books = books,
                        onImportBook = {
                            epubPicker.launch(
                                arrayOf("application/epub+zip")
                            )
                        },
                        onOpenBook = { book ->
                            try {
                                val content = epubReader.read(book.uri)

                                if (content.chapters.isEmpty()) {
                                    Toast.makeText(
                                        this,
                                        "Aucun chapitre lisible dans ce livre.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    selectedBook = book
                                    epubContent = content
                                    chapterIndex = book.currentChapter
                                        .coerceIn(
                                            0,
                                            content.chapters.lastIndex
                                        )
                                }
                            } catch (error: Exception) {
                                Toast.makeText(
                                    this,
                                    "Erreur de lecture : ${error.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    )
                }
            }
        }
    }
}
