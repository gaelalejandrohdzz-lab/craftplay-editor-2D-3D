package com.example.data

import com.example.model.CommunityPost
import com.example.model.GameJsonCodec
import com.example.model.GameMode
import com.example.model.GameProject
import com.example.model.MarketCategory
import com.example.model.MarketItem
import com.example.model.PostCategory
import com.example.model.SkyTheme
import com.example.model.StarterContent
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CraftPlayRepository(private val dao: CraftPlayDao) {

    companion object {
        const val NORMAL_USER_ID = "normal_creator_local"
        const val WELCOME_COINS = 500
    }

    suspend fun ensureCommunitySeeded() {
        if (dao.countPosts() == 0) {
            dao.insertPostsIgnore(StarterContent.starterPosts().map { it.toEntity() })
        }
        if (dao.countMarketItems() == 0) {
            dao.insertMarketItemsIgnore(StarterContent.starterMarketItems().map { it.toEntity() })
        }
    }

    suspend fun signInNormal(displayName: String): UserProfile {
        ensureCommunitySeeded()
        val cleanName = displayName.trim().ifBlank { "CreadorPro" }.take(24)
        val existing = dao.getProfileOnce(NORMAL_USER_ID)
        val profile = if (existing == null) {
            UserProfileEntity(
                id = NORMAL_USER_ID,
                displayName = cleanName,
                isAnonymous = false,
                coins = WELCOME_COINS,
                createdAt = System.currentTimeMillis()
            )
        } else {
            existing.copy(displayName = cleanName, isAnonymous = false)
        }
        dao.upsertProfile(profile)
        if (dao.countProjects(NORMAL_USER_ID) == 0) {
            StarterContent.starterProjects(NORMAL_USER_ID, cleanName).forEach {
                dao.upsertProject(it.toEntity())
            }
        }
        return profile.toModel()
    }

    fun observeProfile(userId: String): Flow<UserProfile?> =
        dao.observeProfile(userId).map { it?.toModel() }

    fun observeProjects(ownerId: String): Flow<List<GameProject>> =
        dao.observeProjects(ownerId).map { list -> list.map { it.toModel() } }

    fun observePosts(): Flow<List<CommunityPost>> =
        dao.observePosts().map { list -> list.map { it.toModel() } }

    fun observeMarketItems(): Flow<List<MarketItem>> =
        dao.observeMarketItems().map { list -> list.map { it.toModel() } }

    suspend fun getProject(projectId: String): GameProject? =
        dao.getProjectOnce(projectId)?.toModel()

    suspend fun countProjects(ownerId: String): Int = dao.countProjects(ownerId)

    suspend fun saveProject(project: GameProject) {
        dao.upsertProject(project.copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun deleteProject(projectId: String) {
        dao.deleteProject(projectId)
    }

    suspend fun incrementVisits(projectId: String) {
        dao.incrementProjectVisits(projectId)
    }

    suspend fun claimVisitMilestone(userId: String, projectId: String, tier: Int, rewardRuckias: Int) {
        dao.updateClaimedVisitTier(projectId, tier)
        if (rewardRuckias > 0) dao.adjustCoins(userId, rewardRuckias)
    }

    suspend fun addCoins(userId: String, amount: Int) {
        if (amount > 0) dao.adjustCoins(userId, amount)
    }

    suspend fun createPost(post: CommunityPost) {
        dao.upsertPost(post.toEntity())
    }

    suspend fun togglePostLike(post: CommunityPost) {
        val nextLiked = !post.likedByUser
        val nextCount = (post.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
        dao.updatePostLike(post.id, nextCount, nextLiked)
    }

    suspend fun publishMarketItem(item: MarketItem) {
        dao.upsertMarketItem(item.toEntity())
    }

    suspend fun buyMarketItem(buyerId: String, itemId: String): Boolean =
        dao.buyMarketItem(buyerId, itemId)

    private fun UserProfileEntity.toModel() = UserProfile(
        id = id,
        displayName = displayName,
        coins = coins,
        createdAt = createdAt
    )

    private fun GameProject.toEntity() = GameProjectEntity(
        id = id,
        ownerId = ownerId,
        ownerName = ownerName,
        title = title,
        mode = mode.name,
        skyTheme = skyTheme.name,
        entitiesJson = GameJsonCodec.encodeEntities(entities),
        logicRulesJson = GameJsonCodec.encodeRules(logicRules),
        uiConfigJson = GameJsonCodec.encodeUiConfig(uiConfig),
        coinReward = coinReward,
        visits = visits,
        claimedVisitTier = claimedVisitTier,
        updatedAt = updatedAt
    )

    private fun GameProjectEntity.toModel() = GameProject(
        id = id,
        ownerId = ownerId,
        ownerName = ownerName,
        title = title,
        mode = GameMode.entries.firstOrNull { it.name == mode } ?: GameMode.TWO_D,
        skyTheme = SkyTheme.entries.firstOrNull { it.name == skyTheme } ?: SkyTheme.CYBER_NIGHT,
        entities = GameJsonCodec.decodeEntities(entitiesJson),
        logicRules = GameJsonCodec.decodeRules(logicRulesJson),
        uiConfig = GameJsonCodec.decodeUiConfig(uiConfigJson),
        coinReward = coinReward,
        visits = visits,
        claimedVisitTier = claimedVisitTier,
        updatedAt = updatedAt
    )

    private fun CommunityPost.toEntity() = CommunityPostEntity(
        id = id,
        authorId = authorId,
        authorName = authorName,
        category = category.name,
        title = title,
        body = body,
        previewMode = previewMode.name,
        previewJson = GameJsonCodec.encodeEntities(previewEntities),
        likesCount = likesCount,
        likedByUser = likedByUser,
        createdAt = createdAt
    )

    private fun CommunityPostEntity.toModel() = CommunityPost(
        id = id,
        authorId = authorId,
        authorName = authorName,
        category = PostCategory.entries.firstOrNull { it.name == category } ?: PostCategory.GAME_2D,
        title = title,
        body = body,
        previewMode = GameMode.entries.firstOrNull { it.name == previewMode } ?: GameMode.TWO_D,
        previewEntities = GameJsonCodec.decodeEntities(previewJson),
        likesCount = likesCount,
        likedByUser = likedByUser,
        createdAt = createdAt
    )

    private fun MarketItem.toEntity() = MarketItemEntity(
        id = id,
        sellerId = sellerId,
        sellerName = sellerName,
        title = title,
        description = description,
        category = category.name,
        priceCoins = priceCoins,
        payloadJson = payloadJson,
        previewMode = previewMode.name,
        salesCount = salesCount,
        isOwned = isOwned,
        createdAt = createdAt
    )

    private fun MarketItemEntity.toModel() = MarketItem(
        id = id,
        sellerId = sellerId,
        sellerName = sellerName,
        title = title,
        description = description,
        category = MarketCategory.entries.firstOrNull { it.name == category } ?: MarketCategory.GAME,
        priceCoins = priceCoins,
        payloadJson = payloadJson,
        previewMode = GameMode.entries.firstOrNull { it.name == previewMode } ?: GameMode.TWO_D,
        salesCount = salesCount,
        isOwned = isOwned,
        createdAt = createdAt
    )
}
