# COPE: Canteen Ordering & Payment Efficiency

Sistem pemesanan dan antrean kantin Fakultas Teknik Universitas Mataram berbasis aplikasi desktop Java.

Proyek Praktikum Pemrograman Berorientasi Objek, Program Studi Teknik Informatika, Universitas Mataram, 2026.

> **Status:** tahap perancangan. Fitur dan struktur di bawah ini merupakan rencana dan akan diperbarui mengikuti pengerjaan.

## Latar Belakang

Kantin Fakultas Teknik sudah menerima pembayaran QRIS, tetapi proses lainnya masih manual. Perubahan harga dan stok habis sering baru diketahui setelah mahasiswa mengantre, dan penjual harus mencocokkan bukti bayar dengan pesanan satu per satu. Pada jam istirahat, antrean menumpuk dan pesanan rawan salah catat.

COPE dirancang untuk menyatukan informasi menu, pemesanan, pembayaran, dan antrean dalam satu sistem.

## Rencana Fitur

| Peran | Yang dapat dilakukan |
|-------|----------------------|
| Pembeli | Melihat menu dan stok, memesan, membayar, memantau status pesanan |
| Penjual | Melihat antrean pesanan secara FIFO, mengubah status (Diterima, Diproses, Siap) |
| Admin | Mengelola menu dan stok, melihat laporan penjualan harian |

**Batasan:** pembayaran QRIS hanya disimulasikan dengan tombol konfirmasi dan tidak terhubung ke layanan pembayaran asli.

## Rencana Penerapan Konsep PBO

| Konsep | Penerapan |
|--------|-----------|
| Abstract class | `Pengguna`, `Produk` |
| Inheritance | `Pembeli`, `Penjual`, `Admin` turunan `Pengguna`; `Makanan`, `Minuman` turunan `Produk` |
| Interface | `Pembayaran` (QRIS dan Tunai), `Laporan` |
| Polymorphism | Pembayaran dan `hitungHarga()` diproses melalui tipe induk atau interface |
| GUI | Halaman login dan tiga dashboard dengan Java Swing |
| Thread | Batas waktu bayar, pembaruan antrean, status, dan stok |
| JDBC | Penyimpanan data di MySQL melalui kelas DAO |

## Teknologi

Java, Java Swing, JDBC, MySQL, MySQL Connector/J, dan Visual Studio Code.

## Struktur Folder

```
.
├── src/       kode sumber Java
├── lib/       library (MySQL Connector/J)
└── README.md
```

## Cara Menjalankan

Panduan instalasi database dan menjalankan aplikasi akan dilengkapi setelah versi pertama siap.

## Tim Pengembang (Kelompok 3)

| Nama | NIM |
|------|-----|
| Jauda Avaro Zufaru | F1D02410059 |
| Imas Nazalia Rahmawati | F1D02410055 |
| Jasmine Aulia Santoso | F1D02410010 |
