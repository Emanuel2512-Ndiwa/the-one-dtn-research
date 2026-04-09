# Buku Log Jurnal Eksperimen: Perbandingan 3 Algoritma Routing Berbasis "External Traces"

Dokumen ini disusun sebagai wujud dekonstruksi dari referensi riset akademik untuk mencari tahu *"Algoritma mana yang punya persentase banyak terkirim? Mana yang tercepat/latensi terendah? Mana yang paling irit memori?"*. 

Dalam eksperimen ini, dataset pertemuan empiris relawan konferensi (`Haggle3-Infocom5.txt`) kita adu menggunakan Tiga Metode Router yang filosofinya bersumber pada literatur jurnal akademis *Delay Tolerant Network* (DTN).

---

## 1. Tahap Persiapan Lingkungan (Pre-Simulation Setup)

**A. Pemetaan Entitas (Entity Mapping)**
*   **Sumber Bencana (Sources) & Target Sasaran (Destinations)**: Dipandu oleh mesin gaib bernama `MessageEventGenerator` yang merekayasa pengiriman pesan seberat *500 byte - 1 KiloByte* secara acak `(50.0 detik s/d 150.0 detik)` kepada penduduk perangkat Bluetooth bernomor punggung ID `0` sampai `40`.
*   **Alur Alam Semesta Pertemuan**: Menggunakan mesin penggerak statis (`StationaryMovement`) yang digabungkan `ExternalEventsQueue` yang "membacakan" waktu pasti kapan perangkat berdekatan dan kapan terputus koneksinya berdasar *Traces* asli.

**B. Logika Alur Transmisi (Logic Flow)**
Ketika sinyal `UP` terjadi (Node B bertemu Node C di file Haggle), Node B akan mengirimkan daftar riwayat *SummaryVector* (tabel inventaris) ke Node C. Node C mencocokkan. "Wah saya butuh paket B yang no M2 itu!". Namun saat mau masuk ke Node C, paket tersebut ditahan oleh **Saringan Penjaga Pintu (Method `checkReceiving`)** yang memiliki regulasi hukum yang berbeda tiap metodenya.

**C. Pemetaan Kekangan Hukum Eksternal (Constraint Mapping)**
Setiap Host (Node) diborgol dengan kekangan memori `bufferSize = 5 Megabyte`, radius radar penangkap *Bluetooth* `10 Meter`, serta populasi total yang disebat ke angka kewajiban minimal `50 Entitas (Hosts)`.

---

## 2. Struktur Pembangunan Hierarki Logika Jurnal

Ketiga arsitektur otak/router yang kita ukur kali ini mewakili 3 jurnal riset spesifik:

### ALGORITMA I: `EpidemicRouter` (Bawaan The ONE / Jurnal: "Epidemic Routing for DTN")
*   **Metode Rakus (Badai Jaringan):** Tidak ada sekat pintu, asal memori `5 M` tidak penuh, setiap alat dengan bangga menyerahkan ribuan duplikat foto asalkan temannya tidak memilikinya. Menghabiskan *Bandwidth* (Pita Lebar) tapi dipercaya membuat *Delivery* besar.

### ALGORITMA II: `JournalHopRouter` (Buatan/ Jurnal: "Hop-Count Bounded Protocol")
*   **Logika Kodingan (Edge Case `m.getHopCount() >= 2`):** Kita melakukan Override fungsi pencegatan memori `checkReceiving`. Semakin banyak jejak perpindahan (Hop), algoritma menganggap paket ini "melenceng dan rawan memadati urat nadi jaringan". Batas suci hanya 2 Perantara tangan (Hop = 2)! Jika lebih, paket diblokir kode hukum mutlak Java: `return MessageRouter.DENIED_POLICY;`.

