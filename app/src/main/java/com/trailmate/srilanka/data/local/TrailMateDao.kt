package com.trailmate.srilanka.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TrailMateDao {
    @Query("SELECT * FROM trips ORDER BY createdAt DESC") fun observeTrips(): Flow<List<TripEntity>>
    @Insert suspend fun insertTrip(trip: TripEntity): Long
    @Update suspend fun updateTrip(trip: TripEntity)
    @Delete suspend fun deleteTrip(trip: TripEntity)

    @Query("SELECT * FROM journal_entries ORDER BY createdAt DESC") fun observeJournal(): Flow<List<JournalEntity>>
    @Insert suspend fun insertJournal(entry: JournalEntity): Long
    @Update suspend fun updateJournal(entry: JournalEntity)
    @Delete suspend fun deleteJournal(entry: JournalEntity)

    @Query("SELECT * FROM favourites ORDER BY savedAt DESC") fun observeFavourites(): Flow<List<FavouriteEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveFavourite(favourite: FavouriteEntity)
    @Query("DELETE FROM favourites WHERE destinationId = :id") suspend fun removeFavourite(id: String)
    @Query("SELECT EXISTS(SELECT 1 FROM favourites WHERE destinationId = :id)") suspend fun isFavourite(id: String): Boolean
}
