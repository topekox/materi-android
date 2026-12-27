# Realtime Database: Pesan Bersama

Pengguna Buku Tamu sudah bisa masuk. Sekarang waktunya mereka menulis pesan yang **langsung muncul** di HP semua orang. Kita memakai **Firebase Realtime Database**, dan mengamankannya dengan **Security Rules**.

Yang akan kamu pelajari:

- bagaimana data disimpan di Realtime Database
- membuat database dan memilih lokasinya
- menulis Security Rules, baris demi baris
- menerima perubahan data secara langsung dengan `Flow`
- mengirim dan menghapus pesan
- menghadapi internet yang terputus

!!! info "Sebelum mulai"
    Selesaikan dulu [Authentication](authentication.md). Kita melanjutkan proyek Buku Tamu yang sama, dan kamu membutuhkan satu akun untuk mencobanya.

## Hasil akhir

=== "Pesan"

    ![Pesan Ani berwarna biru dengan ikon hapus, dan pesan Budi berwarna abu-abu](../assets/images/api-firebase/pesan-realtime.png){ width="270" }

=== "Masih kosong"

    ![Tulisan Belum ada pesan. Tulis yang pertama!](../assets/images/api-firebase/pesan-kosong.png){ width="270" }

=== "Menghapus"

    ![Dialog Hapus pesan ini? dengan tombol Batal dan Hapus](../assets/images/api-firebase/pesan-hapus.png){ width="270" }

=== "Tanpa internet"

    ![Tulisan merah Tidak tersambung di atas daftar pesan](../assets/images/api-firebase/pesan-offline.png){ width="270" }

## Apa itu Realtime Database?

Dengan REST API, aplikasi harus **bertanya** dulu untuk mendapat data baru. Ini seperti menelepon toko setiap lima menit untuk bertanya apakah barangnya sudah datang.

Realtime Database bekerja seperti grup obrolan: kamu bergabung sekali, lalu setiap kabar baru dikirimkan kepadamu.

```mermaid
sequenceDiagram
    participant A as HP Ani
    participant D as Realtime Database
    participant B as HP Budi
    A->>D: Dengarkan "pesan"
    B->>D: Dengarkan "pesan"
    A->>D: Tulis: Halo semua!
    D-->>B: Ada pesan baru
    D-->>A: Tersimpan
```

### Bentuk datanya

Room menyimpan data di tabel. Realtime Database menyimpannya sebagai satu **pohon JSON** yang besar, dengan bentuk yang sudah kamu kenal dari [Mengenal REST API](mengenal-rest-api.md):

```json
{
  "pesan": {
    "-P9qF_oJjzs80_OxMOPp": {
      "uid": "XZsWfkh4DaP9...",
      "nama": "Ani",
      "isi": "Halo semua, salam kenal!",
      "waktu": 1798354132522
    }
  }
}
```

| Istilah | Artinya | Contoh |
|---|---|---|
| **Key** | Nama sebuah data | `pesan`, `isi` |
| **Value** | Isinya: teks, angka, `true`/`false`, atau cabang lain | `"Ani"` |
| **Path** | Alamat menuju data | `pesan/-P9qF.../isi` |

Teks aneh seperti `-P9qF_oJjzs80_OxMOPp` dibuat otomatis untuk setiap pesan. Isinya mengandung waktu pembuatan, jadi kalau diurutkan, hasilnya dari yang lama ke yang baru.

`waktu` adalah jumlah milidetik sejak 1 Januari 1970. Angka lebih mudah diurutkan dan diubah ke zona waktu mana pun.

??? question "Apa bedanya dengan Firestore?"
    Firestore juga database milik Firebase, dengan pencarian yang lebih lengkap dan cara menghitung biaya yang berbeda. Untuk pesan sederhana seperti ini, Realtime Database lebih mudah dipelajari.

## 1. Membuat database

1. Di Firebase Console, buka **Databases & Storage**, lalu klik **Realtime Database**.

    ![Menu Databases & Storage terbuka dengan pilihan Realtime Database](../assets/images/api-firebase/db-menu.png)

