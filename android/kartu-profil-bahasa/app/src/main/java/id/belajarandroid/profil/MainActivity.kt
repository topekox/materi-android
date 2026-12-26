package id.belajarandroid.profil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import id.belajarandroid.profil.ui.theme.KartuProfilTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KartuProfilTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    KartuProfil(
                        jumlahProyek = 3,
                        poin = 1500,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun KartuProfil(
    jumlahProyek: Int,
    poin: Int,
    modifier: Modifier = Modifier
) {
    val nama = stringResource(R.string.nama)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.jarak)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.ic_profil),
            contentDescription = stringResource(R.string.foto_profil),
            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_foto))
        )
        Text(
            text = stringResource(R.string.sapaan, nama),
            color = colorResource(R.color.aksen),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(text = stringResource(R.string.pekerjaan))
        Text(text = pluralStringResource(R.plurals.proyek_selesai, jumlahProyek, jumlahProyek))
        Text(text = stringResource(R.string.poin, poin))
    }
}

@Preview(name = "Indonesia", showBackground = true, locale = "id")
@Preview(name = "Inggris", showBackground = true, locale = "en")
@Composable
fun KartuProfilPreview() {
    KartuProfilTheme {
        KartuProfil(jumlahProyek = 1, poin = 1500)
    }
}
