# State dan ViewModel

Di artikel sebelumnya, `FormPesanan` menyimpan sepuluh state sekaligus. Kalau aplikasinya bertambah besar, tampilan dan aturan harga akan bercampur di satu tempat. Di artikel ini, kita memisahkannya dengan **ViewModel**.

Setelah membaca artikel ini, kamu bisa:

- memilih tempat yang tepat untuk menyimpan state
- memindahkan state ke atas (*state hoisting*)
- membuat `ViewModel` dengan `StateFlow`
- menjalankan pekerjaan yang tetap berlanjut saat layar diputar
- menyelamatkan data saat aplikasi dihentikan sistem
- menguji aturan aplikasi tanpa emulator

!!! info "Sebelum mulai"
    Baca dulu [Layout](layout.md), karena kita melanjutkan Menu Kedai dari sana. `StateFlow` dan `launch` dijelaskan di [Coroutines dan Flow](../kotlin/coroutines-dan-flow.md).

## Hasil akhir

Menu Kedai sekarang punya keranjang belanja:

=== "Awal"

    ![Daftar menu dengan total Rp0, tombol Kosongkan dan Bayar tidak aktif](../assets/images/compose/keranjang-awal.png){ width="270" }

=== "Terisi"

    ![Kopi Susu berjumlah 2 dan Teh Tarik 1 dengan total Rp51.000](../assets/images/compose/keranjang-terisi.png){ width="270" }

=== "Membayar"

    ![Tombol Bayar berubah menjadi Membayar dengan lingkaran berputar](../assets/images/compose/keranjang-bayar.png){ width="270" }

=== "Berhasil"

    ![Tulisan Pembayaran Rp51.000 berhasil dan keranjang kembali kosong](../assets/images/compose/keranjang-berhasil.png){ width="270" }

Pembayarannya hanya pura-pura: aplikasi menunggu lima detik, seperti sedang menghubungi server.

## Mengingat kembali: state dan recomposition

**State** adalah data yang bisa berubah dan memengaruhi tampilan. Saat nilainya berubah, Compose menjalankan ulang composable yang membacanya. Proses itu disebut **recomposition**.

```kotlin
var jumlah by remember { mutableIntStateOf(0) }
```

| Bagian | Gunanya |
|---|---|
| `mutableIntStateOf(0)` | Membuat nilai yang diawasi Compose |
| `remember` | Mengingat nilainya saat recomposition |
| `by` | Supaya cukup menulis `jumlah`, bukan `jumlah.value` |

Tanpa `remember`, `jumlah` dibuat ulang dari 0 setiap kali layar digambar ulang.

## Masalahnya: total ada di mana?

Di Menu Kedai versi [Layout](layout.md), setiap `ItemMenu` menyimpan jumlahnya sendiri. Akibatnya, tidak ada bagian lain yang bisa membaca jumlah itu:

```mermaid
flowchart TD
    A[DaftarMenu] --> B["Kopi: jumlah = 2"]
    A --> C["Teh: jumlah = 1"]
    A --> D["Total = ?"]
```

Untuk menghitung total, jumlahnya harus disimpan di tempat yang bisa dibaca semuanya.

## State hoisting

**State hoisting** berarti memindahkan state ke composable di atasnya. Composable di bawah menerima nilai, lalu melapor lewat fungsi:

```kotlin title="ItemMenu.kt"
@Composable
fun ItemMenu(
    menu: Menu,
    jumlah: Int,
    aktif: Boolean,
    saatTambah: () -> Unit,
    saatKurangi: () -> Unit,
    modifier: Modifier = Modifier
)
```

Ini pola yang sama dengan `value` dan `onValueChange` di kolom teks. **Data turun, laporan naik**:

```mermaid
flowchart TD
    A[Pemilik state] -->|"jumlah = 2"| B[ItemMenu]
    B -->|"saatTambah()"| A
```

Composable yang tidak menyimpan state disebut **stateless**. Ia mudah dibuatkan preview dan dipakai ulang.

!!! tip "Seberapa tinggi memindahkannya?"
    Pindahkan ke composable terendah yang menaungi semua pembacanya. State yang hanya dipakai satu composable tidak perlu dipindah.

