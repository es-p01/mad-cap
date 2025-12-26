package com.example.madcapstone.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.madcapstone.data.AnimeList


@Database(entities = [AnimeList::class], version = 1, exportSchema = false)
abstract class AnimeListDatabase : RoomDatabase() {

    //Getter for DAO
    abstract fun animeListDao(): AnimeListDao

    companion object {
        // Singleton prevents multiple instances of database opening at the
        // same time.
        private const val DATABASE_NAME = "ANIMELIST_DATABASE"

        @Volatile
        private var INSTANCE: AnimeListDatabase? = null

        fun getDatabase(context: Context): AnimeListDatabase {
            // if the INSTANCE is not null, then return it,
            // if it is, then create the database
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AnimeListDatabase::class.java,
                    DATABASE_NAME
                ).allowMainThreadQueries().build()
                INSTANCE = instance
                instance
            }
        }
    }
}