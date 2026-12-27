# Proyek Mini: Aplikasi Catatan

Proyek ini menggabungkan materi Bab 5 menjadi aplikasi yang bisa kamu pakai setiap hari: menulis catatan yang tersimpan sendiri, tanpa tombol **Simpan**.

=== "Daftar"

    ![Tiga catatan dengan Ide liburan disematkan di atas](../assets/images/data-lokal/catatan-daftar.png){ width="270" }

=== "Menulis"

    ![Layar menulis catatan Resep opor dengan keyboard terbuka](../assets/images/data-lokal/catatan-tulis.png){ width="270" }

=== "Mengurutkan"

    ![Menu urutan berisi Terakhir diubah dan Judul A sampai Z](../assets/images/data-lokal/catatan-urut.png){ width="270" }

=== "Menghapus"

    ![Pesan Catatan dihapus dengan tombol Urungkan](../assets/images/data-lokal/catatan-terhapus.png){ width="270" }

=== "Gelap"

    ![Daftar catatan dengan tema gelap](../assets/images/data-lokal/catatan-gelap.png){ width="270" }

=== "Mendatar"

    ![Menulis catatan dengan HP mendatar, isinya tetap terlihat di atas keyboard](../assets/images/data-lokal/catatan-datar.png){ width="572" }

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Menyimpan catatan | [Dasar SQLite dan Room](sqlite-dan-room.md) |
| Mencari dan menyematkan | [Entity, DAO, dan Database](entity-dao-database.md) |
| Mengingat pilihan urutan | [DataStore](datastore.md) |
| Repository dan tombol Urungkan | [Repository dan ViewModel](repository-dan-viewmodel.md) |
| Menyusun semuanya | [Dependency Injection](dependency-injection.md) |
| Berpindah layar | [Navigasi](../compose/navigasi.md) |

## Rancangan

Aplikasinya punya dua layar:

```mermaid
flowchart LR
    A[LayarDaftar] -->|ketuk + atau catatan| B[LayarTulis]
    B -->|Kembali: simpan| A
    B -->|Hapus| A
    A --> C[DaftarViewModel]
    B --> D[TulisViewModel]
    C --> E[CatatanRepository]
    D --> E
    E --> F[(Room: catatan)]
    E --> G[(DataStore: urutan)]
```

| File | Tugasnya |
|---|---|
| `Catatan.kt`, `CatatanDao.kt`, `CatatanDatabase.kt` | Bentuk data dan perintah SQL |
| `CatatanRepository.kt`, `CatatanRepositoryLokal.kt` | Pintu ke Room dan DataStore |
| `ModulData.kt` | Resep untuk Hilt |
| `DaftarViewModel.kt`, `LayarDaftar.kt` | Daftar, pencarian, dan urutan |
| `TulisViewModel.kt`, `LayarTulis.kt` | Menulis dan menyimpan otomatis |
| `NavigasiCatatan.kt` | Menghubungkan kedua layar |

Sebelum menulis kode, tentukan dulu perilakunya. Pertanyaan seperti ini lebih murah dijawab sekarang daripada setelah kodenya jadi:

- Kapan catatan disimpan? **Setiap kali layarnya ditinggalkan.**
- Bagaimana kalau catatan barunya kosong? **Tidak disimpan.**
- Kalau hanya dibaca, apakah tanggalnya berubah? **Tidak.**
- Kalau salah hapus? **Bisa diurungkan.**

## 1. Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Catatan` |
| Package name | `id.belajarandroid.catatan` |
| Minimum SDK | API 24 |