## Mengapa perlu ViewModel?

State hoisting belum menyelesaikan semuanya. **ViewModel** adalah kelas yang menyimpan state layar dan aturan aplikasinya, dan tetap hidup saat Activity dibuat ulang.

Bandingkan dengan `remember` dan `rememberSaveable`, yang sudah kita uji di [Activity dan Lifecycle](../dasar-android/activity-dan-lifecycle.md):

| Kejadian | `remember` | `rememberSaveable` | `ViewModel` | `ViewModel` + `SavedStateHandle` |
|---|---|---|---|---|
| Layar diputar | Hilang | Tetap | Tetap | Tetap |
| Aplikasi dihentikan sistem | Hilang | Tetap | **Hilang** | Tetap |
| Pekerjaan coroutine saat diputar | Batal | Batal | Berlanjut | Berlanjut |

Baris terakhir sering menjebak. Di emulator, kami membuat tombol yang menunggu lima detik dengan `rememberCoroutineScope`, lalu memutar layar. Coroutine-nya dibatalkan, sedangkan `rememberSaveable` menyimpan `sedangMembayar = true`. Tombolnya macet di tulisan "membayar", bahkan setelah lebih dari delapan detik.

Lalu mana yang dipakai?

| Jenis state | Tempat |
|---|---|
| Hiasan sesaat, misalnya animasi | `remember` |
| State tampilan kecil, misalnya menu terbuka | `rememberSaveable` |
| Data layar dan aturannya | `ViewModel` |
| Data yang harus ada selamanya | Penyimpanan, dibahas di bab [Data Lokal](../data-lokal/index.md) |

## Menyiapkan proyek

Lanjutkan proyek Menu Kedai dari artikel [Layout](layout.md).

### 1. Tambahkan library

```toml title="gradle/libs.versions.toml"
[libraries]
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }
```

```kotlin title="app/build.gradle.kts"
dependencies {
    implementation(libs.androidx.lifecycle.viewmodel.compose)
}
```

Tambahkan barisnya saja di dalam blok yang sudah ada, lalu klik **Sync Now**. Versinya mengikuti library lifecycle yang sudah dipasang oleh template.

### 2. Atur filenya

![Panel Android berisi ItemMenu.kt, KeranjangViewModel.kt, LayarKeranjang.kt, MainActivity, dan Menu.kt](../assets/images/compose/studio-keranjang-file.png)

| File | Isinya |
|---|---|
| `Menu.kt` | Data menu dan format rupiah |
| `KeranjangViewModel.kt` | State dan aturan keranjang |
| `LayarKeranjang.kt` | Layar yang membaca ViewModel |
| `ItemMenu.kt` | Bagian kecil tampilan, tadinya `DaftarMenu.kt` |

