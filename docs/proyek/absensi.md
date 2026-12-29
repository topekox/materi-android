# Absensi dengan Kamera

Kita akan membuat aplikasi absensi: pilih nama, hadapkan wajah ke kamera depan, lalu berkedip. Jam masuk dan pulang tersimpan di HP, dan tidak ada foto yang disimpan.

=== "Hari ini"

    ![Tiga kartu karyawan dengan jam masuk dan pulang](../assets/images/proyek/absensi-beranda.png){ width="270" }

=== "Izin"

    ![Penjelasan kenapa kamera dibutuhkan dan tombol Izinkan kamera](../assets/images/proyek/absensi-izin.png){ width="270" }

=== "Kamera"

    ![Bingkai oval di atas gambar kamera dan petunjuk Hadapkan wajahmu ke kamera](../assets/images/proyek/absensi-kamera.png){ width="270" }

=== "Riwayat"

    ![Daftar absen tanggal 28 Desember 2026](../assets/images/proyek/absensi-riwayat.png){ width="270" }

=== "Gelap"

    ![Halaman awal dengan tema gelap](../assets/images/proyek/absensi-gelap.png){ width="270" }

=== "Mendatar"

    ![HP mendatar: oval utuh di tengah dan petunjuk di bawahnya](../assets/images/proyek/absensi-kamera-datar.png){ width="572" }

Layar kamera di atas diambil dari emulator. Kotak-kotak warnanya adalah gambar tiruan pengganti orang.

**Yang akan kamu pelajari:**

- menampilkan kamera di Compose dengan CameraX
- menemukan wajah dengan ML Kit, tanpa internet
- mengenali kedipan dari urutan gambar
- mencegah absen ganda di database
- meminta data sesedikit mungkin dari pengguna

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Izin kamera | [Izin aplikasi](../dasar-android/izin-aplikasi.md) |
| Daftar karyawan dan absen | [Entity, DAO, dan database](../data-lokal/entity-dao-database.md) |
| Menyusun objek | [Dependency injection](../data-lokal/dependency-injection.md) |
| Pindah layar | [Navigasi](../compose/navigasi.md) |
| Tema dan posisi mendatar | [Tema dan ukuran layar](../compose/tema-dan-ukuran-layar.md) |

!!! danger "Contoh belajar, bukan untuk penggajian"
    - Aplikasi ini **menemukan** wajah, tetapi tidak tahu itu wajah siapa. Ani bisa absen atas nama Budi.
    - Kedipan mempersulit penipuan dengan foto, tetapi **video** orang berkedip kemungkinan besar tetap lolos.
    - Jamnya diambil dari HP, jadi bisa diubah lewat Pengaturan.

## Rancangan

```mermaid
flowchart LR
    K[Kamera depan] --> X[CameraX]
    X -->|tampilan| L[Layar]
    X -->|gambar| M[ML Kit]
    M -->|letak wajah dan mata| P[PemeriksaKedip]
    P -->|petunjuk| L
    P -->|selesai| D[(Room)]
```

Dua istilah yang sering tertukar:

| Istilah | Pertanyaan yang dijawab | Di aplikasi ini |
|---|---|---|
| Deteksi wajah (*face detection*) | Ada wajah di gambar? Di mana? | Ya |
| Pengenalan wajah (*face recognition*) | Wajah siapa ini? | Tidak |

## 1. Menyiapkan proyek

Buat proyek dengan template **Empty Activity**, beri nama `Absensi`, dan isi package `id.belajarandroid.absensi`. Proyek contohnya ada di folder `android/absensi`.

Library yang baru:

```toml title="gradle/libs.versions.toml"
camera = "1.7.0"
mlkitFace = "16.1.7"

androidx-camera-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "camera" }
androidx-camera-compose = { group = "androidx.camera", name = "camera-compose", version.ref = "camera" }
androidx-camera-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "camera" }
mlkit-face-detection = { group = "com.google.mlkit", name = "face-detection", version.ref = "mlkitFace" }
```

Dua baris pertama masuk ke `[versions]`, sisanya ke `[libraries]`.

