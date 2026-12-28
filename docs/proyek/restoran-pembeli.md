# Restoran: Aplikasi Pembeli

Server restoran sudah siap. Sekarang kita membuat aplikasi yang dipegang pembeli: melihat menu bergambar, mengisi keranjang, memesan, dan memantau pesanannya sampai dihidangkan.

=== "Menu"

    ![Menu bergambar dengan tombol Tambah dan tombol Lihat keranjang di bawah](../assets/images/proyek/restoran-menu.png){ width="270" }

=== "Keranjang"

    ![Keranjang berisi dua Nasi Goreng dan satu Es Teh untuk meja 5](../assets/images/proyek/restoran-keranjang.png){ width="270" }

=== "Status"

    ![Pesanan 1 untuk meja 5 berstatus Sedang dimasak](../assets/images/proyek/restoran-status.png){ width="270" }

=== "Koneksi putus"

    ![Keranjang terkunci dengan tombol Kirim ulang](../assets/images/proyek/restoran-terkunci.png){ width="270" }

=== "Gelap"

    ![Menu dengan tema gelap](../assets/images/proyek/restoran-gelap.png){ width="270" }

=== "Mendatar"

    ![Menu dengan HP mendatar, lima kolom](../assets/images/proyek/restoran-datar.png){ width="572" }

**Yang akan kamu pelajari:**

- menyambungkan aplikasi ke server di komputermu sendiri
- memuat gambar dari server dengan Coil
- menyimpan menu dan keranjang supaya tetap ada saat koneksi putus
- mengirim pesanan dengan aman walaupun jawabannya hilang
- memantau status hanya selama layarnya terlihat

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Server | [Restoran: Server REST API](restoran-server.md) |
| Mengambil dan mengirim data | [Retrofit](../api-firebase/retrofit.md) |
| Menyimpan menu di HP | [Menangani loading dan error](../api-firebase/loading-dan-error.md) |
| Keranjang | [Entity, DAO, dan database](../data-lokal/entity-dao-database.md) |
| Menyusun semuanya | [Dependency injection](../data-lokal/dependency-injection.md) |
| Menampilkan gambar | [Album foto](album-foto.md) |
| Berpindah layar | [Navigasi](../compose/navigasi.md) |

!!! note "Selesaikan 7.4 dulu"
    Aplikasi ini membutuhkan server dari artikel sebelumnya. Tanpa server, menunya kosong.

## Rancangan

```mermaid
flowchart LR
    A[LayarMenu] -->|Lihat keranjang| B[LayarKeranjang]
    B -->|berhasil dipesan| C[LayarPesanan]
    A -->|Pesanan saya| D[LayarRiwayat]
    D --> C
```

```mermaid
flowchart LR
    L[Layar] --> V[ViewModel]
    V --> R[RestoranRepository]
    R --> S[LayananRestoran<br>Retrofit]
    R --> D[(RestoranDao<br>Room)]
    S <-->|HTTP| K[(Server)]
```

Layar selalu membaca dari Room. Server hanya memperbarui isi Room. Karena itu menu dan pesanan terakhir tetap terlihat walaupun server mati.

| Tabel Room | Isinya |
|---|---|
| `menu` | Salinan menu dari server |
| `keranjang` | Pilihan pembeli yang belum dipesan |
| `pengiriman` | Pesanan yang sedang dikirim, paling banyak satu baris |
| `pesanan` | Pesanan yang sudah diterima server |

## 1. Menyiapkan proyek

Buat proyek dengan template **Empty Activity**, beri nama `Restoran`, dan isi package `id.belajarandroid.restoran`. Proyek contohnya ada di folder `android/restoran-pembeli`.

![Daftar file proyek Restoran di panel Android](../assets/images/proyek/studio-restoran-pembeli-file.png)

Sebagian besar library sudah kamu kenal dari proyek sebelumnya. Yang baru hanya `coil-network-okhttp`: di [Album foto](album-foto.md), Coil membaca file di HP, sedangkan sekarang gambarnya diambil lewat internet.

