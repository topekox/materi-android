# Restoran: Dapur dan Kasir

Pembeli sudah bisa memesan. Sekarang kita membuat sisi petugas: dapur memasak, pelayan menghidangkan, dan kasir menerima pembayaran. Semuanya ada di aplikasi yang sama, di balik PIN.

=== "Masuk"

    ![Layar Masuk sebagai petugas dengan kolom PIN](../assets/images/proyek/restoran-petugas.png){ width="270" }

=== "Dapur"

    ![Antrean dapur: satu pesanan sedang dimasak, dua menunggu](../assets/images/proyek/restoran-dapur.png){ width="270" }

=== "Menu habis"

    ![Daftar menu dengan sakelar, Es Teh ditandai habis](../assets/images/proyek/restoran-stok.png){ width="270" }

=== "Hidangkan"

    ![Dua pesanan meja 5 yang siap dihidangkan](../assets/images/proyek/restoran-hidangkan.png){ width="270" }

=== "Bayar"

    ![Dialog pembayaran meja 5 dengan uang Rp50.000 dan kembalian Rp5.000](../assets/images/proyek/restoran-bayar.png){ width="270" }

=== "Struk"

    ![Dialog Meja 5 lunas dengan kembalian Rp5.000](../assets/images/proyek/restoran-struk.png){ width="270" }

=== "Gelap"

    ![Antrean dapur dengan tema gelap](../assets/images/proyek/restoran-dapur-gelap.png){ width="270" }

=== "Mendatar"

    ![Antrean dapur dua kolom dengan HP mendatar](../assets/images/proyek/restoran-dapur-datar.png){ width="572" }

**Yang akan kamu pelajari:**

- masuk dengan PIN dan mengirim token di setiap permintaan
- menampilkan layar yang berbeda menurut peran
- mencegah ketukan ganda yang mengenai kartu lain
- menggabungkan beberapa pesanan menjadi satu tagihan
- mencatat pembayaran dengan aman saat koneksi putus

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Server, PIN, dan token | [Restoran: Server REST API](restoran-server.md) |
| Aplikasi dasarnya | [Restoran: Aplikasi Pembeli](restoran-pembeli.md) |
| Retrofit | [Mengambil data dengan Retrofit](../api-firebase/retrofit.md) |
| Dialog | [Dialog, Snackbar, dan app bar](../compose/dialog-snackbar-app-bar.md) |
| Grid | [Daftar: LazyColumn, LazyRow, dan grid](../compose/daftar-lazy.md) |
| Menyusun objek | [Dependency injection](../data-lokal/dependency-injection.md) |

!!! note "Selesaikan 7.4 dan 7.5 dulu"
    Artikel ini melanjutkan proyek `Restoran` dari 7.5 dan membutuhkan server dari 7.4. Servernya tidak perlu diubah.

## Rancangan

| Peran | Yang dikerjakan | Status pesanan |
|---|---|---|
| Dapur | Mulai masak | `BARU` → `DIMASAK` |
| Dapur | Selesai masak | `DIMASAK` → `SIAP` |
| Pelayan dan kasir | Menghidangkan | `SIAP` → `DIHIDANGKAN` |
| Pelayan dan kasir | Menerima pembayaran | `DIHIDANGKAN` → `LUNAS` |

Pelayan dan kasir memakai PIN yang sama, seperti di restoran kecil. Dapur juga bisa menandai menu yang habis.

```mermaid
flowchart LR
    M[LayarMenu] -->|Petugas| P{Siapa yang masuk?}
    P -->|belum ada| I[Isi PIN]
    P -->|DAPUR| D[LayarDapur]
    P -->|KASIR| K[LayarKasir]
    I -->|PIN benar| P
```

Data petugas **tidak** disimpan di Room, berbeda dengan pesanan pembeli. Antrean kemarin tidak berguna bagi dapur, dan malah berbahaya kalau dikira antrean sekarang.

## 1. Menyiapkan proyek

Lanjutkan proyek dari 7.5. Tidak ada library baru. Hasil akhirnya ada di folder `android/restoran-lengkap`.

