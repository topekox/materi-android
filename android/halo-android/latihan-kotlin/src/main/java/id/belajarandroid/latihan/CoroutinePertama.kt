package id.belajarandroid.latihan

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    launch {
        delay(1000)
        println("Unduhan selesai")
    }

    println("Mulai mengunduh")
    println("Aplikasi tetap bisa dipakai")
}
