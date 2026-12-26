# Service, Receiver, dan Notifikasi

Sejauh ini, aplikasi kita hanya bekerja saat layarnya terbuka. Padahal, pemutar musik tetap berbunyi saat kamu membuka aplikasi lain, dan aplikasi pesan memberi tahu saat ada kabar baru.

Ada tiga bagian Android yang membuatnya mungkin:

| Bagian | Tugasnya | Perumpamaan |
|---|---|---|
| **Notifikasi** | Memberi tahu pengguna di luar aplikasi | Bel pintu |
| **Broadcast receiver** | Menanggapi sebuah kejadian | Orang yang menunggu bel berbunyi |
| **Service** | Melanjutkan pekerjaan tanpa layar | Koki di dapur |

Kita memakai ketiganya dalam satu aplikasi, **Timer Teh**, yang memberi tahu saat teh siap diminum.

Setelah membaca artikel ini, kamu bisa:

- menampilkan notifikasi dengan tombol
- membuka aplikasi dari notifikasi
- menanggapi kejadian dengan broadcast receiver
- menjalankan pekerjaan dengan foreground service
- memilih alat yang tepat untuk pekerjaan di latar belakang

!!! info "Sebelum mulai"
    Baca dulu [Intent](intent.md) dan [Izin Aplikasi](izin-aplikasi.md). Hitungan mundurnya memakai `delay` dan `StateFlow` dari artikel [Coroutines dan Flow](../kotlin/coroutines-dan-flow.md).

## Hasil akhir

=== "Di aplikasi"

    ![HP menampilkan tulisan Sisa 26 detik dan tombol Batal](../assets/images/dasar-android/timer-berjalan.png){ width="270" }

=== "Saat berjalan"

    ![Panel notifikasi menampilkan Menyeduh teh, Sisa 24 detik, dan tombol Batal](../assets/images/dasar-android/notifikasi-berjalan.png){ width="270" }

=== "Setelah selesai"

    ![Panel notifikasi menampilkan Teh siap, Angkat kantong tehnya sekarang](../assets/images/dasar-android/notifikasi-selesai.png){ width="270" }

Timer tetap berjalan saat kamu menekan Home atau membuka aplikasi lain.

## Cara kerjanya

```mermaid
flowchart TD
    A[Tombol Mulai] --> B[TimerService]
    B --> C[Notifikasi: sisa waktu]
    C -->|Tombol Batal| D[BatalReceiver]
    D -->|Menghentikan| B
    B -->|Waktu habis| E[Notifikasi: teh siap]
    E -->|Diketuk| F[Aplikasi terbuka]
```

## Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Timer Teh` |
| Package name | `id.belajarandroid.timer` |
| Minimum SDK | API 24 |

