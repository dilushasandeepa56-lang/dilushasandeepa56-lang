package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [QuizQuestion::class, KanjiItem::class], version = 1, exportSchema = false)
abstract class JapaneseDatabase : RoomDatabase() {
    abstract fun japaneseDao(): JapaneseDao

    companion object {
        @Volatile
        private var INSTANCE: JapaneseDatabase? = null

        fun getDatabase(context: Context): JapaneseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    JapaneseDatabase::class.java,
                    "japanese_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
