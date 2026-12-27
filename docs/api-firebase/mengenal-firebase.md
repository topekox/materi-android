# Mengenal Firebase

Aplikasi cuaca kita **membaca** data milik orang lain. Bagaimana kalau aplikasimu perlu menyimpan datanya sendiri di internet, misalnya pesan yang bisa dibaca semua pengguna? Untuk itu kamu membutuhkan server. **Firebase** menyediakannya, tanpa kamu harus membuat server sendiri.

Yang akan kamu pelajari:

- apa itu Firebase, dan kapan memakainya
- bagian mana yang gratis, dan mana yang berbayar
- membuat proyek Firebase, langkah demi langkah
- menghubungkan aplikasi Android ke Firebase
- memastikan aplikasinya benar-benar tersambung

!!! info "Sebelum mulai"
    Kamu membutuhkan akun Google. Akun yang sudah ada boleh dipakai, tidak perlu membuat yang baru. Sebaiknya kamu juga sudah membaca [Mengenal REST API](mengenal-rest-api.md) dan [Menangani Loading dan Error](loading-dan-error.md).

## Hasil akhir

Aplikasi **Buku Tamu**. Untuk sekarang, isinya baru satu layar yang memeriksa sambungan ke Firebase. Artikel-artikel berikutnya akan melengkapinya.

=== "Awal"

    ![Kartu berisi nama proyek Firebase dan tulisan Belum diperiksa](../assets/images/api-firebase/buku-tamu-awal.png){ width="270" }

=== "Terhubung"

    ![Kartu dengan tulisan Terhubung ke Firebase](../assets/images/api-firebase/buku-tamu-ok.png){ width="270" }

=== "Tanpa internet"

    ![Kartu dengan tulisan Tidak bisa terhubung](../assets/images/api-firebase/buku-tamu-gagal.png){ width="270" }

## Apa itu Firebase?

Bayangkan kamu membuka warung. Kamu bisa membangun gedung sendiri, memasang listrik, dan menyewa penjaga. Atau, kamu menyewa kios di pasar: listrik, keamanan, dan parkir sudah diurus. Kamu cukup fokus berjualan.

Firebase adalah kios itu. Google mengurus servernya, dan kamu fokus membuat aplikasi.

![HP Ani dan HP Budi menulis dan membaca data lewat empat layanan Firebase](../assets/images/api-firebase/firebase-gambaran.svg)

Bagian aplikasi yang berjalan di server disebut **backend**. Layanan yang menyediakan backend siap pakai disebut **Backend as a Service** (BaaS).

### Bedanya dengan Room dan REST API

| | Room | REST API orang lain | Firebase |
|---|---|---|---|
| Letak data | Di HP | Di server orang lain | Di server Google, milik proyekmu |
| Bisa dilihat pengguna lain | Tidak | Tergantung API-nya | Ya, kalau kamu izinkan |
| Kamu bisa menulis data | Ya | Biasanya tidak | Ya |
| Tanpa internet | Bisa | Tidak | Terbatas |

Aturan sederhananya: data yang hanya dipakai di satu HP cukup disimpan di Room. Data yang dipakai bersama membutuhkan server.

### Layanan yang akan kita pakai

| Layanan | Kegunaannya | Artikel |
|---|---|---|
| **Authentication** | Mendaftar dan masuk | 6.5 |
| **Realtime Database** | Menyimpan data yang langsung muncul di semua HP | 6.6 |
| **Cloud Storage** | Menyimpan foto dan file | 6.7 |
| **Cloud Messaging** | Mengirim pemberitahuan | 6.8 |

### Apakah gratis?

Ada dua paket:

| | Spark | Blaze |
|---|---|---|
| Biaya | Gratis | Bayar sesuai pemakaian, dengan jatah gratis |
| Data pembayaran | Tidak diminta | Wajib |
| Kalau jatah habis | Layanannya berhenti sementara | Tagihan bertambah |

Proyek baru selalu memakai **Spark**. Jatahnya lebih dari cukup untuk belajar. Contohnya, Realtime Database menyediakan penyimpanan 1 GB dan 100 HP yang tersambung bersamaan.

!!! warning "Cloud Storage membutuhkan Blaze"
    Cloud Storage tidak tersedia di paket Spark. Layanan lain di tabel atas bisa dipakai dengan Spark. Jangan pindah ke Blaze dulu; kita bahas pilihannya di artikel Cloud Storage.

