package id.belajarandroid.kedai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.kedai.ui.theme.MenuKedaiTheme

private val Latar = Color(0xFFE3E7F1)
private val Biru = Color(0xFF3F51B5)

@Composable
private fun Kotak(teks: String, modifier: Modifier = Modifier) {
    Text(
        text = teks,
        color = Color.White,
        modifier = modifier
            .background(Biru)
            .padding(12.dp)
    )
}

@Preview(name = "1. Column, Row, Box", showBackground = true, widthDp = 320)
@Composable
private fun SusunanPreview() {
    MenuKedaiTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(modifier = Modifier.background(Latar)) {
                Kotak("A")
                Kotak("B")
                Kotak("C")
            }
            Row(modifier = Modifier.background(Latar)) {
                Kotak("A")
                Kotak("B")
                Kotak("C")
            }
            Box(modifier = Modifier.size(96.dp).background(Latar)) {
                Kotak("A")
                Kotak("B", Modifier.align(Alignment.Center))
                Kotak("C", Modifier.align(Alignment.BottomEnd))
            }
        }
    }
}

@Preview(name = "2. Arrangement", showBackground = true, widthDp = 320)
@Composable
private fun ArrangementPreview() {
    MenuKedaiTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            BarisContoh("Start", Arrangement.Start)
            BarisContoh("Center", Arrangement.Center)
            BarisContoh("End", Arrangement.End)
            BarisContoh("SpaceBetween", Arrangement.SpaceBetween)
            BarisContoh("SpaceEvenly", Arrangement.SpaceEvenly)
            BarisContoh("spacedBy(8.dp)", Arrangement.spacedBy(8.dp))
        }
    }
}

@Composable
private fun BarisContoh(nama: String, susunan: Arrangement.Horizontal) {
    Text(text = nama, style = MaterialTheme.typography.labelMedium)
    Row(
        modifier = Modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth()
            .background(Latar),
        horizontalArrangement = susunan
    ) {
        Kotak("A")
        Kotak("B")
        Kotak("C")
    }
}

@Preview(name = "3. Alignment", showBackground = true, widthDp = 320)
@Composable
private fun AlignmentPreview() {
    MenuKedaiTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KolomContoh("Top", Alignment.Top, Modifier.weight(1f))
            KolomContoh("Center", Alignment.CenterVertically, Modifier.weight(1f))
            KolomContoh("Bottom", Alignment.Bottom, Modifier.weight(1f))
        }
    }
}

@Composable
private fun KolomContoh(
    nama: String,
    posisi: Alignment.Vertical,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = nama, style = MaterialTheme.typography.labelMedium)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .background(Latar),
            verticalAlignment = posisi
        ) {
            Kotak("A")
            Kotak("B")
        }
    }
}

@Preview(name = "4. Tanpa weight dan dengan weight", showBackground = true, widthDp = 320)
@Composable
private fun WeightPreview() {
    val nama = "Es Kopi Susu Gula Aren Spesial Ukuran Besar"
    MenuKedaiTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth().background(Latar)) {
                Text(text = nama)
                Kotak("Pesan")
            }
            Row(modifier = Modifier.fillMaxWidth().background(Latar)) {
                Text(text = nama, modifier = Modifier.weight(1f))
                Kotak("Pesan")
            }
        }
    }
}

@Preview(name = "5. Urutan modifier", showBackground = true, widthDp = 320)
@Composable
private fun UrutanModifierPreview() {
    MenuKedaiTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(modifier = Modifier.background(Latar)) {
                Text(
                    text = "Buka",
                    color = Color.White,
                    modifier = Modifier.background(Biru).padding(16.dp)
                )
            }
            Box(modifier = Modifier.background(Latar)) {
                Text(
                    text = "Buka",
                    color = Color.White,
                    modifier = Modifier.padding(16.dp).background(Biru)
                )
            }
        }
    }
}
