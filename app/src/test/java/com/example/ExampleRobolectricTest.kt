package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.game.data.BusinessEntity
import com.example.game.data.DailyRevenueEntity
import com.example.game.data.EmpireMetaEntity
import com.example.game.data.GameRepository
import com.example.game.data.GameSnapshot
import com.example.game.data.GameStateEntity
import com.example.game.data.ManagerEntity
import com.example.game.data.MetropolisDatabase
import com.example.game.data.MissionEntity
import com.example.game.data.ResearchNodeEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun brandingAndManifest_matchReleaseRequirements() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Metropolis Tycoon", context.getString(R.string.app_name))
        assertEquals("CITY EMPIRE", context.getString(R.string.app_subtitle))

        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val perms = pkgInfo.requestedPermissions?.toList().orEmpty()
            .filterNot { it.endsWith(".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION") }
        assertTrue("v1 offline release should not request unnecessary permissions: $perms", perms.isEmpty())
    }

    @Test
    fun roomV2_saveLoadAndResetRoundtripPreservesAllProgress() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, MetropolisDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = GameRepository(db.gameDao())
            val snapshot = GameSnapshot(
                state = GameStateEntity(
                    cash = 12345.5,
                    lifetimeCash = 99999.0,
                    gems = 140,
                    companyLevel = 5,
                    prestigeTokens = 2,
                    prestigeCount = 1,
                    activeThemeId = "imperial_gold",
                    unlockedThemesCsv = "sunlit_day,imperial_gold",
                    unlockedDistrictsCsv = "DOWNTOWN,BUSINESS",
                    totalTaps = 88,
                    totalStaffHired = 6,
                    soundEnabled = false,
                    musicEnabled = true,
                    languageCode = "tr"
                ),
                businesses = listOf(
                    BusinessEntity("coffee_shop", owned = true, level = 12, staffCount = 4, assignedManagerId = "mgr_barista", totalEarned = 8400.0)
                ),
                managers = listOf(
                    ManagerEntity("mgr_barista", unlocked = true, level = 3, assignedBusinessId = "coffee_shop")
                ),
                missions = listOf(
                    MissionEntity("d_tap_25", claimed = true)
                ),
                researchNodes = listOf(
                    ResearchNodeEntity("AUTOMATION", level = 3),
                    ResearchNodeEntity("LOGISTICS", level = 2)
                ),
                dailyRevenue = listOf(
                    DailyRevenueEntity(epochDay = 20000L, earnedCash = 54000.0)
                ),
                empireMeta = EmpireMetaEntity(
                    id = 1,
                    totalSpent = 42000.0,
                    ownedExpansionsCsv = "METRO_HUB,SOLAR_PARK"
                )
            )

            repo.saveSnapshot(snapshot)
            val loaded = repo.loadSnapshot()
            assertNotNull(loaded)
            loaded!!
            assertEquals(12345.5, loaded.state.cash, 0.01)
            assertEquals(140, loaded.state.gems)
            assertEquals("imperial_gold", loaded.state.activeThemeId)
            assertEquals(false, loaded.state.soundEnabled)
            assertEquals(true, loaded.state.musicEnabled)
            assertEquals(12, loaded.businesses.first { it.id == "coffee_shop" }.level)
            assertEquals(3, loaded.managers.first { it.id == "mgr_barista" }.level)
            assertTrue(loaded.missions.any { it.id == "d_tap_25" && it.claimed })
            assertEquals(3, loaded.researchNodes.first { it.id == "AUTOMATION" }.level)
            assertEquals(54000.0, loaded.dailyRevenue.first { it.epochDay == 20000L }.earnedCash, 0.01)
            assertEquals(42000.0, loaded.empireMeta.totalSpent, 0.01)
            assertEquals("METRO_HUB,SOLAR_PARK", loaded.empireMeta.ownedExpansionsCsv)

            repo.resetAll()
            assertNull(repo.loadSnapshot())
        } finally {
            db.close()
        }
    }

    @Test
    fun roomMigration1To2_preservesExistingV1PlayerDataAndCreatesV2Tables() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_v1_v2.db"
        context.deleteDatabase(dbName)

        // Create a real SQLite v1 schema & seed player progress
        val v1Helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `game_state` (
                                `id` INTEGER NOT NULL, `cash` REAL NOT NULL, `lifetimeCash` REAL NOT NULL,
                                `gems` INTEGER NOT NULL, `xp` REAL NOT NULL, `companyLevel` INTEGER NOT NULL,
                                `prestigeTokens` INTEGER NOT NULL, `prestigeCount` INTEGER NOT NULL,
                                `activeBoostMultiplier` REAL NOT NULL, `activeBoostEndMs` INTEGER NOT NULL,
                                `activeThemeId` TEXT NOT NULL, `unlockedThemesCsv` TEXT NOT NULL,
                                `unlockedDistrictsCsv` TEXT NOT NULL, `totalTaps` INTEGER NOT NULL,
                                `totalStaffHired` INTEGER NOT NULL, `dailyStreak` INTEGER NOT NULL,
                                `lastDailyClaimEpochDay` INTEGER NOT NULL, `lastMissionResetEpochDay` INTEGER NOT NULL,
                                `lastSavedWallTimeMs` INTEGER NOT NULL, `soundEnabled` INTEGER NOT NULL,
                                `musicEnabled` INTEGER NOT NULL, `hapticsEnabled` INTEGER NOT NULL,
                                `languageCode` TEXT NOT NULL, PRIMARY KEY(`id`)
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `businesses` (`id` TEXT NOT NULL, `owned` INTEGER NOT NULL, `level` INTEGER NOT NULL, `staffCount` INTEGER NOT NULL, `assignedManagerId` TEXT, `totalEarned` REAL NOT NULL, PRIMARY KEY(`id`))"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `managers` (`id` TEXT NOT NULL, `unlocked` INTEGER NOT NULL, `level` INTEGER NOT NULL, `assignedBusinessId` TEXT, PRIMARY KEY(`id`))"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `missions` (`id` TEXT NOT NULL, `claimed` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                        )
                        db.execSQL(
                            "INSERT INTO `game_state` VALUES (1, 7777.0, 25000.0, 95, 40.0, 4, 1, 0, 1.0, 0, 'sunlit_day', 'sunlit_day', 'DOWNTOWN,BUSINESS', 42, 3, 2, 19999, 19999, 1700000000000, 1, 0, 1, 'tr')"
                        )
                        db.execSQL(
                            "INSERT INTO `businesses` VALUES ('coffee_shop', 1, 15, 3, NULL, 9200.0)"
                        )
                        db.execSQL(
                            "INSERT INTO `missions` VALUES ('a_first_tap', 1)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        v1Helper.writableDatabase.close()
        v1Helper.close()

        // Open with Room v2 + MIGRATION_1_2
        val migratedDb = Room.databaseBuilder(context, MetropolisDatabase::class.java, dbName)
            .addMigrations(MetropolisDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = GameRepository(migratedDb.gameDao())
            val snap = repo.loadSnapshot()
            assertNotNull("Migrated snapshot must not be null", snap)
            snap!!
            assertEquals(7777.0, snap.state.cash, 0.01)
            assertEquals(25000.0, snap.state.lifetimeCash, 0.01)
            assertEquals(95, snap.state.gems)
            assertEquals(4, snap.state.companyLevel)
            assertEquals(15, snap.businesses.first { it.id == "coffee_shop" }.level)
            assertTrue(snap.missions.any { it.id == "a_first_tap" && it.claimed })
            assertEquals(0.0, snap.empireMeta.totalSpent, 0.01)
            assertTrue(snap.researchNodes.isEmpty())
            assertTrue(snap.dailyRevenue.isEmpty())
        } finally {
            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }
}
