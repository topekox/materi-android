package id.belajarandroid.restoran

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BilahAtas(
    judul: String,
    saatKembali: () -> Unit,
    aksi: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(text = judul) },
        actions = aksi,
        navigationIcon = {
            IconButton(onClick = saatKembali) {
                Icon(painterResource(R.drawable.ic_kembali), contentDescription = "Kembali")
            }
        }
    )
}

@Composable
fun PengaturJumlah(menu: Menu, jumlah: Int, aktif: Boolean, saatUbah: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TombolBulat(R.drawable.ic_kurang, "Kurangi ${menu.nama}", aktif) { saatUbah(-1) }
        Text(
            text = "$jumlah",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .widthIn(min = 32.dp)
                .semantics { contentDescription = "$jumlah ${menu.nama}" }
        )
        TombolBulat(
            ikon = R.drawable.ic_tambah,
            nama = "Tambah ${menu.nama}",
            aktif = aktif && menu.tersedia && jumlah < JUMLAH_MAKSIMAL
        ) { saatUbah(1) }
    }
}

@Composable
private fun TombolBulat(
    @DrawableRes ikon: Int,
    nama: String,
    aktif: Boolean,
    saatKlik: () -> Unit
) {
    FilledTonalIconButton(onClick = saatKlik, enabled = aktif) {
        Icon(painterResource(ikon), contentDescription = nama)
    }
}

@Composable
fun Peringatan(teks: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(text = teks, modifier = Modifier.padding(12.dp))
    }
}

/** Menjalankan [aksi] hanya selama layarnya terlihat. */
@Composable
fun SelamaTerlihat(aksi: suspend () -> Unit) {
    val pemilik = LocalLifecycleOwner.current
    LaunchedEffect(pemilik) {
        pemilik.repeatOnLifecycle(Lifecycle.State.STARTED) { aksi() }
    }
}
