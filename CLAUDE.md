# Belajar Android

Blog materi belajar pengembangan aplikasi Android dalam bahasa Indonesia, dibuat dengan MkDocs + Material for MkDocs. Pembaca utama: pemula.

Contoh kode dijalankan, dan screenshot materi diambil, memakai Android Studio dan emulator di komputer ini.

## Struktur

- `mkdocs.yml`: identitas situs, tema, `nav`, ekstensi Markdown, aset.
- `docs/`: semua konten yang dipublikasikan. Setiap bab punya folder sendiri; saat ini isinya baru halaman pengantar.
- `android/`: proyek contoh Android, tidak ikut dipublikasikan. `.gitignore` di dalamnya mengecualikan hasil build, keystore, dan `google-services.json`.
- `docs/assets/vendor/mermaid/`: Mermaid yang di-vendor; jangan diedit manual.
- `docs/javascripts/`, `docs/stylesheets/extra.css`: konfigurasi MathJax/Mermaid dan override tema. Warna harus lewat variabel `var(--md-*)`.
- `.venv/`, `site/`, dan `.shots/` diabaikan git.

## Perintah situs

```bash
.venv/bin/mkdocs serve            # pratinjau di http://127.0.0.1:8000
.venv/bin/mkdocs build --strict   # wajib lolos setelah mengubah konten atau konfigurasi
```

Kalau `.venv` belum ada: `python3 -m venv .venv && .venv/bin/pip install -r requirements.txt`.

Jangan menambahkan `-q` pada `--strict`: peringatan ikut dibuang, jadi tautan rusak lolos (dicek 2026-12-27).

Kotak peringatan "Material for MkDocs reaches end of life" saat build adalah pengumuman upstream, bukan error proyek.

## Aturan konfigurasi

- Setiap halaman baru harus didaftarkan di `nav`; kalau tidak, build `--strict` gagal.
- Link GitHub di navigasi sengaja disembunyikan: `repo_url`, `repo_name`, dan `edit_uri` dijadikan komentar. Jangan diaktifkan tanpa diminta.
- Repo: `https://github.com/topekox/materi-android`. Alamat situs (`site_url`): `https://topekox.github.io/materi-android/`; belum di-deploy.
- Plugin `glightbox` aktif: semua gambar di artikel bisa diklik untuk diperbesar. Tambahkan `{ .off-glb }` pada gambar yang tidak perlu.
- `pymdownx.snippets` membaca dari `android/halo-android` lalu `android/` (untuk proyek lain, awali dengan nama foldernya, misalnya `kartu-profil/app/...`), sehingga kode di artikel diambil langsung dari file contoh.
- Perintah terminal di artikel harus mencakup macOS, Windows, dan Linux lewat tab `===` (permintaan pengguna, 2026-12-27). `adb` di Linux: `~/Android/Sdk/platform-tools/adb`.
- Mulai Bab 3, bahas setiap topik secara rinci dan lengkap untuk pemula (permintaan pengguna, 2026-12-26): jelaskan istilah baru, alasan di balik langkah, dan contoh yang bisa langsung dicoba.
- Setiap artikel yang memuat kode ditutup dengan bagian `## Kode lengkap` sebelum `## Referensi` (permintaan pengguna, 2026-12-26): satu blok `??? example` per file, isinya lewat snippet `--8<--`, lengkap dengan `package` dan `import`.

## Lingkungan Android (dicek 2026-12-26)

| Komponen | Nilai |
|---|---|
| Komputer | Mac Apple Silicon (arm64), RAM 16 GB |
| Android Studio | 2026.2, di `/Applications` |
| JDK bawaan Studio (JBR) | OpenJDK 25.0.4.1 |
| JDK di shell | 21.0.9, lewat SDKMAN |
| SDK | `~/Library/Android/sdk` |
| Platform / build-tools | `android-37.0` / `36.0.0` |
| Emulator / platform-tools | 37.3.10 / 37.0.3 |
| AVD | `Medium_Phone_API_37.0` (1080x2400, 420 dpi, arm64, Google Play) |

