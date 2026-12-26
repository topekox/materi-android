package id.belajarandroid.latihan

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking

fun progresUnduhan(): Flow<Int> = flow {
    for (persen in 0..100 step 50) {
        emit(persen)
        delay(500)
    }
}

fun main() = runBlocking {
    progresUnduhan().collect { persen ->
        println("Progres: $persen%")
    }
    println("Selesai")
}