2. Klik **Create Database**.
3. Pilih lokasi. Untuk pengguna di Indonesia, **Singapore** paling dekat, jadi datanya lebih cepat sampai.

    ![Tiga pilihan lokasi: United States, Belgium, dan Singapore](../assets/images/api-firebase/db-lokasi.png)

    !!! warning "Lokasi tidak bisa diganti"
        Setelah database dibuat, lokasinya tetap. Periksa dulu sebelum klik **Next**.

4. Pilih **Start in locked mode**, lalu klik **Enable**.

    ![Pilihan locked mode dengan aturan read false dan write false](../assets/images/api-firebase/db-terkunci.png)

Database yang masih kosong terlihat seperti ini. Alamat di bagian atas adalah alamat databasemu:

![Tab Data yang berisi null](../assets/images/api-firebase/db-kosong.png)

??? question "Mengapa bukan test mode?"
    Test mode membuka database untuk **siapa saja** yang tahu alamatnya, tanpa perlu masuk. Banyak kebocoran data berawal dari sini. Lebih aman mulai dari terkunci, lalu membuka yang perlu saja.

### Mengunduh ulang google-services.json

File yang lama belum memuat alamat database. Klik **Settings**, buka pengaturan proyek, lalu gulir ke **Your apps**. Klik **google-services.json**:

![Bagian Your apps dengan tautan google-services.json](../assets/images/api-firebase/db-unduh.png)

Ganti file di folder `app` dengan yang baru. Pastikan di dalamnya ada baris `firebase_url`:

```json title="app/google-services.json (sebagian)"
"project_info": {
  "firebase_url": "https://....asia-southeast1.firebasedatabase.app"
}
```

!!! warning "Jangan dilewati"
    Tanpa baris itu, aplikasi mencari database di lokasi bawaan, yaitu Amerika Serikat, bukan di Singapura.

## 2. Security Rules

Alamat database ikut terbawa di dalam aplikasi, jadi orang lain bisa menemukannya. Karena itu, yang menjaga data bukan aplikasimu, melainkan **Security Rules** di server. Setiap permintaan diperiksa di sana.

Buka tab **Rules**, ganti isinya dengan aturan ini, lalu klik **Publish**:

```json title="database.rules.json"
--8<-- "buku-tamu-pesan/database.rules.json"
```

![Editor rules dengan tombol Publish](../assets/images/api-firebase/db-rules.png)

Kelihatannya rumit, tetapi setiap baris menjawab satu pertanyaan:

| Baris | Artinya |
|---|---|
| `"pesan"` | Aturan ini hanya untuk cabang `pesan`. Cabang lain tetap terkunci |
| `".read": "auth !== null"` | Boleh dibaca siapa saja yang **sudah masuk** |
| `"$id"` | Berlaku untuk setiap pesan. `$` berarti "apa pun namanya" |
| `!data.exists()` | Menulis pesan **baru** boleh |
| `data.child('uid').val() === auth.uid && !newData.exists()` | Menghapus boleh, kalau pesannya milikmu |
| `newData.hasChildren([...])` | Keempat isian harus ada |
| `"uid"` | Harus sama dengan UID yang sedang masuk |
| `"nama"` | Harus sama dengan nama di akun, supaya Ani tidak bisa mengaku sebagai Budi |
| `"isi"` | Teks, 1 sampai 300 karakter |
| `"waktu"` | Harus waktu server, jadi tidak bisa dipalsukan |
| `"$lainnya"` | Isian tambahan ditolak |

`data` adalah isi yang **sudah ada**. `newData` adalah isi **setelah** perubahan. `auth` berisi siapa yang meminta.

Perhatikan pembagian tugasnya: `.read` dan `.write` menentukan **siapa** yang boleh, sedangkan `.validate` menentukan **apa** yang boleh ditulis. Saat menghapus, `.validate` tidak diperiksa.

!!! danger "Pemeriksaan di aplikasi tidak cukup"
    Kita tetap menyembunyikan tombol hapus di pesan orang lain, tetapi itu hanya untuk kenyamanan. Orang bisa mengirim permintaan tanpa memakai aplikasimu. Hanya rules yang benar-benar melindungi data.

