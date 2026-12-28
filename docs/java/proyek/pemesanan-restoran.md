# Pemesanan Restoran

Pembeli duduk, membuka menu bergambar di HP, memesan, lalu melihat pesanannya dimasak. Kita membuat aplikasinya dengan Java, memakai server dari bab Proyek.

=== "Menu"

    ![Menu bergambar dalam dua kolom dengan tombol Tambah dan tombol Lihat keranjang](../../assets/images/java/restoran-java-pilih.png){ width="270" }

=== "Keranjang"

    ![Keranjang berisi dua menu, catatan Tidak pedas, dan nomor meja 4](../../assets/images/java/restoran-java-keranjang.png){ width="270" }

=== "Status"

    ![Halaman pesanan dengan status Sedang dimasak dan garis kemajuan](../../assets/images/java/restoran-java-masak.png){ width="270" }

=== "Tanpa jawaban"

    ![Keranjang terkunci dengan penjelasan dan tombol Kirim ulang](../../assets/images/java/restoran-java-pasti.png){ width="270" }

**Yang akan kamu pelajari:**

- menangani permintaan yang nasibnya tidak jelas, tanpa membuat pesanan ganda
- membuat keranjang yang tetap ada setelah aplikasi ditutup
- memantau status dengan bertanya berkala, dan berhenti saat layarnya tidak terlihat
- membedakan "server menolak" dan "server tidak menjawab" dengan `sealed interface`

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Permintaan ke server | [Mengirim, mengubah, dan menghapus data](../rest-api/mengirim-data.md) |
| Pesan kesalahan | [Menangani loading dan error](../rest-api/loading-dan-error.md) |
| Gambar menu | [Menampilkan gambar dari internet](../rest-api/gambar-dari-internet.md) |
| Menu tetap tampil saat offline | [Menyimpan data API untuk dipakai offline](../rest-api/data-offline.md) |
| Transaksi database | [Relasi dan migrasi database](../data-lokal/relasi-dan-migrasi.md) |

Aplikasi ini hanya untuk pembeli. Layar dapur dan kasir ada di [Restoran: Dapur dan Kasir](../../proyek/restoran-dapur-dan-kasir.md), yang ditulis dengan Kotlin tetapi memakai server yang sama.

## Rancangan

```mermaid
flowchart LR
    A[Activity] --> V[ViewModel]
    V --> R[RestoranRepository]
    R --> D[(Room)]
    R <-->|Retrofit| S[Server restoran]
```

Yang disimpan di Room:

| Tabel | Isinya |
|---|---|
| `menu` | Salinan menu dari server |
| `keranjang` | Pilihan pembeli yang belum dipesan |
| `pengiriman` | Paling banyak satu baris: pesanan yang sedang dikirim |
| `pesanan` | Pesanan yang sudah diterima server |

Alamat server yang dipakai:

| Alamat | Gunanya |
|---|---|
| `GET /menu` | Mengambil menu |
| `POST /pesanan` | Memesan |
| `GET /pesanan/{id}` | Memeriksa status |
| `POST /pesanan/{id}/batal` | Membatalkan, selama belum dimasak |

## 1. Menyalakan server

Servernya ada di folder `android/restoran-server`. Kamu cukup menjalankannya. Cara kerjanya dijelaskan di [Restoran: Server REST API](../../proyek/restoran-server.md). Dari folder itu:

=== "macOS"

    ```bash
    ./gradlew run
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat run
    ```

=== "Linux"

    ```bash
    ./gradlew run
    ```

Biarkan terminalnya terbuka. Lalu sambungkan emulator atau HP ke server itu:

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

## 2. Menyiapkan proyek

Buat proyek **Empty Views Activity** dengan bahasa Java, bernama `Restoran Java` dan ber-package `id.belajarandroid.restoranjava`. Library dan `izin_server.xml`-nya sama dengan [Menyimpan data API untuk dipakai offline](../rest-api/data-offline.md), ditambah `lifecycle-viewmodel-savedstate`.

![Panel Android memperlihatkan file proyek Restoran Java](../../assets/images/java/studio-restoran-java-file.png)

## 3. Data

```java title="PesananBaru.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PesananBaru.java:7:14"
```

Harga tidak ikut dikirim. Kalau server percaya pada harga dari aplikasi, siapa pun bisa mengirim nasi goreng seharga Rp 1. Aplikasi menampilkan total hanya sebagai perkiraan, dan yang berlaku adalah total dari server.

