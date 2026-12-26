# Null Safety

Kadang sebuah nilai memang tidak ada, misalnya nomor telepon yang belum diisi. Di Kotlin, keadaan "tidak ada nilai" ditulis sebagai `null`.

Memakai nilai yang ternyata `null` adalah penyebab umum aplikasi tiba-tiba tertutup. Kotlin membantu mencegahnya sejak kode ditulis, dan fitur ini disebut **null safety**.

Setelah membaca artikel ini, kamu bisa:

- membedakan tipe yang boleh dan tidak boleh berisi `null`
- mengolah nilai yang mungkin `null` dengan aman
- menangani input yang salah tanpa membuat program berhenti

!!! info "Sebelum mulai"
    Contoh dijalankan di modul `latihan-kotlin` dengan Kotlin 2.2.10. Artikel ini memakai [if dan perulangan](alur-kontrol.md) serta [fungsi dan lambda](fungsi-dan-lambda.md).

## Tipe yang boleh berisi null

Secara bawaan, variabel tidak boleh berisi `null`:

```kotlin
var nama: String = "Budi"
nama = null
```

```text
Null cannot be a value of a non-null type 'String'.
```

Tambahkan `?` pada tipenya kalau nilainya memang boleh tidak ada:

```kotlin title="NullDasar.kt"
fun main() {
    var catatan: String? = "Beli susu"
    println(catatan)

    catatan = null
    println(catatan)
}
```

```text
Beli susu
null
```

| Tipe | Isi yang boleh |
|---|---|
| `String` | Selalu teks |
| `String?` | Teks atau `null` |

!!! note "null bukan teks kosong"
    `""` adalah teks yang panjangnya 0. `null` berarti tidak ada teks sama sekali.

## Kotlin meminta kita memeriksa dulu

Nilai yang mungkin `null` tidak bisa langsung dipakai:

```kotlin
fun tampilkanPanjang(teks: String?) {
    println(teks.length)
}
```

```text
Only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver of type 'String?'.
```

Cara paling sederhana adalah memeriksanya dengan `if`:

```kotlin title="PeriksaNull.kt"
fun tampilkanPanjang(teks: String?) {
    if (teks != null) {
        println("Panjang: ${teks.length}")
    } else {
        println("Tidak ada teks")
    }
}

fun main() {
    tampilkanPanjang("Kotlin")
    tampilkanPanjang(null)
}
```

```text
Panjang: 6
Tidak ada teks
```

Di dalam blok `if`, Kotlin tahu bahwa `teks` pasti berisi. Tipenya otomatis dianggap `String`, dan ini disebut **smart cast**.

## Cara yang lebih singkat

### Safe call: ?.

`?.` hanya menjalankan perintah kalau nilainya ada. Kalau `null`, hasilnya juga `null`.

### Nilai pengganti: ?:

`?:` memberi nilai pengganti kalau bagian kirinya `null`. Operator ini disebut **Elvis operator**.

```kotlin title="SafeCall.kt"
fun main() {
    val kota: String? = "Bandung"
    val alamat: String? = null

    println(kota?.length)
    println(alamat?.length)

    println(kota?.uppercase() ?: "Belum diisi")
    println(alamat?.uppercase() ?: "Belum diisi")
}
```

```text
7
null
BANDUNG
Belum diisi
```

### Menjalankan blok dengan let

`?.let { }` menjalankan isi lambda hanya kalau nilainya ada. Di dalamnya, `it` berisi nilai tersebut:

```kotlin title="NullDenganLet.kt"
fun main() {
    val email: String? = "budi@example.com"
    val telepon: String? = null

    email?.let { println("Kirim email ke $it") }
    telepon?.let { println("Telepon $it") }

    println("Selesai")
}
```

```text
Kirim email ke budi@example.com
Selesai
```

## Hindari !!

`!!` memaksa Kotlin menganggap nilainya ada. Kalau ternyata `null`, program berhenti:

```kotlin title="TandaSeru.kt"
fun main() {
    val nama: String? = null
    println(nama!!.length)
}
```

```text
Exception in thread "main" java.lang.NullPointerException
```

!!! warning "Jangan memakai !! hanya untuk menghilangkan error"
    `!!` mematikan perlindungan dari Kotlin. Pakai `if`, `?.`, atau `?:` lebih dulu.

### Pilih yang mana?

| Kebutuhan | Gunakan |
|---|---|
| Langkah berbeda saat ada dan tidak ada nilai | `if (nilai != null)` |
| Mengambil sesuatu kalau ada | `?.` |
| Memberi nilai pengganti | `?:` |
| Menjalankan beberapa perintah kalau ada | `?.let { }` |

## Menangani input yang salah

