# Struktur Project dan Gradle

Kalau pernah memakai Maven, Gradle tidak akan terasa asing: ada daftar library, tahap build, dan nomor versi. Bedanya, proyek Android juga mengatur versi Android, tanda tangan, dan dua macam hasil build.

Kita lanjutkan [Halo Java](membuat-project.md) dengan hitungan hari menuju 17 Agustus dan keterangan versi:

![Aplikasi menampilkan 232 hari lagi menuju Hari Kemerdekaan dan Versi 1.1 (debug)](../../assets/images/java/halo-java-gradle.png){ width="270" }

**Yang akan kamu pelajari:**

- letak file dan file mana yang boleh diubah
- arti `minSdk`, `targetSdk`, dan `compileSdk`
- fitur Java mana yang bisa dipakai di Android
- menambah library
- membedakan versi debug dan rilis

## Letak file

```text
HaloJava/
├── app/
│   ├── build.gradle.kts          ← pengaturan aplikasi
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/             ← kode Java
│       │   └── res/              ← tampilan, teks, gambar
│       ├── test/                 ← test di komputer
│       └── androidTest/          ← test di HP
├── gradle/
│   ├── libs.versions.toml        ← daftar library dan versinya
│   └── wrapper/
├── build.gradle.kts              ← pengaturan untuk semua modul
├── settings.gradle.kts           ← nama proyek dan daftar modul
├── gradle.properties
└── gradlew, gradlew.bat          ← menjalankan Gradle
```

Panel **Android** di Android Studio menampilkan susunan yang lebih ringkas. Untuk melihat folder aslinya, ganti ke **Project** di bagian atas panel.

Yang paling sering diubah hanya dua: `app/build.gradle.kts` dan `gradle/libs.versions.toml`.

Kalau terbiasa dengan Maven:

| Maven | Gradle di Android |
|---|---|
| `pom.xml` | `app/build.gradle.kts` |
| `<properties>` untuk versi | `gradle/libs.versions.toml` |
| `mvnw` | `gradlew` |
| scope `compile` | `implementation` |
| scope `test` | `testImplementation` |
| `mvn package` | `./gradlew assembleDebug` |

!!! warning "Jangan ubah folder build"
    Isi `app/build/` dibuat ulang setiap kali build. Class `R` dan `BuildConfig` ada di sana. Folder ini juga tidak perlu disimpan di Git.

## Membaca build.gradle.kts

```kotlin title="app/build.gradle.kts"
--8<-- "halo-java-gradle/app/build.gradle.kts:5:16"
    // ...
```

| Baris | Artinya |
|---|---|
| `namespace` | Package untuk class `R` dan `BuildConfig` |
| `applicationId` | Identitas aplikasi di HP dan Google Play |
| `versionCode` | Nomor urut untuk mesin. Harus naik di setiap rilis |
| `versionName` | Versi yang dibaca orang |

### Tiga angka SDK

| | Pertanyaan yang dijawab | Di proyek ini |
|---|---|---|
| `minSdk` | Android terendah yang boleh memasang? | 24 (Android 7.0) |
| `targetSdk` | Aplikasi ini sudah disesuaikan untuk Android berapa? | 37 |
| `compileSdk` | Class Android mana yang dikenal compiler? | 37 |

`compileSdk` tinggi tidak membuat HP lama ditolak. Yang menolak hanya `minSdk`.

## Fitur Java yang bisa dipakai

Bagian ini sering membingungkan, karena ada **dua hal berbeda**: bahasa dan library standarnya.

### Bahasa

Atur versi bahasanya di `compileOptions`:

```kotlin title="app/build.gradle.kts"
--8<-- "halo-java-gradle/app/build.gradle.kts:34:38"
```

Dengan Java 17, `record` dan `switch` bentuk baru bisa dipakai, bahkan di Android 7.0. Saat build, alat bernama **D8** mengubahnya menjadi kode yang dimengerti HP lama. Proses ini disebut **desugaring**.

```java title="Acara.java"
--8<-- "halo-java-gradle/app/src/main/java/id/belajarandroid/halojava/Acara.java:6:25"
```

### Library standar

