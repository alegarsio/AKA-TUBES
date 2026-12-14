ARSITEKTUR TERPISAH (UI LAYER, LOGIC LAYER, MODEL LAYER)
========================================================

Struktur Folder:
- src/model/
  * Transaction.java       -> Entitas data transaksi Kaggle (id, time, amount, fraudClass)
  * BenchmarkResult.java   -> Model hasil pengukuran waktu eksekusi

- src/logic/
  * MergeSorter.java       -> Algoritma murni Merge Sort Iteratif (Bottom-Up) & Rekursif (Top-Down)
  * DatasetRepository.java -> Manajemen dataset CSV Kaggle, generator simulasi, & skenario (Best/Avg/Worst)
  * BenchmarkService.java  -> Orkestrasi pengujian, JVM warm-up, dan pengukuran System.nanoTime()

- src/ui/
  * MainFrame.java         -> Tampilan utama Swing (kontrol, tabel perbandingan, pratinjau hasil)
  * GraphPanel.java        -> Komponen visualisasi grafik Java2D

- src/App.java             -> Entry point yang menghubungkan Logic Layer ke UI Layer

Cara Menjalankan:
- Windows: Klik dua kali Build_and_Run.bat (otomatis kompilasi & jalankan FraudMergeSortApp.jar)
- Mac/Linux: chmod +x build_and_run.sh && ./build_and_run.sh
