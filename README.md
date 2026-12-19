<div align="center">

# COPE: Canteen Ordering & Payment Efficiency

**Aplikasi Desktop Pemesanan Mandiri, Pembayaran, dan Manajemen Antrean FIFO Kantin Berbasis Java Swing, Thread, dan MySQL**

![Java](https://img.shields.io/badge/Java-JDK%208%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![GUI](https://img.shields.io/badge/GUI-Java%20Swing%20%2B%20AWT-E8622C?style=flat-square)
![Database](https://img.shields.io/badge/Database-MySQL%20%2F%20MariaDB-4479A1?style=flat-square&logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-MySQL%20Connector%2FJ%2026.10.0-C2571A?style=flat-square)
![Thread](https://img.shields.io/badge/Concurrency-Thread%20%2B%20invokeLater-5382A1?style=flat-square)
![Arsitektur](https://img.shields.io/badge/Pola-Model%20%E2%80%93%20DAO%20%E2%80%93%20GUI-2E8B47?style=flat-square)

[Latar Belakang](#1-latar-belakang-dan-tujuan) · [Fitur dan Peran](#2-peran-pengguna-fitur-utama-dan-use-case) · [Alur Pemesanan](#3-alur-pemesanan-pembayaran-dan-siklus-pesanan) · [Arsitektur dan PBO](#5-rancangan-kelas-dan-penerapan-konsep-pbo) · [Basis Data dan DAO](#6-rancangan-basis-data-jdbc-dan-pola-dao) · [Multithreading](#7-multithreading-dan-keamanan-edt) · [Cara Menjalankan](#9-panduan-instalasi-dan-cara-menjalankan) · [Galeri GUI](#11-galeri-antarmuka-gui) · [Tim Pengembang](#13-tim-pengembang)

</div>

---

<div align="center">
<table>
  <tr>
    <td align="center" width="26%">
      <img src="screenshots/01-kios-menu.png" alt="Layar Kios Pemesanan Pembeli" height="320" /><br/>
      <sub><b>Kios Pembeli</b> — Pilih menu &amp; stok langsung</sub>
    </td>
    <td align="center" width="37%">
      <img src="screenshots/09-penjual-antrean.png" alt="Dashboard Penjual Antrean FIFO" height="320" /><br/>
      <sub><b>Dashboard Penjual</b> — Antrean FIFO &amp; verifikasi tunai</sub>
    </td>
    <td align="center" width="37%">
      <img src="screenshots/12-admin-laporan.png" alt="Dashboard Admin Laporan Penjualan" height="320" /><br/>
      <sub><b>Dashboard Admin</b> — Ringkasan omzet &amp; laporan menu</sub>
    </td>
  </tr>
</table>
</div>

**COPE (*Canteen Ordering & Payment Efficiency*)** adalah aplikasi desktop Java untuk memindahkan proses pemesanan, pembayaran, dan pemantauan antrean kantin ke layar mandiri (*self-order kiosk*). Pembeli tidak perlu membuat akun: cukup memilih menu yang masih tersedia, membayar melalui **QRIS** atau **Tunai (Cash)**, mencatat kode antrean (misalnya `L-001`), lalu memantau status pesanannya di papan antrean tanpa menumpuk di depan meja penjual.

Di balik tampilannya, COPE menerapkan seluruh fondasi **Pemrograman Berorientasi Objek (PBO)** secara menyeluruh menggunakan **Java murni (`javax.swing`, `java.awt`, `java.sql`)** tanpa framework maupun GUI builder eksternal. Program memisahkan lapisan model (abstract class, pewarisan, interface, enkapsulasi), lapisan akses data (**JDBC + pola DAO** dengan transaksi `commit`/`rollback` untuk menjaga akurasi stok), lapisan **multithreading** (`PesananRefresh` untuk pembaruan otomatis antrean dan `PembayaranTimer` untuk hitung mundur QRIS yang aman terhadap *Event Dispatch Thread*), serta komponen UI kustom yang digambar langsung lewat `Graphics2D`.

---

## Daftar Isi

1. [Latar Belakang dan Tujuan](#1-latar-belakang-dan-tujuan)
2. [Peran Pengguna, Fitur Utama, dan Use Case](#2-peran-pengguna-fitur-utama-dan-use-case)
3. [Alur Pemesanan, Pembayaran, dan Siklus Pesanan](#3-alur-pemesanan-pembayaran-dan-siklus-pesanan)
4. [Struktur Proyek dan Arsitektur Aplikasi](#4-struktur-proyek-dan-arsitektur-aplikasi)
5. [Rancangan Kelas dan Penerapan Konsep PBO](#5-rancangan-kelas-dan-penerapan-konsep-pbo)
6. [Rancangan Basis Data, JDBC, dan Pola DAO](#6-rancangan-basis-data-jdbc-dan-pola-dao)
7. [Multithreading dan Keamanan EDT](#7-multithreading-dan-keamanan-edt)
8. [Antarmuka GUI Swing, Tema Kustom, dan Event Handling](#8-antarmuka-gui-swing-tema-kustom-dan-event-handling)
9. [Panduan Instalasi dan Cara Menjalankan](#9-panduan-instalasi-dan-cara-menjalankan)
10. [Skenario Pengujian](#10-skenario-pengujian)
11. [Galeri Antarmuka (GUI)](#11-galeri-antarmuka-gui)
12. [Catatan Perancangan dan Batasan](#12-catatan-perancangan-dan-batasan)
13. [Tim Pengembang](#13-tim-pengembang)

---

## 1. Latar Belakang dan Tujuan

Pada jam istirahat perkuliahan, antrean di area kantin (studi kasus: Kantin Fakultas Teknik Universitas Mataram) sering menumpuk karena pemesanan lisan, konfirmasi ketersediaan stok, pembayaran, dan pemanggilan pesanan masih berlangsung satu per satu secara langsung di depan kasir. Penjual kesulitan menjaga urutan pesanan yang masuk lebih dulu, sementara pencatatan penjualan harian dan bulanan masih manual.

**COPE** dirancang untuk menyelesaikan hambatan tersebut dengan memisahkan titik pemesanan, pemrosesan dapur, dan pengelolaan data secara terstruktur:

| Aspek | Proses Konvensional | Dengan Sistem COPE |
|---|---|---|
| Pemesanan menu | Antre lisan di depan meja penjual | Layar kios mandiri tanpa login; pembeli melihat harga, satuan, dan sisa stok secara langsung |
| Urutan pemrosesan | Rawan tertukar saat ramai | Diurutkan otomatis secara **FIFO** (`ORDER BY waktu ASC, id ASC`) dengan kode pesanan unik |
| Pembayaran | Semua menunggu di kasir | Mendukung **QRIS** (batas 3 menit) dan **Tunai** (batas 5 menit dengan pembatalan otomatis) |
| Kontrol stok | Sering baru sadar habis saat sudah dipesan | Stok dipotong secara transaksional di MySQL; pesanan batal mengembalikan stok otomatis |
| Rekap penjualan | Dicatat manual di akhir hari | Laporan harian dan bulanan terhitung otomatis dari transaksi berstatus `LUNAS` |

---

## 2. Peran Pengguna, Fitur Utama, dan Use Case

Sistem melayani tiga peran dengan hak akses dan jendela kerja masing-masing. Pembeli langsung berinteraksi dengan layar kios utama, sedangkan Penjual dan Admin masuk melalui halaman autentikasi staf.

<p align="center">
  <img src="docs/diagrams/use-case-diagram.png" alt="Use Case Diagram Sistem COPE" width="760" />
</p>

### 2.1 Ringkasan Fitur per Peran

| Peran | Autentikasi | Fitur Utama |
|---|---|---|
| **Pembeli** (`FramePembeli`) | Tanpa akun | Melihat katalog menu per kategori (Makanan, Minuman, Gorengan) beserta sisa stok; mengatur jumlah via spinner dan mengelola keranjang (kurangi 1, hapus baris, kosongkan); memilih pembayaran **QRIS** atau **Tunai (Cash)**; menerima kode pesanan dengan konfirmasi wajib ingat kode; memantau papan antrean (*Sedang Disiapkan* dan *Siap Diambil*) secara otomatis setiap 3 detik |
| **Penjual** (`FramePenjual`) | Login staf (`PENJUAL`) | Melihat antrean pesanan aktif secara **FIFO** dengan pembaruan otomatis setiap 3 detik; menerima pembayaran tunai (`BELUM_BAYAR` → `LUNAS` & `DIPROSES`); memindahkan status pesanan (`MENUNGGU` → `DIPROSES` → `SIAP` → `SELESAI`); membatalkan pesanan tunai yang belum dibayar (stok kembali otomatis); mengatur stok harian dan menandai menu habis |
| **Admin** (`FrameAdmin`) | Login staf (`ADMIN`) | Mengelola master menu (tambah, ubah nama/kategori/harga, aktifkan/nonaktifkan, hapus permanen dengan proteksi histori transaksi); melihat laporan penjualan berdasarkan periode harian (`yyyy-MM-dd`) atau bulanan (`yyyy-MM`) lengkap dengan kartu ringkasan transaksi lunas, total pendapatan, menu terlaris, tabel riwayat transaksi, dan rekap penjualan per menu |

> **Pintu Masuk Staf Tersembunyi:** Agar layar kios pembeli tetap bersih dari tombol teknis, halaman **Masuk Staf** dibuka dengan melakukan **klik tiga kali (*triple-click*)** pada tulisan *"Terima kasih sudah jajan di Kantin Teknik"* di bagian paling bawah jendela pembeli.

### 2.2 Format Kode Pesanan

Setiap pesanan yang berhasil disimpan mendapatkan kode berformat **`[Huruf Bulan]-[Nomor Urut 3 Digit]`**, misalnya **`L-001`** atau **`C-014`**:

- **Huruf bulan (`A`–`L`)**: Diambil dari fungsi MySQL `MONTH(CURDATE())`, di mana `A` = Januari, `B` = Februari, ..., hingga `L` = Desember (`(char) ('A' + bulan - 1)`).
- **Nomor urut harian (`001`–`999`)**: Dihitung dari jumlah pesanan pada tanggal hari tersebut ditambah 1 (`WHERE DATE(waktu) = CURDATE()`), sehingga nomor urut otomatis dimulai ulang dari `001` setiap pergantian hari.

---

## 3. Alur Pemesanan, Pembayaran, dan Siklus Pesanan

### 3.1 Perbandingan Metode Pembayaran

Kedua metode pembayaran diatur melalui kontrak interface `Pembayaran`, namun memiliki perilaku dan batas waktu berbeda:

| Aspek | QRIS (`PembayaranQris`) | Tunai / Cash (`PembayaranTunai`) |
|---|---|---|
| Batas waktu | **3 menit** (hitung mundur langsung di dialog lewat `PembayaranTimer`) | **5 menit** (dicatat ke kolom `batas_bayar` MySQL) |
| Kapan pesanan disimpan ke DB | Baru disimpan **setelah** pembeli menekan **Sudah Bayar** dan menyetujui konfirmasi | Langsung disimpan setelah pembeli menyetujui konfirmasi bayar tunai |
| Status bayar awal | `LUNAS` | `BELUM_BAYAR` |
| Kapan stok dikurangi | Saat tombol **Sudah Bayar** dikonfirmasi | Saat pesanan tunai dibuat (stok langsung di-booking) |
| Jika batas waktu habis | Dialog tertutup otomatis; pesanan **tidak dibuat**, isi keranjang tetap aman | Thread latar memanggil `batalkanKedaluwarsa()`; status menjadi `DIBATALKAN` dan **stok dikembalikan otomatis** |
| Muncul di papan antrean pembeli | Langsung muncul di kolom **Sedang Disiapkan** | Baru muncul setelah penjual menerima uang tunai dan menekan **Proses** |

### 3.2 Alur Pemesanan dari Sisi Pembeli

```mermaid
flowchart TD
    A["Buka Aplikasi (FramePembeli)"] --> B["Tab Menu: Pilih produk & jumlah via JSpinner"]
    B --> C{"Stok mencukupi?"}
    C -- "Tidak" --> C1["Dialog peringatan sisa stok"]
    C -- "Ya" --> D["Tambah ke keranjang (Pesanan.tambahItem)"]
    D --> E["Tab Keranjang: Cek item & pilih metode bayar"]
    E --> F{"Metode Pembayaran"}

    F -- "QRIS" --> Q1["Buka dialog QRIS + jalankan PembayaranTimer (03:00)"]
    Q1 --> Q2{"Aksi pembeli sebelum waktu habis?"}
    Q2 -- "Waktu habis / Batal" --> Q3["Timer dihentikan, dialog ditutup<br/>Keranjang tetap tersimpan"]
    Q2 -- "Klik Sudah Bayar + Ya" --> S["PesananDAO.simpan()<br/>Transaksi DB: potong stok, buat kode, simpan detail"]

    F -- "Tunai (Cash)" --> T1["Dialog konfirmasi bayar tunai (batas 5 menit)"]
    T1 -- "Tidak" --> E
    T1 -- "Ya" --> S

    S --> K["Dialog Kode Pesanan (misal L-001)<br/>Tombol Selesai terkunci sampai checkbox dicentang"]
    K --> P["Pantau kode pada Tab Antrean<br/>(Auto-refresh setiap 3 detik)"]
```

### 3.3 Siklus Hidup Status Pesanan

Di lapisan basis data dan dashboard penjual, perpindahan status dikunci ketat agar tidak ada langkah yang melompat atau pembayaran lunas yang terhapus:

```mermaid
stateDiagram-v2
    [*] --> MENUNGGU_BELUM_BAYAR : Pesan Tunai (BELUM_BAYAR, batas +5 menit)
    [*] --> MENUNGGU_LUNAS : Bayar QRIS dikonfirmasi (LUNAS)

    MENUNGGU_BELUM_BAYAR --> DIPROSES : Penjual terima uang tunai (terimaTunai)
    MENUNGGU_BELUM_BAYAR --> DIBATALKAN : Lewat 5 menit (otomatis) atau dibatalkan penjual\n[Stok dikembalikan]

    MENUNGGU_LUNAS --> DIPROSES : Penjual klik Proses
    DIPROSES --> SIAP : Penjual klik Siap Diambil\n[Pindah ke kolom Siap Diambil di Kios]
    SIAP --> SELESAI : Penjual klik Sudah Diambil\n[Hilang dari antrean aktif]

    SELESAI --> [*]
    DIBATALKAN --> [*]
```

---

## 4. Struktur Proyek dan Arsitektur Aplikasi

### 4.1 Struktur Direktori

```text
COPE-Canteen-Ordering-Payment-Efficiency/
├── .vscode/
│   └── settings.json                        # Konfigurasi sourcePaths (src), outputPath (bin), dan lib/**/*.jar
├── database/
│   └── cope_db.sql                          # Skrip DDL 4 tabel, akun staf awal, dan 17 menu kantin
├── docs/
│   └── diagrams/                            # 5 diagram rancangan (Use Case, ERD, dan 3 Class Diagram)
│       ├── use-case-diagram.png
│       ├── erd.png
│       ├── class-diagram-model.png
│       ├── class-diagram-dao-thread.png
│       └── class-diagram-ui.png
├── lib/
│   └── mysql-connector-j-26.10.0.jar        # Driver JDBC resmi MySQL Connector/J
├── screenshots/                             # 15 tangkapan layar antarmuka aplikasi
├── src/
│   ├── Main.java                            # Titik masuk program (Look & Feel, label dialog, EDT)
│   │
│   ├── Pengguna.java                        # Abstract class induk staf
│   ├── PenggunaPenjual.java                 # Turunan Pengguna → membuka FramePenjual
│   ├── PenggunaAdmin.java                   # Turunan Pengguna → membuka FrameAdmin
│   ├── Produk.java                          # Abstract class induk menu
│   ├── ProdukMakanan.java                   # Turunan Produk (satuan "porsi")
│   ├── ProdukMinuman.java                   # Turunan Produk (satuan "gelas" / "botol")
│   ├── ProdukGorengan.java                  # Turunan Produk (satuan "biji")
│   ├── Pembayaran.java                      # Interface kontrak metode pembayaran
│   ├── PembayaranQris.java                  # Implementasi QRIS (3 menit, LUNAS)
│   ├── PembayaranTunai.java                 # Implementasi Tunai (5 menit, BELUM_BAYAR)
│   ├── Pesanan.java                         # Model pesanan sekaligus keranjang belanja
│   ├── PesananItem.java                     # Model satu baris item di dalam pesanan
│   │
│   ├── Koneksi.java                         # Penyedia koneksi JDBC ke MySQL (cope_db)
│   ├── PenggunaDAO.java                     # Autentikasi staf dan pembuatan objek Pengguna
│   ├── ProdukDAO.java                       # CRUD produk, soft-delete aktif, dan ubah stok
│   ├── PesananDAO.java                      # Transaksi pesanan, antrean FIFO, pembatalan, & laporan
│   │
│   ├── PesananRefresh.java                  # Thread latar polling antrean berkala (daemon)
│   ├── PembayaranTimer.java                 # Thread hitung mundur pembayaran QRIS (daemon)
│   │
│   ├── Tema.java                            # Palet warna, font, format rupiah, helper tabel & status renderer
│   ├── TemaTombol.java                      # Subclass JButton sudut membulat + efek hover
│   ├── TemaPanel.java                       # Subclass JPanel kartu sudut membulat + garis tepi
│   ├── TemaKartuProduk.java                 # Subclass TemaPanel kartu menu (info + spinner + tombol)
│   ├── TemaQris.java                        # Subclass JPanel generator visual matriks QR 25×25
│   │
│   ├── FramePembeli.java                    # Jendela kios mandiri (Menu, Keranjang, Antrean)
│   ├── FrameLogin.java                      # Jendela autentikasi khusus penjual dan admin
│   ├── FramePenjual.java                    # Dashboard penjual (Antrean Pesanan & Stok Menu)
│   └── FrameAdmin.java                      # Dashboard admin (Kelola Menu & Laporan Penjualan)
├── .gitignore                               # Mengabaikan folder bin/ dan berkas *.class
└── README.md
```

### 4.2 Arsitektur Lapisan Sistem

Aplikasi memisahkan tanggung jawab menjadi empat lapisan yang saling terhubung satu arah. Kelas antarmuka (`Frame*`) tidak pernah menulis perintah SQL langsung, melainkan memanggil kelas DAO, sementara semua pembaruan UI dari thread latar selalu dikembalikan ke *Event Dispatch Thread* (EDT):

```mermaid
flowchart LR
    UI["Lapisan Antarmuka (GUI Swing)<br/>FramePembeli · FrameLogin · FramePenjual · FrameAdmin<br/>Tema · TemaTombol · TemaPanel · TemaKartuProduk · TemaQris"]
    TH["Lapisan Concurrency (Thread)<br/>PesananRefresh · PembayaranTimer"]
    DAO["Lapisan Akses Data (JDBC & DAO)<br/>Koneksi · PenggunaDAO · ProdukDAO · PesananDAO"]
    MOD["Lapisan Model & Kontrak OOP<br/>Pengguna* · Produk* · Pembayaran* · Pesanan · PesananItem"]
    DB[("MySQL Database<br/>cope_db")]

    UI --> DAO
    UI --> MOD
    UI --> TH
    TH -- "Polling / Countdown" --> DAO
    TH -. "SwingUtilities.invokeLater" .-> UI
    DAO --> MOD
    DAO <--> DB
```

<details>
<summary><strong>Lihat Daftar Lengkap Peran Seluruh 25 Kelas Java</strong></summary>

| Lapisan | Kelas | Tanggung Jawab Utama |
|---|---|---|
| **Entry Point** | `Main` | Mengatur *System Look & Feel*, melokalkan teks tombol `JOptionPane` ("Ya", "Tidak", "Batal"), dan meluncurkan `FramePembeli` di EDT |
| **Model & Kontrak** | `Pengguna` | `abstract class` menyimpan `username` dan kontrak abstrak `buatDashboard()` |
| | `PenggunaPenjual` | Subclass `Pengguna` yang mengembalikan `new FramePenjual(this)` |
| | `PenggunaAdmin` | Subclass `Pengguna` yang mengembalikan `new FrameAdmin(this)` |
| | `Produk` | `abstract class` menyimpan `id`, `nama`, `harga`, `stok`, `aktif`, `isTersedia()`, serta kontrak `getKategori()` dan `getSatuan()` |
| | `ProdukMakanan` | Subclass `Produk` kategori `MAKANAN`, satuan `"porsi"` |
| | `ProdukMinuman` | Subclass `Produk` kategori `MINUMAN`, satuan dinamis `"botol"` (jika nama memuat "botol"/"mineral") atau `"gelas"` |
| | `ProdukGorengan` | Subclass `Produk` kategori `GORENGAN`, satuan `"biji"` |
| | `Pembayaran` | `interface` kontrak `getMetode()`, `getNamaTampil()`, `getBatasMenit()`, `getStatusAwal()`, dan `getPetunjuk()` |
| | `PembayaranQris` | Implementasi `Pembayaran` untuk QRIS (3 menit, status awal `LUNAS`) |
| | `PembayaranTunai` | Implementasi `Pembayaran` untuk Tunai (5 menit, status awal `BELUM_BAYAR`) |
| | `Pesanan` | Berperan ganda sebagai keranjang belanja aktif (`ArrayList<PesananItem>`) sekaligus objek pesanan yang dimuat dari database |
| | `PesananItem` | Menyimpan satu baris detail menu (`idProduk`, `namaProduk`, `hargaSatuan`, `jumlah`) dan menghitung `getSubtotal()` |
| **Akses Data (DAO)** | `Koneksi` | Membuka koneksi JDBC ke `jdbc:mysql://localhost:3306/cope_db` |
| | `PenggunaDAO` | Memverifikasi kredensial di tabel `pengguna` dan mengembalikan instance `PenggunaPenjual` atau `PenggunaAdmin` |
| | `ProdukDAO` | Membaca produk (semua atau hanya aktif), memetakan kategori ke subclass `Produk`, tambah, ubah, hapus bersyarat, aktif/nonaktif, dan ubah stok |
| | `PesananDAO` | Menyimpan transaksi pesanan + potong stok, memuat antrean FIFO, menerima tunai, mengubah status, membatalkan + kembalikan stok, pembatalan kedaluwarsa, serta kueri laporan & ringkasan |
| **Multithreading** | `PesananRefresh` | Daemon `Thread` yang menjalankan tugas pembaruan antrean secara periodik (setiap 3.000 ms) hingga `hentikan()` dipanggil |
| | `PembayaranTimer` | Daemon `Thread` hitung mundur per detik untuk QRIS; memperbarui `JLabel` dan memicu callback `saatHabis` melalui `SwingUtilities.invokeLater` |
| **Tema & Komponen** | `Tema` | Konstanta palet warna, tipografi `Segoe UI`, formatter `rupiah()`, builder `header()`, `gayaTabel()`, `pilihUlang()`, dan `rendererStatus()` |
| | `TemaTombol` | Turunan `JButton` dengan bentuk sudut membulat (`fillRoundRect`), efek hover warna gelap, dan tampilan khusus saat nonaktif |
| | `TemaPanel` | Turunan `JPanel` bergaya kartu putih bersudut membulat (`radius = 18`) dan garis tepi halus |
| | `TemaKartuProduk` | Turunan `TemaPanel` yang menampilkan informasi `Produk`, indikator sisa stok/habis, `JSpinner` jumlah, dan tombol **Tambah** |
| | `TemaQris` | Turunan `JPanel` yang melukis simulasi matriks QR 25×25 deterministik berbasis *seed* waktu beserta 3 penanda sudut lewat `Graphics2D` |
| **Jendela GUI** | `FramePembeli` | Jendela kios 3 tab (*Menu*, *Keranjang*, *Antrean*), dialog QRIS, dialog kode pesanan wajib centang, dan pemicu *triple-click* login staf |
| | `FrameLogin` | Jendela masuk staf dengan `GridBagLayout` dan pemanggilan polimorfik `pengguna.buatDashboard()` |
| | `FramePenjual` | Dashboard 2 tab (*Antrean Pesanan* FIFO dengan auto-refresh dan *Stok Menu* harian) |
| | `FrameAdmin` | Dashboard 2 tab (*Kelola Menu* CRUD + soft-delete dan *Laporan Penjualan* harian/bulanan) |

</details>

---

## 5. Rancangan Kelas dan Penerapan Konsep PBO

Seluruh 25 kelas dirancang agar setiap pilar PBO bukan sekadar tempelan, melainkan benar-benar menyederhanakan logika aplikasi.

| Konsep PBO / Java | Penerapan Nyata di COPE |
|---|---|
| **Abstraction** | `abstract class Pengguna` dan `abstract class Produk` mendefinisikan sifat umum serta memaksa setiap subclass menentukan perilakunya sendiri |
| **Inheritance** | `PenggunaPenjual` & `PenggunaAdmin` mewarisi `Pengguna`; `ProdukMakanan`, `ProdukMinuman`, `ProdukGorengan` mewarisi `Produk`; `TemaTombol` (`JButton`), `TemaPanel` (`JPanel`), `TemaKartuProduk` (`TemaPanel` — pewarisan bertingkat), `TemaQris` (`JPanel`); `Frame*` (`JFrame`); `PesananRefresh` & `PembayaranTimer` (`Thread`) |
| **Interface** | `Pembayaran` sebagai kontrak bersama bagi `PembayaranQris` dan `PembayaranTunai` |
| **Polymorphism** | `pengguna.buatDashboard()` membuka dashboard sesuai peran; `Produk.getSatuan()` menampilkan satuan berbeda per jenis produk; `PesananDAO.simpan(keranjang, pembayaran)` memproses metode apa pun lewat tipe `Pembayaran` |
| **Encapsulation** | Seluruh atribut model bersifat `private`; perubahan isi keranjang hanya lewat method tervalidasi (`tambahItem`, `kurangiItem`, `hapusItem`, `kosongkan`) |
| **GUI & Event Handling** | Java Swing + AWT kustom (`Graphics2D`), 6 jenis *layout manager*, dialog modal `JDialog` & `JOptionPane`, serta listener & adapter |
| **Multithreading** | `PesananRefresh` (auto-refresh 3 detik) dan `PembayaranTimer` (hitung mundur QRIS) yang selalu sinkron ke EDT lewat `SwingUtilities.invokeLater` |
| **JDBC & DAO** | `Koneksi` + 3 kelas DAO menggunakan `PreparedStatement`, `ResultSet`, `RETURN_GENERATED_KEYS`, dan transaksi `commit`/`rollback` |

### 5.1 Diagram Kelas Lapisan Model

<p align="center">
  <img src="docs/diagrams/class-diagram-model.png" alt="Class Diagram Model COPE" width="800" />
</p>

### 5.2 Abstraksi dan Pewarisan pada `Produk`

`Produk` adalah kelas abstrak karena di kantin tidak ada produk "umum"—setiap item selalu termasuk Makanan, Minuman, atau Gorengan. Dua method abstrak (`getKategori()` dan `getSatuan()`) wajib diimplementasikan oleh turunannya. Khusus pada `ProdukMinuman`, satuan ditentukan secara cerdas berdasarkan nama produknya:

```java
// ProdukMinuman.java
public class ProdukMinuman extends Produk {
    public ProdukMinuman(int id, String nama, int harga, int stok, boolean aktif) {
        super(id, nama, harga, stok, aktif);
    }

    @Override
    public String getKategori() {
        return "MINUMAN";
    }

    @Override
    public String getSatuan() {
        if (getNama().toLowerCase().contains("botol") || getNama().toLowerCase().contains("mineral")) {
            return "botol";
        }
        return "gelas";
    }
}
```

Hasilnya, `TemaKartuProduk` cukup menulis satu baris universal tanpa `if/else` kategori:
```java
Tema.label(Tema.rupiah(produk.getHarga()) + " / " + produk.getSatuan(), Tema.TEBAL, Tema.UTAMA)
```
Otomatis **Nasi Campur** tampil `Rp10.000 / porsi`, **Es Teh** tampil `Rp4.000 / gelas`, **Air Mineral** tampil `Rp3.000 / botol`, dan **Pisang Coklat** tampil `Rp2.000 / biji`.

### 5.3 Polimorfisme pada Autentikasi (`Pengguna`) dan Pembayaran (`Pembayaran`)

Saat staf masuk melalui `FrameLogin`, kelas login tidak perlu memeriksa peran dengan `if (peran.equals("ADMIN")) ... else ...`. `PenggunaDAO.login()` mengembalikan objek bertipe induk `Pengguna` (yang secara aktual adalah `PenggunaPenjual` atau `PenggunaAdmin`), lalu `FrameLogin` cukup memanggil method polimorfik `buatDashboard()`:

```java
// FrameLogin.java
Pengguna pengguna = penggunaDAO.login(username, password);
if (pengguna == null) {
    JOptionPane.showMessageDialog(this, "Username atau password salah.",
            "Gagal Masuk", JOptionPane.WARNING_MESSAGE);
    return;
}
pengguna.buatDashboard().setVisible(true); // dynamic dispatch: FramePenjual atau FrameAdmin
dispose();
```

Pola serupa dipakai pada kontrak `Pembayaran`. Baik `FramePembeli.simpanPesanan(Pembayaran)` maupun `PesananDAO.simpan(Pesanan, Pembayaran)` hanya bergantung pada interface `Pembayaran`. Penambahan metode pembayaran baru di masa depan (misalnya saldo kantin) cukup membuat satu kelas baru yang mengimplementasikan `Pembayaran` tanpa mengubah struktur penyimpanan di `PesananDAO`.

### 5.4 Enkapsulasi dan Agregasi Keranjang pada `Pesanan`

Kelas `Pesanan` mengenkapsulasi `ArrayList<PesananItem> daftarItem`. Jika pembeli menambahkan menu yang sudah ada di keranjang, `tambahItem()` otomatis menjumlahkan kuantitas baris yang sama alih-alih menduplikasi baris:

```java
// Pesanan.java
public void tambahItem(Produk produk, int jumlah) {
    for (PesananItem item : daftarItem) {
        if (item.getIdProduk() == produk.getId()) {
            item.setJumlah(item.getJumlah() + jumlah);
            return;
        }
    }
    daftarItem.add(new PesananItem(produk.getId(), produk.getNama(), produk.getHarga(), jumlah));
}
```

### 5.5 Diagram Kelas Lapisan Akses Data, Thread, dan Antarmuka

<p align="center">
  <img src="docs/diagrams/class-diagram-dao-thread.png" alt="Class Diagram Akses Data dan Thread COPE" width="760" />
</p>

<details>
<summary><strong>Lihat Class Diagram Lapisan Antarmuka (Frame GUI &amp; Komponen Tema)</strong></summary>

<p align="center">
  <img src="docs/diagrams/class-diagram-ui.png" alt="Class Diagram Antarmuka COPE" width="800" />
</p>

</details>

---

## 6. Rancangan Basis Data, JDBC, dan Pola DAO

### 6.1 Entity Relationship Diagram (ERD)

Database **`cope_db`** terdiri atas empat tabel relasional yang didefinisikan pada [`database/cope_db.sql`](database/cope_db.sql):

<p align="center">
  <img src="docs/diagrams/erd.png" alt="Entity Relationship Diagram cope_db" width="760" />
</p>

| Tabel | Kunci Utama & Asing | Peran dan Keputusan Rancangan |
|---|---|---|
| `pengguna` | `PK id`, `UNIQUE username` | Menyimpan akun staf dengan peran `ENUM('PENJUAL', 'ADMIN')`. Pembeli sengaja tidak disimpan agar layar kios bebas login |
| `produk` | `PK id` | Menyimpan master menu (`nama`, `kategori`, `harga`, `stok`, `aktif`). Kolom `aktif TINYINT(1)` memungkinkan *soft-delete* sehingga menu nonaktif tidak tampil di kios namun tetap utuh di histori lama |
| `pesanan` | `PK id` | Header transaksi: `kode`, `waktu`, `total`, `metode_bayar` (`QRIS`/`TUNAI`), `status_bayar` (`BELUM_BAYAR`/`LUNAS`/`DIBATALKAN`), `status_pesanan` (`MENUNGGU`/`DIPROSES`/`SIAP`/`SELESAI`/`DIBATALKAN`), dan `batas_bayar` |
| `detail_pesanan` | `PK id`, `FK id_pesanan`, `FK id_produk` | Merinci setiap menu yang dipesan beserta `jumlah` dan **snapshot `harga_satuan`** saat transaksi terjadi, sehingga perubahan harga di kemudian hari tidak merusak angka pendapatan historis |

<details>
<summary><strong>Lihat 17 Data Menu Awal Bawaan <code>database/cope_db.sql</code></strong></summary>

| Kategori | Nama Menu | Harga | Satuan (Otomatis di Java) | Stok Awal |
|---|---|---:|---|---:|
| `MAKANAN` | Nasi Campur | Rp10.000 | porsi | 30 |
| `MAKANAN` | Nasi Campur Lengkap | Rp15.000 | porsi | 20 |
| `MAKANAN` | Nasi Ayam Lalapan | Rp10.000 | porsi | 25 |
| `MAKANAN` | Soto Ayam | Rp10.000 | porsi | 20 |
| `MAKANAN` | Nasi Goreng | Rp10.000 | porsi | 20 |
| `MAKANAN` | Mie Goreng | Rp8.000 | porsi | 20 |
| `MINUMAN` | Es Extra Joss Susu | Rp6.000 | gelas | 30 |
| `MINUMAN` | Es Extra Joss | Rp4.000 | gelas | 30 |
| `MINUMAN` | Kopi | Rp5.000 | gelas | 30 |
| `MINUMAN` | Kopi Susu | Rp5.000 | gelas | 30 |
| `MINUMAN` | Es Teh | Rp4.000 | gelas | 30 |
| `MINUMAN` | Air Mineral | Rp3.000 | botol | 40 |
| `MINUMAN` | Good Day Botol | Rp5.000 | botol | 24 |
| `MINUMAN` | Fresh Tea Botol | Rp5.000 | botol | 24 |
| `GORENGAN` | Pisang Coklat | Rp2.000 | biji | 40 |
| `GORENGAN` | Tempe Goreng | Rp1.000 | biji | 50 |
| `GORENGAN` | Ote-ote | Rp1.000 | biji | 50 |

</details>

### 6.2 Transaksi JDBC Atomik: Pemotongan Stok dan Penyimpanan Pesanan

Menyimpan pesanan menyentuh tiga tabel sekaligus (`produk`, `pesanan`, dan `detail_pesanan`). Apabila salah satu item ternyata baru saja habis di tengah proses, seluruh perubahan harus dibatalkan agar tidak ada stok yang terpotong tanpa catatan pesanan. `PesananDAO.simpan()` menanganinya dalam satu transaksi JDBC:

```java
// PesananDAO.java
public void simpan(Pesanan keranjang, Pembayaran pembayaran) throws SQLException {
    try (Connection conn = Koneksi.getKoneksi()) {
        conn.setAutoCommit(false); // Mulai transaksi
        try {
            // 1. Cek dan kurangi stok secara atomik di satu perintah UPDATE
            String sqlStok = "UPDATE produk SET stok = stok - ? WHERE id = ? AND aktif = 1 AND stok >= ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                for (PesananItem item : keranjang.getDaftarItem()) {
                    ps.setInt(1, item.getJumlah());
                    ps.setInt(2, item.getIdProduk());
                    ps.setInt(3, item.getJumlah());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Stok " + item.getNamaProduk() + " tidak mencukupi.");
                    }
                }
            }

            // 2. Bangun kode antrean harian (A-001 s.d. L-999) berdasarkan kalender MySQL
            String sqlHitung = "SELECT COUNT(*), MONTH(CURDATE()) FROM pesanan WHERE DATE(waktu) = CURDATE()";
            // ... hitung kode, lalu INSERT INTO pesanan dengan Statement.RETURN_GENERATED_KEYS
            // 3. INSERT semua baris keranjang ke detail_pesanan

            conn.commit(); // Semua langkah berhasil → simpan permanen
        } catch (SQLException e) {
            conn.rollback(); // Salah satu gagal → kembalikan stok & batal simpan
            throw e;
        }
    }
}
```

### 6.3 Pembatalan Otomatis, Pengembalian Stok, dan Proteksi Hapus Menu

- **Pengembalian Stok Transaksional (`PesananDAO.batalkan()`)**: Hanya pesanan berstatus `BELUM_BAYAR` yang boleh dibatalkan (`WHERE id = ? AND status_bayar = 'BELUM_BAYAR'`). Jika baris benar-benar berubah (`berubah > 0`), stok seluruh produk pada pesanan tersebut dikembalikan dalam transaksi yang sama melalui `UPDATE produk pr JOIN detail_pesanan d ON d.id_produk = pr.id SET pr.stok = pr.stok + d.jumlah WHERE d.id_pesanan = ?`.
- **Kedaluwarsa Otomatis (`PesananDAO.batalkanKedaluwarsa()`)**: Memeriksa `WHERE status_bayar = 'BELUM_BAYAR' AND batas_bayar < NOW()` menggunakan jam server MySQL, lalu memanggil `batalkan(id)` untuk tiap pesanan yang kedaluwarsa.
- **Proteksi Histori Produk (`ProdukDAO.hapus()`)**: Sebelum mengeksekusi `DELETE FROM produk`, DAO mengecek `SELECT COUNT(*) FROM detail_pesanan WHERE id_produk = ?`. Bila produk sudah pernah dibeli, method mengembalikan `false` dan `FrameAdmin` menyarankan pemakaian tombol **Nonaktifkan** agar integritas laporan penjualan tetap terjaga.
- **Ringkasan Pesanan Sekali Kueri**: Konstanta `SELECT_PESANAN` memakai `GROUP_CONCAT(CONCAT(pr.nama, ' x', d.jumlah) ORDER BY d.id SEPARATOR ', ')` agar seluruh daftar pesanan beserta rincian menunya langsung terbaca dalam satu kueri tanpa masalah *N+1 query*.

---

## 7. Multithreading dan Keamanan EDT

Java Swing bersifat *single-threaded*: seluruh pembaruan komponen visual harus berjalan di **Event Dispatch Thread (EDT)**, sementara operasi jaringan/database atau jeda `Thread.sleep` tidak boleh menahan EDT agar antarmuka tidak membeku (*freeze*). COPE menggunakan dua kelas `Thread` khusus (keduanya berstatus *daemon* agar JVM otomatis bersih saat aplikasi utama ditutup):

```mermaid
sequenceDiagram
    participant EDT as Event Dispatch Thread (Swing UI)
    participant PR as PesananRefresh (Daemon Thread)
    participant PT as PembayaranTimer (Daemon Thread)
    participant DB as MySQL (cope_db)

    loop Setiap 3.000 ms (FramePembeli & FramePenjual)
        PR->>DB: batalkanKedaluwarsa() + ambilAntrean()
        DB-->>PR: ArrayList<Pesanan> terbaru
        PR->>EDT: SwingUtilities.invokeLater(() -> tampilkanAntrean(daftar))
        EDT->>EDT: Perbarui JList / JTable + pertahankan baris terpilih
    end

    Note over EDT,PT: Saat pembeli memilih bayar QRIS
    EDT->>PT: new PembayaranTimer(180 detik, labelWaktu, saatHabis).start()
    loop Setiap 1.000 ms selama sisaDetik > 0
        PT->>EDT: SwingUtilities.invokeLater(() -> labelWaktu.setText("Sisa waktu MM:SS"))
    end
    alt Pembeli klik Sudah Bayar / Batalkan
        EDT->>PT: timer.hentikan() (berjalan = false + interrupt())
    else Waktu mencapai 00:00
        PT->>EDT: SwingUtilities.invokeLater(saatHabis) → tutup dialog & tampilkan info
    end
```

### 7.1 `PembayaranTimer`: Hitung Mundur QRIS

```java
// PembayaranTimer.java
@Override
public void run() {
    while (berjalan && sisaDetik > 0) {
        String teks = String.format("Sisa waktu %02d:%02d", sisaDetik / 60, sisaDetik % 60);
        SwingUtilities.invokeLater(() -> labelWaktu.setText(teks));
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            return;
        }
        sisaDetik--;
    }
    if (berjalan) {
        SwingUtilities.invokeLater(saatHabis);
    }
}
```

Ketika pembeli menekan **Sudah Bayar**, **Batalkan**, atau menutup dialog QRIS, `timer.hentikan()` membalik flag `berjalan = false` dan memanggil `interrupt()` sehingga thread langsung berhenti tanpa menunggu `sleep(1000)` selesai dan tanpa memicu callback `saatHabis` secara keliru.

### 7.2 `PesananRefresh`: Sinkronisasi Antrean Otomatis

`PesananRefresh` berjalan setiap **3.000 milidetik** di `FramePembeli` (untuk papan antrean) dan `FramePenjual` (untuk tabel antrean FIFO). Setiap siklusnya sekaligus membersihkan pesanan tunai kedaluwarsa lewat `pesananDAO.batalkanKedaluwarsa()`. Pada `FramePenjual`, saat jendela ditutup atau penjual menekan **Keluar**, `WindowAdapter.windowClosed()` memanggil `refresh.hentikan()` agar tidak ada thread latar tersisa.

---

## 8. Antarmuka GUI Swing, Tema Kustom, dan Event Handling

### 8.1 Hierarki Kontainer dan Layout Manager

Aplikasi memakai enam *layout manager* bawaan AWT/Swing (`BorderLayout`, `BoxLayout`, `GridLayout`, `GridBagLayout`, `FlowLayout`, serta tab `JTabbedPane`) secara berlapis:

```text
FramePembeli (480×820) [BorderLayout]
├── NORTH   Tema.header ("Mau makan apa hari ini?")
├── CENTER  JTabbedPane
│           ├── Tab "Menu"       → JScrollPane → BoxLayout(Y_AXIS) → GridLayout(0, 2) berisi TemaKartuProduk
│           ├── Tab "Keranjang"  → TemaPanel (JTable + 3 tombol aksi) & TemaPanel (Total + JRadioButton + Pesan)
│           └── Tab "Antrean"    → GridLayout(1, 2) → 2 TemaPanel berisi JList ("Sedang Disiapkan" & "Siap Diambil")
└── SOUTH   JLabel footer (MouseAdapter: klik 3× membuka FrameLogin)

FrameLogin (420×430) [GridBagLayout]
└── TemaPanel kartu login [GridBagLayout] → JTextField, JPasswordField, TemaTombol Masuk & Batal

FramePenjual (1060×700) [BorderLayout]
├── NORTH   Tema.header ("Dashboard Penjual", tombol Keluar)
└── CENTER  JTabbedPane
            ├── Tab "Antrean Pesanan" → JTable FIFO + tombol Proses, Siap Diambil, Sudah Diambil, Batalkan
            └── Tab "Stok Menu"       → JTable stok + tombol Ubah Stok & Tandai Habis

FrameAdmin (1060×720) [BorderLayout]
├── NORTH   Tema.header ("Dashboard Admin", tombol Keluar)
└── CENTER  JTabbedPane
            ├── Tab "Kelola Menu"       → BorderLayout: JTable Daftar Menu (CENTER) + Form Menu GridBagLayout (EAST)
            └── Tab "Laporan Penjualan" → Filter Periode + 3 Kartu Ringkasan (GridLayout 1×3) + Riwayat & Penjualan per Menu
```

### 8.2 Sistem Desain Terpusat (`Tema`) dan Komponen Kustom (`Graphics2D`)

Seluruh identitas visual dipusatkan di kelas `Tema.java` (warna aksen oranye hangat `#E8622C`, latar krem `#F7F4EF`, kartu putih, dan tipografi `Segoe UI`) disertai empat komponen Swing kustom:

- **`TemaTombol` (`extends JButton`)**: Menggambar tombol bersudut membulat (`fillRoundRect(..., 14, 14)`) dengan antialiasing, efek *hover* lewat `MouseAdapter`, dan warna abu-abu otomatis saat tombol nonaktif.
- **`TemaPanel` (`extends JPanel`) & `TemaKartuProduk` (`extends TemaPanel`)**: Panel kartu bersudut membulat (`radius = 18`) untuk menyusun kartu menu berisi nama, harga + satuan polimorfik, status stok (merah tebal jika "Habis" dengan spinner & tombol otomatis dinonaktifkan), `JSpinner`, dan tombol **Tambah**.
- **`TemaQris` (`extends JPanel`)**: Menggambar simulasi kode QRIS berukuran 25×25 modul beserta 3 *finder pattern* di sudut kiri atas, kanan atas, dan kiri bawah langsung menggunakan `Graphics2D.fillRect()` berbasis `Random(System.currentTimeMillis())`, tanpa memerlukan library generator QR eksternal.
- **Pewarnaan Status & Penjagaan Seleksi Tabel (`Tema.java`)**: `Tema.rendererStatus()` memberi kode warna otomatis pada sel tabel (merah untuk *Belum bayar*, hijau untuk *Lunas*/*Siap diambil*/*Selesai*, biru untuk *Sedang dibuat*, abu-abu untuk *Dibatalkan*). Saat `PesananRefresh` memuat ulang `JTable` setiap 3 detik, kolom `ID` yang disembunyikan (`sembunyikanKolom`) dipakai oleh `Tema.pilihUlang()` agar baris yang sedang diklik penjual tidak lepas.

### 8.3 Ringkasan Event Handling

| Listener / Adapter | Komponen Pemicu | Perilaku di Aplikasi |
|---|---|---|
| `ActionListener` | Seluruh `TemaTombol`, `JCheckBox` ingat kode | Tambah keranjang, checkout QRIS/Tunai, kunci tombol **Selesai** sebelum pembeli mencentang konfirmasi ingat kode, aksi status penjual, CRUD & laporan admin |
| `ChangeListener` | `JTabbedPane` di `FramePembeli`, `FramePenjual`, `FrameAdmin` | Memuat ulang menu/stok/laporan terbaru dari database secara otomatis setiap kali pengguna berpindah tab |
| `ListSelectionListener` | `tabelProduk` di `FrameAdmin` | Mengisi formulir kanan otomatis saat baris menu diklik dan menyesuaikan teks/warna tombol **Nonaktifkan** / **Aktifkan** |
| `MouseAdapter` | Footer `FramePembeli`, `TemaTombol` | Mendeteksi **klik 3 kali** (`e.getClickCount() == 3`) untuk membuka `FrameLogin`; memberi efek hover tombol |
| `WindowAdapter` | Dialog QRIS, Dialog Kode Pesanan, `FramePenjual` | Mencegah dialog kode ditutup sebelum pembeli mengingat kode; menghentikan `PembayaranTimer` bila dialog QRIS ditutup; menghentikan `PesananRefresh` saat `FramePenjual` ditutup |

---

## 9. Panduan Instalasi dan Cara Menjalankan

Bagian ini menjelaskan langkah lengkap mulai dari mengunduh (*clone*/*pull*) repositori GitHub hingga aplikasi berjalan di komputer lokal.

### 9.1 Prasyarat Perangkat Lunak

| Komponen | Versi / Rekomendasi | Kegunaan |
|---|---|---|
| **Java Development Kit (JDK)** | JDK 8 atau lebih baru (disarankan JDK 17 / 21 LTS) | Mengompilasi (`javac`) dan menjalankan (`java`) aplikasi |
| **MySQL / MariaDB Server** | MySQL 8.0+ atau MariaDB (via **Laragon** atau **XAMPP**) | Server basis data untuk `cope_db` |
| **Git** | Versi terbaru | Mengambil (*clone* / *pull*) kode sumber dari GitHub |
| **IDE (Opsional)** | Visual Studio Code + *Extension Pack for Java* | Menjalankan proyek secara langsung dengan konfigurasi `.vscode/settings.json` |

Pastikan Java sudah terpasang dengan menjalankan perintah berikut di terminal:

```bash
java -version
javac -version
```

### 9.2 Clone atau Pull Repositori dari GitHub

Untuk mengambil repositori pertama kali:

```bash
git clone https://github.com/avarozufaru/COPE-Canteen-Ordering-Payment-Efficiency.git
cd COPE-Canteen-Ordering-Payment-Efficiency
```

Jika repositori sudah pernah di-*clone* sebelumnya dan ingin mengambil pembaruan terbaru:

```bash
git pull origin main
```

### 9.3 Menyiapkan Server MySQL dan Database `cope_db`

1. **Nyalakan layanan MySQL** melalui **Laragon** (klik **Start All**) atau **XAMPP Control Panel** (klik **Start** pada modul *MySQL* dan *Apache* jika ingin memakai phpMyAdmin). Pastikan MySQL berjalan di port baku `3306`.
2. **Impor skrip [`database/cope_db.sql`](database/cope_db.sql)** dengan salah satu cara berikut:
   - **phpMyAdmin**: Buka `http://localhost/phpmyadmin`, pilih tab **SQL** (atau **Import**), tempel seluruh isi `database/cope_db.sql`, lalu klik **Kirim / Go**.
   - **HeidiSQL (bawaan Laragon)**: Buka menu *File → Run SQL file...*, pilih `database/cope_db.sql`, lalu jalankan.
   - **MySQL CLI (terminal)**:
     ```bash
     mysql -u root < database/cope_db.sql
     ```
     *(Tambahkan `-p` jika akun `root` MySQL Anda memakai kata sandi.)*
3. **Sesuaikan kredensial koneksi (jika perlu)**: Secara bawaan, [`src/Koneksi.java`](src/Koneksi.java) menggunakan pengaturan standar Laragon/XAMPP:
   ```java
   private static final String URL  = "jdbc:mysql://localhost:3306/cope_db";
   private static final String USER = "root";
   private static final String PASS = "";
   ```
   Apabila MySQL di komputer Anda menggunakan *password* atau port berbeda, ubah nilai `URL`, `USER`, atau `PASS` pada berkas tersebut sebelum mengompilasi.

### 9.4 Driver JDBC (`mysql-connector-j-.jar`)

Aplikasi Java memerlukan *driver* JDBC (**MySQL Connector/J**) agar dapat berkomunikasi dengan MySQL.

- **Sudah tersedia di repositori**: Berkas `lib/mysql-connector-j-26.10.0.jar` sudah disertakan di dalam folder `lib/` pada repositori ini (SHA-1: `6394cd2713b8bfb8c6692a1ca92bff5ddb939415`), dan sudah didaftarkan secara otomatis untuk Visual Studio Code lewat [`.vscode/settings.json`](.vscode/settings.json):
  ```json
  {
      "java.project.sourcePaths": ["src"],
      "java.project.outputPath": "bin",
      "java.project.referencedLibraries": ["lib/**/*.jar"]
  }
  ```
- **Jika perlu mengunduh ulang atau mengganti versi `.jar` secara manual**:
  1. Unduh berkas `.jar` **MySQL Connector/J** (Platform Independent) dari situs resmi [MySQL Downloads](https://dev.mysql.com/downloads/connector/j/) atau Maven Central (`com.mysql:mysql-connector-j`).
  2. Salin berkas `mysql-connector-j-*.jar` ke dalam folder `lib/` di akar proyek.
  3. Di **VS Code**, buka panel **Java Projects → Referenced Libraries**, pastikan berkas `.jar` sudah terdaftar (atau klik ikon **`+`** untuk menambahkannya secara manual). Jika menggunakan **NetBeans / IntelliJ IDEA**, tambahkan folder `lib/` atau berkas `.jar` ke bagian *Libraries / Dependencies* proyek.

### 9.5 Menjalankan Aplikasi

#### Cara A — Melalui Visual Studio Code (Direkomendasikan)

1. Buka folder `COPE-Canteen-Ordering-Payment-Efficiency` di Visual Studio Code.
2. Pastikan ekstensi **Extension Pack for Java** sudah terpasang dan aktif.
3. Buka berkas [`src/Main.java`](src/Main.java), lalu klik tombol **Run** di atas method `main` (atau tekan `F5`).

#### Cara B — Melalui Terminal (Command Line)

Pastikan Anda berada di dalam folder akar proyek (`COPE-Canteen-Ordering-Payment-Efficiency`), lalu jalankan sesuai sistem operasi:

**Windows (PowerShell):**
```powershell
New-Item -ItemType Directory -Force -Path bin | Out-Null
javac -d bin -cp "lib/*" src\*.java
java -cp "bin;lib/*" Main
```

**Windows (Command Prompt / CMD):**
```cmd
if not exist bin mkdir bin
javac -d bin -cp "lib/*" src\*.java
java -cp "bin;lib/*" Main
```

**Linux / macOS** *(perhatikan pemisah classpath adalah titik dua `:`)*:
```bash
mkdir -p bin
javac -d bin -cp "lib/*" src/*.java
java -cp "bin:lib/*" Main
```

### 9.6 Cara Menggunakan dan Akun Staf Bawaan

1. Saat dijalankan, aplikasi langsung menampilkan **Layar Kios Pembeli** (`FramePembeli`). Pembeli bisa langsung memilih menu, membuka tab **Keranjang**, dan menyelesaikan pesanan.
2. Untuk membuka dashboard **Penjual** atau **Admin**, lakukan **klik tiga kali (*triple-click*)** pada teks footer **"Terima kasih sudah jajan di Kantin Teknik"** di bagian bawah jendela pembeli hingga muncul jendela **Masuk Staf**.
3. Gunakan salah satu akun staf bawaan dari `database/cope_db.sql`:

| Peran | Username | Password | Dashboard yang Terbuka |
|---|---|---|---|
| **Penjual** | `penjual` | `123` | `FramePenjual` (Antrean Pesanan FIFO & Stok Menu) |
| **Admin** | `admin` | `123` | `FrameAdmin` (Kelola Menu & Laporan Penjualan) |

*(Jendela Pembeli, Penjual, dan Admin dapat dibuka bersamaan pada satu layar untuk mensimulasikan alur antrean secara langsung.)*

### 9.7 Pemecahan Masalah Umum (*Troubleshooting*)

| Pesan Galat / Kendala | Penyebab Umum | Solusi |
|---|---|---|
| `No suitable driver found for jdbc:mysql://...` | Berkas `.jar` Connector/J belum masuk *classpath* / *Referenced Libraries* | Pastikan `lib/mysql-connector-j-*.jar` ada, periksa `.vscode/settings.json`, atau pastikan flag `-cp "bin;lib/*"` disertakan saat menjalankan via terminal |
| `Communications link failure` | Layanan MySQL di Laragon/XAMPP belum berjalan | Buka Laragon/XAMPP dan jalankan layanan MySQL pada port `3306` |
| `Unknown database 'cope_db'` | Skrip SQL belum diimpor ke MySQL | Jalankan seluruh isi `database/cope_db.sql` di phpMyAdmin, HeidiSQL, atau MySQL CLI |
| `Access denied for user 'root'@'localhost'` | MySQL lokal memakai kata sandi tertentu | Perbarui konstanta `USER` dan `PASS` di `src/Koneksi.java`, lalu kompilasi ulang |
| `javac` tidak dikenali di terminal | JDK belum terpasang atau belum masuk ke *Environment Variable* `PATH` | Pasang JDK 8+ dan pastikan direktori `bin` JDK terdaftar pada `PATH` sistem |

---

## 10. Skenario Pengujian

Tabel berikut merangkum skenario uji *end-to-end* yang mencakup seluruh fitur utama aplikasi dan berkesesuaian langsung dengan tangkapan layar pada [Bagian 11](#11-galeri-antarmuka-gui):

| # | Peran | Langkah Uji | Hasil yang Diharapkan | Bukti Layar |
|---|---|---|---|---|
| 1 | Pembeli | Buka aplikasi dan tambahkan *Nasi Campur Lengkap* (×1), *Es Teh* (×1), dan *Pisang Coklat* (×1) ke keranjang | Katalog menu tampil per kategori; label info mengonfirmasi item masuk dan judul tab berubah menjadi `Keranjang (3)` | `01`, `01b` |
| 2 | Pembeli | Buka tab **Keranjang**, cek total Rp21.000, pilih **QRIS**, klik **Pesan Sekarang** | Dialog QRIS tampil bersama kode QR dan hitung mundur `Sisa waktu 02:58` yang berjalan setiap detik | `02`, `03` |
| 3 | Pembeli | Klik **Sudah Bayar**, lalu pilih **Ya** pada konfirmasi | Transaksi tersimpan (`LUNAS`), stok ketiga menu berkurang di DB, muncul kode **`L-001`** dengan tombol **Selesai** masih nonaktif | `03b`, `04` |
| 4 | Pembeli | Centang kotak *"Saya sudah mengingat kode L-001"* lalu klik **Selesai** | Tombol **Selesai** berubah aktif oranye, dialog tertutup, keranjang kosong kembali | `04b` |
| 5 | Pembeli | Pesan *Mie Goreng* (×1) dan *Kopi Susu* (×1) total Rp13.000 dengan metode **Tunai (Cash)** | Muncul dialog konfirmasi batas 5 menit; setelah disetujui tampil kode **`L-002`** beserta jam batas bayar otomatis | `05`, `06` |
| 6 | Pembeli | Buka tab **Antrean** | Pesanan lunas (`L-001`, `L-003`, `L-005`) tampil di **Sedang Disiapkan**; pesanan siap (`L-004`) di **Siap Diambil**; `L-002` belum muncul karena belum dibayar | `07` |
| 7 | Staf | Klik tiga kali teks footer bawah layar kios | Jendela **Masuk Staf** terbuka di tengah layar | `08` |
| 8 | Penjual | Masuk sebagai `penjual` / `123` lalu periksa tab **Antrean Pesanan** | Lima pesanan aktif tampil urut FIFO lengkap dengan warna status pembayaran dan proses; ringkasan bawah mencatat jumlah pesanan aktif & tunai belum bayar | `09` |
| 9 | Penjual | Buka tab **Stok Menu**, ubah stok atau klik **Tandai Habis** pada salah satu menu | Stok produk terbarui di MySQL; menu berstok 0 otomatis ditandai *Habis* dan tombol **Tambah** di layar pembeli dinonaktifkan | `10` |
| 10 | Penjual | Uji pembatalan pesanan tunai `BELUM_BAYAR` (manual atau lewat 5 menit) | Status pesanan berubah `DIBATALKAN` dan stok produk terkait bertambah kembali ke jumlah semula | — |
| 11 | Admin | Masuk sebagai `admin` / `123` dan buka tab **Kelola Menu** | Tabel menampilkan seluruh menu (aktif maupun nonaktif); form kanan mendukung tambah, ubah, nonaktifkan/aktifkan, dan proteksi hapus permanen bila menu sudah pernah dipesan | `11` |
| 12 | Admin | Buka tab **Laporan Penjualan** dan pilih **Hari Ini** atau **Bulan Ini** | Kartu ringkasan menampilkan 4 transaksi lunas, total pendapatan Rp65.000 (`L-002` belum lunas tidak ikut dihitung), menu terlaris *Es Teh*, beserta tabel riwayat dan penjualan per menu | `12` |

---

## 11. Galeri Antarmuka (GUI)

### 11.1 Alur Pemesanan Pembeli (Kios Mandiri)

<div align="center">
<table>
  <tr>
    <td align="center" width="33%">
      <img src="screenshots/01-kios-menu.png" alt="Tab Menu Kios Pembeli" width="260" /><br/>
      <b>1. Tab Menu Awal</b><br/>
      <sub>Katalog dikelompokkan per kategori (Makanan, Minuman, Gorengan) dengan satuan otomatis (<code>porsi</code>, <code>gelas</code>, <code>botol</code>, <code>biji</code>) dan sisa stok.</sub>
    </td>
    <td align="center" width="33%">
      <img src="screenshots/01b-kios-menu-tambah.png" alt="Menambahkan Menu ke Keranjang" width="260" /><br/>
      <b>2. Penambahan ke Keranjang</b><br/>
      <sub>Konfirmasi teks tampil di atas daftar kartu dan indikator jumlah barang muncul di judul tab <code>Keranjang (3)</code>.</sub>
    </td>
    <td align="center" width="33%">
      <img src="screenshots/02-kios-keranjang.png" alt="Tab Keranjang Pembeli" width="260" /><br/>
      <b>3. Tab Keranjang &amp; Checkout</b><br/>
      <sub>Daftar item beserta subtotal, tombol <i>Kurangi 1</i>, <i>Hapus</i>, <i>Kosongkan</i>, total belanja, serta pilihan <b>QRIS</b> atau <b>Tunai</b>.</sub>
    </td>
  </tr>
</table>
</div>

### 11.2 Alur Pembayaran QRIS dan Konfirmasi Kode Pesanan

<div align="center">
<table>
  <tr>
    <td align="center" width="50%">
      <img src="screenshots/03-dialog-qris.png" alt="Dialog Pembayaran QRIS" width="320" /><br/>
      <b>4. Dialog QRIS &amp; Hitung Mundur</b><br/>
      <sub>Matriks QR 25×25 digambar lewat <code>TemaQris</code> dan timer 3 menit diperbarui tiap detik oleh thread <code>PembayaranTimer</code>.</sub>
    </td>
    <td align="center" width="50%">
      <img src="screenshots/03b-konfirmasi-bayar-qris.png" alt="Konfirmasi Sudah Bayar QRIS" width="320" /><br/>
      <b>5. Konfirmasi Pembayaran QRIS</b><br/>
      <sub>Dialog konfirmasi mencegah pesanan tersimpan tidak sengaja sebelum transaksi di e-wallet/m-banking selesai.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="screenshots/04-kode-qris.png" alt="Kode Pesanan QRIS Belum Dicentang" width="340" /><br/>
      <b>6. Kode Pesanan (Tombol Terkunci)</b><br/>
      <sub>Kode <code>L-001</code> tampil besar; tombol <b>Selesai</b> tetap nonaktif sebelum pembeli menyatakan sudah mengingat kodenya.</sub>
    </td>
    <td align="center" width="50%">
      <img src="screenshots/04b-kode-qris-dicentang.png" alt="Kode Pesanan QRIS Sudah Dicentang" width="340" /><br/>
      <b>7. Kode Pesanan (Siap Ditutup)</b><br/>
      <sub>Setelah kotak centang dipilih, tombol <b>Selesai</b> aktif dan jendela siap kembali ke layar kios untuk pembeli berikutnya.</sub>
    </td>
  </tr>
</table>
</div>

### 11.3 Alur Pembayaran Tunai (Cash) dan Papan Antrean

<div align="center">
<table>
  <tr>
    <td align="center" width="33%">
      <img src="screenshots/05-konfirmasi-tunai.png" alt="Konfirmasi Pembayaran Tunai" width="260" /><br/>
      <b>8. Konfirmasi Bayar Tunai</b><br/>
      <sub>Menginformasikan nominal dan batas waktu 5 menit sebelum pesanan tunai disimpan dan stok dipesan.</sub>
    </td>
    <td align="center" width="35%">
      <img src="screenshots/06-kode-tunai.png" alt="Kode Pesanan Tunai" width="280" /><br/>
      <b>9. Kode Pesanan Tunai</b><br/>
      <sub>Menampilkan kode <code>L-002</code>, rincian menu, serta pukul batas bayar (<code>Bayar sebelum pukul 12:21</code>).</sub>
    </td>
    <td align="center" width="32%">
      <img src="screenshots/07-kios-antrean.png" alt="Papan Antrean Kios" width="240" /><br/>
      <b>10. Papan Antrean Otomatis</b><br/>
      <sub>Memisahkan kode <b>Sedang Disiapkan</b> dan <b>Siap Diambil</b> dengan waktu pembaruan otomatis tiap 3 detik.</sub>
    </td>
  </tr>
</table>
</div>

### 11.4 Login Staf dan Dashboard Penjual

<div align="center">
<img src="screenshots/08-login-staf.png" alt="Halaman Login Staf" width="360" /><br/>
<b>11. Jendela Masuk Staf</b><br/>
<sub>Dibuka lewat klik tiga kali pada footer kios; tombol <code>Enter</code> otomatis memicu tombol <b>Masuk</b> melalui <code>setDefaultButton()</code>.</sub>
</div>

<br/>

**12. Dashboard Penjual — Tab Antrean Pesanan (FIFO)**

Menampilkan antrean aktif berurutan dari waktu terawal, lengkap dengan pewarnaan otomatis status pembayaran & proses oleh `Tema.rendererStatus()`, tombol alur kerja (*Proses*, *Siap Diambil*, *Sudah Diambil*, *Batalkan*), dan bilah ringkasan pembaruan otomatis.

![Dashboard Penjual Tab Antrean Pesanan](screenshots/09-penjual-antrean.png)

**13. Dashboard Penjual — Tab Stok Menu Hari Ini**

Penjual dapat memperbarui sisa stok harian atau langsung menandai menu habis (`stok = 0`) tanpa mengganggu konfigurasi harga maupun master menu milik admin.

![Dashboard Penjual Tab Stok Menu](screenshots/10-penjual-stok.png)

### 11.5 Dashboard Admin

**14. Dashboard Admin — Tab Kelola Menu**

Panel kiri menampilkan seluruh menu beserta status *Aktif*/*Nonaktif*, sedangkan panel kanan menyediakan form tambah, ubah, nonaktifkan/aktifkan, dan hapus permanen bersyarat.

![Dashboard Admin Tab Kelola Menu](screenshots/11-admin-menu.png)

**15. Dashboard Admin — Tab Laporan Penjualan**

Filter cepat **Hari Ini** (`yyyy-MM-dd`) dan **Bulan Ini** (`yyyy-MM`) memuat 3 kartu ringkasan (transaksi lunas, total pendapatan, menu terlaris), tabel riwayat transaksi lengkap, serta rekap penjualan per menu yang diurutkan dari yang paling laris.

![Dashboard Admin Tab Laporan Penjualan](screenshots/12-admin-laporan.png)

---

## 12. Catatan Perancangan dan Batasan

### 12.1 Keputusan Perancangan Utama

1. **Penjagaan stok berlapis di aplikasi dan database.** `FramePembeli` mengecek stok sebelum menambahkan item ke keranjang, lalu `PesananDAO.simpan()` tetap memeriksa `WHERE aktif = 1 AND stok >= ?` di dalam transaksi database. Jika dua pesanan masuk bersamaan saat stok tinggal sedikit, database tetap mencegah stok menjadi minus.
2. **Harga satuan direkam sebagai snapshot pada `detail_pesanan`.** Kolom `harga_satuan` menyimpan harga pada saat pesanan dibuat, sehingga perubahan harga oleh admin tidak mengubah angka laporan penjualan hari-hari sebelumnya.
3. **Soft-delete (`aktif = 0`) untuk menu yang pernah dipesan.** Menu yang sudah terikat di `detail_pesanan` tidak boleh dihapus permanen agar *foreign key* dan riwayat transaksi tidak rusak; admin cukup menonaktifkannya.
4. **Akses staf tersembunyi (*triple-click* footer).** Layar kios pembeli dirancang untuk dipakai di area publik kantin, sehingga menyembunyikan akses login staf mengurangi risiko pembeli menekan tombol login secara tidak sengaja.
5. **Simulasi QRIS murni dengan `Graphics2D`.** `TemaQris` menghasilkan pola QR deterministik di memori tanpa ketergantungan pustaka pihak ketiga, menjaga proyek tetap ringan dan hanya membutuhkan satu berkas `.jar` (MySQL Connector/J).
6. **Stabilitas tampilan saat auto-refresh.** Karena tabel antrean penjual diperbarui setiap 3 detik, `Tema.pilihUlang()` otomatis mengembalikan sorotan baris berdasarkan ID tersembunyi agar penjual tidak kehilangan baris yang sedang ingin diproses.

### 12.2 Batasan yang Disadari

- **Pembayaran QRIS bersifat simulasi.** Aplikasi tidak terhubung ke *payment gateway* eksternal (seperti Midtrans/Xendit), sehingga konfirmasi pembayaran QRIS bergantung pada tombol **Sudah Bayar** dan dialog konfirmasi.
- **Koneksi database langsung tanpa *connection pool*.** Setiap pemanggilan DAO membuka koneksi baru melalui `DriverManager` dan menutupnya dengan *try-with-resources*. Untuk skala kios lokal satu kantin pendekatan ini memadai, namun untuk beban banyak terminal secara bersamaan dapat ditingkatkan dengan *connection pool* seperti HikariCP.
- **Konfigurasi database dan autentikasi sederhana.** Kredensial koneksi ditulis di `Koneksi.java` dan kata sandi staf di tabel `pengguna` belum di-hash (misalnya dengan BCrypt/SHA-256 + salt). Pada lingkungan produksi, kredensial koneksi sebaiknya dipisah ke berkas konfigurasi eksternal dan kata sandi disimpan dalam bentuk hash.
- **Pembaruan antrean berbasis *polling* 3 detik.** Perubahan status dari penjual membutuhkan maksimal 3 detik untuk tampil di layar pembeli; mekanisme *push* (misalnya socket/WebSocket) belum diterapkan karena berada di luar lingkup proyek desktop JDBC lokal ini.
- **Nomor urut kode pesanan menghitung seluruh baris hari itu.** Pesanan tunai yang dibatalkan tetap tercatat di tabel `pesanan`, sehingga kode pesanan baru terus maju (`L-001`, `L-002`, ...) dan tidak memakai ulang kode pesanan yang batal.

---

## 13. Tim Pengembang

Proyek ini dikembangkan untuk Praktikum Pemrograman Berorientasi Objek (PBO), Program Studi Teknik Informatika, Fakultas Teknik, Universitas Mataram (Kelompok 3).

| Nama | NIM | GitHub | Kontribusi Utama |
|---|---|---|---|
| **Jauda Avaro Zufaru** | `F1D02410059` | [`@avarozufaru`](https://github.com/avarozufaru) | Arsitektur & integrasi sistem, skema `cope_db.sql`, `Koneksi`, sistem `Tema` (`Tema`, `TemaTombol`, `TemaPanel`, `TemaKartuProduk`), modul `Pengguna` & `FrameLogin`, kontrak `Pembayaran` (`PembayaranQris`, `PembayaranTunai`), `Pesanan` & `PesananDAO`, `FramePembeli`, `Main`, serta dokumentasi |
| **Imas Nazalia Rahmawati** | `F1D02410055` | [`@ImasNazalia05`](https://github.com/ImasNazalia05) | *Thread* pembaruan antrean otomatis (`PesananRefresh`), generator visual QRIS (`TemaQris`), serta dashboard penjual (`FramePenjual` — antrean FIFO dan manajemen stok harian) |
| **Jasmine Aulia Santoso** | `F1D02410010` | [`@JasmineSantoso`](https://github.com/JasmineSantoso) | Hierarki model produk (`Produk`, `ProdukMakanan`, `ProdukMinuman`, `ProdukGorengan`) & `ProdukDAO`, *thread* hitung mundur pembayaran QRIS (`PembayaranTimer`), serta dashboard admin (`FrameAdmin` — kelola menu dan laporan penjualan) |
