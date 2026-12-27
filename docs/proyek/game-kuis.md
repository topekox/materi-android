# Game Kuis

Kita membuat game kuis: pemain masuk dengan akunnya, menjawab 10 soal yang diambil dari server, berlomba dengan waktu, lalu melihat namanya di papan peringkat.

=== "Beranda"

    ![Beranda dengan tombol Mulai dan papan peringkat berisi Ani, Budi, dan Citra](../assets/images/proyek/kuis-beranda.png){ width="270" }

=== "Soal"

    ![Soal pertama dengan empat pilihan jawaban dan sisa waktu 12 detik](../assets/images/proyek/kuis-soal.png){ width="270" }

=== "Pembahasan"

    ![Jawaban salah berwarna merah, jawaban benar berwarna biru, dan penjelasannya di bawah](../assets/images/proyek/kuis-salah.png){ width="270" }

=== "Hasil"

    ![Skor 1430, 9 dari 10 soal benar](../assets/images/proyek/kuis-hasil.png){ width="270" }

=== "Gelap"

    ![Beranda dengan tema gelap](../assets/images/proyek/kuis-gelap.png){ width="270" }

=== "Mendatar"

    ![Soal dengan HP mendatar, pilihannya dua kolom](../assets/images/proyek/kuis-datar.png){ width="572" }

**Yang akan kamu pelajari:**

- memisahkan aturan main dari layar dan dari Firebase
- membuat timer yang tetap tepat saat HP diputar atau aplikasinya ditinggal
- menyimpan soal di server, dan menjaga papan peringkat dengan Security Rules
- mengetahui kecurangan mana yang bisa dicegah, dan mana yang tidak

Materi yang dipakai:

| Bagian aplikasi | Materi |
|---|---|
| Masuk dan daftar | [Authentication](../api-firebase/authentication.md) |
| Soal dan papan peringkat | [Realtime Database](../api-firebase/realtime-database.md) |
| Emulator Firebase | [Buku Tamu](../api-firebase/proyek-buku-tamu.md) |
| Keadaan layar | [State dan ViewModel](../compose/state-dan-viewmodel.md) |
| Berpindah layar | [Navigasi](../compose/navigasi.md) |

Semuanya cukup dengan paket Firebase gratis (Spark).

## Rancangan

```mermaid
flowchart TD
    A[Memuat soal] --> B[Soal tampil, waktu berjalan]
    A -->|gagal| E[Coba lagi]
    E --> A
    B -->|dijawab atau waktu habis| C[Pembahasan]
    C -->|masih ada soal| B
    C -->|soal terakhir| D[Hasil, skor disimpan]
    D -->|main lagi| A
```

Aturan mainnya:

| Hal | Aturan |
|---|---|
| Jumlah soal | 10, diambil acak dari server |
| Waktu | 15 detik untuk setiap soal |
| Jawaban benar | 100 + 5 untuk setiap detik yang tersisa |
| Salah atau waktu habis | 0 |
| Skor tertinggi yang mungkin | 10 × (100 + 5 × 15) = 1750 |
| Papan peringkat | Skor terbaik setiap pemain, 10 teratas |

Saat pembahasan tampil, waktunya berhenti. Pemain boleh membaca dengan tenang.

## 1. Menyiapkan proyek

Buat proyek **Empty Activity** bernama `Game Kuis` dengan package `id.belajarandroid.kuis`. Library-nya sama dengan [Buku Tamu](../api-firebase/proyek-buku-tamu.md), tanpa Cloud Messaging dan DataStore.

