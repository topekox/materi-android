package id.belajarandroid.latihan

import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

suspend fun ambilBerita(): String {
    delay(500)
    throw IOException("Internet terputus")
}

fun main() = runBlocking {
    try {
        println(ambilBerita())
    } catch (e: IOException) {
        println("Gagal: ${e.message}")
    }
}
