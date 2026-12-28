package id.belajarandroid.kedaijava;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

/** Membuka aplikasi lain lewat intent implisit. */
public final class Aksi {

    private Aksi() {
    }

    public static void telepon(Context context, String nomor) {
        buka(context, new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", nomor, null)));
    }

    public static void email(Context context, String alamat, String judul) {
        buka(context, new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
                .putExtra(Intent.EXTRA_EMAIL, new String[]{alamat})
                .putExtra(Intent.EXTRA_SUBJECT, judul));
    }

    public static void situs(Context context, String alamat) {
        buka(context, new Intent(Intent.ACTION_VIEW, Uri.parse(alamat)));
    }

    public static void bagikan(Context context, String teks) {
        Intent kirim = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, teks);
        buka(context, Intent.createChooser(kirim, null));
    }

    private static void buka(Context context, Intent intent) {
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.tidak_ada_aplikasi, Toast.LENGTH_LONG).show();
        }
    }
}
