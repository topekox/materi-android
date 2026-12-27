# Tema dan Ukuran Layar

Aplikasi kita sudah berfungsi, tetapi warnanya masih bawaan template, dan tampilannya hanya dirancang untuk HP tegak. Di artikel ini, kita memberinya warna sendiri, tema gelap, dan tata letak yang menyesuaikan lebar layar.

Setelah membaca artikel ini, kamu bisa:

- membuat warna, huruf, dan bentuk sendiri
- memilih pasangan warna yang mudah dibaca
- memberi pilihan tema terang, gelap, dan warna dari wallpaper
- menampilkan dua panel di layar lebar
- menghindari isi yang tertutup kamera depan

!!! info "Sebelum mulai"
    Artikel ini memakai [state](state-dan-viewmodel.md), [dialog](dialog-snackbar-app-bar.md), dan [LazyColumn](daftar-lazy.md).

## Hasil akhir

Kita membuat **Cuaca Kota**. Angka cuacanya hanya contoh, bukan cuaca sebenarnya.

=== "Terang"

    ![Daftar enam kota dengan suhu, latar terang kebiruan](../assets/images/compose/cuaca-awal.png){ width="270" }

=== "Detail"

    ![Detail Bandung dengan kartu biru, kelembapan, angin, dan perkiraan](../assets/images/compose/cuaca-detail.png){ width="270" }

=== "Pilihan tema"

    ![Dialog Tampilan dengan pilihan Ikuti sistem, Terang, Gelap, dan sakelar warna wallpaper](../assets/images/compose/cuaca-dialog.png){ width="270" }

=== "Gelap"

    ![Daftar kota dengan latar gelap](../assets/images/compose/cuaca-gelap.png){ width="270" }

=== "Mendatar"

    ![Daftar kota di kiri dan detail Bandung di kanan, bersebelahan](../assets/images/compose/cuaca-datar.png){ width="572" }

## Apa itu tema?

Tema adalah kumpulan keputusan tampilan di satu tempat. Setiap komponen Material mengambil gayanya dari sana, sehingga mengganti satu nilai mengubah seluruh aplikasi.

| Bagian | Isinya | Cara memakainya |
|---|---|---|
| Warna | Sekitar 30 peran warna | `MaterialTheme.colorScheme.primary` |
| Huruf | 15 gaya tulisan | `MaterialTheme.typography.titleLarge` |
| Bentuk | Lengkungan sudut | `MaterialTheme.shapes.large` |

```mermaid
flowchart LR
    A[Color.kt] --> D[Theme.kt]
    B[Type.kt] --> D
    C[Shape.kt] --> D
    D --> E[Seluruh aplikasi]
```

## Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Cuaca Kota` |
| Package name | `id.belajarandroid.cuaca` |
| Minimum SDK | API 24 |

Tambahkan satu library untuk membaca ukuran jendela, lalu klik **Sync Now**:

```toml title="gradle/libs.versions.toml"
[libraries]
androidx-compose-material3-adaptive = { group = "androidx.compose.material3.adaptive", name = "adaptive" }
```

```kotlin title="app/build.gradle.kts"
dependencies {
    // library lain
    implementation(libs.androidx.compose.material3.adaptive)
}
```

Versinya tidak ditulis karena sudah diatur oleh Compose BOM.

![Panel Android berisi Color.kt, Shape.kt, Theme.kt, dan Type.kt di folder ui.theme](../assets/images/compose/studio-cuaca-file.png)

