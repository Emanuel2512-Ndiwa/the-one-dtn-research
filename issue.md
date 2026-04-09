# Eksekusi Oprek Simulator: Studi Kasus "LazyRouter vs FreshRouter"

Dokumen Laporan Eksperimen ini adalah acuan resmi uji coba penerapan ilmu *Java Inheritance* (Pewarisan Kelas), *Memory Constraint Mapping*, dan analisis Dataset Nyata (Dataset *Haggle* Konferensi Infocom).

---

## 1. Tujuan Eksperimen & Apa yang Dibandingkan?
Pada eksperimen ini kita mengadu dua konsep filosofis pengiriman paket (Routing) yang bertolak belakang:
1.  **Kasus 1: `LazyRouter` (Si Malas namun Hemat Memori)**
    *   **Tujuan:** Menguji bagaimana bila sebuah *Router* diatur sangat pelit dan hanya mau menerima file JIKA dan HANYA JIKA memori miliknya (Buffer) masih kosong lebih dari 60%.
    *   **Hipotesis:** Pesan yang terkirim (Delivery) mungkin kecil, tapi *Overhead Ratio* (Beban penolakan trafik dan konsumsi energi) akan sangat membaik/kecil.
2.  **Kasus 2: `FreshRouter` (Si Agresif Pembenci Pesan Basi)**
    *   **Tujuan:** Menguji router yang rakus memori tapi tegas terhadap waktu. Ia menolak pesan yang sudah berkeliaran di jaringan (*age*) lebih dari 2.000 detik.
    *   **Hipotesis:** Berpeluang menurunkan penumpukan beban pesan usang (Zombie Packet) secara dramatis di dalam *Network Queue*.

**Yang Dibandingkan di `reports/` nantinya:** 
*   Persentil Pengiriman (*Delivery Probability*).
*   Seberapa banyak paket yang dicekik mati (*Dropped Messages*).
*   Seberapa jauh penghematan memori dari metode Cekik Umur (Fresh) vs Cekik Kapasitas Tas (Lazy).

---

## 2. Struktur Pembangunan Algoritma & Alur Logika

**A. Lokasi dan Pewarisan File (Inheritance Hierarchy)**
*   Lokasi Pemasangan Kode: `src/routing/LazyRouter.java` dan `src/routing/FreshRouter.java`.
*   *Parent Class*: Keduanya menurunkan (Extends) `EpidemicRouter` (Bukan langsung `ActiveRouter`), karena kita ingin mengadopsi cara *"Broadcast Menular"* milik Epidemic, kita cuma mau membatasi "Saringan Masuknya".

**B. Override Strategy (Menimpa Fungsi Inti)**
Kunci sukses kita ada di metode perlindungan `checkReceiving(Message m)`. Di The ONE, jika metode ini kita buat mereturn `DENIED_NO_SPACE`, maka The ONE akan membatalkan perintah *"Send Data"* ke mesin Bluetooth perangkat tersebut.

**C. Alur Eksekusi Logic (*Logic Flow*)**
1. Eksternal Event (`Haggle.txt`) memicu *Koneksi UP* antara Si B dan Si C.
2. Si C mengecek keranjangnya dan memanggil Si B: *"Tolong over paketmu!"*.
3. Si B menyiapkan paketnya, sistem Java memanggil `checkReceiving(paket_si_B)` di mesin milik Si C.
4. **Pada LazyRouter**, Java melihat kalkulator `this.getBufferOccupancy() > 40.0`. Kalau iya, Paket tertendang jatuh!
5. **Pada FreshRouter**, Java bertanya pada dewa waktu `SimClock.getTime() - umurLahir`. Kalau umurnya > 2000, paket diusir mundur!

---

## 3. Penjelasan Lengkap Sintaksis dan Inisiasi Angka (.TXT)

Di dalam file percobaan konfigurasi `.txt` (`uji_lazy.txt` dan `uji_fresh.txt`), berikut makna patokan inisiasi angka-angka yang dilegalkan:

| Sintaks/Angka Di Inisiasi | Value / Setelan | Alasan Logis & Konseptual |
| :--- | :--- | :--- |
| `Scenario.endTime` | `60000` detik | Kita memangkas pembacaan simulasi file Dosen (Haggle) sebatas 16 Jam saja (60.000 detik), agar Anda tidak usah pegal memelototi CLI menunggu komputer selesai menghitung. |
| `Events1.filePath` | `Haggle3-...txt` | File eksternal sebagai pijakan referensi *Connection* log (Pertemuan Mahasiswa di dunia nyata). |
| `Group.router` | `LazyRouter` / `FreshRouter` | Memanggil langsung kelas Java .class kompilasi yang barusan kita buat. |
| `Group.bufferSize`| `5M` | 5 Megabyte. Menggunakan Constraint batas wajar memori ponsel/IoT zaman 2000-an (Masa file Haggle diciptakan). |
| `Group.nrofHosts` | `50` | Batasan memori Array populasi 50 subjek. Menutupi total indeks ID Partisipan di file Haggle (ID Terbesar adalah 40). Mencegah Java IndexOutOfBoundsException. |
| `Events2.interval`| `50,150` | Simulasi ini membangkitkan lalu-lintas paket buatan tiap 50 - 150 detik antar partisipan, memicu interaksi memori secara alamiah. |
| `Optimization.cellSizeMult` | (Default Dihapus) | Dihapus karena kita memakai `StationaryMovement` dan *Connection Trace*. Node tak berpindah fisik, komputasi Cell Spasial matriks tak perlu dimuat RAM. |

---

## 4. Cara Menjalankan Eksekusi (Terminal CLI Run)
Prosesnya terdiri dari merakit ulang memori (`compile`) kemudian meluncurkan pesawatnya:

1. Ketik: `.\compile.bat` *(Bilah terminal akan diam beberapa saat menyuntik kelas Java LazyRouter dan FreshRouter Anda untuk dirubah menjadi .class).*
2. Ketik untuk tes LazyRouter: `.\one.bat -b 1 uji_lazy.txt`
3. Ketik untuk tes FreshRouter: `.\one.bat -b 1 uji_fresh.txt`
4. Segera periksa folder `c:\the-one\reports\` untuk membandingkan output `delivery_prob` kedua penganut filosofi tersebut!

---

## 5. Glosarium Penting (Cheat Vocabulary)

*   **Override:** Cara peretas (Kita) memanipulasi takdir/logika suatu kode bawaan aplikasi dengan cara menulis ulang fungsi berjudul sama di sub-kelas anak.
*   **StationaryMovement:** Gerakan "Mematung" / Dipaku. Mengkompensasi file dataset dosen berupa *Connection Trace* yang murni mendikte koneksi tanpa peduli jalan fisik.
*   **BufferOccupancy:** Persentase seberapa sesak dan penuh tas tas memori penyimpan pesan dari Si Alat (Titik / Benda).
*   **Drop Policy:** Hukum ketegasan arsitektur dalam membuang pesan di tengah jalan (bisa berpatokan Usia/TTL, Kapasitas % Buffer, atau FIFO/Antrean).
*   **Event-Driven / EventsQueue:** Paradigma dimana kode diam tertidur, baru meledak dan berjalan menyobek aliran logika HANYA JIKA "waktu X dari file Y" kesentuh!
