# Widget Dasar dan View Binding

Tiket di [artikel sebelumnya](layout-xml.md) hanya bisa dilihat. Sekarang kita membuat layar yang bisa diisi: formulir pesan tiket dengan kolom teks, menu pilihan, tombol radio, dan sakelar.

Kita juga mengganti `findViewById` dengan **View Binding**, cara yang lebih aman untuk menghubungkan XML dengan Kotlin.

## Hasil akhir

| Isian diperiksa | Memilih kota | Pesanan dicatat |
|---|---|---|
| ![Formulir dengan pesan Nama wajib diisi dan Pilih kota tujuan](../assets/images/views/pesan-galat.png){ width="270" } | ![Menu kota tujuan terbuka dengan Surabaya terpilih](../assets/images/views/pesan-tujuan.png){ width="270" } | ![Pesan 3 tiket ke Surabaya untuk Ani dicatat di bawah layar](../assets/images/views/pesan-berhasil.png){ width="270" } |

Aplikasi ini hanya latihan. Tidak ada tiket yang benar-benar dipesan.

## 1. Mengapa View Binding?

`findViewById` punya dua kelemahan:

```kotlin
val tombol = findViewById<Button>(R.id.isianNama)
```

- Id-nya bisa milik **layout lain**. Hasilnya `null`, dan aplikasi crash.
- Jenisnya bisa **salah**, seperti di atas: `isianNama` adalah kolom teks, bukan tombol.

Compiler tidak memperingatkan keduanya. Kesalahannya baru terlihat saat aplikasi berjalan.

**View Binding** membuatkan satu class untuk setiap file layout, dengan satu properti untuk setiap View yang punya id. Salah ketik langsung menjadi error di editor.

| | `findViewById` | View Binding |
|---|---|---|
| Id salah | Crash saat berjalan | Error saat menulis |
| Jenis salah | Crash saat berjalan | Tidak mungkin terjadi |
| Menulisnya | Satu baris per View | Satu baris untuk semua |

## 2. Menyiapkan proyek

Salin proyek Tiket Kereta. Nyalakan View Binding:

```kotlin title="app/build.gradle.kts"
--8<-- "tiket-kereta-pesan/app/build.gradle.kts:32:34"
```

