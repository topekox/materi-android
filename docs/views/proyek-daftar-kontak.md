# Proyek Mini: Daftar Kontak

Proyek ini menggabungkan materi Bab 9 menjadi buku alamat kecil: daftar yang bisa dicari, halaman detail, dan formulir untuk menambah atau mengubah kontak. Semuanya memakai Views dan XML, tanpa Compose.

=== "Daftar"

    ![Daftar berisi Ani Lestari, Budi, dan Citra Dewi dengan tombol tambah di kanan bawah](../assets/images/views/kontak-daftar.png){ width="270" }

=== "Detail"

    ![Detail Ani Lestari dengan tombol Telepon dan Email](../assets/images/views/kontak-detail.png){ width="270" }

=== "Mencari"

    ![Pencarian 00000002 hanya menampilkan Budi](../assets/images/views/kontak-cari.png){ width="270" }

=== "Isian salah"

    ![Formulir kosong dengan pesan Nama wajib diisi dan Isi 6 sampai 15 angka](../assets/images/views/kontak-galat.png){ width="270" }

=== "Menghapus"

    ![Pesan Ani Lestari Putri dihapus dengan tombol Urungkan](../assets/images/views/kontak-dihapus.png){ width="270" }

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Baris dan formulir | [Layout XML dan ConstraintLayout](layout-xml.md) |
| Kolom isian dan pesan salah | [Widget Dasar dan View Binding](widget-dan-view-binding.md) |
| Daftar dan pencarian | [RecyclerView](recyclerview.md) |
| Berpindah layar dan dialog | [Fragment dan Pengiriman Data](fragment.md) |
| Menyimpan kontak | [Dasar SQLite dan Room](../data-lokal/sqlite-dan-room.md) |
| Menelepon dan mengirim email | [Intent](../dasar-android/intent.md) |

!!! note "Kontak di sini terpisah dari kontak HP"
    Aplikasi ini menyimpan kontaknya sendiri, jadi tidak perlu meminta izin membaca kontak. Kontak di aplikasi Kontak bawaan HP tidak terbaca dan tidak berubah. Nama dan nomor pada gambar adalah karangan.

## Rancangan

Satu Activity menampung tiga Fragment dan satu dialog:

```mermaid
flowchart LR
    A[DaftarFragment] -->|ketuk kontak| B[DetailFragment]
    A -->|ketuk +| C[FormulirFragment]
    B -->|Ubah| C
    B -->|Hapus| D[HapusDialog]
    A --> E[KontakViewModel]
    B --> E
    C --> E
    E --> F[(Room: kontak)]
```

| File | Tugasnya |
|---|---|
| `Kontak.kt` | Bentuk data, pemeriksaan isian, dan pencarian |
| `KontakDao.kt`, `KontakDatabase.kt`, `AplikasiKontak.kt` | Database Room |
| `KontakViewModel.kt` | Penghubung antara layar dan database |
| `UtamaActivity.kt` | Wadah Fragment |
| `DaftarFragment.kt`, `KontakAdapter.kt` | Layar daftar |
| `DetailFragment.kt`, `HapusDialog.kt` | Layar detail dan konfirmasi hapus |
| `FormulirFragment.kt` | Menambah dan mengubah kontak |

Tentukan dulu perilakunya sebelum menulis kode:

- Apa yang wajib diisi? **Nama dan nomor telepon.** Email boleh kosong.
- Bagaimana kalau nomor dicari tanpa tanda hubung? **Tetap ditemukan.**
- Kalau salah hapus? **Ada konfirmasi, lalu masih bisa diurungkan.**
- Apakah tombol Telepon langsung menelepon? **Tidak.** Aplikasi telepon terbuka dengan nomor yang sudah terisi, dan pengguna yang memutuskan.

## 1. Menyiapkan proyek

Buat proyek dengan template **Empty Views Activity**, beri nama `Daftar Kontak`, dan isi package `id.belajarandroid.daftarkontak`. Proyek contohnya ada di folder `android/daftar-kontak`.

Aktifkan View Binding, lalu tambahkan Room. Room memerlukan **KSP**, alat yang membuat kode dari anotasi seperti `@Dao` saat proyek di-build.

