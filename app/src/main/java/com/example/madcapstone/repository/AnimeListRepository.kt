package com.example.madcapstone.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.example.madcapstone.data.AnimeList
import com.example.madcapstone.db.AnimeListDao
import com.example.madcapstone.db.AnimeListDatabase

class AnimeListRepository(context: Context) {


    private var _animeListDao: AnimeListDao

    init {
        val animeListDatabase = AnimeListDatabase.getDatabase(context)
        _animeListDao = animeListDatabase.animeListDao()
    }

    fun getAllAnimeListItems(): LiveData<List<AnimeList>> {
        return _animeListDao.getAllAnimeListItems()
    }


    suspend fun insertAnimeListItem(animeListItem: AnimeList) {
        _animeListDao.insertAnimeListItem(animeListItem)
    }

    suspend fun deleteAnimeListItem(animeListItem: AnimeList) {
        _animeListDao.deleteAnimeListItem(animeListItem)
    }

    suspend fun deleteAllAnimeListItems() {
        _animeListDao.deleteAllAnimeListItems()
    }

    suspend fun updateAnimeListItem(animeListItem: AnimeList) {
        _animeListDao.updateAnimeListItem(animeListItem)
    }


}