Simpan juga aturannya di proyek sebagai `database.rules.json`, supaya perubahannya tercatat di Git. File ini hanya salinan. Yang berlaku adalah yang di-**Publish**.

## 3. Menambahkan library

```toml title="gradle/libs.versions.toml"
[libraries]
firebase-database = { group = "com.google.firebase", name = "firebase-database" }
```

```kotlin title="app/build.gradle.kts"
dependencies {
    implementation(libs.firebase.database)
}
```

Klik **Sync Now**. Hapus `LayarBeranda.kt`, karena digantikan layar pesan. Tambahkan dua ikon lewat **New > Vector Asset**: `ic_kirim` dan `ic_hapus`.

Susunan akhirnya:

![Panel Android berisi file akun dan file pesan](../assets/images/api-firebase/studio-buku-tamu-pesan-file.png)

## 4. Repository pesan

```kotlin title="PesanRepository.kt"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/PesanRepository.kt:19:34"
```

`pesan` adalah `Flow`, bukan fungsi biasa. Daftarnya akan mengalir lagi setiap kali ada perubahan, sama seperti `Flow` dari Room.

### Mengubah listener menjadi Flow

Firebase memberi kabar lewat **listener**: objek yang fungsinya dipanggil saat datanya berubah. Kita ubah menjadi `Flow` dengan `callbackFlow`:

```kotlin title="PesanRepository.kt"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/PesanRepository.kt:64:77"
```

| Bagian | Kapan berjalan |
|---|---|
| `onDataChange` | Pertama kali tersambung, lalu setiap ada perubahan |
| `onCancelled` | Ditolak oleh rules. `Flow` ditutup dengan kesalahan |
| `awaitClose` | Layar tidak mengamati lagi. Listener dilepas supaya hemat baterai dan data |

!!! warning "Jangan lupa melepas listener"
    Tanpa `removeEventListener`, listener tetap bekerja walaupun layarnya sudah tidak ada.

### Membaca, mengirim, dan menghapus

```kotlin title="PesanRepository.kt"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/PesanRepository.kt:36:62"
```

- `limitToLast` hanya mengambil 100 pesan terbaru. Tanpa batas, seluruh pesan diunduh setiap kali aplikasi dibuka.
- `push()` membuat key baru yang unik, walaupun dua orang mengirim bersamaan.
- `ServerValue.TIMESTAMP` meminta server mengisi waktunya. Jam di HP bisa salah.
- `.info/connected` adalah alamat khusus yang berisi `true` selama tersambung.

Data dari server belum tentu lengkap, jadi setiap pesan diperiksa saat dibaca:

```kotlin title="PesanRepository.kt"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/PesanRepository.kt:79:88"
```

`as? String` menghasilkan `null` kalau isinya bukan teks. Pesan yang rusak dilewati, dan pesan lainnya tetap tampil.

Daftarkan repository ini di sebelah repository akun:

```kotlin title="AplikasiBukuTamu.kt"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt:5:9"
```

### Memperbarui token setelah mendaftar

Rules memeriksa `auth.token.name`. Nama itu diambil dari **token**, yaitu tanda masuk yang dibuat saat mendaftar, ketika namanya belum disimpan. Karena itu, minta token baru setelah nama disimpan:

```kotlin title="AkunRepository.kt" hl_lines="4 5"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/AkunRepository.kt:34:41"
```

Kami menguji keduanya. Tanpa `getIdToken(true)`, pesan ditolak dengan `Permission denied`. Sesudahnya, pesan diterima.

## 5. ViewModel

```kotlin title="PesanViewModel.kt"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/PesanViewModel.kt:33:37"
```

### Daftar mengikuti pengguna

```kotlin title="PesanViewModel.kt"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/PesanViewModel.kt:44:49"
```

`flatMapLatest` mengganti aliran lama dengan yang baru setiap kali penggunanya berganti. Saat Ani keluar, listener-nya dilepas. Saat Budi masuk, daftarnya dibaca ulang.

`percobaan` adalah angka yang bertambah saat tombol **Coba lagi** diketuk. Perubahan itu cukup untuk memulai pembacaan baru.

### Mengirim

