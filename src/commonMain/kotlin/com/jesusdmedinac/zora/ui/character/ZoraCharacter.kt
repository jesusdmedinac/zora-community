package com.jesusdmedinac.zora.ui.character

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jesusdmedinac.zora.ui.theme.ZoraTheme
import com.jesusdmedinac.zora.ui.theme.ZoraTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Parametric emotional/operational states for the living Zora Character.
 * Strictly synchronized with `docs/design/character/states.json`.
 */
enum class ZoraCharacterState {
    IDLE,
    THINKING,
    HAPPY,
    CURIOUS,
    ATTENTION,
    VOICE,
    SLEEPING,
}

private data class EyeTarget(
    val sweep: Float = 270f,
    val direction: Float = 270f,
    val radius: Float = 1.0f,
    val strokeWidth: Float = 0.35f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val opacity: Float = 1f,
    val needle: Float = 0f,
    val color: Color = ZoraTokens.ZoraEyeIdle,
)

private class EyeRuntime(initial: EyeTarget) {
    var sweep: Float = initial.sweep
    var direction: Float = initial.direction
    var radius: Float = initial.radius
    var strokeWidth: Float = initial.strokeWidth
    var offsetX: Float = initial.offsetX
    var offsetY: Float = initial.offsetY
    var opacity: Float = initial.opacity
    var needle: Float = initial.needle
    var color: Color = initial.color

    fun lerpTo(target: EyeTarget, factor: Float) {
        sweep += (target.sweep - sweep) * factor
        direction += (target.direction - direction) * factor
        radius += (target.radius - radius) * factor
        strokeWidth += (target.strokeWidth - strokeWidth) * factor
        offsetX += (target.offsetX - offsetX) * factor
        offsetY += (target.offsetY - offsetY) * factor
        opacity += (target.opacity - opacity) * factor
        needle += (target.needle - needle) * factor
        color = lerpColor(color, target.color, factor)
    }
}

private fun baseTargetsFor(state: ZoraCharacterState, swappedCurious: Boolean): Pair<EyeTarget, EyeTarget> {
    return when (state) {
        ZoraCharacterState.IDLE -> EyeTarget() to EyeTarget()
        ZoraCharacterState.THINKING -> {
            val t = EyeTarget(color = ZoraTokens.ZoraEyeThinking)
            t to t
        }
        ZoraCharacterState.HAPPY -> {
            val t = EyeTarget(sweep = 150f, strokeWidth = 0.42f, offsetY = -0.23f)
            t to t
        }
        ZoraCharacterState.CURIOUS -> {
            val leftSweep = if (swappedCurious) 200f else 320f
            val rightSweep = if (swappedCurious) 320f else 200f
            EyeTarget(sweep = leftSweep) to EyeTarget(sweep = rightSweep)
        }
        ZoraCharacterState.ATTENTION -> {
            val t = EyeTarget(sweep = 360f, radius = 0.92f, color = ZoraTokens.ZoraEyeAttention)
            t to t
        }
        ZoraCharacterState.VOICE -> {
            val t = EyeTarget(radius = 0.85f, strokeWidth = 0.27f, opacity = 0.75f, needle = 1f)
            t to t
        }
        ZoraCharacterState.SLEEPING -> {
            val t = EyeTarget(sweep = 120f, direction = 90f, strokeWidth = 0.27f, opacity = 0.45f, offsetY = 0.23f)
            t to t
        }
    }
}

