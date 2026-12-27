# Authentication: Daftar dan Masuk

Buku Tamu sudah tersambung ke Firebase, tetapi belum tahu siapa yang memakainya. Siapa yang menulis pesan? Siapa yang boleh menghapusnya? Di artikel ini, kita tambahkan layar **daftar** dan **masuk** dengan **Firebase Authentication**.

Yang akan kamu pelajari:

- apa itu autentikasi, dan akun siapa yang dibuat
- menyalakan masuk dengan email dan kata sandi di Firebase Console
- mendaftar, masuk, keluar, dan mengatur ulang kata sandi
- membuat pengguna tetap masuk setelah aplikasi ditutup
- mengubah kesalahan Firebase menjadi pesan yang mudah dipahami
- menjaga kata sandi tetap aman

!!! info "Sebelum mulai"
    Selesaikan dulu [Mengenal Firebase](mengenal-firebase.md), karena kita melanjutkan proyek Buku Tamu dan proyek Firebase yang sama. Tidak perlu membuat yang baru.

## Hasil akhir

=== "Masuk"

    ![Layar Masuk ke Buku Tamu dengan kolom email dan kata sandi](../assets/images/api-firebase/akun-masuk.png){ width="270" }

=== "Daftar"

    ![Layar Daftar dengan nama Ani, email, dan kata sandi yang disamarkan](../assets/images/api-firebase/akun-daftar.png){ width="270" }

=== "Sudah masuk"

    ![Layar Buku Tamu bertuliskan Halo, Ani! dan tombol Keluar](../assets/images/api-firebase/akun-beranda.png){ width="270" }

=== "Kata sandi salah"

    ![Pesan Email atau kata sandi salah di bawah kolom](../assets/images/api-firebase/akun-salah.png){ width="270" }

## Apa itu autentikasi?

Bayangkan hotel. Di meja resepsionis, kamu menunjukkan KTP, lalu menerima kartu kamar. Setelah itu kamu cukup memakai kartunya, tidak perlu menunjukkan KTP di setiap pintu.

| Di hotel | Di aplikasi | Istilahnya |
|---|---|---|
| Menunjukkan KTP | Mengisi email dan kata sandi | **Autentikasi**: membuktikan siapa kamu |
| Kartu kamar | Tanda masuk yang disimpan di HP | **Token** |
| Kartu hanya membuka kamarmu | Hanya boleh menghapus pesan sendiri | **Otorisasi**: apa yang boleh kamu lakukan |

Artikel ini membahas autentikasi. Otorisasi kita atur dengan Security Rules di artikel Realtime Database.

### Akun siapa yang dibuat?

Ada dua macam akun yang mudah tertukar:

| | Akun Google-mu | Akun pengguna Buku Tamu |
|---|---|---|
| Pemiliknya | Kamu, pembuat aplikasi | Orang yang memakai aplikasimu |
| Dipakai untuk | Membuka Firebase Console | Masuk ke Buku Tamu |
| Jumlahnya | Satu | Sebanyak penggunanya |

Kamu **tidak** perlu membuat akun Google baru. Pengguna juga tidak harus punya akun Google: akun mereka hanya berlaku di aplikasimu.

### Mengapa tidak membuat sendiri?

Menyimpan kata sandi dengan aman itu sulit. Kesalahan kecil bisa membocorkan kata sandi semua pengguna, dan banyak orang memakai kata sandi yang sama di tempat lain. Firebase mengurus penyimpanan, token, dan email reset. Aplikasimu tidak pernah menyimpan kata sandinya.

```mermaid
sequenceDiagram
    participant P as Ani
    participant A as Buku Tamu
    participant F as Firebase
    P->>A: Email dan kata sandi
    A->>F: signInWithEmailAndPassword
    F-->>A: Token dan data pengguna
    A-->>P: Halo, Ani!
    Note over A: Token disimpan di HP, kata sandi tidak
```

## 1. Menyalakan Authentication

