package id.belajarandroid.bukuutang;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.color.MaterialColors;

import java.util.function.LongConsumer;

import id.belajarandroid.bukuutang.databinding.BarisOrangBinding;

public class OrangAdapter extends ListAdapter<OrangSisa, OrangAdapter.Pemegang> {

    private static final DiffUtil.ItemCallback<OrangSisa> PEMBANDING = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull OrangSisa lama, @NonNull OrangSisa baru) {
            return lama.orang().id() == baru.orang().id();
        }

        @Override
        public boolean areContentsTheSame(@NonNull OrangSisa lama, @NonNull OrangSisa baru) {
            return lama.equals(baru);
        }
    };

    private final LongConsumer saatDipilih;
    private long hariIni;

    public OrangAdapter(LongConsumer saatDipilih) {
        super(PEMBANDING);
        this.saatDipilih = saatDipilih;
    }

    public void aturHariIni(long hari) {
        if (hari != hariIni) {
            hariIni = hari;
            notifyItemRangeChanged(0, getItemCount());
        }
    }

    @NonNull
    @Override
    public Pemegang onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Pemegang(BarisOrangBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Pemegang pemegang, int posisi) {
        pemegang.tampilkan(getItem(posisi));
    }

    public class Pemegang extends RecyclerView.ViewHolder {

        private final BarisOrangBinding binding;

        Pemegang(BarisOrangBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(v -> {
                int posisi = getBindingAdapterPosition();
                if (posisi != RecyclerView.NO_POSITION) {
                    saatDipilih.accept(getItem(posisi).orang().id());
                }
            });
        }

        void tampilkan(OrangSisa baris) {
            Context context = itemView.getContext();
            Keadaan keadaan = Keadaan.dari(baris, hariIni);
            binding.teksNama.setText(baris.orang().nama());
            binding.teksSisa.setText(Rupiah.tulis(baris.sisa()));
            binding.teksKeadaan.setText(keadaan.tulis(context, baris.orang().jatuhTempo()));
            binding.teksKeadaan.setTextColor(MaterialColors.getColor(
                    binding.teksKeadaan, keadaan.warna()));
        }
    }
}
