package id.belajarandroid.latihan

class Rekening(val pemilik: String, saldoAwal: Int = 0) {
    var saldo = saldoAwal
        private set

    fun setor(jumlah: Int) {
        if (jumlah > 0) saldo += jumlah
    }

    fun tarik(jumlah: Int): Boolean {
        if (jumlah <= 0 || jumlah > saldo) return false
        saldo -= jumlah
        return true
    }
}

fun main() {
    val rekening = Rekening("Budi", 100_000)

    rekening.setor(50_000)
    println(rekening.tarik(200_000))
    println(rekening.tarik(30_000))
    println("Saldo ${rekening.pemilik}: Rp${rekening.saldo}")
}
