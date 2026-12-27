# RecyclerView

Daftar kontak, pesan, dan produk bisa berisi ribuan baris. **RecyclerView** menampilkannya dengan hanya membuat baris yang terlihat, lalu memakainya ulang saat digulir. Di Compose, tugas ini dikerjakan `LazyColumn` dan `LazyVerticalGrid`, yang sudah dibahas di [Daftar](../compose/daftar-lazy.md).

Di artikel ini kita membuat jadwal kereta: daftar 40 perjalanan yang bisa disaring dan diberi bintang.

## Hasil akhir

| Semua jadwal | Hanya favorit | Belum ada favorit |
|---|---|---|
| ![Daftar jadwal kereta dengan dua bintang terisi](../assets/images/views/jadwal-semua.png){ width="270" } | ![Daftar favorit berisi Kenanga 2 dan Anggrek 4](../assets/images/views/jadwal-favorit.png){ width="270" } | ![Pesan Belum ada favorit di tengah layar](../assets/images/views/jadwal-kosong.png){ width="270" } |

Saat HP mendatar, daftarnya menjadi dua kolom:

![Jadwal kereta dua kolom saat HP mendatar](../assets/images/views/jadwal-datar.png){ width="572" }

Semua jadwalnya karangan.

## 1. Cara kerjanya

Bayangkan restoran dengan 13 piring. Tamu yang datang bisa ratusan, tetapi piring yang selesai dipakai dicuci dan dipakai lagi. RecyclerView memperlakukan baris seperti piring itu.

```mermaid
flowchart LR
    A[Baris keluar dari atas] --> B[Disimpan]
    B --> C[Diisi data baru]
    C --> D[Muncul dari bawah]
```

Kami mencatat setiap baris yang dibuat di Logcat:

| Saat | Baris yang dibuat |
|---|---|
| Aplikasi baru dibuka | 9 |
| Setelah digulir sampai jadwal ke-40 | 13 |

Jadi 40 jadwal cukup dengan 13 baris. Untuk 4.000 jadwal pun, jumlah barisnya kurang lebih tetap sama. Angka di HP-mu bisa berbeda, tergantung tinggi layarnya.

Ada empat bagian yang bekerja sama:

| Bagian | Tugas | Di Compose |
|---|---|---|
| **RecyclerView** | Wadah yang bisa digulir | `LazyColumn` |
| **LayoutManager** | Menyusun baris: ke bawah atau berkotak | Jenis Lazy yang dipilih |
| **Adapter** | Mengubah data menjadi baris | `items(daftar) { ... }` |
| **ViewHolder** | Memegang View satu baris | Tidak perlu |

## 2. Menyiapkan proyek

