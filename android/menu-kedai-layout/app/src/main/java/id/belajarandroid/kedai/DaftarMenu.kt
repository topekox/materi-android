package id.belajarandroid.kedai

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.kedai.ui.theme.MenuKedaiTheme

@Composable
fun DaftarMenu(daftar: List<Menu>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        KepalaKedai()
        for (menu in daftar) {
            ItemMenu(menu = menu)
        }
    }
}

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
fun ItemMenu(menu: Menu, modifier: Modifier = Modifier) {
    var jumlah by remember { mutableIntStateOf(0) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GambarMenu(menu = menu)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = menu.nama, style = MaterialTheme.typography.titleMedium)
            Text(text = rupiah(menu.harga))
            if (jumlah > 0) {
                Text(text = "Dipesan: $jumlah", style = MaterialTheme.typography.bodySmall)
            }
        }
        Button(onClick = { jumlah++ }, enabled = menu.tersedia) {
            Text(text = "Pesan")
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

@Preview(name = "Nama panjang", showBackground = true)
@Composable
private fun ItemMenuPanjangPreview() {
    MenuKedaiTheme {
        ItemMenu(menu = Menu(nama = "Es Kopi Susu Gula Aren Spesial", harga = 24000))
    }
}

@Preview(name = "Habis", showBackground = true)
@Composable
private fun ItemMenuHabisPreview() {
    MenuKedaiTheme {
        ItemMenu(menu = Menu(nama = "Roti Bakar", harga = 20000, tersedia = false))
    }
}

@Preview(name = "Terang")
@Preview(name = "Gelap", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Huruf besar", fontScale = 1.5f)
@Composable
private fun DaftarMenuPreview() {
    MenuKedaiTheme {
        Surface {
            DaftarMenu(daftar = contohMenu)
        }
    }
}