Folder `ui.theme` sudah dibuat oleh template. Kita hanya menambahkan `Shape.kt`. Isi lengkapnya ada di [Kode lengkap](#kode-lengkap).

## Warna

### Peran, bukan nama warna

Material tidak bertanya "warnanya biru atau merah?", tetapi "warnanya untuk apa?"

| Peran | Dipakai untuk |
|---|---|
| `primary` | Tombol utama dan bagian terpenting |
| `secondary` | Bagian pendukung |
| `tertiary` | Aksen pembeda |
| `surface` | Latar layar |
| `surfaceContainer...` | Latar kartu dan dialog |
| `error` | Kesalahan dan tindakan berbahaya |

Karena memakai peran, kode layar tidak perlu tahu temanya terang atau gelap. Nilai di balik perannya yang berganti.

### Aturan berpasangan

Setiap latar punya pasangan `on...` untuk tulisan dan ikon di atasnya:

| Latar | Tulisan di atasnya |
|---|---|
| `primary` | `onPrimary` |
| `primaryContainer` | `onPrimaryContainer` |
| `surface` | `onSurface` |

```kotlin title="LayarCuaca.kt"
Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    )
) { /* ... */ }
```

Jangan mencampur pasangan, misalnya tulisan `primaryContainer` di atas `tertiaryContainer`. Warnanya bisa terlalu mirip sampai sulit dibaca.

!!! warning "Hindari warna langsung di layar"
    `Color.White` di dalam composable tetap putih di tema gelap. Akibatnya, tulisan putih bisa berada di atas latar putih. Tulis nilai warna hanya di `Color.kt`.

### Membuat warna sendiri

```kotlin title="Color.kt"
val WarnaTerang = lightColorScheme(
    primary = Color(0xFF00658E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC7E7FF),
    onPrimaryContainer = Color(0xFF001E2E),
    // peran lain
)
```

`0xFF00658E` dibaca per dua huruf: `FF` tidak tembus pandang, lalu `00` merah, `65` hijau, dan `8E` biru.

Peran yang tidak diisi memakai bawaan Material yang agak ungu. Supaya serasi, isi juga keluarga `surface`. Kamu tidak perlu memilih semuanya sendiri: [Material Theme Builder](https://material-foundation.github.io/material-theme-builder/) membuat satu set lengkap dari satu warna.

### Menguji warna

Keterbacaan bisa dihitung. **Kontras** 4,5 banding 1 adalah batas minimum yang umum dipakai untuk tulisan biasa. Kita bisa memeriksanya dengan unit test, tanpa emulator:

```kotlin title="KontrasWarnaTest.kt"
private fun kontras(a: Color, b: Color): Float {
    val terang = maxOf(a.luminance(), b.luminance())
    val gelap = minOf(a.luminance(), b.luminance())
    return (terang + 0.05f) / (gelap + 0.05f)
}
```

`luminance()` menghitung seberapa terang sebuah warna. Semua pasangan yang diuji di Cuaca Kota lolos. Kalau nanti kamu mengganti warna dan hasilnya sulit dibaca, test ini yang memberi tahu.

## Huruf dan bentuk

Mulai dari bawaan, lalu ubah yang perlu saja dengan `copy`:

```kotlin title="Type.kt"
private val bawaan = Typography()

val Typography = Typography(
    displayLarge = bawaan.displayLarge.copy(fontWeight = FontWeight.Light),
    titleLarge = bawaan.titleLarge.copy(fontWeight = FontWeight.SemiBold)
)
```

```kotlin title="Shape.kt"
val Bentuk = Shapes(
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)
```

`Card` memakai `medium` secara bawaan, jadi semua kartu langsung ikut berubah.

## Menyatukan tema

```kotlin title="Theme.kt" hl_lines="4 8 13 14 15"
@Composable
fun CuacaKotaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> { /* warna wallpaper */ }
        darkTheme -> WarnaGelap
        else -> WarnaTerang
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Bentuk,
        content = content
    )
}
```

!!! warning "Warnamu tidak muncul?"
    Template Android Studio mengisi `dynamicColor = true`. Di Android 12 ke atas, warna wallpaper pengguna **menggantikan** warna di `Color.kt`. Ubah menjadi `false` kalau warna aplikasimu harus selalu sama.

| Warna dinamis | Cocok untuk |
|---|---|
| Mati | Aplikasi dengan warna merek sendiri |
| Menyala | Aplikasi yang ingin menyatu dengan HP penggunanya |

![Detail Bandung dengan warna ungu kebiruan yang diambil dari wallpaper](../assets/images/compose/cuaca-dinamis.png){ width="270" }

## Pilihan tema untuk pengguna

Sediakan tiga pilihan, dengan **Ikuti sistem** sebagai awalnya:

```kotlin title="MainActivity.kt"
var tema by rememberSaveable { mutableStateOf(PilihanTema.SISTEM) }

val gelap = when (tema) {
    PilihanTema.SISTEM -> isSystemInDarkTheme()
    PilihanTema.TERANG -> false
    PilihanTema.GELAP -> true
}

CuacaKotaTheme(darkTheme = gelap, dynamicColor = warnaDinamis) { /* ... */ }
```

Pilihannya disimpan **di atas** `CuacaKotaTheme`, karena temanya sendiri yang memakai nilai itu.

`rememberSaveable` membuatnya bertahan saat HP diputar, tetapi belum bertahan setelah aplikasi ditutup. Menyimpannya secara permanen dibahas di Bab 5.

### Ikon status bar ikut disesuaikan

Ada satu jebakan. HP memakai tema terang, lalu pengguna memilih **Gelap** di aplikasi. Jam dan sinyal tetap hitam, sehingga hilang di latar gelap:

![Aplikasi gelap, tetapi jam dan sinyal hampir tidak terlihat](../assets/images/compose/cuaca-status-salah.png){ width="270" }

`enableEdgeToEdge()` hanya melihat tema HP. Beri tahu tema aplikasinya:

```kotlin title="MainActivity.kt"
LaunchedEffect(gelap) {
    val gaya = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { gelap }
    enableEdgeToEdge(statusBarStyle = gaya, navigationBarStyle = gaya)
}
```

`Color` di sini adalah `android.graphics.Color`, bukan `Color` milik Compose.

## Menyesuaikan lebar layar

### Ukur jendelanya, bukan perangkatnya

Pertanyaan "ini HP atau tablet?" tidak cukup. HP bisa diputar, HP lipat bisa dibuka, dan di tablet aplikasi bisa berbagi layar. Yang penting adalah **lebar jendela** yang tersedia saat ini:

| Kelas lebar | Ukuran | Contoh |
|---|---|---|
| Compact | Di bawah 600 dp | HP tegak |
| Medium | 600 sampai 839 dp | Tablet kecil tegak |
| Expanded | 840 dp ke atas | Tablet mendatar, banyak HP mendatar |

Masih ada kelas yang lebih lebar untuk layar desktop, mulai 1200 dp.

```kotlin title="LayarCuaca.kt"
val ukuran = currentWindowAdaptiveInfo().windowSizeClass
val duaPanel = ukuran.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
```

Saat HP diputar atau jendelanya ditarik, nilainya ikut berubah.

!!! note "Mengunci layar tegak bukan jalan keluar"
    Untuk aplikasi dengan target Android 16, sistem mengabaikan kuncian orientasi di layar yang sisi terpendeknya 600 dp atau lebih. Mulai target Android 17, pengecualian sementaranya juga tidak tersedia. Game termasuk yang dikecualikan.

### Satu atau dua panel

```kotlin title="LayarCuaca.kt"
if (duaPanel) {
    val tampil = terpilih ?: semuaCuaca.first()
    Row(modifier = isi) {
        DaftarKota(/* ... */ modifier = Modifier.weight(2f))
        VerticalDivider()
        DetailCuaca(cuaca = tampil, modifier = Modifier.weight(3f))
    }
} else if (terpilih != null) {
    DetailCuaca(cuaca = terpilih, modifier = isi)
} else {
    DaftarKota(/* ... */)
}
```

- `DaftarKota` dan `DetailCuaca` ditulis sekali, lalu disusun berbeda.
- Di layar lebar, panel kanan tidak boleh kosong. Karena itu, kota pertama dipakai kalau belum ada yang dipilih.
- `idTerpilih` disimpan dengan `rememberSaveable`. Kota yang dibuka tetap sama setelah HP diputar.

Tombol kembali hanya dibutuhkan di satu panel:

```kotlin
BackHandler(enabled = hanyaDetail) { idTerpilih = null }
```

`BackHandler` menangkap tombol kembali milik Android. Tanpa ini, menekannya di layar detail akan menutup aplikasi.

??? note "Mengapa tidak memakai Navigation?"
    Bisa, tetapi di layar lebar daftar dan detail tampil bersamaan, jadi tidak ada perpindahan layar. Untuk dua keadaan sederhana ini, satu `idTerpilih` sudah cukup. Untuk banyak layar, pakai cara di [Navigasi](navigasi.md).

### Lubang kamera

Di posisi mendatar, kamera depan berada di samping dan bisa menutupi tulisan. `safeDrawing` memberi jarak dari status bar, keyboard, dan lubang kamera sekaligus:

```kotlin title="LayarCuaca.kt"
Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
        TopAppBar(
            windowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal + WindowInsetsSides.Top
            ),
            // parameter lain
        )
    }
)
```

!!! tip "Mencobanya di emulator"
    Emulator bisa berpura-pura punya lubang kamera. Aktifkan **Developer options**, lalu pilih **Display cutout**.

### Melihat semua ukuran sekaligus

Beberapa preview menampilkan HP, tema gelap, dan tablet berdampingan di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi):

```kotlin title="LayarCuaca.kt"
@Preview(name = "HP", widthDp = 360, heightDp = 560)
@Preview(name = "HP gelap", widthDp = 360, heightDp = 560, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HpPreview() { /* ... */ }

@Preview(name = "Tablet", widthDp = 840, heightDp = 560)
@Composable
private fun TabletPreview() { /* ... */ }
```

![Preview HP terang, HP gelap, dan tablet dua panel di Android Studio](../assets/images/compose/studio-cuaca.png)

## Mencoba di emulator

Klik **Run**, lalu coba:

| Langkah | Yang seharusnya terjadi |
|---|---|
| Buka **Bandung**, lalu putar HP | Daftar dan detail Bandung bersebelahan |
| Pilih **Surabaya**, lalu putar kembali | Detail Surabaya memenuhi layar |
| Tekan tombol kembali | Kembali ke daftar |
| Pilih tema **Gelap** | Layar gelap, jam di status bar menjadi putih |
| Nyalakan **Warna dari wallpaper** | Warna aplikasi berganti (Android 12 ke atas) |

Coba juga ukuran huruf terbesar di Pengaturan HP. Saat diuji dengan huruf dua kali lipat, tulisan di layar detail tetap terbaca dan tidak terpotong.

## Masalah yang sering muncul

??? question "Warna di Color.kt tidak berpengaruh"
    `dynamicColor` masih `true`, atau layarnya tidak dibungkus temamu.

??? question "Sebagian tulisan hilang di tema gelap"
    Ada warna yang ditulis langsung, misalnya `Color.Black`. Ganti dengan peran dari `MaterialTheme.colorScheme`.

??? question "Kartu masih bernuansa ungu"
    Peran `surfaceContainer` dan keluarganya belum diisi. Lengkapi di `Color.kt`.

??? question "Unresolved reference: currentWindowAdaptiveInfo"
    Library `adaptive` belum ditambahkan atau belum di-sync.

??? question "HP mendatar menampilkan dua panel. Apakah itu salah?"
    Tidak. Lebarnya memang cukup. Kalau tidak cocok untuk aplikasimu, naikkan batasnya ke `WIDTH_DP_EXPANDED_LOWER_BOUND`, atau periksa juga tingginya.

## Latihan

1. Ganti warna utama menjadi hijau, lalu jalankan `KontrasWarnaTest`.
2. Tambahkan tema **Hitam pekat** dengan latar hitam murni.
3. Di jendela 840 dp ke atas, buat panel detail lebih lebar.

??? success "Contoh jawaban nomor 1"
    | Peran | Terang | Gelap |
    |---|---|---|
    | `primary` | `0xFF2C6A46` | `0xFF95D5A8` |
    | `onPrimary` | `0xFFFFFFFF` | `0xFF00391D` |
    | `primaryContainer` | `0xFFB0F1C3` | `0xFF0F5130` |
    | `onPrimaryContainer` | `0xFF00210F` | `0xFFB0F1C3` |

    Kedua test tetap lolos dengan warna ini.

??? success "Contoh jawaban nomor 2"
    Tambahkan `HITAM("Hitam pekat")` ke `PilihanTema`. Di `CuacaKotaTheme`, tambahkan parameter `hitamPekat: Boolean = false` dan satu cabang **sebelum** `darkTheme`:

    ```kotlin
    darkTheme && hitamPekat -> WarnaGelap.copy(background = Color.Black, surface = Color.Black)
    darkTheme -> WarnaGelap
    ```

    Lalu di `MainActivity`:

    ```kotlin
    PilihanTema.GELAP, PilihanTema.HITAM -> true
    ```

    ```kotlin
    CuacaKotaTheme(
        darkTheme = gelap,
        dynamicColor = warnaDinamis,
        hitamPekat = tema == PilihanTema.HITAM
    )
    ```

    Dialognya tidak perlu diubah, karena isinya mengikuti `PilihanTema.entries`. Kalau warna wallpaper menyala, warna itu tetap didahulukan.

??? success "Contoh jawaban nomor 3"
    Di `LayarCuaca`:

    ```kotlin
    val sangatLebar = ukuran.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)

    KerangkaCuaca(
        duaPanel = duaPanel,
        saatBukaTema = saatBukaTema,
        bagianDetail = if (sangatLebar) 5f else 3f
    )
    ```

    Tambahkan parameter `bagianDetail: Float = 3f` di `KerangkaCuaca`, lalu pakai `Modifier.weight(bagianDetail)` untuk `DetailCuaca`.

## Ringkasan

- Tema menyimpan warna, huruf, dan bentuk di satu tempat.
- Pilih warna berdasarkan perannya, dan selalu pakai pasangan `on...`.
- Matikan `dynamicColor` kalau warnamu harus selalu sama.
- Kalau tema aplikasi bisa berbeda dari tema HP, sesuaikan juga ikon status bar.
- Tentukan tata letak dari lebar jendela, bukan dari jenis perangkat.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "Color.kt"
    ```kotlin title="ui/theme/Color.kt"
    --8<-- "cuaca-kota/app/src/main/java/id/belajarandroid/cuaca/ui/theme/Color.kt"
    ```

??? example "Type.kt"
    ```kotlin title="ui/theme/Type.kt"
    --8<-- "cuaca-kota/app/src/main/java/id/belajarandroid/cuaca/ui/theme/Type.kt"
    ```

??? example "Shape.kt"
    ```kotlin title="ui/theme/Shape.kt"
    --8<-- "cuaca-kota/app/src/main/java/id/belajarandroid/cuaca/ui/theme/Shape.kt"
    ```

??? example "Theme.kt"
    ```kotlin title="ui/theme/Theme.kt"
    --8<-- "cuaca-kota/app/src/main/java/id/belajarandroid/cuaca/ui/theme/Theme.kt"
    ```

??? example "Cuaca.kt"
    ```kotlin title="Cuaca.kt"
    --8<-- "cuaca-kota/app/src/main/java/id/belajarandroid/cuaca/Cuaca.kt"
    ```

??? example "PilihanTema.kt"
    ```kotlin title="PilihanTema.kt"
    --8<-- "cuaca-kota/app/src/main/java/id/belajarandroid/cuaca/PilihanTema.kt"
    ```

??? example "LayarCuaca.kt"
    ```kotlin title="LayarCuaca.kt"
    --8<-- "cuaca-kota/app/src/main/java/id/belajarandroid/cuaca/LayarCuaca.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "cuaca-kota/app/src/main/java/id/belajarandroid/cuaca/MainActivity.kt"
    ```

??? example "KontrasWarnaTest.kt"
    ```kotlin title="KontrasWarnaTest.kt"
    --8<-- "cuaca-kota/app/src/test/java/id/belajarandroid/cuaca/KontrasWarnaTest.kt"
    ```

??? example "ic_tema.xml"
    ```xml title="res/drawable/ic_tema.xml"
    --8<-- "cuaca-kota/app/src/main/res/drawable/ic_tema.xml"
    ```

??? example "ic_kembali.xml"
    ```xml title="res/drawable/ic_kembali.xml"
    --8<-- "cuaca-kota/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "cuaca-kota/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "cuaca-kota/gradle/libs.versions.toml"
    ```

## Referensi

- [Material Design 3 di Compose](https://developer.android.com/develop/ui/compose/designsystems/material3)
- [Kelas ukuran jendela](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes)
- [Perubahan perilaku Android 16](https://developer.android.com/about/versions/16/behavior-changes-16)
- [Perubahan perilaku Android 17](https://developer.android.com/about/versions/17/behavior-changes-17)
