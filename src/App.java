import logic.BenchmarkService;
import logic.DatasetRepository;
import ui.MainFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            DatasetRepository repository = new DatasetRepository();
            BenchmarkService benchmarkService = new BenchmarkService(repository);

            MainFrame mainFrame = new MainFrame(repository, benchmarkService);
            mainFrame.setVisible(true);
        });
    }
}
