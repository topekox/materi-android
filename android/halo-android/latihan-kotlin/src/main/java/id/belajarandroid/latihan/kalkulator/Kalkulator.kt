package id.belajarandroid.latihan.kalkulator

fun mintaAngka(pesan: String): Double {
    while (true) {
        print(pesan)
        val angka = readln().trim().replace(',', '.').toDoubleOrNull()
        if (angka != null) return angka
        println("Masukkan angka yang benar, misalnya 12 atau 3.5.")
    }
}

fun mintaOperasi(): Operasi {
    while (true) {
        print("Operator (+, -, *, /): ")
        val operasi = cariOperasi(readln().trim())
        if (operasi != null) return operasi
        println("Operator tidak dikenal.")
    }
}

fun main() {
    val riwayat = mutableListOf<Perhitungan>()
    println("=== KALKULATOR TEKS ===")

    do {
        val a = mintaAngka("Angka pertama: ")
        val operasi = mintaOperasi()
        val b = mintaAngka("Angka kedua: ")

        val hasil = hitung(a, operasi, b)
        if (hasil == null) {
            println("Tidak bisa membagi dengan nol.")
        } else {
            val perhitungan = Perhitungan(a, operasi, b, hasil)
            riwayat.add(perhitungan)
            println("Hasil: ${tulis(perhitungan)}")
        }

        print("Hitung lagi? (y/t): ")
        val lagi = readln().trim()
    } while (lagi.equals("y", ignoreCase = true))

    println("Riwayat (${riwayat.size}):")
    riwayat.forEach { println("- ${tulis(it)}") }
}