```kotlin title="app/build.gradle.kts"
--8<-- "restoran-pembeli/app/build.gradle.kts:48:73"
```

Alamat server ditulis di satu tempat, lalu dibaca kode Kotlin lewat `BuildConfig`:

```kotlin title="app/build.gradle.kts"
--8<-- "restoran-pembeli/app/build.gradle.kts:23:24"
```

Aktifkan `buildConfig = true` di dalam `buildFeatures`. Nanti, saat server pindah ke alamat lain, kodenya tidak perlu diubah.

### Izin internet dan HTTP

```xml title="AndroidManifest.xml"
--8<-- "restoran-pembeli/app/src/main/AndroidManifest.xml:5:5"
```

Android menolak `http://` yang tidak terenkripsi. Kita membuat satu pengecualian, khusus untuk `127.0.0.1`:

```xml title="res/xml/izin_server.xml"
--8<-- "restoran-pembeli/app/src/main/res/xml/izin_server.xml:2:6"
```

Hubungkan file ini lewat `android:networkSecurityConfig="@xml/izin_server"` di tag `<application>`. Jangan memakai `usesCleartextTraffic="true"`, karena itu mengizinkan HTTP ke semua alamat.

`127.0.0.1` berarti "perangkat ini sendiri", jadi datanya tidak pernah melewati jaringan Wi-Fi.

### Menyambungkan HP ke komputer

Bagi HP, `127.0.0.1` adalah HP itu sendiri, bukan komputermu. `adb reverse` membuat terowongan dari HP ke komputer. Nyalakan server dari 7.4, sambungkan emulator atau HP lewat kabel USB, lalu jalankan:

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

Hasilnya `8080`. Ulangi perintah ini setiap kali emulator dinyalakan ulang atau kabelnya dicabut.

## 2. Bentuk data

```kotlin title="Model.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/Model.kt:9:42"
)
```

Satu kelas dipakai untuk dua hal: `@Serializable` untuk membaca JSON, dan `@Entity` untuk menjadi tabel. Ini praktis selama bentuk keduanya sama. Kalau suatu saat berbeda, pisahkan menjadi dua kelas.

Urutan di dalam `Status` penting. Enum bisa dibandingkan menurut urutannya, dan itu dipakai untuk menggambar langkah yang sudah dilewati.

Keranjang dan pengiriman hanya ada di HP:

```kotlin title="Model.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/Model.kt:63:80"
}
```

`ItemKeranjang` tidak menyimpan nama dan harga. Keduanya selalu diambil dari tabel `menu`, supaya harga di keranjang ikut berubah saat menunya diperbarui.

## 3. Berbicara dengan server

```kotlin title="LayananRestoran.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/LayananRestoran.kt:15:27"
```

Setiap permintaan punya tiga kemungkinan akhir:

```kotlin title="Hasil.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/Hasil.kt:7:30"
}
```

| Hasil | Contoh | Yang harus dilakukan |
|---|---|---|
| `Berhasil` | Kode 200 atau 201 | Simpan datanya |
| `Ditolak` | Kode 4xx, "Es Teh sudah habis" | Tampilkan pesannya, pengguna memperbaiki |
| `TidakPasti` | Koneksi putus, waktu habis, atau kode 5xx | Kirim ulang permintaan yang **sama** |

Pemula sering menganggap koneksi putus sama dengan "gagal". Untuk `GET /menu` itu tidak masalah. Untuk pesanan, bedanya besar: bisa jadi pesanannya sudah sampai ke dapur dan hanya *jawabannya* yang hilang.

## 4. Menyimpan di HP

```kotlin title="RestoranDao.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/RestoranDao.kt:9:92"
```

Tiga hal yang perlu diperhatikan:

