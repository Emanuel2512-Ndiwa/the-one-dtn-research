package routing; // Menentukan alamat paket untuk penyimpanan kelas ini di lingkup memori.

import core.DTNHost; // Mengimpor entitas Host (Node pengangkut pesan).
import core.Message; // Mengimpor entitas Pesan (Data yang dipindahkan).
import core.Settings; // Mengimpor pembaca konfigurasi dari file luar.

/**
 * Referensi Jurnal: "Hop-Count Bounded Epidemic Routing in Delay Tolerant Networks".
 * Konsep: Ketimbang pesan didaur ulang tanpa akhir (Epidemic Bawaan) hingga memenuhi jaringan,
 * kita memblokir pesan yang "Lompatannya" (Hops) sudah sangat jauh.
 * Semakin banyak hop, rasio Overhead akan meledak!
 */
public class JournalHopRouter extends EpidemicRouter { // Membentuk kelas router dengan batasan lompatan berbasis Epidemic.

    public JournalHopRouter(Settings s) { // Konstruktor untuk inisialisasi awal saat simulasi dimulai.
        super(s); // Meneruskan pengaturan parameter ke kelas induk (Epidemic).
    } // Penutup blok konstruktor.

    protected JournalHopRouter(JournalHopRouter r) { // Konstruktor internal untuk menyalin sifat node ke node lain.
        super(r); // Memastikan sifat dasar tersalin dengan sempurna dari induk.
    } // Penutup blok konstruktor salin.

    @Override // Instruksi untuk mengganti metode asli milik induk.
    public JournalHopRouter replicate() { // Alat duplikasi otomatis node agar memiliki otak yang sama.
        return new JournalHopRouter(this); // Menghasilkan salinan objek otak router yang identik.
    } // Penutup blok metode replikasi.

    @Override // Instruksi untuk mengganti filter penerimaan pesan bawaan.
    protected int checkReceiving(Message m, DTNHost from) { // Filter utama untuk memutuskan apakah pesan layak diterima.
        if (m.getHopCount() >= 2) { // Kondisi cekatan: Jika pesan telah berpindah tangan sebanyak 2 kali atau lebih.
            return MessageRouter.DENIED_POLICY; // Menolak pesan secara tegas demi menjaga efisiensi kebijakan jaringan.
        } // Penutup blok deteksi hop.
        
        return super.checkReceiving(m, from); // Menyetujui pesan masuk jika jumlah lompatannya masih kecil (kurang dari 2).
    } // Penutup blok metode deteksi hop.
} // Penutup blok kelas.
