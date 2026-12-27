# Proyek Mini: Kalkulator

Proyek ini menggabungkan materi Bab 4 menjadi aplikasi yang benar-benar bisa dipakai: kalkulator dengan riwayat, tema gelap, dan tampilan mendatar.

=== "Terang"

    ![Kalkulator menampilkan 12.500 kali 3 tambah 750 dengan hasil sementara 38.250](../assets/images/compose/kalkulator-hitung.png){ width="270" }

=== "Gelap"

    ![Kalkulator yang sama dengan tema gelap](../assets/images/compose/kalkulator-gelap.png){ width="270" }

=== "Pesan kesalahan"

    ![Hitungan 8 dibagi 0 dengan pesan Tidak bisa dibagi nol](../assets/images/compose/kalkulator-nol.png){ width="270" }

=== "Mendatar"

    ![Hitungan di kiri dan papan tombol di kanan](../assets/images/compose/kalkulator-datar.png){ width="572" }

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Fungsi tampilan dan preview | [Composable dan Preview](composable-dan-preview.md) |
| Papan tombol dengan `weight` | [Layout](layout.md) |
| Hitungan yang tidak hilang | [State dan ViewModel](state-dan-viewmodel.md) |
| Riwayat | [Daftar](daftar-lazy.md) |
| Tema gelap dan posisi mendatar | [Tema dan Ukuran Layar](tema-dan-ukuran-layar.md) |

Kalkulator teks di Bab 2 hanya menghitung dua angka. Kali ini, pengguna bisa menulis `2 + 3 × 4`, dan hasilnya harus 14, bukan 20.

## Rancangan

```mermaid
flowchart LR
    A[Tombol ditekan] --> B[ViewModel]
    B --> C["Kalkulator.tekan()"]
    C -->|"="| D["hitung()"]
    D --> C
    C --> E[Keadaan baru]
    E --> F[Layar digambar ulang]
```

Kunci rancangannya: **otak kalkulator tidak mengenal Android**. `Kalkulator.kt` dan `Hitung.kt` hanya berisi Kotlin biasa, jadi bisa diuji dalam hitungan detik tanpa emulator.

| File | Tugasnya |
|---|---|
| `Hitung.kt` | Menghitung dan merapikan angka |
| `Kalkulator.kt` | Menentukan akibat setiap tombol |
| `KalkulatorViewModel.kt` | Menyimpan keadaan |
| `PapanTombol.kt` | Tombol-tombol |
| `LayarKalkulator.kt` | Menyusun layar |
| `ui/theme/` | Warna, huruf, dan bentuk |

Semua hitungan disimpan sebagai satu teks yang disebut **ekspresi**, misalnya `12500×3+750`.

## 1. Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Kalkulator` |
| Package name | `id.belajarandroid.kalkulator` |
| Minimum SDK | API 24 |

