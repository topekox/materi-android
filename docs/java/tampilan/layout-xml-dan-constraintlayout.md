# Layout XML dan ConstraintLayout

Di Java, tampilan aplikasi ditulis di file XML yang terpisah dari kode. Di artikel ini kita menyusun halaman detail buku:

![Kartu buku dengan sampul, judul, sinopsis, dan tombol pinjam](../../assets/images/java/kartu-buku.png){ width="270" }

**Yang akan kamu pelajari:**

- ukuran View: `wrap_content`, `match_parent`, dan `0dp`
- menyusun View dengan `LinearLayout`
- mengikat View dengan `ConstraintLayout`
- memakai guideline, barrier, dan chain

## View dan ViewGroup

Setiap tag di file layout menjadi satu objek Java. Ada dua jenis:

- **View**: yang terlihat, misalnya `TextView`, `ImageView`, dan `Button`.
- **ViewGroup**: wadah yang mengatur posisi View di dalamnya, misalnya `LinearLayout` dan `ConstraintLayout`.

Setiap View wajib punya lebar dan tinggi:

| Nilai | Artinya |
|---|---|
| `wrap_content` | Secukupnya, mengikuti isi |
| `match_parent` | Selebar atau setinggi wadahnya |
| `0dp` | Diatur oleh aturan wadahnya (weight atau constraint) |
| `120dp` | Ukuran tetap |

Pakai **dp** untuk ukuran dan jarak, dan **sp** untuk huruf. Ukuran `sp` ikut membesar kalau pengguna memperbesar huruf di pengaturan HP.

Dua atribut jarak yang sering tertukar: `padding` adalah jarak **di dalam** tepi View, sedangkan `layout_margin` adalah jarak **di luar** tepinya.

## Membuat proyek

