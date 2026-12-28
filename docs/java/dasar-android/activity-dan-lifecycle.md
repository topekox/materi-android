# Activity dan Lifecycle

Di program Java biasa, objekmu hidup sampai kamu selesai memakainya. Di Android, sistem bisa membuang Activity kapan saja, lalu membuat yang baru. Kalau tidak siap, data pengguna hilang.

Contohnya aplikasi ini, yang punya dua hitungan. Setelah HP diputar, hanya satu yang selamat:

=== "Sebelum diputar"

    ![Hitungan biasa 3 dan hitungan disimpan 3](../../assets/images/java/siklus-awal.png){ width="270" }

=== "Setelah diputar dua kali"

    ![Hitungan biasa menjadi 0, hitungan disimpan tetap 3](../../assets/images/java/siklus-diputar.png){ width="270" }

**Yang akan kamu pelajari:**

- urutan callback dari Activity dibuat sampai dibuang
- membaca urutan itu di Logcat
- menyimpan data dengan `onSaveInstanceState`
- memilih callback yang tepat

## Tahapan hidup Activity

Android memanggil method tertentu setiap kali keadaan layar berubah. Method seperti itu disebut **callback**.

```mermaid
flowchart TD
    A[onCreate] --> B[onStart]
    B --> C[onResume]
    C -->|kehilangan fokus| D[onPause]
    D -->|kembali| C
    D -->|tidak terlihat| E[onStop]
    E -->|kembali| F[onRestart]
    F --> B
    E -->|dibuang| G[onDestroy]
```

| Callback | Keadaan layar |
|---|---|
| `onCreate` | Sedang dibuat, belum terlihat |
| `onStart` | Mulai terlihat |
| `onResume` | Di depan dan bisa disentuh |
| `onPause` | Tidak lagi di depan, tetapi mungkin masih terlihat |
| `onStop` | Tidak terlihat sama sekali |
| `onDestroy` | Dibuang |

## Membuat aplikasi percobaan

