# ViewModel dan LiveData

Di [artikel sebelumnya](thread-dan-handler.md), hitungannya hilang saat HP diputar. Sekarang pekerjaannya dipindahkan ke **ViewModel**, yang tetap hidup walaupun Activity-nya dibuat ulang. Hitungan di bawah ini sedang berjalan saat HP diputar:

=== "Sebelum diputar"

    ![Hitungan sedang berjalan di posisi tegak](../../assets/images/java/prima-vm-tegak.png){ width="270" }

=== "Setelah diputar"

    ![Hitungan yang sama berlanjut di posisi mendatar](../../assets/images/java/prima-vm-putar.png){ width="572" }

**Yang akan kamu pelajari:**

- memisahkan keadaan layar dari Activity
- mengamati perubahan dengan `LiveData`
- memulihkan pekerjaan setelah aplikasi dimatikan sistem
- menguji ViewModel tanpa emulator

## Pembagian tugas

| Bagian | Tugasnya | Umurnya |
|---|---|---|
| Activity | Menampilkan dan meneruskan ketukan | Sampai HP diputar |
| ViewModel | Menyimpan keadaan dan menjalankan pekerjaan | Sampai layarnya ditutup |
| LiveData | Memberi tahu Activity saat keadaannya berubah | Ikut ViewModel |

```mermaid
flowchart LR
    A[Activity] -->|mulai, batalkan| V[HitungViewModel]
    V -->|LiveData: KeadaanHitung| A
    V --> E[ExecutorService]
```

ViewModel tidak mengenal Activity sama sekali. Jangan pernah menyimpan Activity atau View di dalamnya, karena objek lama itu akan tertahan di memori setelah HP diputar.

## Menyiapkan proyek

Lanjutkan proyek sebelumnya (sebaiknya salin dulu foldernya), lalu tambahkan library-nya:

```toml title="gradle/libs.versions.toml"
[versions]
lifecycle = "2.11.1"
archCore = "2.2.0"

[libraries]
lifecycle-viewmodel = { group = "androidx.lifecycle", name = "lifecycle-viewmodel", version.ref = "lifecycle" }
lifecycle-viewmodel-savedstate = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-savedstate", version.ref = "lifecycle" }
lifecycle-livedata = { group = "androidx.lifecycle", name = "lifecycle-livedata", version.ref = "lifecycle" }
arch-core-testing = { group = "androidx.arch.core", name = "core-testing", version.ref = "archCore" }
```

```kotlin title="app/build.gradle.kts"
implementation(libs.lifecycle.viewmodel)
implementation(libs.lifecycle.viewmodel.savedstate)
implementation(libs.lifecycle.livedata)
testImplementation(libs.arch.core.testing)
```

Hapus juga tombol **Hitung di main thread**, karena sudah tidak dibutuhkan. Class barunya adalah `HitungViewModel` dan `KeadaanHitung`:

![Daftar file di panel Android, dengan HitungViewModel.java terbuka](../../assets/images/java/studio-hitung-prima-viewmodel-file.png)

## Satu objek untuk seluruh layar

```java title="KeadaanHitung.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/KeadaanHitung.java:3:23"
```

Semua yang tampil ditentukan oleh satu objek ini. Tidak mungkin teksnya "Selesai" sementara tombolnya masih menganggap hitungan berjalan.

## ViewModel

```java title="HitungViewModel.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:19:20"
```

```java title="HitungViewModel.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:40:43"
```

`MutableLiveData` bisa diubah, sedangkan `LiveData` hanya bisa dibaca. Activity diberi yang kedua, jadi perubahan selalu lewat method ViewModel:

```java title="HitungViewModel.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:45:49"
```

```java title="HitungViewModel.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:59:70"
```

### setValue atau postValue?

| Method | Dipanggil dari | Akibatnya |
|---|---|---|
| `setValue` | Main thread saja | Langsung sampai ke layar |
| `postValue` | Thread mana saja | Dikirim lewat antrean main thread |

`postValue` menggantikan `Handler` di artikel sebelumnya. Kalau dipanggil beberapa kali dengan cepat, hanya nilai **terakhir** yang sampai. Untuk persentase itu tepat, tetapi jangan dipakai untuk hal yang setiap kabarnya harus sampai.

Di sini semua perubahan memakai `postValue`, termasuk saat dibatalkan:

```java title="HitungViewModel.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:72:75"
```

```java title="HitungViewModel.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:77:82"
```

`synchronized` membuat keduanya tidak bisa berjalan bersamaan. Begitu nomornya berganti, kabar dari pekerjaan lama tidak bisa menimpa tulisan "Dibatalkan".

### Kapan ViewModel berakhir?

```java title="HitungViewModel.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:84:88"
```

## Activity

Activity sekarang jauh lebih pendek:

```java title="MainActivity.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java:31:34"
```

- `ViewModelProvider` memberikan ViewModel yang **sama** setelah HP diputar. Jangan membuatnya dengan `new`.
- `observe(this, ...)` hanya memanggil `tampilkan` selama layarnya terlihat, dan berhenti sendiri saat Activity dihancurkan. Setelah diputar, Activity baru langsung menerima nilai terakhir.

```java title="MainActivity.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java:37:44"
```

`tampilkan` menyetel semuanya dari keadaan, tanpa bertanya apa yang tampil sebelumnya.

