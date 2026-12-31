# Absensi: Mengenali Wajah

Di [artikel sebelumnya](absensi.md), aplikasi menemukan wajah tetapi tidak tahu itu wajah siapa. Sekarang kita menambahkan bagian yang kurang: karyawan mendaftarkan wajahnya, lalu aplikasi mengenalinya saat absen.

=== "Hari ini"

    ![Tombol Absen dengan wajah di atas tiga kartu karyawan](../assets/images/proyek/absensi-wajah-beranda.png){ width="270" }

=== "Persetujuan"

    ![Penjelasan data yang disimpan, dengan tombol setuju dan tidak setuju](../assets/images/proyek/absensi-wajah-setuju.png){ width="270" }

=== "Kamera"

    ![Bingkai oval di atas gambar kamera](../assets/images/proyek/absensi-wajah-kamera.png){ width="270" }

=== "Riwayat"

    ![Riwayat dengan keterangan wajah atau pilih nama](../assets/images/proyek/absensi-wajah-riwayat.png){ width="270" }

=== "Gelap"

    ![Halaman awal dengan tema gelap](../assets/images/proyek/absensi-wajah-gelap.png){ width="270" }

Layar di atas diambil dari emulator. Gambar kameranya tiruan, dan data absennya kami isi langsung ke database.

**Yang akan kamu pelajari:**

- menjalankan model pengenal wajah di HP, tanpa internet
- membandingkan dua wajah dengan angka
- memilih batas, dan kapan aplikasi harus menjawab "Tidak dikenali"
- mengenkripsi data dengan Android Keystore
- meminta persetujuan dan menyediakan cara menghapus data

!!! danger "Contoh belajar, bukan untuk penggajian"
    - Pengenalan wajah **bisa salah**. Orang bisa tidak dikenali, atau dikenali sebagai orang lain.
    - **Video** orang yang sedang berkedip kemungkinan besar tetap lolos.
    - Jamnya masih diambil dari HP.
    - Data wajah termasuk data pribadi yang bersifat spesifik menurut **UU Nomor 27 Tahun 2022 tentang Pelindungan Data Pribadi**. Jangan mendaftarkan wajah orang tanpa persetujuannya.

## Cara kerjanya

![Wajah ditemukan, diluruskan, diubah menjadi angka, lalu dibandingkan dengan Ani dan Budi](../assets/images/proyek/absensi-wajah-alur.svg)

1. **ML Kit** menemukan wajah, mata, dan ujung mulut.
2. Wajahnya dipotong dan diputar supaya tegak.
3. **Model** mengubahnya menjadi 128 angka. Kita menyebutnya *ciri*; istilah umumnya *embedding*.
4. Angka itu dibandingkan dengan milik setiap karyawan.

Model dilatih supaya dua foto orang yang sama menghasilkan angka yang mirip, dan orang yang berbeda menghasilkan angka yang jauh. Jadi aplikasi tidak perlu dilatih ulang setiap kali ada karyawan baru.

## 1. Menyiapkan proyek

Proyeknya lanjutan dari `android/absensi`, dan hasilnya ada di `android/absensi-wajah`. Package-nya sama, jadi aplikasi ini bisa dipasang di atas versi sebelumnya tanpa kehilangan data.

Satu library ditambahkan, yaitu ONNX Runtime. ONNX adalah format file model, dan library ini yang menjalankannya.

```toml title="gradle/libs.versions.toml"
onnxruntime = "1.32.0"

onnxruntime-android = { group = "com.microsoft.onnxruntime", name = "onnxruntime-android", version.ref = "onnxruntime" }
```

Baris pertama masuk ke `[versions]`, baris kedua ke `[libraries]`.

### Mengunduh model

