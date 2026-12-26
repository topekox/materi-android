# Variabel, Tipe Data, dan Konversi

Program perlu mengingat sesuatu, misalnya nama pengguna atau jumlah barang. Di Kotlin, nilai seperti itu disimpan dalam **variabel**.

Setelah membaca artikel ini, kamu bisa:

- memilih antara `val` dan `var`
- mengenali tipe data dasar
- mengubah nilai dari satu tipe ke tipe lain
- memahami pesan error tentang tipe data

!!! info "Sebelum mulai"
    Contoh dijalankan di modul `latihan-kotlin` dari artikel [Program pertama](program-pertama.md), dengan Kotlin 2.2.10. Buat satu file untuk setiap contoh, dan awali dengan `package id.belajarandroid.latihan`.

## val dan var

```kotlin title="Variabel.kt"
fun main() {
    val nama = "Budi"
    var umur = 20

    println("$nama berumur $umur tahun")

    umur = 21
    println("$nama berumur $umur tahun")
}
```

```text
Budi berumur 20 tahun
Budi berumur 21 tahun
```

| Kata kunci | Nilainya | Contoh |
|---|---|---|
| `val` | Tidak bisa diganti | Nama, tanggal lahir |
| `var` | Bisa diganti | Skor, jumlah barang |

Kalau `val` diisi ulang, kode tidak bisa dijalankan:

```kotlin
val nama = "Budi"
nama = "Ani"
```

```text
'val' cannot be reassigned.
```

!!! tip "Mulai dari val"
    Pakai `val` dulu, dan ganti ke `var` hanya kalau nilainya memang perlu berubah. Kode jadi lebih mudah dipahami, karena pembaca tahu nilai mana yang tetap.

### Memberi nama variabel

- Pakai **camelCase**: `namaLengkap`, `jumlahBarang`.
- Pilih nama yang menjelaskan isinya: `umur` lebih baik daripada `u`.
- Nama tidak boleh diawali angka atau memakai spasi.
- Huruf besar dan kecil dibedakan: `umur` tidak sama dengan `Umur`.

## Tipe data dasar

Setiap nilai punya tipe. Tipe menentukan apa yang bisa disimpan dan dilakukan dengan nilai itu.

| Tipe | Isinya | Contoh |
|---|---|---|
| `String` | Teks | `"Budi"` |
| `Char` | Satu karakter | `'B'` |
| `Int` | Bilangan bulat | `20` |
| `Long` | Bilangan bulat besar | `8_000_000_000` |
| `Double` | Bilangan desimal | `170.5` |
| `Float` | Bilangan desimal, ketelitian lebih rendah | `60.5f` |
| `Boolean` | Benar atau salah | `true`, `false` |

Tipe ditulis setelah nama variabel, dipisahkan titik dua:

```kotlin title="TipeData.kt"
fun main() {
    val nama: String = "Budi"
    val inisial: Char = 'B'
    val umur: Int = 20
    val pendudukDunia: Long = 8_000_000_000
    val tinggi: Double = 170.5
    val berat: Float = 60.5f
    val pelajar: Boolean = true

    println("Nama: $nama ($inisial)")
    println("Umur: $umur")
    println("Penduduk dunia: $pendudukDunia")
    println("Tinggi: $tinggi, berat: $berat")
    println("Pelajar: $pelajar")
}
```

```text
Nama: Budi (B)
Umur: 20
Penduduk dunia: 8000000000
Tinggi: 170.5, berat: 60.5
Pelajar: true
```

- `String` memakai kutip ganda, sedangkan `Char` memakai kutip tunggal.
- Garis bawah pada angka hanya untuk memudahkan membaca.
- Desimal ditulis dengan **titik**, bukan koma.

### Kotlin bisa menebak tipe

Tipe tidak harus ditulis. Kotlin menentukannya dari nilai awal, dan ini disebut **type inference**:

```kotlin
val kota = "Bandung"  // String
val umur = 20         // Int
val tinggi = 170.5    // Double
```

Setelah ditentukan, tipe sebuah variabel tidak bisa berubah, termasuk untuk `var`:

```kotlin
var umur = 20
umur = "dua"
```

```text
Assignment type mismatch: actual type is 'String', but 'Int' was expected.
```

### Int atau Long?

`Int` punya batas:

```kotlin title="BatasInt.kt"
fun main() {
    println("Int terkecil: ${Int.MIN_VALUE}")
    println("Int terbesar: ${Int.MAX_VALUE}")

    var angka = Int.MAX_VALUE
    angka = angka + 1
    println("Setelah ditambah 1: $angka")
}
```

```text
Int terkecil: -2147483648
Int terbesar: 2147483647
Setelah ditambah 1: -2147483648
```

Hasil penjumlahan yang melewati batas berubah menjadi angka yang salah, tanpa pesan error. Ini disebut **overflow**. Pakai `Long` kalau nilainya bisa lebih dari sekitar 2,1 miliar.

Untuk kebutuhan umum, pilih `Int` untuk bilangan bulat dan `Double` untuk desimal.

## Konversi tipe

Konversi mengubah nilai ke tipe lain. Kotlin tidak mengonversi isi variabel secara otomatis, bahkan dari `Int` ke `Long`:

```kotlin
val a: Int = 5
val b: Long = a
```

```text
Initializer type mismatch: expected 'Long', actual 'Int'.
```

