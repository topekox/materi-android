# RecyclerView

Satu `TextView` tidak cukup untuk daftar yang barisnya bisa dicentang dan dihapus. `RecyclerView` dibuat untuk itu, dan tetap ringan walaupun isinya ribuan. Kita pakai untuk melanjutkan aplikasi daftar bacaan:

=== "Daftar"

    ![Daftar buku dengan kotak centang](../../assets/images/java/recycler-daftar.png){ width="270" }

=== "Setelah digeser"

    ![Satu buku terhapus dan Snackbar Urungkan tampil](../../assets/images/java/recycler-hapus.png){ width="270" }

**Yang akan kamu pelajari:**

- cara RecyclerView memakai ulang baris
- menulis `ListAdapter` dan `ViewHolder`
- membandingkan data dengan `DiffUtil`
- menghapus dengan geseran, dan membatalkannya

## Cara kerjanya

Misalkan ada 1.000 buku, tetapi hanya 16 yang muat di layar. Membuat 1.000 baris membuang memori. `RecyclerView` membuat secukupnya, lalu **memakai ulang** baris yang keluar layar untuk buku berikutnya.

| Bagian | Tugasnya |
|---|---|
| `RecyclerView` | Menggulir dan memakai ulang baris |
| `LayoutManager` | Menyusun baris: ke bawah, ke samping, atau kotak-kotak |
| `ViewHolder` | Memegang View satu baris |
| `Adapter` | Membuat baris dan mengisinya dengan data |

## Menyiapkan proyek

Lanjutkan proyek [artikel sebelumnya](toolbar-menu-dialog-snackbar.md) (sebaiknya salin dulu foldernya). Tambahkan library-nya di dua file, lalu **Sync Now**:

```toml title="gradle/libs.versions.toml"
[versions]
recyclerview = "1.4.0"

[libraries]
recyclerview = { group = "androidx.recyclerview", name = "recyclerview", version.ref = "recyclerview" }
```

```kotlin title="app/build.gradle.kts"
implementation(libs.recyclerview)
```

Ubah juga versi Java menjadi 17, supaya kita bisa memakai `record`:

```kotlin title="app/build.gradle.kts"
--8<-- "daftar-bacaan-recycler/app/build.gradle.kts:31:34"
```

File barunya adalah `Buku`, `BukuAdapter`, dan `baris_buku.xml`:

![Daftar file proyek Daftar Bacaan versi RecyclerView di panel Android](../../assets/images/java/studio-daftar-bacaan-recycler-file.png)

## Data

```java title="Buku.java"
--8<-- "daftar-bacaan-recycler/app/src/main/java/id/belajarandroid/daftarbacaan/Buku.java:3:9"
```

`record` otomatis punya `equals`, yang nanti dipakai untuk membandingkan. Isinya tidak bisa diubah, jadi mencentang buku berarti membuat objek baru. Alasannya dijelaskan di bagian `DiffUtil`.

`id` membedakan dua buku yang judulnya sama.

## Tampilan satu baris

```xml title="layout/baris_buku.xml"
--8<-- "daftar-bacaan-recycler/app/src/main/res/layout/baris_buku.xml:2:10"
```

`minHeight` 56dp membuat baris mudah disentuh. Tinggi baris jangan `match_parent`, karena satu baris akan memenuhi layar.

`RecyclerView`-nya sendiri:

```xml title="layout/activity_main.xml"
--8<-- "daftar-bacaan-recycler/app/src/main/res/layout/activity_main.xml:26:32"
```

`tools:listitem` hanya untuk pratinjau di editor.

Berkat baris itu, preview menampilkan contoh daftar walaupun datanya belum ada:

![activity_main.xml di mode Split dengan RecyclerView berisi baris contoh](../../assets/images/java/studio-daftar-bacaan-recycler.png)

## Adapter

```java title="BukuAdapter.java"
--8<-- "daftar-bacaan-recycler/app/src/main/java/id/belajarandroid/daftarbacaan/BukuAdapter.java:16:73"
```

Yang penting:

- **`onCreateViewHolder`** dipanggil hanya saat baris baru dibutuhkan.
- **`onBindViewHolder`** dipanggil setiap kali baris diisi. Karena barisnya bekas dipakai buku lain, **setel semua keadaannya**, termasuk `setChecked(false)`.
- **Klik dipasang di konstruktor `Pemegang`**, sekali per baris. Posisinya baru ditanyakan saat diklik, karena bisa berubah. `NO_POSITION` berarti barisnya sedang dihapus.
- Adapter tidak mengubah data. Ia hanya memberi tahu Activity lewat `Consumer<Buku>`.

Kotak centang memakai `setOnClickListener`, bukan `setOnCheckedChangeListener`. Listener yang kedua juga terpanggil oleh `setChecked` saat baris dipakai ulang, sehingga buku yang tidak disentuh bisa ikut berubah.

### DiffUtil

`submitList` membandingkan daftar lama dan baru, lalu hanya memperbarui baris yang berbeda, lengkap dengan animasinya:

- `areItemsTheSame`: apakah ini buku yang sama? Bandingkan `id`.
- `areContentsTheSame`: apakah isinya sama? Bandingkan seluruhnya.

Karena itu daftar yang dikirim harus **objek baru**. Kalau daftar yang sama diubah lalu dikirim lagi, `ListAdapter` menganggap tidak ada perubahan dan layar tidak berubah.

## Activity

```java title="MainActivity.java"
--8<-- "daftar-bacaan-recycler/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java:78:83"
```

