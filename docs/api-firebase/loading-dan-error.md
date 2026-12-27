# Menangani Loading dan Error

Internet di HP tidak selalu lancar. Sinyal hilang di lift, server sedang diperbaiki, atau kuota habis. Aplikasi yang baik tetap berguna di saat seperti itu, dan menjelaskan apa yang terjadi.

Di artikel [sebelumnya](retrofit.md), Cuaca Kota kehilangan semua datanya begitu internet mati. Sekarang kita perbaiki.

Yang akan kamu pelajari:

- memisahkan keadaan **memuat**, **berhasil**, dan **gagal** dengan `sealed interface`
- menyimpan data terakhir di Room supaya tetap tampil tanpa internet
- menyegarkan data dengan tombol dan tarikan jari
- menulis pesan kesalahan yang bisa dipahami
- mencoba ulang secara otomatis, tanpa membebani server

!!! info "Sebelum mulai"
    Artikel ini melanjutkan proyek dari [Mengambil Data dengan Retrofit](retrofit.md). Kita juga memakai [Room](../data-lokal/sqlite-dan-room.md) dan [Snackbar](../compose/dialog-snackbar-app-bar.md).

## Hasil akhir

=== "Memuat"

    ![Lingkaran berputar dengan tulisan Mengambil cuaca](../assets/images/api-firebase/tangguh-memuat.png){ width="270" }

=== "Gagal tanpa data"

    ![Pesan Tidak bisa terhubung dengan tombol Coba lagi di tengah layar](../assets/images/api-firebase/tangguh-gagal.png){ width="270" }

=== "Berhasil"

    ![Daftar enam kota dengan tulisan Diperbarui 12.39](../assets/images/api-firebase/tangguh-berhasil.png){ width="270" }

=== "Menyegarkan"

    ![Lingkaran kecil berputar di atas daftar yang tetap terlihat](../assets/images/api-firebase/tangguh-menyegarkan.png){ width="270" }

=== "Gagal menyegarkan"

    ![Daftar kota tetap tampil, dengan Snackbar Tidak bisa terhubung di bawah](../assets/images/api-firebase/tangguh-snackbar.png){ width="270" }

Perhatikan bedanya. Kalau belum ada data, kegagalan memenuhi layar. Kalau data lama sudah ada, datanya tetap tampil dan kegagalan cukup diberitahukan lewat Snackbar.

## Rencananya

Sebelumnya, layar membaca data langsung dari hasil permintaan. Sekarang ada Room di tengah:

```mermaid
flowchart TD
    A((Open-Meteo)) -->|data baru| B[CuacaRepository]
    B -->|simpan| C[(Room)]
    C -->|Flow| D[CuacaViewModel]
    D --> E[Layar Compose]
```

Layar **selalu** membaca dari Room. Internet hanya bertugas memperbarui isi Room. Pola ini disebut *offline-first*, dan Room menjadi **satu sumber kebenaran** (*single source of truth*).

Untungnya:

- Data terakhir langsung tampil saat aplikasi dibuka, walaupun internet mati.
- Permintaan yang gagal tidak menghapus apa pun.
- Layar tidak perlu tahu data itu baru datang dari internet atau sudah lama tersimpan.

Data yang disimpan sementara supaya tidak perlu diambil ulang disebut **cache**.

## 1. Menyiapkan proyek

Tambahkan Room dan KSP, dengan versi yang sama seperti di Bab 5:

```toml title="gradle/libs.versions.toml"
[versions]
ksp = "2.3.4"
room = "3.0.3"

[libraries]
androidx-room-compiler = { group = "androidx.room3", name = "room3-compiler", version.ref = "room" }
androidx-room-runtime = { group = "androidx.room3", name = "room3-runtime", version.ref = "room" }

[plugins]
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
room = { id = "androidx.room3", version.ref = "room" }
```

```kotlin title="build.gradle.kts (paling luar)"
plugins {
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}
```

