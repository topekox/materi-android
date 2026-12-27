package id.belajarandroid.album

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** Yang disimpan di database hanya keterangannya. Gambarnya ada di file terpisah. */
@Entity(tableName = "foto")
data class Foto(
    /** Sama dengan nama filenya, tanpa .jpg. */
    @PrimaryKey val id: String,
    val keterangan: String = "",
    val ditambahkan: Long,
    val favorit: Boolean = false
) {
    /** Dibacakan oleh TalkBack. */
    val deskripsi: String get() = keterangan.ifBlank { "Foto tanpa keterangan" }
}
