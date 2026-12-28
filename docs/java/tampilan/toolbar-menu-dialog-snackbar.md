# Toolbar, Menu, Dialog, dan Snackbar

Aplikasi biasanya punya bilah judul, menu, pertanyaan sebelum menghapus, dan pesan singkat setelahnya. Kita pakai semuanya di aplikasi daftar bacaan:

=== "Menu"

    ![Menu berisi Urutkan dan Hapus semua](../../assets/images/java/bacaan-menu.png){ width="270" }

=== "Dialog isian"

    ![Dialog Tambah buku dengan kolom judul](../../assets/images/java/bacaan-dialog.png){ width="270" }

=== "Konfirmasi"

    ![Dialog konfirmasi Hapus semua](../../assets/images/java/bacaan-hapus.png){ width="270" }

=== "Snackbar"

    ![Snackbar Daftar dikosongkan dengan tombol Urungkan](../../assets/images/java/bacaan-snackbar.png){ width="270" }

**Yang akan kamu pelajari:**

- memasang toolbar dan menu
- meminta isian dan konfirmasi lewat dialog
- memberi kesempatan membatalkan lewat Snackbar
- mengetahui batas dialog biasa saat HP diputar

## Menyiapkan proyek

Buat proyek **Empty Views Activity** bernama `Daftar Bacaan` dengan package `id.belajarandroid.daftarbacaan`, lalu aktifkan View Binding seperti di [artikel sebelumnya](widget-dan-view-binding.md).

Daftarnya kita tampilkan dulu di satu `TextView`. Cara yang benar untuk daftar panjang dibahas di artikel berikutnya.

Selain layout layar, nanti ada `dialog_tambah.xml` untuk isi dialog dan folder `menu`:

![Daftar file proyek Daftar Bacaan di panel Android, dengan folder layout dan menu](../../assets/images/java/studio-daftar-bacaan-java-file.png)

## Toolbar

`MaterialToolbar` adalah View biasa yang diletakkan paling atas:

```xml title="layout/activity_main.xml"
--8<-- "daftar-bacaan-java/app/src/main/res/layout/activity_main.xml:11:16"
```

Tema proyek berakhiran `NoActionBar`, jadi tidak ada bilah judul bawaan yang menumpuk.

## Menu

Isi menu ditulis di `res/menu/menu_utama.xml`:

```xml title="menu/menu_utama.xml"
--8<-- "daftar-bacaan-java/app/src/main/res/menu/menu_utama.xml:1:21"
```

| `showAsAction` | Letaknya |
|---|---|
| `ifRoom` | Di toolbar kalau muat, kalau tidak masuk ke menu ⋮ |
| `always` | Selalu di toolbar |
| `never` | Selalu di menu ⋮ |

Tampilkan ikon hanya untuk tindakan yang paling sering dipakai. `title` tetap wajib, karena dibacakan oleh TalkBack.

Ikon dibuat lewat klik kanan `res` > **New > Vector Asset**.

Semua pilihan ditangani satu method:

```java title="MainActivity.java"
--8<-- "daftar-bacaan-java/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java:55:68"
```

Method itu didaftarkan di `onCreate` dengan `binding.bilahAtas.setOnMenuItemClickListener(this::saatMenuDipilih)`. Nilai `true` berarti pilihan sudah ditangani.

Keadaan menu diatur dari satu tempat, bersama isi daftarnya:

```java title="MainActivity.java"
--8<-- "daftar-bacaan-java/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java:70:80"
```

**Hapus semua** tidak bisa ditekan saat daftarnya kosong. Urutan asli tidak diubah, karena yang diurutkan hanya salinannya.

!!! note "Menemukan setSupportActionBar di proyek lain?"
    Cara itu menjadikan toolbar sebagai app bar milik Activity, dan menunya dibuat di `onCreateOptionsMenu`. Keduanya masih bekerja. Untuk satu toolbar di satu layar, cara di atas lebih pendek.

Karena menunya dipasang lewat `app:menu` di layout, ikon tambah dan ⋮ langsung terlihat di preview:

![activity_main.xml proyek Daftar Bacaan di mode Split dengan toolbar dan menunya](../../assets/images/java/studio-daftar-bacaan-java.png)

## Dialog dengan isian

```java title="MainActivity.java"
--8<-- "daftar-bacaan-java/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java:87:113"
```

- `DialogTambahBinding` berasal dari `dialog_tambah.xml`, dibuat oleh View Binding.
- `null` di tombol **Batal** berarti "tutup saja".
- Tombol **Simpan** hanya aktif kalau judulnya tidak kosong. `getButton` baru bisa dipanggil setelah `show()`.

## Dialog konfirmasi

```java title="MainActivity.java"
--8<-- "daftar-bacaan-java/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java:115:122"
```

Tulis tombolnya dengan kata kerja, seperti **Hapus**. "Ya" dan "OK" memaksa pengguna membaca ulang pertanyaannya.

## Snackbar

