# Relasi dan migrasi database

Barang di warung perlu dikelompokkan. Artinya butuh tabel kedua yang berhubungan dengan tabel pertama. Masalahnya, aplikasi versi lama sudah berisi data, dan data itu tidak boleh hilang:

=== "Dengan kategori"

    ![Daftar barang dengan kategori Bahan pokok, Minuman, dan Tanpa kategori](../../assets/images/java/stok-kategori.png){ width="270" }

=== "Mengisi kategori"

    ![Kolom kategori berisi min dan menyarankan Minuman](../../assets/images/java/stok-isian.png){ width="270" }

=== "Daftar kategori"

    ![Dialog Kategori berisi Minuman dengan 2 barang](../../assets/images/java/stok-daftar-kategori.png){ width="270" }

**Yang akan kamu pelajari:**

- menghubungkan dua tabel dengan *foreign key*
- membaca keduanya sekaligus dengan `@Relation`
- menambah tabel tanpa menghapus data lama
- menguji migrasi

## Kenapa dua tabel?

Kalau nama kategori ditulis langsung di setiap barang, "Minuman" dan "minuman" menjadi dua kategori, dan mengganti nama berarti mengubah banyak baris. Lebih baik setiap kategori ditulis sekali, lalu barang menyimpan `id`-nya:

```mermaid
erDiagram
    KATEGORI ||--o{ BARANG : "punya"
    KATEGORI {
        long id PK
        string nama
    }
    BARANG {
        long id PK
        string nama
        int harga
        int stok
        long kategoriId FK
    }
```

Satu kategori bisa punya banyak barang. Hubungan ini disebut **one-to-many**.

## Entity

Lanjutkan proyek Room (salin dulu foldernya, **termasuk** `app/schemas`):

```java title="Kategori.java"
--8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/Kategori.java:9:14"
```

`unique = true` membuat database menolak nama kembar, dan `NOCASE` menyamakan huruf besar dan kecil.

```java title="Barang.java"
--8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/Barang.java:10:24"
```

- `ForeignKey` menjamin `kategoriId` menunjuk kategori yang benar-benar ada.
- `onDelete` menentukan nasib barang saat kategorinya dihapus:

| Pilihan | Akibatnya |
|---|---|
| `SET_NULL` | Barang tetap ada, tanpa kategori |
| `CASCADE` | Barangnya **ikut terhapus** |
| `RESTRICT` | Kategori yang masih dipakai tidak bisa dihapus |

- `kategoriId` memakai `Long`, bukan `long`, karena boleh `null`.
- Index mempercepat pencarian lewat `kategoriId`. Tanpa itu, Room memberi peringatan saat build.

## Membaca barang dengan kategorinya

```java title="BarangLengkap.java"
--8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/BarangLengkap.java:7:11"
```

- `@Embedded` memasukkan semua kolom barang.
- `@Relation` meminta Room mencarikan kategori yang `id`-nya sama dengan `kategoriId`.

```java title="BarangDao.java"
--8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/BarangDao.java:16:21"
```

Room menjalankan dua query: satu untuk barang, satu untuk kategorinya. `@Transaction` memastikan datanya tidak berubah di antara keduanya.

Untuk menghitung barang per kategori, `JOIN` lebih tepat:

```java title="BarangDao.java"
--8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/BarangDao.java:23:28"
```

`LEFT JOIN` membuat kategori kosong tetap muncul dengan jumlah 0. Hasilnya masuk ke record biasa, asalkan nama kolomnya sama:

```java title="KategoriJumlah.java"
--8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/KategoriJumlah.java:3:5"
```

## Menyimpan ke dua tabel

Pengguna cukup mengetik nama kategori. Kalau belum ada, kategorinya dibuat:

```java title="BarangDao.java"
--8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/BarangDao.java:55:64"
```

```java title="BarangDao.java"
--8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/BarangDao.java:76:82"
```

Method `default` di interface boleh berisi kode biasa. Dengan `@Transaction`, tidak mungkin kategorinya tersimpan sementara barangnya gagal.

