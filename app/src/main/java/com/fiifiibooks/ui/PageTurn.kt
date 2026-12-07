
package com.fiifiibooks.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset

@Composable
fun PageTurn(
    pages: List<String>,
    modifier: Modifier = Modifier,
    onPageChanged: (Int) -> Unit = {}
) {
    if (pages.isEmpty()) return

    var currentPage by remember(pages) {
        mutableIntStateOf(0)
    }

    var rotationTarget by remember {
        mutableFloatStateOf(0f)
    }

    val rotation by animateFloatAsState(
        targetValue = rotationTarget,
        animationSpec = tween(
            durationMillis = 350,
            easing = FastOutSlowInEasing
        ),
        finishedListener = {
            if (rotationTarget != 0f) {
                currentPage = (currentPage + 1).coerceIn(
                    0,
                    pages.lastIndex
                )
                onPageChanged(currentPage)
                rotationTarget = 0f
            }
        },
        label = "pageRotation"
    )

    LaunchedEffect(pages) {
        currentPage = 0
        rotationTarget = 0f
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF211A14))
            .pointerInput(currentPage, pages.size, rotationTarget) {
                var dragDistance = 0f

                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount ->
                        dragDistance += amount
                    },
                    onDragEnd = {
                        if (dragDistance < -65f &&
                            currentPage < pages.lastIndex
                        ) {
                            rotationTarget = 180f
                        } else if (dragDistance > 65f &&
                            currentPage > 0
                        ) {
                            currentPage--
                            onPageChanged(currentPage)
                        }

                        dragDistance = 0f
                    }
                )
            }
            .padding(22.dp)
    ) {
        Text(
            text = pages[currentPage],
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 24 * density
                },
            color = Color(0xFFE9E0D0),
            fontSize = 17.sp,
            lineHeight = 29.sp,
            textAlign = TextAlign.Start
        )

        Text(
            text = "${currentPage + 1} / ${pages.size}",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp),
            color = Color(0xFFD8BC8D),
            fontSize = 11.sp
        )
    }
}
