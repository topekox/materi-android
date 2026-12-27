package id.belajarandroid.baca

import java.net.URI

const val ALAMAT_BLOG = "https://topekox.my.id/materi-android/"
const val ALAMAT_BANTUAN = "file:///android_asset/bantuan.html"

enum class Tujuan { DI_APLIKASI, DI_LUAR, TOLAK }

// Hanya blog kita yang dibuka di dalam aplikasi.
fun tujuanTautan(alamat: String): Tujuan {
    val uri = runCatching { URI(alamat) }.getOrNull() ?: return Tujuan.TOLAK
    val blog = URI(ALAMAT_BLOG)
    val milikBlog = uri.scheme == "https" &&
        uri.host == blog.host &&
        uri.path.orEmpty().startsWith(blog.path)
    return when {
        milikBlog -> Tujuan.DI_APLIKASI
        uri.scheme in setOf("https", "http", "mailto", "tel") -> Tujuan.DI_LUAR
        else -> Tujuan.TOLAK
    }
}
