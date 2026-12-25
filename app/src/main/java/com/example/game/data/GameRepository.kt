package com.example.game.data

/**
 * Clean abstraction port for future Google Play Games Cloud Save / remote sync integration.
 * Local Room storage remains the primary offline-first source of truth.
 */
interface CloudSavePort {
    val isConnected: Boolean
    suspend fun uploadSnapshot(snapshot: GameSnapshot): Result<Unit>
    suspend fun downloadLatestSnapshot(): Result<GameSnapshot?>
}

data class GameSnapshot(
    val state: GameStateEntity,
    val businesses: List<BusinessEntity>,
    val managers: List<ManagerEntity>,
    val missions: List<MissionEntity>,
    val researchNodes: List<ResearchNodeEntity> = emptyList(),
    val dailyRevenue: List<DailyRevenueEntity> = emptyList(),
    val empireMeta: EmpireMetaEntity = EmpireMetaEntity()
)

class NoOpCloudSavePort : CloudSavePort {
    override val isConnected: Boolean = false
    override suspend fun uploadSnapshot(snapshot: GameSnapshot): Result<Unit> = Result.success(Unit)
    override suspend fun downloadLatestSnapshot(): Result<GameSnapshot?> = Result.success(null)
}

class GameRepository(
    private val dao: GameDao,
    val cloudSavePort: CloudSavePort = NoOpCloudSavePort()
) {
    suspend fun loadSnapshot(): GameSnapshot? {
        val state = dao.getGameStateOnce() ?: return null
        return GameSnapshot(
            state = state,
            businesses = dao.getBusinessesOnce(),
            managers = dao.getManagersOnce(),
            missions = dao.getMissionsOnce(),
            researchNodes = dao.getResearchNodesOnce(),
            dailyRevenue = dao.getRecentDailyRevenueOnce(),
            empireMeta = dao.getEmpireMetaOnce() ?: EmpireMetaEntity()
        )
    }

    suspend fun saveSnapshot(snapshot: GameSnapshot) {
        dao.upsertGameState(snapshot.state)
        dao.upsertBusinesses(snapshot.businesses)
        dao.upsertManagers(snapshot.managers)
        dao.upsertMissions(snapshot.missions)
        if (snapshot.researchNodes.isNotEmpty()) dao.upsertResearchNodes(snapshot.researchNodes)
        if (snapshot.dailyRevenue.isNotEmpty()) dao.upsertDailyRevenue(snapshot.dailyRevenue)
        dao.upsertEmpireMeta(snapshot.empireMeta)
    }

    suspend fun resetAll() {
        dao.clearGameState()
        dao.clearBusinesses()
        dao.clearManagers()
        dao.clearMissions()
        dao.clearResearchNodes()
        dao.clearDailyRevenue()
        dao.clearEmpireMeta()
    }
}
