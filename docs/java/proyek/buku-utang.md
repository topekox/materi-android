# Buku Utang

"Budi masih utang berapa, ya?" Kita membuat aplikasi yang menjawabnya: mencatat siapa yang berutang, berapa yang sudah dibayar, dan mengingatkan saat jatuh tempo.

=== "Daftar"

    ![Daftar orang yang berutang beserta total, sisa utang, dan jatuh temponya](../../assets/images/java/buku-utang-daftar.png){ width="270" }

=== "Rincian"

    ![Rincian utang Budi: sisa Rp 30.000, satu utang, dan satu pembayaran](../../assets/images/java/buku-utang-rincian.png){ width="270" }

=== "Catat bayar"

    ![Dialog Catat bayar dengan tombol Simpan yang mati karena jumlahnya melebihi sisa utang](../../assets/images/java/buku-utang-bayar.png){ width="270" }

=== "Pengingat"

    ![Notifikasi Utang jatuh tempo: 2, berisi nama dan sisa utangnya](../../assets/images/java/buku-utang-notif.png){ width="270" }

**Yang akan kamu pelajari:**

- menghitung sisa utang dari riwayat, bukan menyimpannya
- menjaga aturan uang di dalam transaksi database
- menyimpan tanggal tanpa jam supaya tidak bergeser
- mengingatkan setiap hari dengan WorkManager, walaupun aplikasinya tertutup

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Dua tabel yang berhubungan | [Relasi dan migrasi database](../data-lokal/relasi-dan-migrasi.md) |
| Repository dan ViewModel | [Repository dan LiveData](../data-lokal/repository-dan-livedata.md) |
| Hilt | [Dependency injection dengan Hilt](../arsitektur/dependency-injection-hilt.md) |
| Pengingat harian | [WorkManager](../arsitektur/workmanager.md) |
| Channel dan izin notifikasi | [Service, receiver, dan notifikasi](../dasar-android/service-receiver-notifikasi.md) |
| Dialog dan Snackbar | [Toolbar, menu, dialog, dan Snackbar](../tampilan/toolbar-menu-dialog-snackbar.md) |

## Rancangan

```mermaid
flowchart TD
    A[MainActivity] --> B[DaftarViewModel]
    C[RincianActivity] --> D[RincianViewModel]
    B --> R[UtangRepository]
    D --> R
    R --> E[UtangDao]
    E --> F[(Room)]
    W[WorkManager, setiap hari] --> G[PengingatWorker]
    G --> E
    G --> N[Notifikasi]
```

Aturannya ditentukan sebelum menulis kode:

- Bagaimana kalau pembayarannya lebih besar dari utangnya? **Ditolak.**
- Bolehkah menghapus utang yang sudah dibayar? **Tidak, hapus dulu pembayarannya.** Kalau boleh, sisanya menjadi minus.
- Kapan jatuh temponya hilang? **Begitu lunas.**
- Nama "Budi" dan "budi"? **Orang yang sama.**
- Berapa notifikasi per hari? **Satu, berisi semua yang jatuh tempo atau terlambat.**

## 1. Menyiapkan proyek

Buat proyek **Empty Views Activity** dengan bahasa Java, bernama `Buku Utang` dan ber-package `id.belajarandroid.bukuutang`. Pasang Room dan Hilt seperti di [Repository dan LiveData](../data-lokal/repository-dan-livedata.md), lalu tambahkan WorkManager dan `SavedStateHandle`:

```toml title="gradle/libs.versions.toml"
[versions]
work = "2.12.0"

[libraries]
lifecycle-viewmodel-savedstate = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-savedstate", version.ref = "lifecycle" }
work-runtime = { group = "androidx.work", name = "work-runtime", version.ref = "work" }
```

```kotlin title="app/build.gradle.kts"
    implementation(libs.lifecycle.viewmodel.savedstate)
    implementation(libs.work.runtime)
```

