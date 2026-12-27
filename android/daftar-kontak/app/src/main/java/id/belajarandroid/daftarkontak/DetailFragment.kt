package id.belajarandroid.daftarkontak

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import id.belajarandroid.daftarkontak.databinding.FragmentDetailBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DetailFragment : Fragment(R.layout.fragment_detail) {
    private val viewModel: KontakViewModel by activityViewModels { KontakViewModel.Pabrik }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentDetailBinding.bind(view)
        val id = requireArguments().getLong(ID)

        binding.bilahAtas.setNavigationOnClickListener { parentFragmentManager.popBackStack() }
        setFragmentResultListener(HapusDialog.HASIL) { _, _ -> hapus(id) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // null berarti kontaknya baru saja dihapus.
                viewModel.satu(id).collect { if (it != null) tampilkan(binding, it) }
            }
        }
    }

    private fun tampilkan(binding: FragmentDetailBinding, kontak: Kontak) = with(binding) {
        teksInisial.text = kontak.inisial
        teksNama.text = kontak.nama
        teksTelepon.text = kontak.telepon
        teksEmail.text = kontak.email
        teksEmail.isVisible = kontak.email.isNotEmpty()
        tombolEmail.isVisible = kontak.email.isNotEmpty()

        tombolTelepon.setOnClickListener {
            bukaAplikasi(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", kontak.telepon, null)))
        }
        tombolEmail.setOnClickListener {
            bukaAplikasi(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", kontak.email, null)))
        }
        bilahAtas.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.ubah -> buka(FormulirFragment.ubah(kontak.id))
                R.id.hapus -> HapusDialog.baru(kontak.nama).show(parentFragmentManager, "hapus")
            }
            true
        }
    }

    private fun hapus(id: Long) {
        viewLifecycleOwner.lifecycleScope.launch {
            val kontak = viewModel.satu(id).first() ?: return@launch
            viewModel.hapus(kontak)
            setFragmentResult(DIHAPUS, bundleOf(NAMA to kontak.nama))
            parentFragmentManager.popBackStack()
        }
    }

    private fun bukaAplikasi(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Snackbar.make(requireView(), R.string.tidak_ada_aplikasi, Snackbar.LENGTH_LONG).show()
        }
    }

    companion object {
        const val DIHAPUS = "kontak_dihapus"
        const val NAMA = "nama"
        private const val ID = "id"

        fun baru(id: Long) = DetailFragment().apply { arguments = bundleOf(ID to id) }
    }
}
