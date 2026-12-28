# Push notification: pengumuman RT

Air mati besok pagi. Warga harus tahu sekarang, walaupun aplikasinya sedang ditutup. Untuk itu ada **push notification**, yang dikirim lewat **Firebase Cloud Messaging** (FCM). Layanan ini gratis di paket Spark.

=== "Meminta izin"

    ![Dialog Allow Kabar RT to send you notifications?](../../assets/images/java/kabar-izin.png){ width="270" }

=== "Dinyalakan"

    ![Ikon lonceng menyala dan tulisan Pengumuman dinyalakan](../../assets/images/java/kabar-lonceng-nyala.png){ width="270" }

=== "Aplikasi terbuka"

    ![Notifikasi Air PAM mati besok muncul di atas daftar kabar](../../assets/images/java/kabar-push-depan.png){ width="270" }

=== "Aplikasi di latar belakang"

    ![Notifikasi yang sama di panel notifikasi](../../assets/images/java/kabar-push-panel.png){ width="270" }

**Yang akan kamu pelajari:**

- cara pesan sampai ke HP yang tepat
- meminta izin pada saat yang pas
- berlangganan dan berhenti dari sebuah **topik**
- menerima pesan saat aplikasi terbuka dan tertutup

Artikel ini melanjutkan [Cloud Storage](cloud-storage.md). Channel dan `PendingIntent` sudah dibahas di [Service, receiver, dan notifikasi](../dasar-android/service-receiver-notifikasi.md).

## Bagaimana pesannya sampai?

```mermaid
flowchart LR
    A[Pengurus RT<br>di konsol] -->|Pengumuman| B[FCM]
    B --> C[HP Ani]
    B --> D[HP Budi]
    B -.->|Tidak berlangganan| E[HP Citra]
```

Aplikasimu tidak perlu terus berjalan. Google Play services menjaga satu sambungan untuk semua aplikasi di HP. Tujuan pesannya ada dua macam:

| Tujuan | Seperti | Cocok untuk |
|---|---|---|
| **Installation ID** | Alamat satu rumah | Satu HP, atau pengujian |
| **Topik** | Daftar langganan koran | Kabar yang sama untuk banyak orang |

!!! note "Tutorial lain memakai `token`"
    Cara lama memakai `getToken()` dan `onNewToken()`. Dokumentasi Firebase sekarang menganjurkan Installation ID, jadi artikel ini langsung memakainya. Android Studio mungkin masih menyarankan `onNewToken()`; di sini saran itu bisa diabaikan.

!!! danger "Jangan mengirim push dari dalam aplikasi"
    Mengirim lewat FCM membutuhkan kunci rahasia proyek. Kalau kunci itu ditaruh di aplikasi, siapa pun yang membongkar APK-nya bisa mengirim notifikasi ke semua warga. Pengirimnya harus konsol Firebase atau server.

## 1. Menyiapkan proyek

Tambahkan librarynya. Versinya mengikuti BoM:

```toml title="gradle/libs.versions.toml"
firebase-messaging = { group = "com.google.firebase", name = "firebase-messaging" }
```

Lalu `implementation(libs.firebase.messaging)` di `app/build.gradle.kts`. Di konsol tidak ada yang perlu dinyalakan.

Di manifest, tambahkan `android:name=".AplikasiKabar"` pada `<application>`, dan bagian ini setelah Activity terakhir:

```xml title="AndroidManifest.xml"
--8<-- "kabar-rt-notif-java/app/src/main/AndroidManifest.xml:35:52"
```

- `<service>` menerima pesan dari FCM. `exported="false"` menutupnya dari aplikasi lain.
- `installation_id_enabled` menyalakan cara baru.
- `default_notification_channel_id` dan `default_notification_icon` dipakai saat **FCM sendiri** yang menampilkan notifikasi.

Izin `POST_NOTIFICATIONS` sudah dibawa oleh library FCM.

![Panel Android berisi file pemberitahuan Kabar RT](../../assets/images/java/studio-kabar-rt-notif-java-file.png)

## 2. Channel dan notifikasi

```java title="Pemberitahuan.java"
--8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/Pemberitahuan.java:18:26"
```

