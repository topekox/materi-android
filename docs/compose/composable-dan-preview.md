# Composable dan Preview

Di Bab 3, kita sudah memakai `Text`, `Button`, dan `Column`, tetapi lebih banyak menyalin daripada memahami. Mulai bab ini, kita membuat tampilan sendiri dari awal dengan **Jetpack Compose**. Kalau belum tahu apa itu Compose atau bedanya dengan XML, baca dulu [Mengenal Jetpack Compose](mengenal-compose.md).

Setelah membaca artikel ini, kamu bisa:

- menjelaskan cara Compose membangun tampilan
- membuat composable sendiri yang bisa dipakai berulang
- memakai parameter, `if`, dan perulangan di dalam tampilan
- memahami kapan tampilan digambar ulang
- melihat hasilnya lewat preview tanpa menjalankan aplikasi

!!! info "Sebelum mulai"
    Artikel ini memakai [fungsi dan lambda](../kotlin/fungsi-dan-lambda.md) serta [data class](../kotlin/oop-dan-data-class.md). Kalau masih ragu, baca ulang keduanya.

## Hasil akhir

Kita membuat **Menu Kedai**, daftar menu dengan tombol pesan:

=== "Terang"

    ![HP menampilkan Kedai Pagi dengan Kopi Susu, Teh Tarik, dan Roti Bakar yang habis](../assets/images/compose/menu-kedai.png){ width="270" }

=== "Gelap"

    ![Tampilan yang sama dengan latar gelap](../assets/images/compose/menu-kedai-gelap.png){ width="270" }

=== "Huruf besar"

    ![Tampilan yang sama dengan ukuran huruf lebih besar](../assets/images/compose/menu-kedai-huruf-besar.png){ width="270" }

Kode untuk ketiga tampilan itu sama. Tema dan ukuran hurufnya mengikuti pengaturan HP.

## Cara berpikir Compose

Dengan cara lama, kita membuat tampilan lalu **menyuruhnya berubah** satu per satu: "ganti teks ini", "sembunyikan tombol itu". Kalau ada satu perintah yang terlupa, tampilan tidak cocok lagi dengan datanya.

Compose bekerja sebaliknya. Kita menjelaskan **tampilan yang seharusnya** untuk data tertentu, dan Compose yang mengurus perubahannya. Cara ini disebut *deklaratif*.

| | Memerintah | Menjelaskan (Compose) |
|---|---|---|
| Kita menulis | Langkah-langkah perubahan | Hasil yang diinginkan |
| Saat data berubah | Kita memperbarui tampilan | Compose memperbarui tampilan |
| Contoh | "Ubah teksnya menjadi 2" | "Teksnya adalah isi `jumlah`" |

```mermaid
flowchart LR
    A[Data] --> B[Fungsi composable]
    B --> C[Tampilan]
    C -->|Tombol ditekan| D[Data berubah]
    D --> A
```

## Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Menu Kedai` |
| Package name | `id.belajarandroid.kedai` |
| Minimum SDK | API 24 |

Lalu buat file `Menu.kt` untuk datanya:

```kotlin title="Menu.kt"
--8<-- "menu-kedai/app/src/main/java/id/belajarandroid/kedai/Menu.kt"
```

Cara membuatnya: klik kanan package `id.belajarandroid.kedai`, pilih **New → Kotlin Class/File**, ketik `Menu`, lalu pilih **File**. Lakukan hal yang sama untuk `DaftarMenu`, tempat kita menulis tampilannya nanti:

![Panel Android berisi DaftarMenu.kt, MainActivity, dan Menu.kt, dengan Menu.kt terbuka di editor](../assets/images/compose/studio-kedai-file.png)

!!! note "Mengapa nama filenya merah?"
    Merah berarti file itu belum dicatat Git. Kalau proyekmu tidak memakai Git, warnanya hitam biasa.

`rupiah(18000)` menghasilkan `Rp18.000`. `%,d` menambahkan pemisah ribuan, dan `id-ID` memilih titik sesuai kebiasaan Indonesia.

## Membuat composable

**Composable** adalah fungsi yang menjelaskan sebagian tampilan. Tandanya adalah `@Composable`:

```kotlin
@Composable
fun JudulKedai() {
    Text(text = "Kedai Pagi")
}
```

Ada tiga perbedaan dari fungsi biasa:

| Aturan | Alasannya |
|---|---|
| Ditandai `@Composable` | Compose perlu mengenalinya |
| Namanya kata benda dan diawali huruf besar | Yang dibuat adalah *sesuatu*, bukan tindakan |
| Tidak mengembalikan apa-apa | Ia menambahkan tampilan, bukan menghitung nilai |

Composable hanya bisa dipanggil dari **composable lain**. Pintu masuknya adalah `setContent` di `MainActivity`:

```mermaid
flowchart TD
    A[setContent] --> B[MenuKedaiTheme]
    B --> C[Scaffold]
    C --> D[DaftarMenu]
    D --> E[JudulKedai]
    D --> F[ItemMenu: Kopi Susu]
    D --> G[ItemMenu: Teh Tarik]
    D --> H[ItemMenu: Roti Bakar]
```

Tampilan utuh tersusun dari composable kecil yang saling memanggil.

!!! tip "rupiah bukan composable"
    Fungsi `rupiah` hanya mengubah angka menjadi teks, jadi tidak perlu `@Composable`. Tandai hanya fungsi yang memanggil composable lain.

## Memberi parameter

Judul di atas hanya bisa menulis satu nama. Dengan parameter, composable bisa dipakai untuk isi yang berbeda:

```kotlin
@Composable
fun JudulKedai(modifier: Modifier = Modifier, nama: String = "Kedai Pagi") {
    Text(
        text = nama,
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier
    )
}
```

- `nama` punya nilai bawaan, jadi `JudulKedai()` dan `JudulKedai(nama = "Kedai Sore")` sama-sama bisa dipakai.
- `style` memilih gaya huruf dari tema.
- `modifier` mengatur ukuran, jarak, dan posisi.

### Kenapa selalu ada modifier?

Composable tidak tahu akan diletakkan di mana. Karena itu, jaraknya sebaiknya ditentukan oleh **pemanggilnya**:

```kotlin
ItemMenu(menu = menu, modifier = Modifier.padding(top = 24.dp))
```

Kebiasaan yang dianjurkan:

1. Setiap composable yang menampilkan sesuatu menerima `modifier: Modifier = Modifier`.
2. Letakkan setelah parameter wajib, dan sebelum parameter opsional lain.
3. Teruskan ke **elemen terluar** di dalamnya, cukup satu kali.

Modifier dibahas lebih jauh di artikel berikutnya.

## Memakai if dan perulangan

Composable adalah kode Kotlin, jadi `if` dan `for` langsung bisa dipakai. Tidak ada bahasa khusus untuk tampilan.

```kotlin
@Composable
fun DaftarMenu(daftar: List<Menu>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp)) {
        JudulKedai()
        for (menu in daftar) {
            ItemMenu(menu = menu, modifier = Modifier.padding(top = 24.dp))
        }
    }
}
```

`Column` menyusun isinya dari atas ke bawah. Satu composable `ItemMenu` dipakai tiga kali dengan data berbeda.

Di dalam `ItemMenu`, `if` menentukan bagian yang tampil:

```kotlin
if (menu.tersedia) {
    Button(onClick = { jumlah++ }) {
        Text(text = "Pesan")
    }
    Text(text = "Dipesan: $jumlah")
} else {
    Text(text = "Habis", color = MaterialTheme.colorScheme.error)
}
```

Kita tidak "menyembunyikan" tombolnya. Untuk menu yang habis, tombol itu memang tidak pernah dibuat.

!!! note "Untuk daftar yang panjang"
    `for` di dalam `Column` membuat semua isi sekaligus. Untuk daftar panjang ada [`LazyColumn`](daftar-lazy.md).

## State dan recomposition

Angka "Dipesan" berubah setiap kali tombol ditekan. Ini bagian yang membuatnya bekerja:

```kotlin
var jumlah by remember { mutableIntStateOf(0) }
```

| Bagian | Tugasnya |
|---|---|
| `mutableIntStateOf(0)` | Menyimpan angka yang **diawasi** Compose |
| `remember` | Mengingat nilainya saat fungsi dijalankan lagi |
| `by` | Membuat kita bisa menulis `jumlah`, bukan `jumlah.value` |

Data yang diawasi seperti ini disebut **state**. Saat nilainya berubah, Compose menjalankan ulang composable yang membacanya. Proses itu disebut **recomposition**.

### Melihatnya langsung

Untuk membuktikannya, tambahkan sementara satu baris di awal `ItemMenu`, dan satu lagi di awal isi `Column` pada `DaftarMenu`:

