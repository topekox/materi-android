# Layout XML dan ConstraintLayout

Sebelum Jetpack Compose, tampilan aplikasi Android ditulis di file XML yang terpisah dari kode Kotlin. Cara ini disebut **Views**, dan masih dipakai di banyak aplikasi. Kamu akan menemuinya saat bekerja di tim, membaca proyek lama, atau mencari jawaban di internet.

Bab ini membuatmu bisa membaca dan mengubah kode seperti itu. Untuk aplikasi baru, tetap pakai [Compose](../compose/index.md).

## Hasil akhir

Tiket kereta yang rapi di berbagai keadaan:

| Terang | Gelap | Huruf dua kali lebih besar |
|---|---|---|
| ![Tiket kereta dengan tema terang](../assets/images/views/tiket-terang.png){ width="270" } | ![Tiket kereta dengan tema gelap](../assets/images/views/tiket-gelap.png){ width="270" } | ![Tiket kereta dengan huruf besar, semua teks masih terbaca](../assets/images/views/tiket-huruf-besar.png){ width="270" } |

Data tiketnya karangan. Di artikel ini kita fokus ke tampilannya dulu; tombol dan kolom teks dibahas di artikel berikutnya.

## 1. Mengenal View

Setiap benda di layar adalah **View**. Ada dua kelompok:

| Kelompok | Tugas | Contoh | Padanan di Compose |
|---|---|---|---|
| **View** | Menampilkan sesuatu | `TextView`, `Button`, `ImageView` | `Text`, `Button`, `Image` |
| **ViewGroup** | Mengatur letak View di dalamnya | `LinearLayout`, `ConstraintLayout`, `ScrollView` | `Column`, `Row`, `Box` |

ViewGroup boleh berisi ViewGroup lain, sehingga bentuknya seperti pohon:

```mermaid
flowchart TD
    A[ScrollView] --> B[LinearLayout]
    B --> C[TextView: Tiket saya]
    B --> D[MaterialCardView]
    D --> E[ConstraintLayout]
    E --> F[TextView: Kereta Melati]
    E --> G[TextView: 08.15]
    E --> H[...]
```

Perbedaan terbesarnya dengan Compose: XML hanya menggambarkan keadaan **awal**. Kalau datanya berubah, kode Kotlin harus mencari View-nya dan mengubahnya sendiri. Perbandingan lengkapnya ada di [Mengenal Jetpack Compose](../compose/mengenal-compose.md).

## 2. Menyiapkan proyek

Di Android Studio, buat proyek baru dengan template **Empty Views Activity** (bukan *Empty Activity*, yang memakai Compose). Isi nama `Tiket Kereta` dan package `id.belajarandroid.tiket`.

Library utamanya:

| Library | Gunanya |
|---|---|
| `appcompat` | `AppCompatActivity`, supaya tampilan sama di Android lama dan baru |
| `material` | Kartu, tombol, dan tema Material Design |
| `constraintlayout` | `ConstraintLayout` |

