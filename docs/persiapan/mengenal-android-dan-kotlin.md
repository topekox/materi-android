# Mengenal Android dan Kotlin

Sebelum memasang alat dan menulis kode, ada baiknya kita tahu dulu apa yang akan dipelajari. Artikel ini menjelaskan apa itu Android, bagaimana sebuah aplikasi bisa berjalan di dalamnya, dan mengapa kita memakai Kotlin.

Setelah membacanya, kamu bisa:

- menjelaskan bagian utama sistem Android
- membedakan versi Android dan API level
- menjelaskan perjalanan kode sampai menjadi aplikasi di HP
- menyebutkan alasan Kotlin dipakai untuk membuat aplikasi Android

## Apa itu Android?

Android adalah sistem operasi, yaitu perangkat lunak yang mengatur perangkat keras dan menjalankan aplikasi. Android paling dikenal di HP, tetapi juga dipakai di tablet, jam tangan, TV, dan mobil.

Kode dasarnya terbuka dan dikenal sebagai **Android Open Source Project (AOSP)**. Produsen boleh mengambil kode ini lalu menyesuaikannya. Karena itu, tampilan HP dari dua merek bisa berbeda walaupun sama-sama memakai Android.

Bagi pembuat aplikasi, keberagaman ini punya konsekuensi: aplikasi kita akan dipakai di banyak ukuran layar dan versi Android.

## Lapisan di dalam Android

Android tersusun dari beberapa lapisan. Setiap lapisan memakai layanan dari lapisan di bawahnya.

```mermaid
flowchart TD
    A[Aplikasi] --> B[Framework Android]
    B --> C[Android Runtime dan library native]
    C --> D[Hardware Abstraction Layer]
    D --> E[Kernel Linux]
    E --> F[Perangkat keras]
```

| Lapisan | Tugasnya |
|---|---|
| **Aplikasi** | Yang dilihat pengguna, termasuk aplikasi buatan kita |
| **Framework Android** | Kumpulan API untuk membuat tampilan, notifikasi, dan fitur lain |
| **Android Runtime (ART)** | Menjalankan kode aplikasi |
| **Library native** | Kode C/C++ yang dipakai oleh sistem, misalnya untuk grafis |
| **Hardware Abstraction Layer (HAL)** | Penghubung standar ke perangkat keras seperti kamera |
| **Kernel Linux** | Mengatur memori, proses, dan driver |

Lapisan ini tidak perlu dihafal. Sehari-hari kita bekerja di lapisan aplikasi dan memanggil API dari framework. Kita bisa meminta foto dari kamera, misalnya, tanpa tahu cara kerja sensor di setiap HP.

## Versi Android dan API level

Setiap versi Android punya dua penanda:

- **Nomor versi**, yang dilihat pengguna, misalnya Android 17.
- **API level**, angka yang dipakai pembuat aplikasi. Android 17 memakai API level 37.

API level menunjukkan fitur sistem apa saja yang tersedia. Fitur yang baru ada di API 37 tidak otomatis tersedia di HP dengan API yang lebih lama.

Nanti kamu akan menemukan tiga pengaturan ini di setiap proyek:

| Pengaturan | Artinya |
|---|---|
| `minSdk` | Versi terendah yang bisa memasang aplikasi |
| `targetSdk` | Versi yang perilakunya sudah kita siapkan dan uji |
| `compileSdk` | Versi API yang dipakai saat kode dikompilasi |

!!! tip "Cukup kenali dulu"
    Android Studio mengisi ketiganya saat proyek dibuat. Pembahasan lengkapnya ada di bab Dasar Android.

## Dari kode menjadi aplikasi

HP tidak menjalankan file Kotlin secara langsung. Kode kita melewati beberapa tahap dulu:

```mermaid
flowchart LR
    A[Kode Kotlin] --> B[Bytecode]
    B --> C[DEX]
    R[Gambar dan teks] --> D[APK]
    C --> D
    D --> E[Dijalankan ART]
```

1. **Kompilasi:** kode Kotlin diubah menjadi bytecode.
2. **Konversi ke DEX:** bytecode diubah ke format khusus Android yang hemat memori.
3. **Pengemasan:** DEX digabung dengan gambar, teks, dan file lain menjadi **APK**, yaitu file yang dipasang di perangkat.
4. **Menjalankan:** ART menjalankan aplikasi di prosesnya sendiri.

Semua tahap sebelum pemasangan dikerjakan otomatis oleh alat build bernama **Gradle**. Kita cukup menekan tombol **Run** di Android Studio.

