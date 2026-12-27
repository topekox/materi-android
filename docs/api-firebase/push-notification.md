# Push Notification: Pengumuman

Sejauh ini, pengguna harus membuka Buku Tamu untuk tahu ada kabar baru. Dengan **push notification**, kabarnya yang mendatangi pengguna, bahkan saat aplikasinya tertutup.

Kita memakai **Firebase Cloud Messaging** (FCM), yang gratis di paket Spark. Pengguna memilih sendiri lewat ikon lonceng, lalu kamu mengirim pengumuman dari konsol Firebase.

Yang akan kamu pelajari:

- perbedaan notifikasi lokal dan push notification
- cara pesan sampai ke HP yang tepat
- meminta izin pada saat yang pas
- berlangganan dan berhenti dari sebuah **topik**
- menerima pesan saat aplikasi terbuka dan tertutup
- mengirim ke satu HP atau ke semua pelanggan

!!! info "Sebelum mulai"
    Selesaikan dulu [Realtime Database](realtime-database.md), karena kita melanjutkan proyeknya. Channel, `PendingIntent`, dan izin notifikasi sudah dibahas di [Service, Receiver, dan Notifikasi](../dasar-android/service-receiver-notifikasi.md).

## Hasil akhir

=== "Lonceng mati"

    ![Buku Tamu dengan ikon lonceng dicoret di app bar](../assets/images/api-firebase/notif-mati.png){ width="270" }

=== "Meminta izin"

    ![Dialog Allow Buku Tamu to send you notifications?](../assets/images/api-firebase/notif-izin.png){ width="270" }

=== "Dinyalakan"

    ![Ikon lonceng menyala dan tulisan Pengumuman dinyalakan](../assets/images/api-firebase/notif-nyala.png){ width="270" }

=== "Aplikasi terbuka"

    ![Notifikasi Buku Tamu dibuka lagi muncul di atas layar aplikasi](../assets/images/api-firebase/notif-depan.png){ width="270" }

=== "Aplikasi tertutup"

    ![Notifikasi yang sama di panel notifikasi](../assets/images/api-firebase/notif-topik.png){ width="270" }

## Apa itu push notification?

Di Bab 3, notifikasi "Teh siap!" dibuat oleh aplikasi di HP itu sendiri. Itu **notifikasi lokal**. Push notification **dipicu dari luar**, lewat internet.

| | Notifikasi lokal | Push notification |
|---|---|---|
| Pemicunya | Aplikasi di HP | Server atau konsol |
| Internet | Tidak perlu | Perlu |
| Contoh | Alarm, timer | Promo, pesan baru, pengumuman |

FCM bekerja seperti kantor pos:

```mermaid
flowchart LR
    A[Kamu<br>di konsol] -->|Pengumuman| B[FCM]
    B --> C[HP Ani]
    B --> D[HP Budi]
    B -.->|Tidak berlangganan| E[HP Citra]
```

Aplikasimu tidak perlu terus berjalan untuk menunggu. Google Play services di HP menjaga satu sambungan ke FCM untuk semua aplikasi, sehingga baterainya lebih hemat.

### Alamat tujuan

Kantor pos membutuhkan alamat. FCM mengenal dua macam:

| Tujuan | Seperti | Cocok untuk |
|---|---|---|
| **Installation ID** | Alamat satu rumah | Satu HP tertentu, atau pengujian |
| **Topik** | Daftar langganan koran | Kabar yang sama untuk banyak orang |

**Firebase Installation ID** (FID) mewakili satu aplikasi yang terpasang di satu HP. Nilainya bisa berganti, misalnya setelah aplikasi dipasang ulang.

!!! note "Tutorial lain memakai `token`"
    Cara lama memakai *registration token* lewat `getToken()` dan `onNewToken()`. Dokumentasi Firebase sekarang menganjurkan Installation ID, dan menyebutkan dukungan untuk cara lama bisa dihentikan mulai 29 September 2027. Artikel ini langsung memakai cara baru.

### Siapa yang boleh mengirim?

| Pengirim | Butuh server? | Contoh |
|---|---|---|
| Konsol Firebase | Tidak | Pengumuman yang ditulis manual |
| Server milikmu | Ya | Status pesanan |
| Cloud Functions | Server dikelola Google, butuh paket Blaze | Notifikasi otomatis saat ada pesan baru |

