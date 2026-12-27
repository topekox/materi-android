package id.belajarandroid.restoran

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.text.NumberFormat
import java.util.Locale
import kotlinx.serialization.Serializable

// Bentuknya sama dengan jawaban server, dan sekaligus menjadi tabel Room.
@Serializable
@Entity(tableName = "menu")
data class Menu(
    @PrimaryKey val id: Int,
    val nama: String,
    val deskripsi: String,
    val kategori: String,
    val harga: Long,
    val gambar: String,
    val tersedia: Boolean
)

enum class Status(val label: String) {
    BARU("Menunggu dapur"),
    DIMASAK("Sedang dimasak"),
    SIAP("Siap diantar"),
    DIHIDANGKAN("Sudah dihidangkan"),
    LUNAS("Lunas"),
    DIBATALKAN("Dibatalkan");

    val selesai: Boolean get() = this == LUNAS || this == DIBATALKAN
}

@Serializable
@Entity(tableName = "pesanan")
data class Pesanan(
    @PrimaryKey val id: String,
    val nomor: Int,
    val meja: Int,
    val item: List<ItemPesanan>,
    val total: Long,
    val status: Status,
    val dibuat: Long
)

@Serializable
data class ItemPesanan(
    val menuId: Int,
    val nama: String,
    val harga: Long,
    val jumlah: Int,
    val catatan: String
)

@Serializable
data class PesananBaru(val idPermintaan: String, val meja: Int, val item: List<ItemBaru>)

@Serializable
data class ItemBaru(val menuId: Int, val jumlah: Int, val catatan: String)

@Serializable
data class Galat(val pesan: String)

@Entity(tableName = "keranjang")
data class ItemKeranjang(
    @PrimaryKey val menuId: Int,
    val jumlah: Int,
    val catatan: String = ""
)

/** Pesanan yang sedang dikirim. Selama baris ini ada, keranjang dikunci. */
@Entity(tableName = "pengiriman")
data class Pengiriman(
    val idPermintaan: String,
    val meja: Int,
    @PrimaryKey val id: Int = 1
)

/** Satu baris keranjang, lengkap dengan data menunya. */
data class IsiKeranjang(val menu: Menu, val jumlah: Int, val catatan: String) {
    val subtotal: Long get() = menu.harga * jumlah
}

const val JUMLAH_MEJA = 20
const val JUMLAH_MAKSIMAL = 20

fun saring(menu: List<Menu>, kategori: String?, kata: String): List<Menu> = menu.filter {
    (kategori == null || it.kategori == kategori) && it.nama.contains(kata.trim(), ignoreCase = true)
}

private val indonesia = Locale.forLanguageTag("id-ID")

fun rupiah(jumlah: Long): String = "Rp" + NumberFormat.getIntegerInstance(indonesia).format(jumlah)
