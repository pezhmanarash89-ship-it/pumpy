package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LessonProgressEntity::class,
        QuizAttemptEntity::class,
        ChecklistStateEntity::class,
        AppPreferenceEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PumpDatabase : RoomDatabase() {
    abstract fun progressDao(): PumpProgressDao

    companion object {
        @Volatile
        private var INSTANCE: PumpDatabase? = null

        fun getInstance(context: Context): PumpDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PumpDatabase::class.java,
                    "pumpyar_local.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
