# Menyimpan data API untuk dipakai offline

Saat server tidak bisa dihubungi, aplikasi Kebun yang baru dibuka hanya menampilkan pesan. Padahal daftar tanaman jarang berubah. Sekarang data terakhir disimpan di Room, sehingga tetap bisa dibaca tanpa internet.

=== "Terhubung"

    ![Daftar tanaman dengan keterangan waktu diperbarui](../../assets/images/java/kebun-diperbarui.png){ width="270" }

=== "Server mati"

    ![Daftar tetap tampil dengan keterangan bahwa datanya lama](../../assets/images/java/kebun-offline.png){ width="270" }

**Yang akan kamu pelajari:**

- menjadikan Room satu-satunya sumber data layar
- mengganti isi tabel tanpa membuat layar berkedip
- memberi tahu pengguna umur datanya
- menguji repository dengan server tiruan

!!! note "Sebelum mulai"
    Nyalakan server kebun dan jalankan `adb reverse` seperti di [Mengambil data dengan Retrofit](retrofit.md#menyalakan-server). Datanya kembali seperti semula setiap kali server dijalankan ulang.

## Satu sumber data

```mermaid
flowchart LR
    S[Server] -- segarkan --> R[KebunRepository]
    R -- ganti isi --> D[(Room)]
    D -- LiveData --> L[Layar]
```

Layar **tidak pernah** membaca langsung dari server. Server hanya mengisi Room, dan layar mengikuti isi Room. Keuntungannya:

- aplikasi langsung menampilkan data begitu dibuka, tanpa menunggu internet
- hanya ada satu jalur tampilan, baik online maupun offline
- kegagalan server tidak pernah mengosongkan layar

Cara ini disebut *offline-first*.

## Menyiapkan proyek

Lanjutkan proyek [Menampilkan gambar](gambar-dari-internet.md) (salin dulu foldernya). Pasang Room seperti di [Room](../data-lokal/room.md) dan Hilt seperti di [Dependency injection dengan Hilt](../arsitektur/dependency-injection-hilt.md).

![Daftar file proyek di panel Android, dengan KebunRepository.java terbuka](../../assets/images/java/studio-kebun-offline-java-file.png)

## Satu record untuk JSON dan tabel

```java title="Tanaman.java"
--8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/Tanaman.java:8:17"
```

`@PrimaryKey` tanpa `autoGenerate`, karena nomornya selalu dari server. Memakai satu record praktis selama bentuk JSON dan tabelnya sama. Kalau berbeda, pisahkan menjadi dua.

## Mengganti isi tabel

```java title="TanamanDao.java"
--8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/TanamanDao.java:11:29"
```

Kenapa dihapus semua lalu diisi lagi, bukan hanya ditambah? Supaya tanaman yang **sudah dihapus di server** ikut hilang dari HP.

`@Transaction` menyatukan keduanya. Room baru mengabari LiveData setelah transaksi selesai, jadi layar tidak berkedip kosong. Kalau aplikasi mati di tengah jalan, data lama tetap ada.

Cara ini cocok untuk daftar kecil. Untuk ribuan baris, server biasanya mengirim perubahannya saja.

## Repository

```java title="KebunRepository.java"
--8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/KebunRepository.java:46:49"
```

```java title="KebunRepository.java"
--8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/KebunRepository.java:51:63"
```

- `execute()` menunggu sampai jawabannya datang. Berbeda dari `enqueue`, method ini **harus** dipanggil di thread latar belakang. Di sini tepat, karena setelah itu kita langsung menulis ke Room.
- Waktu dicatat **setelah** `dao.ganti` berhasil, supaya keterangan "Diperbarui" selalu jujur.
- `RuntimeException` ikut ditangkap karena data dari server bisa melanggar aturan tabel, misalnya tanaman tanpa nama. Data lama tetap utuh, karena transaksinya dibatalkan.

## ViewModel

```java title="KebunViewModel.java"
--8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java:45:54"
```

Callback-nya berjalan di latar belakang, jadi dipakai `postValue`, bukan `setValue`. Daftarnya tidak disentuh sama sekali: Room yang mengabari layar.

## Jujur tentang umur data

Data lama yang tampil seolah baru bisa menyesatkan. Karena itu, ada keterangan di atas daftar:

```java title="MainActivity.java"
--8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/MainActivity.java:75:102"
```

`formatDateTime` mengikuti bahasa HP dan pilihan jam 12 atau 24.

`pernahDimuat` membedakan dua keadaan yang sama-sama kosong: "server memang tidak punya tanaman" dan "belum pernah berhasil mengambil data".

## Yang masih butuh internet

Menambah, mengubah, dan menghapus tetap dikirim langsung ke server. Kalau gagal, pengguna diberi tahu, dan isiannya tidak hilang. Mengantre perubahan saat offline jauh lebih rumit, karena data yang sama bisa diubah dari HP lain pada saat bersamaan.

Gambar tetap tampil saat offline karena disimpan di cache Glide. Sistem boleh menghapus cache itu kapan saja. Kalau terjadi, yang tampil adalah ikon pengganti.

## Menguji repository

Test ini memakai Room sungguhan di memori dan server tiruan:

```java title="KebunRepositoryTest.java"
--8<-- "kebun-offline-java/app/src/androidTest/java/id/belajarandroid/kebun/KebunRepositoryTest.java:40:53"
```

```java title="KebunRepositoryTest.java"
--8<-- "kebun-offline-java/app/src/androidTest/java/id/belajarandroid/kebun/KebunRepositoryTest.java:70:77"
```

```java title="KebunRepositoryTest.java"
--8<-- "kebun-offline-java/app/src/androidTest/java/id/belajarandroid/kebun/KebunRepositoryTest.java:89:96"
```

`Executor` bisa diganti `Runnable::run` karena diminta lewat constructor. Nyalakan emulator, lalu jalankan:

=== "macOS"

    ```bash
    ./gradlew connectedDebugAndroidTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat connectedDebugAndroidTest
    ```

=== "Linux"

    ```bash
    ./gradlew connectedDebugAndroidTest
    ```

!!! warning "Aplikasinya dicopot setelah test"
    Perintah ini mencopot aplikasi Kebun dari emulator, termasuk datanya. Klik **Run** untuk memasangnya lagi.

## Percobaan

1. Jalankan aplikasi dengan server menyala. Keterangan "Diperbarui" berisi jam sekarang.
2. Hentikan server dengan ++ctrl+c++, lalu tutup dan buka aplikasi. Daftar dan gambarnya tetap ada, dengan keterangan bahwa datanya lama.
3. Hentikan server, hapus data aplikasi, lalu buka. Sekarang yang muncul pesan dan **Coba lagi**, karena memang belum ada data.
4. Nyalakan server, lalu ketuk **Coba lagi**.

## Kalau ada masalah

- **`NOT NULL constraint failed`:** JSON-nya tidak memuat kolom itu, atau `@Keep` belum dipasang di versi rilis.
- **`NetworkOnMainThreadException`:** `execute()` dipanggil di main thread.
- **Test gagal dengan "Tidak bisa terhubung":** `server.url("/")` memakai nama `localhost`, sedangkan `izin_server.xml` hanya mengizinkan `127.0.0.1`. Susun alamatnya sendiri seperti di atas.

??? question "Kenapa tidak memakai cache milik OkHttp?"
    OkHttp bisa menyimpan jawaban mentah, tetapi isinya tidak bisa dicari atau diurutkan, dan layar tidak ikut diperbarui. Room cocok untuk data yang ditampilkan, cache HTTP cocok untuk berkas seperti gambar.

## Latihan

1. Lewati penyegaran otomatis kalau data terakhir belum lewat 1 menit. Tarikan pengguna tetap selalu menyegarkan.
2. Segarkan data setiap hari walaupun aplikasinya tidak dibuka.

??? success "Petunjuk"
    1. Bandingkan `System.currentTimeMillis()` dengan `terakhirDiperbarui()` sebelum memanggil `segarkan()` di `onStart`. Setelah formulir disimpan, daftar tetap harus dimuat, misalnya dengan `registerForActivityResult`.
    2. Buat Worker seperti di [WorkManager](../arsitektur/workmanager.md) yang memanggil repository.

## Ringkasan

- Layar membaca Room, dan server hanya mengisinya.
- Ganti seluruh isi tabel dalam satu transaksi.
- Tulis kapan data terakhir diperbarui.
- Perubahan data tetap membutuhkan server.

Sub-bab 10.6 selesai. Berikutnya, 10.7 Firebase, masih disusun. Sementara itu, lihat [daftar isi bab ini](../index.md).

## Kode lengkap

??? example "KebunRepository.java"
    ```java title="KebunRepository.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/KebunRepository.java"
    ```

??? example "KebunViewModel.java"
    ```java title="KebunViewModel.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java"
    ```

??? example "Tanaman.java"
    ```java title="Tanaman.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/Tanaman.java"
    ```

??? example "TanamanDao.java"
    ```java title="TanamanDao.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/TanamanDao.java"
    ```

??? example "KebunDatabase.java"
    ```java title="KebunDatabase.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/KebunDatabase.java"
    ```

??? example "KebunModule.java"
    ```java title="KebunModule.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/KebunModule.java"
    ```

??? example "KebunApp.java"
    ```java title="KebunApp.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/KebunApp.java"
    ```

??? example "KebunApi.java"
    ```java title="KebunApi.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/KebunApi.java"
    ```

??? example "KlienKebun.java"
    ```java title="KlienKebun.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/KlienKebun.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/MainActivity.java"
    ```

??? example "TanamanAdapter.java"
    ```java title="TanamanAdapter.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/TanamanAdapter.java"
    ```

??? example "TanamanKiriman.java"
    ```java title="TanamanKiriman.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/TanamanKiriman.java"
    ```

??? example "Pesan.java"
    ```java title="Pesan.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/Pesan.java"
    ```

??? example "PembacaGalat.java"
    ```java title="PembacaGalat.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/PembacaGalat.java"
    ```

??? example "FormulirViewModel.java"
    ```java title="FormulirViewModel.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/FormulirViewModel.java"
    ```

??? example "FormulirActivity.java"
    ```java title="FormulirActivity.java"
    --8<-- "kebun-offline-java/app/src/main/java/id/belajarandroid/kebun/FormulirActivity.java"
    ```

??? example "KebunRepositoryTest.java"
    ```java title="KebunRepositoryTest.java"
    --8<-- "kebun-offline-java/app/src/androidTest/java/id/belajarandroid/kebun/KebunRepositoryTest.java"
    ```

??? example "FormulirViewModelTest.java"
    ```java title="FormulirViewModelTest.java"
    --8<-- "kebun-offline-java/app/src/test/java/id/belajarandroid/kebun/FormulirViewModelTest.java"
    ```

??? example "KebunApiTest.java"
    ```java title="KebunApiTest.java"
    --8<-- "kebun-offline-java/app/src/test/java/id/belajarandroid/kebun/KebunApiTest.java"
    ```

??? example "Menunggu.java"
    ```java title="Menunggu.java"
    --8<-- "kebun-offline-java/app/src/test/java/id/belajarandroid/kebun/Menunggu.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kebun-offline-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_tanaman.xml"
    ```xml title="layout/baris_tanaman.xml"
    --8<-- "kebun-offline-java/app/src/main/res/layout/baris_tanaman.xml"
    ```

??? example "layout/activity_formulir.xml"
    ```xml title="layout/activity_formulir.xml"
    --8<-- "kebun-offline-java/app/src/main/res/layout/activity_formulir.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "kebun-offline-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kebun-offline-java/app/src/main/res/values/strings.xml"
    ```

??? example "xml/izin_server.xml"
    ```xml title="xml/izin_server.xml"
    --8<-- "kebun-offline-java/app/src/main/res/xml/izin_server.xml"
    ```

??? example "drawable/ic_muat.xml"
    ```xml title="drawable/ic_muat.xml"
    --8<-- "kebun-offline-java/app/src/main/res/drawable/ic_muat.xml"
    ```

??? example "drawable/ic_tambah.xml"
    ```xml title="drawable/ic_tambah.xml"
    --8<-- "kebun-offline-java/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "drawable/ic_gambar.xml"
    ```xml title="drawable/ic_gambar.xml"
    --8<-- "kebun-offline-java/app/src/main/res/drawable/ic_gambar.xml"
    ```

??? example "drawable/ic_gambar_rusak.xml"
    ```xml title="drawable/ic_gambar_rusak.xml"
    --8<-- "kebun-offline-java/app/src/main/res/drawable/ic_gambar_rusak.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kebun-offline-java/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "kebun-offline-java/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kebun-offline-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kebun-offline-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/kebun-offline-java`](https://github.com/topekox/materi-android/tree/main/android/kebun-offline-java).

## Referensi

- [Build an offline-first app](https://developer.android.com/topic/architecture/data-layer/offline-first)
- [Room](https://developer.android.com/training/data-storage/room)
- [Data layer](https://developer.android.com/topic/architecture/data-layer)