```java title="MainActivity.java"
--8<-- "daftar-bacaan-java/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java:124:135"
```

Snackbar muncul di bawah lalu hilang sendiri. Daftar lama disimpan di variabel, dan **Urungkan** memasukkannya lagi. Dengan `addAll`, buku yang ditambahkan selama Snackbar masih tampil tidak ikut hilang.

| Cara memberi tahu | Kapan dipakai |
|---|---|
| Snackbar | Hasil tindakan, terutama yang bisa dibatalkan |
| Dialog | Butuh jawaban sebelum lanjut |
| `Toast` | Pesan singkat tanpa tombol |

!!! tip "Konfirmasi atau Urungkan?"
    Biasanya cukup salah satu. Di sini keduanya dipasang supaya kamu bisa mencobanya. Di artikel berikutnya hanya tersisa **Urungkan**, karena lebih cepat bagi pengguna.

## Percobaan

| Langkah | Hasil |
|---|---|
| Tambah "Laut Biru", lalu "Angin Timur" | Tampil sesuai urutan masuk |
| Pilih **Urutkan A–Z** | "Angin Timur" pindah ke atas |
| Putar HP | Daftar dan urutannya tetap |
| **Hapus semua > Hapus > Urungkan** | Daftar kembali |
| Buka dialog Tambah, lalu putar HP | Dialognya hilang |

Percobaan terakhir bukan salah langkah. Dialog biasa menempel pada Activity, dan Activity dibuang saat HP diputar. Logcat pun mencatatnya:

```text
android.view.WindowLeaked: Activity id.belajarandroid.daftarbacaan.MainActivity has leaked window
```

Aplikasinya tidak berhenti, tetapi judul yang sedang diketik hilang. Solusinya `DialogFragment`, yang dibahas di [Fragment dan navigasi](fragment-dan-navigasi.md).

## Kalau ada masalah

- **Dua bilah judul:** tema belum memakai `NoActionBar`.
- **Menu tidak bereaksi:** listener dipasang di toolbar lain, atau method mengembalikan `false`.
- **`NullPointerException` di `getButton`:** dialog dibuat dengan `create()` tetapi belum ditampilkan.
- **`BadTokenException`:** dialog ditampilkan setelah Activity ditutup.

## Latihan

1. Tambahkan menu **Hapus yang terakhir** dengan Snackbar **Urungkan**.
2. Tolak judul yang sudah ada di daftar.

??? success "Petunjuk"
    1. Simpan hasil `daftar.remove(daftar.size() - 1)`, lalu tambahkan lagi di `setAction`.
    2. Di `onTextChanged`, aktifkan **Simpan** hanya kalau `!daftar.contains(judul)`.

## Ringkasan

- Menu ditulis di XML dan ditangani lewat satu listener.
- Dialog untuk pertanyaan, Snackbar untuk hasil.
- Dialog biasa hilang saat HP diputar.

Berikutnya: [RecyclerView](recyclerview.md).

## Kode lengkap

??? example "MainActivity.java"
    ```java title="MainActivity.java"
    --8<-- "daftar-bacaan-java/app/src/main/java/id/belajarandroid/daftarbacaan/MainActivity.java"
    ```

??? example "layout/activity_main.xml"
    ```xml title="layout/activity_main.xml"
    --8<-- "daftar-bacaan-java/app/src/main/res/layout/activity_main.xml"
    ```

??? example "layout/dialog_tambah.xml"
    ```xml title="layout/dialog_tambah.xml"
    --8<-- "daftar-bacaan-java/app/src/main/res/layout/dialog_tambah.xml"
    ```

??? example "menu/menu_utama.xml"
    ```xml title="menu/menu_utama.xml"
    --8<-- "daftar-bacaan-java/app/src/main/res/menu/menu_utama.xml"
    ```

??? example "values/strings.xml"
    ```xml title="values/strings.xml"
    --8<-- "daftar-bacaan-java/app/src/main/res/values/strings.xml"
    ```

??? example "values/themes.xml"
    ```xml title="values/themes.xml"
    --8<-- "daftar-bacaan-java/app/src/main/res/values/themes.xml"
    ```

??? example "drawable/ic_tambah.xml"
    ```xml title="drawable/ic_tambah.xml"
    --8<-- "daftar-bacaan-java/app/src/main/res/drawable/ic_tambah.xml"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "daftar-bacaan-java/app/src/main/AndroidManifest.xml"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "daftar-bacaan-java/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "daftar-bacaan-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/daftar-bacaan-java`](https://github.com/topekox/materi-android/tree/main/android/daftar-bacaan-java).

## Referensi

- [Set up the app bar](https://developer.android.com/develop/ui/views/components/appbar/setting-up)
- [Add menus](https://developer.android.com/develop/ui/views/components/menus)
- [Dialogs](https://developer.android.com/develop/ui/views/components/dialogs)
- [Build and display a pop-up message](https://developer.android.com/develop/ui/views/notifications/snackbar/showing)
