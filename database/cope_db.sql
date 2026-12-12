-- =====================================================
-- COPE: Canteen Ordering & Payment Efficiency
-- Skrip database MySQL
-- Jalankan seluruh isi file ini sekali di phpMyAdmin / HeidiSQL / MySQL CLI
-- =====================================================

DROP DATABASE IF EXISTS cope_db;
CREATE DATABASE cope_db;
USE cope_db;

-- Tabel pengguna: semua akun (pembeli, penjual, admin)
CREATE TABLE pengguna (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    peran    ENUM('PEMBELI', 'PENJUAL', 'ADMIN') NOT NULL
);

-- Tabel produk: menu kantin
CREATE TABLE produk (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nama     VARCHAR(60) NOT NULL,
    kategori ENUM('MAKANAN', 'MINUMAN', 'GORENGAN') NOT NULL,
    harga    INT NOT NULL,
    stok     INT NOT NULL DEFAULT 0,
    aktif    TINYINT(1) NOT NULL DEFAULT 1
);

-- Tabel pesanan: satu baris = satu transaksi
CREATE TABLE pesanan (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    kode           VARCHAR(10) NOT NULL,
    id_pembeli     INT NOT NULL,
    waktu          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total          INT NOT NULL,
    metode_bayar   ENUM('QRIS', 'TUNAI') NOT NULL,
    status_bayar   ENUM('BELUM_BAYAR', 'MENUNGGU_VERIFIKASI', 'LUNAS', 'DIBATALKAN') NOT NULL DEFAULT 'BELUM_BAYAR',
    status_pesanan ENUM('MENUNGGU', 'DIPROSES', 'SIAP', 'SELESAI', 'DIBATALKAN') NOT NULL DEFAULT 'MENUNGGU',
    batas_bayar    DATETIME NOT NULL,
    FOREIGN KEY (id_pembeli) REFERENCES pengguna(id)
);

-- Tabel detail_pesanan: isi tiap pesanan
-- harga_satuan disimpan agar riwayat tidak berubah saat admin mengganti harga
CREATE TABLE detail_pesanan (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_pesanan   INT NOT NULL,
    id_produk    INT NOT NULL,
    jumlah       INT NOT NULL,
    harga_satuan INT NOT NULL,
    FOREIGN KEY (id_pesanan) REFERENCES pesanan(id),
    FOREIGN KEY (id_produk) REFERENCES produk(id)
);

-- =====================================================
-- DATA AWAL
-- =====================================================

-- Akun contoh (password masih teks biasa, cukup untuk simulasi)
-- Pembeli baru bisa mendaftar sendiri lewat aplikasi; penjual dan admin hanya dari sini
INSERT INTO pengguna (username, password, peran) VALUES
('pembeli', '123', 'PEMBELI'),
('pembeli2', '123', 'PEMBELI'),
('penjual', '123', 'PENJUAL'),
('admin', '123', 'ADMIN');

-- Menu kantin Fakultas Teknik
INSERT INTO produk (nama, kategori, harga, stok) VALUES
('Nasi Campur',          'MAKANAN', 10000, 30),
('Nasi Campur Lengkap',  'MAKANAN', 15000, 20),
('Nasi Ayam Lalapan',    'MAKANAN', 10000, 25),
('Soto Ayam',            'MAKANAN', 10000, 20),
('Nasi Goreng',          'MAKANAN', 10000, 20),
('Mie Goreng',           'MAKANAN',  8000, 20),
('Es Extra Joss Susu',   'MINUMAN',  6000, 30),
('Es Extra Joss',        'MINUMAN',  4000, 30),
('Kopi',                 'MINUMAN',  5000, 30),
('Kopi Susu',            'MINUMAN',  5000, 30),
('Es Teh',               'MINUMAN',  4000, 30),
('Air Mineral',          'MINUMAN',  3000, 40),
('Good Day Botol',       'MINUMAN',  5000, 24),
('Fresh Tea Botol',      'MINUMAN',  5000, 24),
('Pisang Coklat',        'GORENGAN', 2000, 40),
('Tempe Goreng',         'GORENGAN', 1000, 50),
('Ote-ote',              'GORENGAN', 1000, 50);
