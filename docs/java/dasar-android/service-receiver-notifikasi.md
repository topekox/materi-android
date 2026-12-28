# Service, Receiver, dan Notifikasi

Sampai di sini, aplikasi kita hanya bekerja saat layarnya terbuka. **Timer Java** tetap menghitung walaupun kamu membuka aplikasi lain, lalu memberi tahu saat teh siap:

=== "Di aplikasi"

    ![Tulisan Sisa 29 detik dan tombol Batal](../../assets/images/java/timer.png){ width="270" }

=== "Saat berjalan"

    ![Notifikasi Menyeduh teh, Sisa 26 detik, dengan tombol Batal](../../assets/images/java/timer-berjalan.png){ width="270" }

=== "Setelah selesai"

    ![Notifikasi Teh siap! Angkat kantong tehnya sekarang](../../assets/images/java/timer-selesai.png){ width="270" }

**Yang akan kamu pelajari:**

| Bagian | Tugasnya |
|---|---|
| **Notifikasi** | Memberi tahu pengguna di luar aplikasi |
| **Broadcast receiver** | Menanggapi sebuah kejadian |
| **Service** | Bekerja tanpa layar |

!!! info "Sebelum mulai"
    Baca dulu [Intent](intent.md) dan [Izin aplikasi](izin-aplikasi.md), karena keduanya dipakai di sini.

## Cara kerjanya

```mermaid
flowchart TD
    A[Tombol Mulai] --> B[TimerService]
    B -->|setiap detik| C[Notifikasi: sisa waktu]
    C -->|tombol Batal| D[BatalReceiver]
    D -->|menghentikan| B
    B -->|waktu habis| E[Notifikasi: teh siap]
```

