# Pemrograman Berorientasi Objek dan Data Class

Dalam pemrograman berorientasi objek (OOP), data dan fungsi yang berkaitan dikumpulkan dalam satu **class**. Kode Android memakai class di mana-mana, termasuk `MainActivity`.

Setelah membaca artikel ini, kamu bisa:

- membuat class dan objek
- melindungi data dengan `private`
- memakai pewarisan dan interface
- menyimpan data dengan data class dan enum

!!! info "Sebelum mulai"
    Contoh dijalankan di modul `latihan-kotlin` dengan Kotlin 2.2.10. Artikel ini cukup panjang. Kalau baru pertama kali belajar OOP, bacalah sampai [Data class](#data-class) dulu, lalu lanjutkan di lain waktu.

## Class dan objek

**Class** adalah rancangan, sedangkan **objek** adalah hasil jadinya. Dari satu class, kita bisa membuat banyak objek.

```kotlin title="KelasDasar.kt"
class Kucing(val nama: String, var umur: Int) {
    fun perkenalan() {
        println("Aku $nama, umurku $umur tahun.")
    }

    fun ulangTahun() {
        umur++
    }
}

fun main() {
    val milo = Kucing("Milo", 2)
    val luna = Kucing("Luna", 5)

    milo.ulangTahun()
    milo.perkenalan()
    luna.perkenalan()
}
```

```text
Aku Milo, umurku 3 tahun.
Aku Luna, umurku 5 tahun.
```

| Istilah | Pada contoh |
|---|---|
| **Class** | `Kucing` |
| **Constructor** | `(val nama: String, var umur: Int)`, yaitu data yang diminta saat objek dibuat |
| **Property** | `nama` dan `umur` |
| **Method** | `perkenalan()` dan `ulangTahun()` |
| **Objek** | `milo` dan `luna` |

Setiap objek punya data sendiri. Umur Milo bertambah, tetapi umur Luna tetap.

!!! tip "Nama class"
    Awali setiap kata dengan huruf besar, misalnya `DaftarBelanja`. Gaya ini disebut PascalCase.

## Melindungi data

Saldo rekening seharusnya tidak bisa diubah sembarangan dari luar. Kita bisa membatasinya:

```kotlin title="ContohRekening.kt"
class Rekening(val pemilik: String, saldoAwal: Int = 0) {
    var saldo = saldoAwal
        private set

    fun setor(jumlah: Int) {
        if (jumlah > 0) saldo += jumlah
    }

    fun tarik(jumlah: Int): Boolean {
        if (jumlah <= 0 || jumlah > saldo) return false
        saldo -= jumlah
        return true
    }
}

fun main() {
    val rekening = Rekening("Budi", 100_000)

    rekening.setor(50_000)
    println(rekening.tarik(200_000))
    println(rekening.tarik(30_000))
    println("Saldo ${rekening.pemilik}: Rp${rekening.saldo}")
}
```

```text
false
true
Saldo Budi: Rp120000
```

`private set` berarti `saldo` bisa dibaca dari luar, tetapi hanya bisa diubah dari dalam class. Semua perubahan harus melewati `setor` dan `tarik`, yang memeriksa jumlahnya. Prinsip ini disebut **enkapsulasi**.

| Penanda | Bisa diakses dari |
|---|---|
| `public` (bawaan) | Mana saja |
| `private` | Dalam class itu saja |
| `protected` | Class itu dan turunannya |
| `internal` | Modul yang sama |

## Data class

Untuk class yang tugas utamanya menyimpan data, tambahkan kata `data`:

```kotlin title="ContohDataClass.kt"
data class Kontak(val nama: String, val telepon: String)

fun main() {
    val budi = Kontak("Budi", "0800-1111")
    println(budi)
    println(budi == Kontak("Budi", "0800-1111"))

    val nomorBaru = budi.copy(telepon = "0800-2222")
    println(nomorBaru)

    val (nama, telepon) = nomorBaru
    println("$nama - $telepon")
}
```

```text
Kontak(nama=Budi, telepon=0800-1111)
true
Kontak(nama=Budi, telepon=0800-2222)
Budi - 0800-2222
```

Kotlin otomatis menyediakan:

- **Tampilan yang mudah dibaca** saat dicetak.
- **Perbandingan isi** dengan `==`. Pada class biasa, `==` menghasilkan `false` untuk dua objek berbeda, walaupun isinya sama.
- **`copy()`** untuk membuat salinan dengan sebagian data yang diubah.
- **Pemecahan data** ke beberapa variabel, seperti `val (nama, telepon)`.

!!! tip "Pakai val di data class"
    Daripada mengubah objek lama, buat salinan baru dengan `copy()`. Pola ini akan sering dipakai saat mengelola state di Jetpack Compose.

## Enum class

Enum dipakai kalau pilihannya sudah pasti dan terbatas:

```kotlin title="StatusPesanan.kt"
enum class Status(val label: String) {
    DIPROSES("Sedang diproses"),
    DIKIRIM("Dalam perjalanan"),
    SELESAI("Sudah diterima")
}

fun saran(status: Status) = when (status) {
    Status.DIPROSES -> "Tunggu konfirmasi"
    Status.DIKIRIM -> "Siapkan alamat"
    Status.SELESAI -> "Beri ulasan"
}

fun main() {
    for (status in Status.entries) {
        println("${status.label}: ${saran(status)}")
    }
}
```

```text
Sedang diproses: Tunggu konfirmasi
Dalam perjalanan: Siapkan alamat
Sudah diterima: Beri ulasan
```

`when` di sini tidak membutuhkan `else`, karena semua kemungkinan sudah ditulis. Kalau nanti ada status baru yang belum ditangani, Kotlin akan memberi tahu.

## Pewarisan

Class bisa mewarisi property dan method dari class lain:

```kotlin title="Pewarisan.kt"
open class Karyawan(val nama: String) {
    open fun tugas() = "Bekerja"
}

class Programmer(nama: String, val bahasa: String) : Karyawan(nama) {
    override fun tugas() = "Menulis kode $bahasa"
}

class Desainer(nama: String) : Karyawan(nama) {
    override fun tugas() = "Merancang tampilan"
}

fun main() {
    val tim = listOf(
        Programmer("Ani", "Kotlin"),
        Desainer("Budi"),
        Karyawan("Citra")
    )

    for (orang in tim) {
        println("${orang.nama}: ${orang.tugas()}")
    }
}
```

```text
Ani: Menulis kode Kotlin
Budi: Merancang tampilan
Citra: Bekerja
```

- `open` mengizinkan class atau method diubah oleh turunannya. Tanpa `open`, keduanya terkunci.
- `:` berarti "turunan dari".
- `override` mengganti isi method dari class induk.

Pemanggilan `orang.tugas()` sama untuk semua, tetapi hasilnya mengikuti jenis objeknya. Ini disebut **polimorfisme**.

!!! note "Di proyek Halo Android"
    `class MainActivity : ComponentActivity()` berarti `MainActivity` adalah turunan `ComponentActivity`. Method `onCreate` di dalamnya ditulis dengan `override`.

## Abstract class dan interface

### Abstract class

Abstract class adalah induk yang belum lengkap. Turunannya wajib mengisi bagian yang ditandai `abstract`:

```kotlin title="BentukAbstrak.kt"
abstract class Bentuk(val nama: String) {
    abstract fun luas(): Double

    fun tampilkan() {
        println("Luas $nama: ${luas()}")
    }
}

class Persegi(private val sisi: Double) : Bentuk("persegi") {
    override fun luas() = sisi * sisi
}

class Segitiga(private val alas: Double, private val tinggi: Double) : Bentuk("segitiga") {
    override fun luas() = alas * tinggi / 2
}

fun main() {
    Persegi(4.0).tampilkan()
    Segitiga(6.0, 3.0).tampilkan()
}
```

```text
Luas persegi: 16.0
Luas segitiga: 9.0
```

### Interface

Interface menjelaskan **kemampuan** yang harus dimiliki class. Satu class boleh memakai beberapa interface:

```kotlin title="ContohInterface.kt"
interface BisaDiputar {
    fun putar()
}

interface BisaDibagikan {
    fun bagikan() {
        println("Tautan disalin")
    }
}

class Lagu(val judul: String) : BisaDiputar, BisaDibagikan {
    override fun putar() {
        println("Memutar $judul")
    }
}

fun main() {
    val lagu = Lagu("Lagu Pagi")
    lagu.putar()
    lagu.bagikan()
}
```

```text
Memutar Lagu Pagi
Tautan disalin
```

`bagikan` sudah punya isi bawaan, jadi tidak wajib ditulis ulang.

| | Abstract class | Interface |
|---|---|---|
| **Jumlah per class** | Satu | Boleh beberapa |
| **Constructor** | Bisa punya | Tidak punya |
| **Cocok untuk** | Kelompok sejenis | Kemampuan |

## object dan companion object

`object` membuat class yang hanya punya **satu objek**. `companion object` menyimpan hal yang dimiliki class, bukan setiap objeknya:

```kotlin title="ContohObject.kt"
object Pengaturan {
    var bahasa = "Indonesia"
}

class Suhu(val celsius: Double) {
    companion object {
        const val TITIK_BEKU = 0.0

        fun beku() = Suhu(TITIK_BEKU)
    }
}

fun main() {
    Pengaturan.bahasa = "Inggris"
    println(Pengaturan.bahasa)

    println(Suhu.beku().celsius)
}
```

```text
Inggris
0.0
```

Keduanya dipanggil lewat nama class, tanpa membuat objek dulu.

## Masalah yang sering muncul

??? question "This type is final, so it cannot be extended"
    Class induknya belum ditandai `open`.

??? question "Cannot access ...: it is private"
    Data itu hanya bisa diakses dari dalam class-nya. Pakai method yang disediakan, misalnya `setor()`.

??? question "Unresolved reference untuk parameter constructor"
    Parameter tanpa `val` atau `var` tidak menjadi property, jadi tidak bisa dipakai di dalam method. Tambahkan `val`.

??? question "Redeclaration"
    Ada dua class bernama sama di package yang sama. Ganti salah satu namanya.

## Latihan

1. Buat class `Penghitung` dengan method `tambah()` dan `reset()`. Nilainya tidak boleh diubah langsung dari luar.
2. Buat data class `Buku` berisi judul, jumlah halaman, dan status selesai. Tampilkan judul buku yang sudah selesai dibaca.
3. Kapan sebaiknya memakai data class, dan kapan class biasa?

??? success "Contoh jawaban nomor 1"
    ```kotlin title="ContohPenghitung.kt"
    class Penghitung {
        var nilai = 0
            private set

        fun tambah() {
            nilai++
        }

        fun reset() {
            nilai = 0
        }
    }

    fun main() {
        val penghitung = Penghitung()
        penghitung.tambah()
        penghitung.tambah()
        println(penghitung.nilai)

        penghitung.reset()
        println(penghitung.nilai)
    }
    ```

    Hasilnya `2`, lalu `0`.

??? success "Contoh jawaban nomor 2"
    ```kotlin title="DaftarBuku.kt"
    data class Buku(val judul: String, val halaman: Int, val selesai: Boolean = false)

    fun main() {
        val daftar = listOf(
            Buku("Belajar Kotlin", 250, selesai = true),
            Buku("Dasar Android", 400),
            Buku("Resep Harian", 120, selesai = true)
        )

        println(daftar.filter { it.selesai }.map { it.judul })
        println("Total halaman: ${daftar.sumOf { it.halaman }}")
    }
    ```

    Hasilnya `[Belajar Kotlin, Resep Harian]` dan `Total halaman: 770`.

??? success "Contoh jawaban nomor 3"
    Pakai data class kalau tugas utamanya menyimpan data, misalnya kontak atau catatan. Pakai class biasa kalau yang utama adalah perilaku atau aturannya, misalnya rekening.

## Ringkasan

- Class adalah rancangan, dan objek adalah hasilnya.
- `private` melindungi data dari perubahan yang tidak diinginkan.
- Data class cocok untuk menyimpan data, dan enum untuk pilihan yang terbatas.
- Class perlu `open` supaya bisa diwariskan.
- Interface menjelaskan kemampuan, dan satu class boleh memakai beberapa.

## Kode lengkap

Klik nama file untuk melihat isinya, termasuk `package` dan `import`.

??? example "KelasDasar.kt"
    ```kotlin title="KelasDasar.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/KelasDasar.kt"
    ```

??? example "ContohRekening.kt"
    ```kotlin title="ContohRekening.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ContohRekening.kt"
    ```

??? example "ContohDataClass.kt"
    ```kotlin title="ContohDataClass.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ContohDataClass.kt"
    ```

??? example "StatusPesanan.kt"
    ```kotlin title="StatusPesanan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/StatusPesanan.kt"
    ```

??? example "Pewarisan.kt"
    ```kotlin title="Pewarisan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/Pewarisan.kt"
    ```

??? example "BentukAbstrak.kt"
    ```kotlin title="BentukAbstrak.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/BentukAbstrak.kt"
    ```

??? example "ContohInterface.kt"
    ```kotlin title="ContohInterface.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ContohInterface.kt"
    ```

??? example "ContohObject.kt"
    ```kotlin title="ContohObject.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ContohObject.kt"
    ```

??? example "ContohPenghitung.kt (jawaban latihan)"
    ```kotlin title="ContohPenghitung.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ContohPenghitung.kt"
    ```

??? example "DaftarBuku.kt (jawaban latihan)"
    ```kotlin title="DaftarBuku.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/DaftarBuku.kt"
    ```

## Referensi

- [Class](https://kotlinlang.org/docs/classes.html)
- [Pewarisan](https://kotlinlang.org/docs/inheritance.html)
- [Data class](https://kotlinlang.org/docs/data-classes.html)
- [Enum class](https://kotlinlang.org/docs/enum-classes.html)
- [Interface](https://kotlinlang.org/docs/interfaces.html)
