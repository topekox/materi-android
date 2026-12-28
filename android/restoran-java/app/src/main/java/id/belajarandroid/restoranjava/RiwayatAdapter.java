package id.belajarandroid.restoranjava;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.function.Consumer;

import id.belajarandroid.restoranjava.databinding.BarisRiwayatBinding;

public class RiwayatAdapter extends ListAdapter<Pesanan, RiwayatAdapter.Pemegang> {

    private static final DiffUtil.ItemCallback<Pesanan> PEMBANDING = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Pesanan lama, @NonNull Pesanan baru) {
            return lama.id().equals(baru.id());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Pesanan lama, @NonNull Pesanan baru) {
            return lama.equals(baru);
        }
    };

    private final Consumer<Pesanan> saatDipilih;

    public RiwayatAdapter(Consumer<Pesanan> saatDipilih) {
        super(PEMBANDING);
        this.saatDipilih = saatDipilih;
    }

    @NonNull
    @Override
    public Pemegang onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Pemegang(BarisRiwayatBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Pemegang pemegang, int posisi) {
        pemegang.tampilkan(getItem(posisi));
    }

    public class Pemegang extends RecyclerView.ViewHolder {

        private final BarisRiwayatBinding binding;

        Pemegang(BarisRiwayatBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(v -> {
                int posisi = getBindingAdapterPosition();
                if (posisi != RecyclerView.NO_POSITION) {
                    saatDipilih.accept(getItem(posisi));
                }
            });
        }

        void tampilkan(Pesanan pesanan) {
            Context context = itemView.getContext();
            binding.teksNomor.setText(context.getString(
                    R.string.nomor_dan_meja, pesanan.nomor(), pesanan.meja()));
            binding.teksStatus.setText(pesanan.status().teks);
            binding.teksTotal.setText(Rupiah.tulis(pesanan.total()));
        }
    }
}
