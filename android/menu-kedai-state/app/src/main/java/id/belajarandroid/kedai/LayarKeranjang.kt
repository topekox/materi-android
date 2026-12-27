package id.belajarandroid.kedai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.belajarandroid.kedai.ui.theme.MenuKedaiTheme

@Composable
fun LayarKeranjang(
    modifier: Modifier = Modifier,
    viewModel: KeranjangViewModel = viewModel()
) {
    val keadaan by viewModel.keadaan.collectAsStateWithLifecycle()

    IsiKeranjang(
        keadaan = keadaan,
        saatTambah = viewModel::tambah,
        saatKurangi = viewModel::kurangi,
        saatKosongkan = viewModel::kosongkan,
        saatBayar = viewModel::bayar,
        modifier = modifier
    )
}

@Composable
fun IsiKeranjang(
    keadaan: KeranjangUiState,
    saatTambah: (Menu) -> Unit,
    saatKurangi: (Menu) -> Unit,
    saatKosongkan: () -> Unit,
    saatBayar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            KepalaKedai()
            for (menu in keadaan.daftar) {
                ItemMenu(
                    menu = menu,
                    jumlah = keadaan.jumlah(menu),
                    aktif = !keadaan.sedangMembayar,
                    saatTambah = { saatTambah(menu) },
                    saatKurangi = { saatKurangi(menu) }
                )
            }
        }
        HorizontalDivider()
        RingkasanBayar(
            keadaan = keadaan,
            saatKosongkan = saatKosongkan,
            saatBayar = saatBayar
        )
    }
}

@Composable
fun RingkasanBayar(
    keadaan: KeranjangUiState,
    saatKosongkan: () -> Unit,
    saatBayar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bisaDitekan = keadaan.total > 0 && !keadaan.sedangMembayar

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (keadaan.totalDibayar != null) {
            Text(
                text = "Pembayaran ${rupiah(keadaan.totalDibayar)} berhasil",
                color = MaterialTheme.colorScheme.primary
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Total", style = MaterialTheme.typography.titleMedium)
            Text(text = rupiah(keadaan.total), style = MaterialTheme.typography.titleMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = saatKosongkan,
                enabled = bisaDitekan,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Kosongkan")
            }
            Button(
                onClick = saatBayar,
                enabled = bisaDitekan,
                modifier = Modifier.weight(1f)
            ) {
                if (keadaan.sedangMembayar) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Text(text = "Membayar")
                } else {
                    Text(text = "Bayar")
                }
            }
        }
    }
}

@Composable
private fun PreviewKeranjang(keadaan: KeranjangUiState) {
    MenuKedaiTheme {
        Surface {
            IsiKeranjang(
                keadaan = keadaan,
                saatTambah = {},
                saatKurangi = {},
                saatKosongkan = {},
                saatBayar = {}
            )
        }
    }
}

@Preview(name = "1. Kosong", heightDp = 560)
@Composable
private fun KosongPreview() {
    PreviewKeranjang(KeranjangUiState(daftar = contohMenu))
}

@Preview(name = "2. Terisi", heightDp = 560)
@Composable
private fun TerisiPreview() {
    PreviewKeranjang(KeranjangUiState(daftar = contohMenu, pesanan = mapOf(1 to 2, 2 to 1)))
}

@Preview(name = "3. Membayar", heightDp = 560)
@Composable
private fun MembayarPreview() {
    PreviewKeranjang(
        KeranjangUiState(
            daftar = contohMenu,
            pesanan = mapOf(1 to 2, 2 to 1),
            sedangMembayar = true
        )
    )
}

@Preview(name = "4. Berhasil", heightDp = 560)
@Composable
private fun BerhasilPreview() {
    PreviewKeranjang(KeranjangUiState(daftar = contohMenu, totalDibayar = 51000))
}
