package com.example.game.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey val id: Int = 1,
    val cash: Double = 60.0,
    val lifetimeCash: Double = 60.0,
    val gems: Int = 60,
    val xp: Double = 0.0,
    val companyLevel: Int = 1,
    val prestigeTokens: Int = 0,
    val prestigeCount: Int = 0,
    val activeBoostMultiplier: Double = 1.0,
    val activeBoostEndMs: Long = 0L,
    val activeThemeId: String = "sunlit_day",
    val unlockedThemesCsv: String = "sunlit_day",
    val unlockedDistrictsCsv: String = "DOWNTOWN",
    val totalTaps: Int = 0,
    val totalStaffHired: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyClaimEpochDay: Long = -1L,
    val lastMissionResetEpochDay: Long = -1L,
    val lastSavedWallTimeMs: Long = 0L,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val languageCode: String = "en"
)

@Entity(tableName = "businesses")
data class BusinessEntity(
    @PrimaryKey val id: String,
    val owned: Boolean,
    val level: Int,
    val staffCount: Int,
    val assignedManagerId: String?,
    val totalEarned: Double
)

@Entity(tableName = "managers")
data class ManagerEntity(
    @PrimaryKey val id: String,
    val unlocked: Boolean,
    val level: Int,
    val assignedBusinessId: String?
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val claimed: Boolean
)

// --- Added in Room DB v2 via lossless MIGRATION_1_2 ---

@Entity(tableName = "research_nodes")
data class ResearchNodeEntity(
    @PrimaryKey val id: String,
    val level: Int
)

@Entity(tableName = "daily_revenue")
data class DailyRevenueEntity(
    @PrimaryKey val epochDay: Long,
    val earnedCash: Double
)

@Entity(tableName = "empire_meta")
data class EmpireMetaEntity(
    @PrimaryKey val id: Int = 1,
    val totalSpent: Double = 0.0,
    val ownedExpansionsCsv: String = ""
)
