package id.belajarandroid.kalkulator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private data class IsiTombol(
    val tulisan: String,
    val tombol: Tombol,
    val dibaca: String = tulisan,
    val lebar: Float = 1f
)

private fun angka(nilai: Char) = IsiTombol(nilai.toString(), Tombol.Angka(nilai))

private fun operator(simbol: Char, dibaca: String) =
    IsiTombol(simbol.toString(), Tombol.Operator(simbol), dibaca)

private val barisTombol = listOf(
    listOf(
        IsiTombol("C", Tombol.Bersihkan, dibaca = "Bersihkan", lebar = 2f),
        IsiTombol("⌫", Tombol.Hapus, dibaca = "Hapus"),
        operator('÷', "Bagi")
    ),
    listOf(angka('7'), angka('8'), angka('9'), operator('×', "Kali")),
    listOf(angka('4'), angka('5'), angka('6'), operator('−', "Kurang")),
    listOf(angka('1'), angka('2'), angka('3'), operator('+', "Tambah")),
    listOf(
        angka('0').copy(lebar = 2f),
        IsiTombol(",", Tombol.Koma, dibaca = "Koma"),
        IsiTombol("=", Tombol.SamaDengan, dibaca = "Sama dengan")
    )
)

@Composable
fun PapanTombol(saatDitekan: (Tombol) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (baris in barisTombol) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (isi in baris) {
                    TombolKalkulator(
                        isi = isi,
                        saatDitekan = { saatDitekan(isi.tombol) },
                        modifier = Modifier
                            .weight(isi.lebar)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun TombolKalkulator(
    isi: IsiTombol,
    saatDitekan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = MaterialTheme.colorScheme
    val (latar, tulisan) = when (isi.tombol) {
        Tombol.SamaDengan -> warna.primary to warna.onPrimary
        is Tombol.Operator -> warna.primaryContainer to warna.onPrimaryContainer
        Tombol.Bersihkan, Tombol.Hapus -> warna.tertiaryContainer to warna.onTertiaryContainer
        else -> warna.surfaceContainerHigh to warna.onSurface
    }

    Button(
        onClick = saatDitekan,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(containerColor = latar, contentColor = tulisan),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = isi.tulisan,
            modifier = Modifier.semantics { contentDescription = isi.dibaca },
            style = MaterialTheme.typography.headlineSmall
        )
    }
}
