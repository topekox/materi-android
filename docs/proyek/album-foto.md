# Album Foto

Kita membuat album foto pribadi: foto dipilih dari galeri atau diambil dengan kamera, diberi keterangan, ditandai favorit, dan dibagikan. Semuanya tersimpan di HP, tanpa internet dan tanpa biaya.

=== "Album"

    ![Tujuh foto dalam kisi tiga kolom, satu di antaranya bertanda hati](../assets/images/proyek/album-daftar.png){ width="270" }

=== "Memilih"

    ![Pemilih foto Android dengan enam foto tercentang](../assets/images/proyek/album-pemilih.png){ width="270" }

=== "Menyalin"

    ![Bilah kemajuan bertuliskan Menyalin foto 3 dari 7](../assets/images/proyek/album-salin.png){ width="270" }

=== "Melihat"

    ![Foto gunung satu layar penuh dengan keterangan Gunung di pagi hari](../assets/images/proyek/album-lihat.png){ width="270" }

=== "Gelap"

    ![Album dengan tema gelap](../assets/images/proyek/album-gelap.png){ width="270" }

=== "Mendatar"

    ![Album dengan HP mendatar, tujuh foto dalam satu baris](../assets/images/proyek/album-datar.png){ width="572" }

**Yang akan kamu pelajari:**

- memilih banyak foto dan memakai kamera **tanpa meminta izin apa pun**
- menyimpan foto sebagai file, dan keterangannya di Room
- menjaga file dan database tetap cocok, termasuk saat hapus diurungkan
- menampilkan foto dengan Coil, dan membagikannya dengan `FileProvider`

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Menyimpan keterangan foto | [Entity, DAO, dan Database](../data-lokal/entity-dao-database.md) |
| Repository, Hilt, dan pola dua layar | [Aplikasi Catatan](../data-lokal/proyek-catatan.md) |
| Kisi foto | [Daftar](../compose/daftar-lazy.md) |
| Izin | [Izin aplikasi](../dasar-android/izin-aplikasi.md) |
| Membuka aplikasi lain | [Intent](../dasar-android/intent.md) |

!!! note "Kenapa tidak di cloud?"
    Firebase Cloud Storage membutuhkan paket berbayar (Blaze), jadi versi ini sengaja menyimpan foto di HP supaya semua orang bisa mengikutinya. Cara kerja penyimpanan cloud dibahas di [Cloud Storage](../api-firebase/cloud-storage.md).

## Rancangan

```mermaid
flowchart TD
    A[Galeri] -->|alamat foto| C[AlbumViewModel]
    B[Kamera] -->|alamat foto| C
    C --> D[AlbumRepository]
    D --> E[BerkasFoto]
    D --> F[(Room)]
    E --> G[Folder files/foto]
```

Fotonya **tidak** dimasukkan ke database. Room hanya menyimpan keterangannya, sedangkan gambarnya menjadi file biasa. Database dirancang untuk data kecil; baris yang berisi gambar beberapa megabyte bisa gagal dibaca.

Karena datanya ada di dua tempat, keduanya bisa tidak cocok. Aturannya:

| Kejadian | Urutan |
|---|---|
| Menambah | File dulu, baru catatan |
| Menghapus | Catatan dulu, file belakangan |

Dengan urutan ini, kalau aplikasi tertutup di tengah jalan, yang paling buruk hanyalah file yang tidak tercatat. File seperti itu tidak terlihat pengguna, dan dibersihkan saat aplikasi dibuka lagi. Kebalikannya, catatan tanpa file, akan tampil sebagai foto rusak.

## 1. Menyiapkan proyek

Buat proyek **Empty Activity** bernama `Album Foto` dengan package `id.belajarandroid.album`. Library-nya sama dengan [Aplikasi Catatan](../data-lokal/proyek-catatan.md), kecuali DataStore yang tidak dipakai, ditambah **Coil** untuk membaca dan menampilkan gambar.

```toml title="gradle/libs.versions.toml"
[versions]
coil = "3.3.0"

[libraries]
coil-compose = { group = "io.coil-kt.coil3", name = "coil-compose", version.ref = "coil" }
```

