# Navigasi

Aplikasi yang kita buat sampai sekarang hanya punya satu layar. Di artikel ini, kita menghubungkan beberapa layar: berpindah, membawa data, dan kembali dengan benar.

Setelah membaca artikel ini, kamu bisa:

- berpindah layar dengan Navigation Compose
- mengirim data ke layar tujuan
- membuat bilah tab di bagian bawah
- mengatur tombol kembali
- mencegah layar kosong akibat tombol yang ditekan dua kali

!!! info "Sebelum mulai"
    Baca dulu [State dan ViewModel](state-dan-viewmodel.md) dan [Dialog, Snackbar, dan App Bar](dialog-snackbar-app-bar.md). Bagian data memakai [data class](../kotlin/oop-dan-data-class.md).

## Hasil akhir

Kita membuat **Resep Dapur** dengan empat layar:

=== "Resep"

    ![Daftar lima resep dengan bilah tab Resep dan Favorit di bawah](../assets/images/compose/resep-awal.png){ width="270" }

=== "Detail"

    ![Detail Tumis Kangkung dengan tombol kembali, tanda favorit, dan tombol Mulai memasak](../assets/images/compose/resep-detail.png){ width="270" }

=== "Memasak"

    ![Langkah 2 dari 3 dengan tombol Sebelumnya dan Berikutnya](../assets/images/compose/resep-masak.png){ width="270" }

=== "Favorit"

    ![Tab Favorit berisi Tumis Kangkung](../assets/images/compose/resep-favorit.png){ width="270" }

```mermaid
flowchart LR
    A[Resep] --> C[Detail]
    B[Favorit] --> C
    C --> D[Memasak]
    D -->|Selesai| A
    A <-->|Tab| B
```

## Istilah penting

| Istilah | Artinya |
|---|---|
| **Rute** | Alamat sebuah layar |
| **NavController** | Pengemudi: menjalankan perintah pindah dan kembali |
| **NavHost** | Tempat layar yang sedang aktif ditampilkan |
| **Back stack** | Tumpukan layar yang sudah dibuka |

Back stack bekerja seperti tumpukan piring. Layar baru diletakkan di atas, dan tombol kembali mengambil yang paling atas:

```mermaid
flowchart LR
    S1["Resep"] -->|"navigate(Detail)"| S2["Resep, Detail"]
    S2 -->|"navigate(Masak)"| S3["Resep, Detail, Memasak"]
    S3 -->|"popBackStack()"| S2
```

??? question "Mengapa bukan Activity baru untuk setiap layar?"
    Bisa, seperti di [artikel Intent](../dasar-android/intent.md). Namun, setiap Activity berdiri sendiri, sehingga berbagi data dan membuat bilah tab lebih repot. Aplikasi Compose umumnya memakai satu Activity dengan banyak layar di dalamnya.

## Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Resep Dapur` |
| Package name | `id.belajarandroid.resep` |
| Minimum SDK | API 24 |

