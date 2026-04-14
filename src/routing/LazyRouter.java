package routing; // Mendefinisikan lokasi paket kelas ini dalam hierarki proyek.

import core.DTNHost; // Mengimpor representasi fisik node atau perangkat dalam simulator.
import core.Message; // Mengimpor struktur data pesan yang akan dikirimkan.
import core.Settings; // Mengimpor fasilitas pembaca pengaturan dari file konfigurasi TXT.

/**
 * Router Hemat Memori. Mengawasi batas Buffer dengan sangat ketat.
 * Berhenti menerima pesan jika buffer sudah lebih dari 40% penuh.
 */
public class LazyRouter extends EpidemicRouter { // Menciptakan router pasif/hemat memori berbasis Epidemic.

    public LazyRouter(Settings s) { // Konstruktor dasar untuk pemuatan awal dari file pengaturan.
        super(s); // Menyerahkan manajemen setting dasar kepada kelas Epidemic.
    } // Penutup blok konstruktor.

    protected LazyRouter(LazyRouter r) { // Konstruktor khusus untuk proses duplikasi node di lapangan.
        super(r); // Memastikan sifat-sifat khusus tersalin ke node kloningan.
    } // Penutup blok konstruktor salin.

    @Override // Menimpa instruksi asli miliki kelas induk untuk proses replikasi.
    public LazyRouter replicate() { // Pabrik pencipta objek otak router baru secara otomatis.
        return new LazyRouter(this); // Menghasilkan instansi baru LazyRouter untuk node peserta simulasi.
    } // Penutup blok metode replika.

    @Override // Menimpa instruksi filter penerimaan pesan di pintu gerbang memori.
    protected int checkReceiving(Message m, DTNHost from) { // Menyeleksi apakah memori masih sanggup menelan pesan baru.
        // EDGE CASE KENDALI MEMORI:
        // Cek jika kegemukan memori saat ini (occupancy) melebihi 40 Persen (40.0)
        double occupancy = 100.0 * (1.0 - (double)getFreeBufferSize() / getBufferSize()); // Menghitung rasio pemakaian buffer node dalam persentase.
        if (occupancy > 40.0) { // Jika pemakaian memori sudah di ambang batas 40 persen.
            return MessageRouter.DENIED_NO_SPACE; // Menolak pesan secara paksa karena ingin menghemat ruang memori.
        } // Penutup blok proteksi memori.
        
        return super.checkReceiving(m, from); // Menerima pesan jika tingkat pengisian memori masih di bawah ambang batas (aman).
    } // Penutup blok metode pengecekan kapasitas.
} // Penutup blok definisi kelas.
