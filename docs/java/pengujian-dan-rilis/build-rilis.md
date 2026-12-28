# Build Rilis dan Tanda Tangan Aplikasi

Patungan sudah diuji, dan sekarang siap dibagikan. Di artikel ini kita membuat **versi rilis**: kecil, ditandatangani dengan kunci sendiri, dan bisa terpasang berdampingan dengan versi debug.

![Daftar aplikasi dengan Patungan dan Patungan (uji) bersebelahan](../../assets/images/java/patungan-dua.png){ width="270" }

**Yang akan kamu pelajari:**

- memisahkan versi debug dan rilis
- membuat dan menjaga kunci tanda tangan
- membuat APK dan App Bundle
- membaca crash dari kode yang sudah diperkecil R8

## Debug dan rilis

| | Debug | Rilis |
|---|---|---|
| Untuk siapa | Kamu | Pengguna |
| Ukuran APK Patungan | 6,9 MB | 1,5 MB |
| Bisa diperiksa dengan debugger | Ya | Tidak |
| Tanda tangan | Otomatis | Kunci milikmu |

Salin proyek dari [artikel sebelumnya](ui-test.md). Hampir semua perubahan ada di `app/build.gradle.kts`:

![app/build.gradle.kts dengan signingConfigs dan buildTypes, serta strings.xml khusus debug di panel Android](../../assets/images/java/studio-patungan-rilis-java-file.png)

## 1. Nomor versi

```kotlin title="app/build.gradle.kts"
--8<-- "patungan-rilis-java/app/build.gradle.kts:23:24"
```

- `versionCode` dibaca Android dan Google Play. Nilainya **harus naik** setiap rilis.
- `versionName` dibaca pengguna, dan bentuknya bebas.

Ini rilis pertama, jadi `1` dan `"1.0"` sudah benar. Rilis berikutnya menjadi `2` dan, misalnya, `"1.1"`.

## 2. Memasang keduanya sekaligus

```kotlin title="app/build.gradle.kts"
--8<-- "patungan-rilis-java/app/build.gradle.kts:40:52"
```

Android membedakan aplikasi dari `applicationId`. Dengan akhiran `.debug`, versi debug dianggap aplikasi lain, sehingga data versi rilis tidak terganggu saat kamu mengembangkan.

Beri nama yang berbeda supaya tidak tertukar. File di `src/debug` menggantikan nilai yang sama di `src/main`:

```xml title="app/src/debug/res/values/strings.xml"
--8<-- "patungan-rilis-java/app/src/debug/res/values/strings.xml:1:3"
```

!!! info "Package di kode Java tidak berubah"
    `namespace`, `import`, dan `R` tetap `id.belajarandroid.patungan`. Yang diberi akhiran hanya `applicationId`.

## 3. Membuat kunci

Setiap pembaruan harus ditandatangani dengan kunci yang sama. Begitulah Android memastikan bahwa pembaruannya berasal dari pembuat yang sama.

Kamu sudah mengenal `keytool` dan keystore dari Java. Buat kuncinya **di luar folder proyek**:

=== "macOS"

    ```bash
    mkdir -p ~/kunci
    "/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin/keytool" -genkeypair -v -keystore ~/kunci/patungan.jks -alias patungan -keyalg RSA -keysize 4096 -validity 10000
    ```

=== "Windows (PowerShell)"

    ```powershell
    mkdir "$HOME\kunci"
    & "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v -keystore "$HOME\kunci\patungan.jks" -alias patungan -keyalg RSA -keysize 4096 -validity 10000
    ```

=== "Linux"

    ```bash
    mkdir -p ~/kunci
    /opt/android-studio/jbr/bin/keytool -genkeypair -v -keystore ~/kunci/patungan.jks -alias patungan -keyalg RSA -keysize 4096 -validity 10000
    ```

    Ganti `/opt/android-studio` dengan folder Android Studio-mu.

Masukkan kata sandi yang kuat, lalu jawab pertanyaannya. Nama dan kota yang kamu isi **bisa dilihat siapa pun** yang memeriksa aplikasinya.

!!! danger "Kunci tidak boleh hilang atau bocor"
    Kalau kuncinya hilang, APK yang kamu bagikan sendiri tidak bisa diperbarui lagi. Kalau bocor, orang lain bisa membuat pembaruan palsu. Simpan cadangannya di dua tempat, terpisah dari kata sandinya.

Penjelasan tentang isi keystore, cadangan, dan pertanyaan `keytool` ada di [Penandatanganan aplikasi](../../rilis/penandatanganan.md).

## 4. Memasang kunci di Gradle

Kecualikan file rahasianya dari Git **sebelum** dibuat:

```text title=".gitignore"
--8<-- "patungan-rilis-java/.gitignore:17:20"
```

Lalu buat `keystore.properties` di folder utama proyek, sejajar dengan `settings.gradle.kts`:

```properties title="keystore.properties"
storeFile=/Users/ani/kunci/patungan.jks
storePassword=KATA_SANDIMU
keyAlias=patungan
keyPassword=KATA_SANDIMU
```