`ContohLayout.kt` tidak dipakai lagi. Tambahkan juga ikon `ic_tambah.xml` dan `ic_kurang.xml` ke `res/drawable`. Semua isinya ada di [Kode lengkap](#kode-lengkap).

`Menu` sekarang punya `id`, supaya setiap menu bisa dikenali meskipun namanya sama.

## Merancang state layar

Kumpulkan semua yang perlu diketahui layar ke satu data class:

```kotlin title="KeranjangViewModel.kt"
data class KeranjangUiState(
    val daftar: List<Menu> = emptyList(),
    val pesanan: Map<Int, Int> = emptyMap(),
    val sedangMembayar: Boolean = false,
    val totalDibayar: Int? = null
) {
    val total: Int
        get() = daftar.sumOf { menu -> menu.harga * jumlah(menu) }

    fun jumlah(menu: Menu): Int = pesanan[menu.id] ?: 0
}
```

- `pesanan` memasangkan `id` menu dengan jumlahnya. `{1=2, 2=1}` berarti dua Kopi Susu dan satu Teh Tarik.
- `total` **dihitung**, bukan disimpan, sehingga tidak mungkin berbeda dari isi keranjang.
- `totalDibayar` bernilai `null` selama belum ada pembayaran.
- Semuanya `val`. Untuk mengubahnya, kita membuat salinan baru dengan `copy`.

## Membuat ViewModel

```kotlin title="KeranjangViewModel.kt" hl_lines="1 2 8"
class KeranjangViewModel(private val simpanan: SavedStateHandle) : ViewModel() {
    private val _keadaan = MutableStateFlow(
        KeranjangUiState(
            daftar = contohMenu,
            pesanan = simpanan.get<HashMap<Int, Int>>(KUNCI_PESANAN) ?: emptyMap()
        )
    )
    val keadaan: StateFlow<KeranjangUiState> = _keadaan.asStateFlow()
}
```

Ada dua variabel untuk data yang sama:

| Variabel | Bisa diubah? | Dipakai oleh |
|---|---|---|
| `_keadaan` | Ya | ViewModel saja |
| `keadaan` | Tidak, hanya dibaca | Layar |

Dengan begitu, layar tidak bisa mengubah keranjang sembarangan. Satu-satunya jalan adalah memanggil fungsi ViewModel.

### Mengubah state

```kotlin title="KeranjangViewModel.kt"
fun tambah(menu: Menu) {
    if (menu.tersedia) ubahJumlah(menu, _keadaan.value.jumlah(menu) + 1)
}

private fun gantiPesanan(pesanan: Map<Int, Int>) {
    simpanan[KUNCI_PESANAN] = HashMap(pesanan)
    _keadaan.update { it.copy(pesanan = pesanan, totalDibayar = null) }
}
```

`update` mengambil state terbaru, lalu menggantinya dengan salinan yang sudah diubah.

Menu yang habis ditolak di sini, meskipun tombolnya juga dimatikan di layar. Aturan penting tidak boleh bergantung pada tampilan.

!!! warning "Jangan mengubah isi koleksi yang sama"
    Membuat `MutableMap` lalu mengubah isinya tidak dianggap sebagai state baru, sehingga layar tidak diperbarui. Buat koleksi baru, misalnya dengan `pesanan + (menu.id to jumlah)`.

### Pekerjaan yang butuh waktu

```kotlin title="KeranjangViewModel.kt" hl_lines="5"
fun bayar() {
    val sekarang = _keadaan.value
    if (sekarang.sedangMembayar || sekarang.total == 0) return

    viewModelScope.launch {
        _keadaan.update { it.copy(sedangMembayar = true) }
        delay(5000) // berpura-pura menghubungi server
        gantiPesanan(emptyMap())
        _keadaan.update {
            it.copy(sedangMembayar = false, totalDibayar = sekarang.total)
        }
    }
}
```

`viewModelScope` adalah tempat coroutine milik ViewModel. Coroutine di dalamnya:

- **berlanjut** saat layar diputar
- **dibatalkan** otomatis saat ViewModel tidak dipakai lagi, misalnya setelah layarnya ditutup

Baris `if` di awal mencegah pembayaran ganda kalau tombolnya ditekan dua kali dengan cepat.

!!! note "Pembayaran sungguhan"
    Kalau aplikasi dihentikan sistem di tengah pembayaran, coroutine ini ikut berhenti. Pada aplikasi sungguhan, server yang mencatat hasil pembayaran, lalu aplikasi menanyakannya kembali.

### Bertahan saat dihentikan sistem

Saat memori menipis, Android bisa menghentikan aplikasi di latar belakang, dan ViewModel ikut hilang. `SavedStateHandle` adalah penyimpanan kecil yang dikembalikan saat aplikasi dibuka lagi:

```kotlin
simpanan[KUNCI_PESANAN] = HashMap(pesanan)                      // simpan
simpanan.get<HashMap<Int, Int>>(KUNCI_PESANAN) ?: emptyMap()    // baca
```

`viewModel()` mengisinya secara otomatis. Kita memakai `HashMap` karena jenis itu bisa disimpan Android.

Simpan data kecil saja di sini, dan jangan menganggapnya permanen. Kalau pengguna menutup aplikasi dari daftar aplikasi terakhir, isinya hilang.

## Menghubungkan ke layar

```kotlin title="LayarKeranjang.kt" hl_lines="4 6"
@Composable
fun LayarKeranjang(
    modifier: Modifier = Modifier,
    viewModel: KeranjangViewModel = viewModel()
) {
    val keadaan by viewModel.keadaan.collectAsStateWithLifecycle()

    IsiKeranjang(
        keadaan = keadaan,
        saatTambah = viewModel::tambah,
        saatKurangi = viewModel::kurangi,
        saatKosongkan = viewModel::kosongkan,
        saatBayar = viewModel::bayar,
        modifier = modifier
    )
}
```

- `viewModel()` membuat ViewModel saat pertama kali, lalu memberikan yang **sama** setelah layar diputar.
- `collectAsStateWithLifecycle()` mengubah `StateFlow` menjadi state Compose, dan berhenti memantau saat aplikasi tidak terlihat.
- `viewModel::tambah` adalah cara singkat menulis `{ menu -> viewModel.tambah(menu) }`.

!!! warning "Jangan menulis KeranjangViewModel() langsung"
    `remember { KeranjangViewModel(...) }` membuat objek biasa yang hilang saat layar diputar. Selalu lewat `viewModel()`.

### Dua composable untuk satu layar

| Composable | Tugas |
|---|---|
| `LayarKeranjang` | Mengenal ViewModel, tanpa tampilan |
| `IsiKeranjang` | Menggambar tampilan, tidak mengenal ViewModel |

Karena `IsiKeranjang` hanya menerima data, setiap keadaan bisa dilihat di canvas tanpa menjalankan aplikasi:

```kotlin title="LayarKeranjang.kt"
@Preview(name = "3. Membayar", heightDp = 560)
@Composable
private fun MembayarPreview() {
    PreviewKeranjang(
        KeranjangUiState(
            daftar = contohMenu,
            pesanan = mapOf(1 to 2, 2 to 1),
            sedangMembayar = true
        )
    )
}
```

Buka `LayarKeranjang.kt` di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi). Keadaan "Membayar" yang biasanya hanya terlihat lima detik kini bisa dirapikan dengan tenang:

