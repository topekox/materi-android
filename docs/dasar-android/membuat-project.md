# Membuat Project

Setiap aplikasi Android dimulai dari sebuah proyek. Android Studio menyiapkannya lewat beberapa pertanyaan: jenis layar, nama aplikasi, identitas, tempat menyimpan, dan versi Android terendah.

Di [Halo Android](../persiapan/proyek-halo-android.md) kita mengisinya dengan cepat supaya aplikasi segera berjalan. Di artikel ini kita berhenti di setiap langkah, karena sebagian jawabannya sulit diganti setelah aplikasi dirilis.

Contohnya aplikasi bernama **Kenalan**:

![Aplikasi Kenalan menampilkan teks Halo, saya Budi!](../assets/images/dasar-android/kenalan-budi.png){ width="270" }

Setelah membacanya, kamu bisa:

- memilih template yang tepat
- mengisi nama, package name, lokasi, dan Minimum SDK dengan alasan yang jelas
- mengetahui apa yang terjadi selama Gradle sync
- menjalankan proyek baru dan mengubah isinya
- membuka, menutup, dan menghapus proyek dengan aman

!!! info "Sebelum mulai"
    Kamu membutuhkan [Android Studio](../persiapan/instalasi-android-studio.md), [emulator atau HP](../persiapan/emulator-dan-perangkat-fisik.md), dan koneksi internet. Gambar di artikel ini diambil dari Android Studio 2026.2. Di versi lain, sebagian nama bisa sedikit berbeda.

## Apa itu proyek?

**Proyek** (*project*) adalah satu folder yang berisi semua bahan aplikasi: kode, gambar, teks, dan pengaturannya. Satu proyek biasanya menghasilkan satu aplikasi.

Android Studio tidak memulai dari folder kosong. Ia menyalin **template**, yaitu kerangka aplikasi yang sudah bisa dijalankan, lalu menyesuaikannya dengan jawabanmu.

```mermaid
flowchart TD
    A[Pilih template] --> B[Isi nama dan pengaturan]
    B --> C[Klik Finish]
    C --> D[File proyek dibuat]
    D --> E[Gradle sync]
    E --> F[Proyek siap dijalankan]
```

## Langkah 1: membuka New Project

Caranya tergantung pada apa yang sedang terbuka:

| Yang terlihat | Yang diklik |
|---|---|
| Halaman **Welcome to Android Studio** | **New Project** |
| Proyek lain | **File → New → New Project** |

Kalau proyek lain sedang terbuka, Android Studio bisa bertanya di mana proyek baru dibuka. **This Window** menggantikan proyek yang sekarang, sedangkan **New Window** membuka jendela kedua.

## Langkah 2: memilih template

Pilih **Phone and large screens** di kiri, klik **Empty Activity**, lalu klik **Next**.

![Jendela New Project dengan kategori Phone and large screens dan template Empty Activity terpilih](../assets/images/persiapan/studio-wizard-template.png)

Kolom kiri menentukan jenis perangkat: HP dan tablet, jam tangan (Wear OS), televisi, mobil, atau perangkat XR. Di sebelah kanan ada template untuk perangkat itu:

| Template | Isinya | Cocok untuk |
|---|---|---|
| **No Activity** | Proyek tanpa layar | Menyusun semuanya sendiri |
| **Empty Activity** | Satu layar dengan Jetpack Compose | Hampir semua materi di blog ini |
| **Navigation UI Activity** | Beberapa layar dengan menu navigasi, memakai Compose | Aplikasi dengan beberapa halaman utama |
| **Empty Views Activity** | Satu layar dengan XML | Bab [Views/XML](../views/index.md) |
| **Basic Views Activity** | Layar XML dengan tombol mengambang | Jalur Views/XML |
| **Game Activity (C++)**, **Native C++** | Proyek dengan kode C++ | Game atau library C++ |

**Activity** adalah satu layar aplikasi. Kita membahasnya di [Activity dan Lifecycle](activity-dan-lifecycle.md).

!!! warning "Dua template yang namanya mirip"
    **Empty Activity** memakai Compose, sedangkan **Empty Views Activity** memakai XML. Cara cepat membedakannya: gambar Empty Activity memuat logo Compose berbentuk kubus.

    Kalau terlanjur salah, buat saja proyek baru. Pada proyek yang masih kosong, itu jauh lebih mudah daripada mengubah isinya.

