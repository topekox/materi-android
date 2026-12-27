# DataStore dan SharedPreferences

Di Bab 4, aplikasi Cuaca Kota sudah punya pilihan tema. Sayangnya, pilihan itu hilang setelah aplikasi ditutup. Di artikel ini, kita menyimpannya di HP, sehingga tetap ada saat aplikasi dibuka lagi besok, bahkan setelah HP dimatikan.

Yang akan kamu pelajari:

- tempat menyimpan data di Android dan cara memilihnya
- menyimpan dan membaca pengaturan dengan **DataStore**
- mencegah tema berkedip saat aplikasi dibuka
- menghadapi file yang rusak
- mengenali **SharedPreferences** dan memindahkan datanya

## Hasil akhir

=== "Awalnya"

    ![Cuaca Kota bertema terang dengan suhu Celsius](../assets/images/data-lokal/cuaca-awal.png){ width="270" }

=== "Mengubah pengaturan"

    ![Dialog Tampilan dengan tema Gelap dan Suhu dalam Fahrenheit menyala](../assets/images/data-lokal/cuaca-dialog.png){ width="270" }

=== "Setelah ditutup dan dibuka lagi"

    ![Aplikasi langsung terbuka dengan tema gelap dan suhu Fahrenheit](../assets/images/data-lokal/cuaca-lagi.png){ width="270" }

## Di mana data disimpan?

Sejauh ini, kita sudah memakai beberapa cara mengingat data. Bedanya ada pada berapa lama data itu bertahan:

| Cara | HP diputar | Dihentikan sistem | Ditutup pengguna |
|---|---|---|---|
| `remember` | Hilang | Hilang | Hilang |
| `ViewModel` | Bertahan | Hilang | Hilang |
| `rememberSaveable`, `SavedStateHandle` | Bertahan | Bertahan | Hilang |
| **Disimpan di file** | Bertahan | Bertahan | **Bertahan** |

Tiga cara pertama menyimpan data di memori atau dititipkan ke sistem. Supaya benar-benar awet, data harus ditulis ke penyimpanan HP. Pilihannya:

| Data | Simpan dengan | Contoh |
|---|---|---|
| Pengaturan kecil | DataStore | Tema, satuan suhu |
| Banyak data berpola sama | Database Room | Catatan, daftar belanja |
| File milik aplikasi | Folder aplikasi | Gambar unduhan |
| File milik pengguna | Penyimpanan bersama | Foto di galeri |

Tiga yang pertama ikut terhapus saat aplikasi dicopot, dan aplikasi lain tidak bisa membacanya. Foto di galeri tetap ada.

!!! warning "Bukan tempat untuk rahasia"
    DataStore tidak mengenkripsi isinya. Jangan simpan kata sandi di sini.

## Apa itu DataStore?

**DataStore** adalah library Jetpack untuk menyimpan data kecil. Ada dua jenis:

- **Preferences DataStore** menyimpan pasangan kunci dan nilai, seperti `Map`. Ini yang kita pakai.
- **DataStore dengan tipe** menyimpan satu objek utuh. Tipenya lebih terjamin, tetapi kamu perlu menulis cara mengubah objek itu menjadi file.

DataStore dibangun di atas dua hal dari Bab 2:

- Membaca menghasilkan [`Flow`](../kotlin/coroutines-dan-flow.md). Setiap kali data berubah, nilai barunya langsung dikirim.
- Menulis memakai fungsi `suspend`, sehingga layar tidak macet menunggu file selesai ditulis.

## 1. Menyiapkan proyek

Lanjutkan proyek [Cuaca Kota](../compose/tema-dan-ukuran-layar.md), lalu tambahkan library-nya:

```toml title="gradle/libs.versions.toml"
[versions]
datastore = "1.3.0"

[libraries]
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
```

```kotlin title="app/build.gradle.kts"
dependencies {
    implementation(libs.androidx.datastore.preferences)
}
```

Klik **Sync Now**. Setelah itu, buat dua file baru, `Pengaturan.kt` dan `PengaturanViewModel.kt`. File lainnya hanya diubah sedikit.

![Panel Android berisi Pengaturan.kt dan PengaturanViewModel, dengan Pengaturan.kt terbuka](../assets/images/data-lokal/studio-cuaca-simpan-file.png)

Alur datanya berputar satu arah:

```mermaid
flowchart LR
    A[Layar] -->|pengguna memilih| B[ViewModel]
    B -->|edit| C[(DataStore)]
    C -->|Flow| B
    B -->|StateFlow| A
```