![Mode Split: kode LayarKeranjang.kt di atas, empat preview Kosong, Terisi, Membayar, dan Berhasil di bawah](../assets/images/compose/studio-keranjang.png)

!!! tip "Preview di bawah kode"
    Klik ikon **Split** sekali lagi untuk memindahkan canvas dari kanan ke bawah.

## Alur lengkapnya

```mermaid
sequenceDiagram
    participant P as Pengguna
    participant L as Layar
    participant V as ViewModel
    P->>L: Menekan Pesan
    L->>V: tambah(menu)
    V->>V: Membuat state baru
    V-->>L: keadaan
    L-->>P: Jumlah dan total berubah
```

Alur satu arah ini disebut **unidirectional data flow**. Kalau totalnya salah, kamu tahu harus mencari di ViewModel, bukan di tampilan.

## Mencoba di emulator

Klik **Run**, lalu coba:

| Langkah | Yang seharusnya terjadi |
|---|---|
| Pesan dua kopi dan satu teh | Total **Rp51.000** |
| Putar layar | Keranjang tetap |
| Tekan **Bayar**, lalu langsung putar layar | Tetap **Membayar**, lalu berhasil |
| Kurangi jumlah sampai nol | Tombol **Pesan** muncul lagi |
| Tekan **Kosongkan** | Total kembali **Rp0** |

Untuk mencoba penghentian oleh sistem, isi keranjang, tekan tombol Home, lalu jalankan perintah ini di Terminal:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb shell am kill id.belajarandroid.kedai
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am kill id.belajarandroid.kedai
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb shell am kill id.belajarandroid.kedai
    ```

Buka lagi aplikasinya. Keranjangnya masih ada.

## Menguji ViewModel

ViewModel tidak bergantung pada tampilan, jadi aturannya bisa diuji langsung di komputer dalam hitungan detik. Buat file di folder `id.belajarandroid.kedai (test)`:

```kotlin title="KeranjangViewModelTest.kt"
class KeranjangViewModelTest {
    private val viewModel = KeranjangViewModel(SavedStateHandle())
    private val kopi = contohMenu[0]
    private val teh = contohMenu[1]

