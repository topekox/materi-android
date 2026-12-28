package id.belajarandroid.gempa

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.gempa.ui.theme.InfoGempaTheme

@Composable
fun LayarGempa(viewModel: GempaViewModel = hiltViewModel()) {
    val jenis by viewModel.jenis.collectAsStateWithLifecycle()
    val data by viewModel.data.collectAsStateWithLifecycle()
    val idDipilih by viewModel.idDipilih.collectAsStateWithLifecycle()

    IsiLayarGempa(
        jenis = jenis,
        data = data,
        idDipilih = idDipilih,
        memuat = viewModel.memuat,
        masalah = viewModel.masalah,
        saatPilihJenis = viewModel::pilihJenis,
        saatPilih = viewModel::pilih,
        saatSegarkan = viewModel::segarkan
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IsiLayarGempa(
    jenis: Jenis,
    data: DataGempa,
    idDipilih: String?,
    memuat: Boolean,
    masalah: String?,
    saatPilihJenis: (Jenis) -> Unit,
    saatPilih: (String) -> Unit,
    saatSegarkan: () -> Unit
) {
    val mendatar = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val peta = @Composable { modifier: Modifier ->
        PetaGempa(data.gempa, idDipilih, isSystemInDarkTheme(), saatPilih, modifier)
    }
    val daftar = @Composable { modifier: Modifier ->
        Column(modifier) {
            BarisPilihan(jenis, data.diperbarui, saatPilihJenis)
            PullToRefreshBox(isRefreshing = memuat, onRefresh = saatSegarkan) {
                // key: setiap jenis mulai dari atas lagi.
                key(jenis) { DaftarGempa(data.gempa, idDipilih, memuat, masalah, saatPilih) }
            }
        }
    }

    Scaffold(topBar = { if (!mendatar) TopAppBar(title = { Text(text = "Info Gempa") }) }) { batas ->
        if (mendatar) {
            Row(modifier = Modifier.padding(batas)) {
                peta(Modifier.weight(1f).fillMaxHeight())
                daftar(Modifier.weight(1f))
            }
        } else {
            Column(modifier = Modifier.padding(batas)) {
                peta(Modifier.weight(2f).fillMaxWidth())
                daftar(Modifier.weight(3f))
            }
        }
    }
}

@Composable
private fun BarisPilihan(jenis: Jenis, diperbarui: Long?, saatPilih: (Jenis) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Jenis.entries.forEach {
                FilterChip(
                    selected = it == jenis,
                    onClick = { saatPilih(it) },
                    label = { Text(text = it.label) }
                )
            }
        }
        Text(
            text = "Sumber data: BMKG" + diperbarui?.let { ". Diambil ${teksWaktu(it)}" }.orEmpty(),
            style = MaterialTheme.typography.bodySmall
        )
        Text(text = "Bukan alat peringatan dini.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun DaftarGempa(
    gempa: List<Gempa>,
    idDipilih: String?,
    memuat: Boolean,
    masalah: String?,
    saatPilih: (String) -> Unit
) {
    val posisi = rememberLazyListState()
    val adaMasalah = masalah != null

    val nomor = gempa.indexOfFirst { it.id == idDipilih }

    LaunchedEffect(idDipilih, nomor >= 0) {
        if (nomor >= 0) posisi.animateScrollToItem(nomor + if (adaMasalah) 1 else 0)
    }

    LazyColumn(
        state = posisi,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (masalah != null) {
            item { Peringatan(masalah, adaData = gempa.isNotEmpty()) }
        }
        itemsIndexed(gempa, key = { _, it -> it.id }) { _, it ->
            KartuGempa(it, dipilih = it.id == idDipilih) { saatPilih(it.id) }
        }
        if (gempa.isNotEmpty()) item { Keterangan() }
        if (gempa.isEmpty() && !memuat && masalah == null) {
            item { Text(text = "Belum ada data.") }
        }
    }
}

@Composable
private fun Peringatan(masalah: String, adaData: Boolean) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = masalah + (if (adaData) " Yang tampil adalah data terakhir." else "") +
                " Tarik ke bawah untuk mencoba lagi.",
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun KartuGempa(gempa: Gempa, dipilih: Boolean, saatKlik: () -> Unit) {
    val golongan = golongan(gempa.kedalaman)

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (dipilih) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = saatKlik)
                .padding(12.dp)
        ) {
            LencanaMagnitudo(gempa.magnitudo, golongan)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = gempa.wilayah, fontWeight = FontWeight.Medium)
                Text(
                    text = "${teksWaktu(gempa.waktu)}, kedalaman ${gempa.kedalaman} km",
                    style = MaterialTheme.typography.bodySmall
                )
                if (dipilih) {
                    gempa.potensi?.let { Text(text = it, fontWeight = FontWeight.Bold) }
                    gempa.dirasakan?.let { Text(text = "Dirasakan (skala MMI): $it") }
                    Text(text = golongan.label)
                    Text(text = "Lintang ${gempa.lintang}, bujur ${gempa.bujur}")
                }
            }
        }
    }
}

@Composable
private fun LencanaMagnitudo(magnitudo: Double, golongan: Golongan) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .background(Color(golongan.warna), CircleShape)
    ) {
        Text(text = teksMagnitudo(magnitudo), color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Keterangan() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = "Warna menurut kedalaman", style = MaterialTheme.typography.titleSmall)
        Golongan.entries.forEach {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(16.dp).background(Color(it.warna), CircleShape))
                Text(text = it.label, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text(
            text = "Peta: OpenFreeMap, © OpenMapTiles, data dari OpenStreetMap",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

val contohGempa = listOf(
    Gempa("a", Jenis.BESAR, 1_798_344_189_000, -3.12, 127.17, 5.2, 10, "17 km Timur Laut Buru", "Tidak berpotensi tsunami", null),
    Gempa("b", Jenis.BESAR, 1_798_244_189_000, -7.1, 125.4, 5.6, 420, "Laut Banda", "Tidak berpotensi tsunami", null),
    Gempa("c", Jenis.BESAR, 1_798_144_189_000, 1.9, 97.2, 5.0, 75, "Nias Barat", "Tidak berpotensi tsunami", null)
)

@Preview(widthDp = 360, heightDp = 780)
@Composable
private fun LayarGempaPreview() {
    InfoGempaTheme(dynamicColor = false) {
        IsiLayarGempa(
            jenis = Jenis.BESAR,
            data = DataGempa(contohGempa, 1_798_344_189_000),
            idDipilih = "a",
            memuat = false,
            masalah = null,
            saatPilihJenis = {},
            saatPilih = {},
            saatSegarkan = {}
        )
    }
}
