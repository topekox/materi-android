# Widget dan View Binding

Formulir membutuhkan lebih dari teks dan tombol. Di artikel ini kita membuat formulir peminjaman buku yang memeriksa isian sebelum diproses:

=== "Awal"

    ![Formulir kosong dengan tombol Pinjam yang belum aktif](../../assets/images/java/pinjam-awal.png){ width="270" }

=== "Isian salah"

    ![Pesan kesalahan merah di bawah kolom nama dan nomor](../../assets/images/java/pinjam-salah.png){ width="270" }

=== "Berhasil"

    ![Ringkasan peminjaman selama 14 hari](../../assets/images/java/pinjam-hasil.png){ width="270" }

**Yang akan kamu pelajari:**

- mengganti `findViewById` dengan View Binding
- memakai kolom teks, pilihan, sakelar, dan kotak centang
- memeriksa isian dan menampilkan pesan kesalahan
- menguji aturan isian dengan unit test

## Mengapa View Binding?

`findViewById` punya dua kelemahan yang baru terlihat saat aplikasi berjalan:

- `id` dari layout lain menghasilkan `null`, lalu `NullPointerException`.
- Tipe yang salah menghasilkan `ClassCastException`.

**View Binding** membuat satu class Java untuk setiap file layout, dengan satu field untuk setiap View yang punya `id`. Kesalahan seperti di atas langsung ketahuan saat kompilasi.

## Mengaktifkannya

Buat proyek **Empty Views Activity** bernama `Pinjam Buku` dengan package `id.belajarandroid.pinjambukujava`. Tambahkan ini di `app/build.gradle.kts`, lalu klik **Sync Now**:

```kotlin title="app/build.gradle.kts"
--8<-- "pinjam-buku-java/app/build.gradle.kts:28:30"
```

Nama class-nya mengikuti nama file: `activity_main.xml` menjadi `ActivityMainBinding`, dan `@+id/tombolPinjam` menjadi `binding.tombolPinjam`.

```java title="MainActivity.java"
--8<-- "pinjam-buku-java/app/src/main/java/id/belajarandroid/pinjambukujava/MainActivity.java:19:32"
```

- `inflate` membaca XML dan membuat semua View-nya.
- `getRoot()` adalah View paling luar, yang dipasang sebagai isi layar.
- `Type.ime()` adalah keyboard. Saat keyboard muncul, bagian bawah layar diberi jarak supaya formulir tetap bisa digulir.

Susunan file setelah artikel ini selesai. Class `ActivityMainBinding` tidak ada di sini, karena dibuat otomatis saat build:

![Daftar file proyek Pinjam Buku di panel Android, termasuk FormPinjam dan test-nya](../../assets/images/java/studio-pinjam-buku-java-file.png)

## Menyusun formulir

Isi layar dibungkus `ScrollView`, karena layar bisa kurang tinggi saat keyboard terbuka atau HP diputar.

### Kolom teks

```xml title="layout/activity_main.xml"
--8<-- "pinjam-buku-java/app/src/main/res/layout/activity_main.xml:22:36"
```

`TextInputLayout` mengurus label dan pesan kesalahan, sedangkan `TextInputEditText` adalah tempat mengetiknya. `inputType` menentukan keyboard: `phone` menampilkan angka, `textCapWords` membuat huruf besar di awal kata.

### Pilihan, sakelar, dan centang

| Widget | Dipakai untuk | Cara membaca |
|---|---|---|
| `RadioGroup` | Memilih tepat satu | `getCheckedRadioButtonId()` |
| `MaterialSwitch` | Menyalakan atau mematikan | `isChecked()` |
| `MaterialCheckBox` | Menyetujui, atau memilih beberapa | `isChecked()` |

`RadioGroup` menjamin hanya satu pilihan yang aktif. `android:checkedButton` menentukan pilihan awal, jadi tidak ada keadaan "belum memilih" yang harus ditangani.

```java title="MainActivity.java"
--8<-- "pinjam-buku-java/app/src/main/java/id/belajarandroid/pinjambukujava/MainActivity.java:64:69"
```

!!! note "Kenapa bukan switch-case?"
    Nilai `R.id` bukan konstanta saat kompilasi di proyek Android sekarang, jadi `case R.id.tigaHari:` ditolak. Pakai `if`.

Formulir lengkapnya di mode **Split**:

![activity_main.xml proyek Pinjam Buku di mode Split dengan formulir peminjaman](../../assets/images/java/studio-pinjam-buku-java.png)

## Menanggapi pengguna

Tombol baru aktif setelah kotak centang dicentang:

```java title="MainActivity.java"
--8<-- "pinjam-buku-java/app/src/main/java/id/belajarandroid/pinjambukujava/MainActivity.java:37:39"
```

### Memeriksa isian

Aturannya ditaruh di class tersendiri:

```java title="FormPinjam.java"
--8<-- "pinjam-buku-java/app/src/main/java/id/belajarandroid/pinjambukujava/FormPinjam.java:4:17"
```

