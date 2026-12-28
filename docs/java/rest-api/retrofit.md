# Mengambil data dengan Retrofit

Sampai 10.5, semua data tinggal di HP. Di sub-bab ini, datanya tinggal di **server**, dan aplikasi memintanya lewat internet. Kita membuat **Kebun**, daftar tanaman dan jadwal siramnya, lalu menyempurnakannya sampai artikel 10.6.5.

=== "Server menyala"

    ![Daftar empat tanaman dari server](../../assets/images/java/kebun-daftar.png){ width="270" }

=== "Server mati"

    ![Pesan bahwa daftar tanaman tidak bisa dimuat](../../assets/images/java/kebun-gagal.png){ width="270" }

**Yang akan kamu pelajari:**

- menjalankan server latihan di komputer sendiri
- memasang Retrofit dan mengubah JSON menjadi objek Java
- mengambil data tanpa membekukan layar
- membedakan "server menjawab gagal" dan "server tidak menjawab"

## Istilah yang dipakai

| Istilah | Artinya |
|---|---|
| **REST API** | Kumpulan alamat di server yang bisa diminta atau dikirimi data |
| **Endpoint** | Satu alamat, misalnya `/tanaman` |
| **GET** | Meminta data tanpa mengubah apa pun |
| **Kode status** | Hasil permintaan: `200` berhasil, `404` tidak ditemukan, `500` server bermasalah |
| **JSON** | Teks berformat yang dipakai untuk mengirim data |

Kalau istilah ini masih asing, baca dulu [Mengenal REST API](../../api-firebase/mengenal-rest-api.md). Halaman itu berisi konsep dan gambar, tanpa kode Kotlin.

## Menyalakan server

Server latihannya **satu file Java** tanpa library. Tidak perlu akun atau API key.

