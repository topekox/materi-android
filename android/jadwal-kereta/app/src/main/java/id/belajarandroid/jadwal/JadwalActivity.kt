package id.belajarandroid.jadwal

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import id.belajarandroid.jadwal.databinding.ActivityJadwalBinding
import kotlinx.coroutines.launch

class JadwalActivity : AppCompatActivity() {
    private val viewModel: JadwalViewModel by viewModels()
    private lateinit var binding: ActivityJadwalBinding
    private var saringanTampil: Saringan? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityJadwalBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aturJarakTepi()

        val adapter = JadwalAdapter(
            saatDiklik = { tampilkanKabar(it) },
            saatFavorit = { viewModel.gantiFavorit(it.id) }
        )
        // Kembalikan posisi guliran setelah datanya datang.
        adapter.stateRestorationPolicy =
            RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        binding.daftarJadwal.adapter = adapter

        binding.pilihanSaringan.setOnCheckedStateChangeListener { _, id ->
            viewModel.pilih(
                when (id.firstOrNull()) {
                    R.id.chipFavorit -> Saringan.FAVORIT
                    R.id.chipEkonomi -> Saringan.EKONOMI
                    R.id.chipBisnis -> Saringan.BISNIS
                    R.id.chipEksekutif -> Saringan.EKSEKUTIF
                    else -> Saringan.SEMUA
                }
            )
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.keadaan.collect { keadaan ->
                    adapter.submitList(keadaan.daftar) { keAtasKalauSaringanBerubah(keadaan.saringan) }
                    binding.teksKosong.isVisible = keadaan.daftar.isEmpty()
                }
            }
        }
    }

    // Dipanggil setelah daftar baru terpasang. Saat layar baru dibuat, posisi lama dibiarkan.
    private fun keAtasKalauSaringanBerubah(saringan: Saringan) {
        if (saringanTampil != null && saringanTampil != saringan) {
            binding.daftarJadwal.scrollToPosition(0)
        }
        saringanTampil = saringan
    }

    private fun tampilkanKabar(jadwal: Jadwal) {
        val kabar = getString(R.string.dipilih, jadwal.nama, jadwal.jam)
        Snackbar.make(binding.root, kabar, Snackbar.LENGTH_SHORT).show()
    }

    // Jarak bawah dipasang di daftar, supaya baris terakhir bisa digulir ke atas bilah navigasi.
    private fun aturJarakTepi() {
        val jarakBawah = binding.daftarJadwal.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val batas = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(left = batas.left, top = batas.top, right = batas.right)
            binding.daftarJadwal.updatePadding(bottom = jarakBawah + batas.bottom)
            insets
        }
    }
}