`@Keep` wajib ada di semua class yang menjadi JSON, termasuk enum `Status`. Tanpa itu, namanya disingkat di versi rilis dan tidak cocok lagi dengan JSON.

Room tidak bisa menyimpan `List`, jadi isi pesanan disimpan sebagai teks JSON:

```java title="Konverter.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Konverter.java:15:18"
```

```java title="Konverter.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Konverter.java:20:23"
```

### Menu dan jumlahnya sekaligus

```java title="RestoranDao.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranDao.java:18:25"
```

`LEFT JOIN` menempelkan jumlah di keranjang ke setiap menu. Karena Room mengamati kedua tabel, angka di kartu menu ikut berubah begitu keranjangnya berubah.

![Layout menu di mode Split Android Studio](../../assets/images/java/studio-restoran-java.png)

## 4. Tiga macam hasil

Menampilkan menu yang gagal dimuat itu mudah: coba lagi saja. Memesan berbeda. Bayangkan kamu mengetuk **Pesan**, lalu Wi-Fi terputus. Ada dua kemungkinan:

1. Pesanannya tidak pernah sampai ke server.
2. Pesanannya sampai dan mulai dimasak, tetapi **jawabannya** yang hilang.

Dari sisi aplikasi, keduanya terlihat sama. Jadi hasilnya bukan dua, melainkan tiga:

```java title="Hasil.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Hasil.java:8:20"
```

`sealed interface` berarti jenisnya hanya tiga ini, dan tidak ada class lain yang bisa menambahkannya.

```java title="Hasil.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Hasil.java:22:35"
```

| Yang terjadi | Hasil | Yang harus dilakukan |
|---|---|---|
| Kode 2xx dan isinya terbaca | `Berhasil` | Simpan |
| Kode 4xx, misalnya menu habis | `Ditolak` | Perbaiki isinya |
| Kode 5xx, terputus, atau isinya aneh | `TidakPasti` | Kirim ulang permintaan yang **sama** |

## 5. Memesan tanpa ganda

Kuncinya adalah `idPermintaan`, sebuah id acak yang dibuat aplikasi. Kalau server menerima id yang sama dua kali, ia mengembalikan pesanan yang sudah ada, bukan membuat yang baru.

```mermaid
sequenceDiagram
    participant A as Aplikasi
    participant S as Server
    A->>A: simpan id abc, kunci keranjang
    A->>S: pesan (id abc)
    S->>S: buat pesanan 2
    S--xA: jawaban hilang
    A->>S: kirim ulang (id abc)
    S-->>A: ini pesanan 2
    A->>A: kosongkan keranjang, buka kunci
```

Supaya itu berhasil, id-nya harus disimpan **sebelum** dikirim, dan isi keranjang tidak boleh berubah selama nasibnya belum jelas:

```java title="RestoranDao.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranDao.java:129:145"
```

Selama ada baris di tabel `pengiriman`, `ubahJumlah()` dan `ubahCatatan()` tidak melakukan apa pun. Karena kuncinya di database, keranjang tetap terkunci walaupun aplikasinya ditutup di tengah jalan.

```java title="RestoranRepository.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranRepository.java:74:91"
```

- **Berhasil:** `selesaiMemesan()` menyimpan pesanan, mengosongkan keranjang, dan membuka kunci dalam satu transaksi.
- **Ditolak:** kuncinya dibuka supaya pembeli bisa memperbaiki keranjangnya.
- **Tidak pasti:** kuncinya dibiarkan, dan tombolnya berubah menjadi **Kirim ulang**.

Tombol **Kirim ulang** selalu bisa ditekan, juga kalau menunya sekarang sudah habis. Pesanannya mungkin sudah diterima sebelum menunya habis, dan hanya server yang tahu.

### Dua executor

```java title="RestoranModule.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranModule.java:40:46"
```

```java title="RestoranModule.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranModule.java:48:54"
```

Menunggu server bisa makan waktu 10 detik. Kalau keduanya memakai satu thread, ketukan **+** baru terasa setelah server menjawab. `@Named` memberi tahu Hilt executor mana yang diminta.

## 6. Keranjang

Tombol **Pesan** bergantung pada banyak hal: isi keranjang, meja, menu yang habis, kunci, dan pengiriman yang sedang berjalan. Daripada setiap kejadian mengubah tombolnya sendiri-sendiri, semuanya memanggil satu method yang menghitung ulang dari awal:

```java title="KeranjangActivity.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/KeranjangActivity.java:56:91"
```

Kalau server menolak karena menunya habis, `KeranjangViewModel` langsung mengambil menu terbaru, sehingga tulisan **Habis** muncul di baris yang tepat.

## 7. Memantau status

Server kita tidak bisa menghubungi aplikasi lebih dulu. Jadi, aplikasi yang bertanya setiap 3 detik:

```java title="PesananActivity.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PesananActivity.java:48:51"
```

```java title="PesananActivity.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PesananActivity.java:53:58"
```

```java title="PesananActivity.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PesananActivity.java:60:63"
```

`onStart` dan `onStop` adalah pasangan yang tepat, karena tidak ada gunanya bertanya kalau layarnya tidak terlihat.

ViewModel yang memutuskan apakah pertanyaannya perlu dikirim:

```java title="PesananViewModel.java"
--8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PesananViewModel.java:40:51"
```

Pertanyaan baru tidak dikirim sebelum yang lama dijawab, dan berhenti setelah pesanannya lunas atau dibatalkan. Kalau koneksinya terputus, status terakhir dari Room tetap tampil bersama pesan kesalahannya.

Cara ini disebut **polling**. Untuk satu restoran, cara ini cukup. Untuk ribuan pengguna, lebih hemat kalau server yang memberi tahu, misalnya lewat [push notification](../firebase/push-notification.md).

## 8. Mencoba

1. Jalankan aplikasinya. Delapan menu bergambar muncul.
2. Pilih beberapa menu, buka keranjang, tambahkan catatan, isi nomor meja, lalu ketuk **Pesan**.
3. Untuk mengubah statusnya, masuk sebagai dapur di [aplikasi Dapur dan Kasir](../../proyek/restoran-dapur-dan-kasir.md) dengan PIN dari terminal server. Status di aplikasi pembeli berubah paling lambat sekitar 3 detik kemudian.
4. Isi keranjang lagi, hentikan server dengan ++ctrl+c++, lalu ketuk **Pesan**. Keranjangnya terkunci. Tutup aplikasinya, buka lagi, dan kuncinya tetap ada.
5. Nyalakan server, lalu ketuk **Kirim ulang**.

Data server hanya ada di memori. Setelah server dimatikan, pesanan lama tidak dikenal lagi, dan aplikasi menghapusnya saat kamu membukanya.

### Membuktikan tidak ada pesanan ganda

Langkah 4 hanya menguji pesanan yang tidak pernah sampai. Untuk kemungkinan kedua, kami memasang program perantara yang meneruskan pesanan ke server, lalu membuang jawabannya. Setelah **Kirim ulang**, catatannya seperti ini:

```text
POST {"idPermintaan":"f7d29d61-...","item":[...],"meja":7} -> 201 DIBUANG
POST {"idPermintaan":"f7d29d61-...","item":[...],"meja":7} -> 201
```

Dua kali dikirim dengan id yang sama, dan hasilnya tetap satu: pesanan nomor 2.

Hal yang sama diperiksa oleh test, dengan server tiruan:

```java title="androidTest/RestoranRepositoryTest.java"
--8<-- "restoran-java/app/src/androidTest/java/id/belajarandroid/restoranjava/RestoranRepositoryTest.java:94:108"
```

Ada 3 unit test untuk `Hasil` dan 7 test untuk repository. Test repository membutuhkan emulator yang menyala, tetapi tidak membutuhkan server restoran:

=== "macOS dan Linux"

    ```bash
    ./gradlew testDebugUnitTest connectedDebugAndroidTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat testDebugUnitTest connectedDebugAndroidTest
    ```

!!! note "Yang sudah dan belum diuji"
    Aplikasi ini sudah dicoba di emulator Android 17, termasuk versi rilisnya, posisi mendatar, dan tema gelap. Status dapur dan kasir kami ubah dengan mengirim perintah langsung ke server. Kami belum mencobanya di HP asli.

!!! warning "Untuk belajar, bukan untuk restoran sungguhan"
    Datanya dikirim lewat HTTP tanpa enkripsi, dan itu hanya diizinkan ke `127.0.0.1`. Restoran sungguhan membutuhkan HTTPS dan server yang menyimpan datanya di database.

## Kalau ada masalah