- **`ubahJumlah` menerima selisih, bukan jumlah akhir.** Kalau tombol **+** diketuk cepat dua kali, layar mungkin belum sempat menampilkan angka baru. Dengan selisih, keduanya tetap terhitung.
- **`selesaiMemesan` memakai `@Transaction`.** Menyimpan pesanan, mengosongkan keranjang, dan membuka kunci terjadi bersama-sama atau tidak sama sekali.
- **`pengiriman() != null` berarti keranjang terkunci.** Alasannya ada di bagian berikut.

Daftar item di dalam pesanan disimpan sebagai teks JSON lewat `@ColumnTypeConverter`, karena tidak pernah dicari satu per satu:

```kotlin title="RestoranDatabase.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/RestoranDatabase.kt:8:23"
}
```

## 5. Mengirim pesanan dengan aman

Bayangkan urutan ini:

```mermaid
sequenceDiagram
    participant A as Aplikasi
    participant S as Server
    A->>S: pesan, idPermintaan = X
    S->>S: simpan pesanan 7
    S--xA: jawaban hilang (Wi-Fi putus)
    Note over A: Berhasil atau gagal?
    A->>S: pesan lagi, idPermintaan = X
    S->>S: X sudah ada
    S->>A: pesanan 7
```

Kuncinya ada di `idPermintaan`: pengiriman ulang harus memakai ID yang sama. Server dari 7.4 mengenalinya dan tidak membuat pesanan kedua.

```kotlin title="RestoranRepository.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/RestoranRepository.kt:34:49"
```

1. ID disimpan di Room **sebelum** dikirim. Kalau aplikasinya mati di tengah jalan, ID-nya masih ada saat dibuka lagi.
2. Berhasil: keranjang dikosongkan dan kunci dibuka.
3. Ditolak: kunci dibuka, karena sudah pasti tidak ada pesanan yang dibuat.
4. Tidak pasti: kunci dibiarkan. Pengguna hanya bisa mengetuk **Kirim ulang**.

Kenapa keranjangnya harus dikunci? Kalau isinya boleh diubah lalu dikirim dengan ID yang sama, server akan mengembalikan pesanan *lama* dan perubahannya hilang. Kalau dikirim dengan ID baru, pesanannya bisa menjadi dua.

## 6. ViewModel

```kotlin title="KeranjangViewModel.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/KeranjangViewModel.kt:15:57"
```

Setelah ditolak, menu langsung diperbarui, sehingga tanda "Sudah habis" muncul di baris yang bermasalah.

## 7. Layar menu

Buka `LayarMenu.kt` di mode **Split**. Preview tidak bisa menghubungi server, jadi `PratinjauGambar` mengganti setiap gambar dengan kotak berwarna.

![LayarMenu di mode Split dengan kode di kiri dan preview di kanan](../assets/images/proyek/studio-restoran-pembeli.png)

```kotlin title="LayarMenu.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/LayarMenu.kt:163:197"
```

- `AsyncImage` mengunduh gambar di latar belakang dan menyimpannya di HP, sehingga gambar yang pernah tampil tetap terlihat tanpa server.
- `aspectRatio(4f / 3f)` memesan tempat sebelum gambarnya datang, supaya kartu tidak melompat.
- `contentDescription = null` karena nama menunya sudah tertulis tepat di bawah gambar. Pembaca layar tidak perlu menyebutnya dua kali.

`GridCells.Adaptive(minSize = 150.dp)` mengatur jumlah kolom sendiri: dua saat HP tegak, lima saat mendatar di emulator kita.

!!! tip "Periksa layar sempit di preview"
    Preview di atas selebar 360 dp, ukuran yang umum untuk HP kecil. Awalnya kami memakai `160.dp`, dan hasilnya di lebar itu hanya satu kolom dengan gambar yang terlalu besar. Di emulator yang lebih lebar, masalahnya tidak terlihat.

## 8. Memantau pesanan

Server tidak bisa memanggil HP, jadi aplikasi yang bertanya setiap 3 detik. Cara ini disebut **polling**.

```kotlin title="PesananViewModel.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/PesananViewModel.kt:36:44"
```