- `ANDROID_HOME` tidak diset, dan `adb`, `emulator`, `gradle`, `kotlinc` tidak ada di `PATH`. Pakai path lengkap atau set variabel per perintah.
- `cmdline-tools` tidak terpasang, jadi `sdkmanager` dan `avdmanager` tidak tersedia. Tambah komponen SDK lewat SDK Manager di Android Studio.
- Untuk build, pakai `./gradlew` milik proyek contoh.
- Proyek contoh Android disimpan di `android/` (disetujui 2026-12-26). Proyek pertama: `android/halo-android` (bab `persiapan`), dibuat dari wizard Android Studio (Empty Activity), package `id.belajarandroid.halo`.
- Proyek contoh Membuat Project (3.1, permintaan pengguna 2026-12-27): `android/kenalan`, package `id.belajarandroid.kenalan`, dari wizard; kolomnya diisi pengguna. Artikel lain di Bab 3 bergeser satu nomor.
- Proyek contoh Manifest dan resources (3.3): `android/kartu-profil`, package `id.belajarandroid.profil`. Versi multi-bahasa (3.4) ada di `android/kartu-profil-bahasa`. Kalau proyek dilanjutkan di artikel baru, buat salinan baru, karena artikel lama menampilkan file aslinya. Saat menyalin proyek, jangan ikutkan `.gradle/` dan `build/`: cache-nya menunjuk ke folder lama.
- Proyek contoh Activity dan lifecycle (3.5): `android/siklus-hidup`, package `id.belajarandroid.siklus`.
- Proyek contoh Intent (3.6): `android/info-toko`, package `id.belajarandroid.toko`.
- Proyek contoh Izin aplikasi (3.7): `android/hitung-kontak`, package `id.belajarandroid.kontak`.
- Proyek contoh Service, receiver, dan notifikasi (3.8): `android/timer-teh`, package `id.belajarandroid.timer`.
- Proyek contoh Mengganti ikon aplikasi (3.9, permintaan pengguna 2026-12-30): `android/kenalan-ikon`, salinan `kenalan` (package sama). Lapis `monochrome` memakai gambar khusus, karena gambar depannya kehilangan wajah di ikon bertema. Laci aplikasi emulator dibuka dengan `input keyevent 284`, lalu gulir sedikit supaya keyboard-nya hilang; tombol kembali menutup lacinya. Langkah wizard Image Asset ditulis dari dokumentasi, belum dijalankan.
- Proyek mini Bab 3, Pengingat sederhana: `android/pengingat`, package `id.belajarandroid.pengingat`.
- Proyek contoh Composable dan preview (4.2): `android/menu-kedai`, package `id.belajarandroid.kedai`. Versi Layout (4.3): `android/menu-kedai-layout`, dengan `ContohLayout.kt` untuk preview konsep.
- Proyek contoh Komponen dasar dan input (4.4): `android/form-pesanan`, package `id.belajarandroid.pesanan`.
- Proyek contoh State dan ViewModel (4.5): `android/menu-kedai-state`, lanjutan `menu-kedai-layout`. Isi kolom teks di ViewModel disimpan dengan `mutableStateOf`, bukan `StateFlow` (uji ketik cepat: `StateFlow` kehilangan huruf).
- Proyek contoh Dialog, Snackbar, dan app bar (4.6): `android/daftar-belanja`, package `id.belajarandroid.belanja`. Preview dialog wajib diberi `widthDp` dan `heightDp`; kalau tidak, canvas kosong.
- Proyek contoh Daftar (4.7): `android/katalog-buku`, package `id.belajarandroid.katalog`. Posisi guliran diulang dengan `key(pilihan) { rememberLazyListState() }`, bukan `scrollToItem(0)` (kadang berjalan sebelum data baru tampil).
- Proyek pembanding Mengenal Jetpack Compose (4.1, permintaan pengguna 2026-12-27): `android/xml-vs-compose`, package `id.belajarandroid.banding`, berisi layar yang sama dalam XML dan Compose (dua ikon di peluncur). Artikel lama bergeser satu nomor.
- Proyek contoh Navigasi (4.8): `android/resep-dapur`, package `id.belajarandroid.resep`, Navigation Compose 2.9.8. Tombol kembali di app bar memeriksa `entri.lifecycle`, bukan `dropUnlessResumed` (di luar `NavHost`, yang diperiksa adalah Activity). Preview tidak bisa membuat `ViewModel` dengan `SavedStateHandle`.
- Proyek contoh Tema dan ukuran layar (4.9): `android/cuaca-kota`, package `id.belajarandroid.cuaca`. Untuk screenshot mendatar, nyalakan lubang kamera emulator (`adb shell cmd overlay enable com.android.internal.display.cutout.emulation.hole`, matikan lagi sesudahnya) supaya cocok dengan bingkai HP, dan pakai `WindowInsets.safeDrawing`.
- Proyek mini Bab 4, Kalkulator: `android/kalkulator`, package `id.belajarandroid.kalkulator`. Logikanya Kotlin murni (`Hitung.kt`, `Kalkulator.kt`) dengan 8 unit test; dipakai lagi di Bab 8 (rilis), jadi buat salinan kalau perlu diubah. `autoSize` wajib disertai `lineHeight` dalam `em`; kalau tidak, dua baris saling menimpa.
- Proyek contoh DataStore (5.1): `android/cuaca-kota-simpan`, salinan `cuaca-kota` dengan DataStore 1.3.0. Nilai awal `stateIn` sengaja `null` supaya tema tidak berkedip.
- Proyek contoh SQLite dan Room (5.2): `android/dompet-harian`, package `id.belajarandroid.dompet`, Room 3.0.3 (`androidx.room3`) dengan KSP 2.3.4. Folder `app/schemas` ikut di-commit (dibutuhkan untuk migrasi di 5.3). Test DAO: `./gradlew connectedDebugAndroidTest` (mencopot aplikasi setelah selesai).
- Proyek contoh Entity, DAO, dan database (5.3): `android/dompet-harian-relasi`, lanjutan 5.2 dengan database versi 3 (package sama, jadi bisa dipasang di atas 5.2 untuk menguji migrasi). `room3-testing` membutuhkan `kotlinx-serialization` 1.8.1; tanpa BOM di `debugImplementation`, test migrasi gagal dengan `AbstractMethodError`.
- Proyek contoh Repository dan ViewModel (5.4): `android/dompet-harian-repository`, lanjutan 5.3 (database tetap versi 3) dengan anggaran di DataStore. Unit test ViewModel memakai `DompetRepositoryPalsu`; ViewModel di test dibuat dengan `by lazy` supaya `AturanMain` berjalan lebih dulu, dan `snapshotFlow` butuh `Snapshot.sendApplyNotifications()`.
- Proyek contoh Dependency injection (5.5): `android/dompet-harian-hilt`, lanjutan 5.4 dengan Hilt 2.61 dan `hilt-lifecycle-viewmodel-compose` 1.4.0. Test instrumentasi memakai runner `id.belajarandroid.dompet.PenjalanTest`; tutup aplikasinya sebelum `am instrument`. Test Compose di API 37 butuh Espresso 3.7.0 (template: 3.5.1).
- Proyek mini Bab 5, Aplikasi catatan: `android/catatan`, package `id.belajarandroid.catatan`. Simpan otomatis di `ON_STOP` lewat `lingkupAplikasi` (`MainScope` dari Hilt), bukan `viewModelScope`. Judul ada di app bar supaya isi tetap terlihat saat mendatar dengan keyboard terbuka.
- Mengenal REST API (6.1, permintaan pengguna 2026-12-27): artikel konsep dengan tiga ilustrasi SVG buatan sendiri di `docs/assets/images/api-firebase/`, tanpa proyek.
- Proyek contoh Retrofit (6.2): `android/cuaca-kota-online`, lanjutan `cuaca-kota-simpan`, Retrofit 3.0.0 dan API Open-Meteo (tanpa kunci; wajib menampilkan tautan sumbernya di dekat data).
- Proyek contoh Menangani loading dan error (6.3): `android/cuaca-kota-tangguh`, lanjutan `cuaca-kota-online` dengan cache Room (offline-first), `sealed interface KeadaanCuaca`, dan `PullToRefreshBox`. Layar selalu membaca dari Room. Anotasi pengubah kolom di Room 3 bernama `@ColumnTypeConverter`, bukan `@TypeConverter`.
- Proyek contoh Mengenal Firebase (6.4): `android/buku-tamu`, package `id.belajarandroid.bukutamu`, Firebase BoM 34.19.0 (`firebase-auth` di BoM 35 dibuat dengan Kotlin 2.4 dan gagal di-build dengan Kotlin 2.2.10). Proyek Firebase: `belajar-android-da839` (paket Spark, tanpa Analytics dan Gemini), dibuat 2026-12-27 atas izin pengguna. Akun yang dipakai dicatat di memori lokal, bukan di sini. `google-services.json` ada di `app/`, diabaikan git, dan harus ikut disalin saat membuat salinan proyek. Untuk screenshot konsol, potong bagian "Hello, ..." dan foto akun.
- Proyek contoh Authentication (6.5): `android/buku-tamu-akun`, lanjutan `buku-tamu` (package sama) dengan email dan kata sandi. Akun uji `ani@example.com` ada di proyek Firebase; kata sandinya di `local.properties` (`akunUji.sandi`, diabaikan git). Jangan menampilkannya di artikel atau screenshot. Preview yang memuat kolom teks menampilkan keyboard tiruan, jadi beri `heightDp = 720`.
- Proyek contoh Realtime Database (6.6): `android/buku-tamu-pesan`, lanjutan `buku-tamu-akun`. Database di `asia-southeast1`, jadi `google-services.json` harus memuat `firebase_url` (file di `buku-tamu` dan `buku-tamu-akun` belum). Rules yang berlaku sekarang ada di `android/game-kuis/database.rules.json` (memuat aturan proyek ini juga); kalau diubah, publikasikan juga di konsol. `DatabaseException` bukan turunan `FirebaseException`. Setelah token disegarkan, tulisan yang dikirim dalam hitungan milidetik masih bisa ditolak.
- Proyek contoh Cloud Storage (6.7): `android/buku-tamu-foto`, lanjutan `buku-tamu-akun`. Cloud Storage membutuhkan paket Blaze (dicek 2026-12-27); pengguna memilih tetap di Spark, jadi versi debug memakai emulator Firebase. Jangan mengaktifkan penagihan tanpa keputusan pengguna. Emulator dijalankan dari folder proyek dengan `firebase emulators:start --project demo-buku-tamu` (Node 22+, JDK 25+: pakai JBR Android Studio), lalu `adb reverse` untuk port 9099 dan 9199. Jangan memakai `10.0.2.2`: `targetSdk` 37 memblokir jaringan lokal tanpa izin `ACCESS_LOCAL_NETWORK`. `registerForActivityResult` di Activity membuat lint rilis gagal (`InvalidFragmentVersionForActivityResult`); pakai `rememberLauncherForActivityResult`.
- Proyek contoh Push notification (6.8): `android/buku-tamu-notifikasi`, lanjutan `buku-tamu-pesan`. FCM memakai Installation ID (`onRegistered`, meta-data `firebase_messaging_installation_id_enabled`), bukan token. ID emulator ada di Logcat `tag:BukuTamu` dan berganti setiap kali aplikasi dipasang ulang. Kirim uji lewat **Send test message** di konsol; **Publish** ke topik `pengumuman` harus seizin pengguna.
- Proyek mini Bab 6, Buku tamu: `android/buku-tamu-lengkap`, lanjutan `buku-tamu-notifikasi` (tanpa foto, cukup Spark). Hapus akun hanya diuji di emulator Firebase: `-PemulatorFirebase=true`, `adb reverse` port 9099 dan 9000, dan alamat database wajib memakai `?ns=demo-buku-tamu-default-rtdb` (nama lain rules-nya terbuka). Rules-nya menambah `.indexOn: uid` (sudah dipublikasikan bersama rules Game kuis). Operasi Realtime Database menunggu selamanya saat terputus, jadi pakai `withTimeout`.
- Proyek contoh Daftar tugas (7.1): `android/daftar-tugas`, package `id.belajarandroid.tugas`, berdasarkan `catatan` (Room, Hilt, Navigation). Alarm hanya diatur oleh `TugasRepositoryLokal`; `setWindow` 10 menit (`setAndAllowWhileIdle` boleh terlambat sampai 1 jam). `PendingIntent` dibedakan lewat data `tugas:<id>`. Alarm dipasang ulang di `BOOT_COMPLETED` dan `Application.onCreate`.
- Proyek contoh Album foto (7.2): `android/album-foto`, package `id.belajarandroid.album`, Coil 3.3.0 (3.4 ke atas memakai Kotlin lebih baru). Foto disimpan di HP; versi cloud berbayar (Blaze) akan dibuat nanti, jangan dimulai sebelum diminta (keputusan pengguna, 2026-12-27). File ditulis sebelum catatan, dan dihapus oleh `bersihkan()`. Untuk memilih foto di photo picker emulator, ketuk selama 120 ms (`input swipe x y x y 120`); `input tap` diabaikan.
- Proyek contoh Game kuis (7.3): `android/game-kuis`, package `id.belajarandroid.kuis`, kode akun dari `buku-tamu-lengkap`. Diuji di emulator Firebase (`--project demo-game-kuis`, `-PemulatorFirebase=true`, soal diisi dengan `curl` dari `soal.json`) dan di proyek Firebase asli (2026-12-27, atas izin pengguna): aplikasinya terdaftar, soal ada di `kuis/soal`, dan rules yang berlaku sama dengan `android/game-kuis/database.rules.json`. `database.rules.json` memuat aturan `pesan` dan `kuis` sekaligus. Batas skor 1750 ada di kode dan di rules.
- Proyek contoh Pengujian aplikasi (8.1): `android/kalkulator-uji`, salinan `kalkulator` dengan perbaikan riwayat "5 + 3, = 8" (`kalkulator` sengaja tetap memuat bug-nya) dan UI test. Pakai salinan ini untuk Rilis kalkulator. Ikon ▷ di samping kode tidak bisa diklik lewat kendali latar belakang; hasil test dipotret dari laporan HTML Gradle.
- Proyek contoh Versi dan build rilis (8.2): `android/kalkulator-rilis`, lanjutan `kalkulator-uji`: versi 1.1 (`versionCode` 2), debug berakhiran `.debug`, rilis sementara memakai tanda tangan debug. APK Analyzer bisa dibuka dengan perintah `studio <proyek> <file.apk>`.
- Proyek contoh Penandatanganan aplikasi (8.3): `android/kalkulator-ttd`, lanjutan `kalkulator-rilis`. Kunci ujinya (`kunci-uji.jks`) dan `keystore.properties` ada di folder proyek dan diabaikan git; ikut disalin kalau proyek dilanjutkan, dan kata sandinya jangan ditampilkan.
- Publikasi ke Google Play (8.4): artikel konsep tanpa proyek dan tanpa screenshot Play Console, ditulis dari dokumentasi resmi (dicek 2026-12-27). Jangan membuat akun atau membayar pendaftaran. Aturannya sering berubah; periksa ulang kalau artikelnya disunting.
- Proyek mini Bab 8, Rilis Kalkulator: `android/kalkulator-final`, lanjutan `kalkulator-ttd` (kunci uji yang sama), versi 1.2 dengan ikon sendiri, `DialogTentang`, dan bahan toko di `toko/`. Tombol Kebijakan privasi membuka `docs/rilis/kebijakan-privasi-kalkulator.md`; jangan mengubah alamat halaman itu.
- Proyek contoh Layout XML dan ConstraintLayout (9.1): `android/tiket-kereta`, package `id.belajarandroid.tiket`, tanpa Compose (appcompat, material 1.13.0, constraintlayout 2.2.1). Barrier tidak mengikuti dua View `0dp` yang membentuk chain; pakai Guideline. Setelah overlay lubang kamera dimatikan, nyalakan ulang emulator sebelum memotret posisi tegak (jarak status bar masih salah).
- Proyek contoh Widget dasar dan View Binding (9.2): `android/tiket-kereta-pesan`, lanjutan `tiket-kereta` (package sama). Menu pilihan (`MaterialAutoCompleteTextView`) wajib `saveEnabled="false"` dan diisi dengan `setText(teks, false)`; kalau tidak, daftarnya tersaring setelah layar dibuat ulang. Uji "dimatikan sistem" harus dibuka lewat peluncur (`monkey -c android.intent.category.LAUNCHER`), bukan `am start -n`.
- Proyek contoh RecyclerView (9.3): `android/jadwal-kereta`, package `id.belajarandroid.jadwal`, RecyclerView 1.4.0, `ListAdapter`, dan 40 jadwal karangan. `scrollToPosition(0)` saat saringan berganti harus dipanggil di callback `submitList`. Untuk foto mendatar, nyalakan overlay lubang kamera lebih dulu, baru putar layarnya.
- Proyek contoh WebView (9.4): `android/baca-blog`, package `id.belajarandroid.baca`, membuka blog ini sendiri (`https://topekox.my.id/materi-android/`); kalau alamat situs berubah, ubah `ALAMAT_BLOG`. Isi menu samping halaman ikut terbaca `uiautomator`, jadi ketuk tautan menurut koordinat di screenshot. `FATAL EXCEPTION: UiAutomation` di Logcat berasal dari `uiautomator`, bukan aplikasi.
- Proyek contoh Fragment dan pengiriman data (9.5): `android/pesan-kopi`, package `id.belajarandroid.kopi`, fragment-ktx 1.8.9, tanpa library Navigation. `binding` di Fragment dibuat dengan `bind(view)` sebagai variabel lokal di `onViewCreated`.
- Proyek mini Bab 9, Daftar kontak: `android/daftar-kontak`, package `id.belajarandroid.daftarkontak` (`...kontak` sudah dipakai 3.7), Views dengan Room 3.0.3 dan KSP, tanpa Hilt. Yang dikirim antar-Fragment hanya `id`; Detail membaca Room. Tutup aplikasi Telepon dengan tombol kembali saat menguji, bukan membuka ulang lewat `monkey`.
- Proyek contoh Info gempa (7.7, permintaan pengguna 2026-12-28): `android/info-gempa`, package `id.belajarandroid.gempa`, MapLibre 13.8.1 (dibuat dengan Kotlin 2.2.10) dan peta OpenFreeMap, tanpa API key. Data BMKG: `https://www.bmkg.go.id/publik/gempa/m5` dan `/dirasakan` (alamat lama `data.bmkg.go.id` dialihkan ke sini); wajib menyebut BMKG dan paling banyak 60 permintaan per menit. Jangan menambah notifikasi gempa: aplikasinya bukan alat peringatan dini. Mode pesawat di emulator: `adb shell cmd connectivity airplane-mode enable`, matikan lagi sesudahnya.
- Proyek contoh Bab 10 (Java): Membuat project Java (10.1.1) di `android/halo-java`, dan Struktur project dan Gradle (10.1.2) di `android/halo-java-gradle` (salinannya, ditambah Java 17, core library desugaring, `BuildConfig`, dan akhiran `.debug`); package `id.belajarandroid.halojava`. Kodenya dicocokkan dengan template **Empty Views Activity** Java di `wizard-template.jar` milik Android Studio 2026.2: memakai `WindowCompat.enableEdgeToEdge(getWindow())`, yang butuh `androidx.core` 1.17. Fungsi itu tidak mengatur warna ikon status bar, jadi tema wajib berisi `windowLightStatusBar` = `?attr/isLightTheme`. Artikelnya di `docs/java/<sub-bab>/`.
- Proyek contoh 10.2 (Java, semuanya salinan kerangka `halo-java`): `android/kartu-nama-java` (10.2.1, `kartunama`), `siklus-java` (10.2.2, `siklusjava`), `kedai-java` (10.2.3, `kedaijava`), `kontak-java` (10.2.4, `kontakjava`), dan `timer-java` (10.2.5, `timerjava`). Contohnya sengaja berbeda dari versi Kotlin di Bab 3. Tombol di notifikasi harus diuji dengan `input tap` langsung: `uiautomator dump` tepat sebelumnya membuat ketukannya tidak bereaksi.
- Proyek contoh 10.3 (Java, kerangka `halo-java`, View Binding mulai 10.3.2): `android/kartu-buku-java` (10.3.1, `kartubukujava`), `pinjam-buku-java` (10.3.2, `pinjambukujava`), `daftar-bacaan-java` (10.3.3) dan lanjutannya `daftar-bacaan-recycler` (10.3.4), keduanya `daftarbacaan`, `resep-java` (10.3.5, `resepjava`, Navigation 2.9.8), `cuaca-java` (10.3.6, `cuacajava`), dan `baca-java` (10.3.7, `bacajava`). Untuk memutar layar emulator pakai `adb shell wm user-rotation lock 1` lalu `lock 0`: `monkey` menyalakan lagi rotasi otomatis, jadi `settings put system user_rotation` diam-diam tidak berpengaruh. Setelah overlay `hole` dipakai, nyalakan lagi `com.android.internal.display.cutout.emulation.emu01` supaya jarak status bar benar. Uji offline WebView harus didahului `pm clear`, karena halaman tersimpan di cache.
- Proyek contoh 10.4 (Java 17, package `hitungprima` kecuali yang kedua): `android/hitung-prima-java` (10.4.1), lanjutannya `hitung-prima-viewmodel` (10.4.2, Lifecycle 2.11.1) dan `hitung-prima-hilt` (10.4.4, Hilt 2.61 lewat `annotationProcessor`), serta `cek-situs-java` (10.4.3, `ceksitus`, WorkManager 2.12.0; kalau alamat situs berubah, ubah `ALAMAT`). Lingkaran yang terus berputar membuat `uiautomator dump` lambat, jadi langkah yang bergantung waktu harus diketuk lewat koordinat. Untuk ANR, pilih 50 juta, ketuk layar sekali lagi, dan potret 7 sampai 11 detik kemudian. Merusak DNS tidak memicu `Result.retry()` (WorkManager tetap menunggu); pakai alamat `.invalid`.
- Proyek contoh 10.5 (Java 17): `android/minum-air-java` (10.5.1, `minumair`), `jurnal-java` (10.5.2, `jurnal`), lalu satu aplikasi yang dilanjutkan, semuanya package `stokwarung`: `stok-sqlite-java` (10.5.3), `stok-room-java` (10.5.4), `stok-relasi-java` (10.5.5, database versi 2), dan `stok-repository-java` (10.5.6, Hilt). Room 2.8.5 lewat `annotationProcessor`, bukan Room 3 (hanya KSP dan menghasilkan kode Kotlin); Entity boleh berupa `record`. Skema `1.json` wajib ikut disalin ke proyek lanjutan. `room-testing` butuh BOM `kotlinx-serialization` 1.8.1 di `debugImplementation`. Setelah versi database dinaikkan, build dua kali sebelum test migrasi, karena skema barunya belum masuk ke APK test di build pertama. `Stream.toList()` ditolak lint (API 34); pakai `Collectors.toList()`. Snackbar **Urungkan** harus diketuk lewat koordinat.
- Proyek contoh 10.6 (Java 17, semuanya package `kebun`, tiap proyek lanjutan yang sebelumnya): `android/kebun-java` (10.6.1), `kebun-ubah-java` (10.6.2), `kebun-tangguh-java` (10.6.3), `kebun-gambar-java` (10.6.4, Glide 5.0.10), dan `kebun-offline-java` (10.6.5, Room 2.8.5 dan Hilt). Servernya satu file tanpa library, `android/kebun-server/ServerKebun.java` (`java ServerKebun.java`, JDK 17+; ketik `lambat`, `error`, atau `normal` di terminalnya), dibuka lewat `adb reverse tcp:8080 tcp:8080`. Record yang menjadi JSON wajib `@Keep`: tanpa itu versi rilis crash, padahal debug dan unit test lolos. Jangan menyaring `onFailure` dengan `isCanceled()`, karena `callTimeout` juga membatalkan permintaan; pakai `call == panggilan`. `adb reverse --remove-all` tidak memutus koneksi yang masih terbuka, jadi untuk menguji server mati hentikan servernya. Dokumentasi Retrofit dan OkHttp pindah ke `lysine.dev` (alamat `square.github.io` mati, dicek 2026-12-28).
- Proyek contoh 10.7 (Java 17, semuanya package `kabarrt`, tiap proyek lanjutan yang sebelumnya): `android/kabar-rt-java` (10.7.1), `kabar-rt-akun-java` (10.7.2), `kabar-rt-data-java` (10.7.3), `kabar-rt-foto-java` (10.7.4, FirebaseUI Storage 9.0.0 dan Glide), dan `kabar-rt-notif-java` (10.7.5). Tanpa Hilt; class `Layanan` membuat repository. Versi debug memakai emulator Firebase (`emulatorFirebase=true` di `gradle.properties`, `firebase emulators:start --project demo-kabar-rt`, `adb reverse` port 9099, 9000, dan 9199); versi rilis selalu memakai server asli. `google-services.json`-nya salinan milik Buku Tamu dengan package yang diubah: aplikasi `id.belajarandroid.kabarrt` sudah didaftarkan di konsol (2027-01-01, atas izin pengguna), tetapi file lokalnya masih memakai App ID Buku Tamu dan perlu diganti dengan unduhan baru. Rules `kabar` belum dipublikasikan (perlu izin pengguna); gabungkan dulu dengan rules `pesan` dan `kuis` dari `game-kuis`, karena publikasi menimpa semuanya. Lonceng memakai topik `kabar-rt`. `adb reverse --remove` tidak memutus koneksi yang masih terbuka; untuk menguji saat terputus, lewatkan port 9000 ke program perantara yang bisa dihentikan.
- Proyek contoh 10.8 (Java 17, semuanya package `patungan`, tiap proyek lanjutan yang sebelumnya): `android/patungan-java` (10.8.1, 27 unit test), `patungan-uji-java` (10.8.2, 10 UI test dengan Espresso 3.7.0), dan `patungan-rilis-java` (10.8.3, debug berakhiran `.debug`; `kunci-uji.jks` dan `keystore.properties` diabaikan git, ikut disalin kalau dilanjutkan, dan kata sandinya jangan ditampilkan). `retrace` tanpa Command-line Tools: `java -cp <builder-9.5.3.jar di cache Gradle> com.android.tools.r8.retrace.Retrace mapping.txt crash.txt`. Android Studio menolak salinan di folder baru sebelum dipercayai; supaya nama file tidak merah di foto, `git add` dulu proyeknya, lalu `git restore --staged`.
- Proyek contoh 10.9 (Java 17): `android/buku-utang-java` (10.9.1, `bukuutang`, Room dan Hilt dari `stok-repository-java`, WorkManager 2.12.0) dan `android/restoran-java` (10.9.2, `restoranjava`, aplikasi pembeli untuk server 7.4). Sisa utang selalu dihitung dari `SUM(jumlah)`; pembayaran disimpan sebagai angka minus. Jatuh tempo disimpan sebagai nomor hari, dan **Urungkan** harus mengembalikannya juga. Di Restoran, keranjang dikunci selama ada baris di tabel `pengiriman`. Untuk menguji jawaban yang hilang, lewatkan port 8080 ke program perantara yang membuang jawaban `POST`.
- Versi rilis dari template (`packageScope` di `optimization`, masih percobaan) crash dengan `IllegalAccessError` di `cuaca-kota-simpan`, `cuaca-kota-online`, dan `kalkulator` (dicek 2026-12-27); hilang setelah baris itu dihapus. Sudah dihapus dari semua proyek contoh (persetujuan pengguna, 2026-12-27); hapus juga dari proyek baru buatan wizard.
- Kalau build gagal dengan `jlink executable ... .vscode ... does not exist`, Gradle menumpang daemon milik ekstensi Java VS Code. Pakai `./gradlew --no-daemon`; untuk Android Studio, ubah sementara `-Xmx` di `gradle.properties` proyek, lalu kembalikan.
- Contoh kode bab Kotlin ada di modul `android/halo-android/latihan-kotlin` (Kotlin/JVM, package `id.belajarandroid.latihan`), satu file per contoh dengan `main()` sendiri. Build: `./gradlew :latihan-kotlin:build`.
- Versi library mengikuti template Android Studio. Jangan asal menaikkan Compose: BOM `2026.12.00` membutuhkan compileSdk 37.1+, sedangkan platform yang terpasang 37.0.
- Kendali layar di Android Studio hanya bisa mengeklik, tidak bisa mengetik. Tulis kode lewat file, buka proyek dengan `open -a "Android Studio" <folder>`, dan minta pengguna mengisi kolom teks kalau perlu. Jendelanya harus berada di desktop yang aktif, bukan di balik aplikasi layar penuh.

