package id.belajarandroid.latihan

fun main() {
    for (i in 1..15) {
        val hasil = when {
            i % 15 == 0 -> "FizzBuzz"
            i % 3 == 0 -> "Fizz"
            i % 5 == 0 -> "Buzz"
            else -> i.toString()
        }
        println(hasil)
    }
}
