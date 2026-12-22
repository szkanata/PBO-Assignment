# Sistem Database Perpustakaan (Interactive GUI - Thread & Database)

Aplikasi desktop berbasis Java Swing yang terhubung ke database MySQL `Perpustakaan` untuk mengelola data **Buku**, **Pengunjung**, **Penjaga**, dan **Peminjaman** secara interaktif dengan pemrosesan database pada `Thread` terpisah.

## Struktur Folder

```text
Thread And Database/
├── database/
│   └── Perpustakaan.sql               # Skema database & data awal
├── lib/
│   └── mysql-connector-j-26.10.0.jar  # Driver JDBC MySQL
├── src/
│   ├── DatabaseConfig.java            # Konfigurasi koneksi JDBC MySQL
│   ├── PerpustakaanDAO.java           # Operasi CRUD (INSERT, SELECT, UPDATE, DELETE)
│   ├── TableInputDialog.java          # Form input/edit dinamis per tabel (tanpa id)
│   ├── PerpustakaanApp.java           # Jendela utama GUI, menu tabel, & aksi baris
└── README.md
```
# Tampilan Aplikasi
![Tampilan GUI Sistem Database Perpustakaan](assets/Screenshot%202026-12-23%20014414.png)

## Skema Database

Database `Perpustakaan` terdiri dari 4 tabel (atribut `id` bertipe `AUTO_INCREMENT` sehingga diisi otomatis oleh database):

1. **Buku**: `nama`, `penulis`, `tanggal_publikasi` (`DATE`)
2. **Pengunjung**: `nama`, `no_telpon`
3. **Penjaga**: `nama`, `no_telpon`, `jadwal_shift` (`ENUM('PAGI', 'SIANG', 'MALAM')`)
4. **Peminjaman**: `buku_id` (FK), `pengunjung_id` (FK), `penjaga_id` (FK), `tanggal_dipinjam` (`DATE`), `tanggal_harus_dikembalikan` (`DATE`), `status` (`ENUM('Dipinjam', 'Melewati masa tanggal', 'Sudah dikembalikan')`)

## Fitur Utama GUI

- **Pratinjau Tabel**: Menampilkan isi tabel `Buku`, `Pengunjung`, `Penjaga`, dan `Peminjaman` secara langsung melalui tombol `Lihat <Tabel>`.
- **Tambah Data**:
  - Pilih tabel melalui tombol `+ Tambah <Tabel>` atau menu bar `Tambah Data`.
  - Isi seluruh atribut tabel (kecuali `id`). Untuk tabel `Peminjaman`, referensi `buku_id`, `pengunjung_id`, dan `penjaga_id` dipilih melalui dropdown.
  - Tekan **Cancel** untuk membatalkan, atau **OK** untuk menyimpan.
  - Saat menyimpan, muncul status `"Menyimpan perubahan..."` pada `Thread` terpisah selama 1 detik sebelum menampilkan pesan `"Perubahan tersimpan!"`.
- **Update Baris**:
  - Klik **`Update Baris`** (atau menu `Update Data -> Update Baris dari Tabel Aktif`).
  - Klik baris yang ingin diubah pada tabel, lalu tekan **Cancel** untuk batal atau **OK** untuk membuka form edit yang sudah terisi nilai sebelumnya.
- **Hapus Baris**:
  - Klik **`- Hapus Baris`** (atau menu `Hapus Data -> Hapus Baris dari Tabel Aktif`).
  - Klik baris yang ingin dihapus pada tabel, lalu tekan **Cancel** untuk batal atau **OK**.
  - Menekan **OK** akan memunculkan dialog **konfirmasi tambahan** sebelum menghapus baris dari database.

## Prasyarat & Persiapan

1. **Java JDK** (dikompilasi dan diuji dengan JDK 26).
2. **MySQL Server** aktif di `localhost:3306` (default user: `root`, password: `""`; dapat diubah di `src/DatabaseConfig.java`).
3. Import file `database/Perpustakaan.sql` ke MySQL sebelum menjalankan aplikasi.

## Cara Kompilasi & Menjalankan

Buka terminal/PowerShell, masuk ke folder `src`:

```powershell
cd "C:\Users\LENOVO\OOPTugas\Thread And Database\src"
```

Kompilasi seluruh file Java:

```powershell
javac -cp "..\lib\mysql-connector-j-26.10.0.jar;." DatabaseConfig.java PerpustakaanDAO.java TableInputDialog.java PerpustakaanApp.java
```

Jalankan aplikasi GUI:

```powershell
java -cp "..\lib\mysql-connector-j-26.10.0.jar;." PerpustakaanApp
```