!!! danger "Jangan mengirim push langsung dari aplikasi"
    Mengirim lewat FCM membutuhkan kunci rahasia proyek. Kalau kunci itu ditaruh di aplikasi, siapa pun yang membongkar APK-nya bisa mengirim notifikasi ke semua penggunamu.

    Itu sebabnya "beri tahu Ani saat Budi menulis pesan" tidak bisa dibuat hanya dengan kode Android. Di artikel ini kita mengirim dari konsol.

## Menyiapkan proyek

### Menambah library

```toml title="gradle/libs.versions.toml"
[versions]
datastore = "1.3.0"

[libraries]
firebase-messaging = { group = "com.google.firebase", name = "firebase-messaging" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
```

```kotlin title="app/build.gradle.kts"
implementation(libs.androidx.datastore.preferences)
implementation(libs.firebase.messaging)
```

Klik **Sync Now**. Kita memakai [DataStore](../data-lokal/datastore.md) untuk mengingat pilihan pengguna. FCM sudah aktif di setiap proyek Firebase, jadi tidak ada yang perlu dinyalakan di konsol.

### Mendaftarkan di manifest

Tambahkan di dalam `<application>`, setelah `</activity>`:

```xml title="AndroidManifest.xml"
--8<-- "buku-tamu-notifikasi/app/src/main/AndroidManifest.xml:30:46"
```

- `<service>` menerima pesan dari FCM. `exported="false"` menutupnya dari aplikasi lain.
- `installation_id_enabled` menyalakan cara baru yang memakai Installation ID.
- `default_notification_channel_id` dan `default_notification_icon` dipakai saat **FCM sendiri** yang menampilkan notifikasinya. Tanpa keduanya, notifikasi masuk ke channel bawaan dan ikonnya kurang jelas.

