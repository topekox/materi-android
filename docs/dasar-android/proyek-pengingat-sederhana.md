# Proyek Mini: Pengingat Sederhana

Proyek ini menggabungkan materi Bab 3 menjadi satu aplikasi. Kamu menulis sebuah pesan, memilih waktunya, lalu boleh menutup aplikasinya. Saat waktunya tiba, HP mengingatkanmu.

=== "Mengisi"

    ![HP menampilkan kolom berisi Minum air dan tombol 10 detik, 1 menit, 1 jam](../assets/images/dasar-android/pengingat-isi.png){ width="270" }

=== "Menunggu"

    ![HP menampilkan tulisan Pengingat sedang menunggu dan tombol Batalkan](../assets/images/dasar-android/pengingat-menunggu.png){ width="270" }

=== "Diingatkan"

    ![Panel notifikasi menampilkan Waktunya, Minum air](../assets/images/dasar-android/pengingat-notifikasi.png){ width="270" }

=== "Setelah diketuk"

    ![HP menampilkan tulisan Kamu baru diingatkan: Minum air](../assets/images/dasar-android/pengingat-dibuka.png){ width="270" }

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Teks dan ikon | [Manifest dan resources](manifest-dan-resources.md) |
| Isian yang bertahan saat layar diputar | [Activity dan lifecycle](activity-dan-lifecycle.md) |
| Membawa pesan, membuka Pengaturan | [Intent](intent.md) |
| Meminta izin notifikasi | [Izin aplikasi](izin-aplikasi.md) |
| Menerima waktu dan memberi tahu | [Service, receiver, dan notifikasi](service-receiver-notifikasi.md) |

Satu hal yang baru adalah **AlarmManager**, bagian Android yang membangunkan aplikasi pada waktu tertentu.

## Rancangan

```mermaid
flowchart TD
    A[Pilih waktu] --> B{Izin ada?}
    B -->|Belum| C[Minta izin]
    C -->|Allow| D[Pasang alarm]
    C -->|Don't allow| E[Tampilkan penjelasan]
    B -->|Ada| D
    D --> F[Aplikasi boleh ditutup]
    F -->|Waktunya tiba| G[PengingatReceiver]
    G --> H[Notifikasi]
    H -->|Diketuk| I[Aplikasi menampilkan pesan]
```

Kenapa tidak memakai service seperti Timer Teh? Pengingat hanya perlu bekerja sesaat, yaitu ketika waktunya tiba. Service yang menunggu satu jam memboroskan baterai, dan `shortService` hanya boleh berjalan sekitar 3 menit. Dengan alarm, aplikasi tidak perlu berjalan selama menunggu.

Kodenya dibagi menjadi empat file:

| File | Tugasnya |
|---|---|
| `Alarm.kt` | Memasang, membatalkan, dan memeriksa pengingat |
| `PengingatReceiver.kt` | Dijalankan saat waktunya tiba |
| `Notifikasi.kt` | Channel, izin, dan notifikasi |
| `MainActivity.kt` | Tampilan |

## 1. Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Pengingat` |
| Package name | `id.belajarandroid.pengingat` |
| Minimum SDK | API 24 |

