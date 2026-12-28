# Main thread, ExecutorService, dan Handler

Pekerjaan yang lama bisa membuat layar macet, bahkan sampai Android menawarkan untuk menutup aplikasimu. Di sini kita sengaja membuatnya macet, lalu memindahkan pekerjaan itu ke latar belakang:

=== "Di main thread"

    ![Dialog Hitung Prima isn't responding dengan pilihan Close app dan Wait](../../assets/images/java/prima-anr.png){ width="270" }

=== "Di latar belakang"

    ![Kemajuan hitungan dalam persen, dan tombol Batal bisa ditekan](../../assets/images/java/prima-jalan.png){ width="270" }

**Yang akan kamu pelajari:**

- tugas main thread dan penyebab ANR
- menjalankan pekerjaan dengan `ExecutorService`
- mengirim hasilnya ke layar dengan `Handler`
- membatalkan pekerjaan dan membereskannya

## Apa itu main thread?

Saat aplikasi dibuka, Android membuat satu thread utama, yaitu **main thread** (sering disebut juga UI thread). Tugasnya banyak: menggambar layar, menerima ketukan, dan memanggil `onCreate` atau listener tombol.

Semua itu dikerjakan **bergantian**, satu per satu, dari sebuah antrean:

```mermaid
flowchart LR
    A[Ketukan] --> Q[Antrean]
    B[Gambar layar] --> Q
    C[onCreate, listener] --> Q
    Q --> M[Main thread]
```

Kalau satu pekerjaan memakan waktu 10 detik, yang lain menunggu 10 detik. Dua aturan yang perlu diingat:

1. **Jangan mengerjakan hal lama di main thread.** Layar 60 Hz digambar setiap 16 milidetik, jadi pekerjaan puluhan milidetik saja sudah terasa tersendat.
2. **Jangan menyentuh View dari thread lain.** View tidak dirancang untuk dipakai beberapa thread sekaligus.

Kalau ketukan pengguna tidak ditanggapi selama 5 detik, terjadilah **ANR** (*Application Not Responding*), dan dialog di atas muncul.

## Menyiapkan proyek

Buat proyek **Empty Views Activity** bernama `Hitung Prima` dengan package `id.belajarandroid.hitungprima`, lalu aktifkan View Binding seperti di [Widget dan View Binding](../tampilan/widget-dan-view-binding.md). Ubah juga versi Java menjadi 17, karena artikel berikutnya memakai `record`.

Tidak ada library tambahan. `ExecutorService` berasal dari Java, dan `Handler` dari Android. Layout dan teksnya ada di [Kode lengkap](#kode-lengkap):

![activity_main.xml proyek Hitung Prima di mode Split](../../assets/images/java/studio-hitung-prima-java.png)

Selain Activity, ada satu class untuk menghitung dan satu test:

![Daftar file proyek Hitung Prima di panel Android](../../assets/images/java/studio-hitung-prima-java-file.png)

## Pekerjaan yang berat

Contohnya menghitung banyaknya bilangan prima dengan cara yang sengaja lambat:

```java title="PenghitungPrima.java"
--8<-- "hitung-prima-java/app/src/main/java/id/belajarandroid/hitungprima/PenghitungPrima.java:17:34"
```

Class ini Java biasa, tanpa kode Android. Ada dua hal yang disiapkan untuk nanti:

- `saatMaju` dipanggil setiap kemajuannya bertambah satu persen.
- `Thread.interrupted()` memeriksa apakah ada yang meminta berhenti. Tanpa pemeriksaan ini, pekerjaannya tidak bisa dibatalkan.

## Cara yang salah

```java title="MainActivity.java"
--8<-- "hitung-prima-java/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java:48:56"
```

Jalankan, pilih **50 juta**, ketuk **Hitung di main thread**, lalu ketuk apa saja di layar. Lingkaran di atas berhenti berputar, dan sekitar 5 detik kemudian dialog ANR muncul. Ketuk **Wait** untuk menunggu.

Logcat juga mengeluh. Di emulator kami:

```text
Choreographer: Skipped 788 frames!  The application may be doing too much work on its main thread.
```

Artinya, 788 gambar layar terlewat.

## Memindahkan ke latar belakang

`ExecutorService` adalah thread yang menunggu pekerjaan. Kita cukup menyerahkan pekerjaannya, tanpa membuat `Thread` sendiri:

```java title="MainActivity.java"
--8<-- "hitung-prima-java/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java:22:23"
```

- `newSingleThreadExecutor()` punya satu thread, jadi pekerjaannya dikerjakan berurutan.
- `Handler` yang dibuat dengan `Looper.getMainLooper()` memasukkan pekerjaan ke antrean main thread.

Bagian berat dikirim ke executor, dan setiap perubahan layar dikirim kembali lewat `Handler`:

```java title="MainActivity.java"
--8<-- "hitung-prima-java/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java:58:78"
```

Perhatikan bahwa `batasDipilih()` dibaca **sebelum** masuk ke executor, karena membaca View pun harus dari main thread.

```mermaid
sequenceDiagram
    participant M as Main thread
    participant E as Thread executor
    M->>E: submit(pekerjaan)
    Note over M: Bebas menggambar dan menerima ketukan
    E-->>M: post(kemajuan)
    E-->>M: post(hasil)
```

!!! warning "Kalau lupa memakai Handler"
    Memanggil `setText` langsung dari executor bisa menghasilkan `CalledFromWrongThreadException`. Karena pekerjaannya dikirim lewat `submit`, exception itu disimpan di `Future` dan **tidak muncul di Logcat**. Gejalanya: layar diam saja, tanpa pesan apa pun.

??? question "Bagaimana dengan runOnUiThread dan AsyncTask?"
    `runOnUiThread(...)` melakukan hal yang sama dengan `Handler` ini, tetapi hanya ada di Activity. `AsyncTask` sudah tidak disarankan sejak Android 11. Kalau menemukannya di proyek lama, ganti dengan cara di atas.

## Membatalkan

`submit` mengembalikan `Future`, yaitu pegangan untuk pekerjaan yang sedang berjalan:

```java title="MainActivity.java"
--8<-- "hitung-prima-java/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java:89:95"
```

`cancel(true)` hanya **meminta** berhenti, dengan menandai thread-nya sebagai *interrupted*. `PenghitungPrima` yang memeriksa tanda itu dan berhenti.

Masih ada satu celah: kabar kemajuan yang sudah telanjur masuk antrean bisa tampil setelah tulisan "Dibatalkan". Karena itu setiap pekerjaan diberi nomor, dan kabar dari nomor lama diabaikan:

```java title="MainActivity.java"
--8<-- "hitung-prima-java/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java:81:87"
```

## Membereskan

```java title="MainActivity.java"
--8<-- "hitung-prima-java/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java:121:126"
```

Tanpa ini, thread tetap hidup setelah layarnya ditutup dan terus memegang Activity lama. Memorinya tidak bisa dilepas, dan inilah yang disebut **memory leak**.

## Percobaan

| Langkah | Hasil |
|---|---|
| **10 juta**, hitung di latar belakang | Lingkaran tetap berputar, hasilnya 664.579 |
| **50 juta**, lalu **Batal** | Langsung berhenti |
| **50 juta**, lalu putar HP | Hitungannya **hilang** |

Baris terakhir bukan salah ketik. Memutar HP membuat Activity baru, sehingga `onDestroy` menghentikan pekerjaannya. Ini dibetulkan di artikel berikutnya.

Pemisah ribuan di layar mengikuti bahasa HP. Di HP berbahasa Indonesia tampil `664.579`.

## Kalau ada masalah

- **Tetap macet:** pastikan bagian beratnya ada di dalam `executor.submit(...)`.
- **Layar tidak berubah dan tidak ada error:** kemungkinan ada exception yang tertahan di `Future`. Bungkus isinya dengan `try`/`catch`, lalu catat dengan `Log.e`.
- **`RejectedExecutionException`:** executor sudah dihentikan, tetapi masih diberi pekerjaan.
- **Tombol Batal tidak berpengaruh:** pekerjaannya tidak memeriksa `Thread.interrupted()`.

## Latihan

1. Tampilkan perkiraan sisa waktu di samping persentasenya.
2. Buat tombol yang mengirim dua hitungan sekaligus. Apa yang terjadi kalau `newSingleThreadExecutor()` diganti `newFixedThreadPool(2)`?

??? success "Petunjuk"
    1. Sisa waktu kira-kira `lama * (100 - persen) / persen`.
    2. Dengan satu thread, hitungan kedua menunggu yang pertama. Dengan dua thread, keduanya berjalan bersamaan, jadi masing-masing butuh tempat tampilnya sendiri.

## Ringkasan

- Main thread mengurus layar dan ketukan, satu per satu.
- Pekerjaan lama dikirim ke `ExecutorService`, dan hasilnya kembali lewat `Handler`.
- Pembatalan butuh kerja sama: `cancel(true)` meminta, pekerjaannya memeriksa.
- Hentikan executor di `onDestroy`.

Berikutnya: [ViewModel dan LiveData](viewmodel-dan-livedata.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "hitung-prima-java/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java"
    ```

??? example "PenghitungPrima.java"
    ```java title="PenghitungPrima.java"
    --8<-- "hitung-prima-java/app/src/main/java/id/belajarandroid/hitungprima/PenghitungPrima.java"
    ```

??? example "PenghitungPrimaTest.java"
    ```java title="PenghitungPrimaTest.java"
    --8<-- "hitung-prima-java/app/src/test/java/id/belajarandroid/hitungprima/PenghitungPrimaTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "hitung-prima-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "hitung-prima-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "hitung-prima-java/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "hitung-prima-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "hitung-prima-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "hitung-prima-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/hitung-prima-java`](https://github.com/topekox/materi-android/tree/main/android/hitung-prima-java).

## Referensi

- [ANRs](https://developer.android.com/topic/performance/vitals/anr)
- [Better performance through threading](https://developer.android.com/topic/performance/threads)
- [ExecutorService](https://developer.android.com/reference/java/util/concurrent/ExecutorService)
- [Handler](https://developer.android.com/reference/android/os/Handler)
