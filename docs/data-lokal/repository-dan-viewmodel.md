# Repository dan ViewModel

Di [artikel sebelumnya](entity-dao-database.md), `DompetViewModel` memanggil DAO secara langsung. Itu berjalan baik selama datanya hanya ada di satu tempat. Sekarang kita menambahkan anggaran bulanan yang disimpan di DataStore. Siapa yang menggabungkan keduanya?

Jawabannya adalah **Repository**. Di artikel ini, kita merapikan pembagian tugas di dalam aplikasi, lalu merasakan manfaatnya: ViewModel bisa diuji di komputer, tanpa emulator dan tanpa database.

Yang akan kamu pelajari:

- membagi aplikasi menjadi beberapa lapisan
- membuat Repository dengan `interface`
- menggabungkan data dari Room dan DataStore
- mengumpulkan semua keadaan layar dalam satu objek
- menampilkan pesan dengan tombol **Urungkan** dari ViewModel
- menguji ViewModel dengan Repository palsu

## Hasil akhir

=== "Sisa anggaran"

    ![Kartu Terpakai bulan ini Rp63.000 dengan sisa Rp437.000 dari Rp500.000](../assets/images/data-lokal/dompet-sisa.png){ width="270" }

=== "Menghapus"

    ![Pesan Bensin dihapus dengan tombol Urungkan di bawah layar](../assets/images/data-lokal/dompet-hapus.png){ width="270" }

=== "Lewat anggaran"

    ![Kartu bertuliskan Lewat Rp3.000 dari Rp30.000 dengan huruf tebal](../assets/images/data-lokal/dompet-lewat.png){ width="270" }

## Mengapa perlu Repository?

Bayangkan sebuah restoran. Pelayan mencatat pesanan dan mengantar makanan. Ia tidak perlu tahu apakah sayurnya dari kulkas atau baru dibeli di pasar. Itu urusan dapur.

ViewModel adalah pelayannya, dan **Repository** adalah dapurnya. ViewModel cukup meminta "ringkasan bulan ini". Repository yang tahu bahwa pengeluarannya ada di Room, sedangkan anggarannya ada di DataStore.

```mermaid
flowchart TD
    A[Layar Compose] --> B[DompetViewModel]
    B --> C[DompetRepository]
    C --> D[(Room: pengeluaran)]
    C --> E[(DataStore: anggaran)]
```

Setiap lapisan punya satu tugas:

| Lapisan | Tugas | Tidak perlu tahu |
|---|---|---|
| Layar | Menampilkan keadaan, meneruskan ketukan | Dari mana datanya |
| ViewModel | Menyusun keadaan layar | Di mana data disimpan |
| Repository | Mengambil, menggabungkan, dan menyimpan data | Seperti apa layarnya |
| DAO dan DataStore | Membaca dan menulis satu tempat | Siapa yang memakainya |

Panahnya hanya ke bawah. Repository tidak pernah memanggil ViewModel, dan ViewModel tidak pernah memanggil layar. Data kembali ke atas lewat `Flow`.

Keuntungannya:

- **Mudah diubah.** Kalau nanti datanya diambil dari internet, ViewModel dan layar tidak berubah.
- **Tidak berulang.** Beberapa ViewModel bisa memakai Repository yang sama.
- **Mudah diuji.** Repository bisa diganti dengan yang palsu.

!!! note "Apakah selalu perlu?"
    Aplikasi kecil dengan satu tabel tetap berjalan tanpa Repository. Namun, panduan resmi Android menyarankan ViewModel tidak menyentuh sumber data secara langsung, dan memisahkannya sejak awal jauh lebih mudah daripada belakangan.

## 1. Menyiapkan proyek

Lanjutkan proyek Dompet Harian. Tambahkan DataStore dan library untuk menguji coroutine:

```toml title="gradle/libs.versions.toml"
[versions]
kotlinxCoroutines = "1.9.0"
datastore = "1.3.0"

[libraries]
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutines" }
```

