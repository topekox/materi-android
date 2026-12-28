package id.belajarandroid.restoranjava;

import androidx.room.TypeConverter;

import com.google.gson.Gson;

import java.util.Arrays;
import java.util.List;

/** Room tidak bisa menyimpan List, jadi isinya disimpan sebagai teks JSON. */
public class Konverter {

    private final Gson gson = new Gson();

    @TypeConverter
    public String keTeks(List<Pesanan.Item> item) {
        return gson.toJson(item);
    }

    @TypeConverter
    public List<Pesanan.Item> dariTeks(String teks) {
        return Arrays.asList(gson.fromJson(teks, Pesanan.Item[].class));
    }
}
