package id.belajarandroid.pesanan

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.pesanan.ui.theme.FormPesananTheme
import kotlinx.coroutines.launch

@Composable
fun FormPesanan(modifier: Modifier = Modifier) {
    var nama by rememberSaveable { mutableStateOf("") }
    var nomor by rememberSaveable { mutableStateOf("") }
    var ukuran by rememberSaveable { mutableStateOf(Ukuran.SEDANG) }
    var gulaAren by rememberSaveable { mutableStateOf(false) }
    var esKrim by rememberSaveable { mutableStateOf(false) }
    var manis by rememberSaveable { mutableFloatStateOf(50f) }
    var dibungkus by rememberSaveable { mutableStateOf(false) }
    var jumlah by rememberSaveable { mutableIntStateOf(1) }
    var sudahDicoba by rememberSaveable { mutableStateOf(false) }
    var pesan by rememberSaveable { mutableStateOf("") }

    val total = hitungTotal(ukuran, gulaAren, esKrim, jumlah)
    val fokus = LocalFocusManager.current
    val gulir = rememberScrollState()
    val lingkup = rememberCoroutineScope()

    LaunchedEffect(pesan) {
        if (pesan.isNotEmpty()) gulir.animateScrollTo(gulir.maxValue)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(gulir)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Pesan Kopi Susu", style = MaterialTheme.typography.headlineMedium)

        KolomNama(
            nama = nama,
            saatBerubah = { nama = it },
            salah = sudahDicoba && !namaValid(nama)
        )
        KolomNomor(
            nomor = nomor,
            saatBerubah = { nomor = it },
            salah = sudahDicoba && !nomorValid(nomor)
        )

        Judul(teks = "Ukuran")
        PilihanUkuran(terpilih = ukuran, saatDipilih = { ukuran = it })

        Judul(teks = "Tambahan")
        BarisCentang("Gula aren", HARGA_GULA_AREN, gulaAren, { gulaAren = it })
        BarisCentang("Es krim", HARGA_ES_KRIM, esKrim, { esKrim = it })

        HorizontalDivider()
        PengaturManis(manis = manis, saatBerubah = { manis = it })
        BarisSakelar(teks = "Dibungkus", menyala = dibungkus, saatBerubah = { dibungkus = it })
        PengaturJumlah(jumlah = jumlah, saatBerubah = { jumlah = it })

        Button(
            onClick = {
                sudahDicoba = true
                if (namaValid(nama) && nomorValid(nomor)) {
                    fokus.clearFocus()
                    val cara = if (dibungkus) "dibungkus" else "minum di tempat"
                    pesan = "$jumlah kopi ${ukuran.nama.lowercase()} untuk ${nama.trim()}, " +
                        "manis ${manis.toInt()}%, $cara."
                } else {
                    pesan = ""
                    lingkup.launch { gulir.animateScrollTo(0) }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Pesan, ${rupiah(total)}")
        }

        if (pesan.isNotEmpty()) {
            KartuPesanan(pesan = pesan)
        }
    }
}

@Composable
private fun Judul(teks: String) {
    Text(
        text = teks,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
fun KartuPesanan(pesan: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Pesanan dicatat", style = MaterialTheme.typography.titleMedium)
            Text(text = pesan)
        }
    }
}

@Preview(name = "Terang", heightDp = 800)
@Preview(name = "Gelap", heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FormPesananPreview() {
    FormPesananTheme {
        Surface {
            FormPesanan()
        }
    }
}
