package routing; // Mendeklarasikan folder/paket routing sebagai lokasi file ini.

import core.DTNHost; // Mengimpor pustaka DTNHost sebagai representasi fisik node (manusia/kendaraan).
import core.Message; // Mengimpor pustaka Message untuk menangani objek data atau pesan.
import core.Settings; // Mengimpor pustaka Settings untuk membaca variabel konfigurasi dari file TXT.
import core.SimClock; // Mengimpor pustaka SimClock untuk mengakses jam waktu simulasi.

/**
 * Referensi Jurnal: "Time-Aware Resource Management Routing for DTN".
 * Konsep: Efisiensi memori tingkat tinggi. Pesan yang usianya mengendap terlalu lama (usang)
 * punya tendensi merugikan antrean bagi file baru yang mungkin lebih gawat (Basi di jalan).
 * Algoritma ini menolak ketersediannya di Buffer jika usianya melebihi limit.
 */
public class JournalAgeRouter extends EpidemicRouter { // Membuat kelas baru berbasiskan logika Epidemic.

    public JournalAgeRouter(Settings s) { // Blok inisialisasi awal saat simulator mulai berjalan.
        super(s); // Menjalankan prosedur pengaturan dari induk kelas Epidemic.
    } // Penutup blok konstruktor awal.

    protected JournalAgeRouter(JournalAgeRouter r) { // Blok pembuatan salinan otak router untuk node baru di grup yang sama.
        super(r); // Menyalin semua pengaturan dasar dari objek referensi r.
    } // Penutup blok konstruktor salin.

    @Override // Menandakan bahwa kita mendefinisikan ulang cara replikasi node.
    public JournalAgeRouter replicate() { // Mesin penghasil kloning node di lapangan simulasi.
        return new JournalAgeRouter(this); // Menciptakan dan mengembalikan objek JournalAgeRouter baru.
    } // Penutup blok metode replikasi.

    @Override // Menandakan pendefinisian ulang gerbang pemeriksaan pesan masuk.
    protected int checkReceiving(Message m, DTNHost from) { // Fungsi pemutus apakah transmisi dimulai atau ditolak.
        double ageInSeconds = SimClock.getTime() - m.getCreationTime(); // Variabel penampung hasil kalkulasi umur pesan.

        if (ageInSeconds > 1000.0) { // Logika deteksi: Jika umur pesan sudah basi (di atas 1000 detik simulasi).
            return MessageRouter.DENIED_OLD; // Memberikan sinyal penolakan karena pesan dianggap usang/basi.
        } // Penutup blok percabangan deteksi umur.

        return super.checkReceiving(m, from); // Memberikan lampu hijau jika pesan masih segar (dibawah 1000 detik).
    } // Penutup blok metode pengecekan pesan.
} // Penutup blok definisi kelas.
