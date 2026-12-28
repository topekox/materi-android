# Info Gempa

Kita akan membuat peta gempa terbaru di Indonesia dengan data asli dari BMKG. Petanya gratis: tidak perlu akun, kartu, atau API key.

=== "Peta"

    ![Peta Indonesia dengan 15 lingkaran gempa dan daftar di bawahnya](../assets/images/proyek/gempa-peta.png){ width="270" }

=== "Detail"

    ![Peta diperbesar ke gempa M 5,6 dan kartunya menampilkan detail](../assets/images/proyek/gempa-detail.png){ width="270" }

=== "Dirasakan"

    ![Detail gempa M 6,8 dengan daftar daerah yang merasakan](../assets/images/proyek/gempa-dirasakan.png){ width="270" }

=== "Tanpa internet"

    ![Peringatan tidak ada koneksi, data terakhir tetap tampil](../assets/images/proyek/gempa-offline.png){ width="270" }

=== "Gelap"

    ![Peta dan daftar dengan tema gelap](../assets/images/proyek/gempa-gelap.png){ width="270" }

=== "Mendatar"

    ![HP mendatar: peta di kiri, daftar di kanan](../assets/images/proyek/gempa-datar.png){ width="572" }

**Yang akan kamu pelajari:**

- lintang, bujur, dan zoom
- menampilkan peta di Compose dengan `AndroidView`
- menggambar titik di peta dari data
- merapikan data API yang bentuknya tidak seperti yang kita mau
- menghubungkan ketukan di peta dengan daftar

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Mengambil data | [Mengambil data dengan Retrofit](../api-firebase/retrofit.md) |
| Tetap tampil tanpa internet | [Menangani loading dan error](../api-firebase/loading-dan-error.md) |
| Menyimpan data | [Entity, DAO, dan database](../data-lokal/entity-dao-database.md) |
| Menyusun objek | [Dependency injection](../data-lokal/dependency-injection.md) |
| Tema dan posisi mendatar | [Tema dan ukuran layar](../compose/tema-dan-ukuran-layar.md) |

!!! danger "Bukan alat peringatan dini"
    Aplikasi ini untuk belajar. Datanya baru diambil saat aplikasi dibuka, dan bisa terlambat atau gagal dimuat. Untuk keselamatan, ikuti informasi resmi dari BMKG dan pemerintah daerah.

## Rancangan

```mermaid
flowchart LR
    B[(BMKG)] -->|JSON| R[GempaRepository]
    R --> D[(Room)]
    D --> V[GempaViewModel]
    V --> P[PetaGempa]
    V --> L[DaftarGempa]
    O[(OpenFreeMap)] -->|gambar peta| P
```

Ada dua sumber yang terpisah:

- **BMKG** memberi *data gempa*: lokasi, magnitudo, dan waktu.
- **OpenFreeMap** memberi *gambar petanya*: laut, pulau, dan nama kota. Datanya dari OpenStreetMap.

**MapLibre** adalah library yang menggambar keduanya di layar.

??? question "Kenapa bukan Google Maps?"
    Google Maps SDK bagus, tetapi membutuhkan API key dan akun penagihan. Untuk belajar, MapLibre lebih mudah dimulai. Konsepnya sama: kamera, lintang dan bujur, serta lapisan.

## 1. Mengenal koordinat

Setiap titik di bumi punya dua angka:

| | Lintang (latitude) | Bujur (longitude) |
|---|---|---|
| Arah | Utara dan selatan | Barat dan timur |
| Nol di | Khatulistiwa | Greenwich, Inggris |
| Indonesia | sekitar -11 sampai 6 | sekitar 95 sampai 141 |

Lintang negatif berarti di selatan khatulistiwa. Titik `-3.12, 127.17` ada di dekat Pulau Buru, Maluku.

**Zoom** menentukan seberapa dekat petanya: 0 menampilkan seluruh dunia, sekitar 6 satu provinsi, dan 15 jalan di satu kampung.

!!! warning "Urutannya sering tertukar"
    BMKG menulis lintang lebih dulu. GeoJSON, format data untuk peta, menulis **bujur** lebih dulu. Kalau tertukar, titiknya muncul di tempat yang salah atau tidak muncul sama sekali.

## 2. Menyiapkan proyek