```kotlin title="PesanViewModel.kt"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/PesanViewModel.kt:75:84"
```

Kolomnya dikosongkan **sebelum** server menjawab, jadi terasa cepat. Pesannya pun langsung tampil, karena Firebase memberi tahu listener di HP lebih dulu. Kalau server menolak, pesan itu ditarik lagi, dan tulisannya dikembalikan ke kolom.

??? question "Mengapa saat gagal tulisannya tidak selalu dikembalikan?"
    Pengguna mungkin sudah mengetik pesan berikutnya. Tulisan lama hanya dikembalikan kalau kolomnya masih kosong, supaya tidak menimpa yang baru.

### Tersambung atau tidak

```kotlin title="PesanViewModel.kt"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/PesanViewModel.kt:51:57"
```

Saat aplikasi dibuka, `.info/connected` selalu bernilai `false` sebentar. Dengan menunggu tiga detik, peringatannya tidak berkedip setiap kali aplikasi dibuka.

!!! note "DatabaseException bukan FirebaseException"
    Kesalahan dari Realtime Database punya induk yang berbeda dengan Authentication. `catch (e: FirebaseException)` tidak akan menangkapnya, dan aplikasinya bisa tertutup.

## 6. Layar

```kotlin title="LayarPesan.kt"
--8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/LayarPesan.kt:147:175"
```

`reverseLayout = true` membalik arah daftar: item pertama ada di **bawah**. Karena itu daftarnya juga dibalik dengan `asReversed()`, sehingga pesan terbaru berada tepat di atas kolom tulis.

`LaunchedEffect` membawa layar ke pesan baru, dengan dua syarat. Kalau kamu sedang membaca pesan lama, pesan baru dari orang lain tidak menarik layarmu ke bawah.

Empat preview memperlihatkan keadaan yang berbeda:

![Mode Split dengan preview Ada pesan, Kosong, Terputus, dan Gagal](../assets/images/api-firebase/studio-buku-tamu-pesan.png)

