package com.rev0nix.civictrack.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rev0nix.civictrack.R
import kotlinx.coroutines.delay

@Composable
fun WelcomeSplashScreen(onFinish: () -> Unit) {
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(280, easing = FastOutSlowInEasing))
        delay(1500)
        alphaAnim.animateTo(0f, animationSpec = tween(340, easing = FastOutSlowInEasing))
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(alphaAnim.value)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF031930),
                        Color(0xFF052D52),
                        Color(0xFF063E6E),
                        Color(0xFF031930)
                    )
                )
            )
    ) {
        // Bengaluru Vidhana Soudha & skyline architectural background near bottom
        Image(
            painter = painterResource(R.drawable.splash_bengaluru_bg),
            contentDescription = "Bengaluru Vidhana Soudha Skyline",
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.88f)
        )

        // Smooth Ocean Blue top-to-horizon atmospheric blend over backdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF031930),
                        0.40f to Color(0xE6042648),
                        0.68f to Color(0x55064E85),
                        0.86f to Color(0x99042544),
                        1.0f to Color(0xEA021426)
                    )
                )
        )

        // Atmospheric Ocean Blue halo glow behind center emblem
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x4D0EA5E9),
                            Color(0x220277BD),
                            Color.Transparent
                        ),
                        radius = 780f
                    )
                )
        )

        // Center Brand Identity
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.95f))

            // Exact same Ocean Blue Lokify App Logo
            Box(
                modifier = Modifier
                    .size(102.dp)
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = Color(0xFF38BDF8),
                        spotColor = Color(0xFF0EA5E9)
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .border(
                        width = 1.dp,
                        color = Color(0x55BAE6FD),
                        shape = RoundedCornerShape(26.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.lokify_logo),
                    contentDescription = "Lokify Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Lokify",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = (-0.6).sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Report • Track • Improve",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFBAE6FD),
                letterSpacing = 0.8.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.weight(1.35f))

            // Bottom loading indicator & Bengaluru message
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                CircularProgressIndicator(
                    color = Color(0xFF7DD3FC),
                    trackColor = Color(0x337DD3FC),
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Building a Better Bengaluru...",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE0F2FE),
                        letterSpacing = 0.2.sp
                    )
                }
            }
        }
    }
}
