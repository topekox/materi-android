# Dasar Git: Commit, Branch, Merge, dan Konflik

Git mencatat riwayat perubahan file. Dengan Git, kamu bisa kembali ke versi lama, mencoba ide baru tanpa merusak kode yang sudah berjalan, dan bekerja bersama orang lain.

Setelah membaca artikel ini, kamu bisa:

- menyimpan perubahan dengan commit
- membuat branch dan menggabungkannya
- menyelesaikan konflik
- membatalkan perubahan dengan aman

Kita akan berlatih dengan file teks biasa. Cara kerjanya sama persis untuk proyek Android.

## Git dan GitHub itu berbeda

- **Git** adalah alat yang mencatat riwayat di komputermu. Git bisa dipakai tanpa internet.
- **GitHub** adalah layanan online untuk menyimpan dan membagikan repository Git.

Artikel ini hanya membahas Git. GitHub dibahas di [Repository di GitHub](repository-di-github.md).

## Memasang Git

Periksa dulu apakah Git sudah ada. Buka terminal, lalu jalankan:

```bash
git --version
```

Kalau muncul nomor versi, misalnya `git version 2.52.0`, Git sudah siap. Kalau belum ada:

=== "Windows"

    Unduh dari [git-scm.com](https://git-scm.com/downloads), lalu ikuti petunjuk instalasinya. Setelah itu, buka **Git Bash** untuk menjalankan perintah di artikel ini.

=== "macOS"

    ```bash
    xcode-select --install
    ```

=== "Linux (Ubuntu)"

    ```bash
    sudo apt install git
    ```

### Pengaturan pertama

Git mencantumkan nama dan email di setiap commit. Atur sekali saja, dan ganti dengan milikmu:

```bash
git config --global user.name "Budi"
git config --global user.email "budi@example.com"
git config --global init.defaultBranch main
```

!!! warning "Email ini bisa terlihat orang lain"
    Kalau repository dibuat publik, nama dan email di commit ikut terlihat. GitHub menyediakan alamat email khusus untuk menyembunyikan email aslimu.

## Tiga tempat dalam Git

Sebelum tersimpan di riwayat, perubahan melewati tiga tempat:

```mermaid
flowchart LR
    A[Working directory] -->|git add| B[Staging area]
    B -->|git commit| C[Repository]
```

| Tempat | Isinya |
|---|---|
| **Working directory** | File yang sedang kamu ubah |
| **Staging area** | Perubahan yang dipilih untuk disimpan |
| **Repository** | Riwayat yang sudah tersimpan |

Bayangkan mengirim paket: kamu memilih barang yang akan dikirim (`add`), lalu menutup dan memberi label kotaknya (`commit`).

## Membuat commit

### Membuat repository

```bash
mkdir latihan-git
cd latihan-git
git init
```

Buat file `catatan.md` di folder itu dengan editor teks, lalu isi:

```markdown title="catatan.md"
# Catatan Belajar

Topik: Android
```

### Melihat status

```bash
git status
```

```text
On branch main

No commits yet

Untracked files:
  (use "git add <file>..." to include in what will be committed)
	catatan.md
```

**Untracked** berarti Git melihat file itu, tetapi belum mencatatnya.

### Menyimpan perubahan

```bash
git add catatan.md
git commit -m "Tambah catatan belajar"
```

```text
[main (root-commit) 0539f9c] Tambah catatan belajar
 1 file changed, 3 insertions(+)
```

`0539f9c` adalah ID commit. ID di komputermu akan berbeda.

### Melihat perubahan dan riwayat

Tambahkan baris `Bahasa: Kotlin` di akhir file, lalu lihat perubahannya:

```bash
git diff
```

```diff
 Topik: Android
+Bahasa: Kotlin
```

Tanda `+` berarti baris ditambahkan, dan `-` berarti baris dihapus. Simpan perubahan itu, lalu lihat riwayatnya:

```bash
git commit -am "Tambah bahasa yang dipelajari"
git log --oneline
```

```text
1eb1f39 Tambah bahasa yang dipelajari
0539f9c Tambah catatan belajar
```

!!! note "Kapan memakai -am?"
    Opsi `-a` langsung menyertakan semua file yang **sudah pernah** dicatat Git. File baru tetap harus ditambahkan dengan `git add`.

!!! tip "Menulis pesan commit"
    Tulis singkat dan jelas, misalnya "Perbaiki tombol simpan". Hindari pesan seperti "update" atau "fix", karena sulit dipahami saat dibaca lagi nanti.

## Branch

Branch adalah jalur kerja terpisah. Kamu bisa mencoba perubahan di sana tanpa mengganggu branch `main`.

```bash
git switch -c tambah-jadwal
```

Opsi `-c` membuat branch baru dan langsung berpindah ke sana. Buat file `jadwal.md` berisi `Belajar setiap Sabtu`, lalu simpan:

```bash
git add jadwal.md
git commit -m "Tambah jadwal belajar"
```

Sekarang kembali ke `main`:

```bash
git switch main
```

File `jadwal.md` menghilang dari folder. File itu tidak terhapus, tetapi hanya ada di branch `tambah-jadwal`.

## Merge

Merge menggabungkan perubahan dari branch lain ke branch yang sedang aktif. Karena kita sudah di `main`, jalankan:

```bash
git merge tambah-jadwal
```

```text
Updating 1eb1f39..71106a4
Fast-forward
 jadwal.md | 1 +
 1 file changed, 1 insertion(+)
```

**Fast-forward** berarti `main` belum punya commit baru, sehingga Git cukup memajukannya ke commit terakhir. Branch yang sudah digabungkan bisa dihapus:

```bash
git branch -d tambah-jadwal
```

## Konflik

Konflik terjadi saat dua branch mengubah **bagian yang sama** dengan cara berbeda. Git tidak bisa menebak mana yang benar, jadi kamu yang memutuskan.

### Membuat konflik

1. Buat branch baru, ganti baris topik menjadi `Topik: Jetpack Compose`, lalu commit:

    ```bash
    git switch -c ubah-topik
    # ubah catatan.md, lalu:
    git commit -am "Ubah topik ke Jetpack Compose"
    ```

2. Kembali ke `main`, ganti baris yang sama menjadi `Topik: Dasar Android`, lalu commit:

    ```bash
    git switch main
    # ubah catatan.md, lalu:
    git commit -am "Ubah topik ke Dasar Android"
    ```

3. Gabungkan:

    ```bash
    git merge ubah-topik
    ```

    ```text
    Auto-merging catatan.md
    CONFLICT (content): Merge conflict in catatan.md
    Automatic merge failed; fix conflicts and then commit the result.
    ```

### Menyelesaikan konflik

Buka `catatan.md`. Git menandai bagian yang bertabrakan:

```text title="catatan.md"
# Catatan Belajar

<<<<<<< HEAD
Topik: Dasar Android
=======
Topik: Jetpack Compose
>>>>>>> ubah-topik
Bahasa: Kotlin
```

- Di antara `<<<<<<< HEAD` dan `=======` adalah versi branch aktif, yaitu `main`.
- Di antara `=======` dan `>>>>>>> ubah-topik` adalah versi branch yang digabungkan.

Tentukan hasil akhirnya, lalu **hapus ketiga baris penanda**. Kita bisa memilih salah satu versi atau menggabungkan keduanya:

```markdown title="catatan.md"
# Catatan Belajar

Topik: Dasar Android dan Jetpack Compose
Bahasa: Kotlin
```

Terakhir, beri tahu Git bahwa konfliknya sudah selesai:

```bash
git add catatan.md
git commit -m "Gabungkan perubahan topik"
```

Riwayatnya sekarang memperlihatkan dua jalur yang bertemu:

```bash
git log --oneline --graph
```

```text
*   fa1b4d4 Gabungkan perubahan topik
|\
| * e8baacd Ubah topik ke Jetpack Compose
* | 6899304 Ubah topik ke Dasar Android
|/
* 71106a4 Tambah jadwal belajar
* 1eb1f39 Tambah bahasa yang dipelajari
* 0539f9c Tambah catatan belajar
```

!!! tip "Bingung di tengah konflik?"
    Jalankan `git merge --abort` untuk membatalkan merge dan kembali ke keadaan sebelumnya.

## Membatalkan perubahan

| Keadaan | Perintah |
|---|---|
| Perubahan belum di-`add` | `git restore catatan.md` |
| Sudah di-`add`, belum di-commit | `git restore --staged catatan.md` |
| Sudah di-commit | `git revert HEAD` |

- `git restore --staged` hanya mengeluarkan file dari staging area. Isi filenya tetap.
- `git revert` membuat commit baru yang membatalkan commit terakhir. Riwayat lama tidak hilang, sehingga aman untuk kode yang sudah dibagikan.

!!! danger "Hati-hati dengan git restore"
    `git restore catatan.md` membuang perubahan yang belum disimpan, dan perubahan itu tidak bisa dikembalikan oleh Git.

## Git di proyek Android

Tidak semua file perlu dicatat. File bernama `.gitignore` berisi daftar yang harus diabaikan Git. Android Studio membuatkannya untuk proyek baru, termasuk untuk:

- `build/`: hasil build yang bisa dibuat ulang
- `.gradle/`: file sementara Gradle
- `local.properties`: lokasi SDK di komputermu

!!! danger "Jangan commit rahasia"
    Jangan pernah menyimpan kata sandi, API key, atau file keystore (`.jks`) ke Git. Menghapusnya di commit berikutnya tidak cukup, karena isinya masih ada di riwayat.

Git juga bisa dipakai lewat menu Git di Android Studio. Pahami dulu perintah dasarnya, supaya kamu tahu apa yang dilakukan setiap tombol.

## Masalah yang sering muncul

??? question "Author identity unknown"
    Nama dan email belum diatur. Jalankan perintah di bagian [Pengaturan pertama](#pengaturan-pertama).

??? question "not a git repository"
    Terminal berada di folder yang salah, atau `git init` belum dijalankan. Pindah ke folder proyek dengan `cd`.

??? question "nothing to commit, working tree clean"
    Ini bukan error. Semua perubahan sudah tersimpan.

## Latihan

1. Buat branch `tambah-target`, tambahkan file `target.md`, lalu gabungkan ke `main`.
2. Buat konflik di `jadwal.md` seperti contoh di atas, lalu selesaikan.
3. Mengapa sebaiknya fitur baru dikerjakan di branch terpisah?

??? success "Contoh jawaban nomor 1"
    ```bash
    git switch -c tambah-target
    # buat target.md, lalu:
    git add target.md
    git commit -m "Tambah target belajar"
    git switch main
    git merge tambah-target
    ```

??? success "Contoh jawaban nomor 3"
    Supaya `main` tetap berisi kode yang berjalan. Kalau fitur itu gagal, branch-nya bisa ditinggalkan tanpa memengaruhi kode utama.

## Ringkasan

| Perintah | Kegunaannya |
|---|---|
| `git init` | Membuat repository |
| `git status` | Melihat keadaan file |
| `git add` | Memilih perubahan |
| `git commit` | Menyimpan perubahan ke riwayat |
| `git diff` | Melihat isi perubahan |
| `git log` | Melihat riwayat |
| `git switch` | Berpindah atau membuat branch |
| `git merge` | Menggabungkan branch |
| `git restore`, `git revert` | Membatalkan perubahan |

## Referensi

- [Dokumentasi Git](https://git-scm.com/doc)
- [Buku Pro Git](https://git-scm.com/book)
