# Activity dan Lifecycle

Saat memakai HP, kamu sering berpindah-pindah: membuka aplikasi, menerima telepon, kembali lagi, lalu memutar layar. Aplikasi harus siap menghadapi semua itu tanpa kehilangan data pengguna.

Android memberi tahu aplikasi setiap kali keadaannya berubah. Di artikel ini kita melihat pemberitahuan itu secara langsung, lalu memakainya untuk menjaga data tetap aman.

Setelah membacanya, kamu bisa:

- menjelaskan apa itu activity
- menyebutkan urutan lifecycle dari dibuka sampai ditutup
- membaca catatan aplikasi di Logcat
- menjelaskan mengapa data hilang saat layar diputar
- menyimpan data sementara dengan `rememberSaveable`

!!! info "Sebelum mulai"
    Kamu perlu memahami [class dan inheritance](../kotlin/oop-dan-data-class.md) serta [Manifest dan Resources](manifest-dan-resources.md). Bagian Compose boleh disalin dulu, karena dibahas lengkap di bab [Jetpack Compose](../compose/index.md).

## Apa itu activity?

**Activity** adalah jendela tempat aplikasi menampilkan isinya. Saat ikon aplikasi diketuk, Android membuka activity utama yang terdaftar di manifest.

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // tampilan ditulis di sini
        }
    }
}
```

| Bagian | Artinya |
|---|---|
| `MainActivity : ComponentActivity()` | Class kita mewarisi kemampuan activity dari Android |
| `override fun onCreate` | Mengisi fungsi yang dipanggil saat activity dibuat |
| `setContent { }` | Menentukan tampilan dengan Compose |

Perhatikan bahwa tidak ada `fun main()`. Di aplikasi Android, **sistem** yang membuat activity dan memanggil fungsinya. Kita hanya mengisi apa yang harus dilakukan.

!!! note "Satu activity atau banyak?"
    Aplikasi Compose biasanya cukup memakai satu activity, dan perpindahan layar diatur di dalamnya. Cara itu dibahas di bab Compose.

## Apa itu lifecycle?

**Lifecycle** atau siklus hidup adalah tahapan yang dilalui activity sejak dibuat sampai dihapus. Di setiap perpindahan tahap, Android memanggil fungsi tertentu yang disebut **callback**.

Bayangkan sebuah toko:

| Callback | Artinya | Perumpamaan toko |
|---|---|---|
| `onCreate` | Activity dibuat | Toko dibangun dan diisi barang |
| `onStart` | Mulai terlihat | Tirai dibuka |
| `onResume` | Bisa dipakai pengguna | Toko mulai melayani |
| `onPause` | Tidak lagi menjadi pusat perhatian | Pelayanan berhenti sebentar |
| `onStop` | Tidak terlihat | Tirai ditutup |
| `onRestart` | Akan terlihat lagi | Bersiap membuka tirai lagi |
| `onDestroy` | Dihapus | Toko dibongkar |

Urutannya:

```mermaid
flowchart TD
    A[onCreate] --> B[onStart]
    B --> C[onResume]
    C --> D([Aplikasi dipakai])
    D --> E[onPause]
    E --> F[onStop]
    F --> G[onDestroy]
    F --> H[onRestart]
    H --> B
```

Callback-nya berpasangan: `onCreate` dengan `onDestroy`, `onStart` dengan `onStop`, dan `onResume` dengan `onPause`. Yang disiapkan di satu fungsi biasanya dibereskan di pasangannya.

## Membuat aplikasi percobaan

Buat proyek baru dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Siklus Hidup` |
| Package name | `id.belajarandroid.siklus` |
| Minimum SDK | API 24 |

