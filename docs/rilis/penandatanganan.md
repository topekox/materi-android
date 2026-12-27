# Penandatanganan Aplikasi

Di artikel sebelumnya, versi rilis Kalkulator meminjam tanda tangan debug. Itu cukup untuk mencoba di HP sendiri, tetapi ditolak Google Play.

Sekarang kita membuat **kunci rilis** sendiri, memasangnya di Gradle, dan menghasilkan dua file yang siap dibagikan: APK dan App Bundle.

## Mengapa aplikasi harus ditandatangani?

Bayangkan surat dengan segel lilin. Siapa pun bisa menulis surat atas namamu, tetapi hanya kamu yang punya capnya. Kalau segelnya cocok, penerima tahu suratnya asli dan belum dibuka.

Tanda tangan aplikasi bekerja serupa:

- **Pembaruan harus dari pembuat yang sama.** Android hanya mau menimpa aplikasi lama kalau tanda tangannya cocok. Orang lain tidak bisa mengirim "Kalkulator 1.2" palsu ke pengguna.
- **Isinya tidak diubah.** Kalau satu bagian APK diganti setelah ditandatangani, pemasangannya ditolak.

Tanda tangan tidak menyembunyikan isi aplikasi, dan tidak membuktikan bahwa aplikasinya aman.

## Istilah yang perlu dikenal

| Istilah | Artinya | Perumpamaan |
|---|---|---|
| **Kunci** (*key*) | Data rahasia untuk menandatangani | Cap segel |
| **Keystore** | File `.jks` tempat menyimpan kunci, dilindungi kata sandi | Kotak penyimpan cap |
| **Alias** | Nama kunci di dalam keystore | Label di cap |
| **Sertifikat** | Bagian yang boleh dilihat semua orang | Bentuk segelnya |
| **Sidik jari** (SHA-1, SHA-256) | Ringkasan pendek dari sertifikat | Foto segel |

Kuncinya rahasia. Sertifikat dan sidik jarinya tidak.

## 1. Membuat kunci

Kamu hanya perlu melakukannya sekali untuk setiap aplikasi. Buat foldernya dulu **di luar folder proyek**, supaya tidak ikut terkirim ke GitHub. Di contoh ini namanya `kunci`, di folder utama akunmu.

`keytool` adalah alat pembuat kunci bawaan Java, dan sudah ada di dalam Android Studio:

=== "macOS"

    ```bash
    mkdir -p ~/kunci
    "/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin/keytool" -genkeypair -v -keystore ~/kunci/kalkulator.jks -alias kalkulator -keyalg RSA -keysize 4096 -validity 10000
    ```

=== "Windows (PowerShell)"

    ```powershell
    mkdir "$HOME\kunci"
    & "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v -keystore "$HOME\kunci\kalkulator.jks" -alias kalkulator -keyalg RSA -keysize 4096 -validity 10000
    ```

=== "Linux"

    ```bash
    mkdir -p ~/kunci
    /opt/android-studio/jbr/bin/keytool -genkeypair -v -keystore ~/kunci/kalkulator.jks -alias kalkulator -keyalg RSA -keysize 4096 -validity 10000
    ```

    Ganti `/opt/android-studio` dengan folder Android Studio-mu.

| Bagian | Artinya |
|---|---|
| `-keystore` | File yang dibuat |
| `-alias` | Nama kuncinya |
| `-keyalg RSA -keysize 4096` | Jenis dan panjang kunci |
| `-validity 10000` | Berlaku 10.000 hari, sekitar 27 tahun |

Masa berlakunya sengaja panjang. Android menyarankan minimal 25 tahun, karena kunci yang sama dipakai selama aplikasinya hidup.

Lalu jawab pertanyaannya:

1. **Kata sandi**, dua kali. Pakai yang panjang dan belum pernah dipakai, lalu simpan di pengelola kata sandi. Saat diketik, hurufnya tidak tampil. Itu normal.
2. **Nama**, unit, organisasi, kota, provinsi, dan kode negara (`ID`). Untuk mengosongkan isian, ketik titik (`.`). Kalau hanya menekan **Enter**, isinya menjadi `Unknown`. Isian ini **bisa dilihat siapa pun** yang memeriksa aplikasimu, jadi jangan menulis alamat rumah.
3. **Konfirmasi**. Ketik `yes`. Kalau langsung menekan **Enter**, pertanyaannya diulang dari awal.

??? info "Lewat menu Android Studio"
    Kunci juga bisa dibuat dari menu **Build > Generate Signed Bundle/APK**. Pilih **Android App Bundle**, klik **Next**, lalu **Create new**. Isiannya sama dengan pertanyaan di atas. Isi kata sandi kunci sama dengan kata sandi keystore.

## 2. Menjaga kunci

!!! danger "Dua hal yang tidak boleh terjadi"
    **Kuncinya hilang.** Kalau kamu membagikan APK sendiri, aplikasinya tidak bisa diperbarui lagi. Pengguna harus mencopotnya dulu, dan datanya ikut hilang.

    **Kuncinya bocor.** Orang lain bisa membuat pembaruan palsu atas namamu.

Karena itu:

- Simpan cadangan file `.jks` di dua tempat, misalnya flashdisk dan penyimpanan cloud pribadi.
- Simpan kata sandinya terpisah dari file-nya.
- Jangan mengirimnya lewat chat, dan jangan memasukkannya ke Git.

## 3. Memberi tahu Gradle

Gradle perlu tahu letak kunci dan kata sandinya. Jangan menulisnya langsung di `build.gradle.kts`, karena file itu masuk ke Git. Kita taruh di file terpisah.

### Kecualikan dari Git dulu

Lakukan ini **sebelum** file rahasianya dibuat. Tambahkan di `.gitignore` proyek:

```text title=".gitignore"
--8<-- "kalkulator-ttd/.gitignore:17:20"
```

### Buat keystore.properties

Buat file `keystore.properties` di folder utama proyek, sejajar dengan `settings.gradle.kts`. Panel **Android** tidak menampilkan file ini. Klik tulisan **Android** di atas panel, pilih **Project**, klik kanan folder proyek, lalu **New > File**.

Isinya:

=== "macOS"

    ```properties title="keystore.properties"
    storeFile=/Users/ani/kunci/kalkulator.jks
    storePassword=KATA_SANDIMU
    keyAlias=kalkulator
    keyPassword=KATA_SANDIMU
    ```