```kotlin title="app/build.gradle.kts"
dependencies {
    implementation(libs.androidx.datastore.preferences)
    testImplementation(libs.kotlinx.coroutines.test)
}
```

Klik **Sync Now**. Bentuk tabelnya tidak berubah, jadi versi database tetap 3 dan tidak perlu migrasi.

File barunya adalah `DompetRepository.kt`, `DompetRepositoryLokal.kt`, dan `DialogAnggaran.kt`:

![Panel Android berisi DompetRepository dan DompetRepositoryLokal, dengan isi DompetRepository terbuka](../assets/images/data-lokal/studio-dompet-repository-file.png)

## 2. Daftar kemampuan Repository

Mulai dari `interface`, yaitu daftar kemampuan tanpa cara mengerjakannya:

```kotlin title="DompetRepository.kt"
interface DompetRepository {
    val kategori: Flow<List<KategoriDenganTotal>>
    val ringkasan: Flow<Ringkasan>

    /** [kategoriId] null berarti semua kategori. */
    fun cari(kata: String, kategoriId: Int?): Flow<List<PengeluaranLengkap>>

    suspend fun simpan(pengeluaran: Pengeluaran)
    suspend fun hapus(pengeluaran: Pengeluaran)
    suspend fun ubahAnggaran(jumlah: Long)
}
```

Polanya sederhana:

- Data yang **bisa berubah** dikembalikan sebagai `Flow`.
- Pekerjaan **sekali jalan** ditulis sebagai fungsi `suspend`.

Perhatikan juga yang tidak ada: tidak ada kata Room, DAO, atau DataStore. Itulah tandanya pemisahannya berhasil.

`Ringkasan` adalah data yang tidak tersimpan di mana pun. Repository yang menyusunnya:

```kotlin title="DompetRepository.kt"
data class Ringkasan(val terpakai: Long = 0, val anggaran: Long = 0) {
    val sisa: Long get() = anggaran - terpakai
}
```

!!! tip "Memberi nama"
    Biasanya jenis datanya diikuti kata `Repository`. Untuk class yang mengerjakannya, tambahkan pembedanya, misalnya `DompetRepositoryLokal`. Hindari nama umum seperti `DataManager`.

## 3. Mengerjakannya dengan Room dan DataStore

```kotlin title="DompetRepositoryLokal.kt"
class DompetRepositoryLokal(
    private val pengeluaranDao: PengeluaranDao,
    kategoriDao: KategoriDao,
    private val dataStore: DataStore<Preferences>,
    private val sekarang: () -> Long = System::currentTimeMillis
) : DompetRepository
```

Semua yang dibutuhkan diminta lewat constructor. Class ini tidak membuat database sendiri, sehingga test bisa memberinya database sementara.

`sekarang` adalah fungsi yang mengembalikan waktu saat ini. Di aplikasi, isinya jam HP. Di test, kita bisa berpura-pura sekarang tanggal 27 Desember.

### Menggabungkan dua sumber

```kotlin title="DompetRepositoryLokal.kt"
private val anggaran: Flow<Long> = dataStore.data.map { it[ANGGARAN] ?: 0 }

private val terpakaiBulanIni: Flow<Long> = flow { emit(awalBulan(sekarang())) }
    .flatMapLatest { sejak -> pengeluaranDao.totalSejak(sejak) }

override val ringkasan: Flow<Ringkasan> =
    combine(terpakaiBulanIni, anggaran) { terpakai, anggaran -> Ringkasan(terpakai, anggaran) }
```

`combine` menghasilkan `Ringkasan` baru setiap kali salah satunya berubah. Menambah pengeluaran mengubah `terpakai`, dan mengatur anggaran mengubah `anggaran`. Keduanya langsung terlihat di layar.

