package id.belajarandroid.banding

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge

class XmlActivity : ComponentActivity() {
    private var jumlah = 0
    private lateinit var teksJumlah: TextView
    private lateinit var teksSelesai: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_minum)

        teksJumlah = findViewById(R.id.teksJumlah)
        teksSelesai = findViewById(R.id.teksSelesai)
        val tombolMinum = findViewById<Button>(R.id.tombolMinum)

        tombolMinum.setOnClickListener {
            jumlah++
            perbaruiTampilan()
        }
        perbaruiTampilan()
    }

    private fun perbaruiTampilan() {
        teksJumlah.text = "$jumlah dari 8 gelas"
        teksSelesai.visibility = if (jumlah >= 8) View.VISIBLE else View.GONE
    }
}