Salin `strings.xml` dan `ic_teh.xml` dari bagian [Kode lengkap](#kode-lengkap). Ikon notifikasi harus berupa gambar satu warna dengan latar transparan, karena Android hanya memakai bentuknya.

Selama artikel ini kita akan membuat tiga file Kotlin baru di samping `MainActivity.kt`. Klik kanan nama package-nya, pilih **New → Kotlin Class/File**, lalu pilih **File**. Susunan akhirnya:

![Panel Android berisi BatalReceiver, MainActivity.kt, Notifikasi.kt, dan TimerService.kt](../assets/images/dasar-android/studio-timer-file.png)

| File | Isinya |
|---|---|
| `Notifikasi.kt` | Channel dan notifikasi |
| `BatalReceiver.kt` | Menerima tombol **Batal** di notifikasi |
| `TimerService.kt` | Hitungan mundur |

File yang hanya berisi satu class ditampilkan tanpa akhiran `.kt`, seperti `BatalReceiver`.

## Bagian 1: notifikasi

### Channel

Sejak Android 8, setiap notifikasi harus masuk ke sebuah **channel**, yaitu kelompok notifikasi. Pengguna bisa mematikan satu kelompok tanpa mematikan yang lain.

Aplikasi kita punya dua:

| Channel | Tingkat penting | Perilakunya |
|---|---|---|
| Timer berjalan | `IMPORTANCE_LOW` | Tanpa suara, karena berubah setiap detik |
| Teh siap | `IMPORTANCE_HIGH` | Bersuara dan muncul di atas layar |

```kotlin
val selesai = NotificationChannelCompat
    .Builder(CHANNEL_SELESAI, NotificationManagerCompat.IMPORTANCE_HIGH)
    .setName(getString(R.string.channel_selesai))
    .build()
```

Channel harus dibuat sebelum notifikasi pertama. Kita memanggil `buatChannel()` di `onCreate`. Memanggilnya berulang kali tidak masalah, karena channel yang sudah ada tidak dibuat dua kali.

!!! warning "Tingkat penting tidak bisa diubah lewat kode"
    Setelah channel dibuat, hanya pengguna yang bisa mengubahnya. Kalau kamu mengganti angkanya saat mencoba-coba, hapus aplikasinya dari emulator, lalu pasang lagi.

### Membuat notifikasi

```kotlin
fun Context.notifikasiSelesai(): Notification =
    NotificationCompat.Builder(this, CHANNEL_SELESAI)
        .setSmallIcon(R.drawable.ic_teh)
        .setContentTitle(getString(R.string.judul_selesai))
        .setContentText(getString(R.string.isi_selesai))
        .setContentIntent(bukaAplikasi())
        .setAutoCancel(true)
        .build()
```

| Fungsi | Artinya |
|---|---|
| `setSmallIcon` | Ikon kecil. **Wajib ada** |
| `setContentTitle`, `setContentText` | Judul dan isi |
| `setContentIntent` | Yang terjadi saat diketuk |
| `setAutoCancel(true)` | Hilang setelah diketuk |

Notifikasi yang sedang berjalan juga memakai `setOngoing(true)` untuk menandai pekerjaan yang masih berlangsung, dan `setOnlyAlertOnce(true)` supaya tidak mengganggu setiap kali angkanya berubah.

### PendingIntent

Notifikasi ditampilkan oleh sistem, bukan oleh aplikasi kita. Jadi, kita perlu menitipkan intent yang boleh dijalankan sistem **nanti, atas nama aplikasi kita**. Titipan itu disebut `PendingIntent`:

```kotlin
private fun Context.bukaAplikasi(): PendingIntent {
    val intent = Intent(this, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    return PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
}
```

- Kedua *flag* pada intent membuat layar yang sudah terbuka dipakai lagi, bukan ditumpuk dengan yang baru.
- `FLAG_IMMUTABLE` melarang pihak lain mengubah isi titipan. Pakai ini secara bawaan.

### Menampilkan

```kotlin
NotificationManagerCompat.from(this).notify(ID_SELESAI, notifikasi)
```

Angka `ID_SELESAI` adalah pengenalnya. Memanggil `notify` lagi dengan angka yang **sama** memperbarui notifikasi yang ada. Itulah cara angka sisa waktu berubah tanpa menumpuk notifikasi baru.

### Izin notifikasi

Sejak Android 13, notifikasi membutuhkan izin `POST_NOTIFICATIONS`. Cara memintanya sama seperti di artikel [Izin Aplikasi](izin-aplikasi.md):

```xml title="AndroidManifest.xml"
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

Kita memintanya saat tombol **Mulai** ditekan, karena saat itulah alasannya jelas. Kalau ditolak, timer tetap berjalan, dan aplikasi memberi tahu akibatnya.

## Bagian 2: broadcast receiver

**Broadcast** adalah pengumuman bahwa sesuatu terjadi, misalnya pengisi daya dipasang. **Broadcast receiver** menerima pengumuman itu lalu menjalankan kode.

Tombol **Batal** di notifikasi mengirim broadcast ke receiver milik kita:

```kotlin title="BatalReceiver.kt"
--8<-- "timer-teh/app/src/main/java/id/belajarandroid/timer/BatalReceiver.kt"
```

`onReceive` berjalan saat pengumuman diterima. Isinya harus **singkat**. Untuk pekerjaan yang lama, serahkan kepada bagian lain.

Daftarkan di manifest, di dalam `<application>`:

```xml
<receiver
    android:name=".BatalReceiver"
    android:exported="false" />
```

`exported="false"` mencegah aplikasi lain membatalkan timer kita. Tombolnya dipasang ke notifikasi seperti ini:

```kotlin
val batal = PendingIntent.getBroadcast(
    this,
    0,
    Intent(this, BatalReceiver::class.java),
    PendingIntent.FLAG_IMMUTABLE
)
// lalu pada Builder:
.addAction(0, getString(R.string.batal), batal)
```

### Dua cara mendaftarkan receiver

| Cara | Aktif saat | Cocok untuk |
|---|---|---|
| Di manifest | Kapan saja, meskipun aplikasi tertutup | Broadcast yang ditujukan ke aplikasi kita |
| Lewat kode | Selama didaftarkan | Kejadian sistem saat layar terbuka |

Sejak Android 8, sebagian besar pengumuman umum dari sistem hanya bisa diterima dengan cara kedua. Kita mencobanya di bagian Latihan.

## Bagian 3: service

**Service** menjalankan pekerjaan tanpa tampilan. Android membatasi aplikasi yang bekerja diam-diam di latar belakang demi menghemat baterai. Karena itu, pekerjaan yang terus berjalan harus terlihat oleh pengguna.

Itulah **foreground service**: service yang wajib menampilkan notifikasi selama bekerja.

### Mendaftarkannya

```xml title="AndroidManifest.xml"
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
```

```xml
<service
    android:name=".TimerService"
    android:exported="false"
    android:foregroundServiceType="shortService" />
```

`FOREGROUND_SERVICE` adalah izin saat instalasi, sehingga tidak perlu diminta lewat dialog.

Sejak Android 14, jenis pekerjaannya juga harus disebutkan. `shortService` untuk pekerjaan singkat dengan batas sekitar **3 menit** (hasil ujinya ada di [bawah](#menguji-batas-3-menit)). Jenis lain misalnya `mediaPlayback` untuk musik dan `location` untuk navigasi, dan masing-masing punya syarat sendiri.

### Tahapan hidup service

| Fungsi | Kapan dipanggil |
|---|---|
| `onStartCommand` | Setiap kali service diminta mulai |
| `onTimeout` | Batas waktu `shortService` habis |
| `onDestroy` | Service dihentikan |
| `onBind` | Bagian lain ingin tersambung. Kita tidak memakainya, jadi hasilnya `null` |

Inti `TimerService`:

```kotlin
override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    NotificationManagerCompat.from(this).cancel(ID_SELESAI)
    jadikanForeground()

    hitungMundur?.cancel()
    hitungMundur = scope.launch {
        for (detik in DURASI downTo 1) {
            _sisa.value = detik
            tampilkan(ID_BERJALAN, notifikasiBerjalan(detik))
            delay(1000)
        }
        tampilkan(ID_SELESAI, notifikasiSelesai())
        stopSelf()
    }
    return START_NOT_STICKY
}
```

1. Notifikasi "Teh siap" yang lama dihapus.
2. `jadikanForeground()` memanggil `startForeground()`. Ini harus dilakukan **segera** setelah service dimulai.
3. Hitungan lama dibatalkan, supaya tidak ada dua hitungan sekaligus.
4. Coroutine menghitung mundur dan memperbarui notifikasi setiap detik.
5. `stopSelf()` menghentikan service setelah selesai.

`START_NOT_STICKY` berarti Android tidak perlu menghidupkan ulang service kalau terpaksa dihentikan.

!!! warning "Service tidak otomatis berjalan di thread lain"
    Kode service berjalan di *main thread*, sama seperti tampilan. Di sini aman karena `delay` tidak menahan thread. Untuk membaca file atau internet, pakai `Dispatchers.IO`.

### Membereskan

```kotlin
override fun onDestroy() {
    scope.cancel()
    _sisa.value = null
    super.onDestroy()
}
```

Tanpa `scope.cancel()`, hitungannya bisa terus berjalan meskipun service sudah dihentikan.

### Menguji batas 3 menit

Apa yang terjadi kalau `shortService` berjalan terlalu lama? Kami mengujinya di emulator Android 17 dengan timer 5 menit, dalam dua versi:

| Waktu sejak mulai | Dengan `onTimeout` | Tanpa `onTimeout` |
|---|---|---|
| 0 detik | Service mulai | Service mulai |
| 180 detik | `onTimeout` dipanggil, lalu service berhenti dengan rapi | Service tetap berjalan |
| 190 detik | Tidak ada masalah | Android menyatakan aplikasi macet |

Pada versi tanpa `onTimeout`, pengguna melihat dialog ini, padahal ia sedang berada di layar utama:

![HP menampilkan dialog Timer Teh isn't responding dengan pilihan Close app dan Wait](../assets/images/dasar-android/service-batas-waktu.png){ width="270" }

Logcat menjelaskan penyebabnya:

```text
ANR in id.belajarandroid.timer
Reason: A foreground service of FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
did not stop within a timeout
```

**ANR** adalah singkatan dari *Application Not Responding*, artinya aplikasi tidak menanggapi. Karena itu, `onTimeout` wajib menghentikan service:

```kotlin
override fun onTimeout(startId: Int) {
    stopSelf()
}
```

Perhatikan dua hal:

- Dengan `onTimeout`, aplikasi memang aman, tetapi notifikasi "Teh siap!" **tidak pernah muncul** karena hitungannya berhenti di tengah jalan. Jadi, jangan memakai `shortService` untuk pekerjaan yang bisa lebih dari 3 menit.
- Batas ini berlaku sejak Android 14. Di versi sebelumnya, `onTimeout` tidak dipanggil.

!!! note "Hitungan dengan delay sedikit terlambat"
    Pada detik ke-180, timer 300 detik masih menunjukkan sisa 122, bukan 120. Setiap putaran membutuhkan sedikit waktu tambahan di luar `delay(1000)`. Untuk timer singkat ini tidak terasa. Kalau butuh ketepatan, simpan waktu selesainya, lalu hitung sisanya dari `SystemClock.elapsedRealtime()`.

### Memulai dan menghentikan

```kotlin
ContextCompat.startForegroundService(context, intentTimer)
context.stopService(intentTimer)
```

Service dimulai dengan intent eksplisit, sama seperti activity.

### Menampilkan sisa waktu di layar

Service menyimpan sisa waktunya di sebuah `StateFlow`, lalu layar memantaunya:

```kotlin
val sisa by TimerService.sisa.collectAsStateWithLifecycle()
```

Setiap kali nilainya berubah, layar ikut diperbarui. `null` berarti timer sedang tidak berjalan. Pemantauannya berhenti otomatis saat layar tidak terlihat.

Di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi), tampilan saat timer berjalan bisa dilihat tanpa menunggu, karena preview mengisi sisa waktunya sendiri:

![Mode Split: kode layar timer di kiri, tulisan Sisa 12 detik di kanan](../assets/images/dasar-android/studio-timer.png)

Service dan notifikasinya tidak ikut berjalan di preview. Keduanya hanya bisa dicoba di emulator atau HP.

## Memilih alat yang tepat

Foreground service bukan jawaban untuk semua pekerjaan di latar belakang:

| Kebutuhan | Alat |
|---|---|
| Pekerjaan selama layar terbuka | Coroutine biasa |
| Pekerjaan yang disadari pengguna dan harus berjalan sekarang | Foreground service |
| Pekerjaan yang boleh ditunda, misalnya mencadangkan data | WorkManager |
| Mengingatkan pada jam tertentu | AlarmManager |

Kalau ragu, mulai dari pilihan paling sederhana, yaitu coroutine.

## Mencoba aplikasinya

1. Jalankan aplikasi, lalu tekan **Mulai 30 detik**.
2. Pilih **Allow** pada dialog izin.
3. Tekan Home, lalu tarik panel notifikasi dari atas layar.
4. Tunggu sampai muncul "Teh siap!", lalu ketuk notifikasinya.
5. Mulai lagi, dan kali ini tekan **Batal** di notifikasi.

## Masalah yang sering muncul

??? question "Notifikasi tidak muncul"
    Periksa berurutan: izin notifikasi sudah diberikan, channel sudah dibuat, dan `setSmallIcon` sudah diisi. Pastikan juga pengguna tidak mematikan channel-nya di Pengaturan.

??? question "CannotPostForegroundServiceNotificationException: Bad notification for startForeground"
    Channel untuk notifikasinya belum dibuat. Pastikan `buatChannel()` dipanggil sebelum service dimulai.

??? question "foregroundServiceType ... is not a subset of foregroundServiceType attribute"
    Jenis service di kode tidak cocok dengan manifest. Periksa `android:foregroundServiceType` pada tag `<service>`.

??? question "Tombol di notifikasi tidak melakukan apa-apa"
    Receiver-nya mungkin belum didaftarkan di manifest, atau nama class-nya berbeda.

??? question "Muncul dialog 'isn't responding' setelah sekitar 3 menit"
    `onTimeout` belum ditulis, atau tidak memanggil `stopSelf()`. Lihat [Menguji batas 3 menit](#menguji-batas-3-menit).

??? question "Timer berhenti setelah sekitar 3 menit"
    Itu batas `shortService`. Untuk waktu yang lebih lama, simpan waktu selesainya, lalu pakai AlarmManager untuk mengingatkan.

## Latihan

1. Pilih alat yang cocok: (a) memutar musik saat layar mati, (b) mengirim cadangan catatan setiap malam, (c) memuat daftar saat layar dibuka.
2. Buat durasi timer bisa dikirim lewat intent, lalu mulai dengan 60 detik.
3. Tampilkan tulisan di layar saat pengisi daya dipasang atau dicabut.

??? success "Contoh jawaban nomor 1"
    (a) foreground service, (b) WorkManager, (c) coroutine.

??? success "Contoh jawaban nomor 2"
    Di `TimerService`, tambahkan nama extra di dalam `companion object`:

    ```kotlin
    const val EXTRA_DURASI = "durasi"
    ```

    Ubah `onStartCommand` dan `jadikanForeground`:

    ```kotlin
    val durasi = intent?.getIntExtra(EXTRA_DURASI, DURASI) ?: DURASI
    jadikanForeground(durasi)
    // ...
    for (detik in durasi downTo 1) {
    ```

    ```kotlin
    private fun jadikanForeground(durasi: Int) {
        val notifikasi = notifikasiBerjalan(durasi)
        // sisanya tetap
    }
    ```

    Di `MainActivity.kt`:

    ```kotlin
    val intentTimer = Intent(context, TimerService::class.java)
        .putExtra(TimerService.EXTRA_DURASI, 60)
    ```

    Jangan lupa mengganti tulisan tombolnya.

??? success "Contoh jawaban nomor 3"
    ```kotlin
    @Composable
    fun StatusPengisi() {
        val context = LocalContext.current
        var pesan by remember { mutableStateOf("Pasang atau cabut pengisi daya") }

        DisposableEffect(context) {
            val penerima = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    pesan = if (intent.action == Intent.ACTION_POWER_CONNECTED) {
                        "Pengisi daya terpasang"
                    } else {
                        "Pengisi daya dicabut"
                    }
                }
            }
            val penyaring = IntentFilter().apply {
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
            }
            ContextCompat.registerReceiver(
                context,
                penerima,
                penyaring,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            onDispose { context.unregisterReceiver(penerima) }
        }

        Text(text = pesan)
    }
    ```

    `DisposableEffect` mendaftarkan receiver saat tampilannya muncul, dan `onDispose` melepasnya saat tampilannya hilang. Panggil `StatusPengisi()` di dalam `Column`.

    Di emulator, ubah status pengisi daya lewat **Extended Controls → Battery**.

## Ringkasan

- Notifikasi membutuhkan channel, ikon kecil, dan izin sejak Android 13.
- `PendingIntent` adalah intent yang dititipkan untuk dijalankan nanti.
- Broadcast receiver menanggapi kejadian, dan isinya harus singkat.
- Foreground service menjalankan pekerjaan yang terlihat lewat notifikasi.
- Pilih alat paling sederhana yang memenuhi kebutuhan.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "timer-teh/app/src/main/java/id/belajarandroid/timer/MainActivity.kt"
    ```

