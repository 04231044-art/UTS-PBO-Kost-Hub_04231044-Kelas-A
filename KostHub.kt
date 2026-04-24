// ============================================================
//  KOST-HUB: Sistem Manajemen Kos Mahasiswa
//  Tema 8 - UTS Pemrograman Berorientasi Objek (TE2514027)
//  Institut Teknologi Kalimantan - Semester Genap 2025/2026
// ============================================================


// ============================================================
//  CLASS: Kamar
//  Merepresentasikan satu unit kamar kos.
//  Data sensitif (status, hargaSewa) bersifat private agar
//  tidak bisa diubah sembarangan dari luar class menggunakan =
// ============================================================
class Kamar(
    val nomorKamar: String,
    private val hargaSewa: Double,          // PRIVATE: harga sewa tidak boleh diubah dari luar
    private var status: String = "Tersedia" // PRIVATE: hanya bisa diubah lewat method resmi
) {
    // Getter read-only: boleh dibaca, tidak boleh diubah langsung
    fun getStatus(): String = status
    fun getHargaSewa(): Double = hargaSewa

    // "Jalur Resmi" untuk mengubah status kamar
    // Hanya menerima nilai yang valid sesuai aturan bisnis
    fun ubahStatus(statusBaru: String) {
        if (statusBaru == "Tersedia" || statusBaru == "Terisi") {
            status = statusBaru
        } else {
            println("  [ERROR] Status '$statusBaru' tidak dikenal. Tidak ada perubahan.")
        }
    }

    fun tampilInfo() {
        val hargaFormatted = String.format("%,.0f", hargaSewa)
        println("  Kamar $nomorKamar | Status: $status | Harga Sewa: Rp$hargaFormatted/bulan")
    }
}


// ============================================================
//  CLASS: BapakKos
//  Merepresentasikan pemilik kos.
//  Total pendapatan bersifat private: tidak boleh ditambah
//  secara sembarangan, hanya bertambah saat ada transaksi sah.
// ============================================================
class BapakKos(
    val nama: String,
    private var totalPendapatan: Double = 0.0 // PRIVATE: hanya bertambah lewat method resmi
) {
    // Getter read-only
    fun getTotalPendapatan(): Double = totalPendapatan

    // "Jalur Resmi" untuk mencatat pendapatan masuk
    // Dipanggil secara otomatis saat transaksi sewa/bayar tagihan berhasil
    fun tambahPendapatan(jumlah: Double) {
        if (jumlah <= 0) {
            println("  [ERROR] Jumlah pendapatan tidak valid (harus > 0).")
            return
        }
        totalPendapatan += jumlah
        val formatted = String.format("%,.0f", totalPendapatan)
        println("  [INFO] Pendapatan $nama tercatat +Rp${String.format("%,.0f", jumlah)}. Total: Rp$formatted")
    }

    fun tampilInfo() {
        val formatted = String.format("%,.0f", totalPendapatan)
        println("  Pemilik Kos: $nama | Total Pendapatan: Rp$formatted")
    }
}


