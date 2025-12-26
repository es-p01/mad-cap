package com.example.madcapstone.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "animeListTable")
data class AnimeList (

    @ColumnInfo(name = "animeListName")
    val name: String,

    @ColumnInfo(name = "seasonAmount")
    val season: Int,

    @ColumnInfo(name = "episodeAmount")
    val episode: Int,

    @ColumnInfo(name = "watchStatus")
    val progress: String,

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    var id: Long = 0
)