```kotlin title="app/build.gradle.kts"
implementation(libs.coil.compose)
```

!!! warning "Jangan asal memakai Coil terbaru"
    Coil 3.4 ke atas dibuat dengan Kotlin yang lebih baru daripada Kotlin 2.2.10 di proyek ini. Naikkan Kotlin dulu kalau ingin memakainya.

![Panel Android memperlihatkan file proyek Album Foto](../assets/images/proyek/studio-album-foto-file.png)

## 2. Data

```kotlin title="Foto.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/Foto.kt:7:17"
```

`id` adalah teks acak yang juga menjadi nama filenya, misalnya `8fcc5daf….jpg`. Kita tidak memakai nama asli foto, karena dua foto dari sumber berbeda bisa bernama sama.

`deskripsi` dibacakan oleh TalkBack. Keterangan yang ditulis pengguna otomatis berguna juga bagi orang yang tidak bisa melihat layarnya.

```kotlin title="FotoDao.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/FotoDao.kt:8:27"
```

`favorit = NOT favorit` membalik nilainya langsung di database, jadi kita tidak perlu membaca nilai lamanya dulu.

## 3. Menyalin foto

Pemilih foto hanya memberi **alamat** (`Uri`), misalnya `content://media/…`. Alamat itu seperti kunci pinjaman: secara bawaan hanya berlaku sementara, dan fotonya bisa saja dihapus dari galeri. Karena itu fotonya langsung disalin ke folder milik aplikasi.

```kotlin title="BerkasFoto.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/BerkasFoto.kt:28:61"
```

Coil bukan hanya untuk menampilkan gambar. Di sini ia dipakai untuk tiga pekerjaan:

- **Mengecilkan.** Foto kamera bisa 4000 piksel lebih. Sisi terpanjangnya dibatasi 2048 piksel, cukup tajam untuk layar HP. Foto kecil dibiarkan.
- **Meluruskan.** Banyak kamera menyimpan foto tegak sebagai gambar mendatar disertai catatan "putar 90 derajat". Coil membaca catatan itu.
- **Menolak file rusak.** Hasilnya bukan `SuccessResult`, jadi `simpan` mengembalikan `false`.

Karena gambarnya ditulis ulang, data tambahan di dalam foto, termasuk **lokasi pengambilan**, tidak ikut tersimpan. Ini menguntungkan saat fotonya dibagikan.

!!! warning "Ini salinan, bukan cadangan"
    Salinannya lebih kecil dari foto asli. Jangan sarankan pengguna menghapus foto aslinya dari galeri.

### Di mana filenya?

```kotlin title="BerkasFoto.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/BerkasFoto.kt:63:65"
```

`filesDir` adalah folder pribadi aplikasi. Aplikasi lain tidak bisa membukanya, galeri tidak menampilkannya, dan isinya ikut terhapus saat aplikasi dicopot.

## 4. Repository

```kotlin title="AlbumRepository.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/AlbumRepository.kt:26:57"
```

`hapus` tidak menyentuh filenya, supaya tombol **Urungkan** cukup mengembalikan catatannya. File baru dibuang oleh `bersihkan`, yang menghapus semua file tanpa catatan.

Ada satu bahaya: di tengah `tambah`, filenya sudah ada tetapi catatannya belum. Kalau `bersihkan` berjalan tepat saat itu, foto baru ikut terhapus. `Mutex` mencegahnya. Bayangkan satu kunci untuk satu ruangan: siapa pun yang datang belakangan harus menunggu kuncinya dikembalikan.

`bersihkan` dipanggil di tiga tempat: setelah pesan **Foto dihapus** hilang, setelah hapus diurungkan, dan setiap kali aplikasi dibuka.

## 5. Memilih dari galeri

Android punya pemilih foto bawaan. Aplikasi hanya menerima foto yang dipilih, sehingga tidak perlu izin membaca seluruh galeri.

```kotlin title="LayarAlbum.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/LayarAlbum.kt:70:74"
```

Angka di `PickMultipleVisualMedia` adalah jumlah foto terbanyak sekali pilih. Kalau pengguna menekan Kembali, daftarnya kosong dan `tambah` tidak melakukan apa-apa.

