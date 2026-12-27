# Dasar SQLite dan Room

DataStore cocok untuk beberapa pengaturan. Bagaimana dengan ratusan catatan pengeluaran yang harus diurutkan, disaring, dan dijumlahkan? Untuk itu ada **database**.

Di artikel ini, kita membuat **Dompet Harian**, aplikasi pencatat pengeluaran. Datanya disimpan di database dan tetap ada setelah aplikasi ditutup.

Yang akan kamu pelajari:

- apa itu database, tabel, baris, dan kolom
- perintah SQL dasar
- hubungan SQLite dengan Room
- membuat Entity, DAO, dan database
- menampilkan data yang selalu mengikuti isi tabel
- menguji database

## Hasil akhir

=== "Belum ada data"

    ![Dompet Harian dengan total Rp0 dan tulisan Belum ada pengeluaran](../assets/images/data-lokal/dompet-kosong.png){ width="270" }

=== "Menambah"

    ![Dialog Tambah pengeluaran berisi nama Bensin, jumlah 30000, dan kategori Transportasi](../assets/images/data-lokal/dompet-dialog.png){ width="270" }

=== "Setelah diisi"

    ![Tiga pengeluaran dengan total Rp63.000](../assets/images/data-lokal/dompet-isi.png){ width="270" }

## Mengenal database

Database menyimpan data dalam **tabel**, mirip lembar kerja di spreadsheet:

| id | nama | jumlah | kategori |
|---|---|---|---|
| 1 | Kopi susu | 15000 | Makanan |
| 2 | Nasi goreng | 18000 | Makanan |
| 3 | Bensin | 30000 | Transportasi |
| 4 | Sabun | 12000 | Belanja |

- **Kolom** adalah jenis informasinya. Setiap kolom punya nama dan tipe.
- **Baris** adalah satu data, di sini satu pengeluaran.
- **Primary key** adalah kolom pembeda antarbaris. Dua kopi susu dengan harga yang sama tetap berbeda karena `id`-nya berbeda.

Dibandingkan dengan menyimpan daftar di sebuah file, database bisa mengubah satu baris tanpa menulis ulang semuanya, dan bisa mencari tanpa memuat seluruh isinya ke memori.

### SQLite dan Room

**SQLite** adalah database yang sudah ada di setiap HP Android. Seluruh isinya disimpan di file di dalam folder aplikasi, tanpa server dan tanpa internet.

**Room** adalah library Jetpack di atas SQLite. SQLite tetap yang bekerja, sedangkan Room menghubungkannya dengan Kotlin:

| Pekerjaan | SQLite langsung | Dengan Room |
|---|---|---|
| Mengubah baris menjadi objek | Ditulis sendiri per kolom | Otomatis |
| Salah menulis nama kolom | Ketahuan saat aplikasi berjalan | Ketahuan saat build |
| Mengetahui data berubah | Diatur sendiri | Otomatis lewat `Flow` |

Google menyarankan Room dibandingkan dengan memakai SQLite langsung.

## SQL dasar

**SQL** adalah bahasa untuk berbicara dengan database. Room menuliskan sebagian perintahnya untuk kita, tetapi perintah untuk mengambil data tetap kita tulis sendiri. Jadi, mari kenali dulu dasarnya.

!!! tip "Mencoba SQL di komputer"
    Kalau ada program `sqlite3` di komputermu, jalankan `sqlite3` di terminal, lalu tempel perintah di bawah satu per satu. Keluar dengan `.quit`. Kalau tidak ada, cukup dibaca. Semua hasil di sini kami ambil dari `sqlite3`.

### Membuat tabel dan mengisinya

```sql
CREATE TABLE pengeluaran (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nama TEXT NOT NULL,
    jumlah INTEGER NOT NULL,
    kategori TEXT NOT NULL
);

INSERT INTO pengeluaran (nama, jumlah, kategori) VALUES
    ('Kopi susu', 15000, 'Makanan'),
    ('Nasi goreng', 18000, 'Makanan'),
    ('Bensin', 30000, 'Transportasi'),
    ('Sabun', 12000, 'Belanja');
```