## Langkah 3: mengisi keterangan proyek

Isi keempat kolomnya. Garis abu-abu pada gambar hanya menutupi nama akun komputer:

![Halaman isian dengan Name Kenalan, package name id.belajarandroid.kenalan, dan Minimum SDK API 24](../assets/images/dasar-android/kenalan-isian.png)

| Kolom | Isi contoh | Bisa diganti nanti? |
|---|---|---|
| **Name** | `Kenalan` | Ya, dengan mudah |
| **Package name** | `id.belajarandroid.kenalan` | Sebelum rilis bisa, setelah rilis tidak |
| **Save location** | Folder pilihanmu | Ya, dengan memindahkan folder saat proyek ditutup |
| **Minimum SDK** | API 24 | Ya, lewat file Gradle |

**Jangan klik Finish dulu.** Kita bahas satu per satu.

### Name

Nama ini muncul di bawah ikon aplikasi. Huruf besar dan spasi boleh dipakai, misalnya `Catatan Belanja`.

![Daftar aplikasi di HP, dengan ikon Kenalan di antara Google dan Maps](../assets/images/dasar-android/kenalan-laci.png){ width="270" }

Android Studio juga memakainya untuk nama proyek dan nama tema di kode. Karena itu, nanti kamu menemukan `KenalanTheme`.

Untuk mengganti nama yang dilihat pengguna, ubah `app_name` di `res/values/strings.xml`:

```xml title="res/values/strings.xml"
--8<-- "kenalan/app/src/main/res/values/strings.xml"
```

### Package name

Ini **identitas unik** aplikasi. Dua aplikasi boleh sama-sama bernama Kenalan, tetapi package name-nya harus berbeda. HP dan Google Play membedakan aplikasi dari sini.

Kebiasaannya adalah menulis nama domain secara terbalik, lalu nama aplikasinya:

```text
belajarandroid.id   →   id.belajarandroid.kenalan
(domain)                (domain terbalik + nama aplikasi)
```

Belum punya domain? Untuk belajar, pakai pola seperti `id.namakamu.kenalan`.

Aturannya:

| Aturan | Benar | Salah |
|---|---|---|
| Minimal dua bagian, dipisah titik | `id.budi.kenalan` | `kenalan` |
| Setiap bagian diawali huruf | `id.budi.kenalan2` | `id.budi.2kenalan` |
| Hanya huruf, angka, dan garis bawah | `id.budi.buku_tamu` | `id.budi.buku-tamu` |
| Bukan kata khusus Java | `id.budi.kelas` | `id.budi.class` |

Supaya mudah dibaca, pakai huruf kecil semua.

??? question "Apa yang terjadi kalau aturannya dilanggar?"
    Kami mengujinya dengan mengganti `applicationId` di file Gradle. Untuk `kenalan`, build gagal dengan pesan:

    ```text
    Package name 'kenalan' ... should contain at least one '.' (dot) character
    ```

    Untuk `id.belajarandroid.2kenalan`:

    ```text
    attribute 'package' in <manifest> tag is not a valid Android package name
    ```

!!! danger "Jangan pakai com.example untuk aplikasi yang akan dirilis"
    Isian bawaan Android Studio diawali `com.example`. Awalan itu hanya untuk contoh, dan Google Play menolaknya. Biasakan menggantinya sejak awal.

    Setelah aplikasi terbit di Google Play, identitasnya tidak bisa diganti lagi. Aplikasi dengan identitas lain dianggap sebagai aplikasi baru.

### Save location

Tempat folder proyek disimpan. Beberapa saran:

- Buat satu folder khusus untuk semua proyek, misalnya `AndroidProjects`.
- Pakai folder tujuan yang **belum ada** atau masih kosong. Android Studio akan membuatnya.
- Hindari spasi dan huruf khusus di nama folder. Sebagian alat bisa bermasalah dengannya, terutama di Windows.
- Jangan simpan di folder yang disinkronkan otomatis, seperti OneDrive atau iCloud. Proses build membuat ribuan file kecil, dan sinkronisasi bisa mengganggunya. Untuk cadangan, pakai [Git](../persiapan/dasar-git.md).

### Minimum SDK