```kotlin title="app/build.gradle.kts"
plugins {
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    testOptions {
        // Log.w dan kawan-kawannya tidak ada di komputer, jadi diabaikan saat unit test.
        unitTests.isReturnDefaultValues = true
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
}
```

Potongan di atas hanya berisi tambahannya. Klik **Sync Now** setelah selesai.

File barunya `Masalah.kt`, `CuacaDao.kt`, `AplikasiCuacaKota.kt`, dan ikon `ic_segarkan.xml` di folder `res/drawable`:

![Panel Android berisi file baru, dengan LayarCuaca.kt dan preview terbuka](../assets/images/api-firebase/studio-cuaca-kota-tangguh-file.png)

## 2. Menyimpan cuaca

`Cuaca` menjadi tabel. Ada satu kolom baru, `diambil`, yang mencatat kapan data itu datang:

```kotlin title="Cuaca.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/Cuaca.kt:13:27"
```

`Long` di sini berisi jumlah milidetik sejak 1 Januari 1970. Bentuk ini mudah dibandingkan: angka yang lebih besar berarti lebih baru.

### Menyimpan daftar dalam satu kolom

Satu kolom hanya bisa berisi satu nilai, sedangkan `perkiraan` adalah daftar. Kita ubah daftarnya menjadi teks JSON saat disimpan, lalu mengubahnya kembali saat dibaca:

```kotlin title="Cuaca.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/Cuaca.kt:30:36"
```

Room memanggil kedua fungsi itu sendiri. Namanya **column type converter**.

!!! tip "Kapan memakai tabel terpisah?"
    Cara ini cocok untuk data yang selalu dibaca utuh, seperti perkiraan lima hari. Kalau isinya perlu dicari atau diurutkan, buat tabel sendiri dengan [relasi](../data-lokal/entity-dao-database.md).

### DAO dan database

```kotlin title="CuacaDao.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/CuacaDao.kt:11:22"

--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/CuacaDao.kt:24:28"
```

- `semua()` mengembalikan `Flow`, jadi layar berubah sendiri setiap kali tabelnya diperbarui.
- `palingLama()` mencari waktu pengambilan yang paling lama. Hasilnya `null` kalau tabelnya kosong.
- `@Upsert` adalah gabungan *update* dan *insert*: kota yang sudah ada diperbarui, yang belum ada ditambahkan.

Database dan repository dibuat sekali di class `Application`, seperti di artikel [SQLite dan Room](../data-lokal/sqlite-dan-room.md):

```kotlin title="AplikasiCuacaKota.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/AplikasiCuacaKota.kt:7:18"
```

Daftarkan di manifest:

```xml title="AndroidManifest.xml"
<application
    android:name=".AplikasiCuacaKota"
```

## 3. Mengenali kesalahan

Pengguna tidak perlu membaca "HTTP 503". Ia perlu tahu **apa yang bisa dilakukan**. Kita kelompokkan kesalahan menjadi empat:

```kotlin title="Masalah.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/Masalah.kt:8:13"
```

| Kejadian | Pesan | Yang bisa dilakukan pengguna |
|---|---|---|
| Tidak ada sambungan | Periksa internet | Menyalakan Wi-Fi atau data |
| Kode 500–599 | Layanan sedang bermasalah | Menunggu |
| Kode 429 | Terlalu banyak permintaan | Berhenti mengetuk sebentar |
| Kode lain, atau JSON tidak cocok | Coba perbarui aplikasi | Memasang versi baru |

Lalu, setiap exception dicocokkan dengan kelompoknya:

```kotlin title="Masalah.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/Masalah.kt:15:25"
```

`else -> null` itu penting. Bug di kode kita dan pembatalan coroutine bukan masalah internet, jadi keduanya tidak boleh disamarkan.

## 4. Batas waktu dan mencoba ulang

### Jangan menunggu selamanya

Sinyal yang lemah sering lebih menyebalkan daripada tanpa sinyal, karena layar terus berputar. Beri batas waktu:

```kotlin title="LayananCuaca.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/LayananCuaca.kt:27:30"
```

`callTimeout` menghitung seluruh perjalanan, dari mengirim sampai selesai membaca. Kalau lewat 10 detik, OkHttp melempar `InterruptedIOException`, yang termasuk `IOException`. Pasang dengan `.client(klien)` di `Retrofit.Builder()`.

### Mencoba ulang dengan sabar

Gangguan singkat sering hilang dalam hitungan detik. Daripada langsung menyerah, kita coba sampai tiga kali:

```kotlin title="Masalah.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/Masalah.kt:27:29"

--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/Masalah.kt:32:44"
```

Cara kerjanya:

1. Jalankan `aksi`. Kalau berhasil, `return` langsung mengakhiri fungsi.
2. Kalau gagal dan bukan gangguan sementara, lempar kesalahannya saat itu juga.
3. Kalau gangguan sementara, tunggu 1 detik, lalu coba lagi. Jeda berikutnya 2 detik.
4. Percobaan terakhir berada di luar `repeat`, jadi kegagalannya diteruskan ke pemanggil.

Jeda yang makin panjang disebut **exponential backoff**. Server yang sedang kewalahan jadi punya waktu untuk pulih.

!!! warning "Tidak semua permintaan boleh diulang"
    `GET` aman diulang karena hanya membaca. Mengulang `POST`, misalnya mengirim pesanan, bisa membuat pesanan ganda: mungkin permintaan pertama sudah sampai, dan hanya jawabannya yang hilang.

Kode 4xx tidak diulang karena permintaannya sendiri yang salah. Hasilnya akan tetap sama. Kode 429 juga tidak, karena mengulang justru memperparah.

Perhitungkan juga lamanya. Tiga percobaan yang masing-masing habis waktu, ditambah jedanya, bisa mencapai 33 detik.

## 5. Repository

```kotlin title="CuacaRepository.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/CuacaRepository.kt:13:42"
```

Fungsi `segarkan` tidak mengembalikan data. Hasilnya disimpan ke Room, lalu sampai ke layar lewat `cuaca`.

Parameter `paksa` membedakan dua keadaan:

| Pemanggil | `paksa` | Akibatnya |
|---|---|---|
| Aplikasi baru dibuka | `false` | Mengambil hanya kalau datanya sudah 15 menit atau lebih |
| Pengguna menekan **Segarkan** | `true` | Selalu mengambil |

Batasnya 15 menit karena Open-Meteo memperbarui cuaca saat ini setiap 15 menit. Mengambil lebih sering hanya menghabiskan kuota.

`in 0 until BATAS_BARU` juga memeriksa angka negatif. Itu terjadi kalau jam HP dimundurkan, dan datanya dianggap sudah lama.

`sekarang` dibuat sebagai parameter supaya test bisa memajukan jam tanpa menunggu.

## 6. Keadaan layar

Di artikel sebelumnya, keadaan layar berupa `data class` dengan daftar dan kesalahan. Bentuk itu membolehkan gabungan yang aneh, misalnya daftar kosong tanpa kesalahan: sedang memuat, atau memang kosong?

`sealed interface` membuat pilihannya tegas:

```kotlin title="CuacaViewModel.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/CuacaViewModel.kt:18:31"
```

`daftar` hanya ada di `Berhasil`. Jadi, kamu tidak mungkin menampilkan daftar saat datanya belum ada.

ViewModel menggabungkan dua hal, yaitu isi Room dan proses yang sedang berjalan:

```kotlin title="CuacaViewModel.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/CuacaViewModel.kt:39:50"
```

Urutan `when` menentukan perilakunya. `daftar.isNotEmpty()` diperiksa paling awal, jadi data lama selalu menang atas kesalahan.

### Menyegarkan

```kotlin title="CuacaViewModel.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/CuacaViewModel.kt:52:70"
```

