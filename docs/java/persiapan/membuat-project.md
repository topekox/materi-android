# Membuat Project Java

Kita akan membuat aplikasi Android pertama dengan Java: sebuah teks dan tombol yang menghitung sapaan.

=== "Saat dibuka"

    ![Teks Halo dari Java! dengan tombol Sapa di bawahnya](../../assets/images/java/halo-java-awal.png){ width="270" }

=== "Setelah diketuk 3 kali"

    ![Teks berubah menjadi Kamu sudah menyapa 3 kali](../../assets/images/java/halo-java-disapa.png){ width="270" }

**Yang akan kamu pelajari:**

- memilih template yang mendukung Java
- perbedaan program Java biasa dan aplikasi Android
- menghubungkan kode Java dengan tampilan XML
- menanggapi ketukan tombol

!!! info "Sebelum mulai"
    Kamu membutuhkan [Android Studio](../../persiapan/instalasi-android-studio.md) serta [emulator atau HP](../../persiapan/emulator-dan-perangkat-fisik.md). JDK tidak perlu dipasang terpisah, karena sudah ada di dalam Android Studio.

## Apa bedanya dengan program Java biasa?

Bahasanya sama, tetapi cara menjalankannya berbeda:

| | Program Java biasa | Aplikasi Android |
|---|---|---|
| Titik mulai | `public static void main` | `onCreate` di sebuah **Activity** |
| Siapa yang membuat objeknya | Kamu, dengan `new` | Android |
| Hasil build | File `.jar` | File `.apk` atau `.aab` |
| Yang menjalankan | JVM | Android Runtime (ART) |
| Tampilan | Swing, JavaFX, atau terminal | View dari file XML |

**Activity** adalah satu layar aplikasi. Kamu tidak pernah menulis `new MainActivity()`. Android yang membuatnya saat ikon aplikasi diketuk, lalu memanggil `onCreate`.

```mermaid
flowchart LR
    A[Ikon diketuk] --> B[Android membuat MainActivity]
    B --> C[onCreate dipanggil]
    C --> D[Layar tampil]
```

## Langkah 1: memilih template

Di halaman Welcome, klik **New Project**. Pilih **Phone and large screens**, lalu **Empty Views Activity**, dan klik **Next**.

![Daftar template New Project. Empty Views Activity ada di baris kedua, paling kanan](../../assets/images/persiapan/studio-wizard-template.png)

!!! warning "Jangan tertukar"
    Pada gambar, yang sedang tersorot adalah **Empty Activity**. Template itu memakai Compose dan hanya untuk Kotlin. Yang kamu butuhkan ada di baris kedua, paling kanan.

## Langkah 2: mengisi keterangan proyek

| Kolom | Isi |
|---|---|
| **Name** | `Halo Java` |
| **Package name** | `id.belajarandroid.halojava` |
| **Save location** | Folder pilihanmu |
| **Language** | **Java** |
| **Minimum SDK** | API 24 |
| **Build configuration language** | **Kotlin DSL** |

Dua kolom yang perlu diperhatikan:

- **Language** menentukan bahasa kodenya. Kalau kolom ini tidak ada, berarti templatenya salah.
- **Build configuration language** hanya untuk file pengaturan Gradle, bukan kode aplikasi. Kita memakai Kotlin DSL karena itu bawaan Android Studio. Isinya sederhana dan bisa dibaca tanpa belajar Kotlin.

