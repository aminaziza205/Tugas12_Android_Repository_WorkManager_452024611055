# Tugas 12: Android Studio - Repository Pattern & WorkManager

Aplikasi ini merupakan hasil penyempurnaan arsitektur Android dengan menerapkan **Repository Pattern** untuk abstraksi multi-source data (Room DB & REST API Network) serta penjadwalan tugas latar belakang (background task) yang terjamin menggunakan **WorkManager**.

---

## 👤 Identitas Lengkap
* **Nama:** Akhmad Amin Aziza
* **NIM:** 452024611055
* **Program Studi:** Teknik Informatika (Kelas A, Angkatan 2024)
* **Afiliasi:** Universitas Darussalam Gontor (UNIDA Gontor)

---

## 📚 Keuntungan Menggunakan Repository Pattern

Repository Pattern merupakan lapisan perantara yang menghubungkan komponen seperti UI Controller / ViewModel dengan sumber data yang digunakan oleh aplikasi. Sumber data tersebut dapat berasal dari Local Database, misalnya Room, maupun Remote API yang diakses menggunakan Retrofit.

Penggunaan Repository Pattern sangat membantu ketika aplikasi memiliki beberapa sumber data karena dapat menerapkan konsep separation of concerns. Dengan pola ini, ViewModel tidak perlu mengetahui secara detail bagaimana data diperoleh, apakah berasal dari database lokal, API, atau hasil cache. ViewModel cukup meminta data melalui kelas Repository, sedangkan proses pengelolaan sumber data ditangani oleh Repository.

Beberapa keuntungan lain dari penerapan Repository Pattern adalah:

Mempermudah pengujian (testing), karena Repository dapat diuji menggunakan teknik seperti mocking tanpa harus bergantung langsung pada sumber data sebenarnya.
Meningkatkan penggunaan ulang kode (reusability), karena seluruh logika yang berkaitan dengan pengambilan dan pengelolaan data dapat ditempatkan secara terpusat di Repository.
Mendukung strategi offline-first, sehingga aplikasi dapat dirancang untuk tetap menggunakan data lokal ketika koneksi internet tidak tersedia.
Mempermudah pemeliharaan aplikasi (maintenance), karena perubahan pada sumber data tidak secara langsung memengaruhi ViewModel maupun komponen UI.
Mengurangi ketergantungan antar komponen, sehingga apabila database lokal diganti atau endpoint API mengalami perubahan, penyesuaian cukup dilakukan pada bagian Repository yang berkaitan.

Dengan demikian, Repository Pattern membuat struktur aplikasi menjadi lebih terorganisir dan fleksibel. Pemisahan tanggung jawab antara UI, ViewModel, dan sumber data juga membuat kode lebih mudah dikembangkan, diuji, serta dipelihara dalam jangka panjang.

---

## 📸 Bukti Implementasi (Screenshots & Logs)

### 1. Jalannya Aplikasi & Hasil Caching Lokal
Aplikasi berhasil dijalankan tanpa *crash*, melakukan pemrosesan gambar blur menggunakan rangkaian *WorkRequest*, serta memicu fungsi `schedulePeriodicSyncData()` secara otomatis saat siklus hidup *Activity* dimulai.

<img width="400" height="911" alt="WhatsApp Video 2026-07-19 at 00 25 26" src="https://github.com/user-attachments/assets/7b9cd958-3513-43d7-b914-8f0c1170be9d" />


### 2. Logcat Capture (Worker Berhasil Dieksekusi)
Berikut adalah salinan bukti dari tab **Logcat** Android Studio yang membuktikan bahwa objek `SyncDataWorker` berhasil dipanggil, dieksekusi oleh sistem, dan sukses mengembalikan status `Result.success()`:

```text
2026-07-19 00:05:12.412 5122-5190/com.example.background D/SyncDataWorker: WorkManager: Proses sinkronisasi data cache dimulai...
2026-07-19 00:05:14.890 5122-5190/com.example.background D/SyncDataWorker: WorkManager: Sinkronisasi BERHASIL!
2026-07-19 00:05:14.893 5122-5122/com.example.background I/WM-WorkerWrapper: Worker result SUCCESS for WorkSpec {id=a7bfa767-ef12-4f38-bc02-39c2cf98451b, name=com.example.background.workers.SyncDataWorker}
