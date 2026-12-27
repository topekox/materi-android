# Mengenal Jetpack Compose

Sebelum membuat tampilan, kita kenali dulu alatnya. Artikel ini menjawab tiga pertanyaan: apa itu Jetpack Compose, mengapa kita memakainya, dan apa bedanya dengan XML yang masih banyak ditemui di tutorial lain.

Setelah membaca artikel ini, kamu bisa:

- menjelaskan Jetpack Compose dengan kata-katamu sendiri
- menyebutkan alasan memilih Compose untuk aplikasi baru
- membedakan kode Compose dan kode XML
- menentukan kapan XML masih perlu dipelajari

!!! info "Sebelum mulai"
    Kamu hanya perlu mengenal [variabel dan fungsi Kotlin](../kotlin/fungsi-dan-lambda.md). Kode di artikel ini cukup dibaca dan dibandingkan. Cara menulisnya dibahas mulai artikel berikutnya.

## Apa itu Jetpack Compose?

Setiap aplikasi punya dua bagian besar:

- **Tampilan**, yaitu yang dilihat dan ditekan pengguna: teks, tombol, gambar, daftar. Sering disebut UI (*user interface*).
- **Logika**, yaitu yang bekerja di belakangnya: menghitung, menyimpan, mengambil data.

**Jetpack Compose** adalah alat resmi dari Google untuk membuat bagian tampilan aplikasi Android dengan bahasa Kotlin.

Namanya terdiri dari dua kata:

| Kata | Artinya |
|---|---|
| Jetpack | Kumpulan library resmi dari Google untuk aplikasi Android |
| Compose | "Menyusun". Tampilan disusun dari potongan-potongan kecil |

Potongan kecil itu berupa fungsi yang disebut **composable**. Ini contohnya:

```kotlin
@Composable
fun Sapaan() {
    Column {
        Text(text = "Halo!")
        Button(onClick = { /* yang dilakukan saat ditekan */ }) {
            Text(text = "Mulai")
        }
    }
}
```

Bacanya seperti kalimat: susun ke bawah (`Column`), isinya sebuah teks dan sebuah tombol.

Bayangkan mainan balok. `Text` dan `Button` adalah balok yang sudah jadi. Kita menyusunnya menjadi `Sapaan`, lalu `Sapaan` sendiri menjadi balok baru yang bisa dipakai di layar mana pun.

## Sebelum Compose: XML dan Views

Android sudah ada jauh sebelum Compose. Cara lamanya memakai **Views**, dan tampilannya ditulis di file **XML**.

XML adalah format teks yang memakai tanda `< >`, mirip HTML pada halaman web. Sebuah teks ditulis seperti ini:

```xml
<TextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Halo!" />
```

XML hanya menggambarkan tampilan awal. Untuk mengubah isinya saat aplikasi berjalan, kita tetap menulis kode Kotlin di file lain. Jadi, satu layar biasanya terbagi di dua file dengan dua bahasa.

!!! note "XML tidak hilang sepenuhnya"
    Proyek Compose tetap punya file XML, misalnya `AndroidManifest.xml`, `strings.xml`, dan ikon di folder `drawable`. Yang digantikan Compose hanya XML untuk **tata letak layar**.

## Membandingkan aplikasi yang sama

Perbedaannya paling mudah dilihat dengan contoh. Kami membuat penghitung minum air dua kali, satu dengan XML dan satu dengan Compose. Setiap tombol ditekan, angkanya bertambah. Setelah delapan gelas, muncul tulisan "Target tercapai!"

=== "Versi XML"

    ![Versi XML menampilkan 8 dari 8 gelas, Target tercapai, dan tombol abu-abu](../assets/images/compose/banding-xml.png){ width="270" }

=== "Versi Compose"

    ![Versi Compose menampilkan isi yang sama dengan tombol biru membulat](../assets/images/compose/banding-compose.png){ width="270" }

Cara kerjanya sama. Gaya tombolnya berbeda karena versi XML ini memakai tombol bawaan Android, sedangkan versi Compose memakai Material 3. Tombol XML juga bisa dibuat bergaya Material dengan library tambahan.

### Menyusun tampilannya

=== "XML"

    ```xml title="res/layout/activity_minum.xml"
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:gravity="center"
        android:orientation="vertical">

        <TextView
            android:id="@+id/teksJumlah"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:textSize="28sp" />

        <TextView
            android:id="@+id/teksSelesai"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/target_tercapai"
            android:visibility="gone" />

        <Button
            android:id="@+id/tombolMinum"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/minum_segelas" />

    </LinearLayout>
    ```

=== "Compose"

    ```kotlin title="ComposeActivity.kt"
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "$jumlah dari 8 gelas", fontSize = 28.sp)
        if (jumlah >= 8) {
            Text(text = "Target tercapai!")
        }
        Button(onClick = { jumlah++ }) {
            Text(text = "Minum segelas")
        }
    }
    ```

