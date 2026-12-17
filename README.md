# COPE: Canteen Ordering & Payment Efficiency

Aplikasi desktop Java untuk pemesanan mandiri dan antrean Kantin Fakultas Teknik Universitas Mataram.

Proyek Praktikum Pemrograman Berorientasi Objek, Program Studi Teknik Informatika, Universitas Mataram, 2026.

## Latar Belakang

Pada jam istirahat, antrean di Kantin Fakultas Teknik menumpuk karena pemesanan, pembayaran, dan pencatatan pesanan masih dilakukan satu per satu secara langsung. COPE memindahkan pemesanan ke layar mandiri: pembeli memilih menu, membayar, lalu cukup menunggu kodenya muncul di papan antrean. Penjual menerima pesanan dalam urutan yang jelas, dan admin dapat melihat laporan penjualan kapan saja.

## Fitur

| Peran | Yang dapat dilakukan |
|-------|----------------------|
| Pembeli | Tanpa akun. Melihat menu dan stok, mengisi keranjang, membayar dengan QRIS atau Tunai (Cash), mendapatkan kode pesanan, memantau papan antrean |
| Penjual | Memproses antrean pesanan secara FIFO, menerima pembayaran tunai, menandai pesanan siap dan sudah diambil, mengatur stok menu harian |
| Admin | Menambah, mengubah, menonaktifkan, dan menghapus menu, melihat laporan penjualan harian dan bulanan |

Pembayaran QRIS memiliki batas waktu 3 menit dan pesanan baru tersimpan setelah pembeli menekan Sudah Bayar. Pesanan tunai harus dibayar ke penjual dalam 5 menit; jika tidak, pesanan dibatalkan otomatis dan stoknya dikembalikan.

Kode pesanan berformat `L-007`: huruf menunjukkan bulan (A = Januari sampai L = Desember) dan angka adalah nomor urut pada hari itu.

## Penerapan Konsep PBO

| Konsep | Penerapan |
|--------|-----------|
| Abstract class | `Pengguna`, `Produk` |
| Inheritance | `PenggunaPenjual` dan `PenggunaAdmin` turunan `Pengguna`; `ProdukMakanan`, `ProdukMinuman`, `ProdukGorengan` turunan `Produk`; `TemaTombol`, `TemaPanel`, `TemaKartuProduk`, `TemaQris` turunan komponen Swing |
| Interface | `Pembayaran`, diimplementasikan oleh `PembayaranQris` dan `PembayaranTunai` |
| Polymorphism | `pengguna.buatDashboard()` membuka dashboard sesuai peran; pesanan disimpan lewat tipe `Pembayaran` |
| Encapsulation | Atribut `private` dengan getter pada kelas model |
| GUI dan Event Handling | Java Swing, dialog `JOptionPane`, tema terpusat di kelas `Tema` |
| Thread | `PesananRefresh` (pembaruan otomatis papan antrean dan antrean penjual), `PembayaranTimer` (hitung mundur pembayaran QRIS) |
| JDBC | `Koneksi`, `PenggunaDAO`, `ProdukDAO`, `PesananDAO` dengan MySQL |

## Cara Menjalankan

1. Pasang JDK, VS Code dengan Extension Pack for Java, dan MySQL (XAMPP atau Laragon).
2. Nyalakan MySQL, lalu jalankan seluruh isi `database/cope_db.sql` di phpMyAdmin atau HeidiSQL.
3. Jika MySQL memakai password, ubah `PASS` di `src/Koneksi.java`.
4. Buka folder proyek di VS Code, buka `src/Main.java`, lalu tekan Run.

Aplikasi langsung membuka layar pemesanan pembeli. Halaman masuk staf dibuka dengan mengklik tiga kali tulisan "Terima kasih sudah jajan di Kantin Teknik" di bagian bawah layar.

| Username | Password | Peran |
|----------|----------|-------|
| penjual | 123 | Penjual |
| admin | 123 | Admin |

## Tim Pengembang (Kelompok 3)

| Nama | NIM |
|------|-----|
| Jauda Avaro Zufaru | F1D02410059 |
| Imas Nazalia Rahmawati | F1D02410055 |
| Jasmine Aulia Santoso | F1D02410010 |
