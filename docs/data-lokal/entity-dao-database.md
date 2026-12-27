# Entity, DAO, dan Database

Di [artikel sebelumnya](sqlite-dan-room.md), Dompet Harian menyimpan pengeluaran di satu tabel. Sekarang kita membuatnya lebih berguna: data bisa diubah, dicari, dan disaring. Kategori juga pindah ke tabel sendiri.

Perubahan itu mengubah bentuk database, padahal pengguna sudah punya data di HP-nya. Jadi, kita juga belajar memperbarui database **tanpa kehilangan data**.

Yang akan kamu pelajari:

- mengubah data dan memakai parameter di `@Query`
- menghubungkan dua tabel dengan *foreign key*
- menggabungkan tabel dengan `@Relation` dan `JOIN`
- membuat migrasi, otomatis dan manual
- menguji migrasi

## Hasil akhir

=== "Semua pengeluaran"

    ![Dompet Harian dengan kolom pencarian, pilihan kategori, dan tiga pengeluaran](../assets/images/data-lokal/dompet-semua.png){ width="270" }

=== "Disaring"

    ![Hanya kategori Makanan yang tampil dengan total Rp33.000](../assets/images/data-lokal/dompet-saring.png){ width="270" }

=== "Mengubah data"

    ![Dialog Ubah pengeluaran berisi Kopi susu dengan catatan Tanpa gula](../assets/images/data-lokal/dompet-ubah.png){ width="270" }

## Menyiapkan proyek

Lanjutkan proyek Dompet Harian. Sebelum mengubah kode, jalankan aplikasinya dan isi beberapa pengeluaran. Data itu kita pakai untuk membuktikan bahwa migrasinya berhasil.

Pastikan file `app/schemas/id.belajarandroid.dompet.DompetDatabase/1.json` ada. File itu adalah catatan bentuk database versi 1, dan migrasi otomatis membutuhkannya.

![Panel Android berisi DompetDatabase, Kategori.kt, KategoriDao, Pengeluaran.kt, dan PengeluaranDao](../assets/images/data-lokal/studio-dompet-relasi-file.png)

## Query dengan parameter

Parameter fungsi bisa dipakai di SQL dengan tanda titik dua:

```kotlin title="PengeluaranDao.kt"
@Query(
    """
    SELECT * FROM pengeluaran
    WHERE nama LIKE '%' || :kata || '%'
      AND (:kategoriId IS NULL OR kategoriId = :kategoriId)
    ORDER BY waktu DESC, id DESC
    """
)
fun cari(kata: String, kategoriId: Int?): Flow<List<PengeluaranLengkap>>
```

- `||` menyambung teks. Kalau `kata` berisi `kopi`, polanya menjadi `%kopi%`. Kalau kosong, polanya `%%` dan semua nama cocok.
- `LIKE` tidak membedakan huruf besar dan kecil untuk huruf A sampai Z. `KOPI` tetap menemukan "Kopi susu".
- `:kategoriId IS NULL OR ...` membuat saringan kategori bisa dimatikan dengan `null`. Satu query cukup untuk semua kombinasi.

!!! danger "Jangan menyambung teks pengguna ke SQL"
    ```kotlin
    // Jangan ditiru
    "SELECT * FROM pengeluaran WHERE nama = '$kata'"
    ```

    Nama seperti `Jum'at` sudah cukup untuk merusak perintahnya. Orang jahat bahkan bisa menyisipkan perintah lain, yang disebut **SQL injection**. Dengan `:kata`, isinya selalu dianggap data, bukan perintah.

## Mengubah data

```kotlin title="PengeluaranDao.kt"
@Insert
suspend fun tambah(pengeluaran: Pengeluaran): Long

@Update
suspend fun ubah(pengeluaran: Pengeluaran)
```

`@Update` mencari baris dengan primary key yang sama, lalu mengganti isinya. Karena `Pengeluaran` tidak bisa diubah langsung, buat salinannya dengan `copy`:

```kotlin
viewModel.ubah(kopi.copy(catatan = "Tanpa gula"))
```

`id`-nya ikut tersalin, jadi baris yang tepat yang berubah. `@Insert` sekarang mengembalikan `Long`, yaitu `id` baris yang baru dibuat.

