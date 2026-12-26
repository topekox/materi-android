package id.belajarandroid.kedai

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.kedai.ui.theme.MenuKedaiTheme

@Composable
fun DaftarMenu(daftar: List<Menu>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp)) {
        JudulKedai()
        for (menu in daftar) {
            ItemMenu(menu = menu, modifier = Modifier.padding(top = 24.dp))
        }
    }
}

@Composable
fun JudulKedai(modifier: Modifier = Modifier, nama: String = "Kedai Pagi") {
    Text(
        text = nama,
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier
    )
}

@Composable
fun ItemMenu(menu: Menu, modifier: Modifier = Modifier) {
    var jumlah by remember { mutableIntStateOf(0) }

    Column(modifier = modifier) {
        Text(text = menu.nama, style = MaterialTheme.typography.titleLarge)
        Text(text = rupiah(menu.harga))
        if (menu.tersedia) {
            Button(onClick = { jumlah++ }) {
                Text(text = "Pesan")
            }
            Text(text = "Dipesan: $jumlah")
        } else {
            Text(text = "Habis", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Preview(name = "Tersedia", showBackground = true)
@Composable
private fun ItemMenuPreview() {
    MenuKedaiTheme {
        ItemMenu(menu = Menu(nama = "Kopi Susu", harga = 18000))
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
