package id.belajarandroid.kabarrt;

import android.util.Log;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.storage.StorageException;

import java.util.concurrent.TimeoutException;

public class TulisViewModel extends ViewModel {

    private final AkunRepository akun;
    private final KabarRepository repository;
    private final FotoRepository penyimpanFoto;
    private final PengecilFoto pengecil;
    private final LiveData<Boolean> tersambung;
    private final MutableLiveData<Boolean> sibuk = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> pesan = new MutableLiveData<>();
    private final MutableLiveData<String> foto = new MutableLiveData<>();
    private final MutableLiveData<Integer> kemajuan = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> terkirim = new MutableLiveData<>(false);
    /** Dibuat sekali, jadi mengirim ulang menimpa kabar yang sama, bukan menambah yang baru. */
    private final String id;
    /** Foto yang sudah sampai di server, supaya tidak diunggah dua kali. */
    private String sudahDiunggah;

    public TulisViewModel() {
        this(Layanan.akun(), Layanan.kabar(), Layanan.foto(), Layanan.pengecil());
    }

    TulisViewModel(AkunRepository akun, KabarRepository repository,
            FotoRepository penyimpanFoto, PengecilFoto pengecil) {
        this.akun = akun;
        this.repository = repository;
        this.penyimpanFoto = penyimpanFoto;
        this.pengecil = pengecil;
        tersambung = repository.tersambung();
        id = repository.idBaru();
    }

    public LiveData<Boolean> tersambung() {
        return tersambung;
    }

    public LiveData<Boolean> sibuk() {
        return sibuk;
    }

    /** Nomor string yang ditampilkan, atau null kalau tidak ada. */
    public LiveData<Integer> pesan() {
        return pesan;
    }

    /** Alamat foto yang dipilih, atau null kalau kabarnya tanpa foto. */
    public LiveData<String> foto() {
        return foto;
    }

    /** Kemajuan unggahan, 0 sampai 100. */
    public LiveData<Integer> kemajuan() {
        return kemajuan;
    }

    public void pilihFoto(String pilihan) {
        foto.setValue(pilihan);
    }

    public LiveData<Boolean> terkirim() {
        return terkirim;
    }

    public void kirim(String judul, String isi) {
        Pengguna penulis = akun.pengguna().getValue();
        if (penulis == null || Boolean.TRUE.equals(sibuk.getValue())) {
            return;
        }
        if (judul.isEmpty() || isi.isEmpty()) {
            pesan.setValue(R.string.isi_dulu);
            return;
        }
        sibuk.setValue(true);
        pesan.setValue(null);
        kemajuan.setValue(0);
        String pilihan = foto.getValue();
        Runnable simpanKabar = () ->
                repository.simpan(id, penulis, judul, isi, pilihan != null, this::selesai);
        if (pilihan == null || pilihan.equals(sudahDiunggah)) {
            simpanKabar.run();
        } else {
            unggah(pilihan, penulis, simpanKabar);
        }
    }

    /** Foto harus sampai lebih dulu, supaya tidak ada kabar yang fotonya belum ada. */
    private void unggah(String pilihan, Pengguna penulis, Runnable sesudahnya) {
        pengecil.kecilkan(pilihan, jpeg -> {
            if (jpeg == null) {
                sibuk.setValue(false);
                pesan.setValue(R.string.foto_rusak);
                return;
            }
            penyimpanFoto.unggah(penulis.id(), id, jpeg, kemajuan::setValue, kesalahan -> {
                if (kesalahan == null) {
                    sudahDiunggah = pilihan;
                    sesudahnya.run();
                } else {
                    selesai(kesalahan);
                }
            });
        });
    }

    private void selesai(Exception kesalahan) {
        sibuk.setValue(false);
        if (kesalahan == null) {
            terkirim.setValue(true);
            return;
        }
        Log.w("KabarRT", "Kabar gagal dikirim", kesalahan);
        pesan.setValue(pesanUntuk(kesalahan));
    }

    @StringRes
    private static int pesanUntuk(Exception kesalahan) {
        if (kesalahan instanceof StorageException) {
            return R.string.foto_gagal;
        }
        return kesalahan instanceof TimeoutException ? R.string.belum_dijawab : R.string.ditolak;
    }
}
