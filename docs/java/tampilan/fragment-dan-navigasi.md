# Fragment dan Navigasi

Aplikasi dengan beberapa layar tidak harus punya beberapa Activity. Cara yang umum: satu Activity sebagai rumah, dan setiap layar berupa **Fragment**. Kita buat aplikasi resep dengan cara ini:

=== "Daftar"

    ![Daftar empat resep](../../assets/images/java/resep-daftar.png){ width="270" }

=== "Detail"

    ![Bahan nasi goreng untuk satu porsi](../../assets/images/java/resep-detail.png){ width="270" }

=== "Ubah porsi"

    ![Dialog pilihan 1 sampai 4 porsi](../../assets/images/java/resep-dialog.png){ width="270" }

=== "Hasil"

    ![Bahan nasi goreng untuk tiga porsi](../../assets/images/java/resep-porsi.png){ width="270" }

**Yang akan kamu pelajari:**

- membuat Fragment dengan View Binding
- berpindah layar dengan Navigation Component
- mengirim data ke Fragment lain dan menerima hasilnya
- membuat dialog yang bertahan saat HP diputar

## Apa itu Fragment?

Fragment adalah potongan layar yang punya layout dan lifecycle sendiri, tetapi hidup di dalam Activity.

| | Activity | Fragment |
|---|---|---|
| Didaftarkan di Manifest | Ya | Tidak |
| Bisa berdiri sendiri | Ya | Tidak, harus di dalam Activity |
| Dibuka dengan | `startActivity` | `NavController` |

Bilah judul cukup ditulis sekali di Activity, lalu dipakai semua layar.

## Menyiapkan proyek

Buat proyek **Empty Views Activity** bernama `Resep Java` dengan package `id.belajarandroid.resepjava`. Aktifkan View Binding, ubah Java menjadi 17, lalu tambahkan:

```toml title="gradle/libs.versions.toml"
[versions]
navigation = "2.9.8"
recyclerview = "1.4.0"

[libraries]
navigation-fragment = { group = "androidx.navigation", name = "navigation-fragment", version.ref = "navigation" }
navigation-ui = { group = "androidx.navigation", name = "navigation-ui", version.ref = "navigation" }
recyclerview = { group = "androidx.recyclerview", name = "recyclerview", version.ref = "recyclerview" }
```

```kotlin title="app/build.gradle.kts"
implementation(libs.navigation.fragment)
implementation(libs.navigation.ui)
implementation(libs.recyclerview)
```

Susunan file setelah artikel ini selesai:

![Daftar file proyek Resep Java di panel Android, dengan tiga layar dan folder navigation](../../assets/images/java/studio-resep-java-file.png)

## Peta navigasi

Semua layar dan jalurnya ditulis di satu file. Klik kanan `res` > **New > Android Resource File**, pilih tipe **Navigation**, dan beri nama `navigasi`:

```xml title="navigation/navigasi.xml"
--8<-- "resep-java/app/src/main/res/navigation/navigasi.xml:2:38"
```

- `startDestination` adalah layar pertama.
- `<action>` adalah jalur ke layar lain.
- `<argument>` adalah data yang dibutuhkan layar itu.
- `label` menjadi judul di toolbar. `{namaResep}` diganti dengan isi argumennya.

Di mode **Split**, peta itu digambar sebagai diagram. Ikon rumah menandai layar pertama. Dialog porsi bertuliskan "Preview Unavailable" karena tampilannya dibuat dari Java, bukan dari layout:

![navigasi.xml di mode Split dengan panah dari daftar ke detail lalu ke dialog porsi](../../assets/images/java/studio-resep-java.png)

## Activity sebagai rumah

```xml title="layout/activity_main.xml"
--8<-- "resep-java/app/src/main/res/layout/activity_main.xml:17:24"
```

`NavHostFragment` adalah wadah tempat layar berganti. `defaultNavHost="true"` membuat tombol kembali HP mengikuti peta navigasi.

```java title="MainActivity.java"
--8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/MainActivity.java:34:38"
```

`NavigationUI` mengganti judul toolbar dan menampilkan panah kembali di layar selain layar awal.

!!! warning "Jangan cari NavController lewat Activity di onCreate"
    `Navigation.findNavController(this, R.id.wadah)` gagal di `onCreate` kalau memakai `FragmentContainerView`. Ambil dari `NavHostFragment`, seperti di atas.

## Fragment daftar

```java title="DaftarFragment.java"
--8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/DaftarFragment.java:14:34"
```

`super(R.layout.fragment_daftar)` menentukan layout-nya. `onViewCreated` dipanggil setelah layout jadi, dan di situlah View diatur.

`FragmentDaftarBinding.bind(view)` memakai View yang sudah ada. Simpan `binding` sebagai **variabel lokal**: View Fragment bisa dibuang sementara Fragment-nya tetap hidup, misalnya saat layar detail dibuka. Kalau disimpan di field, View lama tertahan di memori.

Pemeriksaan `getCurrentDestination()` mencegah crash saat pengguna mengetuk dua kali dengan cepat. Tanpa itu, ketukan kedua mencari jalur `keDetail` dari layar detail, dan jalur itu tidak ada.

## Mengirim data

Data dikirim lewat `Bundle`. Supaya nama kuncinya tidak tersebar, buat method di Fragment tujuan:

```java title="DetailFragment.java"
--8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/DetailFragment.java:26:31"
```

Yang dikirim cukup `id` dan nama, bukan seluruh resep. Datanya dicari lagi di layar tujuan.

