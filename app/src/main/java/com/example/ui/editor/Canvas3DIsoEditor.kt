package com.example.ui.editor

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.model.EntityKind
import com.example.model.SceneEntity
import com.example.model.SkyTheme
import kotlin.math.roundToInt
import kotlin.math.sin

const val ISO_GRID_SIZE = 7

fun rotateToIsoView(x: Int, z: Int, steps: Int): Pair<Int, Int> {
    val max = ISO_GRID_SIZE - 1
    return when ((steps % 4 + 4) % 4) {
        0 -> x to z
        1 -> (max - z) to x
        2 -> (max - x) to (max - z)
        else -> z to (max - x)
    }
}

fun unrotateFromIsoView(vx: Int, vz: Int, steps: Int): Pair<Int, Int> {
    val max = ISO_GRID_SIZE - 1
    return when ((steps % 4 + 4) % 4) {
        0 -> vx to vz
        1 -> vz to (max - vx)
        2 -> (max - vx) to (max - vz)
        else -> (max - vz) to vx
    }
}

@Composable
fun Canvas3DIsoEditor(
    entities: List<SceneEntity>,
    skyTheme: SkyTheme,
    activeLayerY: Int,
    rotationSteps: Int,
    eraseMode: Boolean,
    onCellTap: (x: Int, y: Int, z: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "iso_anim")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "iso_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(activeLayerY, rotationSteps, eraseMode) {
                detectTapGestures { tap ->
                    val tileW = minOf(size.width / (ISO_GRID_SIZE + 1.2f), size.height / (ISO_GRID_SIZE * 0.72f))
                    val tileH = tileW * 0.5f
                    val cubeH = tileW * 0.44f
                    val originX = size.width / 2f
                    val originY = size.height * 0.34f

                    val dx = tap.x - originX
                    val dy = tap.y - (originY - activeLayerY * cubeH)
                    val vx = ((dy / (tileH / 2f) + dx / (tileW / 2f)) / 2f).roundToInt()
                    val vz = ((dy / (tileH / 2f) - dx / (tileW / 2f)) / 2f).roundToInt()
                    if (vx in 0 until ISO_GRID_SIZE && vz in 0 until ISO_GRID_SIZE) {
                        val (wx, wz) = unrotateFromIsoView(vx, vz, rotationSteps)
                        onCellTap(wx, activeLayerY, wz)
                    }
                }
            }
    ) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(skyTheme.topColor), Color(skyTheme.bottomColor))
            )
        )
        val tileW = minOf(size.width / (ISO_GRID_SIZE + 1.2f), size.height / (ISO_GRID_SIZE * 0.72f))
        val tileH = tileW * 0.5f
        val cubeH = tileW * 0.44f
        val originX = size.width / 2f
        val originY = size.height * 0.34f

        // Base reference shadow plane
        for (vx in 0 until ISO_GRID_SIZE) {
            for (vz in 0 until ISO_GRID_SIZE) {
                val cx = originX + (vx - vz) * (tileW / 2f)
                val cy = originY + (vx + vz) * (tileH / 2f)
                drawIsoDiamond(cx, cy, tileW, tileH, Color.White.copy(alpha = 0.04f), Color.White.copy(alpha = 0.1f))
            }
        }

        // Draw entities sorted back-to-front in rotated isometric space
        val sorted = entities
            .map { e ->
                val (vx, vz) = rotateToIsoView(e.x, e.z, rotationSteps)
                Triple(e, vx, vz)
            }
            .sortedWith(compareBy({ it.second + it.third }, { it.first.y }))

        sorted.forEach { (e, vx, vz) ->
            val cx = originX + (vx - vz) * (tileW / 2f)
            val cy = originY + (vx + vz) * (tileH / 2f) - e.y * cubeH
            drawEntity3DIso(e, cx, cy, tileW, tileH, cubeH, phase)
        }

        // Active layer Y guide grid (translucent wireframe overlay)
        val guideColor = if (eraseMode) Color(0xFFF43F5E).copy(alpha = 0.35f) else Color(0xFF22D3EE).copy(alpha = 0.28f)
        for (vx in 0 until ISO_GRID_SIZE) {
            for (vz in 0 until ISO_GRID_SIZE) {
                val cx = originX + (vx - vz) * (tileW / 2f)
                val cy = originY + (vx + vz) * (tileH / 2f) - activeLayerY * cubeH
                drawIsoDiamond(cx, cy, tileW, tileH, Color.Transparent, guideColor)
            }
        }
    }
}

fun DrawScope.drawIsoDiamond(
    cx: Float,
    cy: Float,
    tileW: Float,
    tileH: Float,
    fill: Color,
    stroke: Color
) {
    val hw = tileW / 2f
    val hh = tileH / 2f
    val path = Path().apply {
        moveTo(cx, cy - hh)
        lineTo(cx + hw, cy)
        lineTo(cx, cy + hh)
        lineTo(cx - hw, cy)
        close()
    }
    if (fill.alpha > 0f) drawPath(path, fill)
    drawPath(path, stroke, style = Stroke(width = 1.2f))
}

