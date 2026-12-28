package id.belajarandroid.restoranjava;

/** Dipanggil saat tombol + (selisih 1) atau - (selisih -1) diketuk. */
@FunctionalInterface
interface PengubahJumlah {

    void ubah(int menuId, int selisih);
}
