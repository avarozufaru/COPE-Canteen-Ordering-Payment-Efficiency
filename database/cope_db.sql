DROP DATABASE IF EXISTS cope_db;
CREATE DATABASE cope_db;
USE cope_db;

CREATE TABLE pengguna (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    peran    ENUM('PENJUAL', 'ADMIN') NOT NULL
);

CREATE TABLE produk (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nama     VARCHAR(60) NOT NULL,
    kategori ENUM('MAKANAN', 'MINUMAN', 'GORENGAN') NOT NULL,
    harga    INT NOT NULL,
    stok     INT NOT NULL DEFAULT 0,
    aktif    TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE pesanan (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    kode           VARCHAR(10) NOT NULL,
    waktu          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total          INT NOT NULL,
    metode_bayar   ENUM('QRIS', 'TUNAI') NOT NULL,
    status_bayar   ENUM('BELUM_BAYAR', 'LUNAS', 'DIBATALKAN') NOT NULL,
    status_pesanan ENUM('MENUNGGU', 'DIPROSES', 'SIAP', 'SELESAI', 'DIBATALKAN') NOT NULL DEFAULT 'MENUNGGU',
    batas_bayar    DATETIME NULL
);

CREATE TABLE detail_pesanan (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_pesanan   INT NOT NULL,
    id_produk    INT NOT NULL,
    jumlah       INT NOT NULL,
    harga_satuan INT NOT NULL,
    FOREIGN KEY (id_pesanan) REFERENCES pesanan(id),
    FOREIGN KEY (id_produk) REFERENCES produk(id)
);

INSERT INTO pengguna (username, password, peran) VALUES
('penjual', '123', 'PENJUAL'),
('admin',   '123', 'ADMIN');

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