Tambahkan juga dua library `lifecycle` untuk ViewModel, seperti di [Kode lengkap](#kode-lengkap), lalu klik **Sync Now**.

Nama class-nya mengikuti nama file:

| File layout | Class |
|---|---|
| `activity_pesan.xml` | `ActivityPesanBinding` |
| `isi_tiket.xml` | `IsiTiketBinding` |

Letak file di proyek ini:

![Panel Android menampilkan tiga file Kotlin dan activity_pesan.xml](../assets/images/views/studio-pesan-file.png)

## 3. Menyusun formulir

Layarnya adalah `ScrollView` berisi satu `LinearLayout` tegak. Setiap widget disusun ke bawah:

![activity_pesan.xml di mode Split, dengan formulir di sebelah kanan](../assets/images/views/studio-pesan.png)

!!! note "Tanda merah di editor"
    Editor menandai menu kota dengan "No speakable text present", artinya tidak ada teks untuk pembaca layar. Ini bukan error kode, dan aplikasinya tetap bisa di-build. Labelnya ada di `TextInputLayout` yang membungkusnya, dan saat aplikasi berjalan "Kota tujuan" ikut terbaca.

### Kolom teks

```xml title="res/layout/activity_pesan.xml"
--8<-- "tiket-kereta-pesan/app/src/main/res/layout/activity_pesan.xml:21:36"
```

Ada dua lapis:

- **`TextInputLayout`** adalah bingkainya: label yang naik saat diisi, dan pesan kesalahan.
- **`TextInputEditText`** adalah tempat mengetiknya.

`inputType` menentukan keyboard. `textPersonName|textCapWords` berarti nama orang, dengan huruf besar di awal kata. Yang lain, misalnya `number`, `phone`, `textEmailAddress`, dan `textPassword`.

`errorEnabled="true"` menyediakan tempat untuk pesan kesalahan sejak awal, supaya isi di bawahnya tidak melompat saat pesannya muncul.

### Menu pilihan

```xml title="res/layout/activity_pesan.xml"
--8<-- "tiket-kereta-pesan/app/src/main/res/layout/activity_pesan.xml:38:54"
```

`inputType="none"` membuat pengguna hanya bisa memilih, tidak mengetik. Isinya diambil dari daftar di `strings.xml`:

```xml title="res/values/strings.xml"
--8<-- "tiket-kereta-pesan/app/src/main/res/values/strings.xml:21:26"
```

Untuk apa `saveEnabled="false"`? Jawabannya ada di [bagian 6](#6-bug-yang-kami-temukan-daftar-kota-menghilang).

### Tombol radio

```xml title="res/layout/activity_pesan.xml"
--8<-- "tiket-kereta-pesan/app/src/main/res/layout/activity_pesan.xml:62:86"
```

`RadioGroup` memastikan hanya satu yang terpilih. `checkedButton` adalah pilihan awalnya.

### Sakelar dan tombol

```xml title="res/layout/activity_pesan.xml"
--8<-- "tiket-kereta-pesan/app/src/main/res/layout/activity_pesan.xml:129:134"
```

`MaterialSwitch` untuk pilihan ya atau tidak yang langsung berlaku. Tombol tambah dan kurang adalah `MaterialButton` bergaya ikon. Keduanya punya `contentDescription`, supaya pembaca layar bisa menyebutkan gunanya.

## 4. Data dan ViewModel

Hitungannya ditulis terpisah dari layar, sama seperti di Compose:

```kotlin title="Pesanan.kt"
--8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/Pesanan.kt:6:27"
```

ViewModel menyimpan pesanan di `SavedStateHandle`, sehingga tidak hilang saat HP diputar atau aplikasi dimatikan sistem:

```kotlin title="PesanViewModel.kt"
--8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/PesanViewModel.kt:7:29"
```

`coerceAtMost` dan `coerceAtLeast` menjaga jumlah tiket di antara 1 dan 4.

ViewModel ini **tidak tahu** apakah layarnya memakai XML atau Compose. Kalau suatu hari layarnya dipindahkan ke Compose, file ini tidak perlu diubah.

## 5. Menghubungkan semuanya

### Memasang layout

```kotlin title="PesanActivity.kt"
--8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/PesanActivity.kt:19:37"
```

- **`inflate`** mengubah XML menjadi objek View.
- **`binding.root`** adalah View paling luar, di sini `ScrollView`.
- **`repeatOnLifecycle(STARTED)`** membaca data hanya saat layar terlihat. Di Compose, tugas ini dikerjakan `collectAsStateWithLifecycle()`.

### Dua arah

Data mengalir ke dua arah, dan masing-masing punya satu fungsi:

```mermaid
flowchart LR
    A[Layar] -->|pasangPendengar| B[ViewModel]
    B -->|tampilkan| A
```

Dari layar ke ViewModel:

```kotlin title="PesanActivity.kt"
--8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/PesanActivity.kt:39:62"
```

**Pendengar** (*listener*) adalah fungsi yang dipanggil saat sesuatu terjadi:

| Widget | Pendengar |
|---|---|
| Tombol | `setOnClickListener` |
| Kolom teks | `doAfterTextChanged` |
| Tombol radio, sakelar | `setOnCheckedChangeListener` |

`with(binding)` membuat kita cukup menulis `isianNama`, bukan `binding.isianNama`.

Dari ViewModel ke layar:

```kotlin title="PesanActivity.kt"
--8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/PesanActivity.kt:64:70"
```

Di sinilah bedanya dengan Compose. Setiap View yang perlu berubah harus **disebut satu per satu**. Kalau `tombolKurang.isEnabled` terlupa, tombolnya tetap menyala, dan compiler tidak akan mengingatkan.

!!! warning "Jangan menulis balik ke kolom teks"
    `tampilkan()` sengaja tidak mengisi `isianNama`. Kalau setiap ketikan ditulis balik ke kolomnya, kursornya melompat ke depan dan huruf bisa hilang. Kolom teks menyimpan isinya sendiri saat HP diputar, asalkan punya id.

### Memeriksa isian

```kotlin title="PesanActivity.kt"
--8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/PesanActivity.kt:72:84"
```

Pesan kesalahan hanya muncul setelah **Pesan** ditekan, dan hilang begitu kolomnya diisi. Memarahi pengguna yang belum selesai mengetik itu mengganggu.

## 6. Bug yang kami temukan: daftar kota menghilang

Versi pertama tampak lancar: pilih Surabaya, dan totalnya benar. Setelah aplikasinya dimatikan sistem, dibuka lagi, lalu HP diputar, Surabaya masih terpilih. Namun, saat menunya dibuka, isinya **hanya Surabaya**. Tiga kota lain hilang, sehingga pilihannya tidak bisa diganti.

Penyebabnya, menu ini turunan dari kolom pencarian otomatis. Saat teksnya dikembalikan, ia mengira pengguna mengetik "Surabaya", lalu menyaring daftarnya.

Perbaikannya dua langkah:

1. `android:saveEnabled="false"` di XML, supaya menu tidak mengembalikan teksnya sendiri.
2. Isi teksnya dari ViewModel dengan `setText(teks, false)`. Nilai `false` berarti "jangan menyaring".

```kotlin title="PesanActivity.kt"
--8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/PesanActivity.kt:28:29"
```

Bug seperti ini tidak terlihat dalam pemakaian biasa. Karena itu, setelah memutar HP, jangan hanya **melihat** layarnya. Coba juga **memakainya**.

## 7. Keyboard yang menutupi kolom

```kotlin title="PesanActivity.kt"
--8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/PesanActivity.kt:86:97"
```

`Type.ime()` adalah tinggi keyboard. Dengan menambahkannya ke jarak bawah, area gulirnya mengecil saat keyboard terbuka, sehingga tombol **Pesan** tetap bisa dicapai.

Saat HP mendatar, keyboard Android bisa menampilkan kolom teks satu layar penuh. Itu perilaku bawaan untuk Views, bukan kesalahan aplikasimu.

## 8. Test

```kotlin title="PesananTest.kt"
--8<-- "tiket-kereta-pesan/app/src/test/java/id/belajarandroid/tiket/PesananTest.kt:7:26"
```

Karena hitungannya tidak menyentuh View, test-nya berjalan di komputer tanpa emulator. Klik ikon ▷ di samping `class PesananTest`.

## Masalah yang sering muncul

??? failure "Unresolved reference 'ActivityPesanBinding'"
    Pastikan `viewBinding = true` sudah ditulis dan proyeknya di-sync. Kalau tetap merah, pilih **Build > Make Project**. Periksa juga nama file layout-nya.

??? failure "Tombol tidak bereaksi"
    Pastikan yang dipakai `setContentView(binding.root)`, bukan `setContentView(R.layout.activity_pesan)`. Kalau yang kedua, layar yang tampil berbeda dari layar yang diberi pendengar.

??? failure "lateinit property binding has not been initialized"
    `binding` dipakai sebelum `inflate`. Pindahkan pemakaiannya ke bawah.

??? failure "Isi kolom hilang saat HP diputar"
    View tanpa `android:id` tidak bisa menyimpan isinya. Beri id.

## Latihan

1. Tambahkan kota **Malang** ke menu.
2. Tolak nama yang lebih pendek dari 3 huruf dengan pesan "Nama terlalu pendek".
3. Tambahkan `CheckBox` "Saya setuju dengan ketentuan". Tombol **Pesan** hanya aktif kalau dicentang.

??? tip "Petunjuk"
    1. Cukup satu baris `<item>` di `strings.xml`.
    2. Ubah pemeriksaan di `pesan()`. Pakai `pesanan.nama.trim().length`.
    3. Tambahkan `setuju: Boolean = false` di `Pesanan`, pendengarnya di `pasangPendengar()`, dan `tombolPesan.isEnabled = pesanan.setuju` di `tampilkan()`.

## Ringkasan

- View Binding mengubah kesalahan id dari crash menjadi error di editor.
- `TextInputLayout` untuk bingkai dan pesan kesalahan, isinya di dalam.
- Satu fungsi untuk mendengar, satu fungsi untuk menampilkan.
- ViewModel sama persis, baik untuk XML maupun Compose.
- Setelah HP diputar, coba lagi setiap widget, bukan hanya melihatnya.

## Kode lengkap

??? example "PesanActivity.kt"
    ```kotlin title="PesanActivity.kt"
    --8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/PesanActivity.kt"
    ```

??? example "PesanViewModel.kt"
    ```kotlin title="PesanViewModel.kt"
    --8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/PesanViewModel.kt"
    ```

??? example "Pesanan.kt"
    ```kotlin title="Pesanan.kt"
    --8<-- "tiket-kereta-pesan/app/src/main/java/id/belajarandroid/tiket/Pesanan.kt"
    ```

??? example "PesananTest.kt"
    ```kotlin title="PesananTest.kt"
    --8<-- "tiket-kereta-pesan/app/src/test/java/id/belajarandroid/tiket/PesananTest.kt"
    ```

??? example "activity_pesan.xml"
    ```xml title="res/layout/activity_pesan.xml"
    --8<-- "tiket-kereta-pesan/app/src/main/res/layout/activity_pesan.xml"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "tiket-kereta-pesan/app/src/main/res/values/strings.xml"
    ```

??? example "ic_tambah.xml dan ic_kurang.xml"
    ```xml title="res/drawable/ic_tambah.xml"
    --8<-- "tiket-kereta-pesan/app/src/main/res/drawable/ic_tambah.xml"
    ```

    ```xml title="res/drawable/ic_kurang.xml"
    --8<-- "tiket-kereta-pesan/app/src/main/res/drawable/ic_kurang.xml"
    ```

??? example "themes.xml"
    ```xml title="res/values/themes.xml"
    --8<-- "tiket-kereta-pesan/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "tiket-kereta-pesan/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "tiket-kereta-pesan/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "tiket-kereta-pesan/gradle/libs.versions.toml"
    ```

## Referensi

- [View Binding](https://developer.android.com/topic/libraries/view-binding)
- [Komponen Material untuk Views](https://github.com/material-components/material-components-android/tree/master/docs/components)
- [Kolom teks](https://developer.android.com/develop/ui/views/touch-and-input/keyboard-input/style)
- [Menyimpan state di ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-savedstate)
