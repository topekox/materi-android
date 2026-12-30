# Manifest dan Resources

Aplikasi tidak hanya terdiri dari kode. Android perlu tahu nama, ikon, dan layar pertama aplikasi. Teks, warna, dan gambar juga perlu disimpan di tempat yang rapi.

Di artikel ini kita mempelajari keduanya: **manifest** sebagai kartu identitas aplikasi, dan **resources** sebagai tempat bahan-bahannya. Sambil belajar, kita membuat aplikasi kecil bernama **Kartu Profil**.

Setelah membacanya, kamu bisa:

- membaca isi `AndroidManifest.xml` baris demi baris
- mengganti nama aplikasi
- menyimpan teks, warna, ukuran, dan gambar sebagai resource
- memakai resource di Jetpack Compose
- menyiapkan warna berbeda untuk mode gelap

!!! info "Sebelum mulai"
    Baca dulu [Struktur Proyek dan Gradle](struktur-proyek-dan-gradle.md). Beberapa bagian Compose, seperti `Column` dan `Modifier`, cukup disalin dulu. Penjelasan lengkapnya ada di bab [Jetpack Compose](../compose/index.md).

## Hasil akhir

=== "Mode terang"

    ![Kartu profil dengan ikon dan sapaan hijau tua di latar terang](../assets/images/dasar-android/kartu-profil-terang.png){ width="270" }

=== "Mode gelap"

    ![Kartu profil dengan ikon dan sapaan hijau muda di latar gelap](../assets/images/dasar-android/kartu-profil-gelap.png){ width="270" }

Nama, sapaan, warna, ukuran, dan gambarnya semua berasal dari resources.

## Menyiapkan proyek

Buat proyek baru seperti di [Halo Android](../persiapan/proyek-halo-android.md), dengan isian berikut:

| Kolom | Isi |
|---|---|
| Template | Empty Activity |
| Name | `Kartu Profil` |
| Package name | `id.belajarandroid.profil` |
| Minimum SDK | API 24 |

Tunggu sampai Gradle sync selesai. Kalau nama package-mu berbeda, sesuaikan baris `package` dan `import` pada contoh kode.

## Mengenal XML

Manifest dan sebagian besar resources ditulis dengan **XML**, format teks untuk menyimpan data. Aturan dasarnya sedikit:

```xml
<string name="nama">Budi Santoso</string>
```

| Bagian | Nama | Artinya |
|---|---|---|
| `<string>` | Tag pembuka | Jenis datanya |
| `name="nama"` | Atribut | Keterangan tambahan, nilainya selalu di dalam tanda kutip |
| `Budi Santoso` | Isi | Datanya |
| `</string>` | Tag penutup | Akhir data, ditandai garis miring |

Tag tanpa isi bisa ditutup langsung dengan `/>`, misalnya `<action android:name="..." />`. Komentar ditulis di antara `<!--` dan `-->`.

## AndroidManifest.xml

Buka `app` → `manifests` → `AndroidManifest.xml`. Setiap aplikasi Android wajib memilikinya. Sistem membaca file ini untuk mengenal aplikasi sebelum menjalankan kodenya.

Isinya bertingkat:

```mermaid
flowchart TD
    A[manifest] --> B[application]
    B --> C[activity]
    C --> D[intent-filter]
```

### Tag application

Tag ini berisi pengaturan untuk seluruh aplikasi:

```xml
<application
    android:allowBackup="true"
    android:dataExtractionRules="@xml/data_extraction_rules"
    android:fullBackupContent="@xml/backup_rules"
    android:icon="@mipmap/ic_launcher"
    android:label="@string/app_name"
    android:roundIcon="@mipmap/ic_launcher_round"
    android:supportsRtl="true"
    android:theme="@style/Theme.KartuProfil">
```

