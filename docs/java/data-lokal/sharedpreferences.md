# SharedPreferences

Variabel di Activity hilang saat aplikasi ditutup. Untuk data kecil seperti nama, pilihan, dan angka, cara paling sederhana menyimpannya adalah **SharedPreferences**. Contohnya penghitung gelas air minum:

![Aplikasi Minum Air menampilkan 3 dari 8 gelas, nama Ani, dan penggeser target](../../assets/images/java/minum-air.png){ width="270" }

**Yang akan kamu pelajari:**

- menyimpan dan membaca pasangan kunci dan nilai
- beda `apply()` dan `commit()`
- melihat isi file yang tersimpan
- kapan SharedPreferences bukan pilihan yang tepat

## Memilih tempat menyimpan data

| Data | Pakai |
|---|---|
| Beberapa nilai kecil: pilihan, nama, tanggal terakhir | **SharedPreferences** |
| Tulisan panjang, gambar, atau dokumen | [File](menyimpan-file.md) |
| Banyak data sejenis yang perlu dicari atau diurutkan | [SQLite](dasar-sqlite.md), sebaiknya lewat [Room](room.md) |

??? question "Bukankah sekarang ada DataStore?"
    Ya. Dokumentasi Android menyarankan **DataStore** untuk kode baru, karena bekerja di latar belakang dan bisa melaporkan kegagalan. Namun, DataStore dirancang untuk Kotlin coroutines. Dari Java, kamu perlu library RxJava tambahan.

    SharedPreferences tidak dihapus dari Android, dan hampir semua aplikasi Java memakainya. Untuk beberapa nilai kecil, ia masih cukup.

## Menyiapkan proyek

Buat proyek **Empty Views Activity** bernama `Minum Air` dengan package `id.belajarandroid.minumair`, lalu aktifkan View Binding. Tidak ada library tambahan.

![Daftar file proyek Minum Air di panel Android](../../assets/images/java/studio-minum-air-java-file.png)

Layarnya berisi sapaan, jumlah gelas, dua tombol, kolom nama, dan penggeser target:

![activity_main.xml proyek Minum Air di mode Split](../../assets/images/java/studio-minum-air-java.png)

## Satu class untuk semua kunci

Setiap nilai disimpan dengan **kunci** berupa teks. Salah ketik satu huruf saja membuat nilainya tidak ditemukan, tanpa pesan error. Karena itu, semua kunci dikumpulkan di satu class:

```java title="CatatanMinum.java"
--8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/CatatanMinum.java:11:20"
```

`"minum"` adalah nama file-nya, dan `MODE_PRIVATE` berarti hanya aplikasi ini yang bisa membukanya.

## Membaca

```java title="CatatanMinum.java"
--8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/CatatanMinum.java:22:24"
```

```java title="CatatanMinum.java"
--8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/CatatanMinum.java:30:32"
```

Parameter kedua adalah **nilai awal**, dipakai kalau kuncinya belum ada. Jadi, aplikasi yang baru dipasang langsung punya target 8 gelas.

## Menyimpan

Perubahan ditulis lewat `edit()` dan baru disimpan setelah `apply()`:

```java title="CatatanMinum.java"
--8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/CatatanMinum.java:34:36"
```

!!! warning "Jangan lupa apply()"
    Tanpa `apply()` atau `commit()`, nilainya tidak tersimpan, dan tidak ada error. Android Studio menandainya dengan peringatan.

| | `apply()` | `commit()` |
|---|---|---|
| Menulis ke penyimpanan | Di latar belakang | Saat itu juga |
| Menahan main thread | Tidak | **Ya** |
| Hasil | Tidak ada | `true` kalau berhasil |

Pakai `apply()`. Nilai barunya langsung terbaca walaupun file-nya masih ditulis.

### Beberapa nilai sekaligus

Jumlah gelas hanya berlaku untuk satu hari, jadi tanggalnya ikut disimpan:

```java title="CatatanMinum.java"
--8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/CatatanMinum.java:43:49"
```

Karena keduanya dalam satu `edit()`, tidak mungkin hanya salah satu yang tersimpan. Saat dibaca, tanggalnya dibandingkan dulu:

```java title="CatatanMinum.java"
--8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/CatatanMinum.java:55:58"
```

Fungsi ini tidak memakai kode Android, sehingga pergantian hari bisa diuji tanpa menunggu besok:

```java title="CatatanMinumTest.java"
--8<-- "minum-air-java/app/src/test/java/id/belajarandroid/minumair/CatatanMinumTest.java:14:17"
```

## Memakainya di Activity

```java title="MainActivity.java"
--8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/MainActivity.java:57:61"
```

`tampilkan()` selalu membaca dari `CatatanMinum`, bukan dari variabel lain. Dengan begitu, yang tampil pasti sama dengan yang tersimpan.

```java title="MainActivity.java"
--8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/MainActivity.java:50:55"
```

Kenapa di `onStart`, bukan `onCreate`? Kalau aplikasi ditinggal semalaman lalu dibuka lagi, `onCreate` belum tentu dijalankan, sedangkan `onStart` pasti.

## Menghapus

```java title="CatatanMinum.java"
--8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/CatatanMinum.java:51:53"
```

`clear()` menghapus semua kunci. Untuk satu kunci saja, pakai `remove("kunci")`.

## Percobaan

1. Ketuk **Tambah satu gelas** tiga kali, lalu isi namamu.
2. Tutup aplikasi dari layar aplikasi terbaru, dan buka lagi. Angkanya tetap ada.
3. Lihat file-nya. Perintah ini hanya bisa untuk aplikasi versi debug:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb shell run-as id.belajarandroid.minumair cat shared_prefs/minum.xml
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell run-as id.belajarandroid.minumair cat shared_prefs/minum.xml
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb shell run-as id.belajarandroid.minumair cat shared_prefs/minum.xml
    ```

Hasilnya file XML biasa:

```xml
<map>
    <string name="nama">Ani</string>
    <string name="tanggal">2026-12-28</string>
    <int name="gelas" value="3" />
</map>
```

`target` tidak ada karena belum pernah diubah. Yang tampil adalah nilai awalnya.

!!! danger "Jangan menyimpan kata sandi"
    Isinya teks biasa. Aplikasi lain tidak bisa membacanya, tetapi pemilik HP yang di-root bisa. Isinya juga bisa ikut cadangan otomatis Android. `EncryptedSharedPreferences`, yang dulu disarankan untuk data rahasia, sekarang sudah *deprecated*.

## Kalau ada masalah

- **Nilai kembali ke awal:** `apply()` terlupa, atau kunci saat menyimpan berbeda dengan saat membaca.
- **`ClassCastException`:** kunci yang sama pernah disimpan dengan jenis lain, misalnya teks lalu dibaca dengan `getInt`. Ganti nama kuncinya.
- **`package not debuggable`:** `run-as` hanya bisa untuk versi debug.

## Latihan

1. Simpan jumlah gelas terbanyak yang pernah dicapai dalam sehari.
2. Tampilkan "Kemarin: 5 gelas" di bawah jumlah hari ini.

??? success "Petunjuk"
    1. Tambahkan kunci `rekor`. Di `simpanGelas`, isi dengan `Math.max(rekor, gelas)` dalam `edit()` yang sama.
    2. Saat `simpanGelas` dipanggil dengan tanggal baru, pindahkan dulu tanggal dan jumlah lama ke kunci lain. Saat menampilkan, pastikan tanggal itu memang kemarin.

## Ringkasan

- SharedPreferences menyimpan pasangan kunci dan nilai, cocok untuk data kecil.
- Baca dengan nilai awal, dan tulis dengan `edit()` lalu `apply()`.
- Kumpulkan semua kunci di satu class.
- Jangan pakai untuk kata sandi atau daftar yang panjang.

Berikutnya: [Menyimpan file](menyimpan-file.md).

## Kode lengkap

??? example "CatatanMinum.java"
    ```java title="CatatanMinum.java"
    --8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/CatatanMinum.java"
    ```

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "minum-air-java/app/src/main/java/id/belajarandroid/minumair/MainActivity.java"
    ```

??? example "CatatanMinumTest.java"
    ```java title="CatatanMinumTest.java"
    --8<-- "minum-air-java/app/src/test/java/id/belajarandroid/minumair/CatatanMinumTest.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "minum-air-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "minum-air-java/app/src/main/res/values/strings.xml"
    ```

Kode lengkap juga ada di folder [`android/minum-air-java`](https://github.com/topekox/materi-android/tree/main/android/minum-air-java).

## Referensi

- [Save simple data with SharedPreferences](https://developer.android.com/training/data-storage/shared-preferences)
- [SharedPreferences](https://developer.android.com/reference/android/content/SharedPreferences)
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
