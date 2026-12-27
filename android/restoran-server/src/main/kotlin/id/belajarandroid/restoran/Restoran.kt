package id.belajarandroid.restoran

import java.util.UUID

class DataSalah(pesan: String) : Exception(pesan)
class TidakDitemukan(pesan: String) : Exception(pesan)
class TidakBerhak(pesan: String) : Exception(pesan)
class Bentrok(pesan: String) : Exception(pesan)

/** Aturan restoran. Tidak tahu apa-apa tentang HTTP, jadi mudah diuji. */
class Restoran(
    menuAwal: List<Menu>,
    private val sekarang: () -> Long = System::currentTimeMillis
) {
    private val menu = menuAwal.associateBy { it.id }.toMutableMap()
    private val pesanan = linkedMapOf<String, Pesanan>()
    private val permintaan = mutableMapOf<String, String>()

    @Synchronized
    fun semuaMenu(): List<Menu> = menu.values.toList()

    @Synchronized
    fun ubahMenu(id: Int, tersedia: Boolean): Menu {
        val lama = menu[id] ?: throw TidakDitemukan("Menu tidak ditemukan")
        return lama.copy(tersedia = tersedia).also { menu[id] = it }
    }

    @Synchronized
    fun pesan(baru: PesananBaru): Pesanan {
        // Permintaan yang sama dikirim ulang: berikan pesanan yang sudah ada.
        permintaan[baru.idPermintaan]?.let { return satu(it) }

        if (baru.idPermintaan.length !in 8..64) throw DataSalah("idPermintaan tidak sah")
        if (baru.meja !in 1..JUMLAH_MEJA) throw DataSalah("Nomor meja harus 1 sampai $JUMLAH_MEJA")
        if (baru.item.size !in 1..30) throw DataSalah("Pesanan harus berisi 1 sampai 30 baris")

        val item = baru.item.map { itemPesanan(it) }
        val hasil = Pesanan(
            id = UUID.randomUUID().toString(),
            nomor = pesanan.size + 1,
            meja = baru.meja,
            item = item,
            total = item.sumOf { it.harga * it.jumlah },
            status = Status.BARU,
            dibuat = sekarang()
        )
        pesanan[hasil.id] = hasil
        permintaan[baru.idPermintaan] = hasil.id
        return hasil
    }

    private fun itemPesanan(baru: ItemBaru): ItemPesanan {
        val pilihan = menu[baru.menuId] ?: throw DataSalah("Menu ${baru.menuId} tidak ada")
        if (!pilihan.tersedia) throw Bentrok("${pilihan.nama} sudah habis")
        if (baru.jumlah !in 1..20) throw DataSalah("Jumlah ${pilihan.nama} harus 1 sampai 20")
        if (baru.catatan.length > 100) throw DataSalah("Catatan paling panjang 100 huruf")
        return ItemPesanan(pilihan.id, pilihan.nama, pilihan.harga, baru.jumlah, baru.catatan.trim())
    }

    @Synchronized
    fun satu(id: String): Pesanan = pesanan[id] ?: throw TidakDitemukan("Pesanan tidak ditemukan")

    /** Urut dari yang paling lama, karena itu yang harus dikerjakan lebih dulu. */
    @Synchronized
    fun denganStatus(status: Set<Status>): List<Pesanan> =
        pesanan.values.filter { it.status in status }

    @Synchronized
    fun batalkan(id: String): Pesanan {
        val lama = satu(id)
        if (lama.status == Status.DIBATALKAN) return lama
        if (lama.status != Status.BARU) throw Bentrok("Pesanan sudah dimasak, tidak bisa dibatalkan")
        return simpan(lama.copy(status = Status.DIBATALKAN))
    }

    @Synchronized
    fun ubahStatus(id: String, tujuan: Status, peran: Peran): Pesanan {
        val (asal, petugas) = LANGKAH[tujuan] ?: throw DataSalah("Status $tujuan tidak bisa dipilih")
        if (peran != petugas) throw TidakBerhak("Hanya $petugas yang boleh mengubah ke $tujuan")

        val lama = satu(id)
        if (lama.status == tujuan) return lama
        if (lama.status != asal) throw Bentrok("Pesanan berstatus ${lama.status}, bukan $asal")
        return simpan(lama.copy(status = tujuan))
    }

    @Synchronized
    fun bayar(pembayaran: Pembayaran): Struk {
        val dibayar = pembayaran.idPesanan.distinct().map { satu(it) }
        if (dibayar.isEmpty()) throw DataSalah("Tidak ada pesanan yang dibayar")
        if (dibayar.any { it.meja != pembayaran.meja }) throw DataSalah("Ada pesanan dari meja lain")
        if (dibayar.any { it.status != Status.DIHIDANGKAN }) {
            throw Bentrok("Ada pesanan yang belum dihidangkan atau sudah lunas")
        }

        val total = dibayar.sumOf { it.total }
        if (pembayaran.uang < total) throw DataSalah("Uang kurang ${total - pembayaran.uang}")
        dibayar.forEach { simpan(it.copy(status = Status.LUNAS)) }
        return Struk(pembayaran.meja, total, pembayaran.uang, pembayaran.uang - total)
    }

    private fun simpan(baru: Pesanan): Pesanan = baru.also { pesanan[it.id] = it }

    companion object {
        const val JUMLAH_MEJA = 20

        // Status tujuan, status sebelumnya, dan siapa yang boleh mengubahnya.
        private val LANGKAH = mapOf(
            Status.DIMASAK to (Status.BARU to Peran.DAPUR),
            Status.SIAP to (Status.DIMASAK to Peran.DAPUR),
            Status.DIHIDANGKAN to (Status.SIAP to Peran.KASIR)
        )
    }
}