Buat proyek dengan template **Empty Activity**, beri nama `Info Gempa`, dan isi package `id.belajarandroid.gempa`. Proyek contohnya ada di folder `android/info-gempa`.

Library yang baru hanya MapLibre:

```toml title="gradle/libs.versions.toml"
maplibre = "13.8.1"

maplibre = { group = "org.maplibre.gl", name = "android-sdk", version.ref = "maplibre" }
```

Baris pertama masuk ke `[versions]`, baris kedua ke `[libraries]`. Lalu tambahkan `implementation(libs.maplibre)`. Jangan lupa izin internet di `AndroidManifest.xml`.

!!! info "Ukuran aplikasi"
    MapLibre membawa kode khusus untuk beberapa jenis prosesor, sehingga APK rilisnya sekitar 50 MB. Kalau diterbitkan sebagai App Bundle, Google Play hanya mengirim bagian yang cocok untuk HP penggunanya.

Setelah semua langkah di artikel ini selesai, susunan filenya seperti ini:

![Daftar file proyek Info Gempa di panel Android](../assets/images/proyek/studio-info-gempa-file.png)

## 3. Mengambil data BMKG

Buka dua alamat ini di browser untuk melihat bentuk datanya:

- `https://www.bmkg.go.id/publik/gempa/m5`: 15 gempa terakhir dengan magnitudo 5,0 ke atas
- `https://www.bmkg.go.id/publik/gempa/dirasakan`: 15 gempa terakhir yang dirasakan orang

```kotlin title="LayananBmkg.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/LayananBmkg.kt:15:36"
```

`@SerialName` menghubungkan nama di JSON dengan nama yang kita pilih. `potensi` dan `dirasakan` diberi nilai awal `null`, karena masing-masing hanya ada di salah satu daftar.

!!! note "Aturan BMKG"
    BMKG wajib disebut sebagai sumber data di aplikasimu, dan permintaannya dibatasi 60 kali per menit. Aplikasi ini hanya mengambil data saat dibuka, saat pindah tab, dan saat daftarnya ditarik.

## 4. Merapikan data

BMKG mengirim semuanya sebagai teks: `"5.2"`, `"10 km"`, `"-3.12,127.17"`. Peta membutuhkan angka, jadi datanya diubah satu kali di pintu masuk:

```kotlin title="Gempa.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/Gempa.kt:35:52"
```

`return null` di tengah berarti "lewati gempa ini". Satu data yang rusak tidak boleh membuat 14 gempa lainnya hilang.

Waktunya diubah menjadi milidetik, lalu ditampilkan menurut zona waktu HP:

```kotlin title="Gempa.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/Gempa.kt:70:72"
```

Huruf `z` menampilkan nama zonanya. Orang di Jakarta melihat WIB, sedangkan orang di Makassar melihat WITA. Tanpa nama zona, "12.03" bisa disalahartikan.

## 5. Menyimpan supaya tetap tampil

```kotlin title="GempaRepository.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/GempaRepository.kt:15:20"
```

Polanya sama dengan [aplikasi cuaca](../api-firebase/loading-dan-error.md): layar membaca Room, dan internet memperbarui Room. Kalau tidak ada satu pun gempa yang bisa dibaca, data lama dibiarkan. Lebih baik menampilkan data kemarin dengan keterangan waktunya daripada layar kosong.

## 6. Memasang peta di Compose

MapLibre dibuat untuk **View**, sistem tampilan Android sebelum Compose. `AndroidView` menjadi jembatannya. View seperti `MapView` harus diberi tahu kapan layarnya dibuka, ditinggal, dan ditutup:

```kotlin title="PetaGempa.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/PetaGempa.kt:126:151"
```

`remember` penting di sini. Tanpanya, peta baru dibuat setiap kali layar digambar ulang.

```kotlin title="PetaGempa.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/PetaGempa.kt:81:98"
```

- `factory` dijalankan sekali untuk membuat View.
- `update` dijalankan setiap kali datanya berubah. Di sini isinya keterangan untuk pembaca layar, karena bawaan MapLibre berbahasa Inggris.
- `getMapAsync` memberi kendali peta setelah siap.
- Putar dan miring dimatikan, supaya utara selalu di atas.

!!! tip "Preview tidak bisa menampilkan peta"
    `LocalInspectionMode.current` bernilai `true` di dalam Preview. Saat itu, petanya diganti kotak bertuliskan "Peta".

