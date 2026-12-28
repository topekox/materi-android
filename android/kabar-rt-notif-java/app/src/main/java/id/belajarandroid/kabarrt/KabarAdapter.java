package id.belajarandroid.kabarrt;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.function.Consumer;

import id.belajarandroid.kabarrt.databinding.BarisKabarBinding;

public class KabarAdapter extends ListAdapter<Kabar, KabarAdapter.Pemegang> {

    private static final DiffUtil.ItemCallback<Kabar> PEMBANDING = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Kabar lama, @NonNull Kabar baru) {
            return lama.id().equals(baru.id());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Kabar lama, @NonNull Kabar baru) {
            return lama.equals(baru);
        }
    };

    private final SimpleDateFormat format =
            new SimpleDateFormat("d MMM, HH.mm", Locale.forLanguageTag("id"));
    private final String uidSaya;
    private final Consumer<Kabar> saatHapus;

    public KabarAdapter(String uidSaya, Consumer<Kabar> saatHapus) {
        super(PEMBANDING);
        this.uidSaya = uidSaya;
        this.saatHapus = saatHapus;
    }

    @NonNull
    @Override
    public Pemegang onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new Pemegang(BarisKabarBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Pemegang pemegang, int position) {
        Kabar kabar = getItem(position);
        BarisKabarBinding baris = pemegang.baris;
        baris.teksJudul.setText(kabar.judul());
        baris.teksIsi.setText(kabar.isi());
        baris.teksPenulis.setText(baris.getRoot().getContext().getString(
                R.string.penulis_waktu, kabar.nama(), format.format(new Date(kabar.waktu()))));
        baris.gambarFoto.setVisibility(kabar.foto() ? View.VISIBLE : View.GONE);
        if (kabar.foto()) {
            Glide.with(baris.gambarFoto)
                    .load(Layanan.foto().alamat(kabar.uid(), kabar.id()))
                    .error(R.drawable.ic_foto_gagal)
                    .into(baris.gambarFoto);
        } else {
            Glide.with(baris.gambarFoto).clear(baris.gambarFoto);
        }
        baris.tombolHapus.setVisibility(kabar.uid().equals(uidSaya) ? View.VISIBLE : View.GONE);
        baris.tombolHapus.setOnClickListener(v -> saatHapus.accept(kabar));
    }

    public static class Pemegang extends RecyclerView.ViewHolder {

        final BarisKabarBinding baris;

        Pemegang(BarisKabarBinding baris) {
            super(baris.getRoot());
            this.baris = baris;
        }
    }
}
