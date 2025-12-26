package com.example.madcapstone.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.madcapstone.data.AnimeList
import com.example.madcapstone.repository.AnimeListRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AnimeListViewmodel (application: Application) : AndroidViewModel(application) {

    private val _ioScope = CoroutineScope(Dispatchers.IO)
    private val _animeListRepository = AnimeListRepository(application.applicationContext)

    val animeListItems: LiveData<List<AnimeList>> = _animeListRepository.getAllAnimeListItems()

    fun insertAnimeListItem(animeListItem: AnimeList) {
        _ioScope.launch {
            _animeListRepository.insertAnimeListItem(animeListItem)
        }
    }

    fun deleteAnimeListItem(animeListItem: AnimeList) {
        _ioScope.launch {
            _animeListRepository.deleteAnimeListItem(animeListItem)
        }
    }

    fun deleteAllAnimeListItems() {
        _ioScope.launch {
            _animeListRepository.deleteAllAnimeListItems()
        }
    }

    fun updateAnimeListItem(animeListItem: AnimeList) {
        _ioScope.launch {
            _animeListRepository.updateAnimeListItem(animeListItem)
        }
    }





}