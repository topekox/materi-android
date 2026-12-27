package id.belajarandroid.dompet

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "kategori",
    indices = [Index(value = ["nama"], unique = true)]
)
data class Kategori(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String
)

/** Kategori yang sudah ada saat aplikasi pertama kali dipasang. */
val kategoriAwal = listOf("Makanan", "Transportasi", "Belanja", "Lainnya")

/** Hasil gabungan dua tabel, bukan tabel tersendiri. */
data class KategoriDenganTotal(
    val id: Int,
    val nama: String,
    val total: Long
)
