package com.example.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class GameMode(val label: String) {
    TWO_D("2D"),
    THREE_D("3D Iso")
}

enum class SkyTheme(val label: String, val topColor: Long, val bottomColor: Long) {
    CYBER_NIGHT("Noche Neón", 0xFF0A1024, 0xFF1A1E3E),
    SUNSET_NEON("Atardecer", 0xFF2B1038, 0xFF5A254B),
    MINT_SKY("Cielo Menta", 0xFF0A2431, 0xFF13484E),
    VOLCANO("Volcán", 0xFF240B14, 0xFF4D1A1E)
}

enum class ToolCategory(val label: String) {
    BLOCKS("Bloques"),
    DECORATIONS("Decoración"),
    ENEMIES("Enemigos"),
    LOGIC("Lógica"),
    UI("UI"),
    COINS("Ruckias")
}

enum class EntityKind(
    val displayName: String,
    val category: ToolCategory,
    val primaryColor: Long,
    val sideColor: Long,
    val isSolid: Boolean = false,
    val isHazard: Boolean = false,
    val isCollectible: Boolean = false,
    val isEnemy: Boolean = false,
    val defaultValue: Int = 1
) {
    // Blocks
    GRASS("Hierba", ToolCategory.BLOCKS, 0xFF22C55E, 0xFF78350F, isSolid = true),
    STONE("Piedra", ToolCategory.BLOCKS, 0xFF64748B, 0xFF334155, isSolid = true),
    PLATFORM("Plataforma", ToolCategory.BLOCKS, 0xFF22D3EE, 0xFF0E7490, isSolid = true),
    NEON_BRICK("Bloque Neón", ToolCategory.BLOCKS, 0xFFA855F7, 0xFF6B21A8, isSolid = true),
    BOUNCE_PAD("Trampolín", ToolCategory.BLOCKS, 0xFF38BDF8, 0xFF0284C7, isSolid = true),
    GOAL_FLAG("Meta", ToolCategory.BLOCKS, 0xFF10B981, 0xFF047857, isSolid = false),
    LAVA("Lava", ToolCategory.BLOCKS, 0xFFF43F5E, 0xFF9F1239, isSolid = false, isHazard = true),

    // Decorations
    TREE("Árbol", ToolCategory.DECORATIONS, 0xFF16A34A, 0xFF713F12),
    CRYSTAL("Cristal", ToolCategory.DECORATIONS, 0xFFC084FC, 0xFF7E22CE),
    LAMP("Farol", ToolCategory.DECORATIONS, 0xFFFDE047, 0xFF475569),
    CLOUD("Nube", ToolCategory.DECORATIONS, 0xFFE2E8F0, 0xFF94A3B8),
    CRATE("Caja", ToolCategory.DECORATIONS, 0xFFD97706, 0xFF92400E),
    SIGNPOST("Señal", ToolCategory.DECORATIONS, 0xFFF59E0B, 0xFF78350F),

    // Enemies
    SLIME("Slime", ToolCategory.ENEMIES, 0xFFF43F5E, 0xFFBE123C, isEnemy = true, defaultValue = 1),
    JUMPER("Saltador", ToolCategory.ENEMIES, 0xFFFB7185, 0xFFE11D48, isEnemy = true, defaultValue = 1),
    TURRET("Centinela", ToolCategory.ENEMIES, 0xFFF97316, 0xFFC2410C, isEnemy = true, defaultValue = 2),

    // Coins
    COIN_GOLD("Ruckia +1", ToolCategory.COINS, 0xFFFBBF24, 0xFFB45309, isCollectible = true, defaultValue = 1),
    COIN_GEM("Gema +5", ToolCategory.COINS, 0xFF22D3EE, 0xFF0E7490, isCollectible = true, defaultValue = 5),
    COIN_CHEST("Cofre +10", ToolCategory.COINS, 0xFFF59E0B, 0xFF78350F, isCollectible = true, defaultValue = 10),

    // Spawn marker
    PLAYER_SPAWN("Inicio", ToolCategory.BLOCKS, 0xFF38BDF8, 0xFF0369A1);

    fun color(): Color = Color(primaryColor)
    fun shadedColor(): Color = Color(sideColor)

    companion object {
        fun forCategory(cat: ToolCategory): List<EntityKind> = when (cat) {
            ToolCategory.BLOCKS -> listOf(GRASS, STONE, PLATFORM, NEON_BRICK, BOUNCE_PAD, GOAL_FLAG, LAVA, PLAYER_SPAWN)
            ToolCategory.DECORATIONS -> listOf(TREE, CRYSTAL, LAMP, CLOUD, CRATE, SIGNPOST)
            ToolCategory.ENEMIES -> listOf(SLIME, JUMPER, TURRET)
            ToolCategory.COINS -> listOf(COIN_GOLD, COIN_GEM, COIN_CHEST)
            else -> emptyList()
        }
    }
}

data class SceneEntity(
    val id: String = UUID.randomUUID().toString(),
    val kind: EntityKind,
    val x: Int,
    val y: Int,
    val z: Int = 0,
    val speed: Int = 1,
    val damage: Int = 1,
    val value: Int = kind.defaultValue
)

