package ui;

import model.BenchmarkResult;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GraphPanel extends JPanel {

    private List<BenchmarkResult> results = new ArrayList<>();

    public void setResults(List<BenchmarkResult> results) {
        this.results = new ArrayList<>(results);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int padLeft = 65;
        int padRight = 30;
        int padTop = 50;
        int padBottom = 55;

        int plotW = width - padLeft - padRight;
        int plotH = height - padTop - padBottom;

        g2.setColor(Color.WHITE);
        g2.fillRect(padLeft, padTop, plotW, plotH);
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRect(padLeft, padTop, plotW, plotH);

        // Legenda
        g2.setColor(new Color(0, 102, 204));
        g2.fillRect(padLeft + 10, 22, 14, 14);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("Iteratif (Bottom-Up)", padLeft + 30, 34);

        g2.setColor(new Color(220, 53, 69));
        g2.fillRect(padLeft + 175, 22, 14, 14);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("Rekursif (Top-Down)", padLeft + 195, 34);

        if (results.isEmpty()) {
            g2.setColor(Color.GRAY);
            g2.drawString("Belum ada data. Klik 'Jalankan Pengujian' untuk menampilkan grafik.", padLeft + 40, padTop + plotH / 2);
            return;
        }

        List<BenchmarkResult> sortedRes = new ArrayList<>(results);
        sortedRes.sort(Comparator.comparingInt(BenchmarkResult::getInputSize));

        int maxN = 1;
        double maxTime = 0.001;
        for (BenchmarkResult r : sortedRes) {
            if (r.getInputSize() > maxN) maxN = r.getInputSize();
            if (r.getIterativeMs() != null && r.getIterativeMs() > maxTime) maxTime = r.getIterativeMs();
            if (r.getRecursiveMs() != null && r.getRecursiveMs() > maxTime) maxTime = r.getRecursiveMs();
        }
        maxTime *= 1.15;

        int yTicks = 5;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (int i = 0; i <= yTicks; i++) {
            int y = padTop + plotH - (i * plotH / yTicks);
            g2.setColor(new Color(235, 235, 235));
            g2.drawLine(padLeft, y, padLeft + plotW, y);
            g2.setColor(Color.DARK_GRAY);
            double val = (maxTime * i) / yTicks;
            g2.drawString(String.format("%.2f", val), 10, y + 4);
        }

        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("Ukuran Masukan (N)", padLeft + plotW / 2 - 55, height - 15);
        g2.drawString("Waktu (ms)", 10, padTop - 10);

        List<Point> iterPoints = new ArrayList<>();
        List<Point> recPoints = new ArrayList<>();

        for (BenchmarkResult r : sortedRes) {
            double ratioX = (sortedRes.size() == 1) ? 0.5 : (double) r.getInputSize() / maxN;
            int x = padLeft + (int) (ratioX * plotW);

            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.drawString(String.valueOf(r.getInputSize()), x - 12, padTop + plotH + 18);

            if (r.getIterativeMs() != null) {
                int yIter = padTop + plotH - (int) ((r.getIterativeMs() / maxTime) * plotH);
                iterPoints.add(new Point(x, yIter));
            }
            if (r.getRecursiveMs() != null) {
                int yRec = padTop + plotH - (int) ((r.getRecursiveMs() / maxTime) * plotH);
                recPoints.add(new Point(x, yRec));
            }
        }

        drawSeries(g2, iterPoints, new Color(0, 102, 204));
        drawSeries(g2, recPoints, new Color(220, 53, 69));
    }

    private void drawSeries(Graphics2D g2, List<Point> points, Color color) {
        if (points.isEmpty()) return;
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.2f));
        for (int i = 0; i < points.size() - 1; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);
            g2.draw(new Line2D.Double(p1.x, p1.y, p2.x, p2.y));
        }
        for (Point p : points) {
            g2.fill(new Ellipse2D.Double(p.x - 4, p.y - 4, 8, 8));
        }
    }
}
