# Manifest dan Resources

Aplikasi Android bukan hanya kode Java. Ada **manifest** yang memperkenalkan aplikasi kepada sistem, dan **resources** yang menyimpan teks, warna, ukuran, serta gambar.

Kita membuat **Kartu Nama**. Satu kode Java yang sama menghasilkan tampilan berbeda sesuai bahasa dan tema HP:

=== "Bahasa Indonesia"

    ![Kartu Budi Santoso dalam bahasa Indonesia](../../assets/images/java/kartu-nama.png){ width="270" }

=== "Bahasa Inggris"

    ![Kartu yang sama dalam bahasa Inggris](../../assets/images/java/kartu-nama-inggris.png){ width="270" }

=== "Tema gelap"

    ![Kartu dengan latar gelap dan warna yang lebih terang](../../assets/images/java/kartu-nama-gelap.png){ width="270" }

**Yang akan kamu pelajari:**

- membaca `AndroidManifest.xml`
- menyimpan teks, warna, ukuran, dan gambar
- mengambil resource dari Java
- menyediakan versi untuk bahasa lain dan tema gelap

## Menyiapkan proyek

Buat proyek **Empty Views Activity** dengan bahasa **Java**, seperti di [Membuat Project Java](../persiapan/membuat-project.md).

| Kolom | Isi |
|---|---|
| Name | `Kartu Nama` |
| Package name | `id.belajarandroid.kartunama` |

## AndroidManifest.xml

Sebelum menjalankan kodemu, Android membaca file ini dulu:

```xml title="AndroidManifest.xml"
--8<-- "kartu-nama-java/app/src/main/AndroidManifest.xml"
```

| Bagian | Artinya |
|---|---|
| `<application>` | Nama, ikon, dan tema aplikasi |
| `<activity>` | Mendaftarkan satu layar. **Setiap Activity wajib didaftarkan** |
| `android:name=".MainActivity"` | Class-nya. Titik di depan berarti "di dalam `namespace`" |
| `android:exported="true"` | Boleh dibuka dari luar aplikasi |
| `MAIN` dan `LAUNCHER` | Layar ini dibuka saat ikon aplikasi diketuk |

!!! warning "Buka layar ke luar seperlunya"
    Layar utama harus `true`, karena yang membukanya adalah aplikasi peluncur. Layar lain sebaiknya `false`, supaya tidak bisa dibuka aplikasi lain.

Class Java yang tidak didaftarkan tetap bisa di-compile. Kesalahannya baru terlihat saat layar itu dibuka.

## Apa itu resources?

Resources adalah semua yang ada di folder `res`:

| Folder | Isinya |
|---|---|
| `values/` | Teks, warna, ukuran, dan tema |
| `layout/` | Susunan layar |
| `drawable/` | Gambar dan ikon |
| `mipmap/` | Ikon aplikasi di peluncur |
| `values-en/`, `values-night/` | Pengganti untuk keadaan tertentu |

Nama file di `res` hanya boleh memakai huruf kecil, angka, dan garis bawah. `FotoProfil.png` membuat build gagal, karena namanya dijadikan field di class `R`.

Mengapa tidak ditulis langsung di Java? Karena Android bisa memilihkan versi yang tepat, dan kamu tidak perlu menulis `if (bahasa == ...)` di mana-mana.

Di panel **Android**, file yang punya beberapa versi digabung menjadi satu. Angka `(2)` di samping `strings` berarti ada dua versi, yaitu bawaan dan bahasa Inggris:

![Isi folder res proyek Kartu Nama di panel Android, dengan colors dan strings yang masing-masing punya dua versi](../../assets/images/java/studio-kartu-nama-java-file.png)

## Teks

```xml title="values/strings.xml"
--8<-- "kartu-nama-java/app/src/main/res/values/strings.xml"
```

Mengambilnya dari Java:

```java
getString(R.string.pekerjaan)               // teks biasa
getString(R.string.sapaan, "Budi")          // mengisi %1$s
```

