# Tema Gelap dan Ukuran Layar

Aplikasi yang sama dipakai siang dan malam, di HP kecil dan di tablet. Untungnya, Android bisa memilih file resource yang cocok sendiri. Kita coba di aplikasi cuaca:

=== "Terang"

    ![Aplikasi cuaca dalam tema terang](../../assets/images/java/cuaca-terang.png){ width="270" }

=== "Gelap"

    ![Aplikasi cuaca dalam tema gelap](../../assets/images/java/cuaca-gelap.png){ width="270" }

=== "Pilih tema"

    ![Dialog pilihan Ikuti sistem, Terang, dan Gelap](../../assets/images/java/cuaca-pilih-tema.png){ width="270" }

=== "Mendatar"

    ![Kartu cuaca di kiri dan ramalan di kanan](../../assets/images/java/cuaca-mendatar.png){ width="572" }

**Yang akan kamu pelajari:**

- menyediakan warna untuk tema gelap
- memakai warna lewat atribut tema
- memberi pilihan tema kepada pengguna
- membuat layout berbeda untuk layar lebar

## Resource menurut keadaan

Akhiran di nama folder disebut **qualifier**. Android memilih folder yang paling cocok dengan keadaan HP:

| Folder | Dipakai saat |
|---|---|
| `values/` | Tidak ada yang lebih cocok |
| `values-night/` | Tema gelap |
| `values-w600dp/` | Lebar layar yang tersedia minimal 600dp |
| `layout-w600dp/` | Sama, untuk layout |

Kode Java-nya tidak perlu tahu file mana yang dipakai.

Di panel **Android**, folder dengan qualifier tidak tampil terpisah. Filenya dikelompokkan, dengan qualifier di dalam kurung:

![File colors, dimens, dan activity_main proyek Cuaca Java di panel Android, masing-masing dengan versi night atau w600dp](../../assets/images/java/studio-cuaca-java-file.png)

## Tema gelap

Buat proyek **Empty Views Activity** bernama `Cuaca Java` dengan package `id.belajarandroid.cuacajava`, lalu aktifkan View Binding.

Nama warnanya sama di kedua file, hanya nilainya berbeda:

```xml title="values/colors.xml"
--8<-- "cuaca-java/app/src/main/res/values/colors.xml:1:6"
```

```xml title="values-night/colors.xml"
--8<-- "cuaca-java/app/src/main/res/values-night/colors.xml:1:6"
```

Beri nama menurut kegunaannya, bukan warnanya. Nama seperti `biru_muda` menyesatkan kalau di tema gelap isinya biru tua.

### Lewat tema, bukan langsung

Warna itu dipasang ke tema:

```xml title="values/themes.xml"
--8<-- "cuaca-java/app/src/main/res/values/themes.xml:1:10"
```

Lalu dipakai di layout dengan `?attr/`:

```xml title="layout/kartu_sekarang.xml"
--8<-- "cuaca-java/app/src/main/res/layout/kartu_sekarang.xml:2:38"
```

`?attr/colorPrimaryContainer` artinya "warna wadah menurut tema sekarang". Setiap warna latar punya pasangan `colorOn...` untuk teks di atasnya. Pakai pasangannya supaya teks selalu terbaca.

Tema induknya, `Theme.Material3.DayNight`, sudah menyediakan versi gelap untuk warna lain, seperti latar belakang dan dialog.

!!! warning "Penyebab teks hilang di tema gelap"
    Biasanya karena warna ditulis langsung, misalnya `android:textColor="#000000"`. Latarnya ikut menjadi gelap, sedangkan teksnya tetap hitam.

### Pilihan pengguna

```java title="MainActivity.java"
--8<-- "cuaca-java/app/src/main/java/id/belajarandroid/cuacajava/MainActivity.java:19:23"
```

```java title="MainActivity.java"
--8<-- "cuaca-java/app/src/main/java/id/belajarandroid/cuacajava/MainActivity.java:47:55"
```

`setDefaultNightMode` membuat ulang Activity supaya warnanya diganti. Jadikan **Ikuti sistem** sebagai pilihan awal.

!!! note "Pilihannya belum disimpan"
    Setelah aplikasi ditutup dan prosesnya berakhir, pilihan kembali ke **Ikuti sistem**. Cara menyimpannya dibahas di [SharedPreferences](../data-lokal/sharedpreferences.md).

## Layar lebar

HP yang diputar mendatar punya banyak ruang ke samping dan sedikit ke bawah. Karena itu kita buat dua susunan dari potongan yang sama.

Potongannya ditulis sekali, `kartu_sekarang.xml` dan `daftar_hari.xml`, lalu dipanggil dengan `<include>`. Di layar sempit, keduanya bertumpuk:

```xml title="layout/activity_main.xml"
--8<-- "cuaca-java/app/src/main/res/layout/activity_main.xml:18:39"
```

Di layar lebar, keduanya bersebelahan dan bisa digulir sendiri-sendiri:

```xml title="layout-w600dp/activity_main.xml"
--8<-- "cuaca-java/app/src/main/res/layout-w600dp/activity_main.xml:18:49"
```

Untuk membuatnya, klik kanan `res` > **New > Android Resource File**, pilih tipe **Layout**, lalu tambahkan qualifier **Screen Width** dengan nilai 600.