```kotlin
Log.d("Kedai", "ItemMenu ${menu.nama}")
```

```kotlin
Log.d("Kedai", "DaftarMenu")
```

Saat aplikasi dibuka, Logcat menampilkan:

```text
DaftarMenu
ItemMenu Kopi Susu
ItemMenu Teh Tarik
ItemMenu Roti Bakar
```

Setelah tombol **Pesan** milik Kopi Susu ditekan sekali, hanya bertambah satu baris:

```text
ItemMenu Kopi Susu
```

Compose melewati bagian yang datanya tidak berubah. Hapus kedua baris itu setelah selesai mencoba.

### Kenapa harus ada remember?

Recomposition berarti fungsinya **dijalankan lagi dari awal**. Tanpa `remember`, baris ini ikut dijalankan, dan angkanya kembali ke nol:

```kotlin
var jumlah by mutableIntStateOf(0) // salah
```

Kami mencobanya: setelah **Pesan** ditekan dua kali, layar tetap menampilkan "Dipesan: 0".

### Akibatnya bagi kodemu

Composable bisa dijalankan sangat sering, dan urutannya tidak dijamin. Jadi:

- Jangan membaca file, memanggil internet, atau menyimpan data langsung di badan composable.
- Jangan mengubah variabel di luar composable dari badannya.
- Lakukan perubahan di dalam aksi seperti `onClick`, yang hanya berjalan saat ditekan.

State dibahas lengkap di artikel [State dan ViewModel](state-dan-viewmodel.md).

## Preview

Menjalankan aplikasi setiap kali mengubah jarak itu melelahkan. **Preview** menampilkan composable langsung di Android Studio:

```kotlin
@Preview(name = "Tersedia", showBackground = true)
@Composable
private fun ItemMenuPreview() {
    MenuKedaiTheme {
        ItemMenu(menu = Menu(nama = "Kopi Susu", harga = 18000))
    }
}
```

Untuk melihatnya:

1. Buka `DaftarMenu.kt`.
2. Klik ikon **Split** di kanan atas editor, yaitu yang tengah dari tiga ikon.
3. Kalau muncul **Needs build**, klik **Build & Refresh**. Android Studio perlu membuat aplikasinya dulu sebelum bisa menggambar.

Kode tampil di kiri, preview di kanan. Aturan menulis fungsinya:

| Aturan | Alasannya |
|---|---|
| Fungsi preview tidak punya parameter wajib | Android Studio tidak tahu harus mengisi apa |
| Bungkus dengan tema aplikasi | Warna dan hurufnya sama seperti aslinya |
| Beri `private` | Hanya dipakai di file itu |

Karena `ItemMenu` menerima datanya lewat parameter, kita bisa membuat preview untuk setiap keadaan, termasuk menu yang habis, tanpa mengubah data aplikasi.

### Beberapa preview sekaligus

Satu fungsi boleh punya lebih dari satu `@Preview`:

```kotlin
@Preview(name = "Terang")
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Huruf besar", fontScale = 1.5f)
@Composable
private fun DaftarMenuPreview() {
    MenuKedaiTheme {
        Surface {
            DaftarMenu(daftar = contohMenu)
        }
    }
}
```

Sekarang satu layar menampilkan semua keadaan sekaligus. Menu yang tersedia dan yang habis ada di atas, lalu daftar lengkap dalam mode terang, gelap, dan huruf besar di bawahnya:

![Mode Split: kode DaftarMenu.kt di kiri, preview Tersedia, Habis, Terang, Gelap, dan Huruf besar di kanan](../assets/images/compose/studio-kedai.png)

Coba ubah `"Pesan"` di kode menjadi `"Tambah"`. Tombol di semua preview ikut berubah, karena semuanya memakai `ItemMenu` yang sama.

`Surface` memberi warna latar dan warna teks sesuai tema. Tanpa itu, teks di preview gelap sulit dibaca.

| Parameter | Gunanya |
|---|---|
| `name` | Nama yang tampil di atas preview |
| `showBackground` | Memberi latar |
| `uiMode` | Tema terang atau gelap |
| `fontScale` | Ukuran huruf pengguna |
| `widthDp`, `heightDp` | Ukuran preview |
| `locale` | Bahasa, misalnya `"en"` |

### Mencoba tombol di preview

