package id.belajarandroid.absensi

import kotlin.math.abs

/** Satu wajah di satu gambar. Ukuran dan letaknya dihitung terhadap gambar, dari 0 sampai 1. */
data class Wajah(
    val id: Int?,
    val lebar: Float,
    val tengahX: Float,
    val tengahY: Float,
    val menoleh: Float,
    val miring: Float,
    val mataTerbuka: Float?,
    val titik: List<Titik>? = null
)

/** Satu titik di gambar, dalam piksel. */
data class Titik(val x: Float, val y: Float)

enum class Petunjuk(val teks: String) {
    CARI("Hadapkan wajahmu ke kamera"),
    SATU_ORANG("Hanya boleh satu orang"),
    MENDEKAT("Mendekat sedikit"),
    KE_TENGAH("Geser wajah ke dalam bingkai"),
    HADAP_DEPAN("Hadap lurus ke depan"),
    BUKA_MATA("Buka matamu"),
    BERKEDIP("Sekarang berkedip"),
    TAHAN("Tahan sebentar"),
    SELESAI("Berhasil")
}

/** Menunggu urutan mata terbuka, tertutup, lalu terbuka lagi dari wajah yang sama. */
class PemeriksaKedip {
    private enum class Langkah { AWAL, TERBUKA, TERTUTUP, SELESAI }

    private var langkah = Langkah.AWAL
    private var idWajah: Int? = null
    private var tertutupSejak = 0L

    fun periksa(semua: List<Wajah>, waktu: Long): Petunjuk {
        if (langkah == Langkah.SELESAI) return Petunjuk.SELESAI

        val masalah = masalahPosisi(semua)
        if (masalah != null) return ulang(masalah)

        val wajah = semua.single()
        if (wajah.id != idWajah) ulang(Petunjuk.CARI)
        idWajah = wajah.id
        val mata = wajah.mataTerbuka ?: return ulang(Petunjuk.HADAP_DEPAN)

        when (langkah) {
            Langkah.AWAL -> if (mata > TERBUKA) langkah = Langkah.TERBUKA
            Langkah.TERBUKA -> if (mata < TERTUTUP) {
                langkah = Langkah.TERTUTUP
                tertutupSejak = waktu
            }
            Langkah.TERTUTUP -> when {
                // Terlalu lama terpejam bukan kedipan.
                waktu - tertutupSejak > KEDIP_TERLAMA -> langkah = Langkah.AWAL
                mata > TERBUKA -> langkah = Langkah.SELESAI
            }
            Langkah.SELESAI -> Unit
        }
        return when (langkah) {
            Langkah.AWAL -> Petunjuk.BUKA_MATA
            Langkah.TERBUKA, Langkah.TERTUTUP -> Petunjuk.BERKEDIP
            Langkah.SELESAI -> Petunjuk.SELESAI
        }
    }

    private fun ulang(petunjuk: Petunjuk): Petunjuk {
        langkah = Langkah.AWAL
        return petunjuk
    }

    private companion object {
        const val TERBUKA = 0.7f
        const val TERTUTUP = 0.3f
        const val KEDIP_TERLAMA = 1_500L
    }
}

private const val LEBAR_TERKECIL = 0.25f
private const val GESER_TERJAUH = 0.2f
private const val SUDUT_TERBESAR = 15f

/** null berarti posisi wajahnya sudah benar. */
fun masalahPosisi(semua: List<Wajah>): Petunjuk? {
    if (semua.isEmpty()) return Petunjuk.CARI
    if (semua.size > 1) return Petunjuk.SATU_ORANG

    val wajah = semua.single()
    return when {
        wajah.lebar < LEBAR_TERKECIL -> Petunjuk.MENDEKAT
        abs(wajah.tengahX - 0.5f) > GESER_TERJAUH -> Petunjuk.KE_TENGAH
        abs(wajah.tengahY - 0.5f) > GESER_TERJAUH -> Petunjuk.KE_TENGAH
        abs(wajah.menoleh) > SUDUT_TERBESAR -> Petunjuk.HADAP_DEPAN
        abs(wajah.miring) > SUDUT_TERBESAR -> Petunjuk.HADAP_DEPAN
        else -> null
    }
}
