# Restoran: Server REST API

Kita akan membuat sistem pemesanan restoran: pembeli memilih menu bergambar dari HP, dapur memasaknya, pelayan menghidangkan, lalu kasir menerima pembayaran.

Proyek ini dibagi menjadi tiga artikel:

1. **Server REST API** (artikel ini): tempat menu dan pesanan disimpan.
2. [Aplikasi pembeli](restoran-pembeli.md): menu, keranjang, dan status pesanan.
3. [Dapur dan kasir](restoran-dapur-dan-kasir.md): antrean masak, menghidangkan, dan pembayaran.

Di Bab 6 kamu *memakai* API buatan orang lain. Sekarang kamu membuat API sendiri, dengan bahasa yang sudah kamu kuasai: Kotlin.

| ![Ilustrasi nasi goreng dengan telur](../assets/images/proyek/restoran/nasi-goreng.png) | ![Ilustrasi sate ayam](../assets/images/proyek/restoran/sate-ayam.png) | ![Ilustrasi es jeruk](../assets/images/proyek/restoran/es-jeruk.png) | ![Ilustrasi pisang goreng](../assets/images/proyek/restoran/pisang-goreng.png) |
|:---:|:---:|:---:|:---:|
| Nasi Goreng | Sate Ayam | Es Jeruk | Pisang Goreng |

**Yang akan kamu pelajari:**

- merancang alamat (endpoint) dan aturan sebuah REST API
- membuat server dengan **Ktor**
- mencegah pesanan ganda, harga palsu, dan status yang melompat
- membatasi akses petugas dengan PIN dan token
- menguji server tanpa menyalakannya

Materi yang dipakai:

| Bagian | Materi |
|---|---|
| Permintaan, jawaban, dan kode status | [Mengenal REST API](../api-firebase/mengenal-rest-api.md) |
| Data class dan enum | [OOP dan data class](../kotlin/oop-dan-data-class.md) |
| `suspend` | [Coroutines dan Flow](../kotlin/coroutines-dan-flow.md) |
| Unit test | [Pengujian aplikasi](../rilis/pengujian.md) |

Semuanya gratis dan berjalan di komputermu. Tidak perlu akun atau kartu.

## Kenapa perlu server?

Pembeli, dapur, dan kasir memakai HP yang berbeda. Room menyimpan data di satu HP saja, jadi pesanan dari HP pembeli tidak akan sampai ke dapur. Harus ada satu tempat yang bisa dihubungi semuanya:

```mermaid
flowchart LR
    A[HP pembeli] <-->|HTTP| S[(Server restoran)]
    B[HP dapur] <-->|HTTP| S
    C[HP kasir] <-->|HTTP| S
```

**Server** hanyalah program yang terus menyala dan menunggu permintaan. Komputermu bisa menjadi server.

**Ktor** adalah library dari JetBrains, pembuat Kotlin, untuk membuat server dengan Kotlin dan coroutine.

## Rancangan

### Perjalanan sebuah pesanan

```mermaid
stateDiagram-v2
    [*] --> BARU: pembeli memesan
    BARU --> DIMASAK: dapur
    BARU --> DIBATALKAN: pembeli
    DIMASAK --> SIAP: dapur
    SIAP --> DIHIDANGKAN: pelayan/kasir
    DIHIDANGKAN --> LUNAS: kasir menerima uang
    LUNAS --> [*]
    DIBATALKAN --> [*]
```

Status hanya boleh berpindah mengikuti panah. Pesanan yang belum dimasak tidak bisa langsung dihidangkan, dan yang sudah dimasak tidak bisa dibatalkan.

### Daftar alamat

| Permintaan | Untuk apa | Siapa |
|---|---|---|
| `GET /menu` | Daftar menu | Semua |
| `GET /gambar/{nama}` | Gambar menu | Semua |
| `POST /pesanan` | Membuat pesanan | Pembeli |
| `GET /pesanan/{id}` | Melihat satu pesanan | Pemegang `id` |
| `POST /pesanan/{id}/batal` | Membatalkan | Pemegang `id` |
| `POST /masuk` | Menukar PIN dengan token | Petugas |
| `GET /pesanan?status=BARU,DIMASAK` | Antrean pesanan | Petugas |
| `PATCH /pesanan/{id}` | Memajukan status | Dapur atau kasir |
| `PATCH /menu/{id}` | Menandai menu habis | Dapur |
| `POST /pembayaran` | Mencatat pembayaran | Kasir |

`PATCH` berarti "ubah sebagian". Yang dikirim hanya bagian yang berubah, misalnya `{"status":"SIAP"}`.

