package id.belajarandroid.jadwal

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.belajarandroid.jadwal.databinding.BarisJadwalBinding

class JadwalAdapter(
    private val saatDiklik: (Jadwal) -> Unit,
    private val saatFavorit: (Jadwal) -> Unit
) : ListAdapter<Jadwal, JadwalAdapter.Pemegang>(Pembanding) {
    private var jumlahDibuat = 0

    // Membuat baris baru. Hanya dipanggil kalau belum ada baris yang bisa dipakai ulang.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Pemegang {
        jumlahDibuat++
        Log.d("Jadwal", "Baris dibuat: $jumlahDibuat")
        val inflater = LayoutInflater.from(parent.context)
        return Pemegang(BarisJadwalBinding.inflate(inflater, parent, false))
    }

    // Mengisi baris dengan data di posisi tertentu.
    override fun onBindViewHolder(holder: Pemegang, position: Int) {
        holder.isi(getItem(position))
    }

    inner class Pemegang(
        private val binding: BarisJadwalBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener { jadwalSekarang()?.let(saatDiklik) }
            binding.tombolFavorit.setOnClickListener { jadwalSekarang()?.let(saatFavorit) }
        }

        fun isi(jadwal: Jadwal) = with(binding) {
            val konteks = root.context
            teksJam.text = jadwal.jam
            teksNama.text = jadwal.nama
            teksRincian.text = konteks.getString(
                R.string.rincian, jadwal.tujuan, konteks.getString(jadwal.kelas.label)
            )
            teksHarga.text = rupiah(jadwal.kelas.harga)
            tombolFavorit.setIconResource(
                if (jadwal.favorit) R.drawable.ic_bintang_penuh else R.drawable.ic_bintang_garis
            )
            tombolFavorit.contentDescription = konteks.getString(
                if (jadwal.favorit) R.string.hapus_favorit else R.string.tambah_favorit, jadwal.nama
            )
        }

        // Baris yang sedang dihapus tidak punya posisi.
        private fun jadwalSekarang(): Jadwal? =
            bindingAdapterPosition
                .takeIf { it != RecyclerView.NO_POSITION }
                ?.let { getItem(it) }
    }

    private object Pembanding : DiffUtil.ItemCallback<Jadwal>() {
        override fun areItemsTheSame(lama: Jadwal, baru: Jadwal) = lama.id == baru.id

        override fun areContentsTheSame(lama: Jadwal, baru: Jadwal) = lama == baru
    }
}
