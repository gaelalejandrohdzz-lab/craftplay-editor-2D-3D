package com.example.model

object StarterContent {

    fun default2DEntities(): List<SceneEntity> = listOf(
        // Ground row (y = 0 is bottom in 2D grid, height 0..9, width 0..15)
        SceneEntity(kind = EntityKind.GRASS, x = 0, y = 0),
        SceneEntity(kind = EntityKind.GRASS, x = 1, y = 0),
        SceneEntity(kind = EntityKind.GRASS, x = 2, y = 0),
        SceneEntity(kind = EntityKind.GRASS, x = 3, y = 0),
        SceneEntity(kind = EntityKind.GRASS, x = 4, y = 0),
        SceneEntity(kind = EntityKind.LAVA, x = 5, y = 0),
        SceneEntity(kind = EntityKind.LAVA, x = 6, y = 0),
        SceneEntity(kind = EntityKind.STONE, x = 7, y = 0),
        SceneEntity(kind = EntityKind.STONE, x = 8, y = 0),
        SceneEntity(kind = EntityKind.STONE, x = 9, y = 0),
        SceneEntity(kind = EntityKind.STONE, x = 10, y = 0),
        SceneEntity(kind = EntityKind.GRASS, x = 11, y = 0),
        SceneEntity(kind = EntityKind.GRASS, x = 12, y = 0),
        SceneEntity(kind = EntityKind.GRASS, x = 13, y = 0),
        SceneEntity(kind = EntityKind.GRASS, x = 14, y = 0),
        // Elevated platforms
        SceneEntity(kind = EntityKind.PLATFORM, x = 4, y = 2),
        SceneEntity(kind = EntityKind.PLATFORM, x = 5, y = 2),
        SceneEntity(kind = EntityKind.NEON_BRICK, x = 8, y = 3),
        SceneEntity(kind = EntityKind.NEON_BRICK, x = 9, y = 3),
        SceneEntity(kind = EntityKind.BOUNCE_PAD, x = 10, y = 1),
        SceneEntity(kind = EntityKind.PLATFORM, x = 12, y = 4),
        SceneEntity(kind = EntityKind.PLATFORM, x = 13, y = 4),
        // Player spawn & goal
        SceneEntity(kind = EntityKind.PLAYER_SPAWN, x = 1, y = 1),
        SceneEntity(kind = EntityKind.GOAL_FLAG, x = 13, y = 5),
        // Decorations
        SceneEntity(kind = EntityKind.TREE, x = 0, y = 1),
        SceneEntity(kind = EntityKind.LAMP, x = 3, y = 1),
        SceneEntity(kind = EntityKind.CRYSTAL, x = 7, y = 1),
        SceneEntity(kind = EntityKind.SIGNPOST, x = 11, y = 1),
        SceneEntity(kind = EntityKind.CLOUD, x = 3, y = 7),
        SceneEntity(kind = EntityKind.CLOUD, x = 10, y = 7),
        // Enemies
        SceneEntity(kind = EntityKind.SLIME, x = 8, y = 1, speed = 1, damage = 1),
        SceneEntity(kind = EntityKind.JUMPER, x = 12, y = 1, speed = 1, damage = 1),
        // Coins
        SceneEntity(kind = EntityKind.COIN_GOLD, x = 2, y = 2, value = 1),
        SceneEntity(kind = EntityKind.COIN_GOLD, x = 4, y = 3, value = 1),
        SceneEntity(kind = EntityKind.COIN_GEM, x = 5, y = 3, value = 5),
        SceneEntity(kind = EntityKind.COIN_GOLD, x = 8, y = 4, value = 1),
        SceneEntity(kind = EntityKind.COIN_GOLD, x = 9, y = 4, value = 1),
        SceneEntity(kind = EntityKind.COIN_CHEST, x = 12, y = 5, value = 10)
    )

