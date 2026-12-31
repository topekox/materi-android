package id.belajarandroid.absensi

import kotlin.math.sqrt

/** Di bawah ini dianggap orang yang tidak dikenal. */
const val BATAS_MIRIP = 0.5f

/** Kalau dua orang hampir sama miripnya, lebih baik tidak menebak. */
const val SELISIH_TERKECIL = 0.1f

class WajahTerdaftar(val idKaryawan: Long, val ciri: FloatArray)

/** Menghasilkan id karyawan yang paling mirip, atau null kalau tidak ada yang meyakinkan. */
fun cocokkan(ciri: FloatArray, semua: List<WajahTerdaftar>): Long? {
    val urutan = semua
        .map { it.idKaryawan to kemiripan(ciri, it.ciri) }
        .sortedByDescending { it.second }
    val (id, terbaik) = urutan.firstOrNull() ?: return null
    val kedua = urutan.getOrNull(1)?.second ?: -1f
    return id.takeIf { terbaik >= BATAS_MIRIP && terbaik - kedua >= SELISIH_TERKECIL }
}

/** 1 berarti sangat mirip, sekitar 0 berarti tidak mirip. Keduanya harus sudah [normal]. */
fun kemiripan(a: FloatArray, b: FloatArray): Float {
    var jumlah = 0f
    for (i in a.indices) jumlah += a[i] * b[i]
    return jumlah
}

/** Membuat panjangnya 1, supaya yang dibandingkan hanya arahnya. */
fun normal(angka: FloatArray): FloatArray {
    val panjang = sqrt(angka.fold(0f) { jumlah, x -> jumlah + x * x })
    return FloatArray(angka.size) { angka[it] / panjang }
}

/** Rata-rata beberapa gambar lebih stabil daripada satu gambar. */
fun rataRata(semua: List<FloatArray>): FloatArray =
    normal(FloatArray(semua.first().size) { i -> semua.map { it[i] }.average().toFloat() })

/** Hasilnya a, b, geserX, dan geserY: putaran dan ukuran yang paling pas dari [asal] ke [tujuan]. */
fun pelurus(asal: List<Titik>, tujuan: List<Titik>): FloatArray {
    val ax = asal.map { it.x }.average().toFloat()
    val ay = asal.map { it.y }.average().toFloat()
    val tx = tujuan.map { it.x }.average().toFloat()
    val ty = tujuan.map { it.y }.average().toFloat()
    var a = 0f
    var b = 0f
    var jumlah = 0f
    asal.zip(tujuan) { s, t ->
        val x = s.x - ax
        val y = s.y - ay
        a += x * (t.x - tx) + y * (t.y - ty)
        b += x * (t.y - ty) - y * (t.x - tx)
        jumlah += x * x + y * y
    }
    a /= jumlah
    b /= jumlah
    return floatArrayOf(a, b, tx - a * ax + b * ay, ty - b * ax - a * ay)
}