Klik **Finish**, lalu tunggu sampai Gradle sync selesai. Penjelasan setiap kolom ada di [Membuat Project](../../dasar-android/membuat-project.md#langkah-3-mengisi-keterangan-proyek).

Sebelum mengubah apa pun, klik **Run** (segitiga hijau). Kalau **Hello World!** muncul, proyekmu siap.

## Langkah 3: menulis teks

Buka `app/res/values/strings.xml`:

```xml title="strings.xml"
--8<-- "halo-java/app/src/main/res/values/strings.xml"
```

Teks aplikasi disimpan di sini, bukan langsung di Java, supaya mudah diubah dan diterjemahkan. `%1$d` adalah tempat untuk sebuah angka, sama seperti di `String.format`.

## Langkah 4: menyusun tampilan

Buka `app/res/layout/activity_main.xml`, pindah ke mode **Code**, lalu ganti isinya:

```xml title="activity_main.xml"
--8<-- "halo-java/app/src/main/res/layout/activity_main.xml"
```

Yang penting untuk sekarang:

| Bagian | Artinya |
|---|---|
| `TextView`, `Button` | Komponen di layar. Keduanya class Java |
| `android:id="@+id/tombolSapa"` | Nama untuk dicari dari Java |
| `@string/sapa` | Mengambil teks dari `strings.xml` |
| `wrap_content` | Ukurannya mengikuti isi |
| `app:layout_constraint...` | Letaknya terhadap komponen lain atau tepi layar |

Aturan letaknya dibahas khusus di 10.3.

Pindah ke mode **Split** untuk melihat kode dan hasilnya bersebelahan. Gambar kanan yang berwarna biru adalah **Blueprint**, yaitu kerangka letak komponennya:

![activity_main.xml di mode Split dengan kode di kiri, tampilan dan Blueprint di kanan](../../assets/images/java/studio-halo-java.png)

### Warna ikon status bar

Tambahkan satu baris di `app/res/values/themes.xml`, supaya jam dan ikon di atas layar tetap terbaca di tema terang maupun gelap:

```xml title="themes.xml"
--8<-- "halo-java/app/src/main/res/values/themes.xml"
```

Kalau ada juga `values-night/themes.xml`, tulis baris yang sama di sana.

## Langkah 5: menulis kode Java

Buka `app/kotlin+java/id.belajarandroid.halojava/MainActivity.java`. Nama foldernya memang begitu, walaupun isinya hanya Java.

```java title="MainActivity.java"
--8<-- "halo-java/app/src/main/java/id/belajarandroid/halojava/MainActivity.java:13:36"
```

Baca dari atas ke bawah:

1. `extends AppCompatActivity` menjadikan class ini sebuah layar.
2. `super.onCreate(...)` wajib dipanggil. Tanpanya, aplikasi berhenti dengan error.
3. `enableEdgeToEdge` dan blok `ViewCompat` berasal dari template. Keduanya mencegah isi layar tertutup jam di atas dan tombol navigasi di bawah.
4. `setContentView` memasang tampilan dari XML.
5. `findViewById` mengambil komponen menurut `id`-nya.
6. `setOnClickListener` menerima lambda yang dijalankan setiap kali tombol diketuk.

!!! danger "Urutannya penting"
    `findViewById` harus dipanggil **setelah** `setContentView`. Kalau sebelumnya, hasilnya `null` dan aplikasi berhenti dengan `NullPointerException`.

??? question "Dari mana datangnya R?"
    `R` adalah class yang dibuat otomatis saat build. Isinya nomor untuk setiap file dan `id` di folder `res`. Dengan begitu, salah ketik seperti `R.id.tombolSpaa` langsung ketahuan sebelum aplikasi dijalankan.

??? question "Mengapa jumlahSapaan tidak ditulis di dalam onCreate?"
    Lambda di Java hanya boleh memakai variabel lokal yang nilainya tidak berubah. Karena angkanya bertambah, ia dijadikan field.

Sebelum menjalankan, cocokkan letak filenya di panel **Android**:

![Letak MainActivity dan activity_main.xml proyek Halo Java di panel Android](../../assets/images/java/studio-halo-java-file.png)

## Langkah 6: menjalankan

Klik **Run**, lalu ketuk **Sapa** beberapa kali.

Lewat terminal, dari folder proyek:

=== "macOS"

    ```bash
    ./gradlew installDebug
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat installDebug
    ```

=== "Linux"

    ```bash
    ./gradlew installDebug
    ```

!!! tip "Lewat terminal, Gradle perlu tahu letak JDK"
    Kalau muncul pesan `JAVA_HOME is not set`, jalankan saja dari Android Studio, atau arahkan `JAVA_HOME` ke JDK yang terpasang.

### Coba putar HP

Ketuk **Sapa** tiga kali, lalu putar HP. Teksnya kembali menjadi "Halo dari Java!".

Itu bukan kesalahanmu. Saat layar diputar, Android membuang Activity lama dan membuat yang baru, sehingga `jumlahSapaan` mulai lagi dari 0. Alasan dan cara mengatasinya dibahas di [Activity dan lifecycle](../dasar-android/activity-dan-lifecycle.md).

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| Tidak ada kolom **Language** | Templatenya **Empty Activity**. Kembali dan pilih **Empty Views Activity** |
| `cannot find symbol` pada `R` | Ada kesalahan di file XML. Perbaiki XML-nya, lalu build lagi |
| `cannot find symbol: enableEdgeToEdge` | Versi `androidx.core` terlalu lama. Pakai 1.17.0 atau yang lebih baru |
| Aplikasi langsung berhenti | Buka **Logcat** dan cari baris `Caused by`. Itu stack trace Java seperti biasa |
| Jam di atas layar tidak terlihat | `windowLightStatusBar` belum diatur di `themes.xml` |
| Tombol tidak bereaksi | `setOnClickListener` belum dipasang, atau `id`-nya tertukar |

## Latihan

1. Tambahkan tombol **Ulangi** yang mengembalikan hitungan ke 0.
2. Tampilkan teks khusus saat hitungannya mencapai 10.
3. Ganti lambda dengan *anonymous class* `View.OnClickListener`. Bentuk ini sering ditemui di proyek Java lama.

??? tip "Petunjuk nomor 3"
    ```java
    tombolSapa.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            // isi yang sama
        }
    });
    ```

## Ringkasan

- Untuk Java, pilih **Empty Views Activity** dan isi **Language** dengan **Java**.
- Aplikasi Android tidak punya `main`. Android membuat Activity, lalu memanggil `onCreate`.
- XML menyusun tampilan, dan Java mengaturnya lewat `id`.
- `R` menghubungkan keduanya.

Berikutnya: [Struktur Project dan Gradle](struktur-project-dan-gradle.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "halo-java/app/src/main/java/id/belajarandroid/halojava/MainActivity.java"
    ```

??? example "activity_main.xml"
    ```xml title="activity_main.xml"
    --8<-- "halo-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "strings.xml"
    ```xml title="strings.xml"
    --8<-- "halo-java/app/src/main/res/values/strings.xml"
    ```

??? example "themes.xml"
    ```xml title="themes.xml"
    --8<-- "halo-java/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "halo-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "halo-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "halo-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/halo-java`](https://github.com/topekox/materi-android/tree/main/android/halo-java). Nama dan versi library di proyekmu bisa sedikit berbeda, mengikuti versi Android Studio.

## Referensi

- [Membuat aplikasi Android pertama](https://developer.android.com/codelabs/build-your-first-android-app)
- [Menampilkan isi sampai ke tepi layar](https://developer.android.com/develop/ui/views/layout/edge-to-edge)
- [Pengantar Activity](https://developer.android.com/guide/components/activities/intro-activities)
