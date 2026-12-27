package id.belajarandroid.catatan

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "catatan")
data class Catatan(
    /** Dibuat aplikasi, bukan database, supaya sudah diketahui sebelum disimpan. */
    @PrimaryKey val id: String,
    val judul: String,
    val isi: String,
    val diubah: Long,
    val disematkan: Boolean = false
) {
    val kosong: Boolean get() = judul.isBlank() && isi.isBlank()
}

fun tanggal(waktu: Long): String =
    SimpleDateFormat("d MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID")).format(Date(waktu))
