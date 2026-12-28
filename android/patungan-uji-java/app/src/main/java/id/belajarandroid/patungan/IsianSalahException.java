package id.belajarandroid.patungan;

public class IsianSalahException extends Exception {

    private final KesalahanIsian kesalahan;

    public IsianSalahException(KesalahanIsian kesalahan) {
        super(kesalahan.name());
        this.kesalahan = kesalahan;
    }

    public KesalahanIsian kesalahan() {
        return kesalahan;
    }
}
