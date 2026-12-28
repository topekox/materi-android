# Menampilkan gambar dari internet

Server Kebun juga mengirim alamat gambar untuk setiap tanaman. Kita tampilkan dalam kisi dua kolom dengan library **Glide**.

=== "Gambar tampil"

    ![Empat kartu tanaman bergambar dalam dua kolom](../../assets/images/java/kebun-gambar.png){ width="270" }

=== "Gambar gagal"

    ![Kartu tanaman dengan ikon gambar rusak](../../assets/images/java/kebun-gambar-gagal.png){ width="270" }

Foto kedua diambil dari versi 10.6.5, saat gambarnya belum tersimpan dan server mati.

**Yang akan kamu pelajari:**

- alasan memakai library untuk gambar
- memuat gambar di dalam RecyclerView
- menampilkan pengganti saat memuat dan saat gagal
- memahami cache gambar

!!! note "Sebelum mulai"
    Nyalakan server kebun dan jalankan `adb reverse` seperti di [Mengambil data dengan Retrofit](retrofit.md#menyalakan-server). Datanya kembali seperti semula setiap kali server dijalankan ulang.

## Kenapa memakai library?

Mengunduh gambar terlihat sederhana, tetapi di dalam daftar ada banyak urusan:

- unduhan harus di latar belakang, lalu hasilnya dipasang di main thread
- foto besar harus dikecilkan, supaya memori tidak habis
- baris RecyclerView dipakai ulang, jadi gambar yang terlambat datang bisa muncul di baris yang salah
- gambar yang sama tidak perlu diunduh berkali-kali

Glide mengurus semuanya, ditulis dalam Java, dan dipakai langsung dari Java. Coil, yang dipakai di jalur Kotlin blog ini, dirancang untuk Kotlin.

## Menyiapkan proyek

Lanjutkan proyek [Menangani loading dan error](loading-dan-error.md) (salin dulu foldernya):

```toml title="gradle/libs.versions.toml"
[versions]
glide = "5.0.10"

[libraries]
glide = { group = "com.github.bumptech.glide", name = "glide", version.ref = "glide" }
```

```kotlin title="app/build.gradle.kts"
implementation(libs.glide)
```

![Daftar file proyek di panel Android, dengan TanamanAdapter.java terbuka](../../assets/images/java/studio-kebun-gambar-java-file.png)

## Alamat gambar

Tambahkan `gambar` ke record:

```java title="Tanaman.java"
--8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/Tanaman.java:7:8"
```

Server mengirim alamat pendek, `gambar/1.png`. Bagian depannya ditambahkan aplikasi:

```java title="KlienKebun.java"
--8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/KlienKebun.java:28:31"
```

API lain sering mengirim alamat lengkap. Kalau begitu, method ini tidak dibutuhkan.

## Kartu bergambar

```xml title="layout/baris_tanaman.xml"
--8<-- "kebun-gambar-java/app/src/main/res/layout/baris_tanaman.xml:13:20"
```

- **Tinggi gambarnya tetap**, `130dp`. Dengan `wrap_content`, kartu berubah tinggi saat gambar datang, sehingga daftarnya melompat.
- `contentDescription="@null"` memberi tahu TalkBack bahwa gambar ini hiasan, karena namanya sudah tertulis di bawahnya.
- `scaleType="center"` menjaga ikon pengganti tetap kecil di tengah.

Daftarnya menjadi dua kolom lewat atribut RecyclerView:

```xml title="layout/activity_main.xml"
app:layoutManager="androidx.recyclerview.widget.GridLayoutManager"
app:spanCount="2"
```

![Layout baris di mode Split dengan preview kartu tanaman](../../assets/images/java/studio-kebun-gambar-java.png)

## Memuat gambar

```java title="TanamanAdapter.java"
--8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/TanamanAdapter.java:65:75"
```

| Bagian | Gunanya |
|---|---|
| `with(...)` | Mengikuti lifecycle layar. Unduhan berhenti saat layar ditutup |
| `load(...)` | Alamat gambar |
| `placeholder(...)` | Tampil selama gambar diunduh |
| `error(...)` | Tampil kalau gagal |
| `centerCrop()` | Memenuhi kotak, kelebihannya dipotong |
| `into(...)` | Tempat menaruhnya. Permintaan lama untuk ImageView ini otomatis dibatalkan |

Baris terakhir itulah yang mencegah gambar tertukar saat digulir cepat.

## Cache

Glide mencari gambar secara berurutan:

```mermaid
flowchart LR
    A[Permintaan] --> B{"Ada di memori?"}
    B -- ya --> T[Tampil]
    B -- tidak --> C{"Ada di penyimpanan?"}
    C -- ya --> T
    C -- tidak --> D[Unduh] --> T
```

Buktikan di terminal server: `GET /gambar/1.png` hanya muncul sekali, walaupun aplikasinya ditutup dan dibuka lagi.

!!! warning "Alamat sama, gambar baru"
    Glide memakai alamat sebagai kunci. Kalau server mengganti gambar tanpa mengganti alamatnya, aplikasi tetap menampilkan yang lama. Solusinya, server memberi alamat baru, misalnya `gambar/1.png?v=2`.

## Percobaan

1. Hapus data aplikasi lewat **Settings > Apps > Kebun > Storage**, lalu ketik `lambat` di terminal server. Saat dibuka, ikon pengganti terlihat dulu sebelum gambarnya.
2. Ketik `normal`, lalu tutup dan buka aplikasi. Gambar langsung tampil, tanpa `GET /gambar` baru di terminal.
3. Tambah tanaman baru. Gambarnya dipilihkan server.

## Kalau ada masalah

- **Semua gambar menjadi ikon rusak:** cari `Glide` di Logcat. Biasanya alamatnya salah, atau HTTP belum diizinkan.
- **Gambar tampil kecil di tengah:** `centerCrop()` belum dipanggil.
- **`You cannot start a load for a destroyed activity`:** gambar dimuat setelah layar ditutup. Pakai `Glide.with(view)`, dan jangan memanggilnya dari callback yang terlambat.

??? question "Bagaimana menampilkan gambar berbentuk lingkaran?"
    Ganti `.centerCrop()` dengan `.circleCrop()`.

## Latihan

1. Tampilkan gambar di bagian atas formulir **Ubah tanaman**.
2. Buat tiga kolom saat HP diputar mendatar.

??? success "Petunjuk"
    1. Kirim `tanaman.gambar()` lewat Intent, lalu panggil Glide di `onCreate`. Sembunyikan ImageView saat menambah tanaman baru.
    2. Simpan jumlah kolom sebagai `<integer>` di `values/` dan `values-land/`, lalu pakai `app:spanCount="@integer/kolom"`.

## Ringkasan

- Glide mengunduh, mengecilkan, menyimpan, dan membatalkan gambar.
- Beri ImageView tinggi yang tetap supaya daftar tidak melompat.
- `placeholder` dan `error` membuat keadaan gambar jelas bagi pengguna.
- Gambar baru sebaiknya memakai alamat baru.

Selanjutnya: [Menyimpan data API untuk dipakai offline](data-offline.md).

## Kode lengkap

??? example "TanamanAdapter.java"
    ```java title="TanamanAdapter.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/TanamanAdapter.java"
    ```

??? example "Tanaman.java"
    ```java title="Tanaman.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/Tanaman.java"
    ```

??? example "KlienKebun.java"
    ```java title="KlienKebun.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/KlienKebun.java"
    ```

??? example "KebunApi.java"
    ```java title="KebunApi.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/KebunApi.java"
    ```

??? example "KeadaanDaftar.java"
    ```java title="KeadaanDaftar.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/KeadaanDaftar.java"
    ```

??? example "KebunViewModel.java"
    ```java title="KebunViewModel.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/MainActivity.java"
    ```

??? example "TanamanKiriman.java"
    ```java title="TanamanKiriman.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/TanamanKiriman.java"
    ```

??? example "Pesan.java"
    ```java title="Pesan.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/Pesan.java"
    ```

??? example "PembacaGalat.java"
    ```java title="PembacaGalat.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/PembacaGalat.java"
    ```

??? example "FormulirViewModel.java"
    ```java title="FormulirViewModel.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/FormulirViewModel.java"
    ```

??? example "FormulirActivity.java"
    ```java title="FormulirActivity.java"
    --8<-- "kebun-gambar-java/app/src/main/java/id/belajarandroid/kebun/FormulirActivity.java"
    ```

??? example "KebunViewModelTest.java"
    ```java title="KebunViewModelTest.java"
    --8<-- "kebun-gambar-java/app/src/test/java/id/belajarandroid/kebun/KebunViewModelTest.java"
    ```

??? example "FormulirViewModelTest.java"
    ```java title="FormulirViewModelTest.java"
    --8<-- "kebun-gambar-java/app/src/test/java/id/belajarandroid/kebun/FormulirViewModelTest.java"
    ```

??? example "KebunApiTest.java"
    ```java title="KebunApiTest.java"
    --8<-- "kebun-gambar-java/app/src/test/java/id/belajarandroid/kebun/KebunApiTest.java"
    ```

??? example "Menunggu.java"
    ```java title="Menunggu.java"
    --8<-- "kebun-gambar-java/app/src/test/java/id/belajarandroid/kebun/Menunggu.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kebun-gambar-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_tanaman.xml"
    ```xml title="layout/baris_tanaman.xml"
    --8<-- "kebun-gambar-java/app/src/main/res/layout/baris_tanaman.xml"
    ```

??? example "layout/activity_formulir.xml"
    ```xml title="layout/activity_formulir.xml"
    --8<-- "kebun-gambar-java/app/src/main/res/layout/activity_formulir.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "kebun-gambar-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kebun-gambar-java/app/src/main/res/values/strings.xml"
    ```

??? example "xml/izin_server.xml"
    ```xml title="xml/izin_server.xml"
    --8<-- "kebun-gambar-java/app/src/main/res/xml/izin_server.xml"
    ```

??? example "drawable/ic_muat.xml"
    ```xml title="drawable/ic_muat.xml"
    --8<-- "kebun-gambar-java/app/src/main/res/drawable/ic_muat.xml"
    ```

??? example "drawable/ic_tambah.xml"
    ```xml title="drawable/ic_tambah.xml"
    --8<-- "kebun-gambar-java/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "drawable/ic_gambar.xml"
    ```xml title="drawable/ic_gambar.xml"
    --8<-- "kebun-gambar-java/app/src/main/res/drawable/ic_gambar.xml"
    ```

??? example "drawable/ic_gambar_rusak.xml"
    ```xml title="drawable/ic_gambar_rusak.xml"
    --8<-- "kebun-gambar-java/app/src/main/res/drawable/ic_gambar_rusak.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kebun-gambar-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kebun-gambar-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kebun-gambar-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/kebun-gambar-java`](https://github.com/topekox/materi-android/tree/main/android/kebun-gambar-java).

## Referensi

- [Glide](https://bumptech.github.io/glide/)
- [Glide: caching](https://bumptech.github.io/glide/doc/caching.html)
- [Loading large bitmaps efficiently](https://developer.android.com/topic/performance/graphics/load-bitmap)
