# Mengganti Ikon Aplikasi

Semua proyek baru dari Android Studio memakai ikon robot yang sama. Di HP yang berisi beberapa aplikasi latihan, kamu harus membaca namanya satu per satu. Di artikel ini kita mengganti ikon yang tampil di layar utama dan laci aplikasi HP.

=== "Sebelum"

    ![Layar utama HP dengan ikon robot di atas nama Kenalan](../assets/images/dasar-android/ikon-awal.png){ width="270" }

=== "Sesudah"

    ![Layar utama HP dengan ikon balon percakapan tersenyum](../assets/images/dasar-android/ikon-baru.png){ width="270" }

=== "Laci: sebelum"

    ![Laci aplikasi: Absensi, Buku Utang, Kenalan, dan Restoran Java memakai robot yang sama](../assets/images/dasar-android/ikon-laci-lama.png){ width="270" }

=== "Laci: sesudah"

    ![Laci aplikasi: Kenalan sekarang mudah dibedakan](../assets/images/dasar-android/ikon-laci-baru.png){ width="270" }

Setelah membaca artikel ini, kamu bisa:

- mengganti ikon lewat Image Asset, tanpa menulis kode
- memahami kenapa ikon terdiri dari dua lapis
- mencegah gambar terpotong di HP tertentu
- menyiapkan ikon yang mengikuti warna tema HP
- mengubah nama di bawah ikon

!!! info "Sebelum mulai"
    Kita memakai proyek Kenalan dari [Membuat Project](membuat-project.md). Caranya sama untuk proyek lain, termasuk yang memakai XML atau Java.

## Ikon mana yang dimaksud?

| Ikon | Tempatnya | Folder |
|---|---|---|
| **Ikon aplikasi** | Layar utama, laci aplikasi, dan Settings HP | `mipmap` |
| Ikon di dalam aplikasi | Tombol dan menu di layar aplikasimu | `drawable` |

