# Mengambil Data dengan Retrofit

Aplikasi Cuaca Kota sudah punya tema, dua panel, dan pengaturan yang tersimpan. Namun, angkanya masih karangan. Sekarang kita ganti dengan **cuaca sungguhan** dari internet.

Yang akan kamu pelajari:

- memberi aplikasi izin memakai internet
- menulis daftar permintaan API dengan **Retrofit**
- mengubah JSON menjadi objek Kotlin
- menampilkan keadaan menunggu, berhasil, dan gagal
- menguji kode internet tanpa internet

!!! info "Sebelum mulai"
    Baca dulu [Mengenal REST API](mengenal-rest-api.md) supaya istilah GET, parameter, JSON, dan kode status tidak asing. Kita melanjutkan proyek dari [DataStore](../data-lokal/datastore.md), dan memakai pola [Repository](../data-lokal/repository-dan-viewmodel.md) dari Bab 5.

## Hasil akhir

=== "Daftar kota"

    ![Enam kota dengan suhu dan keadaan cuaca sungguhan, serta tautan sumber data](../assets/images/api-firebase/cuaca-online.png){ width="270" }

=== "Detail"

    ![Detail Bandung dengan kelembapan, angin, dan perkiraan lima hari](../assets/images/api-firebase/cuaca-detail.png){ width="270" }

=== "Tanpa internet"

    ![Pesan Tidak bisa terhubung dengan tombol Coba lagi](../assets/images/api-firebase/cuaca-gagal.png){ width="270" }

=== "Mendatar"

    ![Daftar kota di kiri dan detail Jakarta di kanan](../assets/images/api-firebase/cuaca-datar.png){ width="572" }

## Apa itu Retrofit?

Mengirim permintaan sendiri berarti menyusun alamat, membuka sambungan, membaca teks, memeriksa kode status, lalu mengurai JSON. **Retrofit** mengerjakan semuanya. Kita cukup menulis `interface` berisi daftar permintaan.

Cara ini mirip DAO di Room. Di sana kita menulis `@Query` dan Room membuat isinya. Di sini kita menulis `@GET`, dan Retrofit yang membuat isinya.

| Library | Tugas |
|---|---|
| **Retrofit** | Mengubah fungsi Kotlin menjadi permintaan |
| **OkHttp** | Mengirim dan menerima lewat internet. Ikut terpasang bersama Retrofit |
| **kotlinx.serialization** | Mengubah JSON menjadi objek Kotlin |

Perjalanan datanya:

```mermaid
flowchart TD
    A[Layar Compose] --> B[CuacaViewModel]
    B --> C[CuacaRepository]
    C --> D[LayananCuaca: Retrofit]
    D --> E((Open-Meteo))
```

## 1. Menyiapkan proyek

Tambahkan library-nya:

```toml title="gradle/libs.versions.toml"
[versions]
kotlinxCoroutines = "1.9.0"
kotlinxSerialization = "1.8.1"
retrofit = "3.0.0"
okhttp = "4.12.0"

[libraries]
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutines" }
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinxSerialization" }
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-kotlinx-serialization = { group = "com.squareup.retrofit2", name = "converter-kotlinx-serialization", version.ref = "retrofit" }
okhttp-mockwebserver = { group = "com.squareup.okhttp3", name = "mockwebserver", version.ref = "okhttp" }

[plugins]
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

```kotlin title="build.gradle.kts (paling luar)"
plugins {
    alias(libs.plugins.kotlin.serialization) apply false
}
```

```kotlin title="app/build.gradle.kts"
plugins {
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
}
```

Potongan di atas hanya berisi tambahannya. Klik **Sync Now** setelah selesai.

`mockwebserver` adalah server tiruan untuk pengujian. Versinya disamakan dengan OkHttp yang dibawa Retrofit 3.0.0, yaitu 4.12.0.

File barunya `Kota.kt`, `JawabanCuaca.kt`, `LayananCuaca.kt`, `CuacaRepository.kt`, dan `CuacaViewModel.kt`:

![Panel Android berisi file baru, dengan isi LayananCuaca.kt terbuka](../assets/images/api-firebase/studio-cuaca-online-file.png)

### Izin internet

Tambahkan satu baris di atas `<application>`:

```xml title="AndroidManifest.xml"
<uses-permission android:name="android.permission.INTERNET" />
```

Izin ini diberikan otomatis saat aplikasi dipasang, jadi tidak ada dialog yang muncul.

!!! danger "Lupa baris ini, aplikasi langsung tertutup"
    Kami menghapusnya untuk melihat akibatnya. Aplikasi berhenti begitu dibuka, dengan pesan ini di Logcat:

    ```text
    java.lang.SecurityException: Permission denied (missing INTERNET permission?)
    ```

    Kesalahan ini tidak tertangkap oleh `catch` di ViewModel, karena terjadi di thread milik OkHttp.

## 2. Daftar kota

API cuaca tidak mengenal nama "Bandung". Ia membutuhkan **lintang** (*latitude*) dan **bujur** (*longitude*):

```kotlin title="Kota.kt"
--8<-- "cuaca-kota-online/app/src/main/java/id/belajarandroid/cuaca/Kota.kt:3:12"
```

Lintang di selatan khatulistiwa bernilai negatif. Kalau tanda minusnya tertinggal, kamu mendapat cuaca di tempat lain, tanpa pesan kesalahan apa pun.

## 3. Bentuk jawaban

Inilah jawaban server untuk satu kota, dipersingkat:

```json
{
  "elevation": 15.0,
  "current": {
    "time": "2026-12-27T11:15",
    "temperature_2m": 29.7,
    "relative_humidity_2m": 75,
    "weather_code": 53,
    "wind_speed_10m": 10.8
  },
  "daily": {
    "time": ["2026-12-27", "2026-12-28"],
    "temperature_2m_max": [29.8, 31.4]
  }
}
```

Buat class dengan susunan yang sama. Setiap `{ }` menjadi satu `data class`:

```kotlin title="JawabanCuaca.kt"
@Serializable
data class JawabanCuaca(
    @SerialName("current") val sekarang: CuacaSekarang,
    @SerialName("daily") val harian: CuacaHarian
)

@Serializable
data class CuacaSekarang(
    @SerialName("temperature_2m") val suhu: Double,
    @SerialName("relative_humidity_2m") val kelembapan: Int,
    @SerialName("weather_code") val kode: Int,
    @SerialName("wind_speed_10m") val angin: Double
)
```

| Tanda | Kegunaannya |
|---|---|
| `@Serializable` | Class ini boleh dibuat dari JSON |
| `@SerialName("temperature_2m")` | Nama di JSON, supaya nama di Kotlin bebas |

Suhunya `Double` karena server mengirim angka desimal. Kalau ditulis `Int`, pembacaannya gagal saat bertemu `29.7`.

`elevation` dan `time` tidak kita tulis karena tidak dipakai. Supaya itu diperbolehkan, ada satu pengaturan di langkah berikutnya.

## 4. Daftar permintaan

```kotlin title="LayananCuaca.kt"
interface LayananCuaca {
    @GET("v1/forecast?current=$SEKARANG&daily=temperature_2m_max&forecast_days=5&timezone=auto")
    suspend fun ambil(
        @Query("latitude") lintang: String,
        @Query("longitude") bujur: String
    ): List<JawabanCuaca>
}
```

Mari kita baca satu per satu:

- `@GET("v1/forecast...")` berisi metode dan endpoint. Bagian yang **selalu sama** boleh ditulis langsung setelah tanda tanya.
- `@Query("latitude")` menambahkan bagian yang **berubah-ubah** ke alamat.
- `suspend` berarti fungsi ini menunggu tanpa membuat layar macet. Kita memanggilnya dari coroutine.
- `List<JawabanCuaca>` adalah hasil yang kita inginkan. Retrofit mengubah JSON menjadi bentuk ini.

`SEKARANG` hanyalah teks konstan berisi nama-nama data, supaya barisnya tidak terlalu panjang.

### Membuat Retrofit

```kotlin title="LayananCuaca.kt"
private val json = Json { ignoreUnknownKeys = true }