- **CameraX** membuka kamera, mengikuti lifecycle layar, dan mengurus perbedaan antar-HP.
- **ML Kit** menemukan wajah. Modelnya ikut di dalam APK, jadi langsung bisa dipakai tanpa mengunduh.

Setelah semua langkah di artikel ini selesai, susunan filenya seperti ini:

![Daftar file proyek Absensi di panel Android](../assets/images/proyek/studio-absensi-file.png)

## 2. Izin kamera, tanpa izin internet

```xml title="AndroidManifest.xml"
--8<-- "absensi/app/src/main/AndroidManifest.xml:5:19"
```

ML Kit diam-diam menambahkan izin internet ke aplikasi kita. `tools:node="remove"` membuangnya. Dengan begitu, gambar wajah tidak mungkin dikirim ke mana pun oleh aplikasi ini.

Baris `uses-feature` memberi tahu Google Play perangkat mana yang cocok: kamera depan wajib ada, kamera belakang tidak.

!!! tip "Periksa izin yang ditambahkan library"
    Buka `AndroidManifest.xml`, lalu pilih tab **Merged Manifest** di bawah editor. Semua izin di hasil akhirnya terlihat di sana, termasuk asalnya.

Kameranya baru diminta saat akan dipakai, dan alasannya dijelaskan lebih dulu:

```kotlin title="LayarKamera.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/LayarKamera.kt:80:110"
```

Setelah dua kali ditolak, Android tidak menampilkan dialognya lagi. Karena itu tombolnya berganti menjadi **Buka Pengaturan**. `LifecycleResumeEffect` memeriksa ulang izinnya saat pengguna kembali.

## 3. Menampilkan kamera

CameraX bekerja dengan **use case**, yaitu kegunaan kamera yang kita pilih. Kita memakai dua:

- `Preview` untuk gambar yang terlihat di layar
- `ImageAnalysis` untuk gambar yang diperiksa ML Kit

```kotlin title="KameraWajah.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/KameraWajah.kt:44:69"
```

- `STRATEGY_KEEP_ONLY_LATEST` membuang gambar lama kalau pemeriksaannya belum selesai. Tanpa ini, petunjuk di layar bisa tertinggal dari gerakan aslinya.
- `bindToLifecycle` mematikan kamera saat aplikasi ditinggalkan dan menyalakannya lagi saat kembali.
- `awaitCancellation()` menunggu sampai layarnya ditutup. Setelah itu blok `finally` melepas kamera dan ML Kit.
- `CameraXViewfinder` adalah composable yang menampilkan gambarnya.

## 4. Menemukan wajah

```kotlin title="KameraWajah.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/KameraWajah.kt:72:78"
```

`CLASSIFICATION_MODE_ALL` membuat ML Kit menghitung kemungkinan mata terbuka, dari 0 sampai 1. `enableTracking()` memberi nomor pada setiap wajah, sehingga kita tahu wajah di gambar ini sama dengan gambar sebelumnya. Nomor itu bukan identitas orang.

```kotlin title="KameraWajah.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/KameraWajah.kt:80:93"
```

!!! warning "Jangan lupa menutup gambarnya"
    CameraX baru mengirim gambar berikutnya setelah `gambar.close()` dipanggil. Kalau terlewat, pemeriksaannya berhenti di gambar pertama. `addOnCompleteListener` dijalankan saat berhasil maupun gagal, jadi aman dipakai untuk menutupnya.

Hasil ML Kit lalu diubah menjadi class kita sendiri:

```kotlin title="PemeriksaKedip.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/PemeriksaKedip.kt:5:14"
```

Ukurannya berupa pecahan, bukan piksel, supaya aturannya berlaku untuk semua kamera. Lebar `0.25` berarti wajahnya mengisi seperempat lebar gambar.

## 5. Mengenali kedipan

Satu gambar tidak cukup untuk mengetahui orang berkedip. Kita membutuhkan **urutannya**:

![Tiga wajah kartun: mata terbuka, tertutup, lalu terbuka lagi](../assets/images/proyek/absensi-kedip.svg)

```kotlin title="PemeriksaKedip.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/PemeriksaKedip.kt:35:64"
```

