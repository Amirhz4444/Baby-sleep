package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldBright
import com.example.ui.theme.NightMidnight
import com.example.ui.theme.NightNavy
import com.example.ui.theme.NightSurfaceHigh
import com.example.ui.theme.WarmCream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private data class StarSpec(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phase: Float,
)

@Composable
fun StarryNightBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val stars = remember {
        listOf(
            StarSpec(0.08f, 0.06f, 1.8f, 0.0f),
            StarSpec(0.22f, 0.11f, 1.2f, 1.1f),
            StarSpec(0.36f, 0.04f, 2.0f, 2.4f),
            StarSpec(0.55f, 0.09f, 1.4f, 0.7f),
            StarSpec(0.71f, 0.05f, 1.7f, 1.9f),
            StarSpec(0.86f, 0.10f, 2.2f, 3.0f),
            StarSpec(0.93f, 0.22f, 1.3f, 0.4f),
            StarSpec(0.14f, 0.25f, 1.5f, 2.0f),
            StarSpec(0.45f, 0.20f, 1.1f, 1.5f),
            StarSpec(0.78f, 0.31f, 1.4f, 2.7f),
            StarSpec(0.06f, 0.44f, 1.3f, 0.9f),
            StarSpec(0.90f, 0.49f, 1.6f, 1.8f),
            StarSpec(0.27f, 0.62f, 1.2f, 2.2f),
            StarSpec(0.68f, 0.72f, 1.5f, 0.5f),
            StarSpec(0.12f, 0.80f, 1.4f, 1.3f),
            StarSpec(0.84f, 0.84f, 1.9f, 2.6f),
            StarSpec(0.49f, 0.89f, 1.2f, 0.2f),
        )
    }

    val infinite = rememberInfiniteTransition(label = "stars")
    val twinklePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "twinklePhase",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NightMidnight,
                        NightNavy,
                        Color(0xFF13223D),
                        NightMidnight,
                    ),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft radial ambient glow behind top half
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LanternGold.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.24f),
                    radius = size.minDimension * 0.68f,
                ),
                radius = size.minDimension * 0.68f,
                center = Offset(size.width * 0.5f, size.height * 0.24f),
            )

            stars.forEach { star ->
                val alpha = 0.22f + 0.55f * abs(sin(twinklePhase + star.phase))
                drawCircle(
                    color = WarmCream.copy(alpha = alpha),
                    radius = star.radiusDp.dp.toPx(),
                    center = Offset(
                        x = size.width * star.xFraction,
                        y = size.height * star.yFraction,
                    ),
                )
            }
        }
        content()
    }
}

@Composable
fun GlowingMoonArtwork(
    isPlaying: Boolean,
    size: Dp = 204.dp,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "moonPulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    val outerScale = if (isPlaying) pulse else 1f
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_player_moon)
    } else {
        null
    }

    Box(
        modifier = modifier.size(size + 36.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Outer ambient warm halo
        Box(
            modifier = Modifier
                .size(size + 30.dp)
                .scale(outerScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            LanternGold.copy(alpha = if (isPlaying) 0.26f else 0.14f),
                            LanternGold.copy(alpha = if (isPlaying) 0.08f else 0.03f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        // Framed circular night moon artwork (scaled slightly to trim white outer margin cleanly)
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            LanternGoldBright.copy(alpha = 0.72f),
                            LanternGold.copy(alpha = 0.25f),
                            LanternGoldBright.copy(alpha = 0.55f),
                        ),
                    ),
                    shape = CircleShape,
                )
                .background(NightMidnight),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = R.drawable.img_player_moon,
                contentDescription = stringResource(R.string.cd_moon_art),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.16f),
            )
        }
    }
}

@Composable
fun AnimatedAudioWaveform(
    isActive: Boolean,
    amplitude: Float = 0.6f,
    barCount: Int = 18,
    maxHeight: Dp = 44.dp,
    barColor: Color = LanternGold,
    inactiveColor: Color = NightSurfaceHigh,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "waveform")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wavePhase",
    )

    Row(
        modifier = modifier.height(maxHeight),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until barCount) {
            val centerFactor = 1f - abs((i - (barCount - 1) / 2f) / (barCount / 2f)) * 0.55f
            val heightFraction = if (isActive) {
                val wave = 0.35f + 0.65f * abs(sin(phase + i * 0.58f))
                (0.18f + wave * amplitude.coerceIn(0.22f, 1f) * centerFactor).coerceIn(0.16f, 1f)
            } else {
                0.16f + 0.08f * centerFactor
            }

            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(maxHeight * heightFraction)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isActive) barColor else inactiveColor),
            )
        }
    }
}

@Composable
fun SoftBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
