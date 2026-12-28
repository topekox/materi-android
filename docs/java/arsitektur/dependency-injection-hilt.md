# Dependency injection dengan Hilt

`HitungViewModel` di [ViewModel dan LiveData](viewmodel-dan-livedata.md) membuat sendiri executor-nya dan memanggil `PenghitungPrima` secara langsung. Akibatnya, unit test ikut menghitung sungguhan. Di artikel ini kedua hal itu diberikan dari luar, dan **Hilt** yang mengurus pemasangannya.

Tampilan aplikasinya tidak berubah. Yang berubah adalah susunan kodenya.

**Yang akan kamu pelajari:**

- arti dependency injection
- memasang Hilt di proyek Java
- `@Inject`, `@Binds`, dan `@Provides`
- mengganti class asli dengan tiruan di unit test

## Apa itu dependency injection?

**Dependency** adalah objek yang dibutuhkan sebuah class. **Injection** berarti objek itu diberikan lewat konstruktor, bukan dibuat sendiri:

```java
// Membuat sendiri: tidak bisa diganti
class HitungViewModel {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
}

// Diberi dari luar: bisa diganti saat test
class HitungViewModel {
    HitungViewModel(ExecutorService executor) { ... }
}
```

Itu bisa dilakukan tanpa library. Masalahnya muncul saat aplikasinya membesar: ViewModel butuh repository, repository butuh database, database butuh `Context`, dan semuanya harus dibuat dengan urutan yang benar. Hilt menuliskan kode penyambung itu saat build.

## Menyiapkan proyek

Lanjutkan proyek `hitung-prima-viewmodel` (sebaiknya salin dulu foldernya):

```toml title="gradle/libs.versions.toml"
[versions]
hilt = "2.61"

[libraries]
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }

[plugins]
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

Daftarkan plugin-nya di file Gradle paling luar:

```kotlin title="build.gradle.kts"
--8<-- "hitung-prima-hilt/build.gradle.kts:2:5"
```

Lalu pakai di modul `app`:

```kotlin title="app/build.gradle.kts"
--8<-- "hitung-prima-hilt/app/build.gradle.kts:1:4"
```

```kotlin title="app/build.gradle.kts"
implementation(libs.hilt.android)
annotationProcessor(libs.hilt.compiler)
```

!!! warning "annotationProcessor, bukan ksp"
    Banyak contoh di internet memakai `ksp(...)` atau `kapt(...)`. Keduanya untuk Kotlin. Untuk kode Java, pakai `annotationProcessor`.

Setelah artikel ini selesai, ada tiga file baru: `HitungApp`, `HitungModule`, dan `Penghitung`.

![Daftar file di panel Android, dengan HitungModule.java terbuka](../../assets/images/java/studio-hitung-prima-hilt-file.png)

## Tiga anotasi wajib

**1. Application.** Dari sinilah Hilt mulai bekerja:

```java title="HitungApp.java"
--8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/HitungApp.java:7:9"
```

Daftarkan di manifest. Kalau terlewat, aplikasi langsung berhenti saat dibuka:

```xml title="AndroidManifest.xml"
--8<-- "hitung-prima-hilt/app/src/main/AndroidManifest.xml:4:5"
```

**2. Activity.** Tanpa anotasi ini, Hilt tidak bisa memberikan ViewModel ke layar:

```java title="MainActivity.java"
--8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java:15:16"
```

**3. ViewModel.** `@Inject` di konstruktor berarti "isi semua parameter ini":

```java title="HitungViewModel.java"
--8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:15:16"
```

```java title="HitungViewModel.java"
--8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:29:39"
```

Konstruktor kedua untuk test sudah tidak diperlukan. Cara Activity mengambil ViewModel tetap sama, `new ViewModelProvider(this).get(...)`.

## Memberi tahu Hilt cara membuatnya

Pekerjaan menghitung sekarang punya interface:

```java title="Penghitung.java"
--8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/Penghitung.java:5:8"
```

```java title="PenghitungPrima.java"
--8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/PenghitungPrima.java:7:12"
```

`@Inject` di konstruktor `PenghitungPrima` membuat Hilt tahu cara membuatnya. Ada dua hal yang masih harus dijelaskan dalam **module**:

```java title="HitungModule.java"
--8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/HitungModule.java:14:28"
```

| Anotasi | Dipakai saat |
|---|---|
| `@Inject` di konstruktor | Class milikmu sendiri |
| `@Binds` | Yang diminta interface, yang diberikan class tertentu |
| `@Provides` | Class dari library, yang konstruktornya tidak bisa diberi anotasi |

`@InstallIn(SingletonComponent.class)` berarti module ini berlaku untuk seluruh aplikasi.

```mermaid
flowchart LR
    M[HitungModule] -->|"@Provides"| E[ExecutorService]
    M -->|"@Binds"| P[Penghitung]
    P -.-> PP[PenghitungPrima]
    E --> V[HitungViewModel]
    P --> V
    S[SavedStateHandle] --> V
    V --> A[MainActivity]