`flow { emit(...) }` membuat awal bulan dihitung **setiap kali mulai dibaca**, bukan sekali saat aplikasi dibuka. Kalau aplikasi ditinggalkan sebentar lalu dibuka lagi di bulan berikutnya, hitungannya ikut berganti. Kalau layarnya dibiarkan terbuka melewati pergantian bulan, angkanya baru berubah setelah layar itu dibuka lagi.

Totalnya dihitung oleh database:

```kotlin title="PengeluaranDao.kt"
@Query("SELECT COALESCE(SUM(jumlah), 0) FROM pengeluaran WHERE waktu >= :sejak")
fun totalSejak(sejak: Long): Flow<Long>
```

### Satu fungsi untuk menyimpan

Sebelumnya ada `tambah` dan `ubah`. Sekarang cukup satu, dengan `@Upsert`:

```kotlin title="PengeluaranDao.kt"
/** Menambah kalau id-nya belum ada, mengubah kalau sudah ada. */
@Upsert
suspend fun simpan(pengeluaran: Pengeluaran)
```

Pengeluaran baru punya `id = 0`, jadi Room menambahkannya dengan `id` baru. Repository tinggal meneruskan:

```kotlin title="DompetRepositoryLokal.kt"
override suspend fun simpan(pengeluaran: Pengeluaran) = pengeluaranDao.simpan(pengeluaran)

override suspend fun ubahAnggaran(jumlah: Long) {
    dataStore.edit { isi -> isi[ANGGARAN] = jumlah }
}
```

Room dan DataStore sudah memindahkan pekerjaan berat dari *main thread*. Karena itu, `withContext(Dispatchers.IO)` tidak diperlukan di sini.

## 4. Satu Repository untuk seluruh aplikasi

```kotlin title="AplikasiDompet.kt"
class AplikasiDompet : Application() {
    private val database: DompetDatabase by lazy { /* sama seperti sebelumnya */ }

    val repository: DompetRepository by lazy {
        DompetRepositoryLokal(database.pengeluaranDao(), database.kategoriDao(), dataStore)
    }
}
```

`database` sekarang `private`. Bagian lain aplikasi hanya bisa masuk lewat `repository`.

Tipenya sengaja ditulis `DompetRepository`, bukan `DompetRepositoryLokal`. Pemakainya jadi tidak bergantung pada cara pengerjaannya.

## 5. Merapikan ViewModel

ViewModel sekarang hanya mengenal Repository:

```kotlin title="DompetViewModel.kt"
class DompetViewModel(private val repository: DompetRepository) : ViewModel()
```

### Satu objek untuk seluruh layar

Layar membutuhkan daftar, kategori, pilihan kategori, dan ringkasan. Kalau masing-masing punya `StateFlow` sendiri, layar bisa sempat menampilkan campuran data lama dan baru. Lebih rapi disatukan:

```kotlin title="DompetViewModel.kt"
data class KeadaanDompet(
    /** null berarti data belum selesai dibaca. */
    val daftar: List<PengeluaranLengkap>? = null,
    val kategori: List<KategoriDenganTotal> = emptyList(),
    val kategoriTerpilih: Int? = null,
    val ringkasan: Ringkasan = Ringkasan(),
    /** Baru saja dihapus dan masih bisa dikembalikan. */
    val terhapus: Pengeluaran? = null
)
```

Dalam bahasa Inggris, pola ini disebut *UI state*. Isinya digabung dengan `combine`:

```kotlin title="DompetViewModel.kt"
val keadaan: StateFlow<KeadaanDompet> = combine(
    daftar,
    repository.kategori,
    kategoriTerpilih,
    repository.ringkasan,
    terhapus
) { daftar, kategori, kategoriTerpilih, ringkasan, terhapus ->
    KeadaanDompet(daftar, kategori, kategoriTerpilih, ringkasan, terhapus)
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KeadaanDompet())
```

`combine` baru menghasilkan nilai setelah **semua** sumbernya mengirim data. Sebelum itu, layar memakai `KeadaanDompet()` yang daftarnya `null`, sehingga tulisan "Tidak ada pengeluaran" tidak sempat muncul sekejap.

