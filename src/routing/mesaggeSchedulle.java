package routing; // Mendeklarasikan bahwa kelas ini adalah bagian dari keluarga modul routing.

import java.util.Collection; // Mengimpor alat pengumpul data (List/Collection) untuk memproses daftar pesan di buffer.
import core.Message; // Mengimpor entitas Pesan (paket data dalam simulasi).
import core.Settings; // Mengimpor modul untuk pembacaan konfigurasi dari file teks.

/**
 * mofo (Most Forwarded First) implementation.
 * Strategi pengosongan buffer yang menghapus pesan yang sudah paling banyak
 * diteruskan (memiliki hop count tertinggi) terlebih dahulu.
 */
public class mesaggeSchedulle extends EpidemicRouter { // Membuat kelas MOFO yang memperluas fungsionalitas Epidemic standar.

    public mesaggeSchedulle(Settings s) { // Konstruktor yang dijalankan ketika router pertama kali didaftarkan di TXT.
        super(s); // Meneruskan inisialisasi pengaturan dasar ke EpidemicRouter.
    } // Penutup blok konstruktor.

    protected mesaggeSchedulle(mesaggeSchedulle r) { // Konstruktor salin untuk menduplikasi logika ini ke ratusan node lain.
        super(r); // Memastikan state dasar dari router r tersalin dengan benar.
    } // Penutup blok konstruktor salin.

    @Override // Instruksi untuk mengganti metode asli ciptaan induk.
    public mesaggeSchedulle replicate() { // Alat replikasi otomatis untuk menyebar otak MOFO ke seluruh partisipan grup.
        return new mesaggeSchedulle(this); // Mengembalikan instansi baru mesaggeSchedulle (Vital agar logika Anda tidak tertukar).
    } // Penutup blok metode replikasi.

    /**
     * Menentukan pesan mana yang harus dihapus untuk memberikan ruang bagi pesan
     * baru.
     * Menggunakan logika MOFO (Most Forwarded First).
     */
    @Override // Instruksi untuk mengganti kebijakan "siapa yang dibuang" (Drop Policy).
    protected Message getNextMessageToRemove(boolean excludeMsgBeingSent) { // Fungsi pencari korban untuk dihapus dari buffer.
        Collection<Message> messages = this.getMessageCollection(); // Mengambil seluruh koleksi pesan yang saat ini mendekam di buffer node.
        Message mostForwarded = null; // Inisialisasi variabel penampung calon "korban" (pesan tercapai hop tertinggi).
        int maxHops = -1; // Variabel pembanding untuk mencari nilai hop count terbesar.

        for (Message m : messages) { // Melakukan scanning atau iterasi satu per satu ke seluruh pesan di buffer.
            if (excludeMsgBeingSent && isSending(m.getId())) { // Syarat keamanan: Jangan membuang pesan yang sedang dalam proses transfer.
                continue; // Melewati pesan ini dan lanjut mengecek pesan berikutnya di dalam list.
            } // Penutup blok pengamanan transmisi.

            int hops = m.getHopCount(); // Mengambil data "berapa kali pesan ini sudah berpindah tangan" (Hop Count).

            if (mostForwarded == null || hops > maxHops) { // Logika inti MOFO: Cari pesan yang nilai hop-nya lebih besar dari rekor sebelumnya.
                mostForwarded = m; // Menandai pesan m sebagai "korban" baru karena memiliki hop count lebih tinggi.
                maxHops = hops; // Memperbarui rekor hop count tertinggi untuk pembandingan berikutnya.
            } else if (hops == maxHops) { // Jika ditemukan dua pesan dengan jumlah hop yang sama persis (Seimbang).
                if (m.getReceiveTime() < mostForwarded.getReceiveTime()) { // Tambahan kebijakan FIFO: Singkirkan yang lebih lama mengendap di buffer.
                    mostForwarded = m; // Menetapkan m sebagai korban karena alasan senioritas di dalam buffer.
                } // Penutup blok kebijakan tambahan FIFO.
            } // Penutup blok logika pencarian hop tertinggi.
        } // Penutup blok perulangan scanning pesan.

        return mostForwarded; // Mengirimkan pesan "korban" terpilih ke sistem untuk segera dihapus secara permanen.
    } // Penutup blok metode pemilihan korban buffer.

} // Penutup blok definisi seluruh kelas MOFO.
