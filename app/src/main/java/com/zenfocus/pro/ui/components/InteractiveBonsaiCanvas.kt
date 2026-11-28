package com.zenfocus.pro.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zenfocus.pro.ui.theme.DeepForestObsidian
import com.zenfocus.pro.ui.theme.EmeraldDeep
import com.zenfocus.pro.ui.theme.EmeraldGlow
import com.zenfocus.pro.ui.theme.EmeraldVibrant
import com.zenfocus.pro.ui.theme.JadeMist
import com.zenfocus.pro.ui.theme.SageMuted
import com.zenfocus.pro.ui.theme.SanctuaryCardSurface
import com.zenfocus.pro.ui.theme.WarmGold
import com.zenfocus.pro.ui.theme.WarmGoldSoft
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive Circular Glowing Bonsai Tree Canvas.
 *
 * - Tapping the Bonsai tree starts the focus countdown timer immediately (or pauses/resumes when running).
 * - As the timer progresses (0.0 -> 1.0), the Bonsai subtly illuminates, expands its emerald canopy,
 *   and radiates floating golden zen fireflies.
 */
@Composable
fun InteractiveBonsaiCanvas(
    isRunning: Boolean,
    isPaused: Boolean,
    progressFraction: Float,
    formattedTime: String,
    stageTitle: String,
    onBonsaiTapped: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bonsai_breathing")

    // 8.3-second breathing cycle matching the 0.12 Hz Om Chanting breath modulation
    val breathPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_pulse"
    )

    val fireflyPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "firefly_phase"
    )

    val animatedGrowth by animateFloatAsState(
        targetValue = if (isRunning) (0.28f + 0.72f * progressFraction) else 0.45f,
        animationSpec = tween(durationMillis = 600),
        label = "bonsai_growth"
    )

    val activeLuminance by animateFloatAsState(
        targetValue = when {
            isRunning && !isPaused -> 0.45f + 0.55f * progressFraction
            isRunning && isPaused -> 0.30f
            else -> 0.38f
        },
        animationSpec = tween(durationMillis = 500),
        label = "bonsai_luminance"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(296.dp)
            .clip(CircleShape)
            .testTag("bonsai_timer_canvas")
            .semantics {
                contentDescription = if (!isRunning) {
                    "Interactive Bonsai Tree Canvas. Tap to start focus timer ($formattedTime)"
                } else {
                    "Active Bonsai Focus Timer ($formattedTime remaining). Tap to pause or resume."
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = EmeraldGlow),
                role = Role.Button,
                onClick = onBonsaiTapped
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = (minOf(w, h) / 2f) - 14.dp.toPx()

            // 1. Deep Sanctuary radial aura background
            val auraRadius = (radius * 0.96f * if (isRunning && !isPaused) breathPulse else 1f)
                .coerceAtLeast(10f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmeraldGlow.copy(alpha = 0.22f * activeLuminance),
                        EmeraldDeep.copy(alpha = 0.28f),
                        SanctuaryCardSurface.copy(alpha = 0.92f),
                        DeepForestObsidian
                    ),
                    center = Offset(center.x, center.y - h * 0.05f),
                    radius = auraRadius
                ),
                radius = radius,
                center = center
            )

            // 2. Outer Zen Ensō track ring
            val ringStroke = 7.dp.toPx()
            drawCircle(
                color = EmeraldDeep.copy(alpha = 0.55f),
                radius = radius - ringStroke / 2f,
                center = center,
                style = Stroke(width = ringStroke)
            )

            // 3. Progress illumination arc around the Bonsai
            val sweepAngle = if (isRunning) {
                (progressFraction * 360f).coerceIn(6f, 360f)
            } else {
                360f
            }
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        EmeraldVibrant,
                        EmeraldGlow,
                        WarmGold,
                        EmeraldVibrant
                    ),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(center.x - radius + ringStroke / 2f, center.y - radius + ringStroke / 2f),
                size = Size((radius - ringStroke / 2f) * 2f, (radius - ringStroke / 2f) * 2f),
                style = Stroke(width = ringStroke, cap = StrokeCap.Round)
            )

            // 4. Bonsai ceramic pot & moss mound at lower third
            val potCenterY = h * 0.67f
            val potWidth = w * 0.34f
            val potHeight = h * 0.065f

            // Glowing moss bed on top of pot
            drawOval(
                brush = Brush.horizontalGradient(
                    colors = listOf(EmeraldDeep, EmeraldGlow.copy(alpha = 0.78f), EmeraldDeep)
                ),
                topLeft = Offset(center.x - potWidth * 0.48f, potCenterY - potHeight * 0.38f),
                size = Size(potWidth * 0.96f, potHeight * 0.55f)
            )

            // Ceramic Zen tray pot
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        WarmGold.copy(alpha = 0.85f),
                        Color(0xFF8C6D2E),
                        WarmGold.copy(alpha = 0.7f)
                    )
                ),
                topLeft = Offset(center.x - potWidth / 2f, potCenterY),
                size = Size(potWidth, potHeight),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )

            // 5. Sculpted S-curve Bonsai Trunk & Branches
            val trunkPath = Path().apply {
                moveTo(center.x - w * 0.045f, potCenterY + 2.dp.toPx())
                cubicTo(
                    center.x - w * 0.09f, h * 0.54f,
                    center.x + w * 0.06f, h * 0.46f,
                    center.x - w * 0.01f, h * 0.33f
                )
                lineTo(center.x + w * 0.025f, h * 0.33f)
                cubicTo(
                    center.x + w * 0.10f, h * 0.46f,
                    center.x - w * 0.04f, h * 0.55f,
                    center.x + w * 0.05f, potCenterY + 2.dp.toPx()
                )
                close()
            }
            drawPath(
                path = trunkPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        WarmGoldSoft,
                        WarmGold,
                        Color(0xFF7C5E24)
                    )
                )
            )

            // Left branch, Right branch, and Upper Crown branch
            val branchStroke = 5.5.dp.toPx()
            // Left lower branch
            val leftBranch = Path().apply {
                moveTo(center.x - w * 0.03f, h * 0.52f)
                quadraticTo(
                    center.x - w * 0.14f, h * 0.49f,
                    center.x - w * 0.20f, h * 0.44f
                )
            }
            drawPath(
                path = leftBranch,
                color = WarmGold.copy(alpha = 0.9f),
                style = Stroke(width = branchStroke, cap = StrokeCap.Round)
            )

            // Right middle branch
            val rightBranch = Path().apply {
                moveTo(center.x + w * 0.02f, h * 0.45f)
                quadraticTo(
                    center.x + w * 0.14f, h * 0.43f,
                    center.x + w * 0.21f, h * 0.39f
                )
            }
            drawPath(
                path = rightBranch,
                color = WarmGold.copy(alpha = 0.9f),
                style = Stroke(width = branchStroke, cap = StrokeCap.Round)
            )

            // Left upper branch
            val upperLeftBranch = Path().apply {
                moveTo(center.x - w * 0.01f, h * 0.39f)
                quadraticTo(
                    center.x - w * 0.10f, h * 0.35f,
                    center.x - w * 0.14f, h * 0.32f
                )
            }
            drawPath(
                path = upperLeftBranch,
                color = WarmGold.copy(alpha = 0.85f),
                style = Stroke(width = branchStroke * 0.8f, cap = StrokeCap.Round)
            )

            // 6. Luminous Bonsai Foliage Clusters (scale & brighten with timer progress)
            val canopyScale = (0.72f + 0.36f * animatedGrowth) *
                (if (isRunning && !isPaused) (0.96f + 0.04f * breathPulse) else 1f)

            val clusters = listOf(
                Triple(Offset(center.x - w * 0.20f, h * 0.43f), w * 0.11f, 0.0f),
                Triple(Offset(center.x + w * 0.21f, h * 0.38f), w * 0.115f, 0.2f),
                Triple(Offset(center.x - w * 0.14f, h * 0.31f), w * 0.105f, 0.4f),
                Triple(Offset(center.x + w * 0.12f, h * 0.29f), w * 0.105f, 0.55f),
                Triple(Offset(center.x, h * 0.24f), w * 0.145f, 0.7f)
            )

            clusters.forEach { (clusterCenter, baseRadius, threshold) ->
                val clusterRadius = (baseRadius * canopyScale).coerceAtLeast(8f)
                val isClusterIlluminated = !isRunning || progressFraction >= threshold

                // Outer bioluminescent halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            EmeraldGlow.copy(alpha = if (isClusterIlluminated) 0.50f * activeLuminance else 0.18f),
                            Color.Transparent
                        ),
                        center = clusterCenter,
                        radius = clusterRadius * 1.45f
                    ),
                    radius = clusterRadius * 1.45f,
                    center = clusterCenter
                )

                // Layered Zen foliage cloud pad
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = if (isClusterIlluminated) {
                            listOf(
                                JadeMist.copy(alpha = 0.88f),
                                EmeraldGlow,
                                EmeraldVibrant,
                                EmeraldDeep
                            )
                        } else {
                            listOf(
                                EmeraldVibrant.copy(alpha = 0.65f),
                                EmeraldDeep,
                                SanctuaryCardSurface
                            )
                        }
                    ),
                    topLeft = Offset(
                        clusterCenter.x - clusterRadius,
                        clusterCenter.y - clusterRadius * 0.62f
                    ),
                    size = Size(clusterRadius * 2f, clusterRadius * 1.24f)
                )
            }

            // 7. Orbiting Golden Zen Fireflies when timer is active or glowing
            val fireflyCount = if (isRunning) (3 + (progressFraction * 6).toInt()) else 4
            for (idx in 0 until fireflyCount) {
                val angle = fireflyPhase + (idx * (2f * PI / fireflyCount)).toFloat()
                val orbitR = radius * (0.48f + 0.16f * sin(angle * 1.5f))
                val fx = center.x + cos(angle) * orbitR
                val fy = (center.y - h * 0.08f) + sin(angle) * (orbitR * 0.65f)

                drawCircle(
                    color = WarmGoldSoft.copy(alpha = 0.75f * activeLuminance),
                    radius = 3.5.dp.toPx(),
                    center = Offset(fx, fy)
                )
                drawCircle(
                    color = WarmGold.copy(alpha = 0.25f * activeLuminance),
                    radius = 8.dp.toPx(),
                    center = Offset(fx, fy)
                )
            }
        }

        // Bottom overlay inside the Bonsai Circle showing timer readout & tap prompt
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 22.dp)
        ) {
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = com.zenfocus.pro.ui.theme.JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = JadeMist,
                modifier = Modifier.testTag("timer_countdown_text")
            )

            Spacer(modifier = Modifier.height(2.dp))

            Surface(
                color = DeepForestObsidian.copy(alpha = 0.78f),
                shape = CircleShape
            ) {
                Text(
                    text = when {
                        !isRunning -> "TAP BONSAI TO START"
                        isPaused -> "PAUSED • TAP TO RESUME"
                        else -> stageTitle.uppercase()
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isRunning && !isPaused) EmeraldGlow else WarmGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}