### Menjalankan kode dan mengambil screenshot

Build, pemasangan, dan screenshot sudah diuji dengan `halo-android` pada 2026-12-26 (`assembleDebug`, lalu `adb install`).

```bash
export ANDROID_HOME="$HOME/Library/Android/sdk"
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"

emulator -avd Medium_Phone_API_37.0      # jalankan di background; tambah -no-window kalau tidak perlu tampil
adb wait-for-device
adb shell getprop sys.boot_completed     # siap kalau hasilnya 1

./gradlew installDebug                   # dari folder proyek contoh
adb shell am start -n <package>/<activity>
adb exec-out screencap -p > <tujuan>.png
```

- Screenshot aplikasi: `adb exec-out screencap`. Screenshot antarmuka Android Studio harus diambil dari layar macOS.
- Kode di artikel harus benar-benar sudah di-build dan dijalankan, dan screenshot harus berasal dari kode itu. Kalau belum diuji, katakan terus terang.
- Semua screenshot emulator harus utuh (tidak dipotong) dan lengkap dengan gambar HP-nya (permintaan pengguna, 2026-12-26): `swift tools/bingkai.swift <screenshot.png> <hasil.png>`. Bingkainya skin `pixel_8` dari Android SDK, untuk screenshot 1080x2400 atau 2400x1080 (HP diputar ke kiri, `user_rotation 1`). Di artikel pakai `width="270"`, atau `width="572"` untuk posisi mendatar.
- Setiap artikel yang membuat aplikasi harus memperlihatkan prosesnya di Android Studio (permintaan pengguna, 2026-12-27): desain di mode **Split** (Compose Preview) dan letak file di panel **Android**, ditambah Run atau Logcat kalau relevan. Simpan sebagai `docs/assets/images/<bab>/studio-<proyek>.png` dan `studio-<proyek>-file.png`, tanpa `width`.
- Cara memotret Android Studio tanpa kendali layar penuh: buka file dengan `"/Applications/Android Studio.app/Contents/MacOS/studio" <proyek> --line N <file>` (jangan `open -a`, filenya bisa masuk ke jendela proyek lain), klik ikon lewat kendali aplikasi di latar belakang, lalu `screencapture -x -o -l<window_id>` dengan jendela 1400x1000. Proyek baru memunculkan kotak **Open Project**: pilih **New Window**. Kotak "Agent Mode" hilang setelah panel Notifications dibuka lalu ditutup. Lakukan tepat sebelum memotret, lalu periksa file PNG-nya: kotak itu tidak terlihat di screenshot kendali aplikasi. Jangan buka daftar "More tool windows" (ikon tiga titik) lewat klik latar belakang: itemnya tidak bisa dijalankan dan daftarnya tersangkut sampai jendela ditutup. Wizard **New Project** bisa dibuka dari halaman Welcome setelah semua jendela proyek ditutup, tetapi kolomnya tidak bisa diisi. Tutup nama akun Mac di kolom Save location.
- Zoom preview layout XML salah kalau layout dibuka saat proyek masih dimuat, dan nilainya tersimpan di pengaturan Android Studio per file. Jadi buka `MainActivity.java` dulu, tunggu sekitar 30 detik, baru layout-nya. Kalau sudah telanjur salah, potret dari salinan sementara di folder lain (jadikan repo git sendiri supaya nama filenya tidak merah), lalu hapus. Untuk memotret banyak proyek, pilih **This Window** di kotak **Open Project**.
- Uji alur aplikasi dengan mengetuk tombolnya di layar emulator, termasuk tombol **Allow** di dialog izin dan sakelar di Pengaturan (permintaan pengguna, 2026-12-26). Jangan hanya memakai perintah seperti `pm grant`.
- Pastikan screenshot tidak memuat akun, email, notifikasi, atau data pribadi lain.

