# Fragment dan Pengiriman Data

**Fragment** adalah potongan layar yang punya tampilan dan kode sendiri, tetapi hidup di dalam sebuah Activity. Dengan Fragment, satu Activity bisa berganti-ganti layar. Di Compose, peran ini dipegang fungsi composable dan [Navigation](../compose/navigasi.md).

Di artikel ini kita membuat aplikasi pesan kopi dengan tiga Fragment dan satu dialog, sambil mempelajari tiga cara mengirim data di antara mereka.

## Hasil akhir

| Menu | Pilih ukuran | Pesanan | Konfirmasi |
|---|---|---|---|
| ![Menu minuman dengan pesan Kopi susu ditambahkan](../assets/images/views/kopi-menu.png){ width="270" } | ![Pilihan ukuran kopi susu](../assets/images/views/kopi-racik.png){ width="270" } | ![Daftar pesanan dengan total Rp40.000](../assets/images/views/kopi-pesanan.png){ width="270" } | ![Dialog Kosongkan pesanan](../assets/images/views/kopi-dialog.png){ width="270" } |

Aplikasinya hanya latihan. Tidak ada kopi yang benar-benar dipesan.

## 1. Tiga cara mengirim data

```mermaid
flowchart LR
    A[MenuFragment] -->|1. arguments: minuman| B[RacikFragment]
    B -->|2. hasil: minuman dan ukuran| A
    A <-->|3. ViewModel bersama| C[PesananFragment]
```

| Cara | Arah | Kapan dipakai |
|---|---|---|
| **Arguments** | Ke Fragment yang baru dibuka | Memberi tahu apa yang harus ditampilkan |
| **Fragment Result** | Kembali ke Fragment sebelumnya | Menyerahkan satu hasil, sekali saja |
| **ViewModel bersama** | Ke semua Fragment | Data yang dilihat beberapa layar |

Fragment tidak boleh memanggil Fragment lain secara langsung. Temannya itu bisa saja sedang tidak ada di layar, atau sudah dibuat ulang oleh sistem.

## 2. Menyiapkan proyek

