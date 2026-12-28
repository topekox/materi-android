# Izin Aplikasi

Kontak, kamera, dan lokasi adalah milik pengguna. Aplikasi harus meminta izin sebelum memakainya, dan pengguna boleh menolak.

Kita membuat **Kontak Java**, yang menghitung jumlah kontak di HP:

=== "Awal"

    ![Pertanyaan berapa banyak kontak dan tombol Hitung kontak](../../assets/images/java/kontak-awal.png){ width="270" }

=== "Dialog izin"

    ![Dialog Android dengan pilihan Allow dan Don't allow](../../assets/images/java/kontak-dialog.png){ width="270" }

=== "Setelah ditolak"

    ![Penjelasan bahwa nama dan nomor tidak dibaca](../../assets/images/java/kontak-ditolak.png){ width="270" }

=== "Diizinkan"

    ![Tulisan Kontak di HP ini: 3](../../assets/images/java/kontak-jumlah.png){ width="270" }

**Yang akan kamu pelajari:**

- mengetahui izin mana yang perlu diminta
- meminta izin dan menerima jawabannya
- menangani penolakan tanpa mengganggu pengguna
- membaca data dari aplikasi lain

## Dua macam izin

| | Izin biasa | Izin berbahaya (*dangerous*) |
|---|---|---|
| Contoh | Internet, getar | Kontak, kamera, lokasi, mikrofon |
| Di manifest | Ditulis | Ditulis |
| Dialog ke pengguna | Tidak ada | Wajib diminta saat aplikasi berjalan |

Sebelum meminta, tanyakan dulu apakah izinnya memang perlu. Membuka papan telepon lewat [Intent](intent.md) tidak membutuhkan izin apa pun.

## Alurnya

```mermaid
flowchart TD
    A[Tombol diketuk] --> B{Sudah diizinkan?}
    B -->|Ya| C[Hitung kontak]
    B -->|Belum| D[Tampilkan dialog]
    D -->|Allow| C
    D -->|Ditolak sekali| E[Jelaskan alasannya]
    E --> D
    D -->|Ditolak dua kali| F[Arahkan ke Pengaturan]
    F --> B
```

Setelah dua kali ditolak, Android tidak menampilkan dialognya lagi. Memintanya terus tidak ada gunanya.

## Menyiapkan proyek

Buat proyek **Empty Views Activity** dengan nama `Kontak Java` dan package `id.belajarandroid.kontakjava`. Tambahkan izinnya di atas `<application>`:

```xml title="AndroidManifest.xml"
<uses-permission android:name="android.permission.READ_CONTACTS" />
```

!!! warning "Kalau baris ini lupa ditulis"
    Dialognya tidak pernah muncul, dan izinnya langsung dianggap ditolak. Tidak ada pesan error yang jelas.

Seluruh kodenya ada di satu class:

![Daftar file proyek Kontak Java di panel Android](../../assets/images/java/studio-kontak-java-file.png)

Layarnya hanya satu teks dan satu tombol. Isi keduanya diganti dari Java menurut keadaan izin:

![activity_main.xml proyek Kontak Java di mode Split dengan satu teks dan satu tombol](../../assets/images/java/studio-kontak-java.png)

## Langkah 1: menyiapkan peminta izin

```java title="MainActivity.java"
--8<-- "kontak-java/app/src/main/java/id/belajarandroid/kontakjava/MainActivity.java:33:39"
```

Polanya sama seperti menerima hasil dari Activity: didaftarkan sebagai field, lalu dijalankan dengan `launch`. Isi lambdanya berjalan setelah pengguna menjawab.

`shouldShowRequestPermissionRationale` menjawab "apakah sebaiknya alasannya dijelaskan?":

| Keadaan | Hasilnya |
|---|---|
| Belum pernah diminta | `false` |
| Ditolak satu kali | `true` |
| Ditolak dua kali | `false` |

Baris pertama dan ketiga sama-sama `false`. Karena itu, kita memeriksanya **tepat setelah ditolak**, saat keadaan pertama tidak mungkin terjadi.

??? question "Bagaimana kalau dialognya ditutup tanpa memilih?"
    Kalau itu permintaan pertama, hasilnya juga ditolak dengan `false`, sehingga aplikasi mengarahkan ke Pengaturan. Android tidak menyediakan cara untuk membedakannya. Tombolnya tetap berguna, jadi pengguna tidak terjebak.

## Langkah 2: menampilkan sesuai keadaan

```java title="MainActivity.java"
--8<-- "kontak-java/app/src/main/java/id/belajarandroid/kontakjava/MainActivity.java:66:85"
```

Satu method menangani semua keadaan. Layar tidak pernah kosong atau buntu, apa pun jawaban pengguna.

## Langkah 3: memeriksa lagi saat kembali

```java title="MainActivity.java"
--8<-- "kontak-java/app/src/main/java/id/belajarandroid/kontakjava/MainActivity.java:59:64"
```

Pengguna bisa menyalakan izin di Pengaturan, lalu kembali. `onResume` dipanggil saat itu, sehingga layarnya langsung diperbarui.

!!! danger "Jangan menyimpan status izin"
    Izin bisa dicabut kapan saja, bahkan otomatis oleh Android kalau aplikasi lama tidak dipakai. Selalu tanyakan ulang dengan `checkSelfPermission`.

## Langkah 4: membuka Pengaturan

```java title="MainActivity.java"
--8<-- "kontak-java/app/src/main/java/id/belajarandroid/kontakjava/MainActivity.java:95:99"
```

Intent ini langsung membuka halaman Pengaturan milik aplikasimu.

## Langkah 5: membaca kontak

```java title="MainActivity.java"
--8<-- "kontak-java/app/src/main/java/id/belajarandroid/kontakjava/MainActivity.java:87:93"
```

- **Content provider** adalah pintu untuk membaca data milik aplikasi lain. Kontak dibuka lewat alamat `CONTENT_URI`.
- `kolom` hanya meminta `_ID`. Nama dan nomor memang tidak dibutuhkan, jadi tidak diminta.
- `Cursor` mirip `ResultSet` di JDBC, dan harus ditutup. *try-with-resources* menutupnya otomatis.

!!! note "Sebaiknya di thread lain"
    Menghitung kontak biasanya cepat, jadi di sini ditulis langsung. Untuk membaca banyak data, pindahkan ke thread lain supaya layar tidak tersendat. Caranya ada di [Main thread, ExecutorService, dan Handler](../arsitektur/thread-dan-handler.md).

## Mengulang percobaan

Setelah izin dijawab, cara termudah untuk mengulang adalah mencopot aplikasinya, lalu menjalankannya lagi. Bisa juga lewat **Pengaturan → Aplikasi → Kontak Java → Izin**.

| Yang dicoba | Hasil yang benar |
|---|---|
| Ketuk tombol, pilih **Allow** | Jumlah kontak muncul |
| Pilih **Don't allow** sekali | Penjelasan muncul, tombolnya masih ada |
| Pilih **Don't allow** dua kali | Tombolnya menjadi **Buka Pengaturan** |
| Nyalakan izin di Pengaturan, lalu kembali | Jumlah kontak langsung muncul |

Di emulator baru, hasilnya 0 karena belum ada kontak. Tambahkan lewat aplikasi Contacts.

## Kebiasaan baik

- Minta izin saat dibutuhkan, bukan saat aplikasi baru dibuka.
- Minta sesedikit mungkin.
- Kalau ditolak, bagian lain aplikasi harus tetap bisa dipakai.
- Sebutkan alasannya dengan kalimat biasa, dan jangan berbohong.

## Kalau ada masalah

| Gejala | Penyebab dan solusinya |
|---|---|
| Dialog tidak pernah muncul | Izin belum ditulis di manifest, atau sudah ditolak dua kali |
| `SecurityException: Permission Denial` | Data dibaca sebelum izin diperiksa |
| `cannot find symbol: READ_CONTACTS` | Yang di-import adalah `Manifest` milik paket aplikasimu. Pakai `android.Manifest` |
| Layar tidak berubah setelah kembali dari Pengaturan | Pemeriksaannya ada di `onCreate`. Pindahkan ke `onResume` |

## Latihan

1. Tampilkan jumlah kontak yang diberi bintang. Petunjuknya: isi parameter ketiga `query` dengan `ContactsContract.Contacts.STARRED + " = 1"`.
2. Setelah izin diberikan, tampilkan juga tombol **Hitung ulang**.
3. Minta dua izin sekaligus dengan `RequestMultiplePermissions`. Hasilnya berupa `Map<String, Boolean>`.

## Ringkasan

- Izin berbahaya ditulis di manifest **dan** diminta saat aplikasi berjalan.
- `RequestPermission` menampilkan dialog dan mengirim jawabannya ke lambda.
- Setelah dua kali ditolak, arahkan ke Pengaturan.
- Periksa ulang di `onResume`, jangan mengingat jawaban lama.

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "kontak-java/app/src/main/java/id/belajarandroid/kontakjava/MainActivity.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "kontak-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "kontak-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "kontak-java/app/src/main/res/values/themes.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "kontak-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "kontak-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "kontak-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/kontak-java`](https://github.com/topekox/materi-android/tree/main/android/kontak-java).

## Referensi

- [Izin di Android](https://developer.android.com/guide/topics/permissions/overview)
- [Meminta izin saat aplikasi berjalan](https://developer.android.com/training/permissions/requesting)
- [Dasar content provider](https://developer.android.com/guide/topics/providers/content-provider-basics)
