# Komponen Dasar dan Input

Sampai sekarang pengguna hanya bisa menekan tombol. Di artikel ini, mereka mulai **mengisi**: mengetik nama, memilih ukuran, mencentang tambahan, dan menggeser tingkat manis.

Setelah membaca artikel ini, kamu bisa:

- mengatur gaya teks dan memilih jenis tombol yang tepat
- menambahkan ikon yang ramah pembaca layar
- membuat kolom teks dengan keyboard yang sesuai
- memakai radio, centang, sakelar, dan slider
- memeriksa isian dan menampilkan pesan error

!!! info "Sebelum mulai"
    Artikel ini memakai state dari [Composable dan Preview](composable-dan-preview.md) serta `Row`, `Column`, dan `weight` dari [Layout](layout.md).

## Hasil akhir

Kita membuat **Form Pesanan** untuk memesan kopi:

=== "Awal"

    ![HP menampilkan form Pesan Kopi Susu yang masih kosong](../assets/images/compose/form-awal.png){ width="270" }

=== "Belum lengkap"

    ![Kolom nama dan nomor HP berwarna merah dengan pesan Nama harus diisi](../assets/images/compose/form-salah.png){ width="270" }

=== "Berhasil"

    ![Kartu Pesanan dicatat muncul di bawah tombol Pesan](../assets/images/compose/form-selesai.png){ width="270" }

=== "Gelap"

    ![Form yang sama dalam mode gelap](../assets/images/compose/form-gelap.png){ width="270" }

Harga di tombol berubah setiap kali pilihannya berubah.

## Menyiapkan proyek

Buat proyek dengan template **Empty Activity**:

| Kolom | Isi |
|---|---|
| Name | `Form Pesanan` |
| Package name | `id.belajarandroid.pesanan` |
| Minimum SDK | API 24 |

Lalu buat empat file Kotlin di samping `MainActivity.kt`:

![Panel Android berisi ContohKomponen.kt, FormPesanan.kt, Komponen.kt, MainActivity, dan Pesanan.kt](../assets/images/compose/studio-form-file.png)

| File | Isinya |
|---|---|
| `Pesanan.kt` | Harga, hitungan total, dan pemeriksaan isian |
| `Komponen.kt` | Bagian form yang bisa dipakai berulang |
| `FormPesanan.kt` | Form lengkap beserta datanya |
| `ContohKomponen.kt` | Preview untuk bereksperimen |

