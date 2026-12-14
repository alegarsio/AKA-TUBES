package logic;

import model.Transaction;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class DatasetRepository {

    public enum Scenario {
        AVERAGE("Average (Asli)"),
        BEST("Best (Terurut)"),
        WORST("Worst (Terbalik)");

        private final String label;

        Scenario(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private List<Transaction> masterDataset = new ArrayList<>();
    private boolean realDatasetLoaded = false;

    public DatasetRepository() {
        generateSyntheticDataset(284807);
    }

    public int getDatasetSize() {
        return masterDataset.size();
    }

    public boolean isRealDatasetLoaded() {
        return realDatasetLoaded;
    }

    public void loadFromKaggleCsv(File file) throws IOException {
        List<Transaction> loaded = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine(); // Skip header
            int rowId = 1;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 31) {
                    double time = Double.parseDouble(parts[0].replace("\"", "").trim());
                    double amount = Double.parseDouble(parts[29].replace("\"", "").trim());
                    int cls = Integer.parseInt(parts[30].replace("\"", "").trim());
                    loaded.add(new Transaction(rowId++, time, amount, cls));
                }
            }
        }
        if (loaded.isEmpty()) {
            throw new IOException("File CSV tidak memiliki baris transaksi yang valid.");
        }
        this.masterDataset = loaded;
        this.realDatasetLoaded = true;
    }

    public void generateSyntheticDataset(int count) {
        masterDataset.clear();
        Random rand = new Random(42);
        for (int i = 0; i < count; i++) {
            double time = i * 0.6;
            double amount = Math.round((Math.exp(rand.nextGaussian() * 1.4 + 3.2)) * 100.0) / 100.0;
            if (amount > 25000) amount = 25000.0;
            int fraud = (rand.nextDouble() < 0.00172) ? 1 : 0;
            masterDataset.add(new Transaction(i + 1, time, amount, fraud));
        }
        this.realDatasetLoaded = false;
    }

    public Transaction[] prepareSubArray(int n, Scenario scenario) {
        if (n <= 0 || n > masterDataset.size()) {
            throw new IllegalArgumentException("Ukuran N harus antara 1 hingga " + masterDataset.size());
        }
        Transaction[] sub = new Transaction[n];
        for (int i = 0; i < n; i++) {
            sub[i] = masterDataset.get(i).copy();
        }
        if (scenario == Scenario.BEST) {
            Arrays.sort(sub, Comparator.comparingDouble(Transaction::getAmount));
        } else if (scenario == Scenario.WORST) {
            Arrays.sort(sub, Comparator.comparingDouble(Transaction::getAmount).reversed());
        }
        return sub;
    }
}
