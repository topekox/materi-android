package id.belajarandroid.latihan

fun hitung(a: Int, b: Int, operasi: (Int, Int) -> Int): Int {
    return operasi(a, b)
}

fun main() {
    println(hitung(8, 2) { x, y -> x + y })
    println(hitung(8, 2) { x, y -> x * y })

    repeat(3) {
        println("Putaran $it")
    }
}
