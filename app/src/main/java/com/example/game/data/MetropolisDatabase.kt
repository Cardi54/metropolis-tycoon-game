package com.example.game.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        GameStateEntity::class,
        BusinessEntity::class,
        ManagerEntity::class,
        MissionEntity::class,
        ResearchNodeEntity::class,
        DailyRevenueEntity::class,
        EmpireMetaEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MetropolisDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var instance: MetropolisDatabase? = null

        /**
         * Lossless migration preserving all existing v1 player progress when adding v2 tables.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `research_nodes` (`id` TEXT NOT NULL, `level` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `daily_revenue` (`epochDay` INTEGER NOT NULL, `earnedCash` REAL NOT NULL, PRIMARY KEY(`epochDay`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `empire_meta` (`id` INTEGER NOT NULL, `totalSpent` REAL NOT NULL, `ownedExpansionsCsv` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        fun getInstance(context: Context): MetropolisDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MetropolisDatabase::class.java,
                    "metropolis_tycoon.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