Berkas lengkapnya ada di [bagian akhir](#kode-lengkap).

![Panel Android memperlihatkan file proyek Buku Utang](../../assets/images/java/studio-buku-utang-java-file.png)

## 2. Data

### Satu tabel untuk utang dan pembayaran

```java title="Transaksi.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Transaksi.java:9:24"
```

Utang Rp 50.000 disimpan sebagai `50000`, dan pembayaran Rp 20.000 sebagai `-20000`. Sisanya tinggal dijumlahkan: Rp 30.000.

**Kenapa sisa utangnya tidak disimpan saja?** Karena akan ada dua catatan tentang hal yang sama. Begitu satu perubahan lupa memperbarui sisanya, keduanya berbeda, dan kamu tidak tahu mana yang benar. Kalau selalu dihitung dari riwayat, itu tidak bisa terjadi.

```java title="Orang.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Orang.java:10:16"
```

- `NOCASE` membuat "Budi" dan "budi" dianggap sama, dan `unique = true` menolak nama kembar.
- `jatuhTempo` memakai `Long`, bukan `long`, karena boleh `null`.

### Menghitung sisa di SQL

```java title="UtangDao.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/UtangDao.java:15:22"
```

- `LEFT JOIN` tetap menampilkan orang yang belum punya transaksi. `COALESCE` mengubah jumlahnya dari `NULL` menjadi 0.
- `ORDER BY sisa = 0` menaruh yang lunas di bawah, karena hasil perbandingannya 0 (salah) atau 1 (benar).

Hasilnya ditampung `OrangSisa`: sebuah `Orang` dengan `@Embedded`, ditambah `sisa`.

### Aturan uang dijaga di database

```java title="UtangDao.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/UtangDao.java:78:87"
```

Tombol **Simpan** memang sudah mati kalau jumlahnya terlalu besar. Namun, layar bisa saja menampilkan data yang sedikit terlambat. `@Transaction` membuat pemeriksaan dan penyimpanan menjadi satu langkah yang tidak bisa disela, jadi aturan ini berlaku dari mana pun perintahnya datang.

Menghapus catatan memakai pemeriksaan yang sama:

```java title="UtangDao.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/UtangDao.java:89:98"
```

`rapikan()` menghapus jatuh tempo kalau sisanya sudah 0.

## 3. Tanggal tanpa jam

"Jatuh tempo 30 Desember" tidak punya jam. Kalau disimpan sebagai milidetik, tanggalnya bisa berubah saat zona waktu HP berganti. Jadi, yang disimpan adalah **nomor hari** sejak 1 Januari 1970:

```java title="Tanggal.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Tanggal.java:21:24"
```

```java title="Tanggal.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Tanggal.java:30:33"
```

`MaterialDatePicker` memberi tengah malam **UTC**, jadi cukup dibagi panjang satu hari. Sebaliknya, "hari ini" harus dihitung dari waktu setempat: di Jakarta, pukul 06.00 tanggal 28 masih tanggal 27 menurut UTC.

??? question "Kenapa tidak memakai LocalDate?"
    `java.time` baru tersedia mulai Android 8 (API 26), sedangkan `minSdk` kita 24. Bisa dipakai lewat core library desugaring, seperti di [Struktur project dan Gradle](../persiapan/struktur-project-dan-gradle.md). Di sini kebutuhannya hanya beberapa baris.

Dengan nomor hari, membandingkan tanggal cukup memakai `<` dan `==`:

```java title="Keadaan.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Keadaan.java:26:38"
```

Urutannya penting. Yang lunas diperiksa paling awal, supaya tidak pernah disebut terlambat.

## 4. Daftar dan pencarian

```java title="DaftarViewModel.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/DaftarViewModel.java:22:26"
```

Setiap kali kata pencarian berubah, `switchMap` mengganti pertanyaan ke database, dan daftar di layar ikut berganti.

Setelah **Tambah orang**, rinciannya langsung dibuka supaya utangnya bisa segera dicatat. Id orang baru diberikan lewat LiveData `dibuka`, lalu dikosongkan dengan `sudahDibuka()`. Tanpa itu, rinciannya terbuka lagi setiap kali HP diputar.

![Layout rincian di mode Split Android Studio](../../assets/images/java/studio-buku-utang-java.png)

## 5. Rincian

`MainActivity` hanya mengirim id lewat Intent. ViewModel membacanya dari `SavedStateHandle`, yang diisi otomatis dengan semua extra di Intent:

```java title="RincianViewModel.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/RincianViewModel.java:31:38"
```

Karena yang dikirim hanya id, rincian selalu menampilkan isi database terbaru. Id-nya juga tetap ada kalau Android menghentikan aplikasi di latar belakang.

### Mengurungkan penghapusan

```java title="RincianViewModel.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/RincianViewModel.java:75:85"
```

```java title="RincianViewModel.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/RincianViewModel.java:91:99"
```

Kenapa jatuh temponya ikut diingat? Kalau yang dihapus adalah utang satu-satunya, sisanya menjadi 0 dan `rapikan()` menghapus jatuh temponya. Mengembalikan utangnya saja belum cukup. Bug ini kami temukan saat mencoba **Urungkan** di emulator, lalu kami buatkan test.

### Pemilih tanggal setelah HP diputar

```java title="RincianActivity.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/RincianActivity.java:180:184"
```

`MaterialDatePicker` adalah Fragment, jadi Android membukanya lagi setelah HP diputar. Namun, pendengar tombol **OK**-nya hilang. Karena itu, `onCreate()` memanggil `dengarkanPemilih(pemilihTerbuka())` untuk memasangnya kembali.

### Mengirim pesan tagihan

```java title="RincianActivity.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/RincianActivity.java:116:129"
```

Aplikasi kita hanya menyiapkan kalimatnya. Penerima dan tombol kirimnya tetap di tangan pengguna, di aplikasi pesan pilihannya.

## 6. Pengingat harian

```java title="JadwalPengingat.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/JadwalPengingat.java:25:34"
```

`UtangApp` memanggil `pasang()` setiap kali aplikasi berjalan.

- `setInitialDelay` menunggu sampai pukul 09.00 berikutnya, lalu pekerjaannya diulang setiap hari.
- `KEEP` mempertahankan jadwal yang sudah ada. Tanpa itu, jadwalnya menumpuk atau selalu diulang dari awal.

Di [Daftar Tugas](../../proyek/daftar-tugas.md) kita memakai alarm, yang harus dipasang ulang setelah HP dinyalakan ulang. WorkManager menyimpan jadwalnya sendiri. Kekurangannya, waktunya tidak persis: Android boleh menundanya untuk menghemat baterai. Untuk pengingat harian, itu tidak masalah.

### Isi pekerjaannya

```java title="PengingatWorker.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/PengingatWorker.java:16:43"
```

WorkManager yang membuat `PengingatWorker`, bukan Hilt, jadi `@Inject` di constructor tidak bekerja. `@EntryPoint` adalah pintu untuk mengambil sesuatu dari Hilt secara manual.

Notifikasi lama dihapus kalau sudah tidak ada yang jatuh tempo.

### Notifikasinya

```java title="Notifikasi.java"
--8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Notifikasi.java:48:69"
```

- `InboxStyle` menampilkan satu baris per orang.
- Nama dan utang orang lain adalah hal pribadi. `VISIBILITY_PRIVATE` dan `setPublicVersion` membuat layar kunci hanya menampilkan jumlahnya, kalau pengguna memilih menyembunyikan isi notifikasi di Pengaturan.

Mengetuk notifikasi membuka rincian kalau hanya ada satu orang, atau daftarnya kalau lebih. `TaskStackBuilder` membuat tombol kembali tetap menuju daftar.

Izin notifikasi diminta setelah pengguna memilih jatuh tempo pertamanya, karena saat itulah alasannya jelas.

## 7. Mencoba

1. Jalankan aplikasinya, lalu ketuk **Tambah orang** dan isi `Budi`.
2. Ketuk **Tambah utang**, isi `50000`, lalu **Simpan**.
3. Ketuk **Catat bayar** dan isi `60000`. Tombol **Simpan** mati. Ganti menjadi `20000`, lalu simpan. Sisanya Rp 30.000.
4. Ketuk **Atur jatuh tempo**, pilih hari ini, lalu izinkan notifikasi.
5. Kembali ke daftar, buka menu titik tiga, lalu ketuk **Coba pengingat sekarang**.

Menu terakhir menjalankan `PengingatWorker` saat itu juga, supaya kamu tidak perlu menunggu sampai besok pagi.

### Test

```java title="androidTest/UtangDaoTest.java"
--8<-- "buku-utang-java/app/src/androidTest/java/id/belajarandroid/bukuutang/UtangDaoTest.java:81:92"
```

Seluruhnya ada 12 unit test (nominal, tanggal, keadaan, dan ViewModel) dan 7 test database. Test database membutuhkan emulator yang menyala:

=== "macOS dan Linux"

    ```bash
    ./gradlew testDebugUnitTest connectedDebugAndroidTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat testDebugUnitTest connectedDebugAndroidTest
    ```

!!! note "Yang sudah dan belum diuji"
    Aplikasi ini sudah dicoba di emulator Android 17, termasuk versi rilisnya. Notifikasinya diuji lewat **Coba pengingat sekarang**. Kami belum menunggu pengingat pukul 09.00 sampai muncul sendiri, dan belum mencobanya di HP asli.

## Kalau ada masalah

| Gejala | Penyebab dan perbaikan |
|---|---|
| Notifikasinya tidak muncul | Periksa izin di **Settings > Apps > Buku Utang > Notifications**, dan pastikan jatuh temponya hari ini atau sudah lewat. |
| Pengingatnya terlambat | Wajar, karena WorkManager tidak menjamin jam yang persis. |
| Pengingatnya berhenti total | Aplikasinya pernah dihentikan lewat **Force stop**. Buka lagi sekali. |
| Mengubah `JAM` tidak berpengaruh | `KEEP` mempertahankan jadwal lama. Copot aplikasinya, lalu pasang lagi. |

## Latihan

1. Tambahkan chip **Belum lunas** yang menyembunyikan orang dengan sisa 0.
2. Tambahkan menu **Lunasi** yang mencatat pembayaran sebesar sisanya.
3. Tampilkan "3 hari lagi" sebagai pengganti tanggal kalau jatuh temponya kurang dari seminggu.

??? success "Petunjuk"
    1. Tambahkan parameter pada `cari()` dan bagian `HAVING :semua OR sisa > 0` setelah `GROUP BY`. Di ViewModel, gabungkan kata dan pilihannya dengan `MediatorLiveData`.
    2. Panggil `viewModel.bayar(sisa(), "Lunas")`. Tampilkan dialog konfirmasi dulu.
    3. Hitung `tempo - hariIni`, lalu buat pilihan baru di `Keadaan`. Tulis test-nya untuk selisih 1, 6, dan 7 hari.

## Ringkasan

- Simpan kejadiannya (utang dan bayar), lalu hitung sisanya.
- Aturan uang dijaga di dalam `@Transaction`, bukan hanya di tombol.
- Tanggal tanpa jam disimpan sebagai nomor hari.
- WorkManager cocok untuk pengingat harian yang tidak harus tepat menitnya.
- Kirim id antar-layar, lalu baca datanya dari database.

Berikutnya: [Pemesanan restoran](pemesanan-restoran.md).

## Kode lengkap

??? example "DaftarViewModel.java"
    ```java title="DaftarViewModel.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/DaftarViewModel.java"
    ```

??? example "DialogIsian.java"
    ```java title="DialogIsian.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/DialogIsian.java"
    ```

??? example "JadwalPengingat.java"
    ```java title="JadwalPengingat.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/JadwalPengingat.java"
    ```

??? example "Keadaan.java"
    ```java title="Keadaan.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Keadaan.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/MainActivity.java"
    ```

??? example "Notifikasi.java"
    ```java title="Notifikasi.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Notifikasi.java"
    ```

??? example "Orang.java"
    ```java title="Orang.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Orang.java"
    ```

??? example "OrangAdapter.java"
    ```java title="OrangAdapter.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/OrangAdapter.java"
    ```

??? example "OrangSisa.java"
    ```java title="OrangSisa.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/OrangSisa.java"
    ```

??? example "PengamatTeks.java"
    ```java title="PengamatTeks.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/PengamatTeks.java"
    ```

??? example "PengingatWorker.java"
    ```java title="PengingatWorker.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/PengingatWorker.java"
    ```

??? example "RincianActivity.java"
    ```java title="RincianActivity.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/RincianActivity.java"
    ```

??? example "RincianViewModel.java"
    ```java title="RincianViewModel.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/RincianViewModel.java"
    ```

??? example "Rupiah.java"
    ```java title="Rupiah.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Rupiah.java"
    ```

??? example "Tanggal.java"
    ```java title="Tanggal.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Tanggal.java"
    ```

??? example "Transaksi.java"
    ```java title="Transaksi.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/Transaksi.java"
    ```

??? example "TransaksiAdapter.java"
    ```java title="TransaksiAdapter.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/TransaksiAdapter.java"
    ```

??? example "UtangApp.java"
    ```java title="UtangApp.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/UtangApp.java"
    ```

??? example "UtangDao.java"
    ```java title="UtangDao.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/UtangDao.java"
    ```

??? example "UtangDatabase.java"
    ```java title="UtangDatabase.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/UtangDatabase.java"
    ```

??? example "UtangModule.java"
    ```java title="UtangModule.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/UtangModule.java"
    ```

??? example "UtangRepository.java"
    ```java title="UtangRepository.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/UtangRepository.java"
    ```

??? example "UtangRepositoryLokal.java"
    ```java title="UtangRepositoryLokal.java"
    --8<-- "buku-utang-java/app/src/main/java/id/belajarandroid/bukuutang/UtangRepositoryLokal.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "buku-utang-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/activity_rincian.xml"
    ```xml title="layout/activity_rincian.xml"
    --8<-- "buku-utang-java/app/src/main/res/layout/activity_rincian.xml"
    ```

??? example "layout/baris_orang.xml"
    ```xml title="layout/baris_orang.xml"
    --8<-- "buku-utang-java/app/src/main/res/layout/baris_orang.xml"
    ```

??? example "layout/baris_transaksi.xml"
    ```xml title="layout/baris_transaksi.xml"
    --8<-- "buku-utang-java/app/src/main/res/layout/baris_transaksi.xml"
    ```

??? example "layout/dialog_jumlah.xml"
    ```xml title="layout/dialog_jumlah.xml"
    --8<-- "buku-utang-java/app/src/main/res/layout/dialog_jumlah.xml"
    ```

??? example "layout/dialog_nama.xml"
    ```xml title="layout/dialog_nama.xml"
    --8<-- "buku-utang-java/app/src/main/res/layout/dialog_nama.xml"
    ```

??? example "menu/menu_rincian.xml"
    ```xml title="menu/menu_rincian.xml"
    --8<-- "buku-utang-java/app/src/main/res/menu/menu_rincian.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "buku-utang-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "test/KeadaanTest.java"
    ```java title="test/KeadaanTest.java"
    --8<-- "buku-utang-java/app/src/test/java/id/belajarandroid/bukuutang/KeadaanTest.java"
    ```

??? example "test/RupiahTest.java"
    ```java title="test/RupiahTest.java"
    --8<-- "buku-utang-java/app/src/test/java/id/belajarandroid/bukuutang/RupiahTest.java"
    ```

??? example "test/TanggalTest.java"
    ```java title="test/TanggalTest.java"
    --8<-- "buku-utang-java/app/src/test/java/id/belajarandroid/bukuutang/TanggalTest.java"
    ```

??? example "test/UtangRepositoryPalsu.java"
    ```java title="test/UtangRepositoryPalsu.java"
    --8<-- "buku-utang-java/app/src/test/java/id/belajarandroid/bukuutang/UtangRepositoryPalsu.java"
    ```

??? example "test/ViewModelTest.java"
    ```java title="test/ViewModelTest.java"
    --8<-- "buku-utang-java/app/src/test/java/id/belajarandroid/bukuutang/ViewModelTest.java"
    ```

??? example "androidTest/UtangDaoTest.java"
    ```java title="androidTest/UtangDaoTest.java"
    --8<-- "buku-utang-java/app/src/androidTest/java/id/belajarandroid/bukuutang/UtangDaoTest.java"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "buku-utang-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "buku-utang-java/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "buku-utang-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "buku-utang-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "buku-utang-java/gradle/libs.versions.toml"
    ```

Kode lengkap, termasuk ikonnya, juga ada di folder [`android/buku-utang-java`](https://github.com/topekox/materi-android/tree/main/android/buku-utang-java).

## Referensi

- [Define relationships between objects (Room)](https://developer.android.com/training/data-storage/room/relationships)
- [Define work requests (WorkManager)](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work)
- [Hilt entry points](https://developer.android.com/training/dependency-injection/hilt-android#not-supported)
- [Create an expandable notification](https://developer.android.com/develop/ui/views/notifications/expanded)
- [Date pickers (Material)](https://github.com/material-components/material-components-android/blob/master/docs/components/DatePicker.md)
