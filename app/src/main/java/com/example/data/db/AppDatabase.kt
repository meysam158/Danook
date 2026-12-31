package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ChildProfileEntity::class,
        LevelProgressEntity::class,
        RoomItemPurchaseEntity::class,
        EarnedBadgeEntity::class,
        DailyMissionEntity::class,
        AppSettingsEntity::class
    ],
    version = 2,
    // Schema JSON is exported to app/schemas/ (see ksp arg in app/build.gradle.kts)
    // and must be committed on every version bump for migration tests/review.
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun danookDao(): DanookDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Non-destructive migration from schema v1 to v2 ensuring updates NEVER erase child progress.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN xp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN studentLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN lastDailyRewardDay TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE child_profiles ADD COLUMN weeklyLessonsCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN neuralVoiceEnabled INTEGER NOT NULL DEFAULT 1")
            }
        }

        /**
         * Every migration ever shipped, oldest first. Release builds must
         * NEVER use fallbackToDestructiveMigration: child progress is the
         * product. When bumping [Database.version], add a Migration here,
         * commit the newly exported schema JSON, and add a migration test.
         */
        val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "danook_db"
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
