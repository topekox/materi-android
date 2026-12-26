# Array dan Collections

Satu variabel biasanya menyimpan satu nilai. Untuk menyimpan banyak nilai, misalnya daftar tugas atau daftar harga, kita memakai **collections**.

Setelah membaca artikel ini, kamu bisa:

- memilih antara `List`, `Set`, dan `Map`
- menambah, mengubah, dan menghapus isi collection
- menyaring dan mengolah data dengan lambda

!!! info "Sebelum mulai"
    Contoh dijalankan di modul `latihan-kotlin` dengan Kotlin 2.2.10. Artikel ini memakai [perulangan](alur-kontrol.md), [lambda](fungsi-dan-lambda.md#lambda), dan [null safety](null-safety.md).

## Memilih jenis collection

| Jenis | Ciri | Contoh |
|---|---|---|
| `List` | Berurutan, boleh ada yang sama | Daftar tugas |
| `Set` | Tidak ada yang sama | Kumpulan tag |
| `Map` | Pasangan kunci dan nilai | Menu dan harganya |

Setiap jenis punya dua versi:

| Hanya dibaca | Bisa diubah |
|---|---|
| `listOf()` | `mutableListOf()` |
| `setOf()` | `mutableSetOf()` |
| `mapOf()` | `mutableMapOf()` |

Mulailah dari versi yang hanya dibaca. Pakai versi *mutable* kalau isinya memang perlu berubah.

## List

```kotlin title="DaftarBuah.kt"
fun main() {
    val buah = listOf("Apel", "Mangga", "Jeruk")

    println(buah)
    println(buah[0])
    println(buah.last())
    println("Jumlah: ${buah.size}")
    println("Mangga" in buah)
}
```

```text
[Apel, Mangga, Jeruk]
Apel
Jeruk
Jumlah: 3
true
```

Posisi dalam list disebut **indeks**, dan dimulai dari **0**. Jadi, `buah[0]` adalah isi pertama.

!!! warning "Indeks di luar batas"
    List dengan 3 isi hanya punya indeks 0 sampai 2. Mengambil indeks 3 menghentikan program dengan pesan `Index 3 out of bounds for length 3`. Pakai `getOrNull(3)` kalau indeksnya belum tentu ada; hasilnya `null` kalau tidak ditemukan.

### Menelusuri isi list

```kotlin
for (nama in buah) {
    println("- $nama")
}

for ((nomor, nama) in buah.withIndex()) {
    println("${nomor + 1}. $nama")
}
```

```text
- Apel
- Mangga
- Jeruk
1. Apel
2. Mangga
3. Jeruk
```

### Mengubah isi list

```kotlin title="DaftarBelanja.kt"
fun main() {
    val belanja = mutableListOf("Beras", "Telur")

    belanja.add("Susu")
    belanja[1] = "Telur ayam"
    belanja.remove("Beras")

    println(belanja)
}
```

```text
[Telur ayam, Susu]
```

!!! note "Mengapa val tetap bisa diubah?"
    `val` berarti variabel `belanja` tidak bisa diganti dengan list lain. Isi list-nya tetap bisa berubah karena jenisnya *mutable*.

## Set

`Set` mengabaikan nilai yang sudah ada:

```kotlin title="ContohSet.kt"
fun main() {
    val tag = mutableSetOf("kotlin", "android")

    println(tag.add("kotlin"))
    println(tag.add("compose"))
    println(tag)

    val nilai = listOf(80, 90, 80, 70)
    println(nilai.toSet())
}
```

```text
false
true
[kotlin, android, compose]
[80, 90, 70]
```

`add` menghasilkan `false` kalau nilainya sudah ada. `toSet()` berguna untuk membuang nilai yang sama dari sebuah list.

## Map

`Map` menyimpan nilai berdasarkan **kunci**, seperti kamus:

```kotlin title="ContohMap.kt"
fun main() {
    val harga = mutableMapOf(
        "Kopi" to 15_000,
        "Teh" to 8_000
    )

    println(harga["Kopi"])
    println(harga["Jus"])
    println(harga["Jus"] ?: 0)

    harga["Jus"] = 12_000
    harga["Teh"] = 9_000

    for ((menu, nominal) in harga) {
        println("$menu: Rp$nominal")
    }
}
```

```text
15000
null
0
Kopi: Rp15000
Teh: Rp9000
Jus: Rp12000
```

- Kunci yang tidak ada menghasilkan `null`, jadi siapkan nilai pengganti dengan `?:`.
- Mengisi kunci baru menambah data, sedangkan mengisi kunci lama mengganti nilainya.

## Mengolah data dengan lambda

Collections punya banyak fungsi yang menerima lambda. Di dalamnya, `it` adalah isi yang sedang diproses.

```kotlin title="OlahData.kt"
fun main() {
    val nilai = listOf(75, 90, 60, 85)

    println(nilai.filter { it >= 75 })
    println(nilai.map { it + 5 })
}
```

```text
[75, 90, 85]
[80, 95, 65, 90]
```

Dengan data `nilai` yang sama, berikut fungsi yang sering dipakai:

| Fungsi | Kegunaannya | Hasil |
|---|---|---|
| `filter { it >= 75 }` | Menyaring | `[75, 90, 85]` |
| `map { it + 5 }` | Mengubah setiap isi | `[80, 95, 65, 90]` |
| `sorted()` | Mengurutkan naik | `[60, 75, 85, 90]` |
| `sortedDescending()` | Mengurutkan turun | `[90, 85, 75, 60]` |
| `any { it < 70 }` | Apakah ada yang cocok | `true` |
| `count { it >= 75 }` | Menghitung yang cocok | `3` |
| `sum()` | Menjumlahkan | `310` |
| `average()` | Rata-rata | `77.5` |
| `maxOrNull()` | Nilai terbesar | `90` |

Semua fungsi ini menghasilkan nilai baru. List aslinya tidak berubah.

### Merangkai beberapa langkah

```kotlin
val hasil = nilai
    .filter { it >= 75 }
    .sortedDescending()
    .joinToString(" > ")
println(hasil)
```

```text
90 > 85 > 75
```

Baca dari atas ke bawah: saring, urutkan, lalu gabungkan menjadi teks.

## Contoh: daftar tugas

Program ini mencatat tugas sampai pengguna menekan Enter tanpa mengetik apa pun:

```kotlin title="DaftarTugas.kt"
fun main() {
    val tugas = mutableListOf<String>()

    while (true) {
        print("Tugas baru (kosongkan untuk selesai): ")
        val teks = readln()
        if (teks.isBlank()) break
        tugas.add(teks)
    }

    println("Ada ${tugas.size} tugas:")
    tugas.forEach { println("- $it") }
}
```

```text
Tugas baru (kosongkan untuk selesai): Belajar
Tugas baru (kosongkan untuk selesai): Olahraga
Tugas baru (kosongkan untuk selesai):
Ada 2 tugas:
- Belajar
- Olahraga
```

List yang masih kosong perlu diberi tahu tipenya. Itulah arti `<String>`.

## Array

Array mirip list yang isinya bisa diganti, tetapi **ukurannya tetap**:

```kotlin title="ContohArray.kt"
fun main() {
    val angka = arrayOf(5, 3, 8)
    angka[0] = 10

    println(angka.size)
    println(angka.joinToString())

    angka.sort()
    println(angka.joinToString())
}
```

```text
3
10, 3, 8
3, 8, 10
```

Untuk menampilkan isi array, pakai `joinToString()`. `println(angka)` hanya menampilkan kode seperti `[Ljava.lang.Integer;@...`.

!!! tip "List atau array?"
    Pilih `List` untuk hampir semua kebutuhan. Array biasanya dipakai kalau diminta oleh library tertentu.

??? note "Data dua dimensi"
    List bisa berisi list lain, misalnya untuk papan permainan:

    ```kotlin title="ListDuaDimensi.kt"
    fun main() {
        val papan = listOf(
            listOf("X", "O", "X"),
            listOf("O", "X", "O"),
            listOf("O", "X", "X")
        )

        println(papan[0][2])

        for (baris in papan) {
            println(baris.joinToString(" "))
        }
    }
    ```

    ```text
    X
    X O X
    O X O
    O X X
    ```

    `papan[0][2]` berarti baris pertama, kolom ketiga.

## Masalah yang sering muncul

??? question "Unresolved reference 'add'"
    List dibuat dengan `listOf`, sehingga hanya bisa dibaca. Ganti dengan `mutableListOf`.

??? question "Cannot infer type for type parameter 'T'"
    Collection kosong belum punya tipe. Tulis tipenya, misalnya `mutableListOf<String>()`.

??? question "Index out of bounds"
    Indeks yang diminta tidak ada. Ingat, indeks terakhir adalah `size - 1`.

??? question "Rata-rata menghasilkan NaN"
    List-nya kosong. Periksa dulu dengan `isEmpty()`.

## Latihan

1. Dari daftar nama `Budi`, `Citra`, `Ani`, dan `Dewangga`, tampilkan nama yang lebih dari 4 huruf, urut abjad.
2. Hitung berapa kali setiap kata muncul dalam sebuah kalimat.
3. Jenis collection apa yang cocok untuk menyimpan nomor telepon berdasarkan nama?

??? success "Contoh jawaban nomor 1"
    ```kotlin title="NamaPanjang.kt"
    fun main() {
        val nama = listOf("Budi", "Citra", "Ani", "Dewangga")
        println(nama.filter { it.length > 4 }.sorted())
    }
    ```

    Hasilnya `[Citra, Dewangga]`.

??? success "Contoh jawaban nomor 2"
    ```kotlin title="HitungKata.kt"
    fun main() {
        val kalimat = "saya belajar kotlin dan saya suka kotlin"
        val jumlah = mutableMapOf<String, Int>()

        for (kata in kalimat.split(" ")) {
            jumlah[kata] = (jumlah[kata] ?: 0) + 1
        }

        println(jumlah)
    }
    ```

    Hasilnya `{saya=2, belajar=1, kotlin=2, dan=1, suka=1}`.

??? success "Contoh jawaban nomor 3"
    `Map`, dengan nama sebagai kunci dan nomor telepon sebagai nilai. Kalau ada dua orang bernama sama, kuncinya perlu dibuat unik.

## Ringkasan

- `List` untuk data berurutan, `Set` untuk data tanpa duplikat, dan `Map` untuk pasangan kunci dan nilai.
- Versi *mutable* bisa ditambah, diubah, dan dihapus isinya.
- `filter`, `map`, dan `sorted` menghasilkan data baru tanpa mengubah aslinya.
- Indeks dimulai dari 0.

## Kode lengkap

Klik nama file untuk melihat isinya, termasuk `package` dan `import`.

??? example "DaftarBuah.kt"
    ```kotlin title="DaftarBuah.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/DaftarBuah.kt"
    ```

??? example "DaftarBelanja.kt"
    ```kotlin title="DaftarBelanja.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/DaftarBelanja.kt"
    ```

??? example "ContohSet.kt"
    ```kotlin title="ContohSet.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ContohSet.kt"
    ```

??? example "ContohMap.kt"
    ```kotlin title="ContohMap.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ContohMap.kt"
    ```

??? example "OlahData.kt"
    ```kotlin title="OlahData.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/OlahData.kt"
    ```

??? example "DaftarTugas.kt"
    ```kotlin title="DaftarTugas.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/DaftarTugas.kt"
    ```

??? example "ContohArray.kt"
    ```kotlin title="ContohArray.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ContohArray.kt"
    ```

??? example "ListDuaDimensi.kt"
    ```kotlin title="ListDuaDimensi.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ListDuaDimensi.kt"
    ```

??? example "NamaPanjang.kt (jawaban latihan)"
    ```kotlin title="NamaPanjang.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/NamaPanjang.kt"
    ```

??? example "HitungKata.kt (jawaban latihan)"
    ```kotlin title="HitungKata.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/HitungKata.kt"
    ```

## Referensi

- [Ringkasan collections](https://kotlinlang.org/docs/collections-overview.html)
- [Operasi pada collections](https://kotlinlang.org/docs/collection-operations.html)
- [Array](https://kotlinlang.org/docs/arrays.html)
