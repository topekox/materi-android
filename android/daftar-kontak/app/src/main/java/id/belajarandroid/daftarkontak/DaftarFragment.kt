package id.belajarandroid.daftarkontak

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import id.belajarandroid.daftarkontak.databinding.FragmentDaftarBinding
import kotlinx.coroutines.launch

class DaftarFragment : Fragment(R.layout.fragment_daftar) {
    private val viewModel: KontakViewModel by activityViewModels { KontakViewModel.Pabrik }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentDaftarBinding.bind(view)
        val adapter = KontakAdapter { buka(DetailFragment.baru(it.id)) }
        adapter.stateRestorationPolicy =
            RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        binding.daftarKontak.adapter = adapter

        binding.isianCari.doAfterTextChanged { viewModel.ubahKata(it.toString()) }
        binding.tombolTambah.setOnClickListener { buka(FormulirFragment()) }

        setFragmentResultListener(DetailFragment.DIHAPUS) { _, hasil ->
            val kabar = getString(R.string.kontak_dihapus, hasil.getString(DetailFragment.NAMA))
            Snackbar.make(view, kabar, Snackbar.LENGTH_LONG)
                .setAnchorView(binding.tombolTambah)
                .setAction(R.string.urungkan) { viewModel.urungkan() }
                .show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.daftar.collect { keadaan ->
                    adapter.submitList(keadaan.kontak)
                    binding.teksKosong.isVisible = keadaan.kontak.isEmpty()
                    binding.teksKosong.setText(
                        if (keadaan.sedangMencari) R.string.tidak_ditemukan else R.string.belum_ada
                    )
                }
            }
        }
    }
}
