package id.belajarandroid.kalkulator

private const val DIGIT_MAKSIMAL = 12
private const val PANJANG_MAKSIMAL = 40
private const val RIWAYAT_MAKSIMAL = 20

sealed interface Tombol {
    data class Angka(val nilai: Char) : Tombol
    data class Operator(val simbol: Char) : Tombol
    data object Koma : Tombol
    data object Hapus : Tombol
    data object Bersihkan : Tombol
    data object SamaDengan : Tombol
}

data class Kalkulator(
    val ekspresi: String = "",
    val selesai: Boolean = false,
    val pesan: String? = null,
    val riwayat: List<String> = emptyList()
) {
    private val angkaTerakhir: String
        get() = ekspresi.takeLastWhile { it !in OPERATOR }

    /** Hasil sementara. Kosong kalau belum ada yang dihitung. */
    val pratinjau: String
        get() {
            if (selesai || ekspresi.drop(1).none { it in OPERATOR }) return ""
            val hasil = hitung(ekspresi)
            return if (hasil is Hasil.Angka) rapikan(hasil.nilai.keTeks()) else ""
        }

    fun tekan(tombol: Tombol): Kalkulator {
        val bersih = copy(pesan = null)
        return when (tombol) {
            is Tombol.Angka -> bersih.tambahAngka(tombol.nilai)
            is Tombol.Operator -> bersih.tambahOperator(tombol.simbol)
            Tombol.Koma -> bersih.tambahKoma()
            Tombol.Hapus -> bersih.hapus()
            Tombol.Bersihkan -> bersih.copy(ekspresi = "", selesai = false)
            Tombol.SamaDengan -> bersih.samaDengan()
        }
    }

    private fun tambahAngka(nilai: Char): Kalkulator {
        // Setelah "=", angka baru memulai hitungan baru.
        if (selesai) return copy(ekspresi = nilai.toString(), selesai = false)
        if (ekspresi.length >= PANJANG_MAKSIMAL) return this
        if (angkaTerakhir.count { it.isDigit() } >= DIGIT_MAKSIMAL) return this
        val awal = if (angkaTerakhir == "0") ekspresi.dropLast(1) else ekspresi
        return copy(ekspresi = awal + nilai)
    }

    private fun tambahKoma(): Kalkulator = when {
        selesai -> copy(ekspresi = "0.", selesai = false)
        ekspresi.length >= PANJANG_MAKSIMAL || '.' in angkaTerakhir -> this
        angkaTerakhir.isEmpty() -> copy(ekspresi = ekspresi + "0.")
        else -> copy(ekspresi = "$ekspresi.")
    }

    private fun tambahOperator(simbol: Char): Kalkulator {
        val awal = ekspresi.removeSuffix(".")
        return when {
            // Di paling depan hanya boleh minus, untuk angka negatif.
            awal.isEmpty() || awal == "−" -> copy(ekspresi = if (simbol == '−') "−" else "")
            awal.last() in OPERATOR -> copy(ekspresi = awal.dropLast(1) + simbol)
            awal.length >= PANJANG_MAKSIMAL -> this
            else -> copy(ekspresi = awal + simbol, selesai = false)
        }
    }

    private fun hapus(): Kalkulator =
        if (selesai) copy(ekspresi = "", selesai = false) else copy(ekspresi = ekspresi.dropLast(1))

    private fun samaDengan(): Kalkulator {
        if (selesai || ekspresi.drop(1).none { it in OPERATOR }) return this
        val utuh = ekspresi.removeSuffix(".")
        return when (val hasil = hitung(utuh)) {
            Hasil.BelumLengkap -> copy(pesan = "Hitungan belum lengkap")
            Hasil.BagiNol -> copy(pesan = "Tidak bisa dibagi nol")
            Hasil.TerlaluBesar -> copy(pesan = "Hasilnya terlalu besar")
            is Hasil.Angka -> {
                val teks = hasil.nilai.keTeks()
                val catatan = "${rapikan(utuh)} = ${rapikan(teks)}"
                copy(
                    ekspresi = teks,
                    selesai = true,
                    riwayat = (listOf(catatan) + riwayat).take(RIWAYAT_MAKSIMAL)
                )
            }
        }
    }
}