| Atribut | Artinya |
|---|---|
| `allowBackup` | Data aplikasi boleh ikut dicadangkan |
| `dataExtractionRules`, `fullBackupContent` | Aturan data mana yang dicadangkan |
| `icon`, `roundIcon` | Ikon aplikasi, biasa dan bulat |
| `label` | Nama aplikasi yang dilihat pengguna |
| `supportsRtl` | Mendukung bahasa yang ditulis dari kanan ke kiri, seperti Arab |
| `theme` | Tema dasar jendela aplikasi |

Nilai yang diawali `@` menunjuk ke resource. Misalnya, `@string/app_name` berarti "ambil teks bernama `app_name`".

### Tag activity

**Activity** adalah satu layar atau jendela aplikasi. Setiap activity harus didaftarkan:

```xml
<activity
    android:name=".MainActivity"
    android:exported="true"
    android:label="@string/app_name"
    android:theme="@style/Theme.KartuProfil"
    android:windowSoftInputMode="adjustResize">
```

| Atribut | Artinya |
|---|---|
| `name` | Nama class. Titik di depan berarti "di dalam `namespace` aplikasi ini", jadi lengkapnya `id.belajarandroid.profil.MainActivity` |
| `exported` | Apakah aplikasi lain boleh membuka activity ini |
| `windowSoftInputMode` | Yang terjadi saat keyboard muncul. `adjustResize` menyesuaikan ukuran layar |

`exported` harus `true` untuk layar utama, karena layar itu dibuka oleh aplikasi lain, yaitu layar beranda HP.

!!! warning "Jangan membuka semua activity untuk aplikasi lain"
    Activity dengan nilai `true` bisa dibuka aplikasi lain di HP yang sama. Untuk layar yang hanya dipakai di dalam aplikasimu, pilih `false`.

### Tag intent-filter

Bagian ini menjadikan `MainActivity` sebagai pintu masuk:

```xml
<intent-filter>
    <action android:name="android.intent.action.MAIN" />

    <category android:name="android.intent.category.LAUNCHER" />
</intent-filter>
```

- `MAIN` berarti activity ini adalah titik awal aplikasi.
- `LAUNCHER` berarti ikonnya ditampilkan di daftar aplikasi.

Tanpa bagian ini, aplikasi tetap bisa dipasang, tetapi ikonnya tidak muncul. Intent dibahas lebih lanjut di artikel tersendiri.

### Izin aplikasi

Manifest juga tempat menyatakan izin yang dibutuhkan. Contohnya, aplikasi yang mengakses internet menulis baris ini di atas `<application>`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

Kartu Profil tidak membutuhkannya, jadi jangan ditambahkan. Mintalah izin hanya kalau memang dipakai.

### Mengapa versi aplikasi tidak ada di sini?

`versionCode`, `minSdk`, dan `applicationId` ditulis di file Gradle. Saat build, Gradle menggabungkannya dengan manifest milikmu dan manifest dari library. Hasilnya disebut **merged manifest**, dan itulah yang masuk ke APK.

Untuk melihatnya, buka `AndroidManifest.xml`, lalu pilih tab **Merged Manifest** di bagian bawah editor. Jangan heran kalau isinya lebih banyak daripada yang kamu tulis.

## Apa itu resources?

Resources adalah semua bahan selain kode, dan disimpan di folder `res`. Bandingkan dua cara ini:

```kotlin
Text(text = "Calon pengembang Android")               // ditulis langsung
Text(text = stringResource(R.string.pekerjaan))       // dari resource
```

Cara pertama berfungsi, tetapi cara kedua punya kelebihan:

- Satu teks bisa dipakai di banyak tempat dan diganti sekali saja.
- Teks bisa diterjemahkan tanpa mengubah kode.
- Android bisa memilih versi yang cocok, misalnya warna untuk mode gelap.

### Class R

Setiap resource mendapat nama di dalam class bernama `R`, yang dibuat otomatis saat build. Polanya selalu sama:

| Resource | Di kode Kotlin | Di XML |
|---|---|---|
| Teks `nama` | `R.string.nama` | `@string/nama` |
| Warna `aksen` | `R.color.aksen` | `@color/aksen` |
| Ukuran `jarak` | `R.dimen.jarak` | `@dimen/jarak` |
| Gambar `ic_profil.xml` | `R.drawable.ic_profil` | `@drawable/ic_profil` |

`R.string.nama` sebenarnya hanya sebuah nomor pengenal, bukan teksnya. Karena itu, kita memerlukan fungsi seperti `stringResource()` untuk mengambil isinya.

### Aturan penamaan

Nama **file** resource hanya boleh memakai huruf kecil `a-z`, angka, dan garis bawah, dan sebaiknya diawali huruf:

| Benar | Salah |
|---|---|
| `ic_profil.xml` | `Ic-Profil.xml` |
| `foto_1.png` | `foto 1.png` |

Pakai gaya yang sama untuk nama di dalam file, misalnya `nama_kota`.

## Teks: strings.xml

Buka `res` → `values` → `strings.xml`, lalu isi seperti ini:

```xml title="res/values/strings.xml"
--8<-- "kartu-profil/app/src/main/res/values/strings.xml"
```

Letaknya di panel **Android** sebelah kiri. Klik dua kali nama filenya untuk membukanya:

![Panel Android dengan folder res, values, dan file strings.xml yang terbuka di editor](../assets/images/dasar-android/studio-profil-file.png)

`app_name` adalah nama aplikasi. Ubah isinya kalau ingin mengganti nama yang tampil di bawah ikon.

### Teks dengan bagian yang berubah

Perhatikan `sapaan`. Bagian `%1$s` adalah tempat kosong yang diisi dari kode:

| Bagian | Artinya |
|---|---|
| `%1` | Nilai pertama |
| `$s` | Berupa teks (*string*). Untuk bilangan bulat, pakai `$d` |

```kotlin
stringResource(R.string.sapaan, "Budi")   // Halo, saya Budi!
```

Cara ini lebih baik daripada menyambung teks dengan `+`, karena susunan kata tiap bahasa bisa berbeda.

### Karakter khusus

Beberapa karakter punya arti khusus di dalam file teks:

| Yang diinginkan | Yang ditulis |
|---|---|
| `'` | `\'` |
| `"` | `\"` |
| `&` | `&amp;` |
| `<` | `&lt;` |
| Baris baru | `\n` |

Contohnya, teks "Jum'at & Sabtu" ditulis `Jum\'at &amp; Sabtu`.

## Warna: colors.xml

Buka `res` → `values` → `colors.xml`, lalu ganti isinya:

```xml title="res/values/colors.xml"
--8<-- "kartu-profil/app/src/main/res/values/colors.xml"
```

Kode warnanya terdiri dari empat pasang karakter, `#AARRGGBB`:

| Bagian | Artinya | Pada `#FF1B5E20` |
|---|---|---|
| `AA` | Kepekatan (*alpha*) | `FF`, tidak tembus pandang |
| `RR` | Merah | `1B`, sedikit |
| `GG` | Hijau | `5E`, paling banyak |
| `BB` | Biru | `20`, sedikit |

Setiap pasang bernilai dari `00` (tidak ada) sampai `FF` (penuh).

!!! note "Warna dari template"
    Template menyediakan warna seperti `purple_200` di file ini. Warna itu tidak dipakai di proyek kita, jadi aman dihapus.

## Ukuran: dimens.xml

File ini belum ada. Klik kanan folder `values`, pilih **New → Values Resource File**, isi nama `dimens`, lalu klik **OK**. Isinya:

```xml title="res/values/dimens.xml"
--8<-- "kartu-profil/app/src/main/res/values/dimens.xml"
```

`dp` adalah satuan ukuran yang menyesuaikan kerapatan layar. Dengan `dp`, sebuah gambar tampil dengan ukuran fisik yang kira-kira sama di berbagai HP. Untuk ukuran huruf, satuannya `sp`, yang juga mengikuti pengaturan ukuran huruf pengguna.

