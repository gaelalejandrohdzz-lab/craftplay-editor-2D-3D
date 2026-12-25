package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.model.EntityKind
import com.example.model.GameMode
import com.example.model.SceneEntity
import com.example.model.SkyTheme

@Composable
fun ScenePreviewCanvas(
    mode: GameMode,
    entities: List<SceneEntity>,
    skyTheme: SkyTheme = SkyTheme.CYBER_NIGHT,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(skyTheme.topColor), Color(skyTheme.bottomColor))
            )
        )
        if (mode == GameMode.TWO_D) {
            draw2DPreview(entities)
        } else {
            draw3DIsoPreview(entities)
        }
    }
}

private fun DrawScope.draw2DPreview(entities: List<SceneEntity>) {
    val cols = 15f
    val rows = 8f
    val cellW = size.width / cols
    val cellH = size.height / rows

    entities.forEach { e ->
        val left = e.x * cellW
        val top = size.height - (e.y + 1) * cellH
        val base = e.kind.color()
        val shade = e.kind.shadedColor()
        when (e.kind) {
            EntityKind.COIN_GOLD, EntityKind.COIN_GEM, EntityKind.COIN_CHEST -> {
                drawCircle(
                    color = base,
                    radius = minOf(cellW, cellH) * 0.32f,
                    center = Offset(left + cellW / 2f, top + cellH / 2f)
                )
            }
            EntityKind.SLIME, EntityKind.JUMPER, EntityKind.TURRET -> {
                drawRoundRect(
                    color = base,
                    topLeft = Offset(left + cellW * 0.12f, top + cellH * 0.2f),
                    size = Size(cellW * 0.76f, cellH * 0.8f),
                    cornerRadius = CornerRadius(cellW * 0.35f)
                )
                drawCircle(Color.White, cellW * 0.1f, Offset(left + cellW * 0.35f, top + cellH * 0.48f))
                drawCircle(Color.White, cellW * 0.1f, Offset(left + cellW * 0.65f, top + cellH * 0.48f))
            }
            EntityKind.CLOUD -> {
                drawRoundRect(
                    color = base.copy(alpha = 0.7f),
                    topLeft = Offset(left, top + cellH * 0.2f),
                    size = Size(cellW * 1.4f, cellH * 0.6f),
                    cornerRadius = CornerRadius(cellH * 0.3f)
                )
            }
            EntityKind.TREE -> {
                drawRect(shade, Offset(left + cellW * 0.35f, top + cellH * 0.45f), Size(cellW * 0.3f, cellH * 0.55f))
                drawCircle(base, cellW * 0.48f, Offset(left + cellW * 0.5f, top + cellH * 0.3f))
            }
            EntityKind.GOAL_FLAG -> {
                drawRect(Color.White, Offset(left + cellW * 0.42f, top), Size(cellW * 0.12f, cellH))
                drawRect(base, Offset(left + cellW * 0.52f, top + cellH * 0.08f), Size(cellW * 0.46f, cellH * 0.42f))
            }
            EntityKind.PLAYER_SPAWN -> {
                drawRoundRect(
                    color = base,
                    topLeft = Offset(left + cellW * 0.18f, top + cellH * 0.1f),
                    size = Size(cellW * 0.64f, cellH * 0.88f),
                    cornerRadius = CornerRadius(cellW * 0.22f)
                )
            }
            else -> {
                drawRoundRect(
                    color = shade,
                    topLeft = Offset(left + 0.5f, top + 0.5f),
                    size = Size(cellW - 1f, cellH - 1f),
                    cornerRadius = CornerRadius(2f)
                )
                drawRect(base, Offset(left + 0.5f, top + 0.5f), Size(cellW - 1f, cellH * 0.4f))
            }
        }
    }
}

private fun DrawScope.draw3DIsoPreview(entities: List<SceneEntity>) {
    val tileW = size.width / 8.5f
    val tileH = tileW * 0.5f
    val cubeH = tileW * 0.44f
    val originX = size.width / 2f
    val originY = size.height * 0.30f

    val sorted = entities.sortedWith(compareBy({ it.x + it.z }, { it.y }))
    sorted.forEach { e ->
        val cx = originX + (e.x - e.z) * (tileW / 2f)
        val cy = originY + (e.x + e.z) * (tileH / 2f) - e.y * cubeH
        when (e.kind) {
            EntityKind.COIN_GOLD, EntityKind.COIN_GEM, EntityKind.COIN_CHEST -> {
                drawCircle(e.kind.color(), tileW * 0.18f, Offset(cx, cy - cubeH * 0.4f))
            }
            EntityKind.SLIME, EntityKind.JUMPER, EntityKind.TURRET -> {
                drawCircle(e.kind.color(), tileW * 0.24f, Offset(cx, cy - cubeH * 0.25f))
                drawCircle(Color.White, tileW * 0.05f, Offset(cx - tileW * 0.08f, cy - cubeH * 0.3f))
                drawCircle(Color.White, tileW * 0.05f, Offset(cx + tileW * 0.08f, cy - cubeH * 0.3f))
            }
            EntityKind.TREE -> {
                drawCircle(e.kind.color(), tileW * 0.28f, Offset(cx, cy - cubeH * 0.65f))
            }
            EntityKind.GOAL_FLAG -> {
                drawRect(Color.White, Offset(cx - 2f, cy - cubeH * 1.1f), Size(4f, cubeH * 1.1f))
                drawRect(e.kind.color(), Offset(cx + 2f, cy - cubeH * 1.05f), Size(tileW * 0.26f, cubeH * 0.4f))
            }
            EntityKind.PLAYER_SPAWN -> {
                drawCircle(Color(0xFF38BDF8), tileW * 0.22f, Offset(cx, cy - cubeH * 0.4f))
                drawCircle(Color.White, tileW * 0.08f, Offset(cx, cy - cubeH * 0.68f))
            }
            else -> {
                drawIsoCubeMini(cx, cy, tileW, tileH, cubeH, e.kind.color(), e.kind.shadedColor())
            }
        }
    }
}

private fun DrawScope.drawIsoCubeMini(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    d: Float,
    topColor: Color,
    sideColor: Color
) {
    val halfW = w / 2f
    val halfH = h / 2f
    val topPath = Path().apply {
        moveTo(cx, cy - halfH)
        lineTo(cx + halfW, cy)
        lineTo(cx, cy + halfH)
        lineTo(cx - halfW, cy)
        close()
    }
    val leftPath = Path().apply {
        moveTo(cx - halfW, cy)
        lineTo(cx, cy + halfH)
        lineTo(cx, cy + halfH + d)
        lineTo(cx - halfW, cy + d)
        close()
    }
    val rightPath = Path().apply {
        moveTo(cx + halfW, cy)
        lineTo(cx, cy + halfH)
        lineTo(cx, cy + halfH + d)
        lineTo(cx + halfW, cy + d)
        close()
    }
    drawPath(topPath, topColor)
    drawPath(leftPath, sideColor)
    drawPath(rightPath, sideColor.copy(red = sideColor.red * 0.72f, green = sideColor.green * 0.72f, blue = sideColor.blue * 0.72f))
}