Channel dibuat di `Application`, bukan di `MainActivity`:

```java title="AplikasiKabar.java"
--8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/AplikasiKabar.java:7:12"
```

Saat aplikasi tertutup lalu pesan datang, Android hanya menjalankan `Application` dan service-nya. Activity tidak ikut dibuka, jadi channel yang dibuat di sana bisa belum ada.

`Pemberitahuan.tampilkan` membuat notifikasinya seperti di 10.2.5. `BigTextStyle` membuat teks panjang bisa dibuka penuh.

## 3. Menerima pesan

```java title="LayananPengumuman.java"
--8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/LayananPengumuman.java:10:28"
```

`onMessageReceived` tidak selalu dipanggil. Untuk pesan dari konsol:

| Keadaan aplikasi | Yang menampilkan notifikasi |
|---|---|
| Terbuka di layar | **Kode kita**, lewat `onMessageReceived` |
| Di latar belakang atau tertutup | **FCM**, memakai channel dan ikon dari manifest |

Ini sumber kebingungan yang paling umum. Kalau `onMessageReceived` dibiarkan kosong, pesan yang datang saat aplikasi terbuka hilang tanpa jejak.

## 4. Berlangganan topik

```java title="FirebasePengumumanRepository.java"
--8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/FirebasePengumumanRepository.java:27:36"
```

```java title="FirebasePengumumanRepository.java"
--8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/FirebasePengumumanRepository.java:38:43"
```

- Topik tidak perlu dibuat dulu di konsol. Topik ada begitu HP pertama berlangganan.
- FCM tidak bisa ditanya "apakah HP ini berlangganan?". Karena itu, pilihannya kita simpan sendiri di `SharedPreferences`.
- `sinkronkan` dipanggil dari `onRegistered`. Kalau tanda pengenal HP berganti, langganannya didaftarkan lagi.

!!! warning "Topik bukan tempat rahasia"
    Siapa pun yang memasang aplikasimu bisa berlangganan. Jangan mengirim data pribadi warga lewat topik.

## 5. Tombol lonceng

Lonceng menyala hanya kalau **dua syarat** terpenuhi: pengguna memilihnya, dan Android mengizinkan notifikasinya.

```java title="LoncengViewModel.java"
--8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/LoncengViewModel.java:27:30"
```

`MainActivity` memanggilnya di `onResume`, karena izin bisa diubah di Pengaturan selagi aplikasi tidak terlihat.

### Meminta izin

Jangan meminta izin begitu aplikasi dibuka. Pengguna belum tahu gunanya, dan setelah dua kali ditolak, dialognya tidak muncul lagi. Kita memintanya **setelah lonceng diketuk**:

```java title="MainActivity.java"
--8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java:106:117"
```

Kalau ditolak, aplikasinya tetap bisa dipakai. Pengguna hanya mendapat jalan ke Pengaturan:

=== "Tampilan"

    ![Snackbar Notifikasi tidak diizinkan dengan tombol Pengaturan](../../assets/images/java/kabar-diblokir.png){ width="270" }

=== "Kode"

    ```java title="MainActivity.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java:124:129"
    ```

![activity_main.xml dengan ikon lonceng di mode Split](../../assets/images/java/studio-kabar-rt-notif-java.png)

## 6. Mengirim ke satu HP

Emulator Android harus memakai gambar sistem dengan **Google Play** atau **Google APIs**. Push selalu lewat server asli, karena emulator Firebase tidak meniru pengiriman ke HP. Akun, kabar, dan fotonya tetap boleh dari emulator.

1. Jalankan aplikasinya, masuk, ketuk lonceng, lalu **Allow**.
2. Buka **Logcat**, saring dengan `tag:KabarRT`, lalu salin ID-nya:

    ```text
    D  Installation ID: dQDn...
    D  Berlangganan topik kabar-rt berhasil
    ```

