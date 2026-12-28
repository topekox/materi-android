package id.belajarandroid.bukuutang;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.function.Consumer;

import id.belajarandroid.bukuutang.databinding.BarisTransaksiBinding;

public class TransaksiAdapter extends ListAdapter<Transaksi, TransaksiAdapter.Pemegang> {

    private static final DiffUtil.ItemCallback<Transaksi> PEMBANDING = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Transaksi lama, @NonNull Transaksi baru) {
            return lama.id() == baru.id();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Transaksi lama, @NonNull Transaksi baru) {
            return lama.equals(baru);
        }
    };

    private final Consumer<Transaksi> saatDipilih;

    public TransaksiAdapter(Consumer<Transaksi> saatDipilih) {
        super(PEMBANDING);
        this.saatDipilih = saatDipilih;
    }

    static String tulis(Context context, Transaksi t) {
        return t.jumlah() > 0
                ? context.getString(R.string.berutang, Rupiah.tulis(t.jumlah()))
                : context.getString(R.string.membayar, Rupiah.tulis(-t.jumlah()));
    }

    @NonNull
    @Override
    public Pemegang onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Pemegang(BarisTransaksiBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Pemegang pemegang, int posisi) {
        pemegang.tampilkan(getItem(posisi));
    }

    public class Pemegang extends RecyclerView.ViewHolder {

        private final BarisTransaksiBinding binding;

        Pemegang(BarisTransaksiBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(v -> {
                int posisi = getBindingAdapterPosition();
                if (posisi != RecyclerView.NO_POSITION) {
                    saatDipilih.accept(getItem(posisi));
                }
            });
        }

        void tampilkan(Transaksi t) {
            binding.teksJumlah.setText(tulis(itemView.getContext(), t));
            binding.teksKeterangan.setText(t.keterangan());
            binding.teksKeterangan.setVisibility(
                    t.keterangan().isEmpty() ? View.GONE : View.VISIBLE);
            binding.teksWaktu.setText(Tanggal.tulisWaktu(t.waktu()));
        }
    }
}
