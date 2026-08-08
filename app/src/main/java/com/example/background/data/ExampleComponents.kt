package com.example.background.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import retrofit2.Response
import retrofit2.http.GET

// Model Data Utama
data class ExampleEntity(
    val id: Int,
    val name: String
)

// Komponen Room Data Access Object (DAO)
interface ExampleDao {
    fun getSavedData(): Flow<List<ExampleEntity>> {
        return flowOf(listOf(ExampleEntity(1, "Data Ter-cache Lokal")))
    }
    suspend fun insertData(data: List<ExampleEntity>) {
        // Logika insert ke database Room
    }
}

// Komponen Retrofit Service untuk Network
interface ExampleApiService {
    @GET("api/data")
    suspend fun fetchLatestData(): Response<List<ExampleEntity>> {
        return Response.success(listOf(ExampleEntity(1, "Data Baru Dari Network")))
    }
}