```kotlin title="AlbumViewModel.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/AlbumViewModel.kt:44:57"
```

Fotonya disalin satu per satu, bukan bersamaan, supaya memori tidak penuh oleh banyak gambar besar. Satu foto yang gagal tidak menghentikan yang lain; jumlahnya dilaporkan di akhir.

Penyalinan berjalan di `viewModelScope`, jadi tidak terputus saat HP diputar.

## 6. Mengambil dengan kamera

Kita tidak membuat kamera sendiri, cukup meminjam aplikasi kamera yang sudah ada:

![Aplikasi kamera emulator menunggu persetujuan foto](../assets/images/proyek/album-kamera.png){ width="270" }

```kotlin title="LayarAlbum.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/LayarAlbum.kt:75:80"
```

`TakePicture` meminta kita menyediakan alamat file tujuan. Kamera adalah aplikasi lain dan tidak boleh membuka folder kita, jadi alamatnya dibuat oleh `FileProvider`:

```kotlin title="Kamera.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/Kamera.kt:11:16"
```

`FileProvider` mengubah alamat file pribadi menjadi alamat `content://` yang bisa dipinjamkan ke satu aplikasi. Folder yang boleh dipinjamkan harus didaftarkan:

```xml title="res/xml/jalur_berkas.xml"
--8<-- "album-foto/app/src/main/res/xml/jalur_berkas.xml:2:11"
```

```xml title="AndroidManifest.xml"
--8<-- "album-foto/app/src/main/AndroidManifest.xml:28:36"
```

Hasil kamera ditaruh di `cacheDir`, disalin ke album lewat jalur yang sama dengan foto galeri, lalu dihapus.

!!! warning "Jangan menambahkan izin CAMERA"
    Aplikasi ini hanya meminjam aplikasi kamera, jadi tidak perlu izin. Kalau `android.permission.CAMERA` ditulis di manifest tetapi belum disetujui pengguna, membuka kamera dengan cara ini malah gagal dengan `SecurityException`.

??? question "Kenapa nama filenya tetap, bukan disimpan di variabel?"
    Aplikasi kamera memakai banyak memori, jadi Android bisa mematikan aplikasi kita selagi kamera terbuka. Variabel biasa ikut hilang. Dengan nama yang tetap, hasilnya selalu bisa ditemukan lagi. Kami mencobanya: prosesnya dimatikan saat kamera terbuka, dan fotonya tetap masuk ke album.

## 7. Menampilkan album

```kotlin title="LayarAlbum.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/LayarAlbum.kt:250:277"
```

`AsyncImage` membaca file di latar belakang, memperkecilnya sesuai ukuran kotak, dan mengingat hasilnya. Guliran tetap lancar walaupun fotonya banyak. `ContentScale.Crop` memenuhi kotak dengan memotong tepinya.

Kisinya memakai `GridCells.Adaptive(minSize = 110.dp)`: tiga kolom saat HP tegak, tujuh saat mendatar.

### Preview tanpa foto

Di preview tidak ada file foto, jadi kisinya akan kosong. Coil menyediakan penggantinya:

```kotlin title="PratinjauGambar.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/PratinjauGambar.kt:19:28"
```

![LayarAlbum.kt dan preview-nya di Android Studio, dengan foto diganti kotak berwarna](../assets/images/proyek/studio-album-foto.png)

## 8. Melihat satu foto

`HorizontalPager` membuat foto bisa digeser ke kiri dan kanan:

```kotlin title="LayarLihat.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/LayarLihat.kt:72:75"
```

`initialPage` menentukan foto pertama yang tampil. Nilainya hanya dibaca sekali, jadi `LayarLihat` menunggu datanya selesai dibaca sebelum membuat pager. `coerceIn` menjaga supaya nomor halaman tidak melewati daftar saat jumlah fotonya berkurang.

=== "Keterangan"

    ![Dialog Keterangan foto berisi Gunung di pagi hari](../assets/images/proyek/album-keterangan.png){ width="270" }

=== "Setelah dihapus"

    ![Pesan Foto dihapus dengan tombol Urungkan](../assets/images/proyek/album-hapus.png){ width="270" }

