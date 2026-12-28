# Cloud Storage: foto di dalam kabar

Kunci motor yang ditemukan lebih mudah dikenali lewat foto. Database cocok untuk tulisan pendek, sedangkan foto disimpan di layanan khusus file: **Cloud Storage**.

=== "Memilih foto"

    ![Layar Tulis kabar dengan pratinjau foto dan tombol Ganti foto](../../assets/images/java/kabar-foto-pilih.png){ width="270" }

=== "Mengunggah"

    ![Garis kemajuan di atas layar dan tombol Kirim yang mati](../../assets/images/java/kabar-foto-kirim.png){ width="270" }

=== "Tampil di daftar"

    ![Kabar kerja bakti dengan foto di bagian atas kartunya](../../assets/images/java/kabar-foto-daftar.png){ width="270" }

**Yang akan kamu pelajari:**

- kapan data masuk ke database, dan kapan ke Cloud Storage
- memilih foto tanpa meminta izin, lalu mengecilkannya
- mengunggah dengan tanda kemajuan
- menampilkan foto yang tetap dijaga Security Rules
- menjaga foto dan kabarnya tetap cocok saat ada yang gagal

Artikel ini melanjutkan [Realtime Database](realtime-database.md).

## Perlu paket berbayar?

Cloud Storage di server asli membutuhkan paket **Blaze**, yang mewajibkan akun penagihan (diperiksa Desember 2026). Kita tetap di paket gratis dan memakai **emulator Firebase**. Kodenya sama persis; hanya alamat servernya yang berbeda.

