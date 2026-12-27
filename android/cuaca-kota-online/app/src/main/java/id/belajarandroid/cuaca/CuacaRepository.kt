package id.belajarandroid.cuaca

interface CuacaRepository {
    suspend fun ambilCuaca(): List<Cuaca>
}

class CuacaRepositoryOnline(private val layanan: LayananCuaca) : CuacaRepository {
    override suspend fun ambilCuaca(): List<Cuaca> {
        val jawaban = layanan.ambil(
            lintang = semuaKota.joinToString(",") { it.lintang.toString() },
            bujur = semuaKota.joinToString(",") { it.bujur.toString() }
        )
        // Urutan jawabannya sama dengan urutan kota yang dikirim.
        return semuaKota.zip(jawaban) { kota, isi -> isi.jadiCuaca(kota) }
    }
}
