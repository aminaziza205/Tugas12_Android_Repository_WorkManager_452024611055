/*
 * Copyright (C) 2018 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.background

import android.app.Application
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.background.workers.BlurWorker
import com.example.background.workers.CleanupWorker
import com.example.background.workers.SaveImageToFileWorker
import com.example.background.workers.SyncDataWorker
import java.util.concurrent.TimeUnit

class BlurViewModel(application: Application) : ViewModel() {

    internal var imageUri: Uri? = null
    internal var outputUri: Uri? = null

    private val workManager = WorkManager.getInstance(application)

    // LiveData untuk memantau status pekerjaan WorkManager
    internal val outputWorkInfos: LiveData<List<WorkInfo>> =
        workManager.getWorkInfosByTagLiveData(TAG_OUTPUT)

    init {
        // Inisialisasi default URI gambar (biasanya dari resource atau intent)
        imageUri = getImageUri(application)
    }

    /**
     * Membuat objek [Data] yang berisi [Uri] untuk diproses
     * @return [Data] untuk input WorkRequest
     */
    private fun createInputDataForUri(): Data {
        val builder = Data.Builder()
        imageUri?.let {
            builder.putString(KEY_IMAGE_URI, it.toString())
        }
        return builder.build()
    }

    /**
     * Membuat [OneTimeWorkRequest] untuk menerapkan blur dan menyimpan gambar
     * @param blurLevel Tingkat kekaburan gambar yang diinginkan
     */
    internal fun applyBlur(blurLevel: Int) {
        // 1. Tambahkan WorkRequest untuk membersihkan gambar sementara (Cleanup)
        var continuation = workManager
            .beginUniqueWork(
                IMAGE_MANIPULATION_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequest.from(CleanupWorker::class.java)
            )

        // 2. Tambahkan WorkRequests untuk blur gambar sebanyak level yang diminta
        for (i in 0 until blurLevel) {
            val blurBuilder = OneTimeWorkRequest.Builder(BlurWorker::class.java)

            // Input Uri hanya diberikan pada operasi blur pertama
            if (i == 0) {
                blurBuilder.setInputData(createInputDataForUri())
            }

            continuation = continuation.then(blurBuilder.build())
        }

        // 3. Tambahkan WorkRequest untuk menyimpan hasil akhir ke filesystem
        val saveRequest = OneTimeWorkRequest.Builder(SaveImageToFileWorker::class.java)
            .addTag(TAG_OUTPUT) // Tag digunakan untuk memantau status di UI
            .build()

        continuation = continuation.then(saveRequest)

        // 4. Jalankan rangkaian pekerjaan (Enqueue)
        continuation.enqueue()
    }

    /**
     * Membatalkan pekerjaan unik manipulasi gambar
     */
    internal fun cancelWork() {
        workManager.cancelUniqueWork(IMAGE_MANIPULATION_WORK_NAME)
    }

    /**
     * Mengatur URI hasil akhir gambar setelah proses selesai
     */
    internal fun setOutputUri(outputImageUri: String?) {
        outputUri = if (!outputImageUri.isNullOrEmpty()) {
            Uri.parse(outputImageUri)
        } else {
            null
        }
    }

    /**
     * Penugasan Utama Tugas Kuliah: Sinkronisasi data berkala
     * Menjadwalkan background task setiap 15 menit menggunakan WorkManager.
     */
    fun schedulePeriodicSyncData() {
        val syncRequest = PeriodicWorkRequestBuilder<SyncDataWorker>(15, TimeUnit.MINUTES)
            .addTag("SYNC_DATA_TASK")
            .build()

        workManager.enqueueUniquePeriodicWork(
            "sync_data_periodic",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    private fun getImageUri(application: Application): Uri {
        // Method pembantu untuk mendapatkan URI gambar awal cupcake
        return Uri.parse("android.resource://com.example.background/drawable/android_cupcake")
    }

    /**
     * Factory untuk membuat instance BlurViewModel dengan parameter Application
     */
    class BlurViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return if (modelClass.isAssignableFrom(BlurViewModel::class.java)) {
                BlurViewModel(application) as T
            } else {
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
