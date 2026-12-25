package com.example.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.EntityKind
import com.example.model.LogicAction
import com.example.model.LogicEvent
import com.example.model.LogicRule
import com.example.model.MarketItem
import com.example.model.ToolCategory
import com.example.model.UiConfig
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IsometricViolet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightSlate
import com.example.ui.theme.PlayEmerald
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh

@Composable
fun EntityPalettePanel(
    category: ToolCategory,
    selectedKind: EntityKind,
    eraseMode: Boolean,
    enemySpeed: Int,
    enemyDamage: Int,
    coinReward: Int,
    ownedPacks: List<MarketItem>,
    onSelectKind: (EntityKind) -> Unit,
    onToggleErase: (Boolean) -> Unit,
    onEnemyTune: (speed: Int, damage: Int) -> Unit,
    onCoinRewardChange: (Int) -> Unit,
    onImportPack: (MarketItem) -> Unit
) {
    val items = remember(category) { EntityKind.forCategory(category) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (eraseMode) DangerCoral.copy(alpha = 0.25f) else StudioSurfaceHigh,
                    modifier = Modifier
                        .border(
                            1.5.dp,
                            if (eraseMode) DangerCoral else StudioBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onToggleErase(!eraseMode) }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Borrador",
                            tint = DangerCoral,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text("Borrar", style = MaterialTheme.typography.labelMedium, color = DangerCoral)
                    }
                }
            }
            items(items, key = { it.name }) { kind ->
                val active = !eraseMode && selectedKind == kind
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) kind.color().copy(alpha = 0.24f) else StudioSurfaceHigh,
                    modifier = Modifier
                        .border(
                            width = if (active) 2.dp else 1.dp,
                            color = if (active) kind.color() else StudioBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectKind(kind) }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(if (kind.isCollectible || kind.isEnemy) CircleShape else RoundedCornerShape(6.dp))
                                .background(kind.color())
                                .border(2.dp, kind.shadedColor(), if (kind.isCollectible || kind.isEnemy) CircleShape else RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = kind.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Enemy Tuning Controls
        if (category == ToolCategory.ENEMIES) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniStepper("Velocidad", enemySpeed) { onEnemyTune(it, enemyDamage) }
                MiniStepper("Daño", enemyDamage) { onEnemyTune(enemySpeed, it) }
            }
        }

        // Coins Level Reward Tuning
        if (category == ToolCategory.COINS) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(18.dp))
                Text("Premio meta:", style = MaterialTheme.typography.labelMedium, color = CoinGold)
                Slider(
                    value = coinReward.toFloat(),
                    onValueChange = { onCoinRewardChange(it.toInt()) },
                    valueRange = 10f..150f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = CoinGold, activeTrackColor = CoinGold)
                )
                Text(
                    "+$coinReward",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoinGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Owned Marketplace Packs quick insert
        if (ownedPacks.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = CoinGold, modifier = Modifier.size(16.dp))
                Text("Tus packs:", style = MaterialTheme.typography.labelMedium, color = CoinGold)
                ownedPacks.forEach { pack ->
                    FilterChip(
                        selected = false,
                        onClick = { onImportPack(pack) },
                        label = { Text("+ ${pack.title}", maxLines = 1) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStepper(label: String, value: Int, onChange: (Int) -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StudioSurface,
        modifier = Modifier.border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            IconButton(onClick = { onChange((value - 1).coerceIn(1, 3)) }) {
                Icon(Icons.Rounded.Remove, contentDescription = "Bajar $label", modifier = Modifier.size(18.dp))
            }
            Text(
                "$value",
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                color = DangerCoral
            )
            IconButton(onClick = { onChange((value + 1).coerceIn(1, 3)) }) {
                Icon(Icons.Rounded.Add, contentDescription = "Subir $label", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun VisualLogicPanel(
    rules: List<LogicRule>,
    ownedLogicPacks: List<MarketItem>,
    onAddRule: (LogicEvent, LogicAction, Int) -> Unit,
    onToggleRule: (String) -> Unit,
    onChangeParam: (String, Int) -> Unit,
    onDeleteRule: (String) -> Unit,
    onImportPack: (MarketItem) -> Unit
) {
    var pickedEvent by remember { mutableStateOf(LogicEvent.ON_TOUCH_COIN) }
    var pickedAction by remember { mutableStateOf(LogicAction.ADD_COINS) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Card Builder: Event -> Action
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioSurfaceHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, IsometricViolet.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nueva tarjeta Evento → Acción", style = MaterialTheme.typography.labelLarge, color = IsometricViolet)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LogicEvent.entries.forEach { ev ->
                            val sel = pickedEvent == ev
                            FilterChip(
                                selected = sel,
                                onClick = { pickedEvent = ev },
                                label = { Text(ev.label, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LogicAction.entries.forEach { act ->
                            val sel = pickedAction == act
                            FilterChip(
                                selected = sel,
                                onClick = { pickedAction = act },
                                label = { Text(act.label, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                    Button(
                        onClick = { onAddRule(pickedEvent, pickedAction, pickedAction.defaultParam) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IsometricViolet)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Apilar regla visual")
                    }
                }
            }
        }

        if (ownedLogicPacks.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Packs comprados:", style = MaterialTheme.typography.labelMedium, color = CoinGold)
                    ownedLogicPacks.forEach { pack ->
                        FilterChip(
                            selected = false,
                            onClick = { onImportPack(pack) },
                            label = { Text("+ ${pack.title}") }
                        )
                    }
                }
            }
        }

        items(rules, key = { it.id }) { rule ->
            val evColor = Color(rule.event.accent)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (rule.enabled) evColor.copy(alpha = 0.55f) else StudioBorder,
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(rule.event.label, style = MaterialTheme.typography.labelMedium, color = evColor, fontWeight = FontWeight.Bold)
                            Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = Color.White.copy(0.6f), modifier = Modifier.size(12.dp))
                            Text(rule.action.label, style = MaterialTheme.typography.labelMedium, color = PlayEmerald, fontWeight = FontWeight.Bold)
                        }
                        if (rule.action.unit.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onChangeParam(rule.id, -if (rule.action == LogicAction.ADD_SCORE) 25 else 1) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Reducir valor", modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = "${rule.param} ${rule.action.unit}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoinGold
                                )
                                IconButton(onClick = { onChangeParam(rule.id, if (rule.action == LogicAction.ADD_SCORE) 25 else 1) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Aumentar valor", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    Switch(checked = rule.enabled, onCheckedChange = { onToggleRule(rule.id) })
                    IconButton(onClick = { onDeleteRule(rule.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Borrar regla", tint = DangerCoral)
                    }
                }
            }
        }
    }
}

@Composable
fun UiHudConfigPanel(
    config: UiConfig,
    onUpdate: ((UiConfig) -> UiConfig) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Live mini HUD preview
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NightSlate,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Vista previa del HUD", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (config.showLives) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(config.startLives.coerceAtMost(5)) {
                                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = DangerCoral, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                        if (config.showCoins) {
                            Text("12 ruckias", style = MaterialTheme.typography.labelSmall, color = CoinGold)
                        }
                        if (config.showScore) {
                            Text("400 pts", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        }
                        if (config.showTimer) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = PlayEmerald, modifier = Modifier.size(13.dp))
                                Text(" 0:18", style = MaterialTheme.typography.labelSmall, color = PlayEmerald)
                            }
                        }
                    }
                    if (config.hudTitle.isNotBlank()) {
                        Text(config.hudTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = config.hudTitle,
                onValueChange = { text -> onUpdate { it.copy(hudTitle = text.take(40)) } },
                label = { Text("Mensaje en pantalla (UI)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = config.showCoins,
                    onClick = { onUpdate { it.copy(showCoins = !it.showCoins) } },
                    label = { Text("Ruckias") }
                )
                FilterChip(
                    selected = config.showLives,
                    onClick = { onUpdate { it.copy(showLives = !it.showLives) } },
                    label = { Text("Vidas") }
                )
                FilterChip(
                    selected = config.showScore,
                    onClick = { onUpdate { it.copy(showScore = !it.showScore) } },
                    label = { Text("Puntos") }
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = config.showTimer,
                    onClick = { onUpdate { it.copy(showTimer = !it.showTimer) } },
                    label = { Text("Timer") }
                )
                FilterChip(
                    selected = config.showControls,
                    onClick = { onUpdate { it.copy(showControls = !it.showControls) } },
                    label = { Text("Botones táctiles") }
                )
                Spacer(Modifier.weight(1f))
                MiniStepper("Vidas", config.startLives.coerceIn(1, 5)) { n -> onUpdate { it.copy(startLives = n) } }
            }
        }
    }
}