`langkah` mencatat sudah sampai mana urutannya. Cara seperti ini disebut *state machine*: hanya ada beberapa keadaan, dan setiap gambar bisa memindahkannya ke keadaan berikutnya.

- Batas terbuka (0,7) dan tertutup (0,3) sengaja berjauhan. Nilai di antaranya tidak mengubah apa pun, jadi mata yang setengah terbuka tidak dianggap kedipan.
- Terpejam lebih dari 1,5 detik mengulang urutannya dari awal.
- Kalau wajahnya hilang atau berganti nomor, urutannya juga diulang. Dua orang tidak bisa berbagi satu kedipan.

Sebelum itu, posisi wajahnya diperiksa dulu. Yang ditampilkan hanya satu petunjuk, yaitu yang harus diperbaiki pertama:

```kotlin title="PemeriksaKedip.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/PemeriksaKedip.kt:66:79"
```

`PemeriksaKedip` tidak mengenal CameraX, ML Kit, atau Android. Isinya Kotlin biasa, sehingga bisa diuji tanpa kamera.

## 6. Bingkai dan petunjuk

```kotlin title="LayarKamera.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/LayarKamera.kt:130:159"
```

`ClipOp.Difference` berarti "gambar di luar bentuk ini". Jadi yang digelapkan hanya bagian di luar oval.

Kamera dan petunjuknya disusun dengan `Column`, bukan ditumpuk dengan `Box`. Di versi pertama kami menumpuknya, dan saat HP diputar mendatar bagian bawah oval tertutup petunjuk.

Kamera tidak bisa berjalan di preview, jadi di sana diganti kotak abu-abu. Karena kameranya dikirim sebagai parameter, ovalnya tetap bisa diperiksa tanpa HP:

![LayarKamera.kt di mode Split: kode di kiri, oval hijau dan petunjuk Sekarang berkedip di kanan](../assets/images/proyek/studio-absensi.png)

## 7. Mencatat tanpa ganda

```kotlin title="Data.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/Data.kt:25:39"
```

Index dengan `unique = true` membuat satu karyawan hanya boleh punya satu baris per tanggal. Kalau ada kesalahan di kode kita, database tetap menolaknya.

```kotlin title="Data.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/Data.kt:92:107"
```

`@Transaction` menjadikan pemeriksaan dan penyimpanannya satu kesatuan. Hasil `false` berarti absennya sudah ada, atau orangnya pulang sebelum masuk.

```kotlin title="KameraViewModel.kt"
--8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/KameraViewModel.kt:37:53"
```

Kamera masih bisa mengirim gambar setelah kedipannya diterima. Baris pertama mengabaikannya, supaya `catat()` hanya dipanggil sekali.

??? question "Bagaimana dengan karyawan yang sudah keluar?"
    **Hapus dari daftar** hanya mengisi `aktif = 0`. Namanya hilang dari halaman awal, tetapi riwayatnya tetap ada. Kalau kamu menambahkan orang dengan nama yang sama, aplikasi menganggapnya karyawan baru.

??? question "Bagaimana dengan sif malam?"
    Belum didukung. Orang yang masuk pukul 22.00 dan pulang pukul 06.00 tercatat di dua tanggal, sehingga absen pulangnya tidak bisa dilakukan.

## 8. Menjaga data

Di Indonesia, data pribadi dilindungi **Undang-Undang Nomor 27 Tahun 2022 tentang Pelindungan Data Pribadi**. Data biometrik, termasuk data wajah, tergolong data pribadi yang bersifat spesifik. Cara paling aman adalah tidak menyimpannya sama sekali:

| Data | Disimpan? |
|---|---|
| Gambar dari kamera | Tidak, langsung dibuang setelah diperiksa |
| Letak wajah dan mata | Tidak, hanya ada di memori |
| Nama, jam masuk, dan jam pulang | Ya, di HP |

Database juga dikecualikan dari cadangan cloud:

```xml title="data_extraction_rules.xml"
--8<-- "absensi/app/src/main/res/xml/data_extraction_rules.xml"
```