    @Test
    fun totalMenghitungSemuaPesanan() {
        viewModel.tambah(kopi)
        viewModel.tambah(kopi)
        viewModel.tambah(teh)

        assertEquals(51000, viewModel.keadaan.value.total)
    }
}
```

`assertEquals` membandingkan nilai yang diharapkan dengan hasil sebenarnya. Klik ikon ▶ hijau di samping nama kelas untuk menjalankannya, atau lewat Terminal:

```bash
./gradlew testDebugUnitTest
```

Fungsi `bayar()` belum diuji di sini, karena `viewModelScope` memerlukan persiapan tambahan di dalam test.

## Kolom teks di ViewModel

Ada satu pengecualian untuk `StateFlow`. Kolom teks membutuhkan nilai barunya **seketika**, sedangkan `StateFlow` mengantarkannya sedikit terlambat.

Kami menguji keduanya dengan mengirim 36 karakter secara sangat cepat, masing-masing delapan kali:

| Penyimpan isi kolom | Hasil |
|---|---|
| `StateFlow` | Selalu ada yang hilang, tersisa 16 sampai 35 karakter |
| `mutableStateOf` | Selalu utuh, 36 karakter |

Tidak ada orang yang mengetik secepat itu, tetapi tempel otomatis dan HP yang lambat bisa memicu masalah serupa. Jadi, simpan isi kolom teks dengan `mutableStateOf` di dalam ViewModel:

```kotlin
var kodeVoucher by mutableStateOf("")
    private set

