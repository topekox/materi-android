# Proyek Mini: Buku Tamu

Proyek ini menyatukan materi Bab 6 menjadi satu aplikasi yang utuh: masuk dengan akun, menulis pesan yang dibaca bersama, menerima pengumuman, dan **menghapus akun**.

=== "Pesan"

    ![Pesan Ani dan Budi dikelompokkan menurut hari: 25 Desember 2026, Kemarin, dan Hari ini](../assets/images/api-firebase/tamu-pesan.png){ width="270" }

=== "Profil"

    ![Layar Profil milik Ani dengan sakelar Pengumuman menyala](../assets/images/api-firebase/tamu-profil.png){ width="270" }

=== "Hapus akun"

    ![Dialog Hapus akun menampilkan Kata sandi salah](../assets/images/api-firebase/tamu-hapus.png){ width="270" }

=== "Gelap"

    ![Daftar pesan dengan tema gelap](../assets/images/api-firebase/tamu-gelap.png){ width="270" }

=== "Mendatar"

    ![Layar Profil dengan HP mendatar](../assets/images/api-firebase/tamu-datar.png){ width="572" }

Semuanya bisa dibuat di paket **Spark** yang gratis. Foto profil dari artikel 6.7 sengaja tidak dipakai, karena Cloud Storage membutuhkan paket Blaze. Gantinya, huruf pertama dari nama.

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Daftar, masuk, dan keluar | [Authentication](authentication.md) |
| Pesan bersama dan rules | [Realtime Database](realtime-database.md) |
| Menguji tanpa menyentuh data asli | [Emulator Firebase](cloud-storage.md#menyiapkan-emulator-firebase) |
| Pengumuman | [Push notification](push-notification.md) |
| Berpindah layar | [Navigasi](../compose/navigasi.md) |

## Rancangan

```mermaid
flowchart TD
    A{Sudah masuk?} -->|Belum| B[LayarAkun]
    A -->|Sudah| C[LayarPesan]
    C -->|ikon profil| D[LayarProfil]
    D -->|Kembali| C
    D -->|Keluar atau Hapus akun| B
```

Yang baru dibanding artikel sebelumnya:

| File | Tugasnya |
|---|---|
| `NavigasiBukuTamu.kt` | Memilih layar dan menghubungkannya dengan ViewModel |
| `LayarProfil.kt` | Identitas, sakelar pengumuman, keluar, hapus akun |
| `ProfilViewModel.kt` | Urutan menghapus akun |
| `Tanggal.kt` | Tulisan "Hari ini", "Kemarin", atau tanggal |

Tentukan dulu perilakunya sebelum menulis kode:

- Kalau akun dihapus, pesannya bagaimana? **Ikut dihapus.**
- Kalau HP sedang dipegang orang lain? **Kata sandi harus ditulis lagi.**
- Kalau internet putus di tengah jalan? **Akunnya tetap ada, supaya bisa dicoba lagi.**

!!! info "Mengapa hapus akun itu wajib?"
    Google Play mewajibkan aplikasi yang punya fitur daftar akun untuk menyediakan cara menghapus akun beserta datanya **di dalam aplikasi**, ditambah **halaman web** untuk memintanya. Proyek ini membuat bagian yang di dalam aplikasi.

## 1. Menyiapkan proyek

Salin proyek `buku-tamu-notifikasi` menjadi `buku-tamu-lengkap`, tanpa folder `build` dan `.gradle`. Package-nya tetap sama, jadi `google-services.json` yang lama masih berlaku.

Kita perlu dua tambahan: Navigation Compose dan plugin serialization. Keduanya sudah dikenal dari [artikel Navigasi](../compose/navigasi.md). Baris lengkapnya ada di [Kode lengkap](#kode-lengkap).

![Panel Android memperlihatkan file proyek Buku Tamu](../assets/images/api-firebase/studio-buku-tamu-lengkap-file.png)

## 2. Emulator Firebase

Proyek ini punya fitur yang **menghapus data selamanya**. Jangan mengujinya dengan data asli. Kita pakai emulator Firebase, seperti di artikel [Cloud Storage](cloud-storage.md#menyiapkan-emulator-firebase), kali ini untuk akun dan database:

```json title="firebase.json"
--8<-- "buku-tamu-lengkap/firebase.json"
```

Supaya mudah berpindah antara emulator dan Firebase sungguhan, buat sebuah sakelar di Gradle:

```kotlin title="app/build.gradle.kts"
--8<-- "buku-tamu-lengkap/app/build.gradle.kts:24:36"
```

`buildConfigField` membuat konstanta `BuildConfig.PAKAI_EMULATOR` yang bisa dibaca dari Kotlin. Nilainya `false` kalau tidak diatur, dan **selalu** `false` di versi rilis. Aktifkan juga `buildConfig = true` di dalam `buildFeatures`.

```kotlin title="AplikasiBukuTamu.kt"
--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt:10:28"
        FirebasePengumumanRepository(simpanan)
    }
    // ...
```

```kotlin title="AplikasiBukuTamu.kt"
--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt:34:38"
```

!!! warning "Perhatikan `?ns=` pada alamat database"
    Satu emulator bisa berisi banyak database. `ns` adalah nama database yang dituju. File rules hanya dipasang ke database milik proyek demo. Saat kami memeriksa database dengan nama lain, rules-nya **terbuka untuk semua orang**. Kalau alamatnya salah, aplikasimu tampak berjalan, padahal rules-nya tidak pernah diuji.

Jangan lupa izin `http` khusus versi debug di `app/src/debug`, sama seperti di [artikel Cloud Storage](cloud-storage.md#mengizinkan-sambungan-ke-emulator).

## 3. Memilih layar

Tidak ada perintah "pindah ke layar masuk" di aplikasi ini. Layarnya mengikuti satu keadaan: ada pengguna atau tidak.

```kotlin title="NavigasiBukuTamu.kt"
--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/NavigasiBukuTamu.kt:25:43"
```

Begitu pengguna keluar atau akunnya dihapus, `pengguna` menjadi `null` dan `LayarAkun` langsung tampil. Tombol Kembali pun tidak bisa membuka pesan lagi, karena `NavHost`-nya sudah tidak ada.

Di dalamnya ada dua layar yang dihubungkan dengan rute:

```kotlin title="NavigasiBukuTamu.kt"
--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/NavigasiBukuTamu.kt:45:69"
```

`MainActivity` sekarang pendek. Meminta izin notifikasi pindah ke `HalamanProfil`, dekat dengan sakelarnya. Kodenya sama dengan artikel 6.8.

## 4. Mengelompokkan menurut hari

Jam saja tidak cukup: "14.58" itu hari ini atau kemarin?

```kotlin title="Tanggal.kt"
--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/Tanggal.kt:14:22"

--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/Tanggal.kt:24:26"
```

`waktu` adalah jumlah milidetik sejak 1 Januari 1970 **di London**. Kalau langsung dibagi satu hari, pergantian harinya jatuh pada pukul 07.00 WIB. Karena itu selisih zona waktu ditambahkan dulu.

!!! tip "Mengapa bukan `LocalDate`?"
    `java.time.LocalDate` lebih enak dipakai, tetapi baru tersedia mulai Android 8 (API 26). Proyek ini mendukung API 24. Pilihan lainnya adalah mengaktifkan *core library desugaring*.

Judul hari disisipkan di antara pesan:

```kotlin title="LayarPesan.kt"
--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/LayarPesan.kt:174:190"
```

Daftarnya memakai `reverseLayout`, jadi item yang ditulis **belakangan** tampil **di atas**. Itu sebabnya judul hari ditulis setelah pesannya.

## 5. Layar Profil

![LayarProfil.kt dan preview-nya di Android Studio](../assets/images/api-firebase/studio-buku-tamu-lengkap.png)

Sakelar pengumuman menerima ketukan di seluruh barisnya:

```kotlin title="LayarProfil.kt"
--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/LayarProfil.kt:155:175"
```

`Switch` diberi `onCheckedChange = null` karena yang menangani ketukan adalah `Row`. Dengan `Role.Switch`, TalkBack membacanya sebagai satu sakelar, bukan teks dan sakelar yang terpisah.

## 6. Menghapus akun

### Urutannya menentukan

```mermaid
flowchart LR
    A[1. Periksa kata sandi] --> B[2. Hapus semua pesan]
    B --> C[3. Matikan pengumuman]
    C --> D[4. Hapus akun]
```

Mengapa akun dihapus paling akhir? Rules hanya mengizinkan **pemilik** menghapus pesannya. Kalau akunnya hilang lebih dulu, tidak ada lagi yang berhak, dan pesannya tertinggal selamanya.

```kotlin title="ProfilViewModel.kt"
--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/ProfilViewModel.kt:44:67"
```

Kalau satu langkah gagal, langkah berikutnya tidak dijalankan.

### Memeriksa kata sandi

```kotlin title="AkunRepository.kt"
--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/AkunRepository.kt:58:62"

--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/AkunRepository.kt:64:66"
```

`reauthenticate` berarti "buktikan sekali lagi". Selain melindungi HP yang sedang dipinjam, ini juga diminta Firebase: `delete()` ditolak kalau pengguna sudah lama tidak masuk.

### Menghapus semua pesan sekaligus

```kotlin title="PesanRepository.kt"
--8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/PesanRepository.kt:64:69"
```

`updateChildren` mengirim semua penghapusan dalam satu permintaan: **semuanya berhasil, atau tidak sama sekali**. Tidak ada keadaan setengah terhapus.

Pencarian menurut `uid` membutuhkan indeks. Tambahkan `.indexOn` di rules:

```json title="database.rules.json" hl_lines="5"
--8<-- "buku-tamu-lengkap/database.rules.json"
```

Tanpa indeks, server harus memeriksa semua pesan satu per satu.

!!! danger "Rules di komputermu belum berlaku di Firebase"
    Emulator membaca `database.rules.json`. Firebase sungguhan tidak. Salin isinya ke **Realtime Database > Rules** di konsol, lalu klik **Publish**, sebelum memakai fitur ini dengan data asli.

### Bug yang kami temukan: menunggu selamanya

Versi pertama proyek ini tidak punya `withTimeout`. Saat kami memutus sambungan database, dialognya terus menampilkan "Menghapus…" dan tidak bisa ditutup.

Penyebabnya, Realtime Database tidak menganggap putus sambungan sebagai kesalahan. Ia **menunggu** sampai tersambung lagi. Untuk mengirim pesan, sifat itu berguna. Untuk menghapus akun, pengguna perlu jawaban.

`withTimeout(BATAS_TUNGGU)` berhenti menunggu setelah 10 detik:

![Dialog hapus akun menampilkan Tidak bisa terhubung. Periksa internet.](../assets/images/api-firebase/tamu-putus.png){ width="270" }

!!! note "Batasnya"
    `withTimeout` menghentikan **penantian**, bukan perintah yang sudah terkirim. Kalau sambungan putus tepat saat penghapusan dikirim, pesannya bisa saja terhapus setelah tersambung lagi, sedangkan akunnya tetap ada. Aman, karena pengguna tinggal menekan **Hapus selamanya** sekali lagi.

## 7. Mencoba di emulator

1. Buka terminal di folder proyek, lalu jalankan:

    ```bash
    firebase emulators:start --project demo-buku-tamu
    ```

2. Jalankan emulator Android. Di terminal lain, buat terowongannya:

    === "macOS"

        ```bash
        ~/Library/Android/sdk/platform-tools/adb reverse tcp:9099 tcp:9099
        ~/Library/Android/sdk/platform-tools/adb reverse tcp:9000 tcp:9000
        ```

    === "Windows"

        ```powershell
        & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9099 tcp:9099
        & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9000 tcp:9000
        ```

    === "Linux"

        ```bash
        ~/Android/Sdk/platform-tools/adb reverse tcp:9099 tcp:9099
        ~/Android/Sdk/platform-tools/adb reverse tcp:9000 tcp:9000
        ```

3. Tambahkan `emulatorFirebase=true` di `gradle.properties`, klik **Sync Now**, lalu **Run**.
4. Daftar sebagai Ani dan tulis dua pesan.
5. Keluar, daftar sebagai Budi, lalu tulis satu pesan.
6. Masuk lagi sebagai Ani. Buka **Profil**, ketuk **Hapus akun**, dan tulis kata sandi yang **salah**. Tidak ada yang terhapus.
7. Tulis kata sandi yang benar. Kamu kembali ke layar masuk.
8. Buka `http://127.0.0.1:4000/database`. Pesan Ani hilang, pesan Budi masih ada.

Setelah selesai, hapus baris `emulatorFirebase=true` supaya aplikasinya kembali memakai Firebase sungguhan.

!!! note "Pengumuman tidak ikut ditiru"
    Emulator Firebase tidak meniru FCM. Sakelar pengumuman tetap memakai FCM sungguhan, jadi butuh internet.

## 8. Menguji

Urutan penghapusan terlalu penting kalau hanya dicoba dengan tangan. Repository tiruan mencatat setiap panggilan, lalu test memeriksa urutannya:

```kotlin title="ProfilViewModelTest.kt"
--8<-- "buku-tamu-lengkap/app/src/test/java/id/belajarandroid/bukutamu/ProfilViewModelTest.kt:65:73"

--8<-- "buku-tamu-lengkap/app/src/test/java/id/belajarandroid/bukutamu/ProfilViewModelTest.kt:83:89"

--8<-- "buku-tamu-lengkap/app/src/test/java/id/belajarandroid/bukutamu/ProfilViewModelTest.kt:102:111"
```

`advanceTimeBy` memajukan jam tiruan, jadi test-nya tidak benar-benar menunggu 10 detik.

Pergantian hari juga diuji, tepat satu menit sebelum dan sesudah tengah malam:

```kotlin title="TanggalTest.kt"
--8<-- "buku-tamu-lengkap/app/src/test/java/id/belajarandroid/bukutamu/TanggalTest.kt:14:19"
```

Jalankan semuanya dengan `./gradlew testDebugUnitTest`.

Rules-nya kami serang langsung lewat emulator, dengan masuk sebagai Budi:

| Percobaan | Hasil |
|---|---|
| Membaca tanpa masuk | Ditolak |
| Mengirim atas nama Ani | Ditolak |
| Mengubah pesan yang sudah terkirim | Ditolak |
| Menghapus pesan Ani, satu per satu atau sekaligus | Ditolak |
| Menghapus seluruh isi buku tamu | Ditolak |
| Menghapus pesan sendiri | Diizinkan |

## Masalah yang sering muncul

??? question "Tidak bisa masuk, padahal akunnya ada"
    Akun di emulator Firebase terpisah dari akun di Firebase sungguhan. Periksa nilai `emulatorFirebase`, lalu daftar lagi.

??? question "\"Tidak tersambung\" terus tampil"
    Pastikan emulator Firebase berjalan dan `adb reverse` untuk port 9000 sudah dijalankan. Terowongannya hilang setiap kali emulator Android dimatikan.

??? question "Akun hilang setelah emulator Firebase dimatikan"
    Memang begitu: datanya hanya disimpan selama emulatornya berjalan. Tambahkan `--export-on-exit=data --import=data` kalau ingin menyimpannya.

??? question "`BuildConfig` berwarna merah"
    Pastikan `buildConfig = true` ada di `buildFeatures`, klik **Sync Now**, lalu **Build > Assemble Project**.

??? question "\"Pesanmu gagal dihapus\" di Firebase sungguhan"
    Pastikan rules terbaru, termasuk `.indexOn`, sudah di-**Publish** di konsol.

## Latihan

1. Tampilkan jumlah pesan milik pengguna di layar Profil.
2. Setelah sakelar pengumuman dimatikan, apakah pengumumannya langsung berhenti saat HP sedang offline?
3. Apa yang terjadi kalau urutan langkah 2 dan 4 ditukar? Coba di emulator Firebase.

??? success "Petunjuk nomor 1"
    `PesanViewModel` hanya memuat pesan terbaru, jadi menghitung dari sana bisa keliru. Tambahkan fungsi di `PesanRepository` dengan pencarian yang sama seperti `hapusSemuaMilik`, lalu ambil `childrenCount`.

??? success "Jawaban nomor 2"
    Ya, notifikasinya tidak ditampilkan, karena pilihannya disimpan di HP lebih dulu. FCM baru diberi tahu setelah HP tersambung lagi.

??? success "Jawaban nomor 3"
    Akunnya terhapus, lalu penghapusan pesan ditolak rules karena tidak ada lagi yang masuk. Pesannya tertinggal tanpa pemilik. Test `pesanDihapusSebelumAkun` juga gagal, dan memang itu tugasnya.

## Ringkasan

- Layar mengikuti keadaan: ada pengguna atau tidak.
- Uji fitur yang menghapus data di emulator Firebase, bukan dengan data asli.
- Hapus datanya dulu, baru akunnya.
- Minta kata sandi lagi sebelum tindakan yang tidak bisa dibatalkan.
- Realtime Database menunggu tanpa batas saat terputus. Beri batas waktu kalau pengguna perlu jawaban.

Bab 6 selesai. Di [Bab 7](../proyek/index.md), kita membuat aplikasi yang lebih besar dengan menggabungkan beberapa bab.

## Kode lengkap

File yang tidak tercantum di sini sama dengan artikel [Push notification](push-notification.md#kode-lengkap), [Realtime Database](realtime-database.md#kode-lengkap), dan [Authentication](authentication.md#kode-lengkap). Di test lamanya, repository tiruan perlu ditambahi fungsi yang baru.

??? example "NavigasiBukuTamu.kt"
    ```kotlin title="NavigasiBukuTamu.kt"
    --8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/NavigasiBukuTamu.kt"
    ```

??? example "LayarProfil.kt"
    ```kotlin title="LayarProfil.kt"
    --8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/LayarProfil.kt"
    ```

??? example "ProfilViewModel.kt"
    ```kotlin title="ProfilViewModel.kt"
    --8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/ProfilViewModel.kt"
    ```

??? example "Tanggal.kt"
    ```kotlin title="Tanggal.kt"
    --8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/Tanggal.kt"
    ```

??? example "AkunRepository.kt"
    ```kotlin title="AkunRepository.kt"
    --8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/AkunRepository.kt"
    ```

??? example "PesanRepository.kt"
    ```kotlin title="PesanRepository.kt"
    --8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/PesanRepository.kt"
    ```

??? example "LayarPesan.kt"
    ```kotlin title="LayarPesan.kt"
    --8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/LayarPesan.kt"
    ```

??? example "AplikasiBukuTamu.kt"
    ```kotlin title="AplikasiBukuTamu.kt"
    --8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "buku-tamu-lengkap/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt"
    ```

??? example "res/drawable/ic_profil.xml"
    ```xml title="res/drawable/ic_profil.xml"
    --8<-- "buku-tamu-lengkap/app/src/main/res/drawable/ic_profil.xml"
    ```

??? example "res/drawable/ic_kembali.xml"
    ```xml title="res/drawable/ic_kembali.xml"
    --8<-- "buku-tamu-lengkap/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "app/src/debug/AndroidManifest.xml"
    ```xml title="app/src/debug/AndroidManifest.xml"
    --8<-- "buku-tamu-lengkap/app/src/debug/AndroidManifest.xml"
    ```

??? example "app/src/debug/res/xml/izin_emulator.xml"
    ```xml title="app/src/debug/res/xml/izin_emulator.xml"
    --8<-- "buku-tamu-lengkap/app/src/debug/res/xml/izin_emulator.xml"
    ```

??? example "ProfilViewModelTest.kt"
    ```kotlin title="ProfilViewModelTest.kt"
    --8<-- "buku-tamu-lengkap/app/src/test/java/id/belajarandroid/bukutamu/ProfilViewModelTest.kt"
    ```

??? example "TanggalTest.kt"
    ```kotlin title="TanggalTest.kt"
    --8<-- "buku-tamu-lengkap/app/src/test/java/id/belajarandroid/bukutamu/TanggalTest.kt"
    ```

??? example "build.gradle.kts (paling luar)"
    ```kotlin title="build.gradle.kts (paling luar)"
    --8<-- "buku-tamu-lengkap/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "buku-tamu-lengkap/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "buku-tamu-lengkap/gradle/libs.versions.toml"
    ```

## Referensi

- [Mengelola pengguna Firebase](https://firebase.google.com/docs/auth/android/manage-users)
- [Mengindeks data](https://firebase.google.com/docs/database/security/indexing-data)
- [Firebase Local Emulator Suite](https://firebase.google.com/docs/emulator-suite)
- [Aturan hapus akun Google Play](https://support.google.com/googleplay/android-developer/answer/13327111)
- [Navigation Compose](https://developer.android.com/develop/ui/compose/navigation)
