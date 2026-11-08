package com.trailmate.srilanka.data.repository

import com.trailmate.srilanka.data.local.*
import com.trailmate.srilanka.data.remote.WeatherApi
import kotlinx.coroutines.flow.Flow

class TrailMateRepository(private val dao: TrailMateDao, private val weatherApi: WeatherApi) {
    val trips: Flow<List<TripEntity>> = dao.observeTrips()
    val journal: Flow<List<JournalEntity>> = dao.observeJournal()
    val favourites: Flow<List<FavouriteEntity>> = dao.observeFavourites()
    suspend fun addTrip(trip: TripEntity) = dao.insertTrip(trip)
    suspend fun updateTrip(trip: TripEntity) = dao.updateTrip(trip)
    suspend fun deleteTrip(trip: TripEntity) = dao.deleteTrip(trip)
    suspend fun addJournal(entry: JournalEntity) = dao.insertJournal(entry)
    suspend fun updateJournal(entry: JournalEntity) = dao.updateJournal(entry)
    suspend fun deleteJournal(entry: JournalEntity) = dao.deleteJournal(entry)
    suspend fun toggleFavourite(id: String, name: String) {
        if (dao.isFavourite(id)) dao.removeFavourite(id) else dao.saveFavourite(FavouriteEntity(id, name))
    }
    suspend fun getWeather(lat: Double, lon: Double) = weatherApi.forecast(lat, lon)
}
