# Mengenal REST API

Sampai Bab 5, semua data aplikasi kita berasal dari HP itu sendiri. Namun, HP tidak mungkin tahu cuaca hari ini, harga barang, atau pesan dari temanmu. Data seperti itu tinggal di komputer lain, dan aplikasi harus **memintanya** lewat internet.

Cara meminta yang paling umum disebut **REST API**. Di artikel ini kita memahami cara kerjanya dulu, tanpa menulis kode Android. Kamu bahkan bisa mencobanya langsung di browser.

Setelah membacanya, kamu bisa:

- menjelaskan arti API, server, permintaan, dan jawaban
- membaca alamat API bagian demi bagian
- membedakan GET, POST, PUT, dan DELETE
- membaca data JSON
- mengenali kode jawaban seperti 200 dan 404

## Bayangkan sebuah restoran

Saat makan di restoran, kamu tidak masuk ke dapur. Kamu melihat daftar menu, memesan lewat pelayan, lalu menunggu makanannya datang.

![Ilustrasi: pelanggan memesan ke dapur lewat pelayan, seperti aplikasi meminta data ke server lewat API](../assets/images/api-firebase/restoran-dan-api.svg)

Aplikasi bekerja dengan cara yang sama:

| Di restoran | Di aplikasi | Tugasnya |
|---|---|---|
| Pelanggan | **Aplikasi** (disebut juga *client*) | Meminta |
| Pelayan dan daftar menu | **API** | Menerima permintaan sesuai aturan |
| Dapur | **Server** | Menyiapkan data |
| Pesanan | **Permintaan** (*request*) | Berisi apa yang diinginkan |
| Makanan | **Jawaban** (*response*) | Berisi hasilnya |

Pelanggan tidak perlu tahu cara memasak. Aplikasi juga tidak perlu tahu bagaimana server menyimpan datanya. Yang penting, pesanannya sesuai menu.

## Apa artinya API dan REST?

**API** adalah singkatan dari *Application Programming Interface*: aturan yang membuat dua program bisa saling berbicara. Daftar permintaan yang diterima dan bentuk jawabannya ditulis di dokumentasi API.

**REST** adalah gaya merancang API lewat web. Tiga cirinya yang paling terasa:

1. **Setiap data punya alamat.** Cuaca, pengguna, dan pesan masing-masing punya alamat sendiri, seperti halaman web.
2. **Tindakannya memakai kata kerja standar**, misalnya GET untuk mengambil.
3. **Setiap permintaan berdiri sendiri.** Server tidak mengingat permintaan sebelumnya, jadi semua yang dibutuhkan harus disertakan.

API yang mengikuti gaya ini disebut **REST API**. Satu REST API bisa dipakai aplikasi Android, iPhone, dan situs web sekaligus.

!!! note "Mengapa tidak langsung ke database?"
    Kalau aplikasi terhubung langsung ke database server, kata sandinya harus ikut disimpan di aplikasi. Orang lain bisa mengambilnya, lalu mengubah data semua pengguna. API menjadi penjaga: hanya permintaan yang diizinkan yang dilayani.

## Permintaan dan jawaban

Satu kali percakapan selalu terdiri dari dua bagian:

![Ilustrasi: aplikasi mengirim GET ke server, lalu server menjawab 200 OK dengan data JSON](../assets/images/api-firebase/permintaan-jawaban.svg)

| Permintaan berisi | Jawaban berisi |
|---|---|
| **Metode**: apa yang ingin dilakukan | **Kode status**: berhasil atau tidak |
| **Alamat**: data yang mana | **Header**: keterangan tentang jawabannya |
| **Header**: keterangan tambahan | **Isi** (*body*): datanya |
| **Isi**: data yang dikirim, kalau ada | |

Server tidak pernah mengirim lebih dulu. Ia hanya menjawab kalau ditanya. Karena itu, aplikasi harus meminta lagi untuk mendapatkan data terbaru.

## Coba sekarang di browser

