# UI Test dengan Espresso

Kami sengaja merusak Patungan: tombol **+** dipasangi perintah untuk **mengurangi** orang. Hasilnya, 27 unit test dari [artikel sebelumnya](unit-test.md) tetap hijau, karena hitungannya memang benar. Yang salah adalah sambungan antara tombol dan hitungan.

Kesalahan seperti itu ditangkap oleh **UI test**: test yang membuka aplikasi di emulator, mengetuk tombol, lalu membaca layarnya.

**Yang akan kamu pelajari:**

- mencari, mengetuk, dan memeriksa View dengan Espresso
- menguji layar yang dibuat ulang, daftar, dan dialog
- memeriksa Intent tanpa membuka aplikasi lain
- menguji penyimpanan di perangkat

## Menyiapkan proyek

Salin proyek Patungan. Espresso sudah ada di template, tinggal ditambah dua library:

```toml title="gradle/libs.versions.toml"
[libraries]
espresso-intents = { group = "androidx.test.espresso", name = "espresso-intents", version.ref = "espressoCore" }
espresso-contrib = { group = "androidx.test.espresso", name = "espresso-contrib", version.ref = "espressoCore" }
```

```kotlin title="app/build.gradle.kts"
androidTestImplementation(libs.ext.junit)
androidTestImplementation(libs.espresso.core)
androidTestImplementation(libs.espresso.intents)
androidTestImplementation(libs.espresso.contrib)
```

| Library | Gunanya |
|---|---|
| `ext-junit` | Membuka Activity dari test |
| `espresso-core` | Mencari, mengetuk, dan memeriksa View |
| `espresso-intents` | Memeriksa Intent yang dikirim |
| `espresso-contrib` | Menggulir RecyclerView |

Pastikan `espressoCore` minimal 3.7.0 dan `junitVersion` 1.3.0. Versi yang lebih lama gagal di Android 17.

Animasi bisa membuat test kadang lolos dan kadang gagal. Matikan selama pengujian:

```kotlin title="app/build.gradle.kts"
--8<-- "patungan-uji-java/app/build.gradle.kts:31:33"
```

File test diletakkan di `app/src/androidTest`, yang tampil dengan tanda `(androidTest)`:

![Panel Android dengan empat file di folder androidTest, dan MainActivityTest.java terbuka](../../assets/images/java/studio-patungan-uji-java-file.png)

## Pola Espresso

Hampir semua baris Espresso berbentuk sama:

```java
onView(carinya).perform(tindakannya);
onView(carinya).check(matches(keadaannya));
```

| Bagian | Contoh |
|---|---|
| **Mencari** | `withId(R.id.isianTagihan)`, `withText("10%")`, `withContentDescription("Tambah orang")` |
| **Bertindak** | `click()`, `typeText("...")`, `replaceText("...")`, `scrollTo()` |
| **Memeriksa** | `withText("...")`, `isDisplayed()`, `isEnabled()`, `not(...)`, `hasDescendant(...)` |

Pencarian harus menemukan **tepat satu** View. Kalau ada dua yang cocok, test-nya gagal.

## Test pertama

```java title="MainActivityTest.java"
--8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/MainActivityTest.java:25:42"
```

- `ActivityScenarioRule` membuka Activity sebelum setiap test, dan menutupnya sesudahnya.
- `typeText` mengetik huruf demi huruf lewat keyboard. Tutup keyboard-nya sesudah itu, karena bisa menutupi tombol.
- `scrollTo()` menggulir `ScrollView` sampai View-nya terlihat. Di layar kecil, hasilnya berada di bawah.

Tombol **+** dicari lewat keterangannya, "Tambah orang". Keterangan itu juga yang dibaca TalkBack untuk pengguna tunanetra. Jadi, test ini sekaligus memastikan tombolnya punya nama.

### Memeriksa pesan kesalahan

```java title="MainActivityTest.java"
--8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/MainActivityTest.java:44:51"
```

`replaceText` langsung mengganti isinya tanpa keyboard, sehingga lebih cepat. Pesan kesalahan berada di **dalam** `TextInputLayout`, jadi diperiksa dengan `hasDescendant`.

### Layar yang dibuat ulang

```java title="MainActivityTest.java"
--8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/MainActivityTest.java:58:68"
```

