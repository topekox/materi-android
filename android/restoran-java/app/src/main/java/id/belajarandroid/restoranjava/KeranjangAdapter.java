package id.belajarandroid.restoranjava;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.function.Consumer;

import id.belajarandroid.restoranjava.databinding.BarisKeranjangBinding;

public class KeranjangAdapter extends ListAdapter<BarisMenu, KeranjangAdapter.Pemegang> {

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
    private final Consumer<BarisMenu> pengubahCatatan;
    private boolean terkunci;

    public KeranjangAdapter(PengubahJumlah pengubah, Consumer<BarisMenu> pengubahCatatan) {
        super(PEMBANDING);
        this.pengubah = pengubah;
        this.pengubahCatatan = pengubahCatatan;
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
        return new Pemegang(BarisKeranjangBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Pemegang pemegang, int posisi) {
        pemegang.tampilkan(getItem(posisi));
    }

    public class Pemegang extends RecyclerView.ViewHolder {

        private final BarisKeranjangBinding binding;

        Pemegang(BarisKeranjangBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.tombolLebih.setOnClickListener(v -> ubah(1));
            binding.tombolKurang.setOnClickListener(v -> ubah(-1));
            binding.tombolCatatan.setOnClickListener(v -> {
                int posisi = getBindingAdapterPosition();
                if (posisi != RecyclerView.NO_POSITION) {
                    pengubahCatatan.accept(getItem(posisi));
                }
            });
        }

        private void ubah(int selisih) {
            int posisi = getBindingAdapterPosition();
            if (posisi != RecyclerView.NO_POSITION) {
                pengubah.ubah(getItem(posisi).hidangan().id(), selisih);
            }
        }

        void tampilkan(BarisMenu baris) {
            boolean tersedia = baris.hidangan().tersedia();
            binding.teksNama.setText(baris.hidangan().nama());
            binding.teksSubtotal.setText(Rupiah.tulis(baris.subtotal()));
            binding.teksHabis.setVisibility(tersedia ? View.GONE : View.VISIBLE);
            binding.teksJumlah.setText(String.valueOf(baris.jumlah()));
            if (baris.catatan().isEmpty()) {
                binding.tombolCatatan.setText(R.string.tambah_catatan);
            } else {
                binding.tombolCatatan.setText(baris.catatan());
            }
            binding.tombolCatatan.setEnabled(!terkunci);
            binding.tombolKurang.setEnabled(!terkunci);
            binding.tombolLebih.setEnabled(tersedia && !terkunci
                    && baris.jumlah() < RestoranDao.JUMLAH_MAKSIMAL);
        }
    }
}
