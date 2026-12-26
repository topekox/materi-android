# Fungsi dan Lambda

Fungsi adalah kumpulan perintah yang diberi nama. Kamu cukup menulisnya sekali, lalu memanggilnya kapan pun dibutuhkan.

Setelah membaca artikel ini, kamu bisa:

- membuat fungsi dengan parameter dan nilai kembalian
- memakai nilai bawaan dan argumen bernama
- membaca dan menulis lambda sederhana

!!! info "Sebelum mulai"
    Contoh dijalankan di modul `latihan-kotlin` dengan Kotlin 2.2.10. Awali setiap file dengan `package id.belajarandroid.latihan`.

## Membuat fungsi

```kotlin title="FungsiDasar.kt"
fun sapa(nama: String) {
    println("Halo, $nama!")
}

fun main() {
    sapa("Budi")
    sapa("Ani")
}
```

```text
Halo, Budi!
Halo, Ani!
```

- `sapa` adalah nama fungsi.
- `nama: String` adalah **parameter**, yaitu data yang dibutuhkan fungsi.
- `"Budi"` adalah **argumen**, yaitu nilai yang dikirim saat fungsi dipanggil.

!!! tip "Nama fungsi"
    Pakai kata kerja dan camelCase, misalnya `hitungTotal` atau `simpanCatatan`.

### Mengembalikan nilai

Fungsi bisa menghasilkan nilai untuk dipakai di tempat lain. Tipe hasilnya ditulis setelah tanda kurung:

```kotlin
fun luasPersegi(sisi: Int): Int {
    return sisi * sisi
}

fun main() {
    val luas = luasPersegi(5)
    println("Luas: $luas")
}
```

```text
Luas: 25
```

Kalau isinya hanya satu ekspresi, fungsi bisa ditulis lebih singkat:

```kotlin
fun kelilingPersegi(sisi: Int) = 4 * sisi
```

Fungsi tanpa nilai kembalian, seperti `sapa`, sebenarnya mengembalikan `Unit`. Tipe itu tidak perlu ditulis.

## Nilai bawaan dan argumen bernama

Parameter bisa punya nilai bawaan, sehingga boleh dilewati saat fungsi dipanggil:

```kotlin title="ParameterBawaan.kt"
fun buatPesanan(menu: String, jumlah: Int = 1, pedas: Boolean = false) {
    val rasa = if (pedas) "pedas" else "tidak pedas"
    println("$jumlah $menu, $rasa")
}

fun main() {
    buatPesanan("Nasi goreng")
    buatPesanan("Mi ayam", 2)
    buatPesanan("Bakso", pedas = true)
    buatPesanan(menu = "Soto", pedas = true, jumlah = 3)
}
```

```text
1 Nasi goreng, tidak pedas
2 Mi ayam, tidak pedas
1 Bakso, pedas
3 Soto, pedas
```

Dengan menulis nama parameternya, urutan argumen boleh diubah dan kode lebih mudah dibaca. Jetpack Compose sangat sering memakai cara ini, seperti pada `Text(text = "Halo", modifier = modifier)`.

## Variasi lain

### Overloading

Beberapa fungsi boleh bernama sama kalau parameternya berbeda. Kotlin memilih yang cocok dengan argumennya:

```kotlin title="Overloading.kt"
fun gabung(a: Int, b: Int) = a + b

fun gabung(a: String, b: String) = "$a $b"

fun main() {
    println(gabung(2, 3))
    println(gabung("Belajar", "Kotlin"))
}
```

```text
5
Belajar Kotlin
```

### vararg

`vararg` menerima argumen dalam jumlah berapa pun:

```kotlin title="Vararg.kt"
fun jumlahkan(vararg angka: Int): Int {
    var total = 0
    for (nilai in angka) {
        total += nilai
    }
    return total
}

fun main() {
    println(jumlahkan(1, 2))
    println(jumlahkan(10, 20, 30, 40))
    println(jumlahkan())
}
```

```text
3
100
0
```

## Cakupan variabel

Variabel yang dibuat di dalam `{ }` hanya dikenal di dalamnya:

```kotlin
if (x > 0) {
    val y = 2
}
println(y)
```

```text
Unresolved reference 'y'.
```

Parameter fungsi juga hanya berlaku di dalam fungsi itu, dan nilainya tidak bisa diganti.

## Lambda

Lambda adalah fungsi tanpa nama yang bisa disimpan di variabel atau dikirim ke fungsi lain.

```kotlin title="LambdaDasar.kt"
fun main() {
    val kaliDua = { angka: Int -> angka * 2 }
    println(kaliDua(5))

    val kuadrat: (Int) -> Int = { it * it }
    println(kuadrat(5))
}
```

```text
10
25
```

| Bagian | Artinya |
|---|---|
| `{ }` | Batas lambda |
| `angka: Int` | Parameter |
| `->` | Pemisah parameter dan isi |
| `angka * 2` | Isi. Baris terakhir menjadi hasilnya |
| `(Int) -> Int` | Tipe lambda: menerima `Int`, menghasilkan `Int` |
| `it` | Nama otomatis kalau parameternya hanya satu |

### Mengirim lambda ke fungsi

