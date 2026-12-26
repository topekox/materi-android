package id.belajarandroid.latihan

import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    val pekerjaan = launch {
        var detik = 1
        while (true) {
            println("Berjalan $detik detik")
            detik++
            delay(1000)
        }
    }

    delay(2500)
    pekerjaan.cancelAndJoin()
    println("Dibatalkan")
}
