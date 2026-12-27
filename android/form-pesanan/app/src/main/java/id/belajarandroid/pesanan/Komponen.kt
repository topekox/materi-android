package id.belajarandroid.pesanan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun KolomNama(
    nama: String,
    saatBerubah: (String) -> Unit,
    salah: Boolean,
    modifier: Modifier = Modifier
) {
    val fokus = LocalFocusManager.current

    OutlinedTextField(
        value = nama,
        onValueChange = saatBerubah,
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = "Nama pemesan") },
        leadingIcon = {
            Icon(painter = painterResource(R.drawable.ic_orang), contentDescription = null)
        },
        trailingIcon = {
            if (nama.isNotEmpty()) {
                IconButton(onClick = { saatBerubah("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_hapus),
                        contentDescription = "Hapus nama"
                    )
                }
            }
        },
        supportingText = {
            if (salah) Text(text = "Nama harus diisi")
        },
        isError = salah,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next
        ),
        keyboardActions = KeyboardActions(
            onNext = { fokus.moveFocus(FocusDirection.Down) }
        ),
        singleLine = true
    )
}

@Composable
fun KolomNomor(
    nomor: String,
    saatBerubah: (String) -> Unit,
    salah: Boolean,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = nomor,
        onValueChange = { baru -> saatBerubah(baru.filter { it.isDigit() }.take(13)) },
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = "Nomor HP") },
        placeholder = { Text(text = "081234567890") },
        leadingIcon = {
            Icon(painter = painterResource(R.drawable.ic_telepon), contentDescription = null)
        },
        supportingText = { Text(text = "10 sampai 13 angka") },
        isError = salah,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done
        ),
        singleLine = true
    )
}

@Composable
fun PilihanUkuran(
    terpilih: Ukuran,
    saatDipilih: (Ukuran) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.selectableGroup()) {
        for (ukuran in Ukuran.entries) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = ukuran == terpilih,
                        role = Role.RadioButton,
                        onClick = { saatDipilih(ukuran) }
                    ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = ukuran == terpilih, onClick = null)
                Text(text = ukuran.nama, modifier = Modifier.weight(1f))
                Text(text = rupiah(ukuran.harga))
            }
        }
    }
}

@Composable
fun BarisCentang(
    teks: String,
    harga: Int,
    dicentang: Boolean,
    saatBerubah: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = dicentang,
                role = Role.Checkbox,
                onValueChange = saatBerubah
            ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = dicentang, onCheckedChange = null)
        Text(text = teks, modifier = Modifier.weight(1f))
        Text(text = "+${rupiah(harga)}")
    }
}

@Composable
fun BarisSakelar(
    teks: String,
    menyala: Boolean,
    saatBerubah: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = menyala,
                role = Role.Switch,
                onValueChange = saatBerubah
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = teks, modifier = Modifier.weight(1f))
        Switch(checked = menyala, onCheckedChange = null)
    }
}

@Composable
fun PengaturManis(
    manis: Float,
    saatBerubah: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = "Tingkat manis: ${manis.toInt()}%")
        Slider(
            value = manis,
            onValueChange = saatBerubah,
            valueRange = 0f..100f,
            steps = 3
        )
    }
}

@Composable
fun PengaturJumlah(
    jumlah: Int,
    saatBerubah: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text = "Jumlah", modifier = Modifier.weight(1f))
        IconButton(onClick = { saatBerubah(jumlah - 1) }, enabled = jumlah > 1) {
            Icon(
                painter = painterResource(R.drawable.ic_kurang),
                contentDescription = "Kurangi jumlah"
            )
        }
        Text(text = "$jumlah", style = MaterialTheme.typography.titleMedium)
        IconButton(
            onClick = { saatBerubah(jumlah + 1) },
            enabled = jumlah < JUMLAH_MAKSIMAL
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_tambah),
                contentDescription = "Tambah jumlah"
            )
        }
    }
}
