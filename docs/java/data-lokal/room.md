# Room: Entity, DAO, dan database

Di [Dasar SQLite](dasar-sqlite.md), kita menulis `ContentValues`, membaca Cursor, dan memuat ulang daftar sendiri. **Room** mengerjakan semua itu, dan memeriksa SQL-mu **saat build**. Tampilan aplikasinya tetap sama, ditambah pembaruan otomatis:

![Daftar barang setelah Gula dihapus, dengan tombol Urungkan di bawah](../../assets/images/java/stok-hapus.png){ width="270" }

**Yang akan kamu pelajari:**

- memasang Room di proyek Java
- membuat Entity, DAO, dan database
- mendapatkan daftar yang memperbarui diri lewat `LiveData`
- menguji DAO

## Tiga bagian Room

```mermaid
flowchart LR
    V[ViewModel] --> D["DAO: daftar perintah"]
    D --> B["Database"]
    B --> S[(stok-room.db)]
    E["Entity: bentuk satu baris"] -.-> D
```

| Bagian | Isinya | Menggantikan |
|---|---|---|
| **Entity** | Class untuk satu tabel | `CREATE TABLE`, `ContentValues` |
| **DAO** | Interface berisi perintah | `TabelBarang` |
| **Database** | Penghubung keduanya | `StokHelper` |

## Room 2 atau Room 3?

Untuk Java, pakai **Room 2.8** (`androidx.room`). Room 3 (`androidx.room3`) menghasilkan kode Kotlin dan hanya berjalan lewat KSP, sehingga proyek Java pun harus memasang compiler Kotlin. Saat mencari contoh di internet, perhatikan nama package-nya.

## Menyiapkan proyek

Lanjutkan proyek Stok Warung (sebaiknya salin dulu foldernya):

```toml title="gradle/libs.versions.toml"
[versions]
room = "2.8.5"

[libraries]
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

[plugins]
room = { id = "androidx.room", version.ref = "room" }
```

Daftarkan plugin-nya di file Gradle paling luar:

```kotlin title="build.gradle.kts"
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.room) apply false
}
```

Lalu pakai di modul `app`:

```kotlin title="app/build.gradle.kts"
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.room)
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
}
```

`annotationProcessor` membuat Room menulis kode saat build. `schemaDirectory` menyimpan catatan susunan tabel di `app/schemas`. Ikutkan folder itu ke Git, karena dibutuhkan di [artikel berikutnya](relasi-dan-migrasi.md).

Hapus `StokHelper` dan `TabelBarang`. Penggantinya adalah `BarangDao` dan `StokDatabase`:

![Daftar file di panel Android, dengan BarangDao.java terbuka](../../assets/images/java/studio-stok-room-java-file.png)

## Entity

```java title="Barang.java"
--8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/Barang.java:7:14"
```

- `@Entity` membuat tabel `barang`, dengan satu kolom untuk setiap isi record.
- `@PrimaryKey(autoGenerate = true)` membuat `id` diisi otomatis kalau nilainya 0.
- `@NonNull` menjadikan kolomnya `NOT NULL`. Tipe seperti `int` dan `long` selalu begitu.

## DAO

DAO (*Data Access Object*) hanya interface. Isinya ditulis oleh Room:

```java title="BarangDao.java"
--8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/BarangDao.java:12:38"
```

- `@Insert`, `@Update`, dan `@Delete` tidak membutuhkan SQL. Barisnya dicari lewat `id`.
- `:kata` diisi dari parameter bernama sama, dan aman dari SQL injection.
- `@Update` memakai data dari layar. Untuk stok, kita tetap memakai query, supaya dihitung dari nilai terbaru.

!!! tip "Salah ketik ketahuan saat build"
    Kalau kamu menulis `FROM barnag`, build gagal dengan `no such table: barnag`. Di versi SQLite, kesalahan itu baru muncul saat aplikasi berjalan.

## Database

```java title="StokDatabase.java"
--8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/StokDatabase.java:9:24"
```

Membuka database itu mahal, dan dua objek terpisah tidak saling memberi tahu kalau datanya berubah. Karena itu, seluruh aplikasi memakai satu objek.

## LiveData dari DAO

Query yang mengembalikan `LiveData` berjalan di latar belakang, dan **diulang sendiri** setiap kali tabelnya berubah. ViewModel tidak perlu lagi memuat ulang daftar:

```java title="StokViewModel.java"
--8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java:26:33"
```

`switchMap` menjalankan pencarian baru setiap kali `kata` berubah, dan berhenti mengamati pencarian yang lama.

```mermaid
flowchart LR
    K["ketuk +"] --> U["dao.ubahStok"]
    U --> T[(tabel barang)]
    T -- berubah --> Q["query diulang"]
    Q -- LiveData --> L[Layar]
```

Perintah yang menulis tidak mengembalikan `LiveData`, jadi tetap dikirim ke executor:

```java title="StokViewModel.java"
--8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java:57:59"
```

