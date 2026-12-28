package id.belajarandroid.daftarbacaan;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.function.Consumer;

import id.belajarandroid.daftarbacaan.databinding.BarisBukuBinding;

public class BukuAdapter extends ListAdapter<Buku, BukuAdapter.Pemegang> {

    private static final DiffUtil.ItemCallback<Buku> PEMBANDING = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Buku lama, @NonNull Buku baru) {
            return lama.id() == baru.id();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Buku lama, @NonNull Buku baru) {
            return lama.equals(baru);
        }
    };

    private final Consumer<Buku> saatDiketuk;
    private int jumlahDibuat = 0;

    public BukuAdapter(Consumer<Buku> saatDiketuk) {
        super(PEMBANDING);
        this.saatDiketuk = saatDiketuk;
    }

    @NonNull
    @Override
    public Pemegang onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        jumlahDibuat++;
        Log.d("Bacaan", "Baris dibuat: " + jumlahDibuat);
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new Pemegang(BarisBukuBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Pemegang pemegang, int posisi) {
        Buku buku = getItem(posisi);
        pemegang.binding.centang.setText(buku.judul());
        pemegang.binding.centang.setChecked(buku.selesai());
    }

    public Buku ambil(int posisi) {
        return getItem(posisi);
    }

    public class Pemegang extends RecyclerView.ViewHolder {

        private final BarisBukuBinding binding;

        Pemegang(BarisBukuBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.centang.setOnClickListener(v -> {
                int posisi = getBindingAdapterPosition();
                if (posisi != RecyclerView.NO_POSITION) {
                    saatDiketuk.accept(getItem(posisi));
                }
            });
        }
    }
}