??? example "TimerService.kt"
    ```kotlin title="TimerService.kt"
    --8<-- "timer-teh/app/src/main/java/id/belajarandroid/timer/TimerService.kt"
    ```

??? example "BatalReceiver.kt"
    ```kotlin title="BatalReceiver.kt"
    --8<-- "timer-teh/app/src/main/java/id/belajarandroid/timer/BatalReceiver.kt"
    ```

??? example "Notifikasi.kt"
    ```kotlin title="Notifikasi.kt"
    --8<-- "timer-teh/app/src/main/java/id/belajarandroid/timer/Notifikasi.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "timer-teh/app/src/main/AndroidManifest.xml"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "timer-teh/app/src/main/res/values/strings.xml"
    ```

??? example "ic_teh.xml"
    ```xml title="res/drawable/ic_teh.xml"
    --8<-- "timer-teh/app/src/main/res/drawable/ic_teh.xml"
    ```

## Referensi

- [Membuat notifikasi](https://developer.android.com/develop/ui/compose/notifications/create-notification)
- [Channel notifikasi](https://developer.android.com/develop/ui/compose/notifications/channels)
- [Broadcast](https://developer.android.com/develop/background-work/background-tasks/broadcasts)
- [Service](https://developer.android.com/develop/background-work/services)
- [Jenis foreground service](https://developer.android.com/develop/background-work/services/fgs/service-types)
- [Memilih alat untuk pekerjaan latar belakang](https://developer.android.com/develop/background-work/background-tasks)
