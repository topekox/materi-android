# Belajar Android

Selamat datang di **Belajar Android**, kumpulan materi untuk belajar pengembangan aplikasi Android.

## Urutan belajar

Setiap bab materi ditutup dengan proyek mini. Bab Proyek berisi aplikasi yang lebih besar.

Klik nama bab untuk membuka atau menutup daftar sub-babnya. Sub-bab yang bertautan sudah bisa dibaca.

??? abstract "1. Persiapan dan Git"
    Menyiapkan komputer dan kebiasaan kerja sebelum menulis kode.

    - 1.1 [Mengenal Android dan Kotlin](persiapan/mengenal-android-dan-kotlin.md)
    - 1.2 [Instalasi Android Studio dan SDK](persiapan/instalasi-android-studio.md)
    - 1.3 [Emulator dan perangkat fisik](persiapan/emulator-dan-perangkat-fisik.md)
    - 1.4 [Dasar Git: commit, branch, merge, dan konflik](persiapan/dasar-git.md)
    - 1.5 [Repository di GitHub](persiapan/repository-di-github.md)
    - Proyek mini: [**Halo Android**](persiapan/proyek-halo-android.md)

    [Buka halaman bab](persiapan/index.md)

??? abstract "2. Kotlin"
    Bahasa yang dipakai di seluruh materi, dari dasar sampai coroutines.

    - 2.1 [Program pertama, input, dan output](kotlin/program-pertama.md)
    - 2.2 [Variabel, tipe data, dan konversi](kotlin/variabel-dan-tipe-data.md)
    - 2.3 [Operator](kotlin/operator.md)
    - 2.4 [Alur kontrol: if, when, dan perulangan](kotlin/alur-kontrol.md)
    - 2.5 [Fungsi dan lambda](kotlin/fungsi-dan-lambda.md)
    - 2.6 [Null safety](kotlin/null-safety.md)
    - 2.7 [Array dan collections](kotlin/array-dan-collections.md)
    - 2.8 [Pemrograman berorientasi objek dan data class](kotlin/oop-dan-data-class.md)
    - 2.9 [Coroutines dan Flow](kotlin/coroutines-dan-flow.md)
    - Proyek mini: [**Kalkulator teks**](kotlin/proyek-kalkulator-teks.md)

    [Buka halaman bab](kotlin/index.md)

??? abstract "3. Dasar Android"
    Cara kerja aplikasi Android dan bagian-bagian penyusunnya.

    - 3.1 [Membuat project](dasar-android/membuat-project.md)
    - 3.2 [Struktur proyek dan Gradle](dasar-android/struktur-proyek-dan-gradle.md)
    - 3.3 [Manifest dan resources](dasar-android/manifest-dan-resources.md)
    - 3.4 [Dukungan multi-bahasa](dasar-android/dukungan-multi-bahasa.md)
    - 3.5 [Activity dan lifecycle](dasar-android/activity-dan-lifecycle.md)
    - 3.6 [Intent, termasuk membuka aplikasi email dan telepon](dasar-android/intent.md)
    - 3.7 [Izin aplikasi](dasar-android/izin-aplikasi.md)
    - 3.8 [Service, receiver, dan notifikasi](dasar-android/service-receiver-notifikasi.md)
    - 3.9 [Mengganti ikon aplikasi](dasar-android/mengganti-ikon-aplikasi.md)
    - Proyek mini: [**Pengingat sederhana**](dasar-android/proyek-pengingat-sederhana.md)

    [Buka halaman bab](dasar-android/index.md)

??? abstract "4. Jetpack Compose"
    Membangun antarmuka aplikasi dengan Kotlin.

    - 4.1 [Mengenal Jetpack Compose](compose/mengenal-compose.md)
    - 4.2 [Composable dan preview](compose/composable-dan-preview.md)
    - 4.3 [Layout: Column, Row, dan Box](compose/layout.md)
    - 4.4 [Komponen dasar dan input](compose/komponen-dan-input.md)
    - 4.5 [State dan ViewModel](compose/state-dan-viewmodel.md)
    - 4.6 [Dialog, Snackbar, dan app bar](compose/dialog-snackbar-app-bar.md)
    - 4.7 [Daftar: LazyColumn, LazyRow, dan grid](compose/daftar-lazy.md)
    - 4.8 [Navigasi](compose/navigasi.md)
    - 4.9 [Tema dan ukuran layar](compose/tema-dan-ukuran-layar.md)
    - Proyek mini: [**Kalkulator**](compose/proyek-kalkulator.md)

    [Buka halaman bab](compose/index.md)

