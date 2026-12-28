package id.belajarandroid.restoranjava;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import id.belajarandroid.restoranjava.databinding.KartuMenuBinding;

public class MenuAdapter extends ListAdapter<BarisMenu, MenuAdapter.Pemegang> {

    private static final DiffUtil.ItemCallback<BarisMenu> PEMBANDING = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull BarisMenu lama, @NonNull BarisMenu baru) {
            return lama.hidangan().id() == baru.hidangan().id();
        }

        @Override
        public boolean areContentsTheSame(@NonNull BarisMenu lama, @NonNull BarisMenu baru) {
            return lama.equals(baru);
        }
    };

    private final PengubahJumlah pengubah;
    private boolean terkunci;

    public MenuAdapter(PengubahJumlah pengubah) {
        super(PEMBANDING);
        this.pengubah = pengubah;
    }

    /** Saat terkunci, jumlahnya tidak bisa diubah. */
    public void kunci(boolean kunci) {
        if (terkunci != kunci) {
            terkunci = kunci;
            notifyItemRangeChanged(0, getItemCount());
        }
    }

    @NonNull
    @Override
    public Pemegang onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Pemegang(KartuMenuBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Pemegang pemegang, int posisi) {
        pemegang.tampilkan(getItem(posisi));
    }

    public class Pemegang extends RecyclerView.ViewHolder {

        private final KartuMenuBinding binding;

        Pemegang(KartuMenuBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.tombolTambah.setOnClickListener(v -> ubah(1));
            binding.tombolLebih.setOnClickListener(v -> ubah(1));
            binding.tombolKurang.setOnClickListener(v -> ubah(-1));
        }

        private void ubah(int selisih) {
            int posisi = getBindingAdapterPosition();
            if (posisi != RecyclerView.NO_POSITION) {
                pengubah.ubah(getItem(posisi).hidangan().id(), selisih);
            }
        }

        void tampilkan(BarisMenu baris) {
            Hidangan hidangan = baris.hidangan();
            boolean dipilih = baris.jumlah() > 0;
            binding.teksNama.setText(hidangan.nama());
            binding.teksHarga.setText(Rupiah.tulis(hidangan.harga()));
            binding.teksJumlah.setText(String.valueOf(baris.jumlah()));
            binding.tombolTambah.setText(
                    hidangan.tersedia() ? R.string.tambah : R.string.habis);
            binding.tombolTambah.setVisibility(dipilih ? View.GONE : View.VISIBLE);
            binding.pengatur.setVisibility(dipilih ? View.VISIBLE : View.GONE);
            binding.tombolTambah.setEnabled(hidangan.tersedia() && !terkunci);
            binding.tombolKurang.setEnabled(!terkunci);
            binding.tombolLebih.setEnabled(hidangan.tersedia() && !terkunci
                    && baris.jumlah() < RestoranDao.JUMLAH_MAKSIMAL);
            Glide.with(binding.gambar)
                    .load(KlienRestoran.alamatGambar(hidangan))
                    .placeholder(R.drawable.ic_gambar)
                    .error(R.drawable.ic_gambar_rusak)
                    .centerCrop()
                    .into(binding.gambar);
        }
    }
}
