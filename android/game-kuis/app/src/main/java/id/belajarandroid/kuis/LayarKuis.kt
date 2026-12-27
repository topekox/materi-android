package id.belajarandroid.kuis

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.kuis.ui.theme.GameKuisTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarKuis(
    keadaan: KeadaanKuis,
    sisaWaktu: () -> Long,
    saatJawab: (Int) -> Unit,
    saatLanjut: () -> Unit,
    saatMulai: () -> Unit,
    saatSimpanLagi: () -> Unit,
    saatKeluar: () -> Unit
) {
    var tanyaKeluar by rememberSaveable { mutableStateOf(false) }
    val sedangBermain = keadaan is KeadaanKuis.Bermain
    val keluar = { if (sedangBermain) tanyaKeluar = true else saatKeluar() }

    BackHandler(enabled = sedangBermain) { tanyaKeluar = true }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(text = keadaan.judul) },
                navigationIcon = {
                    IconButton(onClick = keluar) {
                        Icon(
                            painter = painterResource(R.drawable.ic_kembali),
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (keadaan) {
                KeadaanKuis.Memuat ->
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is KeadaanKuis.Gagal -> IsiGagal(keadaan.pesan, saatMulai)
                is KeadaanKuis.Bermain ->
                    IsiSoal(keadaan.permainan, sisaWaktu, saatJawab, saatLanjut)
                is KeadaanKuis.Selesai ->
                    IsiHasil(keadaan, saatMulai, saatSimpanLagi, saatKeluar)
            }
        }
    }

    if (tanyaKeluar && sedangBermain) {
        AlertDialog(
            onDismissRequest = { tanyaKeluar = false },
            title = { Text(text = "Berhenti bermain?") },
            text = { Text(text = "Skor ronde ini tidak disimpan. Waktunya terus berjalan.") },
            confirmButton = { TextButton(onClick = saatKeluar) { Text(text = "Berhenti") } },
            dismissButton = {
                TextButton(onClick = { tanyaKeluar = false }) { Text(text = "Lanjut main") }
            }
        )
    }
}

private val KeadaanKuis.judul: String
    get() = when (this) {
        is KeadaanKuis.Bermain -> "Soal ${permainan.nomor + 1} dari ${permainan.soal.size}"
        is KeadaanKuis.Selesai -> "Hasil"
        else -> "Game Kuis"
    }

@Composable
private fun IsiGagal(pesan: String, saatMulai: () -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = pesan)
        TextButton(onClick = saatMulai) { Text(text = "Coba lagi") }
    }
}

@Composable
private fun IsiSoal(
    permainan: Permainan,
    sisaWaktu: () -> Long,
    saatJawab: (Int) -> Unit,
    saatLanjut: () -> Unit
) {
    val soal = permainan.soalSekarang ?: return
    val jawaban = permainan.jawabanSekarang

    // key: setiap soal mulai dari posisi gulir paling atas.
    key(permainan.nomor) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Timer(sisaWaktu)
            Text(text = "Skor ${permainan.skor}")
            Text(text = soal.pertanyaan, style = MaterialTheme.typography.titleLarge)
            DaftarPilihan(soal, jawaban, saatJawab)
            if (jawaban != null) {
                Pembahasan(soal, jawaban)
                Button(onClick = saatLanjut, modifier = Modifier.fillMaxWidth()) {
                    val terakhir = permainan.nomor == permainan.soal.lastIndex
                    Text(text = if (terakhir) "Lihat hasil" else "Lanjut")
                }
            }
        }
    }
}

