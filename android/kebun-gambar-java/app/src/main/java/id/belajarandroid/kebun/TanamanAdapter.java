package id.belajarandroid.kebun;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.function.Consumer;

import id.belajarandroid.kebun.databinding.BarisTanamanBinding;

public class TanamanAdapter extends ListAdapter<Tanaman, TanamanAdapter.Pemegang> {

    private static final DiffUtil.ItemCallback<Tanaman> PEMBANDING = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Tanaman lama, @NonNull Tanaman baru) {
            return lama.id() == baru.id();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Tanaman lama, @NonNull Tanaman baru) {
            return lama.equals(baru);
        }
    };

    private final Consumer<Tanaman> saatDiketuk;

    public TanamanAdapter(Consumer<Tanaman> saatDiketuk) {
        super(PEMBANDING);
        this.saatDiketuk = saatDiketuk;
    }

    @NonNull
    @Override
    public Pemegang onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new Pemegang(BarisTanamanBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Pemegang pemegang, int posisi) {
        pemegang.tampilkan(getItem(posisi));
    }

    public class Pemegang extends RecyclerView.ViewHolder {

        private final BarisTanamanBinding binding;

        Pemegang(BarisTanamanBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(v -> {
                int posisi = getBindingAdapterPosition();
                if (posisi != RecyclerView.NO_POSITION) {
                    saatDiketuk.accept(getItem(posisi));
                }
            });
        }

        void tampilkan(Tanaman tanaman) {
            binding.teksNama.setText(tanaman.nama());
            binding.teksSiram.setText(binding.getRoot().getContext()
                    .getString(R.string.siram_tiap, tanaman.jarakSiram()));
            Glide.with(binding.gambar)
                    .load(KlienKebun.alamatGambar(tanaman))
                    .placeholder(R.drawable.ic_gambar)
                    .error(R.drawable.ic_gambar_rusak)
                    .centerCrop()
                    .into(binding.gambar);
        }
    }
}