Layar tidak mengubah temanya sendiri. Layar meminta perubahan, DataStore menyimpannya, lalu nilai yang baru mengalir kembali ke layar. Jadi, yang tampil selalu sama dengan yang tersimpan.

## 2. Bentuk pengaturannya

```kotlin title="Pengaturan.kt"
data class Pengaturan(
    val tema: PilihanTema = PilihanTema.SISTEM,
    val warnaDinamis: Boolean = false,
    val fahrenheit: Boolean = false
)
```

Nilai awal di sini penting. Saat aplikasi baru dipasang, belum ada yang tersimpan, jadi inilah yang dipakai.

## 3. Membuat DataStore

```kotlin title="Pengaturan.kt"
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pengaturan",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)
```

- `val Context.dataStore` adalah *extension property*. Setiap `Context` kini punya `dataStore`.
- `by preferencesDataStore` membuat DataStore saat pertama kali dipakai, lalu memakai yang sama seterusnya.
- `name` menjadi nama filenya.
- `corruptionHandler` mengganti isi yang rusak dengan data kosong.

!!! danger "Satu file, satu DataStore"
    Tulis bagian ini di luar class, dan hanya sekali. Dua DataStore untuk file yang sama akan saling mengganggu, dan aplikasi berhenti dengan `IllegalStateException`.

## 4. Membaca

Setiap nilai dicari dengan **kunci** yang mencatat nama dan tipenya:

```kotlin title="Pengaturan.kt"
private companion object {
    val TEMA = stringPreferencesKey("tema")
    val WARNA_DINAMIS = booleanPreferencesKey("warna_dinamis")
    val FAHRENHEIT = booleanPreferencesKey("fahrenheit")
}
```

Tersedia juga `intPreferencesKey`, `longPreferencesKey`, `floatPreferencesKey`, `doublePreferencesKey`, dan `stringSetPreferencesKey`.

```kotlin title="Pengaturan.kt"
class PenyimpananPengaturan(private val dataStore: DataStore<Preferences>) {
    val pengaturan: Flow<Pengaturan> = dataStore.data
        .catch { kesalahan ->
            if (kesalahan is IOException) emit(emptyPreferences()) else throw kesalahan
        }
        .map { isi ->
            Pengaturan(
                tema = PilihanTema.entries.find { it.name == isi[TEMA] } ?: PilihanTema.SISTEM,
                warnaDinamis = isi[WARNA_DINAMIS] ?: false,
                fahrenheit = isi[FAHRENHEIT] ?: false
            )
        }
}
```

- `isi[FAHRENHEIT]` bernilai `null` kalau belum pernah disimpan. Karena itu ada `?: false`.
- `catch` menangani file yang gagal dibaca. Hanya `IOException` yang ditangani, supaya bug lain tidak tersembunyi.
- `map` mengubah pasangan kunci-nilai menjadi `Pengaturan`, sehingga bagian lain aplikasi tidak perlu tahu soal kunci.

### Menyimpan enum

DataStore tidak mengenal `PilihanTema`, jadi yang disimpan adalah namanya: `"GELAP"`. Saat dibaca, nama itu dicari lagi dengan `find`.

Mengapa bukan `PilihanTema.valueOf(...)`? Kalau versi berikutnya mengganti nama `GELAP`, data lama tidak akan cocok, dan `valueOf` membuat aplikasi berhenti. Dengan `find`, aplikasi kembali ke nilai awal.

## 5. Menulis

```kotlin title="Pengaturan.kt"
suspend fun ubahTema(tema: PilihanTema) {
    dataStore.edit { isi -> isi[TEMA] = tema.name }
}
```

`edit` bersifat **transaksi**: semua perubahan di dalamnya tersimpan bersama, atau tidak sama sekali. Beberapa `edit` yang datang bersamaan juga dikerjakan bergiliran.

Karena itu, kalau nilai baru bergantung pada nilai lama, baca nilai lamanya **di dalam** `edit`:

=== "Benar"

    ```kotlin
    dataStore.edit { isi ->
        isi[JUMLAH] = (isi[JUMLAH] ?: 0) + 1
    }
    ```

=== "Salah"

    ```kotlin
    val lama = dataStore.data.first()[JUMLAH] ?: 0
    dataStore.edit { isi -> isi[JUMLAH] = lama + 1 }
    ```

Kami menjalankan masing-masing 100 kali secara bersamaan di emulator. Cara yang benar menghasilkan 100. Cara yang salah hanya menghasilkan **1**, karena semuanya telanjur membaca angka 0 yang sama.

## 6. Menghubungkan ke ViewModel

