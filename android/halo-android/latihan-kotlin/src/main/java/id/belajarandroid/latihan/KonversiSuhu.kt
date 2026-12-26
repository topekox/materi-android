package id.belajarandroid.latihan

fun keFahrenheit(celsius: Double) = celsius * 9 / 5 + 32

fun main() {
    print("Suhu (Celsius): ")
    val celsius = readln().toDouble()

    println("Fahrenheit: ${keFahrenheit(celsius)}")
}