=== "Favorit"

    ![Album yang hanya menampilkan dua foto favorit](../assets/images/proyek/album-favorit.png){ width="270" }

Kedua layar memakai satu `AlbumViewModel` yang sama. Itu sebabnya pesan **Foto dihapus** bisa muncul di layar album, padahal tombol hapusnya ada di layar lihat.

## 9. Membagikan

```kotlin title="Kamera.kt"
--8<-- "album-foto/app/src/main/java/id/belajarandroid/album/Kamera.kt:18:28"
```

`FLAG_GRANT_READ_URI_PERMISSION` memberi izin baca untuk **satu foto ini** kepada aplikasi yang dipilih. Foto lain tetap tertutup.

Awalnya kami tidak mengisi `clipData`. Fotonya tetap terkirim, tetapi lembar bagikan tidak menampilkan gambarnya, dan Logcat berisi `Permission Denial`. Setelah diisi, pratinjaunya muncul:

![Lembar bagikan Android menampilkan pratinjau foto senja](../assets/images/proyek/album-bagikan.png){ width="270" }

## 10. Cadangan otomatis

Android bisa mencadangkan data aplikasi ke akun Google pengguna, tetapi hanya sampai 25 MB. Album foto cepat melewatinya. Karena itu foto dan databasenya dikecualikan **bersama-sama**; kalau hanya fotonya, pengguna akan mendapat daftar berisi foto rusak setelah memulihkan data.

```xml title="res/xml/data_extraction_rules.xml"
--8<-- "album-foto/app/src/main/res/xml/data_extraction_rules.xml:2:13"
```

Bagian `device-transfer` sengaja tidak ditulis, jadi pindah langsung ke HP baru tetap boleh membawa semuanya.

!!! note "Belum kami uji"
    Pencadangan dan pindah HP di atas mengikuti dokumentasi Android, belum dicoba di HP sungguhan.

## 11. Mencoba di emulator

Emulator baru tidak punya foto. Seret beberapa file gambar dari komputer ke jendela emulator, lalu buka aplikasi **Files** untuk memastikan fotonya masuk. Kameranya menampilkan gambar tiruan.

Yang kami coba:

| Percobaan | Hasil |
|---|---|
| Memilih tujuh file, satu di antaranya bukan gambar | Enam masuk, muncul "1 foto tidak bisa ditambahkan" |
| Foto asli dihapus dari galeri | Foto di album tetap ada |
| Hapus, lalu **Urungkan** | Foto kembali, lengkap dengan tanda favoritnya |
| Hapus, lalu tunggu pesannya hilang | Filenya ikut terhapus |
| Batal di aplikasi kamera | Album tidak berubah |
| Aplikasi dimatikan sistem saat kamera terbuka | Foto tetap masuk |
| Versi rilis | Memilih, kamera, bagikan, dan urungkan berjalan |

## 12. Menguji

Bagian yang paling mudah salah adalah file dan database yang tidak cocok. `BerkasFotoPalsu` menggantikan folder foto, jadi ujinya berjalan tanpa emulator:

```kotlin title="AlbumRepositoryTest.kt"
--8<-- "album-foto/app/src/test/java/id/belajarandroid/album/AlbumRepositoryTest.kt:48:60"
```

`tahan` membuat penyalinan berhenti tepat di saat berbahaya: file sudah ada, catatan belum. Lalu `bersihkan` dipanggil. Tanpa `Mutex`, test ini gagal.

Pembacaan gambar diuji di emulator dengan foto sungguhan yang dibuat oleh test itu sendiri:

```kotlin title="BerkasFotoTest.kt"
--8<-- "album-foto/app/src/androidTest/java/id/belajarandroid/album/BerkasFotoTest.kt:37:57"
```

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

Di Windows, tulis `gradlew.bat`. Perintah kedua membutuhkan emulator yang menyala, dan mencopot aplikasinya setelah selesai, jadi isi albumnya ikut hilang.

## Masalah yang sering muncul

??? question "Foto tampil miring"
    Itu terjadi kalau gambarnya dibaca dengan `BitmapFactory`, yang mengabaikan catatan putaran dari kamera. Pakai Coil seperti di `BerkasFoto.kt`.

