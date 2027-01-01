# Realtime Database: kabar bersama

Warga sudah bisa masuk. Sekarang mereka menulis kabar yang **langsung muncul** di HP tetangga, tanpa menarik layar untuk memuat ulang. Kita memakai **Firebase Realtime Database**, dan menjaganya dengan **Security Rules**.

=== "Kabar"

    ![Dua kabar dari Budi dan Ani. Hanya kabar Ani yang punya ikon hapus](../../assets/images/java/kabar-daftar-kabar.png){ width="270" }

=== "Menulis"

    ![Layar Tulis kabar dengan kolom judul dan isi](../../assets/images/java/kabar-tulis.png){ width="270" }

=== "Menghapus"

    ![Dialog Hapus kabar ini? dengan tombol Batal dan Hapus](../../assets/images/java/kabar-hapus.png){ width="270" }

=== "Terputus"

    ![Tulisan merah Tidak tersambung di atas daftar kabar](../../assets/images/java/kabar-putus.png){ width="270" }

**Yang akan kamu pelajari:**

- menyusun data dalam bentuk pohon JSON
- menulis Security Rules dan mengujinya
- menerima perubahan langsung lewat `LiveData`
- mengirim tanpa membuat kabar ganda saat internet tersendat

Artikel ini melanjutkan [Authentication](authentication.md).

## Bedanya dengan REST API

Dengan REST API di 10.6, aplikasi harus **bertanya** untuk mendapat data baru. Realtime Database membalik arahnya: aplikasi mendaftar sekali, lalu server mengirim setiap perubahan.

```mermaid
sequenceDiagram
    participant A as HP Ani
    participant D as Realtime Database
    participant B as HP Budi
    A->>D: Dengarkan "kabar"
    B->>D: Tulis: Kunci motor ditemukan
    D-->>A: Ada kabar baru
```

Datanya bukan tabel, melainkan satu pohon JSON. Kabar kita disimpan seperti ini:

```json
{
  "kabar": {
    "-P9vsD0CUrqv3CR-dUgg": {
      "uid": "Z3yf...",
      "nama": "Budi",
      "judul": "Kunci motor ditemukan",
      "isi": "Gantungannya boneka biru. Ambil di rumah saya, nomor 12.",
      "waktu": 1798448400000
    }
  }
}
```

- **Key** `-P9vs...` dibuat otomatis dan selalu unik. Isinya mengandung waktu, jadi urutan key sama dengan urutan penulisan.
- `uid` menentukan pemilik kabar. Nama saja tidak cukup, karena dua warga bisa bernama sama.
- `waktu` adalah jumlah milidetik sejak 1 Januari 1970.

## 1. Security Rules

Alamat database ikut terbawa di dalam aplikasi, sehingga orang lain bisa menemukannya. Yang menjaga data bukan aplikasimu, melainkan **aturan di server**. Buat file ini di folder paling atas proyek:

```json title="database.rules.json"
--8<-- "kabar-rt-data-java/database.rules.json"
```

| Bagian | Artinya |
|---|---|
| `".read": "auth !== null"` | Hanya yang sudah masuk boleh membaca |
| `"$id"` | Berlaku untuk setiap kabar, apa pun key-nya |
| `!data.exists()` | Menulis kabar **baru** boleh |
| `data.child('uid').val() === auth.uid` | Mengubah atau menghapus hanya boleh kalau kabar itu milikmu |
| `"nama"` | Harus sama dengan nama di akun, jadi Ani tidak bisa mengaku sebagai Budi |
| `"waktu"` | Harus waktu server |
| `"$lainnya"` | Isian lain ditolak |

`data` adalah isi yang sudah ada, sedangkan `newData` adalah isi setelah perubahan. `.write` menentukan **siapa** yang boleh, dan `.validate` menentukan **apa** yang boleh ditulis. Cabang yang tidak disebut otomatis terkunci.