fun buatLayananCuaca(alamat: String): LayananCuaca =
    Retrofit.Builder()
        .baseUrl(alamat)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create()

val layananCuaca: LayananCuaca by lazy { buatLayananCuaca("https://api.open-meteo.com/") }
```

| Bagian | Artinya |
|---|---|
| `ignoreUnknownKeys = true` | Abaikan data JSON yang tidak kita tulis di class |
| `baseUrl(...)` | Awal alamat. Harus diakhiri dengan `/` |
| `addConverterFactory(...)` | Cara mengubah JSON menjadi objek |
| `create()` | Membuat isi `LayananCuaca` |

`by lazy` membuat Retrofit hanya sekali, saat pertama dibutuhkan. Jangan membuatnya di setiap permintaan, karena sambungan yang sudah terbuka jadi tidak bisa dipakai ulang.

!!! tip "Alamat sebagai parameter"
    `buatLayananCuaca` menerima alamat supaya test bisa mengarahkannya ke server tiruan. Kita memakainya di langkah 8.

## 5. Mengubah jawaban menjadi data aplikasi

Jawaban server mengikuti selera pembuat API: angka kode, tanggal, dan nama yang panjang. Layar membutuhkan hal lain: "Gerimis", "Minggu", dan suhu yang dibulatkan. Karena itu, keduanya dipisah:

```kotlin title="Cuaca.kt"
fun JawabanCuaca.jadiCuaca(kota: Kota) = Cuaca(
    id = kota.id,
    kota = kota.nama,
    suhu = sekarang.suhu.roundToInt(),
    keadaan = tulisKeadaan(sekarang.kode),
    kelembapan = sekarang.kelembapan,
    angin = sekarang.angin.roundToInt(),
    perkiraan = harian.tanggal.zip(harian.suhuTertinggi) { tanggal, suhu ->
        namaHari(tanggal) to suhu.roundToInt()
    }
)
```

`zip` memasangkan dua daftar: tanggal pertama dengan suhu pertama, dan seterusnya.

Kalau suatu hari nama di API berubah, cukup `JawabanCuaca.kt` yang diperbaiki. Layar tidak ikut berubah.

Kode cuaca diterjemahkan dengan `when`:

```kotlin title="Cuaca.kt"
fun tulisKeadaan(kode: Int): String = when (kode) {
    0, 1 -> "Cerah"
    2 -> "Cerah berawan"
    3 -> "Berawan"
    in 51..57 -> "Gerimis"
    in 95..99 -> "Hujan petir"
    // ...
    else -> "Tidak diketahui"
}
```

Artinya diambil dari tabel di dokumentasi Open-Meteo. `else` menjaga aplikasi tetap berjalan kalau muncul kode baru.

## 6. Repository dan ViewModel

```kotlin title="CuacaRepository.kt"
class CuacaRepositoryOnline(private val layanan: LayananCuaca) : CuacaRepository {
    override suspend fun ambilCuaca(): List<Cuaca> {
        val jawaban = layanan.ambil(
            lintang = semuaKota.joinToString(",") { it.lintang.toString() },
            bujur = semuaKota.joinToString(",") { it.bujur.toString() }
        )
        return semuaKota.zip(jawaban) { kota, isi -> isi.jadiCuaca(kota) }
    }
}
```

Open-Meteo menerima beberapa lokasi sekaligus kalau angkanya dipisah koma. Jadi, enam kota cukup satu permintaan, bukan enam. Jawabannya berurutan sesuai kota yang dikirim.

ViewModel menyiapkan keadaan layar:

```kotlin title="CuacaViewModel.kt"
data class KeadaanCuaca(val daftar: List<Cuaca> = emptyList(), val kesalahan: String? = null)

