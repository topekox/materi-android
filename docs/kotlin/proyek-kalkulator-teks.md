# Proyek Mini: Kalkulator Teks

Proyek ini menggabungkan materi Bab 2 menjadi satu program. Kalkulatornya menerima angka dari pengguna, menangani input yang salah, dan menyimpan riwayat perhitungan.

Hasil akhirnya seperti ini:

```text
=== KALKULATOR TEKS ===
Angka pertama: 12
Operator (+, -, *, /): /
Angka kedua: 5
Hasil: 12 / 5 = 2.4
Hitung lagi? (y/t): y
Angka pertama: dua
Masukkan angka yang benar, misalnya 12 atau 3.5.
Angka pertama: 7,5
Operator (+, -, *, /): x
Operator tidak dikenal.
Operator (+, -, *, /): *
Angka kedua: 2
Hasil: 7.5 * 2 = 15
Hitung lagi? (y/t): t
Riwayat (2):
- 12 / 5 = 2.4
- 7.5 * 2 = 15
```

Materi yang dipakai:

| Bagian program | Materi |
|---|---|
| Pilihan operasi | [Enum dan data class](oop-dan-data-class.md) |
| Menghitung | [Fungsi](fungsi-dan-lambda.md) dan [when](alur-kontrol.md) |
| Input yang salah | [Null safety](null-safety.md) |
| Riwayat | [Collections](array-dan-collections.md) |

## Rancangan

```mermaid
flowchart TD
    A[Minta angka, operator, angka] --> B{Bisa dihitung?}
    B -->|Ya| C[Tampilkan dan simpan ke riwayat]
    B -->|Tidak| D[Tampilkan pesan]
    C --> E{Hitung lagi?}
    D --> E
    E -->|Ya| A
    E -->|Tidak| F[Tampilkan riwayat]
```

Kodenya dibagi menjadi dua file:

- `Perhitungan.kt` berisi data dan cara menghitung.
- `Kalkulator.kt` berisi percakapan dengan pengguna.

Dengan pemisahan ini, bagian hitungan bisa dipakai lagi tanpa bergantung pada `print` dan `readln`.

## 1. Menyiapkan package

Di modul `latihan-kotlin`, klik kanan package `id.belajarandroid.latihan`, pilih **New → Package**, lalu beri nama `id.belajarandroid.latihan.kalkulator`.

Package terpisah mencegah nama fungsi bertabrakan dengan file latihan sebelumnya. Buat kedua file di atas di dalamnya, dan awali keduanya dengan:

```kotlin
package id.belajarandroid.latihan.kalkulator
```

## 2. Membuat data

Pilihan operasi sudah pasti, jadi kita memakai enum. Setiap perhitungan disimpan dalam data class:

```kotlin title="Perhitungan.kt"
enum class Operasi(val simbol: String) {
    TAMBAH("+"),
    KURANG("-"),
    KALI("*"),
    BAGI("/")
}

data class Perhitungan(val a: Double, val operasi: Operasi, val b: Double, val hasil: Double)
```

Lalu buat fungsi untuk mencari operasi dari simbol yang diketik:

```kotlin title="Perhitungan.kt"
fun cariOperasi(simbol: String): Operasi? {
    return Operasi.entries.find { it.simbol == simbol }
}
```

`find` mengembalikan isi pertama yang cocok, atau `null` kalau tidak ada.

## 3. Menghitung

```kotlin title="Perhitungan.kt"
fun hitung(a: Double, operasi: Operasi, b: Double): Double? {
    return when (operasi) {
        Operasi.TAMBAH -> a + b
        Operasi.KURANG -> a - b
        Operasi.KALI -> a * b
        Operasi.BAGI -> if (b == 0.0) null else a / b
    }
}
```

Fungsi ini mengembalikan `Double?`. Hasil `null` berarti perhitungannya tidak bisa dilakukan, yaitu saat membagi dengan nol.

## 4. Merapikan tampilan angka

`Double` selalu ditampilkan dengan desimal, misalnya `15.0`. Fungsi berikut menghilangkan `.0` pada bilangan bulat:

```kotlin title="Perhitungan.kt"
fun rapikan(angka: Double): String {
    val bulat = angka % 1.0 == 0.0
    val muatDiLong = angka > -1e15 && angka < 1e15
    return if (bulat && muatDiLong) angka.toLong().toString() else angka.toString()
}

fun tulis(data: Perhitungan): String {
    return "${rapikan(data.a)} ${data.operasi.simbol} ${rapikan(data.b)} = ${rapikan(data.hasil)}"
}
```

- `angka % 1.0 == 0.0` berarti tidak ada bagian desimal.
- `1e15` adalah cara singkat menulis 1 diikuti 15 angka nol. Batas ini menjaga supaya angkanya masih muat di `Long`.

## 5. Meminta input

Kedua fungsi ini terus bertanya sampai jawabannya benar:

```kotlin title="Kalkulator.kt"
fun mintaAngka(pesan: String): Double {
    while (true) {
        print(pesan)
        val angka = readln().trim().replace(',', '.').toDoubleOrNull()
        if (angka != null) return angka
        println("Masukkan angka yang benar, misalnya 12 atau 3.5.")
    }
}

fun mintaOperasi(): Operasi {
    while (true) {
        print("Operator (+, -, *, /): ")
        val operasi = cariOperasi(readln().trim())
        if (operasi != null) return operasi
        println("Operator tidak dikenal.")
    }
}
```

`trim()` membuang spasi di awal dan akhir. `replace(',', '.')` membuat `7,5` diterima sebagai `7.5`.

## 6. Menyatukan semuanya

```kotlin title="Kalkulator.kt"
fun main() {
    val riwayat = mutableListOf<Perhitungan>()
    println("=== KALKULATOR TEKS ===")

    do {
        val a = mintaAngka("Angka pertama: ")
        val operasi = mintaOperasi()
        val b = mintaAngka("Angka kedua: ")

        val hasil = hitung(a, operasi, b)
        if (hasil == null) {
            println("Tidak bisa membagi dengan nol.")
        } else {
            val perhitungan = Perhitungan(a, operasi, b, hasil)
            riwayat.add(perhitungan)
            println("Hasil: ${tulis(perhitungan)}")
        }

        print("Hitung lagi? (y/t): ")
        val lagi = readln().trim()
    } while (lagi.equals("y", ignoreCase = true))

    println("Riwayat (${riwayat.size}):")
    riwayat.forEach { println("- ${tulis(it)}") }
}
```

Jalankan `main` di `Kalkulator.kt`, lalu coba beberapa perhitungan.

## 7. Menguji program

Program yang baik juga diuji dengan input yang aneh. Coba semua ini:

| Input | Hasil yang diharapkan |
|---|---|
| `12 / 5` | `2.4` |
| `7,5 * 2` | `15` |
| `-3 - 4` | `-7` |
| `8 / 0` | Pesan tidak bisa membagi dengan nol |
| `dua` sebagai angka | Diminta mengulang |
| `x` sebagai operator | Diminta mengulang |

!!! note "0.1 + 0.2"
    Hasilnya `0.30000000000000004`, bukan `0.3`. Ini sifat `Double`, seperti yang dibahas di artikel [Operator](operator.md), dan bukan kesalahan program.

## 8. Menyimpan ke Git

Kalau semuanya sudah berjalan, simpan pekerjaanmu:

```bash
git add .
git commit -m "Tambah kalkulator teks"
git push
```

## Masalah yang sering muncul

??? question "Conflicting overloads pada mintaAngka"
    File kalkulator masih berada di package yang sama dengan latihan Null safety. Pastikan baris `package` di kedua file sudah diakhiri dengan `.kalkulator`.

??? question "Unresolved reference 'Operasi'"
    Baris `package` di `Perhitungan.kt` dan `Kalkulator.kt` berbeda. Samakan keduanya.

??? question "Program berhenti setelah satu perhitungan"
    Program hanya mengulang kalau jawabannya `y` atau `Y`. Jawaban lain, termasuk `ya`, mengakhirinya.

## Tantangan

1. Tambahkan operator `%` untuk sisa pembagian.
2. Terima jawaban `ya` selain `y`.
3. Tampilkan jumlah perhitungan untuk setiap operasi di akhir program.

??? success "Contoh jawaban nomor 1"
    Tambahkan pilihan baru di `Operasi`:

    ```kotlin
    BAGI("/"),
    SISA("%")
    ```

    Kotlin akan menunjukkan bahwa `when` di fungsi `hitung` belum lengkap. Tambahkan:

    ```kotlin
    Operasi.SISA -> if (b == 0.0) null else a % b
    ```

    Terakhir, perbarui daftar simbol di pesan `mintaOperasi`.

??? success "Contoh jawaban nomor 2"
    ```kotlin
    val lagi = readln().trim().lowercase()
    } while (lagi in listOf("y", "ya"))
    ```

??? success "Petunjuk nomor 3"
    Telusuri `Operasi.entries`, lalu hitung isi riwayat dengan `count`:

    ```kotlin
    for (operasi in Operasi.entries) {
        println("${operasi.simbol}: ${riwayat.count { it.operasi == operasi }}")
    }
    ```

## Daftar periksa

- [ ] Keempat operasi memberi hasil yang benar
- [ ] Input yang salah tidak menghentikan program
- [ ] Pembagian dengan nol ditangani
- [ ] Riwayat tampil di akhir
- [ ] Kode sudah di-commit

Bab 2 selesai. Berikutnya, kita kembali ke aplikasi di [Bab 3: Dasar Android](../dasar-android/index.md).

## Kode lengkap

Klik nama file untuk melihat isinya, termasuk `package`.

??? example "Perhitungan.kt"
    ```kotlin title="Perhitungan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/kalkulator/Perhitungan.kt"
    ```

??? example "Kalkulator.kt"
    ```kotlin title="Kalkulator.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/kalkulator/Kalkulator.kt"
    ```

## Referensi

- [Enum class](https://kotlinlang.org/docs/enum-classes.html)
- [Membaca input](https://kotlinlang.org/docs/read-standard-input.html)
