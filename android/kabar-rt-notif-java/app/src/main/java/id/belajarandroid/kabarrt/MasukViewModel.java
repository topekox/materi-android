package id.belajarandroid.kabarrt;

import android.util.Log;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class MasukViewModel extends ViewModel {

    private static final KesalahanIsian BENAR = new KesalahanIsian(null, null, null);

    private final AkunRepository repository;
    private final MutableLiveData<Boolean> mendaftar = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> sibuk = new MutableLiveData<>(false);
    private final MutableLiveData<KesalahanIsian> kesalahan = new MutableLiveData<>(BENAR);
    private final MutableLiveData<Integer> pesan = new MutableLiveData<>();

    public MasukViewModel() {
        this(Layanan.akun());
    }

    MasukViewModel(AkunRepository repository) {
        this.repository = repository;
    }

    public LiveData<Pengguna> pengguna() {
        return repository.pengguna();
    }

    public LiveData<Boolean> mendaftar() {
        return mendaftar;
    }

    public LiveData<Boolean> sibuk() {
        return sibuk;
    }

    public LiveData<KesalahanIsian> kesalahan() {
        return kesalahan;
    }

    /** Nomor string yang ditampilkan, atau null kalau tidak ada. */
    public LiveData<Integer> pesan() {
        return pesan;
    }

    public void gantiMode() {
        mendaftar.setValue(!modeDaftar());
        kesalahan.setValue(BENAR);
        pesan.setValue(null);
    }

    public void kirim(String nama, String email, String sandi) {
        KesalahanIsian hasil = KesalahanIsian.periksa(modeDaftar(), nama, email, sandi);
        kesalahan.setValue(hasil);
        if (!hasil.kosong() || !mulai()) {
            return;
        }
        if (modeDaftar()) {
            repository.daftar(nama, email, sandi, salah -> selesai(salah, null));
        } else {
            repository.masuk(email, sandi, salah -> selesai(salah, null));
        }
    }

    public void lupaSandi(String email) {
        Integer salahEmail = KesalahanIsian.periksa(false, "", email, "").email();
        kesalahan.setValue(new KesalahanIsian(null, salahEmail, null));
        if (salahEmail == null && mulai()) {
            repository.kirimResetSandi(email, salah -> selesai(salah, R.string.reset_terkirim));
        }
    }

    private boolean modeDaftar() {
        return Boolean.TRUE.equals(mendaftar.getValue());
    }

    /** Hasilnya false kalau permintaan sebelumnya belum dijawab. */
    private boolean mulai() {
        if (Boolean.TRUE.equals(sibuk.getValue())) {
            return false;
        }
        sibuk.setValue(true);
        pesan.setValue(null);
        return true;
    }

    private void selesai(Exception salah, @StringRes Integer pesanBerhasil) {
        if (salah != null) {
            Log.w("KabarRT", "Permintaan akun gagal", salah);
        }
        sibuk.setValue(false);
        pesan.setValue(salah == null ? pesanBerhasil : Integer.valueOf(PesanAkun.untuk(salah)));
    }
}