## Referensi kurikulum

Peta topik diambil dari kursus Udemy [Android App Development with Kotlin | Beginner to Advanced](https://www.udemy.com/course/android-app-development-with-kotlin-beginner-to-advanced/) (44 bab, 342 materi, 42 kuis, ±68 jam). Analisis berasal dari judul bab dan sub-bab saja; videonya tidak ditonton.

Kursus ini hanya acuan topik. Tulis penjelasan, contoh kode, dan gambar sendiri; jangan menyalin teks, transkrip, kode, atau screenshot kursus. Jangan mengubah apa pun di Udemy, termasuk centang progres.

| Bab | Topik | Isi ringkas |
|---|---|---|
| 1–2 | Pengenalan dan persiapan | Kotlin, JDK/JRE/JVM, instal IDE, proyek pertama |
| 3–4 | Fundamental dan operator | Input/output, variabel, tipe data, konversi, semua jenis operator |
| 5–6 | Array dan alur kontrol | Sorting, binary search, multidimensi; if, when, for, while, jump |
| 7–8 | Fungsi dan OOP | vararg, overloading; class, constructor, enkapsulasi, inheritance, abstract, interface |
| 9 | Pengenalan Android | Emulator, Gradle, Manifest, resources |
| 10–12 | UI Views | Layout, widget, toolbar/menu, Toast/Snackbar/Dialog, ListView, RecyclerView, GridView, WebView |
| 13 | Intent dan lifecycle | Activity, Fragment, Service, Receiver, View Binding |
| 14–15 | Data lokal dan kompatibilitas | SharedPreferences, multi-bahasa, ukuran dan kepadatan layar |
| 16–17 | Proyek 1 dan rilis | To-Do List, APK, Google Play |
| 18–19 | Proyek | Game matematika, kalkulator (tema gelap, simpan data) |
| 20–21 | Fragment dan kirim data | Backstack, ListFragment, DialogFragment, Activity↔Fragment |
| 22 | Proyek kuis bendera | Splash, navigasi, database dan DAO, grafik hasil |
| 23–24 | Fitur perangkat dan notifikasi | SMS, email, telepon, suara ke teks, notifikasi lokal/berulang/push |
| 25–26 | Room | Aplikasi catatan dan album foto: Entity, DAO, Repository, ViewModel, CRUD, izin |
| 27–32 | Firebase | Realtime Database, CRUD pengguna, Authentication, push notification, Cloud Storage |
| 33 | REST API | Retrofit, tampilkan data di RecyclerView |
| 34 | Proyek game kuis | Login, Google Sign-In, soal, timer, skor |
| 35–39 | Jetpack Compose | Layout, komponen, dialog, app bar, navigasi, LazyColumn/Row/Grid |
| 40–42 | Git dan GitHub | Commit, undo/revert, branch, merge, konflik |
| 43–44 | Penutup | Tips dan materi tambahan |

Temuan:

- Kursus berfokus pada Views/XML; Compose baru muncul di bab 35 dan tanpa proyek khusus.
- Emulator, Gradle, Manifest, dan resources dibahas dua kali (bab 9 dan 35).
- Tidak terlihat dari judul: null safety, collections, lambda, data class, coroutines/Flow, dependency injection, testing, serta state dan ViewModel di Compose.

## Kerangka blog (disetujui 2026-12-26)

Urutan bab, masing-masing satu folder di `docs/` dengan `index.md`:

1. Persiapan dan Git: `docs/persiapan/`
2. Kotlin: `docs/kotlin/`
3. Dasar Android: `docs/dasar-android/`
4. Jetpack Compose: `docs/compose/`
5. Data Lokal: `docs/data-lokal/`
6. REST API dan Firebase: `docs/api-firebase/`
7. Proyek: `docs/proyek/`
8. Rilis: `docs/rilis/`
9. Pelengkap: Views/XML: `docs/views/`
10. Pelengkap: Android dengan Java: `docs/java/` (rencana, lihat bagian "Rencana Bab 10")

- Compose adalah jalur UI utama; Views/XML hanya pelengkap.
- Setiap bab selain Proyek ditutup dengan satu proyek mini (disetujui 2026-12-26): `persiapan` Halo Android; `kotlin` Kalkulator teks; `dasar-android` Pengingat sederhana; `compose` Kalkulator; `data-lokal` Aplikasi catatan; `api-firebase` Buku tamu; `rilis` Rilis kalkulator; `views` Daftar kontak. Bab Proyek khusus untuk aplikasi yang menggabungkan beberapa bab.
- Proyek mini hanya memakai materi yang sudah dibahas sampai bab itu.
- Topik yang tidak terlihat di judul kursus tetap dibahas: null safety, collections, lambda, data class, coroutines/Flow, dependency injection, testing, serta state dan ViewModel di Compose.
- Diambil dari kursus atas persetujuan pengguna: multi-bahasa serta email/telepon lewat Intent (`dasar-android`), dan WebView (`views`).
- Bab harus bisa dibuka-tutup: jangan aktifkan `navigation.sections`, dan samakan daftar `???` di `docs/index.md` dengan topik di `index.md` tiap bab.
- Daftar topik di tiap `index.md` masih rencana dan boleh disesuaikan. Saat artikel ditulis, tautkan topiknya, daftarkan di `nav`, dan hapus kotak "Sedang disusun" kalau sudah tidak berlaku.

## Rencana masa depan (dicatat 2026-12-27)

Semua topik di kerangka awal blog sudah terbit. Pekerjaan bernomor di bawah membutuhkan paket Firebase Blaze; jangan dimulai sebelum diminta pengguna. Mengaktifkan Blaze, mendaftarkan kartu, dan memasang budget alert dilakukan sendiri oleh pengguna.

1. Persiapan: periksa ulang harga, jatah gratis, dan lokasi bucket yang mendapat jatah gratis sebelum pengguna mengaktifkan Blaze. Setelah aktif, buat bucket dan publikasikan `storage.rules`.
2. Perbarui 6.7 Cloud Storage (perubahan kecil): uji `android/buku-tamu-foto` di server asli, lalu perbarui bagian "Kalau nanti memakai Blaze" di `docs/api-firebase/cloud-storage.md` dengan langkah yang sudah diuji dan screenshot. Cara gratis lewat emulator tetap menjadi jalur utama, dan kode seharusnya tidak berubah.
3. Album Foto versi cloud (lanjutan 7.2): proyek dan artikel baru; `android/album-foto` dan artikel 7.2 tetap ada, cukup ditambah tautan.
4. Restoran versi cloud: server Ktor dari 7.4 di-hosting di cloud berbayar dengan database, supaya aplikasinya bisa dipakai tanpa komputer pembaca. Pilih layanannya dan periksa harganya saat diminta.

## Rencana Bab 10: Pelengkap: Android dengan Java (disetujui 2026-12-28, semua artikel selesai ditulis 2026-12-28)

Pelengkap, bukan jalur utama; Kotlin tetap bahasa utama blog. Prasyarat wajib pembaca: sudah menguasai Java, jadi dasar bahasa, OOP, dan pengenalan Java tidak dibahas (keputusan pengguna). Pembaca tidak perlu bisa Kotlin: setiap artikel berdiri sendiri dengan kode Java, dan tautan ke bab Kotlin hanya bacaan tambahan. Tampilannya memakai Views/XML, karena layar Compose hanya bisa ditulis dengan Kotlin.

Ada 9 sub-bab dan 39 artikel. Tiap sub-bab menjadi grup bersarang yang bisa dibuka-tutup di `nav`. Kerjakan berurutan, satu sub-bab per tahap, dan terbitkan setelah disetujui pengguna.

- 10.1 Persiapan: 10.1.1 Membuat project Java; 10.1.2 Struktur project dan Gradle
- 10.2 Dasar Android: 10.2.1 Manifest dan resources; 10.2.2 Activity dan lifecycle; 10.2.3 Intent; 10.2.4 Izin aplikasi; 10.2.5 Service, receiver, dan notifikasi
- 10.3 Tampilan: 10.3.1 Layout XML dan ConstraintLayout; 10.3.2 Widget dan View Binding; 10.3.3 Toolbar, menu, dialog, dan Snackbar; 10.3.4 RecyclerView; 10.3.5 Fragment dan navigasi; 10.3.6 Tema gelap dan ukuran layar; 10.3.7 WebView
- 10.4 Arsitektur dan pekerjaan latar belakang: 10.4.1 Main thread, `ExecutorService`, dan `Handler`; 10.4.2 ViewModel dan LiveData; 10.4.3 WorkManager; 10.4.4 Dependency injection dengan Hilt
- 10.5 Data lokal: 10.5.1 SharedPreferences; 10.5.2 Menyimpan file; 10.5.3 Dasar SQLite; 10.5.4 Room: Entity, DAO, dan database; 10.5.5 Relasi dan migrasi database; 10.5.6 Repository dan LiveData
- 10.6 REST API: 10.6.1 Mengambil data dengan Retrofit; 10.6.2 Mengirim, mengubah, dan menghapus data; 10.6.3 Menangani loading dan error; 10.6.4 Menampilkan gambar dari internet; 10.6.5 Menyimpan data API untuk dipakai offline
- 10.7 Firebase: 10.7.1 Menghubungkan aplikasi ke Firebase; 10.7.2 Authentication; 10.7.3 Realtime Database; 10.7.4 Cloud Storage (unggah, tampilkan, dan hapus foto); 10.7.5 Push notification
- 10.8 Pengujian dan rilis: 10.8.1 Unit test dengan JUnit; 10.8.2 UI test dengan Espresso; 10.8.3 Build rilis dan tanda tangan aplikasi
- 10.9 Proyek: 10.9.1 Buku utang (Room, pencarian, total, dan pengingat); 10.9.2 Pemesanan restoran (REST API, memakai server dari 7.4)

Catatan:

- Cloud Storage memakai emulator Firebase seperti 6.7, karena server aslinya membutuhkan Blaze.
- Sebelum menulis 10.4.4 dan 10.5.4, pastikan di dokumentasi resmi versi Hilt dan Room yang mendukung Java. Room 3 diduga hanya untuk Kotlin (belum dicek), jadi kemungkinan memakai Room 2.x.

## Rencana 7.8 dan 7.9: Absensi dengan wajah (disetujui 2026-12-28; artikel 7.8 terbit 2026-12-29, 7.9 selesai diuji 2026-12-31)

- Pengujian 7.8 (`docs/proyek/absensi.md`): versi debug diuji di HP asli pengguna (Infinix NOTE 50 Pro, Android 16, 2026-12-29) tanpa mengubah batas di `PemeriksaKedip.kt`. Kacamata belum diuji. Sesudahnya letak oval diperbaiki (dulu tertutup petunjuk saat mendatar) dan hanya diperiksa di emulator. Untuk screenshot, kamera depan emulator dijalankan dengan `-camera-front emulated` (tunggu sekitar 8 detik sampai gambarnya muncul), dan jam absennya diisi langsung ke database lewat `run-as`, karena kedipan tidak bisa ditiru di emulator.
- Temuan 7.8: ML Kit menambahkan izin internet (dibuang di manifest dengan `tools:node="remove"`). Versi rilis butuh `app/src/main/keepRules/aturan.keep` dan `@Keep` pada enum yang dipakai di rute Navigation. Uji rilis memakai kamera emulator (`-camera-front emulated`).

- Pengujian 7.9 (`docs/proyek/absensi-wajah.md`): versi debug diuji di HP asli pengguna (Infinix NOTE 50 Pro) dengan wajah asli, dilaporkan pengguna. Lolos 2026-12-30: daftar dan absen, pengguna di cahaya redup, dikenali lagi setelah aplikasi ditutup. Lolos 2026-12-31: orang lain di tempat terang dan redup tidak dikenali, dan pengguna tidak bisa absen lagi setelah data wajahnya dihapus. Artikel terbit 2026-12-31.
- Temuan 7.9 di versi rilis: tanpa `-keep class ai.onnxruntime.** { *; }`, build lolos tetapi aplikasi crash saat model dijalankan (`ClassNotFoundException: ai.onnxruntime.TensorInfo`). ONNX Runtime 1.32 juga menyalakan telemetri lewat ContentProvider; dimatikan di manifest dan dengan `ORT_DISABLE_TELEMETRY`. Diuji di emulator dengan salinan yang menjalankan model pada gambar tiruan, belum dengan wajah asli.
- Temuan 7.9: uji kecil SFace int8 di HP pengguna: kemiripan pengguna 0,67 sampai 0,99 (hadap lurus, menoleh, redup, sepanjang lengan), satu orang lain 0,02 sampai 0,06; batasnya 0,5. Di cahaya redup, orang lain tidak dikenali oleh aplikasinya (2026-12-31), tetapi angka kemiripannya tidak diukur. Uji itu memakai ML Kit mode ACCURATE, sedangkan aplikasinya FAST. Model `face_recognition_sface_2021dec_int8.onnx` (9,9 MB, OpenCV Zoo) diabaikan git: pembaca mengunduhnya sendiri ke `app/src/main/assets`, dan build berhenti dengan pesan jelas kalau belum ada. Asal data latihnya belum jelas (banyak pertanyaan terbuka di GitHub OpenCV Zoo); tulis di artikel. Dijalankan dengan ONNX Runtime 1.32.0; APK sekitar 110 MB karena berisi dua jenis prosesor.

- 7.8 Absensi: kamera dan deteksi wajah (`android/absensi`, package `id.belajarandroid.absensi`): kelola karyawan, CameraX dengan bingkai oval, ML Kit (hanya menemukan wajah), pemeriksaan kedip, absen masuk dan pulang tanpa catatan ganda, dan riwayat per tanggal. Tidak ada foto yang disimpan.
- 7.9 Absensi: mengenali wajah (`android/absensi-wajah`, lanjutan 7.8): persetujuan, pendaftaran wajah, pengenalan dengan model SFace dari OpenCV Zoo (berkasnya Apache 2.0, asal data latihnya belum jelas), jawaban "Tidak dikenali", pilih nama manual, dan hapus data wajah. Yang disimpan hanya deretan angka, terenkripsi di HP, tanpa cadangan cloud.
- Urutan: 7.8 sampai terbit, uji kecil model di HP pengguna, baru menulis 7.9. Kalau hasilnya buruk, 7.9 diubah atau dibatalkan bersama pengguna. Minta izin (nama berkas, sumber, ukuran) sebelum mengunduh model.
- Pengujian kedip dan pengenalan membutuhkan HP asli milik pengguna. Jangan memakai webcam Mac tanpa izin. Wajah siapa pun tidak boleh tampil di blog: pakai ilustrasi atau tutup wajahnya.
- Tulis di kedua artikel: contoh belajar, bukan untuk penggajian; kedipan tidak menghalangi video; jam berasal dari HP; data wajah dilindungi UU Pelindungan Data Pribadi.

## Proyek Restoran (rancangan disetujui 2026-12-27, artikel selesai ditulis 2026-12-28)

Tambahan Bab 7: pembeli memilih menu bergambar, dapur memasak, pelayan menghidangkan, lalu kasir menerima pembayaran. Tiga artikel, masing-masing diterbitkan setelah disetujui:

- 7.4 Restoran: server REST API (`android/restoran-server`), selesai ditulis 2026-12-27. Ktor 3.3.3 (3.4 ke atas memakai Kotlin 2.3), mesin CIO dan log tanpa warna (Netty dan Jansi memunculkan peringatan di JDK 25). Jalankan dengan `./gradlew run`; 11 test. Data hanya di memori. Alamat, port, dan PIN dibaca dari environment variable supaya mudah dipindah ke cloud.
- 7.5 Restoran: aplikasi pembeli (`android/restoran-pembeli`, package `id.belajarandroid.restoran`), selesai ditulis 2026-12-27. Berdasarkan `album-foto` ditambah Retrofit dan `coil-network-okhttp`. Keranjang dikunci selama ada baris di tabel `pengiriman`; **Kirim ulang** harus selalu bisa ditekan, juga saat menunya habis. Uji dengan server menyala dan `adb reverse tcp:8080 tcp:8080`. Periksa grid di preview 360 dp, karena emulator (411 dp) lebih lebar.
- 7.6 Restoran: dapur dan kasir (`android/restoran-lengkap`, lanjutan `restoran-pembeli`, package sama), selesai ditulis 2026-12-28. Token petugas hanya di memori (`Sesi`). `POST` petugas memakai klien `retryOnConnectionFailure(false)`, karena OkHttp bisa mengirim ulang pembayaran diam-diam; jangan dipasang untuk `GET`, karena memunculkan peringatan palsu setelah aplikasi ditinggal lama. Test-nya wajib memakai `127.0.0.1`, bukan `localhost`. Untuk PIN tetap saat menguji, isi `PIN_DAPUR` dan `PIN_KASIR`.

Keputusan: satu aplikasi dengan tiga peran, status diperbarui dengan bertanya berkala, pembayaran hanya simulasi, gambar menu buatan sendiri dan dikirim server, harga dan total dihitung server. Status: BARU, DIMASAK, SIAP, DIHIDANGKAN, LUNAS, dan DIBATALKAN (hanya dari BARU).