Kalau dipanggil di main thread, Room menghentikan aplikasi dengan `Cannot access database on the main thread`. Itu disengaja, supaya layar tidak macet.

`MainActivity`, `BarangAdapter`, dan `DialogBarang` tidak berubah.

## Menguji DAO

Database-nya dibuat di memori:

```java title="BarangDaoTest.java"
--8<-- "stok-room-java/app/src/androidTest/java/id/belajarandroid/stokwarung/BarangDaoTest.java:30:38"
```

```java title="BarangDaoTest.java"
--8<-- "stok-room-java/app/src/androidTest/java/id/belajarandroid/stokwarung/BarangDaoTest.java:59:65"
```

`allowMainThreadQueries()` hanya untuk test. Jangan dipakai di aplikasi.

## Percobaan

1. Pilih **Isi contoh**, lalu ketuk + dan −. Daftar dan nilai stok berubah bersama, tanpa kode muat ulang.
2. Hapus Gula, lalu ketuk **Urungkan**. Barangnya kembali dengan `id` yang sama.
3. Tutup dan buka lagi aplikasinya. Datanya tetap ada.

Data dari versi SQLite tidak ikut, karena nama file-nya sengaja dibedakan: `stok-room.db`.

## Kalau ada masalah

- **`StokDatabase_Impl does not exist`:** `annotationProcessor(libs.room.compiler)` belum dipasang.
- **`Room cannot verify the data integrity`:** Entity diubah tanpa menaikkan `version`. Selama belajar, copot aplikasinya. Untuk aplikasi yang sudah dipakai orang, tulis [migrasi](relasi-dan-migrasi.md).
- **Daftar tidak berubah:** ada dua objek database, atau `LiveData`-nya tidak diamati.
- **`ksp(...)` tidak dikenal:** itu untuk Kotlin. Pakai `annotationProcessor`.

## Latihan

1. Tampilkan jumlah barang yang stoknya kurang dari 5, dan perbarui otomatis.
2. Tambahkan menu untuk menghapus semua barang yang stoknya nol.

??? success "Jawaban"
    1. `@Query("SELECT COUNT(*) FROM barang WHERE stok < 5") LiveData<Integer> hampirHabis();`
    2. `@Query("DELETE FROM barang WHERE stok = 0") int hapusYangHabis();`. Angka yang dikembalikan adalah banyaknya baris yang dihapus. Panggil dari executor.

## Ringkasan

- Entity adalah tabel, DAO adalah perintah, dan Database menghubungkan keduanya.
- Untuk Java, pakai Room 2.8 dengan `annotationProcessor`.
- SQL diperiksa saat build.
- Query `LiveData` diulang sendiri saat tabelnya berubah.

Berikutnya: [Relasi dan migrasi database](relasi-dan-migrasi.md).

## Kode lengkap

??? example "Barang.java"
    ```java title="Barang.java"
    --8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/Barang.java"
    ```

??? example "BarangDao.java"
    ```java title="BarangDao.java"
    --8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/BarangDao.java"
    ```

??? example "StokDatabase.java"
    ```java title="StokDatabase.java"
    --8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/StokDatabase.java"
    ```

??? example "StokViewModel.java"
    ```java title="StokViewModel.java"
    --8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/MainActivity.java"
    ```

??? example "BarangAdapter.java"
    ```java title="BarangAdapter.java"
    --8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/BarangAdapter.java"
    ```

??? example "DialogBarang.java"
    ```java title="DialogBarang.java"
    --8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/DialogBarang.java"
    ```

??? example "PengamatTeks.java"
    ```java title="PengamatTeks.java"
    --8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/PengamatTeks.java"
    ```

??? example "Rupiah.java"
    ```java title="Rupiah.java"
    --8<-- "stok-room-java/app/src/main/java/id/belajarandroid/stokwarung/Rupiah.java"
    ```

??? example "BarangDaoTest.java"
    ```java title="BarangDaoTest.java"
    --8<-- "stok-room-java/app/src/androidTest/java/id/belajarandroid/stokwarung/BarangDaoTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "stok-room-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_barang.xml"
    ```xml title="layout/baris_barang.xml"
    --8<-- "stok-room-java/app/src/main/res/layout/baris_barang.xml"
    ```

??? example "layout/dialog_barang.xml"
    ```xml title="layout/dialog_barang.xml"
    --8<-- "stok-room-java/app/src/main/res/layout/dialog_barang.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "stok-room-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "stok-room-java/app/src/main/res/values/strings.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "stok-room-java/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "stok-room-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "stok-room-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/stok-room-java`](https://github.com/topekox/materi-android/tree/main/android/stok-room-java).

## Referensi

- [Save data in a local database using Room](https://developer.android.com/training/data-storage/room)
- [Accessing data using Room DAOs](https://developer.android.com/training/data-storage/room/accessing-data)
- [Room release notes](https://developer.android.com/jetpack/androidx/releases/room)
- [Room 3.0](https://developer.android.com/jetpack/androidx/releases/room3)
