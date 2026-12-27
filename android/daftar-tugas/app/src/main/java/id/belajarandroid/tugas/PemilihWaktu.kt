package id.belajarandroid.tugas

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import java.util.Calendar

private const val SATU_JAM = 60 * 60 * 1000L

/** Hari yang sudah lewat tidak bisa dipilih. */
@OptIn(ExperimentalMaterial3Api::class)
private class MulaiHariIni(private val hariIni: Long) : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= hariIni
}

/** Dua langkah: tanggal dulu, lalu jam. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PemilihWaktu(awal: Long?, saatDipilih: (Long) -> Unit, saatBatal: () -> Unit) {
    val sekarang = rememberSaveable { System.currentTimeMillis() }
    // Tanpa pilihan sebelumnya, tawarkan satu jam lagi.
    val mulai = awal?.takeIf { it > sekarang } ?: (sekarang + SATU_JAM)
    val jamMulai = remember { Calendar.getInstance().apply { timeInMillis = mulai } }

    val tanggal = rememberDatePickerState(
        initialSelectedDateMillis = tanggalUtc(mulai),
        selectableDates = remember { MulaiHariIni(tanggalUtc(sekarang)) }
    )
    val jam = rememberTimePickerState(
        initialHour = jamMulai.get(Calendar.HOUR_OF_DAY),
        initialMinute = jamMulai.get(Calendar.MINUTE),
        is24Hour = true
    )
    var pilihJam by rememberSaveable { mutableStateOf(false) }

    if (!pilihJam) {
        DatePickerDialog(
            onDismissRequest = saatBatal,
            confirmButton = {
                TextButton(
                    onClick = { pilihJam = true },
                    enabled = tanggal.selectedDateMillis != null
                ) {
                    Text(text = "Lanjut")
                }
            },
            dismissButton = { TextButton(onClick = saatBatal) { Text(text = "Batal") } }
        ) {
            DatePicker(state = tanggal)
        }
    } else {
        TimePickerDialog(
            onDismissRequest = saatBatal,
            title = { Text(text = "Pilih jam") },
            confirmButton = {
                TextButton(
                    onClick = {
                        tanggal.selectedDateMillis?.let { pilihan ->
                            saatDipilih(gabungkan(pilihan, jam.hour, jam.minute))
                        }
                    }
                ) {
                    Text(text = "Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { pilihJam = false }) { Text(text = "Kembali") }
            }
        ) {
            TimePicker(state = jam)
        }
    }
}