Pilihan ini menentukan **versi Android terendah** yang bisa memasang aplikasimu. Setiap versi Android mempunyai nomor yang disebut **API level**. Misalnya, API 24 adalah Android 7.0.

Klik **Help me choose** di bawah kolom untuk melihat perkiraan jangkauannya:

![Jendela Android Platform/API Version Distribution berisi versi Android, API level, dan persentase perangkat](../assets/images/dasar-android/kenalan-api.png)

Kolom **Cumulative distribution** menunjukkan persentase perangkat yang memakai versi itu **atau yang lebih baru**. Beberapa contoh dari gambar, dengan data per 1 Oktober 2026:

| Minimum SDK | Versi Android | Perangkat yang terjangkau |
|---|---|---|
| API 24 | 7.0 | 99,5% |
| API 28 | 9 | 97,1% |
| API 31 | 12 | 77,8% |
| API 34 | 14 | 56,4% |
| API 36 | 16 | 26,4% |

Makin tinggi angkanya, makin sedikit HP yang bisa memasang aplikasimu. Namun, angka yang terlalu rendah juga menambah pekerjaan, karena fitur baru tidak tersedia di HP lama.

!!! tip "Pilihan untuk belajar"
    Pakai **API 24**, isian bawaan di versi yang kita pakai. Semua contoh di blog ini juga memakainya.

Klik sebuah versi di tabel untuk melihat fitur barunya. Setelah selesai, klik **Cancel** supaya pilihanmu tidak berubah.

