# Instalasi Android Studio dan SDK

Android Studio adalah aplikasi utama untuk membuat aplikasi Android. Di artikel ini kita memasangnya, memeriksa Android SDK, dan memastikan semuanya siap dipakai.

Setelah membacanya, kamu bisa:

- memeriksa apakah komputermu memenuhi syarat
- memasang Android Studio di Windows, macOS, atau Linux
- mengenali komponen penting di dalam Android SDK
- memeriksa hasil instalasi

!!! info "Versi yang dipakai"
    Artikel ini memakai **Android Studio Rabbit 3 (2026.2.3 Patch 1)** di macOS. Di versi atau sistem operasi lain, tampilannya bisa sedikit berbeda.

## Apa saja yang dipasang?

| Komponen | Kegunaannya |
|---|---|
| **Android Studio** | Tempat menulis, menjalankan, dan memperbaiki kode |
| **Android SDK** | Kumpulan alat dan API untuk membuat aplikasi Android |
| **JDK** | Dibutuhkan untuk proses build; sudah disertakan di Android Studio |
| **Android Emulator** | HP virtual untuk mencoba aplikasi |

Kamu **tidak perlu memasang Java atau Kotlin secara terpisah**. Keduanya sudah disiapkan oleh Android Studio dan proyek yang dibuatnya.

## Memeriksa spesifikasi komputer

| | Minimum | Disarankan |
|---|---|---|
| **RAM** | 8 GB, atau 16 GB dengan emulator | 32 GB |
| **Ruang kosong** | 8 GB, atau 16 GB dengan emulator | SSD, 32 GB atau lebih |
| **Windows** | Windows 10 64-bit | Windows 64-bit terbaru |
| **macOS** | macOS 12 | macOS terbaru dengan Apple Silicon |
| **Linux** | 64-bit dengan GNOME, KDE, atau Unity; glibc 2.31 | Versi 64-bit terbaru |

Untuk Windows dan Linux, prosesornya harus mendukung virtualisasi (Intel VT-x atau AMD-V), dan fitur itu harus aktif di BIOS. Komputer Windows dan Linux dengan prosesor ARM belum didukung.

!!! tip "RAM hanya 8 GB?"
    Kamu tetap bisa belajar. Pakai HP Android sebagai pengganti emulator, karena emulator memakan banyak memori. Caranya ada di [Emulator dan perangkat fisik](emulator-dan-perangkat-fisik.md).

## Mengunduh Android Studio