`recreate()` meniru HP yang diputar: Activity dihancurkan, lalu dibuat lagi.

## Menjalankannya

Nyalakan emulator, klik kanan class-nya, lalu pilih **Run**. Dari Terminal:

=== "macOS dan Linux"

    ```bash
    ./gradlew connectedDebugAndroidTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat connectedDebugAndroidTest
    ```

Laporannya ada di `app/build/reports/androidTests/connected/debug/index.html`:

![Laporan sepuluh UI test, semuanya berhasil](../../assets/images/java/patungan-uji-ui.png)

Sepuluh test membutuhkan sekitar satu menit, sedangkan 27 unit test hanya sekitar satu detik. Karena itu, UI test cukup untuk alur yang penting saja.

!!! warning "Aplikasinya dicopot setelah selesai"
    Perintah ini mencopot aplikasi beserta datanya. Jangan menjalankannya di HP yang datanya kamu perlukan.

### Kalau tombolnya rusak

Dengan tombol **+** yang sengaja dirusak tadi, dua test langsung merah:

```text
Expected: ... view.getText() ... to match: is "3 orang"
     Got: view.getText() was "2 orang" transformed text was "2 orang"
View Details: MaterialTextView{... res-name=teksOrang, visibility=VISIBLE ...
```

Baca `Expected` dan `Got`, lalu lihat `res-name` untuk mengetahui View-nya.

## Memeriksa Intent

Tombol **Bagikan** membuka lembar berbagi milik Android, yang berada di luar aplikasi kita. Kita tidak perlu mengujinya. Cukup pastikan **Intent yang dikirim** isinya benar:

```java title="BagikanTest.java"
--8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/BagikanTest.java:30:52"
```

- `IntentsRule` mulai mencatat Intent. `order = 0` membuatnya siap sebelum Activity dibuka.
- `intending(...).respondWith(...)` menjawab Intent itu langsung, sehingga lembar berbaginya tidak benar-benar terbuka dan tidak menghalangi test berikutnya.
- `intended(...)` memeriksa bahwa Intent-nya dikirim.

`createChooser` membungkus Intent aslinya di `EXTRA_INTENT`, jadi pemeriksaannya juga dua lapis.

## Menguji penyimpanan

`RiwayatPreferensi` tidak bisa diuji di komputer karena memakai `SharedPreferences`. Di emulator bisa, tanpa membuka layar apa pun:

```java title="RiwayatPreferensiTest.java"
--8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/RiwayatPreferensiTest.java:18:44"
```

- Datanya dikosongkan **sebelum** setiap test, bukan sesudahnya. Kalau test sebelumnya berhenti di tengah jalan, sisanya tetap dibersihkan.
- `repositoryBaru()` dipanggil berkali-kali dengan sengaja, untuk membuktikan bahwa datanya dibaca dari penyimpanan, bukan dari memori.
- Nama acaranya memuat tanda kutip, karena tanda itu punya arti khusus di JSON.

## Alur, daftar, dan dialog

### Dari satu layar ke layar lain

```java title="RiwayatActivityTest.java"
--8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/RiwayatActivityTest.java:33:46"
```

Test ini membuka Activity sendiri dengan `ActivityScenario.launch`, supaya datanya bisa disiapkan lebih dulu. Blok `try` menutupnya setelah selesai.

### Baris yang belum terlihat

```java title="RiwayatActivityTest.java"
--8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/RiwayatActivityTest.java:48:60"
```

RecyclerView hanya membuat baris yang terlihat, jadi baris terakhir memang **belum ada** sebelum digulir. `scrollTo()` hanya untuk `ScrollView`. Untuk RecyclerView, pakai `scrollToPosition`.

### Dialog

```java title="RiwayatActivityTest.java"
--8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/RiwayatActivityTest.java:62:75"
```

Tombol di dialog dicari seperti View biasa. Kedua pilihan diuji: **Batal** tidak boleh menghapus apa pun.

| | Artinya |
|---|---|
| `not(isDisplayed())` | View-nya ada, tetapi tidak terlihat |
| `doesNotExist()` | View-nya tidak ada sama sekali |

## Menunggu pekerjaan di latar belakang

Kita tidak menulis `Thread.sleep` sama sekali. Espresso otomatis menunggu sampai antrean main thread kosong sebelum setiap langkah.