Perhatikan tulisan "Target tercapai!" Di XML, tulisan itu selalu ada, tetapi disembunyikan dengan `visibility="gone"`. Di Compose, tulisannya memang baru dibuat **jika** jumlahnya sudah delapan, dengan `if` biasa.

### Memperbarui tampilannya

=== "XML"

    ```kotlin title="XmlActivity.kt"
    teksJumlah = findViewById(R.id.teksJumlah)
    teksSelesai = findViewById(R.id.teksSelesai)
    val tombolMinum = findViewById<Button>(R.id.tombolMinum)

    tombolMinum.setOnClickListener {
        jumlah++
        perbaruiTampilan()
    }

    // di luar onCreate
    private fun perbaruiTampilan() {
        teksJumlah.text = "$jumlah dari 8 gelas"
        teksSelesai.visibility = if (jumlah >= 8) View.VISIBLE else View.GONE
    }
    ```

=== "Compose"

    ```kotlin title="ComposeActivity.kt"
    var jumlah by remember { mutableIntStateOf(0) }
    ```

Di versi XML, kita melakukan tiga pekerjaan sendiri:

1. **Mencari** setiap bagian layar dengan `findViewById`.
2. **Mengubah** datanya, `jumlah++`.
3. **Memerintah** setiap bagian layar supaya berubah, lewat `perbaruiTampilan()`.

Kalau langkah ketiga terlupa, datanya sudah 3, tetapi layarnya masih menulis 2. Semakin banyak bagian layarnya, semakin mudah ada yang terlewat.

Di versi Compose, kita cukup mengubah `jumlah`. Compose tahu bagian mana yang memakai nilai itu, lalu menggambarnya ulang.

## Memerintah atau menjelaskan

Itulah perbedaan terbesarnya, dan keduanya punya nama:

| | Imperatif (XML dan Views) | Deklaratif (Compose) |
|---|---|---|
| Kita menulis | **Langkah** mengubah tampilan | **Hasil** yang diinginkan |
| Saat data berubah | Kita memperbarui layar | Compose memperbarui layar |
| Seperti | Memandu sopir: "belok kiri, lalu kanan" | Memberi alamat tujuan |

```mermaid
flowchart TB
    subgraph X[XML dan Views]
        direction LR
        A1[Data berubah] --> A2[Kita mencari bagian layar] --> A3[Kita mengubahnya]
    end
    subgraph C[Compose]
        direction LR
        B1[Data berubah] --> B2[Compose menggambar ulang]
    end
    X ~~~ C
```

## Ringkasan perbedaannya

| | XML dan Views | Jetpack Compose |
|---|---|---|
| Bahasa tampilan | XML | Kotlin |
| Bahasa logika | Kotlin atau Java | Kotlin |
| File untuk satu layar | Biasanya dua atau lebih | Bisa satu |
| Potongan dasarnya | `TextView`, `Button`, `LinearLayout` | `Text`, `Button`, `Column` |
| Menampilkan sesuai syarat | Ubah `visibility` | `if` |
| Daftar panjang | `RecyclerView` dan adapter | `LazyColumn` |
| Melihat desain | Layout Editor | Compose Preview |

Android Studio bisa menampilkan desain keduanya tanpa menjalankan aplikasi:

=== "Compose"

    ![Android Studio dengan kode ComposeActivity.kt di kiri dan preview layar di kanan](../assets/images/compose/studio-banding-compose.png)

=== "XML"

    ![Android Studio dengan kode activity_minum.xml di kiri dan Layout Editor di kanan](../assets/images/compose/studio-banding-xml.png)

=== "Letak file"

    ![Panel Android berisi ComposeActivity.kt, XmlActivity, dan activity_minum.xml di folder layout](../assets/images/compose/studio-banding-file.png)

Di panel file, terlihat versi Compose hanya memakai `ComposeActivity.kt`. Versi XML memakai `XmlActivity` **dan** `activity_minum.xml`.

## Mengapa memakai Compose?

- **Direkomendasikan Google.** Compose adalah pilihan utama untuk aplikasi baru. Views tetap didukung, tetapi kini berada dalam mode pemeliharaan: hanya perbaikan penting, sedangkan fitur baru dibuat untuk Compose.
- **Satu bahasa.** Tampilan dan logika sama-sama Kotlin, jadi `if`, `for`, dan fungsi yang sudah kamu pelajari langsung terpakai.
- **Kesalahan lebih sedikit.** Layar mengikuti data, sehingga tidak ada bagian yang lupa diperbarui.
- **Mudah dipakai ulang.** Potongan tampilan hanyalah fungsi. Tinggal dipanggil lagi dengan data berbeda.
- **Cepat melihat hasil.** Preview menampilkan beberapa keadaan sekaligus, misalnya tema terang dan gelap.

