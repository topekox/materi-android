# Proyek Mini: Halo Android

Saatnya menggabungkan semua materi di bab ini. Kita akan membuat aplikasi pertama, menjalankannya, mengubah teksnya, lalu menyimpannya ke GitHub.

![Aplikasi menampilkan teks Halo, Android!](../assets/images/persiapan/halo-sesudah.png){ width="270" }

Setelah menyelesaikan proyek ini, kamu bisa:

- membuat proyek Android dari template
- mengenali file yang penting
- mengubah kode dan melihat hasilnya
- menyimpan proyek Android ke GitHub

!!! info "Sebelum mulai"
    Kamu membutuhkan [Android Studio](instalasi-android-studio.md), [emulator atau HP](emulator-dan-perangkat-fisik.md), serta [Git](dasar-git.md) dan [akun GitHub](repository-di-github.md).

## 1. Membuat proyek

1. Di halaman Welcome, klik **New Project**. Kalau sedang membuka proyek lain, pilih **File → New → New Project**.
2. Pilih **Phone and large screens** di kiri, lalu **Empty Activity**, dan klik **Next**. Di versi Android Studio lain, kategorinya bisa bernama **Phone and Tablet**.

    ![Jendela New Project dengan kategori Phone and large screens dan template Empty Activity terpilih](../assets/images/persiapan/studio-wizard-template.png)

3. Isi seperti ini:

    | Kolom | Isi | Artinya |
    |---|---|---|
    | **Name** | `Halo Android` | Nama aplikasi |
    | **Package name** | `id.belajarandroid.halo` | Identitas unik aplikasi |
    | **Save location** | Folder pilihanmu | Tempat menyimpan proyek |
    | **Minimum SDK** | API 24 | Versi Android terendah yang didukung |

    Halaman isiannya tampak seperti ini. Nilai bawaannya, seperti `My Application`, tinggal diganti:

    ![Halaman isian New Project dengan kolom Name, Package name, Save location, dan Minimum SDK](../assets/images/persiapan/studio-wizard-isian.png)

4. Klik **Finish**, lalu tunggu sampai **Gradle sync** selesai.

Gradle adalah alat yang mengunduh library dan mengubah kode menjadi aplikasi. Sync pertama membutuhkan internet dan bisa memakan waktu beberapa menit.

!!! warning "Pilih Empty Activity"
    Jangan tertukar dengan **Empty Views Activity**. Template itu memakai XML, sedangkan jalur utama blog ini memakai Jetpack Compose.

## 2. Mengenal isi proyek

Panel **Android** di sebelah kiri menampilkan file proyek. Untuk sekarang, cukup kenali yang berikut:

| File | Kegunaannya |
|---|---|
| `MainActivity.kt` | Kode layar pertama |
| `AndroidManifest.xml` | Informasi aplikasi untuk sistem Android |
| `res/values/strings.xml` | Teks, termasuk nama aplikasi |
| `build.gradle.kts` (Module :app) | Pengaturan build dan daftar library |

Sisanya kita bahas di bab [Dasar Android](../dasar-android/index.md).

## 3. Menjalankan aplikasi

1. Pilih perangkat di bagian atas jendela.
2. Klik tombol **Run** (ikon segitiga hijau).

![Bagian atas Android Studio dengan pilihan perangkat, konfigurasi app, dan tombol Run](../assets/images/persiapan/pilih-perangkat-run.png){ width="480" }

Android Studio akan membuat aplikasi, memasangnya, lalu membukanya. Kalau berhasil, muncul pesan **Install successfully finished** di kanan bawah, dan tombol **Stop** berwarna merah di sebelah **Run** menandakan aplikasinya sedang berjalan:

![Android Studio setelah Run ditekan, dengan tombol Stop merah dan pesan Install successfully finished](../assets/images/persiapan/studio-halo-run.png)

Gambar itu diambil setelah teksnya diubah di langkah 4. Pada proyek baru, aplikasinya masih menampilkan teks bawaan:

![Aplikasi menampilkan teks Hello Android!](../assets/images/persiapan/halo-sebelum.png){ width="270" }

Selamat, aplikasi pertamamu sudah berjalan!

## 4. Mengubah teks

Buka `MainActivity.kt`, lalu cari fungsi `Greeting`:

```kotlin title="MainActivity.kt" hl_lines="4"
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}
```

Ganti baris yang disorot menjadi:

```kotlin
        text = "Halo, $name!",
```

Klik **Run** lagi. Sekarang aplikasi menampilkan **Halo, Android!** seperti gambar di awal artikel.

### Melihat desain tanpa menjalankan aplikasi

Hasil perubahan juga bisa dilihat langsung di Android Studio, tanpa emulator:

1. Buka `MainActivity.kt`.
2. Di kanan atas editor ada tiga ikon: **Code**, **Split**, dan **Design**. Klik yang tengah, **Split**.
3. Kalau muncul tulisan **Needs build**, klik ikon **Build & Refresh** di sebelahnya, lalu tunggu.

