package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CraftPlayDao {

    // Profiles
    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    fun observeProfile(id: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileOnce(id: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profiles SET coins = coins + :delta WHERE id = :userId")
    suspend fun adjustCoins(userId: String, delta: Int)

    // Projects
    @Query("SELECT * FROM game_projects WHERE ownerId = :ownerId ORDER BY updatedAt DESC")
    fun observeProjects(ownerId: String): Flow<List<GameProjectEntity>>

    @Query("SELECT * FROM game_projects WHERE id = :projectId LIMIT 1")
    suspend fun getProjectOnce(projectId: String): GameProjectEntity?

    @Query("SELECT COUNT(*) FROM game_projects WHERE ownerId = :ownerId")
    suspend fun countProjects(ownerId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: GameProjectEntity)

    @Query("DELETE FROM game_projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: String)

    @Query("UPDATE game_projects SET visits = visits + 1 WHERE id = :projectId")
    suspend fun incrementProjectVisits(projectId: String)

    @Query("UPDATE game_projects SET claimedVisitTier = :tier WHERE id = :projectId")
    suspend fun updateClaimedVisitTier(projectId: String, tier: Int)

    // Community Posts
    @Query("SELECT * FROM community_posts ORDER BY createdAt DESC")
    fun observePosts(): Flow<List<CommunityPostEntity>>

    @Query("SELECT COUNT(*) FROM community_posts")
    suspend fun countPosts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPost(post: CommunityPostEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPostsIgnore(posts: List<CommunityPostEntity>)

    @Query("UPDATE community_posts SET likesCount = :likes, likedByUser = :liked WHERE id = :postId")
    suspend fun updatePostLike(postId: String, likes: Int, liked: Boolean)

    // Market
    @Query("SELECT * FROM market_items ORDER BY createdAt DESC")
    fun observeMarketItems(): Flow<List<MarketItemEntity>>

    @Query("SELECT * FROM market_items WHERE id = :itemId LIMIT 1")
    suspend fun getMarketItemOnce(itemId: String): MarketItemEntity?

    @Query("SELECT COUNT(*) FROM market_items")
    suspend fun countMarketItems(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMarketItem(item: MarketItemEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMarketItemsIgnore(items: List<MarketItemEntity>)

    @Query("UPDATE market_items SET isOwned = 1, salesCount = salesCount + 1 WHERE id = :itemId")
    suspend fun markMarketItemPurchased(itemId: String)

    @Transaction
    suspend fun buyMarketItem(buyerId: String, itemId: String): Boolean {
        val buyer = getProfileOnce(buyerId) ?: return false
        val item = getMarketItemOnce(itemId) ?: return false
        if (item.isOwned || buyer.coins < item.priceCoins) return false
        adjustCoins(buyerId, -item.priceCoins)
        markMarketItemPurchased(itemId)
        return true
    }
}
