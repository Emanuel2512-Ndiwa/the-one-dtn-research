# Penjelasan Lengkap README: The ONE v1.6.0 (Opportunistic Network Environment Simulator)

File `README.txt` ini berisi panduan komprehensif tentang **The ONE**, sebuah simulator berbasis Java yang dirancang untuk jaringan Opportunistic atau *Delay Tolerant Network* (DTN). Simulator ini berguna untuk membuat pola pergerakan (mobility traces), menyimulasikan pesan DTN dengan berbagai protokol routing, serta memvisualisasikan simulasi secara otomatis (*real-time*) maupun meninjau hasilnya nanti.

Berikut adalah poin-poin inti dari isi dokumentasi tersebut:

## 1. Memulai Secara Cepat (Quick Start)
- **Kompilasi**: Anda bisa meng-compile dari *source code* menggunakan file `compile.bat` (Windows/Linux) atau bisa juga melalui IDE modern seperti Eclipse. Untuk Eclipse, Anda perlu menambahkan *library* berekstensi `.jar` seperti `DTNConsoleConnection.jar` dan `ECLA.jar` (pada subfolder lib) ke pengaturan *Java Build Path* proyek Anda.
- **Menjalankan (Running)**: Gunakan skrip `one.bat` (Windows) atau `one.sh` (Linux/Unix). Anda dapat menjalankan simulator dengan tampilan grafis (GUI) atau melalui mode terminal *batch* tanpa GUI dengan menambahkan flag `-b` di parameter saat dipanggil. Mode *batch* ini sangat berguna untuk melakukan pengujian masif yang berurutan secara sistematis.

## 2. Pengaturan Konfigurasi (Configuring)
Parameter dan konfigurasi tidak menggunakan GUI yang rumit, melainkan diatur melalui file teks berbasis teks berformat *variabel* `Namespace.key = value`.
- Konfigurasi mendukung struktur tumpang tindih dimana nilai konfigurasi di file terakhir yang dipanggil akan menimpa (override) nilai pada konfigurasi sebelumnya.
- Tersedia **Run Indexing**, yaitu fitur pengujian majemuk untuk satu file konfigurasi menggunakan deret kombinasi array parametris. Contohnya bila terdapat: Variabel A = [1; 2] dan B = [a; b; c], simulator secara beruntun otomatis akan menguji 6 skenario permutasi kombinasi dari pola deret tersebut.

## 3. Model Pergerakan (Movement Models)
The ONE memiliki berbagai variasi untuk menirukan pola gerak alat-kasat mata di lapangan (node pergerakan/host):
- **Random Waypoint**: Gaya gerak murni acak, garis lurus dari titik-ke-titik letak secara zigzag ke arah peta yang berubah, lalu berhenti sesaat, dan bergerak lagi.
- **Map-Based Movement**: Node dikonfigurasikan agar patuh dan bergerak sesuai alur *path* riil batas vektor jalanan saja. (memanfaatkan data batas teritori format WKT/ *Well Known Text*).
- **Shortest Path & POI**: Node mencari rute terpendek dengan dukungan Algoritma Dijkstra melalui jalan-jalan peta untuk singgah di lokasi favorit tertentu (Point of Interest / POIs), layaknya pusat wisata/restoran.
- **Map Route Movement**: Pergerakan terjadwal berjangka dan melingkar mengikuti rute, seperti mekanisme jalur trayek transportasi Bus atau Trem Kereta Api Kota.
- **External**: Mengimpor input *traces file* letak koordinat log riwayat waktu perjalanan/ pergerakan nyata GPS dari mobil/orang.

## 4. Modul Routing dan Pembangkitan Pesan (Routing modules & message creation)
Simulator ini terkalibrasi dengan bermacam-macam implementasi dasar hingga populer untuk *routing algoritm* skenario putus-sambung komputasi DTN: *First Contact, Epidemic, Spray and Wait, Direct delivery, PRoPHET*, hingga ke level arsitektur dinamis *MaxProp*. Selain itu disiapkan modul penghasil/pembangkit skenario lalu lintas transfer (*MessageEventGenerator*). 

