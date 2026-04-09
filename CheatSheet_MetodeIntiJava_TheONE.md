# Cheat Sheet: Pemetaan Kode Inti Java di Simulator The ONE
*(Panduan Membaca Kelas & Fungsi Utama Tanpa Harus Membaca Semua Baris)*

Karena mengisi ribuan blok baris kode dari puluhan file Java di direktori `src/` itu akan merusak keaslian pembaruan versi jika kelak ada file *library* baru, saya rangkumkan **PETA NAVIGASI (High-Level Commentary)** untuk struktur *Source Code* pentingnya.

Jadikan Markdown ini kompas Anda setiap kali membuka layar koding `Eclipse` / `VSCode`:

---

## 1. Jantung Mesin: `core/UpdateListener` dan `core/SimClock`
Di dalam Java, *waktu* tidak berjalan sendirinya, dia dikontrol secara manual lewat obyek angka.
*   **`SimClock.getTime()`** -> Mengambil detik waktu simulasi terkini. Kalau ada rumus *TTL (Masa Kedaluwarsa)* suatu pesan, kode ini yg dibandingkan.
*   **`UpdateListener.java`** -> Merupakan *Interface*. Jika Anda merancang modul laporan yg ingin mendata pergerakan setiap desahan nafas detiknya, kelas laporan Anda wajib melakukan *implements* ke kelas ini dan menimpa fungsi:
    > `public void updated(List<DTNHost> hosts)` -> *(Fungsi ini dipanggil sistem setiap The ONE berdetak. Tempat menaruh sensor penyadap Anda).*

## 2. Kelas Komunikasi Mutlak: `core/Message.java`
Semua blok transmisi yang lalu-lalang diubah bukan menjadi deretan byte mentah, melainkan dibungkus menjadi Objek `Message`. Ini metode wajid diketahuinya:
*   **`message.getId()`** -> Membaca label nomor rahasia pesan (Berguna agar router sadar jangan nerima pesan duplikat/yang sama dua kali via pengecekan `HashSet`).
*   **`message.getTo() / message.getFrom()`** -> Mengetahui Node titik awal yang meminta / Node sasaran (Tujuan).
*   **`message.getSize()`** -> (Penting) Mengetahui besaran file muatan untuk menguji apakah memori penampungan si mobil / halte radio tersebut muat.

## 3. Dinamo Routing (Sangat Sering Dioprek): `routing/ActiveRouter.java`
Sebagai kelas *Abstract* tempat berdirinya berbagai logika Routing (Epidemic, Prophet, dsb). Jika Anda buat algoritma routing baru, Anda ekstrak dari sini.
*   **`public void update()`** -> Metode Utama! Dipanggil rutin oleh setiap unit individu. Di sinilah logika *"Hei sistem, coba cek di sekitar saya apakah ada orang! Kalau ada, tukarkan paket datanya denganku sekarang!"*
*   **`protected int checkReceiving(Message m)`** -> Fungsi benteng. Mengecek apakah kita mengizinkan pesan baru tersebut masuk ke saku memori (*buffer*). Biasanya menolak otomatis jika TTL habis atu saku memori (*BufferSize*) sudah meluap kiamat.
*   **`public void transferDone(Connection con)`** -> Fungsi aksi pelatup (*trigger*). Apa yang harus dilakukan sebuah mobil saat proses perpindahan data Bluetooth mereka putus / telah kelar. (Mencoret pesan lama dll).
*   **`protected void dropExpiredMessages()`** -> Fungsi pembersih sampah otomatis di setiap awal waktu jalan. Meminta sistem Java membuang kelas sampah koneksi dari blok antrean memori Queue.

## 4. Kendali Fisik Titik Komputer: `core/DTNHost.java`
Anda bisa menganggap ini adalah wujud avatar perangkat fisik atau Manusia yg pegang HP-nya. Tiap perangkat radio, rute letak *MapMovement*, dan saku memori diikat ke obyek satu ini.
*   **`host.getBufferOccupancy()`** -> Mengecek utilitas % muatan isi memori saat ini.
*   **`host.getLocation()`** -> Titik GPS terkini ia berpijak saat fungsi ini dipanggil algoritma log `Movement`.
*   **`host.getRoutingInfo()`** -> Meminta data rekapan laporan kondisi dalam perangkat ini untuk dimuntahkan ke laporan luar GUI (log sebelah kanan aplikasi).

## 5. Generator Peta Geografi Jalanan: `movement/MapBasedMovement.java`
Penopang realistik The ONE (Berbasis jalan nyata).
*   **`public Path getPath()`** -> Fungsi ini menanyakan kepada algoritma Dijkstra *"Tolong hitungkan jalan terpendek berliku dari koordinat ini ke destinasi ujung yang melewati file format WKT jalan raya"*.
*   **`protected Coord selectRandomOkNode()`** -> Ketika mobil sampai ke tujuannya, dia diam sebentar (*waitTime*), lalu fungsi ini mengacak sasaran destinasi jalan node wkt berikutnya secara mandiri.

---

### 💡 Saran Praktik untuk Anda:
Jika Anda melihat sintaks aneh atau metode asing saat membaca file apa pun seputar *Routing* dan *Movement* ke depannya, segera lihat apakah ia berada di barisan 5 elemen pusaka di atas. Kebanyakan logika baru (termasuk algoritma penelitian yang direkayasa pihak ke-3 macam paper riset IT) hanyalah pelesetan modifikasi dari ke-5 struktur tulang punggung ini!
