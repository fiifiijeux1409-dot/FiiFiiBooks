
package com.fiifiibooks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FiiFiiBooksApp()
        }
    }
}

private val BackgroundBlack = Color(0xFF080B0B)
private val NeonGreen = Color(0xFFB7CF48)
private val NeonCyan = Color(0xFF00E5F2)
private val SoftWhite = Color(0xFFF2F5E9)

@Composable
fun FiiFiiBooksApp() {

    MaterialTheme {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = BackgroundBlack
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundBlack),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "FiiFii",
                        color = NeonGreen,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "BOOKS",
                        color = NeonCyan,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 8.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "TA BIBLIOTHÈQUE PREND VIE",
                        color = SoftWhite,
                        fontSize = 12.sp,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(40.dp))

                    Text(
                        text = "BIENTÔT...",
                        color = NeonGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                }
            }
        }
    }
}