Buat proyek **Empty Views Activity** dengan nama `Timer Java` dan package `id.belajarandroid.timerjava`. Salin `strings.xml`, `activity_main.xml`, dan `ic_teh.xml` dari [Kode lengkap](#kode-lengkap). Lalu buat tiga class baru: `Notifikasi`, `BatalReceiver`, dan `TimerService`.

Hasilnya di panel **Android**:

![Daftar file proyek Timer Java di panel Android, dengan BatalReceiver, MainActivity, Notifikasi, dan TimerService](../../assets/images/java/studio-timer-java-file.png)

## Bagian 1: notifikasi

### Channel

Setiap notifikasi masuk ke sebuah **channel**, supaya pengguna bisa mematikan satu jenis saja:

```java title="Notifikasi.java"
--8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/Notifikasi.java:27:37"
```

`IMPORTANCE_LOW` tidak bersuara, cocok untuk angka yang berubah setiap detik. `IMPORTANCE_HIGH` bersuara dan muncul di atas layar.

!!! warning "Tingkatnya tidak bisa diubah lewat kode"
    Setelah channel dibuat, hanya pengguna yang bisa mengubahnya. Saat mencoba-coba, copot aplikasinya dulu, lalu pasang lagi.

### Isi notifikasi

```java title="Notifikasi.java"
--8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/Notifikasi.java:39:52"
```

| Method | Artinya |
|---|---|
| `setSmallIcon` | **Wajib ada.** Gambar satu warna dengan latar transparan |
| `setContentIntent` | Yang terjadi saat notifikasi diketuk |
| `addAction` | Tombol di bawahnya |
| `setOngoing` | Menandai pekerjaan yang masih berjalan |
| `setOnlyAlertOnce` | Tidak berbunyi lagi setiap diperbarui |

### PendingIntent

Notifikasi ditampilkan oleh sistem, bukan aplikasimu. **PendingIntent** adalah intent titipan yang boleh dijalankan sistem nanti, atas nama aplikasimu.

`FLAG_IMMUTABLE` melarang pihak lain mengubah isinya. Untuk aplikasi yang menargetkan Android 12 ke atas, salah satu dari `FLAG_IMMUTABLE` atau `FLAG_MUTABLE` wajib ditulis.

### Menampilkan

```java title="Notifikasi.java"
--8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/Notifikasi.java:64:71"
```

Sejak Android 13, notifikasi membutuhkan izin `POST_NOTIFICATIONS`. `notify` dengan angka `id` yang sama **memperbarui** notifikasi lama, bukan menambah yang baru.

## Bagian 2: broadcast receiver

**Broadcast** adalah pengumuman, dan **receiver** yang menanggapinya. Tombol **Batal** di notifikasi mengirim broadcast ke class ini:

```java title="BatalReceiver.java"
--8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/BatalReceiver.java:7:14"
```

`onReceive` harus cepat selesai. Untuk pekerjaan yang lama, serahkan ke bagian lain.

Service dan receiver harus didaftarkan di dalam `<application>`:

```xml title="AndroidManifest.xml"
--8<-- "timer-java/app/src/main/AndroidManifest.xml:26:33"
```

## Bagian 3: service

Android membatasi aplikasi yang bekerja diam-diam. Pekerjaan yang terus berjalan harus terlihat, yaitu sebagai **foreground service**: service yang wajib menampilkan notifikasi.

`shortService` untuk pekerjaan singkat dengan batas sekitar 3 menit. Service ini juga membutuhkan izin `FOREGROUND_SERVICE` di manifest, tanpa dialog.

### Menghitung sisa waktu

```java title="TimerService.java"
--8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/TimerService.java:18:27"
```

Yang disimpan adalah **waktu selesainya**, bukan sisa detiknya. Kalau satu pembaruan terlambat, angka berikutnya tetap benar.

`SystemClock.elapsedRealtime()` dihitung sejak HP menyala. Berbeda dengan `System.currentTimeMillis()`, nilainya tidak ikut berubah saat pengguna mengganti jam.

### Memulai

```java title="TimerService.java"
--8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/TimerService.java:29:42"
```

- `startForeground` harus dipanggil segera setelah service dimulai.
- **Handler** menjalankan kode di *main thread* setelah jeda tertentu.
- `removeCallbacks` mencegah dua hitungan berjalan bersamaan.
- `START_NOT_STICKY` berarti service tidak perlu dihidupkan ulang kalau terpaksa dimatikan.

### Memperbarui setiap detik

```java title="TimerService.java"
--8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/TimerService.java:44:53"
```

Method ini menjadwalkan dirinya sendiri, dan berhenti saat waktunya habis.

!!! danger "Jangan memakai Thread.sleep"
    Service berjalan di *main thread*, sama seperti tampilan. `Thread.sleep(1000)` di sini membekukan aplikasi. `postDelayed` tidak menahan thread selama menunggu.

### Membereskan

```java title="TimerService.java"
--8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/TimerService.java:55:66"
```

`onTimeout` dipanggil kalau batas `shortService` habis. Kalau service tidak dihentikan, Android menganggap aplikasinya macet. Hasil uji batas ini ada di [versi Kotlin](../../dasar-android/service-receiver-notifikasi.md#menguji-batas-3-menit).

## Bagian 4: layar

Layar membaca sisa waktu dari service empat kali per detik:

```java title="MainActivity.java"
--8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/MainActivity.java:55:65"
```

Pembacaannya dimulai di `onStart` dan dihentikan di `onStop`. Saat layar tidak terlihat, tidak ada yang perlu digambar.

Izin notifikasi diminta saat **Mulai** diketuk. Kalau ditolak, timer tetap berjalan dan aplikasi menjelaskan akibatnya.

??? question "Mengapa sisaDetik() static?"
    Supaya layar bisa membacanya tanpa memegang objek service. Ini cukup untuk satu angka. Untuk data yang lebih banyak, pakai [LiveData](../arsitektur/viewmodel-dan-livedata.md). Yang disimpan hanya sebuah angka, bukan Activity atau View, jadi tidak menyebabkan memory leak.

Tampilan layarnya di mode **Split**:

![activity_main.xml proyek Timer Java di mode Split dengan sisa waktu dan tombol mulai](../../assets/images/java/studio-timer-java.png)

## Memilih alat yang tepat

| Kebutuhan | Alat |
|---|---|
| Pekerjaan selama layar terbuka | `ExecutorService` atau `Handler` |
| Harus berjalan sekarang dan disadari pengguna | Foreground service |
| Boleh ditunda, misalnya mencadangkan data | WorkManager |
| Mengingatkan pada jam tertentu | AlarmManager |

`Handler` bisa terlambat saat HP tertidur lama. Untuk timer 30 detik tidak masalah, tetapi untuk alarm pagi pakai AlarmManager.

## Mencoba aplikasinya

| Yang dicoba | Hasil yang benar |
|---|---|
| **Mulai 30 detik**, lalu **Allow** | Angkanya berkurang |
| Tekan Home, tarik panel notifikasi | Sisa waktu terus berubah |
| Tunggu sampai habis | "Teh siap!" muncul dan bersuara |
| Ketuk notifikasinya | Aplikasi terbuka |
| Mulai lagi, ketuk **Batal** di notifikasi | Timer berhenti, notifikasinya hilang |
| Copot, pasang lagi, lalu tolak izinnya | Timer tetap berjalan, penjelasannya muncul |

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| Notifikasi tidak muncul | Periksa izin, channel, dan `setSmallIcon` |
| `Bad notification for startForeground` | Channel belum dibuat. Panggil `buatChannel` lebih dulu |
| `Targeting S+ ... requires that one of FLAG_IMMUTABLE or FLAG_MUTABLE be specified` | Tambahkan `FLAG_IMMUTABLE` |
| Tombol **Batal** tidak bereaksi | Receiver belum didaftarkan di manifest |
| `ForegroundServiceDidNotStartInTimeException` | `startForeground` tidak dipanggil setelah service dimulai |

## Latihan

1. Kirim durasinya lewat extra di intent, lalu sediakan tombol 30 detik dan 60 detik.
2. Tambahkan tombol **Ulangi** di notifikasi "Teh siap!". Petunjuknya: `PendingIntent.getForegroundService`, yang membutuhkan API 26.
3. Ganti `selesaiPada` dengan hitungan mundur biasa, `sisa--`. Bandingkan hasilnya dengan stopwatch.

## Ringkasan

- Notifikasi membutuhkan channel, ikon kecil, dan izin sejak Android 13.
- PendingIntent adalah intent titipan untuk dijalankan sistem.
- Receiver menanggapi kejadian dan harus cepat selesai.
- Foreground service wajib menampilkan notifikasi.
- Simpan waktu selesai, bukan sisa waktunya.

Kamu sudah menyelesaikan 10.2 Dasar Android.

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/MainActivity.java"
    ```

??? example "BatalReceiver.java"
    ```java title="BatalReceiver.java"
    --8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/BatalReceiver.java"
    ```

??? example "Notifikasi.java"
    ```java title="Notifikasi.java"
    --8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/Notifikasi.java"
    ```

??? example "TimerService.java"
    ```java title="TimerService.java"
    --8<-- "timer-java/app/src/main/java/id/belajarandroid/timerjava/TimerService.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "timer-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "timer-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "timer-java/app/src/main/res/values/themes.xml"
    ```

??? example "drawable/ic_teh.xml"
    ```xml title="drawable/ic_teh.xml"
    --8<-- "timer-java/app/src/main/res/drawable/ic_teh.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "timer-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "timer-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "timer-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/timer-java`](https://github.com/topekox/materi-android/tree/main/android/timer-java).

## Referensi

- [Membuat notifikasi](https://developer.android.com/develop/ui/views/notifications/build-notification)
- [Foreground service](https://developer.android.com/develop/background-work/services/fgs)
- [Broadcast](https://developer.android.com/develop/background-work/background-tasks/broadcasts)
