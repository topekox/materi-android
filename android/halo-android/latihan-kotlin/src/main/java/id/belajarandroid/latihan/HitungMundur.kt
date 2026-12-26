package id.belajarandroid.latihan

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking

fun hitungMundur(dari: Int) = flow {
    for (angka in dari downTo 1) {
        emit(angka)
        delay(1000)
    }
}

fun main() = runBlocking {
    hitungMundur(3).collect { println(it) }
    println("Mulai!")
}
