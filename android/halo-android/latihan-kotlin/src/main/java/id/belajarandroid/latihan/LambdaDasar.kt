package id.belajarandroid.latihan

fun main() {
    val kaliDua = { angka: Int -> angka * 2 }
    println(kaliDua(5))

    val kuadrat: (Int) -> Int = { it * it }
    println(kuadrat(5))
}
