package com.rev0nix.civictrack.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.rev0nix.civictrack.theme.LokifyColors
import com.rev0nix.civictrack.ui.components.LokifyLogo
import kotlinx.coroutines.delay

@Composable
fun WelcomeSplashScreen(onFinish: () -> Unit) {
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(320, easing = FastOutSlowInEasing))
        delay(1400)
        alphaAnim.animateTo(0f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        onFinish()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "dots")
    val dot1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
        label = "d1"
    )
    val dot2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(tween(450, delayMillis = 140), RepeatMode.Reverse),
        label = "d2"
    )
    val dot3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(tween(450, delayMillis = 280), RepeatMode.Reverse),
        label = "d3"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(alphaAnim.value)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFEEF2FF),
                        LokifyColors.BgMain,
                        LokifyColors.BgMain
                    )
                )
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                Image(
                    painter = painterResource(R.drawable.hero_cover),
                    contentDescription = "Lokify Smart City Cover",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(24.dp))
            LokifyLogo(size = 58.dp, cornerRadius = 18.dp)
            Spacer(Modifier.height(14.dp))

            Text(
                text = "Lokify",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = LokifyColors.TextPrimary,
                letterSpacing = (-0.5).sp
            )

            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(LokifyColors.PrimaryIndigo, LokifyColors.SecondaryEmerald)
                        )
                    )
            )
            Spacer(Modifier.height(10.dp))

            Text(
                text = "Smart Municipal Grievance Tracker",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = LokifyColors.PrimaryIndigo,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Your city. Your voice. Real-time civic impact.",
                fontSize = 12.sp,
                color = LokifyColors.TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(
                    modifier = Modifier
                        .offset(y = dot1.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(LokifyColors.PrimaryIndigo)
                )
                Box(
                    modifier = Modifier
                        .offset(y = dot2.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF818CF8))
                )
                Box(
                    modifier = Modifier
                        .offset(y = dot3.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(LokifyColors.SecondaryEmerald)
                )
            }
        }
    }
}