!!! note "APK dan AAB"
    Saat menerbitkan aplikasi, kamu juga akan bertemu **Android App Bundle (AAB)**. Format ini diunggah ke Google Play, lalu Google Play membuat APK yang sesuai untuk setiap perangkat. AAB sendiri tidak bisa dipasang langsung di HP.

### Aplikasi berjalan terpisah

Secara bawaan, setiap aplikasi berjalan di ruang terisolasi yang disebut **sandbox**. Satu aplikasi tidak bisa begitu saja membaca data aplikasi lain. Untuk memakai data atau fitur sensitif, seperti kamera dan lokasi, aplikasi harus meminta izin.

## Mengapa Kotlin?

Kotlin adalah bahasa pemrograman yang dikembangkan oleh JetBrains, perusahaan pembuat IntelliJ IDEA. Proyeknya dimulai pada 2010, dan versi 1.0 dirilis pada Februari 2016.

Sejak 2019, pengembangan Android bersifat **Kotlin-first**: library, contoh, dan dokumentasi resminya dirancang dengan mengutamakan Kotlin. Android Studio juga memakai Kotlin secara bawaan untuk proyek baru.

Beberapa keunggulannya:

- **Ringkas.** Banyak hal bisa ditulis dengan lebih sedikit kode.
- **Lebih aman.** Kotlin membedakan data yang boleh kosong dan yang tidak, sehingga banyak kesalahan ketahuan sebelum aplikasi dijalankan.
- **Bisa bekerja bersama Java.** Kode dan library Java tetap bisa dipakai di proyek Kotlin.
- **Dibutuhkan Jetpack Compose.** Compose, alat untuk membuat tampilan yang dipakai di seri ini, ditulis dengan Kotlin.

!!! question "Apakah harus belajar Java dulu?"
    Tidak. Kamu bisa langsung mulai dari Kotlin. Pengetahuan Java baru terasa berguna saat membaca proyek lama atau library yang ditulis dengan Java.

## Melihat Kotlin di aplikasi Android

Berikut potongan kode dari aplikasi pertama yang akan kita buat di akhir bab ini:

```kotlin title="MainActivity.kt"
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Halo, $name!",
        modifier = modifier
    )
}
```

Fungsi itu dipanggil dengan `name = "Android"`, dan hasilnya di emulator seperti ini:

![Aplikasi Halo Android menampilkan teks Halo, Android! di bagian atas layar](../assets/images/persiapan/halo-android.png){ width="360" }

Kamu belum perlu memahami semuanya. Untuk sekarang, perhatikan tiga hal:

- `fun` dipakai untuk membuat fungsi.
- `$name` menyisipkan isi variabel ke dalam teks.
- `@Composable` menandai fungsi yang membuat tampilan.

## Kesalahpahaman umum

- **"Android sama dengan HP Samsung atau Xiaomi."** Android adalah sistem operasinya, sedangkan merek tersebut membuat perangkatnya.
- **"Kotlin hanya untuk Android."** Kotlin juga dipakai di server, web, dan platform lain.
- **"Aplikasi harus memakai fitur versi terbaru."** Lebih penting memilih `minSdk` yang sesuai dengan HP calon pengguna.

## Latihan

1. Buka **Pengaturan → Tentang ponsel** di HP Android dan catat nomor versinya. Nama menunya bisa sedikit berbeda di setiap merek.
2. Cari API level untuk versi tersebut di [daftar rilis platform Android](https://developer.android.com/tools/releases/platforms).
3. Jelaskan dengan kalimatmu sendiri: apa bedanya APK dan kode Kotlin?

??? success "Contoh jawaban nomor 3"
    Kode Kotlin adalah teks yang ditulis dan dibaca manusia. APK adalah paket hasil olahan kode itu bersama gambar dan file lain, yang siap dipasang di perangkat Android.

## Ringkasan

- Android adalah sistem operasi berbasis kernel Linux dengan kode dasar terbuka.
- API level menentukan fitur sistem yang tersedia untuk aplikasi.
- Kode Kotlin diubah menjadi DEX, dikemas dalam APK, lalu dijalankan oleh ART.
- Kotlin adalah bahasa utama untuk pengembangan Android dan menjadi dasar Jetpack Compose.

## Referensi

- [Arsitektur platform Android](https://developer.android.com/guide/platform)
- [Dasar-dasar aplikasi Android](https://developer.android.com/guide/components/fundamentals)
- [Pendekatan Kotlin-first di Android](https://developer.android.com/kotlin/first)
- [FAQ Kotlin](https://kotlinlang.org/docs/faq.html)