Kalau datanya mungkin sudah ada, mungkin belum, tersedia `@Upsert`: menambah kalau belum ada, mengubah kalau sudah ada.

## Menghubungkan dua tabel

### Masalah dengan satu tabel

Sebelumnya, kategori ditulis sebagai teks di setiap baris:

| id | nama | kategori |
|---|---|---|
| 1 | Kopi susu | Makanan |
| 2 | Nasi goreng | Makanan |

Kalau "Makanan" ingin diganti menjadi "Makan & minum", semua baris harus diubah. Salah ketik juga lolos: "Makanan" dan "makanan" dianggap dua kategori.

Solusinya, kategori punya tabel sendiri, dan pengeluaran cukup menyimpan `id`-nya:

```mermaid
erDiagram
    KATEGORI ||--o{ PENGELUARAN : "dipakai oleh"
    KATEGORI {
        int id PK
        string nama
    }
    PENGELUARAN {
        int id PK
        string nama
        int jumlah
        int waktu
        string catatan
        int kategoriId FK
    }
```

Satu kategori bisa dipakai banyak pengeluaran. Hubungan ini disebut **satu ke banyak**, dan yang paling sering kamu temui.

### Entity kategori

```kotlin title="Kategori.kt"
@Entity(
    tableName = "kategori",
    indices = [Index(value = ["nama"], unique = true)]
)
data class Kategori(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String
)
```

**Index** seperti daftar istilah di akhir buku. Pencarian menjadi cepat karena database tidak perlu memeriksa semua baris. `unique = true` sekaligus menolak nama yang sama.

### Foreign key

```kotlin title="Pengeluaran.kt" hl_lines="3-11 19"
@Entity(
    tableName = "pengeluaran",
    foreignKeys = [
        ForeignKey(
            entity = Kategori::class,
            parentColumns = ["id"],
            childColumns = ["kategoriId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("kategoriId")]
)
data class Pengeluaran(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val jumlah: Long,
    val waktu: Long,
    @ColumnInfo(defaultValue = "") val catatan: String = "",
    val kategoriId: Int
)
```

**Foreign key** adalah kolom yang menunjuk ke baris di tabel lain. Database menjaga supaya kategorinya benar-benar ada. Kami mencoba menambah pengeluaran dengan `kategoriId = 99`, dan SQLite menolaknya dengan `SQLiteConstraintException`.

`onDelete` menentukan apa yang terjadi kalau kategorinya dihapus:

| Pilihan | Akibat |
|---|---|
| `RESTRICT` | Ditolak selama masih dipakai |
| `CASCADE` | Semua pengeluarannya ikut terhapus |
| `SET_NULL` | `kategoriId` menjadi `null` (kolomnya harus boleh `null`) |

Kita memilih `RESTRICT`, karena catatan uang tidak boleh hilang diam-diam. `CASCADE` cocok untuk data yang tidak berarti tanpa induknya, misalnya foto di dalam album.

## Membaca dua tabel

### @Relation

Layar membutuhkan pengeluaran **dan** nama kategorinya. Buat class yang menggabungkan keduanya:

```kotlin title="Pengeluaran.kt"
data class PengeluaranLengkap(
    @Embedded val pengeluaran: Pengeluaran,
    @Relation(parentColumns = ["kategoriId"], entityColumns = ["id"])
    val kategori: Kategori
)
```

- `@Embedded` memasukkan semua kolom `Pengeluaran`.
- `@Relation` meminta Room mencarikan `Kategori` yang `id`-nya sama dengan `kategoriId`.

`PengeluaranLengkap` bukan tabel, jadi tidak diberi `@Entity`.

Room menjalankan dua query: pertama pengeluaran, lalu kategorinya. Tambahkan `@Transaction` di fungsi `cari`, supaya data tidak sempat berubah di antara keduanya.

### JOIN

Untuk total setiap kategori, database bisa menggabungkan dan menghitung sekaligus:

```kotlin title="KategoriDao.kt"
@Query(
    """
    SELECT kategori.id, kategori.nama, COALESCE(SUM(pengeluaran.jumlah), 0) AS total
    FROM kategori
    LEFT JOIN pengeluaran ON pengeluaran.kategoriId = kategori.id
    GROUP BY kategori.id
    ORDER BY kategori.id
    """
)
fun denganTotal(): Flow<List<KategoriDenganTotal>>
```

