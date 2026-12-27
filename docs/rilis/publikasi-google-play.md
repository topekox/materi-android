# Publikasi ke Google Play

Kalkulator sudah diuji, diberi nomor versi, dan ditandatangani. File `.aab`-nya siap. Artikel ini menjelaskan jalan dari file itu sampai aplikasinya bisa diunduh orang lain.

Bagian terbesarnya bukan kode, melainkan pilihan, formulir, dan menunggu. Jadi kenali dulu semuanya sebelum membayar apa pun.

!!! info "Aturan diperiksa 27 Desember 2026"
    Artikel ini ditulis dari dokumentasi resmi Google. Kami tidak menerbitkan Kalkulator, jadi tidak ada screenshot Play Console. Aturan dan nama menunya sering berubah, jadi periksa tautan di [Referensi](#referensi) sebelum mulai.

## 1. Perlukah Google Play?

Ada beberapa cara membagikan aplikasi:

| Cara | Biaya | Cocok untuk |
|---|---|---|
| Pasang lewat Android Studio atau `adb` | Gratis | HP sendiri |
| Akun distribusi terbatas | Gratis | Teman, keluarga, teman sekelas, sampai 50 HP |
| Google Play | US$25, sekali bayar | Semua orang |

Kalau kamu masih belajar, dua cara pertama sudah cukup. Aplikasi untuk portofolio juga bisa dibagikan sebagai kode di GitHub, lengkap dengan screenshot.

### Verifikasi developer di Indonesia

Android mulai mewajibkan setiap aplikasi terdaftar atas nama developer yang jelas. Tujuannya mempersulit penyebar aplikasi berbahaya.

- **Sejak 30 September 2026**, pemeriksaan ini berlaku di Brasil, **Indonesia**, Singapura, dan Thailand. Yang diperiksa adalah pemasangan dari toko aplikasi yang ikut serta, seperti Google Play, Galaxy Store, GetApps, OPPO App Market, dan V-Appstore.
- **Pada 2027**, pemeriksaan ini diperluas ke semua negara dan semua aplikasi.
- **Memasang lewat `adb` atau Android Studio tidak terpengaruh**, jadi kamu tetap bebas belajar dan mencoba.

Kalau menerbitkan lewat Google Play, verifikasi dan pendaftaran aplikasinya termasuk di dalam prosesnya. Kalau hanya ingin berbagi dengan teman, buat **akun distribusi terbatas** di Android Developer Console. Akun ini tidak meminta KTP, tetapi membutuhkan akun Google dengan verifikasi 2 langkah dan profil pembayaran.

## 2. Gambaran perjalanannya

```mermaid
flowchart TD
    A[Buat akun developer] --> B[Buat aplikasi di Play Console]
    B --> C[Isi halaman toko dan formulir]
    C --> D[Pengujian tertutup<br/>12 penguji, 14 hari]
    D --> E[Ajukan akses produksi]
    E --> F[Terbit di Google Play]
```

Yang paling sering mengejutkan pemula adalah pengujian tertutup. Akun **pribadi** yang dibuat setelah 13 November 2023 wajib melakukannya, jadi aplikasi pertamamu tidak bisa terbit di hari yang sama.

## 3. Membuat akun developer

Yang perlu disiapkan:

- Usia minimal 18 tahun.
- Akun Google. Sebaiknya buat yang khusus, bukan akun pribadi sehari-hari.
- Kartu debit atau kredit untuk biaya US$25. Kartu prabayar tidak diterima.
- Dokumen identitas resmi atas namamu.
- HP Android untuk verifikasi perangkat (akun pribadi).

Pendaftarannya di [play.google.com/console](https://play.google.com/console). Ada dua jenis akun:

| | Pribadi | Organisasi |
|---|---|---|
| Untuk | Pelajar, hobi, perorangan | Perusahaan, lembaga |
| Syarat tambahan | Pengujian tertutup, verifikasi HP | Nomor D-U-N-S, dokumen organisasi |

!!! warning "Sebagian datamu tampil ke publik"
    Setelah diverifikasi, nama resmi dan email developer bisa dilihat pengguna di Google Play. Alamatmu juga bisa ikut tampil, tergantung jenis akun dan apakah aplikasimu menghasilkan uang. Baca keterangan di setiap kolom sebelum mengisinya, dan pakai email khusus untuk aplikasi.

    Nama dan dokumennya harus asli. Kalau tidak valid, biaya pendaftarannya tidak dikembalikan.

## 4. Menyiapkan halaman toko

Siapkan bahannya di komputer dulu. Play Console tinggal menjadi tempat menyalin.

![Ilustrasi halaman toko: gambar unggulan, ikon dan nama, screenshot, deskripsi singkat, dan deskripsi lengkap](../assets/images/rilis/halaman-toko.svg)

### Gambar

| Gambar | Ukuran | Format |
|---|---|---|
| Ikon | 512 x 512 piksel, paling besar 1 MB | PNG 32-bit |
| Gambar unggulan | 1024 x 500 piksel | JPEG atau PNG tanpa transparansi |
| Screenshot HP | 2 sampai 8 gambar, sisi 320 sampai 3.840 piksel | JPEG atau PNG |

Sisi panjang screenshot tidak boleh lebih dari 2,3 kali sisi pendeknya. Emulator di blog ini menghasilkan 1080 x 2400, yaitu 2,2 kali, jadi bisa langsung dipakai.

!!! tip "Ganti ikon template"
    Ikon robot bawaan Android Studio membuat aplikasimu tidak bisa dibedakan dari ribuan percobaan lain. Kita membuat ikon sendiri di proyek mini bab ini.

### Teks

| Kolom | Batas | Contoh untuk Kalkulator |
|---|---|---|
| Nama | 30 huruf | Kalkulator Sederhana |
| Deskripsi singkat | 80 huruf | Kalkulator dengan angka besar dan tema gelap. Tanpa iklan, tanpa internet. |
| Deskripsi lengkap | 4.000 huruf | Lihat di bawah |

```text title="Deskripsi lengkap"
Kalkulator sederhana untuk hitungan sehari-hari.

- Tambah, kurang, kali, dan bagi, dengan urutan hitung yang benar
- Angka besar yang mudah dibaca
- Tema terang dan gelap
- Bisa dipakai mendatar
- Tanpa iklan dan tanpa akun

Aplikasi ini bekerja tanpa internet dan tidak mengumpulkan data apa pun.
```

Tulis hanya yang benar-benar ada. Jangan mengulang kata kunci atau menulis "aplikasi terbaik nomor 1", karena bisa membuat aplikasinya ditangguhkan. Jangan juga memakai logo atau nama milik orang lain.

## 5. Kebijakan privasi

Setiap aplikasi wajib punya kebijakan privasi, **termasuk yang tidak mengumpulkan data**. Bentuknya halaman web yang bisa dibuka siapa saja, dan tautannya juga harus ada di dalam aplikasi.

Contoh untuk Kalkulator:

```text title="Kebijakan Privasi Kalkulator Sederhana"
Kebijakan Privasi Kalkulator Sederhana
Berlaku sejak: (tanggal)

Aplikasi ini dibuat oleh (nama developer).

Data yang dikumpulkan
Tidak ada. Hitungan yang kamu ketik hanya diproses di HP-mu
dan tidak dikirim ke mana pun. Aplikasi ini tidak meminta izin
internet, tidak memuat iklan, dan tidak memakai layanan pelacak.

Kontak
Pertanyaan bisa dikirim ke (email developer).
```

Halaman ini bisa ditaruh gratis di GitHub Pages, seperti blog ini. Untuk aplikasi yang menyimpan data pengguna, seperti Buku Tamu, isinya harus jauh lebih lengkap: data apa, untuk apa, disimpan di mana, dan cara menghapusnya.

!!! note "Bukan nasihat hukum"
    Contoh di atas hanya titik awal. Kalau aplikasimu mengolah data orang lain, mintalah bantuan yang mengerti hukum.

## 6. Mengisi formulir

Masuk ke Play Console, klik **Create app**, lalu isi nama, nama package, bahasa, jenis (aplikasi atau game), dan gratis atau berbayar. Setelah itu, halaman **Dashboard** menampilkan daftar tugas.

Jawaban untuk Kalkulator:

| Formulir | Pertanyaannya | Jawaban |
|---|---|---|
| **Ads** | Ada iklan? | Tidak |
| **Data safety** | Data apa yang dikumpulkan atau dibagikan? | Tidak ada |
| **Content rating** | Ada kekerasan, judi, dan sejenisnya? | Tidak |
| **Target audience** | Untuk usia berapa? | Pilih sesuai tujuanmu |

Data yang hanya diolah di dalam HP tidak perlu dilaporkan di **Data safety**. Yang harus dilaporkan adalah data yang **keluar dari HP**, termasuk yang dikirim library. Jadi, aplikasi dengan Firebase hampir pasti punya sesuatu untuk dilaporkan.

Kalau target usianya mencakup anak-anak, aturan tambahan berlaku. Jangan memilihnya hanya supaya jangkauannya luas.

!!! danger "Jawab dengan jujur"
    Kamu bertanggung jawab atas jawabannya, termasuk untuk library yang kamu pakai. Jawaban yang salah bisa membuat aplikasi ditolak atau ditangguhkan.

## 7. Mengunggah versi pertama

Google Play punya beberapa jalur. Setiap jalur menjangkau lebih banyak orang:

| Jalur | Siapa yang mendapat | Kapan bisa dipakai |
|---|---|---|
| **Internal testing** | Sampai 100 orang pilihanmu | Langsung |
| **Closed testing** | Penguji yang kamu undang | Setelah formulir lengkap |
| **Open testing** | Siapa saja yang mau mencoba | Setelah mendapat akses produksi |
| **Production** | Semua orang | Setelah mendapat akses produksi |

Mulai dari **Internal testing**, karena hampir tidak ada syaratnya:

1. Buka **Test and release > Testing > Internal testing**, lalu klik **Create new release**.
2. Unggah `app-release.aab` dari [artikel sebelumnya](penandatanganan.md#4-membuat-apk-dan-app-bundle).
3. Tulis catatan rilis, paling panjang 500 huruf. Contohnya: "Perbaikan: riwayat hitungan tidak lagi menampilkan koma di akhir angka."
4. Klik **Next**, periksa peringatannya, lalu mulai rilisnya.
5. Tambahkan email penguji, dan kirim tautan yang diberikan.

Untuk pengunggahan pertama, biarkan Google membuatkan kunci aplikasinya. Kunci dari artikel sebelumnya otomatis menjadi kunci unggahmu.

### Syarat file yang diunggah

| Syarat | Kalkulator |
|---|---|
| Berbentuk App Bundle | `app-release.aab` |
| `targetSdk` 36 atau lebih baru (sejak 31 Agustus 2026) | 37 |
| `versionCode` belum pernah dipakai | 2 |
| Bukan tanda tangan debug | Kunci rilis sendiri |

## 8. Pengujian tertutup

Untuk akun pribadi baru, syaratnya:

- Paling sedikit **12 penguji** ikut serta.
- Mereka bertahan **14 hari berturut-turut**.

Penguji yang keluar di tengah jalan tidak dihitung, jadi undang lebih dari 12. Teman, keluarga, dan teman sekelas boleh ikut. Beri tahu mereka tiga hal: cara memasangnya, apa yang perlu dicoba, dan bahwa mereka harus tetap terdaftar selama 14 hari.

Setelah itu, tombol **Apply for production** di Dashboard bisa dipakai. Google bertanya tentang jalannya pengujian, jadi catat masukan dan perbaikanmu sejak hari pertama.

!!! warning "Jangan membeli penguji"
    Google menanyakan bagaimana kamu mencari penguji dan apakah mereka benar-benar memakai aplikasinya. Dua belas orang yang sungguh mencoba juga jauh lebih berguna untukmu.

## 9. Terbit dan sesudahnya

Peninjauan bisa memakan waktu sampai tujuh hari, atau lebih lama dalam kasus tertentu. Kalau ditolak, baca alasannya, perbaiki, lalu kirim lagi.

Untuk setiap pembaruan:

1. Naikkan `versionCode` dan `versionName`.
2. Jalankan semua test, lalu coba versi rilisnya.
3. Buat `.aab` dengan kunci yang sama.
4. Unggah ke jalur pengujian dulu, baru ke produksi.
5. Rilis bertahap, misalnya ke 10% pengguna, supaya masalah tidak langsung mengenai semua orang. Pilihan ini hanya ada untuk pembaruan, bukan rilis pertama.

Setelah terbit, pantau dua hal di Play Console: laporan crash di **Android vitals**, dan ulasan pengguna.

## Daftar periksa

- [ ] Semua test lolos, dan versi rilis sudah dicoba
- [ ] Ikon bukan bawaan template
- [ ] Kunci dan kata sandinya punya cadangan
- [ ] Ikon 512 x 512, gambar unggulan, dan minimal dua screenshot
- [ ] Nama, deskripsi singkat, dan deskripsi lengkap
- [ ] Kebijakan privasi bisa dibuka di web dan dari dalam aplikasi
- [ ] Jawaban Data safety sesuai dengan isi aplikasinya
- [ ] Minimal 12 calon penguji

## Pertanyaan yang sering muncul

??? question "Bisakah menerbitkan tanpa membayar?"
    Tidak di Google Play. Untuk berbagi dengan sampai 50 HP, akun distribusi terbatas gratis.

??? question "Package saya memakai id.belajarandroid. Boleh?"
    Untuk belajar boleh, untuk terbit jangan. Setiap nama package hanya bisa dimiliki satu aplikasi. Pakai namamu sendiri, misalnya `io.github.namakamu.kalkulator`, dan tentukan sebelum rilis pertama karena tidak bisa diganti.

??? question "Kunci unggah saya hilang. Apa yang harus dilakukan?"
    Minta penggantian di halaman **App signing** di Play Console. Kunci aplikasinya disimpan Google, jadi aplikasimu tetap bisa diperbarui.

??? question "Bolehkah menerbitkan aplikasi contoh dari blog ini?"
    Pakai sebagai bahan belajar, lalu kembangkan sampai punya kegunaan dan tampilannya sendiri. Aplikasi yang isinya sama dengan banyak aplikasi lain berisiko ditolak.

## Latihan

1. Tulis deskripsi singkat untuk Daftar Tugas dari [Bab 7](../proyek/daftar-tugas.md), paling panjang 80 huruf.
2. Data apa yang harus dilaporkan Buku Tamu di **Data safety**?
3. Temanmu ingin mencoba aplikasimu besok, sedangkan kamu belum punya akun developer. Apa pilihannya?

??? tip "Jawaban"
    1. Contoh: "Catat tugas dan dapatkan pengingatnya, bahkan setelah HP dinyalakan ulang."
    2. Setidaknya email, nama, dan pesan pengguna, karena semuanya dikirim ke Firebase. Periksa juga panduan Data safety dari Firebase untuk data yang dikirim library-nya.
    3. Pasang langsung lewat Android Studio dengan kabel, atau buat akun distribusi terbatas yang gratis.

## Ringkasan

- Google Play bukan satu-satunya cara. Untuk belajar, pemasangan langsung sudah cukup.
- Akun pribadi baru perlu 12 penguji selama 14 hari sebelum terbit.
- Siapkan gambar, teks, dan kebijakan privasi sebelum membuka Play Console.
- Jawab formulir dengan jujur, terutama tentang data.

Berikutnya, kita kerjakan bagian yang bisa dilakukan tanpa akun: ikon, gambar toko, dan file rilis yang lengkap untuk Kalkulator.

## Referensi

- [Memulai Play Console](https://support.google.com/googleplay/android-developer/answer/6112435)
- [Syarat pengujian untuk akun pribadi baru](https://support.google.com/googleplay/android-developer/answer/14151465)
- [Membuat dan menyiapkan aplikasi](https://support.google.com/googleplay/android-developer/answer/9859152)
- [Gambar untuk halaman toko](https://support.google.com/googleplay/android-developer/answer/9866151)
- [Menyiapkan aplikasi untuk peninjauan](https://support.google.com/googleplay/android-developer/answer/9859455)
- [Formulir Data safety](https://support.google.com/googleplay/android-developer/answer/10787469)
- [Syarat target API](https://support.google.com/googleplay/android-developer/answer/11926878)
- [Verifikasi developer Android](https://developer.android.com/developer-verification/guides)
- [Akun distribusi terbatas](https://developer.android.com/developer-verification/guides/limited-distribution)