    fun default3DEntities(): List<SceneEntity> {
        val list = mutableListOf<SceneEntity>()
        // 7x7 base diorama floor at y = 0
        for (x in 0..6) {
            for (z in 0..6) {
                val isPath = x == 3 || z == 3
                val isCorner = (x == 0 || x == 6) && (z == 0 || z == 6)
                val kind = when {
                    isPath -> EntityKind.PLATFORM
                    isCorner -> EntityKind.STONE
                    else -> EntityKind.GRASS
                }
                list.add(SceneEntity(kind = kind, x = x, y = 0, z = z))
            }
        }
        // Raised temple steps (y = 1, y = 2)
        list.add(SceneEntity(kind = EntityKind.NEON_BRICK, x = 4, y = 1, z = 1))
        list.add(SceneEntity(kind = EntityKind.NEON_BRICK, x = 5, y = 1, z = 1))
        list.add(SceneEntity(kind = EntityKind.NEON_BRICK, x = 5, y = 1, z = 2))
        list.add(SceneEntity(kind = EntityKind.NEON_BRICK, x = 5, y = 2, z = 1))
        list.add(SceneEntity(kind = EntityKind.BOUNCE_PAD, x = 3, y = 1, z = 2))
        // Hazard corner
        list.add(SceneEntity(kind = EntityKind.LAVA, x = 1, y = 0, z = 5))
        // Decorations
        list.add(SceneEntity(kind = EntityKind.TREE, x = 0, y = 1, z = 0))
        list.add(SceneEntity(kind = EntityKind.CRYSTAL, x = 6, y = 1, z = 0))
        list.add(SceneEntity(kind = EntityKind.CRYSTAL, x = 0, y = 1, z = 6))
        list.add(SceneEntity(kind = EntityKind.LAMP, x = 2, y = 1, z = 4))
        list.add(SceneEntity(kind = EntityKind.CRATE, x = 6, y = 1, z = 6))
        // Player, Goal, Enemies, Coins
        list.add(SceneEntity(kind = EntityKind.PLAYER_SPAWN, x = 1, y = 1, z = 3))
        list.add(SceneEntity(kind = EntityKind.GOAL_FLAG, x = 5, y = 3, z = 1))
        list.add(SceneEntity(kind = EntityKind.SLIME, x = 4, y = 1, z = 4, speed = 1, damage = 1))
        list.add(SceneEntity(kind = EntityKind.JUMPER, x = 2, y = 1, z = 1, speed = 1, damage = 1))
        list.add(SceneEntity(kind = EntityKind.COIN_GOLD, x = 2, y = 1, z = 3, value = 1))
        list.add(SceneEntity(kind = EntityKind.COIN_GOLD, x = 3, y = 1, z = 3, value = 1))
        list.add(SceneEntity(kind = EntityKind.COIN_GEM, x = 4, y = 2, z = 1, value = 5))
        list.add(SceneEntity(kind = EntityKind.COIN_CHEST, x = 5, y = 2, z = 2, value = 10))
        return list
    }

    fun defaultRules(): List<LogicRule> = listOf(
        LogicRule(event = LogicEvent.ON_TOUCH_COIN, action = LogicAction.ADD_SCORE, param = 100),
        LogicRule(event = LogicEvent.ON_TOUCH_ENEMY, action = LogicAction.LOSE_LIFE, param = 1),
        LogicRule(event = LogicEvent.ON_REACH_GOAL, action = LogicAction.SHOW_WIN, param = 1),
        LogicRule(event = LogicEvent.ON_COLLECT_FIVE, action = LogicAction.ADD_COINS, param = 5)
    )

    fun starterProjects(ownerId: String, ownerName: String): List<GameProject> = listOf(
        GameProject(
            id = "starter_2d_island",
            ownerId = ownerId,
            ownerName = ownerName,
            title = "Isla de Salto Neón",
            mode = GameMode.TWO_D,
            skyTheme = SkyTheme.CYBER_NIGHT,
            entities = default2DEntities(),
            logicRules = defaultRules(),
            uiConfig = UiConfig(hudTitle = "¡Llega a la meta con ruckias!"),
            coinReward = 35
        ),
        GameProject(
            id = "starter_3d_temple",
            ownerId = ownerId,
            ownerName = ownerName,
            title = "Templo Isométrico 3D",
            mode = GameMode.THREE_D,
            skyTheme = SkyTheme.SUNSET_NEON,
            entities = default3DEntities(),
            logicRules = defaultRules(),
            uiConfig = UiConfig(hudTitle = "Sube al cristal y gana"),
            coinReward = 60
        )
    )

    fun starterPosts(): List<CommunityPost> = listOf(
        CommunityPost(
            id = "post_seed_1",
            authorId = "creator_luna",
            authorName = "LunaCraft",
            category = PostCategory.GAME_3D,
            title = "Mi primer templo flotante 3D",
            body = "Combiné bloques neón con trampolines y un cofre oculto en el piso 3. ¡Giren la cámara 180° para ver el camino secreto!",
            previewMode = GameMode.THREE_D,
            previewEntities = default3DEntities(),
            likesCount = 24,
            createdAt = System.currentTimeMillis() - 1000L * 60 * 45
        ),
        CommunityPost(
            id = "post_seed_2",
            authorId = "creator_kai",
            authorName = "PixelKai",
            category = PostCategory.GAME_2D,
            title = "Combo de lógica visual sin scripts",
            body = "Con 4 tarjetas Evento→Acción hice que juntar 5 ruckias dé +5 ruckias extra y active destellos neón.",
            previewMode = GameMode.TWO_D,
            previewEntities = default2DEntities(),
            likesCount = 19,
            createdAt = System.currentTimeMillis() - 1000L * 60 * 140
        ),
        CommunityPost(
            id = "post_seed_3",
            authorId = "creator_nova",
            authorName = "NovaBlocks",
            category = PostCategory.IDEA,
            title = "Tip: pon una señal antes de cada salto largo",
            body = "Las decoraciones como señales y faroles ayudan muchísimo al jugador a leer dónde saltar en niveles rápidos.",
            previewMode = GameMode.TWO_D,
            previewEntities = listOf(
                SceneEntity(kind = EntityKind.GRASS, x = 2, y = 0),
                SceneEntity(kind = EntityKind.GRASS, x = 3, y = 0),
                SceneEntity(kind = EntityKind.SIGNPOST, x = 3, y = 1),
                SceneEntity(kind = EntityKind.LAMP, x = 2, y = 1),
                SceneEntity(kind = EntityKind.BOUNCE_PAD, x = 4, y = 1),
                SceneEntity(kind = EntityKind.COIN_GEM, x = 6, y = 3)
            ),
            likesCount = 11,
            createdAt = System.currentTimeMillis() - 1000L * 60 * 320
        )
    )

