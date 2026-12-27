# Struktur Proyek dan Gradle

Proyek Android yang baru dibuat sudah berisi puluhan file. Kamu tidak perlu memahami semuanya sekaligus, tetapi perlu tahu di mana mencari kode, gambar, teks, dan pengaturan.

Di artikel ini kita membedah proyek [Halo Android](../persiapan/proyek-halo-android.md), lalu mempelajari **Gradle**, alat yang mengubah semua file itu menjadi aplikasi.

Setelah membacanya, kamu bisa:

- menemukan file yang tepat di dalam proyek
- menjelaskan tugas setiap file Gradle
- membedakan `minSdk`, `targetSdk`, dan `compileSdk`
- menambahkan library dan mengganti versi aplikasi
- membaca pesan saat build gagal

!!! info "Sebelum mulai"
    Buka proyek Halo Android di Android Studio dan tunggu sampai Gradle sync selesai. Artikel ini memakai Android Studio 2026.2 dan Gradle 9.6.0. Di versi lain, sebagian nama atau letak file bisa sedikit berbeda.

## Gambaran besar

Ada tiga istilah yang akan sering muncul:

| Istilah | Artinya | Perumpamaan |
|---|---|---|
| **Proyek** | Seluruh folder kerja | Rumah |
| **Modul** | Bagian proyek yang bisa di-build sendiri | Ruangan di dalam rumah |
| **Gradle** | Alat yang merakit kode menjadi aplikasi | Tukang yang bekerja mengikuti daftar perintah |

Proyek kita punya dua modul:

- `app`: aplikasi Android-nya.
- `latihan-kotlin`: tempat latihan yang dibuat di [Bab 2](../kotlin/program-pertama.md#menyiapkan-tempat-latihan). Kalau kamu melewati bab itu, modul ini tidak ada, dan itu tidak masalah.

## Melihat isi proyek

Panel di sebelah kiri Android Studio menampilkan isi proyek. Klik tanda panah di samping nama untuk membukanya:

![Panel proyek dalam tampilan Android berisi folder manifests, kotlin+java, res, dan Gradle Scripts](../assets/images/dasar-android/struktur-proyek.png){ width="455" }

### Tampilan Android dan Project

Tulisan **Android** di atas panel adalah jenis tampilan. Klik tulisan itu untuk menggantinya. Dua yang paling berguna:

| Tampilan | Isinya | Kapan dipakai |
|---|---|---|
| **Android** | File yang sering dipakai, dikelompokkan menurut fungsinya | Sehari-hari |
| **Project** | Folder yang sebenarnya di komputer | Saat mencari file yang tidak terlihat |

Tampilan Android **bukan** susunan folder asli. Misalnya, Gradle Scripts sebenarnya bukan sebuah folder. File di dalamnya tersebar di beberapa tempat.

Inilah susunan aslinya, tanpa file yang jarang disentuh:

```text
halo-android/
├── app/
│   ├── build.gradle.kts            pengaturan modul app
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/               kode Kotlin
│       │   └── res/                gambar, teks, warna
│       ├── test/                   test yang berjalan di komputer
│       └── androidTest/            test yang berjalan di HP
├── gradle/
│   ├── libs.versions.toml          daftar library dan versinya
│   └── wrapper/                    versi Gradle yang dipakai
├── build.gradle.kts                pengaturan seluruh proyek
├── settings.gradle.kts             daftar modul
├── gradle.properties               pengaturan cara kerja Gradle
├── gradlew, gradlew.bat            menjalankan Gradle dari terminal
└── local.properties                lokasi SDK di komputermu
```

!!! note "Mengapa folder Kotlin bernama java?"
    Android awalnya memakai Java, dan nama folder itu dipertahankan. File Kotlin boleh disimpan di sana.

## Isi modul app

### manifests

`AndroidManifest.xml` adalah kartu identitas aplikasi. Isinya antara lain nama aplikasi, ikon, dan layar yang dibuka pertama kali. Kita membahasnya di artikel berikutnya.

### kotlin+java

Di sinilah kode aplikasi ditulis. Ada tiga kelompok dengan nama package yang sama:

| Kelompok | Isinya |
|---|---|
| `id.belajarandroid.halo` | Kode aplikasi, termasuk `MainActivity.kt` |
| `id.belajarandroid.halo (androidTest)` | Test yang membutuhkan emulator atau HP |
| `id.belajarandroid.halo (test)` | Test yang cukup dijalankan di komputer |

Kode sehari-hari ditulis di kelompok pertama.

### res

`res` adalah singkatan dari *resources*, yaitu bahan selain kode:

| Folder | Isinya |
|---|---|
| `drawable` | Gambar dan ikon |
| `mipmap` | Ikon aplikasi dalam berbagai ukuran |
| `values` | Teks, warna, dan tema |
| `xml` | Pengaturan tambahan, misalnya aturan pencadangan |

### keepRules

Berisi aturan untuk R8, alat yang mengecilkan aplikasi saat dirilis. Untuk sekarang, biarkan saja.

## Apa itu Gradle?

HP tidak bisa menjalankan file `.kt` secara langsung. Kode harus diterjemahkan, gambar dan teks harus dikemas, lalu semuanya disatukan. Proses ini disebut **build**, dan Gradle yang mengaturnya.

```mermaid
flowchart TD
    A[Kode Kotlin] --> D[Gradle]
    B[Resources dan manifest] --> D
    C[Library dari internet] --> D
    D --> E[File APK]
    E --> F[Emulator atau HP]
```

**APK** adalah file aplikasi yang bisa dipasang di HP, mirip file `.exe` di Windows. Saat kamu mengklik **Run**, Android Studio meminta Gradle membuat APK, memasangnya, lalu membukanya.

Gradle sendiri tidak mengenal Android. Kemampuan itu ditambahkan oleh plugin bernama **Android Gradle Plugin (AGP)**.

### Sync dan build itu berbeda

| | Gradle sync | Build |
|---|---|---|
| **Yang dilakukan** | Membaca pengaturan dan mengunduh library | Merakit aplikasi |
| **Kapan** | Setelah file Gradle berubah | Saat aplikasi dijalankan |
| **Hasil** | Android Studio mengenali proyekmu | File APK |

Setiap kali kamu mengubah file Gradle, Android Studio menampilkan pilihan **Sync Now** di atas editor. Kamu juga bisa memilih **File → Sync Project with Gradle Files**.

## Mengenal file Gradle

File berakhiran `.kts` ditulis dengan bahasa Kotlin. Jadi, `{ }`, `=`, dan tanda kutip di dalamnya bekerja seperti yang sudah kamu pelajari.

Ada lebih dari satu file bernama `build.gradle.kts`. Perhatikan keterangan di sampingnya:

| File | Keterangan di Android Studio | Berlaku untuk |
|---|---|---|
| `build.gradle.kts` | Project: Halo_Android | Seluruh proyek |
| `build.gradle.kts` | Module :app | Aplikasi saja |

!!! tip "Yang paling sering diubah"
    Hampir semua perubahan sehari-hari dilakukan di `build.gradle.kts` **(Module :app)** dan `libs.versions.toml`.

### settings.gradle.kts

Bagian terpentingnya ada di akhir:

```kotlin title="settings.gradle.kts"
rootProject.name = "Halo Android"
include(":app")
include(":latihan-kotlin")
```

`include` mendaftarkan modul. Folder yang tidak didaftarkan di sini tidak dianggap sebagai modul.

File ini juga menentukan tempat mengunduh library, yaitu `google()` dan `mavenCentral()`.

### build.gradle.kts (Project)

```kotlin title="build.gradle.kts"
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
}
```

File ini mendaftarkan plugin untuk seluruh proyek. `apply false` berarti pluginnya disiapkan dulu, dan baru dipakai oleh modul yang membutuhkannya.

### build.gradle.kts (Module :app)

Ini file yang paling penting. Mari kita baca per bagian.

**Plugin yang dipakai modul ini:**

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
```

`android.application` menandakan modul ini menghasilkan aplikasi, dan `kotlin.compose` mengaktifkan Jetpack Compose.

**Identitas dan versi:**

```kotlin
android {
    namespace = "id.belajarandroid.halo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "id.belajarandroid.halo"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}
```

| Pengaturan | Artinya |
|---|---|
| `namespace` | Nama package untuk kode yang dibuat otomatis |
| `applicationId` | Identitas unik aplikasi di HP dan Google Play |
| `versionCode` | Nomor versi untuk sistem, berupa bilangan bulat |
| `versionName` | Versi yang dilihat pengguna, berupa teks |
| `testInstrumentationRunner` | Alat yang menjalankan test di HP |

!!! warning "applicationId tidak bisa diganti setelah rilis"
    Google Play mengenali aplikasi dari `applicationId`. Kalau diganti, aplikasinya dianggap sebagai aplikasi baru. Setiap rilis juga harus memakai `versionCode` yang lebih besar dari sebelumnya.

**Cara membuat versi rilis:**

```kotlin
buildTypes {
    release {
        optimization {
            enable = true
        }
    }
}
```

!!! warning "Hapus baris packageScope"
    Proyek dari Android Studio 2026.2 juga memuat baris `packageScope = setOf(...)` di bawah `enable = true`. Hapus baris itu, karena bisa membuat versi rilis langsung tertutup saat dibuka. Penjelasannya ada di [Versi dan Build Rilis](../rilis/versi-dan-build-rilis.md#versi-rilis-yang-langsung-tertutup).

Ada dua jenis build bawaan:

| | debug | release |
|---|---|---|
| **Untuk** | Pengembangan | Pengguna |
| **Dipakai saat klik Run** | Ya, secara bawaan | Tidak |
| **Dioptimalkan** | Tidak | Ya, sesuai pengaturan di atas |

Versi release dibahas di bab [Rilis](../rilis/index.md).

**Pengaturan bahasa dan fitur:**

```kotlin
compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}
buildFeatures {
    compose = true
}
```

Bagian pertama menentukan versi Java untuk hasil build, dan bagian kedua menyalakan Compose. Biarkan sesuai template.

## minSdk, targetSdk, dan compileSdk

Ketiganya memakai angka **API level**, tetapi artinya berbeda:

| Pengaturan | Pertanyaan yang dijawab | Di proyek kita |
|---|---|---|
| `minSdk` | Versi Android terendah yang boleh memasang aplikasi? | 24 (Android 7.0) |
| `targetSdk` | Versi terbaru yang sudah kita uji? | 37 (Android 17) |
| `compileSdk` | Fitur Android versi berapa yang boleh dipakai di kode? | 37 (Android 17) |

Contohnya, untuk aplikasi dengan `minSdk` 24:

- HP dengan Android 6 (API 23) **tidak bisa** memasangnya.
- HP dengan Android 10 (API 29) bisa memasangnya, tetapi fitur yang baru ada di API 37 tidak tersedia di sana.

Kalau HP memakai Android yang lebih baru dari `targetSdk`, sistem bisa menjalankan aplikasi dalam mode kompatibilitas supaya perilakunya tetap seperti yang kita uji.

!!! tip "Memilih minSdk"
    Angka yang lebih kecil menjangkau lebih banyak HP, tetapi menambah pekerjaan karena sebagian fitur baru tidak tersedia. Angka bawaan dari template sudah cukup untuk belajar.

## Library dan version catalog

Library adalah kode buatan orang lain yang bisa kita pakai, misalnya Jetpack Compose. Daftarnya ada di bagian `dependencies` pada `build.gradle.kts` (Module :app):

```kotlin
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

Potongan di atas hanya sebagian. Kata di depannya menentukan kapan library dipakai:

| Kata | Dipakai untuk |
|---|---|
| `implementation` | Aplikasi |
| `testImplementation` | Test di komputer |
| `androidTestImplementation` | Test di HP |
| `debugImplementation` | Versi debug saja |

### Dari mana nama libs berasal?

`libs` merujuk ke file `gradle/libs.versions.toml`, yang disebut **version catalog**. Semua nama dan versi library dikumpulkan di sana:

```toml title="gradle/libs.versions.toml"
[versions]
coreKtx = "1.10.1"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }

[plugins]
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
```

| Bagian | Isinya |
|---|---|
| `[versions]` | Nomor versi |
| `[libraries]` | Alamat library. `version.ref` mengambil versi dari bagian pertama |
| `[plugins]` | Plugin Gradle |

Tanda hubung di katalog berubah menjadi titik di file Gradle: `androidx-core-ktx` dipanggil dengan `libs.androidx.core.ktx`.

### Apa itu BOM?

Compose terdiri dari banyak library yang versinya harus cocok. **BOM** (*Bill of Materials*) mengatur semuanya sekaligus. Karena itu, `androidx-compose-material3` di katalog tidak menuliskan versi.

### Menambahkan library

Langkahnya selalu sama:

1. Tambahkan versinya di `[versions]`.
2. Tambahkan alamatnya di `[libraries]`.
3. Panggil dengan `implementation(libs....)` di `build.gradle.kts` (Module :app).
4. Klik **Sync Now**.

Dokumentasi library sering menampilkan bentuk singkat seperti `implementation("group:nama:versi")`. Cara itu juga berfungsi, seperti yang kita pakai untuk coroutines di Bab 2. Katalog lebih rapi kalau library-nya banyak atau dipakai di beberapa modul.

!!! danger "Pilih library yang tepercaya"
    Library ikut berjalan di dalam aplikasimu. Pakai yang dikelola dengan baik, dan jangan menyalin alamat library dari sumber yang tidak jelas.

!!! warning "Jangan menaikkan semua versi sekaligus"
    Versi library, AGP, Gradle, dan `compileSdk` saling bergantung. Naikkan satu per satu, lalu jalankan aplikasinya. Sebelum mulai, simpan pekerjaanmu dengan `git commit`.

## Praktik: mengganti versi aplikasi

Mari mencoba satu perubahan yang aman.

1. Buka `build.gradle.kts` (Module :app).
2. Ubah kedua baris ini:

    ```kotlin
    versionCode = 2
    versionName = "1.1"
    ```

3. Klik **Sync Now**.
4. Jalankan aplikasi. Pastikan konfigurasi di samping tombol Run adalah **app**, bukan salah satu file latihan Kotlin.
5. Di emulator, tekan lama ikon Halo Android, lalu buka **App info**. Geser sampai ke bagian paling bawah untuk melihat versinya:

    ![Bagian bawah layar App info menampilkan version 1.1](../assets/images/dasar-android/versi-aplikasi.png){ width="270" }

Setelah selesai, kamu boleh mengembalikannya ke `1` dan `"1.0"`. Sebelum itu, hapus aplikasinya dari emulator. Android menolak pemasangan `versionCode` yang lebih rendah dengan pesan `INSTALL_FAILED_VERSION_DOWNGRADE`.

## Build dari terminal

Gradle juga bisa dijalankan tanpa tombol. Buka tab **Terminal** di Android Studio, lalu jalankan:

=== "macOS / Linux"

    ```bash
    ./gradlew assembleDebug
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat assembleDebug
    ```

Kalau berhasil, baris di akhir memuat:

```text
BUILD SUCCESSFUL
```

APK-nya tersimpan di `app/build/outputs/apk/debug/app-debug.apk`. Pada proyek ini ukurannya sekitar 12 MB.

??? question "Muncul pesan tentang JAVA_HOME atau Java tidak ditemukan"
    Terminal belum mengenal Java. Kamu bisa memakai Java bawaan Android Studio:

    === "macOS"

        ```bash
        export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
        ```

    === "Windows (PowerShell)"

        ```powershell
        $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
        ```

    === "Linux"

        ```bash
        export JAVA_HOME="/opt/android-studio/jbr"
        ```

    Sesuaikan foldernya dengan lokasi Android Studio-mu.

    Pengaturan ini hanya berlaku di jendela terminal yang sedang dibuka.

### Apa itu gradlew?

`gradlew` adalah **Gradle Wrapper**. Skrip ini mengunduh dan memakai versi Gradle yang tertulis di `gradle-wrapper.properties`. Dengan begitu, semua orang yang membuka proyekmu memakai versi yang sama, tanpa memasang Gradle sendiri.

### Perintah yang berguna

| Perintah | Kegunaannya |
|---|---|
| `./gradlew assembleDebug` | Membuat APK debug |
| `./gradlew installDebug` | Membuat APK dan memasangnya ke perangkat |
| `./gradlew test` | Menjalankan test di komputer |
| `./gradlew clean` | Menghapus hasil build |

## File yang tidak disimpan ke Git

| File atau folder | Alasannya |
|---|---|
| `build/` | Bisa dibuat ulang kapan saja |
| `.gradle/` | Data sementara Gradle |
| `local.properties` | Berisi lokasi SDK di komputermu, yang berbeda di komputer lain |

Ketiganya sudah tercantum di `.gitignore`. Jangan mengubah isi folder `build/`, karena akan ditimpa saat build berikutnya.

## Membaca pesan error Gradle

Pesan error Gradle sering panjang. Cari dua hal: bagian `What went wrong`, dan nama file beserta nomor barisnya.

??? question "Assignment type mismatch: actual type is 'String', but 'Int?' was expected"
    Tipe nilainya salah. Contohnya, `minSdk = "24"` ditulis dengan tanda kutip. Pesannya menunjukkan tempatnya:

    ```text
    Line 14:         minSdk = "24"
                              ^ Assignment type mismatch
    ```

    Hapus tanda kutipnya.

??? question "Unresolved reference pada libs"
    Nama di file Gradle tidak sama dengan nama di `libs.versions.toml`. Periksa ejaannya, dan ingat bahwa tanda hubung berubah menjadi titik.

??? question "Could not find ..."
    Contohnya:

    ```text
    Could not find androidx.core:core-ktx:99.0.0.
    ```

    Library dengan versi itu tidak ditemukan. Periksa nama dan nomor versinya, serta koneksi internet.

??? question "Library membutuhkan compileSdk yang lebih baru"
    Kamu memakai versi library yang terlalu baru untuk proyekmu. Pakai versi yang lebih lama, atau pasang platform Android yang diminta lewat SDK Manager, lalu naikkan `compileSdk`.

??? question "Sync gagal tanpa alasan yang jelas"
    Coba berurutan, dan berhenti begitu berhasil:

    1. Periksa koneksi internet.
    2. Pilih **File → Sync Project with Gradle Files**.
    3. Pakai `git diff` untuk melihat perubahan terakhir pada file Gradle.
    4. Jalankan `./gradlew clean`, lalu sync lagi.

## Latihan

1. Di file mana kamu mengubah: (a) teks nama aplikasi, (b) versi aplikasi, (c) tampilan layar pertama, dan (d) versi library?
2. Sebuah aplikasi memakai `minSdk` 28. Bisakah dipasang di HP dengan API 26? Bagaimana dengan API 33?
3. Apa perbedaan `versionCode` dan `versionName`?
4. Ganti versi aplikasi menjadi 2.0, jalankan, lalu periksa di App info.

??? success "Contoh jawaban nomor 1"
    - (a) `res/values/strings.xml`
    - (b) `build.gradle.kts` (Module :app)
    - (c) `MainActivity.kt`
    - (d) `gradle/libs.versions.toml`

??? success "Contoh jawaban nomor 2"
    Tidak bisa di API 26, karena lebih rendah dari 28. Bisa di API 33, karena lebih tinggi.

??? success "Contoh jawaban nomor 3"
    `versionCode` adalah bilangan bulat yang dipakai sistem untuk menentukan versi mana yang lebih baru. `versionName` adalah teks yang dilihat pengguna, misalnya `1.1`.

??? success "Contoh jawaban nomor 4"
    ```kotlin
    versionCode = 3
    versionName = "2.0"
    ```

    `versionCode` cukup lebih besar dari sebelumnya, dan tidak harus sama dengan `versionName`.

## Ringkasan

- Proyek terdiri dari satu modul atau lebih, dan aplikasinya ada di modul `app`.
- Kode ada di `kotlin+java`, sedangkan gambar, teks, dan warna ada di `res`.
- Gradle merakit kode, resources, dan library menjadi APK.
- Pengaturan aplikasi ada di `build.gradle.kts` (Module :app), dan versi library ada di `libs.versions.toml`.
- `minSdk` menentukan HP yang didukung, `targetSdk` versi yang diuji, dan `compileSdk` fitur yang bisa dipakai.
- Setelah mengubah file Gradle, lakukan sync.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "settings.gradle.kts"
    ```kotlin title="settings.gradle.kts"
    --8<-- "settings.gradle.kts"
    ```

??? example "build.gradle.kts (Project)"
    ```kotlin title="build.gradle.kts"
    --8<-- "build.gradle.kts"
    ```

??? example "build.gradle.kts (Module :app)"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "gradle/libs.versions.toml"
    ```

## Referensi

- [Ringkasan proyek Android Studio](https://developer.android.com/studio/projects)
- [Mengatur build](https://developer.android.com/build)
- [Mengatur modul aplikasi](https://developer.android.com/build/configure-app-module)
- [Menambahkan dependency](https://developer.android.com/build/dependencies)
- [Version catalog](https://developer.android.com/build/migrate-to-catalogs)
