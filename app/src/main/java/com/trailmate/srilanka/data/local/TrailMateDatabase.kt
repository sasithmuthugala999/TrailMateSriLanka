package com.trailmate.srilanka.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TripEntity::class, JournalEntity::class, FavouriteEntity::class], version = 1, exportSchema = true)
abstract class TrailMateDatabase : RoomDatabase() {
    abstract fun dao(): TrailMateDao
    companion object {
        @Volatile private var INSTANCE: TrailMateDatabase? = null
        fun get(context: Context): TrailMateDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, TrailMateDatabase::class.java, "trailmate.db").build().also { INSTANCE = it }

        }
    }
}