Di Windows, tulis lokasinya dengan garis miring biasa: `C:/Users/ani/kunci/patungan.jks`. Di Linux: `/home/ani/kunci/patungan.jks`. Singkatan `~` tidak dikenali.

Pastikan Git mengabaikannya. Perintah ini harus menampilkan nama file-nya:

```bash
git check-ignore keystore.properties
```

Bacalah file itu dari `app/build.gradle.kts`. `Properties` di sini adalah `java.util.Properties` yang sudah kamu kenal, hanya ditulis dengan sintaks Kotlin:

```kotlin title="app/build.gradle.kts"
--8<-- "patungan-rilis-java/app/build.gradle.kts:7:11"
```

```kotlin title="app/build.gradle.kts"
--8<-- "patungan-rilis-java/app/build.gradle.kts:29:38"
```

Baris `import java.util.Properties` diletakkan paling atas. Blok `signingConfigs` harus berada **sebelum** `buildTypes`.

Pemeriksaan `exists()` membuat proyeknya tetap bisa dibuka oleh orang yang tidak punya kuncinya. Versi rilis buatan mereka hanya tidak bertanda tangan.

## 5. Membuat APK dan App Bundle

=== "macOS dan Linux"

    ```bash
    ./gradlew testDebugUnitTest assembleRelease bundleRelease
    ```

=== "Windows"

    ```powershell
    .\gradlew.bat testDebugUnitTest assembleRelease bundleRelease
    ```

Unit test dijalankan dalam perintah yang sama, jadi build-nya berhenti kalau ada yang merah.

| File | Ukuran | Untuk |
|---|---|---|
| `app/build/outputs/apk/release/app-release.apk` | 1,5 MB | Dibagikan sendiri |
| `app/build/outputs/bundle/release/app-release.aab` | 2,0 MB | Google Play |

App Bundle tidak bisa dipasang langsung. Google Play membuat APK yang pas untuk setiap HP dari file itu.

Pasang APK-nya di emulator atau HP:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/platform-tools/adb install app/build/outputs/apk/release/app-release.apk
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install app/build/outputs/apk/release/app-release.apk
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/platform-tools/adb install app/build/outputs/apk/release/app-release.apk
    ```

!!! failure "INSTALL_FAILED_UPDATE_INCOMPATIBLE"
    Muncul kalau versi yang terpasang ditandatangani dengan kunci lain. Kami mengalaminya karena versi debug **tanpa** akhiran `.debug` dari artikel sebelumnya masih terpasang. Copot dulu, tetapi ingat bahwa datanya ikut hilang.

## 6. Mencoba versi rilis

Semua test di dua artikel sebelumnya menguji versi **debug**. Versi rilis dibuat dengan R8, yang membuang kode yang tidak dipakai dan memendekkan nama class. Karena itu, versi rilis harus dicoba sendiri:

| Yang dicoba | Mengapa |
|---|---|
| Setiap layar dibuka | Class yang terbuang baru ketahuan saat dipakai |
| Simpan, tutup, lalu buka lagi | JSON dan database |
| Bagikan, notifikasi, dan izin | Bagian yang dipanggil Android |
| Tinggalkan aplikasi, lalu kembali | Pemulihan keadaan layar |

### Kode Java yang rawan

R8 menelusuri pemanggilan method biasa. Ia tidak bisa melihat class atau field yang dicari lewat **namanya dalam bentuk teks**:

| Kode | Akibatnya | Yang dilakukan |
|---|---|---|
| `record` atau class yang diisi Gson | Field-nya berganti nama, isinya kosong atau crash | `@Keep`, seperti di [Retrofit](../rest-api/retrofit.md) |
| `Class.forName("...")` | `ClassNotFoundException` | Aturan `-keep` |
| `getMethod("...")` | `NoSuchMethodException` | Aturan `-keep` |

Patungan tidak membutuhkan aturan tambahan, karena `RiwayatPreferensi` menulis nama kolom JSON-nya sendiri: `.put("acara", r.acara())`.

Kalau aplikasimu membutuhkannya, tulis di `app/src/main/keepRules/rules.keep`, sesempit mungkin:

```text title="rules.keep (contoh)"
-keep class id.belajarandroid.toko.Laporan { *; }
```

## 7. Membaca crash versi rilis

Untuk percobaan, kami menambahkan `throw new IllegalStateException(...)` di ViewModel, lalu membuat versi rilisnya. Laporan crash-nya sulit dibaca:

```text title="Sebelum diterjemahkan"
java.lang.IllegalStateException: Nama acara terlalu panjang
    at w4.l(r8-map-id-10bb2732...:3)
    at ki.onClick(r8-map-id-10bb2732...:545)
```

R8 menyimpan kamusnya di `app/build/outputs/mapping/release/mapping.txt`. Alat `retrace` memakainya untuk mengembalikan nama dan nomor baris aslinya:

```text title="Setelah diterjemahkan"
java.lang.IllegalStateException: Nama acara terlalu panjang
    at id.belajarandroid.patungan.PatunganViewModel.simpan(PatunganViewModel.java:57)
    at id.belajarandroid.patungan.MainActivity.simpan(MainActivity.java:107)