    fun starterMarketItems(): List<MarketItem> = listOf(
        MarketItem(
            id = "mkt_pack_neon_blocks",
            sellerId = "creator_nova",
            sellerName = "NovaBlocks",
            title = "Pack Bloques Neón + Trampolines",
            description = "Set listo para insertar: 4 bloques neón, 2 trampolines y 2 plataformas flotantes.",
            category = MarketCategory.BLOCK_PACK,
            priceCoins = 45,
            previewMode = GameMode.TWO_D,
            salesCount = 38,
            payloadJson = GameJsonCodec.encodeMarketPayload(
                entities = listOf(
                    SceneEntity(kind = EntityKind.NEON_BRICK, x = 6, y = 3),
                    SceneEntity(kind = EntityKind.NEON_BRICK, x = 7, y = 3),
                    SceneEntity(kind = EntityKind.BOUNCE_PAD, x = 5, y = 1),
                    SceneEntity(kind = EntityKind.PLATFORM, x = 8, y = 4),
                    SceneEntity(kind = EntityKind.PLATFORM, x = 9, y = 4)
                ),
                rules = emptyList()
            )
        ),
        MarketItem(
            id = "mkt_pack_enemies",
            sellerId = "creator_kai",
            sellerName = "PixelKai",
            title = "Escuadrón Enemigo Pro",
            description = "Incluye Slime veloz, Saltador ágil y Centinela de doble daño listos para tus niveles.",
            category = MarketCategory.ENEMY_PACK,
            priceCoins = 70,
            previewMode = GameMode.TWO_D,
            salesCount = 29,
            payloadJson = GameJsonCodec.encodeMarketPayload(
                entities = listOf(
                    SceneEntity(kind = EntityKind.SLIME, x = 6, y = 1, speed = 2, damage = 1),
                    SceneEntity(kind = EntityKind.JUMPER, x = 9, y = 1, speed = 2, damage = 1),
                    SceneEntity(kind = EntityKind.TURRET, x = 11, y = 1, speed = 1, damage = 2)
                ),
                rules = emptyList()
            )
        ),
        MarketItem(
            id = "mkt_pack_logic",
            sellerId = "creator_luna",
            sellerName = "LunaCraft",
            title = "Módulo Lógica Arcade Boost",
            description = "3 tarjetas visuales: Súper salto al pulsar, +150 pts por ruckia y cura de vida cada 5 ruckias.",
            category = MarketCategory.LOGIC_PACK,
            priceCoins = 55,
            previewMode = GameMode.TWO_D,
            salesCount = 41,
            payloadJson = GameJsonCodec.encodeMarketPayload(
                entities = emptyList(),
                rules = listOf(
                    LogicRule(event = LogicEvent.ON_TAP_JUMP, action = LogicAction.BOOST_JUMP, param = 30),
                    LogicRule(event = LogicEvent.ON_TOUCH_COIN, action = LogicAction.ADD_SCORE, param = 150),
                    LogicRule(event = LogicEvent.ON_COLLECT_FIVE, action = LogicAction.HEAL_LIFE, param = 1)
                )
            )
        ),
        MarketItem(
            id = "mkt_pack_decor",
            sellerId = "creator_luna",
            sellerName = "LunaCraft",
            title = "Decoraciones Jardín Místico",
            description = "Árboles, cristales luminosos, faroles dorados y nubes flotantes para dar vida a tu mundo.",
            category = MarketCategory.DECORATION,
            priceCoins = 35,
            previewMode = GameMode.THREE_D,
            salesCount = 52,
            payloadJson = GameJsonCodec.encodeMarketPayload(
                entities = listOf(
                    SceneEntity(kind = EntityKind.TREE, x = 1, y = 1, z = 1),
                    SceneEntity(kind = EntityKind.CRYSTAL, x = 2, y = 1, z = 1),
                    SceneEntity(kind = EntityKind.LAMP, x = 3, y = 1, z = 2),
                    SceneEntity(kind = EntityKind.CRATE, x = 4, y = 1, z = 1)
                ),
                rules = emptyList()
            )
        ),
        MarketItem(
            id = "mkt_game_3d",
            sellerId = "creator_luna",
            sellerName = "LunaCraft",
            title = "Ciudadela de Ruckias 3D",
            description = "Escena isométrica jugable con rutas elevadas, enemigos y tesoro principal.",
            category = MarketCategory.GAME,
            priceCoins = 95,
            previewMode = GameMode.THREE_D,
            salesCount = 17,
            payloadJson = GameJsonCodec.encodeMarketPayload(
                entities = default3DEntities(),
                rules = defaultRules()
            )
        )
    )
}