// ============================================================
//  CLASS: Penyewa
//  Merepresentasikan mahasiswa penyewa kos.
//  Saldo adalah data paling sensitif — dijaga private agar
//  tidak ada kode luar yang bisa langsung mengubah nilainya
//  dengan operator = tanpa melalui validasi.
// ============================================================
class Penyewa(
    val nama: String,
    val nim: String,
    private var saldo: Double,                   // PRIVATE: tidak boleh diubah sembarangan dari luar
    private var kamarDisewa: Kamar? = null,      // PRIVATE: null jika belum menyewa kamar
    private var statusPembayaran: String = "-"   // PRIVATE: "Lunas" atau "Belum Lunas"
) {
    // Getter read-only untuk data private
    fun getSaldo(): Double = saldo
    fun getKamarDisewa(): Kamar? = kamarDisewa
    fun getStatusPembayaran(): String = statusPembayaran

    // ----------------------------------------------------------
    //  METHOD: pesanKamar()
    //  Business Rule: Pemesanan GAGAL jika kamar berstatus "Terisi"
    //  Jika berhasil, status kamar berubah menjadi "Terisi"
    // ----------------------------------------------------------
    fun pesanKamar(kamar: Kamar): Boolean {
        println("\n  >> $nama (NIM: $nim) mencoba memesan Kamar ${kamar.nomorKamar}...")

        // Validasi 1: Cek apakah mahasiswa sudah punya kamar aktif
        if (kamarDisewa != null) {
            println("  [GAGAL] $nama sudah menyewa Kamar ${kamarDisewa!!.nomorKamar}.")
            println("          Selesaikan kontrak dulu sebelum memesan kamar lain.")
            return false
        }

        // Validasi 2 (ATURAN BISNIS UTAMA): Cek status kamar
        if (kamar.getStatus() == "Terisi") {
            println("  [GAGAL] Pemesanan ditolak! Kamar ${kamar.nomorKamar} sudah berstatus 'Terisi'.")
            println("          Silakan pilih kamar lain yang masih tersedia.")
            return false
        }

        // Semua validasi lolos: proses pemesanan
        kamar.ubahStatus("Terisi")
        kamarDisewa = kamar
        statusPembayaran = "Belum Lunas"

        println("  [SUKSES] $nama berhasil memesan Kamar ${kamar.nomorKamar}.")
        println("           Status kamar sekarang: ${kamar.getStatus()}")
        println("           Tagihan bulan ini: Rp${String.format("%,.0f", kamar.getHargaSewa())} (belum dibayar)")
        return true
    }

    // ----------------------------------------------------------
    //  METHOD: bayarTagihan()
    //  Business Rule: Jika tagihan dibayar, saldo Penyewa berkurang
    //  dan pendapatan BapakKos bertambah. Saldo TIDAK BOLEH minus.
    // ----------------------------------------------------------
    fun bayarTagihan(bapakKos: BapakKos): Boolean {
        println("\n  >> $nama mencoba membayar tagihan bulan ini...")

        // Validasi 1: Pastikan penyewa memang sedang menyewa kamar
        if (kamarDisewa == null) {
            println("  [GAGAL] $nama tidak memiliki kamar aktif yang perlu dibayar.")
            return false
        }

        val tagihanBulanIni = kamarDisewa!!.getHargaSewa()
        val saldoSebelum = saldo

        // Validasi 2 (ATURAN BISNIS UTAMA): Saldo tidak boleh minus setelah pembayaran
        if (saldo < tagihanBulanIni) {
            println("  [GAGAL] Saldo tidak cukup!")
            println("          Saldo saat ini   : Rp${String.format("%,.0f", saldo)}")
            println("          Tagihan           : Rp${String.format("%,.0f", tagihanBulanIni)}")
            println("          Kekurangan        : Rp${String.format("%,.0f", tagihanBulanIni - saldo)}")
            println("          Sistem menolak: saldo tidak boleh menjadi minus.")
            return false
        }

        // Semua validasi lolos: proses pembayaran
        saldo -= tagihanBulanIni          // Saldo Penyewa berkurang
        bapakKos.tambahPendapatan(tagihanBulanIni)  // Pendapatan BapakKos bertambah
        statusPembayaran = "Lunas"

        println("  [SUKSES] Tagihan berhasil dibayar!")
        println("           Saldo sebelum : Rp${String.format("%,.0f", saldoSebelum)}")
        println("           Dibayarkan    : Rp${String.format("%,.0f", tagihanBulanIni)}")
        println("           Saldo sekarang: Rp${String.format("%,.0f", saldo)}")
        println("           Status bayar  : $statusPembayaran")
        return true
    }

    // ----------------------------------------------------------
    //  METHOD: keluarKamar()
    //  Membebaskan kamar saat kontrak selesai
    // ----------------------------------------------------------
    fun keluarKamar() {
        if (kamarDisewa != null) {
            println("\n  [INFO] $nama mengakhiri kontrak dan keluar dari Kamar ${kamarDisewa!!.nomorKamar}.")
            kamarDisewa!!.ubahStatus("Tersedia")
            kamarDisewa = null
            statusPembayaran = "-"
        } else {
            println("\n  [INFO] $nama tidak sedang menyewa kamar manapun.")
        }
    }

    fun tampilInfo() {
        val infoKamar  = kamarDisewa?.nomorKamar ?: "Tidak ada"
        val saldoFmt   = String.format("%,.0f", saldo)
        println("  Penyewa: $nama ($nim) | Saldo: Rp$saldoFmt | Kamar: $infoKamar | Bayar: $statusPembayaran")
    }
}