!!! info "Bilah kemajuan dan saveEnabled"
    Di layout, `LinearProgressIndicator` diberi `android:saveEnabled="false"`. Tanpa itu, Android memulihkan angka lamanya sendiri setelah HP diputar, padahal isinya sudah diatur oleh ViewModel.

## Kalau aplikasinya dimatikan sistem

ViewModel ikut hilang kalau Android mematikan aplikasi yang lama berada di latar belakang. Yang selamat hanya `SavedStateHandle`, tempat menyimpan data kecil seperti `onSaveInstanceState`:

```java title="HitungViewModel.java"
--8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:31:38"
```

Yang disimpan bukan hasilnya, melainkan **permintaannya**, yaitu angka batas. Dari situ hitungannya bisa diulang. Cara yang sama cocok untuk layar detail: simpan `id`, lalu muat ulang datanya.

!!! note "Pekerjaannya diulang, bukan dilanjutkan"
    Kalau pekerjaan harus tetap selesai walaupun aplikasinya ditutup, gunakan [WorkManager](workmanager.md).

## Unit test

Konstruktor kedua menerima `ExecutorService` dari luar, supaya test bisa menunggu pekerjaannya selesai:

```java title="HitungViewModelTest.java"
--8<-- "hitung-prima-viewmodel/app/src/test/java/id/belajarandroid/hitungprima/HitungViewModelTest.java:21:23"
```

```java title="HitungViewModelTest.java"
--8<-- "hitung-prima-viewmodel/app/src/test/java/id/belajarandroid/hitungprima/HitungViewModelTest.java:40:50"
```

```java title="HitungViewModelTest.java"
--8<-- "hitung-prima-viewmodel/app/src/test/java/id/belajarandroid/hitungprima/HitungViewModelTest.java:62:65"
```

Klik kanan `HitungViewModelTest`, lalu pilih **Run**. Test-nya berjalan di komputer, tanpa emulator.

## Percobaan

| Langkah | Hasil |
|---|---|
| **50 juta**, **Hitung**, lalu putar HP dua kali | Hitungannya berlanjut |
| **Hitung**, lalu **Batal** | "Dibatalkan", dan tidak berubah lagi |
| **Hitung**, tekan Home, lalu matikan aplikasinya | Saat dibuka lagi, hitungannya diulang |

Untuk langkah terakhir, tekan Home, tunggu beberapa detik, lalu jalankan perintah ini. Setelah itu buka aplikasinya dari peluncur.

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb shell am kill id.belajarandroid.hitungprima
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am kill id.belajarandroid.hitungprima
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb shell am kill id.belajarandroid.hitungprima
    ```

## Kalau ada masalah

- **`Cannot create an instance of class ...ViewModel`:** class atau konstruktornya tidak `public`, atau parameternya bukan `SavedStateHandle`.
- **`Cannot invoke setValue on a background thread`:** pakai `postValue`.
- **`Method getMainLooper ... not mocked` saat test:** `InstantTaskExecutorRule` belum dipasang.
- **Hitungan tetap mulai dari awal saat diputar:** ViewModel dibuat dengan `new`, bukan lewat `ViewModelProvider`.

## Latihan

1. Tambahkan riwayat tiga hasil terakhir. Pastikan tetap ada setelah HP diputar.
2. Tulis test bahwa memanggil `mulai` dua kali berturut-turut menampilkan hasil yang kedua.

??? success "Petunjuk"
    1. Tambahkan `List<String>` ke `KeadaanHitung`. Kirim salinan baru setiap kali berubah, misalnya dengan `List.copyOf`.
    2. Panggil `mulai(10)` lalu `mulai(100)`, tunggu, dan periksa jumlahnya 25.

## Ringkasan

- ViewModel menyimpan keadaan dan pekerjaan, dan selamat saat HP diputar.
- Activity mengamati satu `LiveData`, lalu menampilkan isinya.
- Dari thread lain, pakai `postValue`.
- `SavedStateHandle` menyimpan data kecil untuk mengulang pekerjaan setelah aplikasi dimatikan sistem.

Berikutnya: [WorkManager](workmanager.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java"
    ```

??? example "HitungViewModel.java"
    ```java title="HitungViewModel.java"
    --8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java"
    ```

??? example "KeadaanHitung.java"
    ```java title="KeadaanHitung.java"
    --8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/KeadaanHitung.java"
    ```

??? example "PenghitungPrima.java"
    ```java title="PenghitungPrima.java"
    --8<-- "hitung-prima-viewmodel/app/src/main/java/id/belajarandroid/hitungprima/PenghitungPrima.java"
    ```

??? example "HitungViewModelTest.java"
    ```java title="HitungViewModelTest.java"
    --8<-- "hitung-prima-viewmodel/app/src/test/java/id/belajarandroid/hitungprima/HitungViewModelTest.java"
    ```

??? example "PenghitungPrimaTest.java"
    ```java title="PenghitungPrimaTest.java"
    --8<-- "hitung-prima-viewmodel/app/src/test/java/id/belajarandroid/hitungprima/PenghitungPrimaTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "hitung-prima-viewmodel/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "hitung-prima-viewmodel/app/src/main/res/values/strings.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "hitung-prima-viewmodel/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "hitung-prima-viewmodel/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/hitung-prima-viewmodel`](https://github.com/topekox/materi-android/tree/main/android/hitung-prima-viewmodel).

## Referensi

- [ViewModel overview](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [LiveData overview](https://developer.android.com/topic/libraries/architecture/livedata)
- [Saved State module for ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-savedstate)
