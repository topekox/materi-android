package id.belajarandroid.latihan

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

suspend fun hitungTotal(): Long = withContext(Dispatchers.Default) {
    (1L..1_000_000L).sum()
}

fun main() = runBlocking {
    println("Total: ${hitungTotal()}")
}
