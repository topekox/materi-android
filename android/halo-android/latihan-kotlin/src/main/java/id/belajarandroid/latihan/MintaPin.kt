package id.belajarandroid.latihan

fun main() {
    do {
        print("Masukkan PIN: ")
        val pin = readln()
    } while (pin != "1234")

    println("PIN benar")
}