### Keputusan penting

- **Siapa yang menghitung harga?** Server. Aplikasi hanya mengirim nomor menu dan jumlahnya. Kalau harga ikut dikirim, orang bisa memesan sate seharga Rp1.
- **Bagaimana kalau tombol Pesan terkirim dua kali?** Setiap permintaan membawa `idPermintaan`. Permintaan dengan ID yang sama tidak membuat pesanan baru.
- **Bagaimana kalau harga menu naik setelah dipesan?** Nama dan harga disalin ke dalam pesanan, jadi pesanan lama tidak berubah.
- **Apakah pembeli harus mendaftar?** Tidak. `id` pesanan dibuat acak dan panjang, sehingga praktis hanya pemesannya yang tahu.

## 1. Menyiapkan proyek

Server ini bukan aplikasi Android, melainkan program Kotlin biasa. Wizard **New Project** di Android Studio dirancang untuk proyek Android, jadi kita mulai dari proyek contohnya.

Unduh [kode blog ini](https://github.com/topekox/materi-android) (**Code**, lalu **Download ZIP**) atau salin dengan Git:

```bash
git clone https://github.com/topekox/materi-android.git
```

Di Android Studio, pilih **File**, **Open**, lalu folder `android/restoran-server`. Tunggu sampai sinkronisasi selesai.

![Proyek restoran-server di Android Studio, dengan daftar file di kiri dan Server.kt di kanan](../assets/images/proyek/studio-restoran-server.png)

| File | Tugasnya |
|---|---|
| `Model.kt` | Bentuk data yang dikirim dan diterima |
| `DaftarMenu.kt` | Isi menu |
| `Restoran.kt` | Aturan: pesan, batal, ubah status, bayar |
| `Petugas.kt` | PIN dan token |
| `Server.kt` | Menghubungkan alamat dengan aturan |
| `resources/gambar/` | Gambar menu |

Pemisahan ini disengaja: `Restoran.kt` tidak tahu apa-apa tentang HTTP, sehingga aturannya mudah dibaca dan diuji.

Library yang dipakai:

```kotlin title="build.gradle.kts"
--8<-- "restoran-server/build.gradle.kts:22:33"
```

| Library | Gunanya |
|---|---|
| `server-cio` | Mesin yang menerima sambungan |
| `content-negotiation`, `kotlinx-json` | Mengubah objek Kotlin menjadi JSON dan sebaliknya |
| `status-pages` | Mengubah exception menjadi jawaban yang rapi |
| `auth` | Memeriksa token |
| `rate-limit` | Membatasi percobaan PIN |
| `call-logging`, `slf4j-simple` | Mencatat setiap permintaan di konsol |

!!! note "Kenapa Ktor 3.3, bukan yang terbaru?"
    Blog ini memakai Kotlin 2.2.10. Ktor 3.4 ke atas dibuat dengan Kotlin 2.3, jadi kita memakai 3.3.3 yang masih satu keluarga.

## 2. Bentuk data

```kotlin title="Model.kt"
--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Model.kt:5:39"
)
```

`@Serializable` membuat kode pengubah JSON saat proyek di-build. Enum `Status` ditulis sebagai teks, misalnya `"BARU"`.

`PesananBaru` dan `Pesanan` sengaja dipisah. Yang pertama adalah *permintaan* pembeli, sehingga tidak punya harga, total, maupun status. Yang kedua adalah *catatan resmi* milik server.

Harga memakai `Long` dalam rupiah, tanpa pecahan. Jangan memakai `Double` untuk uang, karena pembulatannya bisa meleset.

Menunya cukup sebuah daftar:

```kotlin title="DaftarMenu.kt"
--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/DaftarMenu.kt:3:12"
```

## 3. Aturan restoran

### Membuat pesanan

```kotlin title="Restoran.kt"
--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Restoran.kt:11:17"

--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Restoran.kt:28:57"
    }
```

Urutannya penting:

1. **Periksa `idPermintaan`.** Bayangkan pesanan sudah diterima server, tetapi jawabannya hilang karena Wi-Fi putus. Aplikasi mengirim ulang, dan server mengembalikan pesanan yang sama, bukan membuat pesanan kedua. Sifat ini disebut **idempoten**.
2. **Periksa isinya.** Aplikasi juga akan memeriksa, tetapi server tidak boleh percaya begitu saja. Siapa pun bisa mengirim permintaan tanpa memakai aplikasimu, misalnya dengan jumlah `-3`.
3. **Hitung totalnya** dari harga milik server.

`@Synchronized` memastikan hanya satu permintaan yang mengubah data pada satu waktu. Server melayani banyak HP bersamaan; tanpa itu, dua pesanan bisa mendapat nomor yang sama.

### Memajukan status

```kotlin title="Restoran.kt"
--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Restoran.kt:76:85"
```

Aturannya disimpan sebagai tabel, bukan `if` yang bertumpuk:

```kotlin title="Restoran.kt"
--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Restoran.kt:108:112"
```

Baris pertama dibaca: "ke `DIMASAK`, harus dari `BARU`, dan hanya `DAPUR` yang boleh". `LUNAS` tidak ada di tabel, karena satu-satunya jalan ke sana adalah pembayaran.

Kalau statusnya sudah sesuai tujuan, server menjawab berhasil tanpa mengubah apa pun. Jadi tombol yang terkirim dua kali tidak menimbulkan pesan kesalahan.

### Pembayaran

```kotlin title="Restoran.kt"
--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Restoran.kt:87:100"
```

Satu meja sering memesan beberapa kali, jadi kasir bisa membayar beberapa pesanan sekaligus. Semua pemeriksaan dilakukan **sebelum** ada yang diubah. Hasilnya, semua pesanan lunas atau tidak ada yang lunas sama sekali.

!!! info "Pembayaran di sini hanya catatan"
    Tidak ada uang sungguhan yang berpindah. Kasir menerima uang tunai, lalu mencatatnya. Pembayaran digital membutuhkan akun pedagang di penyedia pembayaran.

## 4. PIN dan token petugas

```kotlin title="Petugas.kt"
--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Petugas.kt:7:24"
```

Petugas memasukkan PIN satu kali, lalu mendapat **token**: teks acak sepanjang 64 huruf. Token itulah yang dikirim di setiap permintaan berikutnya, sehingga aplikasi tidak perlu menyimpan PIN.

`SecureRandom` dipakai karena hasil `Random` biasa bisa ditebak.

PIN 6 angka hanya punya satu juta kemungkinan, dan komputer bisa mencoba semuanya. Karena itu `/masuk` dibatasi 10 percobaan per menit di `Server.kt`.

## 5. Menghubungkan alamat dengan aturan

```kotlin title="Server.kt"
--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Server.kt:48:96"
```

- `call.receive()` membaca JSON menjadi objek, dan `call.respond()` mengirim objek sebagai JSON.
- `{id}` adalah bagian alamat yang berubah-ubah.
- Semua yang ada di dalam `authenticate { }` hanya bisa diakses dengan token.
- `call.harus(Peran.KASIR)` memeriksa perannya. Token dapur tidak bisa dipakai untuk mencatat pembayaran.

Plugin Ktor dipasang di fungsi terpisah:

```kotlin title="Server.kt"
--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Server.kt:100:127"
```

`StatusPages` menerjemahkan exception dari `Restoran` menjadi kode status:

| Exception | Kode | Artinya |
|---|---|---|
| `DataSalah` | 400 | Permintaannya keliru |
| (tanpa token) | 401 | Belum masuk |
| `TidakBerhak` | 403 | Sudah masuk, tetapi bukan perannya |
| `TidakDitemukan` | 404 | Datanya tidak ada |
| `Bentrok` | 409 | Permintaannya benar, tetapi keadaannya sudah berubah |
| (terlalu sering) | 429 | Tunggu sebentar |

!!! warning "`encodeDefaults = true` jangan dihapus"
    Secara bawaan, properti yang nilainya sama dengan nilai awal tidak ditulis ke JSON. Tanpa pengaturan ini, `"tersedia":true` hilang dari jawaban `/menu`.

Terakhir, `main()` menyalakan semuanya:

```kotlin title="Server.kt"
--8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Server.kt:32:46"
```

Alamat, port, dan PIN dibaca dari **environment variable**, yaitu pengaturan yang diberikan dari luar program. PIN tidak pernah ditulis di kode, supaya tidak ikut terunggah ke GitHub. Kalau tidak diisi, server membuat PIN acak dan menampilkannya di konsol.

`127.0.0.1` berarti server hanya bisa dihubungi dari komputer ini sendiri. HP akan disambungkan lewat `adb` di artikel berikutnya.

## 6. Menyalakan server

Buka **Terminal** di Android Studio, lalu jalankan:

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

Hasilnya kira-kira seperti ini. PIN-nya berbeda setiap kali:

```text
Server restoran: http://127.0.0.1:8080/menu
PIN DAPUR: 123456
PIN KASIR: 654321
[main] INFO io.ktor.server.Application - Application started in 0.141 seconds.
[DefaultDispatcher-worker-1] INFO io.ktor.server.Application - Responding at http://127.0.0.1:8080
```

Gradle akan terlihat berhenti di `EXECUTING`. Itu wajar, karena server memang terus menunggu. Untuk mematikannya, tekan ++ctrl+c++.

Supaya PIN-nya tetap, tentukan sendiri (pilih 6 angka yang berbeda untuk setiap peran):

=== "macOS"

    ```bash
    PIN_DAPUR=<6 angka> PIN_KASIR=<6 angka> ./gradlew run
    ```

=== "Windows"

    ```powershell
    $env:PIN_DAPUR="<6 angka>"; $env:PIN_KASIR="<6 angka>"; .\gradlew.bat run
    ```

=== "Linux"

    ```bash
    PIN_DAPUR=<6 angka> PIN_KASIR=<6 angka> ./gradlew run
    ```

## 7. Mencoba API

Biarkan server menyala. Buka alamat ini di browser komputer:

- `http://127.0.0.1:8080/menu` menampilkan daftar menu sebagai JSON
- `http://127.0.0.1:8080/gambar/nasi-goreng.png` menampilkan gambarnya

Browser hanya mudah dipakai untuk `GET`. Untuk `POST`, buka tab Terminal kedua dan kirim sebuah pesanan:

=== "macOS"

    ```bash
    curl -X POST http://127.0.0.1:8080/pesanan \
      -H "Content-Type: application/json" \
      -d '{"idPermintaan":"coba-0001","meja":5,"item":[{"menuId":1,"jumlah":2,"catatan":"tidak pedas"},{"menuId":5,"jumlah":1}]}'
    ```

=== "Windows"

    ```powershell
    Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8080/pesanan `
      -ContentType "application/json" `
      -Body '{"idPermintaan":"coba-0001","meja":5,"item":[{"menuId":1,"jumlah":2,"catatan":"tidak pedas"},{"menuId":5,"jumlah":1}]}'
    ```

=== "Linux"

    ```bash
    curl -X POST http://127.0.0.1:8080/pesanan \
      -H "Content-Type: application/json" \
      -d '{"idPermintaan":"coba-0001","meja":5,"item":[{"menuId":1,"jumlah":2,"catatan":"tidak pedas"},{"menuId":5,"jumlah":1}]}'
    ```

Jawabannya, setelah dirapikan:

```json
{
  "id": "708cdc5b-ef1b-49f7-8f38-07dd5f21ff23",
  "nomor": 1,
  "meja": 5,
  "item": [
    { "menuId": 1, "nama": "Nasi Goreng", "harga": 25000, "jumlah": 2, "catatan": "tidak pedas" },
    { "menuId": 5, "nama": "Es Teh", "harga": 6000, "jumlah": 1, "catatan": "" }
  ],
  "total": 56000,
  "status": "BARU",
  "dibuat": 1798384003879
}
```

Kamu tidak mengirim harga, tetapi totalnya sudah terisi. Jalankan perintah yang sama sekali lagi: `id` dan `nomor`-nya tetap sama, karena `idPermintaan`-nya sama.

Coba juga mengubah isinya:

| Yang diubah | Jawaban |
|---|---|
| `"meja":99` dan `idPermintaan` baru | `Nomor meja harus 1 sampai 20` |
| `"menuId":50` dan `idPermintaan` baru | `Menu 50 tidak ada` |
| `"jumlah":0` dan `idPermintaan` baru | `Jumlah Nasi Goreng harus 1 sampai 20` |

Kalau alamat `http://127.0.0.1:8080/pesanan?status=BARU` dibuka di browser, jawabannya `Masuk dengan PIN dulu`. Antrean pesanan memang hanya untuk petugas.

## 8. Menguji server

Ada dua jenis test. `RestoranTest` menguji aturannya langsung, tanpa HTTP:

```kotlin title="RestoranTest.kt"
--8<-- "restoran-server/src/test/kotlin/id/belajarandroid/restoran/RestoranTest.kt:25:29"

--8<-- "restoran-server/src/test/kotlin/id/belajarandroid/restoran/RestoranTest.kt:50:57"
```

`ServerTest` mengirim permintaan HTTP ke server tiruan. `testApplication` menjalankannya di dalam memori, tanpa membuka port:

```kotlin title="ServerTest.kt"
--8<-- "restoran-server/src/test/kotlin/id/belajarandroid/restoran/ServerTest.kt:58:74"
```

Jalankan semuanya:

=== "macOS"

    ```bash
    ./gradlew test
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat test
    ```

=== "Linux"

    ```bash
    ./gradlew test
    ```

Hasil yang diharapkan: `BUILD SUCCESSFUL`, dengan 11 test lolos.

## Batas server ini

Server ini cocok untuk belajar, tetapi belum siap dipakai restoran sungguhan:

- **Data hilang saat server dimatikan,** karena semuanya disimpan di memori. Untuk pemakaian nyata, simpan di database.
- **Hanya bisa dihubungi dari komputer ini.** Jangan mengganti `HOST` menjadi `0.0.0.0` di Wi-Fi umum: HTTP tidak terenkripsi, jadi PIN dan token bisa dibaca orang lain.
- **Token tidak kedaluwarsa** sampai server dimatikan.
- **Siapa pun bisa memesan atas nama meja mana saja.** Restoran biasanya memakai kode QR berbeda di setiap meja.

Versi yang berjalan di cloud, lengkap dengan HTTPS dan database, direncanakan untuk artikel lain. Layanan seperti itu bisa berbayar.

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| `Address already in use` | Port 8080 dipakai program lain, atau server lama masih menyala. Matikan, atau atur `PORT=8081` |
| `Connection refused` | Server belum menyala |
| `Isi permintaan tidak sesuai` | JSON-nya salah: periksa tanda kutip, koma, dan nama kolom |
| Kode 415 | Header `Content-Type: application/json` belum dikirim |
| `PIN minimal 6 angka` | Perbaiki `PIN_DAPUR` atau `PIN_KASIR` |
| Token tiba-tiba ditolak | Server baru dinyalakan ulang. Masuk lagi dengan PIN |

## Latihan

1. **Tambahkan menu baru** beserta gambarnya. Test `semuaGambarMenuAda` akan memberi tahu kalau gambarnya terlupa.
2. **Batasi pesanan per meja.** Tolak pesanan baru kalau satu meja sudah punya 5 pesanan yang belum lunas.
3. **Simpan pesanan ke file** `pesanan.json` setiap kali berubah, lalu baca lagi saat server menyala.

??? tip "Petunjuk nomor 2"
    Di dalam `pesan()`, hitung pesanan milik meja itu yang statusnya bukan `LUNAS` atau `DIBATALKAN`, lalu lempar `Bentrok`. Tulis test-nya lebih dulu.

## Ringkasan

- Server adalah program yang menunggu permintaan dan menjadi satu-satunya tempat data bersama.
- Server menghitung harga dan memeriksa semua isian, karena permintaan bisa datang dari mana saja.
- `idPermintaan` membuat pengiriman ulang aman.
- Aturan dipisah dari HTTP supaya mudah diuji.

## Kode lengkap

??? example "Model.kt"
    ```kotlin title="Model.kt"
    --8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Model.kt"
    ```

??? example "DaftarMenu.kt"
    ```kotlin title="DaftarMenu.kt"
    --8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/DaftarMenu.kt"
    ```

??? example "Restoran.kt"
    ```kotlin title="Restoran.kt"
    --8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Restoran.kt"
    ```

??? example "Petugas.kt"
    ```kotlin title="Petugas.kt"
    --8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Petugas.kt"
    ```

??? example "Server.kt"
    ```kotlin title="Server.kt"
    --8<-- "restoran-server/src/main/kotlin/id/belajarandroid/restoran/Server.kt"
    ```

??? example "RestoranTest.kt"
    ```kotlin title="RestoranTest.kt"
    --8<-- "restoran-server/src/test/kotlin/id/belajarandroid/restoran/RestoranTest.kt"
    ```

??? example "ServerTest.kt"
    ```kotlin title="ServerTest.kt"
    --8<-- "restoran-server/src/test/kotlin/id/belajarandroid/restoran/ServerTest.kt"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "restoran-server/build.gradle.kts"
    ```

??? example "settings.gradle.kts"
    ```kotlin title="settings.gradle.kts"
    --8<-- "restoran-server/settings.gradle.kts"
    ```

??? example "gradle.properties"
    ```properties title="gradle.properties"
    --8<-- "restoran-server/gradle.properties"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "restoran-server/gradle/libs.versions.toml"
    ```

Kode lengkap dan semua gambarnya juga ada di folder [`android/restoran-server`](https://github.com/topekox/materi-android/tree/main/android/restoran-server).

## Referensi

- [Dokumentasi Ktor Server](https://ktor.io/docs/server-create-a-new-project.html)
- [Routing di Ktor](https://ktor.io/docs/server-routing.html)
- [Status Pages](https://ktor.io/docs/server-status-pages.html)
- [Bearer authentication](https://ktor.io/docs/server-bearer-auth.html)
- [Menguji server Ktor](https://ktor.io/docs/server-testing.html)
- [Kode status HTTP](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status)