| File | Isinya |
|---|---|
| `ModelPetugas.kt` | Bentuk data dan perhitungan tagihan |
| `Sesi.kt` | Siapa yang sedang masuk |
| `LayananPetugas.kt` | Alamat API khusus petugas |
| `PetugasRepository.kt` | Menghubungkan API dengan sesi |
| `LayarPetugas.kt`, `MasukViewModel.kt` | Mengisi PIN |
| `LayarDapur.kt`, `DapurViewModel.kt` | Dapur |
| `LayarKasir.kt`, `KasirViewModel.kt` | Hidangkan dan bayar |
| `KomponenPetugas.kt` | Bagian yang dipakai dapur dan kasir |

Semuanya berada di package yang sama dengan file dari 7.5:

![Daftar file proyek Restoran di panel Android, termasuk file untuk dapur dan kasir](../assets/images/proyek/studio-restoran-lengkap-file.png)

## 2. Sesi: siapa yang sedang masuk

Server menukar PIN dengan **token**. Aplikasi menyimpan token itu selama petugas bekerja:

```kotlin title="Sesi.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/Sesi.kt:9:27"
```

- `@Singleton` membuat seluruh aplikasi memakai satu `Sesi` yang sama.
- PIN tidak pernah disimpan. Setelah masuk, yang dipakai hanya token.
- Token hanya ada di memori. Kalau aplikasinya ditutup, petugas mengisi PIN lagi. Ini cocok untuk HP yang dipakai bergantian.

## 3. Mengirim token

```kotlin title="LayananPetugas.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/LayananPetugas.kt:11:26"
```

Menulis token di setiap fungsi mudah terlupa. **Interceptor** adalah kode yang dilewati setiap permintaan sebelum dikirim, jadi token cukup ditambahkan di satu tempat:

```kotlin title="LayananPetugas.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/LayananPetugas.kt:28:43"
```

