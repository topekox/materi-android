package id.belajarandroid.kabarrt;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

/** Baru menganggap sambungan putus setelah tiga detik, supaya peringatannya tidak berkedip. */
class TersambungLiveData extends LiveData<Boolean> implements ValueEventListener {

    private static final long JEDA_PUTUS = 3_000;

    private final DatabaseReference alamat;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable putus = () -> setValue(false);

    TersambungLiveData(DatabaseReference alamat) {
        super(true);
        this.alamat = alamat;
    }

    @Override
    protected void onActive() {
        alamat.addValueEventListener(this);
    }

    @Override
    protected void onInactive() {
        alamat.removeEventListener(this);
        handler.removeCallbacks(putus);
    }

    @Override
    public void onDataChange(@NonNull DataSnapshot snapshot) {
        handler.removeCallbacks(putus);
        if (Boolean.TRUE.equals(snapshot.getValue())) {
            setValue(true);
        } else {
            handler.postDelayed(putus, JEDA_PUTUS);
        }
    }

    @Override
    public void onCancelled(@NonNull DatabaseError error) {
        // Alamat .info/connected ada di HP, jadi tidak pernah ditolak server.
    }
}