Perulangannya berhenti sendiri saat pesanan lunas atau dibatalkan. Selain itu, perulangan juga harus berhenti saat aplikasinya ditinggal, supaya baterai dan jaringan tidak terbuang:

```kotlin title="Komponen.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/Komponen.kt:85:92"
```

`repeatOnLifecycle` menjalankan `aksi` saat layar terlihat, menghentikannya saat ditinggal, lalu memulainya lagi saat pengguna kembali.

Langkah-langkahnya digambar dari urutan enum:

```kotlin title="LayarPesanan.kt"
--8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/LayarPesanan.kt:105:140"
```

??? question "Apakah polling boros?"
    Untuk satu restoran, tidak: 20 meja hanya berarti sekitar 7 permintaan kecil per detik. Untuk ribuan pengguna, orang biasanya memakai push notification atau WebSocket, yaitu sambungan yang tetap terbuka sehingga server bisa mengirim kabar lebih dulu.

## 9. Menguji pengiriman ulang

Koneksi yang putus tepat setelah pesanan sampai sulit dibuat dengan tangan. `MockWebServer` bisa melakukannya dengan `DISCONNECT_AFTER_REQUEST`:

```kotlin title="RestoranRepositoryTest.kt"
--8<-- "restoran-pembeli/app/src/test/java/id/belajarandroid/restoran/RestoranRepositoryTest.kt:50:63"
```

Baris `assertEquals(dikirim(), dikirim())` membandingkan dua permintaan yang diterima server. Keduanya harus sama persis, termasuk nomor mejanya, walaupun percobaan kedua dipanggil dengan meja 9.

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

## 10. Mencoba aplikasinya

Pastikan server menyala dan `adb reverse` sudah dijalankan, lalu klik **Run**.

| Yang dicoba | Hasil yang benar |
|---|---|
| Buka aplikasi | Delapan menu bergambar muncul |
| Ketuk **Tambah**, lalu tutup dan buka lagi aplikasinya | Keranjang masih terisi |
| Isi meja `25` | Tombol **Pesan sekarang** mati |
| Pesan untuk meja 5 | Halaman status terbuka, "Menunggu dapur" |
| Batalkan sebelum dimasak | "Pesanan ini sudah dibatalkan." |
| Matikan server (++ctrl+c++), lalu buka aplikasi | Menu tetap terlihat dengan peringatan |
| Pesan saat server mati | Keranjang terkunci, muncul **Kirim ulang** |
| Nyalakan server, lalu ketuk **Kirim ulang** | Pesanan masuk satu kali |

Layar dapur baru dibuat di [artikel berikutnya](restoran-dapur-dan-kasir.md). Sementara itu, kamu bisa berperan sebagai dapur lewat terminal. Ganti `<PIN dapur>` dengan PIN yang tampil di konsol server:

=== "macOS"

    ```bash
    # 1. Masuk, lalu salin token dari jawabannya
    curl -X POST http://127.0.0.1:8080/masuk \
      -H "Content-Type: application/json" -d '{"pin":"<PIN dapur>"}'

    # 2. Lihat antrean, lalu salin id pesanannya
    curl "http://127.0.0.1:8080/pesanan?status=BARU" -H "Authorization: Bearer <token>"

    # 3. Mulai memasak
    curl -X PATCH http://127.0.0.1:8080/pesanan/<id> \
      -H "Authorization: Bearer <token>" \
      -H "Content-Type: application/json" -d '{"status":"DIMASAK"}'
    ```

=== "Windows"

    ```powershell
    $alamat = "http://127.0.0.1:8080"
    # 1. Masuk
    $masuk = Invoke-RestMethod -Method Post "$alamat/masuk" -ContentType "application/json" -Body '{"pin":"<PIN dapur>"}'
    $kepala = @{ Authorization = "Bearer $($masuk.token)" }

    # 2. Ambil pesanan pertama di antrean
    $pesanan = Invoke-RestMethod "$alamat/pesanan?status=BARU" -Headers $kepala | ForEach-Object { $_ } | Select-Object -First 1

    # 3. Mulai memasak
    Invoke-RestMethod -Method Patch "$alamat/pesanan/$($pesanan.id)" -Headers $kepala -ContentType "application/json" -Body '{"status":"DIMASAK"}'
    ```

