
package com.fiifiibooks

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import com.fiifiibooks.data.Book
import com.fiifiibooks.data.BookRepository
import com.fiifiibooks.data.EpubImporter
import com.fiifiibooks.ui.LibraryScreen
import com.fiifiibooks.ui.theme.FiiFiiBooksTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = BookRepository(this)
        val importer = EpubImporter(this)

        setContent {
            FiiFiiBooksTheme {

                val books = remember {
                    mutableStateListOf<Book>().apply {
                        addAll(repository.getBooks())
                    }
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
                                "Livre ajouté à ta bibliothèque !",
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

                LibraryScreen(
                    books = books,
                    onImportBook = {
                        epubPicker.launch(
                            arrayOf("application/epub+zip")
                        )
                    },
                    onOpenBook = { book ->
                        Toast.makeText(
                            this,
                            "Livre sélectionné : ${book.title}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }
    }
}