Pasang plugin KSP, Room, Hilt, dan Kotlin Serialization, beserta library-nya. Semuanya sudah pernah kita pakai, jadi salin saja dari `libs.versions.toml` dan `build.gradle.kts` di [Kode lengkap](#kode-lengkap), lalu klik **Sync Now**.

Jangan lupa menulis `android:name=".AplikasiCatatan"` di `AndroidManifest.xml`.

![Panel Android berisi semua file aplikasi Catatan, dengan CatatanRepository.kt terbuka](../assets/images/data-lokal/studio-catatan-file.png)

## 2. Data

```kotlin title="Catatan.kt"
@Entity(tableName = "catatan")
data class Catatan(
    /** Dibuat aplikasi, bukan database, supaya sudah diketahui sebelum disimpan. */
    @PrimaryKey val id: String,
    val judul: String,
    val isi: String,
    val diubah: Long,
    val disematkan: Boolean = false
)
```

Di Dompet Harian, `id` berupa angka yang dibuat database. Kali ini kita memakai **UUID**, yaitu teks acak yang praktis tidak mungkin sama, misalnya `3f2b8c1e-...`.

Alasannya ada pada penyimpanan otomatis. Bayangkan pengguna menulis catatan baru, pindah ke aplikasi lain, kembali, lalu melanjutkan. Catatannya disimpan dua kali. Kalau `id` baru diketahui setelah penyimpanan pertama selesai, yang kedua bisa menjadi catatan ganda. Dengan UUID, `id`-nya sudah ada sejak layar dibuka, dan `@Upsert` selalu mengenai baris yang sama.

```kotlin title="CatatanDao.kt"
@Query(
    """
    SELECT * FROM catatan
    WHERE judul LIKE '%' || :kata || '%' OR isi LIKE '%' || :kata || '%'
    """
)
fun cari(kata: String): Flow<List<Catatan>>

@Query("UPDATE catatan SET disematkan = NOT disematkan WHERE id = :id")
suspend fun ubahSematan(id: String)
```

`NOT disematkan` membalik nilainya langsung di database, jadi catatannya tidak perlu dibaca dulu.

## 3. Repository

```kotlin title="CatatanRepositoryLokal.kt"
override fun cari(kata: String): Flow<List<Catatan>> =
    combine(dao.cari(kata.trim()), urutan) { daftar, urutan -> daftar.urutkan(urutan) }
```

Catatannya dari Room, pilihan urutannya dari DataStore. Pengurutannya ditulis sebagai fungsi biasa, supaya mudah diuji:

```kotlin title="CatatanRepository.kt"
fun List<Catatan>.urutkan(urutan: Urutan): List<Catatan> {
    val sematanDulu = compareByDescending<Catatan> { it.disematkan }
    return sortedWith(
        when (urutan) {
            Urutan.TERBARU -> sematanDulu.thenByDescending { it.diubah }
            Urutan.JUDUL -> sematanDulu.thenBy(String.CASE_INSENSITIVE_ORDER) { it.judul }
        }
    )
}
```

`compareByDescending` membandingkan sematan lebih dulu: `true` dianggap lebih besar daripada `false`, jadi yang disematkan di atas. `thenBy` baru dipakai kalau keduanya sama.

Pilihan urutan disimpan sebagai nama enum. Kalau isinya tidak dikenal, dipakai `TERBARU`:

```kotlin title="CatatanRepositoryLokal.kt"
override val urutan: Flow<Urutan> = dataStore.data.map { isi ->
    Urutan.entries.find { it.name == isi[URUTAN] } ?: Urutan.TERBARU
}
```

## 4. Menyimpan otomatis

Ini bagian terpenting proyek ini. Pertama, kapan menyimpannya?

```kotlin title="LayarTulis.kt"
// Kembali, pindah aplikasi, dan memutar HP semuanya melewati ON_STOP.
LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.simpan() }
```

`LifecycleEventEffect` menjalankan kode saat [peristiwa lifecycle](../dasar-android/activity-dan-lifecycle.md) tertentu terjadi. `ON_STOP` berarti layarnya tidak terlihat lagi. Satu baris ini menangani tombol Kembali, gestur kembali, tombol Home, dan perpindahan aplikasi.

Kedua, apa yang disimpan?

```kotlin title="TulisViewModel.kt"
fun simpan() {
    val sekarang = catatanSekarang()
    if (!siap || sekarang == tersimpan) return
    val baru = sekarang.copy(diubah = jam.sekarang())
    tersimpan = baru
    // Bukan viewModelScope: ViewModel ini bisa dihapus sebelum penyimpanan selesai.
    lingkupAplikasi.launch { repository.simpan(baru) }
}
```

`tersimpan` mengingat isi terakhir yang disimpan. Karena `Catatan` adalah `data class`, `==` membandingkan semua isinya. Kalau tidak ada yang berubah, tidak ada yang disimpan, dan tanggalnya tetap. Catatan baru yang kosong juga sama dengan nilai awalnya, jadi ikut dilewati.

### Mengapa bukan viewModelScope?

Saat pengguna menekan Kembali, layarnya ditutup dan `TulisViewModel` dihapus. Semua pekerjaan di `viewModelScope` langsung **dibatalkan**, termasuk penyimpanan yang baru dimulai. Catatannya bisa hilang.

Kami mencobanya. Dengan `viewModelScope`, catatannya hilang di unit test. Di emulator, catatannya kebetulan masih sempat tersimpan. Bug yang hanya muncul kadang-kadang seperti ini paling sulit dicari.

Solusinya, pakai lingkup yang hidup selama aplikasi hidup:

```kotlin title="ModulData.kt"
@Provides
@Singleton
fun lingkupAplikasi(): CoroutineScope = MainScope()
```

!!! warning "Jangan dipakai untuk semuanya"
    Lingkup ini tidak pernah berhenti sendiri. Pakai hanya untuk pekerjaan singkat yang **harus** selesai walau layarnya ditutup. Untuk yang lain, tetap `viewModelScope`.

### Mengambil id dari rute

Rutenya membawa `id`:

```kotlin title="NavigasiCatatan.kt"
@Serializable
data class Tulis(val id: String)
```

Hilt memberi ViewModel sebuah `SavedStateHandle` yang sudah berisi data rute itu:

```kotlin title="TulisViewModel.kt"
private val id: String = checkNotNull(savedStateHandle["id"])

init {
    viewModelScope.launch {
        repository.ambil(id)?.let { catatan ->
            tersimpan = catatan
            judul = catatan.judul
            isi = catatan.isi
        }
        siap = true
    }
}
```

Catatan lama ditemukan di database. Catatan baru tidak ditemukan, jadi kolomnya tetap kosong. Selama `siap` masih `false`, kolomnya belum bisa diisi, supaya ketikan pengguna tidak tertimpa data yang baru selesai dibaca.

## 5. Menghubungkan dua layar

```kotlin title="NavigasiCatatan.kt"
@Composable
fun NavigasiCatatan(daftarViewModel: DaftarViewModel = hiltViewModel()) {
    NavHost(navController = navController, startDestination = Daftar) {
        composable<Daftar> { /* memakai daftarViewModel */ }
        composable<Tulis> {
            LayarTulis(
                saatKembali = dropUnlessResumed { navController.popBackStack() },
                saatHapus = { catatan ->
                    if (!catatan.kosong) daftarViewModel.hapus(catatan)
                    navController.popBackStack()
                }
            )
        }
    }
}
```

`DaftarViewModel` dibuat **di luar** `NavHost`, sehingga umurnya mengikuti Activity. Itu disengaja: tombol hapus ada di layar tulis, tetapi pesan **Urungkan** muncul di layar daftar.

Saat menghapus, layar tulis juga melewati `ON_STOP`. Tanpa pencegahan, catatan yang baru dihapus akan disimpan lagi. Karena itu ada fungsi ini:

```kotlin title="TulisViewModel.kt"
/** Menghentikan penyimpanan otomatis, lalu mengembalikan catatan yang harus dihapus. */
fun lepaskan(): Catatan {
    siap = false
    return catatanSekarang()
}
```

Yang dikembalikan adalah isi terbaru di layar. Jadi, ketikan yang belum sempat disimpan pun ikut kembali saat diurungkan.

## 6. Layar

Kedua layar memakai `WindowInsets.safeDrawing`, supaya isinya tidak tertutup lubang kamera maupun keyboard:

```kotlin title="LayarTulis.kt"
Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing, // termasuk keyboard
    // ...
)
```

Judul ditulis langsung di app bar, dan isinya memakai seluruh sisa layar. Keduanya memakai `KolomPolos`, yaitu `TextField` dengan latar dan garis transparan.

!!! note "Rancangan yang gagal"
    Awalnya judul dan isi berupa dua kolom di bawah app bar. Saat HP mendatar dan keyboard terbuka, kolom isinya **tidak terlihat sama sekali**. Kami lalu membuat layarnya bisa digulir, tetapi teks panjang jadi tidak mengikuti kursor. Memindahkan judul ke app bar menyelesaikan keduanya. Selalu coba posisi mendatar dengan keyboard terbuka.

Periksa daftarnya di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi), baik saat berisi maupun kosong:

![Preview daftar berisi tiga catatan dan preview daftar kosong di Android Studio](../assets/images/data-lokal/studio-catatan.png)

Keyboard di preview muncul karena kolom pencariannya dianggap sedang dipakai. Di HP, keyboard baru muncul setelah kolomnya diketuk.

Catatan tanpa judul ditampilkan sebagai "Tanpa judul", dan isinya dibatasi tiga baris.

## 7. Mencoba di emulator

1. Tulis sebuah catatan, lalu tekan **Home** tanpa menekan Kembali. Buka lagi aplikasinya: catatannya ada.
2. Ketuk **+**, lalu langsung Kembali. Tidak ada catatan kosong yang tersimpan.
3. Sematkan satu catatan. Kartunya bergeser ke atas.
4. Ubah urutan menjadi **Judul A–Z**, tutup aplikasi, lalu buka lagi. Urutannya tetap.
5. Buka sebuah catatan, ubah judulnya, lalu hapus. Ketuk **Urungkan**: catatannya kembali dengan judul yang baru.
6. Putar HP saat sedang menulis. Tulisannya tidak hilang.

Kami menjalankan semuanya dengan mengetuk layar emulator. Untuk langkah pertama, kami juga mematikan prosesnya dengan `adb shell am kill` setelah menekan Home, dan catatannya tetap selamat. Penutupan di langkah keempat memakai `am force-stop`.