Kita memakai [Open-Meteo](https://open-meteo.com/), layanan cuaca yang bisa dipakai tanpa mendaftar. Klik alamat ini, atau salin ke browser:

[https://api.open-meteo.com/v1/forecast?latitude=-6.2&longitude=106.82&current=temperature_2m,relative_humidity_2m&timezone=auto](https://api.open-meteo.com/v1/forecast?latitude=-6.2&longitude=106.82&current=temperature_2m,relative_humidity_2m&timezone=auto){ target="_blank" rel="noopener" }

Browser mengirim permintaan GET, lalu menampilkan jawabannya. Setelah dirapikan, bentuknya seperti ini. Angkanya tentu berbeda dengan milikmu:

```json
{
  "latitude": -6.221441,
  "longitude": 106.856186,
  "timezone": "Asia/Jakarta",
  "current_units": {
    "temperature_2m": "°C",
    "relative_humidity_2m": "%"
  },
  "current": {
    "time": "2026-12-27T11:15",
    "temperature_2m": 30.0,
    "relative_humidity_2m": 74
  }
}
```

Selamat, kamu baru saja memakai REST API. Suhu Jakarta saat itu 30 °C, dengan kelembapan 74%. Beberapa baris tidak ditampilkan di sini supaya ringkas.

## Membaca alamat API

![Ilustrasi: alamat API terdiri dari protokol, server, endpoint, dan parameter](../assets/images/api-firebase/bagian-alamat.svg)

| Bagian | Contoh | Artinya |
|---|---|---|
| Protokol | `https://` | Percakapannya dienkripsi, jadi tidak bisa dibaca orang di jalan |
| Server | `api.open-meteo.com` | Komputer yang dituju |
| Endpoint | `/v1/forecast` | Jenis data yang diminta, yaitu perkiraan cuaca |
| Parameter | `?latitude=-6.2&longitude=106.82` | Rinciannya, yaitu lokasinya |

Parameter dimulai dengan `?`. Setiap parameter ditulis `nama=nilai`, dan dipisahkan dengan `&`.

`v1` adalah versi API. Kalau suatu hari bentuknya berubah besar, pembuatnya bisa membuat `v2` tanpa merusak aplikasi yang masih memakai `v1`.

!!! tip "Coba ganti"
    Ubah `latitude=-6.2&longitude=106.82` menjadi `latitude=-6.92&longitude=107.61`, lalu tekan Enter. Sekarang kamu melihat cuaca Bandung.

## Kata kerja: GET, POST, PUT, DELETE

Bayangkan API untuk aplikasi catatan. Alamatnya bisa sama, tetapi metodenya menentukan tindakannya:

| Metode | Artinya | Contoh | Mirip di Room |
|---|---|---|---|
| **GET** | Ambil | `GET /catatan` mengambil semua catatan | `@Query("SELECT ...")` |
| **POST** | Buat baru | `POST /catatan` menambah catatan | `@Insert` |
| **PUT** | Ganti | `PUT /catatan/7` mengganti catatan nomor 7 | `@Update` |
| **DELETE** | Hapus | `DELETE /catatan/7` menghapus catatan nomor 7 | `@Delete` |

Ada juga **PATCH**, untuk mengubah sebagian isinya saja.

GET hanya membaca, jadi aman diulang. POST berbeda: mengirimnya dua kali bisa membuat dua catatan. Ingat ini kalau nanti kamu membuat tombol **Coba lagi**.

API cuaca hanya menyediakan data untuk dibaca, jadi di artikel berikutnya kita cukup memakai GET.

## Membaca JSON

**JSON** adalah cara menulis data sebagai teks, sehingga bisa dibaca berbagai bahasa pemrograman. Isinya hanya beberapa bentuk:

| Di JSON | Contoh | Di Kotlin |
|---|---|---|
| Objek `{ }` | `{ "kota": "Bandung" }` | `data class` |
| Daftar `[ ]` | `[29.8, 31.4]` | `List` |
| Teks | `"Bandung"` | `String` |
| Angka | `24` atau `29.7` | `Int` atau `Double` |
| Benar atau salah | `true` | `Boolean` |
| Kosong | `null` | `null` |

Objek boleh berisi objek lain. Untuk mengambil suhu dari jawaban tadi, telusuri dari luar ke dalam: buka `current`, lalu `temperature_2m`.

```mermaid
flowchart TD
    A[Jawaban] --> B[timezone: Asia/Jakarta]
    A --> C[current]
    C --> D[temperature_2m: 30.0]
    C --> E[relative_humidity_2m: 74]
```

Aturan tulisnya ketat: nama harus diapit **kutip dua**, dan tidak boleh ada koma setelah isi terakhir.

## Kode status

Setiap jawaban membawa angka tiga digit. Angka pertamanya sudah cukup untuk mengetahui keadaannya:

| Kode | Artinya | Contoh |
|---|---|---|
| **2xx** | Berhasil | `200` OK, `201` data dibuat |
| **3xx** | Pindah alamat | `301` pindah permanen |
| **4xx** | Permintaannya bermasalah | `400` isinya salah, `401` belum masuk, `404` tidak ditemukan, `429` terlalu sering meminta |
| **5xx** | Servernya bermasalah | `500` kesalahan di server, `503` sedang tidak melayani |

Cara mudah mengingatnya: 4xx berarti **kita** yang perlu memperbaiki, sedangkan 5xx berarti **mereka**.

Coba buat kesalahan dengan sengaja. Alamat ini meminta data bernama `salah`:

[https://api.open-meteo.com/v1/forecast?latitude=-6.2&longitude=106.82&current=salah](https://api.open-meteo.com/v1/forecast?latitude=-6.2&longitude=106.82&current=salah){ target="_blank" rel="noopener" }

Server menjawab dengan kode 400, dan isinya menjelaskan penyebabnya:

```json
{ "error": true, "reason": "Invalid value: ... from invalid String value salah" }
```

Ada juga keadaan **tanpa kode sama sekali**, misalnya saat internet mati. Permintaannya tidak pernah sampai, jadi tidak ada yang menjawab. Aplikasi harus siap menghadapi keduanya.

??? example "Melihat kode status dari terminal"
    Browser tidak menampilkan kodenya secara langsung. Di Terminal, tambahkan `-i` supaya kode dan header ikut terlihat:

    ```bash
    curl -i "https://api.open-meteo.com/v1/forecast?latitude=-6.2&longitude=106.82&current=temperature_2m"
    ```

    Baris pertamanya:

    ```text
    HTTP/1.1 200 OK
    ```

## Bagaimana dengan aplikasi Android?

Urutannya sama seperti di browser, hanya saja jawabannya diubah menjadi objek Kotlin, lalu ditampilkan dengan Compose:

```mermaid
sequenceDiagram
    participant A as Aplikasi
    participant S as Server
    A->>S: GET /v1/forecast
    Note over A: Menunggu, tampilkan "Mengambil cuaca…"
    S-->>A: 200 OK dan JSON
    Note over A: JSON menjadi objek Kotlin
    Note over A: Tampilkan 30°C
```

Yang membedakannya dengan Room adalah **waktu tunggu** dan **kemungkinan gagal**. Database di HP menjawab hampir seketika. Internet bisa lambat, terputus, atau servernya sedang rusak. Karena itu, layar harus punya tiga keadaan: menunggu, berhasil, dan gagal.

## Etika dan keamanan memakai API

- **Baca syaratnya.** Open-Meteo gratis untuk pemakaian nonkomersial, membatasi jumlah permintaan, dan meminta sumbernya dicantumkan di dekat data.
- **Jangan meminta terlalu sering.** Cuaca tidak berubah setiap detik. Permintaan berlebihan bisa membuatmu diblokir dengan kode 429.
- **Selalu pakai `https`**, bukan `http`. Aplikasi Android modern menolak `http` secara bawaan.
- **Jaga kunci API.** Sebagian layanan memberi kunci (*API key*) untuk mengenali pemakainya. Jangan menyimpannya di GitHub. Kunci yang ada di dalam aplikasi juga bisa dibongkar orang, jadi kunci yang benar-benar rahasia harus disimpan di server.

## Latihan

1. Pada alamat `https://api.toko.id/v2/produk?kategori=buku&urut=harga`, sebutkan server, endpoint, dan parameternya.
2. Metode apa yang dipakai untuk: (a) melihat daftar teman, (b) menghapus foto, (c) mengirim komentar baru?
3. Aplikasi menerima kode 503. Apakah kodemu yang salah? Apa yang sebaiknya ditampilkan?
4. Ambil suhu kotamu lewat browser. Cari lintang dan bujurnya di aplikasi peta.

??? success "Jawaban nomor 1"
    Servernya `api.toko.id`, endpoint-nya `/v2/produk`, dan parameternya `kategori=buku` serta `urut=harga`.

??? success "Jawaban nomor 2"
    (a) GET, (b) DELETE, (c) POST.

??? success "Jawaban nomor 3"
    Kemungkinan besar bukan, karena 5xx berasal dari server. Tampilkan pesan bahwa layanan sedang bermasalah, lalu sediakan tombol **Coba lagi**.

??? success "Jawaban nomor 4"
    Ganti `latitude` dan `longitude` di alamat tadi. Contohnya, Medan memakai `latitude=3.59&longitude=98.67`. Untuk tempat di selatan khatulistiwa, lintangnya negatif.

## Ringkasan

- API adalah aturan supaya dua program bisa saling berbicara, dan REST adalah gaya merancangnya lewat web.
- Aplikasi mengirim **permintaan**, dan server mengirim **jawaban**.
- Alamat API terdiri dari protokol, server, endpoint, dan parameter.
- GET mengambil, POST membuat, PUT mengganti, dan DELETE menghapus.
- Datanya biasanya ditulis sebagai JSON.
- Kode 2xx berarti berhasil, 4xx permintaannya bermasalah, dan 5xx servernya bermasalah.

Berikutnya, kita melakukan hal yang sama dari aplikasi Android: [Mengambil Data dengan Retrofit](retrofit.md).

## Referensi

- [Dokumentasi Open-Meteo](https://open-meteo.com/en/docs)
- [Pengantar HTTP, MDN](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Overview)
- [Metode HTTP, MDN](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Methods)
- [Kode status HTTP, MDN](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Status)
- [Mengenal JSON](https://www.json.org/json-id.html)
