# Cloud Storage: Foto Profil

Pesan di Buku Tamu berupa teks pendek, jadi cocok disimpan di Realtime Database. Bagaimana dengan **foto**? Untuk file, Firebase menyediakan layanan tersendiri: **Cloud Storage**.

Di artikel ini, setiap pengguna bisa memasang foto profil. Ada satu hal yang perlu kamu tahu sejak awal: Cloud Storage **tidak tersedia di paket gratis** Firebase. Karena itu, kita bahas dulu semua pilihannya, lalu berlatih dengan cara yang gratis.

Yang akan kamu pelajari:

- kapan memakai Cloud Storage, dan kapan memakai database
- perbedaan paket Spark, paket Blaze, dan emulator lokal
- menjalankan Firebase di komputermu sendiri
- memilih foto tanpa meminta izin, lalu mengecilkannya
- mengunggah, menampilkan, dan menghapus file
- mengamankan file dengan Security Rules

!!! info "Sebelum mulai"
    Selesaikan dulu [Authentication](authentication.md). Proyek di artikel ini adalah lanjutan dari sana, bukan dari Realtime Database, supaya kodenya tetap ringkas.

## Hasil akhir

=== "Belum ada foto"

    ![Lingkaran biru berhuruf A dengan tombol Pilih foto](../assets/images/api-firebase/foto-kosong.png){ width="270" }

=== "Memilih foto"

    ![Pemilih foto Android menampilkan satu gambar gunung](../assets/images/api-firebase/foto-pemilih.png){ width="270" }

=== "Terpasang"

    ![Foto gunung di dalam lingkaran dengan tombol Ganti foto dan Hapus foto](../assets/images/api-firebase/foto-ada.png){ width="270" }

=== "Server mati"

    ![Tulisan merah Foto gagal dihapus, dan fotonya tetap tampil](../assets/images/api-firebase/foto-gagal.png){ width="270" }

## Apa itu Cloud Storage?

Bayangkan database sebagai **buku catatan**, dan Cloud Storage sebagai **lemari arsip**. Buku catatan enak untuk tulisan pendek yang sering dibaca. Foto, video, dan PDF lebih cocok di lemari.

| | Realtime Database | Cloud Storage |
|---|---|---|
| Isi | Teks, angka, benar/salah | File: foto, suara, video, PDF |
| Bentuk | Pohon JSON | Folder dan file |
| Perubahan langsung terkirim | Ya | Tidak, file harus diambil |
| Contoh di Buku Tamu | Pesan | Foto profil |

Tiga istilah yang akan sering muncul:

- **Bucket**: lemarinya. Satu proyek biasanya punya satu bucket.
- **Path**: alamat file di dalam bucket. Kita memakai `foto/{uid}/profil.jpg`.
- **Metadata**: keterangan file, misalnya jenisnya (`image/jpeg`) dan ukurannya.

## Tiga pilihan untuk memakainya

