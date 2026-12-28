# Menyimpan file

Tulisan panjang lebih cocok disimpan sebagai file. Di sini kita membuat jurnal yang tersimpan otomatis, dan salinannya bisa disimpan ke folder pilihan pengguna:

=== "Jurnal"

    ![Aplikasi Jurnal berisi dua baris tulisan, dengan pesan Salinan tersimpan](../../assets/images/java/jurnal.png){ width="270" }

=== "Memilih folder"

    ![Layar pemilih folder Downloads dengan nama file jurnal.txt dan tombol SAVE](../../assets/images/java/jurnal-simpan.png){ width="270" }

**Yang akan kamu pelajari:**

- folder yang tersedia untuk aplikasi
- menulis file tanpa risiko rusak di tengah jalan
- menyimpan otomatis di latar belakang
- menyimpan dan membuka file pilihan pengguna, tanpa izin apa pun

## Di mana file disimpan?

| Tempat | Cara mendapatkannya | Siapa yang bisa membuka | Kapan hilang |
|---|---|---|---|
| Internal | `getFilesDir()` | Hanya aplikasi ini | Aplikasi dicopot |
| Cache | `getCacheDir()` | Hanya aplikasi ini | Kapan saja, kalau penyimpanan penuh |
| Folder pilihan pengguna | Pemilih file | Pengguna dan aplikasi lain | Pengguna menghapusnya |

Jurnalnya disimpan di internal, sedangkan salinannya di folder pilihan pengguna. Keduanya **tidak membutuhkan izin** di manifest.

## Menyiapkan proyek

Buat proyek **Empty Views Activity** bernama `Jurnal` dengan package `id.belajarandroid.jurnal`. Aktifkan View Binding, lalu tambahkan `lifecycle-viewmodel` dan `lifecycle-livedata` seperti di [ViewModel dan LiveData](../arsitektur/viewmodel-dan-livedata.md).

![Daftar file proyek Jurnal di panel Android](../../assets/images/java/studio-jurnal-java-file.png)

Layarnya hanya satu `EditText` besar dengan menu di kanan atas:

![activity_main.xml proyek Jurnal di mode Split](../../assets/images/java/studio-jurnal-java.png)

## Membaca dan menulis

Cara yang paling jelas adalah menimpa file lama langsung dengan `FileOutputStream`. Masalahnya, kalau aplikasi mati di tengah penulisan, isi lama sudah hilang dan isi baru belum lengkap.

`AtomicFile` dari AndroidX menghindarinya dengan menulis ke file sementara dulu:

```java title="FileJurnal.java"
--8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/FileJurnal.java:34:44"
```

- `finishWrite` mengganti file lama dengan yang baru.
- `failWrite` membuang yang baru, sehingga isi lama tetap ada.

Membacanya:

```java title="FileJurnal.java"
--8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/FileJurnal.java:25:32"
```

`try (...)` menutup file secara otomatis, juga kalau terjadi error. File yang belum ada bukan kesalahan: itu berarti jurnalnya masih kosong.

```java title="FileJurnal.java"
--8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/FileJurnal.java:46:57"
```

Dua hal yang sering terlewat:

- Sebutkan `UTF_8` saat menulis dan membaca, supaya huruf seperti é dan emoji tetap benar.
- Batasi ukurannya. Pengguna bisa saja memilih file ratusan megabyte.

## Bekerja di latar belakang

Membaca file tidak boleh dilakukan di [main thread](../arsitektur/thread-dan-handler.md), jadi tugasnya ada di ViewModel:

```java title="JurnalViewModel.java"
--8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/JurnalViewModel.java:23:24"
```

Thread-nya hanya satu dan dipakai bersama. Kalau layar ditutup lalu langsung dibuka lagi, pembacaannya mengantre di belakang penyimpanan, sehingga tidak mungkin membaca isi lama.

```java title="JurnalViewModel.java"
--8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/JurnalViewModel.java:86:95"
```

Semua pekerjaan file lewat method ini. Kalau gagal, pengguna mendapat pesan, dan rinciannya ada di Logcat.

## Menyimpan otomatis

```java title="MainActivity.java"
--8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/MainActivity.java:52:59"
```

`onStop` dipanggil saat pengguna menekan Home, pindah aplikasi, atau menutup layar. `isi()` masih null selama file belum selesai dibaca. Tanpa pemeriksaan itu, kolom yang masih kosong bisa menimpa jurnal.

## Menyimpan ke folder pilihan pengguna

Android menyediakan layar pemilih file. Kita cukup memintanya lewat Activity Result API:

```java title="MainActivity.java"
--8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/MainActivity.java:26:27"
```

```java
pembuatFile.launch("jurnal.txt"); // nama yang diusulkan
```

Setelah pengguna memilih, kita menerima **Uri**, yaitu alamat file itu. Jangan mengubahnya menjadi `File`, karena bisa jadi file-nya ada di Google Drive. Buka lewat `ContentResolver`:

```java title="JurnalViewModel.java"
--8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/JurnalViewModel.java:60:70"
```

`"wt"` berarti tulis dan kosongkan dulu. Dengan `"w"` saja, sisa isi lama bisa tertinggal di belakang kalau tulisan barunya lebih pendek.

Membuka file caranya sama, memakai `OpenDocument`:

```java title="JurnalViewModel.java"
--8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/JurnalViewModel.java:72:84"
```

Karena isi jurnal akan diganti, aplikasi bertanya dulu sebelum membuka pemilihnya.

## Percobaan

| Langkah | Hasil |
|---|---|
| Tulis sesuatu, tekan Home, tutup aplikasinya, buka lagi | Tulisannya tetap ada |
| **Simpan salinan**, pilih Downloads | Muncul "Salinan tersimpan" |
| **Buka file**, pilih file teks lain | Isinya menggantikan jurnal |
| **Buka file** dengan file lebih dari 200 KB | "File tidak bisa dibuka", dan jurnal tetap utuh |
| Tekan kembali di pemilih file | Tidak terjadi apa-apa |

Pengujian `FileJurnal` tidak membutuhkan emulator, karena folder-nya diberikan lewat konstruktor:

```java title="FileJurnalTest.java"
--8<-- "jurnal-java/app/src/test/java/id/belajarandroid/jurnal/FileJurnalTest.java:38:43"
```

## Kalau ada masalah

- **`NetworkOnMainThreadException` atau layar tersendat:** `ContentResolver` dipanggil di main thread. File dari Drive diambil lewat internet.
- **`SecurityException` saat membuka Uri lama:** izin untuk Uri hanya berlaku sementara. Kalau perlu disimpan, panggil `takePersistableUriPermission`.
- **`EACCES (Permission denied)`:** jangan menulis langsung ke `/sdcard`. Pakai pemilih file.

!!! tip "Gambar dan video"
    Untuk memilih foto, pakai pemilih foto (`PickVisualMedia`). Untuk menaruh foto di Galeri, pakai `MediaStore`.

## Latihan

1. Tampilkan jumlah kata di bawah judul.
2. Simpan satu file untuk setiap hari, misalnya `2026-12-28.txt`.

??? success "Petunjuk"
    1. Pakai `binding.bilahAtas.setSubtitle(...)` dari `addTextChangedListener`. Untuk teks kosong, jumlahnya nol, bukan satu.
    2. Tambahkan parameter nama ke `FileJurnal`. Daftar file-nya bisa dibaca dengan `getFilesDir().listFiles()`.

## Ringkasan

- `getFilesDir()` untuk data milik aplikasi, dan `getCacheDir()` untuk yang boleh hilang.
- `AtomicFile` mencegah file rusak saat penulisan terputus.
- Pemilih file memberi akses ke satu file tanpa izin tambahan.
- Selalu baca dan tulis di latar belakang.

Berikutnya: [Dasar SQLite](dasar-sqlite.md).

## Kode lengkap

??? example "FileJurnal.java"
    ```java title="FileJurnal.java"
    --8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/FileJurnal.java"
    ```

??? example "JurnalViewModel.java"
    ```java title="JurnalViewModel.java"
    --8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/JurnalViewModel.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "jurnal-java/app/src/main/java/id/belajarandroid/jurnal/MainActivity.java"
    ```

??? example "FileJurnalTest.java"
    ```java title="FileJurnalTest.java"
    --8<-- "jurnal-java/app/src/test/java/id/belajarandroid/jurnal/FileJurnalTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "jurnal-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "jurnal-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "jurnal-java/app/src/main/res/values/strings.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "jurnal-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "jurnal-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/jurnal-java`](https://github.com/topekox/materi-android/tree/main/android/jurnal-java).

## Referensi

- [Data and file storage overview](https://developer.android.com/training/data-storage)
- [Access app-specific files](https://developer.android.com/training/data-storage/app-specific)
- [Access documents and other files](https://developer.android.com/training/data-storage/shared/documents-files)
- [AtomicFile](https://developer.android.com/reference/androidx/core/util/AtomicFile)
