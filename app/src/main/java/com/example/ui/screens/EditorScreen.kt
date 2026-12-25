package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.EntityKind
import com.example.model.GameMode
import com.example.model.LogicAction
import com.example.model.LogicEvent
import com.example.model.MarketCategory
import com.example.model.MarketItem
import com.example.model.ToolCategory
import com.example.model.UiConfig
import com.example.ui.components.ModeBadge
import com.example.ui.editor.Canvas2DEditor
import com.example.ui.editor.Canvas3DIsoEditor
import com.example.ui.editor.EntityPalettePanel
import com.example.ui.editor.UiHudConfigPanel
import com.example.ui.editor.VisualLogicPanel
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IsometricViolet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightSlate
import com.example.ui.theme.PlayEmerald
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.viewmodel.EditorState

@Composable
fun EditorScreen(
    editorState: EditorState,
    ownedItems: List<MarketItem>,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onCycleSky: () -> Unit,
    onUndo: () -> Unit,
    onSave: () -> Unit,
    onPlaytest: () -> Unit,
    onSelectCategory: (ToolCategory) -> Unit,
    onSelectKind: (EntityKind) -> Unit,
    onToggleErase: (Boolean) -> Unit,
    onEnemyTune: (Int, Int) -> Unit,
    onCoinRewardChange: (Int) -> Unit,
    onCellTap: (Int, Int, Int) -> Unit,
    onRotateIso: (Int) -> Unit,
    onChangeLayerY: (Int) -> Unit,
    onAddRule: (LogicEvent, LogicAction, Int) -> Unit,
    onToggleRule: (String) -> Unit,
    onChangeRuleParam: (String, Int) -> Unit,
    onDeleteRule: (String) -> Unit,
    onUpdateUiConfig: ((UiConfig) -> UiConfig) -> Unit,
    onImportOwnedPack: (MarketItem) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val project = editorState.project ?: return
    var showRenameDialog by remember { mutableStateOf(false) }

    val matchingOwnedPacks = remember(ownedItems, editorState.activeCategory) {
        ownedItems.filter {
            when (editorState.activeCategory) {
                ToolCategory.BLOCKS -> it.category == MarketCategory.BLOCK_PACK
                ToolCategory.ENEMIES -> it.category == MarketCategory.ENEMY_PACK
                ToolCategory.DECORATIONS -> it.category == MarketCategory.DECORATION
                ToolCategory.LOGIC -> it.category == MarketCategory.LOGIC_PACK
                else -> false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NightSlate)
    ) {
        // Compact Top Toolbar
        Surface(
            color = StudioSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver al estudio")
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showRenameDialog = true }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        ModeBadge(label = project.mode.label, is3D = project.mode == GameMode.THREE_D)
                    }
                    Text(
                        text = if (editorState.hasUnsavedChanges) "Sin guardar · Toca título" else "Guardado · ${project.entities.size} obj",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onUndo,
                    enabled = editorState.undoStack.isNotEmpty()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Deshacer")
                }
                IconButton(onClick = onSave, modifier = Modifier.testTag("editor_save_button")) {
                    Icon(Icons.Rounded.Save, contentDescription = "Guardar proyecto", tint = ElectricCyan)
                }
                Button(
                    onClick = onPlaytest,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlayEmerald,
                        contentColor = NightSlate
                    ),
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .testTag("editor_playtest_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(2.dp))
                    Text("Probar", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Canvas Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (project.mode == GameMode.TWO_D) {
                Canvas2DEditor(
                    entities = project.entities,
                    skyTheme = project.skyTheme,
                    eraseMode = editorState.eraseMode,
                    onCellTap = { x, y -> onCellTap(x, y, 0) }
                )
            } else {
                Canvas3DIsoEditor(
                    entities = project.entities,
                    skyTheme = project.skyTheme,
                    activeLayerY = editorState.activeLayerY,
                    rotationSteps = editorState.isoRotationSteps,
                    eraseMode = editorState.eraseMode,
                    onCellTap = { x, y, z -> onCellTap(x, y, z) }
                )
            }

            // Floating Sky Switcher & Save Chip
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NightSlate.copy(alpha = 0.78f),
                    modifier = Modifier
                        .border(1.dp, StudioBorder, RoundedCornerShape(50))
                        .clickable(onClick = onCycleSky)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = "Cambiar cielo", tint = ElectricCyan, modifier = Modifier.size(15.dp))
                        Text(project.skyTheme.label, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NightSlate.copy(alpha = 0.78f),
                    modifier = Modifier
                        .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clickable(onClick = onSave)
                        .testTag("editor_save_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Guardar proyecto", tint = ElectricCyan, modifier = Modifier.size(15.dp))
                        Text("Guardar", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    }
                }
            }

            // 3D Isometric Camera Rotation & Height Layer Y Controls
            if (project.mode == GameMode.THREE_D) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NightSlate.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .border(1.dp, IsometricViolet.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onRotateIso(-1) }, modifier = Modifier.testTag("iso_rotate_left")) {
                            Icon(Icons.Rounded.RotateLeft, contentDescription = "Girar escena izquierda", tint = IsometricViolet)
                        }
                        Text(
                            "${editorState.isoRotationSteps * 90}°",
                            style = MaterialTheme.typography.labelSmall,
                            color = IsometricViolet
                        )
                        IconButton(onClick = { onRotateIso(1) }, modifier = Modifier.testTag("iso_rotate_right")) {
                            Icon(Icons.Rounded.RotateRight, contentDescription = "Girar escena derecha", tint = IsometricViolet)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NightSlate.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { onChangeLayerY(1) }, modifier = Modifier.testTag("iso_layer_up")) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Subir capa Y", tint = ElectricCyan)
                        }
                        Text(
                            "Y:${editorState.activeLayerY}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { onChangeLayerY(-1) }, modifier = Modifier.testTag("iso_layer_down")) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Bajar capa Y", tint = ElectricCyan)
                        }
                    }
                }
            }

            // Hint Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = NightSlate.copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = if (editorState.eraseMode) "Toca un objeto para borrar" else "Toca la cuadrícula: ${editorState.selectedKind.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (editorState.eraseMode) Color(0xFFF43F5E) else Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Bottom 6-Tab Tool Dock
        Surface(
            color = StudioSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, StudioBorder)
        ) {
            Column {
                // 6 Tool Category Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ToolTabChip(ToolCategory.BLOCKS, Icons.Rounded.GridView, ElectricCyan, editorState.activeCategory == ToolCategory.BLOCKS, onSelectCategory)
                    ToolTabChip(ToolCategory.DECORATIONS, Icons.Rounded.AutoAwesome, PlayEmerald, editorState.activeCategory == ToolCategory.DECORATIONS, onSelectCategory)
                    ToolTabChip(ToolCategory.ENEMIES, Icons.Rounded.BugReport, Color(0xFFF43F5E), editorState.activeCategory == ToolCategory.ENEMIES, onSelectCategory)
                    ToolTabChip(ToolCategory.LOGIC, Icons.Rounded.Bolt, IsometricViolet, editorState.activeCategory == ToolCategory.LOGIC, onSelectCategory)
                    ToolTabChip(ToolCategory.UI, Icons.Rounded.Dashboard, Color(0xFF38BDF8), editorState.activeCategory == ToolCategory.UI, onSelectCategory)
                    ToolTabChip(ToolCategory.COINS, Icons.Rounded.MonetizationOn, CoinGold, editorState.activeCategory == ToolCategory.COINS, onSelectCategory)
                }

                // Active Tool Panel
                when (editorState.activeCategory) {
                    ToolCategory.LOGIC -> VisualLogicPanel(
                        rules = project.logicRules,
                        ownedLogicPacks = matchingOwnedPacks,
                        onAddRule = onAddRule,
                        onToggleRule = onToggleRule,
                        onChangeParam = onChangeRuleParam,
                        onDeleteRule = onDeleteRule,
                        onImportPack = onImportOwnedPack
                    )
                    ToolCategory.UI -> UiHudConfigPanel(
                        config = project.uiConfig,
                        onUpdate = onUpdateUiConfig
                    )
                    else -> EntityPalettePanel(
                        category = editorState.activeCategory,
                        selectedKind = editorState.selectedKind,
                        eraseMode = editorState.eraseMode,
                        enemySpeed = editorState.enemySpeed,
                        enemyDamage = editorState.enemyDamage,
                        coinReward = project.coinReward,
                        ownedPacks = matchingOwnedPacks,
                        onSelectKind = onSelectKind,
                        onToggleErase = onToggleErase,
                        onEnemyTune = onEnemyTune,
                        onCoinRewardChange = onCoinRewardChange,
                        onImportPack = onImportOwnedPack
                    )
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }

    if (showRenameDialog) {
        var tempTitle by remember { mutableStateOf(project.title) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = StudioSurface,
            title = { Text("Nombre del juego") },
            text = {
                OutlinedTextField(
                    value = tempTitle,
                    onValueChange = { if (it.length <= 32) tempTitle = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onTitleChange(tempTitle.ifBlank { project.title })
                    showRenameDialog = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun ToolTabChip(
    category: ToolCategory,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onSelect: (ToolCategory) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else StudioSurfaceHigh,
        modifier = Modifier
            .border(1.dp, if (selected) accent else StudioBorder, RoundedCornerShape(12.dp))
            .clickable { onSelect(category) }
            .testTag("tool_tab_${category.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Text(
                text = category.label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
