# Authentication: daftar dan masuk

Papan kabar perlu tahu siapa yang menulis. Di artikel ini, Kabar RT mendapat layar **Masuk** dan **Daftar** dengan **Firebase Authentication**.

=== "Daftar"

    ![Layar Daftar dengan nama Ani, email, dan kata sandi yang disamarkan](../../assets/images/java/kabar-daftar.png){ width="270" }

=== "Sudah masuk"

    ![Layar Kabar RT bertuliskan Halo, Ani! dan tombol Keluar](../../assets/images/java/kabar-beranda.png){ width="270" }

=== "Isian salah"

    ![Pesan kesalahan di bawah kolom email dan kata sandi](../../assets/images/java/kabar-isian.png){ width="270" }

=== "Kata sandi salah"

    ![Pesan Email atau kata sandi salah di bawah kolom](../../assets/images/java/kabar-salah.png){ width="270" }

**Yang akan kamu pelajari:**

- menjalankan Firebase tiruan di komputermu, supaya bebas mencoba
- mendaftar, masuk, keluar, dan mengatur ulang kata sandi
- menjaga pengguna tetap masuk setelah aplikasi ditutup
- mengubah kesalahan Firebase menjadi pesan yang mudah dipahami

Artikel ini melanjutkan [Menghubungkan aplikasi ke Firebase](menghubungkan-firebase.md).

## Mengapa tidak membuat sendiri?

Menyimpan kata sandi dengan aman itu sulit, dan kesalahan kecil bisa membocorkan kata sandi semua pengguna. Firebase mengurus penyimpanan dan email reset-nya. Yang disimpan di HP hanya **token**, yaitu tanda bahwa pengguna sudah masuk.

```mermaid
sequenceDiagram
    participant A as Ani
    participant K as Kabar RT
    participant F as Firebase
    A->>K: Email dan kata sandi
    K->>F: signInWithEmailAndPassword
    F-->>K: Token dan data pengguna
    K-->>A: Halo, Ani!
```

Akun ini hanya berlaku di aplikasimu. Warga tidak membutuhkan akun Google untuk mendaftar.

## 1. Menjalankan emulator Firebase

Selama belajar kita akan sering membuat akun dan data asal-asalan. Supaya server asli tetap bersih, kita memakai **Firebase Local Emulator Suite**: program resmi yang meniru layanan Firebase di komputermu. Kode aplikasinya sama.

!!! note "Ada dua macam emulator"
    **Emulator Android** meniru HP. **Emulator Firebase** meniru server. Di sini keduanya berjalan bersamaan.