!!! danger "Menyembunyikan tombol bukan pengamanan"
    Ikon hapus hanya kita tampilkan di kabar milik sendiri, tetapi itu sekadar kenyamanan. Orang bisa mengirim permintaan tanpa memakai aplikasimu. Hanya rules yang benar-benar melindungi data.

### Menjalankannya di emulator

Lengkapi `firebase.json` dengan database, lalu hentikan dan jalankan lagi emulator Firebase:

```json title="firebase.json"
--8<-- "kabar-rt-data-java/firebase.json"
```

=== "macOS"

    ```bash
    export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
    export PATH="$JAVA_HOME/bin:$PATH"
    firebase emulators:start --project demo-kabar-rt
    ```

=== "Windows"

    ```powershell
    $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
    firebase emulators:start --project demo-kabar-rt
    ```

=== "Linux"

    ```bash
    export JAVA_HOME="/opt/android-studio/jbr"
    export PATH="$JAVA_HOME/bin:$PATH"
    firebase emulators:start --project demo-kabar-rt
    ```

    Ganti `/opt/android-studio` dengan folder Android Studio-mu.

Database memakai port 9000, jadi terowongannya bertambah satu:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb reverse tcp:9099 tcp:9099
    ~/Library/Android/sdk/platform-tools/adb reverse tcp:9000 tcp:9000
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9099 tcp:9099
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9000 tcp:9000
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb reverse tcp:9099 tcp:9099
    ~/Android/Sdk/platform-tools/adb reverse tcp:9000 tcp:9000
    ```

Data emulator dari artikel sebelumnya sudah hilang. Di aplikasi, ketuk **Keluar**, lalu daftar lagi.

## 2. Memasang library

```toml title="gradle/libs.versions.toml"
firebase-database = { group = "com.google.firebase", name = "firebase-database" }
```

Tambahkan `implementation(libs.firebase.database)` di `app/build.gradle.kts`, beserta RecyclerView seperti di [RecyclerView](../tampilan/recyclerview.md). Susunan akhirnya:

![Panel Android berisi file kabar dan file akun](../../assets/images/java/studio-kabar-rt-data-java-file.png)

Di `Layanan`, database diarahkan ke emulator:

```java title="Layanan.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/Layanan.java:12:14"
```

```java title="Layanan.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/Layanan.java:33:42"
```

!!! warning "Perhatikan `?ns=`"
    `ns` adalah nama databasenya. Emulator memasang `database.rules.json` hanya di `demo-kabar-rt-default-rtdb`. Database dengan nama lain tetap bisa dibuka, tetapi **tanpa pengamanan**, sehingga rules-mu seolah-olah tidak pernah menolak.

## 3. Membaca data

```java title="Kabar.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/Kabar.java:9:20"
```

`DataSnapshot` adalah potret sebagian pohon. Setiap isian diperiksa jenisnya dengan `instanceof`. Kabar yang rusak dilewati, dan kabar lain tetap tampil.

??? question "Mengapa tidak memakai getValue(Kabar.class)?"
    Cara itu lebih pendek, tetapi membutuhkan class biasa dengan constructor kosong; `record` tidak bisa. Firebase juga mencocokkan nama isian saat aplikasi berjalan, sehingga class-nya harus diberi `@Keep` supaya versi rilis tidak rusak. Ini masalah yang sama dengan Gson di [10.6.1](../rest-api/retrofit.md).

### LiveData yang mendengarkan server

```java title="KabarLiveData.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/KabarLiveData.java:18:55"
```

`LiveData` tahu kapan ada layar yang mengamatinya, dan kita memanfaatkannya:

| Method | Kapan dipanggil | Yang dilakukan |
|---|---|---|
| `onActive` | Layar mulai tampil | Memasang listener |
| `onInactive` | Layar tidak tampil lagi | Melepas listener |
| `onDataChange` | Pertama kali, lalu setiap ada perubahan | Mengirim daftar baru |
| `onCancelled` | Ditolak oleh rules | Mengirim keadaan gagal |

Saat aplikasinya di latar belakang, tidak ada listener yang memakan baterai dan kuota. Daftar lamanya tetap tersimpan, jadi layar tidak kosong ketika dibuka lagi.

`KeadaanKabar` membawa daftar dan tanda gagal sekaligus. Daftarnya `null` berarti masih memuat, dan daftar kosong berarti memang belum ada kabar.

### Batasi jumlahnya

```java title="FirebaseKabarRepository.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseKabarRepository.java:24:27"
```

`limitToLast(50)` hanya mengambil 50 kabar terbaru. Tanpa batas, seluruh kabar diunduh setiap kali aplikasi dibuka.

## 4. Mengirim kabar

```java title="FirebaseKabarRepository.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseKabarRepository.java:34:37"
```

```java title="FirebaseKabarRepository.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseKabarRepository.java:39:48"
```

- `push()` membuat key baru **di HP**, tanpa menunggu server.
- `setValue` menulis isinya, dan `removeValue` menghapusnya.
- `ServerValue.TIMESTAMP` meminta server mengisi waktunya, karena jam di HP bisa salah.

### Saat server tidak menjawab

Realtime Database punya kebiasaan yang mengejutkan. Kalau internet putus, `setValue` **tidak gagal**; ia menunggu sampai tersambung lagi, berapa pun lamanya. Pengguna akan melihat tanda memuat tanpa akhir. Karena itu, kita memasang batas:

```java title="BatasWaktu.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/BatasWaktu.java:11:34"
```

Yang datang lebih dulu diteruskan, dan yang datang belakangan diabaikan.

Namun, "batas waktu habis" bukan berarti "tidak terkirim". Tulisannya masih mengantre di memori, dan bisa sampai beberapa saat kemudian. Kalau pengguna mengetuk **Kirim** lagi, apakah kabarnya menjadi dua?

```java title="TulisViewModel.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/TulisViewModel.java:20:21"
```

Tidak, karena `id`-nya dibuat **sekali** untuk satu layar. Pengiriman kedua menulis ke key yang sama, jadi isinya hanya tertimpa. Itu juga alasan rules kita mengizinkan pemilik mengubah kabarnya sendiri.

```java title="TulisViewModel.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/TulisViewModel.java:51:63"
```

![activity_tulis.xml di mode Split](../../assets/images/java/studio-kabar-rt-data-java.png)

## 5. Tersambung atau tidak

`.info/connected` adalah alamat khusus yang berisi `true` selama aplikasi tersambung ke server:

```java title="TersambungLiveData.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/TersambungLiveData.java:39:47"
```

Saat aplikasi baru dibuka, nilainya selalu `false` sebentar. Dengan menunggu tiga detik, peringatannya tidak berkedip. Selama terputus, tombol **Kirim** ikut dimatikan.

## 6. Menampilkan daftar

```java title="KabarViewModel.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/KabarViewModel.java:26:26"
```

Setelah ditolak rules, listener-nya mati dan tidak bisa dipakai lagi. `switchMap` membuat yang baru setiap kali `percobaan` berubah, dan tombol **Coba lagi** cukup menaikkan angkanya.

Kabar baru disisipkan di urutan paling atas. RecyclerView menjaga posisi baris yang sedang dilihat, sehingga kabar baru malah tersembunyi di atas layar. Perbaikannya:

```java title="MainActivity.java"
--8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java:48:56"
```

Kalau pengguna sedang membaca kabar lama di bawah, layarnya tidak ditarik ke atas.

## 7. Mencobanya

1. Klik **Run**, masuk, lalu tulis satu kabar.
2. Buka `http://127.0.0.1:4000/database`, lalu pilih `demo-kabar-rt-default-rtdb`. Kabarmu ada di sana.
3. Arahkan kursor ke `kabar`, klik **+**, isi key `contoh`, lalu tempel nilai ini:

    ```json
    {"uid":"budi","nama":"Budi","judul":"Jadwal ronda","isi":"Malam ini giliran RT 03.","waktu":1798448400000}
    ```

