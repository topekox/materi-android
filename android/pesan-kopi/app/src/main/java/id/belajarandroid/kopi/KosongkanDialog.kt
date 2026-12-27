package id.belajarandroid.kopi

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class KosongkanDialog : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.kosongkan)
            .setMessage(R.string.tanya_kosongkan)
            .setPositiveButton(R.string.hapus_semua) { _, _ -> setFragmentResult(HASIL, Bundle.EMPTY) }
            .setNegativeButton(R.string.batal, null)
            .create()

    companion object {
        const val HASIL = "hasil_kosongkan"
    }
}