Tambahkan library `lifecycle-viewmodel-compose` seperti di [artikel State dan ViewModel](state-dan-viewmodel.md#1-tambahkan-library), lalu dua hal baru: library navigasi dan plugin serialization.

```toml title="gradle/libs.versions.toml"
[versions]
navigation = "2.9.8"

[libraries]
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation" }

[plugins]
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

```kotlin title="build.gradle.kts (folder utama)"
plugins {
    // plugin lain
    alias(libs.plugins.kotlin.serialization) apply false
}
```

```kotlin title="app/build.gradle.kts"
plugins {
    // plugin lain
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    // library lain
    implementation(libs.androidx.navigation.compose)
}
```

Tambahkan baris itu ke bagian yang sudah ada, lalu klik **Sync Now**. Versi plugin mengikuti versi Kotlin, jadi keduanya selalu cocok.

![Panel Android berisi AplikasiResep.kt, Layar.kt, MainActivity, Resep.kt, ResepViewModel.kt, dan Rute.kt](../assets/images/compose/studio-resep-file.png)

| File | Isinya |
|---|---|
| `Rute.kt` | Alamat setiap layar |
| `AplikasiResep.kt` | App bar, bilah tab, dan perpindahan layar |
| `Layar.kt` | Tampilan setiap layar |
| `ResepViewModel.kt` | Daftar favorit |
| `Resep.kt` | Data resep |

Isi lengkapnya ada di [Kode lengkap](#kode-lengkap).

??? note "Bagaimana dengan Navigation 3?"
    Google juga punya library terpisah bernama Navigation 3, dengan cara kerja yang berbeda. Artikel ini memakai Navigation Compose, yang disarankan panduan resmi untuk aplikasi yang seluruhnya memakai Compose. Saat mencari contoh di internet, periksa library mana yang dipakai.

## Membuat rute

Setiap layar punya satu rute:

```kotlin title="Rute.kt"
@Serializable
data object Beranda

@Serializable
data class Detail(val resepId: Int)
```

- `data object` dipakai untuk layar yang tidak butuh data.
- `data class` dipakai untuk layar yang butuh data. Layar Detail perlu tahu resep mana yang dibuka.
- `@Serializable` membuat rute bisa diubah menjadi teks dan disimpan, sehingga posisi pengguna tidak hilang saat aplikasi dihentikan sistem.

## NavHost: memasangkan rute dan layar

```kotlin
val navController = rememberNavController()

NavHost(navController = navController, startDestination = Beranda) {
    composable<Beranda> {
        DaftarResep(
            daftar = semuaResep,
            saatDipilih = { id -> navController.navigate(Detail(id)) }
        )
    }
    composable<Detail> { entri ->
        val rute = entri.toRoute<Detail>()
        LayarDetail(resep = cariResep(rute.resepId) /* ... */)
    }
}
```

1. `startDestination` adalah layar pertama.
2. `composable<Detail>` berarti: untuk rute `Detail`, tampilkan isi blok ini.
3. `navigate(Detail(id))` membuka layar baru di atas tumpukan.
4. `toRoute<Detail>()` membaca kembali data yang dikirim.

!!! tip "Layar tidak perlu mengenal NavController"
    `DaftarResep` hanya menerima `saatDipilih`. Layarnya jadi mudah dilihat di preview dan bisa dipakai dua kali: di tab Resep dan tab Favorit.

### Kirim id, bukan seluruh datanya

Kita mengirim `resepId`, bukan objek `Resep`. Rute sebaiknya kecil. Datanya diambil lagi di layar tujuan, sehingga selalu yang terbaru.

## App bar dan tombol kembali

App bar dibuat satu kali di luar `NavHost`. Judulnya mengikuti layar yang aktif:

```kotlin title="AplikasiResep.kt"
val entri by navController.currentBackStackEntryAsState()
val tujuan = entri?.destination
val tabAktif = Tab.entries.find { tujuan.adalah(it) }
```

`tabAktif` bernilai `null` di layar Detail dan Memasak. Karena itu, tombol kembali tampil hanya kalau `tabAktif == null`, dan bilah tab hanya kalau sebaliknya.

Tombol kembali milik Android tidak perlu diatur. `NavHost` menanganinya sendiri.

## Bilah tab

```kotlin title="AplikasiResep.kt"
NavigationBarItem(
    selected = tab == tabAktif,
    onClick = { saatDipilih(tab) },
    icon = { Icon(painter = painterResource(tab.ikon), contentDescription = null) },
    label = { Text(text = tab.nama) }
)
```

Berpindah tab butuh pengaturan tambahan:

```kotlin title="AplikasiResep.kt"
private fun NavHostController.pindahTab(tab: Tab) {
    navigate(tab.rute) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
```

| Pengaturan | Gunanya |
|---|---|
| `popUpTo(...)` | Membuang tumpukan sampai layar pertama, supaya tab tidak menumpuk |
| `saveState` | Menyimpan keadaan tab yang ditinggalkan, misalnya posisi guliran |
| `launchSingleTop` | Tidak membuka layar yang sama dua kali |
| `restoreState` | Mengembalikan keadaan yang disimpan |

Kami menguji dengan menggulir daftar, pindah ke Favorit, lalu menekan tab Resep:

| | Tanpa pengaturan | Dengan pengaturan |
|---|---|---|
| Posisi daftar | Kembali ke atas | Tetap |
| Tombol kembali | Menelusuri setiap tab yang pernah dibuka | Dari Favorit langsung ke Resep |

## Kembali beberapa layar sekaligus

Setelah selesai memasak, pengguna seharusnya kembali ke daftar, bukan ke Detail:

```kotlin title="AplikasiResep.kt"
navController.popBackStack(route = Beranda, inclusive = false)
```

Semua layar di atas `Beranda` dibuang. `inclusive = false` berarti `Beranda` sendiri tidak ikut dibuang.

## Mencegah ketukan ganda

Orang sering menekan tombol dua kali dengan cepat. Tanpa pengaman, ini yang terjadi saat diuji:

| Ditekan dua kali | Akibatnya |
|---|---|
| Nama resep | Detail terbuka dua kali, jadi harus kembali dua kali |
| Tombol kembali | Layar pertama bisa ikut terbuang, dan isinya **kosong** |

![Layar Resep Dapur kosong, hanya ada judul dan bilah tab](../assets/images/compose/resep-kosong.png){ width="270" }

**Saat membuka layar**, pakai `launchSingleTop`:

```kotlin
navController.navigate(Detail(id)) { launchSingleTop = true }
```

**Di tombol dalam layar**, pakai `dropUnlessResumed`. Ketukan diabaikan kalau layarnya sudah mulai ditinggalkan:

```kotlin
LayarMasak(
    resep = cariResep(entri.toRoute<Masak>().resepId),
    saatSelesai = dropUnlessResumed {
        navController.popBackStack(route = Beranda, inclusive = false)
    }
)
```

**Di app bar**, `dropUnlessResumed` tidak cukup. App bar berada di luar `NavHost`, jadi yang diperiksa adalah Activity, yang selalu aktif. Waktu diuji, dua ketukan dari Memasak tetap melompati Detail. Periksa layarnya secara langsung:

```kotlin title="AplikasiResep.kt" hl_lines="3"
IconButton(
    onClick = {
        if (entri?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
            navController.popBackStack()
        }
    }
)
```

Layar baru dianggap `RESUMED` setelah animasi perpindahannya selesai. Arti keadaan ini ada di [Activity dan Lifecycle](../dasar-android/activity-dan-lifecycle.md).

## ViewModel untuk beberapa layar

Favorit dipakai di layar Detail dan tab Favorit, jadi `ViewModel`-nya harus sama:

| `viewModel()` dipanggil | Hasilnya |
|---|---|
| Di luar `NavHost` | Satu untuk seluruh aplikasi |
| Di dalam `composable<...>` | Satu untuk setiap layar, dibuang saat layarnya ditutup |

Karena itu, kita mengambilnya di `AplikasiResep`, lalu membagikan nilainya:

```kotlin title="AplikasiResep.kt"
@Composable
fun AplikasiResep(viewModel: ResepViewModel = viewModel()) {
    val favorit by viewModel.favorit.collectAsStateWithLifecycle()
    KerangkaAplikasi(favorit = favorit, saatFavorit = viewModel::ubahFavorit)
}
```

Dengan memisahkan `KerangkaAplikasi`, seluruh aplikasi bisa dilihat di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi) tanpa `ViewModel`:

![Mode Split: kode NavHost di kiri dan preview daftar resep dengan bilah tab di kanan](../assets/images/compose/studio-resep.png)

Favorit disimpan lewat `SavedStateHandle`, sehingga bertahan saat aplikasi dihentikan sistem. Datanya tetap hilang kalau aplikasi ditutup dari daftar aplikasi terakhir. Penyimpanan permanen dibahas di Bab 5.

## Mencoba di emulator

Klik **Run**, lalu coba:

| Langkah | Yang seharusnya terjadi |
|---|---|
| Buka **Tumis Kangkung**, lalu tekan tanda hati | Muncul di tab Favorit |
| Tekan **Mulai memasak**, lalu **Berikutnya** | Langkah 2 dari 3 |
| Putar HP | Tetap di langkah 2 |
| Tekan tombol kembali | Kembali ke Detail |
| Selesaikan semua langkah | Kembali ke tab Resep |
| Tekan tombol kembali dua kali dengan cepat | Hanya mundur satu layar |

Kami juga menghentikan aplikasi seperti yang dilakukan sistem saat memori penuh. Setelah dibuka lagi, layar Memasak tetap di langkah 2.

## Masalah yang sering muncul

??? question "Serializer for class 'Detail' is not found"
    Periksa `@Serializable` di atas rutenya dan plugin serialization di `app/build.gradle.kts`, lalu sync ulang.

??? question "Destination with route ... cannot be found"
    Rutenya belum didaftarkan. Tambahkan `composable<NamaRute>` di dalam `NavHost`.

??? question "Preview menampilkan Render problem"
    `ViewModel` yang memakai `SavedStateHandle` tidak bisa dibuat di preview. Pisahkan tampilannya seperti `KerangkaAplikasi`, lalu isi nilainya langsung.

??? question "Tab tidak terpilih setelah berpindah"
    Bandingkan tujuan dengan `hasRoute`, bukan dengan teks yang ditulis sendiri.

??? question "Layar terus terbuka berulang kali"
    `navigate` dipanggil langsung di badan composable, sehingga berjalan setiap kali digambar ulang. Panggil dari `onClick`.

## Latihan

1. Tambahkan tab **Tentang** yang berisi nama dan versi aplikasi.
2. Tampilkan daftar langkah di layar Detail. Kalau sebuah langkah ditekan, mulai memasak dari langkah itu.
3. Buat layar bergeser dari samping saat berpindah.

??? success "Contoh jawaban nomor 1"
    Rute dan tabnya:

    ```kotlin
    @Serializable
    data object Tentang
    ```

    ```kotlin
    TENTANG(Tentang, "Tentang", R.drawable.ic_favorit_garis)
    ```

    Lalu layarnya di `NavHost`:

    ```kotlin
    composable<Tentang> {
        Text(text = "Resep Dapur 1.0", modifier = Modifier.padding(16.dp))
    }
    ```

    Ganti ikonnya dengan yang lebih cocok lewat **Vector Asset**. Bilah tab tidak perlu diubah, karena isinya mengikuti `Tab.entries`.

??? success "Contoh jawaban nomor 2"
    Beri rute nilai tambahan yang boleh dikosongkan:

    ```kotlin
    @Serializable
    data class Masak(val resepId: Int, val langkahAwal: Int = 0)
    ```

    Ubah `saatMasak` di `LayarDetail` menjadi `(Int) -> Unit`. Tombolnya memanggil `saatMasak(0)`, dan daftarnya:

    ```kotlin
    resep.langkah.forEachIndexed { nomor, langkah ->
        Text(
            text = "${nomor + 1}. $langkah",
            modifier = Modifier
                .fillMaxWidth()
                .clickable { saatMasak(nomor) }
                .padding(vertical = 12.dp)
        )
    }
    ```

    Tambahkan parameter `langkahAwal: Int = 0` di `LayarMasak`, lalu pakai sebagai nilai awal:

    ```kotlin
    var nomor by rememberSaveable { mutableIntStateOf(langkahAwal) }
    ```

    Terakhir, sambungkan di `NavHost`:

    ```kotlin
    saatMasak = { langkah ->
        navController.navigate(Masak(rute.resepId, langkah)) { launchSingleTop = true }
    }
    ```

    ```kotlin
    val rute = entri.toRoute<Masak>()
    LayarMasak(
        resep = cariResep(rute.resepId),
        langkahAwal = rute.langkahAwal,
        // parameter lain
    )
    ```

??? success "Contoh jawaban nomor 3"
    ```kotlin
    NavHost(
        navController = navController,
        startDestination = Beranda,
        modifier = modifier,
        enterTransition = { slideIntoContainer(SlideDirection.Start) },
        exitTransition = { slideOutOfContainer(SlideDirection.Start) },
        popEnterTransition = { slideIntoContainer(SlideDirection.End) },
        popExitTransition = { slideOutOfContainer(SlideDirection.End) }
    ) {
        // isi yang sama
    }
    ```

    Import-nya `androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection`. Dua baris `pop` mengatur arah saat kembali.

## Ringkasan

- Rute adalah alamat layar. Pakai `data object`, atau `data class` kalau perlu membawa data.
- `navigate` menambah layar ke tumpukan, dan `popBackStack` membuangnya.
- Kirim id, lalu ambil datanya di layar tujuan.
- Tab memakai `popUpTo`, `saveState`, dan `restoreState` supaya tidak menumpuk dan keadaannya tersimpan.
- Uji tombol dengan ketukan ganda, terutama tombol kembali di app bar.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "Rute.kt"
    ```kotlin title="Rute.kt"
    --8<-- "resep-dapur/app/src/main/java/id/belajarandroid/resep/Rute.kt"
    ```

??? example "Resep.kt"
    ```kotlin title="Resep.kt"
    --8<-- "resep-dapur/app/src/main/java/id/belajarandroid/resep/Resep.kt"
    ```

??? example "ResepViewModel.kt"
    ```kotlin title="ResepViewModel.kt"
    --8<-- "resep-dapur/app/src/main/java/id/belajarandroid/resep/ResepViewModel.kt"
    ```

??? example "AplikasiResep.kt"
    ```kotlin title="AplikasiResep.kt"
    --8<-- "resep-dapur/app/src/main/java/id/belajarandroid/resep/AplikasiResep.kt"
    ```

??? example "Layar.kt"
    ```kotlin title="Layar.kt"
    --8<-- "resep-dapur/app/src/main/java/id/belajarandroid/resep/Layar.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "resep-dapur/app/src/main/java/id/belajarandroid/resep/MainActivity.kt"
    ```

??? example "ResepViewModelTest.kt"
    ```kotlin title="ResepViewModelTest.kt"
    --8<-- "resep-dapur/app/src/test/java/id/belajarandroid/resep/ResepViewModelTest.kt"
    ```

??? example "ic_resep.xml"
    ```xml title="res/drawable/ic_resep.xml"
    --8<-- "resep-dapur/app/src/main/res/drawable/ic_resep.xml"
    ```

??? example "ic_favorit.xml"
    ```xml title="res/drawable/ic_favorit.xml"
    --8<-- "resep-dapur/app/src/main/res/drawable/ic_favorit.xml"
    ```

??? example "ic_favorit_garis.xml"
    ```xml title="res/drawable/ic_favorit_garis.xml"
    --8<-- "resep-dapur/app/src/main/res/drawable/ic_favorit_garis.xml"
    ```

??? example "ic_kembali.xml"
    ```xml title="res/drawable/ic_kembali.xml"
    --8<-- "resep-dapur/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "build.gradle.kts (folder utama)"
    ```kotlin title="build.gradle.kts (folder utama)"
    --8<-- "resep-dapur/build.gradle.kts"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "resep-dapur/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "resep-dapur/gradle/libs.versions.toml"
    ```

## Referensi

- [Navigasi dengan Compose](https://developer.android.com/develop/ui/compose/navigation)
- [Navigation 3](https://developer.android.com/guide/navigation/navigation-3)
- [Bilah navigasi](https://developer.android.com/develop/ui/compose/components/navigation-bar)
