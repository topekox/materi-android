# Proyek Mini: Rilis Kalkulator

Saatnya menggabungkan seluruh Bab 8. Kita mengubah Kalkulator dari proyek latihan menjadi aplikasi yang siap dibagikan: punya ikon sendiri, halaman **Tentang**, gambar untuk toko, dan file rilis yang sudah diperiksa.

Semuanya bisa dikerjakan tanpa akun developer dan tanpa biaya.

## Hasil akhir

| Ikon sendiri | Dialog Tentang |
|---|---|
| ![Daftar aplikasi dengan ikon Kalkulator berwarna biru](../assets/images/rilis/final-laci.png){ width="270" } | ![Dialog Tentang Kalkulator menampilkan Versi 1.2 dan tombol Kebijakan privasi](../assets/images/rilis/final-tentang.png){ width="270" } |

Di akhir proyek, kamu punya folder berisi:

- [ ] `app-release.apk` untuk dibagikan langsung
- [ ] `app-release.aab` untuk Google Play
- [ ] `mapping.txt` untuk membaca laporan crash
- [ ] Ikon, gambar unggulan, dan tiga screenshot
- [ ] Halaman kebijakan privasi

Salin proyek dari [Penandatanganan Aplikasi](penandatanganan.md), termasuk `keystore.properties`. Kunci yang sama wajib dipakai supaya aplikasinya bisa diperbarui.

## 1. Naikkan versi

Kita menambah fitur, jadi `1.1` menjadi `1.2`:

```kotlin title="app/build.gradle.kts"
--8<-- "kalkulator-final/app/build.gradle.kts:24:25"
```

Halaman **Tentang** akan menampilkan nomor versi ini. Supaya tidak perlu menulisnya dua kali, minta Gradle membuatkan class `BuildConfig`:

```kotlin title="app/build.gradle.kts"
--8<-- "kalkulator-final/app/build.gradle.kts:58:61"
```

Klik **Sync Now**, lalu **Build > Make Project** sekali, supaya `BuildConfig` dikenali. Sekarang `BuildConfig.VERSION_NAME` berisi `"1.2"`, atau `"1.2-debug"` di versi debug.

## 2. Ikon sendiri

Sejak Android 8, ikon terdiri dari dua lapis: **latar** dan **gambar depan**. HP memotongnya menjadi lingkaran, kotak tumpul, atau bentuk lain, sesuai mereknya. Penjelasan rincinya ada di [Mengganti Ikon Aplikasi](../dasar-android/mengganti-ikon-aplikasi.md).

```text
108 dp  seluruh kanvas, tepinya bisa terpotong
 66 dp  bagian tengah yang selalu terlihat
```

Karena itu, latar harus penuh sampai tepi, dan gambar penting harus berada di 66 dp bagian tengah.

Latarnya satu warna:

```xml title="res/drawable/ic_launcher_background.xml"
--8<-- "kalkulator-final/app/src/main/res/drawable/ic_launcher_background.xml"
```

Gambar depannya empat simbol hitung:

```xml title="res/drawable/ic_launcher_foreground.xml"
--8<-- "kalkulator-final/app/src/main/res/drawable/ic_launcher_foreground.xml"
```

Cara membaca `pathData`:

| Perintah | Artinya |
|---|---|
| `M34,43` | Pindah ke titik 34, 43 tanpa menggambar |
| `h16` | Garis mendatar sepanjang 16 |
| `v16` | Garis tegak sepanjang 16 |
| `l12,12` | Garis miring, 12 ke kanan dan 12 ke bawah |

Jadi `M34,43h16M42,35v16` adalah garis mendatar dan garis tegak yang berpotongan: tanda tambah.

### Ikon untuk Android 7

Aplikasi kita mendukung Android 7 (`minSdk` 24), yang belum mengenal ikon berlapis. HP itu memakai gambar biasa di folder `mipmap-mdpi` sampai `mipmap-xxxhdpi`, yang masih berisi robot bawaan template.

Android Studio bisa membuatkan semuanya:

1. Klik kanan folder `res`, lalu pilih **New > Image Asset**.
2. Di **Foreground Layer**, pilih gambarmu. File `ikon.svg` dari folder `toko` di bawah juga bisa dipakai.
3. Di **Background Layer**, pilih **Color** dan isi `00658E`.
4. Atur **Resize** sampai gambarnya berada di dalam lingkaran.
5. Klik **Next**, lalu **Finish**. File ikon lama akan ditimpa.

## 3. Dialog Tentang

Google Play meminta tautan kebijakan privasi juga ada **di dalam aplikasi**. Dialog ini menampungnya, sekaligus menampilkan versi supaya pengguna mudah melaporkan masalah.

```kotlin title="DialogTentang.kt"
--8<-- "kalkulator-final/app/src/main/java/id/belajarandroid/kalkulator/DialogTentang.kt:19:57"
```

