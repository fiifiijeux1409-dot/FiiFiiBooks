
package com.fiifiibooks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiifiibooks.data.Book
import com.fiifiibooks.ui.theme.*

@Composable
fun LibraryScreen(
    books: List<Book>,
    onImportBook: () -> Unit,
    onOpenBook: (Book) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FiiBlack)
            .padding(20.dp)
    ) {
        Text(
            text = "FiiFii",
            color = FiiGreen,
            fontSize = 34.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            text = "BOOKS",
            color = FiiCyan,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 6.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "TA BIBLIOTHÈQUE PERSONNELLE",
            color = FiiWhite,
            fontSize = 11.sp,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onImportBook,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = FiiGreen,
                contentColor = FiiBlack
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = "+ IMPORTER UN LIVRE EPUB",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "MES LIVRES",
                color = FiiWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${books.size} livre(s)",
                color = FiiCyan,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (books.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Aucun livre pour le moment",
                    color = FiiGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Importe tes propres EPUB pour remplir ta bibliothèque.",
                    color = FiiGrey,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = books,
                    key = { it.id }
                ) { book ->
                    Card(
                        onClick = { onOpenBook(book) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = FiiDark
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = book.title,
                                color = FiiGreen,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = book.author,
                                color = FiiGrey,
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (book.isFavorite) "★ Favori" else "Livre EPUB",
                                color = FiiCyan,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "FiiFiiBooks • VERSION 1.0",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            color = FiiGrey,
            fontSize = 10.sp
        )
    }
}
