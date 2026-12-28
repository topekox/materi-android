# Intent

**Intent** adalah pesan kepada Android yang berisi permintaan: "buka layar ini", "telepon nomor ini", atau "bagikan teks ini".

Kita membuat **Kedai Java**, yang membuka layar sendiri, menerima jawabannya, dan memanggil aplikasi lain:

=== "Layar utama"

    ![Pesanan 2 Kopi Susu dan lima tombol](../../assets/images/java/kedai.png){ width="270" }

=== "Pilih jumlah"

    ![Layar kedua dengan tombol Tambah, Kurangi, dan Simpan](../../assets/images/java/kedai-jumlah.png){ width="270" }

=== "Bagikan"

    ![Panel berbagi berisi teks 2 Kopi Susu](../../assets/images/java/kedai-bagikan.png){ width="270" }

=== "Telepon"

    ![Aplikasi Telepon dengan nomor yang sudah terisi](../../assets/images/java/kedai-telepon.png){ width="270" }

**Yang akan kamu pelajari:**

- membuka Activity lain dan mengirim data
- menerima hasil dari layar yang dibuka
- membuka aplikasi telepon, email, dan browser
- menangani HP yang tidak punya aplikasinya

## Dua jenis intent

| | Eksplisit | Implisit |
|---|---|---|
| Menyebut | Class tujuan | Tindakan yang diinginkan |
| Contoh | "Buka `JumlahActivity`" | "Tampilkan alamat web ini" |
| Yang memilih tujuan | Kamu | Android dan pengguna |
| Dipakai untuk | Layar sendiri | Aplikasi lain |

Kamu tidak bisa menulis `new JumlahActivity()`. Objek yang dibuat dengan cara itu tidak dikenal Android dan tidak punya layar. Selalu lewat intent.

## Menyiapkan proyek

Buat proyek **Empty Views Activity** dengan nama `Kedai Java` dan package `id.belajarandroid.kedaijava`.

Untuk layar kedua, klik kanan package-nya, lalu pilih **New → Activity → Empty Views Activity**. Isi nama `JumlahActivity`, dan jangan centang **Launcher Activity**. Android Studio membuat class, layout, dan mendaftarkannya di manifest:

```xml title="AndroidManifest.xml"
--8<-- "kedai-java/app/src/main/AndroidManifest.xml:23:26"
```

`exported="false"` membuat layar ini hanya bisa dibuka dari aplikasimu.

Sekarang ada dua layar dan dua layout. Class `Aksi` dibuat di Bagian 3:

![Daftar file proyek Kedai Java di panel Android, dengan dua Activity dan dua layout](../../assets/images/java/studio-kedai-java-file.png)

