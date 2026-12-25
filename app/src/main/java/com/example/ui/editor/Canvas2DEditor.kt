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
import androidx.compose.ui.geometry.CornerRadius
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
import kotlin.math.floor
import kotlin.math.sin

const val GRID_2D_COLS = 15
const val GRID_2D_ROWS = 9

@Composable
fun Canvas2DEditor(
    entities: List<SceneEntity>,
    skyTheme: SkyTheme,
    eraseMode: Boolean,
    onCellTap: (x: Int, y: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "editor2d_anim")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(eraseMode) {
                detectTapGestures { offset ->
                    val cellW = size.width.toFloat() / GRID_2D_COLS
                    val cellH = size.height.toFloat() / GRID_2D_ROWS
                    val cell = minOf(cellW, cellH)
                    val gridW = cell * GRID_2D_COLS
                    val gridH = cell * GRID_2D_ROWS
                    val padX = (size.width - gridW) / 2f
                    val padY = (size.height - gridH) / 2f
                    val gx = floor((offset.x - padX) / cell).toInt()
                    val gyFromTop = floor((offset.y - padY) / cell).toInt()
                    val gy = (GRID_2D_ROWS - 1) - gyFromTop
                    if (gx in 0 until GRID_2D_COLS && gy in 0 until GRID_2D_ROWS) {
                        onCellTap(gx, gy)
                    }
                }
            }
    ) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(skyTheme.topColor), Color(skyTheme.bottomColor))
            )
        )
        val cell = minOf(size.width / GRID_2D_COLS, size.height / GRID_2D_ROWS)
        val gridW = cell * GRID_2D_COLS
        val gridH = cell * GRID_2D_ROWS
        val padX = (size.width - gridW) / 2f
        val padY = (size.height - gridH) / 2f

        // Subtle grid
        val lineColor = Color.White.copy(alpha = 0.08f)
        for (c in 0..GRID_2D_COLS) {
            val x = padX + c * cell
            drawLine(lineColor, Offset(x, padY), Offset(x, padY + gridH), strokeWidth = 1f)
        }
        for (r in 0..GRID_2D_ROWS) {
            val y = padY + r * cell
            drawLine(lineColor, Offset(padX, y), Offset(padX + gridW, y), strokeWidth = 1f)
        }

        // Entities
        entities.forEach { e ->
            if (e.x !in 0 until GRID_2D_COLS || e.y !in 0 until GRID_2D_ROWS) return@forEach
            val left = padX + e.x * cell
            val top = padY + (GRID_2D_ROWS - 1 - e.y) * cell
            drawEntity2D(e, left, top, cell, phase)
        }

        // Erase border indicator
        if (eraseMode) {
            drawRect(
                color = Color(0xFFF43F5E).copy(alpha = 0.7f),
                topLeft = Offset(padX, padY),
                size = Size(gridW, gridH),
                style = Stroke(width = 4f)
            )
        }
    }
}