```

`retrace` ada di dalam **Android SDK Command-line Tools**. Pasang lewat **Settings > Languages & Frameworks > Android SDK > SDK Tools**. Simpan laporan crash di `crash.txt`, lalu jalankan:

=== "macOS"

    ```bash
    ~/Library/Android/sdk/cmdline-tools/latest/bin/retrace app/build/outputs/mapping/release/mapping.txt crash.txt
    ```

=== "Windows"

    ```powershell
    & "$env:LOCALAPPDATA\Android\Sdk\cmdline-tools\latest\bin\retrace.bat" app\build\outputs\mapping\release\mapping.txt crash.txt
    ```

=== "Linux"

    ```bash
    ~/Android/Sdk/cmdline-tools/latest/bin/retrace app/build/outputs/mapping/release/mapping.txt crash.txt
    ```

!!! note "Yang kami jalankan"
    Hasil di atas berasal dari program `retrace` yang sama di dalam library Android Gradle Plugin, bukan dari Command-line Tools. Menurut dokumentasi resmi, Logcat di Android Studio terbaru juga menerjemahkannya otomatis untuk aplikasi yang dibuat dengan AGP 9.0 ke atas. Bagian itu belum kami coba.

!!! warning "Simpan mapping.txt setiap rilis"
    File ini ditimpa setiap kali build, dan kamus dari versi lain memberi hasil yang keliru. Kalau dirilis sebagai App Bundle, kamusnya ikut terkirim ke Google Play.

## Daftar periksa sebelum rilis

- [ ] `versionCode` sudah naik
- [ ] Unit test dan UI test hijau
- [ ] Versi rilis sudah dicoba di setiap layar
- [ ] Alamat server percobaan dan kunci uji sudah diganti
- [ ] APK atau AAB ditandatangani dengan kunci rilis
- [ ] `mapping.txt` dan kunci sudah dicadangkan

Cara mengunggahnya sama untuk Java dan Kotlin, dan dibahas di [Publikasi ke Google Play](../../rilis/publikasi-google-play.md).

## Kalau ada masalah

- **`keystore password was incorrect`:** kata sandi di `keystore.properties` salah, atau ada spasi di ujung baris.
- **File-nya bernama `app-release-unsigned.apk`:** `keystore.properties` tidak ditemukan. Letaknya harus sejajar dengan `settings.gradle.kts`.
- **`INSTALL_FAILED_VERSION_DOWNGRADE`:** `versionCode`-nya lebih kecil daripada yang terpasang.
- **Versi rilis tertutup sendiri, versi debug lancar:** baca crash-nya dengan `retrace`, lalu periksa tabel kode yang rawan di atas.
- **Test tidak menemukan aplikasinya setelah diberi akhiran `.debug`:** jangan menulis nama package langsung di test. Pakai `ApplicationProvider.getApplicationContext().getPackageName()`.

## Latihan

1. Naikkan versinya menjadi 1.1, pasang di atas 1.0, dan pastikan riwayatnya masih ada.
2. Matikan R8 dengan `enable = false`, lalu bandingkan ukuran APK-nya.
3. Cari `PatunganViewModel` di `mapping.txt`. Menjadi apa namanya?

??? success "Petunjuk"
    1. Ubah `versionCode` menjadi 2 dan `versionName` menjadi `"1.1"`, lalu pasang dengan `adb install -r`.
    2. Nyalakan lagi sesudahnya.
    3. Di komputer kami `wl`, tetapi namanya bisa berbeda di setiap build.

## Ringkasan

- Versi debug untukmu, versi rilis untuk pengguna, dan keduanya bisa terpasang sekaligus.
- Kunci dan kata sandinya disimpan di luar Git, dengan cadangan.
- Test yang hijau di versi debug belum menjamin versi rilisnya.
- `mapping.txt` dibutuhkan untuk membaca crash, jadi simpan untuk setiap rilis.

## Kode lengkap

Kode Java-nya sama dengan [Unit test dengan JUnit](unit-test.md#kode-lengkap), dan test-nya sama dengan [UI test dengan Espresso](ui-test.md#kode-lengkap).

??? example "app/build.gradle.kts"
    ```kotlin title="app/build.gradle.kts"
    --8<-- "patungan-rilis-java/app/build.gradle.kts"
    ```

??? example "app/src/debug/res/values/strings.xml"
    ```xml title="app/src/debug/res/values/strings.xml"
    --8<-- "patungan-rilis-java/app/src/debug/res/values/strings.xml"
    ```

??? example ".gitignore"
    ```text title=".gitignore"
    --8<-- "patungan-rilis-java/.gitignore"
    ```

??? example "gradle/libs.versions.toml"
    ```toml title="gradle/libs.versions.toml"
    --8<-- "patungan-rilis-java/gradle/libs.versions.toml"
    ```

Kode lengkap juga ada di folder [`android/patungan-rilis-java`](https://github.com/topekox/materi-android/tree/main/android/patungan-rilis-java).

## Referensi

- [Sign your app](https://developer.android.com/studio/publish/app-signing)
- [Enable app optimization with R8](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization)
- [R8 retrace](https://developer.android.com/tools/retrace)
