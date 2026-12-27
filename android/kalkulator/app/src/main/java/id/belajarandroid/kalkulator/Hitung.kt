package id.belajarandroid.kalkulator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

const val OPERATOR = "+−×÷"

private val BATAS = BigDecimal("1000000000000000")

sealed interface Hasil {
    data class Angka(val nilai: BigDecimal) : Hasil
    data object BelumLengkap : Hasil
    data object BagiNol : Hasil
    data object TerlaluBesar : Hasil
}

fun hitung(ekspresi: String): Hasil {
    val angka = mutableListOf<BigDecimal>()
    val operator = mutableListOf<Char>()

    // Pisahkan angka dan operator. Mulai dari 1 supaya minus di depan ikut angkanya.
    var mulai = 0
    for (i in 1..ekspresi.length) {
        if (i == ekspresi.length || ekspresi[i] in OPERATOR) {
            val teks = ekspresi.substring(mulai, i).replace('−', '-')
            angka += teks.toBigDecimalOrNull() ?: return Hasil.BelumLengkap
            if (i < ekspresi.length) operator += ekspresi[i]
            mulai = i + 1
        }
    }
    if (angka.size != operator.size + 1) return Hasil.BelumLengkap

    // Kali dan bagi lebih dulu.
    var i = 0
    while (i < operator.size) {
        if (operator[i] == '×' || operator[i] == '÷') {
            val kiri = angka[i]
            val kanan = angka[i + 1]
            if (operator[i] == '÷' && kanan.signum() == 0) return Hasil.BagiNol
            angka[i] = if (operator[i] == '×') {
                kiri.multiply(kanan)
            } else {
                kiri.divide(kanan, MathContext.DECIMAL128)
            }
            angka.removeAt(i + 1)
            operator.removeAt(i)
        } else {
            i++
        }
    }

    // Sisanya tinggal tambah dan kurang.
    var total = angka[0]
    for ((nomor, simbol) in operator.withIndex()) {
        total = if (simbol == '+') total + angka[nomor + 1] else total - angka[nomor + 1]
    }
    return if (total.abs() >= BATAS) Hasil.TerlaluBesar else Hasil.Angka(total)
}

/** Mengubah angka menjadi teks yang bisa dihitung lagi, misalnya "−2.5". */
fun BigDecimal.keTeks(): String {
    val bulat = setScale(10, RoundingMode.HALF_UP)
    if (bulat.signum() == 0) return "0"
    return bulat.stripTrailingZeros().toPlainString().replace('-', '−')
}

/** Merapikan untuk dibaca: "12500.5+3" menjadi "12.500,5 + 3". */
fun rapikan(ekspresi: String): String {
    val angkaRapi = Regex("""\d+(\.\d*)?""").replace(ekspresi) { temuan ->
        val bulat = temuan.value.substringBefore('.')
        val ribuan = bulat.reversed().chunked(3).joinToString(".").reversed()
        if ('.' in temuan.value) ribuan + "," + temuan.value.substringAfter('.') else ribuan
    }
    // Beri spasi di kedua sisi operator, kecuali minus di paling depan.
    return Regex("(?<!^)[$OPERATOR]").replace(angkaRapi) { " ${it.value} " }.trimEnd()
}