`kata` tetap terpisah dengan `mutableStateOf`, supaya [huruf tidak hilang saat mengetik cepat](../compose/state-dan-viewmodel.md).

## 6. Pesan dengan tombol Urungkan

Di [Daftar Belanja](../compose/dialog-snackbar-app-bar.md), pesan "dihapus" diatur oleh layar. Kelemahannya, pesan itu hilang saat HP diputar, dan pengguna kehilangan kesempatan mengurungkan. Kali ini pesannya menjadi bagian dari keadaan:

```kotlin title="DompetViewModel.kt"
fun hapus(pengeluaran: Pengeluaran) {
    viewModelScope.launch {
        repository.hapus(pengeluaran)
        terhapus.value = pengeluaran
    }
}

fun urungkanHapus() {
    val pengeluaran = terhapus.value ?: return
    terhapus.value = null
    simpan(pengeluaran)
}

/** Dipanggil layar setelah pesannya hilang. */
fun pesanSelesai() {
    terhapus.value = null
}
```

Layar menampilkan pesan selama `terhapus` ada isinya:

```kotlin title="LayarDompet.kt" hl_lines="2 8 10"
keadaan.terhapus?.let { terhapus ->
    LaunchedEffect(terhapus) {
        val hasil = snackbar.showSnackbar(
            message = "${terhapus.nama} dihapus",
            actionLabel = "Urungkan",
            duration = SnackbarDuration.Long
        )
        if (hasil == SnackbarResult.ActionPerformed) {
            viewModel.urungkanHapus()
        } else {
            viewModel.pesanSelesai()
        }
    }
}
```

Alurnya: ViewModel mengatakan *apa yang terjadi*, layar menentukan *cara menampilkannya*, lalu layar melapor setelah selesai. Tanpa `pesanSelesai()`, pesan yang sama muncul lagi setiap kali HP diputar.

`LaunchedEffect(terhapus)` memulai ulang saat isinya berganti. Kalau dua pengeluaran dihapus berurutan dengan cepat, pesan kedua langsung menggantikan yang pertama, dan **Urungkan** hanya mengembalikan yang terakhir.

Pengeluaran yang dikembalikan memakai `id` dan waktu yang sama, jadi posisinya di daftar juga kembali seperti semula.

## 7. Layar

Karena keadaannya sudah satu objek, parameter `IsiDompet` lebih sedikit, dan preview cukup membuat `KeadaanDompet`:

```kotlin title="LayarDompet.kt"
@Preview(name = "Lewat anggaran", widthDp = 360, heightDp = 800)
@Composable
private fun LewatAnggaranPreview() {
    ContohLayar(KeadaanDompet(contohDaftar, contohKategori, null, Ringkasan(63_000, 50_000)))
}
```

Keadaan yang jarang terjadi pun mudah diperiksa di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi), tanpa mengisi data satu per satu:

![Preview layar dengan sisa anggaran dan layar yang melewati anggaran di Android Studio](../assets/images/data-lokal/studio-dompet-repository.png)

Kartu di atas selalu menghitung **bulan ini**, tidak terpengaruh pencarian atau kategori yang dipilih. Ketuk kartunya untuk mengatur anggaran.

## 8. Mencoba di emulator

1. Tambahkan Kopi susu 15.000, Nasi goreng 18.000 (Makanan), dan Bensin 30.000 (Transportasi).
2. Ketuk kartu, isi anggaran 500.000. Sisanya Rp437.000.
3. Hapus Bensin. Selagi pesannya tampil, putar HP. Pesannya tetap ada, dan **Urungkan** mengembalikan Bensin.
4. Ubah anggaran menjadi 30.000 setelah menghapus Bensin. Kartu menampilkan "Lewat Rp3.000".
5. Tutup aplikasi dari layar aplikasi terbaru, lalu buka lagi. Pengeluaran dan anggarannya masih ada.