`LocalDate` bukan bagian dari bahasa, melainkan class dari `java.time`. Di Android, class itu baru ada sejak API 26, sedangkan `minSdk` kita 24. Tanpa pengaturan tambahan, pemeriksaan lint gagal:

```text
Error: Call requires API level 26, or core library desugaring
(current min is 24): java.time.LocalDate#getYear [NewApi]
```

Solusinya **core library desugaring**, yang menyertakan `java.time` ke dalam aplikasi. Ada dua baris yang dibutuhkan: `isCoreLibraryDesugaringEnabled = true` di atas, dan library berikut di `dependencies`:

```kotlin
coreLibraryDesugaring(libs.desugar.jdk.libs)
```

!!! danger "Build berhasil belum tentu aman"
    Tanpa desugaring, aplikasi ini tetap bisa di-build dan berjalan di HP baru. Di Android 7, class-nya tidak ada, sehingga aplikasi akan berhenti. Perhatikan garis merah **NewApi** di editor, dan jalankan lint sebelum merilis.

??? question "Apakah semua fitur Java tersedia?"
    Tidak. Android tidak menyertakan seluruh JDK, jadi class seperti Swing dan JDBC driver tidak bisa diandalkan. Daftar yang didukung desugaring ada di bagian [Referensi](#referensi).

## Menambah library

Nama dan versinya ditulis di satu tempat, yang disebut **version catalog**:

```toml title="gradle/libs.versions.toml"
--8<-- "halo-java-gradle/gradle/libs.versions.toml"
```

Lalu dipakai di `app/build.gradle.kts`. Tanda `-` di katalog menjadi titik, sehingga `desugar-jdk-libs` ditulis `libs.desugar.jdk.libs`.

```kotlin title="app/build.gradle.kts"
--8<-- "halo-java-gradle/app/build.gradle.kts:41:50"
```

| Tulisan | Dipakai untuk |
|---|---|
| `implementation` | Aplikasi |
| `testImplementation` | Test di komputer |
| `androidTestImplementation` | Test di HP |
| `coreLibraryDesugaring` | Khusus library desugaring |

Setelah mengubah file Gradle, klik **Sync Now** di atas editor.

!!! tip "Contoh dari internet memakai bentuk lama?"
    Tulisan seperti `implementation 'androidx.appcompat:appcompat:1.7.1'` memakai Groovy. Di Kotlin DSL, tulis `implementation("androidx.appcompat:appcompat:1.7.1")`: pakai kurung dan tanda kutip ganda.

## Debug dan rilis

Setiap proyek punya dua **build type**:

| | `debug` | `release` |
|---|---|---|
| Dipakai untuk | Belajar dan mencari bug | Pengguna |
| Tanda tangan | Otomatis | Kunci milikmu |
| Kode diperkecil | Tidak | Ya, di proyek ini |
| Ukuran APK di proyek ini | 7,4 MB | 1,4 MB |

```kotlin title="app/build.gradle.kts"
--8<-- "halo-java-gradle/app/build.gradle.kts:21:33"
```

`applicationIdSuffix` memberi versi debug identitas sendiri. Hasilnya, versi debug dan rilis bisa terpasang bersamaan di satu HP.

`buildConfig = true` membuat class `BuildConfig`, yang isinya bisa dibaca dari Java:

```java title="MainActivity.java"
--8<-- "halo-java-gradle/app/src/main/java/id/belajarandroid/halojava/MainActivity.java:38:43"
```

!!! warning "Jangan simpan rahasia di BuildConfig"
    Isi APK bisa dibongkar siapa saja, termasuk versi rilis. Kata sandi dan kunci rahasia tidak boleh ada di sana.

## Menguji logika

`Acara` tidak memakai class Android sama sekali, jadi bisa diuji di komputer dalam hitungan detik, tanpa emulator:

```java title="AcaraTest.java"
--8<-- "halo-java-gradle/app/src/test/java/id/belajarandroid/halojava/AcaraTest.java:8:23"
```

Tanggal hari ini dikirim sebagai parameter, bukan dibaca di dalam `Acara`. Dengan begitu, test bisa berpura-pura hari ini 16 Agustus.

## Perintah yang sering dipakai

=== "macOS"

    ```bash
    ./gradlew assembleDebug       # membuat APK debug
    ./gradlew installDebug        # membuat dan memasang ke HP
    ./gradlew testDebugUnitTest   # menjalankan test di komputer
    ./gradlew lintDebug           # mencari masalah di kode
    ./gradlew clean               # menghapus hasil build
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat assembleDebug       # membuat APK debug
    .\gradlew.bat installDebug        # membuat dan memasang ke HP
    .\gradlew.bat testDebugUnitTest   # menjalankan test di komputer
    .\gradlew.bat lintDebug           # mencari masalah di kode
    .\gradlew.bat clean               # menghapus hasil build
    ```

=== "Linux"

    ```bash
    ./gradlew assembleDebug       # membuat APK debug
    ./gradlew installDebug        # membuat dan memasang ke HP
    ./gradlew testDebugUnitTest   # menjalankan test di komputer
    ./gradlew lintDebug           # mencari masalah di kode
    ./gradlew clean               # menghapus hasil build
    ```

APK debug ada di `app/build/outputs/apk/debug/`.

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| `Unresolved reference` di file Gradle | Nama di `libs.versions.toml` tidak cocok, atau `-` belum diganti titik |
| `cannot find symbol: BuildConfig` | `buildConfig = true` belum ditulis, atau proyek belum di-build |
| `Call requires API level 26` | Nyalakan core library desugaring, atau naikkan `minSdk` |
| `records are not supported in -source 11` | `compileOptions` masih `VERSION_11` |
| Ada dua ikon aplikasi di HP | Versi debug dan rilis sama-sama terpasang. Itu memang tujuan `.debug` |

## Latihan

1. Ganti acaranya dengan ulang tahunmu, lalu tambahkan test untuk tanggal itu.
2. Beri versi debug nama lain supaya mudah dibedakan. Buat `app/src/debug/res/values/strings.xml` yang hanya berisi `app_name`.
3. Hapus `isCoreLibraryDesugaringEnabled`, jalankan `lintDebug`, lalu baca pesannya.

??? question "Tantangan: bagaimana dengan 29 Februari?"
    `LocalDate.of(2027, 2, 29)` melempar `DateTimeException`, karena 2027 bukan tahun kabisat. Coba perbaiki `sisaHari` untuk ulang tahun 29 Februari, dan tulis test-nya lebih dulu.

## Ringkasan

- `app/build.gradle.kts` mengatur aplikasi, dan `libs.versions.toml` menyimpan versi library.
- `minSdk` menentukan HP yang bisa memasang. `compileSdk` menentukan class yang dikenal compiler.
- Fitur bahasa Java diubah otomatis untuk HP lama. Untuk class seperti `java.time`, nyalakan core library desugaring.
- Versi debug untuk belajar, versi rilis untuk pengguna.

## Kode lengkap

`strings.xml` hanya bertambah satu baris `versi`. File yang tidak disebut di sini sama dengan [artikel sebelumnya](membuat-project.md#kode-lengkap).

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "halo-java-gradle/app/src/main/java/id/belajarandroid/halojava/MainActivity.java"
    ```

??? example "Acara.java"
    ```java title="Acara.java"
    --8<-- "halo-java-gradle/app/src/main/java/id/belajarandroid/halojava/Acara.java"
    ```

??? example "AcaraTest.java"
    ```java title="AcaraTest.java"
    --8<-- "halo-java-gradle/app/src/test/java/id/belajarandroid/halojava/AcaraTest.java"
    ```

??? example "activity_main.xml"
    ```xml title="activity_main.xml"
    --8<-- "halo-java-gradle/app/src/main/res/layout/activity_main.xml"
    ```

??? example "strings.xml"
    ```xml title="strings.xml"
    --8<-- "halo-java-gradle/app/src/main/res/values/strings.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "halo-java-gradle/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "halo-java-gradle/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/halo-java-gradle`](https://github.com/topekox/materi-android/tree/main/android/halo-java-gradle).

## Referensi

- [Versi Java dalam build Android](https://developer.android.com/build/jdks)
- [Fitur Java dan desugaring](https://developer.android.com/studio/write/java8-support)
- [Daftar API yang didukung desugaring](https://developer.android.com/studio/write/java11-default-support-table)
- [Version catalog](https://developer.android.com/build/migrate-to-catalogs)
- [Build variant](https://developer.android.com/build/build-variants)
