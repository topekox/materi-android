package id.belajarandroid.katalog

enum class Kategori(val nama: String, val tema: List<String>) {
    FIKSI("Fiksi", listOf("Senja", "Bintang", "Hujan", "Pulau")),
    SAINS("Sains", listOf("Atom", "Planet", "Lautan", "Cuaca")),
    SEJARAH("Sejarah", listOf("Kerajaan", "Pelaut", "Candi", "Rempah")),
    MASAKAN("Masakan", listOf("Nusantara", "Sambal", "Sup", "Kue")),
    ANAK("Anak", listOf("Kancil", "Kelinci", "Layang-layang", "Sepeda"))
}

data class Buku(
    val id: Int,
    val judul: String,
    val kategori: Kategori,
    val halaman: Int
)

private val kataDepan = listOf(
    "Catatan", "Dunia", "Jejak", "Kisah", "Musim",
    "Pelajaran", "Perjalanan", "Rahasia", "Rumah", "Suara"
)

/** 200 buku contoh: 5 kategori x 10 kata depan x 4 tema. */
val semuaBuku: List<Buku> = buildList {
    for (kategori in Kategori.entries) {
        for (depan in kataDepan) {
            for (tema in kategori.tema) {
                val id = size + 1
                add(Buku(id, "$depan $tema", kategori, halaman = 80 + id * 37 % 320))
            }
        }
    }
}
