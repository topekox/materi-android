# WebView

`WebView` menampilkan halaman web di dalam aplikasi. Kita pakai untuk membaca blog ini:

=== "Beranda"

    ![Beranda blog di dalam aplikasi](../../assets/images/java/baca-beranda.png){ width="270" }

=== "Artikel"

    ![Artikel blog yang dibuka lewat tautan](../../assets/images/java/baca-artikel.png){ width="270" }

=== "Tanpa internet"

    ![Pesan gagal dengan tombol Coba lagi](../../assets/images/java/baca-gagal.png){ width="270" }

**Yang akan kamu pelajari:**

- memuat halaman dan menampilkan kemajuannya
- membatasi alamat yang boleh dibuka di aplikasi
- membuat tombol kembali mengikuti riwayat halaman
- menangani halaman yang gagal dimuat

## Kapan memakai WebView?

| Kebutuhan | Pilihan |
|---|---|
| Menampilkan halaman milikmu di dalam aplikasi | `WebView` |
| Membuka situs orang lain | Browser, lewat `ACTION_VIEW` |
| Login dengan akun Google | Library login resmi. Google menolak login lewat WebView |

Aplikasi yang isinya hanya WebView ke sebuah situs berisiko ditolak Google Play.

## Izin internet

Buat proyek **Empty Views Activity** bernama `Baca Java` dengan package `id.belajarandroid.bacajava`, aktifkan View Binding, lalu tambahkan izin di atas `<application>`:

```xml title="AndroidManifest.xml"
--8<-- "baca-java/app/src/main/AndroidManifest.xml:4:4"
```

Izin ini diberikan otomatis tanpa dialog.

Susunan file setelah artikel ini selesai:

![Daftar file proyek Baca Java di panel Android, termasuk Tautan dan test-nya](../../assets/images/java/studio-baca-java-file.png)

## Memuat halaman

```java title="MainActivity.java"
--8<-- "baca-java/app/src/main/java/id/belajarandroid/bacajava/MainActivity.java:54:64"
```

- JavaScript mati secara bawaan. Nyalakan hanya kalau halamannya butuh dan kamu mempercayainya. `@SuppressLint` menandakan bahwa peringatan soal ini sudah dipertimbangkan.
- `WebViewClient` mengurus perpindahan halaman, sedangkan `WebChromeClient` mengurus hal seperti kemajuan memuat.

Di preview, WebView hanya terlihat sebagai kotak abu-abu. Halamannya baru dimuat saat aplikasi dijalankan:

![activity_main.xml proyek Baca Java di mode Split, dengan WebView sebagai kotak abu-abu](../../assets/images/java/studio-baca-java.png)

## Membatasi alamat

```java title="Tautan.java"
--8<-- "baca-java/app/src/main/java/id/belajarandroid/bacajava/Tautan.java:6:22"
```

Alamatnya diurai dulu dengan `URI`, lalu setiap bagiannya dibandingkan. Memeriksa dengan `alamat.contains("topekox.my.id")` berbahaya, karena `https://topekox.my.id.example.com` ikut lolos. Kasus itu ada di unit test:

```java title="TautanTest.java"
--8<-- "baca-java/app/src/test/java/id/belajarandroid/bacajava/TautanTest.java:8:23"
```

Lalu dipakai setiap kali sebuah tautan diketuk:

```java title="MainActivity.java"
--8<-- "baca-java/app/src/main/java/id/belajarandroid/bacajava/MainActivity.java:85:97"
```

`false` berarti "biarkan WebView membukanya", dan `true` berarti "sudah kutangani".

!!! danger "Jangan sembarangan memakai addJavascriptInterface"
    Method itu membuka kode Java-mu untuk dipanggil JavaScript di halaman. Kalau halaman asing sempat termuat, isinya bisa ikut memanggil. Hindari kalau tidak benar-benar perlu.

## Tombol kembali

Tanpa pengaturan, tombol kembali langsung menutup aplikasi walaupun pengguna sudah membuka beberapa artikel:

```java title="MainActivity.java"
--8<-- "baca-java/app/src/main/java/id/belajarandroid/bacajava/MainActivity.java:32:37"
```

Callback ini awalnya mati (`false`). Keadaannya diperbarui setiap kali riwayat halaman berubah:

```java title="MainActivity.java"
--8<-- "baca-java/app/src/main/java/id/belajarandroid/bacajava/MainActivity.java:118:121"
```

Di halaman pertama, callback mati, sehingga tombol kembali menutup aplikasi seperti biasa.

## Kalau halaman gagal dimuat

```java title="MainActivity.java"
--8<-- "baca-java/app/src/main/java/id/belajarandroid/bacajava/MainActivity.java:99:116"
```

`onReceivedError` dipanggil juga untuk gambar atau skrip yang gagal. `isForMainFrame()` memastikan pesan hanya muncul kalau halaman utamanya yang gagal.

`onReceivedError` tidak dipanggil untuk jawaban server seperti 404. Untuk itu ada `onReceivedHttpError`.

## Saat HP diputar

`saveState` menyimpan riwayat halaman, dan `restoreState` mengembalikannya:

```java title="MainActivity.java"
--8<-- "baca-java/app/src/main/java/id/belajarandroid/bacajava/MainActivity.java:66:68"
```

Riwayat dan alamatnya kembali, tetapi halamannya dimuat ulang. Isian formulir di halaman web bisa hilang.

`destroy()` di `onDestroy` melepaskan memori WebView, yang cukup besar.

## Percobaan

| Langkah | Hasil |
|---|---|
| Buka satu artikel, lalu putar HP | Tetap di artikel itu |
| Tekan tombol kembali | Kembali ke beranda, aplikasi tetap terbuka |
| Ketuk **Material for MkDocs** di kaki halaman | Terbuka di browser |
| Hapus data aplikasi, nyalakan mode pesawat, buka aplikasi | Pesan gagal muncul |
| Matikan mode pesawat, ketuk **Coba lagi** | Halaman tampil |

!!! tip "Halaman tetap muncul tanpa internet?"
    Itu juga terjadi saat kami mencobanya. WebView menyimpan halaman yang baru dibuka di cache. Karena itu, data aplikasinya perlu dihapus dulu: tahan ikon aplikasi > **App info > Storage & cache > Clear storage**.

## Kalau ada masalah

- **`net::ERR_CACHE_MISS` atau `ERR_ACCESS_DENIED`:** izin `INTERNET` belum ditulis.
- **`net::ERR_CLEARTEXT_NOT_PERMITTED`:** alamatnya `http`. Pakai `https`.
- **Menu di halaman tidak bereaksi:** JavaScript belum dinyalakan.
- **Tautan selalu terbuka di browser:** periksa host dan path di `Tautan.milikBlog`.

## Latihan

1. Tampilkan judul halaman di toolbar.
2. Tambahkan menu **Muat ulang**.

??? success "Petunjuk"
    1. Timpa `onReceivedTitle` di `WebChromeClient`, lalu panggil `binding.bilahAtas.setTitle(judul)`.
    2. Ikuti cara di [Toolbar, menu, dialog, dan Snackbar](toolbar-menu-dialog-snackbar.md), lalu panggil `binding.halaman.reload()`.

## Ringkasan

- Buka hanya alamat yang kamu percaya di dalam WebView. Sisanya serahkan ke browser.
- Periksa alamat dengan `URI`, bukan dengan `contains`.
- Tombol kembali, putar layar, dan kegagalan memuat harus ditangani sendiri.

Sub-bab Tampilan selesai. Berikutnya: [Main thread, ExecutorService, dan Handler](../arsitektur/thread-dan-handler.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "baca-java/app/src/main/java/id/belajarandroid/bacajava/MainActivity.java"
    ```

??? example "Tautan.java"
    ```java title="Tautan.java"
    --8<-- "baca-java/app/src/main/java/id/belajarandroid/bacajava/Tautan.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "baca-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "baca-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "baca-java/app/src/main/res/values/themes.xml"
    ```

??? example "TautanTest.java"
    ```java title="TautanTest.java"
    --8<-- "baca-java/app/src/test/java/id/belajarandroid/bacajava/TautanTest.java"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "baca-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "baca-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "baca-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/baca-java`](https://github.com/topekox/materi-android/tree/main/android/baca-java).

## Referensi

- [Build web apps in WebView](https://developer.android.com/develop/ui/views/layout/webapps/webview)
- [Provide custom back navigation](https://developer.android.com/guide/navigation/custom-back)
- [WebViewClient](https://developer.android.com/reference/android/webkit/WebViewClient)
