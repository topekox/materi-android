package id.belajarandroid.latihan

fun main() {
    val tugas = mutableListOf<String>()

    while (true) {
        print("Tugas baru (kosongkan untuk selesai): ")
        val teks = readln()
        if (teks.isBlank()) break
        tugas.add(teks)
    }

    println("Ada ${tugas.size} tugas:")
    tugas.forEach { println("- $it") }
}