- `pekerjaan?.isActive` mencegah permintaan ganda saat tombol diketuk berkali-kali.
- `e.jadiMasalah() ?: throw e` melempar kembali kesalahan yang tidak dikenal.
- `pesanSelesai()` menghapus pesan setelah Snackbar tampil. Tanpa itu, pesan lama muncul lagi setiap kali HP diputar.

## 7. Layar

Karena keadaannya `sealed`, `when` di layar menjadi sangat jelas:

```kotlin title="LayarCuaca.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/LayarCuaca.kt:161:183"
```

Kalau suatu hari kamu menambah keadaan baru dan lupa menanganinya, kodenya tidak bisa di-build.

### Tarik untuk menyegarkan

`PullToRefreshBox` membungkus isi yang bisa digulir. `isRefreshing` menentukan apakah lingkarannya berputar, dan `onRefresh` dipanggil saat jari menarik cukup jauh.

!!! tip "Sediakan tombolnya juga"
    Gerakan menarik tidak terlihat, dan sulit dilakukan sebagian orang. Karena itu, kita tetap memasang ikon **Segarkan** di app bar.

### Snackbar

```kotlin title="LayarCuaca.kt"
--8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/LayarCuaca.kt:99:109"
```

`LaunchedEffect` berjalan setiap kali `pesan` berubah. `showSnackbar` menunggu sampai Snackbar ditutup, lalu memberi tahu apakah **Coba lagi** diketuk.

### Waktu data diambil

Data lama tidak masalah, asalkan pengguna tahu bahwa itu data lama. Di bawah daftar, kita tampilkan "Diperbarui 12.39", atau "Diperbarui 26 Des, 12.39" untuk hari lain. Kodenya ada di fungsi `tulisDiperbarui`.

### Menyegarkan saat aplikasi tampil

```kotlin title="MainActivity.kt"
LifecycleEventEffect(Lifecycle.Event.ON_START) {
    cuacaViewModel.segarkan(paksa = false)
}
```

`ON_START` terjadi saat aplikasi dibuka dan saat kembali dari aplikasi lain. Kalau datanya masih baru, `segarkan` langsung selesai tanpa memakai internet.

### Preview setiap keadaan

Keadaan yang jarang terjadi mudah terlupakan. Dengan preview, semuanya terlihat berdampingan tanpa harus mematikan internet:

![Mode Split dengan preview memuat, gagal, berhasil terang, berhasil gelap, dan tablet](../assets/images/api-firebase/studio-cuaca-kota-tangguh.png)

## 8. Mencobanya

1. Matikan Wi-Fi dan data seluler, lalu klik **Run**. Setelah sekitar 3 detik, layar gagal muncul. Jeda itu berasal dari percobaan ulang.
2. Nyalakan internet, tunggu tersambung, lalu ketuk **Coba lagi**. Daftar kota tampil.
3. Tutup aplikasi, matikan internet, lalu buka lagi. Daftarnya **tetap ada**.
4. Ketuk ikon **Segarkan**. Lingkaran berputar, lalu Snackbar muncul.
5. Nyalakan internet, lalu ketuk **Coba lagi** di Snackbar. Waktu di bawah daftar berubah.
6. Tarik daftar ke bawah untuk menyegarkan.

Kami menjalankan semua langkah itu di emulator, ditambah memutar HP di halaman detail. Versi rilisnya juga kami coba, dengan dan tanpa internet.

## 9. Menguji

ViewModel diuji dengan repository palsu, jadi kegagalan bisa dibuat kapan saja:

```kotlin title="CuacaViewModelTest.kt"
--8<-- "cuaca-kota-tangguh/app/src/test/java/id/belajarandroid/cuaca/CuacaViewModelTest.kt:65:72"
```

`delay` di dalam `runTest` dilewati seketika. Karena itu, test percobaan ulang selesai tanpa benar-benar menunggu 3 detik.

