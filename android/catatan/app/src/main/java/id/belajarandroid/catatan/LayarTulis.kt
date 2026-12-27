package id.belajarandroid.catatan

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import id.belajarandroid.catatan.ui.theme.CatatanTheme

@Composable
fun LayarTulis(
    saatKembali: () -> Unit,
    saatHapus: (Catatan) -> Unit,
    viewModel: TulisViewModel = hiltViewModel()
) {
    // Kembali, pindah aplikasi, dan memutar HP semuanya melewati ON_STOP.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.simpan() }

    IsiTulis(
        judul = viewModel.judul,
        isi = viewModel.isi,
        siap = viewModel.siap,
        saatJudul = viewModel::ubahJudul,
        saatIsi = viewModel::ubahIsi,
        saatKembali = saatKembali,
        saatHapus = { saatHapus(viewModel.lepaskan()) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsiTulis(
    judul: String,
    isi: String,
    siap: Boolean,
    saatJudul: (String) -> Unit,
    saatIsi: (String) -> Unit,
    saatKembali: () -> Unit,
    saatHapus: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing, // termasuk keyboard
        topBar = {
            TopAppBar(
                title = {
                    KolomPolos(
                        teks = judul,
                        saatBerubah = saatJudul,
                        petunjuk = "Judul",
                        aktif = siap,
                        gaya = MaterialTheme.typography.titleLarge,
                        satuBaris = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                navigationIcon = {
                    IconButton(onClick = saatKembali) {
                        Icon(
                            painter = painterResource(R.drawable.ic_kembali),
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = saatHapus, enabled = siap) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sampah),
                            contentDescription = "Hapus catatan"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        KolomPolos(
            teks = isi,
            saatBerubah = saatIsi,
            petunjuk = "Tulis di sini",
            aktif = siap,
            gaya = MaterialTheme.typography.bodyLarge,
            satuBaris = false,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

/** Kolom teks tanpa garis dan warna latar, seperti kertas kosong. */
@Composable
private fun KolomPolos(
    teks: String,
    saatBerubah: (String) -> Unit,
    petunjuk: String,
    aktif: Boolean,
    gaya: TextStyle,
    satuBaris: Boolean,
    modifier: Modifier = Modifier
) {
    TextField(
        value = teks,
        onValueChange = saatBerubah,
        enabled = aktif,
        placeholder = { Text(text = petunjuk, style = gaya) },
        textStyle = gaya,
        singleLine = satuBaris,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = if (satuBaris) ImeAction.Next else ImeAction.Default
        ),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        ),
        modifier = modifier
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun TulisPreview() {
    CatatanTheme(dynamicColor = false) {
        IsiTulis(
            judul = contohCatatan[1].judul,
            isi = contohCatatan[1].isi,
            siap = true,
            saatJudul = {},
            saatIsi = {},
            saatKembali = {},
            saatHapus = {}
        )
    }
}
