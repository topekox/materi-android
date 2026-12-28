package id.belajarandroid.resepjava;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.function.Consumer;

import id.belajarandroid.resepjava.databinding.BarisResepBinding;

/** Isinya tidak pernah berubah, jadi cukup Adapter biasa tanpa DiffUtil. */
public class ResepAdapter extends RecyclerView.Adapter<ResepAdapter.Pemegang> {

    private final Consumer<Resep> saatDiketuk;

    public ResepAdapter(Consumer<Resep> saatDiketuk) {
        this.saatDiketuk = saatDiketuk;
    }

    @Override
    public int getItemCount() {
        return Resep.SEMUA.size();
    }

    @NonNull
    @Override
    public Pemegang onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new Pemegang(BarisResepBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Pemegang pemegang, int posisi) {
        Resep resep = Resep.SEMUA.get(posisi);
        BarisResepBinding binding = pemegang.binding;
        binding.teksNama.setText(resep.nama());
        binding.teksWaktu.setText(binding.getRoot().getContext().getString(R.string.menit, resep.menit()));
        binding.getRoot().setOnClickListener(v -> saatDiketuk.accept(resep));
    }

    public static class Pemegang extends RecyclerView.ViewHolder {

        final BarisResepBinding binding;

        Pemegang(BarisResepBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
