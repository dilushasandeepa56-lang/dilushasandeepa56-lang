package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kanji_items")
data class KanjiItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val kanji: String,
    val meaning: String,
    val sinhalaMeaning: String,
    val onyomi: String,
    val kunyomi: String,
    val examples: String,
    val isMastered: Boolean = false,
    val grade: String = "N5"
)