```

`SavedStateHandle` tidak perlu dijelaskan, karena Hilt sudah menyediakannya untuk ViewModel.

### Apa arti @Singleton?

Tanpa `@Singleton`, setiap permintaan mendapat objek baru. Dengan `@Singleton`, seluruh aplikasi memakai satu objek yang sama. Jangan memasangnya di semua class; pakai hanya kalau objeknya memang harus dibagi atau mahal dibuat.

Karena executor sekarang dipakai bersama, ViewModel **tidak boleh** mematikannya. Yang dibatalkan cukup pekerjaannya sendiri:

```java title="HitungViewModel.java"
--8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java:85:92"
```

Kalau `shutdownNow()` masih dipanggil di sini, layar berikutnya yang memakai executor itu akan berhenti dengan `RejectedExecutionException`.

## Manfaatnya di unit test

Sekarang penghitung asli bisa diganti dengan tiruan yang langsung menjawab:

```java title="HitungViewModelTest.java"
--8<-- "hitung-prima-hilt/app/src/test/java/id/belajarandroid/hitungprima/HitungViewModelTest.java:71:85"
```

```java title="HitungViewModelTest.java"
--8<-- "hitung-prima-hilt/app/src/test/java/id/belajarandroid/hitungprima/HitungViewModelTest.java:30:40"
```

Angka 7 jelas bukan jumlah prima yang benar, dan itu disengaja. Test ini memeriksa apakah ViewModel meneruskan **jawaban apa pun** ke layar. Benar tidaknya hitungan diperiksa di `PenghitungPrimaTest`.

Hilt tidak dipakai di sini. ViewModel dibuat dengan `new` biasa, karena semua kebutuhannya memang lewat konstruktor.

## Percobaan

Jalankan aplikasinya dan ulangi percobaan di artikel ViewModel: putar HP saat menghitung, batalkan, dan matikan aplikasinya dari latar belakang. Semua hasilnya harus sama.

Lalu coba hapus sementara method `penghitung(...)` dari `HitungModule` dan build ulang. Kesalahannya ketahuan **saat build**, bukan saat aplikasi dipakai:

```text
[Dagger/MissingBinding] id.belajarandroid.hitungprima.Penghitung cannot be provided without an @Provides-annotated method.
```

## Kalau ada masalah

- **`Hilt Activity must be attached to an @HiltAndroidApp Application`:** `android:name=".HitungApp"` belum ada di manifest.
- **`Cannot create an instance of class ...ViewModel`:** Activity belum diberi `@AndroidEntryPoint`, atau ViewModel belum diberi `@HiltViewModel`.
- **`cannot be provided without an @Provides-annotated method`:** Hilt tidak tahu cara membuat class yang disebut. Tambahkan `@Inject`, `@Binds`, atau `@Provides`.
- **Class berawalan `Hilt_` tidak ditemukan:** plugin atau `annotationProcessor` belum dipasang di `app/build.gradle.kts`.

## Perlukah Hilt untuk aplikasi kecil?

Tidak selalu. Untuk satu atau dua layar, memberi objek lewat konstruktor secara manual sudah cukup. Hilt mulai terasa manfaatnya saat ada beberapa layar yang berbagi database, jaringan, dan pengaturan.

## Latihan

1. Buat `PenghitungCepat` yang memakai saringan Eratosthenes, lalu pasang lewat `HitungModule`. Bagian mana saja yang harus diubah?
2. Hapus `@Singleton` dari `executor()`. Apa yang berubah, dan apa risikonya?

??? success "Jawaban"
    1. Hanya `HitungModule`: parameter `penghitung(...)` diganti menjadi `PenghitungCepat`. ViewModel dan Activity tidak berubah.
    2. Setiap ViewModel mendapat executor baru, dan tidak ada yang mematikannya. Setiap kali layar ditutup lalu dibuka, thread-nya bertambah.

## Ringkasan

- Dependency injection berarti kebutuhan class diberikan lewat konstruktor.
- `@HiltAndroidApp`, `@AndroidEntryPoint`, dan `@HiltViewModel` menghubungkan Hilt dengan Android.
- `@Binds` untuk interface, `@Provides` untuk class dari library.
- Objek yang dibagi dengan `@Singleton` tidak boleh dimatikan oleh satu pemakainya.

Sub-bab 10.4 selesai. Berikutnya, 10.5 Data lokal, masih disusun. Sementara itu, lihat [daftar isi bab ini](../index.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/MainActivity.java"
    ```

??? example "HitungApp.java"
    ```java title="HitungApp.java"
    --8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/HitungApp.java"
    ```

??? example "HitungModule.java"
    ```java title="HitungModule.java"
    --8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/HitungModule.java"
    ```

??? example "HitungViewModel.java"
    ```java title="HitungViewModel.java"
    --8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/HitungViewModel.java"
    ```

??? example "Penghitung.java"
    ```java title="Penghitung.java"
    --8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/Penghitung.java"
    ```

??? example "PenghitungPrima.java"
    ```java title="PenghitungPrima.java"
    --8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/PenghitungPrima.java"
    ```

??? example "KeadaanHitung.java"
    ```java title="KeadaanHitung.java"
    --8<-- "hitung-prima-hilt/app/src/main/java/id/belajarandroid/hitungprima/KeadaanHitung.java"
    ```

??? example "HitungViewModelTest.java"
    ```java title="HitungViewModelTest.java"
    --8<-- "hitung-prima-hilt/app/src/test/java/id/belajarandroid/hitungprima/HitungViewModelTest.java"
    ```

??? example "PenghitungPrimaTest.java"
    ```java title="PenghitungPrimaTest.java"
    --8<-- "hitung-prima-hilt/app/src/test/java/id/belajarandroid/hitungprima/PenghitungPrimaTest.java"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "hitung-prima-hilt/app/src/main/AndroidManifest.xml"
    ```

??? example "build.gradle.kts"
    ```kotlin title="build.gradle.kts"
    --8<-- "hitung-prima-hilt/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "hitung-prima-hilt/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "hitung-prima-hilt/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/hitung-prima-hilt`](https://github.com/topekox/materi-android/tree/main/android/hitung-prima-hilt).

## Referensi

- [Dependency injection with Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
- [Hilt: Gradle build setup](https://dagger.dev/hilt/gradle-setup.html)
- [Hilt: View models](https://dagger.dev/hilt/view-model.html)
