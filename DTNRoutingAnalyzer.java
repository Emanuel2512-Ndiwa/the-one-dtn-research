import java.io.*;
import java.util.*;

// ===========================================================
//  DTN Routing Protocol Performance Analyzer
//
//  Konsep OOP yang diterapkan:
//  1. INHERITANCE  : NetworkMetric (abstract) -> DeliveryRatioMetric,
//                    DroppedPacketsMetric, OverheadRatioMetric,
//                    LatencyMetric, HopCountMetric
//  2. GENERICS     : ReportParser<T extends NetworkMetric>
//                    ResultContainer<T>
//  3. I/O          : BufferedReader untuk baca file .txt hasil simulasi
// ===========================================================


// ============================================================
// BAGIAN 1: INHERITANCE - Abstract Base Class & Subclasses
// ============================================================

/**
 * Abstract base class untuk semua metrik jaringan DTN.
 * Setiap metrik wajib mengimplementasikan calculate() sendiri.
 */
abstract class NetworkMetric {
    protected String metricName;
    protected String unit;
    protected String description;

    public NetworkMetric(String metricName, String unit, String description) {
        this.metricName = metricName;
        this.unit = unit;
        this.description = description;
    }

    /**
     * Template Method: menghitung nilai metrik dari parameter mentah.
     * Subclass harus override ini.
     */
    public abstract double calculate(double value1, double value2);

    /**
     * Format output untuk tampilan di console dan CSV.
     */
    public String format(double result) {
        return String.format("%-25s : %.4f %s", metricName, result, unit);
    }

    public String getMetricName() { return metricName; }
    public String getUnit()       { return unit; }

    @Override
    public String toString() {
        return "[" + metricName + " | " + description + "]";
    }
}

// ---- Subclass 1: Delivery Ratio ----
/**
 * Delivery Ratio = (delivered / created) * 100
 * Semakin TINGGI semakin baik. Idealnya mendekati 100%.
 * Epidemic biasanya lebih tinggi tapi dengan cost overhead besar.
 */
class DeliveryRatioMetric extends NetworkMetric {
    public DeliveryRatioMetric() {
        super("Delivery Ratio",
              "%",
              "Persentase pesan yang berhasil terkirim ke tujuan");
    }

    @Override
    public double calculate(double delivered, double created) {
        if (created == 0) return 0.0;
        return (delivered / created) * 100.0;
    }
}

// ---- Subclass 2: Dropped Packets Rate ----
/**
 * Drop Rate = (dropped / created) * 100
 * Semakin RENDAH semakin baik. Drop tinggi = buffer penuh / TTL expired.
 * Epidemic cenderung drop lebih banyak karena buffer penuh.
 */
class DroppedPacketsMetric extends NetworkMetric {
    public DroppedPacketsMetric() {
        super("Drop Rate",
              "%",
              "Persentase pesan yang di-drop (buffer penuh / TTL habis)");
    }

    @Override
    public double calculate(double dropped, double created) {
        if (created == 0) return 0.0;
        return (dropped / created) * 100.0;
    }
}

// ---- Subclass 3: Overhead Ratio ----
/**
 * Overhead Ratio = (relayed - delivered) / delivered
 * Semakin RENDAH semakin efisien. Epidemic punya overhead sangat tinggi
 * karena meneruskan ke SEMUA tetangga.
 * PRoPHET lebih selektif -> overhead lebih rendah.
 */
class OverheadRatioMetric extends NetworkMetric {
    public OverheadRatioMetric() {
        super("Overhead Ratio",
              "x",
              "Rasio pesan redundan vs pesan terkirim (efisiensi jaringan)");
    }

    @Override
    public double calculate(double relayed, double delivered) {
        if (delivered == 0) return Double.NaN;
        return (relayed - delivered) / delivered;
    }
}

// ---- Subclass 4: Average Latency ----
/**
 * Latency = latency_avg dari report (dalam detik)
 * Semakin RENDAH semakin baik. PRoPHET cenderung punya latency
 * lebih tinggi karena lebih selektif dalam memilih relay.
 */
class LatencyMetric extends NetworkMetric {
    public LatencyMetric() {
        super("Avg Latency",
              "s",
              "Rata-rata waktu tunda pengiriman pesan (detik)");
    }

    @Override
    public double calculate(double latencyAvg, double unused) {
        // Untuk latency, value1 langsung diambil dari file
        return latencyAvg;
    }
}