Di artikel [Program pertama](program-pertama.md#membaca-angka), program berhenti kalau pengguna mengetik `dua puluh`. Sekarang kita bisa memperbaikinya dengan `toIntOrNull()`, yang menghasilkan `null` kalau teksnya bukan bilangan bulat:

```kotlin title="InputAman.kt"
fun main() {
    print("Berapa umurmu? ")
    val umur = readln().toIntOrNull()

    if (umur == null) {
        println("Umur harus berupa angka.")
    } else {
        println("Tahun depan umurmu ${umur + 1} tahun.")
    }
}
```

| Input | Hasil |
|---|---|
| `20` | `Tahun depan umurmu 21 tahun.` |
| `dua puluh` | `Umur harus berupa angka.` |

Untuk desimal, pakai `toDoubleOrNull()`. Ingat, `3,5` dengan koma menghasilkan `null`, sedangkan `3.5` dengan titik berhasil.

### Meminta ulang sampai benar

Fungsi berikut terus bertanya sampai mendapat angka:

```kotlin title="MintaAngka.kt"
fun mintaAngka(pesan: String): Int {
    while (true) {
        print(pesan)
        val angka = readln().toIntOrNull()
        if (angka != null) return angka
        println("Masukkan angka yang benar.")
    }
}

fun main() {
    val panjang = mintaAngka("Panjang: ")
    val lebar = mintaAngka("Lebar: ")
    println("Luas: ${panjang * lebar}")
}
```

```text
Panjang: lima
Masukkan angka yang benar.
Panjang: 5
Lebar: 4
Luas: 20
```

`return` langsung mengakhiri fungsi, termasuk perulangan di dalamnya. Pola ini akan berguna di proyek mini [Kalkulator teks](proyek-kalkulator-teks.md).

## Masalah yang sering muncul

??? question "Only safe (?.) or non-null asserted (!!.) calls are allowed"
    Nilainya mungkin `null`. Periksa dengan `if`, atau pakai `?.`.

??? question "Initializer type mismatch: expected 'String', actual 'String?'"
    Nilai yang mungkin `null` dimasukkan ke variabel yang tidak boleh `null`. Beri nilai pengganti, misalnya `teks ?: ""`.

??? question "Operator call is prohibited on a nullable receiver of type 'Int?'"
    Hasil `toIntOrNull()` langsung dihitung. Periksa dulu apakah nilainya `null`.

??? question "NullPointerException"
    Cari `!!` di baris yang disebut dalam pesan error, lalu ganti dengan cara yang lebih aman.

## Latihan

1. Buat fungsi `namaTampilan(nama: String?)` yang mengembalikan `Tamu` kalau namanya `null`.
2. Ubah program bagi tagihan dari artikel [Operator](operator.md) supaya memakai `mintaAngka`.
3. Apa hasil `val teks: String? = null` lalu `println(teks?.length ?: 0)`?

??? success "Contoh jawaban nomor 1"
    ```kotlin title="NamaTampilan.kt"
    fun namaTampilan(nama: String?): String {
        return nama ?: "Tamu"
    }

    fun main() {
        println(namaTampilan("Budi"))
        println(namaTampilan(null))
    }
    ```

    Hasilnya `Budi` dan `Tamu`.

??? success "Contoh jawaban nomor 2"
    ```kotlin title="BagiTagihanAman.kt"
    fun main() {
        val total = mintaAngka("Total tagihan: ")
        val orang = mintaAngka("Jumlah orang: ")

        if (orang > 0) {
            println("Per orang: Rp${total / orang}")
            println("Sisa: Rp${total % orang}")
        } else {
            println("Jumlah orang harus lebih dari 0.")
        }
    }
    ```

    Fungsi `mintaAngka` tidak perlu ditulis ulang, karena berada di package yang sama.

??? success "Contoh jawaban nomor 3"
    Hasilnya `0`. `teks?.length` menghasilkan `null`, lalu `?:` menggantinya dengan `0`.

## Ringkasan

- Tambahkan `?` pada tipe kalau nilainya boleh `null`.
- Periksa dengan `if`, atau pakai `?.`, `?:`, dan `?.let`.
- Hindari `!!`, karena bisa menghentikan program.
- `toIntOrNull()` menangani input yang bukan angka dengan aman.

## Kode lengkap

Klik nama file untuk melihat isinya, termasuk `package` dan `import`.

??? example "NullDasar.kt"
    ```kotlin title="NullDasar.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/NullDasar.kt"
    ```

??? example "PeriksaNull.kt"
    ```kotlin title="PeriksaNull.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/PeriksaNull.kt"
    ```

??? example "SafeCall.kt"
    ```kotlin title="SafeCall.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/SafeCall.kt"
    ```

??? example "NullDenganLet.kt"
    ```kotlin title="NullDenganLet.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/NullDenganLet.kt"
    ```

??? example "TandaSeru.kt"
    ```kotlin title="TandaSeru.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/TandaSeru.kt"
    ```

??? example "InputAman.kt"
    ```kotlin title="InputAman.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/InputAman.kt"
    ```

??? example "MintaAngka.kt"
    ```kotlin title="MintaAngka.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/MintaAngka.kt"
    ```

??? example "NamaTampilan.kt (jawaban latihan)"
    ```kotlin title="NamaTampilan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/NamaTampilan.kt"
    ```

??? example "BagiTagihanAman.kt (jawaban latihan)"
    ```kotlin title="BagiTagihanAman.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/BagiTagihanAman.kt"
    ```

## Referensi

- [Null safety](https://kotlinlang.org/docs/null-safety.html)
- [Membaca input dengan aman](https://kotlinlang.org/docs/read-standard-input.html)