Firebase punya dua paket: **Spark** dan **Blaze**. Selain itu, ada **emulator lokal** yang meniru Firebase di komputermu. Semua angka di bawah diperiksa pada Desember 2026 dan bisa berubah, jadi lihat lagi [halaman harga](https://firebase.google.com/pricing) sebelum memutuskan.

| | Spark | Blaze | Emulator lokal |
|---|---|---|---|
| Biaya | Gratis | Bayar sesuai pemakaian | Gratis |
| Data pembayaran | Tidak perlu | Wajib | Tidak perlu |
| Cloud Storage | **Tidak tersedia** | Tersedia | Tersedia (tiruan) |
| Data tersimpan di | Server Google | Server Google | Komputermu |
| Bisa dipakai orang lain | Ya | Ya | Tidak |
| Risiko tagihan | Tidak ada | Ada | Tidak ada |
| Cocok untuk | Belajar dan aplikasi kecil | Aplikasi yang sudah dirilis | Belajar dan menguji |

### Pilihan 1: Spark (gratis)

Ini paket yang kita pakai sejak [Mengenal Firebase](mengenal-firebase.md). Kamu tidak mengisi data pembayaran, jadi **tidak mungkin ditagih**.

Yang kamu dapatkan, antara lain:

- Authentication dengan email, sampai 50.000 pengguna aktif per bulan
- Realtime Database: penyimpanan 1 GB, unduhan 10 GB per bulan, dan 100 sambungan bersamaan
- push notification tanpa biaya

**Kalau jatahnya habis**, layanan itu berhenti sampai akhir bulan, untuk semua aplikasi di proyek yang sama. Layanan lain tetap berjalan.

**Kekurangannya untuk artikel ini:** Cloud Storage tidak ada. Setiap permintaan ke sana dijawab dengan kode 404.

**Pilih Spark kalau** aplikasimu hanya membutuhkan login, data teks, dan notifikasi.

### Pilihan 2: Blaze (bayar sesuai pemakaian)

Blaze membuka semua layanan Firebase, termasuk Cloud Storage. Kamu wajib memasang akun penagihan, misalnya dengan kartu.

Namanya memang paket berbayar, tetapi **jatah gratisnya tetap ada**. Kamu hanya membayar kelebihannya. Untuk Cloud Storage, jatah per bulannya:

| Pemakaian | Tanpa biaya |
|---|---|
| Penyimpanan | 5 GB |
| Unduhan | 100 GB |
| Operasi unggah | 5.000 kali |

!!! warning "Jatah ini tergantung lokasi bucket"
    Jatah tersebut hanya berlaku untuk bucket di beberapa wilayah Amerika Serikat, misalnya `us-central1`. Kalau kamu memilih Jakarta atau Singapura, pemakaian dihitung sejak awal.

**Risikonya:** tidak ada batas otomatis. Kalau ada kesalahan di kode atau aplikasimu disalahgunakan, tagihannya bisa membengkak.

- **Budget alert** hanya mengirim email. Layanannya tidak ikut berhenti.
- Fitur pembatas pengeluaran (*spend cap*) hanya ada untuk beberapa layanan, dan Cloud Storage tidak termasuk.

Kalau kamu memilih Blaze, lakukan ini:

1. Pasang budget alert dengan angka kecil, supaya cepat ketahuan.
2. Batasi ukuran file di aplikasi **dan** di Security Rules.
3. Periksa halaman **Usage and billing** secara berkala.
4. Kembali ke Spark lewat konsol kalau sudah tidak dibutuhkan.

**Pilih Blaze kalau** aplikasimu benar-benar akan dipakai orang lain dan membutuhkan penyimpanan file.

### Pilihan 3: emulator lokal

**Firebase Local Emulator Suite** adalah program resmi yang meniru layanan Firebase di komputermu. Aplikasimu memakai kode yang sama. Bedanya, permintaannya dikirim ke komputermu, bukan ke server Google.

Kelebihannya:

- gratis, tanpa akun penagihan, bahkan tanpa login
- bebas mencoba, karena data sungguhan tidak tersentuh
- Security Rules ikut diuji

Batasannya:

- hanya bisa dipakai selama programnya berjalan di komputermu
- datanya hilang saat program dihentikan
- tidak untuk aplikasi yang dirilis

!!! note "Jangan tertukar: ada dua emulator"
    **Emulator Android** meniru HP. **Emulator Firebase** meniru server Firebase. Di artikel ini keduanya berjalan bersamaan.

**Pilih emulator lokal kalau** kamu sedang belajar atau menguji.

### Jadi, pilih yang mana?

```mermaid
flowchart TD
    A{Perlu menyimpan file?} -->|Tidak| S[Spark]
    A -->|Ya| B{Akan dipakai orang lain?}
    B -->|Belum, masih belajar| E[Emulator lokal]
    B -->|Ya| C{Siap memasang<br>akun penagihan?}
    C -->|Ya| Z[Blaze]
    C -->|Tidak| T[Tetap Spark,<br>tanpa fitur file]
```

Kita memakai **emulator lokal**. Kalau nanti kamu pindah ke Blaze, kode aplikasinya tidak perlu diubah.

## Menyiapkan emulator Firebase

### Memasang programnya

Kamu membutuhkan tiga hal:

| Kebutuhan | Keterangan |
|---|---|
| Node.js 22 atau lebih baru | Unduh versi LTS dari [nodejs.org](https://nodejs.org) |
| Java (JDK) 25 atau lebih baru | Sudah ada di dalam Android Studio 2026.2 |
| Firebase CLI | Program baris perintah dari Firebase |

Buka terminal, lalu pasang Firebase CLI:

```bash
node --version
npm install -g firebase-tools
```

### Membuat `firebase.json`

Pindahkan panel **Project** ke tampilan **Project**, lalu buat dua file di folder paling atas, sejajar dengan `gradlew`. File pertama menentukan layanan yang dijalankan:

```json title="firebase.json"
--8<-- "buku-tamu-foto/firebase.json"
```

- `storage.rules`: file aturan yang dipakai.
- `auth` dan `storage`: layanan yang ditiru, dengan nomor **port** masing-masing. Port seperti nomor loket di satu gedung.
- `ui`: halaman web untuk melihat isinya.

### Menulis Security Rules

File kedua menentukan siapa yang boleh melakukan apa:

```javascript title="storage.rules"
--8<-- "buku-tamu-foto/storage.rules"
```

Kita baca satu per satu:

- `match /foto/{uid}/profil.jpg`: aturan ini hanya untuk path tersebut. `{uid}` adalah bagian yang berubah-ubah, dan nilainya bisa dipakai di dalam aturan. **Path lain otomatis ditolak.**
- `allow read`: siapa pun yang sudah masuk boleh melihat foto.
- `allow create, update`: mengunggah file baru atau menimpa yang lama. Semua syaratnya harus terpenuhi:
    - `request.auth.uid == uid`: foldernya milik sendiri
    - `request.resource.size`: ukurannya di bawah 1 MB (1024 × 1024 byte)
    - `request.resource.contentType`: jenisnya JPEG
- `allow delete`: hanya pemiliknya yang boleh menghapus.

!!! warning "Jenis file berasal dari pengirim"
    `contentType` hanyalah keterangan yang dikirim aplikasi. Rules tidak membuka isi filenya, jadi orang yang berniat buruk bisa memberi label JPEG pada file lain. Batas ukuran dan pemilik tetap berlaku.

### Menjalankannya

Dari folder proyek, jalankan:

=== "macOS"

    ```bash
    export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
    export PATH="$JAVA_HOME/bin:$PATH"
    firebase emulators:start --project demo-buku-tamu
    ```

=== "Linux"

    ```bash
    export JAVA_HOME="/opt/android-studio/jbr"
    export PATH="$JAVA_HOME/bin:$PATH"
    firebase emulators:start --project demo-buku-tamu
    ```

    Ganti `/opt/android-studio` dengan folder tempat kamu mengekstrak Android Studio.

=== "Windows (PowerShell)"

    ```powershell
    $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
    firebase emulators:start --project demo-buku-tamu
    ```

    Contoh di blog ini dijalankan di macOS. Di Windows, sesuaikan foldernya dengan lokasi Android Studio-mu.

Awalan **`demo-`** itu penting. Firebase mengenalinya sebagai proyek tiruan, sehingga emulatornya tidak akan menyentuh layanan sungguhan dan kamu tidak perlu login.

Saat pertama kali, beberapa file diunduh dulu. Tunggu sampai muncul:

```text
✔  All emulators ready! It is now safe to connect your app.
i  View Emulator UI at http://127.0.0.1:4000/

Authentication │ 127.0.0.1:9099
Storage        │ 127.0.0.1:9199
```

**Biarkan terminalnya terbuka.** Untuk berhenti, tekan `Ctrl` + `C`.

Buka `http://127.0.0.1:4000` di browser. Authentication dan Storage harus bertanda **On**:

![Halaman Emulator overview dengan Authentication dan Storage berstatus On](../assets/images/api-firebase/emulator-ringkasan.png)

### Menyambungkan HP ke komputer

Di dalam HP, alamat `127.0.0.1` berarti HP itu sendiri, bukan komputermu. Kita membuat "terowongan" dengan `adb reverse`, supaya port di HP diteruskan ke komputer. Jalankan emulator Android, lalu buka terminal **baru**:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb reverse tcp:9099 tcp:9099
    ~/Library/Android/sdk/platform-tools/adb reverse tcp:9199 tcp:9199
    ```

=== "Windows (PowerShell)"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9099 tcp:9099
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9199 tcp:9199
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb reverse tcp:9099 tcp:9099
    ~/Android/Sdk/platform-tools/adb reverse tcp:9199 tcp:9199
    ```

!!! warning "Ulangi setiap kali emulator Android dinyalakan"
    Terowongannya hilang saat emulator Android dimatikan.

??? question "Mengapa bukan `10.0.2.2` seperti di dokumentasi?"
    `10.0.2.2` adalah alamat komputer, dilihat dari emulator Android. Namun mulai Android 17, aplikasi dengan `targetSdk` 37 tidak boleh mengakses jaringan lokal tanpa izin `ACCESS_LOCAL_NETWORK`. Saat dicoba di proyek ini, daftar akun selalu gagal dengan pesan "Tidak bisa terhubung". Dengan `adb reverse`, izin tambahan itu tidak dibutuhkan.

## Menyiapkan proyek Android

### Menambah library

```toml title="gradle/libs.versions.toml"
firebase-storage = { group = "com.google.firebase", name = "firebase-storage" }
```

Di `app/build.gradle.kts`, tambahkan librarynya dan nyalakan `buildConfig`:

```kotlin title="app/build.gradle.kts"
buildFeatures {
    compose = true
    buildConfig = true
}

dependencies {
    implementation(libs.firebase.storage)
}
```

Versinya mengikuti Firebase BoM yang sudah terpasang. `buildConfig` membuat class `BuildConfig`, yang kita pakai untuk membedakan versi uji (*debug*) dan versi rilis. Setelah itu, klik **Sync Now**.

### Mengizinkan sambungan ke emulator

Emulator Firebase memakai `http`, sedangkan Android hanya mengizinkan `https`. Kita beri pengecualian **untuk satu alamat, dan hanya di versi debug**. Caranya dengan menaruh filenya di folder `app/src/debug`, bukan `app/src/main`:

```xml title="app/src/debug/res/xml/izin_emulator.xml"
--8<-- "buku-tamu-foto/app/src/debug/res/xml/izin_emulator.xml"
```

```xml title="app/src/debug/AndroidManifest.xml"
--8<-- "buku-tamu-foto/app/src/debug/AndroidManifest.xml"
```

Isi manifest ini digabung dengan manifest utama saat versi debug dibuat. Versi rilis tidak mendapatkannya.

### Mengarahkan Firebase ke emulator

```kotlin title="AplikasiBukuTamu.kt"
--8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt:8:23"
```

`useEmulator` harus dipanggil **sebelum** Firebase dipakai. `onCreate` milik `Application` berjalan paling awal, jadi tempatnya pas.

!!! note "Akun lamamu tidak ada di sini"
    Emulator punya daftar pengguna sendiri yang masih kosong. Kalau aplikasi dari artikel sebelumnya masih terpasang, hapus dulu, lalu daftar akun baru.

## Menulis kodenya

Berikut letak file-filenya di panel **Android**:

![Panel Android berisi FotoRepository, FotoViewModel, dan PengecilFoto](../assets/images/api-firebase/studio-buku-tamu-foto-file.png)

Alurnya dari ketukan sampai tersimpan:

```mermaid
flowchart LR
    A[Pilih foto] --> B[Kecilkan<br>ke 512 px] --> C[Unggah] --> D{Rules<br>setuju?}
    D -->|Ya| E[Tersimpan]
    D -->|Tidak| F[Pesan gagal]
```

### `FotoRepository`: bicara dengan Cloud Storage

```kotlin title="FotoRepository.kt"
--8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/FotoRepository.kt:10:18"

--8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/FotoRepository.kt:20:47"
```

- `storage.reference.child(...)` menunjuk sebuah file. Belum ada yang diunduh di sini.
- `getBytes` mengunduh isinya ke memori. Angkanya adalah batas ukuran, supaya file besar tidak menghabiskan memori HP.
- `putBytes` mengunggah. Kalau filenya sudah ada, isinya **ditimpa**, jadi foto lama tidak menumpuk.
- `storageMetadata` memberi tahu jenis filenya. Tanpa ini, rules kita menolaknya.
- `ERROR_OBJECT_NOT_FOUND` bukan masalah: artinya pengguna belum punya foto. Kesalahan lain tetap diteruskan.
- `BATAS_TUNGGU` memendekkan waktu mencoba ulang. Bawaannya bisa sampai 10 menit untuk mengunggah dan mengunduh.

### `PengecilFoto`: jangan mengunggah foto asli

Foto dari kamera bisa berukuran beberapa MB, padahal kita hanya menampilkannya di lingkaran kecil. Mengecilkannya dulu menghemat kuota pengguna, dan juga biayamu.

```kotlin title="PengecilFoto.kt"
--8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/PengecilFoto.kt:16:33"

--8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/PengecilFoto.kt:35:46"
```

- `Uri` adalah alamat foto yang dipilih, dan `ContentResolver` yang membukanya.
- `setTargetSize` mengecilkan gambar **saat dibaca**, sehingga foto besar tidak pernah memenuhi memori.
- `compress(..., 85, ...)` menyimpannya sebagai JPEG dengan kualitas 85 dari 100.
- `Dispatchers.IO` menjalankannya di luar thread utama, supaya layar tidak macet.
- File yang rusak menghasilkan `null`.

Gambar uji kita menyusut dari 427 KB menjadi 9 KB. Gambarnya sederhana, jadi foto sungguhan akan lebih besar dari itu.

`ImageDecoder` baru ada sejak Android 9. Untuk versi yang lebih lama, ada fungsi `bacaLama` di bagian [Kode lengkap](#kode-lengkap).

### `FotoViewModel`: mengatur keadaan

```kotlin title="FotoViewModel.kt"
--8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/FotoViewModel.kt:18:81"
```

Perhatikan dua hal:

- Blok `init` mengikuti pengguna yang aktif. Saat Ani keluar dan Budi masuk, foto Ani dibuang dan pekerjaan yang tersisa dibatalkan.
- `jalankan` menyatukan pola yang sama untuk ketiga aksi: tandai sedang proses, kerjakan, lalu tangani kegagalan. Saat gagal, **foto lama tetap tampil**.

### Menampilkan foto

```kotlin title="LayarBeranda.kt"
--8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/LayarBeranda.kt:82:112"
```

`decodeByteArray` mengubah isi file menjadi gambar. `ContentScale.Crop` memotong sisi yang berlebih supaya lingkarannya terisi penuh. Kalau belum ada foto, yang tampil adalah huruf pertama namanya.

Lihat ketiga keadaannya di mode **Split**:

![Android Studio mode Split dengan preview Belum ada foto, Proses, dan Gagal](../assets/images/api-firebase/studio-buku-tamu-foto.png)

### Membuka pemilih foto

Android punya **photo picker**, pemilih foto bawaan sistem. Aplikasi hanya menerima foto yang dipilih, jadi **tidak perlu meminta izin** membaca galeri.

```kotlin title="MainActivity.kt"
--8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt:41:58"
```

- `rememberLauncherForActivityResult` mendaftarkan apa yang terjadi setelah pengguna memilih.
- `launch` membuka pemilihnya, dan `ImageOnly` menyembunyikan video.
- Kita memakai `applicationContext`, supaya pekerjaannya aman saat layar diputar.

## Mencoba aplikasinya

Pastikan emulator Firebase berjalan dan `adb reverse` sudah dijalankan. Emulator Android yang baru biasanya belum punya foto, jadi **seret file gambar** dari komputermu ke layarnya.

1. Klik **Run**, lalu daftar dengan nama, email contoh, dan kata sandi karangan.
2. Ketuk **Pilih foto**, pilih gambarnya, lalu ketuk **Done**.
3. Buka **Storage** di `http://127.0.0.1:4000`, lalu masuk ke folder `foto`. Filemu ada di sana.
4. Tutup dan buka lagi aplikasinya. Fotonya dimuat dari server.
5. Hentikan emulator Firebase dengan `Ctrl` + `C`, lalu ketuk **Hapus foto**. Setelah beberapa detik muncul "Foto gagal dihapus", dan fotonya tidak hilang dari layar.

![Tab Storage di Emulator UI menampilkan profil.jpg berukuran 8,94 kB](../assets/images/api-firebase/emulator-storage.png)

### Apakah rules-nya bekerja?

Kami mengirim permintaan langsung ke emulator, tanpa lewat aplikasi, seperti yang bisa dilakukan orang iseng:

| Percobaan | Hasil |
|---|---|
| Mengunggah ke folder sendiri | Boleh |
| Mengunggah tanpa masuk | Ditolak |
| Budi mengunggah ke folder Ani | Ditolak |
| Mengunggah file 1 MB atau lebih | Ditolak |
| Mengunggah PNG | Ditolak |
| Mengunggah ke path lain | Ditolak |
| Budi melihat foto Ani | Boleh |
| Melihat foto tanpa masuk | Ditolak |
| Budi menghapus foto Ani | Ditolak |

## Kalau nanti memakai Blaze

!!! note "Bagian ini belum kami jalankan"
    Proyek contoh kami tetap di paket Spark. Langkah berikut disusun dari dokumentasi Firebase, jadi tampilan konsolnya mungkin sedikit berbeda.

1. Di konsol Firebase, ubah paket proyek ke **Blaze** dan pasang budget alert.
2. Buka **Storage**, klik **Get started**, lalu pilih lokasi bucket. Pertimbangkan jatah gratisnya, karena **lokasi tidak bisa diubah lagi**.
3. Salin isi `storage.rules` ke tab **Rules**, lalu klik **Publish**.
4. Unduh ulang `google-services.json` dan ganti yang lama di folder `app`.
5. Jalankan versi rilis. Karena `BuildConfig.DEBUG` bernilai `false`, aplikasinya memakai Firebase sungguhan.

Kami sudah mencoba versi rilisnya di paket Spark. Login berhasil, tetapi unggahan berakhir dengan "Foto gagal diunggah" karena bucket-nya tidak ada.

## Pertanyaan umum

??? question "Tidak bisa terhubung saat mendaftar"
    Periksa berurutan: emulator Firebase masih berjalan, `adb reverse` sudah dijalankan sejak emulator Android menyala, dan file di `app/src/debug` sudah dibuat.

??? question "Akun dan fotoku hilang"
    Data emulator dihapus saat programnya berhenti. Ketuk **Keluar**, lalu daftar lagi. Untuk menyimpannya, tambahkan `--import=./data-emulator --export-on-exit` pada perintah `emulators:start`, dan jangan ikutkan folder itu ke Git.

??? question "Peringatan Multiple projectIds are not recommended"
    Aplikasi memakai ID proyek dari `google-services.json`, sedangkan emulatornya `demo-buku-tamu`. Untuk latihan ini, peringatannya aman diabaikan.

??? question "Port 9099 atau 4000 sudah dipakai"
    Biasanya emulator Firebase masih berjalan di terminal lain. Hentikan yang lama dengan `Ctrl` + `C`.

??? question "Bolehkah foto disimpan di Realtime Database saja?"
    Bisa, dengan mengubahnya menjadi teks, tetapi tidak disarankan. Ukurannya bertambah sekitar sepertiga, dan foto ikut terunduh setiap kali datanya dibaca, sehingga jatah unduhan cepat habis.

## Latihan

1. Ubah batas ukuran di rules menjadi 5 KB, lalu unggah foto. Apa yang terjadi?
2. Mengapa ukuran file dibatasi di rules, padahal aplikasinya sudah mengecilkan foto?
3. Kamu membuat aplikasi catatan berisi teks dan login untuk teman sekelas. Paket mana yang cocok?

??? success "Jawaban nomor 1"
    Tulis `request.resource.size < 5 * 1024`. Emulator membaca ulang rules saat filenya disimpan. Foto yang lebih besar ditolak, dan muncul "Foto gagal diunggah".

??? success "Jawaban nomor 2"
    Orang bisa mengirim permintaan tanpa memakai aplikasimu. Rules berjalan di server, jadi tidak bisa dilewati. Di Blaze, batas ini juga melindungi tagihanmu.

??? success "Jawaban nomor 3"
    Spark. Login dan data teks tersedia gratis, dan jatahnya cukup besar untuk satu kelas.

## Ringkasan

- Data pendek masuk ke database, sedangkan file masuk ke Cloud Storage.
- **Spark** gratis tetapi tanpa Cloud Storage. **Blaze** lengkap tetapi bisa menimbulkan tagihan. **Emulator lokal** gratis dan cocok untuk belajar.
- Budget alert hanya memberi tahu, tidak menghentikan layanan.
- Awalan `demo-` membuat emulator tidak menyentuh proyek sungguhan.
- Kecilkan foto sebelum diunggah, dan batasi ukurannya di rules.
- Photo picker memberi akses ke foto pilihan pengguna tanpa meminta izin.

Berikutnya, kita bahas cara mengirim pemberitahuan ke HP pengguna dengan [push notification](push-notification.md).

## Kode lengkap

Klik nama file untuk melihat isinya. File akun, tema, ikon mata, manifest utama, dan `AturanMain.kt` tidak berubah dari [Authentication](authentication.md#kode-lengkap). `google-services.json` harus dari proyekmu sendiri.

??? example "AplikasiBukuTamu.kt"
    ```kotlin title="AplikasiBukuTamu.kt"
    --8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt"
    ```

??? example "FotoRepository.kt"
    ```kotlin title="FotoRepository.kt"
    --8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/FotoRepository.kt"
    ```

??? example "PengecilFoto.kt"
    ```kotlin title="PengecilFoto.kt"
    --8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/PengecilFoto.kt"
    ```

??? example "FotoViewModel.kt"
    ```kotlin title="FotoViewModel.kt"
    --8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/FotoViewModel.kt"
    ```

??? example "LayarBeranda.kt"
    ```kotlin title="LayarBeranda.kt"
    --8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/LayarBeranda.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "buku-tamu-foto/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt"
    ```

??? example "firebase.json"
    ```json title="firebase.json"
    --8<-- "buku-tamu-foto/firebase.json"
    ```

??? example "storage.rules"
    ```javascript title="storage.rules"
    --8<-- "buku-tamu-foto/storage.rules"
    ```

??? example "app/src/debug/AndroidManifest.xml"
    ```xml title="app/src/debug/AndroidManifest.xml"
    --8<-- "buku-tamu-foto/app/src/debug/AndroidManifest.xml"
    ```

??? example "app/src/debug/res/xml/izin_emulator.xml"
    ```xml title="app/src/debug/res/xml/izin_emulator.xml"
    --8<-- "buku-tamu-foto/app/src/debug/res/xml/izin_emulator.xml"
    ```

??? example "FotoViewModelTest.kt"
    ```kotlin title="FotoViewModelTest.kt"
    --8<-- "buku-tamu-foto/app/src/test/java/id/belajarandroid/bukutamu/FotoViewModelTest.kt"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "buku-tamu-foto/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "buku-tamu-foto/gradle/libs.versions.toml"
    ```

## Referensi

- [Perbandingan paket Firebase](https://firebase.google.com/pricing)
- [Paket Spark dan Blaze](https://firebase.google.com/docs/projects/billing/firebase-pricing-plans)
- [Menghindari tagihan yang mengejutkan](https://firebase.google.com/docs/projects/billing/avoid-surprise-bills)
- [Perubahan Cloud Storage dan paket Blaze](https://firebase.google.com/docs/storage/faqs-storage-changes-announced-sept-2024)
- [Memasang Local Emulator Suite](https://firebase.google.com/docs/emulator-suite/install_and_configure)
- [Menyambungkan aplikasi ke emulator Storage](https://firebase.google.com/docs/emulator-suite/connect_storage)
- [Mengunggah file di Android](https://firebase.google.com/docs/storage/android/upload-files)
- [Security Rules untuk Cloud Storage](https://firebase.google.com/docs/storage/security/rules-conditions)
- [Photo picker](https://developer.android.com/training/data-storage/shared/photopicker)
- [Izin jaringan lokal di Android 17](https://developer.android.com/privacy-and-security/local-network-permission)
