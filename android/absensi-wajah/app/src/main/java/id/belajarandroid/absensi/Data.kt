package id.belajarandroid.absensi

import androidx.annotation.Keep
import androidx.room3.AutoMigration
import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

/** Karyawan yang dihapus hanya disembunyikan, supaya riwayatnya tetap ada. */
@Entity(tableName = "karyawan")
data class Karyawan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val aktif: Boolean = true
)

/** Satu orang hanya punya satu baris untuk satu tanggal. */
@Entity(
    tableName = "absen",
    foreignKeys = [
        ForeignKey(entity = Karyawan::class, parentColumns = ["id"], childColumns = ["idKaryawan"])
    ],
    indices = [Index(value = ["idKaryawan", "tanggal"], unique = true), Index("tanggal")]
)
data class Absen(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val idKaryawan: Long,
    val tanggal: String,
    val masuk: Long,
    val pulang: Long? = null,
    // Absen dari versi 1 semuanya dilakukan dengan memilih nama.
    @ColumnInfo(defaultValue = "NAMA") val caraMasuk: Cara = Cara.NAMA,
    val caraPulang: Cara? = null
)

/** Deretan angka wajah yang sudah dienkripsi, dan kapan orangnya menyetujui. */
@Entity(
    tableName = "wajah",
    foreignKeys = [
        ForeignKey(entity = Karyawan::class, parentColumns = ["id"], childColumns = ["idKaryawan"])
    ]
)
class DataWajah(
    @PrimaryKey val idKaryawan: Long,
    val sandi: ByteArray,
    val disetujui: Long
)

/** Navigation mencari enum ini lewat namanya, jadi namanya tidak boleh dipendekkan di versi rilis. */
@Keep
enum class Jenis(val label: String) { MASUK("Masuk"), PULANG("Pulang") }

enum class Cara(val label: String) { NAMA("pilih nama"), WAJAH("wajah") }

data class Kehadiran(
    @Embedded val karyawan: Karyawan,
    val masuk: Long?,
    val pulang: Long?,
    val caraMasuk: Cara? = null,
    val caraPulang: Cara? = null,
    val adaWajah: Boolean = false
) {
    /** null berarti absen hari itu sudah lengkap. */
    val berikutnya: Jenis?
        get() = when {
            masuk == null -> Jenis.MASUK
            pulang == null -> Jenis.PULANG
            else -> null
        }
}

@Dao
interface AbsensiDao {
    @Query(
        """
        SELECT karyawan.*, absen.masuk, absen.pulang, absen.caraMasuk, absen.caraPulang,
            EXISTS (SELECT 1 FROM wajah WHERE wajah.idKaryawan = karyawan.id) AS adaWajah
        FROM karyawan
        LEFT JOIN absen ON absen.idKaryawan = karyawan.id AND absen.tanggal = :tanggal
        WHERE karyawan.aktif ORDER BY karyawan.nama COLLATE NOCASE
        """
    )
    fun hariIni(tanggal: String): Flow<List<Kehadiran>>

    @Query(
        """
        SELECT karyawan.*, absen.masuk, absen.pulang, absen.caraMasuk, absen.caraPulang,
            EXISTS (SELECT 1 FROM wajah WHERE wajah.idKaryawan = karyawan.id) AS adaWajah
        FROM absen
        JOIN karyawan ON karyawan.id = absen.idKaryawan
        WHERE absen.tanggal = :tanggal ORDER BY absen.masuk
        """
    )
    fun riwayat(tanggal: String): Flow<List<Kehadiran>>

    @Query("SELECT * FROM karyawan WHERE id = :id")
    suspend fun karyawan(id: Long): Karyawan?

    @Insert
    suspend fun tambah(karyawan: Karyawan)

    @Query("UPDATE karyawan SET nama = :nama WHERE id = :id")
    suspend fun ubahNama(id: Long, nama: String)

    @Query("UPDATE karyawan SET aktif = 0 WHERE id = :id")
    suspend fun sembunyikan(id: Long)

    /** Riwayatnya tetap ada, tetapi data wajahnya tidak dibutuhkan lagi. */
    @Transaction
    suspend fun hapusKaryawan(id: Long) {
        hapusWajah(id)
        sembunyikan(id)
    }

    @Upsert
    suspend fun simpanWajah(wajah: DataWajah)

    @Query("SELECT * FROM wajah")
    suspend fun semuaWajah(): List<DataWajah>

    @Query("DELETE FROM wajah WHERE idKaryawan = :id")
    suspend fun hapusWajah(id: Long)

    @Query("SELECT * FROM absen WHERE idKaryawan = :id AND tanggal = :tanggal")
    suspend fun absen(id: Long, tanggal: String): Absen?

    @Insert
    suspend fun tambah(absen: Absen)

    @Query("UPDATE absen SET pulang = :waktu, caraPulang = :cara WHERE id = :id")
    suspend fun isiPulang(id: Long, waktu: Long, cara: Cara)

    /** Menghasilkan false kalau sudah tercatat, atau pulang sebelum masuk. */
    @Transaction
    suspend fun catat(id: Long, jenis: Jenis, tanggal: String, waktu: Long, cara: Cara): Boolean {
        val lama = absen(id, tanggal)
        when (jenis) {
            Jenis.MASUK -> {
                if (lama != null) return false
                tambah(Absen(idKaryawan = id, tanggal = tanggal, masuk = waktu, caraMasuk = cara))
            }
            Jenis.PULANG -> {
                if (lama == null || lama.pulang != null) return false
                isiPulang(lama.id, waktu, cara)
            }
        }
        return true
    }
}

@Database(
    entities = [Karyawan::class, Absen::class, DataWajah::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
abstract class AbsensiDatabase : RoomDatabase() {
    abstract fun dao(): AbsensiDao
}
