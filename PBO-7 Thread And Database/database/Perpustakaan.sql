-- Database: Perpustakaan
DROP DATABASE IF EXISTS `Perpustakaan`;
CREATE DATABASE `Perpustakaan`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `Perpustakaan`;

-- Tabel Buku
CREATE TABLE `Buku` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `nama` VARCHAR(200) NOT NULL,
  `penulis` VARCHAR(150) NOT NULL,
  `tanggal_publikasi` DATE NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabel Pengunjung
CREATE TABLE `Pengunjung` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `nama` VARCHAR(150) NOT NULL,
  `no_telpon` VARCHAR(20) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabel Penjaga
CREATE TABLE `Penjaga` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `nama` VARCHAR(150) NOT NULL,
  `no_telpon` VARCHAR(20) NOT NULL,
  `jadwal_shift` ENUM('PAGI', 'SIANG', 'MALAM') NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabel Junction Peminjaman
CREATE TABLE `Peminjaman` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `buku_id` INT UNSIGNED NOT NULL,
  `pengunjung_id` INT UNSIGNED NOT NULL,
  `penjaga_id` INT UNSIGNED NOT NULL,
  `tanggal_dipinjam` DATE NOT NULL,
  `tanggal_harus_dikembalikan` DATE NOT NULL,
  `status` ENUM('Dipinjam', 'Melewati masa tanggal', 'Sudah dikembalikan') NOT NULL DEFAULT 'dipinjam',
  PRIMARY KEY (`id`),
  KEY `idx_peminjaman_buku` (`buku_id`),
  KEY `idx_peminjaman_pengunjung` (`pengunjung_id`),
  KEY `idx_peminjaman_penjaga` (`penjaga_id`),
  CONSTRAINT `fk_peminjaman_buku`
    FOREIGN KEY (`buku_id`) REFERENCES `Buku` (`id`)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_peminjaman_pengunjung`
    FOREIGN KEY (`pengunjung_id`) REFERENCES `Pengunjung` (`id`)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_peminjaman_penjaga`
    FOREIGN KEY (`penjaga_id`) REFERENCES `Penjaga` (`id`)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Data contoh (opsional)
INSERT INTO `Buku` (`nama`, `penulis`, `tanggal_publikasi`) VALUES
  ('Laskar Pelangi', 'Andrea Hirata', '2005-09-01'),
  ('Bumi Manusia', 'Pramoedya Ananta Toer', '1980-08-17'),
  ('Atomic Habits', 'James Clear', '2018-10-16');

INSERT INTO `Pengunjung` (`nama`, `no_telpon`) VALUES
  ('Budi Santoso', '081234567890'),
  ('Siti Rahma', '085678901234');

INSERT INTO `Penjaga` (`nama`, `no_telpon`, `jadwal_shift`) VALUES
  ('Andi Wijaya', '081122334455', 'PAGI'),
  ('Dewi Lestari', '081988776655', 'SIANG'),
  ('Rudi Hartono', '082133445566', 'MALAM');

INSERT INTO `Peminjaman` (
  `buku_id`,
  `pengunjung_id`,
  `penjaga_id`,
  `tanggal_dipinjam`,
  `tanggal_harus_dikembalikan`,
  `status`
) VALUES
  (1, 1, 1, '2026-12-01', '2026-12-08', 'Sudah dikembalikan'),
  (2, 1, 2, '2026-12-10', '2026-12-17', 'Melewati masa tanggal'),
  (3, 2, 3, '2026-12-20', '2026-12-27', 'Dipinjam');