Buat proyek **Empty Views Activity** dengan nama `Kartu Buku` dan package `id.belajarandroid.kartubukujava`. Langkahnya ada di [Membuat project Java](../persiapan/membuat-project.md). Teks dan gambar sampulnya ada di [Kode lengkap](#kode-lengkap).

Ada dua layout: `contoh_linear.xml` untuk percobaan pertama, dan `activity_main.xml` untuk kartu bukunya.

![Daftar file proyek Kartu Buku di panel Android, dengan activity_main.xml dan contoh_linear.xml](../../assets/images/java/studio-kartu-buku-java-file.png)

## LinearLayout: berjajar

`LinearLayout` menyusun isinya ke bawah (`vertical`) atau ke samping (`horizontal`):

```xml title="layout/contoh_linear.xml"
--8<-- "kartu-buku-java/app/src/main/res/layout/contoh_linear.xml:2:19"
```

`layout_weight="1"` membuat judul mengambil semua ruang sisa, sehingga tombol terdorong ke kanan. Lebarnya ditulis `0dp`, karena yang menentukan adalah weight.

`LinearLayout` cocok untuk susunan sederhana. Kalau kamu mulai menumpuk `LinearLayout` di dalam `LinearLayout`, pertimbangkan `ConstraintLayout`.

## ConstraintLayout: diikat

Di `ConstraintLayout`, posisi View ditentukan oleh **constraint**, yaitu ikatan dari satu sisi View ke sisi View lain atau ke wadahnya. Cara membacanya:

```text
layout_constraintTop_toBottomOf="@id/teksJudul"
              ───       ──────
        sisi atasku     ke sisi bawah teksJudul
```

Pakai `Start` dan `End`, bukan `Left` dan `Right`, supaya tampilan ikut berbalik di bahasa yang ditulis dari kanan.

!!! warning "Dua ikatan wajib"
    Setiap View perlu minimal satu ikatan mendatar dan satu ikatan tegak. Tanpa itu, View pindah ke pojok kiri atas saat aplikasi berjalan, walaupun di editor terlihat benar.

### Guideline: garis bantu

Sampul memakai 40% lebar layar. Batasnya dibuat dengan **guideline**, garis yang tidak terlihat oleh pengguna:

```xml title="layout/activity_main.xml"
--8<-- "kartu-buku-java/app/src/main/res/layout/activity_main.xml:10:15"
```

### Gambar dengan perbandingan tetap

```xml title="layout/activity_main.xml"
--8<-- "kartu-buku-java/app/src/main/res/layout/activity_main.xml:17:28"
```

Lebarnya `0dp`, jadi mengikuti ikatan: dari tepi kiri sampai garis. Tingginya dihitung dari `layout_constraintDimensionRatio="2:3"`, sehingga sampul tidak gepeng di layar ukuran apa pun.

`contentDescription` dibacakan oleh TalkBack untuk pengguna yang tidak bisa melihat gambar.

### Judul di sebelah sampul

```xml title="layout/activity_main.xml"
--8<-- "kartu-buku-java/app/src/main/res/layout/activity_main.xml:30:39"
```

Judul dimulai dari garis dan berakhir di tepi kanan. Karena lebarnya `0dp`, judul yang panjang pindah baris, bukan keluar layar.

### Barrier: batas yang bergerak

Baris jumlah halaman harus berada di bawah sampul **dan** di bawah ringkasan. Mana yang lebih rendah? Tergantung panjang teks dan ukuran huruf. **Barrier** mengikuti yang paling bawah:

```xml title="layout/activity_main.xml"
--8<-- "kartu-buku-java/app/src/main/res/layout/activity_main.xml:61:66"
```

View berikutnya cukup diikat ke `@id/batas`.

### Chain: dibagi rata

Tiga keterangan (halaman, tahun, bahasa) saling mengikat: kanan `teksHalaman` ke `teksTahun`, dan kiri `teksTahun` ke `teksHalaman`. Ikatan dua arah seperti ini disebut **chain**. Dengan lebar `0dp`, ruangnya dibagi rata.

```xml title="layout/activity_main.xml"
--8<-- "kartu-buku-java/app/src/main/res/layout/activity_main.xml:68:77"
```

### Sinopsis yang bisa digulir

Sinopsis diletakkan di `ScrollView` dengan tinggi `0dp`, terikat di antara baris keterangan dan tombol. Akibatnya tombol selalu terlihat, sepanjang apa pun sinopsisnya.

```xml title="layout/activity_main.xml"
--8<-- "kartu-buku-java/app/src/main/res/layout/activity_main.xml:99:116"
```

`ScrollView` hanya boleh berisi satu anak langsung. Kalau isinya lebih dari satu, bungkus dengan `LinearLayout`.

Hasil lengkapnya di mode **Split**. Garis putus-putus tegak adalah guideline 40%:

![activity_main.xml proyek Kartu Buku di mode Split dengan kartu buku dan Blueprint di kanan](../../assets/images/java/studio-kartu-buku-java.png)

## Menghubungkan ke Java

```java title="MainActivity.java"
--8<-- "kartu-buku-java/app/src/main/java/id/belajarandroid/kartubukujava/MainActivity.java:25:29"
```

`findViewById` mencari View menurut `id` di layout. Artikel berikutnya memakai cara yang lebih aman.

## Memeriksa hasilnya

Buka `activity_main.xml` di mode **Split**, lalu coba:

| Yang dicoba | Yang seharusnya terjadi |
|---|---|
| Panjangkan teks `ringkas` sampai melewati sampul | Baris halaman turun mengikuti ringkasan |
| Ubah guideline menjadi `0.5` | Sampul membesar dan judul menyempit |
| Hapus `layout_constraintTop_toTopOf` milik sampul | Editor menampilkan peringatan ikatan kurang |

## Kalau ada masalah

- **View berkumpul di pojok kiri atas:** ikatannya belum lengkap.
- **Teks keluar dari layar:** ganti lebarnya dari `wrap_content` menjadi `0dp`, dan ikat kedua sisinya.
- **`match_parent` terasa aneh di `ConstraintLayout`:** pakai `0dp` dengan ikatan di kedua sisi.
- **Barrier tidak bergerak:** pastikan `id` di `constraint_referenced_ids` ditulis tanpa `@id/` dan dipisah koma.

## Latihan

1. Tambahkan keterangan keempat, "Penerbit", ke dalam chain.
2. Pindahkan sampul ke sebelah kanan tanpa mengubah urutan View di XML.

??? success "Petunjuk"
    1. Ikat `teksBahasa` ke `teksPenerbit`, lalu `teksPenerbit` ke `parent`. Ikatannya harus dua arah.
    2. Ubah guideline menjadi `0.6`, ikat sampul dari garis ke `parent`, dan judul dari `parent` ke garis.

## Ringkasan

- `LinearLayout` untuk susunan berjajar, `ConstraintLayout` untuk susunan yang lebih rumit.
- `0dp` berarti "ikuti ikatannya".
- Guideline adalah garis tetap, barrier mengikuti isi, dan chain membagi ruang.

Berikutnya: [Widget dan View Binding](widget-dan-view-binding.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kartu-buku-java/app/src/main/java/id/belajarandroid/kartubukujava/MainActivity.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kartu-buku-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/contoh_linear.xml"
    ```xml title="layout/contoh_linear.xml"
    --8<-- "kartu-buku-java/app/src/main/res/layout/contoh_linear.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kartu-buku-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "kartu-buku-java/app/src/main/res/values/themes.xml"
    ```

??? example "drawable/sampul.xml"
    ```xml title="drawable/sampul.xml"
    --8<-- "kartu-buku-java/app/src/main/res/drawable/sampul.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kartu-buku-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kartu-buku-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kartu-buku-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/kartu-buku-java`](https://github.com/topekox/materi-android/tree/main/android/kartu-buku-java).

## Referensi

- [Build a responsive UI with ConstraintLayout](https://developer.android.com/develop/ui/views/layout/constraint-layout)
- [Layouts in Views](https://developer.android.com/develop/ui/views/layout/declaring-layout)
- [Create a linear layout](https://developer.android.com/develop/ui/views/layout/linear)
