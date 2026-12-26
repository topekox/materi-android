# Layout: Column, Row, dan Box

Di artikel sebelumnya, semua isi Menu Kedai tersusun ke bawah di sisi kiri. Sekarang kita mengatur posisinya: gambar di kiri, nama dan harga di tengah, tombol di kanan.

Setelah membaca artikel ini, kamu bisa:

- memilih antara `Column`, `Row`, dan `Box`
- mengatur jarak dan posisi dengan `Arrangement` dan `Alignment`
- membagi ruang dengan `weight`
- memakai modifier dalam urutan yang benar
- membuat layar bisa digulir saat isinya tidak muat

!!! info "Sebelum mulai"
    Artikel ini melanjutkan [Composable dan Preview](composable-dan-preview.md). Proyek Menu Kedai dari sana akan kita ubah.

## Hasil akhir

=== "Terang"

    ![HP menampilkan Kedai Pagi: setiap menu punya kotak huruf di kiri, nama dan harga di tengah, tombol Pesan di kanan](../assets/images/compose/layout-kedai.png){ width="270" }

=== "Gelap"

    ![Tampilan yang sama dengan latar gelap](../assets/images/compose/layout-kedai-gelap.png){ width="270" }

=== "Huruf besar"

    ![Tampilan yang sama dengan huruf lebih besar, tombol tetap di kanan](../assets/images/compose/layout-kedai-huruf-besar.png){ width="270" }

=== "Mendatar"

    ![HP diputar mendatar, tombol Pesan mengikuti tepi kanan layar](../assets/images/compose/layout-kedai-mendatar.png){ width="572" }

Kodenya sama untuk keempat tampilan. Tidak ada posisi yang ditulis dengan angka koordinat, jadi susunannya menyesuaikan sendiri dengan lebar layar.

## Tiga wadah dasar

Wadah layout adalah composable yang mengatur letak composable lain di dalamnya.

![Column menyusun A, B, C ke bawah; Row ke samping; Box menumpuk](../assets/images/compose/canvas-susunan.png)

| Wadah | Menyusun isinya | Contoh pemakaian |
|---|---|---|
| `Column` | Dari atas ke bawah | Nama di atas harga |
| `Row` | Dari kiri ke kanan | Gambar, teks, lalu tombol |
| `Box` | Bertumpuk, yang ditulis terakhir ada di atas | Label di atas gambar |

Hampir semua layar dibuat dengan **menggabungkan** ketiganya. Cara merancangnya:

1. Lihat gambarnya dari luar. Isinya tersusun ke bawah, ke samping, atau bertumpuk?
2. Tulis wadah itu.
3. Ulangi untuk setiap bagian di dalamnya.

Satu baris menu kita terurai menjadi:

```mermaid
flowchart TD
    A[Row: satu menu] --> B[Box: gambar]
    A --> C[Column: teks]
    A --> D[Button: Pesan]
    B --> E[Text: huruf awal]
    B --> F[Label: Habis]
    C --> G[Text: nama]
    C --> H[Text: harga]
```

## Mencoba di canvas

Supaya bisa bereksperimen tanpa merusak aplikasi, buat file baru `ContohLayout.kt` di package yang sama (**New → Kotlin Class/File → File**):

![Panel Android berisi ContohLayout.kt, DaftarMenu.kt, MainActivity, dan Menu.kt](../assets/images/compose/studio-layout-file.png)

