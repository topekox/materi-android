# Pelengkap: Android dengan Java

Membuat aplikasi Android dengan Java, dari proyek pertama sampai rilis. Cocok kalau kamu merawat aplikasi Java yang sudah ada, atau sudah menguasai Java dan ingin langsung membuat aplikasi.

!!! warning "Prasyarat: sudah menguasai Java"
    Class, interface, generics, lambda, exception, dan collections tidak dijelaskan lagi di sini. Kamu **tidak** perlu bisa Kotlin.

??? question "Java atau Kotlin?"
    Java masih didukung penuh di Android. Namun, Google mengutamakan Kotlin, dan sebagian library baru, termasuk Jetpack Compose, hanya bisa dipakai dari Kotlin. Karena itu, tampilan di bab ini memakai XML.

    Untuk aplikasi baru tanpa kode Java lama, kami menyarankan jalur utama blog ini, mulai dari [Kotlin](../kotlin/index.md).

!!! note "Sedang disusun"
    Topik yang belum bertautan masih direncanakan dan bisa berubah.

## 10.1 Persiapan

- [Membuat project Java](persiapan/membuat-project.md)
- [Struktur project dan Gradle](persiapan/struktur-project-dan-gradle.md)

## 10.2 Dasar Android

- [Manifest dan resources](dasar-android/manifest-dan-resources.md)
- [Activity dan lifecycle](dasar-android/activity-dan-lifecycle.md)
- [Intent](dasar-android/intent.md)
- [Izin aplikasi](dasar-android/izin-aplikasi.md)
- [Service, receiver, dan notifikasi](dasar-android/service-receiver-notifikasi.md)

## 10.3 Tampilan

- [Layout XML dan ConstraintLayout](tampilan/layout-xml-dan-constraintlayout.md)
- [Widget dan View Binding](tampilan/widget-dan-view-binding.md)
- [Toolbar, menu, dialog, dan Snackbar](tampilan/toolbar-menu-dialog-snackbar.md)
- [RecyclerView](tampilan/recyclerview.md)
- [Fragment dan navigasi](tampilan/fragment-dan-navigasi.md)
- [Tema gelap dan ukuran layar](tampilan/tema-gelap-dan-ukuran-layar.md)
- [WebView](tampilan/webview.md)

## 10.4 Arsitektur dan pekerjaan latar belakang

- [Main thread, `ExecutorService`, dan `Handler`](arsitektur/thread-dan-handler.md)
- [ViewModel dan LiveData](arsitektur/viewmodel-dan-livedata.md)
- [WorkManager](arsitektur/workmanager.md)
- [Dependency injection dengan Hilt](arsitektur/dependency-injection-hilt.md)

## 10.5 Data lokal

- [SharedPreferences](data-lokal/sharedpreferences.md)
- [Menyimpan file](data-lokal/menyimpan-file.md)
- [Dasar SQLite](data-lokal/dasar-sqlite.md)
- [Room: Entity, DAO, dan database](data-lokal/room.md)
- [Relasi dan migrasi database](data-lokal/relasi-dan-migrasi.md)
- [Repository dan LiveData](data-lokal/repository-dan-livedata.md)

## 10.6 REST API

- [Mengambil data dengan Retrofit](rest-api/retrofit.md)
- [Mengirim, mengubah, dan menghapus data](rest-api/mengirim-data.md)
- [Menangani loading dan error](rest-api/loading-dan-error.md)
- [Menampilkan gambar dari internet](rest-api/gambar-dari-internet.md)
- [Menyimpan data API untuk dipakai offline](rest-api/data-offline.md)

## 10.7 Firebase

- [Menghubungkan aplikasi ke Firebase](firebase/menghubungkan-firebase.md)
- [Authentication](firebase/authentication.md)
- [Realtime Database](firebase/realtime-database.md)
- [Cloud Storage](firebase/cloud-storage.md)
- [Push notification](firebase/push-notification.md)

## 10.8 Pengujian dan rilis

- [Unit test dengan JUnit](pengujian-dan-rilis/unit-test.md)
- [UI test dengan Espresso](pengujian-dan-rilis/ui-test.md)
- [Build rilis dan tanda tangan aplikasi](pengujian-dan-rilis/build-rilis.md)

## 10.9 Proyek

- Buku utang
- Pemesanan restoran
