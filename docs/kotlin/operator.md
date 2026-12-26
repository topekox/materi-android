# Operator

Operator adalah simbol untuk mengolah nilai, misalnya `+` untuk menjumlahkan dan `>` untuk membandingkan.

Setelah membaca artikel ini, kamu bisa:

- menghitung dengan operator aritmetika
- memperbarui nilai variabel dengan singkat
- membandingkan nilai dan menggabungkan beberapa syarat
- memahami urutan pengerjaan operator

!!! info "Sebelum mulai"
    Contoh dijalankan di modul `latihan-kotlin` dengan Kotlin 2.2.10. Baca dulu [Variabel, tipe data, dan konversi](variabel-dan-tipe-data.md) kalau belum mengenal `Int`, `Double`, dan `Boolean`.

## Operator aritmetika

```kotlin title="OperatorAritmetika.kt"
fun main() {
    val a = 17
    val b = 5

    println("a + b = ${a + b}")
    println("a - b = ${a - b}")
    println("a * b = ${a * b}")
    println("a / b = ${a / b}")
    println("a % b = ${a % b}")
    println("Desimal: ${a.toDouble() / b}")
}
```

```text
a + b = 22
a - b = 12
a * b = 85
a / b = 3
a % b = 2
Desimal: 3.4
```

| Operator | Kegunaannya |
|---|---|
| `+` | Penjumlahan |
| `-` | Pengurangan |
| `*` | Perkalian |
| `/` | Pembagian |
| `%` | Sisa pembagian (modulo) |

### Pembagian bilangan bulat

`17 / 5` menghasilkan `3`, bukan `3.4`. Kalau kedua angkanya `Int`, bagian desimalnya dibuang. Ubah salah satunya ke `Double` untuk mendapatkan hasil desimal.

### Kapan memakai modulo?

`%` menghasilkan sisa pembagian. Contoh kegunaannya:

- **Genap atau ganjil:** `8 % 2 == 0` bernilai `true`, jadi 8 genap.
- **Membagi rata:** mencari sisa yang tidak terbagi.

```kotlin title="BagiTagihan.kt"
fun main() {
    print("Total tagihan: ")
    val total = readln().toInt()

    print("Jumlah orang: ")
    val orang = readln().toInt()

    println("Per orang: Rp${total / orang}")
    println("Sisa: Rp${total % orang}")
}
```

```text
Total tagihan: 100000
Jumlah orang: 3
Per orang: Rp33333
Sisa: Rp1
```

!!! warning "Jangan membagi Int dengan nol"
    Kalau jumlah orang diisi `0`, program berhenti dengan pesan `ArithmeticException: / by zero`. Pada `Double`, program tidak berhenti: `10.0 / 0` menghasilkan `Infinity`.

!!! note "Desimal tidak selalu tepat"
    `0.1 + 0.2` menghasilkan `0.30000000000000004`, karena komputer menyimpan `Double` sebagai nilai pendekatan. Untuk uang dalam rupiah, lebih aman memakai `Int` atau `Long`.

## Operator penugasan

Tanda `=` mengisi variabel. Bentuk singkatnya menghitung sekaligus menyimpan hasilnya:

```kotlin title="OperatorPenugasan.kt"
fun main() {
    var skor = 10

    skor += 5
    println("Setelah += 5: $skor")

    skor -= 3
    println("Setelah -= 3: $skor")

    skor *= 2
    println("Setelah *= 2: $skor")

    skor++
    println("Setelah ++: $skor")

    skor--
    println("Setelah --: $skor")
}
```

```text
Setelah += 5: 15
Setelah -= 3: 12
Setelah *= 2: 24
Setelah ++: 25
Setelah --: 24
```

| Singkat | Sama dengan |
|---|---|
| `skor += 5` | `skor = skor + 5` |
| `skor -= 3` | `skor = skor - 3` |
| `skor *= 2` | `skor = skor * 2` |
| `skor /= 2` | `skor = skor / 2` |
| `skor %= 2` | `skor = skor % 2` |
| `skor++` | `skor = skor + 1` |
| `skor--` | `skor = skor - 1` |

Semua operator ini membutuhkan `var`, karena nilainya berubah.

??? note "Perbedaan a++ dan ++a"
    Perbedaannya baru terlihat kalau hasilnya langsung dipakai:

    ```kotlin title="UrutanIncrement.kt"
    fun main() {
        var a = 5
        println(a++)  // 5: tampilkan dulu, lalu tambah
        println(a)    // 6

        var b = 5
        println(++b)  // 6: tambah dulu, lalu tampilkan
        println(b)    // 6
    }
    ```

    Supaya tidak membingungkan, tulis `a++` di baris tersendiri.

## Operator perbandingan

Hasil perbandingan selalu `Boolean`, yaitu `true` atau `false`.

| Operator | Artinya | Contoh dengan `umur = 17` | Hasil |
|---|---|---|---|
| `==` | Sama dengan | `umur == 17` | `true` |
| `!=` | Tidak sama dengan | `umur != 17` | `false` |
| `>` | Lebih dari | `umur > 17` | `false` |
| `<` | Kurang dari | `umur < 17` | `false` |
| `>=` | Lebih dari atau sama dengan | `umur >= 17` | `true` |
| `<=` | Kurang dari atau sama dengan | `umur <= 17` | `true` |
| `in` | Ada di dalam rentang | `umur in 13..19` | `true` |

`13..19` adalah rentang dari 13 sampai 19, termasuk kedua ujungnya.