private fun thinkingTargetsAt(loopTimeS: Float): Pair<EyeTarget, EyeTarget> {
    val c = ZoraTokens.ZoraEyeThinking
    return when {
        loopTimeS < 1.6f -> {
            val t = EyeTarget(sweep = 170f, offsetX = 0.23f, offsetY = -0.19f, color = c)
            t to t
        }
        loopTimeS < 3.2f -> {
            EyeTarget(sweep = 270f, offsetX = 0.35f, offsetY = -0.08f, color = c) to
                EyeTarget(sweep = 120f, offsetX = 0.35f, offsetY = 0.04f, color = c)
        }
        loopTimeS < 3.6f -> {
            val t = EyeTarget(sweep = 220f, offsetX = 0f, offsetY = 0f, color = c)
            t to t
        }
        loopTimeS < 5.2f -> {
            EyeTarget(sweep = 120f, offsetX = -0.35f, offsetY = 0.04f, color = c) to
                EyeTarget(sweep = 270f, offsetX = -0.35f, offsetY = -0.08f, color = c)
        }
        loopTimeS < 5.6f -> {
            val t = EyeTarget(sweep = 230f, offsetX = 0f, offsetY = 0f, color = c)
            t to t
        }
        else -> {
            val t = EyeTarget(sweep = 240f, offsetX = 0f, offsetY = 0f, color = c)
            t to t
        }
    }
}

private fun blinkMultiplierAt(elapsedS: Float): Float {
    // 0.05s fadeOut -> 0.04s holdAtZero -> 0.07s fadeIn (total 0.16s)
    return when {
        elapsedS < 0f -> 1f
        elapsedS < 0.05f -> 1f - (elapsedS / 0.05f)
        elapsedS < 0.09f -> 0f
        elapsedS < 0.16f -> (elapsedS - 0.09f) / 0.07f
        else -> 1f
    }
}

private fun easeInOutQuad(t: Float): Float {
    val clamped = t.coerceIn(0f, 1f)
    return if (clamped < 0.5f) {
        2f * clamped * clamped
    } else {
        1f - (-2f * clamped + 2f) * (-2f * clamped + 2f) / 2f
    }
}

/**
 * Living Zora Character Composable: two instrument-cluster light arcs floating on a dark canvas.
 *
 * Implements `docs/design/character/states.json` & `reactions.json`:
 * - Ignition appear sweep (`0 -> 1.12 -> 1.0` in 0.95s)
 * - Exponential parameter & RGB color interpolation (`min(1, dt * 6)`)
 * - Opacity-flicker blinking & signature double blink (auto + on tap)
 * - 6.8s asymmetric `THINKING` choreography
 * - Simplified geometry automatically below 32dp height
 */
