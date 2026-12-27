# WebView

**WebView** adalah View yang menampilkan halaman web di dalam aplikasimu. Bayangkan browser tanpa bilah alamat, tombol kembali, maupun pesan kesalahan. Semua itu harus kita buat sendiri.

Di artikel ini kita membuat pembaca blog yang membuka situs Belajar Android ini.

## Hasil akhir

| Halaman blog | Bantuan tanpa internet | Gagal dimuat | Tema gelap |
|---|---|---|---|
| ![Halaman depan blog di dalam aplikasi](../assets/images/views/baca-blog.png){ width="270" } | ![Halaman bantuan yang tersimpan di aplikasi](../assets/images/views/baca-bantuan.png){ width="270" } | ![Pesan Halaman tidak bisa dibuka dengan tombol Coba lagi](../assets/images/views/baca-gagal.png){ width="270" } | ![Halaman blog dengan tema gelap](../assets/images/views/baca-gelap.png){ width="270" } |

## 1. Kapan memakai WebView?

Ada tiga cara membuka halaman web. WebView sering kali **bukan** yang terbaik:

| Cara | Cocok untuk | Kelebihan |
|---|---|---|
| **Browser**, lewat [Intent](../dasar-android/intent.md) | Tautan ke situs mana saja | Paling mudah dan aman |
| **Custom Tabs** | Tautan yang dibuka sebentar, lalu kembali ke aplikasi | Pengguna tetap masuk ke akunnya |
| **WebView** | Halaman milikmu sendiri: bantuan, ketentuan, artikel | Menyatu dengan aplikasi |

!!! danger "Jangan memakai WebView untuk login ke situs lain"
    Aplikasi bisa membaca semua yang diketik di dalam WebView-nya, jadi pengguna tidak punya alasan untuk percaya. Google bahkan menolak login akun Google di WebView.

Aplikasi yang isinya hanya membungkus sebuah situs juga bisa ditolak Google Play, apalagi kalau situsnya bukan milikmu.

## 2. Menyiapkan proyek