`ON` menyebutkan cara mencocokkan baris. Ada dua jenis yang paling sering dipakai:

| Jenis | Yang tampil |
|---|---|
| `JOIN` | Hanya kategori yang punya pengeluaran |
| `LEFT JOIN` | Semua kategori, termasuk yang belum dipakai |

Kita memakai `LEFT JOIN`, supaya kategori yang belum dipakai tetap muncul sebagai pilihan dengan total Rp0.

Kapan memakai yang mana? `@Relation` untuk mengambil objek beserta pasangannya. `JOIN` untuk menghitung, atau untuk menyaring berdasarkan tabel lain.

## Migrasi

Bentuk tabelnya sekarang berbeda dari yang ada di HP pengguna. Kalau `version` dinaikkan tanpa petunjuk, aplikasi berhenti saat dibuka. Ini pesan yang kami dapat:

```text
java.lang.IllegalStateException: A migration from 1 to 3 was required but not found.
```

**Migrasi** adalah petunjuk mengubah database dari satu versi ke versi berikutnya. Kita membuat dua:

| Versi | Perubahan | Cara |
|---|---|---|
| 1 → 2 | Tambah kolom `catatan` | Otomatis |
| 2 → 3 | Kategori pindah ke tabel sendiri | Ditulis sendiri |

!!! danger "Hindari fallbackToDestructiveMigration"
    Banyak tutorial menyarankan `fallbackToDestructiveMigration()` untuk menghilangkan kesalahan di atas. Caranya adalah **menghapus semua data pengguna**. Pakai hanya selama belajar.

### Versi 2: migrasi otomatis

Untuk perubahan sederhana, Room bisa membuat migrasinya sendiri dengan membandingkan `1.json` dan `2.json`:

```kotlin title="DompetDatabase.kt (versi 2)"
@Database(
    entities = [Pengeluaran::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
```

Tambahkan hanya kolom `catatan` ke `Pengeluaran`. Nilai awalnya wajib ditulis, karena baris lama harus diisi sesuatu:

```kotlin
@ColumnInfo(defaultValue = "") val catatan: String = ""
```

`defaultValue` dipakai database untuk baris lama, sedangkan `= ""` dipakai Kotlin saat membuat objek baru.

**Build proyeknya sekarang**, sebelum lanjut ke versi 3. Hanya dengan begitu file `2.json` tercipta.

### Versi 3: migrasi manual

Memindahkan teks ke tabel lain terlalu rumit untuk ditebak Room. SQLite juga tidak bisa menambahkan foreign key ke tabel yang sudah ada. Jadi, kita membuat tabel baru, menyalin isinya, lalu mengganti yang lama:

```mermaid
flowchart LR
    A[Buat tabel kategori] --> B[Isi dari data lama]
    B --> C[Buat pengeluaran_baru]
    C --> D[Salin semua baris]
    D --> E[Hapus tabel lama]
    E --> F[Ganti nama]
```

Bagian terpentingnya adalah menyalin:

```kotlin title="DompetDatabase.kt"
object Migrasi2Ke3 : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // tabel kategori dan pengeluaran_baru dibuat lebih dulu
        connection.execSQL(
            """
            INSERT INTO pengeluaran_baru (id, nama, jumlah, waktu, catatan, kategoriId)
            SELECT p.id, p.nama, p.jumlah, p.waktu, p.catatan, k.id
            FROM pengeluaran AS p
            JOIN kategori AS k ON k.nama = p.kategori
            """
        )
        connection.execSQL("DROP TABLE pengeluaran")
        connection.execSQL("ALTER TABLE pengeluaran_baru RENAME TO pengeluaran")
    }
}
```

`JOIN` menukar nama kategori dengan `id`-nya. `p` dan `k` adalah nama pendek untuk kedua tabel.

Sebelum itu, tabel `kategori` diisi dari data lama:

```sql
INSERT OR IGNORE INTO kategori (nama) SELECT DISTINCT kategori FROM pengeluaran
```

