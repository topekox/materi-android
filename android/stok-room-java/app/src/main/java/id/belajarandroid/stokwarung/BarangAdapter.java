package id.belajarandroid.stokwarung;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.function.Consumer;

import id.belajarandroid.stokwarung.databinding.BarisBarangBinding;

public class BarangAdapter extends ListAdapter<Barang, BarangAdapter.Pemegang> {

    /** Yang bisa dilakukan pengguna pada satu baris. */
    public interface Aksi {
        void ubahStok(Barang barang, int selisih);

        void sunting(Barang barang);
    }

    private static final DiffUtil.ItemCallback<Barang> PEMBANDING = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Barang lama, @NonNull Barang baru) {
            return lama.id() == baru.id();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Barang lama, @NonNull Barang baru) {
            return lama.equals(baru);
        }
    };

    private final Aksi aksi;

    public BarangAdapter(Aksi aksi) {
        super(PEMBANDING);
        this.aksi = aksi;
    }

    @NonNull
    @Override
    public Pemegang onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new Pemegang(BarisBarangBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Pemegang pemegang, int posisi) {
        pemegang.tampilkan(getItem(posisi));
    }

    public class Pemegang extends RecyclerView.ViewHolder {

        private final BarisBarangBinding binding;

        Pemegang(BarisBarangBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(v -> denganBarang(aksi::sunting));
            binding.tombolKurang.setOnClickListener(v -> denganBarang(b -> aksi.ubahStok(b, -1)));
            binding.tombolTambah.setOnClickListener(v -> denganBarang(b -> aksi.ubahStok(b, 1)));
        }

        private void denganBarang(Consumer<Barang> tindakan) {
            int posisi = getBindingAdapterPosition();
            if (posisi != RecyclerView.NO_POSITION) {
                tindakan.accept(getItem(posisi));
            }
        }

        void tampilkan(Barang barang) {
            Context context = binding.getRoot().getContext();
            binding.teksNama.setText(barang.nama());
            binding.teksRincian.setText(Rupiah.tulis(barang.harga()));
            binding.teksStok.setText(String.valueOf(barang.stok()));
            binding.tombolKurang.setEnabled(barang.stok() > 0);
            binding.tombolKurang.setContentDescription(
                    context.getString(R.string.kurangi_stok, barang.nama()));
            binding.tombolTambah.setContentDescription(
                    context.getString(R.string.tambah_stok, barang.nama()));
        }
    }
}
