# Unit Test dengan JUnit

Rp 100.000 dibagi 3 orang. Kalau dihitung dengan pembagian biasa di Java, masing-masing membayar Rp 33.333, dan uang yang terkumpul kurang Rp 1. Kesalahan sekecil ini mudah lolos dari mata, tetapi tidak dari **unit test**.

Di artikel ini kita menguji **Patungan**, aplikasi untuk membagi tagihan:

=== "Hitungan"

    ![Aplikasi Patungan: Rp 100.000 dengan layanan 10%, dibagi 3 orang, masing-masing Rp 36.667](../../assets/images/java/patungan.png){ width="270" }

=== "Riwayat"

    ![Halaman Riwayat dengan dua patungan yang disimpan](../../assets/images/java/patungan-riwayat.png){ width="270" }

**Yang akan kamu pelajari:**

- menulis kode yang mudah diuji
- menemukan dan memperbaiki bug lewat test
- menguji banyak kasus dengan satu method
- menguji ViewModel, penyimpanan, dan waktu tanpa emulator

## Jenis test

| | Unit test | UI test dan test di perangkat |
|---|---|---|
| Folder | `app/src/test` | `app/src/androidTest` |
| Dijalankan di | Komputer | Emulator atau HP |
| Kecepatan | Ribuan pemeriksaan per detik | Beberapa detik per test |
| Cocok untuk | Hitungan, aturan, ViewModel | Tampilan, database, Intent |

Tulis unit test sebanyak mungkin. UI test dibahas di [artikel berikutnya](ui-test.md).

## Aplikasinya

Tampilannya memakai komponen yang sudah dibahas di [Widget dan View Binding](../tampilan/widget-dan-view-binding.md):

![activity_main.xml di mode Split dengan preview layar Patungan](../../assets/images/java/studio-patungan-java.png)

Yang penting untuk pengujian adalah pembagian class-nya:

| Class | Tugasnya | Butuh Android? |
|---|---|---|
| `Patungan` | Aturan membagi tagihan | Tidak |
| `Nominal` | Mengubah teks menjadi rupiah, dan sebaliknya | Tidak |
| `PatunganViewModel` | Keadaan layar | Tidak, kecuali library Lifecycle |
| `RiwayatPreferensi` | Menyimpan riwayat di HP | **Ya** |
| `MainActivity`, `RiwayatActivity` | Menampilkan | **Ya** |

!!! tip "Keluarkan aturan dari Activity"
    Kalau hitungannya ditulis di dalam `setOnClickListener`, satu-satunya cara mengujinya adalah lewat layar. Setelah dipindahkan ke class Java biasa, pengujiannya selesai dalam hitungan milidetik.

## Menyiapkan proyek

JUnit 4 sudah ada di setiap proyek dari template. Tambahkan satu library untuk menguji `LiveData`:

```toml title="gradle/libs.versions.toml"
[versions]
archCore = "2.2.0"

[libraries]
arch-core-testing = { group = "androidx.arch.core", name = "core-testing", version.ref = "archCore" }
```

```kotlin title="app/build.gradle.kts"
testImplementation(libs.junit)
testImplementation(libs.arch.core.testing)
```

`testImplementation` berarti library-nya hanya dipakai saat pengujian, dan tidak ikut masuk ke aplikasi.

Class test diletakkan di package yang sama dengan kode yang diuji. Di panel **Android**, foldernya berwarna hijau dan bertanda `(test)`:

![Panel Android dengan empat file di folder test, dan PatunganTest.java terbuka](../../assets/images/java/studio-patungan-java-file.png)

!!! tip "Membuat class test dengan cepat"
    Letakkan kursor di nama class, lalu tekan ++ctrl+shift+t++ (macOS: ++cmd+shift+t++), dan pilih **Create New Test**. Pilih **JUnit4** dan folder `test`.

## Test pertama

```java title="PatunganTest.java"
--8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/PatunganTest.java:11:16"
```

Hampir semua test terdiri dari tiga langkah:

1. **Siapkan** datanya: 90.000, tanpa layanan, 3 orang.
2. **Jalankan** satu hal: `Patungan.hitung`.
3. **Periksa** hasilnya dengan `assertEquals(yang diharapkan, yang didapat)`.

Nama method-nya menjelaskan aturan yang diuji, karena nama itulah yang pertama terbaca saat test gagal.

`HasilPatungan` adalah `record`, jadi `equals`-nya sudah membandingkan semua isi. Empat angka bisa diperiksa sekaligus:

```java title="PatunganTest.java"
--8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/PatunganTest.java:18:23"
```

## Menemukan bug

Ini versi pertama hitungannya. Bisakah kamu melihat kesalahannya?

```java title="Patungan.java (versi awal)" hl_lines="3"
long layanan = (tagihan * persenLayanan + 50) / 100;
long total = tagihan + layanan;
long perOrang = bagiKeAtas(total / orang, kelipatan) * kelipatan;
```

Dua test di atas hijau. Sekarang tulis kasus yang tidak habis dibagi:

```java title="PatunganTest.java"
--8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/PatunganTest.java:25:31"
```

Klik ▷ di samping nama method, atau jalankan semuanya dari Terminal:

=== "macOS dan Linux"

    ```bash
    ./gradlew testDebugUnitTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat testDebugUnitTest
    ```

Test-nya gagal. Laporannya ada di `app/build/reports/tests/testDebugUnitTest/index.html`:

![Laporan test gagal dengan pesan expected 33334 but was 33333](../../assets/images/java/patungan-uji-gagal.png)

Baca baris pertama, lalu cari baris yang menyebut file test-mu:

```text
java.lang.AssertionError: expected:<33334> but was:<33333>
    at id.belajarandroid.patungan.PatunganTest.uangnyaTidakBolehKurang(PatunganTest.java:29)
```

`total / orang` membuang sisanya. Perbaikannya adalah membulatkan ke atas sejak pembagian pertama:

```java title="Patungan.java" hl_lines="3"
--8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/Patungan.java:17:26"
```

Test-nya hijau, dan tetap tersimpan. Kalau suatu hari bug ini muncul lagi, kita langsung tahu.

!!! question "Mengapa tidak memakai double?"
    `double` tidak bisa menyimpan semua pecahan dengan tepat, misalnya `0.1 + 0.2` menghasilkan `0.30000000000000004`. Untuk uang, pakai `long` dalam satuan terkecil, yaitu rupiah.

## Menguji aturan, bukan hanya contoh

Tiga contoh belum membuktikan bahwa uangnya tidak pernah kurang. Daripada menambah contoh satu per satu, periksa **aturannya** untuk banyak nilai:

```java title="PatunganTest.java"
--8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/PatunganTest.java:48:60"
```

Ada 100.000 kombinasi, dan semuanya selesai dalam waktu kurang dari sedetik. Teks di parameter pertama `assertTrue` tampil saat gagal, supaya kita tahu kasus mana yang salah. Dengan versi awal tadi, test ini juga merah.

## Menguji exception

```java title="PatunganTest.java"
--8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/PatunganTest.java:40:46"
```

`assertThrows` gagal kalau exception-nya **tidak** muncul, dan mengembalikan exception itu supaya isinya bisa diperiksa.

## Banyak kasus dengan satu test

`Nominal.baca` menerima teks yang diketik pengguna. Kasusnya banyak, tetapi cara mengujinya sama. **Test berparameter** menjalankan satu method untuk setiap baris data:

```java title="NominalTest.java"
--8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/NominalTest.java:44:75"
```

- `@Parameters` mengembalikan daftar kasus. Setiap baris diteruskan ke konstruktor.
- `name` menentukan judul di laporan, misalnya `"1.5" ditolak: BUKAN_ANGKA`.
- `@RunWith(Enclosed.class)` di class terluar membuat beberapa kelompok kasus bisa disimpan di satu file.

Menambah kasus baru cukup satu baris. Kasus yang layak dicoba: kosong, nol, negatif, tepat di batas, satu di atas batas, dan yang sangat panjang.

## Menguji ViewModel