`MainActivity` sekarang memakai dua ViewModel, satu untuk akun dan satu untuk pesan. Kodenya ada di bagian [Kode lengkap](#kode-lengkap).

## 7. Mencobanya

1. Klik **Run**, lalu masuk dengan akunmu. Kalau belum ada pesan, tulisan "Belum ada pesan" muncul.
2. Tulis pesan, lalu ketuk ikon kirim.

    ![Satu pesan dari Ani di atas kolom tulis](../assets/images/api-firebase/pesan-terkirim.png){ width="270" }

3. Buka tab **Data** di Firebase Console. Pesanmu ada di sana:

    ![Pohon data berisi isi, nama, uid, dan waktu](../assets/images/api-firebase/db-data.png)

### Melihat pesan datang sendiri

Kamu tidak membutuhkan HP kedua. Biarkan aplikasinya terbuka, lalu tambahkan pesan dari konsol:

1. Di tab **Data**, arahkan kursor ke `pesan`, lalu klik **+**.

    ![Kolom Key dan Value muncul di bawah pesan](../assets/images/api-firebase/db-tambah.png)

2. Isi **Key** dengan `contoh-budi`, dan **Value** dengan teks ini:

    ```json
    {"uid":"budi","nama":"Budi","isi":"Halo Ani! Salam dari Bandung.","waktu":1798354260000}
    ```

3. Klik **Add** sambil melihat HP-mu. Pesan Budi muncul tanpa kamu menyentuh apa pun.

Pesan itu tidak punya ikon hapus, karena bukan milikmu.

??? question "Mengapa konsol boleh menulis atas nama Budi?"
    Kamu pemilik proyek, jadi konsol tidak diperiksa oleh rules. Aplikasi selalu diperiksa.

??? question "Mengapa pesan Budi selalu di paling bawah?"
    Urutannya mengikuti key. `contoh-budi` kita tulis sendiri, dan huruf `c` diurutkan setelah tanda `-` yang mengawali key otomatis. Hapus pesan contoh ini dari konsol setelah selesai mencoba.

### Tanpa internet

Matikan Wi-Fi dan data seluler, lalu tunggu beberapa detik. Pesan lama tetap tampil, peringatan merah muncul, dan tombol kirim tidak bisa diketuk.

Kami sengaja mematikan tombol kirim. Tanpa internet, Firebase menahan pesan di memori sampai tersambung. Kalau aplikasinya ditutup sebelum itu, pesannya hilang tanpa pemberitahuan.

### Posisi mendatar

![Daftar pesan dan kolom tulis dalam posisi mendatar](../assets/images/api-firebase/pesan-datar.png){ width="572" }

## 8. Menguji rules

Rules menjaga data semua orang, jadi harus diuji. Kami mencoba menyerang database kami sendiri dari emulator dengan akun Ani:

| Percobaan | Hasil |
|---|---|
| Membaca tanpa masuk | Ditolak |
| Menulis pesan yang benar | Diterima |
| Pesan 300 karakter | Diterima |
| Pesan 301 karakter, kosong, atau berupa angka | Ditolak |
| Memakai UID atau nama orang lain | Ditolak |
| Mengisi waktu sendiri | Ditolak |
| Menambah isian `admin`, atau mengurangi isian | Ditolak |
| Mengubah pesan yang sudah terkirim | Ditolak |
| Menghapus pesan Budi, atau semua pesan sekaligus | Ditolak |
| Menulis di luar `pesan` | Ditolak |

Kamu bisa mencobanya tanpa menulis kode dengan tombol **Rules playground** di tab **Rules**.

### Menguji ViewModel

Seperti sebelumnya, Firebase diganti dengan repository palsu:

```kotlin title="PesanViewModelTest.kt"
--8<-- "buku-tamu-pesan/app/src/test/java/id/belajarandroid/bukutamu/PesanViewModelTest.kt:113:123"
```

Jalankan dengan `./gradlew test`. Sekarang ada 15 test: tujuh untuk akun, dan delapan untuk pesan.

!!! success "Yang sudah kami uji"
    Mengirim, menerima dari konsol, menghapus, tanpa internet, dan versi rilis dijalankan di emulator dengan database sungguhan. Yang belum diuji: dua HP dengan dua akun berbeda, dan mendaftar akun baru lalu langsung mengirim pesan. Untuk yang terakhir, kami hanya menguji pembaruan token setelah namanya diganti.

## Masalah yang sering muncul

??? question "Pesan tidak bisa dibaca"
    ![Tulisan Pesan tidak bisa dibaca dengan tombol Coba lagi](../assets/images/api-firebase/pesan-terkunci.png){ width="270" }

    Logcat menampilkan `Firebase Database error: Permission denied`. Rules-nya masih terkunci atau belum di-**Publish**. Perbaiki, lalu ketuk **Coba lagi**.

??? question "Pesan bisa dibaca, tetapi selalu gagal dikirim"
    Data yang dikirim tidak cocok dengan `.validate`. Penyebab yang umum: akunnya belum punya nama, misalnya karena dibuat lewat tombol **Add user** di konsol. Daftar lewat aplikasi.

??? question "Selalu tertulis Tidak tersambung"
    Kalau internetnya baik, periksa `firebase_url` di `google-services.json`. Kemungkinan filenya masih yang lama.

??? question "Kesalahan parse saat klik Publish"
    Biasanya ada koma atau tanda kutip yang kurang. Nomor barisnya disebutkan di atas editor.

??? question "Apakah masih gratis?"
    Ya. Paket Spark menyediakan penyimpanan 1 GB, unduhan 10 GB per bulan, dan 100 sambungan bersamaan (diperiksa Desember 2026).

## Latihan

1. Tampilkan sisa karakter saat pesannya lebih dari 250 karakter.
2. Ubah rules supaya pesan maksimal 100 karakter. Apa yang terjadi kalau aplikasinya tidak ikut diubah?
3. Mengapa `uid` disimpan di setiap pesan, padahal sudah ada `nama`?

??? success "Jawaban nomor 1"
    Tambahkan di `OutlinedTextField` milik `KolomTulis`:

    ```kotlin
    supportingText = if (tulisan.length > 250) {
        { Text(text = "Sisa ${PANJANG_PESAN - tulisan.length}") }
    } else {
        null
    },
    ```

??? success "Jawaban nomor 2"
    Pesan 101 sampai 300 karakter ditolak server. Pengguna melihat "Pesan gagal dikirim", dan tulisannya kembali ke kolom. Ubah juga `PANJANG_PESAN` supaya mereka tahu batasnya sejak awal.

??? success "Jawaban nomor 3"
    Dua orang bisa punya nama yang sama, dan nama bisa berubah. UID selalu unik dan tetap, jadi itulah yang dipakai untuk menentukan pemilik pesan.

## Ringkasan

- Realtime Database menyimpan data sebagai pohon JSON dan mengirim setiap perubahan ke semua HP.
- Mulailah dari **locked mode**, lalu buka seperlunya dengan rules.
- `.write` mengatur siapa yang boleh menulis, dan `.validate` mengatur isinya.
- `callbackFlow` mengubah listener menjadi `Flow`, dan `awaitClose` melepasnya.
- `push()` membuat key unik, dan `ServerValue.TIMESTAMP` memakai jam server.
- Unduh ulang `google-services.json` setelah membuat database.

Buku Tamu sekarang benar-benar bisa dipakai bersama. Berikutnya, kita bahas cara menyimpan foto dan file dengan [Cloud Storage](cloud-storage.md).

## Kode lengkap

Klik nama file untuk melihat isinya. `LayarAkun.kt`, `AkunViewModel.kt`, `KesalahanAkun.kt`, ikon mata, dan test akun tidak berubah dari [artikel sebelumnya](authentication.md#kode-lengkap). `google-services.json` harus dari proyekmu sendiri.

??? example "PesanRepository.kt"
    ```kotlin title="PesanRepository.kt"
    --8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/PesanRepository.kt"
    ```

??? example "PesanViewModel.kt"
    ```kotlin title="PesanViewModel.kt"
    --8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/PesanViewModel.kt"
    ```

??? example "LayarPesan.kt"
    ```kotlin title="LayarPesan.kt"
    --8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/LayarPesan.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt"
    ```

??? example "AplikasiBukuTamu.kt"
    ```kotlin title="AplikasiBukuTamu.kt"
    --8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt"
    ```

??? example "AkunRepository.kt"
    ```kotlin title="AkunRepository.kt"
    --8<-- "buku-tamu-pesan/app/src/main/java/id/belajarandroid/bukutamu/AkunRepository.kt"
    ```

??? example "database.rules.json"
    ```json title="database.rules.json"
    --8<-- "buku-tamu-pesan/database.rules.json"
    ```

??? example "res/drawable/ic_kirim.xml"
    ```xml title="res/drawable/ic_kirim.xml"
    --8<-- "buku-tamu-pesan/app/src/main/res/drawable/ic_kirim.xml"
    ```

??? example "res/drawable/ic_hapus.xml"
    ```xml title="res/drawable/ic_hapus.xml"
    --8<-- "buku-tamu-pesan/app/src/main/res/drawable/ic_hapus.xml"
    ```

??? example "PesanViewModelTest.kt"
    ```kotlin title="PesanViewModelTest.kt"
    --8<-- "buku-tamu-pesan/app/src/test/java/id/belajarandroid/bukutamu/PesanViewModelTest.kt"
    ```

??? example "AturanMain.kt"
    ```kotlin title="AturanMain.kt"
    --8<-- "buku-tamu-pesan/app/src/test/java/id/belajarandroid/bukutamu/AturanMain.kt"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "buku-tamu-pesan/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "buku-tamu-pesan/gradle/libs.versions.toml"
    ```

## Referensi

- [Memulai Realtime Database di Android](https://firebase.google.com/docs/database/android/start)
- [Membaca dan menulis data](https://firebase.google.com/docs/database/android/read-and-write)
- [Bekerja dengan daftar data](https://firebase.google.com/docs/database/android/lists-of-data)
- [Kemampuan offline](https://firebase.google.com/docs/database/android/offline-capabilities)
- [Security Rules](https://firebase.google.com/docs/database/security)
- [Lokasi Realtime Database](https://firebase.google.com/docs/database/locations)
- [Batas pemakaian](https://firebase.google.com/docs/database/usage/limits)
