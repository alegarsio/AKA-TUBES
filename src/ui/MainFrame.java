package ui;

import logic.BenchmarkService;
import logic.DatasetRepository;
import model.BenchmarkResult;
import model.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private final DatasetRepository repository;
    private final BenchmarkService benchmarkService;
    private final List<BenchmarkResult> accumulatedResults = new ArrayList<>();

    private JLabel lblDatasetStatus;
    private JComboBox<String> cmbAlgorithm;
    private JComboBox<String> cmbScenario;
    private JTextField txtInputSizes;
    private DefaultTableModel benchmarkTableModel;
    private DefaultTableModel previewTableModel;
    private GraphPanel graphPanel;

    public MainFrame(DatasetRepository repository, BenchmarkService benchmarkService) {
        this.repository = repository;
        this.benchmarkService = benchmarkService;

        setTitle("Analisis Kompleksitas Algoritma - Merge Sort (Credit Card Fraud Dataset)");
        setSize(1200, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(mainPanel);

        // ================= PANEL KONTROL =================
        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBorder(new TitledBorder("Konfigurasi Pengujian & Dataset"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton btnLoadCsv = new JButton("Muat File creditcard.csv (Kaggle)");
        lblDatasetStatus = new JLabel("Status: Menggunakan Data Simulasi Kaggle (" + repository.getDatasetSize() + " baris)");
        lblDatasetStatus.setForeground(new Color(0, 102, 153));
        lblDatasetStatus.setFont(new Font("SansSerif", Font.BOLD, 12));

        gbc.gridx = 0; gbc.gridy = 0;
        controlPanel.add(btnLoadCsv, gbc);
        gbc.gridx = 1; gbc.gridwidth = 4;
        controlPanel.add(lblDatasetStatus, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        controlPanel.add(new JLabel("Mode Algoritma:"), gbc);

        cmbAlgorithm = new JComboBox<>(new String[]{
                "Keduanya (Iteratif vs Rekursif)",
                "Hanya Iteratif (Bottom-Up)",
                "Hanya Rekursif (Top-Down)"
        });
        gbc.gridx = 1;
        controlPanel.add(cmbAlgorithm, gbc);

        gbc.gridx = 2;
        controlPanel.add(new JLabel("Skenario Kasus:"), gbc);

        cmbScenario = new JComboBox<>(new String[]{
                "Average Case (Urutan Dataset Asli)",
                "Best Case (Sudah Terurut Naik)",
                "Worst Case (Terurut Terbalik)"
        });
        gbc.gridx = 3;
        controlPanel.add(cmbScenario, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        controlPanel.add(new JLabel("Input Size N (pisahkan koma):"), gbc);

        txtInputSizes = new JTextField("10, 100, 1000, 5000, 10000, 50000, 100000");
        gbc.gridx = 1; gbc.gridwidth = 2;
        controlPanel.add(txtInputSizes, gbc);

        JButton btnRunBenchmark = new JButton("Jalankan Pengujian");
        btnRunBenchmark.setBackground(new Color(34, 139, 34));
        btnRunBenchmark.setForeground(Color.WHITE);
        btnRunBenchmark.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridx = 3; gbc.gridwidth = 1;
        controlPanel.add(btnRunBenchmark, gbc);

        JButton btnClearResults = new JButton("Reset Hasil");
        gbc.gridx = 4;
        controlPanel.add(btnClearResults, gbc);

        mainPanel.add(controlPanel, BorderLayout.NORTH);

        // ================= PANEL TABEL & GRAFIK =================
        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        centerSplit.setResizeWeight(0.48);

        JTabbedPane leftTabs = new JTabbedPane();

        String[] benchCols = {"Input Size (N)", "Skenario", "Iteratif (ms)", "Rekursif (ms)", "Selisih (ms)"};
        benchmarkTableModel = new DefaultTableModel(benchCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblBenchmark = new JTable(benchmarkTableModel);
        tblBenchmark.setRowHeight(24);
        leftTabs.addTab("Tabel Perbandingan Running Time", new JScrollPane(tblBenchmark));

        String[] previewCols = {"No", "ID Transaksi", "Time (detik)", "Amount ($)", "Status (Class)"};
        previewTableModel = new DefaultTableModel(previewCols, 0);
        JTable tblPreview = new JTable(previewTableModel);
        tblPreview.setRowHeight(22);
        leftTabs.addTab("Hasil Pengurutan Nominal (Top 100)", new JScrollPane(tblPreview));

        centerSplit.setLeftComponent(leftTabs);

        graphPanel = new GraphPanel();
        graphPanel.setBorder(new TitledBorder("Visualisasi Grafik Running Time (ms) vs Input Size (N)"));
        centerSplit.setRightComponent(graphPanel);

        mainPanel.add(centerSplit, BorderLayout.CENTER);

        // ================= EVENT HANDLERS (DELEGASI KE LOGIC LAYER) =================
        btnLoadCsv.addActionListener(e -> handleLoadCsv());
        btnRunBenchmark.addActionListener(e -> handleRunBenchmark());
        btnClearResults.addActionListener(e -> handleReset());
    }

    private void handleLoadCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih File creditcard.csv dari Kaggle");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File selectedFile = chooser.getSelectedFile();
        try {
            repository.loadFromKaggleCsv(selectedFile);
            lblDatasetStatus.setText("Status: Dataset Kaggle Asli Dimuat (" + repository.getDatasetSize() + " transaksi)");
            lblDatasetStatus.setForeground(new Color(0, 128, 0));
            JOptionPane.showMessageDialog(this, "Berhasil memuat " + repository.getDatasetSize() + " data transaksi!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membaca CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRunBenchmark() {
        List<Integer> sizes = parseInputSizes(txtInputSizes.getText());
        if (sizes == null) return;

        BenchmarkService.AlgorithmMode mode = switch (cmbAlgorithm.getSelectedIndex()) {
            case 1 -> BenchmarkService.AlgorithmMode.ITERATIVE_ONLY;
            case 2 -> BenchmarkService.AlgorithmMode.RECURSIVE_ONLY;
            default -> BenchmarkService.AlgorithmMode.BOTH;
        };

        DatasetRepository.Scenario scenario = switch (cmbScenario.getSelectedIndex()) {
            case 1 -> DatasetRepository.Scenario.BEST;
            case 2 -> DatasetRepository.Scenario.WORST;
            default -> DatasetRepository.Scenario.AVERAGE;
        };

        try {
            BenchmarkService.BenchmarkRunOutput output = benchmarkService.runBenchmark(sizes, mode, scenario);

            for (BenchmarkResult res : output.getResults()) {
                accumulatedResults.add(res);
                String iterStr = res.getIterativeMs() != null ? String.format("%.4f", res.getIterativeMs()) : "-";
                String recStr = res.getRecursiveMs() != null ? String.format("%.4f", res.getRecursiveMs()) : "-";
                String diffStr = res.getDifferenceMs() != null ? String.format("%.4f", res.getDifferenceMs()) : "-";

                benchmarkTableModel.addRow(new Object[]{
                        res.getInputSize(),
                        res.getScenario(),
                        iterStr,
                        recStr,
                        diffStr
                });
            }

            if (output.getLastSortedSample() != null) {
                updatePreviewTable(output.getLastSortedSample());
            }
            graphPanel.setResults(accumulatedResults);

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleReset() {
        accumulatedResults.clear();
        benchmarkTableModel.setRowCount(0);
        previewTableModel.setRowCount(0);
        graphPanel.setResults(accumulatedResults);
    }

    private List<Integer> parseInputSizes(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan minimal satu ukuran input N!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String[] tokens = raw.split(",");
        List<Integer> sizes = new ArrayList<>();
        try {
            for (String token : tokens) {
                sizes.add(Integer.parseInt(token.trim()));
            }
            return sizes;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format Input Size harus berupa angka dipisahkan koma.", "Error Format", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void updatePreviewTable(Transaction[] sorted) {
        previewTableModel.setRowCount(0);
        int limit = Math.min(100, sorted.length);
        for (int i = 0; i < limit; i++) {
            Transaction t = sorted[i];
            previewTableModel.addRow(new Object[]{
                    i + 1,
                    "TX-" + t.getId(),
                    String.format("%.0f", t.getTime()),
                    String.format("%.2f", t.getAmount()),
                    t.getFraudClass() == 1 ? "FRAUD (1)" : "Normal (0)"
            });
        }
    }
}