`%1$s` untuk teks dan `%1$d` untuk angka bulat, sama seperti `String.format`. Angka di depan `$` adalah urutannya, sehingga penerjemah bisa menukar letaknya.

!!! danger "R.string.pekerjaan bukan teks"
    `R.string.pekerjaan` adalah sebuah `int`, yaitu nomor resource. `setText(R.string.pekerjaan)` benar, karena ada versi `setText(int)`. Namun, `"Kerja: " + R.string.pekerjaan` menghasilkan angka panjang.

    Hal yang sama terjadi pada `setText(5)`: Android mencari resource nomor 5, lalu aplikasi berhenti dengan `Resources$NotFoundException`. Untuk angka, pakai `String.valueOf(5)` atau `getString` dengan `%1$d`.

### Kata yang mengikuti jumlah

Bahasa Inggris membedakan *1 year* dan *2 years*. Bahasa Indonesia tidak. `<plurals>` menyimpan aturan itu di luar kode:

```java
getResources().getQuantityString(R.plurals.pengalaman, tahun, tahun)
```

`tahun` ditulis dua kali: yang pertama untuk memilih bentuk katanya, yang kedua untuk mengisi `%1$d`.

## Bahasa kedua

Klik kanan folder `res`, pilih **New → Android Resource File**. Isi nama `strings`, pilih **Locale**, lalu pilih **en: English**. File barunya masuk ke `values-en`:

```xml title="values-en/strings.xml"
--8<-- "kartu-nama-java/app/src/main/res/values-en/strings.xml"
```

- Nama setiap teks harus sama dengan versi bawaannya.
- `nama` tidak perlu diterjemahkan, jadi diberi `translatable="false"` di `values`.
- Tanda petik satu ditulis `\'`.

Kalau HP memakai bahasa lain, misalnya Jepang, Android memakai `values`. Karena itu, folder tanpa akhiran harus selalu lengkap.

## Warna dan tema gelap

=== "values/colors.xml"

    ```xml
    --8<-- "kartu-nama-java/app/src/main/res/values/colors.xml"
    ```

=== "values-night/colors.xml"

    ```xml
    --8<-- "kartu-nama-java/app/src/main/res/values-night/colors.xml"
    ```

Dari Java, pakai `ContextCompat`:

```java title="MainActivity.java"
--8<-- "kartu-nama-java/app/src/main/java/id/belajarandroid/kartunama/MainActivity.java:42:47"
```

!!! warning "R.color.junior juga bukan warna"
    `setTextColor(R.color.junior)` bisa di-compile, karena keduanya `int`. Hasilnya warna yang salah. Selalu lewat `ContextCompat.getColor(...)`.

## Ukuran

```xml title="values/dimens.xml"
--8<-- "kartu-nama-java/app/src/main/res/values/dimens.xml"
```

| Satuan | Dipakai untuk |
|---|---|
| `dp` | Jarak dan ukuran komponen. Besarnya terasa sama di layar tajam maupun biasa |
| `sp` | Ukuran huruf. Ikut membesar kalau pengguna memilih huruf besar |
| `px` | Titik layar sebenarnya. Hampir tidak pernah ditulis di XML |

## Gambar

`ic_profil.xml` adalah **vector drawable**: gambar yang ditulis sebagai garis, bukan titik. Hasilnya tetap tajam di semua ukuran.

Untuk ikon siap pakai, klik kanan `res`, lalu pilih **New → Vector Asset**. Foto seperti `.png` atau `.webp` juga disimpan di `drawable`.

## Memakainya di layout

Di XML, tulis `@jenis/nama`:

```xml title="activity_main.xml"
--8<-- "kartu-nama-java/app/src/main/res/layout/activity_main.xml:17:21"
```

| Di XML | Di Java |
|---|---|
| `@string/tambah` | `getString(R.string.tambah)` |
| `@color/junior` | `ContextCompat.getColor(this, R.color.junior)` |
| `@dimen/ukuran_foto` | `getResources().getDimensionPixelSize(R.dimen.ukuran_foto)` |
| `@drawable/ic_profil` | `imageView.setImageResource(R.drawable.ic_profil)` |