### Kekurangannya

Supaya adil, Compose juga punya tantangan:

- Kamu perlu memahami **state**, yaitu data yang memengaruhi tampilan. Ini bagian yang paling sering membingungkan pemula, jadi kita membahasnya perlahan.
- Banyak tutorial dan proyek lama masih memakai XML. Kode dari sana tidak bisa langsung disalin.
- Library Compose terus berkembang, sehingga sebagian contoh di internet cepat usang.

## Perlukah belajar XML?

| Keadaanmu | Saran |
|---|---|
| Baru mulai dan membuat aplikasi sendiri | Pelajari Compose dulu |
| Bekerja dengan aplikasi yang sudah lama | Pelajari keduanya |
| Mengikuti tutorial lama | Kenali dasar XML supaya bisa membacanya |

Keduanya juga bisa dipakai bersama. `ComposeView` menempatkan Compose di dalam layar XML, dan `AndroidView` menempatkan komponen lama di dalam Compose. Karena itu, aplikasi lama bisa pindah sedikit demi sedikit.

Di seri ini, Compose adalah jalur utama. XML dibahas terpisah di [Pelengkap: Views/XML](../views/index.md).

## Pertanyaan yang sering muncul

??? question "Apakah Compose bahasa pemrograman baru?"
    Bukan. Compose adalah library, dan bahasanya tetap Kotlin.

??? question "Apakah Compose bisa dipakai dengan Java?"
    Fungsi composable harus ditulis dengan Kotlin. Aplikasi yang sebagian kodenya Java tetap bisa memakai Compose di bagian yang ditulis dengan Kotlin.

??? question "Bagaimana mengenali proyek yang memakai XML?"
    Cari folder `res/layout`. Kalau isinya file seperti `activity_main.xml` dan Activity-nya memanggil `setContentView(R.layout...)`, tampilannya memakai XML. Proyek Compose memanggil `setContent { }`.

??? question "Template mana yang dipilih di Android Studio?"
    **Empty Activity** memakai Compose, sedangkan **Empty Views Activity** memakai XML.

??? question "Mengapa angkanya kembali ke 0 saat HP diputar?"
    Kedua versi memang begitu, karena contohnya dibuat sesederhana mungkin. Cara mempertahankannya dibahas di [State dan ViewModel](state-dan-viewmodel.md).

## Latihan

1. Baca `LayarMinum` di [Kode lengkap](#kode-lengkap). Bagian mana yang harus diubah supaya targetnya menjadi 10 gelas?
2. Tentukan imperatif atau deklaratif: "Sembunyikan tombol Bayar", dan "Tombol Bayar tampil kalau keranjang berisi."

??? success "Contoh jawaban nomor 1"
    Dua tempat: tulisan `"$jumlah dari 8 gelas"` dan syarat `if (jumlah >= 8)`. Lebih rapi lagi kalau angkanya disimpan sekali, misalnya `val target = 10`, lalu dipakai di kedua tempat.

??? success "Contoh jawaban nomor 2"
    Kalimat pertama imperatif, karena berupa perintah. Kalimat kedua deklaratif, karena menjelaskan kapan tombolnya tampil.

## Ringkasan

- Jetpack Compose adalah alat resmi Google untuk membuat tampilan Android dengan Kotlin.
- Tampilan disusun dari fungsi kecil yang disebut composable.
- Dengan XML, kita memerintah layar supaya berubah. Dengan Compose, kita menjelaskan hasilnya untuk data tertentu.
- Compose adalah pilihan untuk aplikasi baru. XML tetap berguna untuk merawat aplikasi lama.

Berikutnya, kita membuat composable pertama di [Composable dan Preview](composable-dan-preview.md).

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "ComposeActivity.kt"
    ```kotlin title="ComposeActivity.kt"
    --8<-- "xml-vs-compose/app/src/main/java/id/belajarandroid/banding/ComposeActivity.kt"
    ```

??? example "XmlActivity.kt"
    ```kotlin title="XmlActivity.kt"
    --8<-- "xml-vs-compose/app/src/main/java/id/belajarandroid/banding/XmlActivity.kt"
    ```

??? example "activity_minum.xml"
    ```xml title="res/layout/activity_minum.xml"
    --8<-- "xml-vs-compose/app/src/main/res/layout/activity_minum.xml"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "xml-vs-compose/app/src/main/res/values/strings.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "xml-vs-compose/app/src/main/AndroidManifest.xml"
    ```

## Referensi

- [Compose-first](https://developer.android.com/develop/ui/compose/why-adopt)
- [Cara berpikir di Compose](https://developer.android.com/develop/ui/compose/mental-model)
- [Tata letak dengan Views](https://developer.android.com/develop/ui/views/layout/declaring-layout)
