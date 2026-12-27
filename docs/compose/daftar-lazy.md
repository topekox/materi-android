# Daftar: LazyColumn, LazyRow, dan Grid

Kontak, pesan, produk, lagu: hampir semua aplikasi punya layar berisi daftar panjang. Di artikel ini, kita menampilkan 200 buku tanpa membuat aplikasi terasa berat.

Setelah membaca artikel ini, kamu bisa:

- menjelaskan mengapa daftar panjang tidak memakai `Column`
- membuat daftar tegak, daftar mendatar, dan grid
- memberi `key` supaya data tidak tertukar
- menampilkan judul kelompok yang menempel di atas
- membaca dan mengatur posisi guliran

!!! info "Sebelum mulai"
    Data dan aturannya disimpan di `ViewModel`, yang dijelaskan di [State dan ViewModel](state-dan-viewmodel.md). App bar dan tombol mengambangnya dari [Dialog, Snackbar, dan App Bar](dialog-snackbar-app-bar.md).

## Hasil akhir

Kita membuat **Katalog Buku**:

=== "Daftar"

    ![Daftar buku dengan judul kelompok Fiksi dan chip kategori di atasnya](../assets/images/compose/katalog-awal.png){ width="270" }

=== "Digulir"

    ![Judul Fiksi tetap menempel di atas saat daftar digulir, dengan tombol panah ke atas](../assets/images/compose/katalog-gulir.png){ width="270" }

=== "Satu kategori"

    ![Chip Sains terpilih dan hanya buku sains yang tampil](../assets/images/compose/katalog-sains.png){ width="270" }

=== "Grid"

    ![Buku tampil sebagai kartu dalam dua kolom](../assets/images/compose/katalog-grid.png){ width="270" }

=== "Grid mendatar"

    ![Grid otomatis menjadi lima kolom saat HP diputar](../assets/images/compose/katalog-grid-datar.png){ width="572" }

## Mengapa bukan Column?

`Column` membuat **semua** isinya sekaligus, termasuk yang jauh di bawah layar. `LazyColumn` hanya membuat yang terlihat, lalu menyiapkan sisanya saat digulir. Itulah arti *lazy*, atau "malas".

Kami mencoba keduanya di emulator dengan 2.000 baris teks:

| | Baris yang dibuat | Waktu sampai tampil |
|---|---|---|
| `Column` + `verticalScroll` | 2.000 | sekitar 1,4 detik |
| `LazyColumn` | 17 | sekitar 0,2 detik |

Angka di HP kamu akan berbeda, tetapi selisihnya tetap terasa. Untuk isi yang pendek dan jumlahnya pasti, misalnya form, `Column` tetap pilihan yang tepat.

## Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Katalog Buku` |
| Package name | `id.belajarandroid.katalog` |
| Minimum SDK | API 24 |

