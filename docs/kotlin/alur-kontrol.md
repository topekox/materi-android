# Alur Kontrol: if, when, dan Perulangan

Sejauh ini, program selalu berjalan dari atas ke bawah. Dengan alur kontrol, program bisa memilih langkah dan mengulang pekerjaan.

Setelah membaca artikel ini, kamu bisa:

- membuat keputusan dengan `if` dan `when`
- mengulang dengan `for`, `while`, dan `do-while`
- menghentikan atau melewati putaran dengan `break` dan `continue`

!!! info "Sebelum mulai"
    Contoh dijalankan di modul `latihan-kotlin` dengan Kotlin 2.2.10. Artikel ini banyak memakai perbandingan dan operator logika dari artikel [Operator](operator.md).

## Memilih dengan if

```kotlin title="NilaiUjian.kt"
fun main() {
    print("Nilai ujian: ")
    val nilai = readln().toInt()

    if (nilai >= 85) {
        println("Sangat baik")
    } else if (nilai >= 70) {
        println("Lulus")
    } else {
        println("Belum lulus")
    }
}
```

| Input | Hasil |
|---|---|
| `90` | `Sangat baik` |
| `75` | `Lulus` |
| `50` | `Belum lulus` |

Syarat diperiksa dari atas, dan hanya bagian pertama yang cocok yang dijalankan. Bagian `else` berjalan kalau tidak ada yang cocok.

!!! warning "Urutan syarat penting"
    Kalau `nilai >= 70` ditulis lebih dulu, nilai 90 akan menghasilkan "Lulus". Mulailah dari syarat yang paling ketat.

### if sebagai nilai

Di Kotlin, `if` bisa langsung menghasilkan nilai:

```kotlin title="IfSebagaiNilai.kt"
fun main() {
    val umur = 20
    val status = if (umur >= 17) "Dewasa" else "Anak"
    println(status)
}
```

```text
Dewasa
```

Untuk cara ini, `else` wajib ada supaya `status` selalu punya nilai.

## Memilih dengan when

`when` lebih rapi kalau pilihannya banyak:

```kotlin title="JenisHari.kt"
fun main() {
    print("Nomor hari (1-7): ")
    val nomor = readln().toInt()

    val jenis = when (nomor) {
        1, 2, 3, 4, 5 -> "Hari kerja"
        6, 7 -> "Akhir pekan"
        else -> "Nomor tidak dikenal"
    }

    println(jenis)
}
```

| Input | Hasil |
|---|---|
| `3` | `Hari kerja` |
| `6` | `Akhir pekan` |
| `9` | `Nomor tidak dikenal` |

Beberapa nilai bisa digabung dengan koma. Rentang juga bisa dipakai, misalnya `in 1..5 -> "Hari kerja"`.

### when dengan syarat

Tanpa nilai di dalam kurung, `when` bekerja seperti `if` dan `else if`:

```kotlin title="KategoriUmur.kt"
fun main() {
    print("Umur: ")
    val umur = readln().toInt()

    val kategori = when {
        umur < 0 -> "Umur tidak valid"
        umur <= 12 -> "Anak"
        umur <= 17 -> "Remaja"
        else -> "Dewasa"
    }

    println(kategori)
}
```

!!! tip "if atau when?"
    Pakai `if` untuk satu atau dua pilihan. Pakai `when` untuk tiga pilihan atau lebih.

## Mengulang dengan for

`for` cocok kalau jumlah putarannya sudah diketahui:

```kotlin
for (i in 1..3) {
    println("Putaran ke-$i")
}
```

```text
Putaran ke-1
Putaran ke-2
Putaran ke-3
```

`i` berisi angka yang sedang diproses. Rentangnya bisa diatur:

| Rentang | Nilai `i` |
|---|---|
| `1..3` | 1, 2, 3 |
| `0..<3` | 0, 1, 2 (angka terakhir tidak ikut) |
| `5 downTo 1` | 5, 4, 3, 2, 1 |
| `0..10 step 5` | 0, 5, 10 |

`for` juga bisa mengambil setiap huruf dalam teks:

```kotlin
for (huruf in "Kotlin") print("$huruf-")
```

```text
K-o-t-l-i-n-
```

## Mengulang dengan while

`while` mengulang selama syaratnya benar. Cocok kalau jumlah putarannya belum diketahui.

```kotlin title="PerulanganWhile.kt"
fun main() {
    var sisa = 3

    while (sisa > 0) {
        println("Sisa $sisa")
        sisa--
    }

    println("Selesai")
}
```

```text
Sisa 3
Sisa 2
Sisa 1
Selesai
```

!!! danger "Perulangan tanpa akhir"
    Kalau `sisa--` dihapus, syaratnya selalu benar dan program tidak pernah selesai. Klik tombol **Stop** (kotak merah) di Android Studio untuk menghentikannya.

### do-while

`do-while` menjalankan isinya dulu, baru memeriksa syarat. Jadi, isinya pasti berjalan minimal sekali:

```kotlin title="MintaPin.kt"
fun main() {
    do {
        print("Masukkan PIN: ")
        val pin = readln()
    } while (pin != "1234")

    println("PIN benar")
}
```

```text
Masukkan PIN: 0000
Masukkan PIN: 1234
PIN benar
```

PIN di sini hanya untuk latihan. Di aplikasi sungguhan, jangan menulis PIN atau kata sandi di dalam kode.

