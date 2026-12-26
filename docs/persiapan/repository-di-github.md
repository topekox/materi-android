# Repository di GitHub

Di artikel [Dasar Git](dasar-git.md), semua riwayat hanya tersimpan di komputermu. Sekarang kita mengirimnya ke GitHub, supaya ada cadangan dan bisa dibuka dari komputer lain.

Setelah membaca artikel ini, kamu bisa:

- membuat repository di GitHub
- mengirim dan mengambil perubahan dengan `push` dan `pull`
- menyalin repository dengan `clone`
- menggabungkan branch lewat pull request

!!! info "Sebelum mulai"
    Siapkan akun [GitHub](https://github.com) dan folder `latihan-git` dari artikel sebelumnya.

## Lokal dan remote

Repository di komputermu disebut **lokal**, sedangkan yang ada di GitHub disebut **remote**.

```mermaid
flowchart LR
    A[Repository lokal] -->|git push| B[GitHub]
    B -->|git pull| A
    B -->|git clone| C[Komputer lain]
```

| Perintah | Kegunaannya |
|---|---|
| `git push` | Mengirim commit ke GitHub |
| `git pull` | Mengambil commit dari GitHub dan menggabungkannya |
| `git clone` | Menyalin seluruh repository untuk pertama kali |

## Membuat repository

1. Di GitHub, klik tombol **+** di kanan atas, lalu pilih **New repository**.
2. Isi nama, misalnya `latihan-git`.
3. Pilih **Public** atau **Private**.
4. Jangan tambahkan README, `.gitignore`, atau lisensi. Biarkan pilihan lain sesuai bawaannya.
5. Klik **Create repository**.

| Pilihan | Siapa yang bisa melihat |
|---|---|
| **Public** | Semua orang |
| **Private** | Kamu dan orang yang kamu undang |

!!! note "Mengapa harus kosong?"
    Repository lokal kita sudah punya riwayat. Kalau GitHub membuat README, kedua riwayat itu berbeda dan `push` pertama akan ditolak.

!!! danger "Periksa sebelum memilih Public"
    Pastikan tidak ada kata sandi, API key, atau file keystore di dalam riwayat. Kalau rahasia telanjur terkirim, segera ganti rahasianya. Menghapus filenya saja tidak cukup.

## Masuk ke GitHub dari terminal

Untuk alamat HTTPS, Git tidak menerima kata sandi akun GitHub. Cara yang mudah untuk pemula adalah **GitHub CLI**:

1. Pasang dari [cli.github.com](https://cli.github.com).
2. Jalankan perintah berikut:

    ```bash
    gh auth login
    ```

3. Pilih **GitHub.com**, lalu **HTTPS**. Jawab **Y** saat ditanya apakah Git memakai akun GitHub-mu, lalu masuk lewat browser.

Pengguna Windows juga bisa memakai **Git Credential Manager**, yang biasanya sudah disertakan dalam Git for Windows. Jendela untuk masuk akan muncul saat `push` pertama.

!!! tip "Menyembunyikan email"
    Di GitHub, buka **Settings → Emails** dan aktifkan **Keep my email addresses private**. Pakai alamat `noreply` yang ditampilkan di sana untuk `git config --global user.email`. Commit lama tetap memakai email sebelumnya.

## Mengirim ke GitHub

Dari folder `latihan-git`, hubungkan repository lokal ke GitHub. Ganti `NAMA-AKUN` dengan nama akunmu:

```bash
git remote add origin https://github.com/NAMA-AKUN/latihan-git.git
git remote -v
```

`origin` adalah nama yang lazim dipakai untuk remote utama. Perintah kedua menampilkan alamatnya supaya bisa diperiksa. Lalu kirim branch `main`:

```bash
git push -u origin main
```

```text
 * [new branch]      main -> main
branch 'main' set up to track 'origin/main'.
```

Opsi `-u` menghubungkan `main` di komputer dengan `main` di GitHub. Selanjutnya cukup jalankan `git push`. Muat ulang halaman repository di browser, dan file-filemu akan muncul di sana.

## Menyalin repository

Untuk mengambil repository di komputer lain, gunakan `clone`:

```bash
git clone https://github.com/NAMA-AKUN/latihan-git.git
```

Hasilnya adalah folder baru berisi semua file dan riwayatnya. Remote `origin` langsung terpasang.

## Mengambil perubahan

Kalau ada commit baru di GitHub, ambil dengan:

```bash
git pull
```

Kalau tidak ada yang baru, Git menjawab `Already up to date.`

### Saat push ditolak

`push` ditolak kalau GitHub punya commit yang belum ada di komputermu:

```text
 ! [rejected]        main -> main (fetch first)
error: failed to push some refs to '...'
```

Ambil dan gabungkan dulu perubahannya, lalu kirim lagi:

```bash
git pull --no-rebase
git push
```

Opsi `--no-rebase` meminta Git menggabungkan dengan merge. Git mungkin membuka editor untuk pesan commit; simpan lalu tutup. Kalau muncul konflik, selesaikan seperti di artikel [Dasar Git](dasar-git.md#menyelesaikan-konflik).

!!! danger "Jangan asal memakai --force"
    `git push --force` bisa menghapus commit orang lain di GitHub. Untuk masalah di atas, gunakan `git pull`.

## Pull request

**Pull request (PR)** adalah usulan untuk menggabungkan satu branch ke branch lain. Perubahannya bisa diperiksa dan dibahas dulu sebelum masuk ke `main`.

1. Buat branch, commit perubahan, lalu kirim:

    ```bash
    git switch -c tambah-readme
    # buat README.md, lalu:
    git add README.md
    git commit -m "Tambah README"
    git push -u origin tambah-readme
    ```

2. Buka repository di GitHub, masuk ke tab **Pull requests**, lalu klik **New pull request**.
3. Pilih `main` sebagai tujuan dan `tambah-readme` sebagai asal. Periksa perubahannya, lalu buat pull request.
4. Kalau sudah sesuai, klik **Merge pull request** dan konfirmasi.
5. Perbarui `main` di komputermu:

    ```bash
    git switch main
    git pull
    git branch -d tambah-readme
    ```

Kalau bekerja sendiri, kamu boleh langsung `push` ke `main`. Meski begitu, pull request tetap berguna untuk memeriksa ulang pekerjaanmu.

## README

GitHub menampilkan isi `README.md` di halaman depan repository. Untuk proyek Android, cukup tulis hal-hal berikut:

```markdown title="README.md"
# Halo Android

Aplikasi Android pertama saya.

## Cara menjalankan

1. Buka folder ini di Android Studio.
2. Tunggu Gradle sync selesai.
3. Pilih perangkat, lalu klik Run.
```

## Masalah yang sering muncul

??? question "Authentication failed"
    Git belum masuk ke akunmu, atau kamu memasukkan kata sandi akun. Jalankan `gh auth login`, lalu coba lagi.

??? question "remote origin already exists"
    Remote sudah pernah ditambahkan. Ganti alamatnya:

    ```bash
    git remote set-url origin https://github.com/NAMA-AKUN/latihan-git.git
    ```

??? question "Repository not found"
    Periksa nama akun dan nama repository dengan `git remote -v`. Untuk repository private, pastikan kamu masuk dengan akun yang punya akses.

??? question "Need to specify how to reconcile divergent branches"
    Komputermu dan GitHub sama-sama punya commit baru. Jalankan `git pull --no-rebase`.

## Latihan

1. Kirim `latihan-git` ke GitHub sebagai repository private.
2. Tambahkan `README.md` lewat pull request.
3. Apa perbedaan `git clone` dan `git pull`?

??? success "Contoh jawaban nomor 3"
    `git clone` menyalin seluruh repository ke folder baru dan biasanya dilakukan sekali. `git pull` mengambil perubahan terbaru ke repository yang sudah ada di komputer.

## Ringkasan

- GitHub menyimpan salinan repository secara online.
- Repository baru sebaiknya kosong kalau riwayat lokal sudah ada.
- `push` mengirim, `pull` mengambil, dan `clone` menyalin untuk pertama kali.
- Kalau `push` ditolak, jalankan `pull` dulu.
- Pull request membantu memeriksa perubahan sebelum digabungkan.

## Referensi

- [Membuat repository baru](https://docs.github.com/en/repositories/creating-and-managing-repositories/creating-a-new-repository)
- [Mengirim kode lokal ke GitHub](https://docs.github.com/en/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github)
- [Menyimpan login GitHub di Git](https://docs.github.com/en/get-started/git-basics/caching-your-github-credentials-in-git)
- [Tentang pull request](https://docs.github.com/en/pull-requests/reference/pull-requests)
