package id.belajarandroid.cuaca

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

enum class PilihanTema(val nama: String) {
    SISTEM("Ikuti sistem"),
    TERANG("Terang"),
    GELAP("Gelap")
}

@Composable
fun DialogTema(
    pengaturan: Pengaturan,
    saatTema: (PilihanTema) -> Unit,
    saatWarnaDinamis: (Boolean) -> Unit,
    saatFahrenheit: (Boolean) -> Unit,
    saatTutup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = saatTutup,
        title = { Text(text = "Tampilan") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                for (pilihan in PilihanTema.entries) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = pilihan == pengaturan.tema,
                                role = Role.RadioButton,
                                onClick = { saatTema(pilihan) }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = pilihan == pengaturan.tema, onClick = null)
                        Text(text = pilihan.nama, modifier = Modifier.padding(start = 12.dp))
                    }
                }
                BarisSakelar(
                    tulisan = "Warna dari wallpaper",
                    menyala = pengaturan.warnaDinamis,
                    saatDiubah = saatWarnaDinamis
                )
                BarisSakelar(
                    tulisan = "Suhu dalam Fahrenheit",
                    menyala = pengaturan.fahrenheit,
                    saatDiubah = saatFahrenheit
                )
            }
        },
        confirmButton = {
            TextButton(onClick = saatTutup) { Text(text = "Selesai") }
        }
    )
}

@Composable
private fun BarisSakelar(tulisan: String, menyala: Boolean, saatDiubah: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = menyala, role = Role.Switch, onValueChange = saatDiubah),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = tulisan, modifier = Modifier.weight(1f))
        Switch(checked = menyala, onCheckedChange = null)
    }
}