@Composable
fun ZoraCharacter(
    state: ZoraCharacterState = ZoraCharacterState.IDLE,
    modifier: Modifier = Modifier,
    eyeRadius: Dp = 20.dp,
    animated: Boolean = true,
    playIgnitionSweep: Boolean = true,
    voiceLevel: Float = 0f,
    onTap: (() -> Unit)? = null,
) {
    val totalWidth = eyeRadius * 6.35f
    val totalHeight = eyeRadius * 2.06f
    val isSimplified = totalHeight < 32.dp

    val initialPair = remember(state) { baseTargetsFor(state, swappedCurious = false) }
    val leftEye = remember { EyeRuntime(initialPair.first) }
    val rightEye = remember { EyeRuntime(initialPair.second) }

    var frameTick by remember { mutableIntStateOf(0) }
    var tapBlinkTrigger by remember { mutableIntStateOf(0) }
    var appearMultiplier by remember { mutableFloatStateOf(if (animated && playIgnitionSweep) 0f else 1f) }
    var appearOpacity by remember { mutableFloatStateOf(if (animated && playIgnitionSweep) 0f else 1f) }
    var blinkOpacity by remember { mutableFloatStateOf(1f) }
    var breatheOpacity by remember { mutableFloatStateOf(1f) }
    val currentState by rememberUpdatedState(state)

    LaunchedEffect(animated, state) {
        if (!animated) {
            val (l, r) = baseTargetsFor(state, swappedCurious = false)
            leftEye.lerpTo(l, 1f)
            rightEye.lerpTo(r, 1f)
            appearMultiplier = 1f
            appearOpacity = 1f
            blinkOpacity = 1f
            breatheOpacity = 1f
            frameTick++
        }
    }

    LaunchedEffect(animated, isSimplified) {
        if (!animated) return@LaunchedEffect

        var lastNanos = 0L
        var elapsedTotalS = 0f
        var stateElapsedS = 0f
        var lastState = currentState
        var lastTapTrigger = tapBlinkTrigger
        var nextAutoBlinkS = Random.nextFloat() * 3f + 3f

        // Active blink queue (each entry is a start timestamp in elapsedTotalS)
        val blinkStarts = mutableListOf<Float>()
        var lastThinkingBlinkPhase = -1

        while (true) {
            withFrameNanos { nowNanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.1f)
                lastNanos = nowNanos
                elapsedTotalS += dt

                if (currentState != lastState) {
                    lastState = currentState
                    stateElapsedS = 0f
                    lastThinkingBlinkPhase = -1
                } else {
                    stateElapsedS += dt
                }

                // Handle tap double-blink reaction (suppressed in VOICE mode)
                if (tapBlinkTrigger != lastTapTrigger) {
                    lastTapTrigger = tapBlinkTrigger
                    if (currentState != ZoraCharacterState.VOICE) {
                        blinkStarts.add(elapsedTotalS)
                        blinkStarts.add(elapsedTotalS + 0.26f)
                    }
                }

                // Appear ignition sweep (0.95s: 0 -> 1.12 at t=0.6 -> 1.0 at t=1.0)
                if (playIgnitionSweep && elapsedTotalS < 0.95f) {
                    val u = elapsedTotalS / 0.95f
                    appearMultiplier = if (u < 0.6f) {
                        1.12f * easeInOutQuad(u / 0.6f)
                    } else {
                        1.12f - 0.12f * easeInOutQuad((u - 0.6f) / 0.4f)
                    }
                    appearOpacity = (u / 0.25f).coerceIn(0f, 1f)
                } else {
                    appearMultiplier = 1f
                    appearOpacity = 1f
                }

                // Target eye parameters
                val (targetL, targetR) = when (currentState) {
                    ZoraCharacterState.THINKING -> {
                        val loopS = stateElapsedS % 6.8f
                        val phaseIndex = when {
                            loopS >= 5.2f -> 2
                            loopS >= 3.2f -> 1
                            loopS >= 1.2f -> 0
                            else -> -1
                        }
                        if (phaseIndex != -1 && phaseIndex != lastThinkingBlinkPhase) {
                            lastThinkingBlinkPhase = phaseIndex
                            blinkStarts.add(elapsedTotalS)
                            blinkStarts.add(elapsedTotalS + 0.26f)
                        } else if (loopS < 1.2f) {
                            lastThinkingBlinkPhase = -1
                        }
                        thinkingTargetsAt(loopS)
                    }
                    ZoraCharacterState.CURIOUS -> baseTargetsFor(currentState, swappedCurious = stateElapsedS >= 2.0f)
                    else -> baseTargetsFor(currentState, swappedCurious = false)
                }

                val lerpFactor = min(1f, dt * 6f)
                leftEye.lerpTo(targetL, lerpFactor)
                rightEye.lerpTo(targetR, lerpFactor)

                // Automatic blink for states with blink = true
                val autoBlinkEnabled = currentState == ZoraCharacterState.IDLE ||
                    currentState == ZoraCharacterState.HAPPY ||
                    currentState == ZoraCharacterState.CURIOUS
                if (autoBlinkEnabled && elapsedTotalS >= nextAutoBlinkS) {
                    blinkStarts.add(elapsedTotalS)
                    if (Random.nextFloat() < 0.35f) {
                        blinkStarts.add(elapsedTotalS + 0.26f)
                    }
                    nextAutoBlinkS = elapsedTotalS + 3f + Random.nextFloat() * 3f
                }

                // Evaluate active blinks
                var blinkMult = 1f
                val iter = blinkStarts.iterator()
                while (iter.hasNext()) {
                    val start = iter.next()
                    val age = elapsedTotalS - start
                    if (age > 0.18f) {
                        iter.remove()
                    } else if (age >= 0f) {
                        blinkMult = min(blinkMult, blinkMultiplierAt(age))
                    }
                }
                blinkOpacity = blinkMult

                // Breathing opacity
                val (amp, hz) = if (isSimplified) {
                    0f to 0f
                } else {
                    when (currentState) {
                        ZoraCharacterState.IDLE -> 0.08f to 0.5f
                        ZoraCharacterState.HAPPY -> 0.05f to 0.8f
                        ZoraCharacterState.CURIOUS -> 0.06f to 0.7f
                        ZoraCharacterState.ATTENTION -> 0.25f to 1.2f
                        ZoraCharacterState.SLEEPING -> 0.10f to 0.25f
                        ZoraCharacterState.THINKING, ZoraCharacterState.VOICE -> 0f to 0f
                    }
                }
                breatheOpacity = if (amp > 0f && hz > 0f) {
                    1f - amp * (0.5f + 0.5f * sin(2.0 * PI * hz * elapsedTotalS).toFloat())
                } else {
                    1f
                }

                frameTick++
            }
        }
    }

    val interactiveModifier = if (animated) {
        modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Image,
            onClick = {
                tapBlinkTrigger++
                onTap?.invoke()
            },
        )
    } else {
        modifier
    }

    Canvas(
        modifier = interactiveModifier
            .size(width = totalWidth, height = totalHeight)
            .semantics { contentDescription = "Zora copilot character" },
    ) {
        // Trigger recomposition/redraw per animation frame
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTick

        val rPx = eyeRadius.toPx()
        val centerY = size.height / 2f
        val leftCenterX = size.width / 2f - 2f * rPx
        val rightCenterX = size.width / 2f + 2f * rPx

        fun drawEye(eye: EyeRuntime, baseCenterX: Float) {
            val drawRadius = rPx * eye.radius
            val drawStroke = rPx * if (isSimplified) 0.6f else eye.strokeWidth
            val drawSweep = (if (isSimplified) 250f else eye.sweep) * appearMultiplier
            val drawOpacity = (eye.opacity * appearOpacity * blinkOpacity * breatheOpacity).coerceIn(0f, 1f)
            if (drawSweep <= 0.5f || drawOpacity <= 0.01f) return

            val cx = baseCenterX + eye.offsetX * rPx
            val cy = centerY + eye.offsetY * rPx
            val startAngle = eye.direction - drawSweep / 2f
            val arcColor = eye.color.copy(alpha = drawOpacity)

            drawArc(
                color = arcColor,
                startAngle = startAngle,
                sweepAngle = drawSweep,
                useCenter = false,
                topLeft = Offset(cx - drawRadius, cy - drawRadius),
                size = Size(drawRadius * 2f, drawRadius * 2f),
                style = Stroke(width = drawStroke, cap = StrokeCap.Round),
            )

            // Voice mode level needle
            if (!isSimplified && eye.needle > 0.01f) {
                val clampedLevel = voiceLevel.coerceIn(0f, 1f)
                val needleDeg = startAngle + clampedLevel * drawSweep
                val needleRad = needleDeg * (PI / 180.0)
                val needleLen = 0.78f * rPx
                val endX = cx + (cos(needleRad) * needleLen).toFloat()
                val endY = cy + (sin(needleRad) * needleLen).toFloat()
                drawLine(
                    color = eye.color.copy(alpha = (drawOpacity * eye.needle).coerceIn(0f, 1f)),
                    start = Offset(cx, cy),
                    end = Offset(endX, endY),
                    strokeWidth = 0.19f * rPx,
                    cap = StrokeCap.Round,
                )
            }
        }

        drawEye(leftEye, leftCenterX)
        drawEye(rightEye, rightCenterX)
    }
}

@Preview
@Composable
private fun ZoraCharacterStatesPreview() {
    ZoraTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            ZoraCharacter(state = ZoraCharacterState.IDLE, animated = false)
            ZoraCharacter(state = ZoraCharacterState.THINKING, animated = false)
            ZoraCharacter(state = ZoraCharacterState.ATTENTION, animated = false)
        }
    }
}
