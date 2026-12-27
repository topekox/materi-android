package id.belajarandroid.restoran

import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

/** Menukar PIN dengan token. Token hanya berlaku selama server menyala. */
class Petugas(private val pin: Map<Peran, String>) {
    private val acak = SecureRandom()
    private val token = ConcurrentHashMap<String, Peran>()

    init {
        require(pin.values.all { it.length >= 6 }) { "PIN minimal 6 angka" }
        require(pin.values.toSet().size == pin.size) { "PIN dapur dan kasir harus berbeda" }
    }

    fun masuk(pinDiisi: String): HasilMasuk? {
        val peran = pin.entries.find { it.value == pinDiisi }?.key ?: return null
        val baru = ByteArray(32).also(acak::nextBytes).joinToString("") { "%02x".format(it) }
        token[baru] = peran
        return HasilMasuk(baru, peran)
    }

    fun peran(tokenDikirim: String): Peran? = token[tokenDikirim]
}

fun pinAcak(): String = "%06d".format(SecureRandom().nextInt(1_000_000))
