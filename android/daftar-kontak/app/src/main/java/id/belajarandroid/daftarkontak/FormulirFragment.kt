package id.belajarandroid.daftarkontak

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import id.belajarandroid.daftarkontak.databinding.FragmentFormulirBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FormulirFragment : Fragment(R.layout.fragment_formulir) {
    private val viewModel: KontakViewModel by activityViewModels { KontakViewModel.Pabrik }

    // 0 berarti kontak baru.
    private val id: Long get() = arguments?.getLong(ID) ?: 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentFormulirBinding.bind(view)
        binding.bilahAtas.setTitle(if (id == 0L) R.string.tambah_kontak else R.string.ubah_kontak)
        binding.bilahAtas.setNavigationOnClickListener { parentFragmentManager.popBackStack() }
        binding.isianNama.doAfterTextChanged { binding.kolomNama.error = null }
        binding.isianTelepon.doAfterTextChanged { binding.kolomTelepon.error = null }
        binding.isianEmail.doAfterTextChanged { binding.kolomEmail.error = null }
        binding.tombolSimpan.setOnClickListener { simpan(binding) }

        // Setelah HP diputar, kolom teks mengembalikan isinya sendiri.
        if (id != 0L && savedInstanceState == null) isiDariDatabase(binding)
    }

    private fun isiDariDatabase(binding: FragmentFormulirBinding) {
        viewLifecycleOwner.lifecycleScope.launch {
            val kontak = viewModel.satu(id).first() ?: return@launch
            binding.isianNama.setText(kontak.nama)
            binding.isianTelepon.setText(kontak.telepon)
            binding.isianEmail.setText(kontak.email)
        }
    }

    private fun simpan(binding: FragmentFormulirBinding) = with(binding) {
        val kontak = Kontak(
            id = id,
            nama = isianNama.text.toString().trim(),
            telepon = isianTelepon.text.toString().trim(),
            email = isianEmail.text.toString().trim()
        )
        val galat = periksa(kontak)
        kolomNama.error = if (Galat.NAMA in galat) getString(R.string.galat_nama) else null
        kolomTelepon.error = if (Galat.TELEPON in galat) getString(R.string.galat_telepon) else null
        kolomEmail.error = if (Galat.EMAIL in galat) getString(R.string.galat_email) else null

        if (galat.isEmpty()) {
            tombolSimpan.isEnabled = false
            viewModel.simpan(kontak)
            parentFragmentManager.popBackStack()
        }
    }

    companion object {
        private const val ID = "id"

        fun ubah(id: Long) = FormulirFragment().apply { arguments = bundleOf(ID to id) }
    }
}
