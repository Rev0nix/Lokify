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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rev0nix.civictrack.R
import com.rev0nix.civictrack.theme.LokifyTheme
import kotlinx.coroutines.delay

@Composable
fun WelcomeSplashScreen(onFinish: () -> Unit) {
    val colors = LokifyTheme.colors
    val alphaAnim = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        delay(1400)
        alphaAnim.animateTo(0f, animationSpec = tween(300, easing = FastOutSlowInEasing))
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(alphaAnim.value)
            .background(colors.bgMain)
    ) {
        // Subtle Vidhana Soudha skyline silhouette blended into dark background
        Image(
            painter = painterResource(R.drawable.splash_bengaluru_bg),
            contentDescription = "Bengaluru Skyline",
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.24f)
        )

        // Smooth dark vignette over skyline
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to colors.bgMain,
                        0.45f to colors.bgMain.copy(alpha = 0.88f),
                        0.78f to colors.cardBg.copy(alpha = 0.72f),
                        1.0f to colors.bgMain
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.95f))

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(colors.cardBg)
                    .border(
                        width = 1.dp,
                        color = colors.border,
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
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.primaryText,
                letterSpacing = (-0.6).sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Report civic issues. Track real fixes.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = colors.secondaryText,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.weight(1.35f))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                CircularProgressIndicator(
                    color = colors.primary,
                    trackColor = colors.bgSecondary,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Loading civic updates...",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.mutedText
                    )
                }
            }
        }
    }
}
