package routing; // [PENJELASAN SINTAKS] Deklarasi keberadaan rumah bagi Java Kelas ini (ada di sub folder 'routing').

import core.Settings; // [PENJELASAN SINTAKS] Kewajiban mutlak memproses berkas argumen TXT.
import core.Message;  // [PENJELASAN SINTAKS] Mengamati entitas struktur si anak paket (Pesan).
import core.SimClock; // [PENJELASAN SINTAKS] Pemanggil waktu absolut internal The ONE (Detik dunia Simulasi).

/**
 * [PENJELASAN LOGIKA JURNAL]
 * Referensi Jurnal: "Time-Aware Resource Management Routing for DTN".
 * Konsep: Efisiensi memori tingkat tinggi. Pesan yang usianya mengendap terlalu lama (usang) 
 * punya tendensi merugikan antrean bagi file baru yang mungkin lebih gawat (Basi di jalan).
 * Algoritma ini menolak ketersediannya di Buffer jika usianya melebihi limit.
 */
public class JournalAgeRouter extends EpidemicRouter {

    // [PENJELASAN SINTAKS] Blok inisiasi utama awal saat program di panggil (Terminal "run").
    public JournalAgeRouter(Settings s) {
        super(s); 
    }

    // [PENJELASAN SINTAKS] Blok penyalinan kepribadian logik ke setiap Node partisipan (Copy Constructor).
    protected JournalAgeRouter(JournalAgeRouter r) {
        super(r);
    }

    // [PENJELASAN SINTAKS] Mesin Pencipta Kloningan / Perwujudan di jalan raya jaringan.
    @Override
    public MessageRouter createNewRouter() {
        return new JournalAgeRouter(this);
    }

    // [PENJELASAN DEKONSTRUKSI ALGORITMA: PINTU GERBANG]
    @Override
    protected int checkReceiving(Message m) {
        // [LOGIC FLOW] Menghitung Umur dalam Detik: Kurangi waktu jam raksasa sekarang (getTime) 
        // dengan umur waktu lahir si paket (getCreationTime). Angka akan berbentuk desimal 'Double'.
        double ageInSeconds = SimClock.getTime() - m.getCreationTime(); 
        
        // [CONSTRAINT MAPPING] Menilang paket. Jika umurnya sudah lewat dr 1000 detik di alam jalanan (Basi/Terpental lama)...
        if (ageInSeconds > 1000.0) {
            // [PENJELASAN SINTAKS] Lakukan 'Return' Penolakan! `DENIED_OLD` adalah kode konvensi Java sistem membuang pesan usang.
            return MessageRouter.DENIED_OLD; 
        }

        // [PENJELASAN SINTAKS] Mematuhi sistem hukum birokrasi standar milik Ayahnya (Epidemic) bila di bawah 1000 detik.
        return super.checkReceiving(m);
    }
}