```java title="MainActivity.java"
--8<-- "daftar-bacaan-recycler/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java:97:100"
```

Alurnya selalu sama: ubah `daftar`, lalu panggil `tampilkan()`.

### Menghapus dengan geseran

`ItemTouchHelper` mengenali gerakan menggeser:

```java title="MainActivity.java"
--8<-- "daftar-bacaan-recycler/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java:183:199"
```

Angka `0` berarti baris tidak bisa dipindah urutannya. `START | END` mengizinkan geseran ke dua arah.

```java title="MainActivity.java"
--8<-- "daftar-bacaan-recycler/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java:102:108"
```

**Urungkan** mengembalikan satu buku itu saja, bukan seluruh daftar lama. Kalau seluruh daftar dikembalikan, centang yang dibuat setelah penghapusan ikut batal. `Math.min` berjaga-jaga kalau daftarnya sudah memendek.

!!! warning "Geseran tidak terlihat"
    Pengguna tidak tahu barisnya bisa digeser, dan pengguna TalkBack sulit melakukannya. Di aplikasi sungguhan, sediakan juga tombol atau menu hapus.

### Bertahan saat diputar

`onSaveInstanceState` menyimpan `id`, judul, dan centang sebagai tiga array. Posisi guliran disimpan sendiri oleh `RecyclerView`. Data ini tetap hilang kalau aplikasinya ditutup dari daftar aplikasi terbaru; penyimpanan permanen dibahas mulai dari [SharedPreferences](../data-lokal/sharedpreferences.md).

## Membuktikan pemakaian ulang

Pilih **⋮ > Isi 50 contoh**, buka Logcat, lalu saring dengan `tag:Bacaan`. Di emulator kami, dengan 51 buku:

| Keadaan | Baris yang dibuat |
|---|---|
| Daftar baru tampil | 16 |
| Setelah digulir ke bawah | 19 |

Jadi 51 buku cukup dilayani 19 baris.

## Percobaan

| Langkah | Hasil |
|---|---|
| Centang beberapa buku, lalu gulir jauh dan kembali | Centangnya tidak berpindah |
| Geser satu buku | Hilang, dan Snackbar muncul |
| Centang buku lain, lalu **Urungkan** | Buku kembali ke tempatnya, centang tadi tetap ada |
| Gulir ke bawah, lalu putar HP | Posisinya tetap |

## Kalau ada masalah

- **Daftar kosong:** `layoutManager` belum diisi, atau `submitList` belum dipanggil.
- **Centang muncul di buku yang salah:** `onBindViewHolder` tidak menyetel semua keadaan.
- **Layar tidak berubah setelah data diubah:** kirim salinan baru ke `submitList`.
- **`record` ditolak kompiler:** versi Java di `compileOptions` belum 17.

## Latihan

1. Coret judul buku yang sudah selesai.
2. Tampilkan daftarnya dalam dua kolom.

??? success "Petunjuk"
    1. Di `onBindViewHolder`, ubah `getPaintFlags()` dengan `Paint.STRIKE_THRU_TEXT_FLAG`. Jangan lupa menghapus coretan untuk buku yang belum selesai.
    2. Ganti `layoutManager` menjadi `GridLayoutManager` dan tambahkan `app:spanCount="2"`.

## Ringkasan

- Baris dipakai ulang, jadi `onBindViewHolder` harus menyetel semua keadaan.
- `ListAdapter` dan `DiffUtil` memperbarui baris yang berubah saja.
- Data yang tidak bisa diubah membuat perbandingan bisa dipercaya.

Berikutnya: [Fragment dan navigasi](fragment-dan-navigasi.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "daftar-bacaan-recycler/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java"
    ```

??? example "Buku.java"
    ```java title="Buku.java"
    --8<-- "daftar-bacaan-recycler/app/src/main/java/id/belajarandroid/daftarbacaan/Buku.java"
    ```

??? example "BukuAdapter.java"
    ```java title="BukuAdapter.java"
    --8<-- "daftar-bacaan-recycler/app/src/main/java/id/belajarandroid/daftarbacaan/BukuAdapter.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "daftar-bacaan-recycler/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_buku.xml"
    ```xml title="layout/baris_buku.xml"
    --8<-- "daftar-bacaan-recycler/app/src/main/res/layout/baris_buku.xml"
    ```

??? example "layout/dialog_tambah.xml"
    ```xml title="layout/dialog_tambah.xml"
    --8<-- "daftar-bacaan-recycler/app/src/main/res/layout/dialog_tambah.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "daftar-bacaan-recycler/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "daftar-bacaan-recycler/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "daftar-bacaan-recycler/app/src/main/res/values/themes.xml"
    ```

??? example "drawable/ic_tambah.xml"
    ```xml title="drawable/ic_tambah.xml"
    --8<-- "daftar-bacaan-recycler/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "daftar-bacaan-recycler/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "daftar-bacaan-recycler/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "daftar-bacaan-recycler/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/daftar-bacaan-recycler`](https://github.com/topekox/materi-android/tree/main/android/daftar-bacaan-recycler).

## Referensi

- [Create dynamic lists with RecyclerView](https://developer.android.com/develop/ui/views/layout/recyclerview)
- [ListAdapter](https://developer.android.com/reference/androidx/recyclerview/widget/ListAdapter)
- [ItemTouchHelper](https://developer.android.com/reference/androidx/recyclerview/widget/ItemTouchHelper)
