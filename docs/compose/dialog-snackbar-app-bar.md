# Dialog, Snackbar, dan App Bar

Aplikasi yang nyaman dipakai selalu memberi tahu apa yang terjadi: layar apa yang sedang dibuka, apa yang baru saja dihapus, dan apakah hal itu bisa dibatalkan. Di artikel ini, kita membuat ketiganya.

Setelah membaca artikel ini, kamu bisa:

- menyusun layar dengan `Scaffold`
- membuat app bar dengan menu titik tiga
- menambahkan tombol mengambang
- menampilkan dialog konfirmasi dan dialog isian
- memberi kesempatan membatalkan lewat Snackbar

!!! info "Sebelum mulai"
    Datanya disimpan di `ViewModel`, yang dijelaskan di [State dan ViewModel](state-dan-viewmodel.md). Kolom teksnya memakai materi [Komponen Dasar dan Input](komponen-dan-input.md).

## Hasil akhir

Kita membuat aplikasi **Daftar Belanja**:

=== "Awal"

    ![Daftar empat barang dengan app bar dan tombol tambah mengambang](../assets/images/compose/belanja-awal.png){ width="270" }

=== "Menu"

    ![Menu titik tiga berisi Tandai semua dibeli dan Hapus semua](../assets/images/compose/belanja-menu.png){ width="270" }

=== "Isian"

    ![Dialog Tambah barang dengan keyboard terbuka](../assets/images/compose/belanja-isian.png){ width="270" }

=== "Konfirmasi"

    ![Dialog Hapus semua barang dengan tombol Batal dan Hapus semua](../assets/images/compose/belanja-konfirmasi.png){ width="270" }

=== "Snackbar"

    ![Pesan Telur 1 kg dihapus dengan tombol Urungkan](../assets/images/compose/belanja-snackbar.png){ width="270" }

=== "Gelap"

    ![Layar yang sama dalam mode gelap](../assets/images/compose/belanja-gelap.png){ width="270" }

## Mana yang dipakai?

| Komponen | Sifatnya | Contoh |
|---|---|---|
| **App bar** | Selalu terlihat di atas | Judul layar dan menu |
| **Dialog** | Menghentikan pengguna sampai dijawab | Konfirmasi hapus semua |
| **Snackbar** | Muncul sebentar, tidak mengganggu | "Telur dihapus", dengan **Urungkan** |

Untuk tindakan yang menghapus data, pakai aturan sederhana ini:

```mermaid
flowchart TD
    A[Pengguna menghapus] --> B{Bisa dikembalikan?}
    B -->|Ya| C[Langsung hapus, beri tombol Urungkan]
    B -->|Tidak| D[Tanyakan dulu lewat dialog]
```

Terlalu banyak dialog membuat orang menekan **OK** tanpa membaca. Simpan dialog untuk hal yang benar-benar penting.

!!! note "Bagaimana dengan Toast?"
    `Toast` juga pesan singkat, tetapi tidak bisa diberi tombol dan tampilannya tidak mengikuti tema aplikasi. Di Compose, Snackbar biasanya pilihan yang lebih baik.

## Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Daftar Belanja` |
| Package name | `id.belajarandroid.belanja` |
| Minimum SDK | API 24 |

