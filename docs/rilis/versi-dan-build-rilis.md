# Versi dan Build Rilis

Selama ini tombol **Run** selalu memasang **versi debug**: versi untuk pembuat aplikasi, yang besar dan mudah diperiksa. Pengguna harus menerima **versi rilis**: kecil, cepat, dan tidak bisa diintip lewat debugger.

Di artikel ini kita memberi nomor versi pada Kalkulator, membuat versi rilisnya, dan menemukan bahwa versi rilis bisa **langsung tertutup** walaupun versi debug-nya lancar.

## Hasil akhir

Dua versi terpasang berdampingan di satu HP:

![Daftar aplikasi dengan Kalkulator dan Kalkulator (uji) bersebelahan](../assets/images/rilis/rilis-dua.png){ width="270" }

| | Debug | Rilis |
|---|---|---|
| Nama | Kalkulator (uji) | Kalkulator |
| Untuk siapa | Kamu | Pengguna |
| Ukuran APK | 11,8 MB | 1,1 MB |
| Bisa diperiksa dengan debugger | Ya | Tidak |
| Lama build | Cepat | Lebih lama |

APK adalah file aplikasi Android yang siap dipasang, seperti `.exe` di Windows.

Salin proyek dari [Pengujian Aplikasi](pengujian.md), atau pakai proyekmu sendiri. Semua perubahan ada di `app/build.gradle.kts` dan satu file `strings.xml`:

![File build.gradle.kts dengan nomor versi dan dua build type, serta strings.xml (debug) di panel Android](../assets/images/rilis/studio-kalkulator-rilis-file.png)

## 1. Nomor versi

Setiap aplikasi punya dua nomor versi:

```kotlin title="app/build.gradle.kts"
--8<-- "kalkulator-rilis/app/build.gradle.kts:16:17"
```

| | `versionCode` | `versionName` |
|---|---|---|
| Isinya | Bilangan bulat: 1, 2, 3, ... | Teks bebas: `"1.1"` |
| Dibaca oleh | Android dan Google Play | Pengguna |
| Aturannya | **Harus naik** setiap rilis | Terserah kamu |

Kalkulator versi pertama adalah `1` dan `"1.0"`. Kita baru memperbaiki bug riwayat, jadi versi ini `2` dan `"1.1"`.

### Memilih versionName

Kebiasaan yang banyak dipakai adalah tiga angka, `besar.kecil.perbaikan`:

| Perubahan | Contoh |
|---|---|
| Memperbaiki bug | 1.1.0 menjadi 1.1.**1** |
| Menambah fitur | 1.1.1 menjadi 1.**2**.0 |
| Berubah besar-besaran | 1.2.0 menjadi **2**.0.0 |

Dua angka seperti `1.1` juga boleh. Yang penting konsisten.

### Mengapa versionCode harus naik?

Android menolak memasang versi yang lebih lama di atas versi yang lebih baru. Kami mencobanya. Memasang 1.1 di atas 1.0 berhasil, sedangkan sebaliknya ditolak:

```text
INSTALL_FAILED_VERSION_DOWNGRADE: Downgrade detected:
Update version code 1 is older than current 2
```

Google Play juga menolak `versionCode` yang pernah dipakai. Jadi, naikkan setiap kali mengunggah, walaupun perubahannya kecil.

## 2. Build type

**Build type** adalah cara membangun aplikasi. Setiap proyek punya dua: `debug` dan `release`. Keduanya memakai kode yang sama, tetapi pengaturannya bisa berbeda:

```kotlin title="app/build.gradle.kts"
--8<-- "kalkulator-rilis/app/build.gradle.kts:22:34"
```

### Memasang keduanya sekaligus

Android membedakan aplikasi dari `applicationId`, bukan dari namanya. Kalau sama, versi yang satu menimpa yang lain.

`applicationIdSuffix = ".debug"` menambah akhiran, sehingga versi debug menjadi `id.belajarandroid.kalkulator.debug`. Sekarang kamu bisa memakai versi rilis sehari-hari, sambil mengembangkan versi debug tanpa merusak datanya.

Supaya tidak tertukar, beri nama yang berbeda. Buat file baru di `app/src/debug/res/values/strings.xml`:

```xml title="app/src/debug/res/values/strings.xml"
--8<-- "kalkulator-rilis/app/src/debug/res/values/strings.xml"
```

Isi folder `src/debug` hanya dipakai versi debug, dan menggantikan nilai bernama sama di `src/main`. Di panel **Android**, file ini tampil sebagai `strings.xml (debug)`.

!!! warning "Aplikasi dengan Firebase"
    `id.belajarandroid.kalkulator.debug` dianggap aplikasi lain oleh Firebase. Daftarkan juga package itu di konsol, lalu unduh ulang `google-services.json`. Kalau belum perlu, jangan pakai akhirannya.