!!! warning "= dan == itu berbeda"
    `=` **mengisi** nilai, sedangkan `==` **membandingkan** nilai.

### Membandingkan teks

`==` juga berlaku untuk `String`, dan membedakan huruf besar dan kecil:

```kotlin
println("budi" == "Budi")
println("budi".equals("Budi", ignoreCase = true))
```

```text
false
true
```

Gunakan `equals` dengan `ignoreCase = true` kalau besar kecilnya huruf tidak penting.

## Operator logika

Operator logika menggabungkan beberapa syarat:

| Operator | Artinya | Hasilnya `true` kalau |
|---|---|---|
| `&&` | Dan | Kedua syarat benar |
| `||` | Atau | Minimal satu syarat benar |
| `!` | Bukan | Syaratnya salah |

```kotlin title="OperatorLogika.kt"
fun main() {
    val punyaTiket = true
    val umur = 15

    println(punyaTiket && umur >= 17)
    println(punyaTiket || umur >= 17)
    println(!punyaTiket)
}
```

```text
false
true
false
```

Kotlin berhenti memeriksa kalau hasilnya sudah pasti. Pada `&&`, syarat kedua dilewati kalau syarat pertama salah. Pada `||`, syarat kedua dilewati kalau syarat pertama benar.

## Urutan pengerjaan

Seperti di matematika, sebagian operator dikerjakan lebih dulu. Urutannya dari yang pertama:

1. `( )`
2. `!`
3. `*`, `/`, `%`
4. `+`, `-`
5. `<`, `>`, `<=`, `>=`
6. `==`, `!=`
7. `&&`
8. `||`

```kotlin
println(2 + 3 * 4)
println((2 + 3) * 4)
```

```text
14
20
```

Tidak perlu menghafal semuanya. Pakai kurung supaya maksudnya jelas.

## Masalah yang sering muncul

??? question "Operator '==' cannot be applied to 'Int' and 'String'"
    Kedua nilai yang dibandingkan berbeda tipe. Samakan dulu, misalnya dengan `toInt()`.

??? question "Hasil pembagian kehilangan desimal"
    Kedua angkanya `Int`. Ubah salah satunya dengan `toDouble()` **sebelum** dibagi: `a.toDouble() / b`.

??? question "Condition type mismatch: inferred type is 'Int' but 'Boolean' was expected"
    `&&` dan `||` hanya menerima `Boolean`. Tulis perbandingannya dengan lengkap, misalnya `umur > 0 && umur < 100`.

## Latihan

1. Tanpa menjalankannya, tebak hasil `10 + 6 / 4`.
2. Buat program yang mengubah jumlah detik menjadi jam, menit, dan detik.
3. Tulis syarat untuk pengguna berumur 17 tahun ke atas **dan** punya KTP.

??? success "Contoh jawaban nomor 1"
    Hasilnya `11`. Pembagian dikerjakan dulu: `6 / 4` menghasilkan `1`, lalu `10 + 1`.

??? success "Contoh jawaban nomor 2"
    ```kotlin title="KonversiDetik.kt"
    fun main() {
        print("Jumlah detik: ")
        val totalDetik = readln().toInt()

        val jam = totalDetik / 3600
        val menit = totalDetik % 3600 / 60
        val detik = totalDetik % 60

        println("$jam jam $menit menit $detik detik")
    }
    ```

    Untuk `3725`, hasilnya `1 jam 2 menit 5 detik`.

??? success "Contoh jawaban nomor 3"
    ```kotlin
    umur >= 17 && punyaKtp
    ```

## Ringkasan

- Pembagian dua `Int` membuang bagian desimal, dan `%` memberi sisanya.
- `+=` dan `++` memperbarui variabel `var` dengan singkat.
- Perbandingan menghasilkan `Boolean`.
- `&&` membutuhkan semua syarat benar, sedangkan `||` cukup satu.
- Pakai kurung untuk memperjelas urutan.

Di [Alur kontrol](alur-kontrol.md), syarat-syarat ini dipakai untuk menentukan jalannya program.

## Kode lengkap

Klik nama file untuk melihat isinya, termasuk `package` dan `import`.

??? example "OperatorAritmetika.kt"
    ```kotlin title="OperatorAritmetika.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/OperatorAritmetika.kt"
    ```

??? example "BagiTagihan.kt"
    ```kotlin title="BagiTagihan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/BagiTagihan.kt"
    ```

??? example "OperatorPenugasan.kt"
    ```kotlin title="OperatorPenugasan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/OperatorPenugasan.kt"
    ```

??? example "UrutanIncrement.kt"
    ```kotlin title="UrutanIncrement.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/UrutanIncrement.kt"
    ```

??? example "OperatorLogika.kt"
    ```kotlin title="OperatorLogika.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/OperatorLogika.kt"
    ```

??? example "OperatorPerbandingan.kt"
    ```kotlin title="OperatorPerbandingan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/OperatorPerbandingan.kt"
    ```

??? example "KonversiDetik.kt (jawaban latihan)"
    ```kotlin title="KonversiDetik.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/KonversiDetik.kt"
    ```

## Referensi

- [Kata kunci dan operator Kotlin](https://kotlinlang.org/docs/keyword-reference.html#operators-and-special-symbols)
- [Operasi pada angka](https://kotlinlang.org/docs/numbers.html#operations-on-numbers)
- [Boolean](https://kotlinlang.org/docs/booleans.html)
