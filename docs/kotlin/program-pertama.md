# Program Pertama, Input, dan Output

Di bab ini kita belajar Kotlin lewat program kecil berbasis teks. Tanpa tampilan aplikasi, kita bisa fokus pada bahasanya dulu.

Setelah membaca artikel ini, kamu bisa:

- menyiapkan tempat latihan Kotlin di Android Studio
- menulis dan menjalankan fungsi `main`
- menampilkan teks dengan `print` dan `println`
- membaca input dengan `readln`

!!! info "Versi yang dipakai"
    Contoh di artikel ini dijalankan dengan Kotlin 2.2.10.

## Menyiapkan tempat latihan

Kita memakai proyek [Halo Android](../persiapan/proyek-halo-android.md) dan menambahkan satu **modul** khusus latihan. Modul adalah bagian proyek yang bisa di-build sendiri, sehingga kode latihan tidak bercampur dengan aplikasi.

1. Buka proyek Halo Android.
2. Pilih **File → New → New Module**.
3. Pilih **Java or Kotlin Library**, lalu isi:

    | Kolom | Isi |
    |---|---|
    | **Library name** | `latihan-kotlin` |
    | **Package name** | `id.belajarandroid.latihan` |
    | **Class name** | `ProgramPertama` |
    | **Language** | Kotlin |

4. Klik **Finish**, lalu tunggu sampai Gradle sync selesai.

!!! warning "Hapus dulu isi bawaannya"
    Kolom **Library name** bisa sudah berisi `:app:lib`. Hapus semuanya, lalu ketik `latihan-kotlin`. Kalau `:app:` tertinggal, modulnya dibuat di dalam `app`.