1. Buka [Firebase Console](https://console.firebase.google.com/), lalu pilih proyekmu.
2. Di menu kiri, buka **Security**, lalu klik **Authentication**.

    ![Menu Security terbuka dengan pilihan Authentication](../assets/images/api-firebase/auth-menu.png)

3. Klik **Get started**.

    ![Halaman Authentication dengan tombol Get started](../assets/images/api-firebase/auth-mulai.png)

4. Di tab **Sign-in method**, pilih **Email/Password**.

    ![Daftar cara masuk, termasuk Email/Password](../assets/images/api-firebase/auth-metode.png)

5. Nyalakan sakelar **Enable** yang pertama, lalu klik **Save**. Biarkan **Email link** tetap mati.

    ![Sakelar Email/Password menyala dan tombol Save](../assets/images/api-firebase/auth-email.png)

6. Pastikan statusnya **Enabled**.

    ![Email/Password dengan status Enabled](../assets/images/api-firebase/auth-aktif.png)

??? question "Mengapa bukan masuk dengan Google?"
    Bisa, dan banyak aplikasi menyediakannya. Namun, penyiapannya lebih panjang. Email dan kata sandi memperlihatkan semua langkahnya dengan jelas, jadi cocok untuk belajar.

## 2. Menambahkan library

Di proyek sebelumnya kita memakai `firebase-installations` untuk menguji sambungan. Ganti dengan `firebase-auth`:

```toml title="gradle/libs.versions.toml"
[versions]
firebaseBom = "34.19.0"

[libraries]
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }
```

```kotlin title="app/build.gradle.kts"
dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
}
```

Klik **Sync Now**.

!!! warning "Jangan memakai BoM 35 dulu"
    `firebase-auth` di BoM 35 dibuat dengan Kotlin 2.4, sedangkan proyek kita memakai Kotlin 2.2.10. Build-nya gagal dengan pesan `Module was compiled with an incompatible version of Kotlin`. BoM `34.19.0` cocok untuk versi Kotlin kita.

Hapus `KoneksiFirebase.kt`, `KoneksiViewModel.kt`, `LayarKoneksi.kt`, dan `KoneksiViewModelTest.kt`. Tugasnya sudah selesai. Tambahkan juga dua ikon mata lewat **New > Vector Asset**: `ic_lihat` dan `ic_sembunyi`.

Setelah semua file di artikel ini dibuat, susunannya seperti ini:

![Panel Android berisi tujuh file Kotlin Buku Tamu](../assets/images/api-firebase/studio-buku-tamu-akun-file.png)

## 3. Repository akun

Seperti di [Repository dan ViewModel](../data-lokal/repository-dan-viewmodel.md), layar tidak berbicara langsung dengan Firebase. Kita mulai dari daftar kemampuannya:

```kotlin title="AkunRepository.kt"
--8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/AkunRepository.kt:13:23"
```

`Pengguna` adalah kelas kita sendiri. Dengan begitu, hanya satu file yang mengenal `FirebaseUser`.

Lalu isinya:

```kotlin title="AkunRepository.kt"
--8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/AkunRepository.kt:25:56"
```

| Fungsi Firebase | Tugasnya |
|---|---|
| `createUserWithEmailAndPassword` | Membuat akun, sekaligus langsung masuk |
| `updateProfile` | Menyimpan nama |
| `signInWithEmailAndPassword` | Masuk |
| `sendPasswordResetEmail` | Mengirim email untuk mengganti kata sandi |
| `signOut` | Keluar |
| `currentUser` | Pengguna yang sedang masuk, atau `null` |

### Siapa yang sedang masuk?

`addAuthStateListener` mendaftarkan **listener**, yaitu kode yang dipanggil setiap kali ada yang masuk atau keluar. Hasilnya kita simpan ke `StateFlow`, supaya layar ikut berubah sendiri.

Satu hal yang mudah terlewat: mengganti nama **tidak** memanggil listener itu. Tanpa baris terakhir di `daftar`, Ani akan disapa "Halo!" tanpa nama sampai aplikasinya dibuka ulang.

??? question "Mengapa nama disimpan terpisah?"
    Pendaftaran dengan email hanya menerima email dan kata sandi. Nama adalah data tambahan, jadi dikirim sesudahnya. Kalau internet putus di antara keduanya, akunnya tetap jadi, hanya tanpa nama. Karena itu `LayarBeranda` tetap siap menampilkan "Halo!".

### Satu repository untuk seluruh aplikasi

```kotlin title="AplikasiBukuTamu.kt"
--8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt:5:8"
```

Daftarkan kelas ini di `AndroidManifest.xml`. Kalau lupa, aplikasinya langsung tertutup saat dibuka:

```xml title="AndroidManifest.xml"
<application
    android:name=".AplikasiBukuTamu"
```

## 4. Pesan kesalahan

Kesalahan dari Firebase ditulis dalam bahasa Inggris untuk pembuat aplikasi. Kita terjemahkan menjadi petunjuk untuk pengguna:

```kotlin title="KesalahanAkun.kt"
--8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/KesalahanAkun.kt:11:20"
```

`when` memeriksa dari atas ke bawah. `WeakPassword` adalah turunan dari `InvalidCredentials`, jadi harus ditulis lebih dulu. Kalau dibalik, kata sandi yang lemah akan dilaporkan sebagai "Email atau kata sandi salah."

### Mengapa pesannya tidak lebih jelas?

Mengapa bukan "Email ini tidak terdaftar"? Karena orang jahat bisa mencoba ribuan email untuk mencari tahu siapa saja yang punya akun. Perlindungan ini disebut **email enumeration protection**, dan aktif secara bawaan di proyek Firebase baru. Firebase sendiri tidak memberi tahu mana yang salah.

Layar **Lupa kata sandi** mengikuti aturan yang sama: "Kalau email itu terdaftar, petunjuknya sudah dikirim."

??? question "Bukankah layar Daftar tetap memberi tahu?"
    Benar. Saat mendaftar dengan email yang sudah dipakai, Firebase menjawab bahwa email itu sudah terdaftar. Pengguna memang perlu tahu supaya bisa masuk. Jadi, perlindungannya mengurangi risiko, bukan menghilangkannya.

## 5. ViewModel

### Isian dan pemeriksaannya

```kotlin title="AkunViewModel.kt"
--8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/AkunViewModel.kt:16:49"
```

Isian diperiksa di HP lebih dulu, supaya kesalahan ketik langsung ketahuan tanpa menunggu server.

- Panjang kata sandi hanya diperiksa saat **mendaftar**. Saat masuk, biarkan Firebase yang menilai, karena aturannya mungkin dulu berbeda.
- Batas bawaan Firebase adalah 6 karakter. Kita meminta 8 supaya lebih aman.
- `sudahDikirim` menahan tulisan merah sampai tombolnya ditekan. Pengguna tidak dimarahi sebelum sempat mengetik.

![Tiga kolom merah dengan petunjuk Isi namamu, Tulis email yang lengkap, dan Isi kata sandi](../assets/images/api-firebase/akun-periksa.png){ width="270" }

!!! note "Pemeriksaan di HP bukan pengaman"
    Pemeriksaan ini hanya untuk kenyamanan. Untuk mewajibkan 8 karakter di server juga, atur **Password policy** di Authentication, tab **Settings**. Kami tidak mengubahnya di proyek contoh.

### Mengirim

```kotlin title="AkunViewModel.kt"
--8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/AkunViewModel.kt:66:111"
```

Setiap permintaan melewati `jalankan`, sehingga tiga hal ini tidak perlu ditulis berulang:

1. Kalau masih ada proses yang berjalan, ketukan berikutnya diabaikan. Akunnya tidak dibuat dua kali.
2. Kalau gagal, isian dipertahankan, jadi pengguna tidak mengetik ulang.
3. Kalau berhasil, `KeadaanAkun()` mengosongkan semuanya, termasuk kata sandi.

!!! danger "Perlakukan kata sandi dengan hati-hati"
    - Jangan menyimpannya di DataStore, Room, atau file.
    - Jangan mencatatnya di Logcat. Kode di atas hanya mencatat kesalahannya.
    - Jangan menyimpannya dengan `rememberSaveable` atau `SavedStateHandle`, karena isinya ikut disimpan sistem.

    Akibatnya, isian hilang kalau sistem menutup aplikasi di latar belakang. Itu pilihan yang wajar untuk layar masuk. Saat HP diputar, isiannya tetap ada karena ViewModel bertahan.

## 6. Layar

Mendaftar dan masuk hampir sama, jadi keduanya memakai satu layar. Bedanya hanya kolom nama, tulisan, dan tombol lupa kata sandi. Kolom kata sandinya paling menarik:

```kotlin title="LayarAkun.kt"
--8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/LayarAkun.kt:157:196"
```

| Bagian | Gunanya |
|---|---|
| `PasswordVisualTransformation` | Menampilkan titik. Isi aslinya tidak berubah |
| Ikon mata | Memperlihatkan kata sandi supaya mudah diperiksa |
| `contentDescription` | Dibacakan oleh pembaca layar |
| `KeyboardType.Password` | Meminta keyboard untuk kata sandi |
| `onDone` | Tombol centang di keyboard langsung mengirim |
| `contentType` | Memberi tahu pengelola kata sandi jenis kolomnya |

`contentType` membedakan `NewPassword` dan `Password`. Dengan begitu, pengelola kata sandi bisa **membuatkan** kata sandi saat mendaftar, dan **mengisikannya** saat masuk.

Preview memperlihatkan empat keadaan sekaligus. Keyboard di dalamnya hanya gambaran dari Android Studio:

![Mode Split dengan preview Masuk, Salah, Daftar, dan Proses](../assets/images/api-firebase/studio-buku-tamu-akun.png)

### Memilih layar

```kotlin title="MainActivity.kt"
--8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt:19:32"
```

Tidak ada perintah pindah layar. Kalau `pengguna` berisi `null`, yang tampil adalah layar akun. Kalau ada isinya, yang tampil adalah beranda.

```mermaid
flowchart LR
    A[Layar akun] -->|Daftar atau masuk berhasil| B[Beranda]
    B -->|Keluar| A
```

Karena tidak memakai navigasi, tombol kembali di beranda juga tidak bisa membawa pengguna ke layar masuk lagi.

## 7. Mencobanya

Pakai email contoh yang berakhiran `@example.com`. Alamat itu disediakan khusus untuk contoh, jadi tidak mengganggu siapa pun. Buat kata sandi baru, jangan memakai kata sandi akunmu yang lain.

1. Klik **Run**, lalu ketuk **Belum punya akun? Daftar**.
2. Ketuk **Daftar** tanpa mengisi apa pun. Tiga petunjuk merah muncul.
3. Isi nama, email, dan kata sandi, lalu ketuk **Daftar**. Kamu langsung disapa.
4. Tutup aplikasinya dari daftar aplikasi terakhir, lalu buka lagi. Kamu **tetap masuk**.
5. Ketuk **Keluar**, lalu masuk dengan kata sandi yang salah.
6. Matikan internet, lalu coba masuk. Pesannya berbeda.

Sekarang buka Firebase Console, bagian **Authentication**, tab **Users**. Akunnya ada di sana:

![Tab Users berisi satu akun dengan tanggal dan User UID](../assets/images/api-firebase/auth-pengguna.png)

**User UID** adalah tanda pengenal pengguna yang tidak pernah berubah. Di artikel berikutnya, UID inilah yang kita simpan bersama pesan, bukan emailnya. Kata sandi tidak ditampilkan, bahkan kepada kamu sebagai pemilik proyek.

### Lupa kata sandi

Isi email, lalu ketuk **Lupa kata sandi**:

![Pesan Kalau email itu terdaftar, petunjuknya sudah dikirim](../assets/images/api-firebase/akun-lupa.png){ width="270" }

Firebase mengirim email berisi tautan, dan pengguna membuat kata sandi baru di halaman web. Untuk melihat emailnya, daftarkan alamat milikmu sendiri. Periksa juga folder spam. Isi emailnya bisa diubah di tab **Templates**.

### Posisi mendatar

Layarnya bisa digulir, jadi semua tombol tetap bisa dijangkau:

![Layar Daftar dalam posisi mendatar](../assets/images/api-firebase/akun-datar.png){ width="572" }

!!! success "Yang sudah kami uji"
    Semua langkah di atas dijalankan di emulator dengan Firebase sungguhan, termasuk versi rilisnya. Yang belum diuji: sampainya email reset, karena `example.com` tidak punya kotak masuk.

## 8. Menguji

Test tidak boleh membuat akun sungguhan. `RepositoryPalsu` mencatat apa yang diminta, tanpa menghubungi Firebase:

```kotlin title="AkunViewModelTest.kt"
--8<-- "buku-tamu-akun/app/src/test/java/id/belajarandroid/bukutamu/AkunViewModelTest.kt:14:41"
```

Contohnya, test ini memastikan ketukan berulang hanya mengirim satu permintaan:

```kotlin title="AkunViewModelTest.kt"
--8<-- "buku-tamu-akun/app/src/test/java/id/belajarandroid/bukutamu/AkunViewModelTest.kt:91:98"
```

Jalankan dengan `./gradlew test`. Ada tujuh test, termasuk satu yang memeriksa setiap pesan kesalahan.

## Masalah yang sering muncul

??? question "Module was compiled with an incompatible version of Kotlin"
    Versi BoM terlalu baru untuk Kotlin di proyekmu. Pakai `34.19.0`.

??? question "Pesannya selalu 'Terjadi kesalahan. Coba lagi.'"
    Buka Logcat dan cari `BukuTamu` untuk melihat kesalahan aslinya. Penyebab yang umum: Email/Password belum dinyalakan di konsol.

??? question "Aplikasi tertutup dengan ClassCastException"
    Logcat menyebutkan `android.app.Application cannot be cast to ... AplikasiBukuTamu`. Artinya, `android:name=".AplikasiBukuTamu"` belum ditambahkan di `<application>`.

??? question "Apakah emailnya harus asli?"
    Tidak. Firebase hanya memeriksa bentuknya. Untuk memastikan pemiliknya, kirim email verifikasi dengan `sendEmailVerification()`, lalu periksa `isEmailVerified`.

??? question "Bagaimana menghapus akun percobaan?"
    Di tab **Users**, arahkan kursor ke akunnya, klik ikon tiga titik, lalu pilih **Delete account**.

??? question "Aplikasi saya akan dirilis. Apa lagi yang dibutuhkan?"
    Google Play mewajibkan aplikasi yang bisa membuat akun untuk menyediakan cara menghapusnya. Kita bahas di bab Rilis.

## Latihan

1. Apa yang terjadi kalau `_pengguna.value = akun.jadiPengguna()` di `daftar` dihapus?
2. Tambahkan tulisan "Email belum diverifikasi" di beranda.
3. Mengapa saat masuk kita tidak memeriksa panjang kata sandi?

??? success "Jawaban nomor 1"
    Akunnya tetap jadi, tetapi sapaannya hanya "Halo!". Listener dipanggil saat akun dibuat, ketika namanya belum disimpan.

??? success "Jawaban nomor 2"
    Tambahkan `val terverifikasi: Boolean` di `Pengguna`, lalu isi di `jadiPengguna()`:

    ```kotlin
    terverifikasi = isEmailVerified,
    ```

    Tampilkan di `LayarBeranda` dengan `if (!pengguna.terverifikasi) Text(text = "Email belum diverifikasi")`. Lengkapi juga nilai itu di preview dan test.

??? success "Jawaban nomor 3"
    Pengguna mungkin mendaftar saat aturannya masih lebih pendek. Kalau diperiksa, mereka tidak bisa masuk walaupun kata sandinya benar.

## Ringkasan

- Autentikasi membuktikan siapa penggunanya. Otorisasi mengatur apa yang boleh ia lakukan.
- Akun pengguna aplikasimu berbeda dengan akun Google yang kamu pakai di Firebase Console.
- Cara masuk harus dinyalakan dulu di tab **Sign-in method**.
- `AuthStateListener` memberi tahu saat ada yang masuk atau keluar, dan layar mengikutinya.
- Firebase menyimpan token, jadi pengguna tetap masuk setelah aplikasi ditutup.
- Kata sandi tidak disimpan dan tidak dicatat.

Sekarang Buku Tamu mengenal penggunanya. Berikutnya, mereka bisa menulis pesan yang langsung muncul di semua HP dengan [Realtime Database](realtime-database.md).

## Kode lengkap

Klik nama file untuk melihat isinya. File tema sama dengan bawaan template, dan `google-services.json` harus dari proyekmu sendiri.

??? example "AkunRepository.kt"
    ```kotlin title="AkunRepository.kt"
    --8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/AkunRepository.kt"
    ```

??? example "KesalahanAkun.kt"
    ```kotlin title="KesalahanAkun.kt"
    --8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/KesalahanAkun.kt"
    ```

??? example "AkunViewModel.kt"
    ```kotlin title="AkunViewModel.kt"
    --8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/AkunViewModel.kt"
    ```

??? example "AplikasiBukuTamu.kt"
    ```kotlin title="AplikasiBukuTamu.kt"
    --8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/AplikasiBukuTamu.kt"
    ```

??? example "LayarAkun.kt"
    ```kotlin title="LayarAkun.kt"
    --8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/LayarAkun.kt"
    ```

??? example "LayarBeranda.kt"
    ```kotlin title="LayarBeranda.kt"
    --8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/LayarBeranda.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "buku-tamu-akun/app/src/main/java/id/belajarandroid/bukutamu/MainActivity.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "buku-tamu-akun/app/src/main/AndroidManifest.xml"
    ```

??? example "res/drawable/ic_lihat.xml"
    ```xml title="res/drawable/ic_lihat.xml"
    --8<-- "buku-tamu-akun/app/src/main/res/drawable/ic_lihat.xml"
    ```

??? example "res/drawable/ic_sembunyi.xml"
    ```xml title="res/drawable/ic_sembunyi.xml"
    --8<-- "buku-tamu-akun/app/src/main/res/drawable/ic_sembunyi.xml"
    ```

??? example "AturanMain.kt"
    ```kotlin title="AturanMain.kt"
    --8<-- "buku-tamu-akun/app/src/test/java/id/belajarandroid/bukutamu/AturanMain.kt"
    ```

??? example "KesalahanAkunTest.kt"
    ```kotlin title="KesalahanAkunTest.kt"
    --8<-- "buku-tamu-akun/app/src/test/java/id/belajarandroid/bukutamu/KesalahanAkunTest.kt"
    ```

??? example "AkunViewModelTest.kt"
    ```kotlin title="AkunViewModelTest.kt"
    --8<-- "buku-tamu-akun/app/src/test/java/id/belajarandroid/bukutamu/AkunViewModelTest.kt"
    ```

??? example "build.gradle.kts (paling luar)"
    ```kotlin title="build.gradle.kts (paling luar)"
    --8<-- "buku-tamu-akun/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "buku-tamu-akun/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "buku-tamu-akun/gradle/libs.versions.toml"
    ```

## Referensi

- [Memulai Firebase Authentication di Android](https://firebase.google.com/docs/auth/android/start)
- [Masuk dengan email dan kata sandi](https://firebase.google.com/docs/auth/android/password-auth)
- [Mengelola pengguna](https://firebase.google.com/docs/auth/android/manage-users)
- [Batas pemakaian Authentication](https://firebase.google.com/docs/auth/limits)
- [Email enumeration protection](https://cloud.google.com/identity-platform/docs/admin/email-enumeration-protection)
