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
    tema: PilihanTema,
    warnaDinamis: Boolean,
    saatTema: (PilihanTema) -> Unit,
    saatWarnaDinamis: (Boolean) -> Unit,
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
                                selected = pilihan == tema,
                                role = Role.RadioButton,
                                onClick = { saatTema(pilihan) }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = pilihan == tema, onClick = null)
                        Text(text = pilihan.nama, modifier = Modifier.padding(start = 12.dp))
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .toggleable(
                            value = warnaDinamis,
                            role = Role.Switch,
                            onValueChange = saatWarnaDinamis
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Warna dari wallpaper", modifier = Modifier.weight(1f))
                    Switch(checked = warnaDinamis, onCheckedChange = null)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = saatTutup) { Text(text = "Selesai") }
        }
    )
}
