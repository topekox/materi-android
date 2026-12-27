# Pengujian Aplikasi

Sebelum aplikasi dibagikan, pastikan dulu isinya benar. Di artikel ini kita menguji [Kalkulator](../compose/proyek-kalkulator.md) dari Bab 4 dengan tiga cara: unit test, UI test, dan pemeriksaan manual.

Kalkulator itu sudah punya delapan unit test, dan semuanya hijau. Meski begitu, masih ada satu bug yang lolos. Kita akan menemukannya bersama.

## Tiga cara menguji

| Cara | Dijalankan di | Kecepatan | Cocok untuk |
|---|---|---|---|
| **Unit test** | Komputer | Kurang dari satu detik | Hitungan dan aturan |
| **UI test** | Emulator atau HP | Beberapa detik per test | Tombol dan tampilan |
| **Manual** | Tangan dan matamu | Paling lama | Keindahan, kenyamanan, hal yang tidak terduga |

Buat unit test paling banyak karena cepat. UI test cukup untuk alur terpenting. Pemeriksaan manual dilakukan sebelum rilis.

!!! info "Apa untungnya test otomatis?"
    Test bisa diulang kapan saja. Setiap kali kode berubah, jalankan lagi, dan dalam beberapa detik kamu tahu apakah ada yang rusak.

## Di mana file test disimpan?

Salin proyek Kalkulator dari Bab 4, lalu buka panel **Android**. Folder test berwarna hijau:

![Panel Android dengan folder androidTest berisi dua file dan folder test berisi dua file](../assets/images/rilis/studio-kalkulator-uji-file.png)

| Tanda di panel | Folder aslinya | Isinya |
|---|---|---|
| `(test)` | `app/src/test` | Unit test |
| `(androidTest)` | `app/src/androidTest` | UI test |

Kode di kedua folder ini tidak ikut masuk ke aplikasi yang dirilis.

Supaya UI test berjalan di Android 17, naikkan dua versi ini, lalu klik **Sync Now**:

```toml title="gradle/libs.versions.toml"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
```

Hapus juga `ExampleInstrumentedTest.kt` bawaan template.

## 1. Menemukan bug dengan unit test

### Isi sebuah test

```kotlin title="KalkulatorTest.kt"
@Test
fun setelahHasil() {
    assertEquals("8", tampil("2+3=8"))
}
```

- `@Test` menandai fungsi yang harus dijalankan.
- `tampil("2+3=8")` menekan tombolnya satu per satu, lalu mengambil tulisan di layar kalkulator.
- `assertEquals` membandingkan dua nilai: **yang diharapkan** di kiri, **yang didapat** di kanan. Kalau berbeda, test-nya gagal.

### Mencari kasus yang aneh

Kasus biasa hampir selalu sudah benar. Bug bersembunyi di kasus yang jarang terpikir:

- Kosong, nol, atau negatif
- Sangat panjang atau sangat besar
- Tombol yang ditekan dua kali
- Isian yang belum selesai

Kalkulator ini punya tombol koma. Bagaimana kalau pengguna menekan koma, tetapi tidak jadi mengetik angkanya? Coba tekan `5 + 3 , =`:

![Riwayat kalkulator bertuliskan 5 + 3 koma sama dengan 8](../assets/images/rilis/uji-bug.png){ width="270" }

Hasilnya benar, 8. Tetapi riwayatnya tertulis **5 + 3, = 8**. Komanya ikut tercatat.

### Tulis test-nya dulu

Jangan langsung memperbaiki. Tulis dulu test yang menggambarkan hasil yang benar:

```kotlin title="KalkulatorTest.kt"
--8<-- "kalkulator-uji/app/src/test/java/id/belajarandroid/kalkulator/KalkulatorTest.kt:91:94"
```

Klik ikon ▷ hijau di samping nama fungsinya, lalu pilih **Run**. Untuk menjalankan semua unit test sekaligus, pakai Terminal:

=== "macOS dan Linux"

    ```bash
    ./gradlew testDebugUnitTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat testDebugUnitTest
    ```

Test-nya gagal, dan memang itu yang kita inginkan. Gradle membuat laporan di `app/build/reports/tests/testDebugUnitTest/index.html`. Buka dengan browser, lalu klik nama test yang merah:

![Laporan test gagal dengan pesan expected 5 + 3 = 8 but was 5 + 3 koma = 8](../assets/images/rilis/uji-gagal.png)

Baca baris pertama saja:

```text
expected:<[5 + 3 = 8]> but was:<[5 + 3, = 8]>
```

`expected` adalah yang kita harapkan, `but was` adalah yang terjadi. Baris yang menyebut `KalkulatorTest.kt:93` menunjukkan letaknya: baris 93.

!!! question "Mengapa harus melihatnya gagal dulu?"
    Test yang langsung hijau belum tentu memeriksa sesuatu. Dengan melihatnya gagal, kita tahu test itu memang bisa menangkap bug ini.

### Perbaiki

Buang koma di ujung sebelum menghitung dan mencatat. Di dalam kode, koma disimpan sebagai titik:

```kotlin title="Kalkulator.kt" hl_lines="3 4 10"
--8<-- "kalkulator-uji/app/src/main/java/id/belajarandroid/kalkulator/Kalkulator.kt:75:92"
```

Jalankan semua test lagi:

![Laporan test dengan 10 test, 0 gagal, 100% berhasil](../assets/images/rilis/uji-lolos.png)

Sepuluh test hijau: delapan yang lama, satu untuk bug ini, dan satu lagi yang kita bahas berikutnya. Test yang lama ikut hijau, jadi perbaikan ini tidak merusak bagian lain. Mulai sekarang, kalau bug ini muncul lagi, kita langsung tahu.

Urutan kerja ini layak dibiasakan setiap kali menemukan bug:

```mermaid
flowchart LR
    A[Temukan bug] --> B[Tulis test, lihat gagal]
    B --> C[Perbaiki kode]
    C --> D[Semua test hijau]
```

## 2. Menguji ViewModel

Saat memori penuh, Android boleh mematikan aplikasi yang sedang di latar belakang. Ketika dibuka lagi, `ViewModel` dibuat dari awal, dan hitungannya diambil dari [`SavedStateHandle`](../compose/state-dan-viewmodel.md).

Keadaan ini jarang terjadi saat mencoba sendiri, tetapi mudah ditiru di unit test. Buat dua ViewModel dengan simpanan yang sama:

```kotlin title="KalkulatorViewModelTest.kt"
--8<-- "kalkulator-uji/app/src/test/java/id/belajarandroid/kalkulator/KalkulatorViewModelTest.kt:7:21"
```