- `INTEGER` untuk bilangan bulat dan `TEXT` untuk teks. Ada juga `REAL` untuk pecahan dan `BLOB` untuk data mentah.
- `NOT NULL` berarti kolom itu wajib diisi.
- `AUTOINCREMENT` membuat `id` terisi sendiri. Karena itu, `id` tidak ditulis di `INSERT`.

### Mengambil data

`SELECT` memilih kolom, `FROM` memilih tabel. Tanda `*` berarti semua kolom.

```sql
SELECT nama, jumlah FROM pengeluaran WHERE kategori = 'Makanan';
```

```text
   nama      jumlah
-----------  ------
Kopi susu     15000
Nasi goreng   18000
```

Bagian-bagian ini bisa digabungkan:

| Bagian | Gunanya | Contoh |
|---|---|---|
| `WHERE` | Menyaring baris | `WHERE jumlah >= 15000` |
| `ORDER BY` | Mengurutkan | `ORDER BY jumlah DESC` |
| `LIMIT` | Membatasi jumlah baris | `LIMIT 2` |

`DESC` mengurutkan dari yang terbesar. Tanpa `DESC`, urutannya dari yang terkecil.

```sql
SELECT nama, jumlah FROM pengeluaran
WHERE jumlah >= 15000
ORDER BY jumlah DESC
LIMIT 2;
```

```text
   nama      jumlah
-----------  ------
Bensin        30000
Nasi goreng   18000
```

Untuk mencari sebagian kata, pakai `LIKE`. Tanda `%` berarti "teks apa pun", jadi `WHERE nama LIKE '%go%'` menemukan "Nasi goreng".

### Menghitung

```sql
SELECT kategori, SUM(jumlah) AS total
FROM pengeluaran
GROUP BY kategori
ORDER BY total DESC;
```

```text
  kategori    total
------------  -----
Makanan       33000
Transportasi  30000
Belanja       12000
```

`GROUP BY` mengumpulkan baris yang kategorinya sama, lalu `SUM` menjumlahkan setiap kumpulan. `AS total` memberi nama kolom hasilnya. Selain `SUM`, ada `COUNT`, `AVG`, `MIN`, dan `MAX`.

### Mengubah dan menghapus

```sql
UPDATE pengeluaran SET jumlah = 17000 WHERE id = 1;
DELETE FROM pengeluaran WHERE id = 4;
```

!!! danger "Jangan lupa WHERE"
    `DELETE FROM pengeluaran;` tanpa `WHERE` menghapus **semua** baris, tanpa pertanyaan konfirmasi. Hal yang sama berlaku untuk `UPDATE`.

`id` yang sudah dihapus tidak dipakai lagi. Setelah baris 4 dihapus, data berikutnya mendapat `id` 5.

## Tiga bagian Room

```mermaid
flowchart LR
    A[ViewModel] --> B["DAO<br/>daftar perintah"]
    B --> C["Database<br/>dompet.db"]
    C --- D["Entity<br/>bentuk tabel"]
```

| Bagian | Isinya | Di proyek ini |
|---|---|---|
| **Entity** | Bentuk satu baris | `Pengeluaran` |
| **DAO** | Perintah yang bisa dijalankan | `PengeluaranDao` |
| **Database** | Menggabungkan semuanya | `DompetDatabase` |

DAO adalah singkatan dari *data access object*, artinya objek untuk mengakses data.

## 1. Menyiapkan proyek

Buat proyek **Empty Activity** bernama `Dompet Harian`, dengan package `id.belajarandroid.dompet` dan API 24.

Room membuat sebagian kodenya sendiri saat build. Yang menjalankannya adalah **KSP** (*Kotlin Symbol Processing*), plugin yang membaca kode Kotlin lalu menulis kode baru.

```toml title="gradle/libs.versions.toml"
[versions]
ksp = "2.3.4"
room = "3.0.3"

[libraries]
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }
androidx-room-compiler = { group = "androidx.room3", name = "room3-compiler", version.ref = "room" }
androidx-room-runtime = { group = "androidx.room3", name = "room3-runtime", version.ref = "room" }

[plugins]
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
room = { id = "androidx.room3", version.ref = "room" }
```

Daftarkan plugin-nya di `build.gradle.kts` paling luar:

```kotlin title="build.gradle.kts" hl_lines="4 5"
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}
```

Lalu pakai di modul `app`:

```kotlin title="app/build.gradle.kts" hl_lines="4 5 8-10 14 15"
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
}
```

- `room3-compiler` memakai `ksp(...)`, bukan `implementation(...)`, karena hanya dipakai saat build.
- `schemaDirectory` menyimpan catatan bentuk tabel dalam file JSON. Simpan folder `schemas` di Git. Catatan ini diperlukan saat bentuk tabelnya berubah di versi berikutnya.

!!! warning "Tutorial lama memakai Room 2"
    Sejak versi 3, nama package-nya berubah dari `androidx.room` menjadi `androidx.room3`. Fungsi DAO juga harus `suspend` atau menghasilkan `Flow`, dan database wajib diberi *driver*. Kalau contoh dari internet tidak cocok, periksa versinya dulu.

![Panel Android berisi AplikasiDompet, DialogTambah.kt, DompetDatabase, DompetViewModel, LayarDompet.kt, MainActivity, Pengeluaran.kt, dan PengeluaranDao](../assets/images/data-lokal/studio-dompet-file.png)

## 2. Entity: bentuk tabel

```kotlin title="Pengeluaran.kt"
@Entity(tableName = "pengeluaran")
data class Pengeluaran(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val jumlah: Long,
    val kategori: String,
    val waktu: Long
)
```

Setiap properti menjadi kolom. Room memilih tipenya: `Int`, `Long`, dan `Boolean` menjadi `INTEGER`, `Double` menjadi `REAL`, dan `String` menjadi `TEXT`. Karena tidak ada tanda `?`, semuanya `NOT NULL`.

Tiga keputusan di sini:

- **`id` bernilai awal 0.** Dengan `autoGenerate = true`, angka 0 berarti "tolong isi sendiri".
- **`jumlah` memakai `Long`, bukan `Double`.** Seperti di [Kalkulator](../compose/proyek-kalkulator.md#mengapa-bigdecimal), `Double` bisa meleset. Rupiah tidak perlu pecahan, jadi bilangan bulat paling aman.
- **`waktu` disimpan sebagai angka** dari `System.currentTimeMillis()`. Angka mudah diurutkan. Mengubahnya menjadi "27 Des, 10.21" adalah tugas tampilan.

## 3. DAO: daftar perintah

```kotlin title="PengeluaranDao.kt"
@Dao
interface PengeluaranDao {
    @Query("SELECT * FROM pengeluaran ORDER BY waktu DESC, id DESC")
    fun semua(): Flow<List<Pengeluaran>>

    @Query("SELECT COALESCE(SUM(jumlah), 0) FROM pengeluaran")
    fun total(): Flow<Long>

    @Insert
    suspend fun tambah(pengeluaran: Pengeluaran)

    @Delete
    suspend fun hapus(pengeluaran: Pengeluaran)
}
```

Kita hanya menulis `interface`. Isinya dibuat oleh Room.

- `@Insert` dan `@Delete` tidak perlu SQL. `@Delete` mencari baris berdasarkan primary key.
- Fungsi yang menghasilkan `Flow` **tidak** memakai `suspend`. Fungsi itu langsung mengembalikan alirannya, dan datanya menyusul.
- `id DESC` menentukan urutan kalau dua data punya waktu yang sama.

### Mengapa ada COALESCE?

`SUM` dari tabel kosong bukan 0, melainkan `NULL`, artinya "tidak ada nilai". `COALESCE(nilai, 0)` mengganti `NULL` dengan 0, seperti `nilai ?: 0` di Kotlin.

### SQL diperiksa saat build

Kami mencoba mengganti `waktu` dengan `tanggal`, kolom yang tidak ada. Build langsung gagal:

```text
PengeluaranDao.kt:12: There is a problem with the query:
[SQLITE_ERROR] SQL error or missing database (no such column: tanggal)
```

Kesalahannya ketahuan di komputermu, bukan di HP pengguna.

## 4. Database

```kotlin title="DompetDatabase.kt"
@Database(entities = [Pengeluaran::class], version = 1)
abstract class DompetDatabase : RoomDatabase() {
    abstract fun pengeluaranDao(): PengeluaranDao
}
```

`entities` berisi semua tabel. `version` dinaikkan setiap kali bentuk tabel berubah.

Database cukup dibuat **sekali** untuk seluruh aplikasi. Membuatnya berat, dan dua database yang terpisah tidak saling tahu saat datanya berubah. Tempat yang tepat adalah class `Application`, yaitu objek yang dibuat Android sebelum layar mana pun:

```kotlin title="AplikasiDompet.kt"
class AplikasiDompet : Application() {
    val database: DompetDatabase by lazy {
        Room.databaseBuilder<DompetDatabase>(this, "dompet.db")
            .setDriver(AndroidSQLiteDriver())
            .build()
    }
}
```

- `by lazy` menunda pembuatan sampai database pertama kali dipakai.
- `"dompet.db"` adalah nama filenya.
- `AndroidSQLiteDriver` berarti memakai SQLite bawaan HP.

Daftarkan di Manifest. Kalau terlewat, Android tetap memakai `Application` biasa:

```xml title="AndroidManifest.xml" hl_lines="2"
<application
    android:name=".AplikasiDompet"
```

## 5. ViewModel

```kotlin title="DompetViewModel.kt"
class DompetViewModel(private val dao: PengeluaranDao) : ViewModel() {
    val daftar: StateFlow<List<Pengeluaran>?> = dao.semua()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val total: StateFlow<Long> = dao.total()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun hapus(pengeluaran: Pengeluaran) {
        viewModelScope.launch { dao.hapus(pengeluaran) }
    }
}
```

Polanya sama dengan [artikel DataStore](datastore.md#6-menghubungkan-ke-viewmodel), termasuk `null` untuk "belum selesai dibaca". Tanpa itu, tulisan "Belum ada pengeluaran" bisa muncul sekejap walaupun datanya ada.

`WhileSubscribed(5_000)` membaca database hanya selama ada layar yang memakainya, ditambah 5 detik. Jeda itu membuat pembacaan tidak diulang saat HP diputar.

Perhatikan bahwa `hapus` tidak mengubah `daftar` atau `total`. Room tahu tabel `pengeluaran` berubah, lalu menjalankan ulang kedua perintah `SELECT` dan mengirim hasilnya:

```mermaid
sequenceDiagram
    participant L as Layar
    participant V as ViewModel
    participant R as Room
    L->>V: hapus(Nasi goreng)
    V->>R: DELETE
    R-->>V: daftar baru
    R-->>V: total baru
    V-->>L: digambar ulang
```

Factory-nya mengambil DAO dari `AplikasiDompet`:

```kotlin title="DompetViewModel.kt"
initializer {
    val aplikasi = this[APPLICATION_KEY] as AplikasiDompet
    DompetViewModel(aplikasi.database.pengeluaranDao())
}
```

## 6. Tampilan

Layarnya memakai komponen dari Bab 4: `Scaffold`, `Card`, `LazyColumn`, dan `AlertDialog`. Bagian yang perlu diperhatikan adalah tiga keadaan daftar:

```kotlin title="LayarDompet.kt"
when {
    daftar == null -> Unit              // masih dibaca
    daftar.isEmpty() -> { /* Belum ada pengeluaran */ }
    else -> LazyColumn {
        items(items = daftar, key = { it.id }) { pengeluaran ->
            BarisPengeluaran(/* ... */)
        }
    }
}
```

Primary key cocok menjadi `key` di `LazyColumn`, karena nilainya unik dan tidak berubah.

Di dialog, tombol **Simpan** hanya aktif kalau nama terisi dan jumlahnya lebih dari 0. Kolom jumlah hanya menerima angka:

```kotlin title="DialogTambah.kt"
onValueChange = { baru -> jumlah = baru.filter { it in '0'..'9' }.take(9) }
```

`IsiDompet` menerima data biasa, bukan DAO. Jadi, [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi) bisa menampilkannya tanpa database:

![Preview Dompet Harian saat berisi tiga pengeluaran dan saat kosong](../assets/images/data-lokal/studio-dompet.png)

## 7. Mencoba di emulator

1. Tambahkan Kopi susu 15000, Nasi goreng 18000, dan Bensin 30000. Totalnya Rp63.000.
2. Tutup aplikasi, lalu buka lagi. Ketiganya masih ada.
3. Hapus Nasi goreng. Totalnya langsung menjadi Rp45.000.

### Melihat isi tabel

Kami mengambil file database dari emulator setelah mengisi ketiga data itu lagi. Isinya:

```text
id     nama      jumlah    kategori        waktu
--  -----------  ------  ------------  -------------
 4  Kopi susu     15000  Makanan       1798338127214
 5  Nasi goreng   18000  Makanan       1798338141351
 6  Bensin        30000  Transportasi  1798338163952
```

`id`-nya mulai dari 4, karena data 1 sampai 3 sudah kami hapus sebelumnya.

Kamu bisa melihatnya langsung di Android Studio. Jalankan aplikasi, lalu buka **View > Tool Windows > App Inspection** dan pilih tab **Database Inspector**. Klik dua kali tabel `pengeluaran` untuk melihat isinya. Di sana, kamu juga bisa menulis perintah SQL sendiri.

## 8. Menguji DAO

DAO membutuhkan SQLite milik Android, jadi test-nya berjalan **di emulator**. Test seperti ini disebut *instrumented test* dan disimpan di folder `androidTest`.

```kotlin title="PengeluaranDaoTest.kt"
@Before
fun siapkan() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder<DompetDatabase>(context)
        .setDriver(AndroidSQLiteDriver())
        .build()
    dao = database.pengeluaranDao()
}

@Test
fun yangTerbaruTampilPertama() = runBlocking {
    dao.tambah(contoh("Kopi", 15_000, waktu = 1))
    dao.tambah(contoh("Nasi goreng", 18_000, waktu = 2))
    assertEquals(listOf("Nasi goreng", "Kopi"), dao.semua().first().map { it.nama })
}
```

`inMemoryDatabaseBuilder` membuat database di memori. Setiap test mulai dari tabel kosong, dan data aslimu tidak tersentuh.

Nyalakan emulator, klik kanan `PengeluaranDaoTest`, lalu pilih **Run**. Lewat terminal: `./gradlew connectedDebugAndroidTest`. Cara lewat terminal mencopot aplikasi setelah selesai, jadi data di emulator ikut hilang.

## Masalah yang sering muncul

??? question "Unresolved reference: room3"
    Library atau plugin belum tersinkron. Klik **Sync Now**, lalu periksa apakah `ksp` dan `room` sudah ada di kedua file `build.gradle.kts`.

??? question "ClassCastException: Application cannot be cast to AplikasiDompet"
    `android:name=".AplikasiDompet"` belum ditulis di Manifest.

??? question "Room cannot verify the data integrity"
    Bentuk Entity berubah, tetapi `version` masih sama. Selama belajar, copot aplikasinya lalu pasang lagi. Cara yang benar untuk aplikasi yang sudah dipakai adalah [migrasi](entity-dao-database.md#migrasi).

??? question "Daftarnya tidak berubah setelah data ditambah"
    Pastikan fungsi DAO menghasilkan `Flow`, dan database hanya dibuat sekali.

??? question "UNIQUE constraint failed: pengeluaran.id"
    Data dengan `id` itu sudah ada. Untuk data baru, biarkan `id` bernilai 0.

## Latihan

1. Tampilkan total setiap kategori di kartu total.
2. Tambahkan tombol **Hapus semua** di app bar.

??? success "Jawaban nomor 1"
    Hasilnya bukan `Pengeluaran`, jadi buat class baru. Nama propertinya harus sama dengan nama kolom hasil `SELECT`:

    ```kotlin title="PengeluaranDao.kt"
    data class TotalKategori(val kategori: String, val total: Long)

    // di dalam PengeluaranDao
    @Query(
        """
        SELECT kategori, SUM(jumlah) AS total
        FROM pengeluaran
        GROUP BY kategori
        ORDER BY total DESC
        """
    )
    fun perKategori(): Flow<List<TotalKategori>>
    ```

    ```kotlin title="DompetViewModel.kt"
    val perKategori: StateFlow<List<TotalKategori>> = dao.perKategori()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    ```

    Teruskan ke `KartuTotal`, lalu tampilkan di bawah total:

    ```kotlin title="LayarDompet.kt"
    for (baris in perKategori) {
        Text(text = "${baris.kategori}: ${rupiah(baris.total)}")
    }
    ```

    `COALESCE` tidak diperlukan. Kalau tabelnya kosong, tidak ada kelompok sama sekali, jadi daftarnya kosong.

??? success "Jawaban nomor 2"
    ```kotlin title="PengeluaranDao.kt"
    @Query("DELETE FROM pengeluaran")
    suspend fun hapusSemua()
    ```

    ```kotlin title="DompetViewModel.kt"
    fun hapusSemua() {
        viewModelScope.launch { dao.hapusSemua() }
    }
    ```

    Panggil dari `TextButton` di `actions` milik `TopAppBar`. Karena datanya tidak bisa dikembalikan, tampilkan dulu [dialog konfirmasi](../compose/dialog-snackbar-app-bar.md).

## Ringkasan

- Database menyimpan data dalam tabel yang berisi baris dan kolom.
- `SELECT` mengambil data, `WHERE` menyaring, `ORDER BY` mengurutkan, dan `GROUP BY` mengelompokkan.
- Entity adalah bentuk tabel, DAO adalah daftar perintah, dan Database menggabungkannya.
- Room memeriksa SQL saat build dan mengirim data terbaru lewat `Flow`.
- Buat database sekali saja untuk seluruh aplikasi.

Berikutnya, kita memperdalam Entity dan DAO: mencari, mengubah data, menghubungkan dua tabel, dan mengubah bentuk tabel tanpa kehilangan data. Lanjut ke [Entity, DAO, dan Database](entity-dao-database.md).

## Kode lengkap

Klik nama file untuk melihat isinya. Folder `ui/theme` memakai bawaan template.

??? example "Pengeluaran.kt"
    ```kotlin title="Pengeluaran.kt"
    --8<-- "dompet-harian/app/src/main/java/id/belajarandroid/dompet/Pengeluaran.kt"
    ```

??? example "PengeluaranDao.kt"
    ```kotlin title="PengeluaranDao.kt"
    --8<-- "dompet-harian/app/src/main/java/id/belajarandroid/dompet/PengeluaranDao.kt"
    ```

??? example "DompetDatabase.kt"
    ```kotlin title="DompetDatabase.kt"
    --8<-- "dompet-harian/app/src/main/java/id/belajarandroid/dompet/DompetDatabase.kt"
    ```

??? example "AplikasiDompet.kt"
    ```kotlin title="AplikasiDompet.kt"
    --8<-- "dompet-harian/app/src/main/java/id/belajarandroid/dompet/AplikasiDompet.kt"
    ```

??? example "DompetViewModel.kt"
    ```kotlin title="DompetViewModel.kt"
    --8<-- "dompet-harian/app/src/main/java/id/belajarandroid/dompet/DompetViewModel.kt"
    ```

??? example "LayarDompet.kt"
    ```kotlin title="LayarDompet.kt"
    --8<-- "dompet-harian/app/src/main/java/id/belajarandroid/dompet/LayarDompet.kt"
    ```

??? example "DialogTambah.kt"
    ```kotlin title="DialogTambah.kt"
    --8<-- "dompet-harian/app/src/main/java/id/belajarandroid/dompet/DialogTambah.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "dompet-harian/app/src/main/java/id/belajarandroid/dompet/MainActivity.kt"
    ```

??? example "PengeluaranDaoTest.kt"
    ```kotlin title="PengeluaranDaoTest.kt"
    --8<-- "dompet-harian/app/src/androidTest/java/id/belajarandroid/dompet/PengeluaranDaoTest.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "dompet-harian/app/src/main/AndroidManifest.xml"
    ```

??? example "ic_tambah.xml"
    ```xml title="res/drawable/ic_tambah.xml"
    --8<-- "dompet-harian/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "ic_sampah.xml"
    ```xml title="res/drawable/ic_sampah.xml"
    --8<-- "dompet-harian/app/src/main/res/drawable/ic_sampah.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "dompet-harian/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "dompet-harian/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "dompet-harian/gradle/libs.versions.toml"
    ```

## Referensi

- [Menyimpan data dengan Room](https://developer.android.com/training/data-storage/room)
- [Catatan rilis Room 3](https://developer.android.com/jetpack/androidx/releases/room3)
- [Bahasa SQL di SQLite](https://www.sqlite.org/lang.html)