`contentDescription` dibacakan kepada pengguna yang memakai pembaca layar. Isi untuk setiap gambar yang bermakna.

Awalan `tools:` di layout, misalnya `tools:text`, hanya tampil di Android Studio. Isinya tidak ikut ke aplikasi.

Di mode **Split**, teks dari `tools:text` terlihat di preview:

![activity_main.xml proyek Kartu Nama di mode Split dengan gambar profil dan sapaan](../../assets/images/java/studio-kartu-nama-java.png)

## Mencoba aplikasinya

| Yang dicoba | Hasil yang benar |
|---|---|
| Ketuk **Tambah satu tahun** sampai 5 | Warna tulisannya berubah |
| Ganti bahasa HP ke Inggris | Semua teks berubah, kecuali nama |
| Tambah dari 1 ke 2 dalam bahasa Inggris | *year* menjadi *years* |
| Nyalakan tema gelap | Warna ikon dan tulisan menyesuaikan |

Saat bahasa atau tema diganti, angkanya kembali ke 1. Penyebabnya dibahas di [artikel berikutnya](activity-dan-lifecycle.md).

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| `resource string/... not found` | Namanya salah, atau hanya ada di `values-en` |
| Di layar muncul angka panjang seperti 2131755040 | `R.string...` dipakai langsung sebagai teks |
| `Resources$NotFoundException` | `setText` diberi angka. Ubah menjadi teks lebih dulu |
| `ActivityNotFoundException` untuk layar sendiri | Activity belum didaftarkan di manifest |
| Warna tidak berubah di tema gelap | Nama warna di `values-night` tidak sama |

## Latihan

1. Tambahkan bahasa daerahmu atau bahasa Melayu (`values-ms`).
2. Tambahkan tombol **Kurangi** yang tidak bisa turun di bawah 0.
3. Buat `values-land/dimens.xml` dengan `ukuran_foto` 72dp, lalu putar HP.

## Ringkasan

- Manifest mendaftarkan semua layar dan menentukan mana yang dibuka lebih dulu.
- `R` berisi nomor, bukan isinya. Ambil isinya dengan `getString`, `getColor`, dan sejenisnya.
- Akhiran folder seperti `-en` dan `-night` membuat Android memilih sendiri.
- Folder `values` tanpa akhiran harus selalu lengkap.

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kartu-nama-java/app/src/main/java/id/belajarandroid/kartunama/MainActivity.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kartu-nama-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/colors.xml"
    ```xml title="values/colors.xml"
    --8<-- "kartu-nama-java/app/src/main/res/values/colors.xml"
    ```

??? example "values/dimens.xml"
    ```xml title="values/dimens.xml"
    --8<-- "kartu-nama-java/app/src/main/res/values/dimens.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kartu-nama-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "kartu-nama-java/app/src/main/res/values/themes.xml"
    ```

??? example "values-en/strings.xml"
    ```xml title="values-en/strings.xml"
    --8<-- "kartu-nama-java/app/src/main/res/values-en/strings.xml"
    ```

??? example "values-night/colors.xml"
    ```xml title="values-night/colors.xml"
    --8<-- "kartu-nama-java/app/src/main/res/values-night/colors.xml"
    ```

??? example "drawable/ic_profil.xml"
    ```xml title="drawable/ic_profil.xml"
    --8<-- "kartu-nama-java/app/src/main/res/drawable/ic_profil.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kartu-nama-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kartu-nama-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kartu-nama-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/kartu-nama-java`](https://github.com/topekox/materi-android/tree/main/android/kartu-nama-java).

## Referensi

- [Ringkasan manifest](https://developer.android.com/guide/topics/manifest/manifest-intro)
- [Menyediakan resources](https://developer.android.com/guide/topics/resources/providing-resources)
- [String dan plurals](https://developer.android.com/guide/topics/resources/string-resource)
