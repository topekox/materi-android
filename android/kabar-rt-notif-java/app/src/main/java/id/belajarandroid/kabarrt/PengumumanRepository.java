package id.belajarandroid.kabarrt;

public interface PengumumanRepository {

    boolean dipilih();

    void ubah(boolean dipilih);

    /** Menyamakan langganan di server dengan pilihan yang tersimpan di HP. */
    void sinkronkan();
}
