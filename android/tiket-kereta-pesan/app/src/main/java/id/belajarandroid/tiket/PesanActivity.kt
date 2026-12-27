package id.belajarandroid.tiket

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import id.belajarandroid.tiket.databinding.ActivityPesanBinding
import kotlinx.coroutines.launch

class PesanActivity : AppCompatActivity() {
    private val viewModel: PesanViewModel by viewModels()
    private lateinit var binding: ActivityPesanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPesanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aturJarakTepi()
        // false: jangan menyaring daftar kota menurut teks ini.
        binding.pilihanTujuan.setText(viewModel.pesanan.value.tujuan, false)
        pasangPendengar()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.pesanan.collect { tampilkan(it) }
            }
        }
    }

    // Dari pengguna ke ViewModel.
    private fun pasangPendengar() = with(binding) {
        isianNama.doAfterTextChanged { teks ->
            kolomNama.error = null
            viewModel.ubahNama(teks.toString())
        }
        pilihanTujuan.doAfterTextChanged { teks ->
            kolomTujuan.error = null
            viewModel.pilihTujuan(teks.toString())
        }
        pilihanKelas.setOnCheckedChangeListener { _, id ->
            viewModel.pilihKelas(
                when (id) {
                    R.id.bisnis -> Kelas.BISNIS
                    R.id.eksekutif -> Kelas.EKSEKUTIF
                    else -> Kelas.EKONOMI
                }
            )
        }
        sakelarBagasi.setOnCheckedChangeListener { _, menyala -> viewModel.aturBagasi(menyala) }
        tombolKurang.setOnClickListener { viewModel.kurangi() }
        tombolTambah.setOnClickListener { viewModel.tambah() }
        tombolPesan.setOnClickListener { pesan() }
    }

    // Dari ViewModel ke layar.
    private fun tampilkan(pesanan: Pesanan) = with(binding) {
        teksJumlah.text = pesanan.jumlah.toString()
        tombolKurang.isEnabled = pesanan.jumlah > 1
        tombolTambah.isEnabled = pesanan.jumlah < MAKS_TIKET
        teksTotal.text = getString(R.string.total, rupiah(pesanan.total))
    }

    private fun pesan() {
        val pesanan = viewModel.pesanan.value
        val namaKosong = pesanan.nama.isBlank()
        val tujuanKosong = pesanan.tujuan.isBlank()
        binding.kolomNama.error = if (namaKosong) getString(R.string.nama_wajib) else null
        binding.kolomTujuan.error = if (tujuanKosong) getString(R.string.tujuan_wajib) else null
        if (namaKosong || tujuanKosong) return

        val kabar = getString(
            R.string.pesanan_dicatat, pesanan.jumlah, pesanan.tujuan, pesanan.nama.trim()
        )
        Snackbar.make(binding.root, kabar, Snackbar.LENGTH_LONG).show()
    }

    // Termasuk keyboard, supaya kolom yang sedang diisi tidak tertutup.
    private fun aturJarakTepi() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val batas = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(batas.left, batas.top, batas.right, batas.bottom)
            insets
        }
    }
}
