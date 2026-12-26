# Izin Aplikasi

Kontak, lokasi, kamera, dan mikrofon adalah hal pribadi. Karena itu, Android tidak memberikannya begitu saja. Aplikasi harus meminta **izin**, dan pengguna boleh menolak.

Di artikel ini kita membuat **Hitung Kontak**, aplikasi kecil yang menghitung jumlah kontak di HP. Aplikasinya sederhana supaya kita bisa fokus pada cara meminta izin dengan benar, termasuk saat pengguna menolak.

Setelah membacanya, kamu bisa:

- membedakan jenis-jenis izin
- memutuskan apakah aplikasimu memang butuh izin
- meminta izin saat aplikasi berjalan
- menjelaskan alasannya kepada pengguna
- menangani penolakan tanpa membuat aplikasi berhenti

!!! info "Sebelum mulai"
    Baca dulu [Activity dan Lifecycle](activity-dan-lifecycle.md) dan [Intent](intent.md). Bagian yang membaca kontak memakai `suspend` dari artikel [Coroutines dan Flow](../kotlin/coroutines-dan-flow.md).

## Mengapa ada izin?

Setiap aplikasi Android berjalan di ruangnya sendiri. Aplikasi tidak bisa membaca data aplikasi lain atau memakai kamera diam-diam. Izin adalah pintu yang hanya bisa dibuka pengguna.

| Jenis | Kapan diberikan | Contoh |
|---|---|---|
| **Izin saat instalasi** | Otomatis saat aplikasi dipasang, karena risikonya kecil | `INTERNET` |
| **Izin saat berjalan** (*runtime permission*) | Setelah pengguna menyetujui lewat dialog | `READ_CONTACTS`, `CAMERA`, `RECORD_AUDIO`, lokasi |
| **Izin khusus** | Diatur pengguna di halaman Pengaturan tersendiri | Tampil di atas aplikasi lain |

Artikel ini membahas jenis kedua, yang paling sering kamu temui.

## Apakah aplikasimu butuh izin?

Izin terbaik adalah izin yang tidak perlu diminta. Banyak kebutuhan bisa dipenuhi tanpa izin:

| Kebutuhan | Tanpa izin |
|---|---|
| Menelepon | Buka aplikasi telepon dengan `ACTION_DIAL` |
| Memilih foto | Photo picker |
| Memilih satu kontak | Pemilih kontak bawaan, dicoba di bagian Latihan |
| Mengambil foto | Buka aplikasi kamera lewat intent |

Pada cara-cara ini, pengguna memilih sendiri data yang dibagikan. Aplikasi hanya menerima yang dipilih, bukan semuanya.

Aplikasi kita menghitung **semua** kontak, sehingga izinnya memang diperlukan.

## Alur meminta izin

```mermaid
flowchart TD
    A[Pengguna menekan tombol] --> B{Sudah diizinkan?}
    B -->|Ya| C[Jalankan fitur]
    B -->|Belum| D[Tampilkan dialog]
    D -->|Allow| C
    D -->|Don't allow| E[Jelaskan alasannya]
    E --> D
    D -->|Ditolak lagi| F[Arahkan ke Pengaturan]
```

Sejak Android 11, dialog tidak muncul lagi setelah pengguna menolak lebih dari sekali. Jadi, kesempatanmu terbatas. Mintalah saat fiturnya dipakai, bukan saat aplikasi baru dibuka.

## Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Hitung Kontak` |
| Package name | `id.belajarandroid.kontak` |
| Minimum SDK | API 24 |

