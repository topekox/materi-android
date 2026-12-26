# Emulator dan Perangkat Fisik

Aplikasi Android perlu dijalankan di perangkat Android. Kamu bisa memakai **emulator**, yaitu HP virtual di komputer, atau **perangkat fisik**, yaitu HP sungguhan. Di artikel ini kita menyiapkan keduanya.

Setelah membacanya, kamu bisa:

- memilih antara emulator dan HP sungguhan
- membuat dan menjalankan perangkat virtual
- menghubungkan HP lewat USB atau Wi-Fi
- memeriksa perangkat yang tersambung dengan `adb`

!!! info "Sebelum mulai"
    Pastikan Android Studio sudah terpasang. Kalau belum, ikuti [Instalasi Android Studio dan SDK](instalasi-android-studio.md).

## Pilih yang mana?

| | Emulator | HP sungguhan |
|---|---|---|
| **Biaya** | Gratis | Perlu punya HP |
| **Beban komputer** | Berat, disarankan RAM 16 GB | Ringan |
| **Mencoba banyak versi dan ukuran layar** | Mudah | Terbatas pada HP yang dimiliki |
| **Kamera, sensor, dan sentuhan** | Disimulasikan | Nyata |
| **Kinerja aplikasi** | Hanya perkiraan | Sesuai kenyataan |

Kamu cukup menyiapkan salah satu untuk mulai belajar. Pilih HP kalau RAM komputermu 8 GB. Sebelum aplikasi dirilis, selalu coba juga di HP sungguhan.

## Menyiapkan emulator

Perangkat virtual disebut **Android Virtual Device (AVD)**. AVD terdiri dari dua bagian utama:

- **Profil perangkat keras:** ukuran layar, resolusi, dan jenis perangkat.
- **System image:** versi Android yang dijalankan.

### Membuka Device Manager

- Dari halaman Welcome: **More Actions → Virtual Device Manager**.
- Dari dalam proyek: **View → Tool Windows → Device Manager**.

![Panel Device Manager berisi satu perangkat virtual bernama Medium Phone API 37.0](../assets/images/persiapan/device-manager.png){ width="497" }

