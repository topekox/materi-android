package id.belajarandroid.kopi

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.commit
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import id.belajarandroid.kopi.databinding.FragmentMenuBinding
import kotlinx.coroutines.launch

class MenuFragment : Fragment(R.layout.fragment_menu) {
    private val viewModel: PesananViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentMenuBinding.bind(view)
        binding.daftarMinuman.adapter = MinumanAdapter { buka(RacikFragment.baru(it)) }
        binding.tombolPesanan.setOnClickListener { buka(PesananFragment()) }

        // Hasil dari RacikFragment.
        setFragmentResultListener(RacikFragment.HASIL) { _, hasil ->
            val pilihan = RacikFragment.bacaHasil(hasil)
            viewModel.tambah(pilihan)
            val kabar = getString(
                R.string.ditambahkan,
                getString(pilihan.minuman.nama),
                getString(pilihan.ukuran.nama)
            )
            Snackbar.make(view, kabar, Snackbar.LENGTH_SHORT)
                .setAnchorView(binding.tombolPesanan)
                .show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.pesanan.collect {
                    binding.tombolPesanan.text = getString(R.string.lihat_pesanan, it.size)
                }
            }
        }
    }

    private fun buka(tujuan: Fragment) {
        parentFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.wadah, tujuan)
            addToBackStack(null)
        }
    }
}
