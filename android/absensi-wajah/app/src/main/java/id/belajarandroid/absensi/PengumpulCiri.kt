package id.belajarandroid.absensi

/** Mengumpulkan ciri dari beberapa gambar, semuanya harus dari wajah yang sama. */
class PengumpulCiri(private val jumlah: Int) {
    private val terkumpul = mutableListOf<FloatArray>()
    private var idWajah: Int? = null

    /** Menghasilkan rata-ratanya setelah cukup, dan null kalau belum. */
    fun tambah(idBaru: Int?, ciri: FloatArray): FloatArray? {
        if (idBaru != idWajah) terkumpul.clear()
        idWajah = idBaru
        terkumpul += ciri
        return if (terkumpul.size == jumlah) rataRata(terkumpul) else null
    }
}
