# Peta Panduan Belajar: Pra-Ngoprek The ONE Simulator

Dokumen ini adalah rincian materi mandiri berserta referensinya yang wajib dikuasai berurutan, agar transisi Anda dari "Hanya tahu Java Basic & ArrayList" menjadi mampu memodifikasi dan mengembangkan simulator The ONE lancar tanpa kebingungan.

## Peta Pemikiran Materi (Mind Map)

```mermaid
mindmap
  root((Persiapan<br/>The ONE))
    Java Collections Framework
      Map / HashMap
      Queue / PriorityQueue
      Set / HashSet
    OOP Lanjutan
      Interface
      Abstract Class
      Polymorphism (Override)
    Java I/O (Input & Output)
      Input (Baca Konfigurasi)
      Output (Cetak Report)
      BufferedReader & PrintWriter
    Teori Jaringan & Graf
      Dasar Graf (Node & Edge)
      Pencarian Rute (Dijkstra)
```

---

## 1. Java Collections Framework (Struktur Data Lanjutan)
Penyimpanan *data memory* sangat krusial dalam simulator memori terbatas seperti peniru radio/jaringan. Anda harus lepas dari "semua bentuk kumpulan memori adalah `ArrayList`".

### a. `java.util.Map` dan `java.util.HashMap`
*   **Konsep:** Struktur penyimpanan Kunci-Nilai (*Key-Value Pair*). Ibarat kamus: Kunci (Kata), Nilai (Arti/Maknanya).
*   **Penggunaan di The ONE:** Digunakan perangkat radio untuk mendata tabel daftar *node* lain (ID Tetangga, Info Tetangga).
*   **Referensi Javadoc:** [Interface Map](https://docs.oracle.com/javase/8/docs/api/java/util/Map.html) dan [Class HashMap](https://docs.oracle.com/javase/8/docs/api/java/util/HashMap.html).
*   **Fokus belajar:** Cara `put(key, value)`, `get(key)`, dan cara iterasi dengan metode `Map.Entry` (karena *Map* tidak bisa langsung di-loop dengan indeks `for-i`).

### b. `java.util.Queue` dan `java.util.PriorityQueue`
*   **Konsep:** Implementasi bentuk "Antrean". Elemen tambahan ditaruh di antrean ujung, elemen diambil dari antrean terdepan (konsep FIFO: *First In First Out*).
*   **Penggunaan di The ONE:** Setiap *router* pasti memiliki *Buffer* antrean pesan. Jika pengontrol memori pergerakan pesan penuh karena belum diproses penggunanya, struktur *Queue* mengatasi masalah antrian urutan kirim / tunda transmisi ini. Sedangkan `PriorityQueue` digunakan ketika ada skenario lalu lintas pesan mendesak (contoh: paket pergerakan jalur diutamakan di depan pesan lainnya).
*   **Referensi Javadoc:** [Interface Queue](https://docs.oracle.com/javase/8/docs/api/java/util/Queue.html) dan [Class PriorityQueue](https://docs.oracle.com/javase/8/docs/api/java/util/PriorityQueue.html).
*   **Fokus belajar:** Cara melakukan `add()`, `offer()`, mencabut kepala antrean dengan `poll()`, lalu memahami cara antrean prioritas membaca *Comparable/Comparator* objek pesan.

### c. `java.util.Set` dan `java.util.HashSet`
*   **Konsep:** *Collection* yang sifat utamanya yaitu "Satu Himpunan Data Tidak Boleh Berisi Data Kembar/Duplikat sama sekali". 
*   **Penggunaan di The ONE:** Menjamin keunikan rekaman *Network Event*, memvalidasi ID pesan agar *router* tidak usah memproses dua ID data *History* yang persis (Mencegah *Routing Loops*).
*   **Referensi Javadoc:** [Interface Set](https://docs.oracle.com/javase/8/docs/api/java/util/Set.html).
*   **Fokus belajar:** Mekanisme Set mendeteksi *duplicate object* menggunakan sistem `hashCode()` dan `equals()`.

---

## 2. OOP Lanjutan (Pemrograman Berbasis Bukti Kontrak)
Simulator seperti ini mempraktikkan perancangan *Design Pattern* bernama *Strategy Pattern*. Ini melibatkan sifat **Polymorphism**. 

### a. `Interface`
*   **Konsep:** Ini adalah bukti kontrak sebuah perilaku. Contoh `RoutingInterface`: jika Anda ingin kode sistem dianggap sebagai "Mesin Router", ia harus memuat minimal *method* `sendMessage()` dan `receiveMessage()`. Interface hanya berupa janji-janji kosong (*method* tanpa isi/ *body*).
*   **Penggunaan**: Modul-modul *report* memuat *Interface* *UpdateListener* yang harus patuh memiliki metode blok pengamatan langkah yang memacu berjalannya fungsi perekaman report baru tiap detik tertentu simulasi berjalan (*Event-Listener*).
*   **Referensi:** Seri *Oracle Java Tutorials*: ["What Is an Interface?"](https://docs.oracle.com/javase/tutorial/java/concepts/interface.html).

### b. `Abstract Class`
*   **Konsep:** Kombinasi antara perilaku kontrak Interface namun dengan kode turunan separuh jadi siap pakai. Tidak bisa di inisiasi *(instantiated)* menggunakan `new Class()`.
*   **Penggunaan**: `ActiveRouter`. Kode untuk membuang paket jaringan lama (menjatuhkan data limit TTL) adalah sama di semua logikal router jenis apa pun. Daripada kita ulangi mengetik di berbagai kelas router, fitur umum dibuat ke implementasi blok fungsional pewarisan *Abstract*. Nanti kelas turunan `SprayAndWaitRouter` sisa mengambil faedah turunan itu dan fokus *Override* blok spesifik alur spray-nya saja.

---

## 3. Java I/O (Membaca/Menulis Berkas Aliran Data Streams)
Sebuah simulator bekerja mengunyah raw teks parameter eksternal, bukan input ketik *scanner nextInt()* manusia.

### a. `java.io` Package
*   **Konsep:** Cara sistem JVM mengakses Hardisk OS lokal, mengambil *Input* data dari dokumen `.TXT` ke variabel Java, atau sebaliknya menulis *Output* dari memori log internal diekspor menjadikan satu rekapan `.CSV/.TXT`.
*   **Penggunaan di The ONE:** The ONE mengekstrak *Setting files* membaca variabel per parameter lalu memasukkan instruksi peta `.WKT` memakai alur `Reader`. Lalu *MessageStatsReport* menumpahkan matriks rekaman jalurnya memakai *Stream Writer*.
*   **Referensi Javadoc:** Pakuet dokumentasi [java.io](https://docs.oracle.com/javase/8/docs/api/java/io/package-summary.html).
*   **Fokus belajar:** Pahami kelas `BufferedReader` mengimitasi baris teks `.readLine()` karena lebih irit memori (*buffer*), kemudian gunakan fitur pendaratan file `PrintWriter` dipadupadankan `FileWriter` (*append mode*). Dan terutama selalu praktikan Error Handling blok `Try-Catch-Finally` untuk operasi *Close() resource stream file*. 

---

## 4. Teori Komputasi Jaringan & Dasar Graf (*Graph Theory*)
Ini murni logika matematika informatika non-Java, tapi tanpa wawasan teoritisnya saat membedah kelas direktori utilitas sistem akan menyiksa kejiwaan pemograman pikiran Anda. 

### a. Graf (*Graph*)
*   **Konsep Dasar:** Jaringan direpresentasikan sebagai Graf, di mana stasiun transmisi Wi-FI/kendaraan diwujudkan dinamakan **Nodes (Simpul)** dan seutas garis jalan / jarak radiasi koneksi udara sebagai pembatas area jaring disebut **Edges (Sisi/Tepi)**.
*   **Penggunaan**: Pembuatan obyek *Node* penggerak `MapBasedMovement` berjalan di koordinat spasial terbatas berdasarkan tumpukan koneksi sisi ini.

### b. Algoritma Pencarian Rute (Dijkstra)
*   **Konsep:** Rumusan kalkulasi tertua bidang komputasi menemukan jalur tempuh/ ongkos waktu absolut tercepat untuk sebuah graf jalan terdekat.
*   **Penggunaan**: Pada fitur The ONE *ShortestPathMapBasedMovement* dan perhitunggan bobot kedekatan letak probabilitas POI (lokasi area tujuan restoran yang dikehendaki penumpang node/mobil).
*   **Referensi:** Buku klasik *"Introduction to Algorithms (CLRS)"* bagian *Single-Source Shortest Paths* atau [GeeksforGeeks Dijkstra’s Shortest Path Algorithm](https://www.geeksforgeeks.org/dijkstras-shortest-path-algorithm-greedy-algo-7/). (Sekadar paham prinsip cara kerjanya, simulator "The ONE" sudah menulis kodenya untuk Anda di bagian paket kelas `movement.map.DijkstraPathFinder` siap *call function*).