### Mengapa ada signingConfig?

Android hanya mau memasang aplikasi yang sudah **ditandatangani**. Versi debug ditandatangani otomatis, sedangkan versi rilis tidak. Tanpa tanda tangan, pemasangannya gagal dengan `INSTALL_PARSE_FAILED_NO_CERTIFICATES`.

Untuk sementara kita meminjam tanda tangan debug, supaya versi rilis bisa dicoba di HP sendiri.

!!! danger "Belum boleh dibagikan"
    Google Play menolak tanda tangan debug. Kunci yang sebenarnya dibuat di artikel berikutnya.

## 3. R8, si pengecil aplikasi

Baris `enable = true` menyalakan **R8**. Alat ini bekerja saat versi rilis dibuat:

1. **Membuang** kode dan gambar yang tidak pernah dipakai. Compose berisi ribuan fungsi, sedangkan kalkulator hanya memakai sebagian kecil.
2. **Merapikan** kode supaya lebih cepat.
3. **Memendekkan nama**. `KalkulatorViewModel` menjadi `vz`.

Hasilnya besar. Versi rilis tanpa R8 berukuran 7,9 MB, dan dengan R8 menjadi 1,1 MB.

Proyek yang dibuat dari template lama memakai tulisan yang berbeda, `isMinifyEnabled = true` dan `isShrinkResources = true`. Gunanya sama.

## 4. Membuat versi rilis

=== "macOS dan Linux"

    ```bash
    ./gradlew installRelease
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat installRelease
    ```

Perintah ini membuat versi rilis dan langsung memasangnya di emulator yang menyala. File-nya ada di `app/build/outputs/apk/release/app-release.apk`.

Bisa juga lewat Android Studio: buka menu **Build**, pilih **Select Build Variant**, ubah `debug` menjadi `release`, lalu klik **Run**. Kembalikan ke `debug` sesudahnya.

### Versi rilis yang langsung tertutup

Proyek dari template Android Studio 2026.2 memuat satu baris tambahan:

```kotlin title="app/build.gradle.kts (bawaan template)" hl_lines="4"
release {
    optimization {
        enable = true
        packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
    }
}
```

Dengan baris itu, Kalkulator versi debug berjalan lancar, tetapi versi rilisnya tertutup sebelum tampil. Logcat menunjukkan sebabnya:

```text
FATAL EXCEPTION: main
Process: id.belajarandroid.kalkulator
Caused by: java.lang.IllegalAccessError: Class kotlin.collections.f
extended by class nd is inaccessible
```

`packageScope` membatasi R8 supaya hanya mengolah kelompok kode tertentu. Dokumentasi resminya menyebut fitur ini masih **percobaan**. Di proyek ini, sebagian kode Kotlin dipindahkan ke tempat yang tidak bisa dibuka oleh pemakainya.

**Hapus barisnya.** R8 lalu mengolah seluruh aplikasi, dan crash-nya hilang. Ukurannya bahkan sedikit lebih kecil.

!!! danger "Selalu coba versi rilis sebelum membagikannya"
    Semua unit test dan UI test di artikel sebelumnya hijau, karena keduanya menguji versi debug. Hanya dengan membuka versi rilis, masalah ini ketahuan.

### Yang harus dicoba di versi rilis

- Aplikasinya terbuka.
- Setiap layar bisa dibuka.
- Data tersimpan, dan masih ada setelah aplikasi ditutup.
- Bagian yang memakai internet, database, dan JSON.

## 5. Kalau R8 membuang terlalu banyak

R8 mengikuti kode dari `MainActivity` untuk mencari yang terpakai. Ia tidak tahu kalau sebuah class dipanggil lewat **namanya dalam bentuk teks**, misalnya oleh library JSON lama. Class itu bisa terbuang atau berganti nama.

Pertahankan dengan aturan di `app/src/main/keepRules/rules.keep`:

```text title="rules.keep (contoh)"
-keep class id.belajarandroid.toko.data.** { *; }
```

Artinya: jangan buang dan jangan ganti nama apa pun di package itu.

Kalkulator tidak membutuhkannya. Library yang kita pakai di blog ini, seperti Room, Hilt, dan Retrofit, sudah membawa aturannya sendiri. Tambahkan aturan hanya kalau ada yang rusak, dan sesempit mungkin. Semakin banyak yang dipertahankan, semakin sedikit yang bisa diperkecil.

## 6. Melihat isi APK

Di Android Studio, buka **Build**, lalu **Analyze APK...**, dan pilih `app-release.apk`:

![APK Analyzer menampilkan versi 1.1, ukuran 1 MB, dan classes.dex sebagai isi terbesar](../assets/images/rilis/studio-apk-analyzer.png)

Di bagian atas ada nomor versinya, jadi kamu bisa memastikan file yang benar sebelum dibagikan. Di bawahnya, isi APK diurutkan dari yang terbesar:

| Isi | Apa itu |
|---|---|
| `classes.dex` | Kode Kotlin yang sudah diterjemahkan untuk Android |
| `res` dan `resources.arsc` | Gambar, teks, dan tema |
| `lib` | Kode khusus per jenis prosesor |
| `AndroidManifest.xml` | Manifest |

Kalau aplikasimu besar, periksa di sini dulu. Penyebab yang paling sering adalah gambar.

## 7. Simpan mapping.txt

Karena nama class dipendekkan, laporan crash dari versi rilis sulit dibaca. Kamus untuk menerjemahkannya ada di `app/build/outputs/mapping/release/mapping.txt`:

```text title="mapping.txt (sebagian)"
id.belajarandroid.kalkulator.Kalkulator -> uz:
id.belajarandroid.kalkulator.KalkulatorViewModel -> vz:
```

Isinya berubah setiap kali build, jadi simpan satu untuk setiap versi yang kamu bagikan. Kalau dirilis lewat Google Play dalam bentuk App Bundle, kamus ini ikut terkirim, dan Play Console menerjemahkan laporannya untukmu.

## Masalah yang sering muncul

??? failure "Task 'installRelease' not found"
    Versi rilis belum punya tanda tangan. Pastikan `signingConfig` ada di dalam `release`.

??? failure "INSTALL_FAILED_VERSION_DOWNGRADE"
    `versionCode`-nya lebih kecil daripada yang terpasang. Naikkan nomornya. Di HP sendiri, aplikasinya juga bisa dicopot dulu, tetapi datanya ikut hilang.

??? failure "INSTALL_FAILED_UPDATE_INCOMPATIBLE"
    Aplikasi yang terpasang memakai tanda tangan lain, misalnya dipasang dari komputer lain. Copot dulu, lalu pasang lagi.

??? failure "Versi rilis langsung tertutup, versi debug lancar"
    Cari `FATAL EXCEPTION` di Logcat. Untuk `IllegalAccessError`, hapus `packageScope`. Untuk `ClassNotFoundException` atau `NoSuchMethodException`, tambahkan aturan `-keep` untuk class yang disebut.

??? failure "Namanya tetap Kalkulator, tanpa (uji)"
    Periksa letak file-nya: `app/src/debug/res/values/strings.xml`, bukan `app/src/main/res/values-debug`. Nama `app_name` juga harus sama persis.

## Latihan

1. Buat versi `1.2` dari Kalkulator. Nomor mana saja yang berubah?
2. Matikan R8 dengan `enable = false`, buat versi rilisnya, lalu bandingkan ukurannya di APK Analyzer.
3. Beri ikon yang berbeda untuk versi debug.

??? tip "Petunjuk"
    1. `versionCode` menjadi 3, dan `versionName` menjadi `"1.2"`.
    2. Di komputer kami, 7,9 MB tanpa R8 dan 1,1 MB dengan R8. Jangan lupa menyalakannya lagi.
    3. Letakkan ikon dengan nama yang sama di `app/src/debug/res`, seperti yang kita lakukan pada `strings.xml`.

## Ringkasan

- `versionCode` untuk mesin dan harus naik. `versionName` untuk pengguna.
- Versi debug untukmu, versi rilis untuk pengguna.
- R8 mengecilkan aplikasi dengan membuang yang tidak dipakai.
- Versi rilis harus dicoba sendiri. Test yang hijau di versi debug belum menjaminnya.

## Kode lengkap

File lain sama dengan [Pengujian Aplikasi](pengujian.md#kode-lengkap).

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kalkulator-rilis/app/build.gradle.kts"
    ```

??? example "strings.xml (debug)"
    ```xml title="app/src/debug/res/values/strings.xml"
    --8<-- "kalkulator-rilis/app/src/debug/res/values/strings.xml"
    ```

??? example "strings.xml"
    ```xml title="app/src/main/res/values/strings.xml"
    --8<-- "kalkulator-rilis/app/src/main/res/values/strings.xml"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kalkulator-rilis/gradle/libs.versions.toml"
    ```

## Referensi

- [Nomor versi aplikasi](https://developer.android.com/studio/publish/versioning)
- [Build variant](https://developer.android.com/build/build-variants)
- [Mengecilkan aplikasi dengan R8](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization)
- [APK Analyzer](https://developer.android.com/studio/debug/apk-analyzer)