- **`LocalUriHandler`** membuka alamat web di browser, seperti Intent `ACTION_VIEW` di [Intent](../dasar-android/intent.md).
- **`try`/`catch`** menangani HP tanpa browser. Tanpa itu, aplikasinya akan crash.
- **`verticalScroll`** menjaga teks tetap bisa dibaca saat hurufnya diperbesar atau HP diputar.
- **Izin internet tidak diperlukan**, karena yang membuka internet adalah browser, bukan aplikasi kita.

Desainnya di Android Studio:

![DialogTentang.kt di mode Split dengan preview dialog, dan ikon baru di panel Android](../assets/images/rilis/studio-kalkulator-final.png)

Tombol pembukanya ada di app bar. Di `LayarKalkulator`, simpan apakah dialognya tampil:

```kotlin title="LayarKalkulator.kt"
--8<-- "kalkulator-final/app/src/main/java/id/belajarandroid/kalkulator/LayarKalkulator.kt:50:53"
```

`rememberSaveable` membuat dialognya tetap terbuka setelah HP diputar.

### Halaman kebijakan privasi

Alamat di `ALAMAT_PRIVASI` membuka [halaman contoh di blog ini](kebijakan-privasi-kalkulator.md). Untuk aplikasimu sendiri, buat repository GitHub dengan file `index.md`, aktifkan GitHub Pages di **Settings > Pages**, lalu pakai alamatnya.

!!! tip "Alamatnya jangan sering berubah"
    Alamat ini tertanam di setiap versi yang sudah dipasang. Kalau halamannya pindah, tombol di versi lama menjadi rusak.

## 4. Tambah test

Fitur baru, test baru. Tambahkan di `KalkulatorLayarTest`:

```kotlin title="KalkulatorLayarTest.kt"
--8<-- "kalkulator-final/app/src/androidTest/java/id/belajarandroid/kalkulator/KalkulatorLayarTest.kt:43:51"
```

Test ini membandingkan dengan `BuildConfig.VERSION_NAME`, bukan dengan teks `"1.2"`. Jadi, tidak perlu diubah setiap kali versinya naik.

## 5. Buat dan periksa

Nyalakan emulator, lalu jalankan semuanya:

=== "macOS dan Linux"

    ```bash
    ./gradlew testDebugUnitTest connectedDebugAndroidTest lintRelease
    ./gradlew assembleRelease bundleRelease
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat testDebugUnitTest connectedDebugAndroidTest lintRelease
    .\gradlew.bat assembleRelease bundleRelease
    ```

`lintRelease` memeriksa kesalahan umum yang tidak ditemukan compiler. Hasilnya harus **0 errors**. Peringatan tentang library versi baru boleh dibiarkan.

### Coba sebagai pembaruan

Pengguna lama tidak memasang dari nol, tetapi memperbarui. Jadi, coba juga jalan itu:

1. Pasang versi 1.1 dari artikel sebelumnya.
2. Tanpa mencopotnya, jalankan `./gradlew installRelease` di proyek ini.
3. Buka **Tentang**. Versinya harus `1.2`.

Yang kami coba di versi rilis:

| Percobaan | Hasil |
|---|---|
| Memperbarui 1.1 ke 1.2 dengan kunci yang sama | Berhasil |
| Menghitung `2 + 3 × 4` | 14 |
| Membuka Tentang, lalu memutar HP | Dialog tetap terbuka dan muat |
| Mengetuk Kebijakan privasi | Browser terbuka dengan alamat yang benar |
| Kembali dari browser | Hitungan masih ada |
| Mengganti tema | Terang dan gelap sama-sama terbaca |

## 6. Bahan untuk toko

Simpan di folder `toko`, di luar folder `app`, supaya tidak ikut masuk ke APK.

### Gambar unggulan

![Gambar unggulan Kalkulator: ikon di kiri, tulisan Kalkulator dan Angka besar tanpa iklan di kanan](../assets/images/rilis/final-unggulan.png)

Ukurannya 1024 x 500 piksel. Buat di aplikasi gambar apa pun, misalnya Figma, Canva, atau Inkscape. Jauhkan teks dari tepi, dan jangan menulis terlalu banyak.

### Ikon toko

Ikon 512 x 512 harus berbentuk **kotak penuh**. Jangan dibulatkan sendiri, karena Google Play yang memotong sudutnya.

### Screenshot