Buat proyek **Empty Views Activity** dengan nama `Siklus Java` dan package `id.belajarandroid.siklusjava`. Isi layar dan teksnya ada di [Kode lengkap](#kode-lengkap).

Setiap callback mencatat namanya ke **Logcat**, yaitu tempat catatan aplikasi di Android Studio:

```java title="MainActivity.java"
--8<-- "siklus-java/app/src/main/java/id/belajarandroid/siklusjava/MainActivity.java:55:59"
```

`Log.d` menggantikan `System.out.println`. Parameter pertama adalah label untuk menyaring catatan.

!!! warning "Selalu panggil super"
    Kalau `super.onStart()` lupa ditulis, aplikasi berhenti dengan `SuperNotCalledException`.

Jalankan aplikasinya, buka panel **Logcat** di bawah, lalu ketik `tag:Siklus` di kolom saringan.

Proyeknya hanya punya satu class dan satu layout:

![Daftar file proyek Siklus Java di panel Android](../../assets/images/java/studio-siklus-java-file.png)

Angka 3 di preview berasal dari `tools:text`, jadi hanya terlihat di Android Studio:

![activity_main.xml proyek Siklus Java di mode Split dengan dua hitungan dan dua tombol](../../assets/images/java/studio-siklus-java.png)

## Percobaan

Semua catatan di bawah berasal dari emulator Android 17.

### 1. Membuka aplikasi

```text
onCreate, savedInstanceState kosong
onStart
onResume
```

### 2. Menekan Home, lalu kembali

```text
onPause
onStop
onSaveInstanceState
onRestart
onStart
onResume
```

Tidak ada `onDestroy` dan `onCreate`. Objeknya masih sama, jadi kedua hitungan tetap 3.

### 3. Memutar HP

```text
onPause
onStop
onSaveInstanceState
onDestroy, isFinishing = false
onCreate, savedInstanceState terisi
onStart
onResume
```

Activity lama **dibuang** dan yang baru dibuat, supaya layout dan resource yang cocok untuk posisi baru bisa dimuat. Semua field kembali ke nilai awal. Mengganti bahasa atau tema gelap berakibat sama.

### 4. Aplikasi dimatikan sistem

Saat memori menipis, Android boleh mematikan aplikasi yang tidak terlihat. Untuk menirunya, tekan **Home**, lalu jalankan:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb shell am kill id.belajarandroid.siklusjava
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am kill id.belajarandroid.siklusjava
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb shell am kill id.belajarandroid.siklusjava
    ```

Buka lagi dari ikonnya:

```text
onCreate, savedInstanceState terisi
onStart
onResume
```

Perhatikan: `onDestroy` **tidak pernah dipanggil**, tetapi hitungan yang disimpan tetap kembali.

### 5. Menutup layar

Ketuk **Tutup layar**, yang memanggil `finish()`:

```text
onPause
onStop
onDestroy, isFinishing = true
```

Kali ini `onSaveInstanceState` tidak dipanggil. Pengguna memang sudah selesai, jadi tidak ada yang perlu dipulihkan.

## Menyimpan keadaan layar

Ada dua langkah. Simpan ke `Bundle`:

```java title="MainActivity.java"
--8<-- "siklus-java/app/src/main/java/id/belajarandroid/siklusjava/MainActivity.java:85:90"
```

Lalu ambil lagi di `onCreate`:

```java title="MainActivity.java"
--8<-- "siklus-java/app/src/main/java/id/belajarandroid/siklusjava/MainActivity.java:35:37"
```

`savedInstanceState` bernilai `null` saat layar dibuka pertama kali, jadi harus selalu diperiksa.

`Bundle` mirip `Map<String, Object>` untuk tipe tertentu: angka, teks, `boolean`, dan beberapa lainnya. Isinya harus kecil. Data besar seperti foto membuat aplikasi berhenti dengan `TransactionTooLargeException`.

| Data | Simpan di |
|---|---|
| Pilihan, hitungan, atau `id` di layar | `onSaveInstanceState` |
| Data yang dimuat dari internet | [ViewModel](../arsitektur/viewmodel-dan-livedata.md) |
| Catatan atau pengaturan pengguna | [Penyimpanan tetap](../data-lokal/sharedpreferences.md) |

!!! tip "EditText menyimpan isinya sendiri"
    View yang bisa diisi pengguna dan punya `android:id` memulihkan isinya secara otomatis. Yang perlu kamu simpan adalah field milikmu sendiri.

## Memilih callback yang tepat

Pasangkan yang dibuka dengan yang ditutup:

| Mulai di | Berhenti di | Contoh |
|---|---|---|
| `onCreate` | `onDestroy` | Memasang layout dan listener |
| `onStart` | `onStop` | Memperbarui layar secara berkala |
| `onResume` | `onPause` | Kamera |

!!! danger "Jangan menyimpan data penting di onDestroy"
    Percobaan nomor 4 membuktikan bahwa `onDestroy` bisa tidak dipanggil. Simpan paling lambat di `onStop`.

!!! danger "Jangan menyimpan Activity di field static"
    ```java
    static MainActivity layar;   // jangan
    ```

    Activity yang sudah dibuang tetap tertahan di memori, lengkap dengan semua View-nya. Ini disebut **memory leak**. Hal yang sama terjadi pada `static TextView`.

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| Data hilang saat HP diputar | Simpan di `onSaveInstanceState` |
| `NullPointerException` di `savedInstanceState` | Belum diperiksa `null` |
| `SuperNotCalledException` | `super.onXxx()` lupa dipanggil |
| Catatan tidak muncul | Periksa HP yang dipilih di Logcat dan saringannya |

??? question "Bagaimana kalau layarnya dikunci supaya tidak berputar?"
    Masalahnya hanya tersembunyi. Activity tetap dibuang saat bahasa atau tema berubah, dan saat aplikasi dimatikan sistem. Di layar besar seperti tablet, Android versi baru juga bisa mengabaikan kunci itu.

## Latihan

1. Tarik panel notifikasi dari atas layar. Callback apa yang muncul? Tebak dulu sebelum mencoba.
2. Tambahkan hitungan ketiga untuk berapa kali layar dibuat ulang.
3. Ubah `biasa` menjadi `static`. Kapan nilainya selamat, dan kapan hilang?

??? success "Jawaban nomor 3"
    Selamat saat HP diputar, karena prosesnya masih hidup. Hilang saat aplikasi dimatikan sistem. Karena itu, `static` bukan pengganti `onSaveInstanceState`.

## Ringkasan

- Android membuat dan membuang Activity. Memutar HP berarti objek baru.
- `onSaveInstanceState` menyimpan data kecil, dan `onCreate` mengambilnya kembali.
- `onDestroy` tidak dijamin dipanggil.
- Yang dimulai di `onStart` dihentikan di `onStop`.

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "siklus-java/app/src/main/java/id/belajarandroid/siklusjava/MainActivity.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "siklus-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "siklus-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "siklus-java/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "siklus-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "siklus-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "siklus-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/siklus-java`](https://github.com/topekox/materi-android/tree/main/android/siklus-java).

## Referensi

- [Lifecycle Activity](https://developer.android.com/guide/components/activities/activity-lifecycle)
- [Menyimpan keadaan tampilan](https://developer.android.com/topic/libraries/architecture/saving-states)
- [Logcat](https://developer.android.com/studio/debug/logcat)