!!! tip "Ingin mencoba tanpa memasang apa pun?"
    Buka [Kotlin Playground](https://play.kotlinlang.org) di browser. Playground cocok untuk contoh tanpa input. Untuk contoh yang memakai `readln`, gunakan Android Studio.

## Program pertama

Buka `ProgramPertama.kt`, lalu ganti isinya dengan:

```kotlin title="ProgramPertama.kt"
package id.belajarandroid.latihan

fun main() {
    println("Halo, Kotlin!")
}
```

Klik segitiga hijau di samping `fun main()`, lalu pilih **Run**. Posisinya seperti pada contoh berikut:

![Editor Android Studio dengan segitiga hijau di samping fungsi main](../assets/images/kotlin/tombol-run-main.png){ width="560" }

Hasilnya muncul di panel **Run**:

```text
Halo, Kotlin!
```

Panel itu mungkin juga menampilkan pesan dari Gradle. Abaikan saja, dan cari hasil programmu.

### Memahami kodenya

| Bagian | Artinya |
|---|---|
| `package ...` | Alamat kelompok file ini |
| `fun` | Kata kunci untuk membuat fungsi |
| `main()` | Fungsi yang dijalankan pertama kali |
| `{ }` | Batas isi fungsi |
| `println(...)` | Menampilkan teks |
| `"..."` | Teks, atau disebut **String** |

Baris perintah di Kotlin tidak perlu diakhiri titik koma.

!!! note "Mengapa aplikasi Android tidak punya main?"
    Aplikasi Android dimulai dari Activity, misalnya `MainActivity`. Fungsi `main` dipakai untuk program biasa seperti latihan ini.

## Menampilkan output

`println` berpindah baris setelah menampilkan teks, sedangkan `print` tidak:

```kotlin
println("Baris pertama")
println("Baris kedua")

print("Belajar ")
print("Kotlin")
println()
```

```text
Baris pertama
Baris kedua
Belajar Kotlin
```

`println()` tanpa isi hanya berpindah baris.

### Menyisipkan nilai

Gunakan `$` untuk menyisipkan nilai ke dalam teks. Untuk perhitungan, tambahkan kurung kurawal:

```kotlin
println("Hasil: ${7 + 3}")
```

```text
Hasil: 10
```

### Karakter khusus

| Tulisan | Hasil |
|---|---|
| `\n` | Baris baru |
| `\"` | Tanda kutip |
| `\$` | Tanda dolar |
| `\\` | Garis miring terbalik |

```kotlin
println("Dia berkata, \"Halo!\"")
println("Satu\nDua")
```

```text
Dia berkata, "Halo!"
Satu
Dua
```

## Menulis komentar

Komentar adalah catatan untuk pembaca kode. Kotlin mengabaikannya saat program berjalan.

```kotlin
// Komentar satu baris

/*
   Komentar
   beberapa baris
*/
```

Pakai komentar untuk menjelaskan **alasan**, bukan mengulang apa yang sudah jelas dari kodenya.

## Membaca input

`readln()` menunggu pengguna mengetik, lalu mengambil teksnya setelah tombol Enter ditekan.

Buat file baru: klik kanan package `id.belajarandroid.latihan`, pilih **New → Kotlin Class/File**, lalu **File**, dan beri nama `Perkenalan`.

```kotlin title="Perkenalan.kt"
package id.belajarandroid.latihan

fun main() {
    print("Siapa namamu? ")
    val nama = readln()

    println("Halo, $nama! Selamat belajar Kotlin.")
}
```

Jalankan, klik panel **Run**, ketik namamu, lalu tekan Enter:

```text
Siapa namamu? Budi
Halo, Budi! Selamat belajar Kotlin.
```

`val nama` menyimpan teks yang diketik, dan `$nama` menampilkannya. Kata `val` dibahas di [Variabel, tipe data, dan konversi](variabel-dan-tipe-data.md).

### Membaca angka

`readln()` selalu menghasilkan teks. Untuk menghitung, ubah dulu menjadi bilangan bulat dengan `toInt()`:

```kotlin title="UmurTahunDepan.kt"
package id.belajarandroid.latihan

fun main() {
    print("Siapa namamu? ")
    val nama = readln()

    print("Berapa umurmu? ")
    val umur = readln().toInt()

    println("$nama, tahun depan umurmu ${umur + 1} tahun.")
}
```

```text
Siapa namamu? Budi
Berapa umurmu? 20
Budi, tahun depan umurmu 21 tahun.
```

!!! warning "Input harus berupa angka"
    Kalau pengguna mengetik `dua puluh`, program berhenti dengan pesan:

    ```text
    Exception in thread "main" java.lang.NumberFormatException: For input string: "dua puluh"
    ```

    Cara menanganinya dibahas di [Null safety](null-safety.md#menangani-input-yang-salah).

## Masalah yang sering muncul

??? question "Segitiga hijau tidak muncul"
    Pastikan Gradle sync sudah selesai dan nama fungsinya tepat `main`, dengan huruf kecil semua.

??? question "Tombol Run menjalankan latihan, bukan aplikasi"
    Setelah menjalankan latihan, konfigurasi di samping tombol Run ikut berganti. Klik nama konfigurasi itu, lalu pilih **app**.

??? question "Yang berjalan malah aplikasi Android"
    Tombol Run di bagian atas masih memakai konfigurasi **app**. Gunakan segitiga hijau di samping `fun main()`.

??? question "Program seperti berhenti dan tidak melakukan apa-apa"
    Program mungkin sedang menunggu input. Klik panel **Run**, ketik jawabannya, lalu tekan Enter.

??? question "Unresolved reference 'printn'"
    Nama fungsinya salah ketik. Kotlin juga membedakan huruf besar dan kecil, jadi `Println` tidak sama dengan `println`.

## Latihan

1. Tampilkan nama dan kotamu dalam dua baris, hanya dengan satu `println`.
2. Buat program kartu nama yang menanyakan nama, kota, dan hobi, lalu menampilkan semuanya.
3. Apa perbedaan `print` dan `println`?

??? success "Contoh jawaban nomor 1"
    ```kotlin
    println("Budi\nBandung")
    ```

??? success "Contoh jawaban nomor 2"
    ```kotlin title="KartuNama.kt"
    package id.belajarandroid.latihan

    fun main() {
        print("Nama: ")
        val nama = readln()

        print("Kota: ")
        val kota = readln()

        print("Hobi: ")
        val hobi = readln()

        println()
        println("=== KARTU NAMA ===")
        println("Nama : $nama")
        println("Kota : $kota")
        println("Hobi : $hobi")
    }
    ```

??? success "Contoh jawaban nomor 3"
    `println` berpindah baris setelah menampilkan teks, sedangkan `print` tetap di baris yang sama.

## Ringkasan

- Program Kotlin dimulai dari fungsi `main`.
- `println` dan `print` menampilkan teks.
- `$nama` dan `${...}` menyisipkan nilai ke dalam teks.
- `readln()` membaca input sebagai teks, dan `toInt()` mengubahnya menjadi bilangan bulat.

## Kode lengkap

Klik nama file untuk melihat isinya, termasuk `package` dan `import`.

??? example "ProgramPertama.kt"
    ```kotlin title="ProgramPertama.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ProgramPertama.kt"
    ```

??? example "Perkenalan.kt"
    ```kotlin title="Perkenalan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/Perkenalan.kt"
    ```

??? example "UmurTahunDepan.kt"
    ```kotlin title="UmurTahunDepan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/UmurTahunDepan.kt"
    ```

??? example "Output.kt"
    ```kotlin title="Output.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/Output.kt"
    ```

??? example "KartuNama.kt (jawaban latihan)"
    ```kotlin title="KartuNama.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/KartuNama.kt"
    ```

## Referensi

- [Sintaks dasar Kotlin](https://kotlinlang.org/docs/basic-syntax.html)
- [Membaca input](https://kotlinlang.org/docs/read-standard-input.html)
