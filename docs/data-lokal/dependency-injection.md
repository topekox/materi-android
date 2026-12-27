# Dependency Injection

Di [artikel sebelumnya](repository-dan-viewmodel.md), `AplikasiDompet` menyusun semuanya dengan tangan: database dulu, lalu DAO, lalu Repository. ViewModel juga membutuhkan `Factory` khusus. Untuk satu layar, itu masih ringan. Untuk dua puluh layar, kodenya menumpuk dan urutannya mudah salah.

Di artikel ini, kita menyerahkan pekerjaan menyusun itu kepada **Hilt**.

Yang akan kamu pelajari:

- arti dependency dan dependency injection
- cara kerja Hilt
- memberi tahu Hilt cara membuat sebuah objek
- memakai `hiltViewModel()` di Compose
- mengganti database saat menguji layar

## Hasil akhir

Tampilan aplikasinya tidak berubah sama sekali. Yang berubah adalah susunan kode di dalamnya.

![Dompet Harian yang disusun oleh Hilt, tampilannya sama seperti sebelumnya](../assets/images/data-lokal/dompet-hilt.png){ width="270" }

Mengubah susunan kode tanpa mengubah perilakunya disebut ***refactoring***.

## Apa itu dependency injection?

**Dependency** adalah sesuatu yang dibutuhkan sebuah class untuk bekerja. `DompetViewModel` membutuhkan `DompetRepository`, jadi Repository adalah dependency-nya.

Ada dua cara mendapatkannya. Pertama, membuat sendiri:

```kotlin
// Jangan ditiru
class DompetViewModel : ViewModel() {
    private val repository = DompetRepositoryLokal(/* harus tahu DAO, DataStore, ... */)
}
```

Kedua, menerimanya dari luar:

```kotlin
class DompetViewModel(private val repository: DompetRepository) : ViewModel()
```

Cara kedua itulah **dependency injection**, sering disingkat DI. *Injection* berarti "disuntikkan": yang dibutuhkan diberikan dari luar.

Bayangkan seorang koki. Koki yang baik tidak menanam sayur sendiri. Ia menerima bahan yang sudah disiapkan, lalu memasak. Kalau pemasoknya diganti, cara memasaknya tetap sama.

Ternyata kita sudah memakai DI sejak artikel sebelumnya, karena ViewModel menerima Repository lewat constructor. Itu sebabnya ViewModel mudah diuji dengan Repository palsu. Yang belum ada hanyalah **petugas yang menyusunnya**.

### Dengan tangan atau dengan Hilt?

| | Dengan tangan | Dengan Hilt |
|---|---|---|
| Yang menyusun | Kamu, di `Application` | Kode yang dibuat Hilt |
| Urutan pembuatan | Kamu atur sendiri | Diatur otomatis |
| `Factory` untuk ViewModel | Ditulis satu per satu | Tidak perlu |
| Kalau ada yang kurang | Tergantung kodenya | Build gagal dengan pesan |
| Persiapan | Tidak ada | Plugin dan annotation |

**Hilt** adalah library DI yang disarankan untuk Android. Hilt dibangun di atas **Dagger**, sehingga beberapa pesan kesalahannya menyebut nama Dagger.

!!! note "Kapan cukup dengan tangan?"
    Untuk aplikasi kecil dengan satu atau dua ViewModel, menyusun dengan tangan tidak salah. Hilt mulai terasa manfaatnya saat ViewModel bertambah, atau saat kamu ingin menguji layar dengan data pengganti.

## Cara kerja Hilt

Hilt membaca *annotation* di kodemu saat build, lalu menulis kode penyusunnya. Prosesnya dikerjakan KSP, sama seperti Room.

```mermaid
flowchart TD
    A["@HiltViewModel<br>DompetViewModel"] -->|butuh| B[DompetRepository]
    B -->|"@Binds"| C[DompetRepositoryLokal]
    C -->|butuh| D[PengeluaranDao dan KategoriDao]
    C -->|butuh| E[DataStore]
    C -->|butuh| F[Jam]
    D -->|butuh| G[DompetDatabase]
```

Saat layar meminta `DompetViewModel`, Hilt menelusuri panah itu sampai ke bawah, lalu membuat semuanya dari yang paling dasar. Kamu hanya perlu menjawab satu pertanyaan untuk setiap kotak: *bagaimana cara membuatnya?*

## 1. Menyiapkan proyek

Lanjutkan proyek Dompet Harian:

```toml title="gradle/libs.versions.toml"
[versions]
hilt = "2.61"
androidxHilt = "1.4.0"

[libraries]
androidx-hilt-lifecycle-viewmodel-compose = { group = "androidx.hilt", name = "hilt-lifecycle-viewmodel-compose", version.ref = "androidxHilt" }
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }

[plugins]
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

```kotlin title="build.gradle.kts (paling luar)"
plugins {
    alias(libs.plugins.hilt) apply false
}
```

```kotlin title="app/build.gradle.kts"
plugins {
    alias(libs.plugins.hilt)
}

dependencies {
    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    ksp(libs.hilt.compiler)
}
```

Tambahkan baris-baris itu ke yang sudah ada, lalu klik **Sync Now**.

!!! warning "Versi lama Hilt dan AGP 9"
    Proyek dari Android Studio terbaru memakai AGP 9. Dukungannya baru ada sejak Hilt 2.59, jadi contoh dari tutorial lama bisa gagal saat sync.

File barunya adalah `ModulData.kt` dan `Jam.kt`:

![Panel Android berisi Jam dan ModulData.kt, dengan isi ModulPenyimpanan terbuka](../assets/images/data-lokal/studio-dompet-hilt-file.png)

## 2. Dua pintu masuk

```kotlin title="AplikasiDompet.kt"
@HiltAndroidApp
class AplikasiDompet : Application()
```

`@HiltAndroidApp` membuat wadah untuk seluruh aplikasi. Semua kode penyusun yang lama di class ini dihapus.

```kotlin title="MainActivity.kt" hl_lines="1"
@AndroidEntryPoint
class MainActivity : ComponentActivity()
```

`@AndroidEntryPoint` menghubungkan Activity dengan wadah itu. Dengan Compose, biasanya cukup di Activity utama. Composable tidak perlu ditandai.

## 3. Class buatan sendiri: @Inject

Untuk class yang kamu tulis sendiri, cukup tandai constructor-nya:

```kotlin title="DompetRepositoryLokal.kt" hl_lines="1 2"
@Singleton
class DompetRepositoryLokal @Inject constructor(
    private val pengeluaranDao: PengeluaranDao,
    kategoriDao: KategoriDao,
    private val dataStore: DataStore<Preferences>,
    private val jam: Jam
) : DompetRepository
```

`@Inject constructor` berarti "beginilah cara membuatku, dan inilah yang kubutuhkan". Hilt membaca daftar parameternya, lalu mencari cara membuat setiap isinya.

Sebelumnya, waktu diterima sebagai fungsi `() -> Long`. Sekarang kita memberinya tipe sendiri:

```kotlin title="Jam.kt"
fun interface Jam {
    fun sekarang(): Long
}
```

Alasannya, Hilt mencocokkan kebutuhan berdasarkan **tipe**. `() -> Long` terlalu umum: bisa berarti waktu, jumlah, atau apa saja. `Jam` hanya punya satu arti.

## 4. Class dari library: @Provides

Kamu tidak bisa menulis `@Inject` di dalam kode Room atau DataStore. Untuk itu, buat **modul**, yaitu kumpulan resep:

```kotlin title="ModulData.kt"
@Module
@InstallIn(SingletonComponent::class)
object ModulPenyimpanan {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): DompetDatabase =
        Room.databaseBuilder<DompetDatabase>(context, "dompet.db")
            .setDriver(AndroidSQLiteDriver())
            .addMigrations(Migrasi2Ke3)
            .addCallback(IsiKategoriAwal)
            .build()
}
```

| Annotation | Artinya |
|---|---|
| `@Module` | Ini kumpulan resep |
| `@InstallIn(SingletonComponent::class)` | Resepnya berlaku di seluruh aplikasi |
| `@Provides` | Fungsi ini menghasilkan objek dengan tipe yang dikembalikannya |
| `@Singleton` | Buat sekali, lalu pakai yang sama seterusnya |
| `@ApplicationContext` | Minta `Context` milik aplikasi, bukan milik Activity |

Nama fungsinya bebas. Yang dilihat Hilt adalah tipe hasilnya.

Resep juga bisa membutuhkan hasil resep lain:

```kotlin title="ModulData.kt"
@Provides
fun pengeluaranDao(database: DompetDatabase): PengeluaranDao = database.pengeluaranDao()
```

Hilt melihat `DompetDatabase` di parameternya, lalu membuat database lebih dulu.

!!! danger "Jangan lupakan @Singleton untuk database dan DataStore"
    Tanpa `@Singleton`, resepnya dijalankan **setiap kali** ada yang meminta. Dua database untuk file yang sama membuat `Flow` di layar tidak tahu bahwa datanya diubah lewat database yang lain.

    Sebaliknya, jangan menandai semuanya. Objek yang ringan dan tidak menyimpan apa pun, seperti `Jam`, boleh dibuat berkali-kali.

## 5. Interface: @Binds

ViewModel meminta `DompetRepository`, yang hanya berupa `interface`. Hilt perlu tahu class mana yang dipakai:

```kotlin title="ModulData.kt"
@Module
@InstallIn(SingletonComponent::class)
interface ModulRepository {
    @Binds
    fun repository(lokal: DompetRepositoryLokal): DompetRepository
}
```

Bacanya: kalau ada yang meminta `DompetRepository`, berikan `DompetRepositoryLokal`. Fungsinya tidak punya isi, karena Hilt sudah tahu cara membuat `DompetRepositoryLokal` dari `@Inject`-nya.

Jadi, pilihannya sederhana:

| Yang ingin dibuat | Pakai |
|---|---|
| Class buatanmu | `@Inject constructor` |
| Class dari library, atau yang memakai *builder* | `@Provides` |
| Interface dengan class yang sudah punya `@Inject` | `@Binds` |

## 6. ViewModel tanpa Factory

```kotlin title="DompetViewModel.kt"
@HiltViewModel
class DompetViewModel @Inject constructor(
    private val repository: DompetRepository
) : ViewModel()
```

Hapus seluruh `companion object` yang berisi `Factory`. Di layar, ganti `viewModel(factory = ...)`:

```kotlin title="LayarDompet.kt"
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun LayarDompet(viewModel: DompetViewModel = hiltViewModel())
```

`hiltViewModel()` tetap mengikuti aturan ViewModel biasa: objeknya sama selama layar masih ada, termasuk saat HP diputar.

Kalau ViewModel membutuhkan `SavedStateHandle` seperti di [Navigasi](../compose/navigasi.md), tambahkan saja ke constructor. Hilt sudah menyediakannya.

!!! tip "Alamat import yang lama"
    Banyak contoh memakai `androidx.hilt.navigation.compose.hiltViewModel` dari library `hilt-navigation-compose`. Sejak versi 1.3.0, fungsinya pindah ke library yang kita pakai di sini, sehingga tidak perlu ikut memasang library navigasi.

Preview tidak terpengaruh, karena yang ditampilkan adalah `IsiDompet` yang tidak mengenal ViewModel. Buka [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi) untuk memastikan:

![LayarDompet dengan hiltViewModel dan dua preview yang tetap tampil di Android Studio](../assets/images/data-lokal/studio-dompet-hilt.png)

## 7. Mencoba di emulator

1. Pasang versi baru **tanpa** mencopot yang lama. Data dan anggaran lama tetap ada, karena nama filenya sama.
2. Tambahkan pengeluaran, hapus, lalu ketuk **Urungkan**.
3. Putar HP. Tidak ada yang hilang.

Kami memasangnya di atas versi artikel sebelumnya yang sudah berisi satu pengeluaran dan anggaran Rp500.000. Keduanya tetap ada, dan semua langkah di atas berjalan.

## 8. Menguji

### Test ViewModel tidak berubah

Test ViewModel dari artikel sebelumnya tetap lolos **tanpa diubah satu baris pun**. ViewModel masih class biasa yang menerima Repository lewat constructor, jadi test boleh membuatnya sendiri. Hilt tidak diperlukan di sana.

### Menguji layar dengan database sementara

Hilt berguna saat menguji aplikasi secara utuh, dari ketukan di layar sampai ke database. Kita ingin memakai kode yang asli, kecuali tempat penyimpanannya, supaya data di HP tidak tersentuh.

Karena itu, database dan DataStore sengaja dipisah ke `ModulPenyimpanan`. Di folder `androidTest`, modul itu diganti:

```kotlin title="ModulPenyimpananUji.kt" hl_lines="2"
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [ModulPenyimpanan::class])
object ModulPenyimpananUji {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): DompetDatabase =
        Room.inMemoryDatabaseBuilder<DompetDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .addCallback(IsiKategoriAwal)
            .build()
}
```

Repository, ViewModel, dan layarnya tetap yang asli. Tidak ada satu pun yang tahu bahwa databasenya diganti.

Test dengan Hilt membutuhkan `Application` khusus, jadi buat penjalan test sendiri:

```kotlin title="PenjalanTest.kt"
class PenjalanTest : AndroidJUnitRunner() {
    override fun newApplication(
        loader: ClassLoader?,
        className: String?,
        context: Context?
    ): Application = super.newApplication(loader, HiltTestApplication::class.java.name, context)
}
```

```kotlin title="app/build.gradle.kts"
android {
    defaultConfig {
        testInstrumentationRunner = "id.belajarandroid.dompet.PenjalanTest"
    }
}