```kotlin title="FungsiTingkatTinggi.kt"
fun hitung(a: Int, b: Int, operasi: (Int, Int) -> Int): Int {
    return operasi(a, b)
}

fun main() {
    println(hitung(8, 2) { x, y -> x + y })
    println(hitung(8, 2) { x, y -> x * y })

    repeat(3) {
        println("Putaran $it")
    }
}
```

```text
10
16
Putaran 0
Putaran 1
Putaran 2
```

Fungsi `hitung` menentukan **kapan** operasi dijalankan, sedangkan lambda menentukan **apa** yang dilakukan.

Kalau lambda menjadi argumen terakhir, ia boleh ditulis di luar tanda kurung. Ini disebut **trailing lambda**. Kalau lambda adalah satu-satunya argumen, tanda kurungnya boleh dihilangkan.

!!! note "Kamu sudah pernah memakainya"
    Di proyek Halo Android, `setContent { ... }` dan `HaloAndroidTheme { ... }` adalah pemanggilan fungsi dengan trailing lambda. Hampir semua tampilan Compose ditulis seperti ini.

Kalau lambda masih terasa asing, itu wajar. Kita akan memakainya lagi saat membahas [collections](array-dan-collections.md#mengolah-data-dengan-lambda).

## Masalah yang sering muncul

??? question "Conflicting overloads"
    Ada dua fungsi dengan nama dan parameter yang sama di package yang sama, walaupun filenya berbeda. Ganti salah satu namanya. Fungsi `main` tanpa parameter adalah pengecualian, jadi setiap file latihan boleh punya `main` sendiri.

??? question "Missing return statement"
    Fungsi menulis tipe hasil, tetapi tidak mengembalikan nilai. Tambahkan `return`.

??? question "Return type mismatch: expected 'Unit', actual 'Int'"
    Fungsi mengembalikan nilai, tetapi tipe hasilnya belum ditulis. Tambahkan `: Int` setelah tanda kurung.

??? question "No value passed for parameter"
    Ada argumen yang belum diisi. Isi argumennya, atau beri nilai bawaan pada parameternya.

## Latihan

1. Buat fungsi yang mengubah suhu Celsius ke Fahrenheit. Rumusnya: celsius × 9 / 5 + 32.
2. Buat fungsi `hargaAkhir` dengan parameter harga dan diskon dalam persen. Diskon bawaannya 0.
3. Panggil fungsi `hitung` di atas dengan lambda yang mengurangi kedua angka.

??? success "Contoh jawaban nomor 1"
    ```kotlin title="KonversiSuhu.kt"
    fun keFahrenheit(celsius: Double) = celsius * 9 / 5 + 32

    fun main() {
        print("Suhu (Celsius): ")
        val celsius = readln().toDouble()

        println("Fahrenheit: ${keFahrenheit(celsius)}")
    }
    ```

    Untuk `30`, hasilnya `Fahrenheit: 86.0`.

??? success "Contoh jawaban nomor 2"
    ```kotlin title="HitungDiskon.kt"
    fun hargaAkhir(harga: Int, diskon: Int = 0): Int {
        return harga - harga * diskon / 100
    }

    fun main() {
        println(hargaAkhir(50_000))
        println(hargaAkhir(50_000, diskon = 20))
    }
    ```

    Hasilnya `50000` dan `40000`.

??? success "Contoh jawaban nomor 3"
    ```kotlin
    println(hitung(8, 2) { x, y -> x - y })
    ```

    Hasilnya `6`.

## Ringkasan

- Fungsi dibuat dengan `fun`, menerima parameter, dan bisa mengembalikan nilai.
- Nilai bawaan dan argumen bernama membuat pemanggilan lebih ringkas dan jelas.
- Lambda adalah fungsi tanpa nama yang bisa dikirim ke fungsi lain.
- Trailing lambda adalah pola utama di Jetpack Compose.

## Kode lengkap

Klik nama file untuk melihat isinya, termasuk `package` dan `import`.

??? example "FungsiDasar.kt"
    ```kotlin title="FungsiDasar.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/FungsiDasar.kt"
    ```

??? example "ParameterBawaan.kt"
    ```kotlin title="ParameterBawaan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ParameterBawaan.kt"
    ```

??? example "Overloading.kt"
    ```kotlin title="Overloading.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/Overloading.kt"
    ```

??? example "Vararg.kt"
    ```kotlin title="Vararg.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/Vararg.kt"
    ```

??? example "LambdaDasar.kt"
    ```kotlin title="LambdaDasar.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/LambdaDasar.kt"
    ```

??? example "FungsiTingkatTinggi.kt"
    ```kotlin title="FungsiTingkatTinggi.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/FungsiTingkatTinggi.kt"
    ```

??? example "KonversiSuhu.kt (jawaban latihan)"
    ```kotlin title="KonversiSuhu.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/KonversiSuhu.kt"
    ```

??? example "HitungDiskon.kt (jawaban latihan)"
    ```kotlin title="HitungDiskon.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/HitungDiskon.kt"
    ```

## Referensi

- [Fungsi](https://kotlinlang.org/docs/functions.html)
- [Lambda dan fungsi tingkat tinggi](https://kotlinlang.org/docs/lambdas.html)
