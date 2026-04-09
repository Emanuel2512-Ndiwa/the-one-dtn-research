# The ONE Simulator - Custom Research Edition 🚀

*(Scroll down for Indonesian version / Gulir ke bawah untuk versi Bahasa Indonesia)*

## 🇬🇧 English Version

### What is this simulator?
The Opportunistic Network Environment (The ONE) is a simulation framework specifically designed for evaluating Delay/Disruption Tolerant Networking (DTN) routing and application protocols. It allows users to create scenarios based on different movement models and routing algorithms to see how messages traverse through opportunistically connected nodes.

### Technologies Used
- **Core Language:** Java (Object-Oriented Programming).
- **Architecture:** Interface-driven, Event-Based Simulation.
- **Reporting:** Custom `.txt` & `.csv` matrix generation.
- **Tools:** Bash/Batch scripts for headless batch testing.

### What You Should Learn Before Using
1. **Java Core & OOP:** Understanding Inheritance (`extends`), Polymorphism, and Method Overriding (especially modifying parent behaviors like `ActiveRouter`).
2. **Java Collections:** Knowing when to use `ArrayList`, `HashSet`, and `HashMap` due to strict memory constraints during packet simulations.
3. **Basic Network Concepts:** Bandwidth, Latency, Throughput, and TTL (Time-To-Live).

### Simulator Flow (How It Works)
1. **Initialization:** The system reads parameters from `settings.txt` (Nodes, Buffers, Radio Range, Routing Algorithm).
2. **Generation:** Events or external traces dictating message births and connection setups.
3. **Movement & Discovery:** Nodes walk around (or sit statically) and discover neighbors within Bluetooth/Radio range.
4. **Exchange/Routing:** The selected Java Routing class computes "who gets what message" and rejects unneeded messages (`DENIED_POLICY / DENIED_NO_SPACE`).
5. **Report Generation:** Simulation ends (`endTime` reached) and statistics (Delivery, Overhead, Latency) are written to `/reports`.

### How to Run
**1. Compile the code (Required after modifying Java classes):**
```bash
.\compile.bat
```
**2. Run Headless (Batch Mode - Recommended for large traces):**
```bash
.\one.bat -b 1 default_settings.txt
```
*(You can replace `default_settings.txt` with custom configurations like `uji_jurnal_hop.txt`)*

**3. Run with GUI:**
```bash
.\one.bat default_settings.txt
```

### What I am Doing Here
In this repository, I have customized the simulator for my research needs by introducing three main modifications:
1. Translating core concepts into High-Level logical explanations natively.
2. Injecting `External Traces` (Real-world datasets like CRAWDAD Haggle Infocom) via `ExternalEventsQueue` and `StationaryMovement`.
3. Creating two new experimental Academic Routing Protocols:
   - **`JournalHopRouter`**: Drops messages exceeding a specified Hop Count limit to lower Overhead.
   - **`JournalAgeRouter`**: Drops messages lingering in the network beyond a specific age to manage Buffer bloat.

---
---

## 🇮🇩 Bahasa Indonesia

### Apa itu Simulator ini?
The Opportunistic Network Environment (The ONE) adalah kerangka simulasi canggih yang dirancang murni untuk menguji algoritma jaringan di lingkungan *Delay Tolerant Network (DTN)*. Sederhananya, ini adalah simulator "Tukang Pos Tanpa Internet", di mana data dikirim estafet dari alat ke alat melalui koneksi jarak dekat (seperti Bluetooth) ketika orang saling berpapasan di jalan. 

### Teknologi yang Digunakan
- **Bahasa Inti:** Java (Pemrograman Berbasis Objek / OOP).
- **Arsitektur:** Simulasi Berbasis Event (Kejadian) dan pewarisan Interface.
- **Pelaporan Data:** *Engine* mandiri pencetak file metrik `.txt` / `.csv`.
- **Eksekutor:** Skrip penjalan Batch/Bash (`.bat` / `.sh`).

### Apa yang Harus Anda Pelajari Sebelumnya
1. **Dasar Java & Konsep OOP:** Paham apa itu Pewarisan/Inheritance, dan bagaimana cara kerja `Override` (sebab jika kita bikin logika baru, kita harus menimpa logika turunan dari perusahaan pembuat The ONE).
2. **Java Collections:** Harus bisa membedakan `ArrayList` (buat list biasa) dan `HashMap` atau `Set` (karena alur memori alat The ONE amat sangat terbatas dan rawan bocor).
3. **Konsep Dasar Jaringan:** Pengertian Delay, Bandwidth, TTL (Umur paket hidup), dan Beban Overhead di jalan.

### Alur Kerja (Logic Flow) Simulator
1. **Penyiapan:** Java membaca *file* rujukan dari `.txt` (Berapa jumlah orangnya, radiasi sinyal meternya, dan apa otak algoritma Routernya).
2. **Kelahiran Pesan:** Generator membangkitkan lalu-lintas data (Message Event) ke orang-orang yang ditunjuk.
3. **Pergerakan & Kontak:** Node bergerak (Atau menggunakan riwayat teks statis Eksternal Traces dosen), radio mendeteksi teman terdekat.
4. **Pertukaran & Algoritma:** Otak router berkerja (Misal `Epidemic` atau `JournalHopRouter` kita). Bertanya: *"Bro, saya butuh file itu, tapi apa muat memori saya?"*. Jika ditolak, ia memberi tanggapan `DENIED`.
5. **Mencetak Laporan:** Kalau simulasi tamat di `endTime`, komputer menuliskan sertifikat raport nilainya (Sukses, Drop, Latensi Rataan) ke folder `/reports`.

### Langkah-langkah Menjalankan (Terminal CLI)
**1. Satukan Kompilasi Java (Wajib jika baru saja ngoding/mengetik kelas baru):**
```bash
.\compile.bat
```
**2. Jalankan Mode Cepat/Buta (Tanpa Animasi UI - Cocok untuk tes beban juta-an data):**
```bash
.\one.bat -b 1 default_settings.txt
```
*(Ganti nama txt sesuai tes riset Anda, contoh `uji_jurnal_hop.txt`)*

**3. Jalankan Mode Cantik (Tampil Peta Animasi UI):**
```bash
.\one.bat default_settings.txt
```

### Apa yang Saya Lakukan di Repositori ini?
Di proyek ini, saya memodifikasi kode fundamental simulator dan merakit ekosistem riset yang layak diterbitkan dalam makalah jurnal, yaitu:
1. Menyusun dokumentasi rahasia (*Cheat Sheet*) dan bedah logika memori `bufferSize`.
2. Sukses menelan *External Traces* dari Universitas Top MIT / Haggle Cambridge (`ExternalEventsQueue`) tanpa *Crash*.
3. Mendesain 2 buah algoritma *Router* khusus buatan sendiri:
   - **`JournalHopRouter`**: Memotong laju pesan (Membunuh transfer) yang sudah melompat tangan ke tangan (Hop) terlalu jauh demi mencegah kemubaziran pengulangan paket.
   - **`JournalAgeRouter`**: Router berdarah dingin yang langsung mencekik (Drop/Denied) pesan yang sudah membusuk di alam simulasi lebih dari durasi detik kritis, menyelamatkan kemacetan alat tujuan.
