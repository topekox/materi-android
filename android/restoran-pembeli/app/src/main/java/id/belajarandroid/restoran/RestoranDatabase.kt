package id.belajarandroid.restoran

import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [Menu::class, ItemKeranjang::class, Pengiriman::class, Pesanan::class],
    version = 1
)
@ColumnTypeConverters(PengubahItem::class)
abstract class RestoranDatabase : RoomDatabase() {
    abstract fun dao(): RestoranDao
}

/** Isi pesanan tidak pernah dicari satu per satu, jadi cukup disimpan sebagai teks JSON. */
class PengubahItem {
    @ColumnTypeConverter
    fun keTeks(item: List<ItemPesanan>): String = jsonRestoran.encodeToString(item)

    @ColumnTypeConverter
    fun dariTeks(teks: String): List<ItemPesanan> = jsonRestoran.decodeFromString(teks)
}
