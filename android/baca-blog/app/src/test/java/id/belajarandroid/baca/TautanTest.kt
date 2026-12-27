package id.belajarandroid.baca

import org.junit.Assert.assertEquals
import org.junit.Test

class TautanTest {
    @Test
    fun halamanBlogDibukaDiAplikasi() {
        assertEquals(Tujuan.DI_APLIKASI, tujuanTautan(ALAMAT_BLOG))
        assertEquals(Tujuan.DI_APLIKASI, tujuanTautan(ALAMAT_BLOG + "views/recyclerview/#7-diffutil"))
    }

    @Test
    fun situsLainDanEmailDibukaDiLuar() {
        assertEquals(Tujuan.DI_LUAR, tujuanTautan("https://developer.android.com/"))
        assertEquals(Tujuan.DI_LUAR, tujuanTautan("mailto:halo@example.com"))
    }

    @Test
    fun alamatYangMiripBlogTidakTertipu() {
        assertEquals(Tujuan.DI_LUAR, tujuanTautan("https://topekox.my.id.example.com/materi-android/"))
        assertEquals(Tujuan.DI_LUAR, tujuanTautan("https://topekox.my.id@example.com/materi-android/"))
        assertEquals(Tujuan.DI_LUAR, tujuanTautan("http://topekox.my.id/materi-android/"))
    }

    @Test
    fun skemaLainDitolak() {
        assertEquals(Tujuan.TOLAK, tujuanTautan("intent://scan/#Intent;end"))
        assertEquals(Tujuan.TOLAK, tujuanTautan("bukan alamat"))
    }
}