Kami mencoba semua langkah ini dengan mengetuk layar emulator, kecuali penutupan aplikasi yang memakai perintah `am force-stop`.

## 9. Menguji ViewModel tanpa emulator

Inilah hasil dari pemisahan tadi. ViewModel hanya mengenal `DompetRepository`, jadi kita bisa memberinya versi palsu yang menyimpan data di memori:

```kotlin title="DompetRepositoryPalsu.kt"
class DompetRepositoryPalsu : DompetRepository {
    private val isi = MutableStateFlow(emptyMap<Int, Pengeluaran>())

    override suspend fun hapus(pengeluaran: Pengeluaran) = isi.update { it - pengeluaran.id }
    // kemampuan lainnya ada di kode lengkap
}
```

Pengganti seperti ini disebut ***fake***. Simpan di folder `app/src/test`, supaya tidak ikut ke aplikasi.

### Mengganti main thread

`viewModelScope` berjalan di `Dispatchers.Main`, yang hanya ada di Android. Test ini berjalan di komputer, jadi kita menggantinya:

```kotlin title="AturanMain.kt"
class AturanMain : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
```

`TestWatcher` dijalankan JUnit sebelum dan sesudah setiap test. `UnconfinedTestDispatcher` membuat coroutine langsung berjalan, sehingga hasilnya bisa segera diperiksa.

### Menulis test

```kotlin title="DompetViewModelTest.kt"
@get:Rule
val aturanMain = AturanMain()

private val repository = DompetRepositoryPalsu()

// lazy: ViewModel baru dibuat setelah aturanMain berjalan.
private val viewModel by lazy { DompetViewModel(repository) }

@Test
fun hapusLaluUrungkan() = runTest {
    bukaLayar()
    val bensin = viewModel.keadaan.value.daftar!!.first().pengeluaran

    viewModel.hapus(bensin)
    assertEquals(listOf("Nasi goreng", "Kopi susu"), nama)
    assertEquals(bensin, viewModel.keadaan.value.terhapus)

    viewModel.urungkanHapus()
    assertEquals(listOf("Bensin", "Nasi goreng", "Kopi susu"), nama)
    assertNull(viewModel.keadaan.value.terhapus)
}
```

`runTest` menjalankan fungsi `suspend` di dalam test. `bukaLayar()` mengisi tiga pengeluaran, lalu berperan sebagai layar yang membaca `keadaan`:

```kotlin title="DompetViewModelTest.kt"
backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
    viewModel.keadaan.collect {}
}
```

Tanpa pembaca, `WhileSubscribed` tidak mengambil data sama sekali, dan `keadaan` tetap berisi nilai awal. `backgroundScope` menghentikan pembacaan ini saat test selesai.

!!! warning "Jebakan yang kami alami"
    Awalnya kami menulis `private val viewModel = DompetViewModel(repository)` tanpa `lazy`. Tiga dari empat test gagal, salah satunya dengan pesan `Module with the Main dispatcher had failed to initialize`. Penyebabnya, ViewModel dibuat **sebelum** `AturanMain` sempat mengganti dispatcher.

Jalankan dari ikon segitiga di samping nama class, atau dari terminal:

```bash
./gradlew testDebugUnitTest
```

Keempat test lolos di komputer tanpa menyalakan emulator.

### Repository aslinya juga perlu diuji

Fake tidak membuktikan bahwa SQL-nya benar. Karena itu, `DompetRepositoryLokal` diuji di emulator dengan Room dan DataStore sungguhan. `sekarang` diisi 27 Desember, lalu test memastikan pengeluaran tanggal 30 November tidak ikut dihitung, sedangkan tanggal 1 Desember ikut.

Bersama test DAO dan migrasi dari artikel sebelumnya, ketujuhnya lolos di emulator.

