package com.example.background.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.background.data.DataRepository
import com.example.background.data.ExampleApiService
import com.example.background.data.ExampleDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import retrofit2.Response

class SyncDataWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "WorkManager: Proses sinkronisasi data cache dimulai...")

        // Inisialisasi mock instance lokal (karena belum menggunakan Dependency Injection)
        val mockDao = object : ExampleDao {}
        val mockApi = object : ExampleApiService {}
        val repository = DataRepository(mockDao, mockApi)

        return try {
            // Eksekusi penarikan data latar belakang
            repository.refreshDataCache()

            Log.d(TAG, "WorkManager: Sinkronisasi BERHASIL!")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "WorkManager: Gagal melakukan sinkronisasi data cache", e)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        private const val TAG = "SyncDataWorker"
    }
}