File ini berlaku untuk Android 12 ke atas. Versi sebelumnya memakai `backup_rules.xml`, dengan isi yang serupa.

!!! note "Kalau dipakai sungguhan"
    Beri tahu orangnya data apa yang dicatat dan untuk apa, minta persetujuannya, dan sediakan cara absen lain bagi yang tidak bersedia memakai kamera.

## 9. Menguji

Karena `PemeriksaKedip` tidak memakai kamera, urutan gambarnya cukup ditulis di test:

```kotlin title="PemeriksaKedipTest.kt"
--8<-- "absensi/app/src/test/java/id/belajarandroid/absensi/PemeriksaKedipTest.kt:17:35"
```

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

## 10. Mencoba di HP

Kedipan harus dicoba di HP sungguhan. Cara menghubungkannya ada di [Emulator dan perangkat fisik](../persiapan/emulator-dan-perangkat-fisik.md). Mulailah dengan **Tambah karyawan**:

![Dialog Karyawan baru dengan nama Ani](../assets/images/proyek/absensi-tambah.png){ width="270" }

| Yang dicoba | Hasil yang benar | Hasil kami |
|---|---|---|
| Berkedip biasa | Jam masuk tersimpan | Berhasil |
| Cahaya redup | Tetap bisa absen | Berhasil |
| HP mendatar | Tetap bisa absen | Berhasil |
| Menatap tanpa berkedip | Tidak tersimpan | Sesuai |
| Memejamkan mata sekitar 3 detik | Tidak tersimpan | Sesuai |
| Foto wajah di depan kamera | Tidak tersimpan | Sesuai |
| Memakai kacamata | Tetap bisa absen | Belum diuji |

Kolom terakhir berasal dari satu HP, Infinix NOTE 50 Pro dengan Android 16, dan satu orang. Hasil di HP, cahaya, dan wajah lain bisa berbeda. Setelah pengujian itu, letak oval saat mendatar diperbaiki dan hanya diperiksa ulang di emulator.

!!! tip "Kedipan sulit terbaca?"
    Ubah `TERTUTUP` di `PemeriksaKedip.kt` sedikit demi sedikit, misalnya dari `0.3f` menjadi `0.4f`. Semakin longgar batasnya, semakin mudah pula aplikasinya tertipu, jadi ulangi uji fotonya.

## 11. Kalau dirilis

Versi rilis membuang dan memendekkan nama kode yang terlihat tidak dipakai. ML Kit mencari sebagian class-nya lewat nama, jadi class itu harus dipertahankan:

```text title="app/src/main/keepRules/aturan.keep"
--8<-- "absensi/app/src/main/keepRules/aturan.keep"
```

`Jenis` diberi `@Keep` dengan alasan yang sama: Navigation mencari enum itu lewat namanya. Selalu coba versi rilisnya, karena masalah seperti ini tidak terlihat di versi debug.

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| "Kamera depan tidak bisa dibuka." | Perangkatnya tidak punya kamera depan. Di emulator, atur **Front** di pengaturan kamera AVD |
| Petunjuk tidak pernah berganti | `gambar.close()` belum dipanggil |
| Selalu "Hadap lurus ke depan" | `CLASSIFICATION_MODE_ALL` belum dipasang, sehingga nilai matanya kosong |
| "Mendekat sedikit" terus tampil | Wajah mengisi kurang dari seperempat lebar gambar |
| Tombolnya menjadi **Buka Pengaturan** | Izin kamera sudah ditolak dua kali |

## Latihan

1. **Hitung lama kerja** dari jam masuk dan pulang, lalu tampilkan di Riwayat.
2. **Tandai yang terlambat**, misalnya masuk setelah pukul 08.00.
3. **Minta dua kedipan** sebelum absen diterima, lalu tambahkan unit test-nya.

??? tip "Petunjuk nomor 3"
    Tambahkan penghitung di `PemeriksaKedip`. Setelah kedipan pertama, kembalikan `langkah` ke `TERBUKA`, dan jadikan nol lagi di fungsi `ulang()`.

## Ringkasan