### ALGORITMA III: `JournalAgeRouter` (Buatan/ Jurnal: "Time/Age-Aware Buffer Protocol")
*   **Logika Kodingan (Umur Renta Koma Titik `SimClock.getTime() > 1000.0`):** Pengujian efisiensi ketergantungan jam server waktu (*Age in Seconds*). Algoritma kejam ini berpendapat: *Paket yang tidak sampai ke tujuan setelah berkeliling 1000 detik di jalan, bagai koran basi! Hancurkan!*. Sintaks me-return penjatuhan gawang mati: `return MessageRouter.DENIED_OLD;`.

---

## 3. Eksekusi Implementasi (Cara Kerja Anda Sebagai Penganalisa)

Kita punya The ONE yang murni (Default) dan dua file TXT Setelan peretasan (Setting): `uji_jurnal_hop.txt` dan `uji_jurnal_age.txt`.

**Metrik Bukti (Result Metrics) Apa Yang Akan Dibandingkan (Output `reports/MessageStatsReport.txt`)?**
1.  **delivery_prob (Persentase Terkirim)**: Menjawab algoritma mana yang paling ampuh menyeberangkan "Koran"/paket fiktif sampai ke tangan tujuan akhir. *(Semakin mendekati angka 1.0, artinya mendekati nilai 100% Sempurna).*
2.  **overhead_ratio (Nisbah Beban Kebocoran)**: Berapa besaran rasio kemubaziran pengirimannya? (Menimbang efisiensi algoritma. Menjawab: *"Apakah kita ngirim duplikat pesannya boros amat?"*)
3.  **latency_avg (Rataan Lama Waktu Antar - Latensi)**: Menguji kecepatan sampai yang sesungguhnya! Menjawab: *"Mana sih yang paling Gesit nge-Drop surat ke tangan bosnya?"*
4.  **dropped (Volume Keranjang Sampah)**: Jumlah kengerian paket tertolak yang mencerminkan pemborosan baterei.

**Tugas Anda Selanjutnya Menguji Kehebatan 3 Jurnal Ini Secara Riil:**
Buka terminal OS Anda, lalu ketikan instruksi merakit alat ini urutan demi urutan:
`.\compile.bat` 
*(Membentuk/Menganyam dua kode Java Anda ke otak Simulasi)*
`.\one.bat -b 1 default_settings.txt` (Hasilkan Laporan Ke-1 / Epidemic)
`.\one.bat -b 1 uji_jurnal_hop.txt` (Hasilkan Laporan Ke-2 / Hop-Limit)
`.\one.bat -b 1 uji_jurnal_age.txt` (Hasilkan Laporan Ke-3 / Age-Limit)

*Ingat: Jangan takut memundurkan atau memajukan nilai pembatasan angkanya layaknya Ilmuwan sejati* (Bisa Anda pereteli angkanya di Kode Javanya -> Save -> Compile ulang!)

---

## 4. Kamus Jurnal / Glosarium Fundamental Riset
*   **External Traces**: Cerminan tabrakan logikal rekaman GPS dari manusia yang didapatkan secara survei ilmiah lapangan lalu ditranskripsikan ke *string text*.
*   **Delivery Predictability**: Konsep meraba probabilitas tingkat keberhasilan seorang tukang pesan *(Router)* yang biasanya divalidasi dengan jejak frekuensi rekam tabrakan *(History of Encounters)*.
*   **SimClock**: Jarum Jam Raksasa detak siklus hidup yang dijalankan virtual oleh arsitektur memori program Komputer (JVM / Java), bedakan dengan hitungan jam nyata di kamar Anda.
*   **Overhead Ratio**: Kalkulasi perhitungan matematis rumusnya adalah *(PaketTerkirimDimasyarakat - PaketSukses)* dibagi *(PaketSukses)*. Kalau di perbankan mirip dengan bunga pinjaman hutang operasional Bank.
*   **Latency**: Celah durasi kesenjangan rentang waktu yang direkam di dalam fungsi `m.getCreationTime()` dan fungsi ditangkapnya paket (*Delivered time*).