1. Buka halaman resmi [developer.android.com/studio](https://developer.android.com/studio).
2. Klik tombol unduh, lalu baca dan setujui ketentuannya.
3. Pilih file yang sesuai dengan komputermu.

| Sistem | File |
|---|---|
| Windows | `.exe` |
| Mac dengan chip Apple (M1 dan seterusnya) | `.dmg` berakhiran `mac_arm` |
| Mac dengan chip Intel | `.dmg` berakhiran `mac` |
| Linux | `.tar.gz` |

!!! warning "Unduh hanya dari situs resmi"
    Hindari Android Studio dari situs berbagi file. Isinya bisa saja sudah diubah.

Tidak yakin dengan jenis Mac yang dipakai? Buka menu **Apple → About This Mac** dan lihat bagian **Chip** atau **Processor**.

## Memasang Android Studio

=== "Windows"

    1. Klik dua kali file `.exe` yang sudah diunduh.
    2. Ikuti petunjuk instalasi. Biarkan **Android Virtual Device** tercentang kalau ingin memakai emulator.
    3. Buka Android Studio setelah instalasi selesai.

=== "macOS"

    1. Buka file `.dmg` yang sudah diunduh.
    2. Seret **Android Studio** ke folder **Applications**.
    3. Buka Android Studio dari folder Applications. Kalau macOS meminta konfirmasi, pilih **Open**.

=== "Linux"

    1. Ekstrak file `.tar.gz`, misalnya ke `/opt` atau `/usr/local`.
    2. Buka terminal, lalu masuk ke folder `android-studio/bin`.
    3. Jalankan `./studio`.

    Beberapa distribusi 64-bit membutuhkan library tambahan. Daftarnya ada di [panduan instalasi resmi](https://developer.android.com/studio/install#64bit-libs).

## Menyelesaikan Setup Wizard

Saat pertama kali dibuka, Android Studio menampilkan panduan penyiapan. Urutan dan nama halamannya bisa berbeda di setiap versi, tetapi garis besarnya seperti ini:

1. **Impor pengaturan.** Kalau baru pertama kali memasang, pilih untuk tidak mengimpor.
2. **Jenis instalasi.** Pilih **Standard**.
3. **Lisensi.** Baca, lalu setujui lisensi komponen SDK.
4. **Unduhan.** Tunggu sampai komponen SDK selesai diunduh.

Unduhannya cukup besar, jadi pakai koneksi internet yang stabil. Setelah selesai, halaman **Welcome to Android Studio** akan muncul.

!!! note "Diminta masuk ke akun Google?"
    Login hanya diperlukan untuk Gemini dan layanan Google lain. Untuk mengikuti seri ini, kamu bisa memilih **Skip for now**.

## Mengenal SDK Manager

Komponen Android SDK diatur lewat **SDK Manager**. Cara membukanya:

- dari halaman Welcome: **More Actions → SDK Manager**
- dari dalam proyek: ikon roda gigi di kanan atas, lalu **SDK Manager**

### SDK Platforms

Tab ini berisi versi Android yang bisa dipakai untuk membangun aplikasi. Kamu membutuhkan minimal satu.

![Tab SDK Platforms dengan Android 17.0 API level 37.0 berstatus Installed](../assets/images/persiapan/sdk-platforms.png)

Pada contoh di atas, yang terpasang hanya **Android 17.0** dengan API level **37.0**. Itu sudah cukup, jadi kamu tidak perlu mencentang semua versi.

Hindari pilihan bertuliskan **Preview**, **beta**, atau **canary**. Versi itu masih dalam pengembangan dan bisa bermasalah.

### SDK Tools

Tab ini berisi alat pendukung.

![Tab SDK Tools dengan Android Emulator dan Android SDK Platform-Tools berstatus Installed](../assets/images/persiapan/sdk-tools.png)

Pastikan tiga komponen ini terpasang:

| Komponen | Kegunaannya |
|---|---|
| **Android SDK Build-Tools** | Mengolah kode menjadi APK |
| **Android SDK Platform-Tools** | Berisi `adb`, penghubung komputer dengan perangkat Android |
| **Android Emulator** | Menjalankan HP virtual |

Di Windows, kamu mungkin juga membutuhkan **Google USB Driver** untuk menghubungkan HP buatan Google.

Tanda garis di kotak Build-Tools berarti ada versi lain yang tersedia. Pada contoh ini versinya `rc2`, yaitu versi uji coba, sehingga tidak perlu dipasang.

Untuk menambah komponen, centang kotaknya, klik **Apply**, lalu setujui lisensinya. Menghapus centang berarti menghapus komponen tersebut.

## Memeriksa hasil instalasi

Buka terminal dan jalankan `adb` dari folder SDK. Lokasi di bawah adalah lokasi bawaan. Kalau punyamu berbeda, lihat **Android SDK Location** di SDK Manager.

=== "Windows (PowerShell)"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" --version
    ```

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb --version
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb --version
    ```

Hasilnya kurang lebih seperti ini:

```text
Android Debug Bridge version 1.0.41
Version 37.0.3-16887417
```

Nomor versimu boleh berbeda. Selama nomor versi muncul, Platform-Tools sudah terpasang dengan benar.

## Masalah yang sering muncul

??? question "Unduhan SDK gagal atau berhenti"
    Periksa koneksi internet dan ruang penyimpanan, lalu coba lagi lewat SDK Manager. Jaringan kantor atau kampus kadang memblokir unduhan, jadi coba juga jaringan lain.

??? question "Muncul pesan tentang virtualisasi, VT-x, atau AMD-V"
    Aktifkan virtualisasi di BIOS. Di Windows, aktifkan juga **Windows Hypervisor Platform** lewat **Turn Windows features on or off**, lalu mulai ulang komputer.

??? question "Perintah adb tidak ditemukan"
    Folder `platform-tools` belum masuk ke `PATH`. Pakai alamat lengkap seperti contoh di atas. Android Studio sendiri tidak membutuhkan pengaturan ini.

??? question "Android Studio terasa lambat"
    Saat proyek pertama dibuka, Android Studio mengunduh dan mengindeks banyak file. Tunggu sampai proses di bagian bawah jendela selesai, dan tutup aplikasi lain yang berat.

## Latihan

1. Buka SDK Manager dan catat API level yang terpasang di komputermu.
2. Jalankan perintah `adb --version` dan cocokkan nomornya dengan versi **Android SDK Platform-Tools** di SDK Manager.
3. Mengapa kita tidak perlu memasang semua versi di tab SDK Platforms?

??? success "Contoh jawaban nomor 3"
    Aplikasi dibangun dengan satu versi platform, yaitu yang ditulis di `compileSdk`. Versi lain hanya menghabiskan ruang penyimpanan, kecuali ada proyek yang membutuhkannya.

## Ringkasan

- Android Studio sudah membawa JDK, jadi Java tidak perlu dipasang terpisah.
- Setup Wizard mengunduh komponen SDK yang dibutuhkan.
- SDK Manager dipakai untuk menambah, memperbarui, dan menghapus komponen SDK.
- Satu SDK Platform versi stabil, Build-Tools, Platform-Tools, dan emulator sudah cukup untuk memulai.

## Referensi

- [Memasang Android Studio](https://developer.android.com/studio/install)
- [Memperbarui IDE dan alat SDK](https://developer.android.com/studio/intro/update)
- [Akselerasi hardware untuk emulator](https://developer.android.com/studio/run/emulator-acceleration)
