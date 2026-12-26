package id.belajarandroid.latihan

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    val skor = MutableStateFlow(0)

    val pengamat = launch {
        skor.collect { println("Skor: $it") }
    }

    delay(100)
    skor.value = 10
    delay(100)
    skor.value = 25
    delay(100)

    pengamat.cancel()
}