| Yang diuji | Tempat | Kecepatan |
|---|---|---|
| ViewModel dengan fake | Komputer (`src/test`) | Cepat, jalankan sesering mungkin |
| Repository, DAO, migrasi | Emulator (`src/androidTest`) | Perlu emulator yang menyala |

## Masalah yang sering muncul

??? question "Module with the Main dispatcher had failed to initialize"
    `Dispatchers.Main` belum diganti. Pasang `AturanMain` dengan `@get:Rule`, dan buat ViewModel dengan `by lazy`.

??? question "Di test, keadaan selalu berisi nilai awal"
    Belum ada yang membaca `keadaan`. Jalankan `collect` di `backgroundScope` lebih dulu.

??? question "Di test, pencarian tidak bereaksi setelah kata diubah"
    `snapshotFlow` menunggu pemberitahuan dari Compose, sedangkan di test tidak ada Compose. Panggil `Snapshot.sendApplyNotifications()` setelah mengubah `kata`.

??? question "Layar kosong terus setelah memakai combine"
    Salah satu `Flow` belum pernah mengirim nilai. `combine` menunggu semuanya. `Flow` dari Room dan DataStore selalu mengirim nilai pertama, jadi curigai `Flow` buatan sendiri.

??? question "ClassCastException: Application cannot be cast to AplikasiDompet"
    `android:name=".AplikasiDompet"` belum ditulis di `AndroidManifest.xml`.

??? question "combine tidak menerima lebih dari lima Flow"
    Versi dengan parameter terpisah memang hanya sampai lima. Gabungkan beberapa lebih dulu, seperti `ringkasan` yang sudah digabung di Repository.

## Latihan

1. Tulis test untuk `pesanSelesai()`: setelah dipanggil, `terhapus` menjadi `null`, dan pengeluarannya tetap terhapus.
2. Tambahkan `terbesar` ke `KeadaanDompet`, yaitu kategori dengan total paling besar. Kalau belum ada pengeluaran, isinya `null`.

??? success "Jawaban nomor 1"
    ```kotlin title="DompetViewModelTest.kt"
    @Test
    fun pesanSelesaiTidakMengembalikan() = runTest {
        bukaLayar()
        viewModel.hapus(viewModel.keadaan.value.daftar!!.first().pengeluaran)

        viewModel.pesanSelesai()

        assertNull(viewModel.keadaan.value.terhapus)
        assertEquals(listOf("Nasi goreng", "Kopi susu"), nama)
    }
    ```

??? success "Jawaban nomor 2"
    Nilainya bisa dihitung dari data yang sudah ada, jadi tidak perlu disimpan:

    ```kotlin title="DompetViewModel.kt"
    data class KeadaanDompet(
        // isinya sama seperti sebelumnya
    ) {
        val terbesar: KategoriDenganTotal?
            get() = kategori.filter { it.total > 0 }.maxByOrNull { it.total }
    }
    ```

    ```kotlin title="DompetViewModelTest.kt"
    @Test
    fun kategoriTerbesar() = runTest {
        assertNull(viewModel.keadaan.value.terbesar)
        bukaLayar()
        assertEquals("Makanan", viewModel.keadaan.value.terbesar?.nama)
    }
    ```

## Ringkasan

- Repository adalah satu-satunya pintu ke data. ViewModel tidak perlu tahu datanya disimpan di mana.
- Data yang berubah dikembalikan sebagai `Flow`, pekerjaan sekali jalan sebagai fungsi `suspend`.
- Gabungkan semua kebutuhan layar dalam satu objek keadaan.
- Pesan untuk pengguna adalah bagian dari keadaan, dan layar melapor setelah menampilkannya.
- Dengan `interface`, ViewModel bisa diuji di komputer memakai Repository palsu.

Di `AplikasiDompet`, kita masih menyusun database, DataStore, dan Repository dengan tangan. Berikutnya, kita membahas [**dependency injection**](dependency-injection.md), cara menyusunnya saat aplikasi semakin besar. Daftar topiknya ada di [halaman Bab 5](index.md).

