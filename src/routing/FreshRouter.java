package routing; // Mendefinisikan paket tempat kelas ini berada.

import core.DTNHost; // Mengimpor kelas DTNHost yang merepresentasikan node dalam simulator.
import core.Message; // Mengimpor kelas Message untuk merepresentasikan entitas pesan.
import core.Settings; // Mengimpor kelas Settings untuk membaca konfigurasi dari file teks.
import core.SimClock; // Mengimpor kelas SimClock untuk mendapatkan waktu simulasi saat ini.

/**
 * Agresif menyebarkan pesan layaknya Epidemic, 
 * TETAPI sangat selektif: Menolak pesan tua (kadaluarsa dini).
 */
public class FreshRouter extends EpidemicRouter { // Mewarisi sifat EpidemicRouter sebagai basis pengiriman pesan.
    
    public FreshRouter(Settings s) { // Konstruktor utama untuk inisialisasi router dari pengaturan.
        super(s); // Memanggil konstruktor induk (EpidemicRouter) untuk memproses pengaturan dasar.
    } // Penutup blok konstruktor.
    
    protected FreshRouter(FreshRouter r) { // Konstruktor salin (copy constructor) untuk keperluan replikasi node.
        super(r); // Memanggil konstruktor salin dari induk untuk menyalin state dasar.
    } // Penutup blok konstruktor salin.
    
    @Override // Menandakan bahwa metode ini menimpa metode milik kelas induk.
    public FreshRouter replicate() { // Metode untuk menciptakan kloning atau replika dari objek router.
        return new FreshRouter(this); // Mengembalikan instansi baru FreshRouter berdasarkan state saat ini.
    } // Penutup blok metode replicate.
    
    @Override // Menandakan penimpaan metode pengecekan penerimaan pesan.
    protected int checkReceiving(Message m, DTNHost from) { // Menentukan apakah pesan boleh diterima dari node tertentu.
        // Hitung umur pesan di jaringan sejak ia lahir!
        double age = SimClock.getTime() - m.getCreationTime(); // Menentukan selisih waktu sekarang dengan waktu pesan dibuat (umur pesan).
        
        // EDGE CASE: Kebijakan Drop Policy (Reject jika lebih dari 2000 detik)
        if (age > 2000.0) { // Jika umur pesan sudah melampaui batas 2000 unit waktu simulasi.
            // Berpura-pura memori penuh untuk menolaknya (Memanipulasi sistem)
            return MessageRouter.DENIED_NO_SPACE; // Mengembalikan kode penolakan karena alasan tidak ada ruang (blokir pesan tua).
        } // Penutup blok percabangan if.
        
        return super.checkReceiving(m, from); // Jika lolos seleksi umur, kembalikan keputusan ke logika standar Epidemic.
    } // Penutup blok metode checkReceiving.
} // Penutup blok definisi kelas.
