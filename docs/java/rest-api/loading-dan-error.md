# Menangani loading dan error

Pesan "tidak bisa dimuat" belum membantu pengguna: apa yang salah, dan harus berbuat apa? Di artikel ini, setiap kegagalan punya pesan sendiri, ada tombol **Coba lagi**, dan daftar yang sudah tampil tidak ikut hilang.

=== "Gagal pertama kali"

    ![Pesan Server sedang bermasalah dengan tombol Coba lagi](../../assets/images/java/kebun-coba-lagi.png){ width="270" }

=== "Gagal menyegarkan"

    ![Daftar tetap tampil dengan Snackbar Server sedang bermasalah](../../assets/images/java/kebun-snackbar.png){ width="270" }

**Yang akan kamu pelajari:**

- menyatukan keadaan layar dalam satu tipe
- menerjemahkan exception menjadi pesan yang jelas
- memasang batas waktu
- menyegarkan daftar dengan menariknya ke bawah

!!! note "Sebelum mulai"
    Nyalakan server kebun dan jalankan `adb reverse` seperti di [Mengambil data dengan Retrofit](retrofit.md#menyalakan-server). Datanya kembali seperti semula setiap kali server dijalankan ulang.

## Masalahnya: tiga LiveData

Sebelumnya, ViewModel punya `daftar`, `memuat`, dan `gagal` yang terpisah. Ketiganya bisa saling bertentangan, misalnya `memuat` dan `gagal` sama-sama `true`. Kita ganti dengan **satu** keadaan:

```java title="KeadaanDaftar.java"
--8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/KeadaanDaftar.java:5:17"
```

`sealed interface` membatasi isinya hanya tiga record itu. Setiap record membawa data yang dibutuhkannya: `Gagal` pasti punya pesan, dan `Berhasil` pasti punya daftar.

```mermaid
stateDiagram-v2
    [*] --> Memuat
    Memuat --> Berhasil: data datang
    Memuat --> Gagal: tidak ada data
    Gagal --> Memuat: Coba lagi
    Berhasil --> Berhasil: segarkan, berhasil atau gagal
```

Perhatikan panah terakhir: dari `Berhasil` tidak ada jalan ke `Gagal`. Daftar yang sudah tampil lebih berguna daripada layar kosong berisi pesan.

## Menyiapkan proyek

Lanjutkan proyek [Mengirim data](mengirim-data.md) (salin dulu foldernya), lalu tambahkan library untuk gerakan tarik ke bawah:

```toml title="gradle/libs.versions.toml"
[versions]
swiperefreshlayout = "1.2.0"

[libraries]
swiperefreshlayout = { group = "androidx.swiperefreshlayout", name = "swiperefreshlayout", version.ref = "swiperefreshlayout" }
```

![Daftar file proyek di panel Android, dengan KeadaanDaftar.java terbuka](../../assets/images/java/studio-kebun-tangguh-java-file.png)

## Memindahkan keadaan

```java title="KebunViewModel.java"
--8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java:42:68"
```

```java title="KebunViewModel.java"
--8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java:70:79"
```

```java title="KebunViewModel.java"
--8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java:81:84"
```

`instanceof KeadaanDaftar.Berhasil berhasil` memeriksa tipe sekaligus membuat variabelnya, tanpa cast. Fitur ini tersedia mulai Java 16.

Kegagalan menyegarkan punya LiveData sendiri, karena pesannya hanya perlu muncul **sekali**. Setelah Snackbar tampil, Activity memanggil `pesanSudahTampil()`. Tanpa itu, Snackbar-nya muncul lagi setiap kali layar diputar.

## Pesan yang sesuai penyebabnya

```java title="PembacaGalat.java"
--8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/PembacaGalat.java:43:55"
```

| Penyebab | Contohnya | Pesan |
|---|---|---|
| `InterruptedIOException` | Batas waktu habis | Server terlalu lama menjawab |
| `IOException` lain | Internet mati, server mati | Tidak bisa terhubung ke server |
| Selain `IOException`, atau `MalformedJsonException` | Jawabannya bukan JSON | Jawaban server tidak bisa dibaca |
| Server menolak | Kode `500` | Pesan dari server, atau kodenya |

`MalformedJsonException` mudah terlewat. Ia turunan `IOException`, jadi tanpa pemeriksaan khusus, JSON yang rusak dilaporkan sebagai masalah koneksi. Contoh nyatanya Wi-Fi umum yang membalas semua permintaan dengan halaman masuk.

Rincian teknisnya tetap dicatat di Logcat, tidak ditampilkan ke pengguna.

## Batas waktu

```java title="KlienKebun.java"
--8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/KlienKebun.java:33:36"
```

- `connectTimeout`: waktu paling lama untuk tersambung.
- `callTimeout`: waktu paling lama untuk seluruh permintaan. Bawaannya **tanpa batas**, jadi sebaiknya selalu diisi.

Tempelkan ke Retrofit dengan `.client(klien)`. Aplikasi memakai 10 detik. Test memakai waktu yang jauh lebih pendek.

!!! warning "Jangan menyaring kegagalan dengan isCanceled()"
    Saat batas waktu habis, OkHttp menghentikan permintaannya dengan cara **membatalkannya**, jadi `call.isCanceled()` juga bernilai `true`. Kalau `onFailure` mengabaikan semua yang `isCanceled()`, lingkaran memuat berputar selamanya. Karena itu, yang diperiksa adalah `call == panggilan`: apakah kegagalan ini milik permintaan terbaru?

## Tarik untuk menyegarkan

`SwipeRefreshLayout` membungkus daftar beserta pesannya:

```xml title="layout/activity_main.xml"
<androidx.swiperefreshlayout.widget.SwipeRefreshLayout
    android:id="@+id/tarikSegarkan"
    android:layout_width="match_parent"
    android:layout_height="0dp"
    android:layout_weight="1">
```

```java title="MainActivity.java"
--8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/MainActivity.java:42:43"
```

Lingkarannya tidak berhenti sendiri. `setRefreshing(false)` harus dipanggil setelah selesai, dan itu sudah diurus oleh `tampilkan`:

```java title="MainActivity.java"
--8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/MainActivity.java:71:88"
```

Menu **Muat ulang** tetap ada, karena gerakan menarik sulit dilakukan sebagian pengguna, misalnya yang memakai TalkBack.

![Layout utama di mode Split dengan SwipeRefreshLayout](../../assets/images/java/studio-kebun-tangguh-java.png)

## Menguji kegagalan

Kegagalan sulit dipicu dengan tangan, tetapi mudah dengan `MockWebServer`:

```java title="KebunViewModelTest.java"
--8<-- "kebun-tangguh-java/app/src/test/java/id/belajarandroid/kebun/KebunViewModelTest.java:68:79"
```

Batas waktu diuji dengan server yang sengaja terlambat:

```java title="KebunViewModelTest.java"
--8<-- "kebun-tangguh-java/app/src/test/java/id/belajarandroid/kebun/KebunViewModelTest.java:49:57"
```

`PembacaGalat` memanggil `Log.w`, yang tidak tersedia di unit test. Izinkan di Gradle:

```kotlin title="app/build.gradle.kts"
testOptions {
    unitTests.isReturnDefaultValues = true
}
```

## Percobaan

Perintah berikut diketik di terminal server, lalu Enter.

1. Ketik `error`, tutup aplikasi, lalu buka lagi. Pesan dari server dan tombol **Coba lagi** muncul.
2. Ketik `normal`, lalu ketuk **Coba lagi**. Daftarnya tampil.
3. Ketik `error`, lalu tarik daftarnya ke bawah. Daftar tetap ada, dan Snackbar muncul.
4. Ketik `lambat`, lalu tarik lagi. Lingkarannya berputar 4 detik.
5. Hentikan server dengan ++ctrl+c++, lalu tarik lagi. Pesannya "Tidak bisa terhubung ke server."

## Kalau ada masalah

- **Lingkarannya berputar terus:** ada jalur yang tidak memanggil `setRefreshing(false)`, atau kegagalannya disaring dengan `isCanceled()`.
- **Menguji "server mati" dengan `adb reverse --remove-all`, tetapi data tetap datang:** koneksi yang sudah terbuka masih dipakai OkHttp. Hentikan servernya, bukan terowongannya.
- **`Method w in android.util.Log not mocked`:** `isReturnDefaultValues` belum dipasang.

??? question "Perlukah memeriksa koneksi internet lebih dulu?"
    Tidak perlu. HP bisa tersambung ke Wi-Fi yang tidak punya internet, atau koneksinya putus sedetik setelah diperiksa. Langsung kirim permintaannya, lalu tangani kegagalannya.

## Latihan

1. Ubah batas waktu di `buat(String)` menjadi `3_000`, lalu uji dengan mode `lambat`. Pesan apa yang muncul?
2. Tambahkan pesan khusus untuk kode `401`, "Kamu harus masuk dulu".

??? success "Petunjuk"
    1. Server menunggu 4 detik, jadi yang muncul "Server terlalu lama menjawab."
    2. Di `dari(Response)`, periksa `jawaban.code() == 401` sebelum membaca `errorBody()`.

## Ringkasan

- Satu `sealed interface` mencegah keadaan layar yang bertentangan.
- Data yang sudah tampil jangan dibuang karena penyegarannya gagal.
- `callTimeout` tidak dibatasi secara bawaan, jadi isilah sendiri.
- Uji kegagalan dengan `MockWebServer`, bukan dengan menunggu server rusak.

Selanjutnya: [Menampilkan gambar dari internet](gambar-dari-internet.md).

## Kode lengkap

??? example "KeadaanDaftar.java"
    ```java title="KeadaanDaftar.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/KeadaanDaftar.java"
    ```

??? example "KebunViewModel.java"
    ```java title="KebunViewModel.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java"
    ```

??? example "Pesan.java"
    ```java title="Pesan.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/Pesan.java"
    ```

??? example "PembacaGalat.java"
    ```java title="PembacaGalat.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/PembacaGalat.java"
    ```

??? example "KlienKebun.java"
    ```java title="KlienKebun.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/KlienKebun.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/MainActivity.java"
    ```

??? example "KebunApi.java"
    ```java title="KebunApi.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/KebunApi.java"
    ```

??? example "Tanaman.java"
    ```java title="Tanaman.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/Tanaman.java"
    ```

??? example "TanamanKiriman.java"
    ```java title="TanamanKiriman.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/TanamanKiriman.java"
    ```

??? example "TanamanAdapter.java"
    ```java title="TanamanAdapter.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/TanamanAdapter.java"
    ```

??? example "FormulirViewModel.java"
    ```java title="FormulirViewModel.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/FormulirViewModel.java"
    ```

??? example "FormulirActivity.java"
    ```java title="FormulirActivity.java"
    --8<-- "kebun-tangguh-java/app/src/main/java/id/belajarandroid/kebun/FormulirActivity.java"
    ```

??? example "KebunViewModelTest.java"
    ```java title="KebunViewModelTest.java"
    --8<-- "kebun-tangguh-java/app/src/test/java/id/belajarandroid/kebun/KebunViewModelTest.java"
    ```

??? example "FormulirViewModelTest.java"
    ```java title="FormulirViewModelTest.java"
    --8<-- "kebun-tangguh-java/app/src/test/java/id/belajarandroid/kebun/FormulirViewModelTest.java"
    ```

??? example "KebunApiTest.java"
    ```java title="KebunApiTest.java"
    --8<-- "kebun-tangguh-java/app/src/test/java/id/belajarandroid/kebun/KebunApiTest.java"
    ```

??? example "Menunggu.java"
    ```java title="Menunggu.java"
    --8<-- "kebun-tangguh-java/app/src/test/java/id/belajarandroid/kebun/Menunggu.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kebun-tangguh-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_tanaman.xml"
    ```xml title="layout/baris_tanaman.xml"
    --8<-- "kebun-tangguh-java/app/src/main/res/layout/baris_tanaman.xml"
    ```

??? example "layout/activity_formulir.xml"
    ```xml title="layout/activity_formulir.xml"
    --8<-- "kebun-tangguh-java/app/src/main/res/layout/activity_formulir.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "kebun-tangguh-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kebun-tangguh-java/app/src/main/res/values/strings.xml"
    ```

??? example "xml/izin_server.xml"
    ```xml title="xml/izin_server.xml"
    --8<-- "kebun-tangguh-java/app/src/main/res/xml/izin_server.xml"
    ```

??? example "drawable/ic_muat.xml"
    ```xml title="drawable/ic_muat.xml"
    --8<-- "kebun-tangguh-java/app/src/main/res/drawable/ic_muat.xml"
    ```

??? example "drawable/ic_tambah.xml"
    ```xml title="drawable/ic_tambah.xml"
    --8<-- "kebun-tangguh-java/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kebun-tangguh-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kebun-tangguh-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kebun-tangguh-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/kebun-tangguh-java`](https://github.com/topekox/materi-android/tree/main/android/kebun-tangguh-java).

## Referensi

- [UI layer](https://developer.android.com/topic/architecture/ui-layer)
- [Swipe-to-refresh](https://developer.android.com/develop/ui/views/touch-and-input/swipe)
- [OkHttp: call timeouts](https://lysine.dev/okhttp/features/calls/)