fun ambil() {
    _keadaan.value = KeadaanCuaca()
    viewModelScope.launch {
        _keadaan.value = try {
            KeadaanCuaca(daftar = repository.ambilCuaca())
        } catch (e: IOException) {
            gagal("Tidak bisa terhubung. Periksa internet, lalu coba lagi.", e)
        } catch (e: HttpException) {
            gagal("Server menolak permintaan (kode ${e.code()}).", e)
        } catch (e: SerializationException) {
            gagal("Jawaban server tidak dikenali.", e)
        }
    }
}
```

Tiga jenis kegagalan punya penyebab yang berbeda:

| Exception | Penyebab |
|---|---|
| `IOException` | Permintaan tidak sampai, atau sambungannya terputus |
| `HttpException` | Server menjawab dengan kode selain 2xx |
| `SerializationException` | Jawabannya datang, tetapi bentuknya tidak sesuai class kita |

Fungsi `gagal` juga mencatat penyebab aslinya ke Logcat dengan `Log.w`. Pengguna membaca kalimat yang jelas, dan kita tetap bisa melihat rinciannya.

`ambil()` dipanggil di `init`, jadi datanya diambil sekali saat ViewModel dibuat. Memutar HP tidak mengulang permintaan, karena ViewModel-nya bertahan.

!!! warning "Jangan menangkap Exception secara umum"
    `catch (e: Exception)` ikut menangkap pembatalan coroutine dan kesalahan di kode kita sendiri. Akibatnya, bug terlihat seperti masalah internet. Tangkap yang memang sudah kamu kenal.

## 7. Layar

`KerangkaCuaca` sekarang menerima `KeadaanCuaca`. Kalau daftarnya kosong, yang tampil adalah pesan:

```kotlin title="LayarCuaca.kt"
if (keadaan.kesalahan == null) {
    Text(text = "Mengambil cuaca…")
} else {
    Text(text = keadaan.kesalahan, textAlign = TextAlign.Center)
    Button(onClick = saatCobaLagi) { Text(text = "Coba lagi") }
}
```

Open-Meteo meminta tautan sumber di dekat datanya. Di Compose, tautan dibuat seperti ini:

```kotlin title="LayarCuaca.kt"
Text(
    text = buildAnnotatedString {
        withLink(LinkAnnotation.Url("https://open-meteo.com/")) {
            append("Data cuaca: Open-Meteo.com")
        }
    }
)
```

Preview tidak memakai internet. Karena itu, `contohCuaca` berisi data karangan, dan ada preview khusus untuk keadaan gagal:

![Mode Split dengan preview HP terang, HP gelap, tablet, dan keadaan gagal](../assets/images/api-firebase/studio-cuaca-online.png)

Terakhir, `MainActivity` mengambil `CuacaViewModel` dan meneruskan keadaannya ke `LayarCuaca`. Kodenya ada di bagian [Kode lengkap](#kode-lengkap).

### Mencobanya

1. Klik **Run**. Tulisan "Mengambil cuaca…" muncul sebentar, lalu berganti dengan daftar kota.
2. Ketuk **Bandung** untuk melihat detailnya, lalu putar HP-mu.
3. Tutup aplikasi, matikan Wi-Fi dan data seluler, lalu buka lagi. Pesan kegagalan muncul.
4. Nyalakan internet, tunggu tersambung, lalu ketuk **Coba lagi**.

Kami menjalankan keempat langkah itu di emulator, dan daftar kotanya kembali tampil setelah tombol **Coba lagi** diketuk.

## 8. Menguji tanpa internet

Test yang memakai server asli bisa gagal hanya karena internet sedang lambat, dan suhunya selalu berubah. `MockWebServer` membuat server kecil di komputermu, dengan jawaban yang kita tentukan:

```kotlin title="CuacaRepositoryOnlineTest.kt"
@get:Rule
val server = MockWebServer()

private val repository by lazy {
    CuacaRepositoryOnline(buatLayananCuaca(server.url("/").toString()))
}