```kotlin title="PengaturanViewModel.kt"
class PengaturanViewModel(private val penyimpanan: PenyimpananPengaturan) : ViewModel() {
    val pengaturan: StateFlow<Pengaturan?> = penyimpanan.pengaturan
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun ubahTema(tema: PilihanTema) {
        viewModelScope.launch { penyimpanan.ubahTema(tema) }
    }
}
```

`stateIn` mengubah `Flow` menjadi `StateFlow` yang selalu punya nilai terakhir. Tiga parameternya:

| Parameter | Artinya |
|---|---|
| `viewModelScope` | Berjalan selama ViewModel ada |
| `SharingStarted.Eagerly` | Mulai membaca secepatnya |
| `null` | Nilai sebelum file selesai dibaca |

### ViewModel dengan parameter

`PengaturanViewModel` membutuhkan `PenyimpananPengaturan`, sedangkan Android tidak tahu cara membuatnya. Kita memberi tahu caranya lewat **factory**:

```kotlin title="PengaturanViewModel.kt"
companion object {
    val Factory = viewModelFactory {
        initializer {
            val aplikasi = checkNotNull(this[APPLICATION_KEY])
            PengaturanViewModel(PenyimpananPengaturan(aplikasi.dataStore))
        }
    }
}
```

`APPLICATION_KEY` memberikan `Application`, yaitu `Context` yang hidup selama aplikasi berjalan. Jangan menyimpan Activity di ViewModel, karena Activity dibuat ulang saat HP diputar. Artikel Dependency injection nanti membahas cara yang lebih rapi untuk aplikasi besar.

## 7. Memakai di layar

```kotlin title="MainActivity.kt" hl_lines="1 7 8"
private val viewModel: PengaturanViewModel by viewModels { PengaturanViewModel.Factory }

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
        val pengaturan by viewModel.pengaturan.collectAsStateWithLifecycle()
        pengaturan?.let { AplikasiCuaca(it) }
    }
}
```

`AplikasiCuaca` berisi kode tema dari Bab 4. Bedanya, nilainya kini berasal dari `pengaturan`, dan dialognya memanggil ViewModel:

```kotlin title="MainActivity.kt"
DialogTema(
    pengaturan = pengaturan,
    saatTema = viewModel::ubahTema,
    saatWarnaDinamis = viewModel::ubahWarnaDinamis,
    saatFahrenheit = viewModel::ubahFahrenheit,
    saatTutup = { dialogTerbuka = false }
)
```

`dialogTerbuka` tetap memakai `rememberSaveable`. Tidak ada yang berharap dialognya masih terbuka keesokan harinya, jadi tidak perlu disimpan.

### Mengapa nilai awalnya null?

Membaca file butuh waktu, walaupun singkat. Kalau nilai awalnya `Pengaturan()`, aplikasi sempat memakai tema yang salah. Kami mencatat tema yang digambar saat aplikasi dibuka, dengan pilihan **Gelap** tersimpan dan HP bertema terang:

| Nilai awal | Tema yang digambar |
|---|---|
| `Pengaturan()` | Terang, lalu gelap |
| `null` | Langsung gelap |

Hasilnya sama di ketiga percobaan. Dengan `null`, kita tahu bahwa datanya belum siap dan menunggu sebentar sebelum menggambar.

### Menampilkan satuan suhu

Data cuaca tetap disimpan dalam Celsius. Yang berubah hanya tulisannya:

```kotlin title="Cuaca.kt"
fun tulisSuhu(celsius: Int, fahrenheit: Boolean): String =
    if (fahrenheit) "${(celsius * 1.8 + 32).roundToInt()}°F" else "$celsius°C"
```

`KerangkaCuaca`, `DaftarKota`, dan `DetailCuaca` menerima parameter `fahrenheit`. Karena layarnya tidak membaca DataStore sendiri, preview tetap bisa dipakai. Di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi), preview HP memakai Celsius dan preview tablet memakai Fahrenheit:

![Preview HP dengan suhu Celsius dan preview tablet dengan suhu Fahrenheit](../assets/images/data-lokal/studio-cuaca-simpan.png)

## 8. Mencoba di emulator

1. Jalankan aplikasi, lalu tekan ikon tema di kanan atas.
2. Pilih **Gelap** dan nyalakan **Suhu dalam Fahrenheit**.
3. Tutup aplikasi dari daftar aplikasi terbaru, lalu buka lagi.
4. Tema gelap dan Fahrenheit langsung tampil.

Untuk mengulang dari awal, buka **Settings > Apps > Cuaca Kota > Storage & cache > Clear storage**. Semua data aplikasi terhapus, termasuk isi DataStore.

