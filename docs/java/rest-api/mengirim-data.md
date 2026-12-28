# Mengirim, mengubah, dan menghapus data

Aplikasi Kebun baru bisa membaca. Sekarang kita tambahkan formulir untuk menambah, mengubah, dan menghapus tanaman di server.

=== "Ditolak server"

    ![Formulir dengan pesan Sudah ada tanaman bernama kaktus](../../assets/images/java/kebun-ditolak.png){ width="270" }

=== "Sedang mengirim"

    ![Garis memuat bergerak dan tombol Simpan tidak bisa ditekan](../../assets/images/java/kebun-sibuk.png){ width="270" }

=== "Konfirmasi hapus"

    ![Dialog konfirmasi untuk menghapus tanaman](../../assets/images/java/kebun-hapus.png){ width="270" }

**Yang akan kamu pelajari:**

- mengirim objek Java sebagai JSON
- memakai `POST`, `PUT`, dan `DELETE`
- menampilkan alasan penolakan dari server
- mencegah data terkirim dua kali

!!! note "Sebelum mulai"
    Nyalakan server kebun dan jalankan `adb reverse` seperti di [Mengambil data dengan Retrofit](retrofit.md#menyalakan-server). Datanya kembali seperti semula setiap kali server dijalankan ulang.

## Empat metode HTTP

| Metode | Alamat | Artinya | Jawaban kalau berhasil |
|---|---|---|---|
| `GET` | `/tanaman` | Baca semua | `200` dan daftarnya |
| `POST` | `/tanaman` | Buat baru | `201` dan data yang dibuat |
| `PUT` | `/tanaman/2` | Ganti isi nomor 2 | `200` dan data terbaru |
| `DELETE` | `/tanaman/2` | Hapus nomor 2 | `204`, tanpa isi |

Kalau ditolak, server ini menjawab dengan `404` (tidak ditemukan), `409` (nama sudah dipakai), atau `422` (isinya tidak sah), beserta alasannya:

```json
{"pesan": "Sudah ada tanaman bernama kaktus."}
```

Bentuk jawaban gagal ditentukan pembuat server, jadi selalu baca dokumentasi API yang kamu pakai.

## Menyiapkan proyek

Lanjutkan proyek [Retrofit](retrofit.md) (salin dulu foldernya). Tidak ada library baru untuk aplikasinya. Untuk test, tambahkan `androidx.arch.core:core-testing`.

![Daftar file proyek di panel Android, dengan FormulirViewModel.java terbuka](../../assets/images/java/studio-kebun-ubah-java-file.png)

## Yang dikirim

```java title="TanamanKiriman.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/TanamanKiriman.java:5:8"
```

Kenapa tidak memakai `Tanaman` saja? Karena tanaman baru belum punya `id`. Nomor itu ditentukan server, supaya dua HP tidak membuat nomor yang sama.

```java title="KebunApi.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/KebunApi.java:19:26"
```

- `@Body` mengubah objek menjadi JSON.
- `@Path("id")` mengisi `{id}` di alamat.
- `Call<Void>` dipakai karena `DELETE` dijawab tanpa isi.

## Membaca alasan penolakan

Saat gagal, `body()` berisi `null`. Alasannya ada di `errorBody()`:

```java title="PembacaGalat.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/PembacaGalat.java:26:39"
```

- Isi `errorBody()` hanya bisa dibaca **sekali**.
- Jawaban gagal belum tentu JSON. Proxy atau hosting sering mengirim halaman HTML, jadi kesalahan saat membacanya ditangkap, dan yang tampil adalah kode statusnya.

`Pesan` menampung dua kemungkinan: teks dari server, atau teks dari `strings.xml`. Dengan begitu, ViewModel tidak perlu memegang `Context`.

```java title="Pesan.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/Pesan.java:8:25"
```

## Satu jalur untuk semua kiriman

Menambah, mengubah, dan menghapus punya urutan yang sama: tandai sibuk, kirim, lalu selesai atau gagal. Jadi cukup ditulis sekali:

```java title="FormulirViewModel.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/FormulirViewModel.java:38:41"
```

```java title="FormulirViewModel.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/FormulirViewModel.java:43:45"
```

```java title="FormulirViewModel.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/FormulirViewModel.java:47:72"
```

- `sibuk` membuat ketukan kedua diabaikan. Tanpa ini, mengetuk **Simpan** dua kali bisa membuat dua tanaman.
- Saat **menghapus**, `404` dianggap berhasil. Tujuannya sudah tercapai: tanamannya memang tidak ada lagi.

!!! warning "Gagal mengirim belum tentu belum tersimpan"
    Koneksi bisa putus setelah server menyimpan data, tetapi sebelum jawabannya sampai. Mengulang `PUT` dan `DELETE` aman, karena hasil akhirnya sama. Mengulang `POST` bisa membuat data ganda. Server ini menolaknya lewat nama yang harus berbeda. Untuk pesanan atau pembayaran, dipakai nomor unik dari aplikasi, seperti di [Restoran: aplikasi pembeli](../../proyek/restoran-pembeli.md).

## Formulirnya

Satu layar dipakai untuk menambah dan mengubah. Bedanya hanya `id` yang dikirim lewat Intent:

```java title="FormulirActivity.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/FormulirActivity.java:32:38"
```

```java title="FormulirActivity.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/FormulirActivity.java:80:87"
```

Pemeriksaan isi sengaja dilakukan server. Aplikasi bisa diubah atau dilewati orang, jadi **server harus selalu memeriksa sendiri**. Kamu boleh menambahkan pemeriksaan di aplikasi supaya pesannya lebih cepat muncul, tetapi bukan sebagai pengganti.

Selama mengirim, kedua tombol dimatikan:

```java title="FormulirActivity.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/FormulirActivity.java:89:93"
```

Kalau gagal, layarnya tidak ditutup, jadi isian pengguna tidak hilang.

![Layout formulir di mode Split dengan tiga kolom isian](../../assets/images/java/studio-kebun-ubah-java.png)

## Memperbarui daftar

Setelah formulir ditutup, daftar harus dimuat lagi. Pemanggilannya dipindah dari constructor ViewModel ke `onStart`:

```java title="MainActivity.java"
--8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/MainActivity.java:49:54"
```

`onStart` juga berjalan saat pengguna kembali dari aplikasi lain, jadi perubahan dari HP lain ikut terlihat.

## Menguji pengirimannya

`takeRequest()` memperlihatkan apa yang benar-benar dikirim:

```java title="KebunApiTest.java"
--8<-- "kebun-ubah-java/app/src/test/java/id/belajarandroid/kebun/KebunApiTest.java:55:66"
```

Ketukan ganda juga bisa diuji. Jawaban server ditunda 300 milidetik, lalu dihitung berapa permintaan yang sampai:

```java title="FormulirViewModelTest.java"
--8<-- "kebun-ubah-java/app/src/test/java/id/belajarandroid/kebun/FormulirViewModelTest.java:70:80"
```

Jawaban datang di thread lain, jadi test harus menunggunya lewat [`Menunggu.sampai`](#kode-lengkap).

## Percobaan

1. Tambah tanaman bernama `kaktus`. Server menolak, karena huruf besar dan kecil dianggap sama.
2. Ganti namanya, lalu simpan. Tanaman baru muncul di daftar.
3. Ketuk salah satu tanaman, ubah jarak siramnya, lalu simpan.
4. Buka satu tanaman, hentikan server dengan ++ctrl+c++, lalu ketuk **Simpan**. Isianmu tetap ada. Nyalakan server, lalu simpan lagi.
5. Hapus satu tanaman. Terminal mencatat `DELETE ... -> 204`.

## Kalau ada masalah

- **`409` saat mengubah tanaman:** nama itu dipakai tanaman lain.
- **`404` saat menyimpan perubahan:** server baru dijalankan ulang, jadi tanaman tambahanmu sudah hilang. Kembali, lalu muat ulang daftarnya.
- **Isi JSON kosong di server pada versi rilis:** `@Keep` belum dipasang di `TanamanKiriman`.

??? question "Apa bedanya PUT dan PATCH?"
    `PUT` mengganti seluruh isinya, jadi semua kolom harus dikirim. `PATCH` hanya mengirim kolom yang berubah. Retrofit juga punya `@PATCH`, tetapi server ini tidak mendukungnya.

## Latihan

1. Tampilkan sisa huruf di kolom nama, paling banyak 40.
2. Minta konfirmasi kalau pengguna menekan kembali saat isiannya sudah diubah.

??? success "Petunjuk"
    1. Di `TextInputLayout`, pakai `app:counterEnabled="true"` dan `app:counterMaxLength="40"`.
    2. Daftarkan `OnBackPressedCallback`, bandingkan `bacaKolom()` dengan isi awal, lalu tampilkan dialog. Record sudah punya `equals`.

## Ringkasan

- `POST` membuat, `PUT` mengganti, dan `DELETE` menghapus.
- Alasan penolakan dibaca dari `errorBody()`.
- Abaikan ketukan kedua selama pengiriman pertama belum selesai.
- Server wajib memeriksa data sendiri.

Selanjutnya: [Menangani loading dan error](loading-dan-error.md).

## Kode lengkap

??? example "KebunApi.java"
    ```java title="KebunApi.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/KebunApi.java"
    ```

??? example "Tanaman.java"
    ```java title="Tanaman.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/Tanaman.java"
    ```

??? example "TanamanKiriman.java"
    ```java title="TanamanKiriman.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/TanamanKiriman.java"
    ```

??? example "Pesan.java"
    ```java title="Pesan.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/Pesan.java"
    ```

??? example "PembacaGalat.java"
    ```java title="PembacaGalat.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/PembacaGalat.java"
    ```

??? example "FormulirViewModel.java"
    ```java title="FormulirViewModel.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/FormulirViewModel.java"
    ```

??? example "FormulirActivity.java"
    ```java title="FormulirActivity.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/FormulirActivity.java"
    ```

??? example "KlienKebun.java"
    ```java title="KlienKebun.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/KlienKebun.java"
    ```

??? example "KebunViewModel.java"
    ```java title="KebunViewModel.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java"
    ```

??? example "TanamanAdapter.java"
    ```java title="TanamanAdapter.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/TanamanAdapter.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kebun-ubah-java/app/src/main/java/id/belajarandroid/kebun/MainActivity.java"
    ```

??? example "KebunApiTest.java"
    ```java title="KebunApiTest.java"
    --8<-- "kebun-ubah-java/app/src/test/java/id/belajarandroid/kebun/KebunApiTest.java"
    ```

??? example "FormulirViewModelTest.java"
    ```java title="FormulirViewModelTest.java"
    --8<-- "kebun-ubah-java/app/src/test/java/id/belajarandroid/kebun/FormulirViewModelTest.java"
    ```

??? example "Menunggu.java"
    ```java title="Menunggu.java"
    --8<-- "kebun-ubah-java/app/src/test/java/id/belajarandroid/kebun/Menunggu.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kebun-ubah-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_tanaman.xml"
    ```xml title="layout/baris_tanaman.xml"
    --8<-- "kebun-ubah-java/app/src/main/res/layout/baris_tanaman.xml"
    ```

??? example "layout/activity_formulir.xml"
    ```xml title="layout/activity_formulir.xml"
    --8<-- "kebun-ubah-java/app/src/main/res/layout/activity_formulir.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "kebun-ubah-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kebun-ubah-java/app/src/main/res/values/strings.xml"
    ```

??? example "xml/izin_server.xml"
    ```xml title="xml/izin_server.xml"
    --8<-- "kebun-ubah-java/app/src/main/res/xml/izin_server.xml"
    ```

??? example "drawable/ic_muat.xml"
    ```xml title="drawable/ic_muat.xml"
    --8<-- "kebun-ubah-java/app/src/main/res/drawable/ic_muat.xml"
    ```

??? example "drawable/ic_tambah.xml"
    ```xml title="drawable/ic_tambah.xml"
    --8<-- "kebun-ubah-java/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kebun-ubah-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kebun-ubah-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kebun-ubah-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/kebun-ubah-java`](https://github.com/topekox/materi-android/tree/main/android/kebun-ubah-java).

## Referensi

- [Retrofit: declarations](https://lysine.dev/retrofit/declarations/)
- [HTTP request methods](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Methods)
- [MockWebServer](https://github.com/square/okhttp/tree/parent-4.12.0/mockwebserver)