| Gejala | Penyebab dan perbaikan |
|---|---|
| "Tidak bisa terhubung ke server restoran" | Pastikan servernya menyala, lalu jalankan `adb reverse` lagi. Perintah itu perlu diulang setiap kali emulator dinyalakan ulang. |
| Gambarnya tidak muncul, tetapi menunya ada | Menunya berasal dari Room. Servernya sedang tidak terhubung. |
| `CLEARTEXT communication ... not permitted` | `izin_server.xml` belum dipasang di manifest, atau alamatnya bukan `127.0.0.1`. |
| Pesanan hilang dari **Pesananku** | Servernya pernah dimatikan, jadi pesanannya sudah tidak ada. |
| `Address already in use` di terminal | Masih ada server lain di port 8080. Tutup terminal yang lama. |

## Latihan

1. Tambahkan pencarian nama menu di atas pilihan kategori.
2. Tambahkan tombol **Pesan lagi** di halaman pesanan yang memasukkan menu yang sama ke keranjang.
3. Perpanjang jeda pemantauan menjadi 6, 12, lalu 24 detik selama server tidak terhubung, dan kembalikan ke 3 detik setelah tersambung.

??? success "Petunjuk"
    1. Tambahkan parameter kedua di `menu()` dengan `instr(lower(menu.nama), lower(:kata)) > 0`, seperti di [Buku Utang](buku-utang.md).
    2. Panggil `ubahJumlah()` untuk setiap isi pesanan. Perhatikan menu yang sudah habis atau sudah tidak ada.
    3. Simpan jedanya sebagai variabel di Activity. Gandakan saat `masalah()` berisi, dan kembalikan saat `null`.

## Ringkasan

- "Tidak ada jawaban" tidak sama dengan "gagal". Perlakukan sebagai hasil ketiga.
- Buat id permintaan di aplikasi, simpan sebelum dikirim, dan pakai lagi saat mengirim ulang.
- Kunci isi keranjang di database selama nasibnya belum jelas.
- Harga dan total dihitung server.
- Hentikan polling saat layarnya tidak terlihat.

Ini artikel terakhir di bab Android dengan Java. Kamu sudah membuat aplikasi dari proyek kosong sampai aplikasi yang terhubung ke server. Untuk merilisnya, buka lagi [Build rilis dan tanda tangan aplikasi](../pengujian-dan-rilis/build-rilis.md).

## Kode lengkap

??? example "BarisMenu.java"
    ```java title="BarisMenu.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/BarisMenu.java"
    ```

??? example "Hasil.java"
    ```java title="Hasil.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Hasil.java"
    ```

??? example "Hidangan.java"
    ```java title="Hidangan.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Hidangan.java"
    ```

??? example "ItemKeranjang.java"
    ```java title="ItemKeranjang.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/ItemKeranjang.java"
    ```

??? example "JarakTepi.java"
    ```java title="JarakTepi.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/JarakTepi.java"
    ```

??? example "KeranjangActivity.java"
    ```java title="KeranjangActivity.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/KeranjangActivity.java"
    ```

??? example "KeranjangAdapter.java"
    ```java title="KeranjangAdapter.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/KeranjangAdapter.java"
    ```

??? example "KeranjangViewModel.java"
    ```java title="KeranjangViewModel.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/KeranjangViewModel.java"
    ```

??? example "KlienRestoran.java"
    ```java title="KlienRestoran.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/KlienRestoran.java"
    ```

??? example "Konverter.java"
    ```java title="Konverter.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Konverter.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/MainActivity.java"
    ```

??? example "MenuAdapter.java"
    ```java title="MenuAdapter.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/MenuAdapter.java"
    ```

??? example "MenuViewModel.java"
    ```java title="MenuViewModel.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/MenuViewModel.java"
    ```

??? example "PembacaGalat.java"
    ```java title="PembacaGalat.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PembacaGalat.java"
    ```

??? example "PengamatTeks.java"
    ```java title="PengamatTeks.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PengamatTeks.java"
    ```

??? example "Pengiriman.java"
    ```java title="Pengiriman.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Pengiriman.java"
    ```

??? example "PengubahJumlah.java"
    ```java title="PengubahJumlah.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PengubahJumlah.java"
    ```

??? example "Pesan.java"
    ```java title="Pesan.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Pesan.java"
    ```

??? example "Pesanan.java"
    ```java title="Pesanan.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Pesanan.java"
    ```

??? example "PesananActivity.java"
    ```java title="PesananActivity.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PesananActivity.java"
    ```

