package com.example.background

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.work.WorkInfo
import com.bumptech.glide.Glide
import com.example.background.databinding.ActivityBlurBinding

class BlurActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBlurBinding

    // Menggunakan delegate viewModels bawaan activity-ktx
    private val viewModel: BlurViewModel by viewModels {
        BlurViewModel.BlurViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBlurBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup awal gambar cupcake menggunakan Glide
        Glide.with(this).load(viewModel.imageUri).into(binding.imageView)

        // Handler klik tombol GO pemroses gambar blur
        binding.goButton.setOnClickListener {
            viewModel.applyBlur(getBlurLevel())
        }

        // Pemicu tugas background sinkronisasi (Tugas Utama Kuliah Anda)
        viewModel.schedulePeriodicSyncData()

        // PENTING: Menghubungkan progress UI dengan status WorkManager di latar belakang
        viewModel.outputWorkInfos.observe(this, workInfosObserver())

        // Handler tombol See File untuk melihat hasil blur di galeri HP
        binding.seeFileButton.setOnClickListener {
            viewModel.outputUri?.let { uri ->
                val actionIntent = Intent(Intent.ACTION_VIEW, uri)
                if (actionIntent.resolveActivity(packageManager) != null) {
                    startActivity(actionIntent)
                }
            }
        }

        // Handler tombol Cancel untuk membatalkan pekerjaan yang sedang berjalan
        binding.cancelButton.setOnClickListener { viewModel.cancelWork() }
    }

    // BERHASIL DITAMBAHKAN: Fungsi pemantau status WorkManager sesuai format yang Anda minta
    private fun workInfosObserver(): Observer<List<WorkInfo>> {
        return Observer { listOfWorkInfo ->

            // Note that these next few lines grab a single WorkInfo if it exists
            // This code could be in a Transformation in the ViewModel; they are included here
            // so that the entire process of displaying a WorkInfo is in one location.

            // If there are no matching work info, do nothing
            if (listOfWorkInfo.isNullOrEmpty()) {
                return@Observer
            }

            // We only care about the one output status.
            // Every continuation has only one worker tagged TAG_OUTPUT
            val workInfo = listOfWorkInfo[0]

            if (workInfo.state.isFinished) {
                showWorkFinished()

                // Normally this processing, which is not directly related to drawing views on
                // screen would be in the ViewModel. For simplicity we are keeping it here.
                val outputImageUri = workInfo.outputData.getString(KEY_IMAGE_URI)

                // If there is an output file show "See File" button
                if (!outputImageUri.isNullOrEmpty()) {
                    viewModel.setOutputUri(outputImageUri)
                    binding.seeFileButton.visibility = View.VISIBLE
                }
            } else {
                showWorkInProgress()
            }
        }
    }

    // Menampilkan komponen loading visual saat proses blur berjalan
    private fun showWorkInProgress() {
        binding.progressBar.visibility = View.VISIBLE
        binding.cancelButton.visibility = View.VISIBLE
        binding.goButton.visibility = View.GONE
        binding.seeFileButton.visibility = View.GONE
    }

    // Mengembalikan tampilan visual semula saat proses selesai
    private fun showWorkFinished() {
        binding.progressBar.visibility = View.GONE
        binding.cancelButton.visibility = View.GONE
        binding.goButton.visibility = View.VISIBLE
    }

    // Membaca tingkat level blur yang dipilih user dari RadioButton
    private fun getBlurLevel(): Int {
        return when (binding.radioBlurGroup.checkedRadioButtonId) {
            R.id.radio_blur_lv_1 -> 1
            R.id.radio_blur_lv_2 -> 2
            R.id.radio_blur_lv_3 -> 3
            else -> 1
        }
    }
}