Perbandingan lengkap paket dan risikonya ada di [Cloud Storage di Bab 6](../../api-firebase/cloud-storage.md#tiga-pilihan-untuk-memakainya).

| | Realtime Database | Cloud Storage |
|---|---|---|
| Isi | Teks, angka, benar/salah | File: foto, suara, PDF |
| Bentuk | Pohon JSON | Folder dan file |
| Perubahan dikirim otomatis | Ya | Tidak, file harus diambil |
| Di Kabar RT | Judul, isi, dan tanda "punya foto" | Fotonya |

## 1. Rules untuk file

```javascript title="storage.rules"
--8<-- "kabar-rt-foto-java/storage.rules"
```

Foto disimpan di `foto/<uid pemilik>/<id kabar>.jpg`. Dari alamatnya saja, rules sudah tahu siapa pemiliknya:

- Siapa pun yang sudah masuk boleh **melihat**.
- Hanya pemiliknya yang boleh mengunggah dan menghapus.
- Ukurannya harus di bawah 1 MB, dan jenisnya JPEG.

Di database, kabar mendapat satu isian baru yang boleh dikosongkan:

```json title="database.rules.json"
"foto": { ".validate": "newData.isBoolean()" },
```

Yang disimpan hanya `true` atau `false`, bukan alamat foto. Alamatnya bisa disusun dari `uid` dan `id`. Kalau aplikasi menerima alamat bebas, orang iseng bisa mengarahkannya ke gambar di situs mana pun.

Tambahkan Storage di `firebase.json`, lalu jalankan ulang emulator Firebase dengan perintah yang sama seperti sebelumnya:

```json title="firebase.json"
--8<-- "kabar-rt-foto-java/firebase.json"
```

Sekarang ada tiga terowongan:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb reverse tcp:9099 tcp:9099
    ~/Library/Android/sdk/platform-tools/adb reverse tcp:9000 tcp:9000
    ~/Library/Android/sdk/platform-tools/adb reverse tcp:9199 tcp:9199
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9099 tcp:9099
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9000 tcp:9000
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9199 tcp:9199
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb reverse tcp:9099 tcp:9099
    ~/Android/Sdk/platform-tools/adb reverse tcp:9000 tcp:9000
    ~/Android/Sdk/platform-tools/adb reverse tcp:9199 tcp:9199
    ```

## 2. Memasang library

```toml title="gradle/libs.versions.toml"
[versions]
firebaseUi = "9.0.0"
glide = "5.0.10"

[libraries]
firebase-storage = { group = "com.google.firebase", name = "firebase-storage" }
firebase-ui-storage = { group = "com.firebaseui", name = "firebase-ui-storage", version.ref = "firebaseUi" }
glide = { group = "com.github.bumptech.glide", name = "glide", version.ref = "glide" }
glide-compiler = { group = "com.github.bumptech.glide", name = "compiler", version.ref = "glide" }
```

```kotlin title="app/build.gradle.kts"
implementation(libs.firebase.storage)
implementation(libs.firebase.ui.storage)
implementation(libs.glide)
annotationProcessor(libs.glide.compiler)
```

Glide sudah kita kenal di [10.6.4](../rest-api/gambar-dari-internet.md). `firebase-ui-storage` adalah jembatan antara Glide dan Cloud Storage. FirebaseUI punya nomor versi sendiri, tidak mengikuti BoM.

![Panel Android berisi file foto Kabar RT](../../assets/images/java/studio-kabar-rt-foto-java-file.png)

## 3. Memilih foto

**Photo picker** adalah pemilih foto bawaan Android. Aplikasi hanya menerima foto yang dipilih, sehingga **tidak perlu izin** membaca galeri:

```java title="TulisActivity.java"
--8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/TulisActivity.java:25:31"
```

`launch` dengan `ImageOnly` membukanya tanpa menampilkan video. Alamat fotonya disimpan di ViewModel, jadi tidak hilang saat layar diputar.

![activity_tulis.xml dengan tempat foto di mode Split](../../assets/images/java/studio-kabar-rt-foto-java.png)

### Mengecilkannya dulu

Foto kamera bisa berukuran beberapa MB. Rules kita menolaknya, dan pengguna juga rugi kuota. `PengecilFotoAndroid` memperkecil sisi terpanjangnya menjadi 1080 piksel:

```java title="PengecilFotoAndroid.java"
--8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/PengecilFotoAndroid.java:60:73"
```

- `ImageDecoder` mengecilkan gambar **saat dibaca**, jadi foto besar tidak memenuhi memori. Untuk Android 8.1 ke bawah ada `bacaLama` di [Kode lengkap](#kode-lengkap).
- Hasilnya disimpan sebagai JPEG berkualitas 80 dari 100. Gambar uji kami menyusut dari 60 KB menjadi 26 KB; foto sungguhan akan lebih besar dari itu.

Berbeda dengan fungsi Firebase, pekerjaan ini **harus** kita pindahkan sendiri dari main thread:

```java title="PengecilFotoAndroid.java"
--8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/PengecilFotoAndroid.java:34:40"
```

## 4. Mengunggah

```java title="FirebaseFotoRepository.java"
--8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseFotoRepository.java:29:40"
```

| Bagian | Tugasnya |
|---|---|
| `child(...)` di `alamat` | Menunjuk file. Belum ada yang dikirim |
| `StorageMetadata` | Memberi tahu jenis filenya. Tanpa ini, rules menolaknya |
| `putBytes` | Mengunggah. File di alamat yang sama ditimpa |
| `addOnProgressListener` | Dipanggil berkali-kali selama mengunggah |

Bawaannya, unggahan terus dicoba sampai 10 menit saat internet mati. Kita memendekkannya menjadi 10 detik:

```java title="FirebaseFotoRepository.java"
--8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseFotoRepository.java:16:22"
```

### Foto dulu, baru kabarnya

Satu kiriman sekarang terdiri dari dua pekerjaan di dua tempat, dan salah satunya bisa gagal. Urutannya menentukan apa yang terlihat oleh warga lain:

```mermaid
flowchart LR
    A[Kecilkan foto] --> B[Unggah foto] --> C[Simpan kabar] --> D[Muncul di HP lain]
    B -.->|Gagal| X[Belum ada yang terlihat]
```

Kalau kabarnya disimpan lebih dulu, tetangga akan melihat kabar dengan foto yang belum ada. Dengan urutan ini, kegagalan di tengah tidak terlihat oleh siapa pun.

```java title="TulisViewModel.java"
--8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/TulisViewModel.java:98:115"
```

`sudahDiunggah` mengingat foto yang sudah sampai. Kalau hanya kabarnya yang gagal, foto yang sama tidak diunggah dua kali.

??? question "Bagaimana kalau fotonya sampai, tetapi kabarnya tidak pernah dikirim?"
    Fotonya tertinggal di server tanpa pemilik kabar. Tidak ada yang terganggu, tetapi memakan tempat. Aplikasi besar membersihkannya secara berkala dari server.

## 5. Menampilkan foto

Kita ingin foto diambil **lewat Security Rules**, bukan lewat tautan yang bisa disebarkan ke siapa saja. `FirebaseImageLoader` mengajari Glide caranya:

```java title="KabarGlideModule.java"
--8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/KabarGlideModule.java:17:26"
```

Setelah itu, Glide menerima alamat Cloud Storage seperti menerima URL biasa:

```java title="KabarAdapter.java"
--8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/KabarAdapter.java:62:69"
```

Glide menyimpan hasilnya di HP, jadi foto yang sama tidak diunduh ulang saat digulir. `clear` membuang gambar lama ketika barisnya dipakai ulang untuk kabar tanpa foto.

??? question "Tutorial lain memakai getDownloadUrl()"
    Fungsi itu menghasilkan tautan `https` panjang. Siapa pun yang memegang tautannya bisa membuka fotonya **tanpa masuk**, dan rules tidak diperiksa lagi. Cara itu cocok untuk gambar yang memang umum.

## 6. Menghapus

Urutannya sama dengan mengirim: foto dulu, baru kabarnya.

```java title="KabarViewModel.java"
--8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/KabarViewModel.java:58:71"
```

Kalau fotonya gagal dihapus, kabarnya masih ada dan pengguna bisa mencoba lagi. Kalau urutannya dibalik, foto yang tertinggal tidak bisa dihapus lagi dari aplikasi.

Ada satu kemungkinan lagi: fotonya terhapus, lalu internet putus sebelum kabarnya ikut terhapus. Saat dicoba lagi, fotonya sudah tidak ada. Karena itu, "file tidak ditemukan" dianggap berhasil:

```java title="FirebaseFotoRepository.java"
--8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseFotoRepository.java:49:52"
```

## 7. Mencobanya

1. Jalankan emulator Firebase dan ketiga `adb reverse`, lalu klik **Run**. Data emulator sudah kosong, jadi daftar lagi.
2. Emulator Android biasanya belum punya foto. **Seret file gambar** dari komputermu ke layarnya.
3. Tulis kabar, ketuk **Pilih foto**, lalu **Kirim**.
4. Buka `http://127.0.0.1:4000/storage`. Pilih bucket sesuai nama proyekmu di menu kiri atas, lalu buka folder `foto`.
5. Putuskan server foto saja: jalankan `adb reverse --remove tcp:9199` (dengan path lengkap `adb` seperti di atas), lalu tutup dan buka lagi aplikasinya. Coba kirim kabar berfoto. Setelah beberapa detik muncul pesan gagal, dan tulisanmu tidak hilang. Pasang lagi terowongannya, lalu ketuk **Kirim** sekali lagi.

Rules-nya juga kami serang tanpa lewat aplikasi:

| Percobaan | Hasil |
|---|---|
| Mengunggah ke folder sendiri | Diterima |
| Mengunggah tanpa masuk, atau ke folder orang lain | Ditolak |
| File 1 MB, file PNG, atau alamat lain | Ditolak |
| Melihat foto warga lain | Diterima |
| Melihat foto tanpa masuk | Ditolak |
| Menghapus foto orang lain | Ditolak |

Unit test-nya memastikan urutannya, dengan repository dan pengecil foto buatan:

```java title="TulisViewModelTest.java"
--8<-- "kabar-rt-foto-java/app/src/test/java/id/belajarandroid/kabarrt/TulisViewModelTest.java:78:89"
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

!!! note "Memakai server asli"
    Bagian ini belum kami jalankan, karena proyek contoh kami tetap di paket Spark. Menurut dokumentasi Firebase, langkahnya: pindah ke Blaze dan pasang pengingat anggaran, buat bucket di menu **Storage**, pasang `storage.rules`, unduh ulang `google-services.json`, lalu jalankan versi rilis. Pasang juga `database.rules.json` yang sudah memuat isian `foto`.

## Kalau ada masalah

??? question "Foto selalu gagal diunggah"
    Periksa `adb reverse` untuk port 9199, dan pastikan `storage` ada di `firebase.json`. Kalau aplikasinya memakai server asli di paket Spark, kegagalan ini wajar karena bucket-nya tidak ada.

??? question "Glide tidak mengenali StorageReference"
    Pesannya `Failed to find any ModelLoaders registered for model class: class com.google.firebase.storage.StorageReference`. `KabarGlideModule` belum ada, atau `annotationProcessor(libs.glide.compiler)` belum ditulis.

??? question "Folder Storage di halaman emulator kosong"
    Halamannya menampilkan bucket `demo-kabar-rt`, sedangkan aplikasi memakai nama bucket dari `google-services.json`. Ganti pilihannya di menu kiri atas.

## Latihan

1. Apa yang terjadi kalau `setContentType("image/jpeg")` dihapus?
2. Tampilkan foto ukuran penuh saat diketuk. Bagian mana yang bisa dipakai ulang?

??? success "Jawaban nomor 1"
    Rules menolak unggahannya, karena jenis filenya bukan `image/jpeg`. Muncul "Foto gagal diunggah".

??? success "Jawaban nomor 2"
    Buat Activity baru berisi satu `ImageView` dengan `scaleType="fitCenter"`. Kirim `uid` dan `id` lewat Intent, lalu muat dengan `Layanan.foto().alamat(uid, id)`. Glide memakai simpanan yang sama kalau fotonya sudah diunduh.

## Ringkasan

- Foto disimpan di Cloud Storage, dan database cukup menyimpan tandanya.
- Alamat file yang memuat `uid` membuat rules-nya sederhana.
- Kecilkan foto di latar belakang sebelum mengunggah.
- Unggah foto sebelum menyimpan kabar, dan hapus foto sebelum menghapus kabar.
- `FirebaseImageLoader` memuat foto lewat Security Rules.

Berikutnya, pengurus RT mengirim pengumuman dengan [Push notification](push-notification.md).

## Kode lengkap

??? example "FotoRepository.java"
    ```java title="FotoRepository.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/FotoRepository.java"
    ```

??? example "FirebaseFotoRepository.java"
    ```java title="FirebaseFotoRepository.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseFotoRepository.java"
    ```

??? example "PengecilFoto.java"
    ```java title="PengecilFoto.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/PengecilFoto.java"
    ```

??? example "PengecilFotoAndroid.java"
    ```java title="PengecilFotoAndroid.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/PengecilFotoAndroid.java"
    ```

??? example "KabarGlideModule.java"
    ```java title="KabarGlideModule.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/KabarGlideModule.java"
    ```

??? example "Kabar.java"
    ```java title="Kabar.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/Kabar.java"
    ```

??? example "KeadaanKabar.java"
    ```java title="KeadaanKabar.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/KeadaanKabar.java"
    ```

??? example "KabarRepository.java"
    ```java title="KabarRepository.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/KabarRepository.java"
    ```

??? example "FirebaseKabarRepository.java"
    ```java title="FirebaseKabarRepository.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseKabarRepository.java"
    ```

??? example "KabarLiveData.java"
    ```java title="KabarLiveData.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/KabarLiveData.java"
    ```

??? example "TersambungLiveData.java"
    ```java title="TersambungLiveData.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/TersambungLiveData.java"
    ```

??? example "BatasWaktu.java"
    ```java title="BatasWaktu.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/BatasWaktu.java"
    ```

??? example "KabarViewModel.java"
    ```java title="KabarViewModel.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/KabarViewModel.java"
    ```

??? example "KabarAdapter.java"
    ```java title="KabarAdapter.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/KabarAdapter.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java"
    ```

??? example "TulisViewModel.java"
    ```java title="TulisViewModel.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/TulisViewModel.java"
    ```

??? example "TulisActivity.java"
    ```java title="TulisActivity.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/TulisActivity.java"
    ```

??? example "Selesai.java"
    ```java title="Selesai.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/Selesai.java"
    ```

??? example "Pengguna.java"
    ```java title="Pengguna.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/Pengguna.java"
    ```

??? example "AkunRepository.java"
    ```java title="AkunRepository.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/AkunRepository.java"
    ```

??? example "FirebaseAkunRepository.java"
    ```java title="FirebaseAkunRepository.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseAkunRepository.java"
    ```

??? example "PesanAkun.java"
    ```java title="PesanAkun.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/PesanAkun.java"
    ```

??? example "KesalahanIsian.java"
    ```java title="KesalahanIsian.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/KesalahanIsian.java"
    ```

??? example "MasukViewModel.java"
    ```java title="MasukViewModel.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/MasukViewModel.java"
    ```

??? example "MasukActivity.java"
    ```java title="MasukActivity.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/MasukActivity.java"
    ```

??? example "Layanan.java"
    ```java title="Layanan.java"
    --8<-- "kabar-rt-foto-java/app/src/main/java/id/belajarandroid/kabarrt/Layanan.java"
    ```

??? example "FotoRepositoryPalsu.java"
    ```java title="FotoRepositoryPalsu.java"
    --8<-- "kabar-rt-foto-java/app/src/test/java/id/belajarandroid/kabarrt/FotoRepositoryPalsu.java"
    ```

??? example "AkunRepositoryPalsu.java"
    ```java title="AkunRepositoryPalsu.java"
    --8<-- "kabar-rt-foto-java/app/src/test/java/id/belajarandroid/kabarrt/AkunRepositoryPalsu.java"
    ```

??? example "KabarRepositoryPalsu.java"
    ```java title="KabarRepositoryPalsu.java"
    --8<-- "kabar-rt-foto-java/app/src/test/java/id/belajarandroid/kabarrt/KabarRepositoryPalsu.java"
    ```

??? example "KabarViewModelTest.java"
    ```java title="KabarViewModelTest.java"
    --8<-- "kabar-rt-foto-java/app/src/test/java/id/belajarandroid/kabarrt/KabarViewModelTest.java"
    ```

??? example "TulisViewModelTest.java"
    ```java title="TulisViewModelTest.java"
    --8<-- "kabar-rt-foto-java/app/src/test/java/id/belajarandroid/kabarrt/TulisViewModelTest.java"
    ```

??? example "MasukViewModelTest.java"
    ```java title="MasukViewModelTest.java"
    --8<-- "kabar-rt-foto-java/app/src/test/java/id/belajarandroid/kabarrt/MasukViewModelTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_kabar.xml"
    ```xml title="layout/baris_kabar.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/res/layout/baris_kabar.xml"
    ```

??? example "layout/activity_tulis.xml"
    ```xml title="layout/activity_tulis.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/res/layout/activity_tulis.xml"
    ```

??? example "layout/activity_masuk.xml"
    ```xml title="layout/activity_masuk.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/res/layout/activity_masuk.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/res/values/strings.xml"
    ```

??? example "drawable/ic_tambah.xml"
    ```xml title="drawable/ic_tambah.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "drawable/ic_hapus.xml"
    ```xml title="drawable/ic_hapus.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/res/drawable/ic_hapus.xml"
    ```

??? example "drawable/ic_kembali.xml"
    ```xml title="drawable/ic_kembali.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "drawable/ic_foto_gagal.xml"
    ```xml title="drawable/ic_foto_gagal.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/res/drawable/ic_foto_gagal.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kabar-rt-foto-java/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "kabar-rt-foto-java/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kabar-rt-foto-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kabar-rt-foto-java/gradle/libs.versions.toml"
    ```

??? example "gradle.properties"
    ```properties title="gradle.properties"
    --8<-- "kabar-rt-foto-java/gradle.properties"
    ```

??? example "app/src/debug/AndroidManifest.xml"
    ```xml title="app/src/debug/AndroidManifest.xml"
    --8<-- "kabar-rt-foto-java/app/src/debug/AndroidManifest.xml"
    ```

??? example "app/src/debug/res/xml/izin_emulator.xml"
    ```xml title="app/src/debug/res/xml/izin_emulator.xml"
    --8<-- "kabar-rt-foto-java/app/src/debug/res/xml/izin_emulator.xml"
    ```

??? example "firebase.json"
    ```json title="firebase.json"
    --8<-- "kabar-rt-foto-java/firebase.json"
    ```

??? example "database.rules.json"
    ```json title="database.rules.json"
    --8<-- "kabar-rt-foto-java/database.rules.json"
    ```

??? example "storage.rules"
    ```javascript title="storage.rules"
    --8<-- "kabar-rt-foto-java/storage.rules"
    ```

Kode lengkap juga ada di folder [`android/kabar-rt-foto-java`](https://github.com/topekox/materi-android/tree/main/android/kabar-rt-foto-java).


## Referensi

- [Mengunggah file di Android](https://firebase.google.com/docs/storage/android/upload-files)
- [Mengunduh file dan FirebaseUI](https://firebase.google.com/docs/storage/android/download-files)
- [Security Rules untuk Cloud Storage](https://firebase.google.com/docs/storage/security)
- [Photo picker](https://developer.android.com/training/data-storage/shared/photopicker)
- [Perbandingan paket Firebase](https://firebase.google.com/pricing)