Modelnya bernama **SFace**, dari [OpenCV Zoo](https://github.com/opencv/opencv_zoo/tree/main/models/face_recognition_sface). Ukurannya 9,9 MB dan tidak ikut di repo blog ini. Jalankan dari folder proyek:

=== "macOS"

    ```bash
    mkdir -p app/src/main/assets
    curl -L -o app/src/main/assets/face_recognition_sface_2021dec_int8.onnx https://github.com/opencv/opencv_zoo/raw/main/models/face_recognition_sface/face_recognition_sface_2021dec_int8.onnx
    shasum -a 256 app/src/main/assets/face_recognition_sface_2021dec_int8.onnx
    ```

=== "Windows"

    ```powershell
    New-Item -ItemType Directory -Force app\src\main\assets
    curl.exe -L -o app\src\main\assets\face_recognition_sface_2021dec_int8.onnx https://github.com/opencv/opencv_zoo/raw/main/models/face_recognition_sface/face_recognition_sface_2021dec_int8.onnx
    Get-FileHash app\src\main\assets\face_recognition_sface_2021dec_int8.onnx
    ```

=== "Linux"

    ```bash
    mkdir -p app/src/main/assets
    curl -L -o app/src/main/assets/face_recognition_sface_2021dec_int8.onnx https://github.com/opencv/opencv_zoo/raw/main/models/face_recognition_sface/face_recognition_sface_2021dec_int8.onnx
    sha256sum app/src/main/assets/face_recognition_sface_2021dec_int8.onnx
    ```

Perintah terakhir memeriksa apakah filenya utuh. Hasilnya harus:

```text
2b0e941e6f16cc048c20aee0c8e31f569118f65d702914540f7bfdc14048d78a
```

!!! warning "Asal data latihnya belum jelas"
    File modelnya berlisensi Apache 2.0. Namun, foto siapa yang dipakai untuk melatihnya, dan apakah boleh dipakai untuk usaha, masih [ditanyakan di GitHub OpenCV Zoo](https://github.com/opencv/opencv_zoo/issues/313) dan belum terjawab tuntas (dicek 30 Desember 2026). Untuk belajar tidak masalah, tetapi periksa lagi sebelum dipakai sungguhan.

Supaya tidak bingung kalau modelnya lupa diunduh, build dihentikan dengan pesan yang jelas:

```kotlin title="app/build.gradle.kts"
--8<-- "absensi-wajah/app/build.gradle.kts:73:79"
```

ONNX Runtime membawa kode untuk setiap jenis prosesor. `abiFilters` membatasinya menjadi dua, yaitu untuk HP masa kini dan emulator di komputer Intel:

```kotlin title="app/build.gradle.kts"
--8<-- "absensi-wajah/app/build.gradle.kts:22:23"
```

Meski begitu, ukuran APK-nya masih lebih dari 100 MB.

Setelah semua langkah selesai, susunan filenya seperti ini:

![Daftar file proyek Absensi di panel Android](../assets/images/proyek/studio-absensi-wajah-file.png)

## 2. Meluruskan wajah

Model mengharapkan mata dan mulut selalu berada di tempat yang sama. Karena itu ML Kit diminta mencari titik-titiknya juga:

```kotlin title="KameraWajah.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/KameraWajah.kt:86:93"
```

`pelurus()` menghitung putaran, ukuran, dan geseran yang paling pas untuk memindahkan empat titik itu ke letak yang diharapkan:

```kotlin title="PengenalWajah.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/PengenalWajah.kt:19:23"
```

```kotlin title="PengenalWajah.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/PengenalWajah.kt:54:62"
```

Hasilnya gambar 112 x 112 piksel yang hanya berisi wajah. Isi `pelurus()` ada di `Pencocok.kt`. Kamu tidak perlu menghafal rumusnya.

## 3. Mengubah wajah menjadi angka

```kotlin title="PengenalWajah.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/PengenalWajah.kt:25:52"
```

- `by lazy` memuat model saat pertama kali dipakai, bukan saat aplikasi dibuka.
- `p shr geser and 0xFF` mengambil satu warna dari sebuah piksel. Model meminta semua nilai merah dulu, lalu hijau, lalu biru.
- `use { }` menutup objeknya setelah selesai. Memorinya berada di luar jangkauan Kotlin, jadi tidak dibersihkan otomatis dengan segera.
- `normal()` membuat panjang deretan angkanya menjadi 1, supaya mudah dibandingkan.

Semuanya berjalan di thread kamera, sehingga layar tidak tersendat:

```kotlin title="KameraWajah.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/KameraWajah.kt:62:67"
```

## 4. Membandingkan

```kotlin title="Pencocok.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/Pencocok.kt:23:28"
```

Setiap angka dikalikan dengan pasangannya, lalu dijumlahkan. Cara ini disebut *cosine similarity*. Hasilnya mendekati 1 kalau sangat mirip, dan sekitar 0 kalau tidak mirip.

```kotlin title="Pencocok.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/Pencocok.kt:5:21"
```

Ada dua syarat sebelum sebuah nama disebut:

1. Kemiripannya paling sedikit 0,5.
2. Selisihnya dengan orang kedua paling sedikit 0,1. Kalau dua orang hampir sama miripnya, lebih baik tidak menebak.

Angka 0,5 berasal dari uji kecil di satu HP dengan dua orang:

| Yang dibandingkan | Kemiripan |
|---|---|
| Orang yang sama: hadap lurus, menoleh, redup, dan sepanjang lengan | 0,67 sampai 0,99 |
| Orang yang berbeda | 0,02 sampai 0,06 |

!!! warning "Ukur sendiri batasnya"
    Dua orang terlalu sedikit untuk memastikan batas ini aman, terutama untuk saudara kandung atau orang kembar. Menurunkan batas membuat orang lebih mudah dikenali, tetapi juga lebih mudah tertukar.

Satu gambar bisa buram. Karena itu ciri dari beberapa gambar dirata-rata: 10 gambar saat mendaftar dan 5 saat absen. Kalau wajahnya berganti di tengah jalan, hitungannya diulang:

```kotlin title="PengumpulCiri.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/PengumpulCiri.kt:3:15"
```

## 5. Meminta persetujuan

Kamera pendaftaran baru terbuka setelah orangnya menekan setuju. Halamannya menjawab empat hal: data apa yang dibuat, disimpan di mana, cara menghapusnya, dan pilihan kalau tidak setuju.

```kotlin title="LayarDaftarWajah.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/LayarDaftarWajah.kt:59:66"
```

Waktu persetujuannya ikut disimpan bersama datanya. Orang yang menolak tetap bisa absen lewat **Pilih nama untuk masuk**, dengan pemeriksaan kedip seperti sebelumnya.

Sebelum disimpan, wajah barunya dibandingkan dengan karyawan lain. Tanpa pemeriksaan ini, satu orang bisa mendaftar dengan dua nama:

```kotlin title="DaftarWajahViewModel.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/DaftarWajahViewModel.kt:57:69"
```

## 6. Menyimpan dengan enkripsi

Kata sandi yang bocor bisa diganti, wajah tidak. Jadi deretan angkanya dienkripsi sebelum masuk ke database:

```kotlin title="Brankas.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/Brankas.kt:17:34"
```

Kuncinya dibuat dan disimpan oleh **Android Keystore**. Aplikasi hanya bisa meminta Keystore memakai kunci itu, tidak bisa membaca isinya. Kalau file database disalin ke HP lain, angkanya tidak bisa dibuka.

- **IV** adalah angka acak yang berbeda di setiap enkripsi, supaya data yang sama tidak menghasilkan sandi yang sama. IV tidak rahasia, jadi disimpan di depan sandinya.
- **GCM** juga mendeteksi perubahan. Kalau sandinya diutak-atik, `doFinal()` melempar exception.

Kalau kuncinya hilang, data lamanya tidak bisa dibuka lagi. `WajahRepository` melewati data seperti itu, sehingga orangnya cukup mendaftar ulang.

### Memperbarui database

Ada satu tabel baru dan dua kolom baru. Room bisa menulis migrasinya sendiri, asalkan `schemas/1.json` dari versi sebelumnya masih ada:

```kotlin title="Data.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/Data.kt:162:169"
```

Kolom `caraMasuk` tidak boleh kosong, jadi baris lama membutuhkan isi. `defaultValue = "NAMA"` memberikannya:

```kotlin title="Data.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/Data.kt:42:44"
```

## 7. Absen dengan wajah

Ada tiga tahap: berkedip, mengumpulkan ciri, lalu mencari namanya.

```kotlin title="AbsenWajahViewModel.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/AbsenWajahViewModel.kt:41:67"
```

- Model baru dijalankan **setelah** kedipan. Kalau dijalankan di setiap gambar, pemeriksaannya melambat dan kedipan singkat bisa terlewat.
- Nomor wajahnya harus sama dengan yang tadi berkedip. Tanpa ini, Ani bisa berkedip lalu menyodorkan foto Budi.

Setelah itu aplikasi bertanya dulu, tidak langsung mencatat:

![LayarAbsenWajah.kt di mode Split: preview pertanyaan Apakah kamu Ani dan pesan Tidak dikenali](../assets/images/proyek/studio-absensi-wajah.png)

**Bukan saya** mengulang dari awal. Kalau tidak dikenali, orangnya bisa mencoba lagi atau memilih nama. Riwayat mencatat cara yang dipakai, sehingga absen dengan memilih nama bisa diperiksa.

## 8. Menghapus data wajah

![Dialog Ubah karyawan dengan pilihan Hapus data wajah](../assets/images/proyek/absensi-wajah-ubah.png){ width="270" }

**Hapus data wajah** menghapus barisnya dari database, bukan menyembunyikannya. Jam absennya tetap ada. **Hapus dari daftar** juga menghapus data wajahnya:

```kotlin title="Data.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/Data.kt:119:124"
```

## 9. Mematikan pengirim data

Halaman persetujuan menjanjikan tidak ada yang dikirim ke internet. Janji itu harus diperiksa sampai ke library-nya.

ONNX Runtime versi Android ternyata mengirim data pemakaian ke Microsoft secara bawaan (*telemetry*). Menurut dokumentasinya, isinya catatan kejadian dan identitas perangkat untuk memperbaiki produk. Kami menemukannya di Logcat, karena bagian itu menyala saat aplikasi dibuka.

Izin internet sudah dibuang sejak artikel sebelumnya, jadi datanya tidak bisa terkirim. Kita tetap mematikannya, supaya aman walaupun suatu hari aplikasinya butuh internet:

```xml title="AndroidManifest.xml"
--8<-- "absensi-wajah/app/src/main/AndroidManifest.xml:41:45"
```

```kotlin title="AplikasiAbsensi.kt"
--8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/AplikasiAbsensi.kt:7:14"
```

Yang pertama membuang bagian yang menyala sendiri. Yang kedua adalah cara resmi dari dokumentasinya.

## 10. Menguji

Perbandingan wajah adalah Kotlin biasa, jadi bisa diuji tanpa kamera dan tanpa wajah siapa pun. Tiga angka sudah cukup untuk mewakili 128 angka:

```kotlin title="PencocokTest.kt"
--8<-- "absensi-wajah/app/src/test/java/id/belajarandroid/absensi/PencocokTest.kt:9:26"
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

## 11. Mencoba di HP

| Yang dicoba | Hasil yang benar | Hasil kami |
|---|---|---|
| Mendaftar, lalu absen | Namanya benar | Berhasil |
| Orang lain yang tidak terdaftar | Tidak dikenali | Tidak dikenali |
| Orang lain di cahaya redup | Tidak dikenali | Tidak dikenali |
| Orang terdaftar di cahaya redup | Namanya benar, atau tidak dikenali | Namanya benar |
| Aplikasi ditutup lalu dibuka lagi | Tetap dikenali | Berhasil |
| Data wajah dihapus | Tidak dikenali lagi | Tidak dikenali lagi |

## 12. Kalau dirilis

Versi rilis kami awalnya berhasil di-build, tetapi langsung berhenti begitu modelnya dijalankan:

```text
java.lang.ClassNotFoundException: ai.onnxruntime.TensorInfo
```

ONNX Runtime sebagian besar ditulis dengan C++, dan kode itu mencari class Java lewat namanya. R8 tidak melihatnya, sehingga class-nya dibuang. Dua baris terakhir ini mempertahankannya:

```text title="app/src/main/keepRules/aturan.keep"
--8<-- "absensi-wajah/app/src/main/keepRules/aturan.keep"
```

Unit test dan build tidak menangkap masalah ini. Jalankan selalu versi rilisnya, sampai ke layar yang memakai library barunya.

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| "Unduh dulu face_recognition_sface..." saat build | Modelnya belum ada di `app/src/main/assets` |
| Aplikasi berhenti saat absen, hanya di versi rilis | Aturan `ai.onnxruntime` belum ada di `aturan.keep` |
| Tombol **Absen dengan wajah** tidak ada | Belum ada karyawan yang mendaftarkan wajah |
| "Tahan sebentar" tidak selesai-selesai | Mata atau mulut tidak terlihat jelas. Tambah cahaya dan lepas masker |
| "Wajah ini terlalu mirip dengan karyawan lain" | Wajahnya sudah terdaftar dengan nama lain |

## Latihan

1. **Tampilkan tanggal persetujuan** di dialog Ubah karyawan.
2. **Batasi percobaan**: setelah tiga kali tidak dikenali, langsung arahkan ke pilih nama.
3. **Hapus otomatis** data wajah yang sudah setahun, lalu minta persetujuan baru.

??? tip "Petunjuk nomor 3"
    Kolom `disetujui` berisi waktu dalam milidetik. Tambahkan fungsi `@Query("DELETE FROM wajah WHERE disetujui < :batas")` di `AbsensiDao`, lalu panggil saat halaman awal dibuka.

## Ringkasan

- Model mengubah wajah menjadi angka, dan kemiripan angka itulah yang dibandingkan.
- "Tidak dikenali" adalah jawaban yang sah, dan lebih baik daripada salah orang.
- Persetujuan, pilihan lain, dan cara menghapus adalah bagian dari fiturnya.
- Data yang tidak bisa diganti harus dienkripsi.
- Periksa apa yang dikirim library, bukan hanya kode sendiri.

## Kode lengkap

File yang tidak ada di sini sama dengan [artikel sebelumnya](absensi.md#kode-lengkap).

??? example "PengenalWajah.kt"
    ```kotlin title="PengenalWajah.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/PengenalWajah.kt"
    ```

??? example "Pencocok.kt"
    ```kotlin title="Pencocok.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/Pencocok.kt"
    ```

??? example "PengumpulCiri.kt"
    ```kotlin title="PengumpulCiri.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/PengumpulCiri.kt"
    ```

??? example "Brankas.kt"
    ```kotlin title="Brankas.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/Brankas.kt"
    ```

??? example "WajahRepository.kt"
    ```kotlin title="WajahRepository.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/WajahRepository.kt"
    ```

??? example "Data.kt"
    ```kotlin title="Data.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/Data.kt"
    ```

??? example "AbsenWajahViewModel.kt"
    ```kotlin title="AbsenWajahViewModel.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/AbsenWajahViewModel.kt"
    ```

??? example "LayarAbsenWajah.kt"
    ```kotlin title="LayarAbsenWajah.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/LayarAbsenWajah.kt"
    ```

??? example "DaftarWajahViewModel.kt"
    ```kotlin title="DaftarWajahViewModel.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/DaftarWajahViewModel.kt"
    ```

??? example "LayarDaftarWajah.kt"
    ```kotlin title="LayarDaftarWajah.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/LayarDaftarWajah.kt"
    ```

??? example "KameraWajah.kt"
    ```kotlin title="KameraWajah.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/KameraWajah.kt"
    ```

??? example "PemeriksaKedip.kt"
    ```kotlin title="PemeriksaKedip.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/PemeriksaKedip.kt"
    ```

??? example "LayarKamera.kt"
    ```kotlin title="LayarKamera.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/LayarKamera.kt"
    ```

??? example "KameraViewModel.kt"
    ```kotlin title="KameraViewModel.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/KameraViewModel.kt"
    ```

??? example "BerandaViewModel.kt"
    ```kotlin title="BerandaViewModel.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/BerandaViewModel.kt"
    ```

??? example "LayarBeranda.kt"
    ```kotlin title="LayarBeranda.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/LayarBeranda.kt"
    ```

??? example "LayarRiwayat.kt"
    ```kotlin title="LayarRiwayat.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/LayarRiwayat.kt"
    ```

??? example "NavigasiAbsensi.kt"
    ```kotlin title="NavigasiAbsensi.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/NavigasiAbsensi.kt"
    ```

??? example "AplikasiAbsensi.kt"
    ```kotlin title="AplikasiAbsensi.kt"
    --8<-- "absensi-wajah/app/src/main/java/id/belajarandroid/absensi/AplikasiAbsensi.kt"
    ```

??? example "PencocokTest.kt"
    ```kotlin title="PencocokTest.kt"
    --8<-- "absensi-wajah/app/src/test/java/id/belajarandroid/absensi/PencocokTest.kt"
    ```

??? example "CatatTest.kt"
    ```kotlin title="CatatTest.kt"
    --8<-- "absensi-wajah/app/src/test/java/id/belajarandroid/absensi/CatatTest.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "absensi-wajah/app/src/main/AndroidManifest.xml"
    ```

??? example "aturan.keep"
    ```text title="aturan.keep"
    --8<-- "absensi-wajah/app/src/main/keepRules/aturan.keep"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "absensi-wajah/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "absensi-wajah/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/absensi-wajah`](https://github.com/topekox/materi-android/tree/main/android/absensi-wajah), tanpa file modelnya.

## Referensi

- [SFace di OpenCV Zoo](https://github.com/opencv/opencv_zoo/tree/main/models/face_recognition_sface)
- [SFace: Sigmoid-Constrained Hypersphere Loss for Robust Face Recognition](https://arxiv.org/abs/2205.12010)
- [ONNX Runtime untuk Android](https://onnxruntime.ai/docs/build/android.html)
- [Privasi ONNX Runtime](https://github.com/microsoft/onnxruntime/blob/main/docs/Privacy.md)
- [Android Keystore](https://developer.android.com/privacy-and-security/keystore)
- [UU Nomor 27 Tahun 2022 tentang Pelindungan Data Pribadi](https://peraturan.bpk.go.id/Details/229798/uu-no-27-tahun-2022)
