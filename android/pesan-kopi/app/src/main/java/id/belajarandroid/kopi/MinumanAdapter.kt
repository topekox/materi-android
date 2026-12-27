package id.belajarandroid.kopi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import id.belajarandroid.kopi.databinding.BarisMinumanBinding

// Menunya tidak pernah berubah, jadi cukup Adapter biasa tanpa DiffUtil.
class MinumanAdapter(
    private val saatDiklik: (Minuman) -> Unit
) : RecyclerView.Adapter<MinumanAdapter.Pemegang>() {
    class Pemegang(val binding: BarisMinumanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun getItemCount() = Minuman.entries.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Pemegang {
        val inflater = LayoutInflater.from(parent.context)
        return Pemegang(BarisMinumanBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: Pemegang, position: Int) = with(holder.binding) {
        val minuman = Minuman.entries[position]
        teksNama.setText(minuman.nama)
        teksHarga.text = root.context.getString(R.string.mulai_dari, rupiah(minuman.hargaDasar))
        root.setOnClickListener { saatDiklik(minuman) }
    }
}