1. Buat folder `kebun-server`, lalu simpan [`ServerKebun.java`](#kode-lengkap) di dalamnya.
2. Pastikan komputermu punya JDK 17 ke atas dengan `java -version`. JDK bawaan Android Studio juga bisa dipakai, lihat [Kalau ada masalah](#kalau-ada-masalah).
3. Dari folder itu, jalankan:

```bash
java ServerKebun.java
```

Biarkan terminalnya terbuka. Buka `http://127.0.0.1:8080/tanaman` di browser, dan kamu akan melihat JSON seperti ini:

```json
[{"id":1,"nama":"Lidah mertua","jarakSiram":14,"catatan":"Tahan di tempat teduh.","gambar":"gambar/1.png"}, ...]
```

`127.0.0.1` berarti "perangkat ini sendiri", jadi server ini tidak bisa dibuka dari luar komputermu.

### Menyambungkan HP ke komputer

Bagi HP, `127.0.0.1` adalah HP itu sendiri, bukan komputermu. `adb reverse` membuat terowongan dari HP ke komputer. Nyalakan emulator, atau sambungkan HP lewat kabel USB, lalu jalankan:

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

Ulangi perintah ini setiap kali emulator dinyalakan ulang atau kabelnya dicabut.

## Menyiapkan proyek

Buat proyek seperti di [Membuat project Java](../persiapan/membuat-project.md) dengan package `id.belajarandroid.kebun`, lalu nyalakan View Binding dan Java 17. Tambahkan library:

```toml title="gradle/libs.versions.toml"
[versions]
retrofit = "3.0.0"
okhttp = "4.12.0"

[libraries]
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
okhttp-mockwebserver = { group = "com.squareup.okhttp3", name = "mockwebserver", version.ref = "okhttp" }
```

```kotlin title="app/build.gradle.kts"
dependencies {
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    testImplementation(libs.okhttp.mockwebserver)
}
```

| Library | Tugasnya |
|---|---|
| **Retrofit** | Mengubah interface Java menjadi permintaan HTTP |
| **OkHttp** | Mengirim permintaannya. Ikut terpasang bersama Retrofit |
| **Gson** | Mengubah JSON menjadi objek Java, dan sebaliknya |
| **MockWebServer** | Server tiruan untuk unit test. Versinya disamakan dengan OkHttp yang dibawa Retrofit |

![Daftar file proyek di panel Android, dengan KebunApi.java terbuka](../../assets/images/java/studio-kebun-java-file.png)

### Izin internet

Tambahkan di manifest, di atas `<application>`:

```xml title="AndroidManifest.xml"
<uses-permission android:name="android.permission.INTERNET" />
```

Izin ini diberikan otomatis, tanpa dialog.

### Izin HTTP ke komputer sendiri

Server latihan memakai `http://`, bukan `https://`. Android menolak HTTP karena isinya bisa dibaca orang lain di jaringan. Kita beri pengecualian **hanya** untuk `127.0.0.1`:

```xml title="xml/izin_server.xml"
--8<-- "kebun-java/app/src/main/res/xml/izin_server.xml"
```

Hubungkan file itu di tag `<application>`:

```xml title="AndroidManifest.xml"
android:networkSecurityConfig="@xml/izin_server"
```

Jangan memakai `usesCleartextTraffic="true"`, karena itu mengizinkan HTTP ke semua alamat. Untuk server sungguhan, selalu pakai HTTPS.

## Bentuk data

```java title="Tanaman.java"
--8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/Tanaman.java:5:8"
```

- Gson mencocokkan nama di JSON dengan nama isi record. Kalau ejaannya beda, nilainya menjadi `null` atau `0`, tanpa pesan error.
- `gambar` ada di JSON tetapi tidak ada di record, jadi diabaikan.
- **`@Keep` jangan dilupakan.** Saat membuat versi rilis, R8 memendekkan nama kode. Tanpa `@Keep`, `nama` bisa berubah menjadi `a`, dan Gson tidak lagi menemukan pasangannya. Aplikasi ini crash di versi rilis sebelum `@Keep` dipasang, padahal versi debug-nya berjalan baik.

## Daftar permintaan

```java title="KebunApi.java"
--8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/KebunApi.java:8:13"
```

Kita hanya menulis interface. Isinya dibuat Retrofit saat aplikasi berjalan. `Call<List<Tanaman>>` adalah permintaan yang **siap dikirim**, tetapi belum dikirim.

## Penghubung ke server

```java title="KlienKebun.java"
--8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/KlienKebun.java:6:32"
```

- `baseUrl` wajib diakhiri `/`. Alamat lengkapnya menjadi `http://127.0.0.1:8080/` + `tanaman`.
- Objeknya dibuat sekali saja, supaya koneksinya dipakai ulang.

## Meminta data di ViewModel

```java title="KebunViewModel.java"
--8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java:44:68"
```

`enqueue` mengirim permintaan di thread latar belakang, lalu memanggil salah satu dari dua method ini **di main thread**:

| Method | Kapan dipanggil |
|---|---|
| `onResponse` | Server **menjawab**, termasuk dengan kode `404` atau `500` |
| `onFailure` | Tidak ada jawaban yang bisa dipakai: koneksi gagal, waktu habis, atau JSON rusak |

!!! warning "onResponse belum tentu berhasil"
    Kode `500` juga masuk ke `onResponse`, dan `body()` berisi `null`. Selalu periksa `isSuccessful()` lebih dulu.

`call == panggilan` memastikan kegagalan dari permintaan lama tidak mengganggu permintaan yang baru.

Permintaan pertama dikirim di constructor, jadi memutar layar tidak mengirim permintaan baru. Saat layar ditutup, permintaan yang belum selesai dibatalkan:

```java title="KebunViewModel.java"
--8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java:70:76"
```

## Menampilkan

```java title="MainActivity.java"
--8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/MainActivity.java:57:67"
```

RecyclerView dan Adapter-nya sama seperti di [RecyclerView](../tampilan/recyclerview.md).

![Layout utama di mode Split dengan preview daftar tanaman](../../assets/images/java/studio-kebun-java.png)

## Menguji tanpa server sungguhan

`MockWebServer` menyalakan server kecil di dalam test. Kita yang menentukan jawabannya:

```java title="KebunApiTest.java"
--8<-- "kebun-java/app/src/test/java/id/belajarandroid/kebun/KebunApiTest.java:33:42"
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

## Percobaan

1. Jalankan aplikasi. Empat tanaman muncul, dan terminal server mencatat `GET /tanaman -> 200`.
2. Putar layar. Daftarnya tetap ada, dan tidak ada catatan baru di terminal.
3. Ketik `lambat` di terminal server, lalu tekan Enter. Ketuk **Muat ulang**: garis memuat bergerak selama 4 detik. Ketik `normal` untuk mengembalikannya.
4. Hentikan server dengan ++ctrl+c++, lalu ketuk **Muat ulang**. Pesan gagal muncul.

## Kalau ada masalah

- **Daftar tidak bisa dimuat padahal server menyala:** jalankan `adb reverse` lagi.
- **`CLEARTEXT communication ... not permitted`:** `izin_server.xml` belum dihubungkan di manifest, atau alamatnya bukan `127.0.0.1`.
- **`Address already in use` saat menyalakan server:** port 8080 sedang dipakai. Tutup terminal server yang lama.
- **`java` tidak dikenal:** pakai JDK bawaan Android Studio.

    === "macOS"

        ```bash
        "/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin/java" ServerKebun.java
        ```

    === "Windows"

        ```powershell
        & "C:\Program Files\Android\Android Studio\jbr\bin\java.exe" ServerKebun.java
        ```

    === "Linux"

        ```bash
        ~/android-studio/jbr/bin/java ServerKebun.java
        ```

??? question "Kenapa permintaan pertama tidak dikirim di onCreate?"
    `onCreate` dipanggil lagi setiap kali layar diputar, jadi permintaannya ikut terkirim lagi. ViewModel bertahan saat layar diputar, sehingga hasilnya langsung tersedia.

## Latihan

1. Tampilkan jumlah tanaman di subtitle toolbar, misalnya "4 tanaman".
2. Tambahkan `@GET("tanaman/{id}")` untuk mengambil satu tanaman.

??? success "Petunjuk"
    1. Panggil `binding.bilahAtas.setSubtitle(...)` di `tampilkan()` saat `daftar` tidak `null`.
    2. `Call<Tanaman> satu(@Path("id") long id);` Nilai `id` mengisi bagian `{id}` di alamat.

## Ringkasan

- Retrofit mengubah interface menjadi permintaan HTTP, dan Gson mengubah JSON menjadi objek.
- `enqueue` bekerja di latar belakang dan melapor di main thread.
- Periksa `isSuccessful()`, karena kode `500` juga termasuk jawaban.
- Class yang menjadi JSON membutuhkan `@Keep` di versi rilis.

Selanjutnya: [Mengirim, mengubah, dan menghapus data](mengirim-data.md).

## Kode lengkap

??? example "ServerKebun.java"
    ```java title="ServerKebun.java"
    --8<-- "kebun-server/ServerKebun.java"
    ```

??? example "Tanaman.java"
    ```java title="Tanaman.java"
    --8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/Tanaman.java"
    ```

??? example "KebunApi.java"
    ```java title="KebunApi.java"
    --8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/KebunApi.java"
    ```

??? example "KlienKebun.java"
    ```java title="KlienKebun.java"
    --8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/KlienKebun.java"
    ```

??? example "KebunViewModel.java"
    ```java title="KebunViewModel.java"
    --8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/KebunViewModel.java"
    ```

??? example "TanamanAdapter.java"
    ```java title="TanamanAdapter.java"
    --8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/TanamanAdapter.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kebun-java/app/src/main/java/id/belajarandroid/kebun/MainActivity.java"
    ```

??? example "KebunApiTest.java"
    ```java title="KebunApiTest.java"
    --8<-- "kebun-java/app/src/test/java/id/belajarandroid/kebun/KebunApiTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kebun-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/baris_tanaman.xml"
    ```xml title="layout/baris_tanaman.xml"
    --8<-- "kebun-java/app/src/main/res/layout/baris_tanaman.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "kebun-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kebun-java/app/src/main/res/values/strings.xml"
    ```

??? example "xml/izin_server.xml"
    ```xml title="xml/izin_server.xml"
    --8<-- "kebun-java/app/src/main/res/xml/izin_server.xml"
    ```

??? example "drawable/ic_muat.xml"
    ```xml title="drawable/ic_muat.xml"
    --8<-- "kebun-java/app/src/main/res/drawable/ic_muat.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kebun-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kebun-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kebun-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/kebun-java`](https://github.com/topekox/materi-android/tree/main/android/kebun-java).

## Referensi

- [Retrofit](https://lysine.dev/retrofit/)
- [Connect to the network](https://developer.android.com/develop/connectivity/network-ops/connecting)
- [Network security configuration](https://developer.android.com/privacy-and-security/security-config)
- [Android Debug Bridge](https://developer.android.com/tools/adb)