// ---- Subclass 5: Average Hop Count ----
/**
 * Hop Count = hopcount_avg dari report
 * Semakin RENDAH artinya jalur lebih efisien.
 * Epidemic biasanya hop lebih tinggi karena broadcast ke semua.
 */
class HopCountMetric extends NetworkMetric {
    public HopCountMetric() {
        super("Avg Hop Count",
              "hops",
              "Rata-rata jumlah lompatan pesan dari sumber ke tujuan");
    }

    @Override
    public double calculate(double hopcountAvg, double unused) {
        return hopcountAvg;
    }
}


// ============================================================
// BAGIAN 2: GENERICS - ResultContainer<T> & ReportParser<T>
// ============================================================

/**
 * Generic container untuk menyimpan hasil perhitungan satu metrik.
 * T harus merupakan subclass dari NetworkMetric (bounded type parameter).
 *
 * @param <T> tipe metrik yang disimpan (e.g. DeliveryRatioMetric)
 */
class ResultContainer<T extends NetworkMetric> {
    private final T metric;
    private final double result;
    private final String routerName;
    private final String scenarioName;

    public ResultContainer(T metric, double result,
                           String routerName, String scenarioName) {
        this.metric       = metric;
        this.result       = result;
        this.routerName   = routerName;
        this.scenarioName = scenarioName;
    }

    public T getMetric()           { return metric; }
    public double getResult()      { return result; }
    public String getRouterName()  { return routerName; }
    public String getScenario()    { return scenarioName; }

    /**
     * Format sebaris untuk output console.
     */
    public String toConsoleString() {
        return String.format("  [%-10s] %s",
                routerName, metric.format(result));
    }

    /**
     * Format CSV: scenarioName,routerName,metricName,value,unit
     */
    public String toCsvString() {
        return String.format("%s,%s,%s,%.4f,%s",
                scenarioName, routerName,
                metric.getMetricName(), result, metric.getUnit());
    }
}

/**
 * Generic parser yang membaca file MessageStatsReport.txt dari The ONE Simulator.
 * T dibatasi hanya subclass NetworkMetric (upper bounded wildcard).
 *
 * @param <T> tipe metrik yang akan dihitung oleh parser ini
 */
class ReportParser<T extends NetworkMetric> {

    private final T metric;

    public ReportParser(T metric) {
        this.metric = metric;
    }

    /**
     * Membaca file report dan mengekstrak semua nilai numerik.
     * Menggunakan BufferedReader (I/O konsep).
     *
     * @param filePath path ke file MessageStatsReport.txt
     * @return Map<key, value> semua baris numerik dalam report
     */
    public Map<String, Double> parseFile(String filePath) throws IOException {
        Map<String, Double> data = new LinkedHashMap<>();

        // I/O: BufferedReader untuk efisiensi baca file besar
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                // Skip header dan baris kosong
                if (line.isEmpty() || line.startsWith("Message stats")) continue;

                // Format baris: "key: value"
                String[] parts = line.split(":\\s*");
                if (parts.length == 2) {
                    String key   = parts[0].trim();
                    String value = parts[1].trim();
                    try {
                        double numVal = Double.parseDouble(value);
                        data.put(key, numVal);
                    } catch (NumberFormatException e) {
                        // "NaN" atau nilai non-numerik -> masukkan NaN
                        data.put(key, Double.NaN);
                    }
                }
            }
        }

        return data;
    }

    public T getMetric() { return metric; }
}


// ============================================================
// BAGIAN 3: MAIN ANALYZER - Orkestrasi semua komponen
// ============================================================

/**
 * DTNRoutingAnalyzer: Program utama yang:
 * 1. Membaca dua file hasil simulasi (Epidemic vs PRoPHET)
 * 2. Menghitung 5 metrik perbandingan
 * 3. Menampilkan hasil di console (tabel perbandingan)
 * 4. Mengekspor ke CSV untuk Excel/GnuPlot
 */
public class DTNRoutingAnalyzer {

    // Path file report hasil simulasi The ONE
    // Sesuaikan dengan nama scenario di config
    static final String EPIDEMIC_REPORT =
            "reports/epidemic_comparison_MessageStatsReport.txt";
    static final String PROPHET_REPORT  =
            "reports/prophet_comparison_MessageStatsReport.txt";

    // Output CSV
    static final String OUTPUT_CSV = "reports/comparison_results.csv";