Versi yang kami pakai ada di [Kode lengkap](#kode-lengkap). Letak file-nya:

![Panel Android menampilkan folder res berisi layout dan values, dengan isi_tiket.xml terbuka](../assets/images/views/studio-tiket-kereta-file.png)

- `res/layout/`: satu file XML untuk satu tampilan.
- `res/values/strings.xml`: teks.
- `res/values/themes.xml`: tema.

Temanya cukup satu baris. `DayNight` membuat warna mengikuti tema gelap HP:

```xml title="res/values/themes.xml"
--8<-- "tiket-kereta/app/src/main/res/values/themes.xml:4:4"
```

## 3. Membaca satu View

```xml
<TextView
    android:id="@+id/kelas"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/kelas"
    android:textAppearance="?attr/textAppearanceLabelLarge"
    android:textColor="?attr/colorPrimary" />
```

| Atribut | Artinya |
|---|---|
| `android:id` | Nama View, supaya bisa dirujuk. `@+id/` berarti "buat id baru" |
| `layout_width`, `layout_height` | Lebar dan tinggi. **Wajib ada** |
| `android:text` | Isi teks, diambil dari `strings.xml` |
| `textAppearance` | Ukuran dan gaya huruf dari tema |
| `textColor` | Warna dari tema |

`@string/...` mengambil dari resource, sedangkan `?attr/...` mengambil dari **tema yang sedang aktif**. Karena memakai `?attr/colorPrimary`, warnanya ikut berubah saat tema gelap.

### Ukuran

| Nilai | Artinya | Padanan di Compose |
|---|---|---|
| `match_parent` | Selebar induknya | `fillMaxWidth()` |
| `wrap_content` | Secukup isinya | Perilaku bawaan |
| `16dp` | Ukuran tetap | `width(16.dp)` |
| `0dp` | Ditentukan oleh aturan lain (bobot atau constraint) | `weight(1f)` |

Pakai `dp` untuk ukuran dan `sp` untuk huruf, sama seperti di Compose.

### Jarak

- **`padding`**: jarak di **dalam** View, antara tepi dan isinya.
- **`layout_margin`**: jarak di **luar** View, ke tetangganya.

Pakai `Start` dan `End`, bukan `Left` dan `Right`, supaya tampilannya terbalik dengan benar di bahasa yang ditulis dari kanan ke kiri.

## 4. LinearLayout: menyusun berurutan

`LinearLayout` menyusun isinya ke bawah (`vertical`, seperti `Column`) atau ke samping (`horizontal`, seperti `Row`):

```xml title="res/layout/contoh_linear.xml"
--8<-- "tiket-kereta/app/src/main/res/layout/contoh_linear.xml"
```

`layout_weight="1"` membagi sisa ruang. Nama kereta mengambil semua ruang yang tersisa, sehingga kelasnya terdorong ke kanan. Kalau dua View sama-sama berbobot 1, masing-masing mendapat setengah.

!!! tip "gravity dan layout_gravity"
    `android:gravity` mengatur letak **isi di dalam** View itu. `android:layout_gravity` mengatur letak **View itu sendiri** di dalam induknya. Keduanya sering tertukar.

LinearLayout cocok untuk susunan sederhana. Untuk tiket kita, dibutuhkan banyak LinearLayout yang saling membungkus, dan itu sulit dibaca. Di sinilah ConstraintLayout berguna.

## 5. ConstraintLayout: mengikat ke tetangga

**Constraint** berarti ikatan. Setiap View diikat ke tepi induknya atau ke View lain. Bayangkan karet gelang yang menarik setiap sisi.

Namanya selalu berpola sama:

```text
app:layout_constraint[sisi saya]_to[sisi tujuan]Of="tujuan"
```

Jadi `layout_constraintTop_toBottomOf="@id/namaKereta"` dibaca: "sisi **atas** saya menempel ke sisi **bawah** `namaKereta`".

Aturan dasarnya: setiap View butuh minimal satu ikatan **mendatar** dan satu ikatan **tegak**. Kalau tidak, View itu melompat ke pojok kiri atas saat aplikasi dijalankan.

### Kiri dan kanan

```xml title="res/layout/isi_tiket.xml"
--8<-- "tiket-kereta/app/src/main/res/layout/isi_tiket.xml:9:28"
```

- `namaKereta` diikat di dua sisi dengan lebar `0dp`, sehingga mengisi ruang di antaranya. Nama yang panjang turun ke baris baru, bukan menabrak kelas.
- `kelas` memakai `Baseline`, yaitu garis tempat huruf berdiri. Dua teks yang ukurannya berbeda jadi terlihat sejajar.

### Garis di antara dua jam

```xml title="res/layout/isi_tiket.xml"
--8<-- "tiket-kereta/app/src/main/res/layout/isi_tiket.xml:50:59"
```

Sisi atas dan bawahnya diikat ke `jamBerangkat`. Karena ditarik sama kuat, garisnya berada tepat di tengah. Cara yang sama dipakai untuk menengahkan kode pesanan: ikat sisi kiri dan kanannya ke `parent`.

### Guideline: garis bantu

Kota asal dan kota tujuan masing-masing mendapat setengah lebar. Batasnya adalah **Guideline**, garis yang tidak terlihat di layar:

```xml title="res/layout/isi_tiket.xml"
--8<-- "tiket-kereta/app/src/main/res/layout/isi_tiket.xml:195:200"
```

Kedua kota lalu diikat ke `@id/tengah`. Angka `0.5` berarti 50% dari lebar.

### Barrier: batas yang bisa bergeser

Isi "3 j 25 m", "Ani", "3", dan "7A" harus sejajar di kanan label. Label mana yang terpanjang? Di bahasa Indonesia "Penumpang", tetapi di bahasa lain bisa berbeda.

**Barrier** menempel di tepi View yang paling jauh, dan bergeser sendiri kalau isinya berubah:

```xml title="res/layout/isi_tiket.xml"
--8<-- "tiket-kereta/app/src/main/res/layout/isi_tiket.xml:209:214"
```

Semua isi diikat ke `@id/kananLabel`:

```xml title="res/layout/isi_tiket.xml"
--8<-- "tiket-kereta/app/src/main/res/layout/isi_tiket.xml:149:158"
```

### Bug yang kami temukan

Versi pertama tiket ini terlihat sempurna, sampai kami mencobanya dengan huruf besar dan nama kota yang panjang. Nama kotanya menjadi dua baris, dan garis pembatas **menimpa** baris kedua.

Saat itu kedua kota diikat satu sama lain, dan Barrier di bawahnya tidak ikut turun. Setelah kedua kota diikat ke Guideline, Barrier-nya bergeser dengan benar.

Pelajarannya: preview dengan teks pendek belum cukup. Coba selalu dengan teks panjang dan huruf besar.

## 6. Memakai editor desain

Buka file layout, lalu pilih mode **Split** di kanan atas:

![isi_tiket.xml di mode Split: kode di kiri, Design dan Blueprint di kanan](../assets/images/views/studio-tiket-kereta.png)

- **Design** (putih) menampilkan hasilnya. Bayangan abu-abu adalah Barrier, dan garis putus-putus adalah Guideline.
- **Blueprint** (biru) menampilkan kotak setiap View, berguna untuk melihat ukuran sebenarnya.

View bisa digeser dengan mouse, dan ikatannya dibuat dengan menarik lingkaran di tepi View. Namun, untuk belajar, menulis XML-nya langsung lebih cepat dipahami.

Untuk memeriksa layar, pakai tombol di atas desain: **Pixel** untuk ukuran HP, bulan untuk tema gelap, dan ikon putar untuk posisi mendatar.

!!! tip "Awalan tools:"
    Atribut `tools:`, misalnya `tools:text="Ani"`, hanya terlihat di editor dan tidak ikut ke aplikasi. Cocok untuk teks yang nanti diisi dari kode.

## 7. Menyatukan layar

Isi tiket disimpan di file sendiri, lalu disisipkan dengan `<include>`:

```xml title="res/layout/activity_tiket.xml"
--8<-- "tiket-kereta/app/src/main/res/layout/activity_tiket.xml"
```

`ScrollView` membuat layar bisa digulir, dan **hanya boleh berisi satu anak**. Tanpa itu, bagian bawah tiket tidak bisa dicapai saat HP mendatar:

![Tiket kereta dengan HP mendatar, isi tidak tertutup lubang kamera](../assets/images/views/tiket-datar.png){ width="572" }

## 8. Menampilkannya dari Activity

```kotlin title="TiketActivity.kt"
--8<-- "tiket-kereta/app/src/main/java/id/belajarandroid/tiket/TiketActivity.kt:11:26"
```

- **`setContentView`** memasang layout, seperti `setContent { }` di Compose. `R.layout.activity_tiket` dibuat otomatis dari nama file-nya.
- **`findViewById`** mencari View dari id-nya. Artikel berikutnya memakai cara yang lebih aman.
- **`setOnApplyWindowInsetsListener`** memberi jarak supaya isi tidak tertutup status bar dan lubang kamera. Di Compose, tugas ini dikerjakan `Scaffold`.

## Kamus singkat: XML ke Compose

| XML | Compose |
|---|---|
| `LinearLayout` vertical | `Column` |
| `LinearLayout` horizontal | `Row` |
| `FrameLayout` | `Box` |
| `ScrollView` | `Modifier.verticalScroll()` |
| `layout_weight` | `Modifier.weight()` |
| `padding` | `Modifier.padding()` |
| `layout_margin` | `Arrangement.spacedBy()` atau `Modifier.padding()` |
| `visibility="gone"` | `if (tampil) { ... }` |
| `<include>` | Memanggil fungsi composable |
| `?attr/colorPrimary` | `MaterialTheme.colorScheme.primary` |

## Masalah yang sering muncul

??? failure "View melompat ke pojok kiri atas saat dijalankan"
    Ikatannya kurang. Tambahkan minimal satu ikatan mendatar dan satu ikatan tegak.

??? failure "Teks panjang keluar dari layar"
    Lebarnya `wrap_content`. Ganti menjadi `0dp`, lalu ikat kedua sisinya.

??? failure "View dengan lebar 0dp tidak terlihat"
    Salah satu sisinya belum diikat. Di LinearLayout, `0dp` membutuhkan `layout_weight`.

??? failure "You need to use a Theme.AppCompat theme"
    `AppCompatActivity` membutuhkan tema turunan AppCompat atau Material. Pakai `Theme.Material3.DayNight.NoActionBar` di `themes.xml`.

??? failure "ScrollView can host only one direct child"
    Bungkus semua isinya dengan satu `LinearLayout`.

## Latihan

1. Tambahkan baris **Harga** dengan isi `Rp120.000` di bawah Kursi.
2. Ubah Guideline supaya kota asal mendapat 40% lebar.
3. Tulis ulang `contoh_linear.xml` memakai Compose.

??? tip "Jawaban"
    1. Salin `labelKursi` dan `kursi`, ganti id dan teksnya, ikat labelnya ke bawah `kursi`, dan ikat `kodePesanan` ke bawah baris baru. Jangan lupa menambahkan labelnya ke `constraint_referenced_ids`.
    2. `app:layout_constraintGuide_percent="0.4"`
    3. Gunakan `Row`:

        ```kotlin
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.nama_kereta),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = stringResource(R.string.kelas))
        }
        ```

## Ringkasan

- View menampilkan isi, ViewGroup mengatur letaknya.
- LinearLayout untuk susunan sederhana, ConstraintLayout untuk yang rumit.
- Setiap View di ConstraintLayout butuh ikatan mendatar dan tegak.
- Guideline adalah batas tetap, Barrier adalah batas yang mengikuti isi.
- Uji dengan teks panjang, huruf besar, tema gelap, dan posisi mendatar.

## Kode lengkap

??? example "TiketActivity.kt"
    ```kotlin title="TiketActivity.kt"
    --8<-- "tiket-kereta/app/src/main/java/id/belajarandroid/tiket/TiketActivity.kt"
    ```

??? example "activity_tiket.xml"
    ```xml title="res/layout/activity_tiket.xml"
    --8<-- "tiket-kereta/app/src/main/res/layout/activity_tiket.xml"
    ```

??? example "isi_tiket.xml"
    ```xml title="res/layout/isi_tiket.xml"
    --8<-- "tiket-kereta/app/src/main/res/layout/isi_tiket.xml"
    ```

??? example "contoh_linear.xml"
    ```xml title="res/layout/contoh_linear.xml"
    --8<-- "tiket-kereta/app/src/main/res/layout/contoh_linear.xml"
    ```

??? example "strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "tiket-kereta/app/src/main/res/values/strings.xml"
    ```

??? example "themes.xml"
    ```xml title="res/values/themes.xml"
    --8<-- "tiket-kereta/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "tiket-kereta/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "tiket-kereta/app/build.gradle.kts"
    ```

??? example "libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "tiket-kereta/gradle/libs.versions.toml"
    ```

## Referensi

- [Layout di Views](https://developer.android.com/develop/ui/views/layout/declaring-layout)
- [ConstraintLayout](https://developer.android.com/develop/ui/views/layout/constraint-layout)
- [Template proyek di Android Studio](https://developer.android.com/studio/projects/templates)
- [Edge-to-edge di Views](https://developer.android.com/develop/ui/views/layout/edge-to-edge)
