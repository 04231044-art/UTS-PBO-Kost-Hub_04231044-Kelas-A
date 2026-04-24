<div align="center">
🏠 KOST-HUB
Sistem Manajemen Kos Mahasiswa — Institut Teknologi Kalimantan
<br>
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![OOP](https://img.shields.io/badge/Paradigma-OOP-orange?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Selesai-brightgreen?style=for-the-badge)
![UTS](https://img.shields.io/badge/UTS-PBO%202025%2F2026-blue?style=for-the-badge)
<br>
> \*"Data yang tidak terlindungi adalah pintu yang tidak terkunci."\*
> Proyek ini membuktikan bahwa enkapsulasi bukan sekedar konsep — ia adalah penjaga nyata di balik setiap transaksi.
</div>
---
📋 Daftar Isi
Tentang Proyek
Aturan Bisnis
Arsitektur Sistem
Struktur Class
Hasil Simulasi
Cara Menjalankan
Struktur Repository
Informasi Pengerjaan
---
🏡 Tentang Proyek
KOST-HUB adalah sistem manajemen kos digital yang dibangun menggunakan bahasa pemrograman Kotlin dengan paradigma Berorientasi Objek (OOP) murni. Sistem ini dirancang untuk mengelola interaksi antara penyewa, kamar, dan pemilik kos secara aman, terstruktur, dan tervalidasi.
Proyek ini merupakan implementasi dari Tema #8: Kost-Hub (Manajemen Kos Mahasiswa) dalam Ujian Tengah Semester mata kuliah Pemrograman Berorientasi Objek (TE2514027), Program Studi Teknik Elektro, Institut Teknologi Kalimantan.
Alasan utama penggunaan OOP pada sistem ini adalah keamanan data sensitif. Saldo penyewa dan status kamar adalah data yang tidak boleh sembarangan diubah dari luar — enkapsulasi memastikan satu-satunya jalur modifikasi data tersebut adalah melalui method resmi yang sudah memiliki validasi ketat di dalamnya.
---
📜 Aturan Bisnis
Seluruh logika sistem dibangun di atas tiga aturan bisnis inti berikut ini.
#	Aturan	Konsekuensi Pelanggaran
1	Pemesanan hanya sah jika kamar berstatus "Tersedia"	Sistem menolak dan mencetak pesan error
2	Pembayaran hanya diproses jika saldo penyewa mencukupi tagihan	Transaksi dibatalkan, saldo tidak berubah
3	Jika pembayaran berhasil, saldo penyewa berkurang dan pendapatan BapakKos bertambah	Kedua perubahan terjadi atomik dalam satu method
---
🏗️ Arsitektur Sistem
Sistem ini terdiri dari 3 class utama yang saling berinteraksi, sesuai dengan desain Use Case Diagram dan Class Diagram yang telah dirancang sebelum pengkodean.
```
┌─────────────────────────────────────────────────────────┐
│                      KOST-HUB                           │
│                                                         │
│   ┌──────────────┐    menyewa    ┌───────────────┐      │
│   │   Penyewa    │ ─────────────▶│     Kamar     │      │
│   │              │   0..1 → 1    │               │      │
│   │ - saldo      │               │ - status      │      │
│   │ - kamarDisewa│               │ - hargaSewa   │      │
│   └──────┬───────┘               └───────┬───────┘      │
│          │ bayarTagihan()                │ memiliki      │
│          │ (dependency)                  │               │
│          ▼                              ▼               │
│   ┌──────────────────────────────────────────────┐      │
│   │                  BapakKos                    │      │
│   │              - totalPendapatan               │      │
│   └──────────────────────────────────────────────┘      │
└─────────────────────────────────────────────────────────┘
```
Mengapa OOP Lebih Aman dari Prosedural?
Bayangkan jika `saldo` setiap penyewa adalah variabel global. Fungsi mana saja — termasuk fungsi yang tidak berkaitan — bisa membaca dan mengubahnya kapan saja. Tidak ada penjaga. Tidak ada validasi otomatis. Sebuah bug kecil di fungsi `tampilkan\_laporan()` yang tidak sengaja menulis ke variabel `saldo` bisa menghapus uang penyewa tanpa jejak.
Dalam OOP, `saldo` bersifat `private`. Tidak ada kode di luar class `Penyewa` yang bisa menyentuhnya secara langsung. Satu-satunya cara melakukan pembayaran adalah melalui `bayarTagihan()` yang selalu mengecek kecukupan saldo sebelum melakukan perubahan apapun.
---
🧩 Struktur Class
`Penyewa`
Menyimpan identitas dan data finansial penyewa. Atribut `saldo`, `kamarDisewa`, dan `statusPembayaran` bersifat private — tidak bisa diakses atau diubah langsung dari luar class.
Visibilitas	Anggota	Keterangan
`+` public	`nama`, `nim`	Data identitas, aman dibaca dari luar
`-` private	`saldo`	Hanya bisa diakses via `getSaldo()`
`-` private	`kamarDisewa`	Diubah hanya via `pesanKamar()`
`-` private	`statusPembayaran`	Diubah hanya via `bayarTagihan()`
`Kamar`
Merepresentasikan unit kamar kos. Atribut `status` dan `hargaSewa` bersifat private untuk mencegah perubahan status kamar secara liar dari luar.
`BapakKos`
Mengelola data pendapatan pemilik kos. Atribut `totalPendapatan` bersifat private dan hanya bisa ditambah melalui `tambahPendapatan()` yang dipanggil secara internal saat transaksi berhasil.
---
🎬 Hasil Simulasi
Simulasi dijalankan dalam dua blok: Simulasi Gagal untuk membuktikan sistem menolak pelanggaran aturan, dan Simulasi Sukses untuk membuktikan alur normal berjalan dengan benar.
🔴 Blok Simulasi Gagal
```
\[SKENARIO GAGAL #1] Memesan kamar yang sudah 'Terisi'
  >> Citra mencoba memesan Kamar 101...
  \[GAGAL] Pemesanan ditolak! Kamar 101 sudah berstatus 'Terisi'.

\[SKENARIO GAGAL #2] Bayar tagihan dengan saldo tidak mencukupi
  >> Budi mencoba membayar tagihan bulan ini...
  \[GAGAL] Saldo tidak cukup!
          Saldo saat ini : Rp400,000 | Tagihan: Rp1,200,000 | Kurang: Rp800,000

\[SKENARIO GAGAL #3] Bayar tagihan saat saldo tidak mencukupi
  >> Dimas mencoba membayar tagihan bulan ini...
  \[GAGAL] Saldo tidak cukup!
          Saldo saat ini : Rp1,000,000 | Tagihan: Rp1,500,000 | Kurang: Rp500,000
```
🟢 Blok Simulasi Sukses
```
\[SKENARIO SUKSES #1] Pemesanan kamar berhasil setelah kamar dikosongkan
  \[INFO] Dimas mengakhiri kontrak dan keluar dari Kamar 103.
  >> Citra mencoba memesan Kamar 103...
  \[SUKSES] Citra berhasil memesan Kamar 103. Status: Terisi.

\[SKENARIO SUKSES #2] Pembayaran tagihan Ariel berhasil
  \[INFO] Pendapatan Pak Hendra +Rp1,000,000. Total: Rp1,000,000
  \[SUKSES] Saldo Ariel: Rp3,500,000 → Rp2,500,000 | Status: Lunas

\[SKENARIO SUKSES #3] Pembayaran tagihan Citra berhasil
  \[INFO] Pendapatan Pak Hendra +Rp1,500,000. Total: Rp2,500,000
  \[SUKSES] Saldo Citra: Rp2,800,000 → Rp1,300,000 | Status: Lunas
```
📊 Perbandingan Status Sistem
Penyewa	Saldo Awal	Saldo Akhir	Kamar	Status Bayar
Ariel (04221050)	Rp3.500.000	Rp2.500.000	101	✅ Lunas
Budi (04221055)	Rp400.000	Rp400.000	102	❌ Belum Lunas
Citra (04221060)	Rp2.800.000	Rp1.300.000	103	✅ Lunas
Dimas (04221070)	Rp1.000.000	Rp1.000.000	—	—
> \*\*Catatan:\*\* Saldo Budi dan Dimas tidak berubah meskipun transaksi gagal — bukti bahwa sistem tidak "setengah memproses" transaksi yang ditolak.
---
🚀 Cara Menjalankan
Kode ini dapat dijalankan di IntelliJ IDEA atau langsung di Kotlin Playground tanpa perlu setup tambahan.
Via Kotlin Playground adalah cara yang paling cepat:
Buka play.kotlinlang.org
Salin seluruh isi file `KostHub.kt`
Klik tombol Run ▶
Via IntelliJ IDEA:
```bash
# Clone repository
git clone https://github.com/04231044-art/UTS-PBO-Kost-Hub\_04231044-Kelas-A.git

# Buka folder di IntelliJ IDEA
# Jalankan file kost\_hub.kt
```
---
📁 Struktur Repository
```
UTS-PBO-Kost-Hub\_04231044-Kelas-A/
│
├── 📄 README.md               ← Dokumentasi utama (file ini)
├── 📄 kost\_hub.kt             ← Source code Kotlin (Tahap 3)
├── 📄 Laporan\_UTS\_PBO.pdf     ← Laporan analisis lengkap
│
└── 📁 assets/
    ├── 🖼️ use\_case\_diagram.jpg  ← Use Case Diagram (Tahap 2)
    ├── 🖼️ class\_diagram.jpg     ← Class Diagram (Tahap 2)
    └── 🖼️ output\_simulasi.png   ← Screenshot output console (Tahap 3)
```
---
👤 Informasi Pengerjaan
<div align="center">
	
Nama	Joshua Jhay Palullungan
NIM	04231044
Kelas	Kelas A
Asisten	Muhammad Fajar Rivaldi (04221001)
Dosen	Himawan Wicaksono, S.ST., M.T.
Mata Kuliah	Pemrograman Berorientasi Objek (TE2514027)
Institusi	Institut Teknologi Kalimantan
Semester	Genap 2025/2026
</div>
---
<div align="center">
Branch aktif pengembangan: `fitur-utama`
`Teknik Elektro · Institut Teknologi Kalimantan · 2026`
</div>
