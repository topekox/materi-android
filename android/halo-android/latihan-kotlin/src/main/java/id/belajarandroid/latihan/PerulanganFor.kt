package id.belajarandroid.latihan

fun main() {
    for (i in 1..3) {
        println("Putaran ke-$i")
    }

    for (i in 0..<3) print("$i ")
    println()

    for (i in 5 downTo 1) print("$i ")
    println()

    for (i in 0..10 step 5) print("$i ")
    println()

    for (huruf in "Kotlin") print("$huruf-")
    println()
}