fun DrawScope.drawIsoCube(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    d: Float,
    topColor: Color,
    sideColor: Color
) {
    val hw = w / 2f
    val hh = h / 2f
    val top = Path().apply {
        moveTo(cx, cy - hh)
        lineTo(cx + hw, cy)
        lineTo(cx, cy + hh)
        lineTo(cx - hw, cy)
        close()
    }
    val left = Path().apply {
        moveTo(cx - hw, cy)
        lineTo(cx, cy + hh)
        lineTo(cx, cy + hh + d)
        lineTo(cx - hw, cy + d)
        close()
    }
    val right = Path().apply {
        moveTo(cx + hw, cy)
        lineTo(cx, cy + hh)
        lineTo(cx, cy + hh + d)
        lineTo(cx + hw, cy + d)
        close()
    }
    drawPath(top, topColor)
    drawPath(left, sideColor)
    drawPath(right, Color(sideColor.red * 0.72f, sideColor.green * 0.72f, sideColor.blue * 0.72f, sideColor.alpha))
    drawPath(top, Color.White.copy(alpha = 0.14f), style = Stroke(width = 1f))
}

fun DrawScope.drawEntity3DIso(
    e: SceneEntity,
    cx: Float,
    cy: Float,
    tileW: Float,
    tileH: Float,
    cubeH: Float,
    phase: Float
) {
    val bob = sin(phase + e.x + e.z) * cubeH * 0.14f
    val base = e.kind.color()
    val shade = e.kind.shadedColor()
    when (e.kind) {
        EntityKind.COIN_GOLD, EntityKind.COIN_GEM -> {
            drawCircle(base.copy(alpha = 0.3f), tileW * 0.25f, Offset(cx, cy - cubeH * 0.3f + bob))
            drawCircle(base, tileW * 0.17f, Offset(cx, cy - cubeH * 0.3f + bob))
            drawCircle(Color.White.copy(alpha = 0.7f), tileW * 0.06f, Offset(cx - tileW * 0.04f, cy - cubeH * 0.36f + bob))
        }
        EntityKind.COIN_CHEST -> {
            drawIsoCube(cx, cy + cubeH * 0.2f, tileW * 0.65f, tileH * 0.65f, cubeH * 0.55f, base, shade)
        }
        EntityKind.SLIME, EntityKind.JUMPER, EntityKind.TURRET -> {
            val bounce = if (e.kind == EntityKind.JUMPER) -kotlin.math.abs(bob) * 1.8f else 0f
            drawCircle(Color.Black.copy(alpha = 0.3f), tileW * 0.22f, Offset(cx, cy + tileH * 0.05f))
            drawCircle(base, tileW * 0.24f, Offset(cx, cy - cubeH * 0.2f + bounce))
            drawCircle(Color.White, tileW * 0.05f, Offset(cx - tileW * 0.08f, cy - cubeH * 0.24f + bounce))
            drawCircle(Color.White, tileW * 0.05f, Offset(cx + tileW * 0.08f, cy - cubeH * 0.24f + bounce))
        }
        EntityKind.TREE -> {
            drawIsoCube(cx, cy + cubeH * 0.25f, tileW * 0.28f, tileH * 0.28f, cubeH * 0.65f, shade, shade)
            drawCircle(base, tileW * 0.30f, Offset(cx, cy - cubeH * 0.45f))
            drawCircle(Color(0xFF4ADE80), tileW * 0.15f, Offset(cx - tileW * 0.08f, cy - cubeH * 0.58f))
        }
        EntityKind.CRYSTAL -> {
            val path = Path().apply {
                moveTo(cx, cy - cubeH * 1.1f + bob * 0.6f)
                lineTo(cx + tileW * 0.2f, cy - cubeH * 0.2f)
                lineTo(cx, cy + cubeH * 0.15f)
                lineTo(cx - tileW * 0.2f, cy - cubeH * 0.2f)
                close()
            }
            drawPath(path, base)
            drawPath(path, Color.White.copy(alpha = 0.5f), style = Stroke(1.5f))
        }
        EntityKind.LAMP -> {
            drawRect(shade, Offset(cx - 3f, cy - cubeH * 0.8f), Size(6f, cubeH * 0.9f))
            drawCircle(base.copy(alpha = 0.35f), tileW * 0.28f, Offset(cx, cy - cubeH * 0.82f))
            drawCircle(base, tileW * 0.12f, Offset(cx, cy - cubeH * 0.82f))
        }
        EntityKind.GOAL_FLAG -> {
            drawRect(Color.White, Offset(cx - 3f, cy - cubeH * 1.25f), Size(6f, cubeH * 1.35f))
            val flag = Path().apply {
                moveTo(cx + 3f, cy - cubeH * 1.22f)
                lineTo(cx + tileW * 0.36f, cy - cubeH * 0.95f)
                lineTo(cx + 3f, cy - cubeH * 0.68f)
                close()
            }
            drawPath(flag, base)
        }
        EntityKind.PLAYER_SPAWN -> {
            drawCircle(Color.Black.copy(alpha = 0.35f), tileW * 0.2f, Offset(cx, cy + tileH * 0.08f))
            drawCircle(Color(0xFF38BDF8), tileW * 0.2f, Offset(cx, cy - cubeH * 0.25f))
            drawCircle(Color(0xFF22D3EE), tileW * 0.15f, Offset(cx, cy - cubeH * 0.65f))
            drawCircle(Color.White, tileW * 0.05f, Offset(cx - tileW * 0.05f, cy - cubeH * 0.66f))
            drawCircle(Color.White, tileW * 0.05f, Offset(cx + tileW * 0.05f, cy - cubeH * 0.66f))
        }
        EntityKind.BOUNCE_PAD -> {
            drawIsoCube(cx, cy + cubeH * 0.45f, tileW * 0.92f, tileH * 0.92f, cubeH * 0.42f, base, shade)
        }
        else -> {
            drawIsoCube(cx, cy, tileW, tileH, cubeH, base, shade)
        }
    }
}
