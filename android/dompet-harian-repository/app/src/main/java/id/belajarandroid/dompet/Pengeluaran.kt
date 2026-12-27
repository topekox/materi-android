package id.belajarandroid.dompet

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

/** Satu pengeluaran lengkap dengan kategorinya. */
data class PengeluaranLengkap(
    @Embedded val pengeluaran: Pengeluaran,
    @Relation(parentColumns = ["kategoriId"], entityColumns = ["id"])
    val kategori: Kategori
)

private val indonesia = Locale.forLanguageTag("id-ID")

fun rupiah(jumlah: Long): String = "Rp" + NumberFormat.getIntegerInstance(indonesia).format(jumlah)

fun tulisWaktu(waktu: Long): String =
    SimpleDateFormat("d MMM, HH.mm", indonesia).format(Date(waktu))