!!! warning "Yang tidak bisa diselamatkan"
    Kalau baterai habis atau aplikasi berhenti mendadak **saat masih di layar tulis**, `ON_STOP` tidak sempat terjadi. Ketikan sejak penyimpanan terakhir hilang.

## 8. Menguji

Aturan yang kita tentukan di awal sekarang menjadi test:

```kotlin title="TulisViewModelTest.kt"
@Test
fun tersimpanWalauLayarSudahDitutup() = runTest {
    val viewModel = buka("a")
    viewModel.ubahJudul("Belanja")

    viewModel.simpan()
    viewModel.viewModelScope.cancel() // yang terjadi saat layar ditutup
    advanceUntilIdle()

    assertEquals(Catatan("a", "Belanja", "", diubah = 500), repository.isi.value["a"])
}
```

Repository palsunya sengaja diberi `delay(100)` saat menyimpan. Tanpa itu, penyimpanannya selesai seketika dan bug `viewModelScope` tidak ketahuan. `advanceUntilIdle()` memajukan waktu tiruan sampai semua pekerjaan selesai, jadi test-nya tidak benar-benar menunggu.

| Test | Banyaknya | Tempat |
|---|---|---|
| `TulisViewModelTest` | 5 | Komputer |
| `DaftarViewModelTest` | 3 | Komputer |
| `AlurCatatanTest` | 1 | Emulator |

`AlurCatatanTest` memakai aplikasi sungguhan dengan database sementara: menulis, menghapus, lalu mengurungkan. Kesembilannya lolos.

## Masalah yang sering muncul

??? question "Catatan yang dihapus muncul lagi"
    Penyimpanan otomatis berjalan setelah penghapusan. Pastikan `lepaskan()` dipanggil sebelum pindah layar.