`DISTINCT` membuang nama yang berulang, dan `OR IGNORE` melewati nama yang sudah ada. Tanpa langkah ini, pengeluaran yang kategorinya tidak ada di tabel baru tidak ikut tersalin, dan datanya **hilang tanpa pesan kesalahan**.

!!! tip "Dari mana SQL CREATE TABLE-nya?"
    Hasil migrasi harus sama persis dengan yang diharapkan Room: nama kolom, tipe, `NOT NULL`, index, dan foreign key. Naikkan `version`, build, lalu contek `createSql` di `3.json`.

### Kategori awal

Pengguna baru tidak menjalankan migrasi. Database-nya langsung dibuat dalam bentuk versi 3, dengan tabel kategori yang kosong. Isi lewat `Callback`:

```kotlin title="DompetDatabase.kt"
object IsiKategoriAwal : RoomDatabase.Callback() {
    override suspend fun onCreate(connection: SQLiteConnection) {
        tambahKategoriAwal(connection)
    }
}
```

`onCreate` hanya dijalankan sekali, saat database pertama kali dibuat. Pasang keduanya:

```kotlin title="AplikasiDompet.kt" hl_lines="3 4"
Room.databaseBuilder<DompetDatabase>(this, "dompet.db")
    .setDriver(AndroidSQLiteDriver())
    .addMigrations(Migrasi2Ke3)
    .addCallback(IsiKategoriAwal)
    .build()
```

Migrasi otomatis tidak perlu didaftarkan di sini. Pengguna versi 1 menjalankan keduanya berurutan: 1 → 2, lalu 2 → 3.

## Menyaring di ViewModel

Daftar bergantung pada dua hal: kata pencarian dan kategori yang dipilih. Setiap kali salah satunya berubah, query harus diganti:

```kotlin title="DompetViewModel.kt"
val daftar: StateFlow<List<PengeluaranLengkap>?> =
    combine(snapshotFlow { kata.trim() }, _kategoriTerpilih) { kata, kategoriId ->
        kata to kategoriId
    }
        .flatMapLatest { (kata, kategoriId) -> pengeluaranDao.cari(kata, kategoriId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
```

- `snapshotFlow` mengubah state Compose menjadi `Flow`. Isi kolom teks tetap disimpan dengan [`mutableStateOf`](../compose/state-dan-viewmodel.md), supaya huruf tidak hilang saat mengetik cepat.
- `combine` menghasilkan nilai baru setiap kali salah satu sumbernya berubah.
- `flatMapLatest` menghentikan query lama, lalu memulai yang baru.

Di layar, satu dialog dipakai untuk menambah dan mengubah. Bedanya hanya `awal`: `null` berarti data baru.

Kartu total, kolom pencarian, dan pilihan kategori ikut dimasukkan ke `LazyColumn` dengan `item { }`. Kalau tidak, ketiganya memenuhi layar saat HP mendatar, dan daftarnya tidak kebagian tempat.

Periksa hasilnya di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi):

![Preview semua pengeluaran dan preview yang disaring di Android Studio](../assets/images/data-lokal/studio-dompet-relasi.png)

Keyboard muncul di preview karena kolom teksnya dianggap sedang dipakai. Di HP, keyboard baru muncul setelah kolomnya diketuk.

## Mencoba di emulator

1. Pasang versi baru **tanpa** mencopot yang lama. Cukup tekan **Run**.
2. Semua pengeluaran lama masih ada, lengkap dengan kategorinya.
3. Ketuk sebuah baris, tambahkan catatan, lalu simpan.
4. Pilih **Makanan**, lalu cari `GORENG`. Hanya Nasi goreng yang tampil.

Kami mengisi tiga pengeluaran di aplikasi versi 1, lalu memasang versi 3 di atasnya. Ini isi database sesudahnya:

```text
id     nama      jumlah      waktu      catatan  kategoriId
--  -----------  ------  -------------  -------  ----------
 1  Kopi susu     15000  1798339174330                    1
 2  Nasi goreng   18000  1798339188967                    1
 3  Bensin        30000  1798339203060                    2
```

## Menguji migrasi

Kesalahan migrasi baru terasa oleh pengguna lama, sedangkan kamu yang memasang dari awal tidak melihatnya. Karena itu, migrasi perlu test. Room menyediakan `MigrationTestHelper`:

```kotlin title="app/build.gradle.kts"
androidTestImplementation(libs.androidx.room.testing)
debugImplementation(platform(libs.kotlinx.serialization.bom))
```

Baris kedua menyamakan versi library `kotlinx-serialization`. Tanpa itu, test kami gagal dengan `AbstractMethodError`, karena versi yang terbawa dari aplikasi lebih lama daripada yang dibutuhkan alat ini.

```kotlin title="MigrasiTest.kt"
@Test
fun dataVersi1SampaiKeVersi3() = runBlocking {
    alat.createDatabase(1).apply {
        execSQL("INSERT INTO pengeluaran VALUES (4, 'Kopi susu', 15000, 'Makanan', 100)")
        execSQL("INSERT INTO pengeluaran VALUES (7, 'Kado', 50000, 'Hadiah', 200)")
        close()
    }

    val baru = alat.runMigrationsAndValidate(3, listOf(Migrasi2Ke3))
    // periksa isinya
}
```

`createDatabase(1)` membuat database lama berdasarkan `1.json`. `runMigrationsAndValidate` menjalankan migrasi, lalu mencocokkan hasilnya dengan `3.json`. "Hadiah" sengaja dipilih karena tidak ada di kategori awal.

Test DAO juga memeriksa pencarian, perubahan data, dan aturan tabel. Keenam test-nya lolos di emulator.

## Masalah yang sering muncul

??? question "Schema '2.json' required for migration was not found"
    Versi 2 belum pernah di-build. Kembalikan kodenya ke versi 2, build, lalu lanjutkan ke versi 3.

??? question "Migration didn't properly handle: pengeluaran"
    Hasil migrasi berbeda dari Entity. Bandingkan bagian **Expected** dan **Found** di pesannya. Yang sering terlewat adalah `NOT NULL`, `DEFAULT`, dan index.

??? question "A migration should never occur while creating a new database"
    Database dari test sebelumnya masih ada di HP. Hapus dengan `deleteDatabase` di fungsi `@Before`, seperti di `MigrasiTest.kt`.

??? question "FOREIGN KEY constraint failed"
    `kategoriId` menunjuk ke kategori yang tidak ada, atau kategori yang dihapus masih dipakai.

??? question "UNIQUE constraint failed: kategori.nama"
    Nama kategori itu sudah ada. Kalau boleh diabaikan, pakai `@Insert(onConflict = OnConflictStrategy.IGNORE)`.

??? question "Mencari tanda % menampilkan semuanya"
    Di `LIKE`, `%` dan `_` punya arti khusus. Untuk pencarian nama, ini jarang menjadi masalah.

??? question "Apakah 1.json boleh dihapus setelah semua pengguna memperbarui?"
    Sebaiknya jangan. Kamu tidak pernah tahu siapa yang masih memakai versi lama, dan ukurannya kecil.

## Latihan

1. Buat fungsi untuk menambah kategori baru. Kalau namanya sudah ada, abaikan.
2. Tampilkan total pengeluaran hari ini.

??? success "Jawaban nomor 1"
    ```kotlin title="KategoriDao.kt"
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun tambah(kategori: Kategori): Long
    ```

    ```kotlin title="DompetViewModel.kt"
    fun tambahKategori(nama: String) {
        viewModelScope.launch { kategoriDao.tambah(Kategori(nama = nama.trim())) }
    }
    ```

    Ubah parameter `kategoriDao` di ViewModel menjadi `private val`. Panggil fungsinya dari tombol atau dialog. Kategori barunya langsung muncul di semua pilihan, karena `denganTotal()` menghasilkan `Flow`.

    Dengan `IGNORE`, test yang mengharapkan nama ganda ditolak perlu disesuaikan.

??? success "Jawaban nomor 2"
    ```kotlin title="PengeluaranDao.kt"
    @Query("SELECT COALESCE(SUM(jumlah), 0) FROM pengeluaran WHERE waktu >= :sejak")
    fun totalSejak(sejak: Long): Flow<Long>
    ```

    ```kotlin title="DompetViewModel.kt"
    val totalHariIni: StateFlow<Long> = pengeluaranDao.totalSejak(awalHariIni())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private fun awalHariIni(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    ```

    Awal hari dihitung sekali saat ViewModel dibuat. Kalau aplikasi dibiarkan terbuka melewati tengah malam, angkanya masih memakai hari kemarin.

