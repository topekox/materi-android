package id.belajarandroid.jadwal

import androidx.annotation.StringRes
import java.util.Locale

enum class Kelas(@param:StringRes val label: Int, val harga: Int) {
    EKONOMI(R.string.ekonomi, 120_000),
    BISNIS(R.string.bisnis, 200_000),
    EKSEKUTIF(R.string.eksekutif, 310_000)
}

data class Jadwal(
    val id: Int,
    val nama: String,
    val tujuan: String,
    val jam: String,
    val kelas: Kelas,
    val favorit: Boolean = false
)

enum class Saringan { SEMUA, FAVORIT, EKONOMI, BISNIS, EKSEKUTIF }

data class KeadaanJadwal(val saringan: Saringan, val daftar: List<Jadwal>)

fun saring(semua: List<Jadwal>, saringan: Saringan, favorit: Set<Int>): List<Jadwal> =
    semua
        .map { it.copy(favorit = it.id in favorit) }
        .filter {
            when (saringan) {
                Saringan.SEMUA -> true
                Saringan.FAVORIT -> it.favorit
                Saringan.EKONOMI -> it.kelas == Kelas.EKONOMI
                Saringan.BISNIS -> it.kelas == Kelas.BISNIS
                Saringan.EKSEKUTIF -> it.kelas == Kelas.EKSEKUTIF
            }
        }

fun rupiah(nilai: Int): String = "Rp" + String.format(Locale.forLanguageTag("id-ID"), "%,d", nilai)

// 40 jadwal karangan, berangkat setiap 20 menit mulai pukul 05.00.
val contohJadwal: List<Jadwal> = run {
    val nama = listOf("Melati", "Kenanga", "Cempaka", "Anggrek", "Dahlia", "Flamboyan", "Teratai")
    val tujuan = listOf("Yogyakarta", "Surabaya", "Semarang", "Malang", "Solo")
    List(40) { i ->
        val menit = 5 * 60 + i * 20
        Jadwal(
            id = i + 1,
            nama = "${nama[i % nama.size]} ${i + 1}",
            tujuan = tujuan[i % tujuan.size],
            jam = String.format(Locale.ROOT, "%02d.%02d", menit / 60, menit % 60),
            kelas = Kelas.entries[i % Kelas.entries.size]
        )
    }
}
