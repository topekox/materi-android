# Dasar SQLite

Untuk banyak data sejenis yang perlu dicari dan diurutkan, pakai database. Android sudah membawa **SQLite**, yaitu database dalam satu file tanpa server. Kita membuat catatan stok warung:

=== "Daftar"

    ![Daftar empat barang dengan harga, stok, serta tombol kurang dan tambah](../../assets/images/java/stok-daftar.png){ width="270" }

=== "Tambah barang"

    ![Formulir Tambah barang berisi nama, harga, dan stok](../../assets/images/java/stok-tambah.png){ width="270" }

**Yang akan kamu pelajari:**

- membuat database dengan `SQLiteOpenHelper`
- menambah, membaca, mengubah, dan menghapus data
- mencegah SQL injection
- memakai transaksi

!!! info "Kenapa belajar cara ini?"
    Untuk aplikasi baru, sebaiknya pakai [Room](room.md), yang ditulis di atas SQLite. Artikel ini menunjukkan apa yang dikerjakan Room untukmu, dan membantumu membaca kode aplikasi lama.

## Tabel dan SQL

Data disimpan dalam **tabel**. Satu barang adalah satu **baris**, dan setiap sifatnya adalah **kolom**:

| id | nama | harga | stok |
|---|---|---|---|
| 1 | Beras 5 kg | 75000 | 8 |
| 2 | Gula 1 kg | 17500 | 12 |

Perintahnya ditulis dengan bahasa **SQL**:

| Perintah | Gunanya |
|---|---|
| `SELECT` | Membaca |
| `INSERT` | Menambah |
| `UPDATE` | Mengubah |
| `DELETE` | Menghapus |

Di Java, satu baris menjadi satu objek:

```java title="Barang.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/Barang.java:3:5"
```

## Menyiapkan proyek

Buat proyek **Empty Views Activity** bernama `Stok Warung` dengan package `id.belajarandroid.stokwarung`. Proyek ini dipakai sampai akhir sub-bab. Aktifkan View Binding, ubah Java menjadi 17, lalu tambahkan `lifecycle-viewmodel`, `lifecycle-livedata`, dan `recyclerview`. SQLite tidak perlu ditambahkan.

![Daftar file proyek Stok SQLite di panel Android](../../assets/images/java/studio-stok-sqlite-java-file.png)