![Formulir dialog_barang.xml dengan kolom kategori di mode Split](../../assets/images/java/studio-stok-relasi-java-file.png)

Tanda merah *No speakable text present* di pratinjau bisa diabaikan. Label kolom kategori berasal dari `TextInputLayout`, dan baru terpasang saat aplikasi berjalan.

??? note "Urungkan setelah kategorinya dihapus"
    Barang yang dihapus bisa dikembalikan. Kalau sementara itu kategorinya juga dihapus, `INSERT` akan ditolak oleh foreign key. `kembalikan` memeriksanya dulu, dan mengembalikan barang tanpa kategori.

## Migrasi

Setelah susunan tabel berubah, naikkan versinya:

```java title="StokDatabase.java"
@Database(entities = {Barang.class, Kategori.class}, version = 2)
```

HP pengguna masih menyimpan database versi 1. Kalau aplikasi baru dipasang begitu saja, ia berhenti dengan:

```text
java.lang.IllegalStateException: A migration from 1 to 2 was required but not found.
```

**Migrasi** berisi SQL yang mengubah versi 1 menjadi versi 2:

```java title="Migrasi.java"
--8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/Migrasi.java:9:23"
```

Hasilnya harus **sama persis** dengan yang diharapkan Room. Jangan menebak: buka `app/schemas/.../2.json` yang dibuat saat build, lalu salin SQL dari `createSql`.

Daftarkan saat membuat database:

```java title="StokDatabase.java"
--8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/StokDatabase.java:19:22"
```

!!! danger "Jangan memakai fallbackToDestructiveMigration di aplikasi yang sudah dipakai"
    Fungsi itu menghilangkan error dengan cara **menghapus seluruh data pengguna**.

??? question "Apakah harus selalu ditulis sendiri?"
    Tidak. Untuk perubahan sederhana, misalnya menambah kolom biasa, Room punya `@AutoMigration`. Contohnya ada di [Entity, DAO, dan database](../../data-lokal/entity-dao-database.md) (Kotlin).

## Menguji migrasi

Tambahkan dua library test:

```kotlin title="app/build.gradle.kts"
androidTestImplementation(libs.room.testing)
// Menyamakan versi yang dibutuhkan room-testing.
debugImplementation(platform(libs.kotlinx.serialization.bom))
```

Test ini membuat database versi 1 dari `1.json`, mengisinya, lalu menjalankan migrasi:

```java title="MigrasiTest.java"
--8<-- "stok-relasi-java/app/src/androidTest/java/id/belajarandroid/stokwarung/MigrasiTest.java:28:43"
```

`runMigrationsAndValidate` juga membandingkan susunan tabelnya dengan `2.json`.

## Percobaan

1. Pasang versi dari artikel [Room](room.md), lalu isi beberapa barang.
2. **Tanpa mencopotnya**, jalankan proyek ini. Semua barang tetap ada, dengan tulisan "Tanpa kategori".
3. Ubah Kopi bubuk, dan isi kategori `Minuman`. Ubah Gula, dan isi `minuman`. Keduanya masuk kategori yang sama.
4. Buka menu **Kategori**, ketuk Minuman, lalu hapus. Barangnya kembali menjadi "Tanpa kategori".

## Kalau ada masalah

- **`Migration didn't properly handle: barang`:** susunan hasil migrasi berbeda. Bandingkan bagian *Expected* dan *Found*. Biasanya kurang `NOT NULL`, index, atau foreign key.
- **`Cannot find the schema file in the assets folder`:** `1.json` tidak ada di `app/schemas`. File itu dibuat saat database masih versi 1, jadi harus ikut disimpan di Git. Kalau yang hilang justru versi terbaru, build sekali lagi: file-nya baru dibuat di build pertama, jadi belum sempat masuk ke aplikasi test.
- **`AbstractMethodError ... kotlinx.serialization` saat test:** baris `kotlinx.serialization.bom` belum ditambahkan.
- **`FOREIGN KEY constraint failed`:** `kategoriId` menunjuk kategori yang tidak ada.

