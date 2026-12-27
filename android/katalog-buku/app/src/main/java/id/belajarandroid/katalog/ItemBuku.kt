package id.belajarandroid.katalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun BarisBuku(
    buku: Buku,
    favorit: Boolean,
    saatFavorit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var terbuka by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { terbuka = !terbuka }
            .padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Sampul(buku = buku, modifier = Modifier.size(48.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = buku.judul, style = MaterialTheme.typography.titleMedium)
            if (terbuka) {
                Text(text = "${buku.kategori.nama}, ${buku.halaman} halaman")
            }
        }
        TombolFavorit(favorit = favorit, saatFavorit = saatFavorit, judul = buku.judul)
    }
}

@Composable
fun KartuBuku(
    buku: Buku,
    favorit: Boolean,
    saatFavorit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Sampul(
            buku = buku,
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        )
        Row(
            modifier = Modifier.padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = buku.judul,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            TombolFavorit(favorit = favorit, saatFavorit = saatFavorit, judul = buku.judul)
        }
    }
}

@Composable
private fun Sampul(buku: Buku, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = buku.judul.first().toString(),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
private fun TombolFavorit(favorit: Boolean, saatFavorit: () -> Unit, judul: String) {
    IconToggleButton(checked = favorit, onCheckedChange = { saatFavorit() }) {
        Icon(
            painter = painterResource(
                if (favorit) R.drawable.ic_favorit else R.drawable.ic_favorit_garis
            ),
            contentDescription = "Favorit $judul"
        )
    }
}