// ============================================================
//  MAIN FUNCTION: Simulasi Sistem Kost-Hub
// ============================================================
fun main() {
    println("==========================================================")
    println("      KOST-HUB: Sistem Manajemen Kos Mahasiswa ITK        ")
    println("==========================================================")

    // --- Inisialisasi Objek ---
    val bapakKos = BapakKos(nama = "Pak Hendra")

    val kamar101 = Kamar(nomorKamar = "101", hargaSewa = 1_000_000.0)
    val kamar102 = Kamar(nomorKamar = "102", hargaSewa = 1_200_000.0)
    val kamar103 = Kamar(nomorKamar = "103", hargaSewa = 1_500_000.0)

    // Penyewa dengan berbagai kondisi saldo untuk keperluan simulasi
    val ariel  = Penyewa(nama = "Ariel",  nim = "04221050", saldo = 3_500_000.0)
    val budi   = Penyewa(nama = "Budi",   nim = "04221055", saldo =   400_000.0) // Saldo sangat kurang
    val citra  = Penyewa(nama = "Citra",  nim = "04221060", saldo = 2_800_000.0)
    val dimas  = Penyewa(nama = "Dimas",  nim = "04221070", saldo = 1_000_000.0) // Pas satu bulan, lalu minus

    // --- Info Awal Sebelum Simulasi ---
    println("\n--- STATUS AWAL SISTEM ---")
    println(" [Kamar]")
    kamar101.tampilInfo(); kamar102.tampilInfo(); kamar103.tampilInfo()
    println(" [Penyewa]")
    ariel.tampilInfo(); budi.tampilInfo(); citra.tampilInfo(); dimas.tampilInfo()
    println(" [Pemilik Kos]")
    bapakKos.tampilInfo()


    // ==========================================================
    //  BLOK SIMULASI GAGAL
    // ==========================================================
    println("\n\n==========================================")
    println("          BLOK SIMULASI GAGAL             ")
    println("==========================================")

    // ----------------------------------------------------------
    //  SIMULASI GAGAL #1
    //  Skenario: Ariel berhasil pesan kamar 101 terlebih dahulu.
    //  Kemudian Citra mencoba memesan kamar yang SAMA (101).
    //  Sistem harus menolak karena status sudah "Terisi".
    // ----------------------------------------------------------
    println("\n[SKENARIO GAGAL #1] Memesan kamar yang sudah 'Terisi'")
    println("----------------------------------------------------------")
    ariel.pesanKamar(kamar101)   // Ariel berhasil duluan
    citra.pesanKamar(kamar101)   // Citra coba kamar yang sama -> DITOLAK

    // ----------------------------------------------------------
    //  SIMULASI GAGAL #2
    //  Skenario: Budi memiliki saldo hanya Rp400.000.
    //  Dia mencoba memesan kamar 102 dengan harga Rp1.200.000/bulan.
    //  Namun pesanKamar di sistem ini tidak memvalidasi saldo —
    //  validasi saldo terjadi saat bayarTagihan().
    //  Jadi: Budi bisa pesan, TAPI saat bayar tagihan, ditolak.
    // ----------------------------------------------------------
    println("\n[SKENARIO GAGAL #2] Bayar tagihan dengan saldo tidak mencukupi")
    println("----------------------------------------------------------")
    budi.pesanKamar(kamar102)       // Pemesanan berhasil (status kamar yang dicek, bukan saldo)
    budi.bayarTagihan(bapakKos)     // Pembayaran GAGAL karena saldo kurang

    // ----------------------------------------------------------
    //  SIMULASI GAGAL #3
    //  Skenario: Dimas punya saldo Rp1.000.000, menyewa kamar 103
    //  yang harganya Rp1.500.000. Saldo langsung tidak cukup.
    //  Setelah itu, simualasikan juga bayar tagihan kedua kalinya
    //  saat saldo sudah habis.
    // ----------------------------------------------------------
    println("\n[SKENARIO GAGAL #3] Bayar tagihan bulan ke-2 saat saldo sudah 0")
    println("----------------------------------------------------------")
    // Dimas sewa kamar 102 (1.2 jt), saldo 1 jt -> GAGAL bayar
    // Tapi karena Budi sudah pesan 102 (meski belum bayar), kamar 102 terisi
    // Pakai kamar 103 yang lebih mahal
    dimas.pesanKamar(kamar103)      // Dimas pesan kamar 103 (Rp1.500.000), saldo Rp1.000.000 -> pesan OK
    dimas.bayarTagihan(bapakKos)    // Tagihan Rp1.500.000 > saldo Rp1.000.000 -> GAGAL


    // ==========================================================
    //  BLOK SIMULASI SUKSES
    // ==========================================================
    println("\n\n==========================================")
    println("          BLOK SIMULASI SUKSES            ")
    println("==========================================")

    // ----------------------------------------------------------
    //  SIMULASI SUKSES #1
    //  Skenario: Citra (saldo Rp2.800.000) memesan kamar 103.
    //  Tapi kamar 103 sudah diisi Dimas (meski belum bayar).
    //  Jadi Citra pesan kamar yang masih tersedia.
    //  Dimas keluar dulu agar kamar 103 tersedia lagi,
    //  lalu Citra masuk.
    //  Alternatif: Citra pakai kamar yang masih tersedia.
    //  Kamar yang masih tersedia: tidak ada lagi karena 101=Ariel, 102=Budi, 103=Dimas
    //  Tambahkan kamar baru untuk sukses scenario.
    // ----------------------------------------------------------
    println("\n[SKENARIO SUKSES #1] Pemesanan kamar berhasil (kamar tersedia)")
    println("----------------------------------------------------------")
    // Dimas keluar dulu (kontrak tidak jadi karena tidak bisa bayar)
    dimas.keluarKamar()
    // Sekarang kamar 103 tersedia lagi, Citra bisa masuk
    citra.pesanKamar(kamar103)   // Citra pesan kamar 103 (Rp1.500.000), saldo cukup -> SUKSES

    // ----------------------------------------------------------
    //  SIMULASI SUKSES #2
    //  Skenario: Ariel (saldo sisa Rp3.500.000) membayar tagihan
    //  bulanan untuk kamar 101 (Rp1.000.000). Saldo cukup.
    //  Pendapatan BapakKos bertambah secara otomatis.
    // ----------------------------------------------------------
    println("\n[SKENARIO SUKSES #2] Pembayaran tagihan bulanan berhasil")
    println("----------------------------------------------------------")
    ariel.bayarTagihan(bapakKos)   // Ariel bayar kamar 101 -> SUKSES, saldo berkurang

    // ----------------------------------------------------------
    //  SIMULASI SUKSES #3
    //  Skenario: Citra juga membayar tagihan bulan ini.
    //  Saldo Citra = Rp2.800.000, tagihan kamar 103 = Rp1.500.000
    // ----------------------------------------------------------
    println("\n[SKENARIO SUKSES #3] Pembayaran tagihan oleh penyewa lain berhasil")
    println("----------------------------------------------------------")
    citra.bayarTagihan(bapakKos)   // Citra bayar kamar 103 -> SUKSES


    // --- Info Akhir Setelah Seluruh Simulasi ---
    println("\n\n--- STATUS AKHIR SISTEM ---")
    println(" [Kamar]")
    kamar101.tampilInfo(); kamar102.tampilInfo(); kamar103.tampilInfo()
    println(" [Penyewa]")
    ariel.tampilInfo(); budi.tampilInfo(); citra.tampilInfo(); dimas.tampilInfo()
    println(" [Pemilik Kos]")
    bapakKos.tampilInfo()

    println("\n==========================================================")
    println("                  Simulasi Selesai                        ")
    println("==========================================================")
}
