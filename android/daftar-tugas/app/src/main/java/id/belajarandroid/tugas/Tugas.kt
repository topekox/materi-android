package id.belajarandroid.tugas

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "tugas")
data class Tugas(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val judul: String,
    val catatan: String = "",
    /** Waktu mengingatkan, atau null kalau tidak perlu diingatkan. */
    val tenggat: Long? = null,
    val selesai: Boolean = false,
    /** true kalau notifikasinya sudah pernah tampil untuk tenggat ini. */
    val diingatkan: Boolean = false
) {
    val perluDiingatkan: Boolean get() = tenggat != null && !selesai && !diingatkan
}