Kamu membutuhkan **Node.js 22** atau lebih baru dari [nodejs.org](https://nodejs.org), dan **JDK 25** yang sudah ada di dalam Android Studio 2026.2. Pasang programnya sekali saja:

```bash
npm install -g firebase-tools
```

Buat `firebase.json` di folder paling atas proyek, sejajar dengan `gradlew`:

```json title="firebase.json"
--8<-- "kabar-rt-akun-java/firebase.json"
```

`ui` adalah halaman web untuk melihat isinya. Dari folder proyek, jalankan:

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

Awalan **`demo-`** menandakan proyek tiruan. Emulatornya tidak akan menyentuh proyek asli, dan kamu tidak perlu login. Tunggu sampai muncul `All emulators ready!`, lalu biarkan terminalnya terbuka. Untuk berhenti, tekan `Ctrl` + `C`.

### Menyambungkan HP ke komputer

Sama seperti server Kebun di 10.6, HP mencapai komputermu lewat `adb reverse`. Nyalakan emulator Android, lalu jalankan di terminal **baru**:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb reverse tcp:9099 tcp:9099
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9099 tcp:9099
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb reverse tcp:9099 tcp:9099
    ```

Ulangi perintah ini setiap kali emulator Android dinyalakan.

## 2. Menyiapkan proyek

Ganti `firebase-installations` dengan library Authentication:

```toml title="gradle/libs.versions.toml"
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }
```

Lalu buat penanda yang membedakan versi uji (*debug*) dan versi rilis:

```kotlin title="app/build.gradle.kts"
--8<-- "kabar-rt-akun-java/app/build.gradle.kts:22:34"
```

Nyalakan `buildConfig = true` di dalam `buildFeatures`, dan tambahkan baris ini di `gradle.properties`:

```properties title="gradle.properties"
emulatorFirebase=true
```

Hasilnya, `BuildConfig.PAKAI_EMULATOR` bernilai `true` di versi debug, dan **selalu `false`** di versi rilis.

Emulator memakai `http`, sedangkan Android hanya mengizinkan `https`. Buat pengecualian untuk satu alamat, di folder `app/src/debug` supaya versi rilis tidak ikut mendapatkannya:

```xml title="app/src/debug/res/xml/izin_emulator.xml"
--8<-- "kabar-rt-akun-java/app/src/debug/res/xml/izin_emulator.xml"
```

```xml title="app/src/debug/AndroidManifest.xml"
--8<-- "kabar-rt-akun-java/app/src/debug/AndroidManifest.xml"
```

Hapus `KoneksiFirebase`, `KoneksiViewModel`, dan test-nya, karena tugasnya sudah selesai. Susunan akhirnya:

![Panel Android berisi file akun Kabar RT](../../assets/images/java/studio-kabar-rt-akun-java-file.png)

## 3. Repository akun

Layar tidak berbicara langsung dengan Firebase. Kita mulai dari daftar kemampuannya:

```java title="AkunRepository.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/AkunRepository.java:5:17"
```

`Pengguna` adalah `record` buatan kita, berisi `id`, `nama`, dan `email`. Jadi, hanya satu class yang mengenal `FirebaseUser`.

### Siapa yang sedang masuk?

```java title="FirebaseAkunRepository.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseAkunRepository.java:18:27"
```

`addAuthStateListener` memanggil kode kita setiap kali ada yang masuk atau keluar. Hasilnya disimpan di `LiveData`, supaya layar ikut berubah.

Setelah aplikasi ditutup, Firebase tetap menyimpan tokennya. Karena itu `getCurrentUser()` langsung berisi saat aplikasi dibuka lagi, dan Ani tidak perlu masuk ulang.

### Mendaftar

Firebase hanya menerima email dan kata sandi saat membuat akun. Nama dikirim sesudahnya, jadi ada tiga pekerjaan yang harus berurutan:

```java title="FirebaseAkunRepository.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseAkunRepository.java:34:45"
```

```java title="FirebaseAkunRepository.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseAkunRepository.java:47:53"
```

- `onSuccessTask` menjalankan pekerjaan berikutnya hanya kalau yang sebelumnya berhasil. Kesalahan dari langkah mana pun sampai ke `addOnCompleteListener`, dan `getException()` berisi `null` kalau semuanya berhasil.
- `sedangMendaftar` menahan pengumuman dari listener tadi. Tanpa ini, layar beranda keburu terbuka sebelum namanya tersimpan, dan Ani disapa "Halo, !".
- `getIdToken(true)` meminta token baru yang sudah memuat nama. Security Rules memeriksanya di artikel berikutnya.

??? question "Bagaimana kalau internet putus di tengah pendaftaran?"
    Akunnya bisa sudah jadi, tetapi belum bernama. Ini jarang terjadi, tetapi perlu diingat kalau aplikasimu dipakai banyak orang. Latihan nomor 2 membahas jalan keluarnya.

### Masuk, reset, dan keluar

```java title="FirebaseAkunRepository.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseAkunRepository.java:55:60"
```

`kirimResetSandi` memakai `sendPasswordResetEmail` dengan pola yang sama, dan `keluar` cukup memanggil `signOut()`.

### Satu repository untuk seluruh aplikasi

```java title="Layanan.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/Layanan.java:16:25"
```

Objeknya dibuat saat pertama kali dibutuhkan, lalu dipakai bersama. `useEmulator` harus dipanggil **sebelum** Firebase dipakai untuk hal lain, jadi di sinilah tempatnya. Kalau aplikasimu memakai Hilt seperti di 10.4.4, tugas class ini diambil alih oleh modul Hilt.

## 4. Pesan yang bisa dipahami

Exception dari Firebase berbahasa teknis. Kita terjemahkan di satu tempat:

```java title="PesanAkun.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/PesanAkun.java:16:35"
```

Dua hal yang perlu diperhatikan:

- **Urutannya penting.** `FirebaseAuthWeakPasswordException` adalah turunan dari `FirebaseAuthInvalidCredentialsException`. Kalau urutannya dibalik, kata sandi yang lemah dilaporkan sebagai "salah".
- Email yang tidak terdaftar dan kata sandi yang salah mendapat **pesan yang sama**. Kalau dibedakan, orang iseng bisa memeriksa email siapa saja yang terdaftar.

Kesalahan yang bisa diketahui tanpa server diperiksa lebih dulu di `KesalahanIsian`, misalnya kolom kosong atau email yang tidak lengkap.

## 5. ViewModel dan layar

```java title="MasukViewModel.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/MasukViewModel.java:55:66"
```

`mulai` menandai permintaan sedang berjalan, dan mengembalikan `false` kalau yang sebelumnya belum selesai. Satu ketukan ganda tidak akan mendaftarkan dua akun.

Masuk dan mendaftar memakai satu layar, `MasukActivity`. Bedanya hanya kolom nama dan tulisan tombolnya:

```java title="MasukActivity.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/MasukActivity.java:69:75"
```

![activity_masuk.xml di mode Split](../../assets/images/java/studio-kabar-rt-akun-java.png)

Di layout, tiga atribut membuat kolomnya nyaman dipakai:

- `app:endIconMode="password_toggle"` memberi ikon mata untuk melihat kata sandi.
- `android:inputType` memilih keyboard yang cocok dan menyamarkan kata sandi.
- `android:autofillHints` memberi tahu pengelola kata sandi, kolom mana yang harus diisi.

### Berpindah layar

`MainActivity` tetap menjadi layar pertama. Kalau belum ada yang masuk, ia langsung menyerahkan ke `MasukActivity`:

```java title="MainActivity.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java:18:38"
```

```java title="MainActivity.java"
--8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java:49:52"
```

`finish()` menutup layar sebelumnya. Tanpa itu, tombol kembali membawa pengguna yang sudah keluar ke beranda.

## 6. Mencobanya

1. Pastikan emulator Firebase berjalan dan `adb reverse` sudah dijalankan. Klik **Run**.
2. Ketuk **Belum punya akun? Daftar**, isi dengan email contoh dan kata sandi karangan, lalu ketuk **Daftar**.
3. Tutup aplikasinya dari daftar aplikasi terbaru, lalu buka lagi. Kamu tetap masuk.
4. Ketuk **Keluar**, lalu coba masuk dengan kata sandi yang salah.
5. Ketuk **Lupa kata sandi**. Emulator tidak mengirim email sungguhan; tautannya muncul di terminal emulator Firebase.

Akunmu terlihat di `http://127.0.0.1:4000/auth`:

![Halaman Authentication di emulator Firebase dengan akun Ani, Budi, dan Citra](../../assets/images/java/kabar-emulator-akun.png)

Semua data emulator **hilang saat programnya dihentikan**. Kalau aplikasinya masih merasa masuk padahal akunnya sudah tidak ada, ketuk **Keluar**, lalu daftar lagi.

### Menguji tanpa Firebase

`AkunRepositoryPalsu` menggantikan Firebase, dan test yang menentukan jawabannya:

```java title="MasukViewModelTest.java"
--8<-- "kabar-rt-akun-java/app/src/test/java/id/belajarandroid/kabarrt/MasukViewModelTest.java:51:59"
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

Setelah aplikasinya siap dipakai orang lain:

1. Di Firebase Console, buka **Security**, lalu **Authentication**, dan klik **Get started**.
2. Di tab **Sign-in method**, pilih **Email/Password**, nyalakan **Enable**, lalu **Save**.

    ![Sakelar Email/Password menyala dan tombol Save](../../assets/images/api-firebase/auth-email.png)

3. Ubah `emulatorFirebase` menjadi `false`, atau jalankan versi rilis.

!!! success "Yang sudah kami uji"
    Semua langkah di atas dijalankan di emulator Android dengan emulator Firebase, dan versi rilisnya terbuka tanpa masalah. Di server asli, kami sudah mencoba **masuk** dengan akun yang ada, memakai versi rilis dari proyek lanjutannya di 10.7.3. Mendaftar akun baru dari proyek Java ini belum kami coba di sana; [versi Kotlin-nya](../../api-firebase/authentication.md) sudah.

## Kalau ada masalah

??? question "Selalu tidak bisa terhubung"
    Periksa berurutan: emulator Firebase masih berjalan, `adb reverse` sudah dijalankan sejak emulator Android menyala, dan kedua file di `app/src/debug` sudah dibuat.

??? question "Port 9099 atau 4000 sudah dipakai"
    Emulator Firebase yang lama masih berjalan di terminal lain. Hentikan dengan `Ctrl` + `C`.

??? question "Muncul peringatan Multiple projectIds are not recommended"
    Aplikasi memakai ID dari `google-services.json`, sedangkan emulatornya `demo-kabar-rt`. Untuk latihan ini, abaikan saja.

??? question "This operation is not allowed di server asli"
    **Email/Password** belum dinyalakan di Firebase Console.

## Latihan

1. Mengapa pesan reset berbunyi "Kalau email itu terdaftar", bukan "Email terkirim"?
2. Bagaimana membantu pengguna yang akunnya terlanjur jadi tanpa nama?

??? success "Jawaban nomor 1"
    Alasannya sama dengan pesan kata sandi salah. Aplikasi tidak membocorkan apakah sebuah email terdaftar.

??? success "Jawaban nomor 2"
    Di `MainActivity`, periksa apakah `pengguna.nama()` kosong. Kalau ya, tampilkan dialog yang meminta nama, lalu panggil `simpanNama` lagi lewat fungsi baru di repository, misalnya `ubahNama(String nama, Selesai selesai)`.

## Ringkasan

- Emulator Firebase meniru server di komputermu, sehingga bebas dipakai mencoba.
- `onSuccessTask` menyambung beberapa pekerjaan yang harus berurutan.
- `addAuthStateListener` memberi tahu saat ada yang masuk atau keluar.
- Pesan kesalahan tidak boleh membocorkan apakah sebuah email terdaftar.

Berikutnya, warga mulai menulis kabar di [Realtime Database](realtime-database.md).

## Kode lengkap

??? example "Selesai.java"
    ```java title="Selesai.java"
    --8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/Selesai.java"
    ```

??? example "Pengguna.java"
    ```java title="Pengguna.java"
    --8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/Pengguna.java"
    ```

??? example "AkunRepository.java"
    ```java title="AkunRepository.java"
    --8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/AkunRepository.java"
    ```

??? example "FirebaseAkunRepository.java"
    ```java title="FirebaseAkunRepository.java"
    --8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/FirebaseAkunRepository.java"
    ```

??? example "PesanAkun.java"
    ```java title="PesanAkun.java"
    --8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/PesanAkun.java"
    ```

??? example "KesalahanIsian.java"
    ```java title="KesalahanIsian.java"
    --8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/KesalahanIsian.java"
    ```

??? example "MasukViewModel.java"
    ```java title="MasukViewModel.java"
    --8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/MasukViewModel.java"
    ```

??? example "MasukActivity.java"
    ```java title="MasukActivity.java"
    --8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/MasukActivity.java"
    ```

??? example "Layanan.java"
    ```java title="Layanan.java"
    --8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/Layanan.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kabar-rt-akun-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java"
    ```

??? example "AkunRepositoryPalsu.java"
    ```java title="AkunRepositoryPalsu.java"
    --8<-- "kabar-rt-akun-java/app/src/test/java/id/belajarandroid/kabarrt/AkunRepositoryPalsu.java"
    ```

??? example "MasukViewModelTest.java"
    ```java title="MasukViewModelTest.java"
    --8<-- "kabar-rt-akun-java/app/src/test/java/id/belajarandroid/kabarrt/MasukViewModelTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kabar-rt-akun-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/activity_masuk.xml"
    ```xml title="layout/activity_masuk.xml"
    --8<-- "kabar-rt-akun-java/app/src/main/res/layout/activity_masuk.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kabar-rt-akun-java/app/src/main/res/values/strings.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kabar-rt-akun-java/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "kabar-rt-akun-java/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kabar-rt-akun-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kabar-rt-akun-java/gradle/libs.versions.toml"
    ```