Satu proyek Firebase boleh berisi beberapa aplikasi. Di konsol, buka proyek yang sudah ada, tambahkan aplikasi Android dengan package di atas, lalu taruh `google-services.json` yang baru di folder `app`. Langkahnya sama dengan [Mendaftarkan aplikasi Android](../api-firebase/mengenal-firebase.md#2-mendaftarkan-aplikasi-android).

Di pengaturan proyek, kedua aplikasinya sekarang berdampingan. Klik **Game Kuis** dulu sebelum mengunduh `google-services.json`, supaya tidak tertukar dengan milik Buku Tamu:

![Bagian Your apps berisi Buku Tamu dan Game Kuis, dengan tautan google-services.json](../assets/images/proyek/kuis-konsol-aplikasi.png)

Kode akunnya disalin dari Buku Tamu: `AkunViewModel.kt`, `KesalahanAkun.kt`, dan `LayarAkun.kt`. `AkunRepository.kt` lebih pendek karena di sini tidak ada hapus akun.

![Panel Android memperlihatkan file proyek Game Kuis](../assets/images/proyek/studio-game-kuis-file.png)

## 2. Soal di server

Soal disimpan di Realtime Database, bukan di dalam aplikasi. Kamu bisa menambah atau memperbaiki soal tanpa merilis versi baru.

```json title="soal.json (soal pertama)"
{
--8<-- "game-kuis/soal.json:2:10"
  }
}
```

`kunci` adalah nomor pilihan yang benar, dimulai dari 0.

Data dari server bisa saja salah ketik. Soal yang kuncinya tidak cocok dengan pilihannya dilewati, supaya satu soal rusak tidak menghentikan permainan:

```kotlin title="KuisRepository.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/KuisRepository.kt:98:110"
```

### Mengacak tanpa merusak kunci

```kotlin title="Soal.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/Soal.kt:14:20"
```

Kalau hanya pilihannya yang diacak, `kunci` menunjuk ke jawaban yang salah. Karena itu nomornya dicari lagi setelah diacak.

## 3. Aturan main

Semua aturan ada di satu class yang tidak mengenal Android maupun Firebase:

```kotlin title="Permainan.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/Permainan.kt:9:35"
```

`Permainan` tidak pernah diubah. Setiap `jawab` dan `lanjut` menghasilkan salinan baru, jadi keadaan lama tidak mungkin rusak di tengah jalan.

Dua baris penjaga di dalamnya mencegah masalah yang sering terjadi:

- jari mengetuk dua pilihan hampir bersamaan: hanya yang pertama dihitung
- tombol **Lanjut** diketuk dua kali: soal berikutnya tidak terlewati

## 4. Timer yang tepat

Cara yang terlihat mudah adalah mengurangi angka setiap detik. Masalahnya, `delay(1000)` berarti "minimal 1 detik". Keterlambatannya menumpuk, dan hitungannya bisa berhenti saat HP tidur.

Cara yang benar: catat **kapan waktunya habis**, lalu bandingkan dengan jam.

```kotlin title="KuisViewModel.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/KuisViewModel.kt:100:111"
```

Coroutine hanya bertugas memeriksa. Kalau aplikasinya ditinggal selama 20 detik, begitu dibuka lagi selisihnya sudah lewat, dan soalnya dihitung habis waktu:

![Soal keempat bertuliskan 0 detik dan Waktu habis](../assets/images/proyek/kuis-habis.png){ width="270" }

Jamnya memakai `SystemClock.elapsedRealtime()`, yaitu lamanya HP menyala. Jam biasa bisa diubah di Pengaturan, sehingga pemain bisa "memundurkan" waktu.

Karena timer ada di ViewModel, memutar HP tidak mengulangnya dari awal.

### Ketukan di detik terakhir

```kotlin title="KuisViewModel.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/KuisViewModel.kt:79:83"
```

Timer memeriksa setiap 0,1 detik. Di sela-selanya, pemain masih bisa mengetuk walaupun waktunya sudah lewat, jadi `jawab` ikut memeriksa jam.

### Hemat menggambar

`sisaWaktu` berubah sepuluh kali per detik. Kalau dibaca di `LayarKuis`, seluruh layar ikut digambar ulang. Karena itu yang dikirim adalah **fungsinya**, `() -> Long`, dan hanya bagian timer yang membacanya:

```kotlin title="LayarKuis.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/LayarKuis.kt:159:182"
```

## 5. Menyimpan skor

```kotlin title="KuisRepository.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/KuisRepository.kt:56:68"
```

Setiap pemain hanya punya satu catatan, yaitu skor terbaiknya. Alamatnya memakai ID pengguna, sehingga tidak mungkin ada dua.

Fungsi ini aman dipanggil dua kali. Kalau percobaan pertama sebenarnya sudah sampai di server, percobaan kedua menemukan skor yang sama dan selesai tanpa kesalahan.

```kotlin title="KuisRepository.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/KuisRepository.kt:71:80"
```

`tunggu` mengubah semua masalah menjadi satu jenis, `KuisException`, supaya ViewModel cukup menangani satu. `CancellationException` diteruskan apa adanya, karena artinya layar ditutup.

![Layar hasil dengan tulisan Skor belum tersimpan dan tombol Simpan lagi](../assets/images/proyek/kuis-simpan.png){ width="270" }

### Ronde baru saat skor masih disimpan

Pemain boleh langsung mengetuk **Main lagi** tanpa menunggu. Tetapi, saat penyimpanannya selesai belakangan, layar hasil yang lama bisa menimpa ronde baru. Karena itu hasilnya diperiksa dulu:

```kotlin title="KuisViewModel.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/KuisViewModel.kt:120:135"
```

## 6. Papan peringkat

```kotlin title="KuisRepository.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/KuisRepository.kt:44:51"
```

Realtime Database hanya mengurutkan dari kecil ke besar. `limitToLast(10)` mengambil sepuluh yang terbesar, lalu urutannya dibalik di aplikasi.

Papan ini langsung berubah saat ada yang memecahkan rekor. `animateItem` membuat barisnya bergeser ke tempat baru.

## 7. Security Rules

```json title="database.rules.json"
--8<-- "game-kuis/database.rules.json:16:32"
```

| Aturan | Yang dicegah |
|---|---|
| `soal` tanpa `.write` | Mengubah soal. Hanya kamu yang bisa, lewat konsol |
| `auth.uid === $uid` | Mengubah skor orang lain |
| `nama` sama dengan `auth.token.name` | Memakai nama yang berbeda dari akunnya |
| `skor` 0–1750 dan kelipatan 5 | Angka yang tidak mungkin dicapai |
| `skor` lebih besar dari sebelumnya | Rekor turun |
| `waktu === now` | Mengarang waktu |

`.indexOn` membuat server bisa mengurutkan menurut skor. Tanpa itu, seluruh data diunduh dulu ke HP.

!!! warning "Publish mengganti semua rules"
    Rules berlaku untuk seluruh database. Kalau database yang sama juga dipakai Buku Tamu, aturan `pesan` harus tetap ada. File lengkapnya, yang memuat keduanya, ada di bagian [Kode lengkap](#kode-lengkap).

### Apakah sudah aman dari kecurangan?

**Belum sepenuhnya.** Rules tidak tahu apakah pemain benar-benar bermain. Orang yang mengerti caranya bisa mengirim skor 1750 langsung ke server, atau membaca kunci jawabannya, karena soal beserta kuncinya dikirim ke HP.

Untuk benar-benar mencegahnya, jawaban harus diperiksa di server, misalnya dengan Cloud Functions, yang membutuhkan paket Blaze. Untuk kuis bersama teman, rules di atas sudah cukup. Untuk lomba berhadiah, tidak.

## 8. Layar soal

![LayarKuis.kt dan preview-nya di Android Studio](../assets/images/proyek/studio-game-kuis.png)

Jawaban benar dan salah dibedakan dengan warna **dan** tulisan. Sebagian orang sulit membedakan merah dari warna lain.

Awalnya pilihan jawaban selalu disusun ke bawah. Saat HP mendatar, dua di antaranya tersembunyi, padahal waktunya terbatas. Di layar lebar pilihannya kini dua kolom:

```kotlin title="LayarKuis.kt"
--8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/LayarKuis.kt:184:205"
```

Tombol Kembali saat bermain tidak langsung keluar:

![Dialog Berhenti bermain dengan tombol Lanjut main dan Berhenti](../assets/images/proyek/kuis-berhenti.png){ width="270" }

Waktu tetap berjalan selama dialognya terbuka. Kalau berhenti, dialog itu bisa dipakai untuk berpikir lebih lama.

## 9. Mencoba dengan emulator Firebase

Cobalah dulu di emulator Firebase, supaya kesalahan tidak mengenai data sungguhan. Cara memasangnya ada di [Buku Tamu](../api-firebase/proyek-buku-tamu.md#2-emulator-firebase).

1. Buka terminal di folder proyek:

    ```bash
    firebase emulators:start --project demo-game-kuis
    ```

2. Di terminal lain, isi soalnya:

    === "macOS / Linux"

        ```bash
        curl -X PUT -H "Authorization: Bearer owner" -d @soal.json "http://127.0.0.1:9000/kuis/soal.json?ns=demo-game-kuis-default-rtdb"
        ```

    === "Windows"

        ```powershell
        curl.exe -X PUT -H "Authorization: Bearer owner" -d "@soal.json" "http://127.0.0.1:9000/kuis/soal.json?ns=demo-game-kuis-default-rtdb"
        ```

    `Bearer owner` berarti "sebagai pemilik", jadi rules dilewati. Ini hanya berlaku di emulator.

3. Jalankan emulator Android, lalu buat terowongannya:

    === "macOS"

        ```bash
        ~/Library/Android/sdk/platform-tools/adb reverse tcp:9099 tcp:9099
        ~/Library/Android/sdk/platform-tools/adb reverse tcp:9000 tcp:9000
        ```

    === "Windows"

        ```powershell
        & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9099 tcp:9099
        & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9000 tcp:9000
        ```

    === "Linux"

        ```bash
        ~/Android/Sdk/platform-tools/adb reverse tcp:9099 tcp:9099
        ~/Android/Sdk/platform-tools/adb reverse tcp:9000 tcp:9000
        ```

4. Tambahkan `emulatorFirebase=true` di `gradle.properties`, klik **Sync Now**, lalu **Run**.
5. Daftar, lalu mainkan satu ronde.

Yang kami coba:

| Percobaan | Hasil |
|---|---|
| HP diputar di tengah soal | Soal dan waktunya berlanjut |
| Aplikasi ditinggal 17 detik | Soal dihitung habis waktu |
| Skor lebih rendah dari rekor | "Skor terbaikmu tetap 1430." |
| Server macet saat memuat soal | Setelah 10 detik muncul tombol **Coba lagi** |
| Server macet saat menyimpan | Muncul **Simpan lagi**, dan berhasil setelah server pulih |
| 14 permintaan curang ke server | Semuanya ditolak |

### Memakai Firebase sungguhan

Setelah lancar di emulator, pindahkan ke Firebase sungguhan. Semua langkah ini cukup dengan paket gratis (Spark).

1. Di konsol, buka **Realtime Database**, lalu tab **Rules**. Ganti seluruh isinya dengan isi `database.rules.json`, lalu klik **Publish**.
2. Buka tab **Data**. Alamat di browser berakhir dengan `/data` atau `/data/~2F`. Ubah bagian akhirnya menjadi seperti ini, lalu tekan Enter:

    ```text
    /data/~2Fkuis~2Fsoal
    ```

    `~2F` adalah cara konsol menulis garis miring, jadi artinya `/kuis/soal`. Karena belum ada isinya, yang tampil `soal: null`.

3. Klik menu tiga titik di kanan atas, lalu pilih **Import JSON**.
4. Pastikan **Data Location** bertuliskan `/kuis/soal`. Klik **Browse**, pilih `soal.json`, lalu klik **Import**.

    ![Dialog Import JSON dengan peringatan data akan ditimpa dan Data Location /kuis/soal](../assets/images/proyek/kuis-konsol-impor.png)

5. Hapus `emulatorFirebase=true` dari `gradle.properties`, lalu jalankan aplikasinya.

!!! danger "Kalau Data Location hanya berisi /"
    Klik **Cancel**. Import **mengganti** semua data di alamat itu, jadi pesan Buku Tamu ikut hilang.

Hasilnya, `s01` sampai `s20` muncul di bawah `soal`:

![Tab Data dengan isi soal s02: kunci, penjelasan, pertanyaan, dan empat pilihan](../assets/images/proyek/kuis-konsol-soal.png)

Akun di emulator tidak ikut pindah. Karena satu proyek Firebase memakai daftar akun yang sama, akun Buku Tamu bisa langsung dipakai untuk masuk. Mainkan satu ronde, dan skornya tersimpan di server:

![Beranda dengan papan peringkat berisi Ani dengan skor 1305](../assets/images/proyek/kuis-firebase.png){ width="270" }

Periksa juga dari luar aplikasi. Ganti alamatnya dengan alamat databasemu:

```bash
curl https://NAMA-DATABASE.asia-southeast1.firebasedatabase.app/kuis/soal.json
```

Jawabannya harus `Permission denied`, karena permintaan itu tidak membawa akun. Kalau soalnya malah tampil, rules-nya belum benar.

## 10. Menguji

Timer diuji tanpa benar-benar menunggu. Jam di ViewModel diganti dengan jam milik test, yang bisa dimajukan sesuka kita:

```kotlin title="KuisViewModelTest.kt"
--8<-- "game-kuis/app/src/test/java/id/belajarandroid/kuis/KuisViewModelTest.kt:18:20"

--8<-- "game-kuis/app/src/test/java/id/belajarandroid/kuis/KuisViewModelTest.kt:43:50"
```

Angka 1750 tertulis di dua tempat, yaitu kode dan rules. Test ini mengingatkan kalau salah satunya berubah:

```kotlin title="PermainanTest.kt"
--8<-- "game-kuis/app/src/test/java/id/belajarandroid/kuis/PermainanTest.kt:47:54"
```

```bash
./gradlew testDebugUnitTest
```

Di Windows, tulis `gradlew.bat testDebugUnitTest`.

## Masalah yang sering muncul

??? question "\"Belum ada soal.\""
    Soalnya belum diisi, atau masuk ke alamat yang salah. Alamatnya harus `kuis/soal`. Di emulator, data hilang setiap kali emulatornya dimatikan, jadi isi lagi.

??? question "\"Soal tidak bisa dibaca\", padahal internet lancar"
    Lihat Logcat dengan filter `tag:GameKuis`. Kalau ada tulisan `Permission denied`, rules-nya belum di-**Publish**. Di emulator, pastikan dua perintah `adb reverse` sudah dijalankan. Perintah itu harus diulang setiap kali emulator Android dinyalakan.

??? question "Skor selalu gagal disimpan"
    Periksa apakah `JUMLAH_SOAL`, `DETIK_PER_SOAL`, atau nilainya pernah kamu ubah. Batas 1750 di rules harus ikut diubah.

??? question "`No matching client found for package name`"
    `google-services.json` di folder `app` masih milik Buku Tamu. Daftarkan `id.belajarandroid.kuis`, lalu unduh file yang baru.

## Latihan

1. Tambahkan lima soal buatanmu sendiri ke `soal.json`.
2. Beri setiap soal `kategori`, misalnya Kotlin atau Compose, lalu buat pemain bisa memilihnya di beranda.
3. Tampilkan daftar semua soal dan jawabannya di layar hasil.
4. Batas waktu menyulitkan orang yang membaca perlahan atau memakai TalkBack. Tambahkan mode latihan tanpa timer, yang skornya tidak disimpan.
5. Tambahkan hapus akun seperti di Buku Tamu. Skornya harus ikut dihapus, dan rules di atas sudah mengizinkannya.

## Ringkasan

- Aturan main yang terpisah dari layar mudah diuji dan mudah diubah.
- Timer yang benar mencatat kapan waktunya habis, bukan mengurangi angka.
- Setiap permintaan ke server perlu batas waktu dan tombol untuk mengulang.
- Rules membatasi data yang masuk akal, tetapi tidak membuktikan pemainnya jujur.

## Kode lengkap

Kode lengkap juga ada di folder [`android/game-kuis`](https://github.com/topekox/materi-android/tree/main/android/game-kuis). `google-services.json` tidak disertakan, karena setiap orang memakai miliknya sendiri.

??? example "Soal.kt"
    ```kotlin title="Soal.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/Soal.kt"
    ```

??? example "Permainan.kt"
    ```kotlin title="Permainan.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/Permainan.kt"
    ```

??? example "Jam.kt"
    ```kotlin title="Jam.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/Jam.kt"
    ```

??? example "KuisRepository.kt"
    ```kotlin title="KuisRepository.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/KuisRepository.kt"
    ```

??? example "KuisViewModel.kt"
    ```kotlin title="KuisViewModel.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/KuisViewModel.kt"
    ```

??? example "PeringkatViewModel.kt"
    ```kotlin title="PeringkatViewModel.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/PeringkatViewModel.kt"
    ```

??? example "LayarBeranda.kt"
    ```kotlin title="LayarBeranda.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/LayarBeranda.kt"
    ```

??? example "LayarKuis.kt"
    ```kotlin title="LayarKuis.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/LayarKuis.kt"
    ```

??? example "NavigasiKuis.kt"
    ```kotlin title="NavigasiKuis.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/NavigasiKuis.kt"
    ```

??? example "MainActivity.kt"
    ```kotlin title="MainActivity.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/MainActivity.kt"
    ```

??? example "AplikasiKuis.kt"
    ```kotlin title="AplikasiKuis.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/AplikasiKuis.kt"
    ```

??? example "AkunRepository.kt"
    ```kotlin title="AkunRepository.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/AkunRepository.kt"
    ```

??? example "AkunViewModel.kt"
    ```kotlin title="AkunViewModel.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/AkunViewModel.kt"
    ```

??? example "KesalahanAkun.kt"
    ```kotlin title="KesalahanAkun.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/KesalahanAkun.kt"
    ```

??? example "LayarAkun.kt"
    ```kotlin title="LayarAkun.kt"
    --8<-- "game-kuis/app/src/main/java/id/belajarandroid/kuis/LayarAkun.kt"
    ```

??? example "AndroidManifest.xml"
    ```xml title="AndroidManifest.xml"
    --8<-- "game-kuis/app/src/main/AndroidManifest.xml"
    ```

??? example "AndroidManifest.xml (debug)"
    ```xml title="AndroidManifest.xml (debug)"
    --8<-- "game-kuis/app/src/debug/AndroidManifest.xml"
    ```

??? example "res/xml/izin_emulator.xml (debug)"
    ```xml title="res/xml/izin_emulator.xml (debug)"
    --8<-- "game-kuis/app/src/debug/res/xml/izin_emulator.xml"
    ```

??? example "res/values/strings.xml"
    ```xml title="res/values/strings.xml"
    --8<-- "game-kuis/app/src/main/res/values/strings.xml"
    ```

??? example "res/drawable/ic_kembali.xml"
    ```xml title="res/drawable/ic_kembali.xml"
    --8<-- "game-kuis/app/src/main/res/drawable/ic_kembali.xml"
    ```

??? example "res/drawable/ic_lihat.xml"
    ```xml title="res/drawable/ic_lihat.xml"
    --8<-- "game-kuis/app/src/main/res/drawable/ic_lihat.xml"
    ```

??? example "res/drawable/ic_sembunyi.xml"
    ```xml title="res/drawable/ic_sembunyi.xml"
    --8<-- "game-kuis/app/src/main/res/drawable/ic_sembunyi.xml"
    ```

??? example "AturanMain.kt"
    ```kotlin title="AturanMain.kt"
    --8<-- "game-kuis/app/src/test/java/id/belajarandroid/kuis/AturanMain.kt"
    ```

??? example "Palsu.kt"
    ```kotlin title="Palsu.kt"
    --8<-- "game-kuis/app/src/test/java/id/belajarandroid/kuis/Palsu.kt"
    ```

??? example "PermainanTest.kt"
    ```kotlin title="PermainanTest.kt"
    --8<-- "game-kuis/app/src/test/java/id/belajarandroid/kuis/PermainanTest.kt"
    ```

??? example "KuisViewModelTest.kt"
    ```kotlin title="KuisViewModelTest.kt"
    --8<-- "game-kuis/app/src/test/java/id/belajarandroid/kuis/KuisViewModelTest.kt"
    ```

??? example "PeringkatViewModelTest.kt"
    ```kotlin title="PeringkatViewModelTest.kt"
    --8<-- "game-kuis/app/src/test/java/id/belajarandroid/kuis/PeringkatViewModelTest.kt"
    ```

??? example "soal.json"
    ```json title="soal.json"
    --8<-- "game-kuis/soal.json"
    ```

??? example "database.rules.json"
    ```json title="database.rules.json"
    --8<-- "game-kuis/database.rules.json"
    ```

??? example "firebase.json"
    ```json title="firebase.json"
    --8<-- "game-kuis/firebase.json"
    ```

??? example "build.gradle.kts (paling luar)"
    ```kotlin title="build.gradle.kts (paling luar)"
    --8<-- "game-kuis/build.gradle.kts"
    ```

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "game-kuis/app/build.gradle.kts"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "game-kuis/gradle/libs.versions.toml"
    ```

## Referensi

- [Realtime Database di Android](https://firebase.google.com/docs/database/android/start)
- [Security Rules Realtime Database](https://firebase.google.com/docs/database/security)
- [Emulator Firebase](https://firebase.google.com/docs/emulator-suite)
- [SystemClock](https://developer.android.com/reference/android/os/SystemClock)
- [Menunda pembacaan state](https://developer.android.com/develop/ui/compose/performance/bestpractices#defer-reads)