`PatunganViewModel` membutuhkan tiga hal, dan semuanya diterima lewat konstruktor:

```java title="PatunganViewModel.java"
--8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/PatunganViewModel.java:28:35"
```

Karena datang dari luar, semuanya bisa diganti saat pengujian:

| Yang dibutuhkan | Di aplikasi | Di test |
|---|---|---|
| `SavedStateHandle` | Dari Android | `new SavedStateHandle()` |
| `RiwayatRepository` | `RiwayatPreferensi` | `RiwayatRepositoryPalsu` |
| `LongSupplier jam` | `System::currentTimeMillis` | `() -> SEKARANG` |

### Repository palsu

```java title="RiwayatRepositoryPalsu.java"
--8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/RiwayatRepositoryPalsu.java:6:25"
```

Class palsu (*fake*) seperti ini benar-benar bekerja, hanya saja menyimpannya di memori. Untuk interface kecil, cara ini lebih mudah dibaca daripada library *mock*.

### Persiapan sebelum setiap test

```java title="PatunganViewModelTest.java"
--8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/PatunganViewModelTest.java:19:32"
```

- `InstantTaskExecutorRule` membuat `LiveData` berjalan langsung, tanpa main thread Android.
- `@Before` dijalankan sebelum **setiap** test.
- JUnit membuat objek class test baru untuk setiap method, jadi test yang satu tidak memengaruhi yang lain.

### Waktu yang bisa ditebak

```java title="PatunganViewModelTest.java"
--8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/PatunganViewModelTest.java:67:74"
```

Kalau ViewModel memanggil `System.currentTimeMillis()` sendiri, nilainya selalu berubah dan tidak bisa dibandingkan. Terapkan cara yang sama untuk tanggal hari ini dan angka acak.

### Meniru aplikasi yang dimatikan sistem

```java title="PatunganViewModelTest.java"
--8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/PatunganViewModelTest.java:83:90"
```

Dua ViewModel memakai `simpanan` yang sama, seperti yang terjadi saat Android memulihkan aplikasi.

## Hasilnya

![Laporan 27 test, 0 gagal, 100% berhasil](../../assets/images/java/patungan-uji-lolos.png)

## Yang tidak bisa diuji di sini

`RiwayatPreferensi` memakai `SharedPreferences` dan `org.json`, yang isinya hanya ada di HP. Di komputer, class Android hanya berupa kerangka kosong:

```text
java.lang.RuntimeException: Method put in org.json.JSONObject not mocked.
```

!!! warning "Jangan menyembunyikannya"
    Pesan ini bisa dihilangkan dengan `unitTests.returnDefaultValues = true`. Akibatnya, semua method Android mengembalikan `null` atau 0, dan test bisa hijau tanpa memeriksa apa pun. Uji class seperti ini di emulator, seperti di [artikel berikutnya](ui-test.md).

## Kalau ada masalah

- **`Method ... not mocked`:** kode yang diuji memanggil class Android. Pindahkan aturannya ke class Java biasa, atau uji di emulator.
- **`Method getMainLooper ... not mocked`:** `InstantTaskExecutorRule` belum dipasang, atau tidak `public`.
- **`No runnable methods`:** belum ada method dengan `@Test`, atau `@Test`-nya diambil dari `org.junit.jupiter`. Yang benar `org.junit.Test`.
- **Test hijau kalau dijalankan sendiri, tetapi merah kalau bersama:** ada data `static` yang dipakai bersama.

## Latihan

1. Tambahkan kasus `"1.0000"` dan `"25 000"` di `NominalTest`. Tebak dulu hasilnya.
2. Tulis test bahwa `lebih` tidak pernah mencapai 500 per orang kalau iurannya dibulatkan ke Rp 500.
3. Ubah `<=` menjadi `<` di salah satu perulangan `iuranSelaluCukup`. Apakah test-nya gagal? Apa artinya?

??? success "Petunjuk"
    1. Keduanya `BUKAN_ANGKA`: titiknya tidak tepat setiap tiga angka, dan spasi di tengah tidak diterima.
    2. Salin `iuranSelaluCukup`, ganti parameter terakhir `hitung` menjadi 500, lalu periksa `hasil.lebih() < 500L * orang`.
    3. Tetap hijau, hanya kasus yang diperiksa berkurang. Test yang hijau tidak memberi tahu apa yang **belum** diuji.