Android Studio biasanya sudah membuatkan satu perangkat saat instalasi. Kalau perangkat seperti di atas sudah ada, kamu bisa langsung ke [Menjalankan emulator](#menjalankan-emulator).

### Membuat perangkat virtual

1. Klik tombol **+**, lalu pilih **Create Virtual Device**.
2. Pilih profil perangkat. **Medium Phone** cocok untuk memulai. Klik **Next**.

    ![Daftar profil perangkat dengan Medium Phone terpilih](../assets/images/persiapan/pilih-perangkat.png){ width="600" }

3. Pilih versi Android di kolom **API**, lalu pilih system image yang bertanda bintang.

    ![Halaman konfigurasi perangkat virtual dengan pilihan API dan system image](../assets/images/persiapan/pilih-system-image.png){ width="600" }

4. Klik **Finish**, lalu tunggu sampai system image selesai diunduh.

!!! warning "Perhatikan ukuran unduhan"
    Ikon panah ke bawah berarti system image belum ada di komputer. Pada contoh di atas ukurannya **2,2 GB**. Kalau kuota terbatas, pilih versi yang sudah terpasang, yaitu yang tidak memiliki ikon unduh.

### Menjalankan emulator

1. Di Device Manager, klik tombol **Start** (ikon segitiga) di baris perangkat.
2. Tunggu sampai layar utama Android muncul. Proses pertama biasanya paling lama.

![Layar utama Android di emulator](../assets/images/persiapan/emulator-beranda.png){ width="270" }

Emulator bisa dipakai seperti HP biasa. Klik mouse berfungsi sebagai sentuhan, dan menyeret mouse berfungsi sebagai usapan. Titik hijau di Device Manager menandakan perangkat sedang menyala, dan tombol kotak merah mematikannya.

## Menyiapkan HP sungguhan

### Mengaktifkan Developer options

Pengaturan untuk pengembang disembunyikan secara bawaan. Cara menampilkannya:

1. Buka **Settings → About phone**.
2. Ketuk **Build number** tujuh kali sampai muncul pesan bahwa kamu sudah menjadi developer.
3. Kembali ke Settings, lalu cari **Developer options**. Di banyak HP, letaknya di dalam **System**.

Letak menunya berbeda di setiap merek. Di HP Samsung, misalnya, Build number ada di **About phone → Software information**. Kalau sulit ditemukan, pakai kolom pencarian di Settings.

### Menghubungkan lewat USB

1. Di **Developer options**, aktifkan **USB debugging**.
2. Hubungkan HP ke komputer dengan kabel data.
3. Di HP akan muncul permintaan izin. Pastikan itu komputermu sendiri, lalu pilih **Allow**.

Kebutuhan tambahan di setiap sistem operasi:

=== "Windows"

    Sebagian HP membutuhkan driver USB dari pembuatnya. Lihat [daftar driver resmi](https://developer.android.com/studio/run/oem-usb).

=== "macOS"

    Tidak ada pengaturan tambahan.

=== "Linux (Ubuntu)"

    Tambahkan akunmu ke grup `plugdev` dan pasang aturan udev:

    ```bash
    sudo usermod -aG plugdev $LOGNAME
    sudo apt-get install android-sdk-platform-tools-common
    ```

    Setelah itu, keluar dari akun dan masuk lagi.

### Menghubungkan lewat Wi-Fi

Cara ini membutuhkan Android 11 atau lebih baru, dan HP harus berada di jaringan Wi-Fi yang sama dengan komputer.

1. Di **Developer options**, aktifkan **Wireless debugging**.
2. Di Android Studio, buka menu pilihan perangkat di bagian atas, lalu pilih **Pair Devices Using Wi-Fi**.
3. Di HP, buka **Wireless debugging**, lalu pilih pemasangan dengan **kode QR** atau **kode enam angka**.
4. Pindai kode QR, atau masukkan kode tersebut di Android Studio.

!!! danger "Matikan kalau tidak dipakai"
    Debugging memberi komputer akses luas ke HP. Izinkan hanya komputer milikmu, jangan memakai Wi-Fi publik, dan matikan debugging setelah selesai.

## Memeriksa perangkat dengan adb

Perintah ini menampilkan semua perangkat yang tersambung:

=== "Windows (PowerShell)"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
    ```

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb devices
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb devices
    ```

Contoh hasil dengan satu emulator:

```text
List of devices attached
emulator-5554	device
```

| Status | Artinya |
|---|---|
| `device` | Tersambung dan siap dipakai |
| `unauthorized` | Izin debugging di HP belum disetujui |
| `offline` | Tersambung, tetapi belum merespons |

## Memilih perangkat untuk aplikasi

Saat proyek terbuka, bagian atas Android Studio menampilkan nama perangkat, misalnya **Medium Phone API 37.0**. Klik nama itu untuk memilih perangkat lain, lalu klik **Run** untuk memasang dan membuka aplikasi di sana.

Kita akan mempraktikkannya di proyek mini [**Halo Android**](proyek-halo-android.md) di akhir bab ini.

## Masalah yang sering muncul

??? question "Emulator sangat lambat atau tidak mau menyala"
    Pastikan virtualisasi aktif dan ruang penyimpanan masih cukup. Tutup aplikasi lain yang berat. Kalau tetap lambat, pakai HP sungguhan.

??? question "HP tidak muncul di Android Studio"
    Periksa apakah USB debugging aktif. Coba kabel lain, karena sebagian kabel hanya untuk mengisi daya. Di Windows, periksa juga driver USB.

??? question "Status HP unauthorized"
    Buka kunci layar HP dan setujui permintaan izin. Kalau tidak muncul, cabut kabelnya, pilih **Revoke USB debugging authorizations** di Developer options, lalu sambungkan lagi.

??? question "Emulator bermasalah setelah sering dipakai"
    Di Device Manager, buka menu tiga titik di baris perangkat, lalu pilih **Wipe Data**. Semua aplikasi dan data di emulator itu akan terhapus.

## Latihan

1. Jalankan satu perangkat, baik emulator maupun HP.
2. Jalankan `adb devices` dan pastikan statusnya `device`.
3. Kapan sebaiknya aplikasi dicoba di HP sungguhan, bukan hanya di emulator?

??? success "Contoh jawaban nomor 3"
    Saat aplikasi memakai kamera, sensor, atau lokasi, saat kita ingin menilai kelancarannya, dan selalu sebelum aplikasi dirilis.

## Ringkasan

- Emulator cocok untuk mencoba banyak versi Android dan ukuran layar, tetapi membutuhkan komputer yang cukup kuat.
- AVD terdiri dari profil perangkat keras dan system image.
- HP perlu mengaktifkan Developer options dan USB debugging atau Wireless debugging.
- `adb devices` menunjukkan apakah perangkat siap dipakai.

## Referensi

- [Membuat dan mengelola perangkat virtual](https://developer.android.com/studio/run/managing-avds)
- [Menjalankan aplikasi di Android Emulator](https://developer.android.com/studio/run/emulator)
- [Menjalankan aplikasi di perangkat fisik](https://developer.android.com/studio/run/device)
- [Mengatur Developer options](https://developer.android.com/studio/debug/dev-options)