??? example "PesananBaru.java"
    ```java title="PesananBaru.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PesananBaru.java"
    ```

??? example "PesananViewModel.java"
    ```java title="PesananViewModel.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/PesananViewModel.java"
    ```

??? example "RestoranApi.java"
    ```java title="RestoranApi.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranApi.java"
    ```

??? example "RestoranApp.java"
    ```java title="RestoranApp.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranApp.java"
    ```

??? example "RestoranDao.java"
    ```java title="RestoranDao.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranDao.java"
    ```

??? example "RestoranDatabase.java"
    ```java title="RestoranDatabase.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranDatabase.java"
    ```

??? example "RestoranModule.java"
    ```java title="RestoranModule.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranModule.java"
    ```

??? example "RestoranRepository.java"
    ```java title="RestoranRepository.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RestoranRepository.java"
    ```

??? example "RiwayatActivity.java"
    ```java title="RiwayatActivity.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RiwayatActivity.java"
    ```

??? example "RiwayatAdapter.java"
    ```java title="RiwayatAdapter.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RiwayatAdapter.java"
    ```

??? example "RiwayatViewModel.java"
    ```java title="RiwayatViewModel.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/RiwayatViewModel.java"
    ```

??? example "Rupiah.java"
    ```java title="Rupiah.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Rupiah.java"
    ```

??? example "Status.java"
    ```java title="Status.java"
    --8<-- "restoran-java/app/src/main/java/id/belajarandroid/restoranjava/Status.java"
    ```

??? example "layout/activity_keranjang.xml"
    ```xml title="layout/activity_keranjang.xml"
    --8<-- "restoran-java/app/src/main/res/layout/activity_keranjang.xml"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "restoran-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/activity_pesanan.xml"
    ```xml title="layout/activity_pesanan.xml"
    --8<-- "restoran-java/app/src/main/res/layout/activity_pesanan.xml"
    ```

??? example "layout/activity_riwayat.xml"
    ```xml title="layout/activity_riwayat.xml"
    --8<-- "restoran-java/app/src/main/res/layout/activity_riwayat.xml"
    ```

??? example "layout/baris_keranjang.xml"
    ```xml title="layout/baris_keranjang.xml"
    --8<-- "restoran-java/app/src/main/res/layout/baris_keranjang.xml"
    ```

??? example "layout/baris_riwayat.xml"
    ```xml title="layout/baris_riwayat.xml"
    --8<-- "restoran-java/app/src/main/res/layout/baris_riwayat.xml"
    ```

??? example "layout/chip_kategori.xml"
    ```xml title="layout/chip_kategori.xml"
    --8<-- "restoran-java/app/src/main/res/layout/chip_kategori.xml"
    ```

??? example "layout/dialog_catatan.xml"
    ```xml title="layout/dialog_catatan.xml"
    --8<-- "restoran-java/app/src/main/res/layout/dialog_catatan.xml"
    ```

??? example "layout/kartu_menu.xml"
    ```xml title="layout/kartu_menu.xml"
    --8<-- "restoran-java/app/src/main/res/layout/kartu_menu.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "restoran-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "test/HasilTest.java"
    ```java title="test/HasilTest.java"
    --8<-- "restoran-java/app/src/test/java/id/belajarandroid/restoranjava/HasilTest.java"
    ```

??? example "androidTest/RestoranRepositoryTest.java"
    ```java title="androidTest/RestoranRepositoryTest.java"
    --8<-- "restoran-java/app/src/androidTest/java/id/belajarandroid/restoranjava/RestoranRepositoryTest.java"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "restoran-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "restoran-java/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "restoran-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "restoran-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "restoran-java/gradle/libs.versions.toml"
    ```

Kode lengkap, termasuk ikonnya, juga ada di folder [`android/restoran-java`](https://github.com/topekox/materi-android/tree/main/android/restoran-java).

## Referensi

- [Retrofit](https://lysine.dev/retrofit/)
- [Room: referencing complex data](https://developer.android.com/training/data-storage/room/referencing-data)
- [Build an offline-first app](https://developer.android.com/topic/architecture/data-layer/offline-first)
- [Sealed classes and interfaces (Java 17)](https://docs.oracle.com/en/java/javase/17/language/sealed-classes-and-interfaces.html)
- [Hilt: qualifiers](https://developer.android.com/training/dependency-injection/hilt-android#multiple-bindings)
