package id.belajarandroid.latihan

interface BisaDiputar {
    fun putar()
}

interface BisaDibagikan {
    fun bagikan() {
        println("Tautan disalin")
    }
}

class Lagu(val judul: String) : BisaDiputar, BisaDibagikan {
    override fun putar() {
        println("Memutar $judul")
    }
}

fun main() {
    val lagu = Lagu("Lagu Pagi")
    lagu.putar()
    lagu.bagikan()
}