Izin `POST_NOTIFICATIONS` sudah dibawa oleh library FCM, jadi tidak perlu ditulis. Salin juga `ic_lonceng.xml` dan `ic_lonceng_mati.xml` dari [Kode lengkap](#kode-lengkap).

## Menulis kodenya

![Panel Android berisi LayananPengumuman, Notifikasi, PengumumanRepository, dan PengumumanViewModel](../assets/images/api-firebase/studio-buku-tamu-notifikasi-file.png)

| File | Tugasnya |
|---|---|
| `Notifikasi.kt` | Channel dan tampilan notifikasi |
| `LayananPengumuman.kt` | Menerima pesan dari FCM |
| `PengumumanRepository.kt` | Berlangganan dan menyimpan pilihan |
| `PengumumanViewModel.kt` | Keadaan lonceng |

### Channel dan notifikasi

```kotlin title="Notifikasi.kt"
--8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/Notifikasi.kt:11:22"
}
```

Nilai `"pengumuman"` harus sama persis dengan yang ada di manifest. `IMPORTANCE_HIGH` membuat notifikasinya muncul sebentar di atas layar.

`bolehNotifikasi()` di file yang sama memeriksa apakah notifikasi aplikasi ini diizinkan. Fungsi `tampilkanPengumuman` membuat notifikasi seperti di Bab 3, dengan satu tambahan: `BigTextStyle`, supaya teks yang panjang bisa dibuka penuh.

Channel dibuat di `onCreate` milik `Application`:

```kotlin title="AplikasiBukuTamu.kt"
--8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt:7:25"
```

Mengapa bukan di `MainActivity`? Saat aplikasi tertutup lalu pesan datang, Android hanya menjalankan `Application` dan service-nya. Activity tidak ikut dibuka.

### Menerima pesan

```kotlin title="LayananPengumuman.kt"
--8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/LayananPengumuman.kt:7:23"
```

`onMessageReceived` tidak selalu dipanggil. Untuk pesan dari konsol, aturannya:

| Keadaan aplikasi | Yang menampilkan notifikasi |
|---|---|
| Terbuka di layar | **Kode kita**, lewat `onMessageReceived` |
| Di latar belakang atau tertutup | **FCM**, memakai channel dan ikon dari manifest |

Ini sumber kebingungan yang paling umum. Kalau `onMessageReceived` dibiarkan kosong, pesan yang datang saat aplikasi terbuka hilang tanpa jejak.

??? question "Bagaimana dengan data message?"
    Pesan FCM ada dua jenis. **Notification message** berisi judul dan teks, dan itulah yang dikirim konsol. **Data message** hanya berisi pasangan kunci dan nilai, selalu masuk ke `onMessageReceived`, dan hanya bisa dikirim dari server.

`onRegistered` dipanggil saat HP terdaftar atau saat ID-nya berganti. Kita memakainya untuk dua hal: mencatat ID di Logcat untuk pengujian, dan menyamakan langganan.

### Berlangganan topik

```kotlin title="PengumumanRepository.kt"
--8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/PengumumanRepository.kt:18:21"

--8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/PengumumanRepository.kt:32:61"
```

- Topik **tidak perlu dibuat dulu** di konsol. Topik ada begitu HP pertama berlangganan.
- FCM tidak menyediakan cara bertanya "apakah HP ini berlangganan?". Karena itu, pilihannya kita simpan sendiri di DataStore.
- Kita tidak menunggu jawaban server. Tanpa internet, Firebase menyimpan permintaannya dan mencoba lagi nanti.
- `sinkronkan` menjaga keduanya tetap sama. Contohnya, saat pengguna pindah ke HP baru, pilihan "aktif" ikut dipulihkan dari cadangan, tetapi HP barunya belum berlangganan.

!!! warning "Topik bukan tempat rahasia"
    Topik cocok untuk kabar yang boleh diketahui semua orang. Jangan mengirim data pribadi lewat topik.

### Keadaan lonceng

```kotlin title="PengumumanViewModel.kt"
--8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/PengumumanViewModel.kt:18:42"
    // ...
}
```

Lonceng menyala hanya kalau **dua syarat** terpenuhi: pengguna memilihnya, dan notifikasinya tidak diblokir. Tanpa syarat kedua, lonceng bisa tampak menyala padahal pengguna sudah mematikan notifikasi di Pengaturan.

### Tombol lonceng

```kotlin title="LayarPesan.kt"
--8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/LayarPesan.kt:152:162"
```

`contentDescription` menjelaskan apa yang **terjadi kalau diketuk**, bukan nama gambarnya. Pembaca layar akan mengucapkan "Nyalakan pengumuman".

Tombol ini dipasang di `actions` milik `TopAppBar`, sebelum **Keluar**. Lihat hasilnya di mode **Split**:

![Android Studio mode Split dengan preview lonceng mati dan lonceng menyala](../assets/images/api-firebase/studio-buku-tamu-notifikasi.png)

### Meminta izin pada saat yang pas

Jangan meminta izin begitu aplikasi dibuka. Pengguna belum tahu gunanya, dan kalau ditolak dua kali, dialognya tidak muncul lagi. Kita memintanya **setelah lonceng diketuk**, saat alasannya sudah jelas.

```kotlin title="MainActivity.kt"
--8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt:43:46"
```

`onResume` memeriksa ulang izin setiap kali layar tampil, termasuk sepulang dari Pengaturan. Lalu di dalam `Beranda`:

```kotlin title="MainActivity.kt"
val mintaIzin = rememberLauncherForActivityResult(RequestPermission()) { diizinkan ->
    pengumuman.nyalakan(diizinkan)
}
```

```kotlin title="MainActivity.kt (parameter LayarPesan)"
--8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt:72:80"
```

Empat kemungkinan saat lonceng diketuk:

1. Sedang aktif: matikan.
2. Sudah diizinkan: langsung nyalakan.
3. Belum diizinkan, Android 13 ke atas: tampilkan dialog izin.
4. Diblokir di Android 12 ke bawah: arahkan ke Pengaturan, karena di sana tidak ada dialognya.

## Mengirim ke satu HP

Emulatornya harus memakai gambar sistem dengan **Google Play** atau Google APIs.

1. Jalankan aplikasinya, masuk, ketuk lonceng, lalu **Allow**.
2. Buka **Logcat** dan saring dengan `tag:BukuTamu`. Salin ID yang muncul:

    ```text
    D  Installation ID: eWfg...PuN
    D  Berlangganan topik pengumuman berhasil
    ```

3. Tekan tombol Home, supaya aplikasinya di latar belakang.
4. Di [konsol Firebase](https://console.firebase.google.com), buka **DevOps & Engagement**, lalu **Messaging**. Klik **Create your first campaign**, pilih **Firebase Notification messages**, lalu **Create**.
5. Isi judul dan teksnya:

    ![Formulir Compose notification dengan judul Buku Tamu dibuka lagi](../assets/images/api-firebase/fcm-formulir.png){ width="560" }

6. Klik **Send test message**, tempel ID-nya, klik tanda **+**, lalu **Test**:

    ![Dialog Test on device dengan satu Installation ID tercentang](../assets/images/api-firebase/fcm-uji.png){ width="560" }

Notifikasinya muncul dalam beberapa detik. Ketuk, dan Buku Tamu terbuka.

Sekarang ulangi dengan aplikasi **terbuka di layar**. Notifikasinya tetap muncul, tetapi kali ini yang membuatnya adalah `onMessageReceived` milikmu.

!!! note "Peringatan Google Analytics"
    Konsol menyarankan Analytics untuk laporan dan penargetan. Pengiriman ke ID dan topik tetap berjalan tanpanya.

## Mengirim ke semua pelanggan

1. Di formulir yang sama, klik **Next** untuk ke bagian **Target**.
2. Pilih tab **Topic**, lalu ketik `pengumuman`.

    ![Bagian Target dengan tab Topic berisi pengumuman](../assets/images/api-firebase/fcm-topik.png){ width="560" }

3. Klik **Review**, periksa isinya, lalu **Publish**.

    ![Dialog Review message dengan target Subscribers of pengumuman topic](../assets/images/api-firebase/fcm-tinjau.png){ width="560" }

!!! warning "Publish tidak bisa ditarik"
    Begitu diterbitkan, pesannya langsung dikirim ke semua pelanggan. Biasakan mengirim **test message** dulu untuk memeriksa salah ketik.

Topik mengutamakan jumlah penerima, bukan kecepatan. Pada percobaan kami, pesannya sampai sekitar 15 detik setelah diterbitkan.

## Yang sudah kami coba

| Percobaan | Hasil |
|---|---|
| Aplikasi terbuka | Notifikasi muncul dari `onMessageReceived` |
| Aplikasi di latar belakang | Notifikasi muncul dari FCM |
| Aplikasi digeser tutup atau prosesnya mati | Tetap sampai |
| Izin ditolak | Lonceng tetap mati, muncul petunjuk |
| Notifikasi diblokir dari Pengaturan | Lonceng ikut mati, dan menyala lagi setelah dibuka |
| Lonceng dimatikan tanpa internet | Langsung mati di layar, dan server menyusul saat tersambung |
| Mengirim ke topik setelah lonceng dimatikan | Tidak sampai |
| Versi rilis | Pesan uji sampai |

Semuanya di emulator Android 17. Kami belum mencobanya di HP sungguhan.

## Masalah yang sering muncul

??? question "Notifikasinya tidak muncul"
    Periksa berurutan: internet emulator, izin notifikasi, emulatornya punya Google Play services, dan ID-nya masih yang terbaru. ID berganti setiap kali aplikasi dipasang ulang.

??? question "Hanya muncul saat aplikasi ditutup"
    `onMessageReceived` belum menampilkan notifikasi, atau service-nya belum terdaftar di manifest.

??? question "Tidak sampai setelah Force stop"
    Itu aturan Android. Aplikasi yang dihentikan paksa dari Pengaturan tidak menerima pesan sampai dibuka lagi oleh pengguna.

??? question "`onRegistered` tidak pernah dipanggil"
    Pastikan `firebase_messaging_installation_id_enabled` ada di dalam `<application>` dan nilainya `true`.

??? question "Di HP tertentu notifikasinya terlambat"
    Beberapa merek membatasi aplikasi di latar belakang untuk menghemat baterai. HP tanpa Google Play services tidak bisa menerima FCM.

## Latihan

1. Tambahkan topik kedua, misalnya `tips`. Apa saja yang perlu diubah?
2. Mengapa channel tidak dibuat di `onMessageReceived` saja?
3. Temanmu ingin mengirim push dari aplikasinya langsung ke HP orang lain. Apa saranmu?

??? success "Jawaban nomor 1"
    Buat `booleanPreferencesKey` baru, jadikan nama topik sebagai parameter di repository, dan sediakan sakelar untuk masing-masing. Tambahkan juga channel baru, supaya pengguna bisa mengaturnya terpisah di Pengaturan.

??? success "Jawaban nomor 2"
    Saat aplikasi di latar belakang, `onMessageReceived` tidak dipanggil dan FCM yang menampilkan notifikasinya. Channel-nya harus sudah ada sebelum itu.

??? success "Jawaban nomor 3"
    Jangan, karena kunci rahasianya harus ikut di dalam aplikasi. Kirim lewat server atau Cloud Functions, yang memeriksa dulu siapa pengirimnya.

## Ringkasan

- Push notification dipicu dari luar HP dan diantar oleh FCM.
- **Installation ID** untuk satu HP, dan **topik** untuk banyak pelanggan.
- Saat aplikasi terbuka, kodemu yang menampilkan notifikasi. Selain itu, FCM.
- Minta izin setelah pengguna menunjukkan minat, bukan saat aplikasi dibuka.
- Simpan pilihan pengguna sendiri, lalu samakan dengan server di `onRegistered`.
- Kunci pengiriman tidak boleh ada di dalam aplikasi.

Semua bahan Bab 6 sudah lengkap. Berikutnya, kita rangkai menjadi [proyek mini Buku Tamu](proyek-buku-tamu.md).

## Kode lengkap

Klik nama file untuk melihat isinya. File akun, `PesanRepository.kt`, `PesanViewModel.kt`, `database.rules.json`, ikon lain, dan `AturanMain.kt` tidak berubah dari [Realtime Database](realtime-database.md#kode-lengkap). `google-services.json` harus dari proyekmu sendiri.

??? example "Notifikasi.kt"
    ```kotlin title="Notifikasi.kt"
    --8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/Notifikasi.kt"
    ```

??? example "LayananPengumuman.kt"
    ```kotlin title="LayananPengumuman.kt"
    --8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/LayananPengumuman.kt"
    ```

??? example "PengumumanRepository.kt"
    ```kotlin title="PengumumanRepository.kt"
    --8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/PengumumanRepository.kt"
    ```

??? example "PengumumanViewModel.kt"
    ```kotlin title="PengumumanViewModel.kt"
    --8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/PengumumanViewModel.kt"
    ```

??? example "AplikasiBukuTamu.kt"
    ```kotlin title="AplikasiBukuTamu.kt"
    --8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt"
    ```

??? example "LayarPesan.kt"
    ```kotlin title="LayarPesan.kt"
    --8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/LayarPesan.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "buku-tamu-notifikasi/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "buku-tamu-notifikasi/app/src/main/AndroidManifest.xml"
    ```

??? example "res/drawable/ic_lonceng.xml"
    ```xml title="res/drawable/ic_lonceng.xml"
    --8<-- "buku-tamu-notifikasi/app/src/main/res/drawable/ic_lonceng.xml"
    ```

??? example "res/drawable/ic_lonceng_mati.xml"
    ```xml title="res/drawable/ic_lonceng_mati.xml"
    --8<-- "buku-tamu-notifikasi/app/src/main/res/drawable/ic_lonceng_mati.xml"
    ```

??? example "PengumumanViewModelTest.kt"
    ```kotlin title="PengumumanViewModelTest.kt"
    --8<-- "buku-tamu-notifikasi/app/src/test/java/id/belajarandroid/bukutamu/PengumumanViewModelTest.kt"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "buku-tamu-notifikasi/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "buku-tamu-notifikasi/gradle/libs.versions.toml"
    ```

## Referensi

- [Memulai FCM di Android](https://firebase.google.com/docs/cloud-messaging/android/get-started)
- [Menerima pesan](https://firebase.google.com/docs/cloud-messaging/android/receive-messages)
- [Jenis pesan](https://firebase.google.com/docs/cloud-messaging/customize-messages/set-message-type)
- [Mengirim ke topik](https://firebase.google.com/docs/cloud-messaging/android/topic-messaging)
- [Mengelola pendaftaran HP](https://firebase.google.com/docs/cloud-messaging/manage-tokens)
- [Izin notifikasi](https://developer.android.com/develop/ui/views/notifications/notification-permission)
