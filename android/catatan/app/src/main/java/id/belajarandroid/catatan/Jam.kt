package id.belajarandroid.catatan

/** Pemberi waktu sekarang. Di test, bisa diganti dengan waktu yang tetap. */
fun interface Jam {
    fun sekarang(): Long
}