4. Simpan sambil melihat HP-mu. Kabar Budi muncul sendiri, tanpa ikon hapus.

Halaman emulator tidak diperiksa oleh rules, karena kamu bertindak sebagai pemilik proyek. Aplikasi selalu diperiksa.

### Apakah rules-nya bekerja?

Kami mengirim permintaan langsung ke emulator, tanpa lewat aplikasi, seperti yang bisa dilakukan orang iseng:

| Percobaan | Hasil |
|---|---|
| Membaca tanpa masuk | Ditolak |
| Menulis kabar yang benar | Diterima |
| Judul 61 huruf, atau isi 501 huruf | Ditolak |
| Isi kosong, atau berupa angka | Ditolak |
| Memakai UID atau nama orang lain | Ditolak |
| Mengisi waktu sendiri, atau menambah isian | Ditolak |
| Mengubah atau menghapus kabar orang lain | Ditolak |
| Menghapus semua kabar sekaligus | Ditolak |

### Saat sambungannya putus

Kami memutus sambungan database tepat sebelum menekan **Kirim**:

![Pesan Server belum menjawab. Coba kirim lagi dan tombol Kirim yang mati](../../assets/images/java/kabar-batas.png){ width="270" }

Setelah tersambung lagi dan **Kirim** diketuk sekali lagi, isi database tetap satu kabar, bukan dua. Unit test-nya memastikan hal yang sama:

```java title="TulisViewModelTest.java"
--8<-- "kabar-rt-data-java/app/src/test/java/id/belajarandroid/kabarrt/TulisViewModelTest.java:51:61"
```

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

## Memakai server asli

1. Di Firebase Console, buka **Databases & Storage**, lalu **Realtime Database**, dan klik **Create Database**. Untuk pengguna di Indonesia, pilih **Singapore**. Lokasi ini tidak bisa diganti.
2. Pilih **Start in locked mode**.
3. Buka tab **Rules**, tempel isi `database.rules.json`, lalu klik **Publish**.

    ![Editor rules dengan tombol Publish](../../assets/images/api-firebase/db-rules.png)

    Gambar ini memuat rules Buku Tamu dari Bab 6. Punyamu berisi cabang `kabar`.

4. **Unduh ulang** `google-services.json` dari pengaturan proyek, dan ganti yang lama. File yang baru memuat `firebase_url`, yaitu alamat databasemu.

!!! warning "Rules lama ikut tertimpa"
    Satu database punya satu file rules. Kalau proyekmu sudah dipakai aplikasi lain, misalnya Buku Tamu dari Bab 6, tambahkan cabang `kabar` di sebelah aturan yang sudah ada. Jangan mengganti seluruh isinya.

!!! success "Yang sudah kami uji"
    Semua percobaan di atas dijalankan dengan emulator Firebase, termasuk kode yang sudah dikecilkan seperti versi rilis.

    Versi rilisnya juga kami coba di server asli dengan satu akun di emulator Android: masuk, mengirim kabar, membuka ulang aplikasi, lalu menghapus kabarnya. Rules `kabar` dipasang bersama rules Buku Tamu dan Game Kuis. Yang belum kami coba di sana: dua HP dengan akun berbeda.

## Kalau ada masalah

??? question "Kabar tidak bisa dibaca"
    ![Tulisan Kabar tidak bisa dibaca dengan tombol Coba lagi](../../assets/images/java/kabar-ditolak.png){ width="270" }

    Logcat menampilkan `Permission denied`. Rules-nya terkunci atau belum dipasang. Perbaiki, lalu ketuk **Coba lagi**.

??? question "Server menolak kabar ini"
    Kabarnya tidak cocok dengan `.validate`. Penyebab yang umum: akunnya tidak punya nama karena dibuat dari konsol. Daftarlah lewat aplikasi.

??? question "Selalu tertulis Tidak tersambung"
    Di versi debug, periksa `adb reverse` untuk port 9000. Di server asli, periksa apakah `google-services.json` sudah memuat `firebase_url`.

??? question "Rules tidak pernah menolak di emulator"
    Nama database di `?ns=` tidak sama dengan `demo-kabar-rt-default-rtdb`.