fun DrawScope.drawEntity2D(
    e: SceneEntity,
    left: Float,
    top: Float,
    cell: Float,
    phase: Float
) {
    val base = e.kind.color()
    val shade = e.kind.shadedColor()
    val bob = sin(phase + e.x * 0.7f) * cell * 0.07f

    when (e.kind) {
        EntityKind.GRASS -> {
            drawRoundRect(shade, Offset(left + 1f, top + 1f), Size(cell - 2f, cell - 2f), CornerRadius(cell * 0.12f))
            drawRoundRect(base, Offset(left + 1f, top + 1f), Size(cell - 2f, cell * 0.36f), CornerRadius(cell * 0.12f))
        }
        EntityKind.STONE, EntityKind.NEON_BRICK, EntityKind.CRATE -> {
            drawRoundRect(shade, Offset(left + 1f, top + 1f), Size(cell - 2f, cell - 2f), CornerRadius(cell * 0.14f))
            drawRoundRect(base, Offset(left + cell * 0.08f, top + cell * 0.08f), Size(cell * 0.84f, cell * 0.68f), CornerRadius(cell * 0.1f))
            if (e.kind == EntityKind.NEON_BRICK) {
                drawRoundRect(
                    Color.White.copy(alpha = 0.4f),
                    Offset(left + cell * 0.16f, top + cell * 0.16f),
                    Size(cell * 0.68f, cell * 0.52f),
                    CornerRadius(cell * 0.08f),
                    style = Stroke(width = 2f)
                )
            }
        }
        EntityKind.PLATFORM -> {
            drawRoundRect(shade, Offset(left + 1f, top + cell * 0.12f), Size(cell - 2f, cell * 0.48f), CornerRadius(cell * 0.14f))
            drawRoundRect(base, Offset(left + 1f, top + 1f), Size(cell - 2f, cell * 0.34f), CornerRadius(cell * 0.14f))
        }
        EntityKind.BOUNCE_PAD -> {
            drawRect(shade, Offset(left + cell * 0.12f, top + cell * 0.62f), Size(cell * 0.76f, cell * 0.36f))
            drawRoundRect(base, Offset(left + 2f, top + cell * 0.34f), Size(cell - 4f, cell * 0.34f), CornerRadius(cell * 0.18f))
            drawLine(Color.White, Offset(left + cell * 0.25f, top + cell * 0.48f), Offset(left + cell * 0.75f, top + cell * 0.48f), strokeWidth = 3f)
        }
        EntityKind.LAVA -> {
            drawRect(shade, Offset(left + 1f, top + cell * 0.28f), Size(cell - 2f, cell * 0.72f))
            drawCircle(base, cell * 0.22f, Offset(left + cell * 0.3f, top + cell * 0.32f + bob * 0.4f))
            drawCircle(Color(0xFFFDE047), cell * 0.14f, Offset(left + cell * 0.68f, top + cell * 0.34f - bob * 0.4f))
        }
        EntityKind.GOAL_FLAG -> {
            drawRect(Color.White, Offset(left + cell * 0.42f, top + cell * 0.08f), Size(cell * 0.1f, cell * 0.9f))
            val flag = Path().apply {
                moveTo(left + cell * 0.52f, top + cell * 0.1f)
                lineTo(left + cell * 0.95f, top + cell * 0.3f)
                lineTo(left + cell * 0.52f, top + cell * 0.52f)
                close()
            }
            drawPath(flag, base)
        }
        EntityKind.TREE -> {
            drawRect(shade, Offset(left + cell * 0.38f, top + cell * 0.46f), Size(cell * 0.24f, cell * 0.54f))
            drawCircle(base, cell * 0.38f, Offset(left + cell * 0.5f, top + cell * 0.34f))
            drawCircle(Color(0xFF4ADE80), cell * 0.2f, Offset(left + cell * 0.4f, top + cell * 0.26f))
        }
        EntityKind.CRYSTAL -> {
            val path = Path().apply {
                moveTo(left + cell * 0.5f, top + cell * 0.08f + bob * 0.5f)
                lineTo(left + cell * 0.8f, top + cell * 0.5f)
                lineTo(left + cell * 0.5f, top + cell * 0.92f)
                lineTo(left + cell * 0.2f, top + cell * 0.5f)
                close()
            }
            drawPath(path, base)
            drawPath(path, Color.White.copy(alpha = 0.5f), style = Stroke(2f))
        }
        EntityKind.LAMP -> {
            drawRect(shade, Offset(left + cell * 0.45f, top + cell * 0.32f), Size(cell * 0.1f, cell * 0.68f))
            drawCircle(base.copy(alpha = 0.32f), cell * 0.38f, Offset(left + cell * 0.5f, top + cell * 0.28f))
            drawCircle(base, cell * 0.18f, Offset(left + cell * 0.5f, top + cell * 0.28f))
        }
        EntityKind.CLOUD -> {
            drawCircle(base.copy(alpha = 0.72f), cell * 0.26f, Offset(left + cell * 0.35f, top + cell * 0.52f))
            drawCircle(base.copy(alpha = 0.78f), cell * 0.3f, Offset(left + cell * 0.58f, top + cell * 0.44f))
            drawCircle(base.copy(alpha = 0.7f), cell * 0.22f, Offset(left + cell * 0.78f, top + cell * 0.56f))
        }
        EntityKind.SIGNPOST -> {
            drawRect(shade, Offset(left + cell * 0.44f, top + cell * 0.5f), Size(cell * 0.12f, cell * 0.5f))
            drawRoundRect(base, Offset(left + cell * 0.12f, top + cell * 0.18f), Size(cell * 0.76f, cell * 0.38f), CornerRadius(cell * 0.08f))
        }
        EntityKind.SLIME, EntityKind.JUMPER, EntityKind.TURRET -> {
            val yOff = if (e.kind == EntityKind.JUMPER) -kotlin.math.abs(bob) * 1.4f else 0f
            drawRoundRect(
                base,
                Offset(left + cell * 0.12f, top + cell * 0.26f + yOff),
                Size(cell * 0.76f, cell * 0.72f),
                CornerRadius(cell * 0.32f)
            )
            if (e.kind == EntityKind.TURRET) {
                drawRect(Color(0xFFFDE047), Offset(left + cell * 0.02f, top + cell * 0.42f), Size(cell * 0.22f, cell * 0.18f))
            }
            drawCircle(Color.White, cell * 0.1f, Offset(left + cell * 0.36f, top + cell * 0.52f + yOff))
            drawCircle(Color.White, cell * 0.1f, Offset(left + cell * 0.64f, top + cell * 0.52f + yOff))
            drawCircle(Color.Black, cell * 0.05f, Offset(left + cell * 0.36f, top + cell * 0.52f + yOff))
            drawCircle(Color.Black, cell * 0.05f, Offset(left + cell * 0.64f, top + cell * 0.52f + yOff))
        }
        EntityKind.COIN_GOLD -> {
            drawCircle(base.copy(alpha = 0.28f), cell * 0.4f, Offset(left + cell * 0.5f, top + cell * 0.5f + bob))
            drawCircle(base, cell * 0.28f, Offset(left + cell * 0.5f, top + cell * 0.5f + bob))
            drawCircle(Color(0xFFFEF08A), cell * 0.14f, Offset(left + cell * 0.46f, top + cell * 0.44f + bob))
        }
        EntityKind.COIN_GEM -> {
            val path = Path().apply {
                moveTo(left + cell * 0.5f, top + cell * 0.15f + bob)
                lineTo(left + cell * 0.82f, top + cell * 0.5f + bob)
                lineTo(left + cell * 0.5f, top + cell * 0.85f + bob)
                lineTo(left + cell * 0.18f, top + cell * 0.5f + bob)
                close()
            }
            drawPath(path, base)
            drawCircle(Color.White.copy(alpha = 0.7f), cell * 0.09f, Offset(left + cell * 0.44f, top + cell * 0.42f + bob))
        }
        EntityKind.COIN_CHEST -> {
            drawRoundRect(shade, Offset(left + cell * 0.12f, top + cell * 0.34f + bob * 0.3f), Size(cell * 0.76f, cell * 0.56f), CornerRadius(cell * 0.1f))
            drawRoundRect(base, Offset(left + cell * 0.12f, top + cell * 0.26f + bob * 0.3f), Size(cell * 0.76f, cell * 0.22f), CornerRadius(cell * 0.1f))
            drawCircle(Color(0xFFFEF08A), cell * 0.09f, Offset(left + cell * 0.5f, top + cell * 0.56f + bob * 0.3f))
        }
        EntityKind.PLAYER_SPAWN -> {
            drawRoundRect(
                Color(0xFF38BDF8),
                Offset(left + cell * 0.2f, top + cell * 0.16f),
                Size(cell * 0.6f, cell * 0.8f),
                CornerRadius(cell * 0.24f)
            )
            drawCircle(Color.White, cell * 0.11f, Offset(left + cell * 0.42f, top + cell * 0.4f))
            drawCircle(Color.White, cell * 0.11f, Offset(left + cell * 0.64f, top + cell * 0.4f))
            drawRoundRect(
                Color(0xFF22D3EE),
                Offset(left + cell * 0.16f, top + cell * 0.12f),
                Size(cell * 0.68f, cell * 0.86f),
                CornerRadius(cell * 0.24f),
                style = Stroke(2f)
            )
        }
    }
}