??? abstract "5. Data Lokal"
    Menyimpan data di perangkat.

    - 5.1 [DataStore dan SharedPreferences](data-lokal/datastore.md)
    - 5.2 [Dasar SQLite dan Room](data-lokal/sqlite-dan-room.md)
    - 5.3 [Entity, DAO, dan database](data-lokal/entity-dao-database.md)
    - 5.4 [Repository dan ViewModel](data-lokal/repository-dan-viewmodel.md)
    - 5.5 [Dependency injection](data-lokal/dependency-injection.md)
    - Proyek mini: [**Aplikasi catatan**](data-lokal/proyek-catatan.md)

    [Buka halaman bab](data-lokal/index.md)

??? abstract "6. REST API dan Firebase"
    Menghubungkan aplikasi dengan internet dan layanan backend.

    - 6.1 [Mengenal REST API](api-firebase/mengenal-rest-api.md)
    - 6.2 [Mengambil data dengan Retrofit](api-firebase/retrofit.md)
    - 6.3 [Menangani loading dan error](api-firebase/loading-dan-error.md)
    - 6.4 [Mengenal Firebase](api-firebase/mengenal-firebase.md)
    - 6.5 [Authentication: daftar dan masuk](api-firebase/authentication.md)
    - 6.6 [Realtime Database: pesan bersama](api-firebase/realtime-database.md)
    - 6.7 [Cloud Storage: foto profil](api-firebase/cloud-storage.md)
    - 6.8 [Push notification: pengumuman](api-firebase/push-notification.md)
    - Proyek mini: [**Buku tamu**](api-firebase/proyek-buku-tamu.md)

    [Buka halaman bab](api-firebase/index.md)

??? abstract "7. Proyek"
    Menggabungkan materi dari beberapa bab ke dalam aplikasi yang lebih besar.

    - 7.1 [Daftar tugas](proyek/daftar-tugas.md): Room, navigasi, dan pengingat lewat notifikasi
    - 7.2 [Album foto](proyek/album-foto.md): pemilih foto, kamera, Room, dan berbagi file
    - 7.3 [Game kuis](proyek/game-kuis.md): login, soal dari server, timer, dan papan peringkat
    - 7.4 [Restoran: server REST API](proyek/restoran-server.md): membuat API sendiri dengan Ktor
    - 7.5 [Restoran: aplikasi pembeli](proyek/restoran-pembeli.md): menu bergambar, keranjang, dan status pesanan
    - 7.6 [Restoran: dapur dan kasir](proyek/restoran-dapur-dan-kasir.md): masuk dengan PIN, antrean masak, dan pembayaran
    - 7.7 [Info gempa](proyek/info-gempa.md): peta gempa terbaru dari data BMKG
    - 7.8 [Absensi dengan kamera](proyek/absensi.md): kamera, deteksi wajah, dan pemeriksaan kedip
    - 7.9 [Absensi: mengenali wajah](proyek/absensi-wajah.md): model di HP, persetujuan, dan enkripsi

    [Buka halaman bab](proyek/index.md)

??? abstract "8. Rilis"
    Menguji dan menerbitkan aplikasi.

    - 8.1 [Pengujian aplikasi](rilis/pengujian.md)
    - 8.2 [Versi dan build rilis](rilis/versi-dan-build-rilis.md)
    - 8.3 [Penandatanganan aplikasi](rilis/penandatanganan.md)
    - 8.4 [Publikasi ke Google Play](rilis/publikasi-google-play.md)
    - Proyek mini: [**Rilis kalkulator**](rilis/proyek-rilis-kalkulator.md)

    [Buka halaman bab](rilis/index.md)

??? abstract "9. Pelengkap: Views/XML"
    Dasar sistem UI lama, berguna saat membaca atau merawat proyek yang belum memakai Compose.

    - 9.1 [Layout XML dan ConstraintLayout](views/layout-xml.md)
    - 9.2 [Widget dasar dan View Binding](views/widget-dan-view-binding.md)
    - 9.3 [RecyclerView](views/recyclerview.md)
    - 9.4 [WebView](views/webview.md)
    - 9.5 [Fragment dan pengiriman data](views/fragment.md)
    - Proyek mini: [**Daftar kontak**](views/proyek-daftar-kontak.md)

    [Buka halaman bab](views/index.md)