## Latihan

1. Tambahkan fitur mengubah kabar. Apa yang bisa dipakai ulang?
2. Ubah batas isi di rules menjadi 100 huruf tanpa mengubah aplikasi. Apa yang dilihat pengguna?

??? success "Jawaban nomor 1"
    Buka `TulisActivity` dengan membawa `id`, `judul`, dan `isi` lewat Intent. Kalau `id` dari Intent ada, `TulisViewModel` memakainya sebagai ganti `idBaru()`. `simpan` dan rules tidak perlu diubah, karena pemilik memang boleh menulis ulang kabarnya.

??? success "Jawaban nomor 2"
    Kabar yang lebih panjang ditolak, dan muncul "Server menolak kabar ini". Ubah juga `app:counterMaxLength` dan `android:maxLength` di layout, supaya batasnya terlihat sejak mengetik.

## Ringkasan

- Realtime Database mengirim setiap perubahan ke semua HP yang mendengarkan.
- `.write` mengatur siapa, dan `.validate` mengatur isi.
- `LiveData` buatan sendiri memasang dan melepas listener mengikuti layar.
- `setValue` menunggu selamanya saat terputus, jadi pasang batas waktu.
- Key yang dibuat sekali mencegah kabar ganda saat dikirim ulang.

Berikutnya, kabar bisa disertai foto lewat [Cloud Storage](cloud-storage.md).

## Kode lengkap

??? example "Kabar.java"
    ```java title="Kabar.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/Kabar.java"
    ```

??? example "KeadaanKabar.java"
    ```java title="KeadaanKabar.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/KeadaanKabar.java"
    ```

??? example "KabarRepository.java"
    ```java title="KabarRepository.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/KabarRepository.java"
    ```

??? example "FirebaseKabarRepository.java"
    ```java title="FirebaseKabarRepository.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseKabarRepository.java"
    ```

??? example "KabarLiveData.java"
    ```java title="KabarLiveData.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/KabarLiveData.java"
    ```

??? example "TersambungLiveData.java"
    ```java title="TersambungLiveData.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/TersambungLiveData.java"
    ```

??? example "BatasWaktu.java"
    ```java title="BatasWaktu.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/BatasWaktu.java"
    ```

??? example "KabarViewModel.java"
    ```java title="KabarViewModel.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/KabarViewModel.java"
    ```

??? example "KabarAdapter.java"
    ```java title="KabarAdapter.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/KabarAdapter.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java"
    ```

??? example "TulisViewModel.java"
    ```java title="TulisViewModel.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/TulisViewModel.java"
    ```

??? example "TulisActivity.java"
    ```java title="TulisActivity.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/TulisActivity.java"
    ```

??? example "Selesai.java"
    ```java title="Selesai.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/Selesai.java"
    ```

??? example "Pengguna.java"
    ```java title="Pengguna.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/Pengguna.java"
    ```

??? example "AkunRepository.java"
    ```java title="AkunRepository.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/AkunRepository.java"
    ```

??? example "FirebaseAkunRepository.java"
    ```java title="FirebaseAkunRepository.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseAkunRepository.java"
    ```

??? example "PesanAkun.java"
    ```java title="PesanAkun.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/PesanAkun.java"
    ```

??? example "KesalahanIsian.java"
    ```java title="KesalahanIsian.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/KesalahanIsian.java"
    ```

??? example "MasukViewModel.java"
    ```java title="MasukViewModel.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/MasukViewModel.java"
    ```

??? example "MasukActivity.java"
    ```java title="MasukActivity.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/MasukActivity.java"
    ```

??? example "Layanan.java"
    ```java title="Layanan.java"
    --8<-- "kabar-rt-data-java/app/src/main/java/id/belajarandroid/kabarrt/Layanan.java"
    ```

??? example "AkunRepositoryPalsu.java"
    ```java title="AkunRepositoryPalsu.java"
    --8<-- "kabar-rt-data-java/app/src/test/java/id/belajarandroid/kabarrt/AkunRepositoryPalsu.java"
    ```