| File | Yang dipastikan |
|---|---|
| `MasalahTest` | Setiap kesalahan mendapat pesan yang benar, dan hanya gangguan sementara yang diulang |
| `CuacaRepositoryTersimpanTest` | Jawaban disimpan, data baru tidak diambil ulang, kegagalan tidak menghapus data |
| `CuacaViewModelTest` | Urutan keadaan benar, dan ketukan berulang hanya membuat satu permintaan |
| `CuacaTest` | Tulisan waktu dan pengubah kolom benar |

Jalankan dengan `./gradlew test`.

## Masalah yang sering muncul

??? question "Method w in android.util.Log not mocked"
    Unit test berjalan di komputer, yang tidak punya `Log` milik Android. Tambahkan `unitTests.isReturnDefaultValues = true` seperti di langkah 1.

??? question "Aplikasi crash: AplikasiCuacaKota cannot be cast"
    Pesannya kira-kira `android.app.Application cannot be cast to ...AplikasiCuacaKota`. Baris `android:name=".AplikasiCuacaKota"` belum ada di manifest.

??? question "Cannot figure out how to save this property into database"
    Room tidak tahu cara menyimpan `List<Perkiraan>`. Pastikan `@ColumnTypeConverters(PengubahPerkiraan::class)` ada di class database.

??? question "Tarikan jari tidak menyegarkan"
    Isi `PullToRefreshBox` harus bisa digulir, misalnya `LazyColumn` atau `Column` dengan `verticalScroll`.

??? question "Lingkaran menyegarkan tidak pernah berhenti"
    `isRefreshing` tidak kembali menjadi `false`. Pastikan prosesnya ditandai selesai setelah berhasil **dan** setelah gagal.

## Latihan

1. Tampilkan pesan khusus "Internet terlalu lambat" kalau batas waktunya habis.
2. Ubah aplikasi supaya data dianggap baru selama satu jam.
3. Kenapa daftar kota tidak dikosongkan dulu sebelum menyegarkan?

??? success "Jawaban nomor 1"
    Tambahkan pilihan baru, dan periksa sebelum `IOException`:

    ```kotlin
    // Masalah.kt: di enum Masalah
    LAMBAT("Internet terlalu lambat. Coba lagi nanti."),

    // Masalah.kt: baris pertama di jadiMasalah
    is InterruptedIOException -> Masalah.LAMBAT
    is IOException -> Masalah.INTERNET
    ```

    Urutannya penting, karena `InterruptedIOException` juga termasuk `IOException`. Dengan kode ini, permintaan yang habis waktu tidak diulang. Kalau ingin diulang, tambahkan `LAMBAT` di fungsi `sementara`.

??? success "Jawaban nomor 2"
    Ubah satu baris di `CuacaRepository.kt`:

    ```kotlin
    const val BATAS_BARU = 60 * 60 * 1_000L
    ```

    Test `dataBaruTidakDiambilUlangKecualiDipaksa` akan gagal, karena ia memastikan batasnya 15 menit. Sesuaikan angkanya di sana.

??? success "Jawaban nomor 3"
    Kalau penyegarannya gagal, pengguna kehilangan data yang tadinya ada. Layar juga berkedip kosong setiap kali menyegarkan. Data lama hanya boleh diganti setelah data baru benar-benar diterima.

## Ringkasan

- Layar membaca dari Room, dan internet hanya memperbarui isinya.
- `sealed interface` membuat keadaan memuat, berhasil, dan gagal tidak tercampur.
- Gagal tanpa data memenuhi layar. Gagal dengan data lama cukup memakai Snackbar.
- Pesan kesalahan menjelaskan apa yang bisa dilakukan pengguna.
- Beri batas waktu, dan ulangi hanya gangguan sementara dengan jeda yang makin panjang.
- Tampilkan kapan datanya terakhir diperbarui.

Sejauh ini kita hanya **membaca** data milik orang lain. Di [Mengenal Firebase](mengenal-firebase.md), kita mulai menyiapkan server supaya aplikasimu bisa menyimpan datanya sendiri di internet.

