# Intent: Membuka Layar dan Aplikasi Lain

Banyak aplikasi punya tombol "Hubungi kami" yang membuka aplikasi telepon, atau tombol "Bagikan" yang menampilkan daftar aplikasi. Pembuatnya tidak menulis aplikasi telepon sendiri. Mereka cukup menitipkan permintaan kepada Android.

Permintaan itu disebut **intent**. Di artikel ini kita memakainya untuk membuat **Info Toko**, aplikasi kecil milik kedai Kopi Senja.

Setelah membacanya, kamu bisa:

- membedakan intent eksplisit dan implisit
- membuka layar lain dan mengirim data ke sana
- membuka aplikasi telepon, email, dan browser
- membagikan teks ke aplikasi lain
- mencegah aplikasi berhenti saat tidak ada aplikasi yang cocok

!!! info "Sebelum mulai"
    Baca dulu [Manifest dan Resources](manifest-dan-resources.md) serta [Activity dan Lifecycle](activity-dan-lifecycle.md).

## Hasil akhir

![HP menampilkan aplikasi Info Toko dengan tombol Telepon, Kirim email, Buka situs, Bagikan, dan Pesan kopi susu](../assets/images/dasar-android/info-toko.png){ width="270" }

## Apa itu intent?

**Intent** adalah pesan berisi sesuatu yang ingin dilakukan. Aplikasi mengirimnya ke Android, lalu Android membuka activity yang bisa mengerjakannya.

```mermaid
flowchart TD
    A[Aplikasi kita] -->|Intent| B[Android]
    B --> C[Layar lain di aplikasi kita]
    B --> D[Aplikasi telepon, email, atau browser]
```

Ada dua jenis:

| Jenis | Yang disebutkan | Perumpamaan | Dipakai untuk |
|---|---|---|---|
| **Eksplisit** | Nama class tujuan | "Tolong panggil Budi" | Layar di aplikasi sendiri |
| **Implisit** | Tindakan yang diinginkan | "Tolong panggil siapa saja yang bisa memperbaiki AC" | Kemampuan aplikasi lain |

Isi sebuah intent:

| Bagian | Artinya | Contoh |
|---|---|---|
| **Action** | Tindakannya | `Intent.ACTION_DIAL` |
| **Data** | Alamat hal yang dituju, berupa URI | `tel:0215550123` |
| **Type** | Jenis isinya | `text/plain` |
| **Extra** | Data tambahan, berupa pasangan nama dan nilai | `"jumlah"` dan `2` |

**URI** adalah alamat yang diawali jenisnya, seperti `https:`, `tel:`, atau `mailto:`. Bagian awal itu disebut *skema*.

## Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Info Toko` |
| Package name | `id.belajarandroid.toko` |
| Minimum SDK | API 24 |