Buat proyek Views baru seperti di [artikel pertama](layout-xml.md#2-menyiapkan-proyek), dengan nama `Baca Blog` dan package `id.belajarandroid.baca`. Nyalakan [View Binding](widget-dan-view-binding.md#2-menyiapkan-proyek). WebView sudah ada di Android, jadi tidak perlu library tambahan.

Tambahkan izin internet:

```xml title="AndroidManifest.xml"
--8<-- "baca-blog/app/src/main/AndroidManifest.xml:4:4"
```

Tanpa izin ini, WebView menampilkan kesalahan `net::ERR_CACHE_MISS`.

![Panel Android menampilkan folder assets, menu, dan layout](../assets/images/views/studio-baca-file.png)

## 3. Layout

Layarnya punya tiga bagian: bilah atas, garis kemajuan, dan wadah berisi WebView.

```xml title="res/layout/activity_baca.xml"
--8<-- "baca-blog/app/src/main/res/layout/activity_baca.xml:10:34"
```

Di dalam wadah yang sama ada `panelGagal`, yang disembunyikan dengan `visibility="gone"` dan hanya muncul saat halaman gagal dimuat.

![activity_baca.xml di mode Split dengan bilah atas dan area WebView](../assets/images/views/studio-baca.png)

Area WebView di editor hanya kotak abu-abu. Halamannya baru terlihat saat aplikasi dijalankan.

Ada dua cara menyembunyikan View:

| Nilai | Terlihat? | Tempatnya |
|---|---|---|
| `invisible` | Tidak | Tetap disediakan |
| `gone` | Tidak | Ikut hilang |

Garis kemajuan memakai `invisible`, supaya halaman di bawahnya tidak naik turun.

Menu di bilah atas berasal dari file `res/menu/menu_baca.xml`, dan dipasang lewat `app:menu`.

## 4. Mengatur WebView

```kotlin title="BacaActivity.kt"
--8<-- "baca-blog/app/src/main/java/id/belajarandroid/baca/BacaActivity.kt:59:76"
```

- **`javaScriptEnabled`**: bawaannya mati. Blog ini membutuhkannya untuk pencarian dan menu.
- **`domStorageEnabled`**: supaya situs bisa mengingat pilihan, misalnya tema.
- **`WebViewClient`**: mengatur **halaman**, yaitu tautan, mulai, selesai, dan gagal.
- **`WebChromeClient`**: mengatur hal **di sekitar** halaman, yaitu judul dan kemajuan.

`@SuppressLint` mematikan peringatan Android Studio soal JavaScript. Peringatannya serius: kode dari situs asing bisa berjalan di dalam aplikasimu. Karena itu, kita memastikan hanya blog sendiri yang terbuka di sini.

## 5. Menyaring tautan

Aturannya ditulis sebagai fungsi Kotlin biasa:

```kotlin title="Tautan.kt"
--8<-- "baca-blog/app/src/main/java/id/belajarandroid/baca/Tautan.kt:8:22"
```

Alamatnya diurai dengan `URI`, lalu nama situsnya dibandingkan **utuh**. Cara yang tampak lebih mudah justru berbahaya:

```kotlin
if ("topekox.my.id" in alamat) // JANGAN
```

Alamat `https://topekox.my.id.example.com` juga mengandung teks itu, padahal situsnya milik orang lain. Kasus ini kita uji:

```kotlin title="TautanTest.kt"
--8<-- "baca-blog/app/src/test/java/id/belajarandroid/baca/TautanTest.kt:20:24"
```

Fungsi itu dipakai setiap kali tautan diketuk:

```kotlin title="BacaActivity.kt"
--8<-- "baca-blog/app/src/main/java/id/belajarandroid/baca/BacaActivity.kt:95:106"
```

- Halaman blog: dibuka di dalam aplikasi.
- Situs lain, email, dan telepon: diserahkan ke aplikasi lain.
- Sisanya, misalnya `intent:`, ditolak. Alamat seperti itu bisa dipakai situs jahat untuk membuka bagian aplikasi lain.

## 6. Tombol kembali

Tanpa pengaturan, tombol kembali langsung menutup aplikasi, meskipun pengguna sudah membuka sepuluh halaman. Kita menangkapnya hanya kalau ada halaman sebelumnya:

```kotlin title="BacaActivity.kt"
--8<-- "baca-blog/app/src/main/java/id/belajarandroid/baca/BacaActivity.kt:29:31"
```

```kotlin title="BacaActivity.kt"
--8<-- "baca-blog/app/src/main/java/id/belajarandroid/baca/BacaActivity.kt:126:128"
```

Saat `isEnabled` bernilai `false`, Android menjalankan perilaku biasanya: keluar dari aplikasi.

## 7. Saat halaman gagal dimuat

WebView punya halaman kesalahan sendiri, tetapi berbahasa Inggris dan membingungkan. Kita menggantinya:

```kotlin title="BacaActivity.kt"
--8<-- "baca-blog/app/src/main/java/id/belajarandroid/baca/BacaActivity.kt:108:124"
```

Dua hal yang mudah terlewat:

- **`isForMainFrame`**: fungsi ini juga dipanggil saat satu gambar gagal dimuat. Tanpa pemeriksaan ini, seluruh halaman tertutup pesan kesalahan hanya karena satu ikon.
- **`onPageFinished` tetap dipanggil** setelah gagal. Karena itu, kita mengingatnya di `gagal`.

Versi pertama kami masih menyisakan judul "Webpage not available" di bilah atas. Judul itu datang dari halaman kesalahan WebView, sehingga `onReceivedTitle` kini mengabaikannya saat `gagal`.

Coba sendiri: nyalakan mode pesawat, lalu pilih **Muat ulang** di menu.

## 8. Halaman di dalam aplikasi

File HTML bisa disimpan di aplikasi, sehingga terbuka tanpa internet. Buat foldernya lewat klik kanan **app > New > Folder > Assets Folder**, lalu simpan file ini:

```html title="assets/bantuan.html"
--8<-- "baca-blog/app/src/main/assets/bantuan.html"
```

Alamatnya `file:///android_asset/bantuan.html`. Perhatikan: `android_asset` tanpa huruf "s", meskipun nama foldernya `assets`.

`color-scheme: light dark` membuat halamannya mengikuti tema gelap HP. Blog ini juga mengikutinya, karena tema aplikasi kita `DayNight`.

!!! tip "Halaman lokal yang lebih rumit"
    Kalau halamannya memuat data atau modul JavaScript, pakai `WebViewAssetLoader` dari library `androidx.webkit`. Untuk teks sederhana, cara di atas cukup.

## 9. Menyimpan dan membersihkan

```kotlin title="BacaActivity.kt"
--8<-- "baca-blog/app/src/main/java/id/belajarandroid/baca/BacaActivity.kt:48:57"
```

`saveState` menyimpan daftar halaman yang sudah dibuka, dan `restoreState` di `onCreate` mengembalikannya. Setelah HP diputar, pengguna tetap di halaman yang sama dan tombol kembali masih bekerja. Halamannya dimuat ulang, jadi isian formulir di halaman web bisa hilang.

WebView memakai banyak memori, sehingga dilepas dan dihancurkan di `onDestroy`.

## Di Compose

Compose tidak punya WebView sendiri. Bungkus dengan `AndroidView`:

```kotlin
AndroidView(
    factory = { konteks -> WebView(konteks).apply { loadUrl(ALAMAT_BLOG) } },
    onRelease = { it.destroy() }
)
```

`AndroidView` bisa dipakai untuk View apa pun, jadi ilmu di bab ini tetap berguna di aplikasi Compose. Potongan ini hanya gambaran dan belum mengatur tautan maupun kesalahan.

## Masalah yang sering muncul

??? failure "net::ERR_CACHE_MISS"
    Izin `INTERNET` belum ditulis di Manifest.

??? failure "net::ERR_CLEARTEXT_NOT_PERMITTED"
    Alamatnya memakai `http://`. Android memblokirnya karena tidak terenkripsi. Pakai `https://`.

??? failure "Tautan malah terbuka di browser"
    `webViewClient` belum dipasang. Tanpa itu, WebView menyerahkan tautan ke aplikasi lain.

??? failure "Halaman tampil, tetapi menunya tidak bekerja"
    Situsnya membutuhkan JavaScript. Nyalakan hanya kalau situs itu milikmu.

??? failure "Halaman kosong"
    Buka Logcat dan cari `chromium`. Kesalahan JavaScript di halaman tertulis di sana.

## Latihan

1. Tambahkan menu **Beranda** yang membuka halaman depan blog.
2. Tambahkan menu **Bagikan** yang membagikan alamat halaman yang sedang dibaca.
3. Tambahkan test: `https://topekox.my.id/halaman-lain/` harus dibuka di luar aplikasi.

??? tip "Petunjuk"
    1. Tambahkan `<item>` di `menu_baca.xml`, lalu panggil `loadUrl(ALAMAT_BLOG)`.
    2. Pakai `Intent.ACTION_SEND` dengan `alamatSekarang()`.
    3. Hasil yang diharapkan `Tujuan.DI_LUAR`, karena jalurnya tidak diawali `/materi-android/`.

## Ringkasan

- Pakai WebView untuk halamanmu sendiri. Selain itu, buka di browser.
- Nyalakan JavaScript hanya untuk situs yang kamu percaya.
- Bandingkan nama situs secara utuh, bukan dengan mencari potongan teks.
- Tombol kembali, kemajuan, dan pesan kesalahan harus dibuat sendiri.

## Kode lengkap

??? example "BacaActivity.kt"
    ```kotlin title="BacaActivity.kt"
    --8<-- "baca-blog/app/src/main/java/id/belajarandroid/baca/BacaActivity.kt"
    ```

??? example "Tautan.kt"
    ```kotlin title="Tautan.kt"
    --8<-- "baca-blog/app/src/main/java/id/belajarandroid/baca/Tautan.kt"
    ```

??? example "TautanTest.kt"
    ```kotlin title="TautanTest.kt"
    --8<-- "baca-blog/app/src/test/java/id/belajarandroid/baca/TautanTest.kt"
    ```

??? example "res/layout/activity_baca.xml"
    ```xml title="res/layout/activity_baca.xml"
    --8<-- "baca-blog/app/src/main/res/layout/activity_baca.xml"
    ```

??? example "res/menu/menu_baca.xml"
    ```xml title="res/menu/menu_baca.xml"
    --8<-- "baca-blog/app/src/main/res/menu/menu_baca.xml"
    ```

??? example "res/values/strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "baca-blog/app/src/main/res/values/strings.xml"
    ```

??? example "res/values/themes.xml"
    ```xml title="res/values/themes.xml"
    --8<-- "baca-blog/app/src/main/res/values/themes.xml"
    ```

??? example "assets/bantuan.html"
    ```html title="assets/bantuan.html"
    --8<-- "baca-blog/app/src/main/assets/bantuan.html"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "baca-blog/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "baca-blog/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "baca-blog/gradle/libs.versions.toml"
    ```

## Referensi

- [WebView](https://developer.android.com/develop/ui/views/layout/webapps/webview)
- [Memilih cara menampilkan konten web](https://developer.android.com/develop/ui/views/layout/webapps)
- [Custom Tabs](https://developer.chrome.com/docs/android/custom-tabs)
- [Risiko tautan yang tidak diperiksa di WebView](https://developer.android.com/privacy-and-security/risks/unsafe-uri-loading)