Tambahkan library `lifecycle-viewmodel-compose` seperti di [artikel sebelumnya](state-dan-viewmodel.md#1-tambahkan-library), lalu buat file berikut:

![Panel Android berisi BelanjaViewModel.kt, DialogBelanja.kt, LayarBelanja.kt, dan MainActivity](../assets/images/compose/studio-belanja-file.png)

| File | Isinya |
|---|---|
| `BelanjaViewModel.kt` | Daftar barang dan aturannya |
| `LayarBelanja.kt` | App bar, daftar, dan Snackbar |
| `DialogBelanja.kt` | Kedua dialog |

Isi lengkapnya, termasuk tiga ikon, ada di [Kode lengkap](#kode-lengkap).

## Scaffold: kerangka layar

`Scaffold` menyediakan tempat untuk bagian-bagian umum sebuah layar:

```kotlin title="LayarBelanja.kt"
Scaffold(
    topBar = { /* app bar */ },
    floatingActionButton = { /* tombol mengambang */ },
    snackbarHost = { /* tempat Snackbar */ }
) { innerPadding ->
    IsiBelanja(modifier = Modifier.padding(innerPadding))
}
```

`Scaffold` mengatur posisi semuanya. Snackbar, misalnya, otomatis muncul di atas tombol mengambang, bukan menutupinya.

`innerPadding` berisi tinggi app bar dan bagian sistem. Kalau tidak dipasang, isi layar tertutup app bar.

!!! warning "Cukup satu Scaffold"
    Template sudah menaruh `Scaffold` di `MainActivity`. Karena sekarang ada di `LayarBelanja`, hapus yang di `MainActivity`. Kalau keduanya dipakai, jarak atas dan bawahnya bisa dobel.

## App bar

```kotlin title="LayarBelanja.kt"
val perilakuGulir = TopAppBarDefaults.pinnedScrollBehavior()

Scaffold(
    modifier = Modifier.nestedScroll(perilakuGulir.nestedScrollConnection),
    topBar = {
        TopAppBar(
            title = { Text(text = "Daftar Belanja") },
            actions = { MenuLainnya(/* ... */) },
            scrollBehavior = perilakuGulir
        )
    }
)
```

| Bagian | Gunanya |
|---|---|
| `title` | Judul layar |
| `navigationIcon` | Tombol di kiri, biasanya panah kembali |
| `actions` | Tombol di kanan |
| `scrollBehavior` | Reaksi app bar saat isi digulir |

`pinnedScrollBehavior` membuat app bar tetap di tempat dan berganti warna saat ada isi yang lewat di bawahnya. `nestedScroll` menyampaikan gerakan gulir itu ke app bar.

Pilihan lainnya adalah `CenterAlignedTopAppBar` untuk judul di tengah, serta `MediumTopAppBar` dan `LargeTopAppBar` untuk judul besar yang mengecil saat digulir.

### Mengapa ada @OptIn?

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarBelanja(viewModel: BelanjaViewModel = viewModel())
```

`TopAppBar` masih ditandai **eksperimental**: boleh dipakai, tetapi cara memanggilnya bisa berubah di versi berikutnya. `@OptIn` adalah tanda bahwa kamu sudah tahu. Tanpa itu, proyek gagal di-build.

## Menu titik tiga

Tindakan yang jarang dipakai disimpan di dalam menu:

```kotlin title="LayarBelanja.kt" hl_lines="1 7 11"
var terbuka by remember { mutableStateOf(false) }

Box {
    IconButton(onClick = { terbuka = true }) {
        Icon(painterResource(R.drawable.ic_menu), contentDescription = "Menu lainnya")
    }
    DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
        DropdownMenuItem(
            text = { Text(text = "Hapus semua") },
            onClick = {
                terbuka = false
                saatHapusSemua()
            },
            enabled = aktif
        )
    }
}
```

- `Box` membuat menu muncul di dekat tombolnya.
- `onDismissRequest` dipanggil saat pengguna mengetuk di luar menu atau menekan kembali.
- Menu **tidak menutup sendiri** setelah dipilih, jadi tulis `terbuka = false` di `onClick`.

## Tombol mengambang

`FloatingActionButton`, sering disingkat **FAB**, dipakai untuk satu tindakan utama di layar:

```kotlin
FloatingActionButton(onClick = { tambahTerbuka = true }) {
    Icon(
        painter = painterResource(R.drawable.ic_tambah),
        contentDescription = "Tambah barang"
    )
}
```

FAB melayang di atas isi layar, sehingga bisa menutupi baris paling bawah. Karena itu, `IsiBelanja` diberi `padding(bottom = 88.dp)` supaya baris terakhir tetap bisa digulir ke atasnya.

## Dialog konfirmasi

Di Compose, dialog tidak "dipanggil". Dialog ikut digambar **selama state-nya `true`**:

```kotlin title="LayarBelanja.kt"
var konfirmasiTerbuka by rememberSaveable { mutableStateOf(false) }

if (konfirmasiTerbuka) {
    DialogHapusSemua(
        jumlah = daftar.size,
        saatTutup = { konfirmasiTerbuka = false },
        saatHapus = {
            viewModel.hapusSemua()
            konfirmasiTerbuka = false
        }
    )
}
```

Isinya disusun dengan `AlertDialog`:

```kotlin title="DialogBelanja.kt"
AlertDialog(
    onDismissRequest = saatTutup,
    title = { Text(text = "Hapus semua barang?") },
    text = { Text(text = "$jumlah barang akan dihapus dan tidak bisa dikembalikan.") },
    confirmButton = {
        TextButton(
            onClick = saatHapus,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text(text = "Hapus semua")
        }
    },
    dismissButton = {
        TextButton(onClick = saatTutup) { Text(text = "Batal") }
    }
)
```

Tiga kebiasaan baik di sini:

- **Judulnya pertanyaan yang jelas**, bukan "Peringatan" atau "Apakah kamu yakin?".
- **Tombolnya menyebut tindakannya**: "Hapus semua", bukan "Ya". Orang yang tidak membaca isinya pun tahu akibatnya.
- **Akibatnya dijelaskan**, termasuk berapa barang yang hilang.

`onDismissRequest` dipanggil saat pengguna mengetuk di luar dialog atau menekan kembali. Keduanya harus berarti **batal**.

## Dialog isian

Dialog bisa berisi composable apa pun, termasuk kolom teks:

```kotlin title="DialogBelanja.kt" hl_lines="2 4"
var nama by rememberSaveable { mutableStateOf("") }
val fokus = remember { FocusRequester() }

LaunchedEffect(Unit) { fokus.requestFocus() }

AlertDialog(
    onDismissRequest = saatTutup,
    title = { Text(text = "Tambah barang") },
    text = {
        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            modifier = Modifier.focusRequester(fokus),
            label = { Text(text = "Nama barang") },
            singleLine = true
        )
    },
    confirmButton = {
        TextButton(onClick = { saatSimpan(nama) }, enabled = nama.isNotBlank()) {
            Text(text = "Simpan")
        }
    },
    dismissButton = {
        TextButton(onClick = saatTutup) { Text(text = "Batal") }
    }
)
```

`FocusRequester` memindahkan fokus ke kolom begitu dialog terbuka, sehingga keyboard langsung muncul. `LaunchedEffect(Unit)` menjalankannya sekali saja.

`nama` disimpan di dalam dialog, bukan di layar. Setiap kali dialog dibuka, kolomnya otomatis kosong lagi. Karena memakai `rememberSaveable`, tulisannya tetap ada saat HP diputar.

!!! tip "Tombol Simpan yang dimatikan"
    Di [form pesanan](komponen-dan-input.md#memeriksa-isian), tombolnya sengaja tetap aktif supaya bisa menunjukkan kolom yang salah. Dialog ini hanya punya satu kolom, jadi alasan tombolnya mati sudah jelas.

### Melihat dialog di canvas

```kotlin title="DialogBelanja.kt"
@Preview(name = "Konfirmasi", widthDp = 360, heightDp = 360)
@Composable
private fun DialogHapusSemuaPreview() {
    DaftarBelanjaTheme {
        DialogHapusSemua(jumlah = 4, saatTutup = {}, saatHapus = {})
    }
}
```

Buka filenya di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi):

![Mode Split: kode DialogBelanja.kt di kiri, preview dialog konfirmasi dan isian di kanan](../assets/images/compose/studio-belanja.png)

!!! warning "Preview dialog kosong?"
    Isi `widthDp` dan `heightDp`. Dialog digambar di jendela terpisah, sehingga tanpa ukuran itu preview-nya dianggap tidak punya isi. Untuk dialog dengan kolom teks, beri tinggi 800 dp supaya tidak tertutup keyboard tiruan.

## Snackbar

Snackbar membutuhkan tiga hal:

```kotlin title="LayarBelanja.kt"
val snackbar = remember { SnackbarHostState() }   // 1. pengatur antrean
val lingkup = rememberCoroutineScope()            // 2. tempat coroutine

Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbar) }   // 3. tempat tampil
)
```

`showSnackbar` adalah fungsi `suspend`. Ia **menunggu** sampai Snackbar hilang, lalu memberi tahu penyebabnya:

```kotlin title="LayarBelanja.kt" hl_lines="4 5 10"
saatDihapus = { barang ->
    val posisi = viewModel.hapus(barang)
    lingkup.launch {
        snackbar.currentSnackbarData?.dismiss()
        val hasil = snackbar.showSnackbar(
            message = "${barang.nama} dihapus",
            actionLabel = "Urungkan",
            duration = SnackbarDuration.Long
        )
        if (hasil == SnackbarResult.ActionPerformed) {
            viewModel.kembalikan(barang, posisi)
        }
    }
}
```

| Hasil | Artinya |
|---|---|
| `ActionPerformed` | Tombol **Urungkan** ditekan |
| `Dismissed` | Hilang sendiri atau ditutup |

`hapus` mengembalikan posisi barang, supaya barang yang diurungkan kembali ke tempat semula, bukan ke baris terakhir.

### Dua hal yang sering terlewat

**Antrean.** Snackbar ditampilkan satu per satu. Kalau pengguna menghapus lima barang dengan cepat, pesan kelima baru muncul setelah empat pesan lain selesai. `currentSnackbarData?.dismiss()` menutup pesan lama, sehingga yang terlihat selalu yang terbaru. Akibatnya, hanya penghapusan terakhir yang bisa diurungkan.

**Lama tampil.** Kalau `actionLabel` diisi tetapi `duration` tidak, Snackbar **tidak pernah hilang sendiri**. Saat kami coba, pesannya masih ada setelah 20 detik. Isi `duration` dengan jelas:

| `duration` | Kira-kira |
|---|---|
| `Short` | 4 detik |
| `Long` | 10 detik |
| `Indefinite` | Sampai ditutup |

## Mencoba di emulator

Klik **Run**, lalu coba:

| Langkah | Yang seharusnya terjadi |
|---|---|
| Tekan **+** | Keyboard langsung muncul |
| Ketik nama, lalu putar layar | Dialog dan tulisannya tetap ada |
| Hapus **Telur 1 kg**, tekan **Urungkan** | Kembali ke baris kedua |
| Pilih **Hapus semua**, lalu ketuk di luar dialog | Tidak ada yang terhapus |
| Pilih **Hapus semua**, lalu tekan **Hapus semua** | Muncul pesan daftar kosong |

Saat keyboard terbuka, tombol kembali pertama menutup keyboard, dan yang kedua menutup dialog.

## Masalah yang sering muncul

??? question "This material API is experimental"
    Tambahkan `@OptIn(ExperimentalMaterial3Api::class)` di atas composable yang memakai `TopAppBar`.

??? question "Suspend function 'showSnackbar' should be called only from a coroutine"
    Bungkus dengan `lingkup.launch { ... }`, dan ambil `lingkup` dari `rememberCoroutineScope()`.

??? question "Snackbar tidak muncul"
    Pastikan `snackbarHost` di `Scaffold` memakai `SnackbarHostState` yang sama dengan yang dipanggil `showSnackbar`.

??? question "Dialog tidak bisa ditutup"
    `onDismissRequest` dan kedua tombol harus mengubah state-nya menjadi `false`.

??? question "Baris pertama tertutup app bar"
    Pasang `Modifier.padding(innerPadding)` pada isi `Scaffold`.

??? question "Daftarnya kembali seperti semula setelah aplikasi ditutup"
    Datanya hanya ada di memori. Cara menyimpannya dibahas di bab [Data Lokal](../data-lokal/index.md).

## Latihan

1. Tambahkan menu **Hapus yang sudah dibeli**, lengkap dengan dialog konfirmasi.
2. Setelah barang ditambahkan, tampilkan Snackbar "Susu ditambahkan" tanpa tombol.
3. Tolak nama yang sudah ada di daftar. Tampilkan "Sudah ada di daftar" di bawah kolomnya.

??? success "Contoh jawaban nomor 1"
    Di `BelanjaViewModel`:

    ```kotlin
    fun hapusYangDibeli() {
        _daftar.update { daftar -> daftar.filter { !it.sudahDibeli } }
    }
    ```

    Supaya dialognya bisa dipakai dua kali, tambahkan parameter `judul` dan `tombol` ke `DialogHapusSemua`, lalu pakai di kedua `Text`-nya:

    ```kotlin
    fun DialogHapusSemua(
        jumlah: Int,
        saatTutup: () -> Unit,
        saatHapus: () -> Unit,
        judul: String = "Hapus semua barang?",
        tombol: String = "Hapus semua"
    )
    ```

    Di `LayarBelanja`:

    ```kotlin
    var konfirmasiDibeli by rememberSaveable { mutableStateOf(false) }

    if (konfirmasiDibeli) {
        DialogHapusSemua(
            jumlah = daftar.count { it.sudahDibeli },
            saatTutup = { konfirmasiDibeli = false },
            saatHapus = {
                viewModel.hapusYangDibeli()
                konfirmasiDibeli = false
            },
            judul = "Hapus yang sudah dibeli?",
            tombol = "Hapus"
        )
    }
    ```

    Terakhir, tambahkan `DropdownMenuItem` baru di `MenuLainnya` yang mengubah `konfirmasiDibeli` menjadi `true`. Aktifkan hanya kalau `daftar.any { it.sudahDibeli }`.

??? success "Contoh jawaban nomor 2"
    ```kotlin title="LayarBelanja.kt"
    saatSimpan = { nama ->
        viewModel.tambah(nama)
        tambahTerbuka = false
        lingkup.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message = "${nama.trim()} ditambahkan")
        }
    }
    ```

    Tanpa `actionLabel`, lama tampilnya otomatis `Short`.

??? success "Contoh jawaban nomor 3"
    Di `BelanjaViewModel`:

    ```kotlin
    fun sudahAda(nama: String): Boolean =
        _daftar.value.any { it.nama.equals(nama.trim(), ignoreCase = true) }
    ```

    Tambahkan parameter `sudahAda: (String) -> Boolean` ke `DialogTambah`, lalu isi dengan `viewModel::sudahAda` dari `LayarBelanja` dan `{ false }` dari preview:

    ```kotlin
    val kembar = sudahAda(nama)
    val bolehSimpan = nama.isNotBlank() && !kembar

    OutlinedTextField(
        // parameter lain tetap
        isError = kembar,
        supportingText = { if (kembar) Text(text = "Sudah ada di daftar") }
    )
    ```

    Pakai `bolehSimpan` di tombol **Simpan** dan di `onDone`. Berkat `ignoreCase`, "KOPI bubuk" dianggap sama dengan "Kopi bubuk".

## Ringkasan

- `Scaffold` mengatur posisi app bar, FAB, Snackbar, dan isi layar.
- Dialog dan menu tampil selama state-nya `true`, dan kamu yang menutupnya.
- Pakai dialog untuk tindakan yang tidak bisa dikembalikan, dan Snackbar dengan **Urungkan** untuk yang bisa.
- Tulis tindakan di tombol dialog, misalnya "Hapus semua", bukan "Ya".
- Isi `duration` kalau Snackbar punya tombol.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "BelanjaViewModel.kt"
    ```kotlin title="BelanjaViewModel.kt"
    --8<-- "daftar-belanja/app/src/main/java/id/belajarandroid/belanja/BelanjaViewModel.kt"
    ```

??? example "LayarBelanja.kt"
    ```kotlin title="LayarBelanja.kt"
    --8<-- "daftar-belanja/app/src/main/java/id/belajarandroid/belanja/LayarBelanja.kt"
    ```

??? example "DialogBelanja.kt"
    ```kotlin title="DialogBelanja.kt"
    --8<-- "daftar-belanja/app/src/main/java/id/belajarandroid/belanja/DialogBelanja.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "daftar-belanja/app/src/main/java/id/belajarandroid/belanja/MainActivity.kt"
    ```

??? example "BelanjaViewModelTest.kt"
    ```kotlin title="BelanjaViewModelTest.kt"
    --8<-- "daftar-belanja/app/src/test/java/id/belajarandroid/belanja/BelanjaViewModelTest.kt"
    ```

??? example "ic_menu.xml"
    ```xml title="res/drawable/ic_menu.xml"
    --8<-- "daftar-belanja/app/src/main/res/drawable/ic_menu.xml"
    ```

??? example "ic_sampah.xml"
    ```xml title="res/drawable/ic_sampah.xml"
    --8<-- "daftar-belanja/app/src/main/res/drawable/ic_sampah.xml"
    ```

??? example "ic_tambah.xml"
    ```xml title="res/drawable/ic_tambah.xml"
    --8<-- "daftar-belanja/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "daftar-belanja/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "daftar-belanja/gradle/libs.versions.toml"
    ```

## Referensi

- [App bar](https://developer.android.com/develop/ui/compose/components/app-bars)
- [Dialog](https://developer.android.com/develop/ui/compose/components/dialog)
- [Snackbar](https://developer.android.com/develop/ui/compose/components/snackbar)
- [Menu](https://developer.android.com/develop/ui/compose/components/menu)