Kalau ViewModel-mu memakai `viewModelScope` atau Repository, caranya ada di [Repository dan ViewModel](../data-lokal/repository-dan-viewmodel.md#9-menguji-viewmodel-tanpa-emulator).

## 3. UI test

Unit test tidak tahu apakah tombolnya tersambung dengan benar. Kalau tombol koma keliru dipasangi perintah hapus, semua unit test tetap hijau. Untuk itu ada UI test: test yang membuka tampilan, mengetuk tombol, dan membaca layar.

Library-nya sudah disiapkan template:

| Library | Gunanya |
|---|---|
| `ui-test-junit4` | Mencari, mengetuk, dan memeriksa composable |
| `ui-test-manifest` | Menyediakan layar kosong untuk menguji satu composable |

### Menguji satu composable

```kotlin title="PapanTombolTest.kt"
--8<-- "kalkulator-uji/app/src/androidTest/java/id/belajarandroid/kalkulator/PapanTombolTest.kt:10:28"
```

- `createComposeRule()` menyiapkan layar kosong. `@get:Rule` membuatnya siap sebelum setiap test.
- `setContent` mengisi layar itu, sama seperti di `MainActivity`.
- `onNodeWithContentDescription("Koma")` mencari komponen dengan keterangan "Koma".
- `performClick()` mengetuknya.

Tombol `,` diberi keterangan "Koma" supaya terbaca oleh TalkBack, pembaca layar untuk pengguna tunanetra. Keterangan yang sama ternyata memudahkan pengujian.

### Menguji aplikasi utuh

`createAndroidComposeRule<MainActivity>()` membuka aplikasinya, lalu kita memakainya seperti pengguna:

```kotlin title="KalkulatorLayarTest.kt"
--8<-- "kalkulator-uji/app/src/androidTest/java/id/belajarandroid/kalkulator/KalkulatorLayarTest.kt:12:46"
```

- `onNodeWithText("14")` mencari tulisan yang **persis** sama.
- `assertIsDisplayed()` memastikan tulisannya terlihat.
- `recreate()` membuat ulang Activity, seperti saat HP diputar.

!!! warning "Hasilnya harus unik"
    `onNodeWithText("5")` gagal kalau hasil hitungannya 5, karena tombol `5` juga bertuliskan 5. Test di atas sengaja memakai hitungan dengan hasil 14.

### Menjalankannya

Nyalakan emulator, klik kanan folder `(androidTest)`, lalu pilih **Run**. Dari Terminal:

=== "macOS dan Linux"

    ```bash
    ./gradlew connectedDebugAndroidTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat connectedDebugAndroidTest
    ```

Aplikasinya terbuka dan tertutup sendiri. Laporannya ada di `app/build/reports/androidTests/connected`.

!!! warning "Aplikasinya dicopot setelah selesai"
    Perintah ini mencopot aplikasi beserta datanya dari emulator. Jangan menjalankannya di HP yang datanya kamu perlukan.

Kami mencoba merusak tombol koma dengan sengaja, memasanginya perintah hapus. UI test langsung gagal, lalu hijau lagi setelah dikembalikan.

## 4. Pemeriksaan manual

Test otomatis hanya memeriksa hal yang kita tulis. Ia tidak tahu kalau tulisannya terpotong atau warnanya sulit dibaca. Sebelum rilis, periksa sendiri:

| Yang diperiksa | Caranya | Yang dicari |
|---|---|---|
| HP diputar | Putar di tengah pekerjaan | Isian hilang, tombol terpotong |
| Tema gelap | Pengaturan, bagian tampilan | Tulisan yang tidak terbaca |
| Huruf besar | Ukuran huruf paling besar di Pengaturan | Tulisan bertumpuk atau hilang |
| Aplikasi ditinggal | Tekan Home, buka aplikasi lain, kembali | Mulai dari awal lagi |
| Tanpa internet | Mode pesawat | Layar kosong tanpa pesan |
| Izin ditolak | Pilih **Don't allow** | Aplikasi berhenti atau macet |
| TalkBack | Pengaturan, bagian aksesibilitas | Tombol yang tidak punya nama |
| Orang lain | Minta teman mencoba tanpa dibantu | Bagian yang membuatnya bingung |

Kalkulator dengan ukuran huruf dua kali lipat masih muat, karena angkanya mengecil sendiri kalau tidak cukup:

![Kalkulator dengan huruf dua kali lebih besar, semua tombol dan angka masih terbaca](../assets/images/rilis/uji-besar.png){ width="270" }

### Meniru aplikasi yang dimatikan sistem

Unit test di bagian 2 bisa dibuktikan di emulator. Ketik sebuah hitungan, tekan **Home**, lalu:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb shell am kill id.belajarandroid.kalkulator
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am kill id.belajarandroid.kalkulator
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb shell am kill id.belajarandroid.kalkulator
    ```

Buka lagi aplikasinya dari daftar aplikasi. Hitungannya harus masih ada.

!!! note "Yang kami periksa"
    Kami mencoba `am kill`, huruf dua kali lipat, dan posisi mendatar di emulator Android 17. Kami belum mencoba TalkBack, HP fisik, dan Android versi lama. Aplikasi ini mendukung Android 7 ke atas, jadi sebelum rilis sebaiknya dicoba juga di emulator versi lama.

## Apa saja yang perlu diuji?

Tidak perlu semuanya. Mulai dari yang paling merugikan kalau salah:

1. Hitungan dan aturan, misalnya skor, harga, dan tanggal.
2. Data pengguna: menyimpan, menghapus, dan memperbarui database.
3. Satu alur utama dari awal sampai akhir.
4. Setiap bug yang pernah terjadi.

Tidak perlu menguji buatan orang lain, misalnya apakah `Button` bisa ditekan.

## Masalah yang sering muncul

??? failure "No connected devices!"
    UI test membutuhkan emulator atau HP yang menyala. Jalankan emulatornya, tunggu sampai layar utama tampil, lalu ulangi.

??? failure "Expected exactly '1' node but found '2' nodes"
    Ada dua komponen yang cocok. Cari dengan tulisan yang lebih lengkap, atau dengan keterangannya lewat `onNodeWithContentDescription`.

??? failure "could not find any node that satisfies"
    Tulisannya tidak ada, atau tidak persis sama. `12+3` berbeda dengan `12 + 3`. Tambahkan `layar.onRoot().printToLog("UJI")` sebelum baris yang gagal, lalu lihat isinya di Logcat dengan filter `tag:UJI`.

??? failure "NoSuchMethodException: InputManager.getInstance"
    Versi Espresso bawaan template terlalu lama untuk Android 17. Naikkan ke 3.7.0 seperti di awal artikel.

??? failure "Test hijau, tetapi aplikasinya tetap salah"
    Kasusnya belum ada di test. Tulis test baru dengan langkah yang sama persis seperti saat bug muncul.

## Latihan

1. Tulis test untuk `5 , =`. Apa yang seharusnya terjadi di riwayat?
2. Tulis UI test yang menekan `2`, `Tambah`, `3`, lalu `Bersihkan`, dan memastikan tulisan `2 + 3` hilang.
3. Ubah `RIWAYAT_MAKSIMAL` menjadi 10, lalu jalankan semua test. Test mana yang gagal, dan mengapa?

??? tip "Petunjuk"
    1. Tidak ada operator, jadi tidak ada yang dihitung: `assertEquals(emptyList<String>(), tekan("5,=").riwayat)`.
    2. Pakai `layar.onNodeWithText("2 + 3").assertDoesNotExist()`.
    3. `pratinjauDanRiwayat`, karena test itu mengharapkan 20 catatan. Kalau batasnya memang ingin diubah, test-nya juga harus diubah.

## Ringkasan

- Unit test untuk aturan, UI test untuk alur penting, dan mata sendiri untuk sisanya.
- Bug bersembunyi di kasus yang jarang terpikir.
- Setiap bug: tulis test, lihat gagal, perbaiki, lihat hijau.
- Test otomatis tidak menggantikan mencoba aplikasinya sendiri.

## Kode lengkap

File lain sama dengan [Kalkulator di Bab 4](../compose/proyek-kalkulator.md#kode-lengkap).

??? example "Kalkulator.kt"
    ```kotlin title="Kalkulator.kt"
    --8<-- "kalkulator-uji/app/src/main/java/id/belajarandroid/kalkulator/Kalkulator.kt"
    ```

??? example "KalkulatorTest.kt"
    ```kotlin title="test/KalkulatorTest.kt"
    --8<-- "kalkulator-uji/app/src/test/java/id/belajarandroid/kalkulator/KalkulatorTest.kt"
    ```

??? example "KalkulatorViewModelTest.kt"
    ```kotlin title="test/KalkulatorViewModelTest.kt"
    --8<-- "kalkulator-uji/app/src/test/java/id/belajarandroid/kalkulator/KalkulatorViewModelTest.kt"
    ```

??? example "PapanTombolTest.kt"
    ```kotlin title="androidTest/PapanTombolTest.kt"
    --8<-- "kalkulator-uji/app/src/androidTest/java/id/belajarandroid/kalkulator/PapanTombolTest.kt"
    ```

??? example "KalkulatorLayarTest.kt"
    ```kotlin title="androidTest/KalkulatorLayarTest.kt"
    --8<-- "kalkulator-uji/app/src/androidTest/java/id/belajarandroid/kalkulator/KalkulatorLayarTest.kt"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kalkulator-uji/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kalkulator-uji/gradle/libs.versions.toml"
    ```

## Referensi

- [Dasar pengujian aplikasi Android](https://developer.android.com/training/testing/fundamentals)
- [Menguji tampilan Compose](https://developer.android.com/develop/ui/compose/testing)
- [Daftar perintah test Compose](https://developer.android.com/develop/ui/compose/testing/testing-cheatsheet)
