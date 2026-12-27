package id.belajarandroid.daftarkontak

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.belajarandroid.daftarkontak.databinding.BarisKontakBinding

class KontakAdapter(
    private val saatDiklik: (Kontak) -> Unit
) : ListAdapter<Kontak, KontakAdapter.Pemegang>(Pembanding) {
    class Pemegang(val binding: BarisKontakBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Pemegang {
        val inflater = LayoutInflater.from(parent.context)
        val pemegang = Pemegang(BarisKontakBinding.inflate(inflater, parent, false))
        pemegang.itemView.setOnClickListener {
            val posisi = pemegang.bindingAdapterPosition
            if (posisi != RecyclerView.NO_POSITION) saatDiklik(getItem(posisi))
        }
        return pemegang
    }

    override fun onBindViewHolder(holder: Pemegang, position: Int) = with(holder.binding) {
        val kontak = getItem(position)
        teksInisial.text = kontak.inisial
        teksNama.text = kontak.nama
        teksTelepon.text = kontak.telepon
    }

    private object Pembanding : DiffUtil.ItemCallback<Kontak>() {
        override fun areItemsTheSame(lama: Kontak, baru: Kontak) = lama.id == baru.id

        override fun areContentsTheSame(lama: Kontak, baru: Kontak) = lama == baru
    }
}