Layanan pembeli (`LayananRestoran`) tetap terpisah, sehingga token petugas tidak ikut terkirim saat pembeli memuat menu. Alasan adanya dua klien dijelaskan di [bagian 8](#8-pembayaran-yang-jawabannya-hilang).

### Token yang tidak berlaku lagi

Server menyimpan token di memori. Setelah server dinyalakan ulang, semua token lama ditolak dengan kode 401. Repository menangani ini untuk semua permintaan:

```kotlin title="PetugasRepository.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/PetugasRepository.kt:40:43"
```

Koneksi putus **tidak** mengakhiri sesi. Wi-Fi yang mati sebentar tidak boleh memaksa koki mengetik PIN lagi.

## 4. Satu alamat, tiga tampilan

```kotlin title="LayarPetugas.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/LayarPetugas.kt:29:47"
```

Tidak ada perintah pindah layar setelah PIN benar. `Sesi` berubah, lalu Compose menggambar ulang dengan layar yang sesuai. Hal yang sama terjadi saat petugas mengetuk **Keluar** atau tokennya ditolak.

Kolom PIN memakai dua pengaturan penting:

- `PasswordVisualTransformation()` mengganti angka dengan titik.
- `KeyboardType.NumberPassword` menampilkan keyboard angka, dan keyboard tidak mengingat isinya.

!!! warning "PIN tidak memakai `rememberSaveable`"
    `rememberSaveable` menitipkan nilainya ke sistem. PIN cukup disimpan di `MasukViewModel`, lalu dikosongkan setelah dikirim.

## 5. Memantau antrean

```kotlin title="DapurViewModel.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/DapurViewModel.kt:37:43"
```

Polanya sama dengan halaman status pembeli: bertanya setiap 3 detik, dan hanya selama layarnya terlihat. Bedanya, dapur tidak pernah selesai, jadi perulangannya tidak berhenti sendiri.

`antrean` bernilai `null` sebelum server menjawab. Tanpa pembeda ini, dapur sempat melihat "Tidak ada pesanan" padahal datanya belum datang.

Layar dapur juga tidak boleh mati sendiri, karena tangan koki sering kotor:

```kotlin title="KomponenPetugas.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/KomponenPetugas.kt:117:125"
```

`onDispose` mengembalikan pengaturannya saat layar dapur ditinggalkan, supaya baterai tidak terbuang di layar lain.

## 6. Layar dapur

```kotlin title="LayarDapur.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/LayarDapur.kt:84:97"
```

- `partition` membagi satu daftar menjadi dua menurut syaratnya.
- Pesanan yang sedang dimasak ada di atas, karena itulah yang ditunggu selesai.
- Urutan dari server dipertahankan: yang memesan lebih dulu ada di atas.
- Catatan pembeli ditulis tebal dan berwarna, karena mudah terlewat.

Kartu memakai `GridCells.Adaptive(minSize = 300.dp)`: satu kolom saat HP tegak, dua saat mendatar.

Preview di `LayarDapur.kt` memakai pesanan contoh, jadi tampilannya bisa diperiksa tanpa server:

![LayarDapur.kt di mode Split dengan kode di kiri dan preview antrean di kanan](../assets/images/proyek/studio-restoran-lengkap.png)

### Mencegah ketukan ganda

Setelah **Mulai masak** diketuk, kartunya pindah ke atas dan kartu berikutnya menggantikan tempatnya. Ketukan kedua yang terlalu cepat akan mengenai pesanan orang lain.

```kotlin title="DapurViewModel.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/DapurViewModel.kt:59:68"
```

Selama `sibuk`, semua tombol mati. Jeda setengah detik di akhir memberi waktu bagi mata untuk melihat kartunya berpindah.

### Menu yang habis

Tab **Menu** berisi sakelar untuk setiap menu. Setelah diubah, menu diambil ulang dari server dan disimpan di Room. Di HP pembeli, tombolnya menjadi **Habis** setelah menunya diperbarui, dan server menolak pesanan yang telanjur memuat menu itu.

## 7. Kasir: dari pesanan menjadi tagihan

Meja 5 bisa memesan dua kali, tetapi biasanya membayar sekaligus. Karena itu pesanan dikelompokkan menurut meja:

```kotlin title="ModelPetugas.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/ModelPetugas.kt:28:37"
```

![Tagihan meja 5 berisi dua pesanan dan peringatan masih ada satu pesanan yang belum dihidangkan](../assets/images/proyek/restoran-tagihan.png){ width="270" }

Peringatan "belum dihidangkan" membantu kasir bertanya dulu: apakah tamunya sudah mau membayar, atau masih menunggu makanan?

Fungsi ini Kotlin murni, tanpa Android, jadi mudah diuji. Begitu juga dengan tombol uang cepat:

```kotlin title="ModelPetugas.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/ModelPetugas.kt:39:44"
```

Untuk tagihan Rp45.000, pilihannya adalah uang pas, Rp50.000, dan Rp100.000.

!!! info "Tagihannya tidak berubah saat dialog terbuka"
    `ProsesBayar` menyimpan salinan tagihan. Kalau pesanan lain dihidangkan saat kasir menghitung uang, totalnya tetap sama. Pesanan baru itu menjadi tagihan berikutnya.

## 8. Pembayaran yang jawabannya hilang

Di 7.5, pesanan yang tidak jelas nasibnya cukup dikirim ulang, karena server mengenali `idPermintaan`. Pembayaran tidak punya ID seperti itu. Kalau dikirim ulang, server menjawab "sudah lunas", dan kasir bingung: siapa yang membayar?

Jadi aturannya berbeda: **tanya dulu, baru bertindak**.

```mermaid
sequenceDiagram
    participant K as Kasir
    participant S as Server
    K->>S: bayar meja 5
    S->>S: tandai lunas
    S--xK: jawaban hilang
    Note over K: Tombol berubah menjadi Periksa
    K->>S: pesanan mana yang lunas?
    S->>K: pesanan 1 dan 4
    Note over K: Tampilkan struk
```

```kotlin title="KasirViewModel.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/KasirViewModel.kt:77:83"
```

```kotlin title="KasirViewModel.kt"
--8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/KasirViewModel.kt:85:97"
```

![Dialog pembayaran dengan peringatan jangan meminta uang lagi dan tombol Periksa](../assets/images/proyek/restoran-periksa.png){ width="270" }

Selama belum pasti, kolom uang dikunci dan **Batal** mati, supaya kasir tidak meminta uang dua kali.

### OkHttp mengirim ulang tanpa memberi tahu

Ini jebakan yang kami temukan saat menguji. OkHttp memakai satu sambungan untuk banyak permintaan. Kalau sambungan itu putus, secara bawaan OkHttp bisa **mengirim ulang permintaannya sendiri**. Untuk `GET /pesanan`, ini membantu. Untuk pembayaran, akibatnya begini:

1. Pembayaran sampai, dan server menandainya lunas.
2. Sambungan putus sebelum jawabannya tiba.
3. OkHttp mengirim pembayaran sekali lagi.
4. Server menolak: "sudah lunas". Kasir melihat pesan gagal, padahal uangnya sudah tercatat.

Karena itu `buatLayananPetugas` mempunyai dua klien. `POST` memakai `retryOnConnectionFailure(false)`, sedangkan yang lain tetap boleh diulang.

??? question "Kenapa tidak dimatikan untuk semuanya?"
    Kami mencobanya. Setelah aplikasi ditinggal sekitar satu menit, server menutup sambungan yang menganggur. Saat dapur dibuka lagi, permintaan pertama gagal dan muncul peringatan "Tidak bisa terhubung", padahal servernya baik-baik saja. `GET` dan `PATCH` di sini aman diulang, karena mengirimnya dua kali memberi hasil yang sama.

!!! note "Batas cara ini"
    Kalau dua kasir menagih meja yang sama pada saat bersamaan, **Periksa** tidak bisa membedakan pembayaran siapa yang tercatat. Untuk restoran yang lebih besar, tambahkan ID pada pembayaran, seperti `idPermintaan` pada pesanan.

## 9. Menguji

Test ini menirukan kejadian di atas. Permintaan pertama membuka sambungan, lalu sambungan itu putus tepat setelah pembayaran sampai:

```kotlin title="PetugasRepositoryTest.kt"
--8<-- "restoran-lengkap/app/src/test/java/id/belajarandroid/restoran/PetugasRepositoryTest.kt:92:101"
```

`requestCount` harus 2: satu untuk daftar pesanan dan satu untuk pembayaran. Coba ubah `false` menjadi `true` di `LayananPetugas.kt`, dan test ini akan gagal.

=== "macOS"

    ```bash
    ./gradlew testDebugUnitTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat testDebugUnitTest
    ```

=== "Linux"

    ```bash
    ./gradlew testDebugUnitTest
    ```

## 10. Mencoba alur lengkap

Nyalakan server dari 7.4 dan catat kedua PIN yang tampil di konsolnya. Sambungkan HP atau emulator:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb reverse tcp:8080 tcp:8080
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb reverse tcp:8080 tcp:8080
    ```

Satu emulator sudah cukup: berganti peran lewat **Keluar**. Kalau punya dua perangkat, jalankan `adb -s <serial> reverse tcp:8080 tcp:8080` untuk masing-masing, supaya perubahannya terlihat langsung di kedua layar.

| Langkah | Hasil yang benar |
|---|---|
| Sebagai pembeli, pesan Nasi Goreng untuk meja 5 | Status "Menunggu dapur" |
| Kembali ke menu, ketuk **Petugas**, isi PIN yang salah | "PIN salah" |
| Isi PIN dapur | Pesanan meja 5 ada di antrean |
| Ketuk **Mulai masak**, lalu **Siap diantar** | Pesanan hilang dari antrean |
| Ketuk **Keluar**, lalu isi PIN kasir | Pesanan ada di tab **Hidangkan** |
| Ketuk **Sudah dihidangkan**, lalu buka tab **Bayar** | Tagihan meja 5 muncul |
| Ketuk **Bayar**, isi uang yang kurang | "Kurang Rp…", tombolnya mati |
| Pilih uang yang cukup, ketuk **Terima pembayaran** | Struk dengan kembalian |
| Buka **Pesanan saya** sebagai pembeli | Status "Lunas" |
| Saat di layar dapur, matikan server lalu nyalakan lagi | Peringatan, lalu diminta mengisi PIN |

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| "PIN salah", padahal kemarin benar | PIN acak berganti setiap server dinyalakan. Lihat konsolnya, atau isi `PIN_DAPUR` dan `PIN_KASIR` seperti di 7.4 |
| "Terlalu sering mencoba, tunggu sebentar" | Server membatasi 10 percobaan per menit. Tunggu satu menit |
| "Sesi berakhir karena server dinyalakan ulang" | Wajar. Isi PIN lagi. Pesanan lama juga hilang, karena server menyimpannya di memori |
| Tagihan tidak muncul di tab **Bayar** | Pesanannya belum ditandai **Sudah dihidangkan** |
| "Tidak bisa terhubung ke server restoran" | Server mati, atau `adb reverse` perlu dijalankan lagi |

## Latihan

1. **Tampilkan lama menunggu** di kartu dapur, misalnya "12 menit".
2. **Bunyikan nada** saat ada pesanan baru di dapur.
3. **Tambahkan tab Riwayat** untuk kasir, berisi pesanan yang lunas dan jumlah pendapatannya.

??? tip "Petunjuk nomor 3"
    `petugas.pesanan(Status.LUNAS)` sudah bisa dipakai. Jumlahkan dengan `sumOf { it.total }`.

## Ringkasan

- Token ditambahkan di satu tempat dengan interceptor, dan kode 401 mengakhiri sesi.
- Layar mengikuti `Sesi`, jadi tidak perlu perintah pindah layar.
- Tombol dimatikan sebentar setelah daftar berubah, supaya ketukan ganda tidak salah sasaran.
- Untuk pembayaran yang belum pasti, tanyakan dulu ke server. Jangan mengirim ulang, dan pastikan library juga tidak melakukannya.

Proyek restoran selesai: satu server dan satu aplikasi untuk pembeli, dapur, dan kasir.

## Kode lengkap

File yang tidak tercantum di sini sama dengan [7.5](restoran-pembeli.md#kode-lengkap).

### Baru di artikel ini

??? example "ModelPetugas.kt"
    ```kotlin title="ModelPetugas.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/ModelPetugas.kt"
    ```

??? example "Sesi.kt"
    ```kotlin title="Sesi.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/Sesi.kt"
    ```

??? example "LayananPetugas.kt"
    ```kotlin title="LayananPetugas.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/LayananPetugas.kt"
    ```

??? example "PetugasRepository.kt"
    ```kotlin title="PetugasRepository.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/PetugasRepository.kt"
    ```

??? example "MasukViewModel.kt"
    ```kotlin title="MasukViewModel.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/MasukViewModel.kt"
    ```

??? example "DapurViewModel.kt"
    ```kotlin title="DapurViewModel.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/DapurViewModel.kt"
    ```

??? example "KasirViewModel.kt"
    ```kotlin title="KasirViewModel.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/KasirViewModel.kt"
    ```

??? example "KomponenPetugas.kt"
    ```kotlin title="KomponenPetugas.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/KomponenPetugas.kt"
    ```

??? example "LayarPetugas.kt"
    ```kotlin title="LayarPetugas.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/LayarPetugas.kt"
    ```

??? example "LayarDapur.kt"
    ```kotlin title="LayarDapur.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/LayarDapur.kt"
    ```

??? example "LayarKasir.kt"
    ```kotlin title="LayarKasir.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/LayarKasir.kt"
    ```

??? example "PetugasRepositoryTest.kt"
    ```kotlin title="PetugasRepositoryTest.kt"
    --8<-- "restoran-lengkap/app/src/test/java/id/belajarandroid/restoran/PetugasRepositoryTest.kt"
    ```

### Berubah dari 7.5

??? example "LayananRestoran.kt"
    ```kotlin title="LayananRestoran.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/LayananRestoran.kt"
    ```

??? example "ModulData.kt"
    ```kotlin title="ModulData.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/ModulData.kt"
    ```

??? example "Hasil.kt"
    ```kotlin title="Hasil.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/Hasil.kt"
    ```

??? example "Komponen.kt"
    ```kotlin title="Komponen.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/Komponen.kt"
    ```

??? example "LayarMenu.kt"
    ```kotlin title="LayarMenu.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/LayarMenu.kt"
    ```

??? example "NavigasiRestoran.kt"
    ```kotlin title="NavigasiRestoran.kt"
    --8<-- "restoran-lengkap/app/src/main/java/id/belajarandroid/restoran/NavigasiRestoran.kt"
    ```

Kode lengkap juga ada di folder [`android/restoran-lengkap`](https://github.com/topekox/materi-android/tree/main/android/restoran-lengkap).

## Referensi

- [Interceptor di OkHttp](https://github.com/square/okhttp/blob/master/docs/features/interceptors.md)
- [Sambungan di OkHttp](https://github.com/square/okhttp/blob/master/docs/features/connections.md)
- [Efek samping di Compose](https://developer.android.com/develop/ui/compose/side-effects)
- [Tab di Compose](https://developer.android.com/develop/ui/compose/components/tabs)
- [Menjaga layar tetap menyala](https://developer.android.com/develop/background-work/background-tasks/awake/screen-on)