![Android Studio dalam mode Split: kode MainActivity.kt di kiri, gambar Halo, Android! di kanan](../assets/images/persiapan/studio-halo.png)

| Mode | Yang terlihat |
|---|---|
| **Code** | Kode saja |
| **Split** | Kode di kiri, desain di kanan |
| **Design** | Desain saja |

Gambar di kanan disebut **preview**. Asalnya dari fungsi `GreetingPreview` yang bertanda `@Preview` di bagian bawah file. Ubah teks di `Greeting`, dan gambarnya ikut berubah.

!!! note "Desain dibuat lewat kode"
    Di Compose, tombol dan teks tidak ditarik dengan mouse ke layar. Kita menulis kodenya di kiri, lalu melihat hasilnya di kanan. Cara menarik komponen dengan mouse ada di jalur Views/XML.

Preview hanya menggambar tampilan. Untuk mencoba aplikasi yang sebenarnya, tetap klik **Run**.

### Dari mana kata "Android" berasal?

Di dalam `MainActivity`, fungsi `Greeting` dipanggil seperti ini:

```kotlin title="MainActivity.kt" hl_lines="2"
Greeting(
    name = "Android",
    modifier = Modifier.padding(innerPadding)
)
```

Nilai `"Android"` dikirim ke `name`, lalu `$name` di dalam teks diganti dengan nilai itu. Kalau diubah menjadi `name = "Budi"`, hasilnya:

![Aplikasi menampilkan teks Halo, Budi!](../assets/images/persiapan/halo-budi.png){ width="270" }

Kamu belum perlu memahami semua kodenya. Kotlin dibahas di [Bab 2](../kotlin/index.md), dan Compose di [Bab 4](../compose/index.md).

## 5. Menyimpan ke Git

Buka terminal di folder proyek, atau pakai tab **Terminal** di Android Studio. Lalu jalankan:

```bash
git init
git status --short
```

```text
?? .gitignore
?? app/
?? build.gradle.kts
?? gradle.properties
?? gradle/
?? gradlew
?? gradlew.bat
?? settings.gradle.kts
```

Folder `build/` dan `.gradle/` tidak muncul karena sudah tercantum di `.gitignore`. Kalau kamu juga melihat folder `.idea/`, isinya adalah pengaturan proyek Android Studio.

Simpan commit pertama:

```bash
git add .
git commit -m "Buat proyek Halo Android"
```

## 6. Mengirim ke GitHub

Buat repository **kosong** bernama `halo-android` di GitHub, seperti di artikel [Repository di GitHub](repository-di-github.md#membuat-repository). Lalu ganti `NAMA-AKUN` dan jalankan:

```bash
git remote add origin https://github.com/NAMA-AKUN/halo-android.git
git push -u origin main
```

Muat ulang halaman repository. Kalau file proyek sudah terlihat, proyek mini ini selesai.

## Masalah yang sering muncul

??? question "Gradle sync gagal"
    Biasanya karena internet terputus saat mengunduh library. Periksa koneksi, lalu pilih **File → Sync Project with Gradle Files**.

??? question "Unresolved reference"
    Ada nama yang salah ketik. Misalnya, `$nama` padahal parameternya bernama `name` akan menghasilkan:

    ```text
    Unresolved reference 'nama'.
    ```

    Angka di depan pesan menunjukkan baris dan kolom yang perlu diperiksa.

??? question "Tombol Run tidak bisa diklik"
    Tunggu sampai Gradle sync selesai, dan pastikan konfigurasi **app** serta perangkat sudah terpilih.

??? question "src refspec main does not match any"
    Belum ada commit, atau nama branch-nya bukan `main`. Periksa dengan `git status`. Untuk mengganti nama branch, jalankan `git branch -M main`.

## Tantangan

1. Tampilkan namamu sendiri.
2. Ubah nama aplikasi di `strings.xml`, lalu lihat hasilnya di daftar aplikasi.
3. Simpan setiap perubahan dalam commit terpisah, lalu kirim ke GitHub.

??? success "Petunjuk nomor 2"
    Ubah teks di antara tag berikut, lalu jalankan lagi aplikasinya:

    ```xml title="res/values/strings.xml"
    <string name="app_name">Aplikasi Pertamaku</string>
    ```

## Daftar periksa

- [ ] Aplikasi berjalan di emulator atau HP
- [ ] Teks sudah berubah menjadi "Halo"
- [ ] Proyek sudah di-commit
- [ ] Proyek sudah terlihat di GitHub

Bab 1 selesai. Berikutnya, kita belajar bahasa pemrogramannya di [Bab 2: Kotlin](../kotlin/index.md).

## Kode lengkap

Hasil akhir proyek ini:

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "app/src/main/java/id/belajarandroid/halo/MainActivity.kt"
    ```

## Referensi

- [Membuat proyek Android](https://developer.android.com/studio/projects/create-project)
- [Membuat aplikasi Android pertama](https://developer.android.com/codelabs/basic-android-kotlin-compose-first-app)