`id` di kedua layout harus sama. View Binding menggabungkan keduanya menjadi satu class, dan `<include>` yang punya `id` menjadi binding di dalam binding: `binding.besok.teksHari`.

Versi layar sempit di mode **Split**:

![activity_main.xml proyek Cuaca Java di mode Split dengan kartu cuaca di atas daftar hari](../../assets/images/java/studio-cuaca-java.png)

### Ukuran yang ikut menyesuaikan

```xml title="values/dimens.xml"
--8<-- "cuaca-java/app/src/main/res/values/dimens.xml:1:4"
```

```xml title="values-w600dp/dimens.xml"
--8<-- "cuaca-java/app/src/main/res/values-w600dp/dimens.xml:1:4"
```

### Kenapa `w600dp`, bukan `land` atau nama tablet?

Yang penting adalah ruang yang tersedia, bukan jenis perangkatnya. Tablet dalam mode layar terbagi bisa sesempit HP, dan HP lipat berubah lebar saat dibuka.

| Qualifier | Artinya |
|---|---|
| `w600dp` | Lebar yang tersedia sekarang, berubah saat diputar |
| `sw600dp` | Sisi terpendek layar, tidak berubah saat diputar |
| `land` | Posisi mendatar, seberapa pun lebarnya |

!!! info "Jangan mengunci posisi layar"
    Untuk aplikasi dengan `targetSdk` 37, Android mengabaikan kunci posisi (`screenOrientation`) di layar yang sisi terpendeknya 600dp atau lebih. Siapkan kedua posisi sejak awal.

## Percobaan

| Langkah | Hasil |
|---|---|
| **TEMA > Gelap** | Warna langsung berganti |
| **TEMA > Ikuti sistem**, lalu ubah tema di Quick Settings | Aplikasi ikut berubah |
| Putar HP | Kartu dan ramalan bersebelahan, angka suhu membesar |

Di Android Studio, kamu bisa melihat semuanya tanpa menjalankan aplikasi. Buka layout di mode **Split**, lalu ganti tema dan perangkat dari bilah di atas pratinjau.

## Kalau ada masalah

- **Warna tidak berubah di tema gelap:** nama warna di `values-night` harus sama persis.
- **Ikon status bar tidak terbaca:** tambahkan `windowLightStatusBar` seperti di `themes.xml` di atas.
- **`NullPointerException` di posisi mendatar saja:** ada `id` yang hanya ditulis di salah satu layout.
- **Dialog tema tertutup saat HP diputar:** itu sifat dialog biasa. Pakai `DialogFragment` kalau perlu.

## Latihan

1. Buat latar kartu berbeda untuk tema gelap tanpa mengubah Java atau layout.
2. Tampilkan dua kolom mulai lebar 840dp saja.

??? success "Petunjuk"
    1. Ubah `wadah` dan `di_atas_wadah` di `values-night/colors.xml`.
    2. Ganti nama foldernya menjadi `layout-w840dp`. HP yang lebarnya kurang dari itu saat mendatar akan memakai susunan bertumpuk.

## Ringkasan

- Qualifier di nama folder memilih resource menurut keadaan HP.
- Pakai `?attr/` dengan pasangan `colorOn...` supaya aman di kedua tema.
- Atur layout menurut lebar yang tersedia, bukan jenis perangkat.

Berikutnya: [WebView](webview.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "cuaca-java/app/src/main/java/id/belajarandroid/cuacajava/MainActivity.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "cuaca-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout-w600dp/activity_main.xml"
    ```xml title="layout-w600dp/activity_main.xml"
    --8<-- "cuaca-java/app/src/main/res/layout-w600dp/activity_main.xml"
    ```

??? example "layout/daftar_hari.xml"
    ```xml title="layout/daftar_hari.xml"
    --8<-- "cuaca-java/app/src/main/res/layout/daftar_hari.xml"
    ```

??? example "layout/kartu_sekarang.xml"
    ```xml title="layout/kartu_sekarang.xml"
    --8<-- "cuaca-java/app/src/main/res/layout/kartu_sekarang.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "cuaca-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/colors.xml"
    ```xml title="values/colors.xml"
    --8<-- "cuaca-java/app/src/main/res/values/colors.xml"
    ```

??? example "values/dimens.xml"
    ```xml title="values/dimens.xml"
    --8<-- "cuaca-java/app/src/main/res/values/dimens.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "cuaca-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "cuaca-java/app/src/main/res/values/themes.xml"
    ```

??? example "values-night/colors.xml"
    ```xml title="values-night/colors.xml"
    --8<-- "cuaca-java/app/src/main/res/values-night/colors.xml"
    ```

??? example "values-w600dp/dimens.xml"
    ```xml title="values-w600dp/dimens.xml"
    --8<-- "cuaca-java/app/src/main/res/values-w600dp/dimens.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "cuaca-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "cuaca-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "cuaca-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/cuaca-java`](https://github.com/topekox/materi-android/tree/main/android/cuaca-java).

## Referensi

- [Implement dark theme](https://developer.android.com/develop/ui/views/theming/darktheme)
- [App resources overview](https://developer.android.com/guide/topics/resources/providing-resources)
- [Support different screen sizes](https://developer.android.com/develop/ui/views/layout/responsive-adaptive-design-with-views)
