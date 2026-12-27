package id.belajarandroid.banding

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import id.belajarandroid.banding.ui.theme.BandingTheme

class ComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BandingTheme {
                Surface { LayarMinum() }
            }
        }
    }
}

@Composable
fun LayarMinum() {
    var jumlah by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "$jumlah dari 8 gelas", fontSize = 28.sp)
        if (jumlah >= 8) {
            Text(text = "Target tercapai!")
        }
        Button(onClick = { jumlah++ }) {
            Text(text = "Minum segelas")
        }
    }
}

@Preview(heightDp = 400, widthDp = 320)
@Composable
private fun LayarMinumPreview() {
    BandingTheme {
        Surface { LayarMinum() }
    }
}
