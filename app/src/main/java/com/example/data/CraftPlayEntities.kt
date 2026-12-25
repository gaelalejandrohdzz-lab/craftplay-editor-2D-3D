package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val isAnonymous: Boolean,
    val coins: Int,
    val createdAt: Long
)

@Entity(tableName = "game_projects")
data class GameProjectEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val ownerName: String,
    val title: String,
    val mode: String,
    val skyTheme: String,
    val entitiesJson: String,
    val logicRulesJson: String,
    val uiConfigJson: String,
    val coinReward: Int,
    val visits: Int = 0,
    val claimedVisitTier: Int = 0,
    val updatedAt: Long
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val category: String,
    val title: String,
    val body: String,
    val previewMode: String,
    val previewJson: String,
    val likesCount: Int,
    val likedByUser: Boolean,
    val createdAt: Long
)

@Entity(tableName = "market_items")
data class MarketItemEntity(
    @PrimaryKey val id: String,
    val sellerId: String,
    val sellerName: String,
    val title: String,
    val description: String,
    val category: String,
    val priceCoins: Int,
    val payloadJson: String,
    val previewMode: String,
    val salesCount: Int,
    val isOwned: Boolean,
    val createdAt: Long
)