!!! tip "Tidak semua ukuran perlu disimpan di sini"
    Di Compose, ukuran sering ditulis langsung, misalnya `24.dp`. Pakai `dimens.xml` untuk ukuran yang dipakai berulang atau berbeda menurut ukuran layar.

## Gambar: drawable

Folder `drawable` menyimpan gambar. Ada dua jenis utama:

| Jenis | Contoh | Cocok untuk |
|---|---|---|
| **Vektor** | File `.xml` | Ikon dan bentuk sederhana. Tetap tajam di semua ukuran |
| **Bitmap** | `.png`, `.jpg`, `.webp` | Foto |

Kita membuat ikon vektor sederhana. Klik kanan `drawable`, pilih **New → Drawable Resource File**, isi nama `ic_profil`, klik **OK**, lalu ganti isinya:

```xml title="res/drawable/ic_profil.xml"
--8<-- "kartu-profil/app/src/main/res/drawable/ic_profil.xml"
```

- `width` dan `height` adalah ukuran bawaan gambar.
- `viewportWidth` dan `viewportHeight` adalah ukuran kanvas untuk menggambar, di sini 24 x 24.
- `pathData` berisi perintah menggambar. Kamu tidak perlu menghafalnya, karena biasanya dibuat oleh aplikasi desain.
- `fillColor` mengambil warna `aksen` yang tadi kita buat. Jadi, resource boleh memakai resource lain.

!!! tip "Mengambil ikon siap pakai"
    Android Studio punya kumpulan ikon Material. Klik kanan `drawable`, lalu pilih **New → Vector Asset**. Untuk foto, salin filenya ke folder `drawable` dan pastikan namanya mengikuti aturan. Pakai hanya gambar yang memang boleh kamu gunakan.

### Drawable dan mipmap

Folder `mipmap` khusus untuk ikon aplikasi. Ada beberapa folder dengan akhiran seperti `hdpi` dan `xxhdpi`, masing-masing untuk kerapatan layar yang berbeda. Untuk mengganti ikon aplikasi, klik kanan `res`, lalu pilih **New → Image Asset**. Android Studio membuat semua ukurannya untukmu. Langkah lengkapnya ada di [Mengganti Ikon Aplikasi](mengganti-ikon-aplikasi.md).

## Memakai resource di Compose

Setiap jenis resource punya fungsi sendiri:

| Fungsi | Hasil | Contoh |
|---|---|---|
| `stringResource()` | Teks | `stringResource(R.string.nama)` |
| `colorResource()` | Warna | `colorResource(R.color.aksen)` |
| `dimensionResource()` | Ukuran | `dimensionResource(R.dimen.jarak)` |
| `painterResource()` | Gambar | `painterResource(R.drawable.ic_profil)` |