## Ringkasan

- Pakai `:parameter` di `@Query`, jangan menyambung teks sendiri.
- Data yang berulang lebih baik dipindahkan ke tabel lain dan dihubungkan dengan foreign key.
- `@Relation` mengambil objek beserta pasangannya, sedangkan `JOIN` cocok untuk menghitung.
- Setiap perubahan bentuk tabel membutuhkan versi baru dan migrasi.
- Uji migrasi dengan data lama, bukan hanya dengan pemasangan baru.

Berikutnya, kita merapikan pembagian tugas antara database, ViewModel, dan layar dengan [**Repository**](repository-dan-viewmodel.md). Daftar topiknya ada di [halaman Bab 5](index.md).

## Kode lengkap

Klik nama file untuk melihat isinya. `MainActivity.kt`, `AndroidManifest.xml`, `build.gradle.kts` paling luar, tema, dan ikonnya sama seperti di [artikel sebelumnya](sqlite-dan-room.md#kode-lengkap).

??? example "Kategori.kt"
    ```kotlin title="Kategori.kt"
    --8<-- "dompet-harian-relasi/app/src/main/java/id/belajarandroid/dompet/Kategori.kt"
    ```

??? example "Pengeluaran.kt"
    ```kotlin title="Pengeluaran.kt"
    --8<-- "dompet-harian-relasi/app/src/main/java/id/belajarandroid/dompet/Pengeluaran.kt"
    ```

??? example "KategoriDao.kt"
    ```kotlin title="KategoriDao.kt"
    --8<-- "dompet-harian-relasi/app/src/main/java/id/belajarandroid/dompet/KategoriDao.kt"
    ```

??? example "PengeluaranDao.kt"
    ```kotlin title="PengeluaranDao.kt"
    --8<-- "dompet-harian-relasi/app/src/main/java/id/belajarandroid/dompet/PengeluaranDao.kt"
    ```

??? example "DompetDatabase.kt"
    ```kotlin title="DompetDatabase.kt"
    --8<-- "dompet-harian-relasi/app/src/main/java/id/belajarandroid/dompet/DompetDatabase.kt"
    ```

??? example "AplikasiDompet.kt"
    ```kotlin title="AplikasiDompet.kt"
    --8<-- "dompet-harian-relasi/app/src/main/java/id/belajarandroid/dompet/AplikasiDompet.kt"
    ```

??? example "DompetViewModel.kt"
    ```kotlin title="DompetViewModel.kt"
    --8<-- "dompet-harian-relasi/app/src/main/java/id/belajarandroid/dompet/DompetViewModel.kt"
    ```

??? example "LayarDompet.kt"
    ```kotlin title="LayarDompet.kt"
    --8<-- "dompet-harian-relasi/app/src/main/java/id/belajarandroid/dompet/LayarDompet.kt"
    ```

??? example "DialogPengeluaran.kt"
    ```kotlin title="DialogPengeluaran.kt"
    --8<-- "dompet-harian-relasi/app/src/main/java/id/belajarandroid/dompet/DialogPengeluaran.kt"
    ```

??? example "PengeluaranDaoTest.kt"
    ```kotlin title="PengeluaranDaoTest.kt"
    --8<-- "dompet-harian-relasi/app/src/androidTest/java/id/belajarandroid/dompet/PengeluaranDaoTest.kt"
    ```

??? example "MigrasiTest.kt"
    ```kotlin title="MigrasiTest.kt"
    --8<-- "dompet-harian-relasi/app/src/androidTest/java/id/belajarandroid/dompet/MigrasiTest.kt"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "dompet-harian-relasi/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "dompet-harian-relasi/gradle/libs.versions.toml"
    ```

## Referensi

- [Menyimpan data dengan Room](https://developer.android.com/training/data-storage/room)
- [Hubungan antar-objek di Room](https://developer.android.com/training/data-storage/room/relationships)
- [Migrasi database Room](https://developer.android.com/training/data-storage/room/migrating-db-versions)
- [Foreign key di SQLite](https://www.sqlite.org/foreignkeys.html)