Salin `strings.xml` dan `ic_lonceng.xml` dari bagian [Kode lengkap](#kode-lengkap).

Di `AndroidManifest.xml`, tambahkan izin di atas `<application>`:

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

Lalu tambahkan receiver di dalam `<application>`, setelah `</activity>`:

```xml
<receiver
    android:name=".PengingatReceiver"
    android:exported="false" />
```

Receiver ini harus ada di manifest supaya Android bisa menjalankannya meskipun aplikasi sedang tertutup.

Di langkah berikutnya, buat setiap file baru dengan klik kanan nama package-nya, lalu **New → Kotlin Class/File → File**. Setelah semuanya selesai, susunannya seperti ini:

![Panel Android berisi Alarm.kt, MainActivity.kt, Notifikasi.kt, dan PengingatReceiver](../assets/images/dasar-android/studio-pengingat-file.png)

## 2. Membuat notifikasi

File `Notifikasi.kt` mirip dengan yang ada di Timer Teh. Bedanya, notifikasi ini membawa pesan ke `MainActivity`:

```kotlin
val bukaAplikasi = Intent(this, MainActivity::class.java)
    .putExtra(EXTRA_PESAN, pesan)
    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
val titipan = PendingIntent.getActivity(
    this,
    0,
    bukaAplikasi,
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)
```

`FLAG_UPDATE_CURRENT` memperbarui extra di dalam titipan. Tanpa itu, Android bisa memakai lagi titipan lama, sehingga yang muncul adalah **pesan sebelumnya**.

`tampilkanPengingat` memanggil `buatChannel()` sendiri, karena saat alarm berbunyi, `MainActivity` belum tentu pernah dibuka.

## 3. Memasang alarm

```kotlin title="Alarm.kt"
fun Context.pasangPengingat(pesan: String, detik: Int) {
    val titipan = PendingIntent.getBroadcast(
        this,
        0,
        intentPengingat().putExtra(EXTRA_PESAN, pesan),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(
        AlarmManager.ELAPSED_REALTIME_WAKEUP,
        SystemClock.elapsedRealtime() + detik * 1000L,
        titipan
    )
    periksaPengingat()
}
```

Alarm membutuhkan tiga hal:

| Bagian | Artinya |
|---|---|
| `ELAPSED_REALTIME_WAKEUP` | Waktu dihitung sejak HP menyala, dan HP boleh dibangunkan |
| `elapsedRealtime() + detik * 1000L` | Sekarang ditambah sekian detik, dalam milidetik |
| `titipan` | Yang dijalankan saat waktunya tiba |

`elapsedRealtime()` cocok untuk "sekian menit lagi", karena tidak terpengaruh saat jam HP diubah. Untuk jam tertentu, misalnya pukul 07.00, ada `RTC_WAKEUP`.

`setAndAllowWhileIdle` memungkinkan alarm tetap berjalan saat HP lama tidak dipakai dan masuk ke mode hemat daya.

!!! warning "Alarm ini tidak tepat waktu"
    Alarm biasa tidak pernah datang lebih cepat, tetapi bisa **terlambat**, karena Android menggabungkan beberapa alarm untuk menghemat baterai. Ini hasilnya di emulator Android 17:

    | Pilihan | Yang teramati |
    |---|---|
    | 10 detik | Muncul setelah sekitar 18 detik |
    | 1 menit | Muncul setelah 106 detik |
    | 1 jam | Android memberi kelonggaran sampai 45 menit |

    Angka 1 jam berasal dari jadwal alarm di sistem, bukan dari menunggu selama itu.

    Alarm yang tepat waktu membutuhkan izin khusus, dan hanya pantas untuk aplikasi seperti jam alarm atau kalender.

## 4. Mengetahui apakah pengingat masih menunggu

Saat aplikasi dibuka lagi, dari mana ia tahu ada pengingat yang menunggu? Kita bertanya apakah titipannya masih ada:

```kotlin
private fun Context.titipanYangAda(): PendingIntent? = PendingIntent.getBroadcast(
    this,
    0,
    intentPengingat(),
    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
)
```

`FLAG_NO_CREATE` berarti "jangan buat yang baru". Hasilnya `null` kalau titipannya tidak ada.

Android menganggap dua titipan **sama** kalau tujuan dan nomornya sama, meskipun extra-nya berbeda. Karena nomornya selalu `0`, aplikasi ini hanya menyimpan satu pengingat.

Untuk membatalkan, hapus alarm **dan** titipannya:

```kotlin
fun Context.hapusPengingat() {
    titipanYangAda()?.let { titipan ->
        getSystemService(AlarmManager::class.java).cancel(titipan)
        titipan.cancel()
    }
    periksaPengingat()
}
```

`?.let { }` hanya menjalankan isinya kalau nilainya bukan `null`. Tanpa `titipan.cancel()`, aplikasi akan terus mengira masih ada pengingat.

## 5. Menerima alarm

```kotlin title="PengingatReceiver.kt"
--8<-- "pengingat/app/src/main/java/id/belajarandroid/pengingat/PengingatReceiver.kt"
```

`?: return` menghentikan fungsi kalau pesannya tidak ada. Setelah notifikasi tampil, titipannya dihapus supaya aplikasi siap menerima pengingat baru.

## 6. Membuat tampilan

`LayarPengingat` mengurus data dan izin, sedangkan `IsiPengingat` hanya menampilkan. Ini bagian saat tombol waktu ditekan:

```kotlin
saatPilihWaktu = { detik ->
    detikDipilih = detik
    if (context.bolehMemberiTahu()) {
        context.pasangPengingat(pesan.trim(), detik)
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        peminta.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
},
```

Pilihan waktunya disimpan di `detikDipilih`, karena jawaban izin baru datang belakangan. Setelah **Allow** ditekan, pengingat langsung dipasang tanpa perlu memilih waktu lagi.

Berbeda dari Timer Teh, di sini penolakan menghentikan prosesnya. Pengingat yang tidak bisa memberi tahu tidak ada gunanya, jadi aplikasi menjelaskan masalahnya dan menyediakan tombol **Buka Pengaturan**.

Beberapa bagian lain:

- `rememberSaveable` menjaga isi kolom saat layar diputar.
- `enabled = pesan.isNotBlank()` mematikan tombol selama pesan masih kosong.
- `LifecycleResumeEffect` memeriksa ulang izin dan pengingat setiap kali layar kembali aktif, misalnya setelah dari Pengaturan.

Karena `IsiPengingat` hanya menampilkan, desainnya bisa dilihat di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi) tanpa memasang alarm sungguhan:

![Mode Split: kode IsiPengingat di kiri, kolom pesan dan tiga tombol waktu di kanan](../assets/images/dasar-android/studio-pengingat.png)

Cocokkan posisi kolom dan tombolnya dengan kode di sebelah kiri. Dengan begitu kamu bisa melihat baris mana yang membuat bagian mana.

Komponen Compose seperti `OutlinedTextField` dan `Row` dibahas rinci di Bab 4. Untuk sekarang, cukup salin dari [Kode lengkap](#kode-lengkap).

## 7. Membuka pesan dari notifikasi

Ada dua kemungkinan saat notifikasi diketuk:

| Keadaan aplikasi | Fungsi yang dipanggil |
|---|---|
| Activity belum ada | `onCreate`, pesannya ada di `intent` |
| Activity masih ada | `onNewIntent`, pesannya ada di intent yang baru |

Keduanya harus ditangani:

```kotlin
override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    pesanTerakhir = intent.getStringExtra(EXTRA_PESAN)
}
```

`setIntent` mengganti intent lama, supaya pesan yang benar tetap muncul saat layar diputar.

## 8. Menguji aplikasi

Coba satu per satu, dengan mengetuk langsung di layar:

| Yang dicoba | Hasil yang diharapkan |
|---|---|
| Kolom kosong | Tombol waktu tidak bisa ditekan |
| Isi pesan, **10 detik**, lalu **Allow** | "Pengingat sedang menunggu." |
| Tekan Home, lalu tunggu | Notifikasi "Waktunya!" muncul |
| Ketuk notifikasinya | "Kamu baru diingatkan: ..." |
| **1 jam**, lalu **Batalkan** | Kembali ke layar isian |
| Putar layar saat mengisi | Isi kolom tetap ada |

Untuk menguji penolakan, hapus aplikasi, pasang lagi, lalu pilih **Don't allow**. Setelah itu tekan **Buka Pengaturan → Notifications**, nyalakan sakelarnya, dan kembali ke aplikasi. Pesan penolakannya hilang.

!!! note "Yang belum ditangani"
    Pengingat hilang kalau HP dimatikan atau aplikasinya dihentikan paksa lewat **Force stop**. Aplikasi pengingat sungguhan menyimpan datanya, lalu memasang ulang alarm setelah HP menyala. Cara menyimpan data dibahas di Bab 5.

## 9. Menyimpan ke Git

```bash
git add .
git commit -m "Tambah aplikasi pengingat"
git push
```

## Masalah yang sering muncul

??? question "Notifikasi tidak muncul"
    Tunggu sebentar, karena alarmnya bisa terlambat. Kalau tetap tidak muncul, periksa izin notifikasi dan pastikan `PengingatReceiver` terdaftar di manifest.

??? question "Pesan yang muncul adalah pesan lama"
    `FLAG_UPDATE_CURRENT` belum dipasang pada salah satu `PendingIntent`, atau `onNewIntent` belum ditulis.

??? question "Tulisan Pengingat sedang menunggu tidak pernah hilang"
    `titipan.cancel()` belum dipanggil. Membatalkan alarm saja tidak menghapus titipannya.

??? question "Tombol waktu tidak bisa ditekan"
    Isi dulu pesannya. Spasi saja dianggap kosong.

## Tantangan

1. Tambahkan pilihan **5 menit**.
2. Tambahkan tombol **Ingatkan lagi** di notifikasi, yang mengulang pengingat 1 menit kemudian.
3. Terjemahkan aplikasinya ke bahasa Inggris.

??? success "Contoh jawaban nomor 1"
    Tambahkan teksnya di `strings.xml`:

    ```xml
    <string name="lima_menit">5 menit</string>
    ```

    Lalu tambahkan tombolnya:

    ```kotlin
    TombolWaktu(stringResource(R.string.lima_menit), pesan) { saatPilihWaktu(300) }
    ```

    Empat tombol tidak muat dalam satu baris, jadi ganti `Row` menjadi `FlowRow`, yang memindahkan sisanya ke baris berikutnya. Import-nya `androidx.compose.foundation.layout.FlowRow`.

??? success "Contoh jawaban nomor 2"
    Buat receiver baru:

    ```kotlin title="TundaReceiver.kt"
    package id.belajarandroid.pengingat

    import android.content.BroadcastReceiver
    import android.content.Context
    import android.content.Intent
    import androidx.core.app.NotificationManagerCompat

    class TundaReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val pesan = intent.getStringExtra(EXTRA_PESAN) ?: return
            NotificationManagerCompat.from(context).cancel(ID_PENGINGAT)
            context.pasangPengingat(pesan, 60)
        }
    }
    ```

    Daftarkan di manifest:

    ```xml
    <receiver
        android:name=".TundaReceiver"
        android:exported="false" />
    ```

    Tambahkan teks `ingatkan_lagi` di `strings.xml`:

    ```xml
    <string name="ingatkan_lagi">Ingatkan lagi</string>
    ```

    Di `Notifikasi.kt`, hapus `private` pada `ID_PENGINGAT`, buat titipannya sebelum `val notifikasi`, lalu pasang tombolnya:

    ```kotlin
    val tunda = PendingIntent.getBroadcast(
        this,
        0,
        Intent(this, TundaReceiver::class.java).putExtra(EXTRA_PESAN, pesan),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    ```

    ```kotlin
    .addAction(0, getString(R.string.ingatkan_lagi), tunda)
    ```

??? success "Petunjuk nomor 3"
    Buat `res/values-en/strings.xml` seperti di artikel [Dukungan Multi-bahasa](dukungan-multi-bahasa.md).

## Daftar periksa

- [ ] Pengingat muncul saat aplikasi tidak terbuka
- [ ] Mengetuk notifikasi menampilkan pesan yang benar
- [ ] Pengingat bisa dibatalkan
- [ ] Penolakan izin dijelaskan kepada pengguna
- [ ] Kode sudah di-commit

Bab 3 selesai. Berikutnya, kita mempelajari cara membuat tampilan di [Bab 4: Jetpack Compose](../compose/index.md).

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "pengingat/app/src/main/java/id/belajarandroid/pengingat/MainActivity.kt"
    ```

??? example "Alarm.kt"
    ```kotlin title="Alarm.kt"
    --8<-- "pengingat/app/src/main/java/id/belajarandroid/pengingat/Alarm.kt"
    ```

??? example "PengingatReceiver.kt"
    ```kotlin title="PengingatReceiver.kt"
    --8<-- "pengingat/app/src/main/java/id/belajarandroid/pengingat/PengingatReceiver.kt"
    ```

??? example "Notifikasi.kt"
    ```kotlin title="Notifikasi.kt"
    --8<-- "pengingat/app/src/main/java/id/belajarandroid/pengingat/Notifikasi.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "pengingat/app/src/main/AndroidManifest.xml"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "pengingat/app/src/main/res/values/strings.xml"
    ```

??? example "ic_lonceng.xml"
    ```xml title="res/drawable/ic_lonceng.xml"
    --8<-- "pengingat/app/src/main/res/drawable/ic_lonceng.xml"
    ```

## Referensi

- [Menjadwalkan alarm](https://developer.android.com/develop/background-work/services/alarms)
- [PendingIntent](https://developer.android.com/reference/android/app/PendingIntent)
- [Membuat notifikasi](https://developer.android.com/develop/ui/compose/notifications/create-notification)