Kita harus menulisnya dengan jelas, yaitu `a.toLong()`. Fungsi yang sering dipakai:

| Fungsi | Contoh | Hasil |
|---|---|---|
| `toInt()` | `"25".toInt()` | `25` |
| `toLong()` | `7.toLong()` | `7` |
| `toDouble()` | `"3.5".toDouble()` | `3.5` |
| `toString()` | `7.toString()` | `"7"` |
| `toBoolean()` | `"true".toBoolean()` | `true` |

### Teks dan angka itu berbeda

```kotlin title="Konversi.kt"
fun main() {
    val teksAngka = "25"
    val angka = teksAngka.toInt()

    println(teksAngka + 5)
    println(angka + 5)
}
```

```text
255
30
```

Pada `String`, tanda `+` **menyambung** teks. Pada `Int`, tanda `+` **menjumlahkan** angka.

### Hal yang perlu diwaspadai

- `9.99.toInt()` menghasilkan `9`. Bagian desimal dibuang, bukan dibulatkan.
- `"ya".toBoolean()` menghasilkan `false`. Hanya teks `true` yang menjadi `true`, tanpa membedakan huruf besar dan kecil.
- `"dua puluh".toInt()` menghentikan program dengan `NumberFormatException`.

## Konstanta

Nilai tetap yang sudah diketahui sejak awal bisa ditulis sebagai `const val`. Letaknya di luar fungsi, dan namanya memakai huruf besar:

```kotlin title="TotalBelanja.kt"
const val ONGKOS_KIRIM = 10_000

fun main() {
    print("Nama barang: ")
    val barang = readln()

    print("Harga: ")
    val harga = readln().toInt()

    print("Jumlah: ")
    val jumlah = readln().toInt()

    val total = harga * jumlah + ONGKOS_KIRIM
    println("Total untuk $barang: Rp$total")
}
```

```text
Nama barang: Buku
Harga: 25000
Jumlah: 3
Total untuk Buku: Rp85000
```

Tanda `*` berarti perkalian. Operator lainnya dibahas di [Operator](operator.md).

## Masalah yang sering muncul

??? question "'val' cannot be reassigned"
    Variabel dibuat dengan `val`, lalu diisi ulang. Ganti ke `var` kalau nilainya memang harus berubah.

??? question "Initializer type mismatch: expected 'Int', actual 'String'"
    Tipe yang ditulis tidak cocok dengan nilainya. Contohnya `val umur: Int = "20"`. Hapus tanda kutipnya, atau gunakan `toInt()`.

??? question "Initializer type mismatch: expected 'Float', actual 'Double'"
    Angka desimal otomatis menjadi `Double`. Tambahkan `f`, misalnya `3.5f`.

??? question "Variable must be initialized"
    Variabel dipakai sebelum diberi nilai. Isi dulu nilainya.

## Latihan

1. Pilih `val` atau `var` untuk: tanggal lahir, skor permainan, dan nama aplikasi.
2. Buat program yang meminta panjang dan lebar dalam desimal, lalu menampilkan luasnya.
3. Apa hasil `"10" + 5` dan `"10".toInt() + 5`?

??? success "Contoh jawaban nomor 1"
    Tanggal lahir dan nama aplikasi memakai `val`. Skor permainan memakai `var`, karena nilainya berubah.

??? success "Contoh jawaban nomor 2"
    ```kotlin title="LuasPersegiPanjang.kt"
    fun main() {
        print("Panjang: ")
        val panjang = readln().toDouble()

        print("Lebar: ")
        val lebar = readln().toDouble()

        println("Luas: ${panjang * lebar}")
    }
    ```

    Untuk panjang `2.5` dan lebar `4`, hasilnya `Luas: 10.0`.

??? success "Contoh jawaban nomor 3"
    `"10" + 5` menghasilkan teks `105`, sedangkan `"10".toInt() + 5` menghasilkan angka `15`.

## Ringkasan

- `val` tidak bisa diisi ulang, sedangkan `var` bisa.
- Tipe yang paling sering dipakai adalah `String`, `Int`, `Double`, dan `Boolean`.
- Kotlin bisa menebak tipe dari nilai awal, tetapi tipe itu tidak bisa berubah.
- Konversi harus ditulis dengan jelas, misalnya `toInt()`.

## Kode lengkap

Klik nama file untuk melihat isinya, termasuk `package` dan `import`.

??? example "Variabel.kt"
    ```kotlin title="Variabel.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/Variabel.kt"
    ```

??? example "TipeData.kt"
    ```kotlin title="TipeData.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/TipeData.kt"
    ```

??? example "BatasInt.kt"
    ```kotlin title="BatasInt.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/BatasInt.kt"
    ```

??? example "Konversi.kt"
    ```kotlin title="Konversi.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/Konversi.kt"
    ```

??? example "TotalBelanja.kt"
    ```kotlin title="TotalBelanja.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/TotalBelanja.kt"
    ```

??? example "LuasPersegiPanjang.kt (jawaban latihan)"
    ```kotlin title="LuasPersegiPanjang.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/LuasPersegiPanjang.kt"
    ```

## Referensi

- [Variabel di Kotlin](https://kotlinlang.org/docs/basic-syntax.html#variables)
- [Tipe data dasar](https://kotlinlang.org/docs/basic-types.html)
- [Tipe angka dan konversinya](https://kotlinlang.org/docs/numbers.html)
