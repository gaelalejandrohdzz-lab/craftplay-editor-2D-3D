package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        GameProjectEntity::class,
        CommunityPostEntity::class,
        MarketItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CraftPlayDatabase : RoomDatabase() {
    abstract fun craftPlayDao(): CraftPlayDao

    companion object {
        @Volatile
        private var INSTANCE: CraftPlayDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE game_projects ADD COLUMN visits INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE game_projects ADD COLUMN claimedVisitTier INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): CraftPlayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CraftPlayDatabase::class.java,
                    "craftplay_studio.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