Tambahkan library `lifecycle-viewmodel-compose` seperti di [artikel State dan ViewModel](state-dan-viewmodel.md#1-tambahkan-library). `LazyColumn` dan teman-temannya sudah termasuk di Compose, jadi tidak perlu library lain.

![Panel Android berisi Buku.kt, ItemBuku.kt, KatalogViewModel.kt, LayarKatalog.kt, dan MainActivity](../assets/images/compose/studio-katalog-file.png)

| File | Isinya |
|---|---|
| `Buku.kt` | Kategori dan 200 buku contoh |
| `KatalogViewModel.kt` | Kategori terpilih, urutan, dan favorit |
| `ItemBuku.kt` | Tampilan satu buku: baris dan kartu |
| `LayarKatalog.kt` | Daftar, grid, dan app bar |

Isi lengkapnya ada di [Kode lengkap](#kode-lengkap).

## LazyColumn

Bentuk paling sederhana:

```kotlin
LazyColumn {
    item {
        Text(text = "Semua buku")
    }
    items(items = daftarBuku) { buku ->
        Text(text = buku.judul)
    }
}
```

Berbeda dari `Column`, isinya tidak ditulis langsung. Kita memakai fungsi khusus:

| Fungsi | Gunanya |
|---|---|
| `item { }` | Satu bagian, misalnya judul atau keterangan |
| `items(daftar) { }` | Satu bagian untuk setiap data |
| `itemsIndexed(daftar) { nomor, data -> }` | Sama, ditambah nomor urut dari 0 |
| `stickyHeader { }` | Judul yang menempel di atas |

!!! warning "Import yang benar"
    Kalau `items(daftar)` merah dengan pesan *Type mismatch*, tambahkan `import androidx.compose.foundation.lazy.items`. Untuk grid, import-nya berbeda: `androidx.compose.foundation.lazy.grid.items`.

### Mengatur jarak

```kotlin
LazyColumn(
    contentPadding = PaddingValues(bottom = 72.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
)
```

- `contentPadding` memberi jarak di awal dan akhir **isi**. Di sini gunanya supaya baris terakhir tidak tertutup tombol mengambang.
- `Modifier.padding` memberi jarak di luar daftar, sehingga isinya terpotong di garis padding saat digulir.
- `spacedBy` memberi jarak antarbaris.

## key: mengenali setiap baris

Setiap baris buku bisa ditekan untuk menampilkan jumlah halamannya. Keadaan terbuka itu disimpan di dalam baris:

```kotlin title="ItemBuku.kt"
var terbuka by rememberSaveable { mutableStateOf(false) }
```

Tanpa `key`, Compose mengenali baris dari **posisinya**. Kami membuka detail Catatan Bintang di baris pertama, lalu membalik urutan daftar:

| | Baris pertama setelah dibalik |
|---|---|
| Tanpa `key` | Suara Senja, detailnya **ikut terbuka** |
| Dengan `key` | Suara Senja, detailnya tertutup |

Tanpa `key`, detail yang terbuka berpindah ke buku lain. Perbaikannya satu parameter:

```kotlin
items(items = daftar, key = { it.id }) { buku ->
    BarisBuku(/* ... */)
}
```

Syarat `key`:

- **Unik** di seluruh daftar. Dua `key` yang sama membuat aplikasi berhenti.
- **Tetap** untuk data yang sama. Jangan memakai nomor urut, karena itu sama saja dengan tanpa `key`.
- Berupa jenis yang bisa disimpan Android, misalnya `Int`, `Long`, atau `String`.

### Animasi saat baris berubah

Setelah punya `key`, baris bisa bergerak halus saat ditambah, dihapus, atau berpindah:

```kotlin
BarisBuku(
    // parameter lain
    modifier = Modifier.animateItem()
)
```

### contentType

Daftar kita punya dua jenis isi: judul kelompok dan baris buku. `contentType` memberi tahu Compose mana yang sejenis, supaya baris yang keluar layar bisa dipakai ulang untuk baris baru yang sejenis:

```kotlin
stickyHeader(key = kategori, contentType = "judul") { /* ... */ }
items(items = daftar, key = { it.id }, contentType = { "buku" }) { /* ... */ }
```

## Judul kelompok yang menempel

`groupBy` mengelompokkan buku menurut kategorinya:

```kotlin title="KatalogViewModel.kt"
val perKategori: Map<Kategori, List<Buku>>
    get() = terlihat.groupBy { it.kategori }.toSortedMap()
```

Lalu setiap kelompok ditulis dengan `for` biasa:

```kotlin title="LayarKatalog.kt" hl_lines="6 7"
LazyColumn(
    modifier = modifier.fillMaxSize(),
    state = posisi,
    contentPadding = PaddingValues(bottom = 72.dp)
) {
    for ((kategori, daftar) in keadaan.perKategori) {
        stickyHeader(key = kategori, contentType = "judul") {
            Text(
                text = "${kategori.nama} (${daftar.size})",
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        items(items = daftar, key = { it.id }, contentType = { "buku" }) { buku ->
            BarisBuku(/* ... */)
        }
    }
}
```

`for` di sini aman, karena yang diulang hanya lima kategori. Bukunya tetap lewat `items`.

Beri judulnya warna latar. Tanpa latar, tulisan buku yang lewat di bawahnya akan bertumpuk.

## LazyRow

`LazyRow` sama dengan `LazyColumn`, tetapi mendatar. Cocok untuk deretan pilihan yang mungkin tidak muat:

```kotlin title="LayarKatalog.kt"
LazyRow(
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
    items(items = Kategori.entries) { kategori ->
        FilterChip(
            selected = terpilih == kategori,
            onClick = { saatDipilih(kategori) },
            label = { Text(text = kategori.nama) }
        )
    }
}
```

`FilterChip` adalah tombol kecil untuk menyaring. Chip terakhir yang terpotong di tepi layar justru berguna: pengguna tahu deretannya bisa digeser.

## Grid

```kotlin title="LayarKatalog.kt" hl_lines="2"
LazyVerticalGrid(
    columns = GridCells.Adaptive(minSize = 150.dp),
    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 72.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
) {
    items(items = keadaan.terlihat, key = { it.id }) { buku ->
        KartuBuku(/* ... */)
    }
}
```

| Pilihan kolom | Hasilnya |
|---|---|
| `GridCells.Fixed(2)` | Selalu dua kolom |
| `GridCells.Adaptive(150.dp)` | Sebanyak yang muat, masing-masing minimal 150 dp |

`Adaptive` biasanya lebih baik. Di emulator, grid kita berisi dua kolom saat tegak dan lima kolom saat mendatar, tanpa kode tambahan.

Bandingkan keduanya di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi):

![Mode Split: kode LazyColumn di kiri, preview Daftar dan Grid di kanan](../assets/images/compose/studio-katalog.png)

## Posisi guliran

`rememberLazyListState` menyimpan posisi daftar. Posisinya bertahan saat HP diputar:

```kotlin
val posisi = rememberLazyListState()

LazyColumn(state = posisi) { /* ... */ }
```

### Tombol kembali ke atas

Tombolnya muncul setelah pengguna melewati lebih dari lima baris:

```kotlin title="LayarKatalog.kt" hl_lines="2"
val sudahJauh by remember(posisi, posisiGrid) {
    derivedStateOf {
        val pertama = if (modeGrid) posisiGrid.firstVisibleItemIndex else posisi.firstVisibleItemIndex
        pertama > 5
    }
}
```

`firstVisibleItemIndex` berubah terus selama digulir. `derivedStateOf` membuat layar digambar ulang hanya saat **jawabannya** berubah, dari belum jauh menjadi sudah jauh, bukan di setiap baris.

Saat tombolnya ditekan:

```kotlin
lingkup.launch { posisi.animateScrollToItem(0) }
```

`animateScrollToItem` bergerak halus, sedangkan `scrollToItem` langsung melompat. Keduanya `suspend`, jadi perlu `launch`.

### Mulai dari atas saat pilihan berganti

Saat kategorinya diganti di tengah guliran, posisi lama ikut terbawa. Waktu diuji, memilih **Masakan** menampilkan bagian tengah daftarnya, bukan awalnya.

Percobaan pertama kami, memanggil `scrollToItem(0)` setelah mengganti kategori, ternyata tidak selalu berhasil. Perintahnya berjalan sebelum data baru tampil, lalu daftar mengikuti `key` baris lamanya.

Yang berhasil adalah memakai posisi baru untuk setiap pilihan:

```kotlin title="LayarKatalog.kt"
val posisi = key(keadaan.kategori, keadaan.urutanTerbalik) { rememberLazyListState() }
```

`key(...)` di sini adalah fungsi Compose, berbeda dari parameter `key` di `items`. Kalau nilai di dalam kurungnya berubah, isi bloknya dibuat ulang dari awal. Saat HP diputar, nilainya tetap sama, jadi posisinya tidak hilang.

## Mencoba di emulator

Klik **Run**, lalu coba:

| Langkah | Yang seharusnya terjadi |
|---|---|
| Gulir perlahan melewati Fiksi | Judul **Sains** mendorong judul **Fiksi** |
| Tekan **Catatan Bintang**, lalu balik urutan | Detail tidak pindah ke buku lain |
| Gulir jauh, lalu pilih **Masakan** | Mulai dari atas |
| Gulir jauh, lalu putar HP | Posisinya tetap |
| Tandai favorit, lalu ganti ke grid | Tanda hatinya sama |

## Masalah yang sering muncul

??? question "Vertically scrollable component was measured with an infinity maximum height constraints"
    `LazyColumn` diletakkan di dalam `Column` yang memakai `verticalScroll`. Aplikasi berhenti, karena tinggi daftarnya tidak ada batasnya. Hapus `verticalScroll`, lalu pindahkan isi lainnya ke dalam `item { }`.

??? question "Key was already used"
    Ada dua data dengan `key` yang sama. Pakai nilai yang benar-benar unik, misalnya `id`, bukan judul.

??? question "Baris terakhir tertutup tombol mengambang"
    Tambahkan jarak bawah di `contentPadding`.

??? question "App bar tetap gelap setelah kembali ke atas"
    Ini terjadi kalau app bar memakai `pinnedScrollBehavior`, lalu daftar digulir lewat kode. App bar hanya menghitung guliran dari jari pengguna. Di aplikasi ini, kita tidak memakai `scrollBehavior`.

??? question "Guliran terasa tersendat"
    Coba versi *release* dulu, karena versi *debug* memang lebih lambat. Setelah itu, periksa apakah ada pekerjaan berat di dalam baris, misalnya mengurutkan data atau membaca file.

## Latihan

1. Tambahkan tulisan "Total 200 buku" di akhir daftar.
2. Tambahkan chip **Favorit** yang hanya menampilkan buku favorit. Kalau kosong, tampilkan "Tidak ada buku yang cocok."
3. Tambahkan kolom pencarian judul di atas chip.

??? success "Contoh jawaban nomor 1"
    Di akhir isi `LazyColumn`, setelah `for`:

    ```kotlin
    item(key = "total") {
        Text(
            text = "Total ${keadaan.terlihat.size} buku",
            modifier = Modifier.padding(16.dp)
        )
    }
    ```

??? success "Contoh jawaban nomor 2"
    Tambahkan `val hanyaFavorit: Boolean = false` ke `KatalogUiState`, lalu satu saringan di `terlihat`:

    ```kotlin
    .filter { !hanyaFavorit || it.id in favorit }
    ```

    Di `KatalogViewModel`:

    ```kotlin
    fun ubahHanyaFavorit() {
        _keadaan.update { it.copy(hanyaFavorit = !it.hanyaFavorit) }
    }
    ```

    Di awal `LazyRow`, dengan dua parameter baru di `BarisKategori`:

    ```kotlin
    item {
        FilterChip(
            selected = hanyaFavorit,
            onClick = saatFavorit,
            label = { Text(text = "Favorit") }
        )
    }
    ```

    Pesan kosongnya ditulis di awal `LazyColumn`:

    ```kotlin
    if (keadaan.terlihat.isEmpty()) {
        item(key = "kosong") {
            Text(text = "Tidak ada buku yang cocok.", modifier = Modifier.padding(16.dp))
        }
    }
    ```

    Tambahkan juga `keadaan.hanyaFavorit` ke dalam `key(...)` untuk kedua posisi guliran.

??? success "Contoh jawaban nomor 3"
    Tambahkan `val kataKunci: String = ""` ke `KatalogUiState`, lalu saringannya:

    ```kotlin
    .filter { it.judul.contains(kataKunci.trim(), ignoreCase = true) }
    ```

    Di `KatalogViewModel`:

    ```kotlin
    fun cari(kataKunci: String) {
        _keadaan.update { it.copy(kataKunci = kataKunci) }
    }
    ```

    Di `LayarKatalog`, isi kolomnya disimpan dengan `mutableStateOf`, seperti yang dijelaskan di [State dan ViewModel](state-dan-viewmodel.md#kolom-teks-di-viewmodel):

    ```kotlin
    var kataKunci by rememberSaveable { mutableStateOf("") }

    OutlinedTextField(
        value = kataKunci,
        onValueChange = {
            kataKunci = it
            viewModel.cari(it)
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        label = { Text(text = "Cari judul") },
        singleLine = true
    )
    ```

    Mencari `SUP` menampilkan 10 buku. Tambahkan juga `keadaan.kataKunci` ke dalam `key(...)`.

## Ringkasan

- `LazyColumn`, `LazyRow`, dan `LazyVerticalGrid` hanya membuat isi yang terlihat.
- Selalu beri `key` yang unik dan tetap kalau datanya bisa berubah urutan atau jumlahnya.
- `contentPadding` memberi jarak di awal dan akhir isi, tanpa memotongnya saat digulir.
- `GridCells.Adaptive` menyesuaikan jumlah kolom dengan lebar layar.
- Pakai `derivedStateOf` untuk nilai yang dihitung dari posisi guliran.
- Jangan menaruh `LazyColumn` di dalam `verticalScroll`.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "Buku.kt"
    ```kotlin title="Buku.kt"
    --8<-- "katalog-buku/app/src/main/java/id/belajarandroid/katalog/Buku.kt"
    ```

??? example "KatalogViewModel.kt"
    ```kotlin title="KatalogViewModel.kt"
    --8<-- "katalog-buku/app/src/main/java/id/belajarandroid/katalog/KatalogViewModel.kt"
    ```

??? example "ItemBuku.kt"
    ```kotlin title="ItemBuku.kt"
    --8<-- "katalog-buku/app/src/main/java/id/belajarandroid/katalog/ItemBuku.kt"
    ```

??? example "LayarKatalog.kt"
    ```kotlin title="LayarKatalog.kt"
    --8<-- "katalog-buku/app/src/main/java/id/belajarandroid/katalog/LayarKatalog.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "katalog-buku/app/src/main/java/id/belajarandroid/katalog/MainActivity.kt"
    ```

??? example "KatalogViewModelTest.kt"
    ```kotlin title="KatalogViewModelTest.kt"
    --8<-- "katalog-buku/app/src/test/java/id/belajarandroid/katalog/KatalogViewModelTest.kt"
    ```

??? example "ic_favorit.xml"
    ```xml title="res/drawable/ic_favorit.xml"
    --8<-- "katalog-buku/app/src/main/res/drawable/ic_favorit.xml"
    ```

??? example "ic_favorit_garis.xml"
    ```xml title="res/drawable/ic_favorit_garis.xml"
    --8<-- "katalog-buku/app/src/main/res/drawable/ic_favorit_garis.xml"
    ```

??? example "ic_grid.xml"
    ```xml title="res/drawable/ic_grid.xml"
    --8<-- "katalog-buku/app/src/main/res/drawable/ic_grid.xml"
    ```

??? example "ic_daftar.xml"
    ```xml title="res/drawable/ic_daftar.xml"
    --8<-- "katalog-buku/app/src/main/res/drawable/ic_daftar.xml"
    ```

??? example "ic_urut.xml"
    ```xml title="res/drawable/ic_urut.xml"
    --8<-- "katalog-buku/app/src/main/res/drawable/ic_urut.xml"
    ```

??? example "ic_atas.xml"
    ```xml title="res/drawable/ic_atas.xml"
    --8<-- "katalog-buku/app/src/main/res/drawable/ic_atas.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "katalog-buku/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "katalog-buku/gradle/libs.versions.toml"
    ```

## Referensi

- [Daftar dan grid](https://developer.android.com/develop/ui/compose/lists)
- [Praktik terbaik performa Compose](https://developer.android.com/develop/ui/compose/performance/bestpractices)
- [Chip](https://developer.android.com/develop/ui/compose/components/chip)
