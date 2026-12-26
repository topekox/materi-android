package id.belajarandroid.latihan

import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis

suspend fun ambilNama(): String {
    delay(1000)
    return "Budi"
}

suspend fun ambilKota(): String {
    delay(1000)
    return "Bandung"
}

fun main() = runBlocking {
    val bergantian = measureTimeMillis {
        val nama = ambilNama()
        val kota = ambilKota()
        println("$nama dari $kota")
    }
    println("Bergantian: sekitar ${bergantian / 1000} detik")

    val bersamaan = measureTimeMillis {
        val nama = async { ambilNama() }
        val kota = async { ambilKota() }
        println("${nama.await()} dari ${kota.await()}")
    }
    println("Bersamaan: sekitar ${bersamaan / 1000} detik")
}
