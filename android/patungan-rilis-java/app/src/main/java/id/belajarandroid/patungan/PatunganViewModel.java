package id.belajarandroid.patungan;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import java.util.function.LongSupplier;

public class PatunganViewModel extends ViewModel {

    public static final int ORANG_MINIMAL = 2;
    public static final int ORANG_MAKSIMAL = 50;
    public static final int KELIPATAN = 500;

    private static final String KUNCI_ORANG = "orang";

    private final SavedStateHandle simpanan;
    private final RiwayatRepository riwayat;
    private final LongSupplier jam;
    private final MutableLiveData<KeadaanPatungan> keadaan = new MutableLiveData<>();

    private String tagihan = "";
    private int persenLayanan;
    private boolean bulatkan;
    private int orang;

    public PatunganViewModel(SavedStateHandle simpanan, RiwayatRepository riwayat, LongSupplier jam) {
        this.simpanan = simpanan;
        this.riwayat = riwayat;
        this.jam = jam;
        Integer tersimpan = simpanan.get(KUNCI_ORANG);
        orang = tersimpan == null ? ORANG_MINIMAL : tersimpan;
        hitung();
    }

    public LiveData<KeadaanPatungan> keadaan() {
        return keadaan;
    }

    public void ubahIsian(String tagihan, int persenLayanan, boolean bulatkan) {
        this.tagihan = tagihan;
        this.persenLayanan = persenLayanan;
        this.bulatkan = bulatkan;
        hitung();
    }

    public void ubahOrang(int selisih) {
        orang = Math.max(ORANG_MINIMAL, Math.min(ORANG_MAKSIMAL, orang + selisih));
        simpanan.set(KUNCI_ORANG, orang);
        hitung();
    }

    /** Mengembalikan false kalau belum ada hasil yang bisa disimpan. */
    public boolean simpan(String acara) {
        HasilPatungan hasil = keadaan.getValue().hasil();
        if (hasil == null) {
            return false;
        }
        riwayat.simpan(new Riwayat(acara.trim(), hasil.orang(), hasil.perOrang(), jam.getAsLong()));
        return true;
    }

    private void hitung() {
        HasilPatungan hasil = null;
        KesalahanIsian kesalahan = null;
        if (!tagihan.trim().isEmpty()) {
            try {
                hasil = Patungan.hitung(Nominal.baca(tagihan), persenLayanan, orang,
                        bulatkan ? KELIPATAN : 1);
            } catch (IsianSalahException e) {
                kesalahan = e.kesalahan();
            }
        }
        keadaan.setValue(new KeadaanPatungan(orang, hasil, kesalahan));
    }
}