=== "Linux"

    ```bash
    # 1. Masuk, lalu salin token dari jawabannya
    curl -X POST http://127.0.0.1:8080/masuk \
      -H "Content-Type: application/json" -d '{"pin":"<PIN dapur>"}'

    # 2. Lihat antrean, lalu salin id pesanannya
    curl "http://127.0.0.1:8080/pesanan?status=BARU" -H "Authorization: Bearer <token>"

    # 3. Mulai memasak
    curl -X PATCH http://127.0.0.1:8080/pesanan/<id> \
      -H "Authorization: Bearer <token>" \
      -H "Content-Type: application/json" -d '{"status":"DIMASAK"}'
    ```

Dalam 3 detik, status di HP berubah menjadi **Sedang dimasak** dan tombol **Batalkan pesanan** hilang.

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| "Tidak bisa terhubung ke server restoran" | Server belum menyala, atau `adb reverse` belum dijalankan |
| `CLEARTEXT communication ... not permitted` di Logcat | `networkSecurityConfig` belum dipasang, atau alamatnya bukan `127.0.0.1` |
| Menu muncul tanpa gambar | `coil-network-okhttp` belum ditambahkan |
| "Pesanan tidak ditemukan" | Server dinyalakan ulang, sehingga datanya kosong lagi |
| `adb: no devices/emulators found` | Emulator belum menyala atau HP belum tersambung |
| `adb: more than one device/emulator` | Tambahkan `-s <serial>` setelah `adb`. Lihat serialnya dengan `adb devices` |

## Latihan

1. **Tampilkan jumlah** pesanan yang masih berjalan di tombol **Pesanan saya**, misalnya "Pesanan saya (2)".
2. **Ingat nomor meja** terakhir dengan [DataStore](../data-lokal/datastore.md).
3. **Beri tahu perubahan harga.** Total di keranjang memakai harga di HP, sedangkan total akhir dihitung server. Kalau keduanya berbeda, tampilkan pesan di halaman status.

??? tip "Petunjuk nomor 1"
    `repository.semuaPesanan` sudah tersedia. Di `MenuViewModel`, ubah dengan `map { semua -> semua.count { !it.status.selesai } }`.

## Ringkasan

- Layar membaca dari Room, dan server memperbarui Room.
- Koneksi putus bukan berarti gagal. Simpan ID sebelum mengirim, lalu kirim ulang dengan ID yang sama.
- Polling harus berhenti saat layarnya tidak terlihat dan saat pesanannya selesai.
- `adb reverse` menyambungkan HP ke server di komputer tanpa melewati Wi-Fi.

Berikutnya: [layar dapur dan kasir](restoran-dapur-dan-kasir.md), supaya pesanan bisa dimasak, dihidangkan, dan dibayar tanpa terminal.

## Kode lengkap

Tema (`Color.kt`, `Theme.kt`, `Type.kt`) memakai bawaan template, dengan nama `RestoranTheme`.

??? example "Model.kt"
    ```kotlin title="Model.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/Model.kt"
    ```

??? example "LayananRestoran.kt"
    ```kotlin title="LayananRestoran.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/LayananRestoran.kt"
    ```

??? example "Hasil.kt"
    ```kotlin title="Hasil.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/Hasil.kt"
    ```

??? example "RestoranDao.kt"
    ```kotlin title="RestoranDao.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/RestoranDao.kt"
    ```

??? example "RestoranDatabase.kt"
    ```kotlin title="RestoranDatabase.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/RestoranDatabase.kt"
    ```

??? example "RestoranRepository.kt"
    ```kotlin title="RestoranRepository.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/RestoranRepository.kt"
    ```

??? example "ModulData.kt"
    ```kotlin title="ModulData.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/ModulData.kt"
    ```

