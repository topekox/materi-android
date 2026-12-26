package id.belajarandroid.latihan

enum class Status(val label: String) {
    DIPROSES("Sedang diproses"),
    DIKIRIM("Dalam perjalanan"),
    SELESAI("Sudah diterima")
}

fun saran(status: Status) = when (status) {
    Status.DIPROSES -> "Tunggu konfirmasi"
    Status.DIKIRIM -> "Siapkan alamat"
    Status.SELESAI -> "Beri ulasan"
}

fun main() {
    for (status in Status.entries) {
        println("${status.label}: ${saran(status)}")
    }
}