fun ubahVoucher(kode: String) {
    kodeVoucher = kode
}
```

`private set` berarti nilainya bisa dibaca dari luar, tetapi hanya bisa diubah oleh ViewModel.

## Masalah yang sering muncul

??? question "Unresolved reference 'viewModel'"
    Library `lifecycle-viewmodel-compose` belum ditambahkan, atau proyek belum disinkronkan. Import yang benar adalah `androidx.lifecycle.viewmodel.compose.viewModel`.

??? question "Cannot create an instance of class KeranjangViewModel"
    `viewModel()` hanya bisa mengisi `SavedStateHandle` secara otomatis. Constructor dengan parameter lain memerlukan *factory*, yang dibahas di bab Data Lokal.

??? question "Data berubah, tetapi layar tidak ikut berubah"
    Pastikan state diganti lewat `update { it.copy(...) }`, bukan dengan mengubah isi `MutableList` atau `MutableMap` yang sama.

??? question "Preview gagal digambar"
    Preview sebaiknya memanggil `IsiKeranjang`, bukan `LayarKeranjang` yang membutuhkan ViewModel.

??? question "Keranjang kosong setelah aplikasi ditutup"
    Itu wajar. ViewModel dan `SavedStateHandle` bukan penyimpanan permanen.

## Latihan

1. Batasi setiap menu paling banyak 10.
2. Tampilkan banyaknya barang di tombol, misalnya **Bayar (3)**.
3. Tambahkan kolom **Voucher**. Kode `PAGI10` memberi potongan 10%, huruf kecil pun diterima.

??? success "Contoh jawaban nomor 1"
    ```kotlin title="KeranjangViewModel.kt"
    private const val JUMLAH_MAKSIMAL = 10

    fun tambah(menu: Menu) {
        val jumlah = _keadaan.value.jumlah(menu)
        if (menu.tersedia && jumlah < JUMLAH_MAKSIMAL) ubahJumlah(menu, jumlah + 1)
    }
    ```

    Tulis konstantanya di luar kelas. Test-nya:

    ```kotlin
    @Test
    fun jumlahPalingBanyakSepuluh() {
        repeat(15) { viewModel.tambah(kopi) }

        assertEquals(10, viewModel.keadaan.value.jumlah(kopi))
    }
    ```

??? success "Contoh jawaban nomor 2"
    Tambahkan di `KeranjangUiState`:

    ```kotlin
    val banyakItem: Int
        get() = pesanan.values.sum()
    ```

    Lalu di `RingkasanBayar`:

    ```kotlin
    Text(text = "Bayar (${keadaan.banyakItem})")
    ```

??? success "Contoh jawaban nomor 3"
    Di `KeranjangUiState`, tambahkan parameter `val voucher: String = ""`, lalu ganti `total`:

    ```kotlin
    val subtotal: Int
        get() = daftar.sumOf { menu -> menu.harga * jumlah(menu) }

    val potongan: Int
        get() = if (voucher == "PAGI10") subtotal / 10 else 0

    val total: Int
        get() = subtotal - potongan
    ```

    Di `KeranjangViewModel`:

    ```kotlin
    var kodeVoucher by mutableStateOf("")
        private set

    fun ubahVoucher(kode: String) {
        kodeVoucher = kode
        _keadaan.update { it.copy(voucher = kode.trim().uppercase()) }
    }
    ```

    Tambahkan parameter `kodeVoucher: String` dan `saatVoucherBerubah: (String) -> Unit` ke `IsiKeranjang`, isi dari `LayarKeranjang` dengan `viewModel.kodeVoucher` dan `viewModel::ubahVoucher`, lalu tulis kolomnya di atas `RingkasanBayar`:

    ```kotlin
    OutlinedTextField(
        value = kodeVoucher,
        onValueChange = saatVoucherBerubah,
        label = { Text(text = "Voucher") },
        supportingText = {
            if (keadaan.potongan > 0) Text(text = "Potongan ${rupiah(keadaan.potongan)}")
        },
        singleLine = true,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
    ```

    Satu Kopi Susu dengan voucher menjadi Rp16.200. Isi kolom disimpan apa adanya, sedangkan versi rapinya dipakai untuk menghitung.

## Ringkasan

- Data turun ke tampilan, laporan naik ke pemilik state.
- `ViewModel` menyimpan state layar dan aturannya, serta bertahan saat layar diputar.
- Layar hanya membaca `StateFlow` dan memanggil fungsi ViewModel.
- Jalankan pekerjaan lama di `viewModelScope`, dan simpan data kecil di `SavedStateHandle`.
- Pisahkan composable yang mengenal ViewModel dari yang menggambar tampilan.
- Simpan isi kolom teks dengan `mutableStateOf`, bukan `StateFlow`.

## Kode lengkap

Klik nama file untuk melihat isinya. File tema tidak berubah dari artikel sebelumnya.

??? example "Menu.kt"
    ```kotlin title="Menu.kt"
    --8<-- "menu-kedai-state/app/src/main/java/id/belajarandroid/kedai/Menu.kt"
    ```

??? example "KeranjangViewModel.kt"
    ```kotlin title="KeranjangViewModel.kt"
    --8<-- "menu-kedai-state/app/src/main/java/id/belajarandroid/kedai/KeranjangViewModel.kt"
    ```

??? example "LayarKeranjang.kt"
    ```kotlin title="LayarKeranjang.kt"
    --8<-- "menu-kedai-state/app/src/main/java/id/belajarandroid/kedai/LayarKeranjang.kt"
    ```

??? example "ItemMenu.kt"
    ```kotlin title="ItemMenu.kt"
    --8<-- "menu-kedai-state/app/src/main/java/id/belajarandroid/kedai/ItemMenu.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "menu-kedai-state/app/src/main/java/id/belajarandroid/kedai/MainActivity.kt"
    ```

??? example "KeranjangViewModelTest.kt"
    ```kotlin title="KeranjangViewModelTest.kt"
    --8<-- "menu-kedai-state/app/src/test/java/id/belajarandroid/kedai/KeranjangViewModelTest.kt"
    ```

??? example "ic_tambah.xml"
    ```xml title="res/drawable/ic_tambah.xml"
    --8<-- "menu-kedai-state/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "ic_kurang.xml"
    ```xml title="res/drawable/ic_kurang.xml"
    --8<-- "menu-kedai-state/app/src/main/res/drawable/ic_kurang.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "menu-kedai-state/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "menu-kedai-state/gradle/libs.versions.toml"
    ```

## Referensi

- [State dan Jetpack Compose](https://developer.android.com/develop/ui/compose/state)
- [Ringkasan ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [Menyimpan state UI](https://developer.android.com/topic/libraries/architecture/saving-states)
