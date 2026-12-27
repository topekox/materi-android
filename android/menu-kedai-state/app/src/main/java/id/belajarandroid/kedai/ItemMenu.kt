package id.belajarandroid.kedai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun KepalaKedai(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Kedai Pagi", style = MaterialTheme.typography.headlineMedium)
        Label(teks = "Buka")
    }
}

@Composable
fun ItemMenu(
    menu: Menu,
    jumlah: Int,
    aktif: Boolean,
    saatTambah: () -> Unit,
    saatKurangi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GambarMenu(menu = menu)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = menu.nama, style = MaterialTheme.typography.titleMedium)
            Text(text = rupiah(menu.harga))
        }
        if (jumlah == 0) {
            Button(onClick = saatTambah, enabled = aktif && menu.tersedia) {
                Text(text = "Pesan")
            }
        } else {
            PengaturJumlah(
                jumlah = jumlah,
                aktif = aktif,
                saatTambah = saatTambah,
                saatKurangi = saatKurangi
            )
        }
    }
}

@Composable
fun PengaturJumlah(
    jumlah: Int,
    aktif: Boolean,
    saatTambah: () -> Unit,
    saatKurangi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = saatKurangi, enabled = aktif) {
            Icon(
                painter = painterResource(R.drawable.ic_kurang),
                contentDescription = "Kurangi"
            )
        }
        Text(text = "$jumlah", style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = saatTambah, enabled = aktif) {
            Icon(
                painter = painterResource(R.drawable.ic_tambah),
                contentDescription = "Tambah"
            )
        }
    }
}

@Composable
fun GambarMenu(menu: Menu, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = menu.nama.take(1),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        if (!menu.tersedia) {
            Label(teks = "Habis", modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
fun Label(teks: String, modifier: Modifier = Modifier) {
    Text(
        text = teks,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onTertiary,
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.tertiary)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
