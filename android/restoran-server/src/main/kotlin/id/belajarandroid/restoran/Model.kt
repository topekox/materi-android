package id.belajarandroid.restoran

import kotlinx.serialization.Serializable

@Serializable
data class Menu(
    val id: Int,
    val nama: String,
    val deskripsi: String,
    val kategori: String,
    val harga: Long,
    val gambar: String,
    val tersedia: Boolean = true
)

enum class Status { BARU, DIMASAK, SIAP, DIHIDANGKAN, LUNAS, DIBATALKAN }

enum class Peran { DAPUR, KASIR }

// Yang dikirim pembeli. Tidak ada harga di sini: server yang menghitungnya.
@Serializable
data class PesananBaru(
    val idPermintaan: String,
    val meja: Int,
    val item: List<ItemBaru>
)

@Serializable
data class ItemBaru(val menuId: Int, val jumlah: Int, val catatan: String = "")

@Serializable
data class Pesanan(
    val id: String,
    val nomor: Int,
    val meja: Int,
    val item: List<ItemPesanan>,
    val total: Long,
    val status: Status,
    val dibuat: Long
)

// Nama dan harga disalin, supaya pesanan lama tidak berubah saat harga menu naik.
@Serializable
data class ItemPesanan(
    val menuId: Int,
    val nama: String,
    val harga: Long,
    val jumlah: Int,
    val catatan: String
)

@Serializable
data class UbahStatus(val status: Status)

@Serializable
data class UbahMenu(val tersedia: Boolean)

@Serializable
data class Pembayaran(val meja: Int, val idPesanan: List<String>, val uang: Long)

@Serializable
data class Struk(val meja: Int, val total: Long, val uang: Long, val kembalian: Long)

@Serializable
data class Masuk(val pin: String)

@Serializable
data class HasilMasuk(val token: String, val peran: Peran)

@Serializable
data class Galat(val pesan: String)
