# WorkManager

Sebagian pekerjaan harus tetap selesai walaupun aplikasinya sudah ditutup, misalnya mengirim laporan atau mencadangkan data. Untuk itu ada **WorkManager**. Contohnya aplikasi yang memeriksa apakah blog ini bisa dibuka:

=== "Selesai"

    ![Situs normal, lengkap dengan waktu pengecekannya](../../assets/images/java/situs-normal.png){ width="270" }

=== "Tanpa internet"

    ![Pengecekan menunggu internet, tombol Batal aktif](../../assets/images/java/situs-tunggu.png){ width="270" }

=== "Gagal"

    ![Situs tidak bisa dihubungi setelah tiga kali mencoba](../../assets/images/java/situs-gagal.png){ width="270" }

**Yang akan kamu pelajari:**

- memilih antara executor, service, dan WorkManager
- menulis `Worker` dan memberi syarat internet
- mengulang otomatis kalau gagal
- menjadwalkan pekerjaan berkala
- menampilkan keadaannya di layar

## Kapan memakai WorkManager?

| Kebutuhan | Pakai |
|---|---|
| Hanya berguna selama layarnya terbuka | `ExecutorService` di [ViewModel](viewmodel-dan-livedata.md) |
| Berjalan sekarang dan terlihat pengguna, misalnya timer atau musik | [Foreground service](../dasar-android/service-receiver-notifikasi.md) |
| Harus selesai, tetapi boleh sedikit terlambat | **WorkManager** |
| Harus tepat pada jam tertentu | `AlarmManager` |

WorkManager menyimpan daftar pekerjaannya di database. Karena itu pekerjaannya selamat walaupun aplikasi ditutup atau HP dinyalakan ulang.

## Menyiapkan proyek

Buat proyek **Empty Views Activity** bernama `Cek Situs` dengan package `id.belajarandroid.ceksitus`. Aktifkan View Binding, ubah Java menjadi 17, lalu tambahkan:

```toml title="gradle/libs.versions.toml"
[versions]
work = "2.12.0"

[libraries]
work-runtime = { group = "androidx.work", name = "work-runtime", version.ref = "work" }
```

```kotlin title="app/build.gradle.kts"
implementation(libs.work.runtime)
```

Tambahkan izin internet di atas `<application>`:

```xml title="AndroidManifest.xml"
<uses-permission android:name="android.permission.INTERNET" />
```

Tugasnya dibagi ke tiga class: `CekSitusWorker` mengerjakan, `JadwalCek` menjadwalkan, dan `CatatanCek` menyimpan hasilnya.

![Daftar file proyek Cek Situs di panel Android](../../assets/images/java/studio-cek-situs-java-file.png)

Layarnya berisi hasil terakhir, keadaan pengecekan, dua tombol, dan satu sakelar:

![activity_main.xml proyek Cek Situs di mode Split](../../assets/images/java/studio-cek-situs-java.png)

## Worker: apa yang dikerjakan

```java title="CekSitusWorker.java"
--8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/CekSitusWorker.java:24:42"
```

`doWork()` sudah berjalan di latar belakang, jadi tidak perlu `ExecutorService`. Jawabannya ada tiga:

| Hasil | Artinya |
|---|---|
| `Result.success()` | Selesai |
| `Result.retry()` | Gagal sementara, coba lagi nanti |
| `Result.failure()` | Gagal, jangan diulang |

Batasi jumlah percobaannya. Tanpa batas, pekerjaan yang tidak mungkin berhasil akan diulang terus.

```java title="CekSitusWorker.java"
--8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/CekSitusWorker.java:44:54"
```

`HEAD` hanya meminta keterangan halaman, bukan isinya, jadi hemat kuota. Batas tunggu wajib diisi supaya Worker tidak menggantung. Cara yang lebih nyaman untuk mengambil data dibahas di [Mengambil data dengan Retrofit](../rest-api/retrofit.md).

Hasilnya dicatat di `CatatanCek`, sebuah class kecil yang memakai `SharedPreferences`. Penjelasannya ada di [SharedPreferences](../data-lokal/sharedpreferences.md). Untuk sekarang cukup diketahui bahwa isinya tetap ada setelah aplikasi ditutup.

## Permintaan: kapan dikerjakan

```java title="JadwalCek.java"
--8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/JadwalCek.java:25:27"
```

```java title="JadwalCek.java"
--8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/JadwalCek.java:35:41"
```

- **`setConstraints`**: pekerjaan menunggu sampai ada internet. Syarat lain misalnya sedang diisi daya atau baterai tidak lemah.
- **`setBackoffCriteria`**: jeda sebelum mencoba lagi. Dengan `EXPONENTIAL`, jedanya berlipat dua: 10 detik, lalu 20 detik.
- **`enqueueUniqueWork`**: pekerjaan diberi nama, sehingga mengetuk tombol berkali-kali tidak membuat antrean ganda. `KEEP` berarti permintaan baru diabaikan selama yang lama belum selesai.

## Pekerjaan berkala

```java title="JadwalCek.java"
--8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/JadwalCek.java:47:54"
```

- Jarak terpendek adalah **15 menit**. Angka yang lebih kecil diubah menjadi 15 menit.
- Waktunya tidak pasti. Android menggabungkan pekerjaan dari banyak aplikasi untuk menghemat baterai, dan bisa menundanya saat HP lama tidak dipakai.
- `UPDATE` memperbarui jadwal yang ada tanpa menghentikan pekerjaan yang sedang berjalan.