## Kode lengkap

Klik nama file untuk melihat isinya. `Kategori.kt`, `Pengeluaran.kt`, `KategoriDao.kt`, `DompetDatabase.kt`, dan `MigrasiTest.kt` sama seperti di [artikel sebelumnya](entity-dao-database.md#kode-lengkap).

??? example "DompetRepository.kt"
    ```kotlin title="DompetRepository.kt"
    --8<-- "dompet-harian-repository/app/src/main/java/id/belajarandroid/dompet/DompetRepository.kt"
    ```

??? example "DompetRepositoryLokal.kt"
    ```kotlin title="DompetRepositoryLokal.kt"
    --8<-- "dompet-harian-repository/app/src/main/java/id/belajarandroid/dompet/DompetRepositoryLokal.kt"
    ```

??? example "PengeluaranDao.kt"
    ```kotlin title="PengeluaranDao.kt"
    --8<-- "dompet-harian-repository/app/src/main/java/id/belajarandroid/dompet/PengeluaranDao.kt"
    ```

??? example "AplikasiDompet.kt"
    ```kotlin title="AplikasiDompet.kt"
    --8<-- "dompet-harian-repository/app/src/main/java/id/belajarandroid/dompet/AplikasiDompet.kt"
    ```

??? example "DompetViewModel.kt"
    ```kotlin title="DompetViewModel.kt"
    --8<-- "dompet-harian-repository/app/src/main/java/id/belajarandroid/dompet/DompetViewModel.kt"
    ```

??? example "LayarDompet.kt"
    ```kotlin title="LayarDompet.kt"
    --8<-- "dompet-harian-repository/app/src/main/java/id/belajarandroid/dompet/LayarDompet.kt"
    ```

??? example "DialogPengeluaran.kt"
    ```kotlin title="DialogPengeluaran.kt"
    --8<-- "dompet-harian-repository/app/src/main/java/id/belajarandroid/dompet/DialogPengeluaran.kt"
    ```

??? example "DialogAnggaran.kt"
    ```kotlin title="DialogAnggaran.kt"
    --8<-- "dompet-harian-repository/app/src/main/java/id/belajarandroid/dompet/DialogAnggaran.kt"
    ```

??? example "DompetRepositoryPalsu.kt"
    ```kotlin title="DompetRepositoryPalsu.kt"
    --8<-- "dompet-harian-repository/app/src/test/java/id/belajarandroid/dompet/DompetRepositoryPalsu.kt"
    ```

??? example "AturanMain.kt"
    ```kotlin title="AturanMain.kt"
    --8<-- "dompet-harian-repository/app/src/test/java/id/belajarandroid/dompet/AturanMain.kt"
    ```

??? example "DompetViewModelTest.kt"
    ```kotlin title="DompetViewModelTest.kt"
    --8<-- "dompet-harian-repository/app/src/test/java/id/belajarandroid/dompet/DompetViewModelTest.kt"
    ```

??? example "DompetRepositoryLokalTest.kt"
    ```kotlin title="DompetRepositoryLokalTest.kt"
    --8<-- "dompet-harian-repository/app/src/androidTest/java/id/belajarandroid/dompet/DompetRepositoryLokalTest.kt"
    ```

??? example "PengeluaranDaoTest.kt"
    ```kotlin title="PengeluaranDaoTest.kt"
    --8<-- "dompet-harian-repository/app/src/androidTest/java/id/belajarandroid/dompet/PengeluaranDaoTest.kt"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "dompet-harian-repository/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "dompet-harian-repository/gradle/libs.versions.toml"
    ```

## Referensi

- [Lapisan data dan Repository](https://developer.android.com/topic/architecture/data-layer)
- [Peristiwa di lapisan UI](https://developer.android.com/topic/architecture/ui-layer/events)
- [Menguji coroutine di Android](https://developer.android.com/kotlin/coroutines/test)
