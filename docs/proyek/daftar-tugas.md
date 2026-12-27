# Daftar Tugas

Kita membuat aplikasi daftar tugas yang benar-benar mengingatkan: saat aplikasinya tertutup, dan tetap mengingatkan setelah HP dinyalakan ulang.

=== "Daftar"

    ![Daftar tugas dikelompokkan menjadi Terlambat, Hari ini, Akan datang, Tanpa tenggat, dan Selesai](../assets/images/proyek/tugas-daftar.png){ width="270" }

=== "Notifikasi"

    ![Notifikasi Servis motor dengan tombol Selesai](../assets/images/proyek/tugas-notifikasi.png){ width="270" }

=== "Mengubah"

    ![Layar Ubah tugas berisi judul, catatan, dan waktu pengingat](../assets/images/proyek/tugas-sunting.png){ width="270" }

=== "Memilih waktu"

    ![Pemilih jam berbentuk lingkaran](../assets/images/proyek/tugas-jam.png){ width="270" }

=== "Gelap"

    ![Daftar tugas dengan tema gelap](../assets/images/proyek/tugas-gelap.png){ width="270" }

=== "Mendatar"

    ![Daftar tugas dengan HP mendatar](../assets/images/proyek/tugas-datar.png){ width="572" }

Di Bab 3 kita membuat [Pengingat sederhana](../dasar-android/proyek-pengingat-sederhana.md) dengan satu kekurangan: pengingatnya hilang kalau HP dimatikan. Di sini kekurangan itu diperbaiki.

**Yang akan kamu pelajari:**

- menjaga alarm tetap cocok dengan isi database
- memasang ulang alarm setelah HP menyala atau aplikasi dihentikan paksa
- membuat tombol di notifikasi, dan membuka tugas yang tepat saat notifikasinya diketuk
- memakai `DatePicker` dan `TimePicker` tanpa salah tanggal

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Menyimpan tugas | [Entity, DAO, dan Database](../data-lokal/entity-dao-database.md) |
| Repository, Hilt, dan pola dua layar | [Aplikasi Catatan](../data-lokal/proyek-catatan.md) |
| Alarm | [Pengingat sederhana](../dasar-android/proyek-pengingat-sederhana.md) |
| Channel dan izin notifikasi | [Service, receiver, dan notifikasi](../dasar-android/service-receiver-notifikasi.md) |
| Berpindah layar | [Navigasi](../compose/navigasi.md) |

## Rancangan

```mermaid
flowchart TD
    A[Layar] --> B[ViewModel]
    B --> C[TugasRepository]
    F[Notifikasi: tombol Selesai] --> G[PengingatReceiver]
    H[HP selesai menyala] --> G
    G --> C
    C --> D[(Room)]
    C --> E[AlarmManager]
    E -->|waktunya tiba| G
```

Semua perubahan, dari layar maupun dari notifikasi, lewat satu pintu: `TugasRepository`. Pintu itu yang mengubah database **dan** alarmnya. Kalau setiap layar memasang alarm sendiri, cepat atau lambat ada yang lupa, dan tugas yang sudah dihapus tetap berbunyi.

| File | Tugasnya |
|---|---|
| `Tugas.kt`, `TugasDao.kt`, `TugasDatabase.kt` | Bentuk data dan perintah SQL |
| `TugasRepository.kt` | Mengubah tugas dan alarmnya bersama-sama |
| `Pengingat.kt` | Memasang dan membatalkan alarm |
| `PengingatReceiver.kt`, `Notifikasi.kt` | Bekerja saat waktunya tiba |
| `Waktu.kt`, `Kelompok.kt` | Hitungan tanggal, Kotlin murni |
| `DaftarViewModel.kt`, `LayarDaftar.kt` | Daftar tugas |
| `SuntingViewModel.kt`, `LayarSunting.kt`, `PemilihWaktu.kt` | Menambah dan mengubah |

Pertanyaan yang dijawab lebih dulu:

- Kapan tugas dianggap terlambat? **Begitu tenggatnya lewat dan belum dicentang.**
- Berapa kali diingatkan? **Sekali untuk setiap tenggat.**
- Bagaimana kalau tenggatnya lewat saat HP mati? **Diingatkan setelah HP menyala.**
- Tugas dicentang sebelum waktunya? **Alarmnya dibatalkan.**

## 1. Menyiapkan proyek