!!! warning "Bukan untuk alarm"
    Jangan memakai WorkManager untuk hal yang harus tepat waktu, seperti pengingat minum obat.

## Menampilkan keadaannya

WorkManager menyediakan keadaan pekerjaan sebagai `LiveData`, sehingga cara mengamatinya sama seperti di artikel sebelumnya:

```java title="MainActivity.java"
--8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/MainActivity.java:48:49"
```

```java title="MainActivity.java"
--8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/MainActivity.java:52:60"
```

```mermaid
stateDiagram-v2
    [*] --> ENQUEUED
    ENQUEUED --> RUNNING: syarat terpenuhi
    RUNNING --> SUCCEEDED: success
    RUNNING --> ENQUEUED: retry
    RUNNING --> FAILED: failure
    ENQUEUED --> CANCELLED: dibatalkan
```

Pekerjaan berkala tidak pernah `SUCCEEDED`. Setelah selesai, ia kembali ke `ENQUEUED` untuk putaran berikutnya. Itu sebabnya hasil pengecekan disimpan sendiri di `CatatanCek`.

Sakelar juga membaca keadaannya dari WorkManager, bukan dari variabel. Dengan begitu, posisinya benar setelah aplikasi dibuka ulang.

## Membuktikan tetap berjalan

1. Nyalakan mode pesawat, lalu ketuk **Cek sekarang**. Tampil "Menunggu giliran atau internet…".
2. Tekan Home, tunggu beberapa detik, lalu matikan aplikasinya:

    === "macOS"

        ```bash
        ~/Library/Android/sdk/platform-tools/adb shell am kill id.belajarandroid.ceksitus
        ```

    === "Windows"

        ```powershell
        & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am kill id.belajarandroid.ceksitus
        ```

    === "Linux"

        ```bash
        ~/Android/Sdk/platform-tools/adb shell am kill id.belajarandroid.ceksitus
        ```

3. Matikan mode pesawat tanpa membuka aplikasinya, lalu lihat Logcat dengan saringan `tag:CekSitus`.

Di emulator kami, `Percobaan ke-1` muncul 2 detik setelah internet kembali, padahal aplikasinya tidak dibuka.

Untuk mencoba pengulangannya, ganti sementara `ALAMAT` menjadi `https://tidak-ada.invalid/`. Percobaan kedua datang setelah 10 detik, percobaan ketiga 20 detik kemudian, lalu berhenti.

Pengecekan berkala juga berjalan tanpa aplikasinya dibuka. Di emulator kami, pengecekan kedua datang 15 menit 28 detik setelah yang pertama.

!!! info "Force stop berbeda"
    Kalau pengguna memilih **Force stop** di Pengaturan, semua pekerjaan berhenti sampai aplikasinya dibuka lagi. Beberapa merek HP juga lebih ketat mematikan aplikasi di latar belakang.

## Kalau ada masalah

- **Tetap "Menunggu":** syaratnya belum terpenuhi. Pastikan internetnya benar-benar bisa dipakai, bukan sekadar tersambung ke Wi-Fi.
- **`Could not instantiate ...Worker` di Logcat:** class Worker harus `public` dan punya konstruktor `(Context, WorkerParameters)`.
- **`SecurityException` atau "Permission denied":** izin internet belum ditulis di manifest.
- **Jadwal berkala terasa tidak berjalan:** tunggu lebih dari 15 menit, dan jangan menutup aplikasi lewat **Force stop**.

Di Android Studio, buka **View > Tool Windows > App Inspection > Background Task Inspector** untuk melihat semua pekerjaan dan keadaannya.

## Latihan

1. Buat pengecekan berkala hanya berjalan saat baterai tidak lemah.
2. Tampilkan notifikasi kalau situsnya bermasalah.

??? success "Petunjuk"
    1. Tambahkan `setRequiresBatteryNotLow(true)` ke syarat khusus untuk pekerjaan berkala.
    2. Pakai channel dan izin dari [Service, receiver, dan notifikasi](../dasar-android/service-receiver-notifikasi.md), lalu tampilkan dari dalam `doWork()`.

## Ringkasan

- WorkManager untuk pekerjaan yang harus selesai, tetapi tidak harus sekarang.
- `Worker` berisi pekerjaannya, dan permintaan berisi syarat serta jadwalnya.
- Nama unik mencegah pekerjaan ganda.
- Pekerjaan berkala paling cepat setiap 15 menit, dan waktunya tidak pasti.

Berikutnya: [Dependency injection dengan Hilt](dependency-injection-hilt.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/MainActivity.java"
    ```

??? example "CekSitusWorker.java"
    ```java title="CekSitusWorker.java"
    --8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/CekSitusWorker.java"
    ```

??? example "JadwalCek.java"
    ```java title="JadwalCek.java"
    --8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/JadwalCek.java"
    ```

??? example "CatatanCek.java"
    ```java title="CatatanCek.java"
    --8<-- "cek-situs-java/app/src/main/java/id/belajarandroid/ceksitus/CatatanCek.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "cek-situs-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "cek-situs-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "cek-situs-java/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "cek-situs-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "cek-situs-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "cek-situs-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/cek-situs-java`](https://github.com/topekox/materi-android/tree/main/android/cek-situs-java).

## Referensi

- [Task scheduling](https://developer.android.com/develop/background-work/background-tasks/persistent)
- [Define work requests](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work)
- [Managing work](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/manage-work)