- **Interactive Mode** membuat preview bisa diketuk langsung di Android Studio.
- **Run Preview** memasang satu preview saja ke emulator atau HP, tanpa membuka seluruh aplikasi.

!!! warning "Preview bukan pengganti uji coba"
    Preview tidak menjalankan `MainActivity`, sehingga izin, internet, dan perpindahan layar tidak ikut diuji. Tetap jalankan aplikasinya sebelum selesai.

## Masalah yang sering muncul

??? question "@Composable invocations can only happen from the context of a @Composable function"
    Kamu memanggil composable dari fungsi biasa. Tambahkan `@Composable` di atas fungsi itu. Kalau pemanggilannya ada di dalam `onClick`, ubah state di sana, lalu tampilkan composable-nya dengan `if`.

??? question "Type 'MutableIntState' has no method 'setValue'"
    Import untuk `by` kurang. Tambahkan:

    ```kotlin
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.setValue
    ```

??? question "Angka tidak berubah saat tombol ditekan"
    Pastikan nilainya disimpan dengan `mutableIntStateOf` atau `mutableStateOf`, dan dibungkus `remember`.

??? question "Preview tidak muncul"
    Pilih tampilan **Split**, lalu tekan **Build & Refresh** kalau diminta. Preview juga tidak muncul kalau kodenya masih punya error.

??? question "Angka pesanan hilang saat layar diputar"
    `remember` tidak bertahan saat activity dibuat ulang. Pakai `rememberSaveable`, seperti di artikel [Activity dan Lifecycle](../dasar-android/activity-dan-lifecycle.md).

## Latihan

1. Tambahkan menu **Es Jeruk** seharga 12.000. Berapa composable baru yang perlu dibuat?
2. Pindahkan tulisan harga menjadi composable `Harga` dengan warna utama tema, lengkap dengan preview-nya.
3. Tampilkan tombol **Kurangi** hanya kalau jumlah pesanan lebih dari nol.

??? success "Contoh jawaban nomor 1"
    Tidak ada. Cukup tambahkan datanya di `contohMenu`:

    ```kotlin
    Menu(nama = "Es Jeruk", harga = 12000)
    ```

??? success "Contoh jawaban nomor 2"
    ```kotlin
    @Composable
    fun Harga(angka: Int, modifier: Modifier = Modifier) {
        Text(
            text = rupiah(angka),
            color = MaterialTheme.colorScheme.primary,
            modifier = modifier
        )
    }

    @Preview(showBackground = true)
    @Composable
    private fun HargaPreview() {
        MenuKedaiTheme {
            Harga(angka = 18000)
        }
    }
    ```

    Di `ItemMenu`, ganti `Text(text = rupiah(menu.harga))` menjadi `Harga(angka = menu.harga)`.

??? success "Contoh jawaban nomor 3"
    Letakkan setelah tulisan "Dipesan":

    ```kotlin
    if (jumlah > 0) {
        TextButton(onClick = { jumlah-- }) {
            Text(text = "Kurangi")
        }
    }
    ```

    Import-nya `androidx.compose.material3.TextButton`. Saat jumlah kembali ke nol, tombolnya hilang dengan sendirinya.

## Ringkasan

- Composable adalah fungsi yang menjelaskan tampilan untuk data tertentu.
- Parameter membuat composable bisa dipakai berulang, dan `modifier` membuat posisinya bisa diatur pemanggil.
- `if` dan `for` bekerja seperti di kode Kotlin lain.
- Saat state berubah, Compose menjalankan ulang bagian yang membacanya.
- Preview menampilkan banyak keadaan tanpa menjalankan aplikasi.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "menu-kedai/app/src/main/java/id/belajarandroid/kedai/MainActivity.kt"
    ```

??? example "DaftarMenu.kt"
    ```kotlin title="DaftarMenu.kt"
    --8<-- "menu-kedai/app/src/main/java/id/belajarandroid/kedai/DaftarMenu.kt"
    ```

??? example "Menu.kt"
    ```kotlin title="Menu.kt"
    --8<-- "menu-kedai/app/src/main/java/id/belajarandroid/kedai/Menu.kt"
    ```

## Referensi

- [Cara berpikir di Compose](https://developer.android.com/develop/ui/compose/mental-model)
- [Tutorial Compose](https://developer.android.com/develop/ui/compose/tutorial)
- [Preview](https://developer.android.com/develop/ui/compose/tooling/previews)
- [State di Compose](https://developer.android.com/develop/ui/compose/state)