Lalu dipakai di Activity:

```java title="MainActivity.java"
--8<-- "pinjam-buku-java/app/src/main/java/id/belajarandroid/pinjambukujava/MainActivity.java:42:62"
```

- Kedua kolom diperiksa sekaligus, supaya pengguna tidak memperbaiki kesalahan satu per satu.
- `setError(null)` menghapus pesan kesalahan.
- `requestFocus()` memindahkan kursor ke kolom pertama yang salah.
- Kalimat hasil memakai `getString` dengan `%1$s` dan `%2$d`, bukan digabung dengan `+`, supaya mudah diterjemahkan.

### Menghapus pesan saat diketik

Pesan kesalahan sebaiknya hilang begitu pengguna mulai memperbaiki. `TextWatcher` memberi tahu setiap kali teks berubah. Interface ini punya tiga method, jadi tidak bisa ditulis sebagai lambda:

```java title="MainActivity.java"
--8<-- "pinjam-buku-java/app/src/main/java/id/belajarandroid/pinjambukujava/MainActivity.java:75:90"
```

## Unit test

`FormPinjam` tidak memakai class Android, jadi bisa diuji di komputer tanpa emulator:

```java title="FormPinjamTest.java"
--8<-- "pinjam-buku-java/app/src/test/java/id/belajarandroid/pinjambukujava/FormPinjamTest.java:8:23"
```

Klik ikon ▷ di samping nama class, atau jalankan lewat terminal:

=== "macOS dan Linux"

    ```bash
    ./gradlew testDebugUnitTest
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat testDebugUnitTest
    ```

## Percobaan

| Langkah | Hasil |
|---|---|
| Buka aplikasi | Tombol **Pinjam** belum aktif |
| Centang persetujuan, ketuk **Pinjam** | Dua pesan kesalahan muncul |
| Isi nama dan nomor yang benar | Pesan hilang saat diketik |
| Pilih 14 hari, ketuk **Pinjam** | "Ali meminjam selama 14 hari, dengan pengingat." |
| Putar HP | Isian, pilihan, dan hasil tetap ada |

Isi kolom dan pilihan disimpan otomatis oleh View yang punya `id`. `TextView` tidak, sehingga `teksHasil` diberi `android:freezesText="true"`.

!!! info "Kenapa tombolnya tetap aktif setelah diputar?"
    Android mengembalikan centang setelah `onCreate`. Perubahan itu memanggil listener, yang mengaktifkan tombol lagi.

## Kalau ada masalah

- **`ActivityMainBinding` tidak dikenal:** pastikan `viewBinding = true` sudah di-sync, lalu pilih **Build > Assemble Project**.
- **Layar kosong:** `setContentView` harus menerima `binding.getRoot()`, bukan `R.layout.activity_main`. Kalau keliru, `binding` menunjuk ke View yang tidak tampil.
- **Field tidak ada di binding:** View itu belum punya `android:id`.

## Latihan

1. Tambahkan pilihan 30 hari.
2. Nonaktifkan sakelar pengingat kalau pengguna memilih 3 hari.

??? success "Petunjuk"
    1. Tambahkan `MaterialRadioButton` di dalam `RadioGroup`, lalu satu baris `if` di `lamaPinjam()`.
    2. Pakai `binding.pilihanLama.setOnCheckedChangeListener((grup, id) -> ...)` dan `setEnabled`.

## Ringkasan

- View Binding memindahkan kesalahan `id` dari saat aplikasi berjalan ke saat kompilasi.
- Pilih widget menurut jumlah jawaban: satu, beberapa, atau ya/tidak.
- Pisahkan aturan isian dari Activity supaya mudah diuji.

Berikutnya: [Toolbar, menu, dialog, dan Snackbar](toolbar-menu-dialog-snackbar.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "pinjam-buku-java/app/src/main/java/id/belajarandroid/pinjambukujava/MainActivity.java"
    ```

??? example "FormPinjam.java"
    ```java title="FormPinjam.java"
    --8<-- "pinjam-buku-java/app/src/main/java/id/belajarandroid/pinjambukujava/FormPinjam.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "pinjam-buku-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "pinjam-buku-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "pinjam-buku-java/app/src/main/res/values/themes.xml"
    ```

??? example "FormPinjamTest.java"
    ```java title="FormPinjamTest.java"
    --8<-- "pinjam-buku-java/app/src/test/java/id/belajarandroid/pinjambukujava/FormPinjamTest.java"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "pinjam-buku-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "pinjam-buku-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "pinjam-buku-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/pinjam-buku-java`](https://github.com/topekox/materi-android/tree/main/android/pinjam-buku-java).

## Referensi

- [View binding](https://developer.android.com/topic/libraries/view-binding)
- [Specify the input method type](https://developer.android.com/develop/ui/views/touch-and-input/keyboard-input/style)
- [Radio buttons](https://developer.android.com/develop/ui/views/components/radiobutton)