Daftarnya memakai [RecyclerView](../tampilan/recyclerview.md), dan formulirnya memakai [dialog](../tampilan/toolbar-menu-dialog-snackbar.md). Kode tampilannya ada di [Kode lengkap](#kode-lengkap).

![activity_main.xml proyek Stok SQLite di mode Split](../../assets/images/java/studio-stok-sqlite-java.png)

## Membuat database

```java title="StokHelper.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/StokHelper.java:8:32"
```

- `onCreate` dijalankan **sekali**, saat file database belum ada.
- `INTEGER PRIMARY KEY` membuat SQLite mengisi `id` sendiri.
- `VERSI` harus dinaikkan setiap kali susunan tabel berubah. Setelah itu `onUpgrade` dijalankan di HP yang sudah punya versi lama.

Android menemukan database lewat namanya, `stok.db`. File-nya ada di folder pribadi aplikasi.

## Membaca

```java title="TabelBarang.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/TabelBarang.java:20:36"
```

Hasil query dibaca lewat **Cursor**, yang menunjuk satu baris pada satu waktu. `moveToNext()` pindah ke baris berikutnya, dan `getLong(0)` membaca kolom pertama. Cursor harus ditutup, jadi letakkan di `try (...)`.

### Tanda tanya, bukan sambungan teks

Tanda `?` diisi oleh SQLite dengan kata pencarian. Jangan pernah menyambungnya sendiri:

```java
// SALAH
"SELECT * FROM barang WHERE nama = '" + kata + "'"
```

Kalau pengguna mengetik `' OR '1'='1`, teks itu berubah menjadi bagian dari perintah, dan semua data terbaca. Ini disebut **SQL injection**. Nama biasa seperti `Jum'at` pun membuat SQL-nya error. Test ini memastikan kita aman:

```java title="TabelBarangTest.java"
--8<-- "stok-sqlite-java/app/src/androidTest/java/id/belajarandroid/stokwarung/TabelBarangTest.java:60:66"
```

## Menambah, mengubah, menghapus

`ContentValues` memasangkan nama kolom dengan nilainya:

```java title="TabelBarang.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/TabelBarang.java:76:85"
```

```java title="TabelBarang.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/TabelBarang.java:43:45"
```

```java title="TabelBarang.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/TabelBarang.java:47:49"
```

```java title="TabelBarang.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/TabelBarang.java:51:53"
```

!!! danger "Jangan lupa WHERE"
    `update` atau `delete` tanpa syarat `id = ?` berlaku untuk **seluruh** tabel.

### Biarkan SQLite yang menghitung

```java title="TabelBarang.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/TabelBarang.java:55:60"
```

Kalau stok dibaca dulu, dikurangi di Java, lalu disimpan, dua ketukan cepat bisa membaca angka yang sama dan salah satunya hilang. Dengan `stok = stok + ?`, setiap ketukan pasti terhitung.

## Transaksi

Transaksi membuat beberapa perintah menjadi satu paket: semuanya berhasil, atau tidak ada yang tersimpan.

```java title="TabelBarang.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/TabelBarang.java:62:74"
```

Kalau terjadi error sebelum `setTransactionSuccessful()`, semua perubahan dibatalkan. Untuk ratusan baris, transaksi juga jauh lebih cepat, karena penulisan ke penyimpanan cukup sekali.

## Memakainya di ViewModel

```java title="StokViewModel.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java:77:84"
```

SQLite tidak tahu bahwa ada layar yang menampilkan datanya. Jadi setelah setiap perubahan, daftarnya kita baca ulang sendiri. Ini salah satu hal yang nanti dikerjakan Room.

```java title="StokViewModel.java"
--8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java:86:91"
```

## Menguji

Test database membutuhkan Android, jadi letaknya di `androidTest` dan dijalankan di emulator. Nama `null` membuat database di memori yang hilang setelah ditutup, sehingga data aslimu tidak tersentuh:

```java title="TabelBarangTest.java"
--8<-- "stok-sqlite-java/app/src/androidTest/java/id/belajarandroid/stokwarung/TabelBarangTest.java:25:30"
```

Klik kanan `TabelBarangTest`, lalu pilih **Run**.

## Percobaan

| Langkah | Hasil |
|---|---|
| Menu **Isi contoh** | Empat barang, nilai stok Rp1.063.500 |
| Kurangi Sabun mandi tiga kali | Stok 0, dan tombol − mati |
| Cari `gul`, lalu putar HP | Tetap hanya Gula 1 kg |
| Hapus barang, ketuk **Urungkan** | Barangnya kembali |
| Tutup aplikasi, buka lagi | Semua data tetap ada |

!!! tip "Melihat isi database"
    Di Android Studio, buka **View > Tool Windows > App Inspection > Database Inspector** saat aplikasi berjalan.

## Kalau ada masalah

- **`no such table` atau `no such column`:** susunan tabel diubah tanpa menaikkan `VERSI`. Selama belajar, cukup copot aplikasinya.
- **`syntax error`:** SQLite menunjukkan kata di dekat kesalahannya. Periksa koma dan tanda kurung.
- **`attempt to re-open an already-closed object`:** database ditutup saat masih dipakai.

## Latihan

1. Tampilkan jumlah barang yang stoknya habis.
2. Tambahkan kolom `satuan` (misalnya kg atau bungkus) tanpa menghapus data lama.

??? success "Petunjuk"
    1. `SELECT COUNT(*) FROM barang WHERE stok = 0`, dibaca dengan `DatabaseUtils.longForQuery`.
    2. Naikkan `VERSI` menjadi 2. Di `onUpgrade`, kalau `versiLama < 2`, jalankan `ALTER TABLE barang ADD COLUMN satuan TEXT NOT NULL DEFAULT 'buah'`. Tambahkan juga kolomnya di `onCreate`.

## Ringkasan

- `SQLiteOpenHelper` membuat dan memperbarui database.
- Cursor membaca hasil baris demi baris dan harus ditutup.
- Isi nilai lewat `?`, jangan menyambung teks.
- Transaksi membuat beberapa perubahan berhasil atau gagal bersama.

Berikutnya: [Room](room.md).

## Kode lengkap

??? example "Barang.java"
    ```java title="Barang.java"
    --8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/Barang.java"
    ```

??? example "StokHelper.java"
    ```java title="StokHelper.java"
    --8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/StokHelper.java"
    ```

??? example "TabelBarang.java"
    ```java title="TabelBarang.java"
    --8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/TabelBarang.java"
    ```

??? example "StokViewModel.java"
    ```java title="StokViewModel.java"
    --8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/MainActivity.java"
    ```

??? example "BarangAdapter.java"
    ```java title="BarangAdapter.java"
    --8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/BarangAdapter.java"
    ```

??? example "DialogBarang.java"
    ```java title="DialogBarang.java"
    --8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/DialogBarang.java"
    ```

??? example "PengamatTeks.java"
    ```java title="PengamatTeks.java"
    --8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/PengamatTeks.java"
    ```

??? example "Rupiah.java"
    ```java title="Rupiah.java"
    --8<-- "stok-sqlite-java/app/src/main/java/id/belajarandroid/stokwarung/Rupiah.java"
    ```

??? example "TabelBarangTest.java"
    ```java title="TabelBarangTest.java"
    --8<-- "stok-sqlite-java/app/src/androidTest/java/id/belajarandroid/stokwarung/TabelBarangTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "stok-sqlite-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_barang.xml"
    ```xml title="layout/baris_barang.xml"
    --8<-- "stok-sqlite-java/app/src/main/res/layout/baris_barang.xml"
    ```

??? example "layout/dialog_barang.xml"
    ```xml title="layout/dialog_barang.xml"
    --8<-- "stok-sqlite-java/app/src/main/res/layout/dialog_barang.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "stok-sqlite-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "stok-sqlite-java/app/src/main/res/values/strings.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "stok-sqlite-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "stok-sqlite-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/stok-sqlite-java`](https://github.com/topekox/materi-android/tree/main/android/stok-sqlite-java).

## Referensi

- [Save data using SQLite](https://developer.android.com/training/data-storage/sqlite)
- [SQLiteOpenHelper](https://developer.android.com/reference/android/database/sqlite/SQLiteOpenHelper)
- [SQL sebagaimana dipahami SQLite](https://www.sqlite.org/lang.html)
