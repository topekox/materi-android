package id.belajarandroid.resep

data class Resep(
    val id: Int,
    val nama: String,
    val menit: Int,
    val bahan: List<String>,
    val langkah: List<String>
)

val semuaResep = listOf(
    Resep(
        id = 1,
        nama = "Telur Dadar Daun Bawang",
        menit = 10,
        bahan = listOf("2 butir telur", "1 batang daun bawang", "Garam", "Minyak"),
        langkah = listOf(
            "Iris daun bawang, lalu kocok bersama telur dan garam.",
            "Panaskan minyak dengan api sedang.",
            "Tuang telur, tunggu bagian bawahnya matang, lalu balik."
        )
    ),
    Resep(
        id = 2,
        nama = "Nasi Goreng Sederhana",
        menit = 15,
        bahan = listOf("1 piring nasi", "1 butir telur", "2 siung bawang putih", "Kecap manis"),
        langkah = listOf(
            "Tumis bawang putih sampai harum.",
            "Masukkan telur, lalu orak-arik.",
            "Tambahkan nasi dan kecap manis.",
            "Aduk rata sampai nasi panas."
        )
    ),
    Resep(
        id = 3,
        nama = "Tumis Kangkung",
        menit = 10,
        bahan = listOf("1 ikat kangkung", "2 siung bawang putih", "1 buah cabai", "Garam"),
        langkah = listOf(
            "Petik dan cuci kangkung.",
            "Tumis bawang putih dan cabai.",
            "Masukkan kangkung dan garam, aduk sampai layu."
        )
    ),
    Resep(
        id = 4,
        nama = "Pisang Goreng",
        menit = 20,
        bahan = listOf("4 buah pisang", "100 gram tepung terigu", "Air", "Minyak"),
        langkah = listOf(
            "Campur tepung dengan air sampai kental.",
            "Celupkan pisang ke dalam adonan.",
            "Goreng sampai kuning keemasan, lalu tiriskan."
        )
    ),
    Resep(
        id = 5,
        nama = "Teh Jahe Hangat",
        menit = 10,
        bahan = listOf("1 ruas jahe", "1 kantong teh", "Gula", "300 ml air"),
        langkah = listOf(
            "Memarkan jahe, lalu rebus bersama air.",
            "Masukkan teh, diamkan tiga menit.",
            "Tambahkan gula dan sajikan."
        )
    )
)

fun cariResep(id: Int): Resep = semuaResep.first { it.id == id }