Layar pertama berisi pesanan dan lima tombol. Layout-nya ada di [Kode lengkap](#kode-lengkap):

![activity_main.xml proyek Kedai Java di mode Split dengan lima tombol](../../assets/images/java/studio-kedai-java.png)

## Bagian 1: membuka layar dan mengirim data

Data tambahan di dalam intent disebut **extra**, berupa pasangan nama dan nilai:

```java title="JumlahActivity.java"
--8<-- "kedai-java/app/src/main/java/id/belajarandroid/kedaijava/JumlahActivity.java:24:29"
```

`buatIntent` ditulis di layar **tujuan**, bukan di pengirim. Manfaatnya:

- Nama extra hanya ada di satu file, jadi tidak bisa salah ketik di tempat lain.
- Compiler memeriksa tipe dan kelengkapan datanya.

Di layar tujuan, data diambil dengan `getIntent()`:

```java title="JumlahActivity.java"
--8<-- "kedai-java/app/src/main/java/id/belajarandroid/kedaijava/JumlahActivity.java:46:51"
```

Setelah HP diputar, jumlah terakhir diambil dari `savedInstanceState`, bukan dari intent. Kalau tidak, pilihan pengguna kembali ke angka awal. Alasannya ada di [Activity dan lifecycle](activity-dan-lifecycle.md).

!!! warning "Kirim data kecil saja"
    Kirim `id` atau teks pendek. Untuk daftar panjang atau foto, kirim `id`-nya, lalu muat datanya di layar tujuan.

## Bagian 2: menerima hasil

Layar kedua mengirim jawaban dengan `setResult`, lalu menutup diri:

```java title="JumlahActivity.java"
--8<-- "kedai-java/app/src/main/java/id/belajarandroid/kedaijava/JumlahActivity.java:57:60"
```

Layar pertama mendaftarkan penerimanya sebagai **field**:

```java title="MainActivity.java"
--8<-- "kedai-java/app/src/main/java/id/belajarandroid/kedaijava/MainActivity.java:22:29"
```

Lalu membuka layarnya lewat penerima itu:

```java title="MainActivity.java"
--8<-- "kedai-java/app/src/main/java/id/belajarandroid/kedaijava/MainActivity.java:48:49"
```

```mermaid
sequenceDiagram
    participant A as MainActivity
    participant B as JumlahActivity
    A->>B: launch(intent berisi produk dan jumlah)
    Note over B: Pengguna memilih 2
    B->>A: setResult(RESULT_OK, jumlah = 2), finish()
    Note over A: Lambda dijalankan
```

Kalau pengguna menekan tombol kembali, `getResultCode()` berisi `RESULT_CANCELED`. Karena itu, `RESULT_OK` harus diperiksa.

!!! warning "Daftarkan sebagai field, bukan di dalam listener"
    Activity pertama bisa saja dibuang selama layar kedua terbuka. Pendaftaran di field selalu diulang saat Activity dibuat, sehingga hasilnya tetap sampai. Kalau `registerForActivityResult` dipanggil saat tombol diketuk, aplikasi berhenti dengan `IllegalStateException`.

??? question "Mengapa bukan startActivityForResult dan onActivityResult?"
    Itu cara lama, dan sudah *deprecated*. Kamu masih akan menemukannya di proyek lama. Artinya sama, hanya saja semua hasil masuk ke satu method dan dibedakan dengan `requestCode`.

## Bagian 3: membuka aplikasi lain

```java title="Aksi.java"
--8<-- "kedai-java/app/src/main/java/id/belajarandroid/kedaijava/Aksi.java:15:34"
```

| Action | Data | Hasil |
|---|---|---|
| `ACTION_DIAL` | `tel:` | Membuka papan nomor. Pengguna yang menekan panggil |
| `ACTION_SENDTO` | `mailto:` | Membuka aplikasi email |
| `ACTION_VIEW` | `https://` | Membuka browser |
| `ACTION_SEND` | jenis `text/plain` | Membagikan teks |

Tidak satu pun membutuhkan izin, karena pengguna tetap memutuskan langkah terakhirnya.

`createChooser` selalu menampilkan pilihan aplikasi. Untuk berbagi, ini lebih baik daripada satu aplikasi bawaan.

## Kalau tidak ada aplikasi yang cocok

Tidak semua HP punya aplikasi email. Tanpa penanganan, aplikasi berhenti dengan `ActivityNotFoundException`:

```java title="Aksi.java"
--8<-- "kedai-java/app/src/main/java/id/belajarandroid/kedaijava/Aksi.java:36:42"
```

**Toast** adalah pesan singkat di bawah layar yang hilang sendiri.

??? question "Mengapa tidak diperiksa dulu dengan resolveActivity?"
    Sejak Android 11, aplikasi tidak bisa melihat semua aplikasi lain. Pemeriksaan itu bisa menjawab "tidak ada", padahal ada. Mencoba lalu menangkap exception lebih bisa diandalkan.

## Keamanan

- Jangan memasukkan kata sandi atau token ke intent implisit. Aplikasi mana pun yang menanggapinya bisa membacanya.
- Kalau sebuah Activity memakai `exported="true"`, anggap semua extra yang masuk tidak bisa dipercaya, lalu periksa isinya.

## Mencoba aplikasinya

| Yang dicoba | Hasil yang benar |
|---|---|
| **Pilih jumlah**, tambah dua kali, **Simpan** | Layar utama menampilkan "2 Kopi Susu" |
| **Pilih jumlah**, tambah, lalu tombol kembali | Pesanan tidak berubah |
| **Bagikan pesanan** | Panel berbagi berisi teks pesanan |
| **Telepon kedai** | Papan nomor terbuka dan sudah terisi |
| Putar HP di kedua layar | Jumlahnya tetap |

Di emulator baru, Gmail dan Chrome meminta pengaturan awal lebih dulu. Itu wajar.

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| `have you declared this activity in your AndroidManifest.xml?` | Activity kedua belum didaftarkan |
| Data yang diterima `null` atau 0 | Nama extra pengirim dan penerima berbeda |
| Hasilnya tidak sampai | `setResult` dipanggil setelah `finish()`, atau `RESULT_OK` tertinggal |
| `LifecycleOwner is attempting to register while current state is RESUMED` | Pindahkan `registerForActivityResult` ke field |

## Latihan

1. Tambahkan extra untuk harga, lalu tampilkan totalnya di layar jumlah.
2. Buat tombol yang membuka peta dengan `geo:0,0?q=Monas`.
3. Saat pengguna kembali tanpa menyimpan, tampilkan Toast "Pesanan tidak diubah".

## Ringkasan

- Intent eksplisit untuk layar sendiri, intent implisit untuk aplikasi lain.
- Letakkan pembuat intent di layar tujuan.
- Terima hasil dengan `registerForActivityResult`, dan daftarkan sebagai field.
- Tangkap `ActivityNotFoundException` saat membuka aplikasi lain.

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kedai-java/app/src/main/java/id/belajarandroid/kedaijava/MainActivity.java"
    ```

??? example "Aksi.java"
    ```java title="Aksi.java"
    --8<-- "kedai-java/app/src/main/java/id/belajarandroid/kedaijava/Aksi.java"
    ```

??? example "JumlahActivity.java"
    ```java title="JumlahActivity.java"
    --8<-- "kedai-java/app/src/main/java/id/belajarandroid/kedaijava/JumlahActivity.java"
    ```

??? example "layout/activity_jumlah.xml"
    ```xml title="layout/activity_jumlah.xml"
    --8<-- "kedai-java/app/src/main/res/layout/activity_jumlah.xml"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kedai-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kedai-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "kedai-java/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kedai-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kedai-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kedai-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/kedai-java`](https://github.com/topekox/materi-android/tree/main/android/kedai-java).

## Referensi

- [Intent dan intent filter](https://developer.android.com/guide/components/intents-filters)
- [Menerima hasil dari Activity](https://developer.android.com/training/basics/intents/result)
- [Intent umum](https://developer.android.com/guide/components/intents-common)
