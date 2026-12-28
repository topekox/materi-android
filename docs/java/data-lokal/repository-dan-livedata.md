# Repository dan LiveData

Sekarang aplikasinya perlu mengingat pilihan urutan. Datanya ada di dua tempat: barang di Room, dan pilihan urutan di SharedPreferences. Supaya ViewModel tidak perlu tahu keduanya, kita taruh **repository** di tengahnya:

=== "Stok paling sedikit"

    ![Daftar barang diurutkan dari stok paling sedikit](../../assets/images/java/stok-urut.png){ width="270" }

=== "Menu Urutkan"

    ![Menu Urutkan dengan pilihan Menurut nama dan Stok paling sedikit](../../assets/images/java/stok-menu-urut.png){ width="270" }

**Yang akan kamu pelajari:**

- tugas repository
- menggabungkan dua sumber data
- menghubungkan semuanya dengan Hilt
- menguji ViewModel tanpa database

## Pembagian tugas

```mermaid
flowchart LR
    A[Activity] --> V[ViewModel]
    V --> R[StokRepository]
    R --> D[BarangDao]
    R --> P[SharedPreferences]
```

| Bagian | Tugasnya | Tidak perlu tahu |
|---|---|---|
| Activity | Menampilkan dan menerima ketukan | Dari mana datanya |
| ViewModel | Keadaan layar: kata pencarian, isi daftar | Room dan SharedPreferences |
| Repository | Mengambil dan menyimpan data, mengatur thread | Tampilan |

Kalau nanti datanya diambil dari internet, yang berubah hanya repository.

## Menyiapkan proyek

Lanjutkan proyek [Relasi dan migrasi](relasi-dan-migrasi.md) (salin dulu foldernya). Pasang Hilt seperti di [Dependency injection dengan Hilt](../arsitektur/dependency-injection-hilt.md), termasuk `StokApp` di manifest.

![Daftar file di panel Android, dengan StokRepository.java terbuka](../../assets/images/java/studio-stok-repository-java-file.png)

## Interface repository

```java title="StokRepository.java"
--8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokRepository.java:7:29"
```

Tidak ada kata "Room" atau "SharedPreferences" di sini. ViewModel hanya mengenal interface ini, sehingga isinya bisa diganti dengan tiruan saat test.

## Isinya

```java title="StokRepositoryLokal.java"
--8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokRepositoryLokal.java:25:32"
```

Executor pindah dari ViewModel ke sini, jadi semua method boleh dipanggil dari main thread:

```java title="StokRepositoryLokal.java"
--8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokRepositoryLokal.java:65:68"
```

Pilihan urutan disimpan, lalu dikabarkan lewat LiveData:

```java title="StokRepositoryLokal.java"
--8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokRepositoryLokal.java:54:58"
```

```java title="StokRepositoryLokal.java"
--8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokRepositoryLokal.java:85:88"
```

Nilai yang tidak dikenal dianggap `NAMA`. Kalau memakai `Urutan.valueOf(...)`, aplikasi akan berhenti saat pilihannya pernah berganti nama.

## Mengurutkan di query

```java title="BarangDao.java"
--8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/BarangDao.java:16:21"
```

Nama kolom tidak bisa diganti lewat parameter `:nama`, jadi dipakai `CASE`. Kalau `stokDulu` bernilai false, `CASE` menghasilkan `null` untuk semua baris, dan urutannya ditentukan oleh nama.

## Menggabungkan dua LiveData

Isi daftar ditentukan oleh **dua** hal: kata pencarian dan urutan. Keduanya digabung dalam satu objek:

```java title="StokViewModel.java"
--8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java:17:19"
```

```java title="StokViewModel.java"
--8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java:26:33"
```

- `MediatorLiveData` bisa mendengarkan LiveData lain. Di sini, setiap urutan berganti, permintaannya diperbarui.
- `switchMap` lalu menjalankan query yang sesuai.

```java title="StokViewModel.java"
--8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java:55:58"
```

Dengan begitu, pencarian tetap berlaku saat urutannya diganti, dan sebaliknya.

## Menghubungkan dengan Hilt

```java title="StokModule.java"
--8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokModule.java:20:51"
```

- Database memakai `@Singleton`, menggantikan `StokDatabase.ambil(...)` yang dulu ditulis sendiri.
- `@ApplicationContext` meminta Context milik aplikasi, bukan milik satu layar.
- `BarangDao` tidak perlu `@Singleton`, karena databasenya sudah menyimpan objeknya.

## Menguji ViewModel

`StokRepositoryPalsu` hanya mencatat apa yang diminta:

```java title="StokRepositoryPalsu.java"
--8<-- "stok-repository-java/app/src/test/java/id/belajarandroid/stokwarung/StokRepositoryPalsu.java:15:19"
```

```java title="StokViewModelTest.java"
--8<-- "stok-repository-java/app/src/test/java/id/belajarandroid/stokwarung/StokViewModelTest.java:32:39"
```

Test ini berjalan di komputer dalam hitungan detik. SQL-nya tetap diuji terpisah di `BarangDaoTest`.

## Percobaan

1. Pilih **Urutkan > Stok paling sedikit**. Sabun mandi naik ke atas.
2. Cari `k`. Urutannya tetap menurut stok.
3. Tutup aplikasi, lalu buka lagi. Urutannya masih sama.
4. Tambah stok barang teratas sampai melewati yang lain. Posisinya berpindah sendiri.