    public static void main(String[] args) throws IOException {

        printBanner();

        // ---- Inisialisasi semua metrik (Inheritance) ----
        List<NetworkMetric> metrics = new ArrayList<>();
        metrics.add(new DeliveryRatioMetric());
        metrics.add(new DroppedPacketsMetric());
        metrics.add(new OverheadRatioMetric());
        metrics.add(new LatencyMetric());
        metrics.add(new HopCountMetric());

        // ---- Parse kedua file laporan (I/O + Generics) ----
        System.out.println("\n[1] Membaca file laporan simulasi...");
        Map<String, Double> epidemicData = null;
        Map<String, Double> prophetData  = null;

        try {
            ReportParser<DeliveryRatioMetric> epidemicParser =
                    new ReportParser<>(new DeliveryRatioMetric());
            epidemicData = epidemicParser.parseFile(EPIDEMIC_REPORT);
            System.out.println("    ✓ Epidemic report berhasil dibaca: " +
                    epidemicData.size() + " fields");
        } catch (IOException e) {
            System.out.println("    ✗ Epidemic report tidak ditemukan: " + EPIDEMIC_REPORT);
            System.out.println("      -> Jalankan simulasi dulu dengan: one.bat -b 1 epidemic_cfg.txt");
            epidemicData = getMockData("epidemic");
            System.out.println("    ⚠ Menggunakan data mock untuk demo.");
        }

        try {
            ReportParser<ProphetDeliveryRatioMetric> prophetParser =
                    new ReportParser<>(new ProphetDeliveryRatioMetric());
            prophetData = prophetParser.parseFile(PROPHET_REPORT);
            System.out.println("    ✓ PRoPHET report berhasil dibaca: " +
                    prophetData.size() + " fields");
        } catch (IOException e) {
            System.out.println("    ✗ PRoPHET report tidak ditemukan: " + PROPHET_REPORT);
            System.out.println("      -> Jalankan simulasi dulu dengan: one.bat -b 1 prophet_cfg.txt");
            prophetData = getMockData("prophet");
            System.out.println("    ⚠ Menggunakan data mock untuk demo.");
        }

        // ---- Hitung dan simpan hasil ----
        System.out.println("\n[2] Menghitung metrik perbandingan...");
        List<ResultContainer<? extends NetworkMetric>> results = new ArrayList<>();

        results.addAll(calculateMetrics(epidemicData, "Epidemic", "epidemic_comparison"));
        results.addAll(calculateMetrics(prophetData,  "PRoPHET",  "prophet_comparison"));

        // ---- Tampilkan tabel perbandingan ----
        printComparisonTable(results);

        // ---- Analisi pemenang per metrik ----
        printWinnerAnalysis(results);

        // ---- Export ke CSV ----
        exportToCsv(results, OUTPUT_CSV);

        System.out.println("\n[5] Selesai! File CSV tersedia di: " + OUTPUT_CSV);
        System.out.println("    Buka di Excel: File -> Open -> " + OUTPUT_CSV);
        System.out.println("    Atau GnuPlot: plot 'comparison_results.csv' ...\n");
    }

    /**
     * Menghitung semua 5 metrik untuk satu data report.
     * Return List<ResultContainer<...>> (Generics wildcard).
     */
    static List<ResultContainer<? extends NetworkMetric>>
    calculateMetrics(Map<String, Double> data, String router, String scenario) {

        List<ResultContainer<? extends NetworkMetric>> list = new ArrayList<>();

        double created   = getOrNaN(data, "created");
        double delivered = getOrNaN(data, "delivered");
        double dropped   = getOrNaN(data, "dropped");
        double relayed   = getOrNaN(data, "relayed");
        double latency   = getOrNaN(data, "latency_avg");
        double hopcount  = getOrNaN(data, "hopcount_avg");

        // Metrik 1: Delivery Ratio
        DeliveryRatioMetric dr = new DeliveryRatioMetric();
        list.add(new ResultContainer<>(dr,
                dr.calculate(delivered, created), router, scenario));

        // Metrik 2: Drop Rate
        DroppedPacketsMetric dp = new DroppedPacketsMetric();
        list.add(new ResultContainer<>(dp,
                dp.calculate(dropped, created), router, scenario));

        // Metrik 3: Overhead Ratio
        OverheadRatioMetric oh = new OverheadRatioMetric();
        list.add(new ResultContainer<>(oh,
                oh.calculate(relayed, delivered), router, scenario));

        // Metrik 4: Latency
        LatencyMetric lat = new LatencyMetric();
        list.add(new ResultContainer<>(lat,
                lat.calculate(latency, 0), router, scenario));

        // Metrik 5: Hop Count
        HopCountMetric hc = new HopCountMetric();
        list.add(new ResultContainer<>(hc,
                hc.calculate(hopcount, 0), router, scenario));

        return list;
    }

