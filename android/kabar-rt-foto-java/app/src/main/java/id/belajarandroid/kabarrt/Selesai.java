package id.belajarandroid.kabarrt;

import androidx.annotation.Nullable;

/** Dipanggil sekali saat pekerjaan selesai. Kesalahannya null kalau berhasil. */
public interface Selesai {
    void kabari(@Nullable Exception kesalahan);
}
