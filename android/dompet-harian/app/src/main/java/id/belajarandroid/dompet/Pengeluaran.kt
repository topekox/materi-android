package id.belajarandroid.dompet

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Satu objek Pengeluaran menjadi satu baris di tabel "pengeluaran". */
@Entity(tableName = "pengeluaran")
data class Pengeluaran(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val jumlah: Long,
    val kategori: String,
    val waktu: Long
)

val daftarKategori = listOf("Makanan", "Transportasi", "Belanja", "Lainnya")

private val indonesia = Locale.forLanguageTag("id-ID")

fun rupiah(jumlah: Long): String = "Rp" + NumberFormat.getIntegerInstance(indonesia).format(jumlah)

fun tulisWaktu(waktu: Long): String =
    SimpleDateFormat("d MMM, HH.mm", indonesia).format(Date(waktu))