Salin isinya dari bagian [Kode lengkap](#kode-lengkap), termasuk lima ikonnya. Setelah itu kita bahas satu per satu.

Buka `ContohKomponen.kt` di [mode **Split**](../persiapan/proyek-halo-android.md#melihat-desain-tanpa-menjalankan-aplikasi). Semua komponen di artikel ini terlihat sekaligus:

![Mode Split: kode ContohKomponen.kt di kiri, preview teks, tombol, kolom teks, dan pilihan di kanan](../assets/images/compose/studio-form-contoh.png)

## Text

![Contoh gaya headlineMedium, titleMedium, bodyLarge, bodySmall, teks tebal berwarna, dan teks yang dipotong](../assets/images/compose/canvas-teks.png)

Ukuran huruf sebaiknya diambil dari tema, bukan ditulis dengan angka. Dengan begitu, teks yang sejenis selalu terlihat sama di seluruh aplikasi:

```kotlin
Text(text = "Pesan Kopi Susu", style = MaterialTheme.typography.headlineMedium)
```

| Kelompok | Dipakai untuk |
|---|---|
| `headline` | Judul layar |
| `title` | Judul bagian |
| `body` | Isi |
| `label` | Tulisan kecil, misalnya di tombol |

Setiap kelompok punya `Large`, `Medium`, dan `Small`.

Untuk teks yang mungkin terlalu panjang, batasi barisnya. `Ellipsis` menambahkan tanda `…` di ujungnya:

```kotlin
Text(
    text = "Teks panjang ini dipotong setelah satu baris",
    maxLines = 1,
    overflow = TextOverflow.Ellipsis
)
```

## Tombol

![Lima jenis tombol, tombol nonaktif, dan tombol dengan ikon](../assets/images/compose/canvas-tombol.png)

Kelimanya bekerja sama persis. Yang berbeda adalah **seberapa menonjol** tampilannya:

| Tombol | Kapan dipakai |
|---|---|
| `Button` | Tindakan utama, cukup satu di layar |
| `FilledTonalButton` | Tindakan penting, tetapi bukan yang utama |
| `ElevatedButton` | Seperti tonal, di atas latar yang ramai |
| `OutlinedButton` | Tindakan pendamping, misalnya **Kosongkan** |
| `TextButton` | Tindakan ringan, misalnya **Batal** di dialog |

`enabled = false` mematikan tombol. Isi tombol adalah sebuah `Row`, jadi ikon dan teks tinggal ditulis berurutan:

```kotlin
Button(onClick = {}) {
    Icon(
        painter = painterResource(R.drawable.ic_tambah),
        contentDescription = null,
        modifier = Modifier.size(18.dp)
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(text = "Dengan ikon")
}
```

## Ikon

Ikon disimpan sebagai gambar vektor di `res/drawable`. Kamu bisa menyalinnya dari [Kode lengkap](#kode-lengkap), atau membuat sendiri:

1. Klik kanan folder `res`, lalu pilih **New → Vector Asset**.
2. Klik gambar di sebelah **Clip art**, lalu cari ikonnya.
3. Beri nama, misalnya `ic_telepon`, lalu klik **Next** dan **Finish**.

`Icon` mewarnai gambarnya mengikuti tema, sehingga ikon hitam otomatis menjadi terang di mode gelap. Untuk foto atau gambar berwarna, pakai `Image`.

### Kapan contentDescription diisi?

`contentDescription` dibacakan oleh TalkBack, pembaca layar untuk pengguna tunanetra.

| Keadaan | Isinya |
|---|---|
| Ikon berdiri sendiri dan bisa ditekan | Tindakannya, misalnya `"Tambah jumlah"` |
| Ikon hanya menemani teks | `null`, supaya tidak dibacakan dua kali |

Tombol yang hanya berisi ikon memakai `IconButton`:

```kotlin
IconButton(onClick = { saatBerubah(jumlah - 1) }, enabled = jumlah > 1) {
    Icon(
        painter = painterResource(R.drawable.ic_kurang),
        contentDescription = "Kurangi jumlah"
    )
}
```

`enabled = jumlah > 1` membuat jumlahnya tidak pernah menjadi nol, tanpa perlu pesan error.

## Pola yang sama untuk semua input

Semua komponen input di Compose bekerja dengan pola yang sama:

1. Kita memberi tahu **nilai sekarang**.
2. Komponen melapor saat pengguna **ingin mengubahnya**.
3. Kita menyimpan nilai barunya, lalu Compose menggambar ulang.

```mermaid
flowchart LR
    A[State: nama] -->|value| B[Kolom teks]
    B -->|onValueChange| C[nama = nilai baru]
    C --> A
```

| Komponen | Nilai sekarang | Laporan perubahan |
|---|---|---|
| `OutlinedTextField` | `value` | `onValueChange` |
| `Checkbox`, `Switch` | `checked` | `onCheckedChange` |
| `RadioButton` | `selected` | `onClick` |
| `Slider` | `value` | `onValueChange` |

!!! warning "Kolomnya tidak bisa diketik?"
    Komponen tidak mengubah dirinya sendiri. Kalau `onValueChange` dibiarkan kosong, huruf yang diketik langsung hilang, karena nilainya memang tidak pernah berubah.

## Kolom teks

![Kolom nama saat dipilih, saat terisi, dan saat salah](../assets/images/compose/canvas-kolom.png)

Bentuk paling sederhana:

```kotlin
var nama by rememberSaveable { mutableStateOf("") }

OutlinedTextField(
    value = nama,
    onValueChange = { nama = it },
    label = { Text(text = "Nama pemesan") },
    singleLine = true
)
```

`TextField` punya fungsi yang sama dengan latar berwarna, bukan garis tepi. Bagian yang bisa ditambahkan:

| Parameter | Gunanya |
|---|---|
| `label` | Nama kolom, naik ke atas saat kolom dipilih atau terisi |
| `placeholder` | Contoh isian, hilang saat mulai mengetik |
| `leadingIcon`, `trailingIcon` | Ikon di awal dan akhir |
| `supportingText` | Keterangan kecil di bawah kolom |
| `isError` | Mewarnai kolom merah |
| `singleLine` | Hanya satu baris |

!!! tip "Jangan mengganti label dengan placeholder"
    Placeholder hilang saat diketik. Tanpa label, pengguna bisa lupa kolom itu untuk apa.

### Memilih keyboard

Mengetik nomor HP di keyboard huruf itu merepotkan. `KeyboardOptions` memilihkan keyboard yang cocok:

```kotlin
keyboardOptions = KeyboardOptions(
    keyboardType = KeyboardType.Phone,
    imeAction = ImeAction.Done
)
```

![Keyboard angka muncul saat kolom Nomor HP dipilih](../assets/images/compose/form-nomor.png){ width="270" }

| `keyboardType` | Untuk |
|---|---|
| `Text` | Tulisan biasa |
| `Number` | Angka |
| `Phone` | Nomor telepon |
| `Email` | Email, tombol `@` mudah dijangkau |
| `Password` | Kata sandi |

`imeAction` menentukan tombol di kanan bawah keyboard: `Next` pindah ke kolom berikutnya, `Done` menutup keyboard, dan `Search` untuk pencarian. `capitalization = KeyboardCapitalization.Words` membuat huruf pertama setiap kata otomatis besar saat diketik di keyboard layar.

### Menyaring isian

`keyboardType` hanya **menyarankan** keyboard. Pengguna tetap bisa menempelkan huruf atau memakai keyboard fisik. Karena itu, saring juga di `onValueChange`:

```kotlin
onValueChange = { baru -> saatBerubah(baru.filter { it.isDigit() }.take(13)) }
```

Kami mencoba memasukkan `0812-ab34567890123456`. Yang tersimpan hanya `0812345678901`: huruf dan tanda hubungnya dibuang, lalu dipotong menjadi 13 angka.

!!! note "Nomor HP disimpan sebagai String"
    Nomor HP bukan angka untuk dihitung. Kalau disimpan sebagai `Int` atau `Long`, angka nol di depannya hilang.

### Pindah kolom dengan benar

Kolom nama punya tombol **Hapus** di ujungnya. Saat diuji, tombol Enter pada keyboard fisik ternyata memindahkan fokus ke tombol itu, bukan ke Nomor HP. Menekan Enter sekali lagi bisa menghapus nama yang baru diketik.

Kita tentukan sendiri arahnya, yaitu ke bawah:

```kotlin
val fokus = LocalFocusManager.current

keyboardActions = KeyboardActions(
    onNext = { fokus.moveFocus(FocusDirection.Down) }
)
```

**Fokus** berarti komponen yang sedang menerima ketikan. Tombol → di keyboard layar bekerja benar dengan maupun tanpa kode ini, sehingga masalahnya mudah terlewat. Pengguna tablet dan Chromebook yang akan merasakannya.

### Kata sandi

Kata sandi ditutup dengan `visualTransformation`. Tampilannya menjadi titik-titik, sedangkan nilainya tetap utuh:

```kotlin
OutlinedTextField(
    value = sandi,
    onValueChange = { sandi = it },
    label = { Text(text = "Kata sandi") },
    visualTransformation = PasswordVisualTransformation(),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
    singleLine = true
)
```

Simpan `sandi` dengan `remember` biasa, bukan `rememberSaveable`, supaya tidak ikut tersimpan di luar aplikasi.

!!! note "Ada cara lain: TextFieldState"
    Versi Compose terbaru juga punya kolom teks yang memakai `rememberTextFieldState()`. Di sini kita memakai `value` dan `onValueChange`, karena polanya sama dengan semua komponen lain di artikel ini.

## Pilihan

![Pilihan ukuran, tambahan, sakelar Dibungkus, slider tingkat manis, dan pengatur jumlah](../assets/images/compose/canvas-pilihan.png)

| Komponen | Untuk | Di form kita |
|---|---|---|
| `RadioButton` | Memilih **satu** dari beberapa | Ukuran |
| `Checkbox` | Memilih **berapa pun**, boleh tidak sama sekali | Tambahan |
| `Switch` | Menyalakan atau mematikan satu hal | Dibungkus |
| `Slider` | Memilih nilai dalam rentang, tidak perlu persis | Tingkat manis |

### Radio

Pilihan ukurannya berasal dari `enum`, sehingga nilainya tidak mungkin salah ketik:

```kotlin title="Pesanan.kt"
enum class Ukuran(val nama: String, val harga: Int) {
    KECIL("Kecil", 15000),
    SEDANG("Sedang", 18000),
    BESAR("Besar", 22000)
}
```

Satu state menyimpan pilihan yang aktif. Setiap baris tinggal membandingkan dirinya:

```kotlin title="Komponen.kt" hl_lines="1 8 9 10 11 15"
Column(modifier = modifier.selectableGroup()) {
    for (ukuran in Ukuran.entries) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .selectable(
                    selected = ukuran == terpilih,
                    role = Role.RadioButton,
                    onClick = { saatDipilih(ukuran) }
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = ukuran == terpilih, onClick = null)
            Text(text = ukuran.nama, modifier = Modifier.weight(1f))
            Text(text = rupiah(ukuran.harga))
        }
    }
}
```

Dua hal penting di sini:

- **Seluruh baris bisa ditekan.** `selectable` dipasang di `Row`, sedangkan `RadioButton` diberi `onClick = null`. Tulisan "Besar" pun bisa diketuk, tidak harus tepat di lingkaran kecilnya.
- **Tinggi minimal 48 dp.** Itu ukuran sasaran sentuh yang dianjurkan Android supaya mudah ditekan jari.

`role` memberi tahu TalkBack jenis komponennya, dan `selectableGroup` menandai bahwa pilihan itu satu kelompok.

### Centang dan sakelar

Pola barisnya sama, hanya memakai `toggleable`:

```kotlin title="Komponen.kt"
Row(
    modifier = modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .toggleable(
            value = dicentang,
            role = Role.Checkbox,
            onValueChange = saatBerubah
        ),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    Checkbox(checked = dicentang, onCheckedChange = null)
    Text(text = teks, modifier = Modifier.weight(1f))
    Text(text = "+${rupiah(harga)}")
}
```

Untuk sakelar, ganti `Checkbox` menjadi `Switch` dan `Role.Checkbox` menjadi `Role.Switch`.

### Slider

```kotlin
Slider(
    value = manis,
    onValueChange = saatBerubah,
    valueRange = 0f..100f,
    steps = 3
)
```

`steps` adalah jumlah titik **di antara** kedua ujung. Dengan tiga titik, nilainya menjadi 0, 25, 50, 75, dan 100. Nilai slider berupa `Float`, jadi diubah dengan `toInt()` saat ditampilkan.

Selalu tampilkan angkanya di dekat slider. Posisinya saja sulit dibaca dengan tepat.

## Menyatukan form

`FormPesanan` menyimpan semua state, lalu membagikannya ke setiap bagian:

```kotlin title="FormPesanan.kt"
var ukuran by rememberSaveable { mutableStateOf(Ukuran.SEDANG) }
var gulaAren by rememberSaveable { mutableStateOf(false) }

PilihanUkuran(terpilih = ukuran, saatDipilih = { ukuran = it })
BarisCentang("Gula aren", HARGA_GULA_AREN, gulaAren, { gulaAren = it })
```

Bagian seperti `PilihanUkuran` tidak menyimpan apa-apa. Ia hanya menampilkan nilai yang diterima dan melaporkan perubahan, sehingga mudah dipakai ulang dan dibuatkan preview.

Kita memakai `rememberSaveable`, karena pengguna akan kesal kalau isiannya hilang saat HP diputar.

### Total dihitung, bukan disimpan

```kotlin
val total = hitungTotal(ukuran, gulaAren, esKrim, jumlah)
```

`total` bukan state. Nilainya selalu bisa dihitung dari pilihan lain, dan dihitung ulang setiap recomposition. Kalau disimpan terpisah, kita harus ingat memperbaruinya di setiap tombol.

Contohnya, tiga kopi besar dengan gula aren: (22.000 + 3.000) × 3 = **Rp75.000**.

Hasilnya di canvas:

![Mode Split: kode FormPesanan.kt di kiri, form mode terang dan gelap di kanan](../assets/images/compose/studio-form.png)

!!! note "Mengapa ada keyboard di preview?"
    Android Studio menganggap kolom pertama sedang dipilih, jadi keyboard tiruannya ikut digambar. Saat aplikasi dijalankan, keyboard baru muncul setelah kolomnya diketuk.

## Memeriksa isian

Kapan kolom boleh menjadi merah? Kalau sejak awal, pengguna dimarahi sebelum sempat mengetik. Jadi kita tunggu sampai tombol **Pesan** ditekan pertama kali:

```kotlin title="FormPesanan.kt"
KolomNama(
    nama = nama,
    saatBerubah = { nama = it },
    salah = sudahDicoba && !namaValid(nama)
)
```

`sudahDicoba` menjadi `true` saat tombol ditekan. Setelah itu, warna merahnya hilang sendiri begitu isian benar, karena `namaValid` diperiksa ulang setiap kali `nama` berubah.

Aturannya berupa fungsi biasa di `Pesanan.kt`:

```kotlin title="Pesanan.kt"
fun namaValid(nama: String): Boolean = nama.isNotBlank()

fun nomorValid(nomor: String): Boolean = nomor.length in 10..13
```

`isNotBlank` menolak nama yang hanya berisi spasi.

!!! tip "Mengapa tombolnya tidak dimatikan saja?"
    Tombol mati tidak menjelaskan apa yang kurang. Tombol yang tetap bisa ditekan bisa menunjukkan kolom mana yang harus diperbaiki.

### Menunjukkan hasilnya

Di HP kecil atau posisi mendatar, kolom yang salah bisa berada di luar layar saat tombol ditekan. Pengguna lalu mengira tombolnya rusak. Karena itu, layar digulir ke tempat yang tepat:

```kotlin title="FormPesanan.kt" hl_lines="4 5 6 12"
val gulir = rememberScrollState()
val lingkup = rememberCoroutineScope()

LaunchedEffect(pesan) {
    if (pesan.isNotEmpty()) gulir.animateScrollTo(gulir.maxValue)
}

// di dalam onClick
if (namaValid(nama) && nomorValid(nomor)) {
    // susun pesan
} else {
    lingkup.launch { gulir.animateScrollTo(0) }
}
```

- `animateScrollTo` adalah fungsi `suspend`, jadi harus dijalankan di dalam [coroutine](../kotlin/coroutines-dan-flow.md).
- `rememberCoroutineScope` dipakai untuk memulai coroutine dari aksi seperti `onClick`.
- `LaunchedEffect(pesan)` berjalan setelah `pesan` berubah, saat kartu hasilnya sudah ikut tampil.

### Memberi tempat untuk keyboard

Keyboard menutupi bagian bawah layar. `imePadding()` di `MainActivity` menambahkan jarak setinggi keyboard, sehingga semua isi tetap bisa digulir:

```kotlin title="MainActivity.kt"
FormPesanan(
    modifier = Modifier
        .padding(innerPadding)
        .consumeWindowInsets(innerPadding)
        .imePadding()
)
```

`consumeWindowInsets` mencegah jarak untuk navigasi bawah dihitung dua kali.

## Mencoba di emulator

Klik **Run**, lalu coba langsung di layar:

| Langkah | Yang seharusnya terjadi |
|---|---|
| Tekan **Pesan** saat masih kosong | Kedua kolom merah |
| Isi nama, tekan → di keyboard | Pindah ke Nomor HP |
| Isi nomor, tekan ✓ | Keyboard tertutup |
| Ketuk tulisan **Besar** dan **Gula aren** | Pilihan dan harganya berubah |
| Putar layar | Isian tidak hilang |
| Tekan **Pesan** | Kartu **Pesanan dicatat** terlihat |

## Masalah yang sering muncul

??? question "Huruf yang diketik tidak muncul"
    Simpan nilainya di `onValueChange = { nama = it }`, dan pastikan `nama` adalah state yang dibungkus `remember` atau `rememberSaveable`.

??? question "Kolom tertutup keyboard"
    Pastikan layar bisa digulir, `imePadding()` sudah dipasang, dan manifest berisi `android:windowSoftInputMode="adjustResize"`. Template Empty Activity sudah menuliskannya.

??? question "Kotak centangnya bisa ditekan, tetapi tulisannya tidak"
    Pasang `toggleable` di `Row`, lalu beri `onCheckedChange = null` pada `Checkbox`.

??? question "Unresolved reference 'ic_telepon'"
    File ikonnya belum ada di `res/drawable`, atau namanya berbeda. Nama file hanya boleh huruf kecil, angka, dan garis bawah.

??? question "Unresolved reference 'launch'"
    Tambahkan `import kotlinx.coroutines.launch`.

## Latihan

1. Tambahkan centang **Cincau** seharga 4.000.
2. Tambahkan kolom **Catatan** beberapa baris, paling banyak 100 huruf, dengan penghitung seperti `13/100`.
3. Tambahkan tombol **Kosongkan** yang mengembalikan form ke keadaan awal.

??? success "Contoh jawaban nomor 1"
    Di `Pesanan.kt`, tambahkan harganya dan satu parameter baru:

    ```kotlin
    const val HARGA_CINCAU = 4000

    fun hitungTotal(
        ukuran: Ukuran,
        gulaAren: Boolean,
        esKrim: Boolean,
        cincau: Boolean,
        jumlah: Int
    ): Int {
        var satuan = ukuran.harga
        if (gulaAren) satuan += HARGA_GULA_AREN
        if (esKrim) satuan += HARGA_ES_KRIM
        if (cincau) satuan += HARGA_CINCAU
        return satuan * jumlah
    }
    ```

    Di `FormPesanan.kt`:

    ```kotlin
    var cincau by rememberSaveable { mutableStateOf(false) }

    val total = hitungTotal(ukuran, gulaAren, esKrim, cincau, jumlah)

    BarisCentang("Cincau", HARGA_CINCAU, cincau, { cincau = it })
    ```

??? success "Contoh jawaban nomor 2"
    ```kotlin
    var catatan by rememberSaveable { mutableStateOf("") }

    OutlinedTextField(
        value = catatan,
        onValueChange = { catatan = it.take(100) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = "Catatan") },
        supportingText = { Text(text = "${catatan.length}/100") },
        minLines = 2,
        maxLines = 4
    )
    ```

    Tanpa `singleLine`, tombol Enter membuat baris baru.

??? success "Contoh jawaban nomor 3"
    ```kotlin
    TextButton(
        onClick = {
            nama = ""
            nomor = ""
            ukuran = Ukuran.SEDANG
            gulaAren = false
            esKrim = false
            manis = 50f
            dibungkus = false
            jumlah = 1
            sudahDicoba = false
            pesan = ""
        }
    ) {
        Text(text = "Kosongkan")
    }
    ```

    Kalau `sudahDicoba` lupa dikembalikan, form kosongnya langsung merah. Kalau kamu sudah mengerjakan nomor 1 dan 2, kosongkan juga `cincau` dan `catatan`. Daftar panjang seperti ini akan dirapikan di artikel [State dan ViewModel](state-dan-viewmodel.md).

## Ringkasan

- Ambil gaya teks dari tema, dan pakai `Button` hanya untuk tindakan utama.
- Semua input memakai pola yang sama: terima nilai, laporkan perubahan, simpan di state.
- Pilih keyboard yang sesuai, tetapi tetap saring isiannya.
- Buat seluruh baris bisa ditekan, dengan tinggi minimal 48 dp.
- Tampilkan error setelah pengguna mencoba mengirim, dan tunjukkan tempatnya.

## Kode lengkap

Klik nama file untuk melihat isinya.

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "form-pesanan/app/src/main/java/id/belajarandroid/pesanan/MainActivity.kt"
    ```

??? example "FormPesanan.kt"
    ```kotlin title="FormPesanan.kt"
    --8<-- "form-pesanan/app/src/main/java/id/belajarandroid/pesanan/FormPesanan.kt"
    ```

??? example "Komponen.kt"
    ```kotlin title="Komponen.kt"
    --8<-- "form-pesanan/app/src/main/java/id/belajarandroid/pesanan/Komponen.kt"
    ```

??? example "Pesanan.kt"
    ```kotlin title="Pesanan.kt"
    --8<-- "form-pesanan/app/src/main/java/id/belajarandroid/pesanan/Pesanan.kt"
    ```

??? example "ContohKomponen.kt"
    ```kotlin title="ContohKomponen.kt"
    --8<-- "form-pesanan/app/src/main/java/id/belajarandroid/pesanan/ContohKomponen.kt"
    ```

??? example "ic_orang.xml"
    ```xml title="res/drawable/ic_orang.xml"
    --8<-- "form-pesanan/app/src/main/res/drawable/ic_orang.xml"
    ```

??? example "ic_telepon.xml"
    ```xml title="res/drawable/ic_telepon.xml"
    --8<-- "form-pesanan/app/src/main/res/drawable/ic_telepon.xml"
    ```

??? example "ic_tambah.xml"
    ```xml title="res/drawable/ic_tambah.xml"
    --8<-- "form-pesanan/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "ic_kurang.xml"
    ```xml title="res/drawable/ic_kurang.xml"
    --8<-- "form-pesanan/app/src/main/res/drawable/ic_kurang.xml"
    ```

??? example "ic_hapus.xml"
    ```xml title="res/drawable/ic_hapus.xml"
    --8<-- "form-pesanan/app/src/main/res/drawable/ic_hapus.xml"
    ```

## Referensi

- [Komponen Material di Compose](https://developer.android.com/develop/ui/compose/components)
- [Kolom teks](https://developer.android.com/develop/ui/compose/text/user-input)
- [Aksesibilitas di Compose](https://developer.android.com/develop/ui/compose/accessibility)