Buat proyek Views baru seperti di [artikel pertama](layout-xml.md#2-menyiapkan-proyek), dengan nama `Jadwal Kereta` dan package `id.belajarandroid.jadwal`. Nyalakan [View Binding](widget-dan-view-binding.md#2-menyiapkan-proyek), lalu tambahkan library ini:

```toml title="gradle/libs.versions.toml"
[versions]
recyclerview = "1.4.0"

[libraries]
androidx-recyclerview = { group = "androidx.recyclerview", name = "recyclerview", version.ref = "recyclerview" }
```

```kotlin title="app/build.gradle.kts"
implementation(libs.androidx.recyclerview)
```

Letak file-nya:

![Panel Android menampilkan file Kotlin, baris_jadwal.xml, dan integers.xml dua versi](../assets/images/views/studio-jadwal-file.png)

## 3. Data

```kotlin title="Jadwal.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/Jadwal.kt:12:19"
```

`id` penting. RecyclerView memakainya untuk mengenali jadwal yang sama saat daftarnya berubah.

Penyaringannya fungsi biasa, supaya mudah diuji:

```kotlin title="Jadwal.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/Jadwal.kt:25:36"
```

## 4. Layout satu baris

RecyclerView membutuhkan file layout tersendiri untuk satu baris. Isinya kartu dengan ConstraintLayout di dalamnya. Ini bagian namanya:

```xml title="res/layout/baris_jadwal.xml"
--8<-- "jadwal-kereta/app/src/main/res/layout/baris_jadwal.xml:27:36"
```

`tools:text` hanya terlihat di editor. Teks aslinya diisi dari kode.

!!! danger "Tinggi baris harus wrap_content"
    Kalau tinggi baris `match_parent`, setiap baris memenuhi satu layar. Ini kesalahan yang paling sering terjadi.

## 5. Memasang daftar

```xml title="res/layout/activity_jadwal.xml"
--8<-- "jadwal-kereta/app/src/main/res/layout/activity_jadwal.xml:78:86"
```

- **`layoutManager`**: `GridLayoutManager` menyusun baris berkotak. Dengan satu kolom, hasilnya sama seperti daftar biasa.
- **`spanCount`**: jumlah kolom, diambil dari resource. Nilainya 1 di `values/integers.xml`, dan 2 di `values-w600dp/integers.xml`. Android memilihnya sendiri menurut lebar layar.
- **`tools:listitem`**: menampilkan contoh baris di editor.
- **`clipToPadding="false"`**: isi tetap terlihat di area jarak bawah saat digulir, tetapi baris terakhir bisa naik melewati bilah navigasi.

Di mode **Split**, contoh barisnya langsung terlihat:

![activity_jadwal.xml di mode Split dengan contoh baris jadwal](../assets/images/views/studio-jadwal.png)

!!! warning "Jangan menaruh RecyclerView di dalam ScrollView"
    ScrollView memberi tinggi tak terbatas, sehingga **semua** baris dibuat sekaligus dan keuntungannya hilang.

## 6. ViewHolder dan Adapter

Adapter kita turunan `ListAdapter`. Ada dua fungsi yang wajib ditulis:

```kotlin title="JadwalAdapter.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalAdapter.kt:17:28"
```

- **`onCreateViewHolder`** membuat baris. Dipanggil hanya beberapa kali.
- **`onBindViewHolder`** mengisi baris dengan data. Dipanggil terus saat digulir, jadi isinya harus ringan.

Parameter terakhir `inflate` harus `false`, karena RecyclerView yang menempelkan barisnya sendiri. Kalau `true`, aplikasi crash.

### Mengisi baris

```kotlin title="JadwalAdapter.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalAdapter.kt:38:52"
```

Perhatikan bagian bintang: ikonnya **selalu** diatur, baik favorit maupun tidak. Karena baris dipakai ulang, bintang dari jadwal sebelumnya masih ada di sana. Kalau kamu hanya menulis `if (jadwal.favorit) ...` tanpa `else`, bintang akan muncul di jadwal yang salah.

!!! tip "Aturan emas"
    Setiap hal yang bisa berbeda antarbaris harus diatur di **setiap** `onBindViewHolder`.

### Ketukan

```kotlin title="JadwalAdapter.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalAdapter.kt:33:36"
```

```kotlin title="JadwalAdapter.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalAdapter.kt:54:58"
```

Pendengar dipasang sekali saat baris dibuat, bukan setiap kali diisi. Posisinya ditanyakan **saat diketuk**, karena baris yang sama bisa saja sudah berisi jadwal lain.

Adapter tidak memutuskan apa yang terjadi. Ia hanya meneruskan ke `saatDiklik` dan `saatFavorit`, dan Activity yang menentukan.

## 7. DiffUtil: memperbarui seperlunya

Cara lama adalah memanggil `notifyDataSetChanged()`, yang menggambar ulang semuanya tanpa animasi. `ListAdapter` lebih cerdas: ia membandingkan daftar lama dan baru, lalu hanya mengubah yang berbeda. Kita cukup memberi tahu cara membandingkannya:

```kotlin title="JadwalAdapter.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalAdapter.kt:61:65"
```

- **`areItemsTheSame`**: apakah ini jadwal yang sama? Bandingkan `id`.
- **`areContentsTheSame`**: apakah isinya sama? Karena `data class`, cukup `==`.

Perbandingannya berjalan di latar belakang, sehingga guliran tetap lancar.

!!! warning "Selalu kirim daftar baru"
    Kalau kamu mengubah isi `MutableList` yang sama lalu mengirimnya lagi, `submitList` menganggap tidak ada yang berubah. Buat daftar baru, misalnya dengan `map`, `filter`, atau `toList()`.

## 8. ViewModel dan Activity

```kotlin title="JadwalViewModel.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalViewModel.kt:8:23"
```

`combine` menggabungkan saringan dan favorit. Kalau salah satunya berubah, daftarnya dihitung ulang. Keduanya disimpan di `SavedStateHandle`, sehingga bertahan saat HP diputar atau aplikasi dimatikan sistem. Setelah aplikasinya benar-benar ditutup, favoritnya hilang; untuk menyimpannya selamanya, pakai [Room](../data-lokal/index.md).

Di Activity, data dikirim ke adapter dengan `submitList`:

```kotlin title="JadwalActivity.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalActivity.kt:52:59"
```

`teksKosong` muncul kalau daftarnya kosong. Jangan biarkan layar kosong tanpa penjelasan: pengguna akan mengira aplikasinya rusak.

## 9. Bug yang kami temukan: saringan mulai dari tengah

Di versi pertama, kami menggulir ke jadwal sore, lalu memilih **Bisnis**. Daftarnya mulai dari Cempaka 17, bukan dari Kenanga 2 yang berangkat paling pagi. Lima jadwal pertama tersembunyi di atas, dan mudah dikira tidak ada.

DiffUtil bekerja sesuai tugasnya: ia mempertahankan baris yang sedang terlihat. Itu tepat saat memberi bintang, tetapi tidak saat mengganti saringan. Perbaikannya:

```kotlin title="JadwalActivity.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalActivity.kt:62:68"
```

Fungsi ini dipanggil dari `submitList(daftar) { ... }`, yaitu **setelah** daftar baru terpasang. Kalau dipanggil sebelumnya, yang digulir masih daftar lama.

`saringanTampil` bernilai `null` saat layar baru dibuat. Karena itu, posisi guliran tidak berubah saat HP diputar. Satu baris lain membantu hal ini:

```kotlin title="JadwalActivity.kt"
--8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalActivity.kt:35:37"
```

Artinya: tunggu datanya datang dulu, baru kembalikan posisinya.

## 10. Test

```kotlin title="JadwalTest.kt"
--8<-- "jadwal-kereta/app/src/test/java/id/belajarandroid/jadwal/JadwalTest.kt:7:28"
```

## Masalah yang sering muncul

??? failure "Daftar tidak muncul sama sekali"
    Periksa tiga hal: `layoutManager` sudah ditulis, `adapter` sudah dipasang, dan `submitList` sudah dipanggil. Kalau `layoutManager` lupa, Logcat menulis "No layout manager attached; skipping layout".

??? failure "Hanya satu baris yang terlihat"
    Tinggi baris masih `match_parent`. Ganti menjadi `wrap_content`.

??? failure "Bintang muncul di baris yang salah"
    Ada bagian yang tidak diatur ulang di `isi()`. Lihat aturan emas di atas.

??? failure "The specified child already has a parent"
    Parameter terakhir `inflate` masih `true`. Ganti menjadi `false`.

??? failure "Daftar tidak berubah setelah submitList"
    Daftar yang dikirim objeknya sama dengan yang lama. Kirim daftar baru.

## Latihan

1. Ubah tampilan mendatar menjadi 3 kolom.
2. Tambahkan jadwal yang diurutkan dari harga termurah.
3. Tampilkan jumlah jadwal di judul, misalnya "Jadwal kereta (13)".

??? tip "Petunjuk"
    1. Ubah angka di `values-w600dp/integers.xml`.
    2. Tambahkan `.sortedBy { it.kelas.harga }` di `saring()`.
    3. Beri id pada judulnya, lalu isi dari `keadaan.daftar.size` di dalam `collect`.

## Ringkasan

- RecyclerView memakai ulang baris: 40 jadwal cukup dengan 13 baris.
- Adapter membuat dan mengisi baris, LayoutManager menyusunnya.
- Atur semua bagian baris setiap kali diisi.
- `ListAdapter` dan DiffUtil hanya memperbarui yang berubah.
- Setelah saringan diganti, kembalikan daftar ke atas.

## Kode lengkap

??? example "JadwalActivity.kt"
    ```kotlin title="JadwalActivity.kt"
    --8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalActivity.kt"
    ```

??? example "JadwalAdapter.kt"
    ```kotlin title="JadwalAdapter.kt"
    --8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalAdapter.kt"
    ```

??? example "JadwalViewModel.kt"
    ```kotlin title="JadwalViewModel.kt"
    --8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/JadwalViewModel.kt"
    ```

??? example "Jadwal.kt"
    ```kotlin title="Jadwal.kt"
    --8<-- "jadwal-kereta/app/src/main/java/id/belajarandroid/jadwal/Jadwal.kt"
    ```

??? example "JadwalTest.kt"
    ```kotlin title="JadwalTest.kt"
    --8<-- "jadwal-kereta/app/src/test/java/id/belajarandroid/jadwal/JadwalTest.kt"
    ```

??? example "res/layout/activity_jadwal.xml"
    ```xml title="res/layout/activity_jadwal.xml"
    --8<-- "jadwal-kereta/app/src/main/res/layout/activity_jadwal.xml"
    ```

??? example "res/layout/baris_jadwal.xml"
    ```xml title="res/layout/baris_jadwal.xml"
    --8<-- "jadwal-kereta/app/src/main/res/layout/baris_jadwal.xml"
    ```

??? example "res/values/integers.xml"
    ```xml title="res/values/integers.xml"
    --8<-- "jadwal-kereta/app/src/main/res/values/integers.xml"
    ```

??? example "res/values-w600dp/integers.xml"
    ```xml title="res/values-w600dp/integers.xml"
    --8<-- "jadwal-kereta/app/src/main/res/values-w600dp/integers.xml"
    ```

??? example "res/values/strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "jadwal-kereta/app/src/main/res/values/strings.xml"
    ```

??? example "res/values/themes.xml"
    ```xml title="res/values/themes.xml"
    --8<-- "jadwal-kereta/app/src/main/res/values/themes.xml"
    ```

??? example "res/drawable/ic_bintang_garis.xml"
    ```xml title="res/drawable/ic_bintang_garis.xml"
    --8<-- "jadwal-kereta/app/src/main/res/drawable/ic_bintang_garis.xml"
    ```

??? example "res/drawable/ic_bintang_penuh.xml"
    ```xml title="res/drawable/ic_bintang_penuh.xml"
    --8<-- "jadwal-kereta/app/src/main/res/drawable/ic_bintang_penuh.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "jadwal-kereta/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "jadwal-kereta/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "jadwal-kereta/gradle/libs.versions.toml"
    ```

## Referensi

- [Membuat daftar dengan RecyclerView](https://developer.android.com/develop/ui/views/layout/recyclerview)
- [ListAdapter](https://developer.android.com/reference/androidx/recyclerview/widget/ListAdapter)
- [DiffUtil](https://developer.android.com/reference/androidx/recyclerview/widget/DiffUtil)
- [Chip](https://github.com/material-components/material-components-android/blob/master/docs/components/Chip.md)