Salin isinya dari bagian [Kode lengkap](#kode-lengkap), lalu buka [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi). Lima contoh tampil berdampingan:

![Mode Split: kode ContohLayout.kt di kiri, lima preview layout di kanan](../assets/images/compose/studio-layout-contoh.png)

Ubah satu nilai di kiri, lalu lihat akibatnya di kanan. Semua gambar kecil di artikel ini berasal dari file itu.

!!! note "Fungsi private untuk percobaan"
    `Kotak` hanyalah teks putih berlatar biru supaya posisinya mudah dilihat. Fungsinya `private`, sehingga hanya bisa dipakai di file ini dan tidak ikut tampil di aplikasi.

## Mengatur jarak dan posisi

`Column` dan `Row` punya dua arah:

| | Arah utama (arah menyusun) | Arah silang |
|---|---|---|
| `Row` | Ke samping: `horizontalArrangement` | Ke bawah: `verticalAlignment` |
| `Column` | Ke bawah: `verticalArrangement` | Ke samping: `horizontalAlignment` |

Cara mengingatnya: **Arrangement** membagi jarak *antar* isi di arah utama, sedangkan **Alignment** meratakan isi di arah silang.

### Arrangement

![Enam baris yang membandingkan Start, Center, End, SpaceBetween, SpaceEvenly, dan spacedBy](../assets/images/compose/canvas-arrangement.png)

| Nilai | Hasilnya |
|---|---|
| `Start`, `Center`, `End` | Isi dirapatkan di satu sisi atau di tengah |
| `SpaceBetween` | Isi pertama dan terakhir menempel di tepi, sisanya dibagi rata |
| `SpaceEvenly` | Semua jarak sama, termasuk di tepi |
| `spacedBy(8.dp)` | Jarak tetap di antara isi |

Di `Column`, nama untuk sisi atas dan bawah adalah `Top` dan `Bottom`.

Judul kedai memakai `SpaceBetween`, sehingga nama ada di kiri dan label **Buka** di kanan:

```kotlin title="DaftarMenu.kt" hl_lines="4 5 6"
@Composable
fun KepalaKedai(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Kedai Pagi", style = MaterialTheme.typography.headlineMedium)
        Label(teks = "Buka")
    }
}
```

!!! warning "SpaceBetween tidak terlihat bekerja?"
    Tanpa `fillMaxWidth()`, lebar `Row` hanya sebesar isinya. Tidak ada ruang sisa yang bisa dibagi, jadi semua nilai `Arrangement` tadi, kecuali `spacedBy`, terlihat sama.

### Alignment

![Tiga baris dengan isi di atas, di tengah, dan di bawah](../assets/images/compose/canvas-alignment.png)

Untuk `Row`, pilihannya `Alignment.Top`, `CenterVertically`, dan `Bottom`. Untuk `Column`, pilihannya `Alignment.Start`, `CenterHorizontally`, dan `End`.

`CenterVertically` membuat tombol **Pesan** sejajar dengan tengah gambar, meskipun tingginya berbeda.

## Membagi ruang dengan weight

Apa yang terjadi kalau nama menunya panjang?

![Atas: nama panjang memenuhi baris dan tombol hilang. Bawah: nama turun ke baris kedua dan tombol Pesan tetap terlihat](../assets/images/compose/canvas-weight.png)

`Row` memberi ruang kepada isinya **sesuai urutan**. Pada baris atas, nama yang panjang mengambil semua ruang lebih dulu, sehingga tombolnya hilang.

Baris bawah memakai `weight`:

```kotlin
Row(modifier = Modifier.fillMaxWidth()) {
    Text(text = nama, modifier = Modifier.weight(1f))
    Kotak("Pesan")
}
```

`weight` mengubah urutannya: isi **tanpa** `weight` diukur dulu, lalu sisa ruangnya diberikan kepada yang memakai `weight`. Tombol selalu mendapat tempat, dan nama turun ke baris berikutnya.

Kalau beberapa isi memakai `weight`, sisa ruang dibagi menurut angkanya. `1f` dan `1f` berarti sama besar, sedangkan `2f` dan `1f` berarti dua banding satu.

!!! tip "Uji dengan data yang panjang"
    Masalah ini tidak terlihat selama contohnya pendek seperti "Kopi Susu". Karena itu, `DaftarMenu.kt` punya preview khusus bernama **Nama panjang**.

`weight` hanya bisa dipakai langsung di dalam `Row` atau `Column`, karena merekalah yang membagi ruangnya.

## Memahami modifier

`Modifier` adalah rangkaian pengaturan untuk satu composable. Yang paling sering dipakai:

| Modifier | Gunanya |
|---|---|
| `padding(16.dp)` | Memberi jarak |
| `size(72.dp)` | Menentukan lebar dan tinggi |
| `fillMaxWidth()` | Mengisi seluruh lebar |
| `fillMaxSize()` | Mengisi seluruh lebar dan tinggi |
| `background(warna)` | Memberi warna latar |
| `clip(bentuk)` | Memotong sesuai bentuk, misalnya sudut bulat |

### Urutannya penting

Dua tulisan ini memakai modifier yang sama, hanya urutannya berbeda:

![Kiri: warna biru mengisi seluruh kotak. Kanan: warna biru hanya di belakang teks](../assets/images/compose/canvas-modifier.png)

```kotlin
Modifier.background(Biru).padding(16.dp) // kiri
Modifier.padding(16.dp).background(Biru) // kanan
```

Bacalah dari kiri ke kanan, **dari luar ke dalam**:

- Kiri: beri warna, lalu beri jarak di dalamnya. Warnanya ikut mengisi jarak.
- Kanan: beri jarak dulu, lalu beri warna. Jaraknya berada di luar warna.

Compose tidak punya pengaturan *margin* terpisah. Jarak luar dan jarak dalam sama-sama `padding`, dan urutannya yang membedakan.

`Label` memakai aturan ini. Bentuknya dipotong dulu, diwarnai, baru diberi jarak dalam:

```kotlin title="DaftarMenu.kt" hl_lines="7 8 9 10"
@Composable
fun Label(teks: String, modifier: Modifier = Modifier) {
    Text(
        text = teks,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onTertiary,
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.tertiary)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
```

Kalau `clip` ditulis setelah `background`, warnanya sudah terlanjur digambar kotak dan sudutnya tidak menjadi bulat.

### Apa itu dp?

`dp` adalah satuan ukuran yang menyesuaikan kepadatan layar. `72.dp` terlihat kira-kira sama besar di semua HP, meskipun jumlah pikselnya berbeda. Untuk ukuran huruf ada `sp`, yang juga mengikuti pengaturan ukuran huruf pengguna.

## Menumpuk dengan Box

Gambar menu dibuat dengan `Box`. Karena belum punya foto, kita memakai huruf pertama namanya:

```kotlin title="DaftarMenu.kt" hl_lines="8 15 16 17"
@Composable
fun GambarMenu(menu: Menu, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = menu.nama.take(1),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        if (!menu.tersedia) {
            Label(teks = "Habis", modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}
```

- `contentAlignment` menentukan posisi bawaan untuk **semua** isi.
- `Modifier.align` mengubah posisi **satu** isi saja.
- `Label` ditulis terakhir, jadi letaknya di atas huruf.

`Box` punya sembilan posisi:

| | Kiri | Tengah | Kanan |
|---|---|---|---|
| **Atas** | `TopStart` | `TopCenter` | `TopEnd` |
| **Tengah** | `CenterStart` | `Center` | `CenterEnd` |
| **Bawah** | `BottomStart` | `BottomCenter` | `BottomEnd` |

!!! note "Mengapa Start dan End, bukan kiri dan kanan?"
    Bahasa Arab dan Ibrani dibaca dari kanan. Di HP berbahasa itu, `Start` otomatis menjadi sisi kanan.

## Menggabungkan semuanya

Sekarang satu baris menu tinggal disusun dari bagian-bagian tadi:

```kotlin title="DaftarMenu.kt" hl_lines="5 11"
@Composable
fun ItemMenu(menu: Menu, modifier: Modifier = Modifier) {
    var jumlah by remember { mutableIntStateOf(0) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GambarMenu(menu = menu)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = menu.nama, style = MaterialTheme.typography.titleMedium)
            Text(text = rupiah(menu.harga))
            if (jumlah > 0) {
                Text(text = "Dipesan: $jumlah", style = MaterialTheme.typography.bodySmall)
            }
        }
        Button(onClick = { jumlah++ }, enabled = menu.tersedia) {
            Text(text = "Pesan")
        }
    }
}
```

`enabled = menu.tersedia` membuat tombol menu yang habis tampak pudar dan tidak bisa ditekan. Dengan begitu, susunan semua baris tetap sama.

Hasilnya di canvas:

![Mode Split: kode DaftarMenu.kt di kiri, preview Nama panjang, Habis, Terang, Gelap, dan Huruf besar di kanan](../assets/images/compose/studio-layout.png)

## Layar yang bisa digulir

`Column` biasa tidak bisa digulir. Isi yang melewati tepi bawah tidak bisa dijangkau, dan ini sering baru ketahuan saat HP diputar mendatar. Tambahkan `verticalScroll`:

```kotlin title="DaftarMenu.kt" hl_lines="6"
@Composable
fun DaftarMenu(daftar: List<Menu>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        KepalaKedai()
        for (menu in daftar) {
            ItemMenu(menu = menu)
        }
    }
}
```

- `rememberScrollState()` mengingat posisi gulirnya.
- `padding` ditulis setelah `verticalScroll`, jadi jaraknya ikut bergulir bersama isi.
- `spacedBy(20.dp)` menggantikan `padding(top = 24.dp)` pada setiap item. Jaraknya cukup diatur di satu tempat.

Untuk daftar yang panjang, tetap gunakan `LazyColumn`, yang dibahas di artikel tentang daftar.

Setelah desainnya sesuai, klik **Run**. Ketuk **Pesan**, putar layarnya, dan coba tema gelap.

!!! note "Hitungannya hilang saat layar diputar"
    `remember` tidak bertahan saat activity dibuat ulang. Solusinya `rememberSaveable`, yang sudah dibahas di [Activity dan Lifecycle](../dasar-android/activity-dan-lifecycle.md).

## Masalah yang sering muncul

??? question "Tombol di kanan hilang atau tulisannya tersusun ke bawah"
    Isi sebelumnya mengambil semua ruang. Beri `Modifier.weight(1f)` pada teks di sebelahnya.

??? question "Arrangement atau Alignment tidak ada pengaruhnya"
    Wadahnya hanya sebesar isinya. Tambahkan `fillMaxWidth()`, atau `fillMaxSize()` untuk seluruh layar.

??? question "Unresolved reference 'weight' atau 'align'"
    Keduanya hanya tersedia langsung di dalam wadahnya: `weight` di `Row` dan `Column`, `align` juga di `Box`. Kalau kodenya ada di composable terpisah, terima `modifier` sebagai parameter dan tentukan `weight` dari pemanggilnya.

??? question "Sudutnya tidak bulat"
    Tulis `clip` sebelum `background`.

??? question "Isi tertutup status bar"
    Teruskan `innerPadding` dari `Scaffold` ke composable terluar, seperti di `MainActivity.kt`.

## Latihan

1. Pindahkan label **Habis** ke kanan atas gambar.
2. Buat `BarisTotal` di bawah daftar: tulisan **Total** di kiri dan `Rp33.000` di kanan. Coba tanpa `SpaceBetween`.
3. Buat dua tombol sama lebar di paling bawah: **Kosongkan** dan **Bayar**.

Hasil ketiganya:

![HP menampilkan label Habis di kanan atas gambar, baris Total, serta tombol Kosongkan dan Bayar yang sama lebar](../assets/images/compose/layout-kedai-latihan.png){ width="270" }

Angka total dan tombolnya belum bekerja. Kita menghubungkannya setelah belajar state di artikel 4.4.

??? success "Contoh jawaban nomor 1"
    Di `GambarMenu`, ganti posisinya:

    ```kotlin
    Label(teks = "Habis", modifier = Modifier.align(Alignment.TopEnd))
    ```

??? success "Contoh jawaban nomor 2"
    `Spacer` adalah ruang kosong. Dengan `weight(1f)`, ia mengambil semua sisa ruang dan mendorong angkanya ke kanan:

    ```kotlin
    @Composable
    fun BarisTotal(total: Int, modifier: Modifier = Modifier) {
        Row(modifier = modifier.fillMaxWidth()) {
            Text(text = "Total")
            Spacer(modifier = Modifier.weight(1f))
            Text(text = rupiah(total))
        }
    }
    ```

    Import-nya `androidx.compose.foundation.layout.Spacer`. Panggil `BarisTotal(total = 33000)` setelah perulangan `for` di `DaftarMenu`.

??? success "Contoh jawaban nomor 3"
    `weight(1f)` pada keduanya membagi ruang sama besar:

    ```kotlin
    @Composable
    fun TombolBawah(modifier: Modifier = Modifier) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) {
                Text(text = "Kosongkan")
            }
            Button(onClick = {}, modifier = Modifier.weight(1f)) {
                Text(text = "Bayar")
            }
        }
    }
    ```

    Import-nya `androidx.compose.material3.OutlinedButton`. Panggil `TombolBawah()` setelah `BarisTotal`.

## Ringkasan

- `Column` menyusun ke bawah, `Row` ke samping, dan `Box` menumpuk.
- `Arrangement` membagi jarak di arah utama, `Alignment` meratakan di arah silang.
- `weight` memberikan sisa ruang, sehingga isi lain tidak terdesak.
- Modifier dibaca dari luar ke dalam, dan urutannya mengubah hasil.
- `verticalScroll` membuat isi tetap terjangkau di layar yang pendek.

## Kode lengkap

Klik nama file untuk melihat isinya. `Menu.kt` dan `MainActivity.kt` tidak berubah dari artikel sebelumnya.

??? example "DaftarMenu.kt"
    ```kotlin title="DaftarMenu.kt"
    --8<-- "menu-kedai-layout/app/src/main/java/id/belajarandroid/kedai/DaftarMenu.kt"
    ```

??? example "ContohLayout.kt"
    ```kotlin title="ContohLayout.kt"
    --8<-- "menu-kedai-layout/app/src/main/java/id/belajarandroid/kedai/ContohLayout.kt"
    ```

??? example "Menu.kt"
    ```kotlin title="Menu.kt"
    --8<-- "menu-kedai-layout/app/src/main/java/id/belajarandroid/kedai/Menu.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "menu-kedai-layout/app/src/main/java/id/belajarandroid/kedai/MainActivity.kt"
    ```

## Referensi

- [Dasar layout di Compose](https://developer.android.com/develop/ui/compose/layouts/basics)
- [Modifier di Compose](https://developer.android.com/develop/ui/compose/modifiers)
- [Daftar modifier](https://developer.android.com/develop/ui/compose/modifiers-list)
