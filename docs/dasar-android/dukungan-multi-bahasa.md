# Dukungan Multi-bahasa

Di [artikel sebelumnya](manifest-dan-resources.md), warna aplikasi berubah sendiri di mode gelap karena ada folder `values-night`. Cara yang sama berlaku untuk bahasa: siapkan teks terjemahannya, lalu Android memilih yang cocok dengan pengaturan HP.

Kita akan melanjutkan **Kartu Profil** supaya bisa tampil dalam bahasa Indonesia dan Inggris.

Setelah membaca artikel ini, kamu bisa:

- menambahkan terjemahan tanpa mengubah kode
- memilih bahasa bawaan yang tepat
- menulis jumlah dan angka sesuai aturan tiap bahasa
- memberi pilihan bahasa khusus untuk aplikasimu di Settings
- menemukan teks yang lupa diterjemahkan

!!! info "Sebelum mulai"
    Siapkan proyek Kartu Profil dari artikel [Manifest dan Resources](manifest-dan-resources.md).

## Hasil akhir

=== "Indonesia"

    ![HP menampilkan Kartu Profil dalam bahasa Indonesia, dengan angka 1.500](../assets/images/dasar-android/bahasa-indonesia.png){ width="270" }

=== "Inggris"

    ![HP menampilkan Kartu Profil dalam bahasa Inggris, dengan angka 1,500](../assets/images/dasar-android/bahasa-inggris.png){ width="270" }

Perhatikan juga angkanya: `1.500` di bahasa Indonesia dan `1,500` di bahasa Inggris.

## Istilah yang perlu dikenal

| Istilah | Artinya |
|---|---|
| **Locale** | Gabungan bahasa dan wilayah pengguna, misalnya Inggris (Amerika Serikat) |
| **Lokalisasi** | Menyesuaikan aplikasi dengan bahasa dan kebiasaan pengguna |
| **Bahasa bawaan** | Bahasa yang dipakai kalau tidak ada terjemahan yang cocok |

Locale ditulis dengan kode:

| Kode | Bahasa | Folder |
|---|---|---|
| `en` | Inggris | `values-en` |
| `en-GB` | Inggris (Britania Raya) | `values-en-rGB` |
| `ms` | Melayu | `values-ms` |
| `ja` | Jepang | `values-ja` |

Pada nama folder, kode wilayah diawali huruf `r`.

## Cara Android memilih bahasa

```mermaid
flowchart TD
    A[Bahasa HP pengguna] --> B{Ada terjemahannya?}
    B -->|Ya| C[values-en dan sejenisnya]
    B -->|Tidak| D[values]
```

Folder `values` tanpa akhiran adalah **bahasa bawaan**. Di proyek ini isinya bahasa Indonesia. Jadi, pengguna HP berbahasa Jepang akan melihat teks Indonesia.

!!! tip "Memilih bahasa bawaan"
    Bahasa bawaan sebaiknya dipahami sebagian besar calon pengguna. Bahasa Indonesia cocok kalau penggunamu di Indonesia. Untuk pengguna dari banyak negara, biasanya bahasa Inggris lebih tepat.

## Langkah 1: merapikan teks bawaan

Pastikan semua teks yang dilihat pengguna ada di `strings.xml`. Teks yang ditulis langsung di kode, seperti `Text("Halo")`, tidak bisa diterjemahkan.

Ganti isi `res/values/strings.xml`:

```xml title="res/values/strings.xml"
--8<-- "kartu-profil-bahasa/app/src/main/res/values/strings.xml"
```

Ada tiga hal baru, yaitu `translatable`, `%1$,d`, dan `plurals`. Yang pertama kita bahas sekarang, dan dua lainnya sebentar lagi.

`translatable="false"` menandai teks yang sama di semua bahasa, misalnya nama orang atau merek. Teks itu cukup ditulis di folder `values`.

## Langkah 2: menambahkan bahasa Inggris

1. Klik kanan folder `values`, lalu pilih **New → Values Resource File**.
2. Isi **File name** dengan `strings`.
3. Isi **Directory name** dengan `values-en`.
4. Klik **OK**, lalu ganti isinya:

    ```xml title="res/values-en/strings.xml"
    --8<-- "kartu-profil-bahasa/app/src/main/res/values-en/strings.xml"
    ```

Di panel **Android**, kedua file dikelompokkan menjadi `strings (2)`. Yang bertanda **(en)** adalah versi Inggris:

![Panel Android dengan strings (2) berisi strings.xml dan strings.xml (en), dan versi Inggris terbuka di editor](../assets/images/dasar-android/studio-bahasa-file.png)

Aturannya:

- `name` harus **sama persis** dengan yang ada di `values`. Yang diterjemahkan hanya isinya.
- Tanda seperti `%1$s` harus tetap ada, tetapi letaknya boleh berpindah mengikuti susunan kalimat.
- Tanda petik tunggal ditulis `\'`, seperti pada `I\'m`.

`app_name` juga diterjemahkan, sehingga nama di bawah ikon ikut berganti.

!!! note "Melihat semua terjemahan sekaligus"
    Android Studio punya **Translations Editor**, yaitu tabel berisi semua teks dan terjemahannya. Buka `strings.xml`, lalu klik **Open editor** di atas editor.

!!! tip "Terjemahan mesin perlu diperiksa"
    Alat penerjemah tidak tahu di mana teksnya dipakai. Kata "Home", misalnya, bisa berarti rumah atau halaman utama. Mintalah orang yang menguasai bahasanya untuk memeriksa sebelum rilis.

## Langkah 3: menulis jumlah dengan plurals

Dalam bahasa Indonesia, kata benda tidak berubah: "1 proyek" dan "3 proyek". Dalam bahasa Inggris berubah: "1 project" dan "3 projects".

Jangan mengatasinya dengan `if` di kode, karena aturan tiap bahasa berbeda. Pakai `<plurals>`:

=== "Indonesia"

    ```xml
    <plurals name="proyek_selesai">
        <item quantity="other">%1$d proyek selesai</item>
    </plurals>
    ```

=== "Inggris"

    ```xml
    <plurals name="proyek_selesai">
        <item quantity="one">%1$d project completed</item>
        <item quantity="other">%1$d projects completed</item>
    </plurals>
    ```

Bahasa Indonesia cukup memakai `other`. Bahasa Inggris membutuhkan `one` dan `other`. Beberapa bahasa lain, seperti Arab, punya lebih banyak bentuk. `other` selalu wajib ada.

Di kode, panggil dengan `pluralStringResource()`:

```kotlin
pluralStringResource(R.plurals.proyek_selesai, jumlahProyek, jumlahProyek)
```

Mengapa `jumlahProyek` ditulis dua kali? Yang pertama untuk **memilih bentuk kata**, dan yang kedua untuk **mengisi `%1$d`**.

| `jumlahProyek` | Indonesia | Inggris |
|---|---|---|
| 1 | 1 proyek selesai | 1 project completed |
| 3 | 3 proyek selesai | 3 projects completed |

## Langkah 4: menulis angka

Tanda pemisah ribuan juga berbeda. Tambahkan koma di dalam kode format:

```xml
<string name="poin">Poin belajar: %1$,d</string>
```

Koma pada `%1$,d` berarti "beri pemisah ribuan". Tandanya dipilih Android menurut locale, sehingga di bahasa Indonesia hasilnya titik.

```kotlin
stringResource(R.string.poin, 1500)
```

| Locale | Hasil |
|---|---|
| Indonesia | `Poin belajar: 1.500` |
| Inggris | `Learning points: 1,500` |

!!! warning "Jangan menyusun tanggal dan harga sendiri"
    Urutan tanggal dan lambang mata uang juga berbeda di tiap negara. Pakai alat yang memang mengikuti locale, misalnya `DateFormat` untuk tanggal dan `NumberFormat` untuk mata uang.

## Langkah 5: memperbarui MainActivity

Fungsi `KartuProfil` sekarang menerima dua data:

```kotlin
@Composable
fun KartuProfil(
    jumlahProyek: Int,
    poin: Int,
    modifier: Modifier = Modifier
)
```

Di dalam `Column`, tambahkan dua baris setelah teks pekerjaan:

```kotlin
Text(text = pluralStringResource(R.plurals.proyek_selesai, jumlahProyek, jumlahProyek))
Text(text = stringResource(R.string.poin, poin))
```