Filenya ada di `files/datastore/pengaturan.preferences_pb`. Di Android Studio, kamu bisa melihatnya lewat **View > Tool Windows > Device Explorer**, di `/data/data/id.belajarandroid.cuaca/`. Isinya bukan teks biasa, jadi jangan diubah dengan tangan.

!!! info "Ikut dicadangkan"
    Secara bawaan, file DataStore ikut dalam pencadangan Android dan pemindahan ke HP baru. Untuk tema, itu bagus. Data yang hanya berlaku di satu HP bisa dikecualikan lewat `data_extraction_rules.xml`.

## 9. Menguji tanpa emulator

`PenyimpananPengaturan` menerima `DataStore` dari luar. Karena itu, test bisa memberinya DataStore yang menulis ke folder sementara:

```kotlin title="PenyimpananPengaturanTest.kt"
@Test
fun pilihanTetapAdaSetelahDibukaLagi() {
    buka { dataStore ->
        PenyimpananPengaturan(dataStore).ubahTema(PilihanTema.GELAP)
    }
    buka { dataStore ->
        val hasil = PenyimpananPengaturan(dataStore).pengaturan.first()
        assertEquals(PilihanTema.GELAP, hasil.tema)
    }
}
```

`buka` adalah fungsi kecil yang membuat DataStore, menjalankan isinya, lalu menutupnya, seperti aplikasi yang ditutup. Test lainnya memeriksa nilai awal, nama tema yang tidak dikenal, dan file yang rusak. Kode utuhnya ada di [Kode lengkap](#kode-lengkap).

## SharedPreferences

Sebelum DataStore, pengaturan disimpan dengan **SharedPreferences**. Kamu masih akan sering menemukannya di tutorial dan proyek lama:

```kotlin
val lama = context.getSharedPreferences("pengaturan_lama", Context.MODE_PRIVATE)

// menulis
lama.edit().putString("tema", "GELAP").apply()

// membaca
val tema = lama.getString("tema", "SISTEM")
```

| | SharedPreferences | DataStore |
|---|---|---|
| Membaca | Langsung, bisa menahan layar | `Flow`, tidak menahan layar |
| Mengetahui perubahan | Memasang listener | Otomatis lewat `Flow` |
| Kesalahan menulis | `apply()` tidak memberi tahu | Dilempar sebagai exception |
| Tambahan library | Tidak perlu | Perlu |

Untuk aplikasi baru, Google menyarankan DataStore.

### Memindahkan data lama

Kalau aplikasimu sudah memakai SharedPreferences, pengguna tidak perlu mengatur ulang semuanya. Tambahkan `produceMigrations`:

```kotlin hl_lines="4-6"
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pengaturan",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, "pengaturan_lama"))
    }
)
```

Data dipindahkan sekali, sebelum DataStore pertama kali dibaca. Nama dan tipe kuncinya harus sama. Kami mencobanya dengan file lama berisi tema gelap dan Fahrenheit: keduanya terbaca, dan file lamanya terhapus.

Pilih import dari `androidx.datastore.preferences`, karena ada class lain dengan nama yang sama.

## Masalah yang sering muncul

??? question "There are multiple DataStores active for the same file"
    DataStore dibuat lebih dari sekali. Pastikan `by preferencesDataStore` ada di luar class dan hanya ditulis sekali untuk setiap nama.

??? question "Pilihannya tersimpan, tetapi layar tidak berubah"
    Layar mungkin masih memakai `remember` yang lama. Pastikan nilainya berasal dari `pengaturan`, bukan salinannya.

??? question "Tema berkedip saat aplikasi dibuka"
    Nilai awal `stateIn` bukan `null`, atau layar tetap digambar saat nilainya `null`.

??? question "ClassCastException saat membaca"
    Kunci dengan nama yang sama pernah disimpan dengan tipe lain. Pakai nama kunci yang baru.

??? question "Cannot create an instance of class PengaturanViewModel"
    Factory belum dipasang. Tulis `by viewModels { PengaturanViewModel.Factory }`.

??? question "Bolehkah menyimpan daftar catatan di DataStore?"
    Sebaiknya tidak. Setiap perubahan menulis ulang seluruh file, dan isinya tidak bisa dicari. Pakai Room, yang dibahas di artikel berikutnya.

## Latihan

1. Tambahkan tombol **Kembalikan ke awal** di dialog.
2. Ingat kota yang terakhir dibuka, sehingga aplikasi langsung menampilkannya.

??? success "Jawaban nomor 1"
    ```kotlin title="Pengaturan.kt"
    suspend fun kembalikanKeAwal() {
        dataStore.edit { isi -> isi.clear() }
    }
    ```

    ```kotlin title="PengaturanViewModel.kt"
    fun kembalikanKeAwal() {
        viewModelScope.launch { penyimpanan.kembalikanKeAwal() }
    }
    ```

    Tambahkan parameter `saatReset: () -> Unit` di `DialogTema`, lalu isi `dismissButton`:

    ```kotlin title="PilihanTema.kt"
    dismissButton = {
        TextButton(onClick = saatReset) { Text(text = "Kembalikan ke awal") }
    },
    ```

    Terakhir, kirim `saatReset = viewModel::kembalikanKeAwal` dari `MainActivity`. Nilai awalnya tidak perlu ditulis lagi, karena sudah ada di `?:`.

??? success "Jawaban nomor 2"
    Tambahkan `val kotaTerakhir: Int? = null` ke `Pengaturan`, lalu:

    ```kotlin title="Pengaturan.kt"
    val KOTA_TERAKHIR = intPreferencesKey("kota_terakhir")

    // di dalam map
    kotaTerakhir = isi[KOTA_TERAKHIR]

    suspend fun ubahKotaTerakhir(id: Int?) {
        dataStore.edit { isi ->
            if (id == null) isi.remove(KOTA_TERAKHIR) else isi[KOTA_TERAKHIR] = id
        }
    }
    ```

    DataStore tidak bisa menyimpan `null`, jadi "tidak ada kota" berarti kuncinya dihapus.

    Tambahkan fungsi `ubahKotaTerakhir` di ViewModel. Setelah itu, hapus `var idTerpilih` dari `KerangkaCuaca`, dan jadikan parameter:

    ```kotlin title="LayarCuaca.kt"
    idTerpilih: Int?,
    saatDipilih: (Int?) -> Unit,
    ```

    Ganti `idTerpilih = it` menjadi `saatDipilih(it)`, dan `idTerpilih = null` menjadi `saatDipilih(null)`.

## Ringkasan

- Data yang harus awet ditulis ke penyimpanan HP, bukan hanya disimpan di state.
- DataStore cocok untuk pengaturan kecil. Untuk banyak data, pakai Room.
- Buat satu DataStore untuk setiap file.
- Baca lewat `Flow`, tulis lewat `edit`.
- Pakai `null` selama data belum siap, supaya tampilan tidak berkedip.
- SharedPreferences adalah cara lama, dan datanya bisa dipindahkan.

Berikutnya, kita mengenal database untuk menyimpan data yang lebih banyak. Daftar topiknya ada di [halaman Bab 5](index.md).

## Kode lengkap

Klik nama file untuk melihat isinya. File tema dan ikonnya sama seperti di [artikel Tema dan Ukuran Layar](../compose/tema-dan-ukuran-layar.md#kode-lengkap).

??? example "Pengaturan.kt"
    ```kotlin title="Pengaturan.kt"
    --8<-- "cuaca-kota-simpan/app/src/main/java/id/belajarandroid/cuaca/Pengaturan.kt"
    ```

??? example "PengaturanViewModel.kt"
    ```kotlin title="PengaturanViewModel.kt"
    --8<-- "cuaca-kota-simpan/app/src/main/java/id/belajarandroid/cuaca/PengaturanViewModel.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "cuaca-kota-simpan/app/src/main/java/id/belajarandroid/cuaca/MainActivity.kt"
    ```

??? example "PilihanTema.kt"
    ```kotlin title="PilihanTema.kt"
    --8<-- "cuaca-kota-simpan/app/src/main/java/id/belajarandroid/cuaca/PilihanTema.kt"
    ```

??? example "Cuaca.kt"
    ```kotlin title="Cuaca.kt"
    --8<-- "cuaca-kota-simpan/app/src/main/java/id/belajarandroid/cuaca/Cuaca.kt"
    ```

??? example "LayarCuaca.kt"
    ```kotlin title="LayarCuaca.kt"
    --8<-- "cuaca-kota-simpan/app/src/main/java/id/belajarandroid/cuaca/LayarCuaca.kt"
    ```

??? example "PenyimpananPengaturanTest.kt"
    ```kotlin title="PenyimpananPengaturanTest.kt"
    --8<-- "cuaca-kota-simpan/app/src/test/java/id/belajarandroid/cuaca/PenyimpananPengaturanTest.kt"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "cuaca-kota-simpan/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "cuaca-kota-simpan/gradle/libs.versions.toml"
    ```

## Referensi

- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
- [Ringkasan penyimpanan data](https://developer.android.com/training/data-storage)
- [SharedPreferences](https://developer.android.com/training/data-storage/shared-preferences)