## Ringkasan

- Pindahkan aturan ke class Java biasa supaya mudah diuji.
- Tulis test untuk bug, lihat gagal, baru perbaiki.
- Pakai test berparameter untuk banyak kasus, dan perulangan untuk aturan umum.
- Terima repository dan jam lewat konstruktor, lalu ganti saat pengujian.

Berikutnya: [UI test dengan Espresso](ui-test.md).

## Kode lengkap

??? example "Patungan.java"
    ```java title="Patungan.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/Patungan.java"
    ```

??? example "HasilPatungan.java"
    ```java title="HasilPatungan.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/HasilPatungan.java"
    ```

??? example "Nominal.java"
    ```java title="Nominal.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/Nominal.java"
    ```

??? example "KesalahanIsian.java"
    ```java title="KesalahanIsian.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/KesalahanIsian.java"
    ```

??? example "IsianSalahException.java"
    ```java title="IsianSalahException.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/IsianSalahException.java"
    ```

??? example "PatunganViewModel.java"
    ```java title="PatunganViewModel.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/PatunganViewModel.java"
    ```

??? example "KeadaanPatungan.java"
    ```java title="KeadaanPatungan.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/KeadaanPatungan.java"
    ```

??? example "Riwayat.java"
    ```java title="Riwayat.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/Riwayat.java"
    ```

??? example "RiwayatRepository.java"
    ```java title="RiwayatRepository.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/RiwayatRepository.java"
    ```

??? example "RiwayatPreferensi.java"
    ```java title="RiwayatPreferensi.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/RiwayatPreferensi.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/MainActivity.java"
    ```

??? example "RiwayatActivity.java"
    ```java title="RiwayatActivity.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/RiwayatActivity.java"
    ```

??? example "RiwayatAdapter.java"
    ```java title="RiwayatAdapter.java"
    --8<-- "patungan-java/app/src/main/java/id/belajarandroid/patungan/RiwayatAdapter.java"
    ```

??? example "test/PatunganTest.java"
    ```java title="test/PatunganTest.java"
    --8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/PatunganTest.java"
    ```

??? example "test/NominalTest.java"
    ```java title="test/NominalTest.java"
    --8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/NominalTest.java"
    ```

??? example "test/PatunganViewModelTest.java"
    ```java title="test/PatunganViewModelTest.java"
    --8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/PatunganViewModelTest.java"
    ```

??? example "test/RiwayatRepositoryPalsu.java"
    ```java title="test/RiwayatRepositoryPalsu.java"
    --8<-- "patungan-java/app/src/test/java/id/belajarandroid/patungan/RiwayatRepositoryPalsu.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "patungan-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/activity_riwayat.xml"
    ```xml title="layout/activity_riwayat.xml"
    --8<-- "patungan-java/app/src/main/res/layout/activity_riwayat.xml"
    ```

??? example "layout/baris_riwayat.xml"
    ```xml title="layout/baris_riwayat.xml"
    --8<-- "patungan-java/app/src/main/res/layout/baris_riwayat.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "patungan-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "menu/menu_riwayat.xml"
    ```xml title="menu/menu_riwayat.xml"
    --8<-- "patungan-java/app/src/main/res/menu/menu_riwayat.xml"
    ```

??? example "drawable/ic_kembali.xml"
    ```xml title="drawable/ic_kembali.xml"
    --8<-- "patungan-java/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "patungan-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "patungan-java/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "patungan-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "patungan-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "patungan-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/patungan-java`](https://github.com/topekox/materi-android/tree/main/android/patungan-java).

## Referensi

- [Build local unit tests](https://developer.android.com/training/testing/local-tests)
- [Use test doubles in Android](https://developer.android.com/training/testing/fundamentals/test-doubles)
- [JUnit 4: Parameterized tests](https://github.com/junit-team/junit4/wiki/Parameterized-tests)