!!! danger "Jangan membuat konstruktor dengan parameter"
    Setelah HP diputar, Android membuat Fragment lewat konstruktor kosong. Fragment tanpa konstruktor kosong membuat aplikasi berhenti, dan data yang dikirim lewat konstruktor hilang. Argumen di `Bundle` dikembalikan otomatis.

!!! info "Safe Args"
    Ada plugin Gradle bernama Safe Args yang membuat class argumen otomatis dari `navigasi.xml`. Untuk aplikasi kecil, method seperti `buatArgumen` sudah cukup.

## Dialog yang menghasilkan jawaban

Di [artikel dialog](toolbar-menu-dialog-snackbar.md), dialog hilang saat HP diputar. `DialogFragment` dikelola seperti layar lain, jadi dibuat ulang otomatis:

```java title="PorsiDialog.java"
--8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/PorsiDialog.java:12:42"
```

Dialog tidak memanggil `DetailFragment` secara langsung. Ia menaruh hasil dengan nama tertentu lewat `setFragmentResult`, dan siapa pun yang menunggu nama itu akan menerimanya:

```java title="DetailFragment.java"
--8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/DetailFragment.java:41:59"
```

`getViewLifecycleOwner()` membuat hasil hanya diterima saat View-nya siap.

Porsi yang dipilih disimpan di `onSaveInstanceState`, sama seperti di Activity.

## Percobaan

| Langkah | Hasil |
|---|---|
| Ketuk **Nasi goreng** | Judul berubah dan panah kembali muncul |
| **Ubah porsi > 3 porsi** | 200 gram nasi menjadi 600 gram |
| Putar HP | Tetap 3 porsi |
| Buka dialog, lalu putar HP | Dialog tetap terbuka, dan pilihannya masih bekerja |
| Ketuk panah kembali | Kembali ke daftar |

Kami juga mencoba mematikan proses aplikasi saat berada di latar belakang, lalu membukanya lagi. Layar detail kembali dengan porsi terakhir.

## Kalau ada masalah

- **`does not have a NavController set`:** `NavController` diambil dengan cara yang salah. Lihat kotak peringatan di atas.
- **`Navigation action/destination ... cannot be found from the current destination`:** jalurnya tidak ada di layar yang sedang tampil, biasanya karena ketukan ganda.
- **Judul menampilkan error argumen:** `label` memakai `{namaResep}`, tetapi argumennya tidak dikirim.
- **Tombol kembali langsung menutup aplikasi:** `app:defaultNavHost="true"` belum ditulis.

## Latihan

1. Tambahkan resep kelima.
2. Tambahkan layar **Tentang** yang dibuka dari menu toolbar.

??? success "Petunjuk"
    1. Cukup tambahkan satu `Resep` di `Resep.SEMUA` dengan `id` baru.
    2. Buat `TentangFragment`, daftarkan di `navigasi.xml`, lalu panggil `navigasi.navigate(R.id.tentangFragment)` dari listener menu di `MainActivity`.

## Ringkasan

- Satu Activity bisa menampung banyak layar berupa Fragment.
- Data dikirim lewat argumen, dan hasil dikembalikan lewat `setFragmentResult`.
- Simpan `binding` Fragment sebagai variabel lokal.
- `DialogFragment` bertahan saat HP diputar.

Berikutnya: [Tema gelap dan ukuran layar](tema-gelap-dan-ukuran-layar.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/MainActivity.java"
    ```

??? example "Bahan.java"
    ```java title="Bahan.java"
    --8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/Bahan.java"
    ```

??? example "DaftarFragment.java"
    ```java title="DaftarFragment.java"
    --8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/DaftarFragment.java"
    ```

??? example "DetailFragment.java"
    ```java title="DetailFragment.java"
    --8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/DetailFragment.java"
    ```

??? example "PorsiDialog.java"
    ```java title="PorsiDialog.java"
    --8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/PorsiDialog.java"
    ```

??? example "Resep.java"
    ```java title="Resep.java"
    --8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/Resep.java"
    ```

??? example "ResepAdapter.java"
    ```java title="ResepAdapter.java"
    --8<-- "resep-java/app/src/main/java/id/belajarandroid/resepjava/ResepAdapter.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "resep-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_resep.xml"
    ```xml title="layout/baris_resep.xml"
    --8<-- "resep-java/app/src/main/res/layout/baris_resep.xml"
    ```

??? example "layout/fragment_daftar.xml"
    ```xml title="layout/fragment_daftar.xml"
    --8<-- "resep-java/app/src/main/res/layout/fragment_daftar.xml"
    ```

??? example "layout/fragment_detail.xml"
    ```xml title="layout/fragment_detail.xml"
    --8<-- "resep-java/app/src/main/res/layout/fragment_detail.xml"
    ```

??? example "navigation/navigasi.xml"
    ```xml title="navigation/navigasi.xml"
    --8<-- "resep-java/app/src/main/res/navigation/navigasi.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "resep-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "resep-java/app/src/main/res/values/themes.xml"
    ```

??? example "ResepTest.java"
    ```java title="ResepTest.java"
    --8<-- "resep-java/app/src/test/java/id/belajarandroid/resepjava/ResepTest.java"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "resep-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "resep-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "resep-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/resep-java`](https://github.com/topekox/materi-android/tree/main/android/resep-java).

## Referensi

- [Fragments](https://developer.android.com/guide/fragments)
- [Navigation](https://developer.android.com/guide/navigation)
- [Communicate with fragments](https://developer.android.com/guide/fragments/communicate)
- [Display dialogs with DialogFragment](https://developer.android.com/guide/fragments/dialogs)