- Deteksi wajah menemukan wajah. Pengenalan wajah menentukan orangnya.
- CameraX memisahkan gambar untuk layar dan gambar untuk diperiksa.
- Kedipan adalah urutan: terbuka, tertutup, lalu terbuka lagi.
- Aturan yang ditulis dengan Kotlin biasa bisa diuji tanpa kamera.
- Data yang tidak disimpan tidak bisa bocor.

## Kode lengkap

Tema (`Color.kt`, `Theme.kt`, `Type.kt`) memakai bawaan template, dengan nama `AbsensiTheme`.

??? example "PemeriksaKedip.kt"
    ```kotlin title="PemeriksaKedip.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/PemeriksaKedip.kt"
    ```

??? example "KameraWajah.kt"
    ```kotlin title="KameraWajah.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/KameraWajah.kt"
    ```

??? example "KameraViewModel.kt"
    ```kotlin title="KameraViewModel.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/KameraViewModel.kt"
    ```

??? example "LayarKamera.kt"
    ```kotlin title="LayarKamera.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/LayarKamera.kt"
    ```

??? example "Data.kt"
    ```kotlin title="Data.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/Data.kt"
    ```

??? example "ModulData.kt"
    ```kotlin title="ModulData.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/ModulData.kt"
    ```

??? example "Waktu.kt"
    ```kotlin title="Waktu.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/Waktu.kt"
    ```

??? example "BerandaViewModel.kt"
    ```kotlin title="BerandaViewModel.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/BerandaViewModel.kt"
    ```

??? example "LayarBeranda.kt"
    ```kotlin title="LayarBeranda.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/LayarBeranda.kt"
    ```

??? example "RiwayatViewModel.kt"
    ```kotlin title="RiwayatViewModel.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/RiwayatViewModel.kt"
    ```

??? example "LayarRiwayat.kt"
    ```kotlin title="LayarRiwayat.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/LayarRiwayat.kt"
    ```

??? example "NavigasiAbsensi.kt"
    ```kotlin title="NavigasiAbsensi.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/NavigasiAbsensi.kt"
    ```

??? example "AplikasiAbsensi.kt"
    ```kotlin title="AplikasiAbsensi.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/AplikasiAbsensi.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "absensi/app/src/main/java/id/belajarandroid/absensi/MainActivity.kt"
    ```

??? example "PemeriksaKedipTest.kt"
    ```kotlin title="PemeriksaKedipTest.kt"
    --8<-- "absensi/app/src/test/java/id/belajarandroid/absensi/PemeriksaKedipTest.kt"
    ```

??? example "CatatTest.kt"
    ```kotlin title="CatatTest.kt"
    --8<-- "absensi/app/src/test/java/id/belajarandroid/absensi/CatatTest.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "absensi/app/src/main/AndroidManifest.xml"
    ```

??? example "data_extraction_rules.xml"
    ```xml title="data_extraction_rules.xml"
    --8<-- "absensi/app/src/main/res/xml/data_extraction_rules.xml"
    ```

??? example "backup_rules.xml"
    ```xml title="backup_rules.xml"
    --8<-- "absensi/app/src/main/res/xml/backup_rules.xml"
    ```

??? example "ic_kembali.xml"
    ```xml title="ic_kembali.xml"
    --8<-- "absensi/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "aturan.keep"
    ```text title="aturan.keep"
    --8<-- "absensi/app/src/main/keepRules/aturan.keep"
    ```

??? example "build.gradle.kts (proyek)"
    ```kotlin title="build.gradle.kts (proyek)"
    --8<-- "absensi/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "absensi/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "absensi/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/absensi`](https://github.com/topekox/materi-android/tree/main/android/absensi).

## Referensi

- [CameraX](https://developer.android.com/media/camera/camerax)
- [Menganalisis gambar dengan CameraX](https://developer.android.com/media/camera/camerax/analyze)
- [Deteksi wajah ML Kit untuk Android](https://developers.google.com/ml-kit/vision/face-detection/android)
- [UU Nomor 27 Tahun 2022 tentang Pelindungan Data Pribadi](https://peraturan.bpk.go.id/Details/229798/uu-no-27-tahun-2022)