Setelah sync selesai, ganti isi `strings.xml` dan `MainActivity.kt` dengan kode di bagian [Kode lengkap](#kode-lengkap), lalu jalankan.

Sebelum menjalankannya, kamu bisa memeriksa desainnya lewat [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi):

![Mode Split: kode LayarHitungan di kiri, layar dengan tombol Tambah dan Tutup di kanan](../assets/images/dasar-android/studio-siklus.png)

Preview hanya menggambar `LayarHitungan`. `MainActivity` tidak dijalankan, jadi callback lifecycle baru bisa diamati di emulator. Klik **Run**, lalu ketuk **Tambah** beberapa kali:

![HP menampilkan hitungan Biasa 5 dan Tersimpan 5, dengan tombol Tambah dan Tutup](../assets/images/dasar-android/siklus-tegak.png){ width="270" }

Tombol **Tambah** menaikkan dua hitungan sekaligus. Keduanya terlihat sama, tetapi disimpan dengan cara berbeda. Perbedaannya akan muncul sebentar lagi.

### Mencatat setiap callback

Di dalam `MainActivity`, setiap callback menulis satu catatan:

```kotlin
override fun onStart() {
    super.onStart()
    jumlahTampil++
    Log.d(TAG, "onStart")
}
```

- `super.onStart()` menjalankan pekerjaan bawaan Android. Baris ini **wajib ada**.
- `Log.d(TAG, "...")` menulis catatan. Huruf `d` berarti *debug*, yaitu catatan untuk pengembang.
- `TAG` adalah label supaya catatan kita mudah dicari.

!!! warning "Jangan mencatat data rahasia"
    Jangan menulis kata sandi, token, atau data pribadi ke log.

## Membaca Logcat

Catatan tadi muncul di **Logcat**.

1. Jalankan aplikasi.
2. Buka **View → Tool Windows → Logcat**.
3. Ketik ini di kolom penyaring:

    ```text
    package:mine tag:SiklusHidup
    ```

Panelnya muncul di bagian bawah jendela. Gambar ini baru memakai `package:mine`, sehingga catatan bawaan Android dari aplikasi kita masih ikut tampil. Catatan kita adalah yang berlabel `SiklusHidup`:

![Panel Logcat di bawah editor, menampilkan onCreate, onStart, dan onResume dengan label SiklusHidup](../assets/images/dasar-android/studio-siklus-logcat.png)

`package:mine` menampilkan catatan dari aplikasimu saja, dan `tag:` menyaring labelnya. Tanpa penyaring, kamu akan melihat ribuan catatan dari seluruh sistem.

## Percobaan

Lakukan satu per satu sambil melihat Logcat. Semua catatan di bawah berasal dari emulator Android 17.

### 1. Membuka aplikasi

```text
onCreate, dibuat ulang: false
onStart
onResume
```

Tiga callback langsung berjalan berurutan. Setelah `onResume`, aplikasi siap dipakai.

### 2. Menekan tombol Home, lalu kembali

Saat Home ditekan:

```text
onPause
onStop
```

Saat aplikasi dibuka lagi:

```text
onRestart
onStart
onResume
```

Tidak ada `onCreate`, karena activity-nya masih ada dan hanya disembunyikan. Tulisan di layar berubah menjadi "Layar ini tampil 2 kali", dan kedua hitungan tetap utuh.

Mematikan lalu menyalakan layar HP menghasilkan catatan yang sama.

### 3. Menurunkan panel notifikasi

Tidak ada catatan yang muncul. Panel notifikasi bukan activity lain, sehingga keadaan activity kita tidak berubah.

### 4. Memutar layar

Tekan **Tambah** lima kali, lalu putar HP. Di emulator, pakai tombol putar pada bilah alatnya. Kalau tampilannya tidak ikut berputar, nyalakan **Auto-rotate** di panel pengaturan cepat.

```text
onPause
onStop
onDestroy, ditutup: false
onCreate, dibuat ulang: true
onStart
onResume
```

![HP mendatar menampilkan hitungan Biasa 0 dan Tersimpan 5](../assets/images/dasar-android/siklus-mendatar.png){ width="572" }

Activity-nya **dihapus dan dibuat lagi**. Akibatnya, hitungan "Biasa" kembali ke 0, sedangkan "Tersimpan" tetap 5. Tulisan di atasnya juga kembali ke "1 kali", karena `MainActivity` yang ini adalah objek baru.

### 5. Menutup aplikasi

Tekan tombol **Tutup** di layar. Tombol itu memanggil `finish()`:

```text
onPause
onStop
onDestroy, ditutup: true
```

Saat dibuka lagi, semuanya mulai dari awal, termasuk hitungan "Tersimpan". Ini wajar, karena pengguna memang sudah selesai.

!!! note "Bagaimana dengan tombol Kembali?"
    Sejak Android 12, menekan Kembali di layar utama aplikasi yang dibuka dari ikonnya umumnya hanya menyembunyikan activity. Di keadaan lain, activity ditutup seperti contoh di atas. Jadi, jangan menganggap `onDestroy` pasti dipanggil.

## Mengapa activity dibuat ulang?

Memutar layar adalah salah satu **configuration change**, yaitu perubahan keadaan HP yang memengaruhi tampilan. Contoh lainnya:

- mengganti mode terang dan gelap
- mengganti bahasa
- mengubah ukuran jendela aplikasi

Android membuat ulang activity supaya resource yang cocok bisa dimuat, misalnya warna dari `values-night`. Karena itulah aplikasi Kartu Profil bisa berganti warna dan bahasa tanpa kode tambahan.

!!! note "Tidak semua perubahan membuat ulang activity"
    Mulai Android 17, beberapa perubahan kecil, seperti menyambungkan keyboard, secara bawaan tidak lagi membuat ulang activity. Memutar layar dan mengganti mode gelap tetap membuat ulang, seperti hasil percobaan di atas.

## Menyimpan data dengan rememberSaveable

Sekarang lihat perbedaan kedua hitungan:

```kotlin
var biasa by remember { mutableIntStateOf(0) }
var tersimpan by rememberSaveable { mutableIntStateOf(0) }
```

`mutableIntStateOf(0)` membuat angka yang dipantau Compose, sehingga layar diperbarui saat nilainya berubah. Bedanya ada pada pembungkusnya:

| Kejadian | `remember` | `rememberSaveable` |
|---|---|---|
| Tekan Home, lalu kembali | Tetap | Tetap |
| Layar diputar | **Hilang** | Tetap |
| Mode gelap dinyalakan | **Hilang** | Tetap |
| Aplikasi dihentikan sistem di latar belakang | **Hilang** | Tetap |
| Pengguna menutup aplikasi | Hilang | Hilang |

### Aplikasi dihentikan sistem

Saat memori HP menipis, Android bisa menghentikan aplikasi yang sedang di latar belakang. Pengguna tidak tahu hal itu terjadi, sehingga ia berharap semuanya masih sama saat kembali.

Kita bisa menirunya. Tekan Home, lalu jalankan perintah ini di Terminal:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb shell am kill id.belajarandroid.siklus
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am kill id.belajarandroid.siklus
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb shell am kill id.belajarandroid.siklus
    ```

Lalu buka lagi aplikasinya:

```text
onCreate, dibuat ulang: true
onStart
onResume
```

Perhatikan bahwa `onDestroy` **tidak pernah dipanggil** sebelumnya. Meskipun begitu, hitungan "Tersimpan" berhasil dipulihkan.

### Apa hubungannya dengan savedInstanceState?

`rememberSaveable` menitipkan nilainya kepada Android dalam sebuah wadah bernama `Bundle`. Saat activity dibuat ulang, wadah itu dikirim kembali ke `onCreate` lewat `savedInstanceState`:

- `null` berarti activity baru dimulai dari awal
- tidak `null` berarti activity dibuat ulang

Di Compose, kamu hampir tidak perlu mengolahnya sendiri.

### Data apa yang cocok disimpan di mana?

| Data | Tempat |
|---|---|
| Keadaan kecil di layar, seperti isi kolom teks atau tab yang dipilih | `rememberSaveable` |
| Data layar yang lebih besar | `ViewModel`, dibahas di [State dan ViewModel](../compose/state-dan-viewmodel.md) |
| Data yang harus ada selamanya, seperti catatan | Penyimpanan lokal, dibahas di bab [Data Lokal](../data-lokal/index.md) |

!!! warning "Hanya untuk data kecil"
    Wadahnya terbatas. Menyimpan gambar atau daftar panjang dengan `rememberSaveable` bisa membuat aplikasi berhenti mendadak.

## Memakai callback dengan tepat

| Callback | Cocok untuk | Hindari |
|---|---|---|
| `onCreate` | Menyiapkan tampilan, cukup sekali | Pekerjaan lama yang menahan layar |
| `onStart` | Memulai yang perlu berjalan selama layar terlihat | |
| `onResume` | Memulai yang butuh perhatian pengguna, misalnya kamera | |
| `onPause` | Menghentikan hal ringan dengan cepat | Menyimpan data atau memakai internet |
| `onStop` | Menghentikan animasi, menyimpan pekerjaan pengguna | |
| `onDestroy` | Membereskan sisa | Menyimpan data penting |

`onPause` berlangsung sangat singkat, sehingga penyimpanan data bisa belum selesai. `onDestroy` bisa saja tidak pernah dipanggil, seperti percobaan tadi.

!!! tip "Kapan activity hanya di-pause?"
    Contohnya di mode layar terbagi. Dua aplikasi terlihat bersamaan, tetapi pengguna mungkin hanya memakai salah satunya. Karena itu, jangan menghentikan video di `onPause` kalau layarnya masih terlihat.

Dalam aplikasi Compose sehari-hari, kamu akan jarang menulis callback ini. Namun, memahami urutannya membantu saat data tiba-tiba hilang atau sesuatu tetap berjalan padahal aplikasinya sudah ditinggalkan.

## Masalah yang sering muncul

??? question "SuperNotCalledException: did not call through to super.onPause()"
    Baris `super.onPause()` terhapus. Setiap callback yang kamu isi harus memanggil `super`.

??? question "Data hilang saat layar diputar"
    Ganti `remember` dengan `rememberSaveable`, terutama untuk isian pengguna.

??? question "Mengunci layar supaya tidak berputar, apakah cukup?"
    Tidak. Activity juga dibuat ulang karena mode gelap, bahasa, atau ukuran jendela. Di layar besar, Android juga bisa mengabaikan kunci itu. Simpan datanya dengan benar.

??? question "Catatan tidak muncul di Logcat"
    Pastikan perangkat yang dipilih benar, aplikasi sedang berjalan, dan penyaringnya sama dengan nilai `TAG`. Coba kosongkan penyaring untuk memastikan ada catatan yang masuk.

??? question "Catatan muncul dua kali saat layar diputar"
    Itu wajar. Catatan pertama dari activity lama, dan berikutnya dari activity baru.

## Latihan

1. Tebak callback yang berjalan saat kamu membuka aplikasi, menekan Home, lalu membuka aplikasi lagi. Tulis dulu jawabanmu sebelum melihat Logcat.
2. Buat hitungan "Biasa" ikut bertahan saat layar diputar.
3. Tambahkan tombol **Ulang** yang mengembalikan kedua hitungan ke 0.
4. Catat berapa detik layar terlihat, lalu tampilkan di log saat `onStop`.

??? success "Contoh jawaban nomor 1"
    ```text
    onCreate
    onStart
    onResume
    onPause
    onStop
    onRestart
    onStart
    onResume
    ```

??? success "Contoh jawaban nomor 2"
    ```kotlin
    var biasa by rememberSaveable { mutableIntStateOf(0) }
    ```

??? success "Contoh jawaban nomor 3"
    Tambahkan teksnya di `strings.xml`:

    ```xml
    <string name="ulang">Ulang</string>
    ```

    Letakkan tombol ini di dalam `Column`, di atas tombol Tutup:

    ```kotlin
    OutlinedButton(
        onClick = {
            biasa = 0
            tersimpan = 0
        }
    ) {
        Text(text = stringResource(R.string.ulang))
    }
    ```

??? success "Contoh jawaban nomor 4"
    Tambahkan `import android.os.SystemClock`, lalu ubah `MainActivity`:

    ```kotlin
    private var waktuMulai = 0L

    override fun onStart() {
        super.onStart()
        jumlahTampil++
        waktuMulai = SystemClock.elapsedRealtime()
        Log.d(TAG, "onStart")
    }

    override fun onStop() {
        val detik = (SystemClock.elapsedRealtime() - waktuMulai) / 1000
        Log.d(TAG, "onStop, tampil selama $detik detik")
        super.onStop()
    }
    ```

    `elapsedRealtime()` menghitung waktu sejak HP dinyalakan, sehingga tidak terpengaruh kalau pengguna mengubah jam.

## Ringkasan

- Activity adalah jendela aplikasi. Android yang membuat dan menghapusnya.
- Saat dibuka: `onCreate`, `onStart`, `onResume`. Saat ditinggalkan: `onPause`, `onStop`.
- Memutar layar menghapus activity dan membuatnya lagi.
- `remember` hilang saat activity dibuat ulang, sedangkan `rememberSaveable` bertahan.
- `onDestroy` tidak selalu dipanggil, jadi jangan menyimpan data penting di sana.
- Logcat menampilkan catatan yang ditulis dengan `Log`.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "siklus-hidup/app/src/main/java/id/belajarandroid/siklus/MainActivity.kt"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "siklus-hidup/app/src/main/res/values/strings.xml"
    ```

## Referensi

- [Pengenalan activity](https://developer.android.com/guide/components/activities/intro-activities)
- [Siklus hidup activity](https://developer.android.com/guide/components/activities/activity-lifecycle)
- [Perubahan konfigurasi](https://developer.android.com/guide/topics/resources/runtime-changes)
- [Menyimpan state di Compose](https://developer.android.com/develop/ui/compose/state-saving)
- [Membaca log dengan Logcat](https://developer.android.com/studio/debug/logcat)