Angka di atas diperiksa pada Desember 2026. Jatah terbarunya ada di [halaman harga Firebase](https://firebase.google.com/pricing).

## Tiga istilah penting

Istilah ini mirip, jadi mari kita bedakan dulu:

```mermaid
flowchart TD
    A[Akun Google] --> B[Proyek Firebase: Belajar Android]
    B --> C[Aplikasi Android: Buku Tamu]
    B --> D[Layanan: database, login, dan lainnya]
```

- **Proyek Firebase** adalah wadahnya. Semua data dan pengaturan ada di sini. Ini berbeda dengan proyek di Android Studio.
- **Aplikasi** didaftarkan ke dalam proyek. Satu proyek bisa punya beberapa aplikasi, misalnya Android dan iOS, yang memakai data yang sama.
- **Firebase Console** adalah halaman web untuk mengelola semuanya.

## 1. Membuat proyek Firebase

1. Buka [console.firebase.google.com](https://console.firebase.google.com/) dan masuk dengan akun Google-mu.
2. Klik **Get started by setting up a Firebase project**. Kalau kamu sudah pernah punya proyek, namanya **Create a new Firebase project**.

### Memberi nama

![Formulir nama proyek berisi Belajar Android, dengan ID proyek di bawahnya](../assets/images/api-firebase/firebase-nama.png)

| Bagian | Isinya |
|---|---|
| **Project name** | Nama untuk kamu baca. Bisa diganti nanti |
| Tulisan kecil di bawahnya | **ID proyek**, dibuat otomatis dan harus unik di seluruh dunia |
| **I accept the Firebase terms** | Baca syaratnya, lalu centang kalau kamu setuju |
| **Join the Google Developer Program** | Tidak wajib. Kami mematikannya |

!!! warning "ID proyek tidak bisa diganti"
    Kalau ingin mengubahnya, klik ikon pensil **sekarang**. Setelah proyeknya jadi, ID itu tetap selamanya. ID-mu pasti berbeda dengan yang ada di gambar.

Klik **Continue**.

### Melewati yang tidak perlu

Dua langkah berikutnya menawarkan fitur tambahan. Keduanya tidak dipakai di materi ini, jadi matikan sakelarnya.

=== "Gemini"

    ![Langkah Gemini in Firebase dengan sakelar dimatikan](../assets/images/api-firebase/firebase-gemini.png)

=== "Google Analytics"

    ![Langkah Google Analytics dengan sakelar dimatikan dan tombol Create project](../assets/images/api-firebase/firebase-analytics.png)

Gemini adalah asisten AI di dalam konsol. Google Analytics mencatat bagaimana orang memakai aplikasimu. Keduanya bisa dinyalakan kapan saja.

Klik **Create project**, lalu tunggu sekitar setengah menit:

![Tulisan Your Firebase project is ready dengan tombol Continue](../assets/images/api-firebase/firebase-siap.png)

Klik **Continue** untuk masuk ke halaman utama proyek.

## 2. Mendaftarkan aplikasi Android

Proyeknya masih kosong. Klik **Add app**, lalu pilih ikon **Android**:

![Pilihan platform di bawah nama proyek, dengan ikon Android ditunjuk](../assets/images/api-firebase/firebase-platform.png)

Di samping nama proyek ada tulisan **Spark plan**, tanda bahwa kamu memakai paket gratis.

### Package name

![Formulir pendaftaran berisi id.belajarandroid.bukutamu dan nama Buku Tamu](../assets/images/api-firebase/firebase-daftar.png)

**Android package name** harus **persis sama** dengan `applicationId` di `app/build.gradle.kts`:

```kotlin title="app/build.gradle.kts"
defaultConfig {
    applicationId = "id.belajarandroid.bukutamu"
}
```

Firebase mengenali aplikasimu dari nama ini. Beda satu huruf saja, proyeknya tidak bisa di-build. **App nickname** bebas, hanya untuk memudahkan kamu.

Klik **Register app**.

### Mengunduh file konfigurasi

![Tombol Download google-services.json dan gambar letak filenya di folder app](../assets/images/api-firebase/firebase-unduh.png)

Klik **Download google-services.json**. File ini seperti kartu alamat: isinya memberi tahu aplikasi proyek Firebase mana yang harus dihubungi.

??? question "Apakah file ini rahasia?"
    Tidak. Isinya memang ikut terbawa di dalam aplikasi, jadi orang lain bisa membacanya. Google juga menyatakan bahwa isinya bukan rahasia. Yang melindungi datamu adalah **Security Rules**, yang kita bahas bersama Realtime Database.

    Meski begitu, kami tidak menyimpannya di GitHub. Alasannya praktis: pembaca harus memakai file dari proyeknya sendiri, bukan proyek kami.

    Yang benar-benar rahasia adalah **service account key**. Jangan pernah memasukkannya ke aplikasi atau GitHub.

Klik **Next**. Langkah ketiga menampilkan kode untuk Gradle:

![Panduan menambahkan plugin google-services dan Firebase BoM](../assets/images/api-firebase/firebase-sdk.png)

Biarkan halaman itu, karena kita menulisnya dengan *version catalog* di langkah berikutnya. Klik **Next**, lalu **Continue to console**. Sekarang aplikasinya muncul di bawah nama proyek:

![Buku Tamu tercantum di proyek Belajar Android](../assets/images/api-firebase/firebase-aplikasi.png)

## 3. Menyiapkan proyek Android

Buat proyek baru dengan template **Empty Activity**, seperti di [Membuat Project](../dasar-android/membuat-project.md):

| Kolom | Isi |
|---|---|
| Name | Buku Tamu |
| Package name | `id.belajarandroid.bukutamu` |
| Minimum SDK | API 24 |

### Menaruh google-services.json

Pindahkan file yang tadi diunduh ke folder **`app`**, sejajar dengan `build.gradle.kts` milik modul:

```text
BukuTamu/
├── app/
│   ├── build.gradle.kts
│   ├── google-services.json   ← di sini
│   └── src/
├── build.gradle.kts
└── settings.gradle.kts
```

!!! warning "Periksa namanya"
    Kalau pernah diunduh sebelumnya, namanya bisa menjadi `google-services (1).json`. Ganti kembali menjadi `google-services.json`.

### Menambahkan library

```toml title="gradle/libs.versions.toml"
[versions]
firebaseBom = "34.19.0"
googleServices = "4.6.0"
kotlinxCoroutines = "1.9.0"

[libraries]
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-installations = { group = "com.google.firebase", name = "firebase-installations" }
kotlinx-coroutines-play-services = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-play-services", version.ref = "kotlinxCoroutines" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutines" }

[plugins]
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```

```kotlin title="build.gradle.kts (paling luar)"
plugins {
    alias(libs.plugins.google.services) apply false
}
```

```kotlin title="app/build.gradle.kts"
plugins {
    alias(libs.plugins.google.services)
}

dependencies {
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.installations)
    implementation(libs.kotlinx.coroutines.play.services)
    testImplementation(libs.kotlinx.coroutines.test)
}
```

Potongan di atas hanya berisi tambahannya. Klik **Sync Now** setelah selesai.

| Bagian | Tugasnya |
|---|---|
| Plugin `google-services` | Membaca `google-services.json` saat build |
| `firebase-bom` | Mengatur versi semua library Firebase supaya cocok satu sama lain |
| `firebase-installations` | Memberi tanda pengenal untuk setiap pemasangan aplikasi. Kita memakainya untuk menguji sambungan |
| `kotlinx-coroutines-play-services` | Membuat fungsi Firebase bisa ditunggu dengan `await()` |

Perhatikan bahwa `firebase-installations` tidak punya versi. **BoM** (*Bill of Materials*) yang menentukannya, sama seperti BoM milik Compose. Kita memakai `34.19.0` karena library Authentication di BoM 35 belum bisa dipakai dengan Kotlin 2.2 milik proyek ini.

Tambahkan juga izin internet di `AndroidManifest.xml`, di atas `<application>`:

```xml title="AndroidManifest.xml"
<uses-permission android:name="android.permission.INTERNET" />
```

Setelah file Kotlin di langkah berikutnya dibuat, susunan proyeknya seperti ini. `google-services.json` terlihat di bagian bawah `app`:

![Panel Android berisi file Kotlin dan google-services.json](../assets/images/api-firebase/studio-buku-tamu-file.png)

## 4. Menghubungi Firebase

```kotlin title="KoneksiFirebase.kt"
--8<-- "buku-tamu/app/src/main/java/id/belajarandroid/bukutamu/KoneksiFirebase.kt:8:14"
```

`Firebase.app` tersedia tanpa kita siapkan. Plugin Gradle tadi menyimpan isi `google-services.json` ke dalam aplikasi, lalu Firebase membacanya saat aplikasi dibuka.

Kedua fungsi itu menguji hal yang berbeda:

- `idProyekFirebase()` hanya membaca konfigurasi di HP. Hasilnya muncul walaupun internet mati.
- `hubungiFirebase()` benar-benar mengirim permintaan ke server Firebase. `true` berarti minta jawaban baru, bukan yang tersimpan.

### Apa itu await?

Fungsi Firebase tidak langsung memberi hasil, tetapi mengembalikan **Task**, yaitu pekerjaan yang masih berjalan. `await()` menunggunya selesai tanpa membuat layar macet. Kalau gagal, `await()` melempar exception yang bisa ditangkap dengan `try` dan `catch`.

Kita akan memakai pola ini di semua layanan Firebase.

## 5. ViewModel

```kotlin title="KoneksiViewModel.kt"
--8<-- "buku-tamu/app/src/main/java/id/belajarandroid/bukutamu/KoneksiViewModel.kt:14:33"
```

Polanya sama seperti di aplikasi cuaca:

- `enum class` menyebutkan semua keadaan layar. Tidak ada yang membawa data, jadi `sealed interface` tidak diperlukan.
- `FirebaseException` adalah induk kesalahan dari Firebase. Rinciannya dicatat di Logcat.
- `hubungi` diterima sebagai parameter, supaya test bisa menggantinya.

## 6. Layar

Layarnya berisi satu kartu dan satu tombol. Tulisannya mengikuti keadaan:

```kotlin title="LayarKoneksi.kt"
--8<-- "buku-tamu/app/src/main/java/id/belajarandroid/bukutamu/LayarKoneksi.kt:61:66"
```

Empat preview memperlihatkan semua keadaan, tanpa menyentuh Firebase:

![Mode Split dengan empat preview: belum diperiksa, memeriksa, terhubung, dan gagal](../assets/images/api-firebase/studio-buku-tamu.png)

`LayarKoneksi` menerima `idProyek` sebagai teks biasa. Kalau ia memanggil `Firebase.app` sendiri, preview akan gagal, karena Firebase hanya disiapkan saat aplikasi berjalan.

Terakhir, sambungkan semuanya:

```kotlin title="MainActivity.kt"
--8<-- "buku-tamu/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt:12:29"
```

## 7. Mencobanya

1. Klik **Run**. Kartunya menampilkan **ID proyekmu**, bukan ID kami. Kalau ID-nya benar, `google-services.json` sudah terbaca.
2. Ketuk **Periksa koneksi**. Tulisannya berubah menjadi "Terhubung ke Firebase".
3. Matikan Wi-Fi dan data seluler, lalu ketuk lagi. Pesan kegagalan muncul.
4. Nyalakan internet, tunggu tersambung, lalu ketuk sekali lagi.

Kami menjalankan keempat langkah itu di emulator dengan proyek Firebase sungguhan. Versi rilisnya juga kami coba.

Di Logcat, cari `FirebaseInitProvider`. Baris ini menandakan Firebase sudah siap:

```text
FirebaseApp initialization successful
```

## 8. Menguji

Test tidak boleh bergantung pada server Firebase. Karena itu, `hubungi` diganti dengan jawaban yang kita atur sendiri:

```kotlin title="KoneksiViewModelTest.kt"
--8<-- "buku-tamu/app/src/test/java/id/belajarandroid/bukutamu/KoneksiViewModelTest.kt:13:31"
```

`CompletableDeferred` adalah jawaban yang ditahan. Selama belum dilepas dengan `complete`, keadaannya tetap `MEMERIKSA`, jadi keadaan yang biasanya hanya sekejap pun bisa diperiksa.

Jalankan dengan `./gradlew test`.

## Masalah yang sering muncul

??? question "File google-services.json is missing"
    File-nya belum ada di folder `app`, atau namanya berbeda. Pesan lengkapnya menyebutkan semua lokasi yang diperiksa.

    Kalau kamu mengunduh proyek contoh dari GitHub, pesan ini pasti muncul. Buat proyek Firebase-mu sendiri, lalu taruh filenya di folder `app`.

??? question "No matching client found for package name"
    `applicationId` di Gradle berbeda dengan package name yang didaftarkan. Daftarkan aplikasi baru dengan nama yang benar di Firebase Console, lalu unduh ulang filenya.

??? question "Default FirebaseApp is not initialized in this process"
    Plugin `google-services` belum dipasang di `app/build.gradle.kts`. Menulisnya di file paling luar saja tidak cukup, karena di sana ada `apply false`.

??? question "Firebase Installations Service is unavailable"
    Server tidak bisa dihubungi. Periksa internet di HP atau emulator.

??? question "File google-services.json hilang. Apakah harus membuat proyek baru?"
    Tidak. Di Firebase Console, buka **Settings**, lalu pengaturan proyek. File itu bisa diunduh lagi kapan saja dari bagian aplikasimu.

## Latihan

1. Tampilkan juga package name yang terdaftar di bawah ID proyek.
2. Apa yang terjadi kalau `applicationId` diganti menjadi `id.belajarandroid.tamu`?
3. Untuk setiap data ini, mana yang lebih cocok: Room atau Firebase?
    - pilihan tema gelap
    - komentar di artikel
    - catatan pribadi yang hanya dibuka di satu HP

??? success "Jawaban nomor 1"
    Package name tersedia di `Context`. Tambahkan parameter `namaPaket: String` di `LayarKoneksi`, tampilkan dengan `Text(text = namaPaket)`, lalu isi dari `MainActivity`:

    ```kotlin
    namaPaket = packageName,
    ```

    Tambahkan juga nilainya di fungsi `Contoh` untuk preview.

??? success "Jawaban nomor 2"
    Build gagal dengan pesan `No matching client found for package name 'id.belajarandroid.tamu'`. Kami sudah mencobanya.

??? success "Jawaban nomor 3"
    Komentar cocok di Firebase karena dibaca banyak orang. Catatan pribadi cukup di Room. Pilihan tema malah tidak membutuhkan keduanya: [DataStore](../data-lokal/datastore.md) sudah cukup.

## Ringkasan

- Firebase menyediakan backend siap pakai, sehingga kamu tidak perlu membuat server.
- Satu proyek Firebase bisa berisi beberapa aplikasi dan layanan.
- Paket Spark gratis dan tidak meminta data pembayaran.
- `google-services.json` ditaruh di folder `app`, dan package name-nya harus sama persis.
- BoM mengatur versi library Firebase.
- `await()` menunggu pekerjaan Firebase dari dalam coroutine.

Aplikasimu sekarang tersambung ke Firebase. Berikutnya, kita kenali penggunanya dengan [Authentication](authentication.md).

## Kode lengkap

Klik nama file untuk melihat isinya. File tema sama dengan bawaan template. `google-services.json` tidak disertakan, karena kamu harus memakai file dari proyekmu sendiri.

??? example "KoneksiFirebase.kt"
    ```kotlin title="KoneksiFirebase.kt"
    --8<-- "buku-tamu/app/src/main/java/id/belajarandroid/bukutamu/KoneksiFirebase.kt"
    ```

??? example "KoneksiViewModel.kt"
    ```kotlin title="KoneksiViewModel.kt"
    --8<-- "buku-tamu/app/src/main/java/id/belajarandroid/bukutamu/KoneksiViewModel.kt"
    ```

??? example "LayarKoneksi.kt"
    ```kotlin title="LayarKoneksi.kt"
    --8<-- "buku-tamu/app/src/main/java/id/belajarandroid/bukutamu/LayarKoneksi.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "buku-tamu/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "buku-tamu/app/src/main/AndroidManifest.xml"
    ```

??? example "AturanMain.kt"
    ```kotlin title="AturanMain.kt"
    --8<-- "buku-tamu/app/src/test/java/id/belajarandroid/bukutamu/AturanMain.kt"
    ```

??? example "KoneksiViewModelTest.kt"
    ```kotlin title="KoneksiViewModelTest.kt"
    --8<-- "buku-tamu/app/src/test/java/id/belajarandroid/bukutamu/KoneksiViewModelTest.kt"
    ```

??? example "build.gradle.kts (paling luar)"
    ```kotlin title="build.gradle.kts (paling luar)"
    --8<-- "buku-tamu/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "buku-tamu/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "buku-tamu/gradle/libs.versions.toml"
    ```

## Referensi

- [Menambahkan Firebase ke aplikasi Android](https://firebase.google.com/docs/android/setup)
- [Memahami proyek Firebase](https://firebase.google.com/docs/projects/learn-more)
- [Library Firebase dan BoM](https://firebase.google.com/docs/android/learn-more)
- [API key di Firebase](https://firebase.google.com/docs/projects/api-keys)
- [Firebase Installations](https://firebase.google.com/docs/projects/manage-installations)
- [Harga Firebase](https://firebase.google.com/pricing)
