package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CommunityPost
import com.example.model.GameMode
import com.example.model.GameProject
import com.example.model.MarketCategory
import com.example.model.MarketItem
import com.example.model.SearchFilter
import com.example.model.UserProfile
import com.example.ui.components.CoinPill
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ModeBadge
import com.example.ui.components.ScenePreviewCanvas
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IsometricViolet
import com.example.ui.theme.NightSlate
import com.example.ui.theme.PlayEmerald
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh

private data class CreatorSummary(
    val name: String,
    val isCurrentUser: Boolean,
    val gamesCount: Int,
    val postsCount: Int,
    val resourcesCount: Int
)

@Composable
fun SearchScreen(
    user: UserProfile,
    query: String,
    selectedFilter: SearchFilter,
    projects: List<GameProject>,
    posts: List<CommunityPost>,
    marketItems: List<MarketItem>,
    onQueryChange: (String) -> Unit,
    onSelectFilter: (SearchFilter) -> Unit,
    onOpenProject: (String) -> Unit,
    onPlayProject: (String) -> Unit,
    onToggleLike: (CommunityPost) -> Unit,
    onBuyItem: (MarketItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val q = query.trim().lowercase()

    val matchingGames = remember(projects, q) {
        projects.filter {
            q.isEmpty() ||
                it.title.lowercase().contains(q) ||
                it.ownerName.lowercase().contains(q) ||
                it.mode.label.lowercase().contains(q)
        }
    }

    val matchingPosts = remember(posts, q) {
        posts.filter {
            q.isEmpty() ||
                it.title.lowercase().contains(q) ||
                it.body.lowercase().contains(q) ||
                it.authorName.lowercase().contains(q) ||
                it.category.label.lowercase().contains(q)
        }
    }

    val matchingResources = remember(marketItems, q) {
        marketItems.filter {
            q.isEmpty() ||
                it.title.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.sellerName.lowercase().contains(q) ||
                it.category.label.lowercase().contains(q)
        }
    }

    val allCreators = remember(user, projects, posts, marketItems) {
        val names = linkedSetOf<String>()
        names.add(user.displayName)
        projects.forEach { names.add(it.ownerName) }
        posts.forEach { names.add(it.authorName) }
        marketItems.forEach { names.add(it.sellerName) }
        names.map { name ->
            CreatorSummary(
                name = name,
                isCurrentUser = name == user.displayName,
                gamesCount = projects.count { it.ownerName == name } +
                    marketItems.count { it.sellerName == name && it.category == MarketCategory.GAME },
                postsCount = posts.count { it.authorName == name },
                resourcesCount = marketItems.count { it.sellerName == name }
            )
        }
    }

    val matchingPeople = remember(allCreators, q) {
        allCreators.filter { q.isEmpty() || it.name.lowercase().contains(q) }
    }

    val showGames = selectedFilter == SearchFilter.ALL || selectedFilter == SearchFilter.GAMES
    val showPosts = selectedFilter == SearchFilter.ALL || selectedFilter == SearchFilter.POSTS
    val showResources = selectedFilter == SearchFilter.ALL || selectedFilter == SearchFilter.RESOURCES
    val showPeople = selectedFilter == SearchFilter.ALL || selectedFilter == SearchFilter.PEOPLE

    val totalResults = (if (showGames) matchingGames.size else 0) +
        (if (showPosts) matchingPosts.size else 0) +
        (if (showResources) matchingResources.size else 0) +
        (if (showPeople) matchingPeople.size else 0)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Buscar", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Encuentra juegos, posts, recursos y personas en un solo lugar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Buscar juegos, posts, recursos o personas...") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = ElectricCyan)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { onSelectFilter(filter) },
                        label = { Text(filter.label) },
                        modifier = Modifier.testTag("search_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        // Quick suggestions when query is empty
        if (q.isEmpty()) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Sugerencias:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf("3D", "Neón", "LunaCraft", "PixelKai", "Ruckias", "Lógica").forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = StudioSurfaceHigh,
                            modifier = Modifier
                                .border(1.dp, StudioBorder, RoundedCornerShape(50))
                                .clickable { onQueryChange(tag) }
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        if (totalResults == 0) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Search,
                    title = "Sin resultados para \"$query\"",
                    subtitle = "Prueba con otro nombre o cambia el filtro a Todo."
                )
            }
        } else {
            // --- PERSONAS ---
            if (showPeople && matchingPeople.isNotEmpty()) {
                item {
                    SearchSectionHeader(
                        icon = Icons.Rounded.Person,
                        title = "Personas (${matchingPeople.size})",
                        accent = ElectricCyan
                    )
                }
                items(matchingPeople, key = { "person_${it.name}" }) { creator ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StudioSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                            .clickable {
                                onQueryChange(creator.name)
                                onSelectFilter(SearchFilter.ALL)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        (if (creator.isCurrentUser) PlayEmerald else IsometricViolet).copy(alpha = 0.2f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Person,
                                    contentDescription = creator.name,
                                    tint = if (creator.isCurrentUser) PlayEmerald else IsometricViolet,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (creator.isCurrentUser) "${creator.name} (Tú)" else creator.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${creator.gamesCount} juegos · ${creator.postsCount} posts · ${creator.resourcesCount} recursos",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "Ver todo",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                        }
                    }
                }
            }

            // --- JUEGOS ---
            if (showGames && matchingGames.isNotEmpty()) {
                item {
                    SearchSectionHeader(
                        icon = Icons.Rounded.SportsEsports,
                        title = "Juegos (${matchingGames.size})",
                        accent = PlayEmerald
                    )
                }
                items(matchingGames, key = { "game_${it.id}" }) { project ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StudioSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                            .clickable { onOpenProject(project.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                ScenePreviewCanvas(
                                    mode = project.mode,
                                    entities = project.entities,
                                    skyTheme = project.skyTheme,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ModeBadge(label = project.mode.label, is3D = project.mode == GameMode.THREE_D)
                                }
                                Text(project.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "Por ${project.ownerName} · ${project.visits} visitas",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onPlayProject(project.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PlayEmerald,
                                    contentColor = NightSlate
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = "Jugar",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // --- POSTS ---
            if (showPosts && matchingPosts.isNotEmpty()) {
                item {
                    SearchSectionHeader(
                        icon = Icons.Rounded.Forum,
                        title = "Posts (${matchingPosts.size})",
                        accent = IsometricViolet
                    )
                }
                items(matchingPosts, key = { "post_${it.id}" }) { post ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StudioSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ModeBadge(label = post.category.label, is3D = post.previewMode == GameMode.THREE_D)
                                Text("por ${post.authorName}", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                            }
                            Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                post.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onToggleLike(post) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    if (post.likedByUser) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Me gusta",
                                    tint = if (post.likedByUser) DangerCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("${post.likesCount}", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // --- RECURSOS ---
            if (showResources && matchingResources.isNotEmpty()) {
                item {
                    SearchSectionHeader(
                        icon = Icons.Rounded.Storefront,
                        title = "Recursos (${matchingResources.size})",
                        accent = CoinGold
                    )
                }
                items(matchingResources, key = { "res_${it.id}" }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StudioSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                ModeBadge(label = item.category.label, is3D = item.previewMode == GameMode.THREE_D)
                                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "por ${item.sellerName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (item.isOwned) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Adquirido", tint = PlayEmerald, modifier = Modifier.size(22.dp))
                            } else {
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    CoinPill(coins = item.priceCoins)
                                    Button(
                                        onClick = { onBuyItem(item) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CoinGold,
                                            contentColor = NightSlate
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Comprar", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun SearchSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
    }
}
