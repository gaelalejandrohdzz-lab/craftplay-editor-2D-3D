package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.EntityKind
import com.example.model.GameMode
import com.example.model.GameProject
import com.example.model.LogicAction
import com.example.model.LogicEvent
import com.example.model.SceneEntity
import com.example.ui.editor.GRID_2D_COLS
import com.example.ui.editor.GRID_2D_ROWS
import com.example.ui.editor.ISO_GRID_SIZE
import com.example.ui.editor.drawEntity2D
import com.example.ui.editor.drawEntity3DIso
import com.example.ui.editor.drawIsoDiamond
import com.example.ui.editor.rotateToIsoView
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IsometricViolet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightSlate
import com.example.ui.theme.PlayEmerald
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import kotlin.math.abs
import kotlin.math.sin

private enum class PlayOutcome { PLAYING, WON, LOST }

private class RuntimeEnemy(
    val entity: SceneEntity,
    var px: Float,
    var py: Float,
    var pz: Float,
    var dir: Float = 1f,
    val minX: Float = (entity.x - 1.5f).coerceAtLeast(0f),
    val maxX: Float = (entity.x + 1.5f)
)

@Composable
fun PlaytestScreen(
    project: GameProject,
    onExit: () -> Unit,
    onClaimReward: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onExit)

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    var restartToken by remember { mutableIntStateOf(0) }
    val activeRules = remember(project.logicRules) { project.logicRules.filter { it.enabled } }
    val spawn = remember(project.entities, project.mode) {
        project.entities.firstOrNull { it.kind == EntityKind.PLAYER_SPAWN }
            ?: if (project.mode == GameMode.TWO_D) SceneEntity(kind = EntityKind.PLAYER_SPAWN, x = 1, y = 1)
            else SceneEntity(kind = EntityKind.PLAYER_SPAWN, x = 1, y = 1, z = 3)
    }

    var px by remember(restartToken) { mutableFloatStateOf(spawn.x.toFloat()) }
    var py by remember(restartToken) { mutableFloatStateOf(spawn.y.toFloat()) }
    var pz by remember(restartToken) { mutableFloatStateOf(spawn.z.toFloat()) }
    var vx by remember(restartToken) { mutableFloatStateOf(0f) }
    var vy by remember(restartToken) { mutableFloatStateOf(0f) }
    var vz by remember(restartToken) { mutableFloatStateOf(0f) }
    var onGround by remember(restartToken) { mutableStateOf(true) }
    var coyoteTimer by remember(restartToken) { mutableFloatStateOf(0f) }
    var jumpBufferTimer by remember(restartToken) { mutableFloatStateOf(0f) }

    var coins by remember(restartToken) { mutableIntStateOf(0) }
    var lives by remember(restartToken) { mutableIntStateOf(project.uiConfig.startLives) }
    var score by remember(restartToken) { mutableIntStateOf(0) }
    var elapsedSec by remember(restartToken) { mutableFloatStateOf(0f) }
    var invulnTimer by remember(restartToken) { mutableFloatStateOf(0f) }
    var sparkleTimer by remember(restartToken) { mutableFloatStateOf(0f) }
    var logicEventTimer by remember(restartToken) { mutableFloatStateOf(0f) }
    var fiveCoinTriggers by remember(restartToken) { mutableIntStateOf(0) }
    var outcome by remember(restartToken) { mutableStateOf(PlayOutcome.PLAYING) }
    var isoRot by remember { mutableIntStateOf(0) }

    val collectedIds = remember(restartToken) { mutableStateListOf<String>() }
    val enemies = remember(restartToken) {
        project.entities.filter { it.kind.isEnemy }.map { e ->
            RuntimeEnemy(
                entity = e,
                px = e.x.toFloat(),
                py = e.y.toFloat(),
                pz = e.z.toFloat(),
                maxX = (e.x + 1.5f).coerceAtMost(
                    if (project.mode == GameMode.TWO_D) (GRID_2D_COLS - 1).toFloat() else (ISO_GRID_SIZE - 1).toFloat()
                )
            )
        }
    }

    // Hold states + brief tap burst timers so quick taps/mouse clicks ALWAYS move the player
    var moveLeft by remember { mutableStateOf(false) }
    var moveRight by remember { mutableStateOf(false) }
    var moveUp by remember { mutableStateOf(false) }
    var moveDown by remember { mutableStateOf(false) }
    var leftBurst by remember { mutableFloatStateOf(0f) }
    var rightBurst by remember { mutableFloatStateOf(0f) }
    var upBurst by remember { mutableFloatStateOf(0f) }
    var downBurst by remember { mutableFloatStateOf(0f) }
    var jumpPressedVisual by remember { mutableStateOf(false) }

    var lastLogicToast by remember(restartToken) { mutableStateOf<String?>(null) }
    var rewardClaimed by remember(restartToken) { mutableStateOf(false) }

    val solids = remember(project.entities) {
        project.entities.filter { it.kind.isSolid || it.kind == EntityKind.CRATE }
    }
    val collectibles = remember(project.entities) {
        project.entities.filter { it.kind.isCollectible }
    }
    val hazards = remember(project.entities) {
        project.entities.filter { it.kind.isHazard }
    }
    val goals = remember(project.entities) {
        project.entities.filter { it.kind == EntityKind.GOAL_FLAG }
    }

    fun triggerJump() {
        jumpBufferTimer = 0.18f
    }

    fun executeLogicEvent(event: LogicEvent, baseDamage: Int = 1) {
        val matching = activeRules.filter { it.event == event }
        if (matching.isEmpty()) {
            when (event) {
                LogicEvent.ON_REACH_GOAL -> outcome = PlayOutcome.WON
                LogicEvent.ON_TOUCH_ENEMY -> {
                    lives = (lives - baseDamage).coerceAtLeast(0)
                    if (lives <= 0) outcome = PlayOutcome.LOST
                }
                else -> Unit
            }
            return
        }
        matching.forEach { r ->
            when (r.action) {
                LogicAction.ADD_COINS -> {
                    coins += r.param
                    lastLogicToast = "Regla: +${r.param} ruckias"
                }
                LogicAction.ADD_SCORE -> {
                    score += r.param
                    lastLogicToast = "Regla: +${r.param} pts"
                }
                LogicAction.LOSE_LIFE -> {
                    lives = (lives - r.param.coerceAtLeast(1)).coerceAtLeast(0)
                    if (lives <= 0) outcome = PlayOutcome.LOST
                }
                LogicAction.HEAL_LIFE -> {
                    lives = (lives + r.param).coerceAtMost(9)
                    lastLogicToast = "Regla: +${r.param} vida"
                }
                LogicAction.SHOW_WIN -> outcome = PlayOutcome.WON
                LogicAction.BOOST_JUMP -> vy += (r.param / 100f) * 3.5f
                LogicAction.SPAWN_SPARKLE -> sparkleTimer = 0.7f
            }
        }
    }

    // Main Game Loop
    LaunchedEffect(restartToken, outcome) {
        if (outcome != PlayOutcome.PLAYING) return@LaunchedEffect
        var lastNanos = 0L
        while (outcome == PlayOutcome.PLAYING) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                elapsedSec += dt
                if (invulnTimer > 0f) invulnTimer -= dt
                if (sparkleTimer > 0f) sparkleTimer -= dt
                if (leftBurst > 0f) leftBurst = (leftBurst - dt).coerceAtLeast(0f)
                if (rightBurst > 0f) rightBurst = (rightBurst - dt).coerceAtLeast(0f)
                if (upBurst > 0f) upBurst = (upBurst - dt).coerceAtLeast(0f)
                if (downBurst > 0f) downBurst = (downBurst - dt).coerceAtLeast(0f)
                if (jumpBufferTimer > 0f) jumpBufferTimer = (jumpBufferTimer - dt).coerceAtLeast(0f)
                if (onGround) coyoteTimer = 0.14f else coyoteTimer = (coyoteTimer - dt).coerceAtLeast(0f)

                logicEventTimer += dt
                if (logicEventTimer >= 2f) {
                    logicEventTimer = 0f
                    executeLogicEvent(LogicEvent.EVERY_TWO_SEC)
                }

                // Move enemies
                enemies.forEach { en ->
                    if (en.entity.kind != EntityKind.TURRET) {
                        val spd = en.entity.speed * 1.15f
                        en.px += en.dir * spd * dt
                        if (en.px >= en.maxX) { en.px = en.maxX; en.dir = -1f }
                        if (en.px <= en.minX) { en.px = en.minX; en.dir = 1f }
                    }
                    if (en.entity.kind == EntityKind.JUMPER) {
                        en.py = en.entity.y + abs(sin(elapsedSec * 3.2f + en.entity.x)) * 0.75f
                    }
                }

                val activeLeft = moveLeft || leftBurst > 0f
                val activeRight = moveRight || rightBurst > 0f
                val activeUp = moveUp || upBurst > 0f
                val activeDown = moveDown || downBurst > 0f

                if (project.mode == GameMode.TWO_D) {
                    val moveSpeed = 5.0f
                    vx = when {
                        activeLeft && !activeRight -> -moveSpeed
                        activeRight && !activeLeft -> moveSpeed
                        else -> 0f
                    }
                    if (jumpBufferTimer > 0f && coyoteTimer > 0f) {
                        vy = 10.2f
                        onGround = false
                        coyoteTimer = 0f
                        jumpBufferTimer = 0f
                        executeLogicEvent(LogicEvent.ON_TAP_JUMP)
                    }
                    vy -= 21f * dt
                    val nextX = (px + vx * dt).coerceIn(0f, (GRID_2D_COLS - 1).toFloat())
                    var nextY = py + vy * dt
                    var grounded = false

                    for (b in solids) {
                        val overlapX = abs(nextX - b.x) < 0.76f
                        if (overlapX && vy <= 0f && py >= b.y + 0.5f && nextY <= b.y + 1.0f) {
                            nextY = b.y + 1.0f
                            if (b.kind == EntityKind.BOUNCE_PAD) {
                                vy = 13.8f
                                sparkleTimer = 0.45f
                                grounded = false
                            } else {
                                vy = 0f
                                grounded = true
                            }
                            break
                        }
                    }
                    px = nextX
                    py = nextY
                    onGround = grounded

                    if (py < -2f) {
                        lives = (lives - 1).coerceAtLeast(0)
                        if (lives <= 0) outcome = PlayOutcome.LOST
                        else { px = spawn.x.toFloat(); py = spawn.y.toFloat(); vy = 0f; onGround = true; invulnTimer = 1.2f }
                    }
                } else {
                    // Camera-aligned 3D isometric movement
                    val spd = 4.2f
                    var sx = 0f
                    var sy = 0f
                    if (activeLeft) sx -= 1f
                    if (activeRight) sx += 1f
                    if (activeUp) sy -= 1f
                    if (activeDown) sy += 1f
                    // Map screen axes to isometric world X/Z considering isoRot
                    val rawVx = (sx + sy) * 0.7f
                    val rawVz = (sy - sx) * 0.7f
                    val (wx, wz) = when (isoRot % 4) {
                        0 -> rawVx to rawVz
                        1 -> rawVz to -rawVx
                        2 -> -rawVx to -rawVz
                        else -> -rawVz to rawVx
                    }
                    vx = wx * spd
                    vz = wz * spd
                    if (jumpBufferTimer > 0f && coyoteTimer > 0f) {
                        vy = 8.4f
                        onGround = false
                        coyoteTimer = 0f
                        jumpBufferTimer = 0f
                        executeLogicEvent(LogicEvent.ON_TAP_JUMP)
                    }
                    vy -= 18f * dt
                    val nextX = (px + vx * dt).coerceIn(0f, (ISO_GRID_SIZE - 1).toFloat())
                    val nextZ = (pz + vz * dt).coerceIn(0f, (ISO_GRID_SIZE - 1).toFloat())
                    var nextY = py + vy * dt
                    var grounded = false
                    var supportY = 0f
                    solids.forEach { b ->
                        if (abs(nextX - b.x) < 0.72f && abs(nextZ - b.z) < 0.72f && b.y + 1f <= py + 0.5f) {
                            if (b.y + 1f > supportY) supportY = b.y + 1f
                        }
                    }
                    if (nextY <= supportY && vy <= 0f) {
                        nextY = supportY
                        val underPad = solids.any {
                            it.kind == EntityKind.BOUNCE_PAD && abs(nextX - it.x) < 0.72f && abs(nextZ - it.z) < 0.72f && abs(it.y + 1f - supportY) < 0.25f
                        }
                        if (underPad) {
                            vy = 10.8f
                            sparkleTimer = 0.45f
                        } else {
                            vy = 0f
                            grounded = true
                        }
                    }
                    px = nextX
                    pz = nextZ
                    py = nextY
                    onGround = grounded
                }

                // Collect coins
                collectibles.forEach { c ->
                    if (c.id in collectedIds) return@forEach
                    val distOk = if (project.mode == GameMode.TWO_D) {
                        abs(px - c.x) < 0.78f && abs(py - c.y) < 0.9f
                    } else {
                        abs(px - c.x) < 0.78f && abs(pz - c.z) < 0.78f && abs(py - c.y) < 1.15f
                    }
                    if (distOk) {
                        collectedIds.add(c.id)
                        coins += c.value
                        sparkleTimer = 0.35f
                        executeLogicEvent(LogicEvent.ON_TOUCH_COIN)
                        val milestones = coins / 5
                        if (milestones > fiveCoinTriggers) {
                            fiveCoinTriggers = milestones
                            executeLogicEvent(LogicEvent.ON_COLLECT_FIVE)
                        }
                    }
                }

                // Hazards & Enemies
                if (invulnTimer <= 0f) {
                    val hitHazard = hazards.any { h ->
                        if (project.mode == GameMode.TWO_D) abs(px - h.x) < 0.58f && abs(py - h.y) < 0.72f
                        else abs(px - h.x) < 0.6f && abs(pz - h.z) < 0.6f && abs(py - h.y) < 1.05f
                    }
                    val hitEnemy = enemies.firstOrNull { en ->
                        if (project.mode == GameMode.TWO_D) abs(px - en.px) < 0.62f && abs(py - en.py) < 0.72f
                        else abs(px - en.px) < 0.65f && abs(pz - en.pz) < 0.65f && abs(py - en.py) < 1.0f
                    }
                    if (hitHazard || hitEnemy != null) {
                        invulnTimer = 1.25f
                        executeLogicEvent(LogicEvent.ON_TOUCH_ENEMY, hitEnemy?.entity?.damage ?: 1)
                    }
                }

                // Reach Goal
                val hitGoal = goals.any { g ->
                    if (project.mode == GameMode.TWO_D) abs(px - g.x) < 0.8f && abs(py - g.y) < 1.05f
                    else abs(px - g.x) < 0.85f && abs(pz - g.z) < 0.85f && abs(py - g.y) < 1.2f
                }
                if (hitGoal) {
                    executeLogicEvent(LogicEvent.ON_REACH_GOAL)
                    if (outcome == PlayOutcome.PLAYING) outcome = PlayOutcome.WON
                }
            }
        }
    }

    LaunchedEffect(outcome) {
        if (outcome == PlayOutcome.WON && !rewardClaimed) {
            rewardClaimed = true
            onClaimReward(project.coinReward + coins)
        }
    }

    val ui = project.uiConfig

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NightSlate)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                val isDown = event.type == KeyEventType.KeyDown
                val isUp = event.type == KeyEventType.KeyUp
                when (event.key) {
                    Key.DirectionLeft, Key.A -> {
                        if (isDown) { moveLeft = true; leftBurst = 0.2f }
                        if (isUp) moveLeft = false
                        true
                    }
                    Key.DirectionRight, Key.D -> {
                        if (isDown) { moveRight = true; rightBurst = 0.2f }
                        if (isUp) moveRight = false
                        true
                    }
                    Key.DirectionUp, Key.W -> {
                        if (project.mode == GameMode.THREE_D) {
                            if (isDown) { moveUp = true; upBurst = 0.2f }
                            if (isUp) moveUp = false
                        } else if (isDown) {
                            triggerJump()
                        }
                        true
                    }
                    Key.DirectionDown, Key.S -> {
                        if (project.mode == GameMode.THREE_D) {
                            if (isDown) { moveDown = true; downBurst = 0.2f }
                            if (isUp) moveDown = false
                            true
                        } else false
                    }
                    Key.Spacebar -> {
                        if (isDown) { jumpPressedVisual = true; triggerJump() }
                        if (isUp) jumpPressedVisual = false
                        true
                    }
                    Key.R -> {
                        if (isDown) restartToken++
                        true
                    }
                    else -> false
                }
            }
    ) {
        // Live Playtest Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(project.skyTheme.topColor), Color(project.skyTheme.bottomColor))
                )
            )
            if (project.mode == GameMode.TWO_D) {
                val cell = minOf(size.width / GRID_2D_COLS, (size.height * 0.72f) / GRID_2D_ROWS)
                val gridW = cell * GRID_2D_COLS
                val gridH = cell * GRID_2D_ROWS
                val padX = (size.width - gridW) / 2f
                val padY = (size.height - gridH) / 2f - size.height * 0.05f

                project.entities.forEach { e ->
                    if (e.kind == EntityKind.PLAYER_SPAWN || e.kind.isEnemy || e.id in collectedIds) return@forEach
                    val left = padX + e.x * cell
                    val top = padY + (GRID_2D_ROWS - 1 - e.y) * cell
                    drawEntity2D(e, left, top, cell, elapsedSec * 3.5f)
                }
                enemies.forEach { en ->
                    val left = padX + en.px * cell
                    val top = padY + (GRID_2D_ROWS - 1 - en.py) * cell
                    drawEntity2D(en.entity, left, top, cell, elapsedSec * 4.5f)
                }
                // Player
                val playerLeft = padX + px * cell
                val playerTop = padY + (GRID_2D_ROWS - 1 - py) * cell
                val playerAlpha = if (invulnTimer > 0f && (invulnTimer * 12).toInt() % 2 == 0) 0.45f else 1f
                drawRoundRect(
                    color = ElectricCyan.copy(alpha = playerAlpha),
                    topLeft = Offset(playerLeft + cell * 0.14f, playerTop + cell * 0.1f),
                    size = Size(cell * 0.72f, cell * 0.88f),
                    cornerRadius = CornerRadius(cell * 0.28f)
                )
                drawCircle(Color.White.copy(alpha = playerAlpha), cell * 0.11f, Offset(playerLeft + cell * 0.37f, playerTop + cell * 0.36f))
                drawCircle(Color.White.copy(alpha = playerAlpha), cell * 0.11f, Offset(playerLeft + cell * 0.65f, playerTop + cell * 0.36f))
                drawCircle(NightSlate.copy(alpha = playerAlpha), cell * 0.05f, Offset(playerLeft + cell * 0.39f, playerTop + cell * 0.36f))
                drawCircle(NightSlate.copy(alpha = playerAlpha), cell * 0.05f, Offset(playerLeft + cell * 0.67f, playerTop + cell * 0.36f))
                if (sparkleTimer > 0f) {
                    drawCircle(CoinGold.copy(alpha = sparkleTimer), cell * 0.85f, Offset(playerLeft + cell / 2f, playerTop + cell / 2f))
                }
            } else {
                val tileW = minOf(size.width / (ISO_GRID_SIZE + 1.2f), size.height / (ISO_GRID_SIZE * 0.85f))
                val tileH = tileW * 0.5f
                val cubeH = tileW * 0.44f
                val originX = size.width / 2f
                val originY = size.height * 0.31f

                for (vx in 0 until ISO_GRID_SIZE) {
                    for (vz in 0 until ISO_GRID_SIZE) {
                        val cx = originX + (vx - vz) * (tileW / 2f)
                        val cy = originY + (vx + vz) * (tileH / 2f)
                        drawIsoDiamond(cx, cy, tileW, tileH, Color.White.copy(alpha = 0.04f), Color.White.copy(alpha = 0.1f))
                    }
                }
                val renderables = mutableListOf<Triple<SceneEntity, Float, Float>>()
                project.entities.forEach { e ->
                    if (e.kind == EntityKind.PLAYER_SPAWN || e.kind.isEnemy || e.id in collectedIds) return@forEach
                    val (rvx, rvz) = rotateToIsoView(e.x, e.z, isoRot)
                    renderables.add(Triple(e, rvx.toFloat(), rvz.toFloat()))
                }
                enemies.forEach { en ->
                    val (rvx, rvz) = rotateToIsoView(
                        en.px.toInt().coerceIn(0, ISO_GRID_SIZE - 1),
                        en.pz.toInt().coerceIn(0, ISO_GRID_SIZE - 1),
                        isoRot
                    )
                    renderables.add(Triple(en.entity.copy(y = en.py.toInt()), rvx.toFloat(), rvz.toFloat()))
                }
                renderables.sortWith(compareBy({ it.second + it.third }, { it.first.y }))
                renderables.forEach { (e, vxIso, vzIso) ->
                    val cx = originX + (vxIso - vzIso) * (tileW / 2f)
                    val cy = originY + (vxIso + vzIso) * (tileH / 2f) - e.y * cubeH
                    drawEntity3DIso(e, cx, cy, tileW, tileH, cubeH, elapsedSec * 3.5f)
                }
                val max = (ISO_GRID_SIZE - 1).toFloat()
                val (pvx, pvz) = when (isoRot % 4) {
                    0 -> px to pz
                    1 -> (max - pz) to px
                    2 -> (max - px) to (max - pz)
                    else -> pz to (max - px)
                }
                val pcx = originX + (pvx - pvz) * (tileW / 2f)
                val pcy = originY + (pvx + pvz) * (tileH / 2f) - py * cubeH
                drawCircle(Color.Black.copy(alpha = 0.35f), tileW * 0.22f, Offset(pcx, pcy + tileH * 0.08f))
                drawCircle(ElectricCyan, tileW * 0.24f, Offset(pcx, pcy - cubeH * 0.35f))
                drawCircle(Color.White, tileW * 0.07f, Offset(pcx - tileW * 0.07f, pcy - cubeH * 0.4f))
                drawCircle(Color.White, tileW * 0.07f, Offset(pcx + tileW * 0.07f, pcy - cubeH * 0.4f))
                if (sparkleTimer > 0f) {
                    drawCircle(CoinGold.copy(alpha = sparkleTimer), tileW * 0.48f, Offset(pcx, pcy - cubeH * 0.3f))
                }
            }
        }

        // Configurable UI HUD Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(shape = CircleShape, color = NightSlate.copy(alpha = 0.78f)) {
                    IconButton(onClick = onExit, modifier = Modifier.testTag("playtest_exit_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver al editor")
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NightSlate.copy(alpha = 0.82f),
                    modifier = Modifier.border(1.dp, StudioBorder, RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (ui.showLives) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.Favorite, contentDescription = "Vidas", tint = DangerCoral, modifier = Modifier.size(16.dp))
                                Text("$lives", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily), color = DangerCoral)
                            }
                        }
                        if (ui.showCoins) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.MonetizationOn, contentDescription = "Ruckias", tint = CoinGold, modifier = Modifier.size(16.dp))
                                Text("$coins", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily), color = CoinGold)
                            }
                        }
                        if (ui.showScore) {
                            Text("$score pts", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily), color = ElectricCyan)
                        }
                        if (ui.showTimer) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Rounded.Timer, contentDescription = "Tiempo", tint = PlayEmerald, modifier = Modifier.size(14.dp))
                                Text("${elapsedSec.toInt()}s", style = MaterialTheme.typography.labelSmall, color = PlayEmerald)
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (project.mode == GameMode.THREE_D) {
                        Surface(shape = CircleShape, color = NightSlate.copy(alpha = 0.78f)) {
                            IconButton(onClick = { isoRot = (isoRot + 1) % 4 }) {
                                Icon(Icons.Rounded.RotateRight, contentDescription = "Girar cámara", tint = IsometricViolet)
                            }
                        }
                    }
                    Surface(shape = CircleShape, color = NightSlate.copy(alpha = 0.78f)) {
                        IconButton(onClick = { restartToken++ }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reiniciar nivel", tint = ElectricCyan)
                        }
                    }
                }
            }
            if (ui.hudTitle.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NightSlate.copy(alpha = 0.62f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        ui.hudTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            lastLogicToast?.let { toast ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = IsometricViolet.copy(alpha = 0.85f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(toast, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                }
            }
        }

        // Virtual Touch Controls (also supports quick taps AND keyboard WASD/Arrows/Space)
        if (outcome == PlayOutcome.PLAYING) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (project.mode == GameMode.TWO_D) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            HoldButton(
                                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                description = "Mover izquierda",
                                pressed = moveLeft || leftBurst > 0f,
                                onPressChange = { down ->
                                    moveLeft = down
                                    if (down) leftBurst = 0.22f
                                }
                            )
                            HoldButton(
                                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                description = "Mover derecha",
                                pressed = moveRight || rightBurst > 0f,
                                onPressChange = { down ->
                                    moveRight = down
                                    if (down) rightBurst = 0.22f
                                }
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HoldButton(
                                icon = Icons.Rounded.KeyboardArrowUp,
                                description = "Arriba",
                                pressed = moveUp || upBurst > 0f,
                                onPressChange = { down ->
                                    moveUp = down
                                    if (down) upBurst = 0.22f
                                }
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                HoldButton(
                                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    description = "Izquierda",
                                    pressed = moveLeft || leftBurst > 0f,
                                    onPressChange = { down ->
                                        moveLeft = down
                                        if (down) leftBurst = 0.22f
                                    }
                                )
                                HoldButton(
                                    icon = Icons.Rounded.KeyboardArrowDown,
                                    description = "Abajo",
                                    pressed = moveDown || downBurst > 0f,
                                    onPressChange = { down ->
                                        moveDown = down
                                        if (down) downBurst = 0.22f
                                    }
                                )
                                HoldButton(
                                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    description = "Derecha",
                                    pressed = moveRight || rightBurst > 0f,
                                    onPressChange = { down ->
                                        moveRight = down
                                        if (down) rightBurst = 0.22f
                                    }
                                )
                            }
                        }
                    }

                    // Jump Button
                    val jumpScale by animateFloatAsState(if (jumpPressedVisual) 0.92f else 1f, label = "jumpScale")
                    Surface(
                        shape = CircleShape,
                        color = if (jumpPressedVisual) Color(0xFF34D399) else PlayEmerald.copy(alpha = 0.9f),
                        modifier = Modifier
                            .size(76.dp)
                            .graphicsLayer(scaleX = jumpScale, scaleY = jumpScale)
                            .border(2.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    jumpPressedVisual = true
                                    triggerJump()
                                    waitForUpOrCancellation()
                                    jumpPressedVisual = false
                                }
                            }
                            .testTag("playtest_jump_button")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Saltar", tint = NightSlate, modifier = Modifier.size(30.dp))
                            Text("SALTAR", style = MaterialTheme.typography.labelSmall, color = NightSlate, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    text = "Toca o mantén las flechas · También funciona con teclado (A/D/W/S + Espacio)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.62f)
                )
            }
        }

        // Win / Lose Overlay
        if (outcome != PlayOutcome.PLAYING) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NightSlate.copy(alpha = 0.82f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = StudioSurface,
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            if (outcome == PlayOutcome.WON) PlayEmerald else DangerCoral,
                            RoundedCornerShape(24.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (outcome == PlayOutcome.WON) Icons.Rounded.EmojiEvents else Icons.Rounded.SentimentDissatisfied,
                            contentDescription = null,
                            tint = if (outcome == PlayOutcome.WON) CoinGold else DangerCoral,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = if (outcome == PlayOutcome.WON) "¡Nivel completado!" else "Fin del intento",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Ruckias recogidas: $coins · Puntos: $score · Tiempo: ${elapsedSec.toInt()}s",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (outcome == PlayOutcome.WON) {
                            Text(
                                text = "+${project.coinReward + coins} ruckias sumadas a tu billetera",
                                style = MaterialTheme.typography.labelLarge,
                                color = CoinGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(onClick = { restartToken++ }, modifier = Modifier.weight(1f)) {
                                Text("Reintentar")
                            }
                            Button(
                                onClick = onExit,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NightSlate)
                            ) {
                                Text("Volver", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldButton(
    icon: ImageVector,
    description: String,
    pressed: Boolean,
    onPressChange: (Boolean) -> Unit
) {
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, label = "holdScale")
    Surface(
        shape = CircleShape,
        color = if (pressed) ElectricCyan else NightSlate.copy(alpha = 0.82f),
        modifier = Modifier
            .size(64.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .border(2.dp, ElectricCyan, CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressChange(true)
                    waitForUpOrCancellation()
                    onPressChange(false)
                }
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = description,
                tint = if (pressed) NightSlate else ElectricCyan,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}
