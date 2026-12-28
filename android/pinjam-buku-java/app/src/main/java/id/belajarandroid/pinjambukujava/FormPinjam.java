package id.belajarandroid.pinjambukujava;

/** Aturan isian. Tidak memakai class Android, jadi bisa diuji di komputer. */
public final class FormPinjam {

    private FormPinjam() {
    }

    public static boolean namaBenar(String nama) {
        return nama.trim().length() >= 3;
    }

    /** Spasi dan tanda hubung boleh ditulis, misalnya "0812-3456-7890". */
    public static boolean nomorBenar(String nomor) {
        return nomor.replaceAll("[ -]", "").matches("08[0-9]{8,11}");
    }
}
