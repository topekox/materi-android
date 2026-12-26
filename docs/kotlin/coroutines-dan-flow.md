# Coroutines dan Flow

Mengambil data dari internet bisa memakan waktu beberapa detik. Kalau aplikasi hanya diam menunggu, layarnya akan macet. **Coroutines** membuat pekerjaan seperti itu berjalan tanpa menghentikan yang lain.

Setelah membaca artikel ini, kamu bisa:

- menjalankan pekerjaan dengan `launch` dan `async`
- menulis fungsi `suspend`
- membatalkan pekerjaan dan menangani kegagalan
- menerima data yang terus berubah dengan `Flow` dan `StateFlow`

!!! info "Versi yang dipakai"
    Kotlin 2.2.10 dan kotlinx-coroutines 1.10.2, dijalankan di modul `latihan-kotlin`.

## Menambahkan library

Coroutines membutuhkan library tambahan. Buka `build.gradle.kts` milik modul `latihan-kotlin`, lalu tambahkan di bagian paling bawah:

```kotlin title="latihan-kotlin/build.gradle.kts"
dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
}
```

Klik **Sync Now** yang muncul di atas editor, lalu tunggu sampai selesai.

!!! tip "Tentang import"
    Contoh di artikel ini membutuhkan `import`. Android Studio biasanya bisa menambahkannya lewat saran di editor. Versi lengkapnya ada di bagian [Kode lengkap](#kode-lengkap).

## Coroutine pertama

```kotlin title="CoroutinePertama.kt"
fun main() = runBlocking {
    launch {
        delay(1000)
        println("Unduhan selesai")
    }

    println("Mulai mengunduh")
    println("Aplikasi tetap bisa dipakai")
}
```

```text
Mulai mengunduh
Aplikasi tetap bisa dipakai
Unduhan selesai
```

Pesan "Unduhan selesai" muncul terakhir, walaupun ditulis paling atas. Selagi coroutine menunggu, kode lain tetap berjalan.

| Bagian | Artinya |
|---|---|
| `runBlocking` | Memulai coroutine dari `main` dan menunggu semuanya selesai |
| `launch` | Menjalankan pekerjaan baru |
| `delay(1000)` | Menunggu 1000 milidetik tanpa memblokir yang lain |

!!! warning "runBlocking hanya untuk latihan dan test"
    Di aplikasi Android, `runBlocking` bisa membuat layar macet. Di sana, coroutine dijalankan lewat scope yang mengikuti umur layar, misalnya `viewModelScope`. Kita membahasnya di bab Jetpack Compose.

## Fungsi suspend

Fungsi yang bisa menunggu tanpa memblokir ditandai dengan `suspend`:

```kotlin
suspend fun ambilNama(): String {
    delay(1000)
    return "Budi"
}
```

Fungsi `suspend` hanya bisa dipanggil dari coroutine atau dari fungsi `suspend` lain. Di sini `delay` berpura-pura menjadi pengambilan data dari internet.

### Bergantian atau bersamaan?

Secara bawaan, fungsi `suspend` dijalankan satu per satu. Dengan `async`, beberapa pekerjaan bisa berjalan bersamaan:

```kotlin title="AmbilBersamaan.kt"
fun main() = runBlocking {
    val bergantian = measureTimeMillis {
        val nama = ambilNama()
        val kota = ambilKota()
        println("$nama dari $kota")
    }
    println("Bergantian: sekitar ${bergantian / 1000} detik")

    val bersamaan = measureTimeMillis {
        val nama = async { ambilNama() }
        val kota = async { ambilKota() }
        println("${nama.await()} dari ${kota.await()}")
    }
    println("Bersamaan: sekitar ${bersamaan / 1000} detik")
}
```

```text
Budi dari Bandung
Bergantian: sekitar 2 detik
Budi dari Bandung
Bersamaan: sekitar 1 detik
```

| Fungsi | Dipakai kalau |
|---|---|
| `launch` | Tidak membutuhkan hasil |
| `async` | Membutuhkan hasil, yang diambil dengan `await()` |

## Memilih dispatcher

Dispatcher menentukan di mana pekerjaan dijalankan. Pindah dispatcher dengan `withContext`:

```kotlin title="PindahDispatcher.kt"
suspend fun hitungTotal(): Long = withContext(Dispatchers.Default) {
    (1L..1_000_000L).sum()
}
```

| Dispatcher | Cocok untuk |
|---|---|
| `Dispatchers.Main` | Memperbarui tampilan (khusus aplikasi) |
| `Dispatchers.IO` | Jaringan, file, dan database |
| `Dispatchers.Default` | Perhitungan berat |

## Membatalkan pekerjaan

Kalau pengguna menutup layar, pekerjaan yang tidak dibutuhkan lagi sebaiknya dihentikan. `launch` mengembalikan `Job` yang bisa dibatalkan:

```kotlin title="BatalkanCoroutine.kt"
fun main() = runBlocking {
    val pekerjaan = launch {
        var detik = 1
        while (true) {
            println("Berjalan $detik detik")
            detik++
            delay(1000)
        }
    }

    delay(2500)
    pekerjaan.cancelAndJoin()
    println("Dibatalkan")
}
```

```text
Berjalan 1 detik
Berjalan 2 detik
Berjalan 3 detik
Dibatalkan
```

## Menangani kegagalan

Internet bisa terputus kapan saja. Tangkap kegagalannya dengan `try` dan `catch`:

```kotlin title="TanganiGagal.kt"
suspend fun ambilBerita(): String {
    delay(500)
    throw IOException("Internet terputus")
}

fun main() = runBlocking {
    try {
        println(ambilBerita())
    } catch (e: IOException) {
        println("Gagal: ${e.message}")
    }
}
```

```text
Gagal: Internet terputus
```

Tangkap jenis kegagalan yang spesifik, seperti `IOException`. Menangkap semua `Exception` bisa mengganggu proses pembatalan coroutine.

## Flow: data yang datang bertahap

Fungsi `suspend` menghasilkan satu nilai. **Flow** bisa mengirim banyak nilai secara bertahap, misalnya progres unduhan:

```kotlin title="FlowPertama.kt"
fun progresUnduhan(): Flow<Int> = flow {
    for (persen in 0..100 step 50) {
        emit(persen)
        delay(500)
    }
}

fun main() = runBlocking {
    progresUnduhan().collect { persen ->
        println("Progres: $persen%")
    }
    println("Selesai")
}
```

```text
Progres: 0%
Progres: 50%
Progres: 100%
Selesai
```

- `emit` mengirim nilai.
- `collect` menerima setiap nilai. Flow ini baru berjalan setelah `collect` dipanggil.

Flow bisa diolah seperti collections:

```kotlin title="OlahFlow.kt"
fun main() = runBlocking {
    flowOf(1, 2, 3, 4, 5, 6)
        .filter { it % 2 == 0 }
        .map { it * 10 }
        .collect { println(it) }
}
```

```text
20
40
60
```

## StateFlow: menyimpan keadaan terbaru

`StateFlow` selalu punya satu nilai terbaru dan memberi tahu saat nilainya berubah:

```kotlin title="ContohStateFlow.kt"
fun main() = runBlocking {
    val skor = MutableStateFlow(0)

    val pengamat = launch {
        skor.collect { println("Skor: $it") }
    }

    delay(100)
    skor.value = 10
    delay(100)
    skor.value = 25
    delay(100)

    pengamat.cancel()
}
```

```text
Skor: 0
Skor: 10
Skor: 25
```

`collect` pada `StateFlow` tidak pernah selesai sendiri, sehingga pengamatnya perlu dibatalkan. Di aplikasi, `StateFlow` sering dipakai untuk mengirim data dari ViewModel ke tampilan.

| | Fungsi suspend | Flow | StateFlow |
|---|---|---|---|
| **Jumlah nilai** | Satu | Banyak | Banyak, dan menyimpan yang terbaru |
| **Contoh** | Mengambil profil | Progres unduhan | Keadaan layar |

## Masalah yang sering muncul

??? question "Suspend function can only be called from a coroutine or another suspend function"
    Fungsi `suspend` dipanggil dari fungsi biasa. Panggil dari dalam coroutine, atau tandai fungsi pemanggilnya dengan `suspend`.

??? question "Unresolved reference 'kotlinx' atau 'launch'"
    Library belum ditambahkan, Gradle belum disinkronkan, atau `import`-nya belum ada.

??? question "'launch' can not be called without the corresponding coroutine scope"
    `launch` harus dipanggil dari sebuah scope, misalnya di dalam `runBlocking { }`.

??? question "Program tidak selesai setelah memakai StateFlow"
    `collect` masih berjalan. Batalkan `Job`-nya seperti pada contoh.

## Latihan

1. Buat Flow yang menghitung mundur dari 3 sampai 1 dengan jeda satu detik, lalu tampilkan "Mulai!".
2. Kapan sebaiknya memakai `launch`, dan kapan `async`?
3. Dispatcher apa yang cocok untuk membaca file?

??? success "Contoh jawaban nomor 1"
    ```kotlin title="HitungMundur.kt"
    fun hitungMundur(dari: Int) = flow {
        for (angka in dari downTo 1) {
            emit(angka)
            delay(1000)
        }
    }

    fun main() = runBlocking {
        hitungMundur(3).collect { println(it) }
        println("Mulai!")
    }
    ```

??? success "Contoh jawaban nomor 2"
    Pakai `launch` kalau tidak membutuhkan hasil, misalnya menyimpan catatan. Pakai `async` kalau membutuhkan hasil dari beberapa pekerjaan yang berjalan bersamaan.

??? success "Contoh jawaban nomor 3"
    `Dispatchers.IO`.

## Ringkasan

- Coroutines menjalankan pekerjaan lama tanpa membuat program macet.
- Fungsi `suspend` bisa menunggu dan hanya dipanggil dari coroutine atau fungsi `suspend` lain.
- `launch` untuk pekerjaan tanpa hasil, dan `async` untuk yang membutuhkan hasil.
- `Flow` mengirim nilai bertahap, sedangkan `StateFlow` menyimpan keadaan terbaru.

## Kode lengkap

Klik nama file untuk melihat isinya, termasuk `package` dan `import`.

??? example "CoroutinePertama.kt"
    ```kotlin title="CoroutinePertama.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/CoroutinePertama.kt"
    ```

??? example "AmbilBersamaan.kt"
    ```kotlin title="AmbilBersamaan.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/AmbilBersamaan.kt"
    ```

??? example "PindahDispatcher.kt"
    ```kotlin title="PindahDispatcher.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/PindahDispatcher.kt"
    ```

??? example "BatalkanCoroutine.kt"
    ```kotlin title="BatalkanCoroutine.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/BatalkanCoroutine.kt"
    ```

??? example "TanganiGagal.kt"
    ```kotlin title="TanganiGagal.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/TanganiGagal.kt"
    ```

??? example "FlowPertama.kt"
    ```kotlin title="FlowPertama.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/FlowPertama.kt"
    ```

??? example "OlahFlow.kt"
    ```kotlin title="OlahFlow.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/OlahFlow.kt"
    ```

??? example "ContohStateFlow.kt"
    ```kotlin title="ContohStateFlow.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/ContohStateFlow.kt"
    ```

??? example "HitungMundur.kt (jawaban latihan)"
    ```kotlin title="HitungMundur.kt"
    --8<-- "latihan-kotlin/src/main/java/id/belajarandroid/latihan/HitungMundur.kt"
    ```

## Referensi

- [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Flow](https://kotlinlang.org/docs/flow.html)
- [Coroutines di Android](https://developer.android.com/kotlin/coroutines)
- [StateFlow dan SharedFlow](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow)
