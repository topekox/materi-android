package id.belajarandroid.cuaca

data class Kota(val id: Int, val nama: String, val lintang: Double, val bujur: Double)

val semuaKota = listOf(
    Kota(id = 1, nama = "Jakarta", lintang = -6.2, bujur = 106.82),
    Kota(id = 2, nama = "Bandung", lintang = -6.92, bujur = 107.61),
    Kota(id = 3, nama = "Yogyakarta", lintang = -7.8, bujur = 110.36),
    Kota(id = 4, nama = "Surabaya", lintang = -7.25, bujur = 112.75),
    Kota(id = 5, nama = "Denpasar", lintang = -8.65, bujur = 115.22),
    Kota(id = 6, nama = "Makassar", lintang = -5.15, bujur = 119.43)
)