??? example "AplikasiRestoran.kt"
    ```kotlin title="AplikasiRestoran.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/AplikasiRestoran.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/MainActivity.kt"
    ```

??? example "NavigasiRestoran.kt"
    ```kotlin title="NavigasiRestoran.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/NavigasiRestoran.kt"
    ```

??? example "MenuViewModel.kt"
    ```kotlin title="MenuViewModel.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/MenuViewModel.kt"
    ```

??? example "KeranjangViewModel.kt"
    ```kotlin title="KeranjangViewModel.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/KeranjangViewModel.kt"
    ```

??? example "PesananViewModel.kt"
    ```kotlin title="PesananViewModel.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/PesananViewModel.kt"
    ```

??? example "RiwayatViewModel.kt"
    ```kotlin title="RiwayatViewModel.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/RiwayatViewModel.kt"
    ```

??? example "Komponen.kt"
    ```kotlin title="Komponen.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/Komponen.kt"
    ```

??? example "LayarMenu.kt"
    ```kotlin title="LayarMenu.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/LayarMenu.kt"
    ```

??? example "LayarKeranjang.kt"
    ```kotlin title="LayarKeranjang.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/LayarKeranjang.kt"
    ```

??? example "LayarPesanan.kt"
    ```kotlin title="LayarPesanan.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/LayarPesanan.kt"
    ```

??? example "LayarRiwayat.kt"
    ```kotlin title="LayarRiwayat.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/LayarRiwayat.kt"
    ```

??? example "PratinjauGambar.kt"
    ```kotlin title="PratinjauGambar.kt"
    --8<-- "restoran-pembeli/app/src/main/java/id/belajarandroid/restoran/PratinjauGambar.kt"
    ```

??? example "DaoPalsu.kt"
    ```kotlin title="DaoPalsu.kt"
    --8<-- "restoran-pembeli/app/src/test/java/id/belajarandroid/restoran/DaoPalsu.kt"
    ```

??? example "RestoranRepositoryTest.kt"
    ```kotlin title="RestoranRepositoryTest.kt"
    --8<-- "restoran-pembeli/app/src/test/java/id/belajarandroid/restoran/RestoranRepositoryTest.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "restoran-pembeli/app/src/main/AndroidManifest.xml"
    ```

??? example "res/xml/izin_server.xml"
    ```xml title="res/xml/izin_server.xml"
    --8<-- "restoran-pembeli/app/src/main/res/xml/izin_server.xml"
    ```

??? example "res/drawable/ic_kembali.xml"
    ```xml title="res/drawable/ic_kembali.xml"
    --8<-- "restoran-pembeli/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "res/drawable/ic_tambah.xml"
    ```xml title="res/drawable/ic_tambah.xml"
    --8<-- "restoran-pembeli/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "res/drawable/ic_kurang.xml"
    ```xml title="res/drawable/ic_kurang.xml"
    --8<-- "restoran-pembeli/app/src/main/res/drawable/ic_kurang.xml"
    ```

??? example "res/values/themes.xml"
    ```xml title="res/values/themes.xml"
    --8<-- "restoran-pembeli/app/src/main/res/values/themes.xml"
    ```

??? example "build.gradle.kts (proyek)"
    ```kotlin title="build.gradle.kts (proyek)"
    --8<-- "restoran-pembeli/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "restoran-pembeli/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "restoran-pembeli/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/restoran-pembeli`](https://github.com/topekox/materi-android/tree/main/android/restoran-pembeli).

## Referensi

- [Memuat gambar dengan Coil](https://coil-kt.github.io/coil/compose/)
- [Keamanan jaringan](https://developer.android.com/privacy-and-security/security-config)
- [Aplikasi yang mengutamakan data lokal](https://developer.android.com/topic/architecture/data-layer/offline-first)
- [Lifecycle dan coroutine](https://developer.android.com/topic/libraries/architecture/coroutines)
- [Android Debug Bridge](https://developer.android.com/tools/adb)