??? abstract "10. Pelengkap: Android dengan Java"
    Membuat aplikasi dengan Java dan XML. Wajib sudah menguasai Java. Topik yang belum bertautan masih disusun.

    **10.1 Persiapan**

    - 10.1.1 [Membuat project Java](java/persiapan/membuat-project.md)
    - 10.1.2 [Struktur project dan Gradle](java/persiapan/struktur-project-dan-gradle.md)

    **10.2 Dasar Android**

    - 10.2.1 [Manifest dan resources](java/dasar-android/manifest-dan-resources.md)
    - 10.2.2 [Activity dan lifecycle](java/dasar-android/activity-dan-lifecycle.md)
    - 10.2.3 [Intent](java/dasar-android/intent.md)
    - 10.2.4 [Izin aplikasi](java/dasar-android/izin-aplikasi.md)
    - 10.2.5 [Service, receiver, dan notifikasi](java/dasar-android/service-receiver-notifikasi.md)

    **10.3 Tampilan**

    - 10.3.1 [Layout XML dan ConstraintLayout](java/tampilan/layout-xml-dan-constraintlayout.md)
    - 10.3.2 [Widget dan View Binding](java/tampilan/widget-dan-view-binding.md)
    - 10.3.3 [Toolbar, menu, dialog, dan Snackbar](java/tampilan/toolbar-menu-dialog-snackbar.md)
    - 10.3.4 [RecyclerView](java/tampilan/recyclerview.md)
    - 10.3.5 [Fragment dan navigasi](java/tampilan/fragment-dan-navigasi.md)
    - 10.3.6 [Tema gelap dan ukuran layar](java/tampilan/tema-gelap-dan-ukuran-layar.md)
    - 10.3.7 [WebView](java/tampilan/webview.md)

    **10.4 Arsitektur dan pekerjaan latar belakang**

    - 10.4.1 [Main thread, `ExecutorService`, dan `Handler`](java/arsitektur/thread-dan-handler.md)
    - 10.4.2 [ViewModel dan LiveData](java/arsitektur/viewmodel-dan-livedata.md)
    - 10.4.3 [WorkManager](java/arsitektur/workmanager.md)
    - 10.4.4 [Dependency injection dengan Hilt](java/arsitektur/dependency-injection-hilt.md)

    **10.5 Data lokal**

    - 10.5.1 [SharedPreferences](java/data-lokal/sharedpreferences.md)
    - 10.5.2 [Menyimpan file](java/data-lokal/menyimpan-file.md)
    - 10.5.3 [Dasar SQLite](java/data-lokal/dasar-sqlite.md)
    - 10.5.4 [Room: Entity, DAO, dan database](java/data-lokal/room.md)
    - 10.5.5 [Relasi dan migrasi database](java/data-lokal/relasi-dan-migrasi.md)
    - 10.5.6 [Repository dan LiveData](java/data-lokal/repository-dan-livedata.md)

    **10.6 REST API**

    - 10.6.1 [Mengambil data dengan Retrofit](java/rest-api/retrofit.md)
    - 10.6.2 [Mengirim, mengubah, dan menghapus data](java/rest-api/mengirim-data.md)
    - 10.6.3 [Menangani loading dan error](java/rest-api/loading-dan-error.md)
    - 10.6.4 [Menampilkan gambar dari internet](java/rest-api/gambar-dari-internet.md)
    - 10.6.5 [Menyimpan data API untuk dipakai offline](java/rest-api/data-offline.md)

    **10.7 Firebase**

    - 10.7.1 [Menghubungkan aplikasi ke Firebase](java/firebase/menghubungkan-firebase.md)
    - 10.7.2 [Authentication](java/firebase/authentication.md)
    - 10.7.3 [Realtime Database](java/firebase/realtime-database.md)
    - 10.7.4 [Cloud Storage](java/firebase/cloud-storage.md)
    - 10.7.5 [Push notification](java/firebase/push-notification.md)

    **10.8 Pengujian dan rilis**

    - 10.8.1 [Unit test dengan JUnit](java/pengujian-dan-rilis/unit-test.md)
    - 10.8.2 [UI test dengan Espresso](java/pengujian-dan-rilis/ui-test.md)
    - 10.8.3 [Build rilis dan tanda tangan aplikasi](java/pengujian-dan-rilis/build-rilis.md)

    **10.9 Proyek**

    - 10.9.1 [Buku utang](java/proyek/buku-utang.md)
    - 10.9.2 [Pemesanan restoran](java/proyek/pemesanan-restoran.md)

    [Buka halaman bab](java/index.md)