??? example "gradle.properties"
    ```properties title="gradle.properties"
    --8<-- "kabar-rt-akun-java/gradle.properties"
    ```

??? example "app/src/debug/AndroidManifest.xml"
    ```xml title="app/src/debug/AndroidManifest.xml"
    --8<-- "kabar-rt-akun-java/app/src/debug/AndroidManifest.xml"
    ```

??? example "app/src/debug/res/xml/izin_emulator.xml"
    ```xml title="app/src/debug/res/xml/izin_emulator.xml"
    --8<-- "kabar-rt-akun-java/app/src/debug/res/xml/izin_emulator.xml"
    ```

??? example "firebase.json"
    ```json title="firebase.json"
    --8<-- "kabar-rt-akun-java/firebase.json"
    ```

Kode lengkap juga ada di folder [`android/kabar-rt-akun-java`](https://github.com/topekox/materi-android/tree/main/android/kabar-rt-akun-java).


## Referensi

- [Masuk dengan email dan kata sandi](https://firebase.google.com/docs/auth/android/password-auth)
- [Mengelola pengguna](https://firebase.google.com/docs/auth/android/manage-users)
- [Menyambungkan aplikasi ke emulator Authentication](https://firebase.google.com/docs/emulator-suite/connect_auth)
- [Memasang Local Emulator Suite](https://firebase.google.com/docs/emulator-suite/install_and_configure)