## 7. Menggambar titik gempa

Peta tersusun dari **sumber** (datanya) dan **lapisan** (cara menggambarnya). Ubah dulu daftar gempa menjadi GeoJSON:

```kotlin title="PetaGempa.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/PetaGempa.kt:153:162"
```

Lalu buat lapisannya. Ukuran dan warna tidak dihitung di Kotlin, tetapi ditulis sebagai aturan yang dijalankan MapLibre:

```kotlin title="PetaGempa.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/PetaGempa.kt:164:195"
```

- `interpolate` menghasilkan ukuran yang berubah perlahan: magnitudo 3 berjari-jari 6, magnitudo 5 berjari-jari 11, dan nilai di antaranya menyesuaikan.
- `step` berubah sekaligus di batas tertentu: merah sampai 60 km, oranye sampai 300 km, lalu biru.
- `circleSortKey` menggambar gempa kecil paling akhir, supaya tidak tertutup lingkaran besar.

Lapisan kedua hanya menampilkan gempa yang dipilih, dengan pinggiran tebal.

??? question "Apakah lingkaran besar berarti daerah yang terkena?"
    Bukan. Ukurannya hanya menggambarkan magnitudo, dan tetap sama walaupun petanya diperbesar.

### Memperbarui peta

```kotlin title="PetaGempa.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/PetaGempa.kt:100:123"
```

Setiap `LaunchedEffect` menjalankan satu tugas dan hanya berjalan ulang kalau nilainya berubah. Saat gempa baru datang, cukup sumbernya yang diganti. Gambar petanya tidak dimuat ulang.

Kalau tidak ada yang dipilih, kamera kembali menampilkan seluruh Indonesia. Awalnya kami lupa bagian ini, sehingga setelah pindah tab petanya tertinggal di laut kosong.

## 8. Menghubungkan peta dan daftar

```kotlin title="PetaGempa.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/PetaGempa.kt:197:205"
```

Titik yang tepat di bawah jari jarang mengenai lingkaran kecil. Jadi kita mencari di dalam kotak di sekitarnya, lalu mengambil yang terdekat.

Peta dan daftar tidak saling memanggil. Keduanya membaca `idDipilih` dari ViewModel:

```mermaid
flowchart LR
    P[Ketuk peta] --> I[idDipilih]
    L[Ketuk daftar] --> I
    I --> K[Kamera bergeser]
    I --> D[Kartu terbuka dan daftar bergulir]
```

```kotlin title="GempaViewModel.kt"
--8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/GempaViewModel.kt:57:60"
```

`SavedStateHandle` menjaga pilihan itu saat HP diputar atau aplikasinya dimatikan sistem.

Peta tidak bisa digambar di preview, jadi di sana diganti kotak bertuliskan "Peta". Bagian lainnya bisa diperiksa tanpa menjalankan aplikasi:

![LayarGempa.kt di mode Split dengan kode di kiri dan preview daftar gempa di kanan](../assets/images/proyek/studio-info-gempa.png)

## 9. Menguji

Bagian yang paling mudah salah adalah mengubah teks menjadi angka, jadi itulah yang diuji:

```kotlin title="GempaTest.kt"
--8<-- "info-gempa/app/src/test/java/id/belajarandroid/gempa/GempaTest.kt:69:74"
```

Baris kedua menukar lintang dan bujur. `127.17` bukan lintang yang sah, jadi datanya ditolak.

=== "macOS"

    ```bash
    ./gradlew testDebugUnitTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat testDebugUnitTest
    ```

=== "Linux"

    ```bash
    ./gradlew testDebugUnitTest
    ```

## 10. Mencoba aplikasinya

| Yang dicoba | Hasil yang benar |
|---|---|
| Buka aplikasi | 15 lingkaran di peta dan daftar di bawahnya |
| Ketuk satu gempa di daftar | Peta bergeser, kartunya menampilkan detail |
| Ketuk kartu yang sama lagi | Detail tertutup, peta kembali ke seluruh Indonesia |
| Ketuk satu lingkaran di peta | Daftar bergulir ke gempa itu |
| Buka tab **Dirasakan** | Ada gempa yang lebih kecil dan daerah yang merasakannya |
| Nyalakan mode pesawat, lalu buka lagi | Data terakhir tetap tampil dengan peringatan |
| Putar HP | Peta di kiri, daftar di kanan |
| Nyalakan tema gelap | Petanya ikut gelap |