Tambahkan dua library: [`lifecycle-viewmodel-compose`](state-dan-viewmodel.md#1-tambahkan-library) dan [`adaptive`](tema-dan-ukuran-layar.md#menyiapkan-proyek). Untuk tema, pakai folder `ui/theme` dari Cuaca Kota, lalu ganti nama package dan nama temanya menjadi `KalkulatorTheme`. Salin juga ikon `ic_tema.xml`.

![Panel Android berisi Hitung.kt, Kalkulator.kt, KalkulatorViewModel.kt, LayarKalkulator.kt, MainActivity, dan PapanTombol.kt](../assets/images/compose/studio-kalkulator-file.png)

## 2. Menghitung

### Mengapa BigDecimal?

`Double` menyimpan pecahan dalam bentuk biner, sehingga sebagian nilainya tidak tepat:

```kotlin
println(0.1 + 0.2)                             // 0.30000000000000004
println(BigDecimal("0.1") + BigDecimal("0.2")) // 0.3
```

Kalkulator tidak boleh menampilkan hasil seperti yang pertama. `BigDecimal` menghitung per angka desimal, seperti kita menghitung di kertas. Buat dari teks (`"0.1"`), bukan dari `Double`, supaya nilainya tepat sejak awal.

### Kemungkinan hasil

Tidak semua hitungan menghasilkan angka. `sealed interface` mendaftar semua kemungkinannya:

```kotlin title="Hitung.kt"
sealed interface Hasil {
    data class Angka(val nilai: BigDecimal) : Hasil
    data object BelumLengkap : Hasil
    data object BagiNol : Hasil
    data object TerlaluBesar : Hasil
}
```

Saat hasilnya diperiksa dengan `when`, Kotlin memberi tahu kalau ada kemungkinan yang terlewat.

### Urutan operasi

`2 + 3 × 4` dihitung dalam tiga langkah:

| Langkah | Angka | Operator |
|---|---|---|
| Pisahkan | `2` `3` `4` | `+` `×` |
| Kali dan bagi dulu | `2` `12` | `+` |
| Tambah dan kurang | `14` | |

```kotlin title="Hitung.kt"
var i = 0
while (i < operator.size) {
    if (operator[i] == '×' || operator[i] == '÷') {
        // hitung angka[i] dengan angka[i + 1], simpan di angka[i]
        angka.removeAt(i + 1)
        operator.removeAt(i)
    } else {
        i++
    }
}
```

`i` hanya bertambah kalau operatornya dilewati. Setelah dua angka digabung, operator berikutnya bergeser ke posisi `i`, jadi posisinya harus diperiksa lagi.

Pembagian bisa tidak ada habisnya, misalnya 1 ÷ 3. Karena itu, `divide` diberi batas ketelitian `MathContext.DECIMAL128`. Tanpa batas, `BigDecimal` melempar kesalahan.

### Merapikan angka

Di dalam aplikasi, angka ditulis `12500.5`. Di layar, pembaca Indonesia mengharapkan `12.500,5`. Fungsi `rapikan` mengubahnya **hanya untuk ditampilkan**. Ekspresi aslinya tidak pernah berisi titik ribuan, sehingga tetap mudah dihitung.

## 3. Menentukan akibat setiap tombol

```kotlin title="Kalkulator.kt"
data class Kalkulator(
    val ekspresi: String = "",
    val selesai: Boolean = false,
    val pesan: String? = null,
    val riwayat: List<String> = emptyList()
) {
    fun tekan(tombol: Tombol): Kalkulator { /* ... */ }
}
```

`tekan` tidak mengubah objeknya. Fungsi itu mengembalikan `Kalkulator` baru lewat `copy`.

Bagian tersulit dari kalkulator bukan menghitung, melainkan masukan yang tidak terduga:

| Ditekan | Yang terjadi |
|---|---|
| `0` `0` `7` | Menjadi `7` |
| `,` `,` `5` | Menjadi `0,5` |
| `5` `+` `×` | Operator terakhir yang dipakai: `5 ×` |
| `×` di awal | Diabaikan |
| `−` di awal | Boleh, untuk angka negatif |
| Angka setelah `=` | Memulai hitungan baru |
| Operator setelah `=` | Melanjutkan dari hasilnya |

Contohnya, saat operator ditekan:

```kotlin title="Kalkulator.kt"
private fun tambahOperator(simbol: Char): Kalkulator {
    val awal = ekspresi.removeSuffix(".")
    return when {
        awal.isEmpty() || awal == "−" -> copy(ekspresi = if (simbol == '−') "−" else "")
        awal.last() in OPERATOR -> copy(ekspresi = awal.dropLast(1) + simbol)
        awal.length >= PANJANG_MAKSIMAL -> this
        else -> copy(ekspresi = awal + simbol, selesai = false)
    }
}
```

!!! note "Tanda kurang yang benar"
    Simbol `−` di sini bukan tanda hubung `-` di keyboard. Bentuknya lebih lebar dan sejajar dengan `+`. Salin dari kode, dan jangan mencampur keduanya.

## 4. Menguji sebelum membuat tampilan

Karena otaknya hanya Kotlin biasa, kita bisa mengujinya sekarang. Fungsi kecil ini menekan tombol satu per satu dari sebuah teks:

```kotlin title="KalkulatorTest.kt"
@Test
fun kaliDanBagiDidahulukan() {
    assertEquals("14", tampil("2+3×4="))
    assertEquals("7", tampil("10−6÷2="))
    assertEquals("8", tampil("8÷2×2="))
}

@Test
fun masukanAnehTidakMerusak() {
    assertEquals("5 ×", tampil("5+−×"))
    assertEquals("0,5", tampil(",,5"))
    assertEquals("7", tampil("007"))
}
```

Klik kanan `KalkulatorTest`, lalu pilih **Run**. Kedelapan test di [Kode lengkap](#kode-lengkap) harus hijau sebelum kamu melanjutkan.

## 5. Menyimpan keadaan

```kotlin title="KalkulatorViewModel.kt"
fun tekan(tombol: Tombol) {
    val baru = _keadaan.value.tekan(tombol)
    _keadaan.value = baru
    simpanan[KUNCI_EKSPRESI] = baru.ekspresi
    // simpan juga selesai dan riwayat
}
```

`ViewModel`-nya pendek karena aturannya sudah ada di `Kalkulator`. `SavedStateHandle` menjaga hitungan saat aplikasi dihentikan sistem.

## 6. Membuat papan tombol

Tombol ditulis sebagai data, lalu digambar dengan dua perulangan:

```kotlin title="PapanTombol.kt"
private val barisTombol = listOf(
    listOf(
        IsiTombol("C", Tombol.Bersihkan, dibaca = "Bersihkan", lebar = 2f),
        IsiTombol("⌫", Tombol.Hapus, dibaca = "Hapus"),
        operator('÷', "Bagi")
    ),
    listOf(angka('7'), angka('8'), angka('9'), operator('×', "Kali")),
    // baris lainnya
)
```

```kotlin title="PapanTombol.kt" hl_lines="3 8 9"
for (baris in barisTombol) {
    Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (isi in baris) {
            TombolKalkulator(
                modifier = Modifier.weight(isi.lebar)
                    .fillMaxHeight(),
                // parameter lain
            )
        }
    }
}
```

- `weight(1f)` pada `Row` membagi tinggi sama rata.
- `weight(isi.lebar)` membuat tombol `C` dan `0` dua kali lebih lebar.
- `dibaca` dipasang sebagai `contentDescription`, supaya pembaca layar menyebut "Kali", bukan simbolnya.

Warnanya mengikuti peran: `primary` untuk `=`, `primaryContainer` untuk operator, dan `tertiaryContainer` untuk menghapus.

## 7. Menyusun layar

```kotlin title="LayarKalkulator.kt"
val ukuran = currentWindowAdaptiveInfo().windowSizeClass
val pendek = !ukuran.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)
```

Di Cuaca Kota, kita memeriksa **lebar**. Di sini yang menentukan adalah **tinggi**. HP mendatar terlalu pendek untuk menumpuk layar angka di atas lima baris tombol, jadi keduanya dibuat bersebelahan. Tablet yang tinggi tetap memakai susunan biasa.

Hitungan yang panjang mengecil sendiri supaya muat:

```kotlin title="LayarKalkulator.kt" hl_lines="3 4"
Text(
    text = rapikan(keadaan.ekspresi).ifEmpty { "0" },
    autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 44.sp),
    lineHeight = 1.2.em,
    maxLines = 3,
    textAlign = TextAlign.End
)
```

!!! warning "Angka yang bertumpuk"
    Versi pertama kami tidak memakai `lineHeight`. Semua unit test lolos, tetapi di emulator dua baris angka saling menimpa, karena jarak barisnya tetap 24 sp sementara hurufnya 52 sp. Satuan `em` membuat jarak baris mengikuti ukuran huruf. Jadi, unit test tidak menggantikan melihat aplikasinya langsung.

Riwayat memakai `LazyColumn` dengan `reverseLayout = true`, sehingga hitungan terbaru berada paling bawah, dekat dengan angka yang sedang ditulis.

Periksa semuanya di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi):

![Preview kalkulator terang, gelap, dan mendatar di Android Studio](../assets/images/compose/studio-kalkulator.png)

## 8. Mengganti tema

```kotlin title="MainActivity.kt"
// null berarti mengikuti tema HP.
var pilihanGelap by rememberSaveable { mutableStateOf<Boolean?>(null) }
val gelap = pilihanGelap ?: isSystemInDarkTheme()

KalkulatorTheme(darkTheme = gelap) {
    LayarKalkulator(saatGantiTema = { pilihanGelap = !gelap })
}
```

Selama tombolnya belum ditekan, aplikasi mengikuti HP. Pengaturan ikon status bar sama seperti di [artikel tema](tema-dan-ukuran-layar.md#ikon-status-bar-ikut-disesuaikan).

## 9. Menguji aplikasi

| Langkah | Hasil |
|---|---|
| `2 + 3 × 4 =` | 14 |
| `0,1 + 0,2 =` | 0,3 |
| `12500 × 3 + 750` | Hasil sementara 38.250 muncul sebelum `=` |
| Putar HP di tengah hitungan | Hitungan tetap ada, tombol pindah ke kanan |
| `8 ÷ 0 =` | "Tidak bisa dibagi nol" |
| Lalu hapus `0`, tekan `4 =` | 2 |
| Ganti tema | Warna dan ikon status bar ikut berganti |

Kami menjalankan semua langkah ini di emulator dengan menekan tombolnya. Kami juga mencoba tiga angka 12 digit sekaligus dan ukuran huruf dua kali lipat. Semuanya tetap terbaca.

## 10. Menyimpan ke Git

```bash
git add .
git commit -m "Selesaikan proyek Kalkulator"
```

Simpan proyek ini baik-baik. Di Bab 8, kita menyiapkannya untuk dirilis.

## Masalah yang sering muncul

??? question "Hasilnya 20, bukan 14"
    Hitungannya dikerjakan dari kiri ke kanan. Pastikan perulangan untuk `×` dan `÷` selesai sebelum penjumlahan dimulai.

??? question "Non-terminating decimal expansion"
    `divide` dipanggil tanpa `MathContext`. Tambahkan `MathContext.DECIMAL128`.

??? question "Operator kurang tidak dikenali"
    Tanda `-` dan `−` tercampur. Pakai `−` di semua tempat, kecuali saat diubah menjadi `BigDecimal`.

??? question "1 ÷ 3 =, lalu × 3 =, hasilnya 0,9999999999"
    Setelah `=`, yang dilanjutkan adalah hasil yang sudah dibulatkan menjadi 10 angka di belakang koma. Kalau ditulis sekaligus, `1 ÷ 3 × 3` menghasilkan 1.

??? question "Tombolnya sangat pendek saat HP diputar"
    Susunan bersebelahan tidak aktif. Periksa `isHeightAtLeastBreakpoint` dan tanda `!` di depannya.

## Tantangan

1. Tambahkan tombol **%** yang membagi angka terakhir dengan 100.
2. Tambahkan tombol **Hapus riwayat**.
3. Tekan sebuah riwayat untuk memakai hasilnya lagi.

??? success "Contoh jawaban nomor 1"
    Tambahkan `data object Persen : Tombol`, cabang `Tombol.Persen -> bersih.persen()`, lalu:

    ```kotlin
    private fun persen(): Kalkulator {
        val nilai = angkaTerakhir.toBigDecimalOrNull() ?: return this
        val awal = ekspresi.dropLast(angkaTerakhir.length)
        return copy(ekspresi = awal + nilai.movePointLeft(2).keTeks(), selesai = false)
    }
    ```

    Kecilkan tombol `C` supaya ada tempat:

    ```kotlin
    IsiTombol("C", Tombol.Bersihkan, dibaca = "Bersihkan"),
    IsiTombol("%", Tombol.Persen, dibaca = "Persen"),
    ```

    `200 × 15 %` menjadi `200 × 0,15`, hasilnya 30. Sebagian kalkulator menghitung `200 + 15 %` sebagai 230. Versi ini menghasilkan 200,15, karena persen selalu berarti "dibagi 100".

??? success "Contoh jawaban nomor 2"
    Tambahkan `data object HapusRiwayat : Tombol` dan cabangnya:

    ```kotlin
    Tombol.HapusRiwayat -> bersih.copy(riwayat = emptyList())
    ```

    Di `actions` milik `TopAppBar`:

    ```kotlin
    TextButton(
        onClick = { saatDitekan(Tombol.HapusRiwayat) },
        enabled = keadaan.riwayat.isNotEmpty()
    ) {
        Text(text = "Hapus riwayat")
    }
    ```

??? success "Contoh jawaban nomor 3"
    Tambahkan `data class Pakai(val catatan: String) : Tombol`, cabang `is Tombol.Pakai -> bersih.pakai(tombol.catatan)`, lalu:

    ```kotlin
    private fun pakai(catatan: String): Kalkulator {
        val hasil = catatan.substringAfter("= ").replace(".", "").replace(',', '.')
        return copy(ekspresi = hasil, selesai = true)
    }
    ```

    Titik ribuan dibuang dulu, baru koma diubah menjadi titik. Kalau urutannya dibalik, titik desimalnya ikut terbuang.

    Teruskan `saatDitekan` ke `LayarAngka`, lalu tambahkan ke `Text` riwayat, sebelum `padding`:

    ```kotlin
    .clickable { saatDitekan(Tombol.Pakai(catatan)) }
    ```

## Daftar periksa

- [ ] Perkalian dan pembagian didahulukan
- [ ] Pembagian dengan nol menampilkan pesan, bukan membuat aplikasi berhenti
- [ ] Semua unit test hijau
- [ ] Hitungan tetap ada saat HP diputar
- [ ] Tampilan nyaman di posisi tegak dan mendatar
- [ ] Tema gelap mudah dibaca, termasuk status bar

Bab 4 selesai. Kamu sudah bisa membuat aplikasi Compose yang lengkap. Namun, riwayat kalkulator hilang setelah aplikasi ditutup. Cara menyimpannya secara permanen ada di [Bab 5: Data Lokal](../data-lokal/index.md).

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "Hitung.kt"
    ```kotlin title="Hitung.kt"
    --8<-- "kalkulator/app/src/main/java/id/belajarandroid/kalkulator/Hitung.kt"
    ```

??? example "Kalkulator.kt"
    ```kotlin title="Kalkulator.kt"
    --8<-- "kalkulator/app/src/main/java/id/belajarandroid/kalkulator/Kalkulator.kt"
    ```

??? example "KalkulatorViewModel.kt"
    ```kotlin title="KalkulatorViewModel.kt"
    --8<-- "kalkulator/app/src/main/java/id/belajarandroid/kalkulator/KalkulatorViewModel.kt"
    ```

??? example "PapanTombol.kt"
    ```kotlin title="PapanTombol.kt"
    --8<-- "kalkulator/app/src/main/java/id/belajarandroid/kalkulator/PapanTombol.kt"
    ```

??? example "LayarKalkulator.kt"
    ```kotlin title="LayarKalkulator.kt"
    --8<-- "kalkulator/app/src/main/java/id/belajarandroid/kalkulator/LayarKalkulator.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "kalkulator/app/src/main/java/id/belajarandroid/kalkulator/MainActivity.kt"
    ```

??? example "KalkulatorTest.kt"
    ```kotlin title="KalkulatorTest.kt"
    --8<-- "kalkulator/app/src/test/java/id/belajarandroid/kalkulator/KalkulatorTest.kt"
    ```

??? example "Color.kt"
    ```kotlin title="ui/theme/Color.kt"
    --8<-- "kalkulator/app/src/main/java/id/belajarandroid/kalkulator/ui/theme/Color.kt"
    ```

??? example "Type.kt"
    ```kotlin title="ui/theme/Type.kt"
    --8<-- "kalkulator/app/src/main/java/id/belajarandroid/kalkulator/ui/theme/Type.kt"
    ```

??? example "Shape.kt"
    ```kotlin title="ui/theme/Shape.kt"
    --8<-- "kalkulator/app/src/main/java/id/belajarandroid/kalkulator/ui/theme/Shape.kt"
    ```

??? example "Theme.kt"
    ```kotlin title="ui/theme/Theme.kt"
    --8<-- "kalkulator/app/src/main/java/id/belajarandroid/kalkulator/ui/theme/Theme.kt"
    ```

??? example "ic_tema.xml"
    ```xml title="res/drawable/ic_tema.xml"
    --8<-- "kalkulator/app/src/main/res/drawable/ic_tema.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kalkulator/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kalkulator/gradle/libs.versions.toml"
    ```

## Referensi

- [BigDecimal](https://developer.android.com/reference/java/math/BigDecimal)
- [Teks di Compose](https://developer.android.com/develop/ui/compose/text)
- [Kelas ukuran jendela](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes)