Salin isi `strings.xml` dari bagian [Kode lengkap](#kode-lengkap).

## Langkah 1: menuliskan izin di manifest

Tambahkan baris ini di `AndroidManifest.xml`, di atas `<application>`:

```xml title="AndroidManifest.xml"
<uses-permission android:name="android.permission.READ_CONTACTS" />
```

Posisinya di luar `<application>`, seperti baris 5 di gambar ini:

![AndroidManifest.xml dengan baris uses-permission READ_CONTACTS di atas tag application](../assets/images/dasar-android/studio-kontak-file.png)

Baris ini hanya **pernyataan** bahwa aplikasi mungkin meminta izin tersebut. Izinnya belum diberikan.

!!! warning "Kalau baris ini lupa ditulis"
    Dialognya tidak muncul, dan permintaan langsung dianggap ditolak tanpa pesan error. Ini salah satu kesalahan yang paling membingungkan pemula.

## Langkah 2: memeriksa status izin

Buat file `Izin.kt`. Kita bagi keadaannya menjadi empat dengan `enum class`, yaitu class dengan pilihan nilai yang sudah pasti:

```kotlin
enum class StatusIzin { BELUM_DIMINTA, PERLU_PENJELASAN, DITOLAK, DIIZINKAN }
```

Fungsi berikut menentukan keadaan saat ini:

```kotlin
fun Activity.cekStatusIzin(sudahDitolak: Boolean): StatusIzin {
    val hasil = ContextCompat.checkSelfPermission(this, IZIN_KONTAK)
    return when {
        hasil == PackageManager.PERMISSION_GRANTED -> StatusIzin.DIIZINKAN
        ActivityCompat.shouldShowRequestPermissionRationale(this, IZIN_KONTAK) ->
            StatusIzin.PERLU_PENJELASAN
        sudahDitolak -> StatusIzin.DITOLAK
        else -> StatusIzin.BELUM_DIMINTA
    }
}
```

- `checkSelfPermission` memeriksa apakah izin sudah diberikan.
- `shouldShowRequestPermissionRationale` bernilai `true` kalau pengguna pernah menolak dan masih boleh ditanya lagi. Saat itulah penjelasan perlu ditampilkan.

Mengapa ada parameter `sudahDitolak`? Fungsi kedua tadi bernilai `false` di dua keadaan yang berbeda: **belum pernah diminta** dan **ditolak permanen**. Kita perlu mengingat sendiri bahwa permintaan terakhir ditolak supaya keduanya bisa dibedakan.

## Langkah 3: meminta izin

Di Compose, permintaan disiapkan dengan `rememberLauncherForActivityResult`:

```kotlin
val peminta = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
) { diizinkan ->
    sudahDitolak = !diizinkan
    status = activity.cekStatusIzin(sudahDitolak)
}
```

- `RequestPermission()` adalah jenis permintaannya, yaitu satu izin.
- Blok `{ diizinkan -> ... }` berjalan setelah pengguna menjawab. Nilainya `true` atau `false`.

Menyiapkan belum berarti meminta. Dialog baru muncul saat `launch` dipanggil dari tombol:

```kotlin
Button(onClick = { peminta.launch(IZIN_KONTAK) }) {
    Text(text = "Hitung kontak")
}
```

![HP menampilkan dialog Allow Hitung Kontak to access contacts, dengan tombol Allow dan Don't allow](../assets/images/dasar-android/izin-dialog.png){ width="270" }

Tulisan di dialog ini dibuat Android dan tidak bisa kita ubah. Itulah sebabnya penjelasan di aplikasi kita sendiri menjadi penting.

## Langkah 4: menjelaskan setelah ditolak

Setelah penolakan pertama, statusnya menjadi `PERLU_PENJELASAN`:

![HP menampilkan penjelasan bahwa data kontak hanya dihitung dan tidak dikirim, dengan tombol Lanjutkan](../assets/images/dasar-android/izin-penjelasan.png){ width="270" }

Penjelasan yang baik menjawab dua pertanyaan: **untuk apa** izin itu, dan **apa yang terjadi pada datanya**. Tulis dengan jujur dan singkat.

## Langkah 5: mengarahkan ke Pengaturan

Setelah ditolak dua kali, dialog tidak akan muncul lagi. Satu-satunya jalan adalah Pengaturan:

![HP menampilkan pesan bahwa izin ditolak, dengan tombol Buka Pengaturan](../assets/images/dasar-android/izin-ditolak.png){ width="270" }

Tombolnya mengirim intent, seperti yang kita pelajari di artikel sebelumnya:

```kotlin
fun Context.bukaPengaturanAplikasi() {
    val alamat = Uri.fromParts("package", packageName, null)
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, alamat))
}
```

Di sana, pengguna memilih **Permissions → Contacts and accounts → Allow**. Di versi Android lain, namanya bisa hanya **Contacts**.

### Memeriksa lagi saat pengguna kembali

Saat pengguna kembali dari Pengaturan, aplikasi harus tahu bahwa izinnya berubah. Kita memakai `onResume` versi Compose:

```kotlin
LifecycleResumeEffect(Unit) {
    status = activity.cekStatusIzin(sudahDitolak)
    onPauseOrDispose { }
}
```

Isinya berjalan setiap kali layar kembali aktif. `onPauseOrDispose` wajib ada, dan dipakai untuk membereskan sesuatu saat layar ditinggalkan. Di sini tidak ada yang perlu dibereskan, jadi isinya kosong.

!!! warning "Selalu periksa ulang, jangan mengingat"
    Pengguna bisa mencabut izin kapan saja. Android juga bisa mencabut izin aplikasi yang lama tidak dipakai. Jangan menyimpan catatan "sudah diizinkan" lalu memercayainya selamanya.

## Langkah 6: memakai izin

Setelah diizinkan, barulah kontak dibaca:

```kotlin
suspend fun Context.hitungKontak(): Int = withContext(Dispatchers.IO) {
    contentResolver.query(
        ContactsContract.Contacts.CONTENT_URI,
        arrayOf(ContactsContract.Contacts._ID),
        null,
        null,
        null
    )?.use { hasil -> hasil.count } ?: 0
}
```

| Bagian | Artinya |
|---|---|
| `contentResolver` | Perantara untuk membaca data yang dibagikan aplikasi lain |
| `CONTENT_URI` | Alamat daftar kontak |
| `arrayOf(..._ID)` | Hanya mengambil nomor pengenal, bukan nama atau nomor telepon |
| Tiga `null` | Tanpa penyaring dan tanpa urutan khusus |
| `use { }` | Menutup hasilnya setelah selesai dipakai |
| `Dispatchers.IO` | Membaca di latar belakang supaya layar tidak macet |

Kita hanya mengambil `_ID` karena yang dibutuhkan cuma jumlahnya. Mengambil data seperlunya adalah kebiasaan baik, meskipun izinnya sudah diberikan.

Fungsi itu dipanggil lewat `LaunchedEffect`, yang menjalankan coroutine dari Compose setiap kali `status` berubah:

```kotlin
LaunchedEffect(status) {
    if (status == StatusIzin.DIIZINKAN) {
        jumlah = activity.hitungKontak()
    }
}
```

Preview di file ini menampilkan keadaan `PERLU_PENJELASAN`, yaitu setelah izin pernah ditolak. Lihat lewat [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi):

![Mode Split: kode layar izin di kiri, penjelasan izin dan tombol Lanjutkan di kanan](../assets/images/dasar-android/studio-kontak.png)

Dialog izin tidak muncul di preview, karena dialog itu milik sistem Android. Jalankan aplikasinya, ketuk tombolnya, lalu pilih **Allow**. Hasilnya:

![HP menampilkan tulisan Ada 3 kontak](../assets/images/dasar-android/izin-diberikan.png){ width="270" }

Emulator baru belum punya kontak, sehingga hasilnya 0. Tambahkan beberapa kontak contoh lewat aplikasi Contacts untuk mencobanya.

## Mengulang percobaan

Setelah izin diberikan, dialog tidak muncul lagi. Untuk mengulang dari awal, hapus aplikasinya dari emulator, lalu jalankan lagi. Kamu juga bisa mencabut izinnya lewat **App info → Permissions**.

Saat izin dicabut, Android menghentikan aplikasi. Ini wajar, dan aplikasi memeriksa izinnya lagi saat dibuka.

## Kebiasaan baik

- Minta izin saat fiturnya dipakai, bukan saat aplikasi pertama dibuka.
- Minta satu izin untuk satu kebutuhan.
- Biarkan bagian lain aplikasi tetap bisa dipakai kalau izinnya ditolak.
- Jangan memohon berulang-ulang. Hormati jawaban pengguna.
- Hapus izin dari manifest kalau fiturnya sudah tidak ada.

## Masalah yang sering muncul

??? question "Dialog tidak pernah muncul"
    Periksa dua hal:

    1. Baris `<uses-permission>` sudah ada di manifest dan namanya benar.
    2. Izinnya belum ditolak dua kali. Kalau sudah, hapus aplikasi dari emulator, lalu coba lagi.

??? question "SecurityException: Permission Denial ... requires android.permission.READ_CONTACTS"
    Data dibaca sebelum izinnya diberikan. Pastikan kode itu hanya berjalan saat statusnya `DIIZINKAN`.

??? question "Pengguna menutup dialog tanpa memilih, tetapi aplikasi menganggapnya ditolak"
    Menutup dialog dengan tombol Kembali juga menghasilkan `false`. Pada contoh ini, aplikasi langsung mengarahkan ke Pengaturan, dan itu masih berfungsi. Setelah aplikasi dibuka ulang dari awal, tombol **Hitung kontak** muncul lagi.

??? question "Izin sudah dinyalakan di Pengaturan, tetapi tampilan tidak berubah"
    Pastikan statusnya diperiksa lagi di `LifecycleResumeEffect`.

??? question "Unresolved reference 'READ_CONTACTS'"
    Kemungkinan `Manifest` yang di-import salah. Pakai `import android.Manifest`, bukan milik package aplikasimu.

## Latihan

1. Manakah yang membutuhkan izin: (a) membuka aplikasi telepon, (b) merekam suara, (c) membagikan teks, (d) membaca semua kontak?
2. Tambahkan tombol **Nanti saja** di layar penjelasan. Kalau ditekan, penjelasannya hilang.
3. Buat tombol **Pilih satu kontak** yang menampilkan nama kontak pilihan, **tanpa** izin `READ_CONTACTS`.

??? success "Contoh jawaban nomor 1"
    (b) dan (d). Membuka aplikasi telepon dan membagikan teks memakai intent, sehingga tidak membutuhkan izin.

??? success "Contoh jawaban nomor 2"
    Tambahkan `import androidx.compose.material3.TextButton`. Di awal `IsiLayar`:

    ```kotlin
    var tampilkanPenjelasan by rememberSaveable { mutableStateOf(true) }
    ```

    Lalu ubah bagian penjelasannya:

    ```kotlin
    StatusIzin.PERLU_PENJELASAN -> if (tampilkanPenjelasan) {
        Text(text = stringResource(R.string.penjelasan))
        Button(onClick = saatMinta) { Text(text = stringResource(R.string.izinkan)) }
        TextButton(onClick = { tampilkanPenjelasan = false }) { Text(text = "Nanti saja") }
    }
    ```

??? success "Contoh jawaban nomor 3"
    Tambahkan fungsi ini di `Izin.kt`:

    ```kotlin
    suspend fun Context.namaKontak(alamat: Uri): String? = withContext(Dispatchers.IO) {
        contentResolver.query(
            alamat,
            arrayOf(ContactsContract.Contacts.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { hasil -> if (hasil.moveToFirst()) hasil.getString(0) else null }
    }
    ```

    Buat fungsi baru, lalu panggil `PilihKontak()` di dalam `Column`:

    ```kotlin
    @Composable
    fun PilihKontak() {
        val context = LocalContext.current
        var alamat by remember { mutableStateOf<Uri?>(null) }
        var nama by remember { mutableStateOf<String?>(null) }

        val pemilih = rememberLauncherForActivityResult(
            ActivityResultContracts.PickContact()
        ) { hasil -> alamat = hasil }

        LaunchedEffect(alamat) {
            nama = alamat?.let { context.namaKontak(it) }
        }

        Column {
            OutlinedButton(onClick = { pemilih.launch(null) }) {
                Text(text = "Pilih satu kontak")
            }
            nama?.let { Text(text = "Kamu memilih $it") }
        }
    }
    ```

    Android memberi akses hanya untuk kontak yang dipilih. Polanya sama dengan meminta izin: siapkan dengan `rememberLauncherForActivityResult`, lalu panggil `launch`.

## Ringkasan

- Izin melindungi data pribadi, dan pengguna berhak menolak.
- Cari cara tanpa izin lebih dulu.
- Tulis izin di manifest, lalu minta saat fiturnya dipakai.
- Setelah ditolak sekali, jelaskan alasannya. Setelah ditolak lagi, arahkan ke Pengaturan.
- Periksa izin setiap kali akan memakainya.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "hitung-kontak/app/src/main/java/id/belajarandroid/kontak/MainActivity.kt"
    ```

??? example "Izin.kt"
    ```kotlin title="Izin.kt"
    --8<-- "hitung-kontak/app/src/main/java/id/belajarandroid/kontak/Izin.kt"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "hitung-kontak/app/src/main/res/values/strings.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "hitung-kontak/app/src/main/AndroidManifest.xml"
    ```

## Referensi

- [Ringkasan izin](https://developer.android.com/guide/topics/permissions/overview)
- [Meminta izin saat berjalan](https://developer.android.com/training/permissions/requesting)
- [Mengurangi permintaan izin](https://developer.android.com/privacy-and-security/minimize-permission-requests)
- [Praktik terbaik izin](https://developer.android.com/training/permissions/usage-notes)
