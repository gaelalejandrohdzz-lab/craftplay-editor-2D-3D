package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GameMode
import com.example.model.GameProject
import com.example.model.MarketCategory
import com.example.model.MarketItem
import com.example.model.UserProfile
import com.example.ui.components.CoinPill
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ModeBadge
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NightSlate
import com.example.ui.theme.PlayEmerald
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface

@Composable
fun MarketScreen(
    user: UserProfile,
    items: List<MarketItem>,
    projects: List<GameProject>,
    selectedCategory: MarketCategory,
    onSelectCategory: (MarketCategory) -> Unit,
    onBuyItem: (MarketItem) -> Unit,
    onSellItem: (title: String, desc: String, category: MarketCategory, price: Int, projectId: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSellDialog by remember { mutableStateOf(false) }

    val filtered = remember(items, selectedCategory) {
        if (selectedCategory == MarketCategory.ALL) items else items.filter { it.category == selectedCategory }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tienda Virtual", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            text = "Compra y vende juegos, bloques, enemigos o lógica con ruckias.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CoinPill(coins = user.coins)
                }
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MarketCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.Storefront,
                        title = "No hay artículos aquí",
                        subtitle = "Usa el botón Vender para publicar tu creación.",
                        accent = CoinGold
                    )
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StudioSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorder, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ModeBadge(label = item.category.label, is3D = item.previewMode == GameMode.THREE_D)
                                    Text("por ${item.sellerName}", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                                }
                                Text("${item.salesCount} ventas", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CoinPill(coins = item.priceCoins)
                                if (item.isOwned) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PlayEmerald, modifier = Modifier.size(18.dp))
                                        Text("En tu inventario", style = MaterialTheme.typography.labelLarge, color = PlayEmerald)
                                    }
                                } else {
                                    Button(
                                        onClick = { onBuyItem(item) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CoinGold,
                                            contentColor = NightSlate
                                        ),
                                        modifier = Modifier.testTag("buy_item_${item.id}")
                                    ) {
                                        Text("Comprar", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showSellDialog = true },
            containerColor = CoinGold,
            contentColor = NightSlate,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("sell_item_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Sell,
                contentDescription = "Vender creación"
            )
        }
    }

    if (showSellDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(MarketCategory.BLOCK_PACK) }
        var price by remember { mutableIntStateOf(50) }
        var sourceProjectId by remember { mutableStateOf(projects.firstOrNull()?.id) }

        AlertDialog(
            onDismissRequest = { showSellDialog = false },
            containerColor = StudioSurface,
            title = { Text("Vender tu creación", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 42) title = it },
                        label = { Text("Nombre del pack o juego") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { if (it.length <= 160) desc = it },
                        label = { Text("¿Qué incluye?") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            MarketCategory.GAME,
                            MarketCategory.BLOCK_PACK,
                            MarketCategory.ENEMY_PACK,
                            MarketCategory.DECORATION,
                            MarketCategory.LOGIC_PACK
                        ).forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
                        }
                    }
                    if (projects.isNotEmpty()) {
                        Text("Extraer de proyecto:", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            projects.forEach { p ->
                                FilterChip(
                                    selected = sourceProjectId == p.id,
                                    onClick = { sourceProjectId = p.id },
                                    label = { Text(p.title, maxLines = 1) }
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Precio: $price ruckias", style = MaterialTheme.typography.labelLarge, color = CoinGold)
                    }
                    Slider(
                        value = price.toFloat(),
                        onValueChange = { price = it.toInt() },
                        valueRange = 10f..250f,
                        colors = SliderDefaults.colors(thumbColor = CoinGold, activeTrackColor = CoinGold)
                    )
                    Text(
                        text = "Ruckias 100% virtuales dentro de CraftPlay.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSellItem(title, desc, category, price, sourceProjectId)
                        showSellDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoinGold, contentColor = NightSlate)
                ) {
                    Text("Publicar venta", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSellDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
