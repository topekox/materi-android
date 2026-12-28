# Menghubungkan aplikasi ke Firebase

Di 10.6, server latihannya kita jalankan sendiri. Aplikasi yang dipakai banyak orang membutuhkan server yang menyala terus, lengkap dengan akun, database, dan tempat menyimpan foto. **Firebase** menyediakan semua itu.

Di sub-bab ini kita membuat **Kabar RT**, papan kabar untuk warga satu lingkungan. Langkah pertamanya: memastikan aplikasinya tersambung.

=== "Awal"

    ![Kartu berisi nama proyek Firebase dan tulisan Belum diperiksa](../../assets/images/java/kabar-sambung.png){ width="270" }

=== "Terhubung"

    ![Kartu dengan tulisan Terhubung ke Firebase](../../assets/images/java/kabar-terhubung.png){ width="270" }

=== "Tanpa internet"

    ![Kartu dengan tulisan Tidak bisa terhubung. Periksa internet](../../assets/images/java/kabar-gagal.png){ width="270" }

**Yang akan kamu pelajari:**

- apa saja yang disediakan Firebase, dan mana yang gratis
- membuat proyek Firebase dan mendaftarkan aplikasi
- memasang library Firebase di proyek Java
- menunggu hasil dari server dengan `Task`

## Apa itu Firebase?

Firebase adalah layanan milik Google yang menggantikan server buatan sendiri. Kamu tidak menulis kode server; aplikasi langsung memakai layanannya lewat library.

| Layanan | Kegunaannya di Kabar RT | Artikel |
|---|---|---|
| **Authentication** | Warga mendaftar dan masuk | 10.7.2 |
| **Realtime Database** | Kabar langsung muncul di semua HP | 10.7.3 |
| **Cloud Storage** | Foto di dalam kabar | 10.7.4 |
| **Cloud Messaging** | Pengumuman dari pengurus | 10.7.5 |

### Apakah gratis?

Ada dua paket. **Spark** gratis dan tidak meminta data pembayaran. **Blaze** dibayar sesuai pemakaian. Proyek baru selalu memakai Spark.

Dari tabel di atas, hanya **Cloud Storage** yang membutuhkan Blaze (diperiksa Desember 2026). Kamu tidak perlu mendaftarkan kartu untuk sub-bab ini: di 10.7.4 kita memakai Firebase tiruan yang berjalan di komputermu.

## 1. Membuat proyek Firebase

