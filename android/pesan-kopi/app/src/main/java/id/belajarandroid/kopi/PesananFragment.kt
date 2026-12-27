package id.belajarandroid.kopi

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import id.belajarandroid.kopi.databinding.FragmentPesananBinding
import kotlinx.coroutines.launch

class PesananFragment : Fragment(R.layout.fragment_pesanan) {
    private val viewModel: PesananViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentPesananBinding.bind(view)
        binding.bilahAtas.setNavigationOnClickListener { parentFragmentManager.popBackStack() }
        binding.tombolKosongkan.setOnClickListener {
            KosongkanDialog().show(parentFragmentManager, "kosongkan")
        }
        setFragmentResultListener(KosongkanDialog.HASIL) { _, _ -> viewModel.kosongkan() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.pesanan.collect { tampilkan(binding, it) }
            }
        }
    }

    private fun tampilkan(binding: FragmentPesananBinding, pesanan: List<Pilihan>) {
        binding.teksIsi.text = pesanan
            .joinToString("\n") {
                getString(
                    R.string.baris_pesanan,
                    getString(it.minuman.nama),
                    getString(it.ukuran.nama),
                    rupiah(it.harga)
                )
            }
            .ifEmpty { getString(R.string.belum_ada) }
        binding.teksTotal.text = getString(R.string.total, rupiah(pesanan.sumOf { it.harga }))
        binding.tombolKosongkan.isEnabled = pesanan.isNotEmpty()
    }
}