## Kode lengkap

Klik nama file untuk melihat isinya. File yang tidak berubah ada di artikel [Retrofit](retrofit.md#kode-lengkap) dan [DataStore](../data-lokal/datastore.md#kode-lengkap).

??? example "Cuaca.kt"
    ```kotlin title="Cuaca.kt"
    --8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/Cuaca.kt"
    ```

??? example "CuacaDao.kt"
    ```kotlin title="CuacaDao.kt"
    --8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/CuacaDao.kt"
    ```

??? example "AplikasiCuacaKota.kt"
    ```kotlin title="AplikasiCuacaKota.kt"
    --8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/AplikasiCuacaKota.kt"
    ```

??? example "Masalah.kt"
    ```kotlin title="Masalah.kt"
    --8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/Masalah.kt"
    ```

??? example "LayananCuaca.kt"
    ```kotlin title="LayananCuaca.kt"
    --8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/LayananCuaca.kt"
    ```

??? example "CuacaRepository.kt"
    ```kotlin title="CuacaRepository.kt"
    --8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/CuacaRepository.kt"
    ```

??? example "CuacaViewModel.kt"
    ```kotlin title="CuacaViewModel.kt"
    --8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/CuacaViewModel.kt"
    ```

??? example "LayarCuaca.kt"
    ```kotlin title="LayarCuaca.kt"
    --8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/LayarCuaca.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "cuaca-kota-tangguh/app/src/main/java/id/belajarandroid/cuaca/MainActivity.kt"
    ```

??? example "ic_segarkan.xml"
    ```xml title="ic_segarkan.xml"
    --8<-- "cuaca-kota-tangguh/app/src/main/res/drawable/ic_segarkan.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "cuaca-kota-tangguh/app/src/main/AndroidManifest.xml"
    ```

??? example "AturanMain.kt"
    ```kotlin title="AturanMain.kt"
    --8<-- "cuaca-kota-tangguh/app/src/test/java/id/belajarandroid/cuaca/AturanMain.kt"
    ```

??? example "CuacaTest.kt"
    ```kotlin title="CuacaTest.kt"
    --8<-- "cuaca-kota-tangguh/app/src/test/java/id/belajarandroid/cuaca/CuacaTest.kt"
    ```

??? example "MasalahTest.kt"
    ```kotlin title="MasalahTest.kt"
    --8<-- "cuaca-kota-tangguh/app/src/test/java/id/belajarandroid/cuaca/MasalahTest.kt"
    ```

??? example "CuacaRepositoryTersimpanTest.kt"
    ```kotlin title="CuacaRepositoryTersimpanTest.kt"
    --8<-- "cuaca-kota-tangguh/app/src/test/java/id/belajarandroid/cuaca/CuacaRepositoryTersimpanTest.kt"
    ```

??? example "CuacaViewModelTest.kt"
    ```kotlin title="CuacaViewModelTest.kt"
    --8<-- "cuaca-kota-tangguh/app/src/test/java/id/belajarandroid/cuaca/CuacaViewModelTest.kt"
    ```

??? example "build.gradle.kts (paling luar)"
    ```kotlin title="build.gradle.kts (paling luar)"
    --8<-- "cuaca-kota-tangguh/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "cuaca-kota-tangguh/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "cuaca-kota-tangguh/gradle/libs.versions.toml"
    ```

## Referensi

- [Membuat aplikasi offline-first](https://developer.android.com/topic/architecture/data-layer/offline-first)
- [Pull to refresh di Compose](https://developer.android.com/develop/ui/compose/components/pull-to-refresh)
- [Indikator progres di Compose](https://developer.android.com/develop/ui/compose/components/progress)
- [Menyimpan data kompleks di Room](https://developer.android.com/training/data-storage/room/referencing-data)
- [OkHttp](https://lysine.dev/okhttp/)
- [Dokumentasi Open-Meteo](https://open-meteo.com/en/docs), datanya berlisensi [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)