??? example "KabarRepositoryPalsu.java"
    ```java title="KabarRepositoryPalsu.java"
    --8<-- "kabar-rt-data-java/app/src/test/java/id/belajarandroid/kabarrt/KabarRepositoryPalsu.java"
    ```

??? example "KabarViewModelTest.java"
    ```java title="KabarViewModelTest.java"
    --8<-- "kabar-rt-data-java/app/src/test/java/id/belajarandroid/kabarrt/KabarViewModelTest.java"
    ```

??? example "TulisViewModelTest.java"
    ```java title="TulisViewModelTest.java"
    --8<-- "kabar-rt-data-java/app/src/test/java/id/belajarandroid/kabarrt/TulisViewModelTest.java"
    ```

??? example "MasukViewModelTest.java"
    ```java title="MasukViewModelTest.java"
    --8<-- "kabar-rt-data-java/app/src/test/java/id/belajarandroid/kabarrt/MasukViewModelTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kabar-rt-data-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_kabar.xml"
    ```xml title="layout/baris_kabar.xml"
    --8<-- "kabar-rt-data-java/app/src/main/res/layout/baris_kabar.xml"
    ```

??? example "layout/activity_tulis.xml"
    ```xml title="layout/activity_tulis.xml"
    --8<-- "kabar-rt-data-java/app/src/main/res/layout/activity_tulis.xml"
    ```

??? example "layout/activity_masuk.xml"
    ```xml title="layout/activity_masuk.xml"
    --8<-- "kabar-rt-data-java/app/src/main/res/layout/activity_masuk.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "kabar-rt-data-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kabar-rt-data-java/app/src/main/res/values/strings.xml"
    ```

??? example "drawable/ic_tambah.xml"
    ```xml title="drawable/ic_tambah.xml"
    --8<-- "kabar-rt-data-java/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "drawable/ic_hapus.xml"
    ```xml title="drawable/ic_hapus.xml"
    --8<-- "kabar-rt-data-java/app/src/main/res/drawable/ic_hapus.xml"
    ```

??? example "drawable/ic_kembali.xml"
    ```xml title="drawable/ic_kembali.xml"
    --8<-- "kabar-rt-data-java/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kabar-rt-data-java/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "kabar-rt-data-java/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kabar-rt-data-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kabar-rt-data-java/gradle/libs.versions.toml"
    ```

??? example "gradle.properties"
    ```properties title="gradle.properties"
    --8<-- "kabar-rt-data-java/gradle.properties"
    ```

??? example "app/src/debug/AndroidManifest.xml"
    ```xml title="app/src/debug/AndroidManifest.xml"
    --8<-- "kabar-rt-data-java/app/src/debug/AndroidManifest.xml"
    ```

??? example "app/src/debug/res/xml/izin_emulator.xml"
    ```xml title="app/src/debug/res/xml/izin_emulator.xml"
    --8<-- "kabar-rt-data-java/app/src/debug/res/xml/izin_emulator.xml"
    ```

??? example "firebase.json"
    ```json title="firebase.json"
    --8<-- "kabar-rt-data-java/firebase.json"
    ```

??? example "database.rules.json"
    ```json title="database.rules.json"
    --8<-- "kabar-rt-data-java/database.rules.json"
    ```

Kode lengkap juga ada di folder [`android/kabar-rt-data-java`](https://github.com/topekox/materi-android/tree/main/android/kabar-rt-data-java).


## Referensi

- [Membaca dan menulis data](https://firebase.google.com/docs/database/android/read-and-write)
- [Bekerja dengan daftar data](https://firebase.google.com/docs/database/android/lists-of-data)
- [Kemampuan offline](https://firebase.google.com/docs/database/android/offline-capabilities)
- [Security Rules](https://firebase.google.com/docs/database/security)
- [Membuat LiveData sendiri](https://developer.android.com/topic/libraries/architecture/livedata#extend_livedata)
