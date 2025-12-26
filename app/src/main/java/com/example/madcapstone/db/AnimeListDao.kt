package com.example.madcapstone.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.madcapstone.data.AnimeList

@Dao
interface AnimeListDao {

    @Query("SELECT * FROM animeListTable")
    fun getAllAnimeListItems(): LiveData<List<AnimeList>>

    @Insert
    fun insertAnimeListItem(animeListItem: AnimeList)

    @Delete
    fun deleteAnimeListItem(animeListItem: AnimeList)

    @Query("DELETE FROM animeListTable")
    fun deleteAllAnimeListItems()

    @Update
    fun updateAnimeListItem(animeListItem: AnimeList)

}