Artikel ini membahas yang pertama. Yang kedua ada di [Manifest dan Resources](manifest-dan-resources.md#memakai-resource-di-compose).

Android tahu ikon mana yang dipakai dari manifest:

```xml title="AndroidManifest.xml"
android:icon="@mipmap/ic_launcher"
android:roundIcon="@mipmap/ic_launcher_round"
```

Kita tidak perlu mengubah baris ini. Cukup ganti gambarnya dan biarkan namanya tetap `ic_launcher`.

## Ikon terdiri dari dua lapis

Bentuk ikon berbeda di setiap HP: ada yang bulat, ada yang kotak tumpul. Supaya satu ikon cocok untuk semuanya, Android 8 ke atas memakai **ikon adaptif** (*adaptive icon*), yaitu dua gambar yang ditumpuk lalu dipotong oleh HP:

![Latar hijau ditambah gambar balon menjadi ikon bulat](../assets/images/dasar-android/ikon-lapisan.svg)

| Ukuran | Artinya |
|---|---|
| 108 x 108 dp | Ukuran setiap lapis |
| 66 x 66 dp di tengah | Bagian yang tidak pernah terpotong |

Jadi aturannya ada dua:

1. Latar harus penuh sampai tepi.
2. Gambar penting harus berada di dalam 66 dp bagian tengah.

Hasilnya di bentuk kotak tumpul, dengan file yang sama:

![Ikon yang sama dalam bentuk kotak tumpul](../assets/images/dasar-android/ikon-kotak.png){ width="270" }

## Cara 1: lewat Image Asset

Ini cara termudah. Kamu bisa memakai gambar sendiri atau gambar bawaan Android Studio.

1. Di panel **Android**, klik kanan folder `res`, lalu pilih **New > Image Asset**.
2. Di **Icon Type**, pilih **Launcher Icons (Adaptive and Legacy)**.
3. Biarkan **Name** berisi `ic_launcher`.
4. Buka tab **Foreground Layer**, lalu pilih **Asset Type**:
    - **Image** untuk gambarmu sendiri. Paling baik PNG dengan latar transparan.
    - **Clip Art** untuk ikon Material bawaan.
    - **Text** untuk satu atau dua huruf.
5. Geser **Resize** sampai gambarnya berada di dalam lingkaran pada pratinjau.
6. Buka tab **Background Layer**, pilih **Color**, lalu tentukan warnanya.
7. Klik **Next**. Akan ada peringatan bahwa file lama ditimpa. Itu memang yang kita inginkan.
8. Klik **Finish**, lalu jalankan aplikasinya.

Langkah ini mengikuti [panduan resmi Android Studio](https://developer.android.com/studio/write/create-app-icons). Image Asset juga membuatkan gambar 512 x 512 piksel untuk Google Play.

!!! warning "Pakai gambar yang boleh kamu gunakan"
    Jangan mengambil logo merek lain atau gambar sembarangan dari internet, apalagi kalau aplikasinya akan dibagikan.

## Cara 2: menulis gambarnya sendiri

Ikon di proyek contoh ditulis langsung sebagai *vector*, seperti `ic_profil.xml` di artikel Manifest dan Resources. Cara ini cocok untuk bentuk sederhana, dan hasilnya tajam di semua ukuran.

Latarnya kotak penuh satu warna:

```xml title="res/drawable/ic_launcher_background.xml"
--8<-- "kenalan-ikon/app/src/main/res/drawable/ic_launcher_background.xml"
```

`M0,0h108v108h-108z` artinya: mulai dari pojok kiri atas, ke kanan 108, ke bawah 108, ke kiri 108, lalu tutup.

Gambar depannya balon percakapan dengan wajah:

```xml title="res/drawable/ic_launcher_foreground.xml"
--8<-- "kenalan-ikon/app/src/main/res/drawable/ic_launcher_foreground.xml"
```

Hasilnya langsung terlihat di Android Studio:

![ic_launcher_foreground.xml di mode Split dengan pratinjau balon tersenyum](../assets/images/dasar-android/studio-ikon.png)

File ini yang menyatukan semua lapisnya:

```xml title="res/mipmap-anydpi-v26/ic_launcher.xml"
--8<-- "kenalan-ikon/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml"
```

`v26` berarti folder ini hanya dipakai Android 8 (API 26) ke atas. `ic_launcher_round.xml` isinya sama.

Letak filenya:

![Folder drawable dan mipmap di panel Android](../assets/images/dasar-android/studio-ikon-file.png)

### HP dengan Android 7

`minSdk` kita 24, jadi aplikasinya juga bisa dipasang di Android 7, yang belum mengenal ikon berlapis. HP itu memakai gambar biasa di folder `mipmap-mdpi` sampai `mipmap-xxxhdpi`:

| Folder | Ukuran |
|---|---|
| `mipmap-mdpi` | 48 x 48 piksel |
| `mipmap-hdpi` | 72 x 72 |
| `mipmap-xhdpi` | 96 x 96 |
| `mipmap-xxhdpi` | 144 x 144 |
| `mipmap-xxxhdpi` | 192 x 192 |

Kalau memakai Cara 1, semuanya sudah dibuatkan. Kalau memakai Cara 2, ganti sendiri gambarnya, dan hapus file `.webp` bawaan yang namanya sama. Proyek contoh sudah berisi gambar ini, tetapi kami belum mencobanya di HP Android 7.

## Ikon yang mengikuti tema

Mulai Android 13, pengguna bisa membuat semua ikon berwarna senada dengan wallpaper. Untuk itu ada lapis ketiga, `monochrome`. Android hanya memakai **bentuknya**, lalu mewarnainya sendiri.

Template memakai gambar depan untuk lapis ini. Di ikon kita hasilnya salah, karena balon, mata, dan mulut diberi warna yang sama:

=== "Memakai gambar depan"

    ![Ikon bertema berupa balon polos tanpa wajah](../assets/images/dasar-android/ikon-tema-salah.png){ width="270" }

=== "Memakai gambar khusus"

    ![Ikon bertema dengan mata dan mulut yang terlihat](../assets/images/dasar-android/ikon-tema.png){ width="270" }

Solusinya gambar khusus dengan mata dan mulut yang berlubang:

```xml title="res/drawable/ic_launcher_monochrome.xml"
--8<-- "kenalan-ikon/app/src/main/res/drawable/ic_launcher_monochrome.xml"
```

`evenOdd` membuat bentuk yang berada di dalam bentuk lain menjadi lubang.

Untuk mencobanya di emulator kami (Android 17): tahan layar utama, pilih **Wallpaper & style > Icons > Minimal**, lalu **Apply**. Nama menunya bisa berbeda di HP lain.

## Mengubah nama di bawah ikon

Namanya berasal dari `strings.xml`:

```xml title="res/values/strings.xml"
--8<-- "kenalan-ikon/app/src/main/res/values/strings.xml"
```

Ganti `Kenalan` dengan nama lain, lalu jalankan lagi. Pilih yang pendek, karena nama yang panjang akan terpotong.

## Kalau ada masalah

??? failure "Ikonnya masih robot"
    Pastikan yang dijalankan adalah proyek yang benar. Kalau sudah, coba copot aplikasinya lalu pasang lagi, atau nyalakan ulang HP, karena sebagian HP menyimpan gambar ikon yang lama. Mencopot aplikasi juga menghapus datanya.

??? failure "Gambarnya terpotong"
    Ada bagian yang keluar dari 66 dp di tengah. Kecilkan lewat **Resize** di Image Asset.

??? failure "Ada tepi putih di sekeliling gambar"
    Gambarmu punya latar putih. Pakai PNG transparan, dan atur warnanya lewat **Background Layer**.

??? failure "Duplicate resources: mipmap/ic_launcher"
    Ada `ic_launcher.webp` dan `ic_launcher.png` di folder yang sama. Hapus yang lama.

## Latihan

1. Ganti warna latar menjadi warna kesukaanmu.
2. Buat ikon dari **Clip Art** dan bandingkan hasilnya di layar utama.
3. Beri ikon baru untuk Kartu Profil.

??? tip "Petunjuk nomor 1"
    Kalau memakai file dari proyek contoh, ubah `#00796B` di `ic_launcher_background.xml` dan di bagian wajah `ic_launcher_foreground.xml`, supaya mata dan mulutnya tetap sewarna dengan latar.

## Ringkasan

- Ikon aplikasi ada di `mipmap` dengan nama `ic_launcher`.
- Ikon adaptif terdiri dari latar dan gambar depan, dan HP yang menentukan bentuknya.
- Simpan bagian penting di 66 dp bagian tengah.
- Lapis `monochrome` hanya memakai bentuk, jadi detailnya harus berupa lubang.
- **Image Asset** membuat semua ukurannya sekaligus.

## Kode lengkap

Kode Kotlin tidak berubah dari [Membuat Project](membuat-project.md).

??? example "drawable/ic_launcher_background.xml"
    ```xml title="res/drawable/ic_launcher_background.xml"
    --8<-- "kenalan-ikon/app/src/main/res/drawable/ic_launcher_background.xml"
    ```

??? example "drawable/ic_launcher_foreground.xml"
    ```xml title="res/drawable/ic_launcher_foreground.xml"
    --8<-- "kenalan-ikon/app/src/main/res/drawable/ic_launcher_foreground.xml"
    ```

??? example "drawable/ic_launcher_monochrome.xml"
    ```xml title="res/drawable/ic_launcher_monochrome.xml"
    --8<-- "kenalan-ikon/app/src/main/res/drawable/ic_launcher_monochrome.xml"
    ```

??? example "mipmap-anydpi-v26/ic_launcher.xml"
    ```xml title="res/mipmap-anydpi-v26/ic_launcher.xml"
    --8<-- "kenalan-ikon/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml"
    ```

??? example "mipmap-anydpi-v26/ic_launcher_round.xml"
    ```xml title="res/mipmap-anydpi-v26/ic_launcher_round.xml"
    --8<-- "kenalan-ikon/app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml"
    ```

??? example "values/strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "kenalan-ikon/app/src/main/res/values/strings.xml"
    ```

Kode lengkap dan gambar untuk Android 7 ada di folder [`android/kenalan-ikon`](https://github.com/topekox/materi-android/tree/main/android/kenalan-ikon).

## Referensi

- [Membuat ikon aplikasi dengan Image Asset Studio](https://developer.android.com/studio/write/create-app-icons)
- [Ikon adaptif](https://developer.android.com/develop/ui/views/launch/icon_design_adaptive)