Sekarang buka `MainActivity.kt` dan ganti isinya dengan kode di bagian [Kode lengkap](#kode-lengkap). Bagian utamanya:

```kotlin
@Composable
fun KartuProfil(modifier: Modifier = Modifier) {
    val nama = stringResource(R.string.nama)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.jarak)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.ic_profil),
            contentDescription = stringResource(R.string.foto_profil),
            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_foto))
        )
        Text(
            text = stringResource(R.string.sapaan, nama),
            color = colorResource(R.color.aksen),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(text = stringResource(R.string.pekerjaan))
    }
}
```

- `Column` menyusun isinya dari atas ke bawah.
- `Image` menampilkan gambar. `contentDescription` dibacakan oleh pembaca layar untuk pengguna tunanetra.
- `stringResource(R.string.sapaan, nama)` mengisi `%1$s` dengan nama.

!!! warning "Hanya di dalam fungsi @Composable"
    Keempat fungsi itu hanya bisa dipanggil dari fungsi bertanda `@Composable`.

### Melihat desainnya

Pilih [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi) di kanan atas editor. Kode tampil di kiri, dan kartunya di kanan:

![Mode Split: kode KartuProfil di kiri, kartu Budi Santoso berwarna hijau di kanan](../assets/images/dasar-android/studio-profil.png)

Perhatikan dua hal di sisi kode:

- Android Studio menampilkan **isi** resource, misalnya `stringResource("Budi Santoso")`, padahal yang tertulis di file adalah `stringResource(R.string.nama)`. Klik teksnya untuk melihat kode aslinya.
- Ikon kecil di sebelah nomor baris menunjukkan gambar dan warna yang dipakai baris itu.

Coba ubah warna `aksen` di `colors.xml`, lalu lihat preview-nya. Setelah tampilannya sesuai, jalankan aplikasinya. Hasilnya sama dengan gambar mode terang di awal artikel.

## Resource untuk mode gelap

Hijau tua sulit dibaca di latar gelap. Kita sediakan warna lain **tanpa mengubah kode Kotlin**.

1. Klik kanan `values`, lalu pilih **New → Values Resource File**.
2. Isi **File name** dengan `colors`.
3. Isi **Directory name** dengan `values-night`.
4. Klik **OK**, lalu ganti isinya:

    ```xml title="res/values-night/colors.xml"
    --8<-- "kartu-profil/app/src/main/res/values-night/colors.xml"
    ```

Nama resource-nya harus sama persis, yaitu `aksen`. Jalankan lagi, lalu nyalakan tema gelap di emulator lewat **Settings → Display**. Ikon dan sapaannya menjadi hijau muda.

### Cara Android memilih

Akhiran seperti `-night` disebut **qualifier**. Android mencari folder yang cocok dengan keadaan HP. Kalau tidak ada, folder bawaan tanpa akhiran yang dipakai.

| Folder | Dipakai saat |
|---|---|
| `values` | Bawaan |
| `values-night` | Mode gelap |
| `values-en` | Bahasa HP adalah Inggris |
| `drawable-xxhdpi` | Layar dengan kerapatan sangat tinggi |

!!! warning "Selalu sediakan versi bawaan"
    Kalau sebuah resource hanya ada di folder berakhiran, aplikasi bisa berhenti mendadak di HP yang tidak cocok dengan akhiran itu.

Di artikel berikutnya, cara yang sama kita pakai untuk mendukung lebih dari satu bahasa.

## Folder resource lainnya

| Folder | Isinya |
|---|---|
| `values/themes.xml` | Tema dasar jendela aplikasi |
| `xml` | File pengaturan, misalnya aturan pencadangan |
| `raw` | File apa adanya, misalnya suara. Buat sendiri kalau perlu |

Tema untuk tampilan Compose tidak ada di `themes.xml`, melainkan di folder kode `ui/theme`.

## Masalah yang sering muncul

??? question "Unresolved reference 'kerja'"
    Nama setelah `R.string.` tidak ada di `strings.xml`. Periksa ejaannya. Kalau yang merah adalah `R` itu sendiri, biasanya ada resource yang salah, sehingga class `R` gagal dibuat. Periksa juga apakah baris `import` memakai `R` milik aplikasi lain, seperti `android.R`.

??? question "'F' is not a valid file-based resource name character"
    Nama file resource memuat huruf besar atau karakter yang tidak diizinkan. Ganti dengan huruf kecil, angka, dan garis bawah.

??? question "Invalid unicode escape sequence in string"
    Ada tanda petik tunggal yang belum diawali garis miring terbalik. Tulis `Jum\'at`, bukan `Jum'at`.

??? question "The entity name must immediately follow the '&'"
    Karakter `&` harus ditulis `&amp;`.

??? question "Found item String/nama more than one time"
    Ada dua resource bernama sama di folder yang sama. Hapus atau ganti nama salah satunya.

??? question "android:exported needs to be explicitly specified"
    Activity yang memiliki `intent-filter` wajib menuliskan `android:exported`. Tambahkan `android:exported="true"` untuk layar utama.

??? question "Warna tidak berubah di mode gelap"
    Pastikan nama foldernya `values-night` dan nama warnanya sama. Pastikan juga kodenya memakai `colorResource()`, bukan warna yang ditulis langsung.

## Latihan

1. Ganti nama aplikasi menjadi "Profilku", dan ganti nama di kartu dengan namamu.
2. Tambahkan baris "Tinggal di Bandung". Nama kotanya harus disimpan sebagai resource terpisah.
3. Tambahkan moto berisi teks `Belajar tiap Jum'at & Sabtu`.
4. Ganti warna aksen menjadi biru, baik untuk mode terang maupun gelap.

??? success "Contoh jawaban nomor 1"
    Di `strings.xml`:

    ```xml
    <string name="app_name">Profilku</string>
    <string name="nama">Namamu</string>
    ```

??? success "Contoh jawaban nomor 2"
    Di `strings.xml`:

    ```xml
    <string name="kota">Tinggal di %1$s</string>
    <string name="nama_kota">Bandung</string>
    ```

    Di dalam `Column` pada `MainActivity.kt`:

    ```kotlin
    Text(text = stringResource(R.string.kota, stringResource(R.string.nama_kota)))
    ```

??? success "Contoh jawaban nomor 3"
    ```xml
    <string name="motto">Belajar tiap Jum\'at &amp; Sabtu</string>
    ```

    ```kotlin
    Text(text = stringResource(R.string.motto))
    ```

??? success "Contoh jawaban nomor 4"
    Di `values/colors.xml`:

    ```xml
    <color name="aksen">#FF0D47A1</color>
    ```

    Di `values-night/colors.xml`:

    ```xml
    <color name="aksen">#FF90CAF9</color>
    ```

    Kode Kotlin tidak perlu diubah.

## Ringkasan

- Manifest memperkenalkan aplikasi ke Android: nama, ikon, activity, dan izin.
- `intent-filter` dengan `MAIN` dan `LAUNCHER` menandai layar yang dibuka dari ikon aplikasi.
- Resources disimpan di `res` dan dipanggil lewat class `R`, atau dengan `@` di XML.
- Compose mengambilnya dengan `stringResource()`, `colorResource()`, `dimensionResource()`, dan `painterResource()`.
- Folder berakhiran seperti `values-night` menyediakan versi lain tanpa mengubah kode.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "kartu-profil/app/src/main/java/id/belajarandroid/profil/MainActivity.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kartu-profil/app/src/main/AndroidManifest.xml"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "kartu-profil/app/src/main/res/values/strings.xml"
    ```

??? example "colors.xml"
    ```xml title="res/values/colors.xml"
    --8<-- "kartu-profil/app/src/main/res/values/colors.xml"
    ```

??? example "colors.xml (mode gelap)"
    ```xml title="res/values-night/colors.xml"
    --8<-- "kartu-profil/app/src/main/res/values-night/colors.xml"
    ```

??? example "dimens.xml"
    ```xml title="res/values/dimens.xml"
    --8<-- "kartu-profil/app/src/main/res/values/dimens.xml"
    ```

??? example "ic_profil.xml"
    ```xml title="res/drawable/ic_profil.xml"
    --8<-- "kartu-profil/app/src/main/res/drawable/ic_profil.xml"
    ```

## Referensi

- [Pengenalan manifest](https://developer.android.com/guide/topics/manifest/manifest-intro)
- [Penggabungan manifest](https://developer.android.com/build/manage-manifests)
- [Menyediakan resources](https://developer.android.com/guide/topics/resources/providing-resources)
- [String resources](https://developer.android.com/guide/topics/resources/string-resource)
- [Resources di Compose](https://developer.android.com/develop/ui/compose/resources)
- [Membuat ikon aplikasi](https://developer.android.com/studio/write/create-app-icons)
