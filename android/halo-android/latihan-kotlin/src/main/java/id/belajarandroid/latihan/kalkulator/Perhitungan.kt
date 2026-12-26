package id.belajarandroid.latihan.kalkulator

enum class Operasi(val simbol: String) {
    TAMBAH("+"),
    KURANG("-"),
    KALI("*"),
    BAGI("/")
}

data class Perhitungan(val a: Double, val operasi: Operasi, val b: Double, val hasil: Double)

fun cariOperasi(simbol: String): Operasi? {
    return Operasi.entries.find { it.simbol == simbol }
}

fun hitung(a: Double, operasi: Operasi, b: Double): Double? {
    return when (operasi) {
        Operasi.TAMBAH -> a + b
        Operasi.KURANG -> a - b
        Operasi.KALI -> a * b
        Operasi.BAGI -> if (b == 0.0) null else a / b
    }
}

fun rapikan(angka: Double): String {
    val bulat = angka % 1.0 == 0.0
    val muatDiLong = angka > -1e15 && angka < 1e15
    return if (bulat && muatDiLong) angka.toLong().toString() else angka.toString()
}

fun tulis(data: Perhitungan): String {
    return "${rapikan(data.a)} ${data.operasi.simbol} ${rapikan(data.b)} = ${rapikan(data.hasil)}"
}