??? question "Satu catatan tersimpan dua kali"
    `id`-nya dibuat di tempat yang salah. Buat UUID saat tombol **+** ditekan, bukan saat menyimpan.

??? question "IllegalStateException: Required value was null di TulisViewModel"
    Nama di `savedStateHandle["id"]` harus sama persis dengan nama properti di rute `Tulis`.

??? question "Kolom teks tertutup keyboard"
    Pastikan `contentWindowInsets = WindowInsets.safeDrawing` ditulis di `Scaffold`, dan `innerPadding` dipakai di isinya.

## Latihan

1. Tambahkan tombol **Bagikan** di layar tulis yang mengirim catatan ke aplikasi lain.
2. Tampilkan banyaknya kata di setiap kartu, misalnya "27 Des 2026, 11.40 • 5 kata".

??? success "Jawaban nomor 1"
    Pakai [Intent](../dasar-android/intent.md) `ACTION_SEND`. Tambahkan ikon `ic_bagikan` seperti ikon lainnya, lalu:

    ```kotlin title="LayarTulis.kt"
    actions = {
        val context = LocalContext.current
        IconButton(
            onClick = { context.bagikan(judul, isi) },
            enabled = judul.isNotBlank() || isi.isNotBlank()
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_bagikan),
                contentDescription = "Bagikan catatan"
            )
        }
        // tombol hapus
    }

    private fun Context.bagikan(judul: String, isi: String) {
        val teks = listOf(judul, isi).filter { it.isNotBlank() }.joinToString("\n\n")
        val kirim = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, teks)
        }
        startActivity(Intent.createChooser(kirim, null))
    }
    ```

??? success "Jawaban nomor 2"
    ```kotlin title="Catatan.kt"
    fun banyakKata(teks: String): Int = teks.split(Regex("\\s+")).count { it.isNotEmpty() }
    ```

    ```kotlin title="LayarDaftar.kt"
    Text(text = "${tanggal(catatan.diubah)} • ${banyakKata(catatan.isi)} kata")
    ```

    `\\s+` berarti satu atau beberapa spasi maupun baris baru. `isNotEmpty()` membuang potongan kosong, sehingga teks kosong dihitung 0 kata.

## Ringkasan

- Tentukan perilaku aplikasi sebelum menulis kodenya, lalu ubah menjadi test.
- Simpan otomatis di `ON_STOP`, dan hanya kalau ada perubahan.
- Pekerjaan yang harus selesai walau layarnya ditutup membutuhkan lingkup yang lebih panjang daripada `viewModelScope`.
- UUID membuat `id` diketahui sebelum data disimpan.
- Coba aplikasi dalam posisi mendatar dengan keyboard terbuka.

Selamat, Bab 5 selesai! Sejauh ini semua data hanya ada di satu HP. Di [Bab 6](../api-firebase/index.md), aplikasi kita mulai berhubungan dengan internet.

## Kode lengkap

