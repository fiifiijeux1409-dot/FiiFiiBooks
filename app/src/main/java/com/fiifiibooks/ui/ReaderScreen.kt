
package com.fiifiibooks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fiifiibooks.data.EpubChapter
import com.fiifiibooks.ui.theme.*

@Composable
fun ReaderScreen(
    bookTitle: String,
    chapter: EpubChapter,
    chapterIndex: Int,
    totalChapters: Int,
    onBack: () -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit
) {
    val pages = paginateText(chapter.content)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF17130F))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF211A14))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text(
                    text = "‹",
                    color = FiiGreen,
                    fontSize = 32.sp
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = bookTitle,
                    color = FiiWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Text(
                    text = "FiiFiiBooks",
                    color = FiiCyan,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp
                )
            }
        }

        Text(
            text = chapter.title,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            color = Color(0xFFD8BC8D),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        PageTurn(
            pages = pages,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF211A14))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CHAPITRE ${chapterIndex + 1} / $totalChapters",
                color = FiiCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "‹ PRÉCÉDENT",
                    color = if (chapterIndex > 0) FiiGreen else FiiGrey,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(8.dp)
                        .then(
                            if (chapterIndex > 0) {
                                Modifier
                            } else {
                                Modifier
                            }
                        )
                )

                Text(
                    text = "SUIVANT ›",
                    color = if (chapterIndex < totalChapters - 1) {
                        FiiGreen
                    } else {
                        FiiGrey
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onPreviousChapter,
                    enabled = chapterIndex > 0
                ) {
                    Text(
                        text = "‹",
                        color = if (chapterIndex > 0) FiiGreen else FiiGrey,
                        fontSize = 26.sp
                    )
                }

                IconButton(
                    onClick = onNextChapter,
                    enabled = chapterIndex < totalChapters - 1
                ) {
                    Text(
                        text = "›",
                        color = if (chapterIndex < totalChapters - 1) {
                            FiiGreen
                        } else {
                            FiiGrey
                        },
                        fontSize = 26.sp
                    )
                }
            }
        }
    }
}

private fun paginateText(
    content: String,
    maxCharacters: Int = 850
): List<String> {
    val paragraphs = content
        .split(Regex("\\n+"))
        .map { it.trim() }
        .filter { it.isNotBlank() }

    if (paragraphs.isEmpty()) {
        return listOf(" ")
    }

    val pages = mutableListOf<String>()
    var currentPage = StringBuilder()

    paragraphs.forEach { paragraph ->
        val words = paragraph.split(Regex("\\s+"))

        words.forEach { word ->
            val addition = if (currentPage.isEmpty()) word else " $word"

            if (currentPage.length + addition.length > maxCharacters &&
                currentPage.isNotEmpty()
            ) {
                pages.add(currentPage.toString())
                currentPage = StringBuilder(word)
            } else {
                currentPage.append(addition)
            }
        }

        currentPage.append("\n\n")
    }

    if (currentPage.isNotEmpty()) {
        pages.add(currentPage.toString().trim())
    }

    return pages.ifEmpty { listOf(" ") }
}
