package id.belajarandroid.latihan

object Pengaturan {
    var bahasa = "Indonesia"
}

class Suhu(val celsius: Double) {
    companion object {
        const val TITIK_BEKU = 0.0

        fun beku() = Suhu(TITIK_BEKU)
    }
}

fun main() {
    Pengaturan.bahasa = "Inggris"
    println(Pengaturan.bahasa)

    println(Suhu.beku().celsius)
}