3. Di [Firebase Console](https://console.firebase.google.com), buka **DevOps & Engagement**, lalu **Messaging**. Buat kampanye baru jenis **Notifications**.
4. Isi judul dan teksnya, lalu klik **Send test message**.
5. Tempel ID-nya, klik **+**, lalu **Test**:

    ![Dialog Test on device dengan satu Installation ID tercentang](../../assets/images/api-firebase/fcm-uji.png){ width="560" }

Notifikasinya muncul dalam beberapa detik. Tekan tombol Home, lalu kirim sekali lagi. Kali ini yang menampilkannya adalah FCM.

## 7. Mengirim ke semua pelanggan

1. Klik **Next** ke bagian **Target**, pilih tab **Topic**, lalu ketik `kabar-rt`.
2. Klik **Review**, periksa isinya, lalu **Publish**.

    ![Bagian Target dengan tab Topic](../../assets/images/api-firebase/fcm-topik.png){ width="560" }

!!! warning "Publish tidak bisa ditarik"
    Pesannya langsung dikirim ke semua pelanggan. Biasakan mengirim **test message** dulu.

Gambar di atas diambil dari proyek Buku Tamu, jadi nama topiknya berbeda.

## Yang sudah kami coba

| Percobaan | Hasil |
|---|---|
| Aplikasi terbuka | Notifikasi muncul dari `onMessageReceived` |
| Aplikasi di latar belakang | Notifikasi muncul dari FCM, di channel **Pengumuman** |
| Notifikasi diketuk | Kabar RT terbuka |
| Izin ditolak | Lonceng tetap mati, dan tombol **Pengaturan** membuka halamannya |
| Notifikasi dinyalakan dari Pengaturan | Lonceng bisa dinyalakan setelah kembali |
| Kode yang sudah dikecilkan seperti versi rilis | Pesan uji sampai |

Semuanya di emulator Android 17, dengan pesan uji ke satu HP. Berlangganan topik `kabar-rt` berhasil, tetapi kami tidak menerbitkan pesan ke topik itu. Kami juga belum mencobanya di HP sungguhan.

## Kalau ada masalah

??? question "Notifikasinya tidak muncul"
    Periksa berurutan: internet emulator, izin notifikasi, Google Play services, dan ID-nya. ID berganti setiap kali aplikasi dipasang ulang.

??? question "Hanya muncul saat aplikasi di latar belakang"
    `onMessageReceived` belum menampilkan notifikasi, atau service-nya belum terdaftar di manifest.

??? question "onRegistered tidak pernah dipanggil"
    Pastikan `firebase_messaging_installation_id_enabled` ada di dalam `<application>` dan nilainya `true`.

??? question "Tidak sampai setelah Force stop"
    Itu aturan Android. Aplikasi yang dihentikan paksa tidak menerima pesan sampai dibuka lagi oleh pengguna.

## Latihan

1. Tambahkan topik kedua untuk jadwal ronda. Apa saja yang berubah?
2. Budi ingin tetangganya mendapat notifikasi setiap kali ia menulis kabar. Bisakah dibuat hanya dengan kode Android?

??? success "Jawaban nomor 1"
    Jadikan nama topik sebagai parameter di repository, simpan pilihannya dengan kunci terpisah, dan sediakan sakelar untuk masing-masing. Buat juga channel baru, supaya pengguna bisa mengaturnya terpisah di Pengaturan.

??? success "Jawaban nomor 2"
    Tidak dengan aman. Pengirimnya harus server atau **Cloud Functions**, yang berjalan saat ada kabar baru di database. Cloud Functions membutuhkan paket Blaze.

## Ringkasan

- Push notification dipicu dari luar HP dan diantar oleh FCM.
- **Installation ID** untuk satu HP, dan **topik** untuk banyak pelanggan.
- Saat aplikasi terbuka, kodemu yang menampilkan notifikasi. Selain itu, FCM.
- Minta izin setelah pengguna menunjukkan minat.
- Simpan pilihan pengguna sendiri, lalu samakan dengan server di `onRegistered`.

Sub-bab 10.7 selesai. Berikutnya, 10.8 Pengujian dan rilis, masih disusun. Sementara itu, lihat [daftar isi bab ini](../index.md).

## Kode lengkap

??? example "AplikasiKabar.java"
    ```java title="AplikasiKabar.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/AplikasiKabar.java"
    ```

??? example "Pemberitahuan.java"
    ```java title="Pemberitahuan.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/Pemberitahuan.java"
    ```

??? example "LayananPengumuman.java"
    ```java title="LayananPengumuman.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/LayananPengumuman.java"
    ```

??? example "PengumumanRepository.java"
    ```java title="PengumumanRepository.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/PengumumanRepository.java"
    ```

??? example "FirebasePengumumanRepository.java"
    ```java title="FirebasePengumumanRepository.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/FirebasePengumumanRepository.java"
    ```

??? example "LoncengViewModel.java"
    ```java title="LoncengViewModel.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/LoncengViewModel.java"
    ```

??? example "FotoRepository.java"
    ```java title="FotoRepository.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/FotoRepository.java"
    ```

??? example "FirebaseFotoRepository.java"
    ```java title="FirebaseFotoRepository.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseFotoRepository.java"
    ```

??? example "PengecilFoto.java"
    ```java title="PengecilFoto.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/PengecilFoto.java"
    ```

??? example "PengecilFotoAndroid.java"
    ```java title="PengecilFotoAndroid.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/PengecilFotoAndroid.java"
    ```

??? example "KabarGlideModule.java"
    ```java title="KabarGlideModule.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/KabarGlideModule.java"
    ```

??? example "Kabar.java"
    ```java title="Kabar.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/Kabar.java"
    ```

??? example "KeadaanKabar.java"
    ```java title="KeadaanKabar.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/KeadaanKabar.java"
    ```

??? example "KabarRepository.java"
    ```java title="KabarRepository.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/KabarRepository.java"
    ```

??? example "FirebaseKabarRepository.java"
    ```java title="FirebaseKabarRepository.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseKabarRepository.java"
    ```

??? example "KabarLiveData.java"
    ```java title="KabarLiveData.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/KabarLiveData.java"
    ```

??? example "TersambungLiveData.java"
    ```java title="TersambungLiveData.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/TersambungLiveData.java"
    ```

??? example "BatasWaktu.java"
    ```java title="BatasWaktu.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/BatasWaktu.java"
    ```

??? example "KabarViewModel.java"
    ```java title="KabarViewModel.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/KabarViewModel.java"
    ```

??? example "KabarAdapter.java"
    ```java title="KabarAdapter.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/KabarAdapter.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java"
    ```

??? example "TulisViewModel.java"
    ```java title="TulisViewModel.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/TulisViewModel.java"
    ```

??? example "TulisActivity.java"
    ```java title="TulisActivity.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/TulisActivity.java"
    ```

??? example "Selesai.java"
    ```java title="Selesai.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/Selesai.java"
    ```

??? example "Pengguna.java"
    ```java title="Pengguna.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/Pengguna.java"
    ```

??? example "AkunRepository.java"
    ```java title="AkunRepository.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/AkunRepository.java"
    ```

??? example "FirebaseAkunRepository.java"
    ```java title="FirebaseAkunRepository.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseAkunRepository.java"
    ```

??? example "PesanAkun.java"
    ```java title="PesanAkun.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/PesanAkun.java"
    ```

??? example "KesalahanIsian.java"
    ```java title="KesalahanIsian.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/KesalahanIsian.java"
    ```

??? example "MasukViewModel.java"
    ```java title="MasukViewModel.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/MasukViewModel.java"
    ```

??? example "MasukActivity.java"
    ```java title="MasukActivity.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/MasukActivity.java"
    ```

??? example "Layanan.java"
    ```java title="Layanan.java"
    --8<-- "kabar-rt-notif-java/app/src/main/java/id/belajarandroid/kabarrt/Layanan.java"
    ```

??? example "LoncengViewModelTest.java"
    ```java title="LoncengViewModelTest.java"
    --8<-- "kabar-rt-notif-java/app/src/test/java/id/belajarandroid/kabarrt/LoncengViewModelTest.java"
    ```

??? example "FotoRepositoryPalsu.java"
    ```java title="FotoRepositoryPalsu.java"
    --8<-- "kabar-rt-notif-java/app/src/test/java/id/belajarandroid/kabarrt/FotoRepositoryPalsu.java"
    ```

??? example "AkunRepositoryPalsu.java"
    ```java title="AkunRepositoryPalsu.java"
    --8<-- "kabar-rt-notif-java/app/src/test/java/id/belajarandroid/kabarrt/AkunRepositoryPalsu.java"
    ```

??? example "KabarRepositoryPalsu.java"
    ```java title="KabarRepositoryPalsu.java"
    --8<-- "kabar-rt-notif-java/app/src/test/java/id/belajarandroid/kabarrt/KabarRepositoryPalsu.java"
    ```

??? example "KabarViewModelTest.java"
    ```java title="KabarViewModelTest.java"
    --8<-- "kabar-rt-notif-java/app/src/test/java/id/belajarandroid/kabarrt/KabarViewModelTest.java"
    ```

??? example "TulisViewModelTest.java"
    ```java title="TulisViewModelTest.java"
    --8<-- "kabar-rt-notif-java/app/src/test/java/id/belajarandroid/kabarrt/TulisViewModelTest.java"
    ```

??? example "MasukViewModelTest.java"
    ```java title="MasukViewModelTest.java"
    --8<-- "kabar-rt-notif-java/app/src/test/java/id/belajarandroid/kabarrt/MasukViewModelTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_kabar.xml"
    ```xml title="layout/baris_kabar.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/layout/baris_kabar.xml"
    ```

??? example "layout/activity_tulis.xml"
    ```xml title="layout/activity_tulis.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/layout/activity_tulis.xml"
    ```

??? example "layout/activity_masuk.xml"
    ```xml title="layout/activity_masuk.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/layout/activity_masuk.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/values/strings.xml"
    ```

??? example "drawable/ic_tambah.xml"
    ```xml title="drawable/ic_tambah.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "drawable/ic_hapus.xml"
    ```xml title="drawable/ic_hapus.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/drawable/ic_hapus.xml"
    ```

??? example "drawable/ic_kembali.xml"
    ```xml title="drawable/ic_kembali.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "drawable/ic_lonceng.xml"
    ```xml title="drawable/ic_lonceng.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/drawable/ic_lonceng.xml"
    ```

??? example "drawable/ic_lonceng_mati.xml"
    ```xml title="drawable/ic_lonceng_mati.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/drawable/ic_lonceng_mati.xml"
    ```

??? example "drawable/ic_foto_gagal.xml"
    ```xml title="drawable/ic_foto_gagal.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/res/drawable/ic_foto_gagal.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kabar-rt-notif-java/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "kabar-rt-notif-java/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kabar-rt-notif-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kabar-rt-notif-java/gradle/libs.versions.toml"
    ```

??? example "gradle.properties"
    ```properties title="gradle.properties"
    --8<-- "kabar-rt-notif-java/gradle.properties"
    ```

??? example "app/src/debug/AndroidManifest.xml"
    ```xml title="app/src/debug/AndroidManifest.xml"
    --8<-- "kabar-rt-notif-java/app/src/debug/AndroidManifest.xml"
    ```

??? example "app/src/debug/res/xml/izin_emulator.xml"
    ```xml title="app/src/debug/res/xml/izin_emulator.xml"
    --8<-- "kabar-rt-notif-java/app/src/debug/res/xml/izin_emulator.xml"
    ```

??? example "firebase.json"
    ```json title="firebase.json"
    --8<-- "kabar-rt-notif-java/firebase.json"
    ```

??? example "database.rules.json"
    ```json title="database.rules.json"
    --8<-- "kabar-rt-notif-java/database.rules.json"
    ```

??? example "storage.rules"
    ```javascript title="storage.rules"
    --8<-- "kabar-rt-notif-java/storage.rules"
    ```

Kode lengkap juga ada di folder [`android/kabar-rt-notif-java`](https://github.com/topekox/materi-android/tree/main/android/kabar-rt-notif-java).


## Referensi

- [Memulai FCM di Android](https://firebase.google.com/docs/cloud-messaging/android/get-started)
- [Menerima pesan](https://firebase.google.com/docs/cloud-messaging/android/receive-messages)
- [Mengirim ke topik](https://firebase.google.com/docs/cloud-messaging/android/topic-messaging)
- [Izin notifikasi](https://developer.android.com/develop/ui/views/notifications/notification-permission)