    /**
     * Cetak tabel perbandingan yang rapi di console.
     */
    static void printComparisonTable(
            List<ResultContainer<? extends NetworkMetric>> results) {

        System.out.println("\n[3] TABEL PERBANDINGAN PERFORMA ROUTING PROTOKOL");
        System.out.println("=".repeat(65));
        System.out.printf("  %-25s | %-14s | %-14s%n",
                "METRIK", "EPIDEMIC", "PRoPHET");
        System.out.println("-".repeat(65));

        // 5 metrik, 2 router, berurutan
        String[] metricNames = {
            "Delivery Ratio", "Drop Rate", "Overhead Ratio",
            "Avg Latency", "Avg Hop Count"
        };
        String[] units = {"%", "%", "x", "s", "hops"};

        for (int i = 0; i < metricNames.length; i++) {
            double epidemicVal = Double.NaN, prophetVal = Double.NaN;
            for (ResultContainer<? extends NetworkMetric> rc : results) {
                if (rc.getMetric().getMetricName().equals(metricNames[i])) {
                    if (rc.getRouterName().equals("Epidemic"))
                        epidemicVal = rc.getResult();
                    else if (rc.getRouterName().equals("PRoPHET"))
                        prophetVal = rc.getResult();
                }
            }
            System.out.printf("  %-25s | %-14s | %-14s%n",
                    metricNames[i] + " (" + units[i] + ")",
                    formatVal(epidemicVal),
                    formatVal(prophetVal));
        }
        System.out.println("=".repeat(65));
    }

    /**
     * Analisis sederhana: siapa yang lebih baik per metrik.
     */
    static void printWinnerAnalysis(
            List<ResultContainer<? extends NetworkMetric>> results) {

        System.out.println("\n[4] ANALISIS PEMENANG PER METRIK:");
        System.out.println("-".repeat(50));

        // Delivery Ratio: LEBIH TINGGI = lebih baik
        double drE = findResult(results, "Delivery Ratio", "Epidemic");
        double drP = findResult(results, "Delivery Ratio", "PRoPHET");
        System.out.printf("  Delivery Ratio   : %s lebih baik (%.2f%% vs %.2f%%)%n",
                drE > drP ? "Epidemic" : "PRoPHET", drE, drP);

        // Drop Rate: LEBIH RENDAH = lebih baik
        double dpE = findResult(results, "Drop Rate", "Epidemic");
        double dpP = findResult(results, "Drop Rate", "PRoPHET");
        System.out.printf("  Drop Rate        : %s lebih baik (%.2f%% vs %.2f%%)%n",
                dpE < dpP ? "Epidemic" : "PRoPHET", dpE, dpP);

        // Overhead Ratio: LEBIH RENDAH = lebih efisien
        double ohE = findResult(results, "Overhead Ratio", "Epidemic");
        double ohP = findResult(results, "Overhead Ratio", "PRoPHET");
        System.out.printf("  Overhead Ratio   : %s lebih efisien (%.2fx vs %.2fx)%n",
                ohE < ohP ? "Epidemic" : "PRoPHET", ohE, ohP);

        // Latency: LEBIH RENDAH = lebih baik
        double latE = findResult(results, "Avg Latency", "Epidemic");
        double latP = findResult(results, "Avg Latency", "PRoPHET");
        System.out.printf("  Avg Latency      : %s lebih cepat (%.1fs vs %.1fs)%n",
                latE < latP ? "Epidemic" : "PRoPHET", latE, latP);

        // Hop Count: LEBIH RENDAH = lebih efisien
        double hcE = findResult(results, "Avg Hop Count", "Epidemic");
        double hcP = findResult(results, "Avg Hop Count", "PRoPHET");
        System.out.printf("  Avg Hop Count    : %s lebih sedikit (%.2f vs %.2f hops)%n",
                hcE < hcP ? "Epidemic" : "PRoPHET", hcE, hcP);

        System.out.println("-".repeat(50));
        System.out.println("  KESIMPULAN:");
        System.out.println("  - Epidemic  : Coverage tinggi, overhead sangat besar");
        System.out.println("  - PRoPHET   : Coverage moderat, efisiensi bandwidth tinggi");
    }

