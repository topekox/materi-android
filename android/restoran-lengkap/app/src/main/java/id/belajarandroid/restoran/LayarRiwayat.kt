package id.belajarandroid.restoran

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LayarRiwayat(
    saatKembali: () -> Unit,
    saatBuka: (String) -> Unit,
    viewModel: RiwayatViewModel = hiltViewModel()
) {
    val semua by viewModel.semua.collectAsStateWithLifecycle()

    SelamaTerlihat { viewModel.pantau() }
    Scaffold(topBar = { BilahAtas("Pesanan saya", saatKembali) }) { batas ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(batas)
        ) {
            if (semua?.isEmpty() == true) {
                item { Text(text = "Belum ada pesanan.", modifier = Modifier.padding(24.dp)) }
            }
            items(semua.orEmpty(), key = { it.id }) { pesanan ->
                ListItem(
                    headlineContent = { Text(text = "Pesanan ${pesanan.nomor}, meja ${pesanan.meja}") },
                    supportingContent = { Text(text = pesanan.status.label) },
                    trailingContent = { Text(text = rupiah(pesanan.total)) },
                    modifier = Modifier.clickable { saatBuka(pesanan.id) }
                )
            }
        }
    }
}