/** [sisaWaktu] berupa fungsi, jadi hanya bagian ini yang digambar ulang setiap 0,1 detik. */
@Composable
private fun Timer(sisaWaktu: () -> Long) {
    val detik = keDetik(sisaWaktu())
    Column(
        // TalkBack tidak perlu membacakan setiap detik.
        modifier = Modifier.clearAndSetSemantics {}
    ) {
        Text(
            text = "$detik detik",
            color = if (detik <= 5) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
        LinearProgressIndicator(
            progress = { sisaWaktu().toFloat() / WAKTU_PER_SOAL },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )
    }
}

/** Dua kolom di layar lebar, supaya semua pilihan terlihat tanpa digulir. */
@Composable
private fun DaftarPilihan(soal: Soal, jawaban: Jawaban?, saatJawab: (Int) -> Unit) {
    BoxWithConstraints {
        val kolom = if (maxWidth >= 600.dp) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            soal.pilihan.indices.chunked(kolom).forEach { baris ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    baris.forEach { i ->
                        TombolPilihan(
                            teks = soal.pilihan[i],
                            tanda = jawaban?.let { tandaPilihan(i, soal.kunci, it.pilihan) },
                            aktif = jawaban == null,
                            saatKlik = { saatJawab(i) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private enum class Tanda { BENAR, SALAH }

private fun tandaPilihan(nomor: Int, kunci: Int, dipilih: Int?): Tanda? = when (nomor) {
    kunci -> Tanda.BENAR
    dipilih -> Tanda.SALAH
    else -> null
}

@Composable
private fun TombolPilihan(
    teks: String,
    tanda: Tanda?,
    aktif: Boolean,
    saatKlik: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = MaterialTheme.colorScheme
    Surface(
        onClick = saatKlik,
        enabled = aktif,
        shape = MaterialTheme.shapes.medium,
        color = when (tanda) {
            Tanda.BENAR -> warna.primaryContainer
            Tanda.SALAH -> warna.errorContainer
            null -> warna.surface
        },
        border = BorderStroke(1.dp, warna.outline),
        modifier = modifier
    ) {
        Text(
            // Tidak hanya mengandalkan warna, supaya bisa dibedakan semua orang.
            text = when (tanda) {
                Tanda.BENAR -> "$teks (benar)"
                Tanda.SALAH -> "$teks (salah)"
                null -> teks
            },
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun Pembahasan(soal: Soal, jawaban: Jawaban) {
    Column(modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Text(
            text = when {
                jawaban.nilai > 0 -> "Benar! +${jawaban.nilai}"
                jawaban.pilihan == null -> "Waktu habis"
                else -> "Belum tepat"
            },
            style = MaterialTheme.typography.titleMedium
        )
        Text(text = soal.penjelasan)
    }
}

@Composable
private fun IsiHasil(
    keadaan: KeadaanKuis.Selesai,
    saatMulai: () -> Unit,
    saatSimpanLagi: () -> Unit,
    saatKeluar: () -> Unit
) {
    val permainan = keadaan.permainan
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(text = "${permainan.skor}", style = MaterialTheme.typography.displayLarge)
        Text(text = "${permainan.jumlahBenar} dari ${permainan.soal.size} soal benar")
        when (val simpan = keadaan.penyimpanan) {
            Penyimpanan.Berjalan -> Text(text = "Menyimpan skor…")
            is Penyimpanan.Berhasil -> Text(
                text = if (simpan.terbaik == permainan.skor) {
                    "Ini skor terbaikmu!"
                } else {
                    "Skor terbaikmu tetap ${simpan.terbaik}."
                }
            )
            Penyimpanan.Gagal -> {
                Text(
                    text = "Skor belum tersimpan. Periksa internet.",
                    color = MaterialTheme.colorScheme.error
                )
                TextButton(onClick = saatSimpanLagi) { Text(text = "Simpan lagi") }
            }
        }
        Button(onClick = saatMulai, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Main lagi")
        }
        TextButton(onClick = saatKeluar) { Text(text = "Ke papan peringkat") }
    }
}

private val contohSoal = Soal(
    id = "1",
    pertanyaan = "Composable mana yang menyusun isinya dari atas ke bawah?",
    pilihan = listOf("Row", "Column", "Box", "Spacer"),
    kunci = 1,
    penjelasan = "Row menyusun ke samping, sedangkan Box menumpuk."
)
private val contohPermainan = Permainan(soal = List(3) { contohSoal })

@Composable
private fun Contoh(keadaan: KeadaanKuis, sisa: Long = 9_000) {
    GameKuisTheme(dynamicColor = false) {
        LayarKuis(
            keadaan = keadaan,
            sisaWaktu = { sisa },
            saatJawab = {},
            saatLanjut = {},
            saatMulai = {},
            saatSimpanLagi = {},
            saatKeluar = {}
        )
    }
}

@Preview(name = "Soal", widthDp = 360, heightDp = 640)
@Composable
private fun SoalPreview() = Contoh(KeadaanKuis.Bermain(contohPermainan))

@Preview(name = "Salah", widthDp = 360, heightDp = 640)
@Composable
private fun SalahPreview() =
    Contoh(KeadaanKuis.Bermain(contohPermainan.jawab(pilihan = 0, sisaDetik = 4)), sisa = 4_000)

@Preview(name = "Hasil", widthDp = 360, heightDp = 640)
@Composable
private fun HasilPreview() = Contoh(
    KeadaanKuis.Selesai(contohPermainan.jawab(1, 9), Penyimpanan.Berhasil(terbaik = 145))
)