!!! tip "Sudah punya proyek Firebase?"
    Kalau kamu pernah mengikuti Bab 6, pakai proyek yang sama. Lewati ke [langkah 2](#2-mendaftarkan-aplikasi).

1. Buka [console.firebase.google.com](https://console.firebase.google.com/) dan masuk dengan akun Google-mu.
2. Klik **Get started by setting up a Firebase project**, atau **Create a new Firebase project** kalau sudah pernah punya proyek.
3. Isi namanya, baca syaratnya, lalu klik **Continue**.

    ![Formulir nama proyek Firebase dengan ID proyek di bawahnya](../../assets/images/api-firebase/firebase-nama.png)

4. Matikan Gemini dan Google Analytics, karena tidak kita pakai. Klik **Create project**.

Tulisan kecil di bawah nama adalah **ID proyek**. ID ini tidak bisa diganti setelah proyeknya dibuat, dan milikmu pasti berbeda dengan yang ada di gambar.

## 2. Mendaftarkan aplikasi

Satu proyek Firebase bisa berisi beberapa aplikasi. Di halaman utama proyek, klik **Add app**, lalu pilih ikon Android. Isi formulirnya:

| Kolom | Isi |
|---|---|
| Android package name | `id.belajarandroid.kabarrt` |
| App nickname | Kabar RT |
| Debug signing certificate | Kosongkan |

**Package name** harus persis sama dengan `applicationId` di Gradle. Klik **Register app**, lalu unduh **google-services.json**:

![Tombol unduh google-services.json dan letaknya di folder app](../../assets/images/api-firebase/firebase-unduh.png)

Gambar ini diambil saat mendaftarkan Buku Tamu dari Bab 6, jadi nama aplikasinya berbeda.

Lewati langkah berikutnya di konsol; pemasangan library kita kerjakan di bawah.

??? question "Apakah google-services.json rahasia?"
    Tidak. File ini berisi alamat dan nomor pengenal proyek, dan ikut terbawa di dalam aplikasimu. Yang menjaga data adalah **Security Rules**, yang kita bahas di 10.7.3.

    Di repo blog ini file itu sengaja tidak disertakan, supaya kamu memakai proyekmu sendiri. Yang benar-benar rahasia adalah **service account key**; jangan pernah menaruhnya di aplikasi atau GitHub.

## 3. Menyiapkan proyek Android

Buat proyek **Empty Views Activity** bernama `Kabar RT` dengan package `id.belajarandroid.kabarrt`. Aktifkan View Binding, dan pakai Java 17, seperti di sub-bab sebelumnya.

Pindahkan `google-services.json` ke folder **`app`**, sejajar dengan `build.gradle.kts` milik modul. Namanya harus tepat; kalau terunduh sebagai `google-services (1).json`, ganti namanya.

![Panel Android berisi file Java dan google-services.json di dalam app](../../assets/images/java/studio-kabar-rt-java-file.png)

### Memasang library

```toml title="gradle/libs.versions.toml"
[versions]
firebaseBom = "34.19.0"
googleServices = "4.6.0"

[libraries]
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-installations = { group = "com.google.firebase", name = "firebase-installations" }

[plugins]
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```

```kotlin title="build.gradle.kts (paling luar)"
plugins {
    alias(libs.plugins.google.services) apply false
}
```

```kotlin title="app/build.gradle.kts"
plugins {
    alias(libs.plugins.google.services)
}

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.installations)
}
```

| Bagian | Tugasnya |
|---|---|
| Plugin `google-services` | Membaca `google-services.json` saat build |
| `firebase-bom` | Menentukan versi semua library Firebase supaya cocok satu sama lain. Karena itu, library lainnya ditulis tanpa versi |
| `firebase-installations` | Memberi tanda pengenal untuk setiap pemasangan aplikasi. Di sini dipakai untuk menguji sambungan |

ViewModel dan LiveData dipasang seperti di [ViewModel dan LiveData](../arsitektur/viewmodel-dan-livedata.md). Tambahkan juga izin `INTERNET` di manifest, lalu klik **Sync Now**.

## 4. Menghubungi Firebase

```java title="KoneksiFirebase.java"
--8<-- "kabar-rt-java/app/src/main/java/id/belajarandroid/kabarrt/KoneksiFirebase.java:11:14"
```

```java title="KoneksiFirebase.java"
--8<-- "kabar-rt-java/app/src/main/java/id/belajarandroid/kabarrt/KoneksiFirebase.java:16:21"
```

Kedua fungsi itu menguji hal yang berbeda. `idProyek` hanya membaca pengaturan di HP, jadi berhasil walaupun internet mati. `periksa` benar-benar menghubungi server; `true` berarti meminta jawaban baru, bukan yang tersimpan.

`FirebaseApp.getInstance()` langsung bisa dipakai, karena Firebase menyiapkan dirinya sendiri saat aplikasi dibuka.

### Mengenal Task

Jawaban server butuh waktu. Karena itu fungsi Firebase tidak mengembalikan hasilnya, melainkan sebuah **`Task`**: pekerjaan yang sedang berjalan. Kita menitipkan kode yang dipanggil setelah selesai:

| Method | Kapan dipanggil |
|---|---|
| `addOnSuccessListener` | Berhasil. Hasilnya diterima sebagai parameter |
| `addOnFailureListener` | Gagal. Exception-nya diterima sebagai parameter |
| `onSuccessTask` | Berhasil, lalu dilanjutkan dengan `Task` berikutnya |

Tanpa pengaturan lain, listener-nya berjalan di **main thread**. Jadi, kamu tidak membutuhkan `ExecutorService` maupun `Handler` seperti di 10.4.1.

### Menyederhanakan jawabannya

Sebagian besar pekerjaan kita hanya perlu satu kabar: berhasil atau gagal. Untuk itu ada satu interface kecil yang dipakai sampai akhir sub-bab:

```java title="Selesai.java"
--8<-- "kabar-rt-java/app/src/main/java/id/belajarandroid/kabarrt/Selesai.java:5:8"
```

Dengan interface ini, hanya class yang menghubungi Firebase yang mengenal `Task`. Class lain bisa diuji tanpa Firebase.

## 5. ViewModel dan layar

```java title="KoneksiViewModel.java"
--8<-- "kabar-rt-java/app/src/main/java/id/belajarandroid/kabarrt/KoneksiViewModel.java:13:20"
```

```java title="KoneksiViewModel.java"
--8<-- "kabar-rt-java/app/src/main/java/id/belajarandroid/kabarrt/KoneksiViewModel.java:31:42"
```

- `Consumer<Selesai>` adalah pemeriksanya. Di aplikasi isinya `KoneksiFirebase::periksa`, dan di test isinya jawaban buatan.
- Ketukan kedua diabaikan selama pemeriksaan masih berjalan.
- Rincian kesalahannya ditulis di Logcat, sedangkan pengguna cukup membaca pesan singkat.

Layarnya mengganti tulisan menurut keadaan:

```java title="MainActivity.java"
--8<-- "kabar-rt-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java:38:48"
```

![activity_main.xml proyek Kabar RT di mode Split](../../assets/images/java/studio-kabar-rt-java.png)

## 6. Mencobanya

1. Klik **Run**. Kartunya menampilkan ID proyek **milikmu**. Kalau ID-nya benar, `google-services.json` sudah terbaca.
2. Ketuk **Periksa koneksi**. Tulisannya menjadi "Terhubung ke Firebase".
3. Nyalakan mode pesawat, lalu ketuk lagi. Pesan kegagalannya muncul.

Test-nya memakai pemeriksa buatan, jadi tidak membutuhkan internet:

```java title="KoneksiViewModelTest.java"
--8<-- "kabar-rt-java/app/src/test/java/id/belajarandroid/kabarrt/KoneksiViewModelTest.java:35:44"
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

## Kalau ada masalah

??? question "File google-services.json is missing"
    Filenya belum ada di folder `app`, atau namanya berbeda. Kalau kamu mengunduh proyek contoh dari GitHub, pesan ini pasti muncul: daftarkan aplikasinya di proyek Firebase-mu, lalu taruh filenya.

??? question "No matching client found for package name"
    `applicationId` berbeda dengan yang didaftarkan. Daftarkan aplikasi baru dengan nama yang benar, lalu unduh ulang filenya.

??? question "Default FirebaseApp is not initialized in this process"
    Plugin `google-services` belum ditulis di `app/build.gradle.kts`. Menulisnya di file paling luar saja tidak cukup, karena di sana ada `apply false`.

## Latihan

1. Apa yang tampil di layar kalau aplikasinya dibuka dalam mode pesawat, sebelum tombolnya diketuk?
2. Mengapa `periksa` memakai `getToken(true)`, bukan `getToken(false)`?

??? success "Jawaban nomor 1"
    ID proyeknya tetap tampil, karena dibaca dari dalam aplikasi. Tulisan di bawahnya "Belum diperiksa".

??? success "Jawaban nomor 2"
    Dengan `false`, Firebase boleh memakai tanda pengenal yang masih tersimpan. Hasilnya bisa "Terhubung" padahal internet mati.

## Ringkasan

- Firebase menyediakan layanan server tanpa kode server.
- Package name yang didaftarkan harus sama persis dengan `applicationId`.
- BoM menentukan versi semua library Firebase.
- Fungsi Firebase mengembalikan `Task`, dan listener-nya berjalan di main thread.

Berikutnya, warga mendapat akun lewat [Authentication](authentication.md).

## Kode lengkap

??? example "Selesai.java"
    ```java title="Selesai.java"
    --8<-- "kabar-rt-java/app/src/main/java/id/belajarandroid/kabarrt/Selesai.java"
    ```

??? example "KoneksiFirebase.java"
    ```java title="KoneksiFirebase.java"
    --8<-- "kabar-rt-java/app/src/main/java/id/belajarandroid/kabarrt/KoneksiFirebase.java"
    ```

??? example "KoneksiViewModel.java"
    ```java title="KoneksiViewModel.java"
    --8<-- "kabar-rt-java/app/src/main/java/id/belajarandroid/kabarrt/KoneksiViewModel.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kabar-rt-java/app/src/main/java/id/belajarandroid/kabarrt/MainActivity.java"
    ```

??? example "KoneksiViewModelTest.java"
    ```java title="KoneksiViewModelTest.java"
    --8<-- "kabar-rt-java/app/src/test/java/id/belajarandroid/kabarrt/KoneksiViewModelTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kabar-rt-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kabar-rt-java/app/src/main/res/values/strings.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kabar-rt-java/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "kabar-rt-java/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kabar-rt-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kabar-rt-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/kabar-rt-java`](https://github.com/topekox/materi-android/tree/main/android/kabar-rt-java).


## Referensi

- [Menambahkan Firebase ke aplikasi Android](https://firebase.google.com/docs/android/setup)
- [Tasks API](https://developers.google.com/android/guides/tasks)
- [Firebase Installations](https://firebase.google.com/docs/projects/manage-installations)
- [Harga Firebase](https://firebase.google.com/pricing)
