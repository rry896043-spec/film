package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.NegmGold
import com.example.ui.theme.NegmRed
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Interactive Netflix-inspired cinematic intro splash with:
 * - Pulsing radial crimson/gold spotlight vignette
 * - Expanding vertical cinema light-beam slice
 * - Dramatic VN emblem zoom-in with glowing aura ring
 * - Sweeping metallic light sheen across the NEGM MOVIES VIP wordmark
 * - Tap-anywhere or "دخول العرض" interactive dismissal
 */
@Composable
fun CinematicIntroSplash(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val beamProgress = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.45f) }
    val logoAlpha = remember { Animatable(0f) }
    val haloAlpha = remember { Animatable(0f) }
    val wordmarkAlpha = remember { Animatable(0f) }
    val wordmarkOffset = remember { Animatable(0f) }
    val sheenProgress = remember { Animatable(-0.6f) }
    val barProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        beamProgress.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
        coroutineScope {
            launch {
                logoAlpha.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
            }
            launch {
                logoScale.animateTo(1.06f, tween(durationMillis = 680, easing = FastOutSlowInEasing))
                logoScale.animateTo(1f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            }
            launch {
                haloAlpha.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
            }
            launch {
                barProgress.animateTo(1f, tween(durationMillis = 1900, easing = LinearEasing))
            }
        }
        coroutineScope {
            launch {
                wordmarkAlpha.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
            }
            launch {
                wordmarkOffset.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
            }
            launch {
                sheenProgress.animateTo(1.6f, tween(durationMillis = 950, easing = FastOutSlowInEasing))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("cinematic_intro_splash"),
        contentAlignment = Alignment.Center
    ) {
        // Radial spotlight + vertical cinema beam slice
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val maxR = size.maxDimension * 0.65f

            if (haloAlpha.value > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NegmRed.copy(alpha = 0.34f * haloAlpha.value),
                            NegmGold.copy(alpha = 0.14f * haloAlpha.value),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR
                    ),
                    radius = maxR,
                    center = center
                )
            }

            // Dramatic expanding vertical light ribbons (Netflix-like slit reveal)
            val beamWidth = (size.width * 0.55f) * beamProgress.value
            if (beamWidth > 2f) {
                val fade = (1f - (haloAlpha.value * 0.72f)).coerceIn(0.18f, 1f)
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            NegmRed.copy(alpha = 0.42f * fade),
                            NegmGold.copy(alpha = 0.28f * fade),
                            NegmRed.copy(alpha = 0.42f * fade),
                            Color.Transparent
                        ),
                        startX = center.x - beamWidth / 2f,
                        endX = center.x + beamWidth / 2f
                    ),
                    topLeft = Offset(center.x - beamWidth / 2f, 0f),
                    size = androidx.compose.ui.geometry.Size(beamWidth, size.height)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glowing VN Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            ) {
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    NegmRed.copy(alpha = 0.42f * haloAlpha.value),
                                    NegmGold.copy(alpha = 0.14f * haloAlpha.value),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(id = R.drawable.vn_logo_mark),
                    contentDescription = "NEGM MOVIES VN Logo",
                    modifier = Modifier
                        .size(126.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                listOf(NegmRed, NegmGold, NegmRed)
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Wordmark with metallic light sheen sweep
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(wordmarkAlpha.value)
                    .drawWithContent {
                        drawContent()
                        val sx = size.width * sheenProgress.value
                        if (sheenProgress.value in -0.5f..1.5f) {
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.32f),
                                        NegmGold.copy(alpha = 0.25f),
                                        Color.Transparent
                                    ),
                                    start = Offset(sx - 60f, 0f),
                                    end = Offset(sx + 60f, size.height)
                                )
                            )
                        }
                    }
            ) {
                Text(
                    text = "NEGM MOVIES",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        letterSpacing = 5.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "VIP  •  شركة النجم للأفلام",
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = NegmGold
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Sleek shimmering progress line
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .width((180f * barProgress.value).dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.horizontalGradient(listOf(NegmRed, NegmGold, NegmRed))
                        )
                )
            }
        }

        // Interactive skip / enter pill at bottom
        Surface(
            color = Color.White.copy(alpha = 0.1f),
            shape = RoundedCornerShape(24.dp),
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp)
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
                .testTag("intro_skip_button")
        ) {
            Text(
                text = "دخول العرض  ‹",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
            )
        }
    }
}
