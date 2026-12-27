package id.belajarandroid.tugas

/** Pemberi waktu sekarang. Di test, bisa diganti dengan waktu yang tetap. */
fun interface Jam {
    fun sekarang(): Long
}