=== "Windows"

    ```properties title="keystore.properties"
    storeFile=C:/Users/ani/kunci/kalkulator.jks
    storePassword=KATA_SANDIMU
    keyAlias=kalkulator
    keyPassword=KATA_SANDIMU
    ```

    Pakai garis miring `/`. Tanda `\` punya arti khusus di file ini.

=== "Linux"

    ```properties title="keystore.properties"
    storeFile=/home/ani/kunci/kalkulator.jks
    storePassword=KATA_SANDIMU
    keyAlias=kalkulator
    keyPassword=KATA_SANDIMU
    ```

Ganti `ani` dengan nama akun komputermu. Singkatan `~` tidak dikenali di sini. Kedua kata sandinya sama, karena `keytool` hanya menanyakannya sekali.

Pastikan Git mengabaikannya:

```bash
git check-ignore keystore.properties
```

Kalau nama file-nya muncul lagi, berarti sudah aman. Kalau tidak ada yang muncul, periksa `.gitignore`.

### Baca dari build.gradle.kts

Di baris pertama `app/build.gradle.kts`, tambahkan `import`. Lalu, sebelum `android {`, baca file-nya:

```kotlin title="app/build.gradle.kts"
--8<-- "kalkulator-ttd/app/build.gradle.kts:1:1"

--8<-- "kalkulator-ttd/app/build.gradle.kts:8:12"
```

`Properties` membaca file berisi baris `nama=nilai`. Di dalam `android { }`, daftarkan kuncinya **sebelum** `buildTypes`:

```kotlin title="app/build.gradle.kts"
--8<-- "kalkulator-ttd/app/build.gradle.kts:30:39"
```

Terakhir, ganti tanda tangan debug di `release`:

```kotlin title="app/build.gradle.kts"
--8<-- "kalkulator-ttd/app/build.gradle.kts:46:52"
```

Pemeriksaan `fileKunci.exists()` berguna kalau proyekmu dibuka orang lain. Mereka tidak punya kuncinya, tetapi tetap bisa menjalankan versi debug.

Klik **Sync Now**. Hasilnya di Android Studio:

![build.gradle.kts dengan blok signingConfigs dan versi rilis yang memakai kunci rilis](../assets/images/rilis/studio-kalkulator-ttd.png)

## 4. Membuat APK dan App Bundle

| | APK | App Bundle (AAB) |
|---|---|---|
| Akhiran | `.apk` | `.aab` |
| Bisa langsung dipasang | Ya | Tidak |
| Dipakai untuk | Dibagikan sendiri | Google Play |
| Isinya | Satu paket untuk semua HP | Bahan mentah untuk membuat APK |

Google Play mewajibkan App Bundle untuk aplikasi baru. Dari satu `.aab`, Play membuat APK yang pas untuk setiap HP, sehingga unduhannya lebih kecil.

=== "macOS dan Linux"

    ```bash
    ./gradlew assembleRelease bundleRelease
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat assembleRelease bundleRelease
    ```

Hasilnya:

- `app/build/outputs/apk/release/app-release.apk` (1,1 MB)
- `app/build/outputs/bundle/release/app-release.aab` (2,5 MB)

`.aab` lebih besar karena juga memuat `mapping.txt` dan bahan untuk semua jenis HP. Ukuran itu bukan ukuran unduhan pengguna.

## 5. Memeriksa tanda tangannya

`apksigner` ada di folder build-tools Android SDK. Ganti `36.0.0` dengan versi yang ada di komputermu:

=== "macOS"

    ```bash
    export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
    ~/Library/Android/sdk/build-tools/36.0.0/apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
    ```

=== "Windows (PowerShell)"

    ```powershell
    $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
    & "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\apksigner.bat" verify --print-certs app\build\outputs\apk\release\app-release.apk
    ```

=== "Linux"

    ```bash
    export JAVA_HOME="/opt/android-studio/jbr"
    ~/Android/Sdk/build-tools/36.0.0/apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
    ```

```text
Signer #1 certificate DN: CN=Belajar Android, C=ID
Signer #1 certificate SHA-256 digest: 2a57af9bd09a30bf...
```

Baris `DN` harus berisi nama yang kamu tulis tadi. Kalau isinya `CN=Android Debug`, aplikasinya masih memakai kunci debug.

## 6. Memasangnya di HP

HP-mu mungkin masih berisi versi dari artikel sebelumnya, yang memakai tanda tangan debug. Coba pasang versi baru di atasnya dengan `./gradlew installRelease`:

```text
INSTALL_FAILED_UPDATE_INCOMPATIBLE: Existing package
id.belajarandroid.kalkulator signatures do not match newer version; ignoring!
```

Inilah perlindungan yang dibahas di awal. Nama paketnya sama, tetapi tanda tangannya berbeda, jadi Android menolak.

Copot **Kalkulator** dari HP, lalu jalankan lagi. Sekarang berhasil:

![Kalkulator versi rilis dengan kunci sendiri menghitung 12 × 12 = 144](../assets/images/rilis/ttd-jalan.png){ width="270" }

Mulai sekarang, semua pembaruan harus memakai kunci yang sama.

## 7. Kalau nanti masuk Google Play

Di Google Play ada **dua** kunci:

```mermaid
flowchart LR
    A[Kamu] -->|kunci unggah| B[Google Play]
    B -->|kunci aplikasi| C[HP pengguna]
```

- **Kunci unggah** (*upload key*) ada di tanganmu. Google memakainya untuk memastikan kirimannya memang darimu. Kunci yang baru kita buat menjadi kunci unggah.
- **Kunci aplikasi** (*app signing key*) disimpan Google dan dipakai untuk menandatangani APK yang diterima pengguna.

Layanan ini bernama **Play App Signing**. Keuntungannya, kalau kunci unggahmu hilang atau bocor, kamu bisa meminta penggantian, dan aplikasinya tetap bisa diperbarui.

!!! warning "Layanan yang memakai sidik jari"
    Google Sign-In dan beberapa layanan lain meminta SHA-1 aplikasimu. Karena yang sampai ke pengguna ditandatangani kunci milik Google, daftarkan juga sidik jari dari halaman **App signing** di Play Console. Kalau hanya sidik jari komputermu yang didaftarkan, login-nya gagal hanya pada versi dari Play Store.

    Untuk melihat sidik jari di komputermu, jalankan `./gradlew signingReport`.

!!! info "Verifikasi developer di Indonesia"
    Sejak 30 September 2026, Android mulai menerapkan verifikasi identitas developer di Indonesia. Penerapannya bertahap, dimulai dari aplikasi yang dipasang lewat toko aplikasi yang ikut serta. Kita membahasnya di artikel berikutnya. Untuk mencoba di emulator dan HP-mu lewat Android Studio, langkah di atas sudah cukup.

## Masalah yang sering muncul

??? failure "keystore password was incorrect"
    `storePassword` tidak cocok. Periksa juga spasi di akhir baris `keystore.properties`, karena ikut dianggap bagian dari kata sandi.

??? failure "Keystore file ... not found for signing config 'rilis'"
    `storeFile` salah. Tulis alamat lengkapnya, tanpa `~` dan tanpa tanda kutip. Di Windows, pakai `/`.

??? failure "Hasilnya app-release-unsigned.apk"
    Gradle tidak menemukan `keystore.properties`. File-nya harus di folder utama proyek, bukan di dalam `app`.

??? failure "Unresolved reference 'Properties'"
    Baris `import java.util.Properties` belum ada, atau letaknya bukan di paling atas.

??? failure "INSTALL_FAILED_UPDATE_INCOMPATIBLE"
    Yang terpasang memakai kunci lain. Copot dulu. Datanya ikut terhapus, jadi catat dulu kalau penting.

??? failure "keystore.properties telanjur masuk Git"
    Kalau sudah di-push, anggap kuncinya bocor. Selama aplikasinya belum dibagikan, buat saja kunci baru. Kalau sudah ada di Google Play, minta penggantian kunci unggah.

## Latihan

1. Ubah satu huruf `storePassword`, lalu buat versi rilis. Pesan apa yang muncul? Kembalikan sesudahnya.
2. Ganti nama `keystore.properties` untuk sementara. Apakah versi debug masih bisa dijalankan? Apa nama APK rilisnya?
3. Bandingkan sidik jari `debug` dan `release` dari `./gradlew signingReport`.

??? tip "Jawaban"
    1. `keystore password was incorrect`.
    2. Versi debug tetap berjalan. APK rilisnya menjadi `app-release-unsigned.apk`, dan tidak bisa dipasang.
    3. Berbeda, karena kuncinya berbeda. Itulah sebabnya keduanya tidak bisa saling menimpa.

## Ringkasan

- Tanda tangan memastikan pembaruan datang dari pembuat yang sama.
- Kunci disimpan di keystore, di luar proyek, dengan cadangan.
- Kata sandinya ada di `keystore.properties` yang diabaikan Git.
- APK untuk dibagikan sendiri, App Bundle untuk Google Play.

## Kode lengkap

File lain sama dengan [Versi dan Build Rilis](versi-dan-build-rilis.md#kode-lengkap).

??? example "build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kalkulator-ttd/app/build.gradle.kts"
    ```

??? example ".gitignore"
    ```text title=".gitignore"
    --8<-- "kalkulator-ttd/.gitignore"
    ```

## Referensi

- [Menandatangani aplikasi](https://developer.android.com/studio/publish/app-signing)
- [Android App Bundle](https://developer.android.com/guide/app-bundle)
- [apksigner](https://developer.android.com/tools/apksigner)
- [Verifikasi developer Android](https://developer.android.com/developer-verification)
