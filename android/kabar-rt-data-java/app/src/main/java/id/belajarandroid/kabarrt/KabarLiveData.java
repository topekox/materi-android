package id.belajarandroid.kabarrt;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Mendengarkan database hanya selama ada layar yang mengamatinya. */
class KabarLiveData extends LiveData<KeadaanKabar> implements ValueEventListener {

    private final Query kueri;

    KabarLiveData(Query kueri) {
        super(KeadaanKabar.MEMUAT);
        this.kueri = kueri;
    }

    @Override
    protected void onActive() {
        kueri.addValueEventListener(this);
    }

    @Override
    protected void onInactive() {
        kueri.removeEventListener(this);
    }

    @Override
    public void onDataChange(@NonNull DataSnapshot snapshot) {
        List<Kabar> daftar = new ArrayList<>();
        for (DataSnapshot data : snapshot.getChildren()) {
            Kabar kabar = Kabar.dari(data);
            if (kabar != null) {
                daftar.add(kabar);
            }
        }
        Collections.reverse(daftar);
        setValue(new KeadaanKabar(daftar, false));
    }

    @Override
    public void onCancelled(@NonNull DatabaseError error) {
        Log.w("KabarRT", "Kabar tidak bisa dibaca", error.toException());
        setValue(KeadaanKabar.GAGAL);
    }
}