## 5. Laporan Simulasi (Reports)
Output pelaporan analitik jaringan sifatnya mudah kustomisasi. The ONE dapat secara paralel membuat lebih dari satu jenis *report file*. Beberapa tipe laporan mencakup: rekapan hasil data global pengujian, pengamatan transmisi di dalam log rincian node, hingga integrasi luar file rekap yang mudah dibuka via program analitik grafik pemetaan rute seperti program *Graphviz*.

## 6. Batasan Pengaturan Identitas (The Settings & Host groups)
Anda mengatur klasifikasi perilaku per-node atau gerombolan lewat parameter di dalam fungsi `Group` dan `Interface`:
- **Interface & Coverage**: Untuk penentuan kelas tipe radio jangkauan antar titik transmisi dan batasan kecepatan jaringan perpindahan.
- **Batasan Internal Grup**: Tiap grup unit dikalibrasi nilai `wait time` jeda berhentinya, `speed` (kecepatan jalan max/min), memori penampungan pesan paket `bufferSize` maksimal (Byte) sebelum harus membuang kelebihan transmisi yang numpuk, probabilitas waktu ketahanan hidup pesan *(Time To Life)* hingga pengaturan jenis koneksi antar model radionya.

## 7. Antarmuka Grafis (GUI)
Jika Anda menggunakan tampilan Jendela GUI, The ONE menyediakan:
- Layar kendali atas untuk memutar, mempercepat tempo (Fast Forward), penyesuaian FPS hingga mensimulasikan percepatan loncatan detik. 
- Di *Grid Playfield* Tengah: Memberikan umpan gambaran rute interaktif posisi letak kelompok *node*, seberapa lebar batas cakupan tembak jangkauannya (tampil sebagai lingkar sembulan hijau) serta mengawasi estafet blok isi pesan antar simpul.
- *Log* interaktif untuk penelusuran (debugging) spesifikasi klik mendalam seputar properti simpul jaringan simulasi yang macet / jalan, atau pemberitahun status sinyal routing rute yang dibawanya.

## 8. Integrasi Terhadap Protokol DTN2 (DTN2 Connectivity)
Sebuah arsitektur jembatan cerdas (*DTN2 Reference Implementation Connectivity*). Jika fungsi ECLA (*External Convergence Layer Adapter*) diaktifkan, simulator seakan-akan merupakan *port* terminal eksternal dan perantara fisik yang berbicara dengan berbagai jenis *Router dtnd* lokal dunia riil milik OS secara otomatis ke protokol jaringannya.

## 9. Toolkit Bawaan (Skrip Bantuan Tambahan)
Dokumentasinya juga mencakup panduan pemakaian sub-direktori *Tools* pendamping. Berisi skript pemrograman utilitas dengan *Perl*:
- **getStats.pl & ccdfPlotter.pl** : Dipakai untuk mengubah file pelaporan simulasi statik berbasis teks mentah menjadi gambaran infografis visual *bar-plot* (bantuan program visual pendamping Gnuplot).
- **createCreates.pl** : Skrip pembangkit pembuatan berjuta pola kombinasi muatan isi pesan berjangka khusus dengan cepat.
- **Skrip Konverter**: Berisi serpihan *parser* eksperimental (`dtnsim2parser.pl` & `transimsParser.pl`) pengubah bentuk pola sim jenis-jenis keluaran eksternal *(dtnsim / TRANSIMS)*. Tujuannya merubah format input kompatibel bagi simulator internal *The ONE*.

---

**Kesimpulan Utama**
File README ini tidak hanya memandu instalasi awal, namun merupakan dokumentasi komplit tentang cara memanipulasi *The ONE*. Di sini ditekankan bahwa aplikasi ini dirancang secara modular: peneliti hanya perlu mempersiapkan file *Settings.txt*, Data Rute Perkotaan (*WKT file*), serta Parameter Pembangkit agar dapat mereplikasi studi kasus dunia nyata secara persis tanpa perlu pemrograman kode *Java* dari nol berulang-ulang kali.