@Test
fun kodeKesalahanMenjadiHttpException() = runTest {
    server.enqueue(MockResponse().setResponseCode(500))
    try {
        repository.ambilCuaca()
        fail("Seharusnya gagal")
    } catch (e: HttpException) {
        assertEquals(500, e.code())
    }
}
```

`enqueue` menyiapkan jawaban berikutnya. Dengan cara ini, server yang rusak pun bisa ditiru kapan saja.

| Test | Yang dipastikan |
|---|---|
| `jawabanServerMenjadiCuaca` | JSON berubah menjadi data yang benar |
| `semuaKotaDikirimDalamSatuPermintaan` | Alamat dan parameternya benar |
| `kodeKesalahanMenjadiHttpException` | Kode 500 dikenali sebagai kegagalan |
| `bagianYangHilangDitolak` | Jawaban yang tidak lengkap tidak dianggap berhasil |

Jalankan semuanya dengan `./gradlew test`.

## Masalah yang sering muncul

??? question "CLEARTEXT communication ... not permitted"
    Alamatnya memakai `http://`. Ganti menjadi `https://`. Di aplikasi ini, layar hanya menampilkan "Tidak bisa terhubung", jadi penyebab aslinya harus dibaca di Logcat.

??? question "Expected start of the array '[', but had '{'"
    Fungsinya mengharapkan `List`, tetapi server mengirim satu objek. Open-Meteo mengirim daftar hanya kalau lokasinya **lebih dari satu**. Untuk satu kota, ubah hasil fungsinya menjadi `JawabanCuaca`.

??? question "Field ... is required for type ..., but it was missing"
    Ada nama di class yang tidak ada di JSON. Periksa ejaan `@SerialName`. Kalau datanya memang kadang tidak dikirim, beri nilai awal, misalnya `val angin: Double = 0.0`.

??? question "Encountered an unknown key"
    JSON berisi data yang tidak ada di class. Pastikan `ignoreUnknownKeys = true` sudah dipasang.

??? question "baseUrl must end in /"
    Tambahkan garis miring di akhir alamat: `https://api.open-meteo.com/`.

??? question "Emulator tidak tersambung ke internet"
    Buka Chrome di emulator dan coba satu situs. Kalau ikut gagal, periksa internet komputermu, lalu nyalakan ulang emulator dengan **Cold Boot** dari Device Manager.

