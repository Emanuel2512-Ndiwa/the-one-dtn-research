package routing; // [PENJELASAN SINTAKS] Menandakan bahwa kelas ini diletakkan di dalam folder modul 'routing'.

import core.Settings; // [PENJELASAN SINTAKS] Modul impor ini wajib agar kode bisa menyedot nilai variabel dari file Notepad .txt.
import core.Message;  // [PENJELASAN SINTAKS] Mengimpor spesifikasi objek 'Message' (File data yang dibawa partisipan).

/**
 * [PENJELASAN LOGIKA JURNAL]
 * Referensi Jurnal: "Hop-Count Bounded Epidemic Routing in Delay Tolerant Networks".
 * Konsep: Ketimbang pesan didaur ulang tanpa akhir (Epidemic Bawaan) hingga memenuhi jaringan,
 * kita memblokir pesan yang "Lompatannya" (Hops) sudah sangat jauh (Misal sudah berpindah tangan dari A ke B lalu ke C).
 * Semakin banyak hop, rasio Overhead akan meledak!
 */
public class JournalHopRouter extends EpidemicRouter {

    // [PENJELASAN SINTAKS] Constructor Dasar. Metode pertama yang meledak/jalan ketika nama Router di-load dari TXT.
    public JournalHopRouter(Settings s) {
        super(s); // [PENJELASAN SINTAKS] Menitipkan inisial setting ("super" artinya fungsi Induk) kepada Epidemic.
    }

    // [PENJELASAN SINTAKS] Memori Kloning. Manusia di simulator itu banyak. Tiap 1 manusia butuh 1 Router otaknya masing2.
    protected JournalHopRouter(JournalHopRouter r) {
        super(r);
    }

    // [PENJELASAN SINTAKS] Pattern "Factory Method" milik Java. Menghasilkan objek otak router tiruan baru secara massal.
    @Override
    public MessageRouter createNewRouter() {
        return new JournalHopRouter(this); 
    }

    // [PENJELASAN DEKONSTRUKSI ALGORITMA: PINTU GERBANG]
    // Fungsi ini adalah titik masuk. Jika fungsinya me-return DENIED, Data Bluetooth gagal menyambung.
    @Override
    protected int checkReceiving(Message m) {
        // [LOGIC FLOW] Java membaca variabel internal paket pesan bernama "Hop Count" (Total hitungan pindah tangan).
        if (m.getHopCount() >= 2) {
            // [CONSTRAINT MAPPING] Jika jejak transitnya sudah lewat 2 Perantara tangan, matikan/tolak pesan!
            // Harapannya: Jaringan bersih, lebih efisien beban RAM simulator, namun kelemahannya rute pengiriman bisa melambat.
            return MessageRouter.DENIED_POLICY; 
        }
        
        // [PENJELASAN SINTAKS] Bila aman dari kondisi cekalan di atas, setujui secara normal lewat aturan turun-temurun induk.
        return super.checkReceiving(m);
    }
}