Cara memanggilnya juga berubah, jadi salin isi lengkap `MainActivity.kt` dari bagian [Kode lengkap](#kode-lengkap).

### Preview dua bahasa sekaligus

`@Preview` menerima `locale`, sehingga kedua bahasa bisa dilihat tanpa menjalankan aplikasi:

```kotlin
@Preview(name = "Indonesia", showBackground = true, locale = "id")
@Preview(name = "Inggris", showBackground = true, locale = "en")
@Composable
fun KartuProfilPreview() {
    KartuProfilTheme {
        KartuProfil(jumlahProyek = 1, poin = 1500)
    }
}
```

Buka [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi). Kedua kartu tampil bersusun, dengan nama dari parameter `name` di atasnya:

![Mode Split dengan dua preview: kartu berbahasa Indonesia di atas dan berbahasa Inggris di bawah](../assets/images/dasar-android/studio-bahasa.png)

!!! note "Angkanya tetap 1.500 di preview Inggris"
    Di preview ini, `locale` mengganti teksnya tetapi tidak mengganti format angkanya. Di emulator berbahasa Inggris, hasilnya benar: `1,500`. Karena itu, periksa format angka di emulator atau HP.

Ini membantu menemukan teks yang terlalu panjang. Terjemahan sering lebih panjang daripada aslinya, jadi jangan membuat tampilan yang hanya pas untuk satu bahasa.

## Langkah 6: pilihan bahasa per aplikasi

Sejak Android 13, pengguna bisa memilih bahasa untuk satu aplikasi saja, tanpa mengganti bahasa HP. Supaya aplikasimu mendukungnya, lakukan dua hal.

**1. Nyalakan fiturnya** di `build.gradle.kts` (Module :app), di dalam blok `android { }`:

```kotlin
androidResources {
    generateLocaleConfig = true
}
```

**2. Beri tahu bahasa bawaannya.** Klik kanan folder `res`, pilih **New → File**, lalu beri nama `resources.properties`. Isinya satu baris:

```properties title="res/resources.properties"
--8<-- "kartu-profil-bahasa/app/src/main/res/resources.properties"
```

File ini diperlukan karena folder `values` tidak menyebutkan bahasanya. Simpan langsung di `res`, bukan di `res/values`.

Klik **Sync Now**, lalu jalankan aplikasinya. Gradle membuat daftar bahasa secara otomatis dari folder yang ada.

## Mencoba di emulator

1. Tekan lama ikon Kartu Profil, lalu buka **App info**.
2. Pilih **Language**.
3. Pilih **Indonesia** atau **English**.
4. Buka lagi aplikasinya.

![Layar App language di HP menampilkan pilihan System default, English, dan Indonesia](../assets/images/dasar-android/bahasa-aplikasi.png){ width="270" }

Pilih **System default** untuk kembali mengikuti bahasa HP.

Di Android 12 atau yang lebih lama, layar ini tidak ada. Untuk mencobanya, ganti bahasa HP lewat menu bahasa di **Settings → System**.

## Kalau bahasa bawaannya Inggris

Bagaimana kalau `values` berisi bahasa Inggris, dan bahasa Indonesia menjadi terjemahan? Di sini ada jebakan. Kode bahasa Indonesia adalah `id`, tetapi nama foldernya memakai kode lama, yaitu **`in`**:

| Folder | Hasil saat bahasa Indonesia dipilih |
|---|---|
| `values-in` | Teks Indonesia tampil |
| `values-id` | Teks Inggris tetap tampil |

Tabel di atas adalah hasil percobaan kami di emulator Android 17. Build-nya tetap berhasil di kedua kasus, sehingga kesalahan ini mudah terlewat.

Untuk susunan ini, isi `resources.properties` juga berubah menjadi `unqualifiedResLocale=en`.

## Menemukan teks yang belum diterjemahkan

Kalau sebuah teks tidak ada di `values-en`, aplikasinya tetap berjalan, tetapi bahasanya campur:

```text
Hi, I'm Budi Santoso!
Calon pengembang Android
3 projects completed
```

Untuk memeriksanya, jalankan **lint**, alat yang mencari masalah umum di proyek. Buka tab **Terminal**, lalu:

=== "macOS / Linux"

    ```bash
    ./gradlew lintDebug
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat lintDebug
    ```

Teks yang terlewat dilaporkan seperti ini:

```text
Error: "pekerjaan" is not translated in "en" (English) [MissingTranslation]
```

Tambahkan terjemahannya, atau beri `translatable="false"` kalau memang tidak perlu diterjemahkan.

## Masalah yang sering muncul

??? question "No resources.properties file found"
    `generateLocaleConfig` sudah menyala, tetapi filenya belum ada. Buat `resources.properties` langsung di dalam folder `res`.

??? question "Unresolved reference, padahal teksnya ada di values-en"
    Teks itu belum ada di folder `values`. Setiap teks harus punya versi bawaan.

??? question "is translated here but not found in default locale"
    Pesan lint ini artinya sama: ada terjemahan tanpa teks bawaan. Biasanya karena salah ketik pada `name`, atau teks bawaannya sudah dihapus.

??? question "Bahasa Indonesia tidak muncul, padahal ada values-id"
    Ganti nama foldernya menjadi `values-in`. Lihat bagian [Kalau bahasa bawaannya Inggris](#kalau-bahasa-bawaannya-inggris).

??? question "Menu Language tidak ada di App info"
    Pastikan HP memakai Android 13 atau lebih baru, `generateLocaleConfig` sudah menyala, dan aplikasi sudah dipasang ulang.

??? question "Sebagian teks tidak ikut berganti"
    Kemungkinan teksnya ditulis langsung di kode. Pindahkan ke `strings.xml`, lalu panggil dengan `stringResource()`.

## Latihan

1. Ubah `jumlahProyek` di `MainActivity` menjadi 1. Apa yang tampil di bahasa Inggris?
2. Tambahkan baris "Tinggal di Bandung" dalam dua bahasa. Nama kotanya diisi dari kode.
3. Tambahkan bahasa Melayu.
4. Hapus satu terjemahan dari `values-en`, lalu jalankan lint. Setelah melihat hasilnya, kembalikan.

??? success "Contoh jawaban nomor 1"
    `1 project completed`, tanpa huruf "s". Android memilih bentuk `one`.

??? success "Contoh jawaban nomor 2"
    ```xml title="values/strings.xml"
    <string name="kota">Tinggal di %1$s</string>
    ```

    ```xml title="values-en/strings.xml"
    <string name="kota">Lives in %1$s</string>
    ```

    ```kotlin
    Text(text = stringResource(R.string.kota, "Bandung"))
    ```

??? success "Contoh jawaban nomor 3"
    Buat `res/values-ms/strings.xml`:

    ```xml
    <resources>
        <string name="app_name">Kad Profil</string>
        <string name="sapaan">Hai, saya %1$s!</string>
        <string name="pekerjaan">Bakal pembangun Android</string>
        <string name="foto_profil">Gambar profil</string>
        <string name="poin">Mata pembelajaran: %1$,d</string>
        <plurals name="proyek_selesai">
            <item quantity="other">%1$d projek selesai</item>
        </plurals>
    </resources>
    ```

    Kalau nomor 2 sudah dikerjakan, tambahkan juga teks `kota`. Tidak ada kode Kotlin atau Gradle yang perlu diubah.

??? success "Contoh jawaban nomor 4"
    Lint melaporkan `MissingTranslation` beserta nama teks yang hilang.

## Ringkasan

- Terjemahan disimpan di folder seperti `values-en`, dengan `name` yang sama.
- Folder `values` berisi bahasa bawaan dan harus lengkap.
- `plurals` mengatur bentuk kata menurut jumlah, dan `%1$,d` mengatur pemisah ribuan.
- `generateLocaleConfig` dan `resources.properties` memberi pilihan bahasa per aplikasi di Android 13 ke atas.
- Folder terjemahan bahasa Indonesia bernama `values-in`.
- Lint menemukan teks yang belum diterjemahkan.

## Kode lengkap

Klik nama file untuk melihat isinya. File lain sama seperti di artikel sebelumnya.

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "kartu-profil-bahasa/app/src/main/java/id/belajarandroid/profil/MainActivity.kt"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "kartu-profil-bahasa/app/src/main/res/values/strings.xml"
    ```

??? example "strings.xml (Inggris)"
    ```xml title="res/values-en/strings.xml"
    --8<-- "kartu-profil-bahasa/app/src/main/res/values-en/strings.xml"
    ```

??? example "resources.properties"
    ```properties title="res/resources.properties"
    --8<-- "kartu-profil-bahasa/app/src/main/res/resources.properties"
    ```

??? example "build.gradle.kts (Module :app)"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kartu-profil-bahasa/app/build.gradle.kts"
    ```

## Referensi

- [Mendukung berbagai bahasa](https://developer.android.com/training/basics/supporting-devices/languages)
- [Melokalkan aplikasi](https://developer.android.com/guide/topics/resources/localization)
- [Bahasa per aplikasi](https://developer.android.com/guide/topics/resources/app-languages)
- [String dan plurals](https://developer.android.com/guide/topics/resources/string-resource)
- [Translations Editor](https://developer.android.com/studio/write/translations-editor)
