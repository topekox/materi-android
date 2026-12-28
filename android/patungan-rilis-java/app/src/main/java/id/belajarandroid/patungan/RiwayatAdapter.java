package id.belajarandroid.patungan;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

import id.belajarandroid.patungan.databinding.BarisRiwayatBinding;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.Baris> {

    private final List<Riwayat> daftar;

    public RiwayatAdapter(List<Riwayat> daftar) {
        this.daftar = daftar;
    }

    @NonNull
    @Override
    public Baris onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Baris(BarisRiwayatBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Baris baris, int posisi) {
        Riwayat r = daftar.get(posisi);
        baris.binding.teksAcara.setText(r.acara());
        baris.binding.teksRincian.setText(baris.itemView.getContext().getString(
                R.string.rincian, Nominal.tulis(r.perOrang()), r.orang()));
        baris.binding.teksWaktu.setText(
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                        .format(new Date(r.waktu())));
    }

    @Override
    public int getItemCount() {
        return daftar.size();
    }

    public static class Baris extends RecyclerView.ViewHolder {

        private final BarisRiwayatBinding binding;

        Baris(BarisRiwayatBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