??? question "`IllegalArgumentException: Failed to find configured root`"
    Folder filenya belum terdaftar di `jalur_berkas.xml`. `files-path` untuk `filesDir`, dan `cache-path` untuk `cacheDir`.

??? question "Preview hanya menampilkan kotak kosong"
    Bungkus dengan `PratinjauGambar { … }`.

??? question "`Software rendering doesn't support hardware bitmaps`, atau pikselnya tidak bisa dibaca"
    Tambahkan `allowHardware(false)`. Secara bawaan Coil menaruh gambar di memori kartu grafis, yang cepat ditampilkan tetapi tidak bisa dibaca pikselnya.

## Latihan

1. Tampilkan jumlah foto di judul, misalnya "Album Foto (7)".
2. Saat dibuka dari **Favorit**, layar lihat masih bisa digeser ke semua foto. Buat supaya hanya foto favorit yang bisa digeser. Pikirkan: apa yang terjadi kalau tanda hatinya dilepas di sana?
3. Tambahkan pencarian berdasarkan keterangan.
4. Tambahkan beberapa album, misalnya Liburan dan Keluarga. Petunjuk: lihat relasi dan migrasi di [Entity, DAO, dan Database](../data-lokal/entity-dao-database.md).

## Ringkasan

- Pemilih foto dan aplikasi kamera bisa dipakai tanpa izin.
- Alamat dari pemilih foto bersifat sementara, jadi salin fotonya.
- Gambar disimpan sebagai file, keterangannya di Room.
- Tambah: file dulu. Hapus: catatan dulu. Sisanya dibersihkan belakangan.
- `FileProvider` meminjamkan satu file ke aplikasi lain tanpa membuka foldernya.

## Kode lengkap