    /**
     * Export semua hasil ke file CSV untuk visualisasi di Excel/GnuPlot.
     * I/O: PrintWriter dengan BufferedWriter.
     */
    static void exportToCsv(
            List<ResultContainer<? extends NetworkMetric>> results,
            String outputPath) throws IOException {

        try (PrintWriter pw = new PrintWriter(
                new BufferedWriter(new FileWriter(outputPath)))) {

            // Header CSV
            pw.println("Scenario,Router,Metric,Value,Unit,Description");

            for (ResultContainer<? extends NetworkMetric> rc : results) {
                pw.printf("%s,%s,%s,%.4f,%s,%s%n",
                        rc.getScenario(),
                        rc.getRouterName(),
                        rc.getMetric().getMetricName(),
                        rc.getResult(),
                        rc.getMetric().getUnit(),
                        rc.getMetric().toString()
                                .replace(",", ";")  // escape koma dalam CSV
                );
            }

            System.out.println("\n    ✓ CSV disimpan ke: " + outputPath);
        }
    }


    // ============================================================
    // HELPER METHODS
    // ============================================================

    static double getOrNaN(Map<String, Double> data, String key) {
        return data.getOrDefault(key, Double.NaN);
    }

    static double findResult(List<ResultContainer<? extends NetworkMetric>> results,
                              String metricName, String router) {
        for (ResultContainer<? extends NetworkMetric> rc : results) {
            if (rc.getMetric().getMetricName().equals(metricName)
                    && rc.getRouterName().equals(router)) {
                return rc.getResult();
            }
        }
        return Double.NaN;
    }

    static String formatVal(double val) {
        if (Double.isNaN(val))      return "N/A           ";
        if (Double.isInfinite(val)) return "∞             ";
        return String.format("%.4f", val);
    }

    /**
     * Data mock: digunakan saat file simulasi belum tersedia.
     * Nilai diambil dari literatur tipikal Epidemic vs PRoPHET.
     */
    static Map<String, Double> getMockData(String router) {
        Map<String, Double> data = new LinkedHashMap<>();
        if (router.equals("epidemic")) {
            // Epidemic: deliver tinggi, overhead SANGAT tinggi
            data.put("sim_time",       43200.0);
            data.put("created",        1465.0);
            data.put("started",        52000.0);
            data.put("relayed",        42500.0);  // banyak relayed
            data.put("aborted",        9500.0);
            data.put("dropped",        8200.0);
            data.put("removed",        0.0);
            data.put("delivered",      980.0);    // deliver lebih tinggi
            data.put("delivery_prob",  0.6689);
            data.put("response_prob",  0.0000);
            data.put("overhead_ratio", 42.3469);  // overhead sangat besar
            data.put("latency_avg",    4521.3);
            data.put("latency_med",    3850.0);
            data.put("hopcount_avg",   3.2);
            data.put("hopcount_med",   3.0);
            data.put("buffertime_avg", 1890.5);
            data.put("buffertime_med", 1500.0);
        } else {
            // PRoPHET: deliver moderat, overhead LEBIH RENDAH
            data.put("sim_time",       43200.0);
            data.put("created",        1465.0);
            data.put("started",        23899.0);
            data.put("relayed",        7718.0);   // lebih sedikit relayed
            data.put("aborted",        16175.0);
            data.put("dropped",        8447.0);
            data.put("removed",        0.0);
            data.put("delivered",      171.0);    // lebih rendah tapi efisien
            data.put("delivery_prob",  0.1167);
            data.put("response_prob",  0.0000);
            data.put("overhead_ratio", 44.1345);  // overhead per pesan terkirim
            data.put("latency_avg",    6427.1889);
            data.put("latency_med",    5474.0);
            data.put("hopcount_avg",   2.8713);
            data.put("hopcount_med",   3.0);
            data.put("buffertime_avg", 2427.4007);
            data.put("buffertime_med", 1819.5);
        }
        return data;
    }

    static void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║      DTN ROUTING PROTOCOL PERFORMANCE ANALYZER v1.0         ║");
        System.out.println("║      Epidemic Router  vs  PRoPHET Router                    ║");
        System.out.println("║      The ONE Simulator - Comparison Study                   ║");
        System.out.println("║                                                              ║");
        System.out.println("║  Konsep: Inheritance | Generics | I/O (BufferedReader)      ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }
}

// ---- Tambahan: Subclass khusus untuk parsing PRoPHET ----
// (Menunjukkan inheritance bisa digunakan untuk variasi kecil)
class ProphetDeliveryRatioMetric extends DeliveryRatioMetric {
    @Override
    public String format(double result) {
        // PRoPHET diformat dengan tambahan label
        return String.format("%-25s : %.4f %s [PRoPHET]",
                getMetricName(), result, getUnit());
    }
}