Buat proyek Views baru seperti di [artikel pertama](layout-xml.md#2-menyiapkan-proyek), dengan nama `Pesan Kopi` dan package `id.belajarandroid.kopi`. Nyalakan [View Binding](widget-dan-view-binding.md#2-menyiapkan-proyek), lalu tambahkan `fragment-ktx` 1.8.9, RecyclerView, dan dua library `lifecycle` seperti di [Kode lengkap](#kode-lengkap).

![Panel Android menampilkan tiga Fragment, satu dialog, dan lima file layout](../assets/images/views/studio-kopi-file.png)

## 3. Tempat untuk Fragment

Layout Activity hanya berisi satu wadah:

```xml title="res/layout/activity_kopi.xml"
--8<-- "pesan-kopi/app/src/main/res/layout/activity_kopi.xml"
```

`android:name` adalah Fragment pertama yang ditampilkan. Isinya nanti diganti-ganti, sedangkan Activity-nya tetap.

Setiap Fragment punya file layout sendiri, dan bisa dilihat di editor seperti biasa:

![fragment_menu.xml di mode Split dengan empat contoh minuman](../assets/images/views/studio-kopi.png)

## 4. Fragment pertama

```kotlin title="MenuFragment.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/MenuFragment.kt:16:23"
```

- **`Fragment(R.layout.fragment_menu)`** memasang layout-nya.
- **`onViewCreated`** adalah tempat mengisi tampilan, seperti `onCreate` di Activity.
- **`bind(view)`** menghubungkan View Binding ke tampilan yang sudah jadi. Bedanya dengan `inflate`: `bind` tidak membuat tampilan baru.

### Dua umur yang berbeda

Ini bagian Fragment yang paling sering menjebak. Saat `RacikFragment` dibuka, `MenuFragment` **tetap ada**, tetapi **tampilannya dihancurkan**. Saat kembali, tampilannya dibuat lagi.

| | Fragment | Tampilannya |
|---|---|---|
| Dibuka | Dibuat | Dibuat |
| Pindah ke layar lain | Tetap ada | **Dihancurkan** |
| Kembali | Sama | Dibuat baru |

Akibatnya ada dua aturan:

1. `binding` cukup menjadi variabel lokal di `onViewCreated`. Kalau disimpan sebagai properti, tampilan lama ikut tertahan di memori.
2. Baca data dengan `viewLifecycleOwner`, bukan `this`:

```kotlin title="MenuFragment.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/MenuFragment.kt:39:45"
```

Kalau memakai `lifecycleScope` milik Fragment, setiap kali kembali akan ada satu pembaca tambahan, dan yang lama masih mengubah tampilan yang sudah tidak ada.

## 5. Berpindah layar

```kotlin title="MenuFragment.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/MenuFragment.kt:48:54"
```

- **`replace`** mengganti isi wadah.
- **`addToBackStack(null)`** mencatat perpindahan ini, sehingga tombol kembali mengembalikannya. Tanpa baris ini, tombol kembali langsung menutup aplikasi.
- **`setReorderingAllowed(true)`** dianjurkan di setiap perpindahan, supaya Android mengatur urutan perubahannya dengan benar.

Dari kode, kembali ke layar sebelumnya dilakukan dengan `parentFragmentManager.popBackStack()`.

## 6. Cara pertama: arguments

`RacikFragment` perlu tahu minuman yang dipilih:

```kotlin title="RacikFragment.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/RacikFragment.kt:41:43"
```

`arguments` adalah **Bundle**, kumpulan pasangan nama dan nilai. Nilainya dibaca di `onViewCreated`:

```kotlin title="RacikFragment.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/RacikFragment.kt:14:14"
```

!!! danger "Jangan memakai parameter constructor"
    Menulis `RacikFragment(minuman)` terasa lebih mudah, dan tampak berjalan baik. Namun, saat HP diputar, Android membuat ulang Fragment-nya **tanpa** parameter, lalu aplikasi crash dengan "could not find Fragment constructor". Isi `arguments` disimpan dan dikembalikan oleh Android.

Kirim data yang kecil saja, misalnya id. Data lengkapnya diambil dari ViewModel atau database.

## 7. Cara kedua: Fragment Result

Setelah ukuran dipilih, hasilnya diserahkan ke layar sebelumnya:

```kotlin title="RacikFragment.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/RacikFragment.kt:29:33"
```

`MenuFragment` mendengarkan dengan kunci yang sama:

```kotlin title="MenuFragment.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/MenuFragment.kt:25:37"
```

Hasilnya **ditahan** sampai `MenuFragment` tampil lagi, lalu diberikan sekali. Kuncinya ditulis sebagai konstanta `HASIL`, supaya kedua pihak tidak salah ketik.

`bacaHasil` ada di `RacikFragment`, bersama kode yang mengirimnya. Kalau isi hasilnya berubah, cukup satu file yang disunting.

## 8. Cara ketiga: ViewModel bersama

Jumlah di tombol **Lihat pesanan** dan isi layar Pesanan berasal dari data yang sama. Karena itu, datanya disimpan di ViewModel milik **Activity**:

```kotlin title="PesananFragment.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/PesananFragment.kt:15:15"
```

| Penulisan | Pemilik ViewModel |
|---|---|
| `by viewModels()` | Fragment ini saja |
| `by activityViewModels()` | Activity, dipakai bersama semua Fragment |

Kalau salah memakai `viewModels()`, setiap Fragment mendapat pesanannya sendiri, dan layar Pesanan selalu kosong.

```kotlin title="PesananViewModel.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/PesananViewModel.kt:7:21"
```

Isinya disimpan di `SavedStateHandle`, sehingga bertahan walau aplikasi dimatikan sistem.

## 9. Dialog adalah Fragment juga

```kotlin title="KosongkanDialog.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/KosongkanDialog.kt:9:21"
```

Kenapa tidak langsung menampilkan dialog dari tombolnya? Dialog biasa hilang saat HP diputar. `DialogFragment` dibuat ulang oleh Android, sehingga pertanyaannya tetap ada di layar.

Jawabannya dikirim dengan Fragment Result, dan `PesananFragment` yang mengosongkan pesanan:

```kotlin title="PesananFragment.kt"
--8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/PesananFragment.kt:21:24"
```

## 10. Menguji

Alur dengan Fragment paling sering rusak saat dibuat ulang. Urutan yang kami coba:

1. Pilih **Besar**, putar HP. Pilihannya harus tetap.
2. Buka satu minuman, matikan aplikasinya dari sistem, buka lagi, lalu ketuk **Tambahkan**. Minumannya harus tetap masuk ke pesanan.
3. Buka dialog, putar HP. Dialognya harus tetap ada.
4. Ketuk **Tambahkan** dua kali dengan cepat. Minumannya harus bertambah satu saja.

Untuk langkah kedua, tekan tombol Home, lalu jalankan perintah ini:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb shell am kill id.belajarandroid.kopi
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am kill id.belajarandroid.kopi
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb shell am kill id.belajarandroid.kopi
    ```

Buka lagi aplikasinya lewat ikonnya. Hitungan harga dan ViewModel diuji dengan unit test:

```kotlin title="PesananTest.kt"
--8<-- "pesan-kopi/app/src/test/java/id/belajarandroid/kopi/PesananTest.kt:7:25"
```

## Bagaimana dengan Navigation?

Proyek besar biasanya memakai library **Navigation**, yang menggambar perpindahan layar di file XML. Di dalamnya tetap Fragment, `arguments`, dan back stack yang sama. Setelah memahami artikel ini, kamu bisa membacanya.

## Masalah yang sering muncul

??? failure "could not find Fragment constructor"
    Fragment punya parameter constructor. Pindahkan datanya ke `arguments`.

??? failure "Tombol kembali menutup aplikasi"
    `addToBackStack(null)` belum dipanggil.

??? failure "Fragment muncul bertumpuk setelah HP diputar"
    Fragment ditambahkan di `onCreate` Activity setiap kali dibuat. Pakai `android:name` di XML, atau bungkus dengan `if (savedInstanceState == null)`.

??? failure "Hasil tidak pernah diterima"
    Kuncinya berbeda, atau pengirim dan penerima memakai `FragmentManager` yang berbeda.

??? failure "Fragment not attached to a context"
    `getString()` atau `requireContext()` dipanggil setelah Fragment dilepas, biasanya dari pekerjaan yang lama. Jalankan pekerjaannya di `viewLifecycleOwner.lifecycleScope`.

## Latihan

1. Tambahkan minuman **Jus jeruk** seharga Rp15.000.
2. Tambahkan sakelar **Pakai es** di layar ukuran, lalu kirimkan bersama hasilnya.
3. Ubah `activityViewModels()` di `PesananFragment` menjadi `viewModels()`. Apa yang terjadi, dan mengapa?

??? tip "Petunjuk"
    1. Satu baris di `enum class Minuman` dan satu teks di `strings.xml`.
    2. Tambahkan `es: Boolean` di `Pilihan`, lalu satu pasangan baru di `bundleOf` dan `bacaHasil`.
    3. Layar Pesanan selalu kosong, karena ViewModel-nya milik Fragment itu sendiri.

## Ringkasan

- Fragment adalah potongan layar di dalam Activity.
- Tampilan Fragment bisa mati lebih dulu daripada Fragment-nya. Pakai `viewLifecycleOwner`.
- Kirim ke depan dengan `arguments`, kirim balik dengan Fragment Result, dan bagikan dengan `activityViewModels()`.
- Jangan memberi parameter pada constructor Fragment.
- Pakai `DialogFragment` supaya dialog bertahan saat HP diputar.

## Kode lengkap

??? example "KopiActivity.kt"
    ```kotlin title="KopiActivity.kt"
    --8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/KopiActivity.kt"
    ```

??? example "MenuFragment.kt"
    ```kotlin title="MenuFragment.kt"
    --8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/MenuFragment.kt"
    ```

??? example "MinumanAdapter.kt"
    ```kotlin title="MinumanAdapter.kt"
    --8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/MinumanAdapter.kt"
    ```

??? example "RacikFragment.kt"
    ```kotlin title="RacikFragment.kt"
    --8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/RacikFragment.kt"
    ```

??? example "PesananFragment.kt"
    ```kotlin title="PesananFragment.kt"
    --8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/PesananFragment.kt"
    ```

??? example "KosongkanDialog.kt"
    ```kotlin title="KosongkanDialog.kt"
    --8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/KosongkanDialog.kt"
    ```

??? example "PesananViewModel.kt"
    ```kotlin title="PesananViewModel.kt"
    --8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/PesananViewModel.kt"
    ```

??? example "Kopi.kt"
    ```kotlin title="Kopi.kt"
    --8<-- "pesan-kopi/app/src/main/java/id/belajarandroid/kopi/Kopi.kt"
    ```

??? example "PesananTest.kt"
    ```kotlin title="PesananTest.kt"
    --8<-- "pesan-kopi/app/src/test/java/id/belajarandroid/kopi/PesananTest.kt"
    ```

??? example "res/layout/activity_kopi.xml"
    ```xml title="res/layout/activity_kopi.xml"
    --8<-- "pesan-kopi/app/src/main/res/layout/activity_kopi.xml"
    ```

??? example "res/layout/fragment_menu.xml"
    ```xml title="res/layout/fragment_menu.xml"
    --8<-- "pesan-kopi/app/src/main/res/layout/fragment_menu.xml"
    ```

??? example "res/layout/baris_minuman.xml"
    ```xml title="res/layout/baris_minuman.xml"
    --8<-- "pesan-kopi/app/src/main/res/layout/baris_minuman.xml"
    ```

??? example "res/layout/fragment_racik.xml"
    ```xml title="res/layout/fragment_racik.xml"
    --8<-- "pesan-kopi/app/src/main/res/layout/fragment_racik.xml"
    ```

??? example "res/layout/fragment_pesanan.xml"
    ```xml title="res/layout/fragment_pesanan.xml"
    --8<-- "pesan-kopi/app/src/main/res/layout/fragment_pesanan.xml"
    ```

??? example "res/values/strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "pesan-kopi/app/src/main/res/values/strings.xml"
    ```

??? example "res/values/themes.xml"
    ```xml title="res/values/themes.xml"
    --8<-- "pesan-kopi/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "pesan-kopi/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "pesan-kopi/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "pesan-kopi/gradle/libs.versions.toml"
    ```

## Referensi

- [Fragment](https://developer.android.com/guide/fragments)
- [Berkomunikasi dengan Fragment](https://developer.android.com/guide/fragments/communicate)
- [Daur hidup Fragment](https://developer.android.com/guide/fragments/lifecycle)
- [Dialog dengan DialogFragment](https://developer.android.com/guide/fragments/dialogs)