Kode lengkap juga ada di folder [`android/album-foto`](https://github.com/topekox/materi-android/tree/main/android/album-foto).

??? example "Foto.kt"
    ```kotlin title="Foto.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/Foto.kt"
    ```

??? example "FotoDao.kt"
    ```kotlin title="FotoDao.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/FotoDao.kt"
    ```

??? example "FotoDatabase.kt"
    ```kotlin title="FotoDatabase.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/FotoDatabase.kt"
    ```

??? example "BerkasFoto.kt"
    ```kotlin title="BerkasFoto.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/BerkasFoto.kt"
    ```

??? example "AlbumRepository.kt"
    ```kotlin title="AlbumRepository.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/AlbumRepository.kt"
    ```

??? example "Jam.kt"
    ```kotlin title="Jam.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/Jam.kt"
    ```

??? example "ModulData.kt"
    ```kotlin title="ModulData.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/ModulData.kt"
    ```

??? example "AplikasiAlbum.kt"
    ```kotlin title="AplikasiAlbum.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/AplikasiAlbum.kt"
    ```

??? example "AlbumViewModel.kt"
    ```kotlin title="AlbumViewModel.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/AlbumViewModel.kt"
    ```

??? example "Kamera.kt"
    ```kotlin title="Kamera.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/Kamera.kt"
    ```

??? example "LayarAlbum.kt"
    ```kotlin title="LayarAlbum.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/LayarAlbum.kt"
    ```

??? example "PratinjauGambar.kt"
    ```kotlin title="PratinjauGambar.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/PratinjauGambar.kt"
    ```

??? example "LayarLihat.kt"
    ```kotlin title="LayarLihat.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/LayarLihat.kt"
    ```

??? example "NavigasiAlbum.kt"
    ```kotlin title="NavigasiAlbum.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/NavigasiAlbum.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "album-foto/app/src/main/java/id/belajarandroid/album/MainActivity.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "album-foto/app/src/main/AndroidManifest.xml"
    ```

??? example "res/values/strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "album-foto/app/src/main/res/values/strings.xml"
    ```

??? example "res/xml/jalur_berkas.xml"
    ```xml title="res/xml/jalur_berkas.xml"
    --8<-- "album-foto/app/src/main/res/xml/jalur_berkas.xml"
    ```

??? example "res/xml/data_extraction_rules.xml"
    ```xml title="res/xml/data_extraction_rules.xml"
    --8<-- "album-foto/app/src/main/res/xml/data_extraction_rules.xml"
    ```

??? example "res/xml/backup_rules.xml"
    ```xml title="res/xml/backup_rules.xml"
    --8<-- "album-foto/app/src/main/res/xml/backup_rules.xml"
    ```

??? example "res/drawable/ic_bagikan.xml"
    ```xml title="res/drawable/ic_bagikan.xml"
    --8<-- "album-foto/app/src/main/res/drawable/ic_bagikan.xml"
    ```

??? example "res/drawable/ic_favorit.xml"
    ```xml title="res/drawable/ic_favorit.xml"
    --8<-- "album-foto/app/src/main/res/drawable/ic_favorit.xml"
    ```

??? example "res/drawable/ic_favorit_garis.xml"
    ```xml title="res/drawable/ic_favorit_garis.xml"
    --8<-- "album-foto/app/src/main/res/drawable/ic_favorit_garis.xml"
    ```

??? example "res/drawable/ic_foto_rusak.xml"
    ```xml title="res/drawable/ic_foto_rusak.xml"
    --8<-- "album-foto/app/src/main/res/drawable/ic_foto_rusak.xml"
    ```

??? example "res/drawable/ic_kembali.xml"
    ```xml title="res/drawable/ic_kembali.xml"
    --8<-- "album-foto/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "res/drawable/ic_sampah.xml"
    ```xml title="res/drawable/ic_sampah.xml"
    --8<-- "album-foto/app/src/main/res/drawable/ic_sampah.xml"
    ```

??? example "res/drawable/ic_tambah.xml"
    ```xml title="res/drawable/ic_tambah.xml"
    --8<-- "album-foto/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "res/drawable/ic_ubah.xml"
    ```xml title="res/drawable/ic_ubah.xml"
    --8<-- "album-foto/app/src/main/res/drawable/ic_ubah.xml"
    ```

??? example "AturanMain.kt"
    ```kotlin title="AturanMain.kt"
    --8<-- "album-foto/app/src/test/java/id/belajarandroid/album/AturanMain.kt"
    ```

??? example "Palsu.kt"
    ```kotlin title="Palsu.kt"
    --8<-- "album-foto/app/src/test/java/id/belajarandroid/album/Palsu.kt"
    ```

??? example "AlbumRepositoryTest.kt"
    ```kotlin title="AlbumRepositoryTest.kt"
    --8<-- "album-foto/app/src/test/java/id/belajarandroid/album/AlbumRepositoryTest.kt"
    ```

??? example "AlbumViewModelTest.kt"
    ```kotlin title="AlbumViewModelTest.kt"
    --8<-- "album-foto/app/src/test/java/id/belajarandroid/album/AlbumViewModelTest.kt"
    ```

??? example "BerkasFotoTest.kt (androidTest)"
    ```kotlin title="BerkasFotoTest.kt (androidTest)"
    --8<-- "album-foto/app/src/androidTest/java/id/belajarandroid/album/BerkasFotoTest.kt"
    ```

??? example "ModulUji.kt (androidTest)"
    ```kotlin title="ModulUji.kt (androidTest)"
    --8<-- "album-foto/app/src/androidTest/java/id/belajarandroid/album/ModulUji.kt"
    ```

??? example "PenjalanTest.kt (androidTest)"
    ```kotlin title="PenjalanTest.kt (androidTest)"
    --8<-- "album-foto/app/src/androidTest/java/id/belajarandroid/album/PenjalanTest.kt"
    ```

??? example "build.gradle.kts (paling luar)"
    ```kotlin title="build.gradle.kts (paling luar)"
    --8<-- "album-foto/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "album-foto/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "album-foto/gradle/libs.versions.toml"
    ```

## Referensi

- [Photo picker](https://developer.android.com/training/data-storage/shared/photo-picker)
- [Memakai aplikasi kamera](https://developer.android.com/media/camera/camera-intents)
- [Menyiapkan berbagi file](https://developer.android.com/training/secure-file-sharing/setup-sharing)
- [Mengirim data ke aplikasi lain](https://developer.android.com/training/sharing/send)
- [Pencadangan otomatis](https://developer.android.com/identity/data/autobackup)
- [Dokumentasi Coil](https://coil-kt.github.io/coil/)