enum class LogicEvent(val label: String, val accent: Long) {
    ON_TOUCH_COIN("Al tocar ruckia", 0xFFFBBF24),
    ON_TOUCH_ENEMY("Al tocar enemigo", 0xFFF43F5E),
    ON_REACH_GOAL("Al llegar a la meta", 0xFF10B981),
    ON_TAP_JUMP("Al pulsar saltar", 0xFF22D3EE),
    ON_COLLECT_FIVE("Al juntar 5 ruckias", 0xFFA855F7),
    EVERY_TWO_SEC("Cada 2 segundos", 0xFF38BDF8)
}

enum class LogicAction(val label: String, val unit: String, val defaultParam: Int) {
    ADD_COINS("Sumar ruckias", "ruckias", 2),
    LOSE_LIFE("Restar vidas", "vida", 1),
    SHOW_WIN("Mostrar victoria", "", 1),
    BOOST_JUMP("Impulso de salto", "%", 25),
    ADD_SCORE("Sumar puntos", "pts", 100),
    HEAL_LIFE("Recuperar vida", "vida", 1),
    SPAWN_SPARKLE("Destello neón", "", 1)
}

data class LogicRule(
    val id: String = UUID.randomUUID().toString(),
    val event: LogicEvent,
    val action: LogicAction,
    val param: Int = action.defaultParam,
    val enabled: Boolean = true
)

data class UiConfig(
    val showCoins: Boolean = true,
    val showLives: Boolean = true,
    val showScore: Boolean = true,
    val showTimer: Boolean = true,
    val showControls: Boolean = true,
    val hudTitle: String = "¡Recoge todas las ruckias!",
    val startLives: Int = 3
)

data class VisitMilestone(
    val tier: Int,
    val requiredVisits: Int,
    val rewardRuckias: Int
)

object VisitMilestones {
    val all: List<VisitMilestone> = listOf(
        VisitMilestone(tier = 1, requiredVisits = 5, rewardRuckias = 25),
        VisitMilestone(tier = 2, requiredVisits = 15, rewardRuckias = 60),
        VisitMilestone(tier = 3, requiredVisits = 30, rewardRuckias = 120),
        VisitMilestone(tier = 4, requiredVisits = 60, rewardRuckias = 250),
        VisitMilestone(tier = 5, requiredVisits = 100, rewardRuckias = 500)
    )

    fun nextClaimable(visits: Int, claimedTier: Int): VisitMilestone? =
        all.firstOrNull { it.tier > claimedTier && visits >= it.requiredVisits }

    fun nextTarget(claimedTier: Int): VisitMilestone? =
        all.firstOrNull { it.tier > claimedTier }
}

data class GameProject(
    val id: String = UUID.randomUUID().toString(),
    val ownerId: String,
    val ownerName: String,
    val title: String,
    val mode: GameMode,
    val skyTheme: SkyTheme = SkyTheme.CYBER_NIGHT,
    val entities: List<SceneEntity> = emptyList(),
    val logicRules: List<LogicRule> = emptyList(),
    val uiConfig: UiConfig = UiConfig(),
    val coinReward: Int = 25,
    val visits: Int = 0,
    val claimedVisitTier: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class PostCategory(val label: String) {
    ALL("Todo"),
    GAME_2D("Juego 2D"),
    GAME_3D("Diorama 3D"),
    ASSET("Recurso"),
    IDEA("Tip / Idea")
}

data class CommunityPost(
    val id: String = UUID.randomUUID().toString(),
    val authorId: String,
    val authorName: String,
    val category: PostCategory,
    val title: String,
    val body: String,
    val previewMode: GameMode = GameMode.TWO_D,
    val previewEntities: List<SceneEntity> = emptyList(),
    val likesCount: Int = 0,
    val likedByUser: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class MarketCategory(val label: String) {
    ALL("Todo"),
    GAME("Juegos"),
    BLOCK_PACK("Bloques"),
    ENEMY_PACK("Enemigos"),
    DECORATION("Decoración"),
    LOGIC_PACK("Lógica")
}

data class MarketItem(
    val id: String = UUID.randomUUID().toString(),
    val sellerId: String,
    val sellerName: String,
    val title: String,
    val description: String,
    val category: MarketCategory,
    val priceCoins: Int,
    val payloadJson: String,
    val previewMode: GameMode = GameMode.TWO_D,
    val salesCount: Int = 0,
    val isOwned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class UserProfile(
    val id: String,
    val displayName: String,
    val coins: Int,
    val createdAt: Long = System.currentTimeMillis()
)

enum class StudioTab {
    STUDIO, SEARCH, COMMUNITY, MARKET, PROFILE
}

enum class SearchFilter(val label: String) {
    ALL("Todo"),
    GAMES("Juegos"),
    POSTS("Posts"),
    RESOURCES("Recursos"),
    PEOPLE("Personas")
}

sealed interface ActiveScreen {
    data object Auth : ActiveScreen
    data class Main(val tab: StudioTab = StudioTab.STUDIO) : ActiveScreen
    data class Editor(val projectId: String) : ActiveScreen
    data class Playtest(val projectId: String) : ActiveScreen
}