## Latihan

1. Tambahkan fitur mengganti nama kategori.
2. Naikkan database ke versi 3 dengan kolom `satuan`, lengkap dengan test migrasinya.

??? success "Petunjuk"
    1. `@Query("UPDATE kategori SET nama = :nama WHERE id = :id")`. Tangkap `SQLiteConstraintException` kalau namanya sudah dipakai. Semua barang ikut berubah tanpa disentuh.
    2. SQL-nya ``ALTER TABLE `barang` ADD COLUMN `satuan` TEXT NOT NULL DEFAULT 'buah'``. Di Entity, tambahkan `@ColumnInfo(defaultValue = "buah")` supaya cocok. Daftarkan kedua migrasi, karena sebagian pengguna langsung melompat dari versi 1 ke 3.

## Ringkasan

- Foreign key menghubungkan dua tabel, dan `onDelete` menentukan nasib datanya.
- `@Relation` membaca data yang berhubungan, dan `JOIN` cocok untuk menghitung.
- Setiap perubahan susunan tabel membutuhkan versi baru dan migrasi.
- Simpan `app/schemas` di Git, dan uji migrasinya.

Berikutnya: [Repository dan LiveData](repository-dan-livedata.md).

## Kode lengkap

??? example "Barang.java"
    ```java title="Barang.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/Barang.java"
    ```

??? example "Kategori.java"
    ```java title="Kategori.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/Kategori.java"
    ```

??? example "BarangLengkap.java"
    ```java title="BarangLengkap.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/BarangLengkap.java"
    ```

??? example "KategoriJumlah.java"
    ```java title="KategoriJumlah.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/KategoriJumlah.java"
    ```

??? example "BarangDao.java"
    ```java title="BarangDao.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/BarangDao.java"
    ```

??? example "Migrasi.java"
    ```java title="Migrasi.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/Migrasi.java"
    ```

??? example "StokDatabase.java"
    ```java title="StokDatabase.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/StokDatabase.java"
    ```

??? example "StokViewModel.java"
    ```java title="StokViewModel.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/MainActivity.java"
    ```

??? example "BarangAdapter.java"
    ```java title="BarangAdapter.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/BarangAdapter.java"
    ```

??? example "DialogBarang.java"
    ```java title="DialogBarang.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/DialogBarang.java"
    ```

??? example "PengamatTeks.java"
    ```java title="PengamatTeks.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/PengamatTeks.java"
    ```

??? example "Rupiah.java"
    ```java title="Rupiah.java"
    --8<-- "stok-relasi-java/app/src/main/java/id/belajarandroid/stokwarung/Rupiah.java"
    ```

??? example "BarangDaoTest.java"
    ```java title="BarangDaoTest.java"
    --8<-- "stok-relasi-java/app/src/androidTest/java/id/belajarandroid/stokwarung/BarangDaoTest.java"
    ```

??? example "MigrasiTest.java"
    ```java title="MigrasiTest.java"
    --8<-- "stok-relasi-java/app/src/androidTest/java/id/belajarandroid/stokwarung/MigrasiTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "stok-relasi-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_barang.xml"
    ```xml title="layout/baris_barang.xml"
    --8<-- "stok-relasi-java/app/src/main/res/layout/baris_barang.xml"
    ```

??? example "layout/dialog_barang.xml"
    ```xml title="layout/dialog_barang.xml"
    --8<-- "stok-relasi-java/app/src/main/res/layout/dialog_barang.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "stok-relasi-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "stok-relasi-java/app/src/main/res/values/strings.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "stok-relasi-java/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "stok-relasi-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "stok-relasi-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/stok-relasi-java`](https://github.com/topekox/materi-android/tree/main/android/stok-relasi-java).

## Referensi

- [Define relationships between objects](https://developer.android.com/training/data-storage/room/relationships)
- [Migrate your Room database](https://developer.android.com/training/data-storage/room/migrating-db-versions)
- [Test and debug your database](https://developer.android.com/training/data-storage/room/testing-db)