Perbedaan `minSdk` dengan `targetSdk` dan `compileSdk` dibahas di [artikel berikutnya](struktur-proyek-dan-gradle.md#minsdk-targetsdk-dan-compilesdk).

## Langkah 4: Finish dan Gradle sync

Periksa sekali lagi, terutama **Package name**, lalu klik **Finish**.

Android Studio membuat file-filenya, membuka proyek, lalu menjalankan **Gradle sync**:

![Android Studio menampilkan Gradle project sync in progress dan Importing kenalan Gradle Project](../assets/images/dasar-android/studio-kenalan-sync.png)

Gradle adalah alat yang merakit kode menjadi aplikasi. Saat sync, ia:

1. membaca file pengaturan proyek
2. mengunduh library yang dibutuhkan
3. memberi tahu Android Studio isi proyek ini

Sync pertama di komputer baru bisa memakan waktu beberapa menit karena banyak yang diunduh. Proyek berikutnya lebih cepat, karena hasil unduhan dipakai lagi.

Tanda bahwa sync masih berjalan dan sudah selesai:

| Bagian | Masih berjalan | Selesai |
|---|---|---|
| Atas editor | **Gradle project sync in progress...** | Pesannya hilang |
| Kanan bawah | Garis kemajuan | Garisnya hilang |
| Dekat tombol Run | **Add Configuration** | **app** |
| Panel kiri | Tampilan **Project** | Tampilan **Android** |

!!! warning "Tunggu sampai selesai"
    Selama sync, kode bisa tampak penuh garis merah dan tombol Run belum bisa dipakai. Itu wajar. Jangan mengubah apa pun dulu.

## Langkah 5: melihat isi proyek

Setelah sync selesai, buka folder di panel kiri dengan mengeklik tanda panahnya:

![Panel Android berisi manifests, kotlin+java, res, dan Gradle Scripts, dengan MainActivity.kt terbuka](../assets/images/dasar-android/studio-kenalan-file.png)

Jawabanmu di wizard tersimpan di file-file ini:

| Jawaban | Disimpan di |
|---|---|
| **Name** | `strings.xml` (`app_name`) dan `settings.gradle.kts` |
| **Package name** | `build.gradle.kts` (Module :app), dan baris `package` di setiap file Kotlin |
| **Minimum SDK** | `build.gradle.kts` (Module :app) |

Buka `build.gradle.kts` (Module :app) dan cari bagian ini:

```kotlin title="app/build.gradle.kts"
android {
    namespace = "id.belajarandroid.kenalan"
    // ...
    defaultConfig {
        applicationId = "id.belajarandroid.kenalan"
        minSdk = 24
        // ...
    }
}
```

Package name muncul dua kali. `applicationId` adalah identitas aplikasi di HP dan Google Play, sedangkan `namespace` dipakai oleh kode. Pada proyek baru, isinya sama.

## Langkah 6: menjalankan aplikasi

Template sudah berupa aplikasi yang utuh. Jalankan dulu sebelum mengubah apa pun. Dengan begitu, kalau nanti ada error, kamu tahu penyebabnya adalah perubahanmu.

1. Pilih emulator atau HP di bagian atas.
2. Pastikan konfigurasi di sebelahnya bertuliskan **app**.
3. Klik **Run**, segitiga hijau.

![Android Studio setelah Run, dengan tombol Stop merah, preview Hello Android, dan pesan Install successfully finished](../assets/images/dasar-android/studio-kenalan-run.png)

Pesan **Install successfully finished** menandakan aplikasinya terpasang. Hasilnya di HP:

![Aplikasi Kenalan yang baru dibuat menampilkan Hello Android!](../assets/images/dasar-android/kenalan-awal.png){ width="270" }

## Langkah 7: membuat perubahan pertama

Sekarang jadikan proyek ini milikmu.

1. Buka `MainActivity.kt`.
2. Klik **Split**, ikon tengah di kanan atas editor, supaya kode dan gambarnya terlihat bersamaan.
3. Di fungsi `Greeting`, ganti isi `text`:

    ```kotlin title="MainActivity.kt" hl_lines="4"
    @Composable
    fun Greeting(name: String, modifier: Modifier = Modifier) {
        Text(
            text = "Halo, saya $name!",
            modifier = modifier
        )
    }
    ```

4. Ganti `"Android"` menjadi namamu di **dua tempat**:

    | Tempat | Memengaruhi |
    |---|---|
    | `name = "Budi"` di dalam `onCreate` | Aplikasi yang berjalan di HP |
    | `Greeting("Budi")` di `GreetingPreview` | Gambar di Android Studio |

5. Klik **Run** lagi.

![Android Studio mode Split: kode di kiri dan preview Halo, saya Budi! di kanan](../assets/images/dasar-android/studio-kenalan.png)

Pada gambar itu, panel kiri disembunyikan supaya preview lebih lega. Klik ikon folder di kiri atas untuk menyembunyikan atau menampilkannya lagi.

??? question "Mengapa preview berubah, tetapi aplikasi di HP tidak?"
    Biasanya hanya `GreetingPreview` yang diganti, atau kamu belum mengeklik **Run** lagi. Preview dan aplikasi memanggil `Greeting` di tempat yang berbeda.

## Mengelola proyek

### Membuka dan menutup

| Tujuan | Caranya |
|---|---|
| Menutup proyek | **File → Close Project** |
| Membuka proyek terakhir | Klik namanya di halaman Welcome |
| Membuka proyek dari folder | **File → Open**, lalu pilih folder **paling luar** |

Folder paling luar adalah yang berisi `settings.gradle.kts`. Kalau yang dibuka folder `app` di dalamnya, Android Studio tidak mengenali proyek dengan benar.

!!! note "Trust Project"
    Saat membuka proyek dari internet, Android Studio bertanya apakah kamu memercayainya. File Gradle bisa menjalankan perintah di komputermu, jadi pilih **Trust Project** hanya kalau kamu mengenal pembuatnya.

### Menghapus

Menghapus proyek dari daftar di halaman Welcome **tidak** menghapus filenya. Untuk menghapusnya sepenuhnya:

1. Tutup proyek di Android Studio.
2. Pastikan tidak ada yang masih kamu butuhkan, atau kirim dulu ke [GitHub](../persiapan/repository-di-github.md).
3. Hapus foldernya lewat Finder atau File Explorer.

Aplikasi yang sudah terpasang di HP tidak ikut terhapus. Copot seperti aplikasi biasa.

## Masalah yang sering muncul

??? question "Finish tidak bisa diklik"
    Ada isian yang belum benar. Baca pesan yang muncul di halaman itu. Penyebab yang umum: package name melanggar aturan, atau folder tujuan sudah berisi file.

??? question "Gradle sync gagal"
    Penyebab tersering adalah internet terputus saat mengunduh. Periksa koneksi, lalu pilih **File → Sync Project with Gradle Files**. Penyebab lain dibahas di [artikel berikutnya](struktur-proyek-dan-gradle.md#membaca-pesan-error-gradle).

??? question "Muncul kotak Add Files to Git"
    Folder proyek berada di dalam repository Git, jadi Android Studio menawarkan untuk mencatat file barunya. Klik **Add** kalau setuju, atau **Cancel** kalau mau melakukannya sendiri dengan `git add`. Aplikasinya tidak terpengaruh.

??? question "Tidak ada @Composable di MainActivity.kt"
    Kamu memilih **Empty Views Activity**. Tandanya, ada `setContentView(R.layout.activity_main)` di kodenya. Buat proyek baru dengan **Empty Activity**.

??? question "Preview bertuliskan A successful build is needed"
    Proyek belum pernah di-build. Klik **Build & Refresh** di bawah tulisan itu, atau klik **Run**.

??? question "Saya salah mengisi package name"
    Kalau proyek masih baru, cara termudah adalah membuat proyek lagi. Kalau kodenya sudah banyak dan aplikasinya **belum dirilis**, ganti `applicationId` di `build.gradle.kts` (Module :app), lalu klik **Sync Now**. `namespace` dan baris `package` boleh tetap.

    HP menganggap hasilnya sebagai aplikasi lain, sehingga yang lama perlu dicopot sendiri.

## Latihan

1. Mana package name yang benar: (a) `id.sari.resep`, (b) `resep`, (c) `id.sari.resep-ibu`, (d) `id.sari.1resep`?
2. Sebuah aplikasi memakai Minimum SDK API 31. Bisakah dipasang di HP dengan Android 10? Kira-kira berapa persen perangkat yang terjangkau?
3. Ganti nama aplikasi menjadi **Kenalan Yuk** tanpa membuat proyek baru.
4. Buat proyek baru bernama **Hobiku** dengan package name milikmu sendiri, lalu tampilkan hobimu.

??? success "Jawaban nomor 1"
    Hanya (a). Pada (b) tidak ada titik, (c) memakai tanda hubung, dan (d) memiliki bagian yang diawali angka.

??? success "Jawaban nomor 2"
    Tidak bisa. Android 10 adalah API 29, lebih rendah dari 31. Menurut tabel di atas, yang terjangkau sekitar 77,8% perangkat.

??? success "Jawaban nomor 3"
    Ubah `app_name` di `res/values/strings.xml`, lalu klik **Run**:

    ```xml
    <string name="app_name">Kenalan Yuk</string>
    ```

    Package name tidak ikut berubah, jadi HP tetap menganggapnya aplikasi yang sama.

??? success "Jawaban nomor 4"
    Isi **Name** dengan `Hobiku` dan **Package name** dengan, misalnya, `id.namakamu.hobiku`. Setelah sync selesai, ubah teks di `Greeting`:

    ```kotlin
    text = "Hobiku: $name",
    ```

    Lalu ganti `"Android"` di `onCreate` dan `GreetingPreview`, misalnya menjadi `"memasak"`.

## Ringkasan

- Proyek dibuat dari template. Untuk Compose, pilih **Empty Activity**.
- **Name** dilihat pengguna dan mudah diganti.
- **Package name** adalah identitas unik. Pilih dengan cermat, dan jangan pakai `com.example` untuk rilis.
- **Minimum SDK** menentukan HP yang bisa memasang aplikasi. API 24 cocok untuk belajar.
- Tunggu Gradle sync selesai, lalu jalankan aplikasinya sebelum mengubah kode.
- Menghapus proyek dari daftar tidak menghapus filenya.

Berikutnya, kita membedah isi proyek di [Struktur Proyek dan Gradle](struktur-proyek-dan-gradle.md).

## Kode lengkap

Hanya `MainActivity.kt` yang diubah. File lainnya dibuat oleh Android Studio.

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "kenalan/app/src/main/java/id/belajarandroid/kenalan/MainActivity.kt"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "kenalan/app/src/main/res/values/strings.xml"
    ```

??? example "build.gradle.kts (Module :app)"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kenalan/app/build.gradle.kts"
    ```

??? example "settings.gradle.kts"
    ```kotlin title="settings.gradle.kts"
    --8<-- "kenalan/settings.gradle.kts"
    ```

## Referensi

- [Membuat proyek](https://developer.android.com/studio/projects/create-project)
- [Mengatur modul aplikasi: application ID](https://developer.android.com/build/configure-app-module)
- [Versi Android dan API level](https://developer.android.com/tools/releases/platforms)