```toml title="gradle/libs.versions.toml"
--8<-- "daftar-kontak/gradle/libs.versions.toml:11:12"
```

```kotlin title="app/build.gradle.kts"
--8<-- "daftar-kontak/app/build.gradle.kts:1:5"
```

```kotlin title="app/build.gradle.kts"
--8<-- "daftar-kontak/app/build.gradle.kts:34:36"

--8<-- "daftar-kontak/app/build.gradle.kts:39:41"

--8<-- "daftar-kontak/app/build.gradle.kts:43:58"
```

Baris `[libraries]` dan `[plugins]` selengkapnya ada di bagian [Kode lengkap](#kode-lengkap). Setelah mengubah file Gradle, klik **Sync Now**.

Susunan filenya setelah selesai:

![Panel Android memperlihatkan file Kotlin dan layout proyek Daftar Kontak](../assets/images/views/studio-kontak-file.png)

## 2. Data dan aturannya

Satu `Kontak` menjadi satu baris di tabel `kontak`:

```kotlin title="Kontak.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/Kontak.kt:6:20"
```

`inisial` tidak disimpan di database karena bisa dihitung dari nama. Room hanya membuat kolom untuk properti yang punya tempat penyimpanan, sedangkan `inisial` hanya punya `get()`.

Pemeriksaan isian mengembalikan kumpulan kesalahan, sehingga formulir bisa menandai semua kolom yang salah sekaligus:

```kotlin title="Kontak.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/Kontak.kt:22:32"
```

`buildSet` membuat `Set` dengan `add` di dalamnya. Kalau hasilnya kosong, berarti tidak ada kesalahan.

!!! note "Pemeriksaan email dibuat longgar"
    Aturannya hanya: ada teks, `@`, teks, titik, lalu teks. Aturan yang terlalu ketat sering menolak alamat yang sebenarnya benar. Satu-satunya cara memastikan sebuah alamat aktif adalah mengirim email ke sana.

Pencarian membandingkan nama tanpa membedakan huruf besar dan kecil, dan membandingkan nomor hanya dari angkanya:

```kotlin title="Kontak.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/Kontak.kt:34:44"
```

Fungsi-fungsi ini Kotlin murni, jadi bisa diuji tanpa emulator di [langkah 9](#9-menguji-aturannya).

## 3. Database

```kotlin title="KontakDao.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/KontakDao.kt:9:22"
```

- `COLLATE NOCASE` mengurutkan tanpa membedakan huruf besar dan kecil. Tanpa itu, "budi" berada di bawah "Zahra".
- `@Upsert` adalah gabungan *update* dan *insert*: kontak dengan `id` 0 ditambahkan, sedangkan kontak yang `id`-nya sudah ada diperbarui. Karena itu formulir cukup memanggil satu fungsi.
- Fungsi yang mengembalikan `Flow` mengirim data baru setiap kali isi tabelnya berubah.

```kotlin title="KontakDatabase.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/KontakDatabase.kt:6:9"
```

```kotlin title="AplikasiKontak.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/AplikasiKontak.kt:7:13"
```

Daftarkan kelas ini di `AndroidManifest.xml` lewat `android:name=".AplikasiKontak"` pada tag `<application>`. Kalau terlewat, aplikasi crash dengan `ClassCastException` saat ViewModel dibuat.

## 4. ViewModel bersama

Ketiga Fragment memakai satu ViewModel milik Activity:

```kotlin title="KontakViewModel.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/KontakViewModel.kt:14:58"
```

- `combine` menggabungkan dua sumber: isi tabel dan kata pencarian. Kalau salah satunya berubah, daftarnya dihitung ulang.
- Kata pencarian ada di `SavedStateHandle`, jadi tetap ada setelah aplikasi dimatikan sistem.
- `terakhirDihapus` menyimpan satu kontak untuk tombol **Urungkan**. `id`-nya ikut tersimpan, jadi kontak kembali persis seperti semula.
- `Pabrik` memberi tahu Android cara membuat ViewModel yang memerlukan `KontakDao`.

## 5. Activity dan perpindahan layar

Layout Activity hanya berisi wadah. `android:name` menentukan Fragment pertama:

```xml title="res/layout/activity_utama.xml"
--8<-- "daftar-kontak/app/src/main/res/layout/activity_utama.xml:2:8"
```

```kotlin title="UtamaActivity.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/UtamaActivity.kt:13:39"
```

Jarak dari status bar, lubang kamera, dan keyboard dipasang sekali di wadah, sehingga berlaku untuk semua Fragment. `Type.ime()` membuat tombol **Simpan** tidak tertutup keyboard.

`Fragment.buka()` adalah *extension function*. Transaksinya selalu sama, jadi cukup ditulis satu kali.

## 6. Layar daftar

Setiap baris berisi lingkaran inisial, nama, dan nomor:

```xml title="res/layout/baris_kontak.xml"
--8<-- "daftar-kontak/app/src/main/res/layout/baris_kontak.xml:2:50"
```

Ukuran lingkarannya tetap (`44dp`), padahal ukuran huruf mengikuti pengaturan HP. `autoSizeTextType="uniform"` mengecilkan huruf inisial supaya selalu muat.

Buka `fragment_daftar.xml` di mode **Split** untuk melihat hasilnya sambil mengubah kode. Atribut `tools:listitem` dan `tools:itemCount` mengisi preview dengan contoh baris, dan tidak ikut ke aplikasi.

![Android Studio mode Split dengan XML di kiri dan preview layar di kanan](../assets/images/views/studio-kontak.png)

Adapter-nya memakai `ListAdapter`, seperti di artikel [RecyclerView](recyclerview.md):

```kotlin title="KontakAdapter.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/KontakAdapter.kt:10:37"
```

Lalu Fragment menghubungkan daftar, pencarian, dan tombol tambah:

```kotlin title="DaftarFragment.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/DaftarFragment.kt:18:52"
```

- `PREVENT_WHEN_EMPTY` menunda pengembalian posisi guliran sampai data dari Room datang. Tanpa itu, daftar bisa kembali ke atas setelah kamu menutup halaman detail.
- Pesan kosong dibedakan: "Belum ada kontak" saat tabelnya kosong, dan "Tidak ada kontak yang cocok" saat pencarian tidak menemukan apa-apa.
- `setAnchorView` menaruh Snackbar di atas tombol tambah supaya tidak saling menutupi.

## 7. Layar detail

```kotlin title="DetailFragment.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/DetailFragment.kt:22:88"
```

**Yang dikirim hanya `id`, bukan seluruh kontak.** Detail lalu membaca data terbaru dari Room. Hasilnya, setelah kontak diubah di formulir, halaman detail langsung menampilkan nama yang baru tanpa kode tambahan.

**Telepon memakai `ACTION_DIAL`.** Aplikasi telepon terbuka dengan nomor terisi, tetapi belum menelepon, jadi tidak perlu izin. `ACTION_CALL` langsung menelepon dan membutuhkan izin `CALL_PHONE`.

**`Uri.fromParts` mengamankan karakter khusus.** Nomor seperti `*123#` akan terpotong di tanda `#` kalau digabung biasa menjadi `"tel:$nomor"`.

**`ActivityNotFoundException` ditangkap** karena tidak semua perangkat punya aplikasi telepon atau email, misalnya tablet.

### Konfirmasi sebelum menghapus

```kotlin title="HapusDialog.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/HapusDialog.kt:10:24"
```

Dialog tidak menghapus apa pun. Ia hanya mengirim kabar "pengguna menekan Hapus", lalu `DetailFragment` yang bekerja. Alurnya:

```mermaid
sequenceDiagram
    participant H as HapusDialog
    participant D as DetailFragment
    participant L as DaftarFragment
    H->>D: HASIL
    D->>D: hapus dari Room
    D->>L: DIHAPUS (nama)
    D->>D: popBackStack()
    L->>L: tampilkan Snackbar Urungkan
```

Snackbar ditampilkan oleh `DaftarFragment`, karena halaman detail sudah ditutup saat pesannya muncul.

## 8. Formulir

Satu Fragment melayani dua keperluan: tanpa `id` berarti menambah, dengan `id` berarti mengubah.

```kotlin title="FormulirFragment.kt"
--8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/FormulirFragment.kt:14:67"
```

Perhatikan syarat `savedInstanceState == null`. Kolom teks mengembalikan isinya sendiri setelah HP diputar. Tanpa syarat itu, data lama dari database akan menimpa ketikan yang belum disimpan.

`tombolSimpan.isEnabled = false` mencegah ketukan ganda menyimpan kontak yang sama dua kali.

## 9. Menguji aturannya

```kotlin title="KontakTest.kt"
--8<-- "daftar-kontak/app/src/test/java/id/belajarandroid/daftarkontak/KontakTest.kt:6:39"
```

Jalankan dari folder proyek:

=== "macOS"

    ```bash
    ./gradlew testDebugUnitTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat testDebugUnitTest
    ```

=== "Linux"

    ```bash
    ./gradlew testDebugUnitTest
    ```

Hasil yang diharapkan: `BUILD SUCCESSFUL`.

## 10. Mencoba aplikasinya

Klik **Run**, lalu coba satu per satu:

| Yang dicoba | Hasil yang benar |
|---|---|
| Ketuk **+**, lalu **Simpan** tanpa mengisi apa pun | Nama dan nomor ditandai merah |
| Tambahkan tiga kontak | Urut menurut nama |
| Cari `00000002` | Kontak bernomor `0812-0000-0002` ditemukan |
| Ubah nama, putar HP sebelum menyimpan | Ketikanmu tetap ada |
| Simpan perubahan | Halaman detail menampilkan nama baru |
| Ketuk **Telepon** | Aplikasi telepon terbuka dengan nomor terisi, belum menelepon |
| Hapus, lalu ketuk **Urungkan** | Kontak kembali ke daftar |
| Tutup aplikasi, lalu buka lagi | Kontak masih ada |

!!! note "Batas Urungkan"
    Kontak yang baru dihapus hanya diingat selama aplikasi berjalan. Begitu Snackbar hilang, kontak tidak bisa dikembalikan lagi.

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| `ClassCastException` saat dibuka | `android:name=".AplikasiKontak"` belum ada di manifest |
| `FragmentDaftarBinding` merah | `viewBinding = true` belum ada, atau proyek belum di-build |
| Build gagal dengan pesan tentang *schema location* | Blok `room3 { schemaDirectory(...) }` belum ada |
| Daftar selalu kosong | Periksa `submitList` dan `app:layoutManager` pada RecyclerView |
| Ketikan hilang setelah HP diputar | Syarat `savedInstanceState == null` terlewat |

## Latihan

1. **Bagikan kontak.** Tambahkan tombol **Bagikan** di halaman detail yang mengirim nama dan nomor lewat `ACTION_SEND`.
2. **Kontak favorit.** Tambahkan kolom `favorit` dan tampilkan kontak favorit di atas. Karena tabelnya berubah, naikkan versi database dan buat migrasinya seperti di [Entity, DAO, dan Database](../data-lokal/entity-dao-database.md).
3. **Peringatkan nomor ganda.** Tampilkan pesan kalau nomor yang diisi sudah dipakai kontak lain. Bandingkan angkanya saja.

??? tip "Petunjuk nomor 1"
    ```kotlin
    val kirim = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, "${kontak.nama}: ${kontak.telepon}")
    bukaAplikasi(Intent.createChooser(kirim, null))
    ```

## Penutup

Kamu sekarang bisa membaca dan merawat aplikasi Android yang memakai Views: layout XML, View Binding, RecyclerView, dan Fragment. Untuk aplikasi baru, tetap mulai dengan [Jetpack Compose](../compose/index.md).

Ini juga proyek terakhir di seri Belajar Android. Langkah berikutnya yang paling berguna adalah membuat aplikasi dari idemu sendiri. Mulailah dari yang kecil, simpan kodenya dengan Git, lalu [rilis](../rilis/index.md) saat sudah berguna untukmu.

## Kode lengkap

??? example "Kontak.kt"
    ```kotlin title="Kontak.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/Kontak.kt"
    ```

??? example "KontakDao.kt"
    ```kotlin title="KontakDao.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/KontakDao.kt"
    ```

??? example "KontakDatabase.kt"
    ```kotlin title="KontakDatabase.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/KontakDatabase.kt"
    ```

??? example "AplikasiKontak.kt"
    ```kotlin title="AplikasiKontak.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/AplikasiKontak.kt"
    ```

??? example "KontakViewModel.kt"
    ```kotlin title="KontakViewModel.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/KontakViewModel.kt"
    ```

??? example "UtamaActivity.kt"
    ```kotlin title="UtamaActivity.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/UtamaActivity.kt"
    ```

??? example "KontakAdapter.kt"
    ```kotlin title="KontakAdapter.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/KontakAdapter.kt"
    ```

??? example "DaftarFragment.kt"
    ```kotlin title="DaftarFragment.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/DaftarFragment.kt"
    ```

??? example "DetailFragment.kt"
    ```kotlin title="DetailFragment.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/DetailFragment.kt"
    ```

??? example "HapusDialog.kt"
    ```kotlin title="HapusDialog.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/HapusDialog.kt"
    ```

??? example "FormulirFragment.kt"
    ```kotlin title="FormulirFragment.kt"
    --8<-- "daftar-kontak/app/src/main/java/id/belajarandroid/daftarkontak/FormulirFragment.kt"
    ```

??? example "KontakTest.kt"
    ```kotlin title="KontakTest.kt"
    --8<-- "daftar-kontak/app/src/test/java/id/belajarandroid/daftarkontak/KontakTest.kt"
    ```

??? example "res/layout/activity_utama.xml"
    ```xml title="res/layout/activity_utama.xml"
    --8<-- "daftar-kontak/app/src/main/res/layout/activity_utama.xml"
    ```

??? example "res/layout/fragment_daftar.xml"
    ```xml title="res/layout/fragment_daftar.xml"
    --8<-- "daftar-kontak/app/src/main/res/layout/fragment_daftar.xml"
    ```

??? example "res/layout/baris_kontak.xml"
    ```xml title="res/layout/baris_kontak.xml"
    --8<-- "daftar-kontak/app/src/main/res/layout/baris_kontak.xml"
    ```

??? example "res/layout/fragment_detail.xml"
    ```xml title="res/layout/fragment_detail.xml"
    --8<-- "daftar-kontak/app/src/main/res/layout/fragment_detail.xml"
    ```

??? example "res/layout/fragment_formulir.xml"
    ```xml title="res/layout/fragment_formulir.xml"
    --8<-- "daftar-kontak/app/src/main/res/layout/fragment_formulir.xml"
    ```

??? example "res/menu/menu_detail.xml"
    ```xml title="res/menu/menu_detail.xml"
    --8<-- "daftar-kontak/app/src/main/res/menu/menu_detail.xml"
    ```

??? example "res/drawable/lingkaran.xml"
    ```xml title="res/drawable/lingkaran.xml"
    --8<-- "daftar-kontak/app/src/main/res/drawable/lingkaran.xml"
    ```

??? example "res/drawable/ic_tambah.xml"
    ```xml title="res/drawable/ic_tambah.xml"
    --8<-- "daftar-kontak/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "res/values/strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "daftar-kontak/app/src/main/res/values/strings.xml"
    ```

??? example "res/values/themes.xml"
    ```xml title="res/values/themes.xml"
    --8<-- "daftar-kontak/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "daftar-kontak/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts (proyek)"
    ```kotlin title="build.gradle.kts (proyek)"
    --8<-- "daftar-kontak/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "daftar-kontak/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "daftar-kontak/gradle/libs.versions.toml"
    ```

## Referensi

- [Fragment](https://developer.android.com/guide/fragments)
- [Daftar dinamis dengan RecyclerView](https://developer.android.com/develop/ui/views/layout/recyclerview)
- [Menyimpan data dengan Room](https://developer.android.com/training/data-storage/room)
- [Intent umum](https://developer.android.com/guide/components/intents-common)
- [Menyesuaikan ukuran teks otomatis](https://developer.android.com/develop/ui/views/text-and-emoji/autosizing-textview)