dependencies {
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
}
```

Sekarang test layarnya:

```kotlin title="LayarDompetTest.kt"
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class LayarDompetTest {
    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val layar = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var repository: DompetRepository

    @Before
    fun siapkan() = hilt.inject()
}
```

- `HiltAndroidRule` menyiapkan wadah baru untuk **setiap** test, sehingga test tidak saling memengaruhi. Urutannya harus lebih dulu daripada layar.
- `createAndroidComposeRule` membuka `MainActivity` dan memberi cara mencari serta mengetuk isinya.
- `@Inject lateinit var` meminta Repository yang sama dengan yang dipakai aplikasi. `hilt.inject()` mengisinya.

Isi test-nya mirip dengan yang dilakukan pengguna:

```kotlin title="LayarDompetTest.kt"
layar.onNodeWithContentDescription("Hapus Bensin").performClick()
tunggu("Bensin dihapus")
layar.onNodeWithText("Bensin").assertDoesNotExist()

layar.onNodeWithText("Urungkan").performClick()
tunggu("Bensin")
```

`tunggu` adalah fungsi kecil yang memakai `waitUntil`, karena database bekerja di latar belakang dan hasilnya tidak langsung tampil.

```bash
./gradlew connectedDebugAndroidTest
```

Kedelapan test di emulator lolos: satu test layar, satu test Repository, satu test migrasi, dan lima test DAO. Kami juga membuka aplikasinya sesudah test, dan data aslinya tidak berubah.

!!! danger "Perintah ini mencopot aplikasi setelah selesai"
    `connectedDebugAndroidTest` menghapus aplikasi beserta datanya dari emulator. Kalau datanya masih dibutuhkan, jalankan test dari ikon segitiga di Android Studio.

!!! warning "Jebakan yang kami alami di Android 17"
    Test layar awalnya gagal dengan `NoSuchMethodException: android.hardware.input.InputManager.getInstance`. Penyebabnya, template Android Studio masih memakai Espresso 3.5.1. Naikkan `espressoCore` menjadi `3.7.0`.

## Masalah yang sering muncul

??? question "[Dagger/MissingBinding] DompetRepository cannot be provided without an @Provides-annotated method"
    Hilt tidak tahu cara membuat tipe itu. Periksa apakah `@Binds`, `@Provides`, atau `@Inject constructor`-nya sudah ada. Pesan ini muncul saat build, jadi pengguna tidak pernah mengalaminya.

??? question "MainActivity does not implement interface GeneratedComponent"
    `@AndroidEntryPoint` belum ditulis di Activity. Build tetap berhasil, tetapi aplikasi berhenti saat dibuka.

??? question "Hilt Activity must be attached to an @HiltAndroidApp Application"
    `@HiltAndroidApp` belum ditulis di class `Application`.

??? question "Cannot create an instance of class DompetViewModel"
    Layar masih memakai `viewModel()`, bukan `hiltViewModel()`, atau `@HiltViewModel` belum ditulis.

??? question "DompetRepository is bound multiple times"
    Ada dua resep untuk tipe yang sama. Hapus salah satunya. Kalau memang butuh dua, bedakan dengan `@Qualifier`.

??? question "Di test: The component was not created. Check that you have added the HiltAndroidRule"
    Selain karena lupa menulis `HiltAndroidRule`, kami pernah mendapatkannya saat aplikasinya masih terbuka ketika test dimulai. Tutup aplikasinya, lalu ulangi.

## Latihan

1. Buat `JumlahViewModel` yang menghitung berapa kategori yang sudah dipakai. Berapa modul yang perlu diubah?
2. Tulis test layar untuk pencarian: setelah mengetik "kopi", Bensin tidak tampil lagi.

??? success "Jawaban nomor 1"
    Tidak ada modul yang diubah. Hilt sudah tahu cara membuat `DompetRepository`:

    ```kotlin title="JumlahViewModel.kt"
    @HiltViewModel
    class JumlahViewModel @Inject constructor(repository: DompetRepository) : ViewModel() {
        val kategoriTerpakai: StateFlow<Int> = repository.kategori
            .map { daftar -> daftar.count { it.total > 0 } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
    }
    ```

    Panggil dengan `hiltViewModel<JumlahViewModel>()`. Bandingkan dengan cara lama, yang membutuhkan `Factory` baru.

??? success "Jawaban nomor 2"
    ```kotlin title="LayarDompetTest.kt"
    @Test
    fun mencariMenyembunyikanYangLain() {
        runBlocking {
            val waktu = System.currentTimeMillis()
            repository.simpan(Pengeluaran(0, "Kopi susu", 15_000, waktu, kategoriId = 1))
            repository.simpan(Pengeluaran(0, "Bensin", 30_000, waktu, kategoriId = 2))
        }
        tunggu("Bensin")

        layar.onNodeWithText("Cari nama").performTextInput("kopi")

        layar.waitUntil(5_000) {
            layar.onAllNodes(hasText("Bensin")).fetchSemanticsNodes().isEmpty()
        }
        layar.onNodeWithText("Kopi susu").assertIsDisplayed()
    }
    ```

## Ringkasan

- Dependency injection berarti menerima yang dibutuhkan dari luar, bukan membuatnya sendiri.
- `@Inject` untuk class sendiri, `@Provides` untuk class dari library, `@Binds` untuk interface.
- Database dan DataStore harus `@Singleton`.
- `hiltViewModel()` menggantikan `Factory`.
- Test ViewModel tidak membutuhkan Hilt. Test layar memakainya untuk mengganti penyimpanan.

Semua bekal Bab 5 sudah lengkap. Berikutnya, kita menggabungkannya di proyek mini [**Aplikasi catatan**](proyek-catatan.md). Daftar topiknya ada di [halaman Bab 5](index.md).

## Kode lengkap

Klik nama file untuk melihat isinya. File yang tidak ada di sini sama seperti di [artikel sebelumnya](repository-dan-viewmodel.md#kode-lengkap), termasuk test ViewModel dan test DAO.

??? example "AplikasiDompet.kt"
    ```kotlin title="AplikasiDompet.kt"
    --8<-- "dompet-harian-hilt/app/src/main/java/id/belajarandroid/dompet/AplikasiDompet.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "dompet-harian-hilt/app/src/main/java/id/belajarandroid/dompet/MainActivity.kt"
    ```

??? example "Jam.kt"
    ```kotlin title="Jam.kt"
    --8<-- "dompet-harian-hilt/app/src/main/java/id/belajarandroid/dompet/Jam.kt"
    ```

??? example "ModulData.kt"
    ```kotlin title="ModulData.kt"
    --8<-- "dompet-harian-hilt/app/src/main/java/id/belajarandroid/dompet/ModulData.kt"
    ```

??? example "DompetRepositoryLokal.kt"
    ```kotlin title="DompetRepositoryLokal.kt"
    --8<-- "dompet-harian-hilt/app/src/main/java/id/belajarandroid/dompet/DompetRepositoryLokal.kt"
    ```

??? example "DompetViewModel.kt"
    ```kotlin title="DompetViewModel.kt"
    --8<-- "dompet-harian-hilt/app/src/main/java/id/belajarandroid/dompet/DompetViewModel.kt"
    ```

??? example "LayarDompet.kt"
    ```kotlin title="LayarDompet.kt"
    --8<-- "dompet-harian-hilt/app/src/main/java/id/belajarandroid/dompet/LayarDompet.kt"
    ```

??? example "PenjalanTest.kt"
    ```kotlin title="PenjalanTest.kt"
    --8<-- "dompet-harian-hilt/app/src/androidTest/java/id/belajarandroid/dompet/PenjalanTest.kt"
    ```

??? example "ModulPenyimpananUji.kt"
    ```kotlin title="ModulPenyimpananUji.kt"
    --8<-- "dompet-harian-hilt/app/src/androidTest/java/id/belajarandroid/dompet/ModulPenyimpananUji.kt"
    ```

??? example "LayarDompetTest.kt"
    ```kotlin title="LayarDompetTest.kt"
    --8<-- "dompet-harian-hilt/app/src/androidTest/java/id/belajarandroid/dompet/LayarDompetTest.kt"
    ```

??? example "DompetRepositoryLokalTest.kt"
    ```kotlin title="DompetRepositoryLokalTest.kt"
    --8<-- "dompet-harian-hilt/app/src/androidTest/java/id/belajarandroid/dompet/DompetRepositoryLokalTest.kt"
    ```

??? example "build.gradle.kts (paling luar)"
    ```kotlin title="build.gradle.kts (paling luar)"
    --8<-- "dompet-harian-hilt/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "dompet-harian-hilt/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "dompet-harian-hilt/gradle/libs.versions.toml"
    ```

## Referensi

- [Dependency injection dengan Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
- [Dependency injection dengan tangan](https://developer.android.com/training/dependency-injection/manual)
- [Menguji dengan Hilt](https://developer.android.com/training/dependency-injection/hilt-testing)
- [Rilis Hilt untuk Jetpack](https://developer.android.com/jetpack/androidx/releases/hilt)