Klik nama file untuk melihat isinya. File tema di `ui/theme/` berasal dari template, dan `AturanMain.kt` sama seperti di [Repository dan ViewModel](repository-dan-viewmodel.md#kode-lengkap).

??? example "Catatan.kt"
    ```kotlin title="Catatan.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/Catatan.kt"
    ```

??? example "CatatanDao.kt"
    ```kotlin title="CatatanDao.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/CatatanDao.kt"
    ```

??? example "CatatanDatabase.kt"
    ```kotlin title="CatatanDatabase.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/CatatanDatabase.kt"
    ```

??? example "CatatanRepository.kt"
    ```kotlin title="CatatanRepository.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/CatatanRepository.kt"
    ```

??? example "CatatanRepositoryLokal.kt"
    ```kotlin title="CatatanRepositoryLokal.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/CatatanRepositoryLokal.kt"
    ```

??? example "Jam.kt"
    ```kotlin title="Jam.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/Jam.kt"
    ```

??? example "ModulData.kt"
    ```kotlin title="ModulData.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/ModulData.kt"
    ```

??? example "AplikasiCatatan.kt"
    ```kotlin title="AplikasiCatatan.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/AplikasiCatatan.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/MainActivity.kt"
    ```

??? example "NavigasiCatatan.kt"
    ```kotlin title="NavigasiCatatan.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/NavigasiCatatan.kt"
    ```

??? example "DaftarViewModel.kt"
    ```kotlin title="DaftarViewModel.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/DaftarViewModel.kt"
    ```

??? example "LayarDaftar.kt"
    ```kotlin title="LayarDaftar.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/LayarDaftar.kt"
    ```

??? example "TulisViewModel.kt"
    ```kotlin title="TulisViewModel.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/TulisViewModel.kt"
    ```

??? example "LayarTulis.kt"
    ```kotlin title="LayarTulis.kt"
    --8<-- "catatan/app/src/main/java/id/belajarandroid/catatan/LayarTulis.kt"
    ```

??? example "CatatanRepositoryPalsu.kt"
    ```kotlin title="CatatanRepositoryPalsu.kt"
    --8<-- "catatan/app/src/test/java/id/belajarandroid/catatan/CatatanRepositoryPalsu.kt"
    ```

??? example "TulisViewModelTest.kt"
    ```kotlin title="TulisViewModelTest.kt"
    --8<-- "catatan/app/src/test/java/id/belajarandroid/catatan/TulisViewModelTest.kt"
    ```

??? example "DaftarViewModelTest.kt"
    ```kotlin title="DaftarViewModelTest.kt"
    --8<-- "catatan/app/src/test/java/id/belajarandroid/catatan/DaftarViewModelTest.kt"
    ```

??? example "PenjalanTest.kt"
    ```kotlin title="PenjalanTest.kt"
    --8<-- "catatan/app/src/androidTest/java/id/belajarandroid/catatan/PenjalanTest.kt"
    ```

??? example "ModulPenyimpananUji.kt"
    ```kotlin title="ModulPenyimpananUji.kt"
    --8<-- "catatan/app/src/androidTest/java/id/belajarandroid/catatan/ModulPenyimpananUji.kt"
    ```

??? example "AlurCatatanTest.kt"
    ```kotlin title="AlurCatatanTest.kt"
    --8<-- "catatan/app/src/androidTest/java/id/belajarandroid/catatan/AlurCatatanTest.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "catatan/app/src/main/AndroidManifest.xml"
    ```

??? example "ic_kembali.xml"
    ```xml title="ic_kembali.xml"
    --8<-- "catatan/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "ic_pin.xml"
    ```xml title="ic_pin.xml"
    --8<-- "catatan/app/src/main/res/drawable/ic_pin.xml"
    ```

??? example "ic_pin_garis.xml"
    ```xml title="ic_pin_garis.xml"
    --8<-- "catatan/app/src/main/res/drawable/ic_pin_garis.xml"
    ```

??? example "ic_sampah.xml"
    ```xml title="ic_sampah.xml"
    --8<-- "catatan/app/src/main/res/drawable/ic_sampah.xml"
    ```

??? example "ic_tambah.xml"
    ```xml title="ic_tambah.xml"
    --8<-- "catatan/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "ic_urut.xml"
    ```xml title="ic_urut.xml"
    --8<-- "catatan/app/src/main/res/drawable/ic_urut.xml"
    ```

??? example "build.gradle.kts (paling luar)"
    ```kotlin title="build.gradle.kts (paling luar)"
    --8<-- "catatan/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "catatan/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "catatan/gradle/libs.versions.toml"
    ```

## Referensi

- [Menyimpan data dengan Room](https://developer.android.com/training/data-storage/room)
- [Lapisan data dan Repository](https://developer.android.com/topic/architecture/data-layer)
- [Coroutine yang tidak boleh dibatalkan](https://developer.android.com/kotlin/coroutines/coroutines-best-practices)
- [Lifecycle di Compose](https://developer.android.com/topic/libraries/architecture/compose)
