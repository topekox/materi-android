package id.belajarandroid.kebun;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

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

    public TanamanAdapter() {
        super(PEMBANDING);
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

    public static class Pemegang extends RecyclerView.ViewHolder {

        private final BarisTanamanBinding binding;

        Pemegang(BarisTanamanBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void tampilkan(Tanaman tanaman) {
            binding.teksNama.setText(tanaman.nama());
            binding.teksSiram.setText(binding.getRoot().getContext()
                    .getString(R.string.siram_tiap, tanaman.jarakSiram()));
            binding.teksCatatan.setText(tanaman.catatan());
            binding.teksCatatan.setVisibility(
                    tanaman.catatan().isEmpty() ? View.GONE : View.VISIBLE);
        }
    }
}
