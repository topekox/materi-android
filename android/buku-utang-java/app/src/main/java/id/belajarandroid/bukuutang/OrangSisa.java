package id.belajarandroid.bukuutang;

import androidx.room.Embedded;

/** Bukan tabel, melainkan orang beserta sisa utangnya. */
public record OrangSisa(@Embedded Orang orang, long sisa) {
}
