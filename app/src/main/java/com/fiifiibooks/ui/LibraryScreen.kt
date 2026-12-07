
package com.fiifiibooks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiifiibooks.data.Book
import com.fiifiibooks.ui.theme.*

private val WoodDark = Color(0xFF24170F)
private val WoodMiddle = Color(0xFF60412B)
private val WoodLight = Color(0xFF926541)

private val BookColors = listOf(
    Color(0xFF702F2B),
    Color(0xFF244C3A),
    Color(0xFF283D68),
    Color(0xFF8A642D),
    Color(0xFF563B69),
    Color(0xFF315D60),
    Color(0xFF813F35),
    Color(0xFF39472A)
)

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
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(18.dp))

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

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "MA BIBLIOTHÈQUE",
            color = FiiWhite,
            fontSize = 11.sp,
            letterSpacing = 3.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onImportBook,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = FiiGreen,
                contentColor = FiiBlack
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "+ AJOUTER UN LIVRE EPUB",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MES ÉTAGÈRES",
                color = FiiWhite,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${books.size} livre(s)",
                color = FiiCyan,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (books.isEmpty()) {
            EmptyShelves()
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(26.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(books.chunked(5)) { shelfBooks ->
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(178.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            shelfBooks.forEachIndexed { index, book ->
                                BookSpine(
                                    book = book,
                                    index = index + books.indexOf(book),
                                    modifier = Modifier.weight(1f),
                                    onClick = { onOpenBook(book) }
                                )
                            }
                        }

                        ShelfBoard()
                    }
                }
            }
        }

        Text(
            text = "FiiFiiBooks • VERSION 1.0",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            color = FiiGrey,
            fontSize = 10.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BookSpine(
    book: Book,
    index: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bookColor = BookColors[index % BookColors.size]
    val bookHeight = 126 + (index % 4) * 10

    Box(
        modifier = modifier
            .height(bookHeight.dp)
            .shadow(7.dp, RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        bookColor.copy(alpha = 0.75f),
                        bookColor,
                        bookColor.copy(alpha = 0.85f)
                    )
                ),
                RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp)
            )
            .border(
                1.dp,
                Color.White.copy(alpha = 0.18f),
                RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 3.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(WoodLight.copy(alpha = 0.8f))
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = book.title,
                color = Color(0xFFFFE9BD),
                fontSize = 9.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (book.isFavorite) {
                Text(
                    text = "★",
                    color = FiiGreen,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(WoodLight.copy(alpha = 0.8f))
            )
        }
    }
}

@Composable
private fun ShelfBoard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(15.dp)
            .shadow(8.dp, RoundedCornerShape(3.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        WoodLight,
                        WoodMiddle,
                        WoodDark
                    )
                ),
                RoundedCornerShape(3.dp)
            )
            .border(
                1.dp,
                Color(0xFFB18A5A).copy(alpha = 0.4f),
                RoundedCornerShape(3.dp)
            )
    )
}

@Composable
private fun EmptyShelves() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        repeat(3) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(36.dp))
                ShelfBoard()
            }
        }

        Spacer(modifier = Modifier.height(35.dp))

        Text(
            text = "TES ÉTAGÈRES T'ATTENDENT",
            color = FiiGreen,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Ajoute tes premiers livres pour remplir ta bibliothèque.",
            color = FiiGrey,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}