Ambil dari versi rilis, bukan debug. Pilih yang memperlihatkan hal berbeda: terang, gelap, dan mendatar. Isi angkanya dengan contoh nyata, bukan layar kosong.

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb exec-out screencap -p > toko/screenshot-1-terang.png
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell screencap -p /sdcard/layar.png
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" pull /sdcard/layar.png toko\screenshot-1-terang.png
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb exec-out screencap -p > toko/screenshot-1-terang.png
    ```

Teks nama dan deskripsinya sudah kita tulis di [Publikasi ke Google Play](publikasi-google-play.md#teks).

## 7. Simpan hasil rilis

Buat satu folder untuk setiap versi, di luar proyek:

```text
rilis-kalkulator/
└── 1.2/
    ├── app-release.apk
    ├── app-release.aab
    └── mapping.txt
```

Lalu tandai kodenya di Git, supaya kamu bisa kembali ke kode persis versi ini:

```bash
git tag -a v1.2 -m "Kalkulator 1.2"
git push origin v1.2
```

Kalau enam bulan lagi ada laporan crash dari versi 1.2, kamu punya kode, kamus nama, dan file aslinya.

## Masalah yang sering muncul

??? failure "Unresolved reference 'BuildConfig'"
    Pastikan `buildConfig = true` ada di `buildFeatures`, klik **Sync Now**, lalu **Build > Make Project**. Jangan mengimpor `BuildConfig` dari package lain.

??? failure "Ikonnya masih robot"
    Peluncur sering menyimpan ikon lama. Copot aplikasinya, lalu pasang lagi. Kalau hanya terjadi di Android 7, gambar di folder `mipmap-*dpi` belum diganti.

??? failure "Gambar ikonnya terpotong"
    Gambarnya keluar dari 66 dp bagian tengah. Kecilkan, atau atur lagi lewat **Image Asset**.

??? failure "Duplicate resources: mipmap/ic_launcher"
    Ada `ic_launcher.webp` dan `ic_launcher.png` di folder yang sama. Hapus yang lama.

## Latihan

1. Tambahkan nama pembuat di dialog Tentang.
2. Buat ikon berwarna lain untuk versi debug.
3. Rilis versi `1.3` dengan satu perbaikan buatanmu sendiri. Ikuti semua langkahnya dari awal.

??? tip "Petunjuk"
    1. Tambahkan satu `Text` di dalam `Column`.
    2. Buat `app/src/debug/res/drawable/ic_launcher_background.xml` dengan warna lain. File di `src/debug` menggantikan yang ada di `src/main`.
    3. `versionCode` menjadi 4. Jangan lupa mencoba memperbarui dari 1.2.

## Ringkasan

- Ikon berlapis membutuhkan latar penuh dan gambar di bagian tengah.
- `BuildConfig` menyediakan nomor versi untuk ditampilkan.
- Coba versi rilis sebagai pembaruan, bukan hanya pemasangan baru.
- Simpan APK, AAB, dan `mapping.txt` untuk setiap versi, lalu beri tag di Git.

Selamat, kamu sudah melewati seluruh perjalanan: dari memasang Android Studio sampai menghasilkan aplikasi yang siap dibagikan. Bab terakhir membahas [Views dan XML](../views/index.md), untuk membaca proyek Android yang lebih lama.

## Kode lengkap

File lain sama dengan [Pengujian Aplikasi](pengujian.md#kode-lengkap).

??? example "DialogTentang.kt"
    ```kotlin title="DialogTentang.kt"
    --8<-- "kalkulator-final/app/src/main/java/id/belajarandroid/kalkulator/DialogTentang.kt"
    ```

??? example "LayarKalkulator.kt"
    ```kotlin title="LayarKalkulator.kt"
    --8<-- "kalkulator-final/app/src/main/java/id/belajarandroid/kalkulator/LayarKalkulator.kt"
    ```

??? example "KalkulatorLayarTest.kt"
    ```kotlin title="KalkulatorLayarTest.kt"
    --8<-- "kalkulator-final/app/src/androidTest/java/id/belajarandroid/kalkulator/KalkulatorLayarTest.kt"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kalkulator-final/app/build.gradle.kts"
    ```

??? example "ic_info.xml"
    ```xml title="res/drawable/ic_info.xml"
    --8<-- "kalkulator-final/app/src/main/res/drawable/ic_info.xml"
    ```

??? example "ic_launcher.xml"
    ```xml title="res/mipmap-anydpi-v26/ic_launcher.xml"
    --8<-- "kalkulator-final/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml"
    ```

??? example "ikon.svg"
    ```xml title="toko/ikon.svg"
    --8<-- "kalkulator-final/toko/ikon.svg"
    ```

??? example "gambar-unggulan.svg"
    ```xml title="toko/gambar-unggulan.svg"
    --8<-- "kalkulator-final/toko/gambar-unggulan.svg"
    ```

## Referensi

- [Ikon berlapis](https://developer.android.com/develop/ui/views/launch/icon_design_adaptive)
- [Membuat ikon dengan Image Asset Studio](https://developer.android.com/studio/write/create-app-icons)
- [Menyiapkan aplikasi untuk rilis](https://developer.android.com/studio/publish/preparing)
