
package com.fiifiibooks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp, vertical = 30.dp)
        ) {
            Text(
                text = chapter.title,
                color = Color(0xFFD8BC8D),
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 31.sp
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = chapter.content,
                color = Color(0xFFE9E0D0),
                fontSize = 17.sp,
                lineHeight = 29.sp,
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(35.dp))
        }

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
                                Modifier.background(
                                    Color.Transparent
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickableIf(chapterIndex > 0, onPreviousChapter)
                )

                Text(
                    text = "SUIVANT ›",
                    color = if (chapterIndex < totalChapters - 1) {
                        FiiGreen
                    } else {
                        FiiGrey
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(8.dp)
                        .clickableIf(
                            chapterIndex < totalChapters - 1,
                            onNextChapter
                        )
                )
            }
        }
    }
}

private fun Modifier.clickableIf(
    enabled: Boolean,
    onClick: () -> Unit
): Modifier {
    return if (enabled) {
        this.then(
            Modifier.clickableWithoutRipple(onClick)
        )
    } else {
        this
    }
}