??? question "Aplikasi versi rilis langsung tertutup"
    Saat menguji versi rilis, kami mendapat `IllegalAccessError` begitu aplikasi dibuka. Penyebabnya bukan Retrofit, tetapi baris `packageScope` bawaan template di `app/build.gradle.kts`. Setelah baris itu dihapus, versi rilisnya berjalan. Penjelasannya ada di [Versi dan Build Rilis](../rilis/versi-dan-build-rilis.md#versi-rilis-yang-langsung-tertutup).

## Latihan

1. Tambahkan kota **Medan** (lintang 3.59, bujur 98.67).
2. Tampilkan suhu yang terasa di kulit. Nama datanya `apparent_temperature`, di bagian `current`.
3. Apa yang terjadi kalau `val kelembapan: Int` diganti namanya menjadi `val lembap: Int`, sedangkan `@SerialName`-nya tetap?

??? success "Jawaban nomor 1"
    Tambahkan di `Kota.kt`:

    ```kotlin
    Kota(id = 7, nama = "Medan", lintang = 3.59, bujur = 98.67)
    ```

    Tidak ada file lain yang perlu diubah. Medan berada di utara khatulistiwa, jadi lintangnya positif.

??? success "Jawaban nomor 2"
    Minta datanya, lalu teruskan sampai ke layar:

    ```kotlin
    // LayananCuaca.kt: tambahkan di akhir SEKARANG
    "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,apparent_temperature"

    // JawabanCuaca.kt: di CuacaSekarang
    @SerialName("apparent_temperature") val terasa: Double

    // Cuaca.kt: di data class Cuaca, lalu di jadiCuaca
    val terasa: Int,
    terasa = sekarang.terasa.roundToInt(),

    // LayarCuaca.kt: di kartu DetailCuaca
    Text(text = "Terasa seperti ${tulisSuhu(cuaca.terasa, fahrenheit)}")
    ```

    `contohCuaca` untuk preview dan JSON di test juga perlu ditambah.

??? success "Jawaban nomor 3"
    Pembacaan JSON tetap berhasil, karena yang dicocokkan adalah `@SerialName`. Yang perlu disesuaikan hanya kode Kotlin yang memanggil `kelembapan`. Itulah gunanya memisahkan kedua nama.

## Ringkasan

- Aplikasi membutuhkan izin `INTERNET` di manifest.
- Retrofit mengubah `interface` berisi `@GET` dan `@Query` menjadi permintaan sungguhan.
- `@Serializable` dan `@SerialName` memetakan JSON ke class Kotlin.
- Pisahkan bentuk jawaban server dengan data yang ditampilkan.
- Permintaan internet bisa gagal, jadi siapkan keadaan menunggu, berhasil, dan gagal.
- `MockWebServer` membuat kode internet bisa diuji tanpa internet.

Aplikasi ini masih punya kekurangan: datanya tidak bisa disegarkan, dan semuanya hilang saat internet mati, walaupun tadi sudah pernah diambil. Kita perbaiki di [Menangani Loading dan Error](loading-dan-error.md).

## Kode lengkap

Klik nama file untuk melihat isinya. File yang tidak berubah ada di artikel [DataStore](../data-lokal/datastore.md#kode-lengkap).

??? example "Kota.kt"
    ```kotlin title="Kota.kt"
    --8<-- "cuaca-kota-online/app/src/main/java/id/belajarandroid/cuaca/Kota.kt"
    ```

??? example "JawabanCuaca.kt"
    ```kotlin title="JawabanCuaca.kt"
    --8<-- "cuaca-kota-online/app/src/main/java/id/belajarandroid/cuaca/JawabanCuaca.kt"
    ```

??? example "LayananCuaca.kt"
    ```kotlin title="LayananCuaca.kt"
    --8<-- "cuaca-kota-online/app/src/main/java/id/belajarandroid/cuaca/LayananCuaca.kt"
    ```

??? example "Cuaca.kt"
    ```kotlin title="Cuaca.kt"
    --8<-- "cuaca-kota-online/app/src/main/java/id/belajarandroid/cuaca/Cuaca.kt"
    ```

??? example "CuacaRepository.kt"
    ```kotlin title="CuacaRepository.kt"
    --8<-- "cuaca-kota-online/app/src/main/java/id/belajarandroid/cuaca/CuacaRepository.kt"
    ```

??? example "CuacaViewModel.kt"
    ```kotlin title="CuacaViewModel.kt"
    --8<-- "cuaca-kota-online/app/src/main/java/id/belajarandroid/cuaca/CuacaViewModel.kt"
    ```

??? example "LayarCuaca.kt"
    ```kotlin title="LayarCuaca.kt"
    --8<-- "cuaca-kota-online/app/src/main/java/id/belajarandroid/cuaca/LayarCuaca.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "cuaca-kota-online/app/src/main/java/id/belajarandroid/cuaca/MainActivity.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "cuaca-kota-online/app/src/main/AndroidManifest.xml"
    ```

??? example "CuacaTest.kt"
    ```kotlin title="CuacaTest.kt"
    --8<-- "cuaca-kota-online/app/src/test/java/id/belajarandroid/cuaca/CuacaTest.kt"
    ```

??? example "CuacaRepositoryOnlineTest.kt"
    ```kotlin title="CuacaRepositoryOnlineTest.kt"
    --8<-- "cuaca-kota-online/app/src/test/java/id/belajarandroid/cuaca/CuacaRepositoryOnlineTest.kt"
    ```

??? example "build.gradle.kts (paling luar)"
    ```kotlin title="build.gradle.kts (paling luar)"
    --8<-- "cuaca-kota-online/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "cuaca-kota-online/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "cuaca-kota-online/gradle/libs.versions.toml"
    ```

## Referensi

- [Retrofit](https://lysine.dev/retrofit/)
- [Retrofit di GitHub](https://github.com/square/retrofit)
- [Serialisasi Kotlin](https://kotlinlang.org/docs/serialization.html)
- [Menghubungkan aplikasi ke internet](https://developer.android.com/develop/connectivity/network-ops/connecting)
- [Dokumentasi Open-Meteo](https://open-meteo.com/en/docs), datanya berlisensi [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)