Buat proyek **Empty Activity** bernama `Daftar Tugas` dengan package `id.belajarandroid.tugas`. Library-nya sama dengan [Aplikasi Catatan](../data-lokal/proyek-catatan.md#1-menyiapkan-proyek), kecuali DataStore yang tidak dipakai: Room, Hilt, dan Navigation Compose.

![Panel Android memperlihatkan file proyek Daftar Tugas](../assets/images/proyek/studio-daftar-tugas-file.png)

Di manifest ada dua izin:

```xml title="AndroidManifest.xml"
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
```

`RECEIVE_BOOT_COMPLETED` membuat aplikasi diberi tahu saat HP selesai menyala. Izin ini langsung diberikan, tanpa dialog.

## 2. Data

```kotlin title="Tugas.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Tugas.kt:6:18"
```

`tenggat` disimpan sebagai angka milidetik, dan `null` berarti tidak perlu diingatkan. `diingatkan` mencegah notifikasi yang sama muncul dua kali.

Bagian terpenting di DAO adalah penanda ini:

```kotlin title="TugasDao.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/TugasDao.kt:21:28"
```

Perintah `UPDATE` mengembalikan **jumlah baris yang berubah**. Memeriksa dan menandai terjadi dalam satu perintah, jadi kalau dua alarm datang hampir bersamaan, hanya satu yang mendapat angka 1.

## 3. Waktu

### Jebakan tanggal di DatePicker

`DatePicker` memberi tanggal sebagai **tengah malam UTC**, bukan waktu setempat. Kalau hasilnya langsung ditambah jam, tanggalnya bisa bergeser sehari di sebagian negara, dan jamnya meleset 7 sampai 9 jam di Indonesia.

Caranya: baca tanggalnya dengan kalender UTC, lalu susun ulang dengan kalender setempat.

```kotlin title="Waktu.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Waktu.kt:13:31"
```

`clear()` mengosongkan detik dan milidetik, yang kalau dibiarkan akan terisi waktu saat ini.

### Mengelompokkan tugas

```kotlin title="Kelompok.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Kelompok.kt:21:27"
```

Urutan `when` penting: tugas yang selesai tidak boleh dianggap terlambat, jadi diperiksa paling awal. Waktu sekarang dikirim sebagai parameter supaya fungsinya bisa diuji dengan jam berapa pun.

## 4. Alarm

```kotlin title="Pengingat.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Pengingat.kt:27:46"
```

### Satu titipan untuk setiap tugas

Android menganggap dua `PendingIntent` **sama** kalau aksi, data, dan tujuannya sama. **Isi extra tidak ikut diperiksa.** Kalau hanya id di extra yang berbeda, alarm tugas kedua akan menimpa alarm tugas pertama.

```kotlin title="Pengingat.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Pengingat.kt:48:56"
```

Alamat `tugas:1`, `tugas:2`, dan seterusnya membuat titipannya berbeda. Alamat ini tidak menuju ke mana pun, hanya sebagai pembeda.

### Seberapa tepat?

| Fungsi | Terlambat paling lama | Izin khusus |
|---|---|---|
| `set`, `setAndAllowWhileIdle` | sekitar 1 jam | Tidak |
| **`setWindow`** | **10 menit** | **Tidak** |
| `setExactAndAllowWhileIdle` | Tepat | Ya |

Kami mulai dengan `setAndAllowWhileIdle`. Untuk pengingat satu jam lagi, jadwal di sistem menunjukkan alarmnya boleh terlambat **44 menit**. Karena itu kami beralih ke `setWindow`.

!!! warning "Batas 10 menit tidak berlaku saat HP tidur lelap"
    Kalau HP tergeletak lama tanpa dicas, Android masuk ke mode hemat daya *Doze* dan menunda alarm biasa. Aplikasi yang harus tepat waktu, seperti jam alarm, perlu izin **Alarms & reminders**. Lihat [Latihan nomor 3](#latihan).

## 5. Repository

```kotlin title="TugasRepository.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/TugasRepository.kt:19:61"
```

Setelah setiap perubahan, `aturPengingat` membatalkan alarm lama, lalu memasang yang baru kalau memang perlu. Kode pemanggilnya tidak perlu memikirkan apa yang berubah.

## 6. Saat waktunya tiba

```kotlin title="PengingatReceiver.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/PengingatReceiver.kt:11:36"
```

- **`goAsync()`** meminta waktu tambahan. Tanpa itu, Android menganggap tugasnya selesai begitu `onReceive` berakhir, padahal database belum selesai dibaca. Waktunya tetap terbatas, jadi jangan dipakai untuk pekerjaan lama.
- **`finish()`** wajib dipanggil, dan `finally` menjaminnya walaupun ada kesalahan.
- **`@AndroidEntryPoint`** membuat Hilt bisa mengisi receiver, sama seperti di Activity.

### Tombol di notifikasi

```kotlin title="Notifikasi.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Notifikasi.kt:26:49"
```

`addAction` menambah tombol **Selesai**. Titipannya dikirim ke receiver, bukan ke Activity, jadi tugasnya tercentang tanpa membuka aplikasi. Notifikasinya ikut hilang karena `aturPengingat` memanggil `batalkan`.

### Membuka tugas yang tepat

Mengetuk notifikasi membawa id tugasnya ke `MainActivity`:

```kotlin title="MainActivity.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/MainActivity.kt:14:40"
```

Ada dua jalan masuk: `onCreate` kalau aplikasinya tertutup, dan `onNewIntent` kalau sudah terbuka. Jalan kedua membutuhkan `android:launchMode="singleTop"` di manifest.

```kotlin title="NavigasiTugas.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/NavigasiTugas.kt:50:57"
```

`navigate` menambahkan layar baru **di atas** yang sedang terbuka. Kalau kamu sedang mengetik tugas lain, tulisanmu masih ada setelah menekan Kembali.

## 7. Tetap hidup setelah HP dimatikan

Alarm disimpan Android di memori. Ada dua kejadian yang menghapusnya:

| Kejadian | Dipasang lagi oleh |
|---|---|
| HP dimatikan atau dinyalakan ulang | `PengingatReceiver`, lewat `BOOT_COMPLETED` |
| Aplikasi dihentikan dengan **Force stop** | `AplikasiTugas`, saat aplikasinya dibuka lagi |

```xml title="AndroidManifest.xml"
        <receiver
            android:name=".PengingatReceiver"
            android:exported="false">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
            </intent-filter>
        </receiver>
```

```kotlin title="AplikasiTugas.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/AplikasiTugas.kt:17:22"
```

Bagaimana kalau tenggatnya lewat saat HP mati? Awalnya kami mengira `setWindow` dengan waktu lampau akan langsung berbunyi. Ternyata tidak: di jadwal sistem, alarmnya masih boleh ditunda 10 menit lagi. Karena itu `pasang` memeriksa waktunya dulu. Kalau sudah lewat, titipannya langsung dikirim dengan `send()`.

Setelah HP menyala, `AplikasiTugas` dan `PengingatReceiver` sama-sama memasang ulang, jadi pengingat yang sama bisa terkirim dua kali. Tidak masalah, karena `tandaiDiingatkan` hanya meloloskan yang pertama.

## 8. Layar

### Daftar

![LayarDaftar.kt dan preview-nya di Android Studio](../assets/images/proyek/studio-daftar-tugas.png)

Tugas harus pindah ke **Terlambat** dengan sendirinya, walaupun datanya tidak berubah. Karena itu ViewModel punya detak setiap menit:

```kotlin title="DaftarViewModel.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/DaftarViewModel.kt:33:45"
```

`delay` dihitung sampai pergantian menit berikutnya, sehingga perubahannya terjadi tepat waktu. Dengan `WhileSubscribed`, detaknya berhenti saat layar tidak dilihat.

### Mengubah tugas

Berbeda dengan Aplikasi Catatan, di sini ada tombol **Simpan**. Menyimpan tugas berarti juga memasang alarm, jadi sebaiknya terjadi saat pengguna memang sudah yakin.

```kotlin title="SuntingViewModel.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/SuntingViewModel.kt:68:84"
```

Waktu yang sudah lewat hanya ditolak kalau **baru dipilih**. Tanpa syarat itu, judul tugas yang sudah terlambat tidak bisa diperbaiki.

```kotlin title="SuntingViewModel.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/SuntingViewModel.kt:89:98"
```

Mengapa dibaca ulang? Saat layar ini terbuka, notifikasinya bisa muncul dan pengguna menekan **Selesai** di sana. Kalau kita menyimpan salinan lama, centangnya hilang lagi.

### Memilih waktu

`DatePicker` dan `TimePicker` tampil bergantian:

```kotlin title="PemilihWaktu.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/PemilihWaktu.kt:49:85"
```

Tombol **Lanjut** hanya mengganti `pilihJam`, jadi tanggal yang sudah dipilih tidak hilang saat kembali.

```kotlin title="PemilihWaktu.kt"
--8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/PemilihWaktu.kt:23:27"
```

`SelectableDates` membuat hari yang sudah lewat tidak bisa dipilih. Jamnya tidak dibatasi, jadi `simpan()` tetap memeriksa.

Izin notifikasi diminta saat **Ingatkan saya** diketuk. Kalau ditolak, tugasnya tetap bisa disimpan, dan muncul keterangan beserta tombol ke Pengaturan:

![Keterangan Notifikasi belum diizinkan dengan tombol Buka Pengaturan](../assets/images/proyek/tugas-ditolak.png){ width="270" }

## 9. Mencoba di emulator

1. Ketuk **+**, tulis judul, lalu ketuk **Ingatkan saya** dan **Allow**.
2. Pilih hari ini dan beberapa menit lagi, lalu **Simpan**.
3. Tekan tombol Home dan tunggu. Ingat, bisa terlambat sampai 10 menit.
4. Ketuk **Selesai** di notifikasinya. Buka aplikasinya: tugasnya sudah tercentang.

Untuk melihat alarm yang terpasang tanpa menunggu:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb shell dumpsys alarm | grep -A 2 "tugas.INGATKAN"
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell dumpsys alarm | Select-String "tugas.INGATKAN" -Context 0,2
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb shell dumpsys alarm | grep -A 2 "tugas.INGATKAN"
    ```

```text
tag=*walarm*:id.belajarandroid.tugas.INGATKAN
type=RTC_WAKEUP origWhen=2026-12-27 17:45:00.000 window=+10m0s0ms ...
```

Yang kami coba, dengan mengetuk layarnya:

| Percobaan | Hasil |
|---|---|
| Proses aplikasi sudah mati saat waktunya tiba | Notifikasi muncul 94 detik setelah tenggat |
| Tombol **Selesai** di notifikasi | Tugas tercentang, notifikasi hilang |
| HP dinyalakan ulang | Alarm terpasang lagi sekitar setengah menit setelah HP menyala |
| Tenggat lewat saat HP mati | Diingatkan setelah HP menyala |
| **Force stop**, lalu aplikasi dibuka | Alarm hilang, lalu terpasang lagi |
| Tugas dihapus, lalu **Urungkan** | Alarmnya ikut hilang dan kembali |
| Notifikasi diketuk saat mengetik tugas lain | Tugas yang benar terbuka, ketikan tidak hilang |

## 10. Menguji

`TugasDaoPalsu` dan `PengingatPalsu` menggantikan Room dan AlarmManager. Test-nya memeriksa bahwa alarm selalu mengikuti tugasnya:

```kotlin title="TugasRepositoryTest.kt"
--8<-- "daftar-tugas/app/src/test/java/id/belajarandroid/tugas/TugasRepositoryTest.kt:15:31"

--8<-- "daftar-tugas/app/src/test/java/id/belajarandroid/tugas/TugasRepositoryTest.kt:43:55"
```

Jebakan tanggal diuji di dua zona waktu, satu di depan UTC dan satu di belakangnya:

```kotlin title="WaktuTest.kt"
--8<-- "daftar-tugas/app/src/test/java/id/belajarandroid/tugas/WaktuTest.kt:15:22"
```

SQL-nya diuji terpisah di emulator, karena `TugasDaoPalsu` tidak menjalankan SQL:

```bash
./gradlew testDebugUnitTest            # di komputer
./gradlew connectedDebugAndroidTest    # di emulator
```

!!! warning
    `connectedDebugAndroidTest` mencopot aplikasinya setelah selesai, beserta semua tugas di dalamnya.

## Masalah yang sering muncul

??? question "Pengingatnya tidak muncul"
    Tunggu sampai 10 menit. Kalau tetap tidak muncul, periksa izin notifikasi, lalu lihat apakah alarmnya terpasang dengan `dumpsys alarm`.

??? question "Hanya tugas terakhir yang diingatkan"
    `PendingIntent`-nya sama untuk semua tugas. Pastikan setiap intent punya data yang berbeda, seperti `tugas:1` dan `tugas:2`.

??? question "Tanggalnya meleset satu hari"
    Hasil `DatePicker` dipakai langsung. Lewatkan ke `gabungkan` dulu.

??? question "Pengingat hilang setelah HP dinyalakan ulang"
    Periksa izin `RECEIVE_BOOT_COMPLETED` dan `intent-filter` di manifest. Aplikasinya juga harus pernah dibuka minimal sekali. Setelah **Force stop**, receiver-nya tidak dipanggil sampai aplikasinya dibuka lagi.

??? question "`connectedDebugAndroidTest` gagal dengan \"The component was not created\""
    Itu terjadi kalau aplikasinya baru dihentikan dengan **Force stop**. Android mengirim `BOOT_COMPLETED` begitu aplikasi itu berjalan lagi, sebelum Hilt di test siap. Copot aplikasinya, lalu jalankan test-nya lagi.

??? question "Kalender tampil dalam bahasa Inggris"
    `DatePicker` mengikuti bahasa HP. Ubah bahasa HP ke Indonesia, dan kalendernya ikut berubah.

## Latihan

1. Tambahkan menu **Hapus semua yang selesai** di layar daftar.
2. Tambahkan tombol **Tunda 1 jam** di notifikasi, di sebelah **Selesai**.
3. Buat pengingatnya tepat waktu kalau pengguna mengizinkan.

??? success "Petunjuk nomor 1"
    Tambahkan `DELETE FROM tugas WHERE selesai` di DAO. Alarmnya tidak perlu dibatalkan, karena tugas yang selesai tidak punya alarm.

??? success "Petunjuk nomor 2"
    Buat `AKSI_TUNDA`, lalu tangani di `PengingatReceiver`: ambil tugasnya, dan simpan dengan `tenggat` satu jam dari sekarang serta `diingatkan = false`. Repository yang memasang alarmnya.

??? success "Petunjuk nomor 3"
    Tambahkan izin `SCHEDULE_EXACT_ALARM` di manifest. Di `pasang`, pakai `setExactAndAllowWhileIdle` kalau `canScheduleExactAlarms()` bernilai `true`, dan `setWindow` kalau tidak. Fungsi itu baru ada di Android 12. Pengguna mengizinkannya di Pengaturan, bukan lewat dialog.

## Ringkasan

- Ubah data dan alarmnya di satu tempat.
- Bedakan `PendingIntent` lewat data, bukan extra.
- Alarm hilang saat HP mati atau aplikasi dihentikan paksa. Simpan jadwalnya di database, lalu pasang lagi.
- Pakai `goAsync()` kalau receiver perlu menunggu database.
- `DatePicker` memakai UTC. Ubah ke waktu setempat sebelum disimpan.

Berikutnya, kita membuat album foto.

## Kode lengkap

??? example "Tugas.kt"
    ```kotlin title="Tugas.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Tugas.kt"
    ```

??? example "TugasDao.kt"
    ```kotlin title="TugasDao.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/TugasDao.kt"
    ```

??? example "TugasDatabase.kt"
    ```kotlin title="TugasDatabase.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/TugasDatabase.kt"
    ```

??? example "TugasRepository.kt"
    ```kotlin title="TugasRepository.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/TugasRepository.kt"
    ```

??? example "Pengingat.kt"
    ```kotlin title="Pengingat.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Pengingat.kt"
    ```

??? example "PengingatReceiver.kt"
    ```kotlin title="PengingatReceiver.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/PengingatReceiver.kt"
    ```

??? example "Notifikasi.kt"
    ```kotlin title="Notifikasi.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Notifikasi.kt"
    ```

??? example "Waktu.kt"
    ```kotlin title="Waktu.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Waktu.kt"
    ```

??? example "Kelompok.kt"
    ```kotlin title="Kelompok.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Kelompok.kt"
    ```

??? example "Jam.kt"
    ```kotlin title="Jam.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/Jam.kt"
    ```

??? example "ModulData.kt"
    ```kotlin title="ModulData.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/ModulData.kt"
    ```

??? example "AplikasiTugas.kt"
    ```kotlin title="AplikasiTugas.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/AplikasiTugas.kt"
    ```

??? example "DaftarViewModel.kt"
    ```kotlin title="DaftarViewModel.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/DaftarViewModel.kt"
    ```

??? example "LayarDaftar.kt"
    ```kotlin title="LayarDaftar.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/LayarDaftar.kt"
    ```

??? example "SuntingViewModel.kt"
    ```kotlin title="SuntingViewModel.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/SuntingViewModel.kt"
    ```

??? example "LayarSunting.kt"
    ```kotlin title="LayarSunting.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/LayarSunting.kt"
    ```

??? example "PemilihWaktu.kt"
    ```kotlin title="PemilihWaktu.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/PemilihWaktu.kt"
    ```

??? example "NavigasiTugas.kt"
    ```kotlin title="NavigasiTugas.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/NavigasiTugas.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "daftar-tugas/app/src/main/java/id/belajarandroid/tugas/MainActivity.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "daftar-tugas/app/src/main/AndroidManifest.xml"
    ```

??? example "res/values/strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "daftar-tugas/app/src/main/res/values/strings.xml"
    ```

??? example "res/drawable/ic_lonceng.xml"
    ```xml title="res/drawable/ic_lonceng.xml"
    --8<-- "daftar-tugas/app/src/main/res/drawable/ic_lonceng.xml"
    ```

??? example "res/drawable/ic_kembali.xml"
    ```xml title="res/drawable/ic_kembali.xml"
    --8<-- "daftar-tugas/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "res/drawable/ic_sampah.xml"
    ```xml title="res/drawable/ic_sampah.xml"
    --8<-- "daftar-tugas/app/src/main/res/drawable/ic_sampah.xml"
    ```

??? example "res/drawable/ic_tambah.xml"
    ```xml title="res/drawable/ic_tambah.xml"
    --8<-- "daftar-tugas/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "AturanMain.kt"
    ```kotlin title="AturanMain.kt"
    --8<-- "daftar-tugas/app/src/test/java/id/belajarandroid/tugas/AturanMain.kt"
    ```

??? example "Palsu.kt"
    ```kotlin title="Palsu.kt"
    --8<-- "daftar-tugas/app/src/test/java/id/belajarandroid/tugas/Palsu.kt"
    ```

??? example "TugasRepositoryTest.kt"
    ```kotlin title="TugasRepositoryTest.kt"
    --8<-- "daftar-tugas/app/src/test/java/id/belajarandroid/tugas/TugasRepositoryTest.kt"
    ```

??? example "SuntingViewModelTest.kt"
    ```kotlin title="SuntingViewModelTest.kt"
    --8<-- "daftar-tugas/app/src/test/java/id/belajarandroid/tugas/SuntingViewModelTest.kt"
    ```

??? example "DaftarViewModelTest.kt"
    ```kotlin title="DaftarViewModelTest.kt"
    --8<-- "daftar-tugas/app/src/test/java/id/belajarandroid/tugas/DaftarViewModelTest.kt"
    ```

??? example "WaktuTest.kt"
    ```kotlin title="WaktuTest.kt"
    --8<-- "daftar-tugas/app/src/test/java/id/belajarandroid/tugas/WaktuTest.kt"
    ```

??? example "KelompokTest.kt"
    ```kotlin title="KelompokTest.kt"
    --8<-- "daftar-tugas/app/src/test/java/id/belajarandroid/tugas/KelompokTest.kt"
    ```

??? example "PenjalanTest.kt (androidTest)"
    ```kotlin title="PenjalanTest.kt (androidTest)"
    --8<-- "daftar-tugas/app/src/androidTest/java/id/belajarandroid/tugas/PenjalanTest.kt"
    ```

??? example "ModulUji.kt (androidTest)"
    ```kotlin title="ModulUji.kt (androidTest)"
    --8<-- "daftar-tugas/app/src/androidTest/java/id/belajarandroid/tugas/ModulUji.kt"
    ```

??? example "TugasDaoTest.kt (androidTest)"
    ```kotlin title="TugasDaoTest.kt (androidTest)"
    --8<-- "daftar-tugas/app/src/androidTest/java/id/belajarandroid/tugas/TugasDaoTest.kt"
    ```

??? example "AlurTugasTest.kt (androidTest)"
    ```kotlin title="AlurTugasTest.kt (androidTest)"
    --8<-- "daftar-tugas/app/src/androidTest/java/id/belajarandroid/tugas/AlurTugasTest.kt"
    ```

??? example "build.gradle.kts (paling luar)"
    ```kotlin title="build.gradle.kts (paling luar)"
    --8<-- "daftar-tugas/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "daftar-tugas/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "daftar-tugas/gradle/libs.versions.toml"
    ```

## Referensi

- [Menjadwalkan alarm](https://developer.android.com/develop/background-work/services/alarms)
- [Broadcast dan `goAsync`](https://developer.android.com/develop/background-work/background-tasks/broadcasts)
- [Tombol di notifikasi](https://developer.android.com/develop/ui/views/notifications/build-notification#Actions)
- [Pemilih tanggal di Compose](https://developer.android.com/develop/ui/compose/components/datepickers)
- [Pemilih jam di Compose](https://developer.android.com/develop/ui/compose/components/time-pickers)