## Kalau ada masalah

- **`cannot be provided without an @Provides-annotated method`:** Hilt belum diberi tahu cara membuat class itu. Tambahkan di `StokModule`.
- **Daftar kosong terus:** `MediatorLiveData` baru bekerja kalau ada yang mengamati. Di test, panggil `observeForever`.
- **`Method getMainLooper ... not mocked`:** `InstantTaskExecutorRule` belum dipasang.

??? question "Apakah aplikasi kecil butuh repository?"
    Tidak selalu. Untuk satu sumber data dan satu layar, ViewModel yang memakai DAO langsung sudah cukup. Repository mulai berguna saat ada dua sumber data, beberapa layar, atau test.

## Latihan

1. Tambahkan urutan ketiga: harga paling mahal.
2. Tambahkan saringan "hanya yang stoknya habis" yang bisa digabung dengan pencarian dan urutan.

??? success "Petunjuk"
    1. Ganti parameter `stokDulu` dengan teks, lalu tulis satu `CASE` untuk setiap urutan. Untuk harga, tambahkan `DESC`.
    2. Tambahkan isi ketiga ke record `Permintaan`. Di query, pakai `AND (:hanyaHabis = 0 OR stok = 0)`.

## Ringkasan

- Repository menyembunyikan asal data dan urusan thread.
- `MediatorLiveData` dan `switchMap` menggabungkan beberapa pilihan menjadi satu query.
- Interface membuat ViewModel bisa diuji tanpa database.

Sub-bab 10.5 selesai. Berikutnya, 10.6 REST API, masih disusun. Sementara itu, lihat [daftar isi bab ini](../index.md).

## Kode lengkap

??? example "StokRepository.java"
    ```java title="StokRepository.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokRepository.java"
    ```

??? example "StokRepositoryLokal.java"
    ```java title="StokRepositoryLokal.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokRepositoryLokal.java"
    ```

??? example "StokViewModel.java"
    ```java title="StokViewModel.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokViewModel.java"
    ```

??? example "StokModule.java"
    ```java title="StokModule.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokModule.java"
    ```

??? example "StokApp.java"
    ```java title="StokApp.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokApp.java"
    ```

??? example "Urutan.java"
    ```java title="Urutan.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/Urutan.java"
    ```

??? example "Barang.java"
    ```java title="Barang.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/Barang.java"
    ```

??? example "Kategori.java"
    ```java title="Kategori.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/Kategori.java"
    ```

??? example "BarangLengkap.java"
    ```java title="BarangLengkap.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/BarangLengkap.java"
    ```

??? example "KategoriJumlah.java"
    ```java title="KategoriJumlah.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/KategoriJumlah.java"
    ```

??? example "BarangDao.java"
    ```java title="BarangDao.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/BarangDao.java"
    ```

??? example "Migrasi.java"
    ```java title="Migrasi.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/Migrasi.java"
    ```

??? example "StokDatabase.java"
    ```java title="StokDatabase.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/StokDatabase.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/MainActivity.java"
    ```

??? example "BarangAdapter.java"
    ```java title="BarangAdapter.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/BarangAdapter.java"
    ```

??? example "DialogBarang.java"
    ```java title="DialogBarang.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/DialogBarang.java"
    ```

??? example "PengamatTeks.java"
    ```java title="PengamatTeks.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/PengamatTeks.java"
    ```

??? example "Rupiah.java"
    ```java title="Rupiah.java"
    --8<-- "stok-repository-java/app/src/main/java/id/belajarandroid/stokwarung/Rupiah.java"
    ```

??? example "StokRepositoryPalsu.java"
    ```java title="StokRepositoryPalsu.java"
    --8<-- "stok-repository-java/app/src/test/java/id/belajarandroid/stokwarung/StokRepositoryPalsu.java"
    ```

??? example "StokViewModelTest.java"
    ```java title="StokViewModelTest.java"
    --8<-- "stok-repository-java/app/src/test/java/id/belajarandroid/stokwarung/StokViewModelTest.java"
    ```

??? example "BarangDaoTest.java"
    ```java title="BarangDaoTest.java"
    --8<-- "stok-repository-java/app/src/androidTest/java/id/belajarandroid/stokwarung/BarangDaoTest.java"
    ```

??? example "MigrasiTest.java"
    ```java title="MigrasiTest.java"
    --8<-- "stok-repository-java/app/src/androidTest/java/id/belajarandroid/stokwarung/MigrasiTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "stok-repository-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_barang.xml"
    ```xml title="layout/baris_barang.xml"
    --8<-- "stok-repository-java/app/src/main/res/layout/baris_barang.xml"
    ```

??? example "layout/dialog_barang.xml"
    ```xml title="layout/dialog_barang.xml"
    --8<-- "stok-repository-java/app/src/main/res/layout/dialog_barang.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "stok-repository-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "stok-repository-java/app/src/main/res/values/strings.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "stok-repository-java/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "stok-repository-java/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "stok-repository-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "stok-repository-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/stok-repository-java`](https://github.com/topekox/materi-android/tree/main/android/stok-repository-java).

## Referensi

- [Data layer](https://developer.android.com/topic/architecture/data-layer)
- [LiveData overview](https://developer.android.com/topic/libraries/architecture/livedata)
- [Dependency injection with Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