Namun, Espresso tidak tahu tentang pekerjaan di thread lain, misalnya permintaan ke internet atau `ExecutorService` buatanmu. Pilihannya, dari yang paling mudah:

1. **Ganti sumbernya dengan yang palsu** dan langsung menjawab, seperti `RiwayatRepositoryPalsu`. Dengan [Hilt](../arsitektur/dependency-injection-hilt.md), modulnya bisa diganti khusus untuk test.
2. **Daftarkan `IdlingResource`**, yaitu penanda "sedang sibuk" yang ditunggu Espresso.

!!! danger "Jangan memakai Thread.sleep"
    Kalau terlalu sebentar, test kadang gagal di komputer yang lambat. Kalau terlalu lama, semua test ikut lambat.

## Kalau ada masalah

- **`NoMatchingViewException`:** View-nya tidak ada. Pesannya memuat susunan layar saat itu, jadi periksa apakah layarnya sudah benar.
- **`AmbiguousViewMatcherException`:** ada lebih dari satu yang cocok. Pakai `withId`, atau gabungkan dengan `allOf(...)`.
- **`PerformException: Error performing 'single click'`:** View-nya tertutup keyboard atau berada di luar layar. Tambahkan `closeSoftKeyboard()` atau `scrollTo()`.
- **`NoSuchMethodException: InputManager.getInstance`:** versi Espresso terlalu lama. Naikkan ke 3.7.0.
- **`No connected devices!`:** emulatornya belum menyala.
- **Aplikasi yang terpasang tertinggal dari percobaan lain:** copot dulu:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb uninstall id.belajarandroid.patungan
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" uninstall id.belajarandroid.patungan
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb uninstall id.belajarandroid.patungan
    ```

## Latihan

1. Tulis test bahwa sakelar **Bulatkan** mengubah Rp 33.334 menjadi Rp 33.500.
2. Tulis test bahwa tombol **Hapus semua** tidak tampil saat riwayatnya kosong.
3. Rusak satu hal di `MainActivity`, lalu lihat apakah ada test yang menangkapnya.

??? success "Petunjuk"
    1. Isi `100.000`, tambah satu orang, lalu `onView(withId(R.id.sakelarBulatkan)).perform(scrollTo(), click())`.
    2. Buka `RiwayatActivity` setelah `riwayat.hapusSemua()`, lalu periksa `onView(withId(R.id.menuHapus)).check(doesNotExist())`.
    3. Coba tukar isi `teksTotal` dan `teksPerOrang`, atau hapus baris `setVisibility` pada `teksLebih`. Yang kedua tidak tertangkap, karena belum ada test-nya.

## Ringkasan

- Unit test memeriksa aturan. UI test memeriksa sambungannya ke layar.
- Polanya: cari, bertindak, periksa.
- Periksa Intent yang dikirim, bukan aplikasi lain yang membukanya.
- Siapkan data sebelum test, dan jangan memakai `Thread.sleep`.

Berikutnya: [Build rilis dan tanda tangan aplikasi](build-rilis.md).

## Kode lengkap

File lain sama dengan [Unit test dengan JUnit](unit-test.md#kode-lengkap).

??? example "androidTest/MainActivityTest.java"
    ```java title="androidTest/MainActivityTest.java"
    --8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/MainActivityTest.java"
    ```

??? example "androidTest/BagikanTest.java"
    ```java title="androidTest/BagikanTest.java"
    --8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/BagikanTest.java"
    ```

??? example "androidTest/RiwayatPreferensiTest.java"
    ```java title="androidTest/RiwayatPreferensiTest.java"
    --8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/RiwayatPreferensiTest.java"
    ```

??? example "androidTest/RiwayatActivityTest.java"
    ```java title="androidTest/RiwayatActivityTest.java"
    --8<-- "patungan-uji-java/app/src/androidTest/java/id/belajarandroid/patungan/RiwayatActivityTest.java"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "patungan-uji-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "patungan-uji-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/patungan-uji-java`](https://github.com/topekox/materi-android/tree/main/android/patungan-uji-java).

## Referensi

- [Espresso basics](https://developer.android.com/training/testing/espresso/basics)
- [Espresso-Intents](https://developer.android.com/training/testing/espresso/intents)
- [Espresso idling resources](https://developer.android.com/training/testing/espresso/idling-resource)
