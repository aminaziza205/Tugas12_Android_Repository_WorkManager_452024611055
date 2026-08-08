package com.example.background.data

import kotlinx.coroutines.flow.Flow

class DataRepository(
    private val localDataSource: ExampleDao,
    private val remoteDataSource: ExampleApiService
) {
    // Sumber utama UI mengambil data secara offline-first
    val allData: Flow<List<ExampleEntity>> = localDataSource.getSavedData()

    // Fungsi inti sinkronisasi yang dipanggil oleh WorkManager
    suspend fun refreshDataCache() {
        try {
            val response = remoteDataSource.fetchLatestData()
            if (response.isSuccessful && response.body() != null) {
                // Menimpa cache database lokal dengan data segar dari API
                localDataSource.insertData(response.body()!!)
            }
        } catch (e: Exception) {
            throw e
        }
    }
}