Setelah sync selesai, salin isi `strings.xml` dari bagian [Kode lengkap](#kode-lengkap).

## Bagian 1: membuka layar sendiri

### Membuat activity kedua

Buat file `PesananActivity.kt` di samping `MainActivity.kt`, lalu salin isinya dari [Kode lengkap](#kode-lengkap).

!!! note "Mengapa tidak memakai satu activity saja?"
    Aplikasi Compose biasanya memang mengatur perpindahan layar di dalam satu activity. Di sini kita memakai dua supaya cara kerja intent eksplisit terlihat jelas.

### Mendaftarkannya di manifest

Setiap activity harus didaftarkan. Tambahkan bagian ini setelah `</activity>` milik `MainActivity`:

```xml title="AndroidManifest.xml"
<activity
    android:name=".PesananActivity"
    android:exported="false"
    android:label="@string/judul_pesanan"
    android:theme="@style/Theme.InfoToko" />
```

Manifest ada di folder `manifests`. Setelah ditambahkan, isinya punya dua `<activity>`:

![AndroidManifest.xml terbuka di editor, dengan MainActivity dan PesananActivity di dalam tag application](../assets/images/dasar-android/studio-toko-file.png)

`exported="false"` berarti layar ini hanya bisa dibuka dari aplikasi kita sendiri. Tidak ada `intent-filter`, karena layar ini bukan pintu masuk.

### Membuka layar dan mengirim data

Bentuk dasarnya:

```kotlin
val intent = Intent(context, PesananActivity::class.java)
intent.putExtra("menu", "Kopi susu")
intent.putExtra("jumlah", 2)
context.startActivity(intent)
```

- `PesananActivity::class.java` menyebutkan class tujuannya. Inilah yang membuatnya eksplisit.
- `putExtra(nama, nilai)` menitipkan data.
- `startActivity()` mengirim permintaan ke Android.

**Context** adalah penghubung antara kode kita dan sistem Android. Sebuah activity adalah context. Di dalam fungsi `@Composable`, ambil dengan `LocalContext.current`.

### Menerima data

Di `PesananActivity`, data dibaca dari properti `intent`:

```kotlin
val menu = intent.getStringExtra(EXTRA_MENU) ?: "-"
val jumlah = intent.getIntExtra(EXTRA_JUMLAH, 1)
```

- `getStringExtra` bisa menghasilkan `null` kalau datanya tidak dikirim, sehingga kita siapkan pengganti dengan `?:`.
- `getIntExtra` meminta nilai pengganti sebagai parameter kedua.

### Menghindari salah ketik nama

Kalau pengirim menulis `"jumlah"` dan penerima menulis `"jumlh"`, datanya tidak ditemukan dan **tidak ada pesan error**. Karena itu, kumpulkan namanya di dalam `companion object`, yaitu bagian class yang bisa dipakai tanpa membuat objeknya:

```kotlin
companion object {
    private const val EXTRA_MENU = "menu"
    private const val EXTRA_JUMLAH = "jumlah"

    fun buatIntent(context: Context, menu: String, jumlah: Int): Intent =
        Intent(context, PesananActivity::class.java).apply {
            putExtra(EXTRA_MENU, menu)
            putExtra(EXTRA_JUMLAH, jumlah)
        }
}
```

Pemanggilnya cukup menulis:

```kotlin
context.startActivity(PesananActivity.buatIntent(context, kopiSusu, 2))
```

Sekarang kompilator ikut memeriksa jumlah dan tipe datanya.

![HP menampilkan layar Pesanan dengan tulisan Kopi susu, jumlah 2, dan tombol Kembali](../assets/images/dasar-android/intent-pesanan.png){ width="270" }

Tombol **Kembali** memanggil `finish()`, yang menutup layar ini. `MainActivity` di bawahnya pun terlihat lagi. Jangan membuka `MainActivity` dengan `startActivity()` untuk kembali, karena layarnya akan bertumpuk.

!!! warning "Kirim data kecil saja"
    Extra cocok untuk teks pendek, angka, atau nomor pengenal. Untuk data besar seperti gambar, kirim alamat atau pengenalnya, lalu muat datanya di layar tujuan.

## Bagian 2: membuka aplikasi lain

Buat file `Aksi.kt` untuk mengumpulkan semua fungsi di bagian ini. Ada dua bentuk Kotlin yang mungkin baru bagimu:

- **Extension function**, seperti `fun Context.bukaTelepon(...)`, menambahkan fungsi ke class yang sudah ada. Hasilnya bisa dipanggil dengan `context.bukaTelepon(...)`, seolah-olah bawaan `Context`. Di dalam fungsinya, `this` adalah context tersebut.
- **`apply { }`** menjalankan beberapa pengaturan pada satu objek, lalu mengembalikan objek itu. Di dalam kurung kurawal, `putExtra(...)` berarti `intent.putExtra(...)`.

### Telepon

```kotlin
fun Context.bukaTelepon(nomor: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", nomor, null))
    bukaDenganAman(intent)
}
```

![HP menampilkan aplikasi telepon dengan nomor 0215550123 sudah terisi](../assets/images/dasar-android/intent-telepon.png){ width="270" }

Nomornya sudah terisi, tetapi **belum dipanggil**. Pengguna sendiri yang menekan tombol Call.

| Action | Yang terjadi | Izin |
|---|---|---|
| `ACTION_DIAL` | Membuka aplikasi telepon | Tidak perlu |
| `ACTION_CALL` | Langsung menelepon | Perlu `CALL_PHONE` |

Pilih `ACTION_DIAL` kecuali aplikasimu memang harus menelepon langsung. Pengguna tetap memegang kendali, dan kamu tidak perlu meminta izin.

### Email

```kotlin
fun Context.tulisEmail(alamat: String, subjek: String, isi: String) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = "mailto:".toUri()
        putExtra(Intent.EXTRA_EMAIL, arrayOf(alamat))
        putExtra(Intent.EXTRA_SUBJECT, subjek)
        putExtra(Intent.EXTRA_TEXT, isi)
    }
    bukaDenganAman(intent)
}
```

- `ACTION_SENDTO` bersama `mailto:` memastikan hanya aplikasi email yang dibuka.
- `EXTRA_EMAIL` harus berupa **array**, karena penerimanya boleh lebih dari satu.
- Email tidak terkirim sendiri. Pengguna masih bisa mengubahnya, lalu menekan kirim.

!!! note "Di emulator, Gmail meminta akun"
    Emulator baru belum memiliki akun email, sehingga yang terbuka adalah layar sambutan Gmail. Untuk melihat subjek dan isinya terisi, coba di HP yang sudah memiliki akun email.

### Situs web

```kotlin
fun Context.bukaSitus(url: String) {
    bukaDenganAman(Intent(Intent.ACTION_VIEW, url.toUri()))
}
```

`ACTION_VIEW` berarti "tampilkan ini". Alamatnya wajib lengkap dengan `https://`. Tanpa itu, Android tidak tahu bahwa yang dimaksud adalah alamat web.

### Membagikan teks

```kotlin
fun Context.bagikanTeks(teks: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, teks)
    }
    startActivity(Intent.createChooser(intent, null))
}
```

![HP menampilkan lembar berbagi berisi teks Coba Kopi Senja dan pilihan aplikasi](../assets/images/dasar-android/intent-bagikan.png){ width="270" }

`type` memberi tahu bahwa isinya teks biasa, sehingga Android menampilkan aplikasi yang bisa menerimanya. `createChooser` selalu menampilkan daftar pilihan, karena tujuan berbagi biasanya berbeda setiap kali.

### Ringkasan action

| Keinginan | Action | Data |
|---|---|---|
| Membuka telepon | `ACTION_DIAL` | `tel:` |
| Menulis email | `ACTION_SENDTO` | `mailto:` |
| Membuka situs | `ACTION_VIEW` | `https://` |
| Membuka peta | `ACTION_VIEW` | `geo:` |
| Membagikan teks | `ACTION_SEND` | Type `text/plain` |

## Kalau tidak ada aplikasi yang cocok

HP pengguna belum tentu punya aplikasi yang diminta. Kalau dibiarkan, aplikasi kita berhenti dengan pesan ini di Logcat:

```text
android.content.ActivityNotFoundException: No Activity found to handle Intent
```

Karena itu, semua fungsi tadi memanggil `bukaDenganAman`:

```kotlin
private fun Context.bukaDenganAman(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.aplikasi_tidak_ada, Toast.LENGTH_SHORT).show()
    }
}
```

`try` menjalankan kode yang mungkin gagal. Kalau terjadi kesalahan jenis `ActivityNotFoundException`, Kotlin melompat ke `catch`, dan aplikasi tidak berhenti.

**Toast** adalah pesan singkat yang muncul di bagian bawah layar, lalu hilang sendiri. Dengan begitu, pengguna tahu apa yang terjadi.

!!! tip "Mengapa tidak diperiksa dulu?"
    Contoh lama sering memakai `resolveActivity()` untuk memeriksa sebelum membuka. Sejak Android 11, aplikasi tidak bisa melihat semua aplikasi lain, sehingga hasilnya bisa "tidak ada" padahal ada. `try/catch` lebih sederhana dan tidak terkena masalah itu.

## Bagian 3: memasang tombolnya

Di `MainActivity.kt`, setiap tombol memanggil satu fungsi:

```kotlin
val context = LocalContext.current

TombolAksi(stringResource(R.string.telepon)) { context.bukaTelepon(NOMOR) }
TombolAksi(stringResource(R.string.situs)) { context.bukaSitus(SITUS) }
```

`TombolAksi` adalah fungsi buatan kita supaya bentuk tombolnya tidak ditulis berulang. Salin kode lengkapnya di bagian [Kode lengkap](#kode-lengkap), lalu periksa susunan tombolnya lewat [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi):

![Mode Split: kode layar Info Toko di kiri, lima tombol Kopi Senja di kanan](../assets/images/dasar-android/studio-toko.png)

Tombol di preview tidak membuka aplikasi lain. Klik **Run**, lalu coba setiap tombol di emulator atau HP.

## Intent dan keamanan

- **Jangan menitipkan data rahasia** seperti kata sandi di intent implisit. Kamu tidak tahu aplikasi mana yang akan menerimanya.
- **Pakai `exported="false"`** untuk layar yang tidak perlu dibuka aplikasi lain.
- **Periksa data yang masuk.** Kalau sebuah activity boleh dibuka aplikasi lain, isi extra-nya bisa apa saja.

## Masalah yang sering muncul

??? question "Unable to find explicit activity class ... have you declared this activity"
    Activity tujuan belum didaftarkan di `AndroidManifest.xml`. Tambahkan tag `<activity>`-nya.

??? question "Tombol situs menampilkan pesan tidak ada aplikasi, padahal ada browser"
    Alamatnya mungkin tidak lengkap. Tulis `https://example.com`, bukan `example.com`.

??? question "Data di layar tujuan kosong"
    Periksa nama extra dan tipenya. Data yang dikirim sebagai `Int` harus dibaca dengan `getIntExtra`, bukan `getStringExtra`.

??? question "Alamat penerima email kosong"
    `EXTRA_EMAIL` harus diisi `arrayOf(alamat)`, bukan teks biasa.

??? question "Unresolved reference 'toUri'"
    Tambahkan `import androidx.core.net.toUri`.

## Latihan

1. Tentukan jenis intent yang cocok, eksplisit atau implisit: (a) membuka layar Pengaturan di aplikasimu, (b) memutar video di aplikasi lain, (c) membuka detail pesanan.
2. Tambahkan tombol **Lihat peta** yang mencari "Monas, Jakarta".
3. Kirim catatan "Tanpa gula" ke `PesananActivity`, lalu tampilkan di sana.
4. Panggil `bukaSitus("tokotidakada://halo")` dari sebuah tombol. Apa yang terjadi?

??? success "Contoh jawaban nomor 1"
    (a) eksplisit, (b) implisit, (c) eksplisit.

??? success "Contoh jawaban nomor 2"
    Tambahkan di `Aksi.kt`:

    ```kotlin
    fun Context.bukaPeta(tempat: String) {
        val uri = "geo:0,0?q=${Uri.encode(tempat)}".toUri()
        bukaDenganAman(Intent(Intent.ACTION_VIEW, uri))
    }
    ```

    Lalu tambahkan tombolnya di `LayarToko`, dengan teks baru di `strings.xml`:

    ```kotlin
    TombolAksi(stringResource(R.string.peta)) { context.bukaPeta("Monas, Jakarta") }
    ```

    `Uri.encode` mengubah spasi dan koma menjadi bentuk yang aman untuk alamat.

??? success "Contoh jawaban nomor 3"
    Di `PesananActivity`, tambahkan nama extra dan parameternya:

    ```kotlin
    private const val EXTRA_CATATAN = "catatan"

    fun buatIntent(context: Context, menu: String, jumlah: Int, catatan: String): Intent =
        Intent(context, PesananActivity::class.java).apply {
            putExtra(EXTRA_MENU, menu)
            putExtra(EXTRA_JUMLAH, jumlah)
            putExtra(EXTRA_CATATAN, catatan)
        }
    ```

    Baca di `onCreate`:

    ```kotlin
    val catatan = intent.getStringExtra(EXTRA_CATATAN).orEmpty()
    ```

    Tambahkan parameter `catatan` pada `LayarPesanan`, lalu tampilkan dengan `Text(text = catatan)`. Di `MainActivity`, kirim nilainya:

    ```kotlin
    PesananActivity.buatIntent(context, kopiSusu, 2, "Tanpa gula")
    ```

??? success "Contoh jawaban nomor 4"
    Muncul Toast "Tidak ada aplikasi yang bisa membukanya", dan aplikasi tetap berjalan. Tanpa `try/catch`, aplikasinya akan berhenti.

## Ringkasan

- Intent adalah permintaan yang dikirim ke Android.
- Intent eksplisit menyebut class tujuan, sedangkan intent implisit menyebut tindakan.
- Data dikirim dengan `putExtra()` dan dibaca dari `intent`.
- `ACTION_DIAL`, `ACTION_SENDTO`, `ACTION_VIEW`, dan `ACTION_SEND` memakai kemampuan aplikasi lain tanpa izin khusus.
- Tangani `ActivityNotFoundException` supaya aplikasi tidak berhenti.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "info-toko/app/src/main/java/id/belajarandroid/toko/MainActivity.kt"
    ```

??? example "PesananActivity.kt"
    ```kotlin title="PesananActivity.kt"
    --8<-- "info-toko/app/src/main/java/id/belajarandroid/toko/PesananActivity.kt"
    ```

??? example "Aksi.kt"
    ```kotlin title="Aksi.kt"
    --8<-- "info-toko/app/src/main/java/id/belajarandroid/toko/Aksi.kt"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "info-toko/app/src/main/res/values/strings.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "info-toko/app/src/main/AndroidManifest.xml"
    ```

## Referensi

- [Intent dan intent filter](https://developer.android.com/guide/components/intents-filters)
- [Intent yang umum dipakai](https://developer.android.com/guide/components/intents-common)
- [Mengirim data ke aplikasi lain](https://developer.android.com/develop/ui/compose/sharing/send)
- [Visibilitas aplikasi lain](https://developer.android.com/training/package-visibility)
