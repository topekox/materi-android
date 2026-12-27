package id.belajarandroid.daftarkontak

import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class HapusDialog : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.judul_hapus, requireArguments().getString(NAMA)))
            .setPositiveButton(R.string.hapus) { _, _ -> setFragmentResult(HASIL, Bundle.EMPTY) }
            .setNegativeButton(R.string.batal, null)
            .create()

    companion object {
        const val HASIL = "hasil_hapus"
        private const val NAMA = "nama"

        fun baru(nama: String) = HapusDialog().apply { arguments = bundleOf(NAMA to nama) }
    }
}
