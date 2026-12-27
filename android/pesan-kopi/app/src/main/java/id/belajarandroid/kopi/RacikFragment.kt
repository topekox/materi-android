package id.belajarandroid.kopi

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import id.belajarandroid.kopi.databinding.FragmentRacikBinding

class RacikFragment : Fragment(R.layout.fragment_racik) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRacikBinding.bind(view)
        val minuman = Minuman.valueOf(requireArguments().getString(MINUMAN)!!)

        binding.bilahAtas.setTitle(minuman.nama)
        binding.bilahAtas.setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        val tombolUkuran = mapOf(
            Ukuran.KECIL to binding.kecil,
            Ukuran.SEDANG to binding.sedang,
            Ukuran.BESAR to binding.besar
        )
        tombolUkuran.forEach { (ukuran, tombol) ->
            val harga = rupiah(Pilihan(minuman, ukuran).harga)
            tombol.text = getString(R.string.ukuran_harga, getString(ukuran.nama), harga)
        }

        binding.tombolTambahkan.setOnClickListener {
            val ukuran = tombolUkuran.entries.first { it.value.isChecked }.key
            setFragmentResult(HASIL, bundleOf(MINUMAN to minuman.name, UKURAN to ukuran.name))
            parentFragmentManager.popBackStack()
        }
    }

    companion object {
        const val HASIL = "hasil_racik"
        private const val MINUMAN = "minuman"
        private const val UKURAN = "ukuran"

        fun baru(minuman: Minuman) = RacikFragment().apply {
            arguments = bundleOf(MINUMAN to minuman.name)
        }

        fun bacaHasil(hasil: Bundle) = Pilihan(
            minuman = Minuman.valueOf(hasil.getString(MINUMAN)!!),
            ukuran = Ukuran.valueOf(hasil.getString(UKURAN)!!)
        )
    }
}