## break dan continue

- `break` menghentikan perulangan.
- `continue` melewati sisa putaran ini dan lanjut ke putaran berikutnya.

```kotlin title="BreakContinue.kt"
fun main() {
    for (i in 1..10) {
        if (i == 3) continue
        if (i == 6) break
        println(i)
    }
}
```

```text
1
2
4
5
```

Angka 3 dilewati, dan perulangan berhenti di angka 6.

## Contoh: tebak angka

Program ini menggabungkan `do-while` dan `when`:

```kotlin title="TebakAngka.kt"
fun main() {
    val rahasia = (1..10).random()
    var percobaan = 0
    var tebakan: Int

    do {
        print("Tebak angka 1-10: ")
        tebakan = readln().toInt()
        percobaan++

        when {
            tebakan < rahasia -> println("Terlalu kecil")
            tebakan > rahasia -> println("Terlalu besar")
            else -> println("Benar! Percobaan: $percobaan")
        }
    } while (tebakan != rahasia)
}
```

`(1..10).random()` memilih satu angka secara acak, jadi jawabannya bisa berbeda setiap kali program dijalankan.

## Masalah yang sering muncul

??? question "'if' must have both main and 'else' branches when used as an expression"
    `if` dipakai untuk mengisi nilai, tetapi tidak punya `else`. Tambahkan `else`.

??? question "'when' expression must be exhaustive"
    Masih ada kemungkinan yang belum ditangani. Tambahkan cabang `else`.

??? question "Only expressions are allowed in this context"
    Biasanya karena menulis `if (x = 5)`. Gunakan `==` untuk membandingkan.

??? question "Program tidak pernah selesai"
    Periksa apakah nilai di syarat `while` benar-benar berubah di setiap putaran.

## Latihan

1. Tampilkan tabel perkalian 1 sampai 10 untuk angka yang dimasukkan pengguna.
2. Tampilkan angka 1 sampai 15. Ganti kelipatan 3 dengan `Fizz`, kelipatan 5 dengan `Buzz`, dan kelipatan keduanya dengan `FizzBuzz`.
3. Kapan sebaiknya memakai `for`, dan kapan `while`?

??? success "Contoh jawaban nomor 1"
    ```kotlin title="TabelPerkalian.kt"
    fun main() {
        print("Angka: ")
        val angka = readln().toInt()

        for (i in 1..10) {
            println("$angka x $i = ${angka * i}")
        }
    }
    ```

??? success "Contoh jawaban nomor 2"
    ```kotlin title="FizzBuzz.kt"
    fun main() {
        for (i in 1..15) {
            val hasil = when {
                i % 15 == 0 -> "FizzBuzz"
                i % 3 == 0 -> "Fizz"
                i % 5 == 0 -> "Buzz"
                else -> i.toString()
            }
            println(hasil)
        }
    }
    ```

    Kelipatan 15 diperiksa lebih dulu, karena angka itu juga kelipatan 3 dan 5.

??? success "Contoh jawaban nomor 3"
    Pakai `for` kalau jumlah putaran atau datanya sudah diketahui. Pakai `while` kalau perulangan bergantung pada keadaan, misalnya sampai pengguna memasukkan jawaban yang benar.

## Ringkasan

- `if` dan `when` memilih langkah, dan keduanya bisa menghasilkan nilai.
- `for` mengulang berdasarkan rentang atau data.
- `while` memeriksa syarat di awal, sedangkan `do-while` di akhir.
- `break` menghentikan perulangan, dan `continue` melewati satu putaran.

## Kode lengkap

Klik nama file untuk melihat isinya, termasuk `package` dan `import`.

??? example "NilaiUjian.kt"
    ```kotlin title="NilaiUjian.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/NilaiUjian.kt"
    ```

??? example "IfSebagaiNilai.kt"
    ```kotlin title="IfSebagaiNilai.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/IfSebagaiNilai.kt"
    ```

??? example "JenisHari.kt"
    ```kotlin title="JenisHari.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/JenisHari.kt"
    ```

??? example "KategoriUmur.kt"
    ```kotlin title="KategoriUmur.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/KategoriUmur.kt"
    ```

??? example "PerulanganWhile.kt"
    ```kotlin title="PerulanganWhile.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/PerulanganWhile.kt"
    ```

??? example "MintaPin.kt"
    ```kotlin title="MintaPin.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/MintaPin.kt"
    ```

??? example "BreakContinue.kt"
    ```kotlin title="BreakContinue.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/BreakContinue.kt"
    ```

??? example "TebakAngka.kt"
    ```kotlin title="TebakAngka.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/TebakAngka.kt"
    ```

??? example "PerulanganFor.kt"
    ```kotlin title="PerulanganFor.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/PerulanganFor.kt"
    ```

??? example "TabelPerkalian.kt (jawaban latihan)"
    ```kotlin title="TabelPerkalian.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/TabelPerkalian.kt"
    ```

??? example "FizzBuzz.kt (jawaban latihan)"
    ```kotlin title="FizzBuzz.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/FizzBuzz.kt"
    ```

## Referensi

- [Kondisi dan perulangan](https://kotlinlang.org/docs/control-flow.html)
- [Rentang](https://kotlinlang.org/docs/ranges.html)
- [break dan continue](https://kotlinlang.org/docs/returns.html)
