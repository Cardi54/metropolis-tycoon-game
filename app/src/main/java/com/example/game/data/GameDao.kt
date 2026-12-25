package com.example.game.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM game_state WHERE id = 1")
    fun observeGameState(): Flow<GameStateEntity?>

    @Query("SELECT * FROM game_state WHERE id = 1")
    suspend fun getGameStateOnce(): GameStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameState(state: GameStateEntity)

    @Query("SELECT * FROM businesses")
    fun observeBusinesses(): Flow<List<BusinessEntity>>

    @Query("SELECT * FROM businesses")
    suspend fun getBusinessesOnce(): List<BusinessEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBusinesses(items: List<BusinessEntity>)

    @Query("SELECT * FROM managers")
    suspend fun getManagersOnce(): List<ManagerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertManagers(items: List<ManagerEntity>)

    @Query("SELECT * FROM missions")
    suspend fun getMissionsOnce(): List<MissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissions(items: List<MissionEntity>)

    // v2 tables
    @Query("SELECT * FROM research_nodes")
    suspend fun getResearchNodesOnce(): List<ResearchNodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResearchNodes(items: List<ResearchNodeEntity>)

    @Query("SELECT * FROM daily_revenue ORDER BY epochDay DESC LIMIT 14")
    suspend fun getRecentDailyRevenueOnce(): List<DailyRevenueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyRevenue(items: List<DailyRevenueEntity>)

    @Query("SELECT * FROM empire_meta WHERE id = 1")
    suspend fun getEmpireMetaOnce(): EmpireMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEmpireMeta(meta: EmpireMetaEntity)

    @Query("DELETE FROM game_state")
    suspend fun clearGameState()

    @Query("DELETE FROM businesses")
    suspend fun clearBusinesses()

    @Query("DELETE FROM managers")
    suspend fun clearManagers()

    @Query("DELETE FROM missions")
    suspend fun clearMissions()

    @Query("DELETE FROM research_nodes")
    suspend fun clearResearchNodes()

    @Query("DELETE FROM daily_revenue")
    suspend fun clearDailyRevenue()

    @Query("DELETE FROM empire_meta")
    suspend fun clearEmpireMeta()
}