Hasilmu akan berbeda dari gambar di atas, karena datanya selalu berubah.

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| Peta kosong, tetapi daftarnya ada | Gambar peta belum termuat. Periksa internet, lalu tunggu sebentar |
| Titik muncul di tempat yang salah | Lintang dan bujur tertukar di `Point.fromLngLat` |
| Peta hitam atau berhenti setelah kembali ke aplikasi | Lifecycle belum diteruskan ke `MapView` |
| "BMKG sedang tidak bisa menjawab" | Server sibuk atau terlalu sering diminta. Coba lagi nanti |
| `MapLibre.getInstance` disebut di pesan error | Panggil fungsi itu sebelum membuat `MapView` |

## Latihan

1. **Saring menurut magnitudo** dengan `Slider`, misalnya hanya 5,5 ke atas.
2. **Bagikan gempa** yang dipilih ke aplikasi lain lewat [Intent](../dasar-android/intent.md), lengkap dengan nama BMKG.
3. **Hitung jarak** dari kotamu ke setiap gempa. Tulis dulu koordinat kotanya di kode, jadi izin lokasi belum diperlukan.

??? tip "Petunjuk nomor 3"
    `LatLng(a, b).distanceTo(LatLng(c, d))` menghasilkan jarak dalam meter.

## Ringkasan

- Lintang untuk utara dan selatan, bujur untuk barat dan timur. GeoJSON menulis bujur lebih dulu.
- `AndroidView` memasang View di dalam Compose, dan lifecycle-nya harus diteruskan.
- Peta terdiri dari sumber dan lapisan. Data baru cukup mengganti sumbernya.
- Rapikan data API satu kali di pintu masuk, dan lewati yang rusak.
- Sebutkan sumber data dan peta di dalam aplikasi.

## Kode lengkap

Tema (`Color.kt`, `Theme.kt`, `Type.kt`) memakai bawaan template, dengan nama `InfoGempaTheme`.

??? example "LayananBmkg.kt"
    ```kotlin title="LayananBmkg.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/LayananBmkg.kt"
    ```

??? example "Hasil.kt"
    ```kotlin title="Hasil.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/Hasil.kt"
    ```

??? example "Gempa.kt"
    ```kotlin title="Gempa.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/Gempa.kt"
    ```

??? example "GempaDatabase.kt"
    ```kotlin title="GempaDatabase.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/GempaDatabase.kt"
    ```

??? example "GempaRepository.kt"
    ```kotlin title="GempaRepository.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/GempaRepository.kt"
    ```

??? example "ModulData.kt"
    ```kotlin title="ModulData.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/ModulData.kt"
    ```

??? example "GempaViewModel.kt"
    ```kotlin title="GempaViewModel.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/GempaViewModel.kt"
    ```

??? example "PetaGempa.kt"
    ```kotlin title="PetaGempa.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/PetaGempa.kt"
    ```

??? example "LayarGempa.kt"
    ```kotlin title="LayarGempa.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/LayarGempa.kt"
    ```

??? example "AplikasiGempa.kt"
    ```kotlin title="AplikasiGempa.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/AplikasiGempa.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "info-gempa/app/src/main/java/id/belajarandroid/gempa/MainActivity.kt"
    ```

??? example "GempaTest.kt"
    ```kotlin title="GempaTest.kt"
    --8<-- "info-gempa/app/src/test/java/id/belajarandroid/gempa/GempaTest.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "info-gempa/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts (proyek)"
    ```kotlin title="build.gradle.kts (proyek)"
    --8<-- "info-gempa/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "info-gempa/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "info-gempa/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/info-gempa`](https://github.com/topekox/materi-android/tree/main/android/info-gempa).

## Referensi

- [Data gempa bumi BMKG](https://www.bmkg.go.id/data/gempabumi)
- [MapLibre Native untuk Android](https://maplibre.org/maplibre-native/android/examples/)
- [OpenFreeMap](https://openfreemap.org/)
- [Hak cipta OpenStreetMap](https://www.openstreetmap.org/copyright)
- [View di dalam Compose](https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/views-in-compose)
