# Fraud Merge Sort Benchmark

Aplikasi Java untuk membandingkan performa algoritma **Merge Sort Iteratif (Bottom-Up)** dan **Merge Sort Rekursif (Top-Down)** dalam mengurutkan data transaksi berdasarkan nominal (`amount`) secara ascending.

## Anggota
<table border="1" cellspacing="0" cellpadding="8">
  <thead>
    <tr>
      <th>Nama</th>
      <th>NIM</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>Alegrarsio Gifta Lesmana</td>
      <td>103012680044</td>
    </tr>
    <tr>
      <td>Bagas Aldianata</td>
      <td>103012680043</td>
    </tr>
  </tbody>
</table>

## Fitur

- Memuat dataset transaksi dari CSV Kaggle.
- Menyediakan generator data simulasi.
- Mendukung skenario data Best, Average, dan Worst.
- Membandingkan waktu eksekusi Merge Sort Iteratif dan Rekursif.
- Melakukan JVM warm-up sebelum benchmark.
- Mengukur waktu menggunakan `System.nanoTime()`.
- Menampilkan hasil benchmark dalam tabel dan grafik.

## Struktur Project

```text
src/
├── model/
│   ├── Transaction.java
│   └── BenchmarkResult.java
│
├── logic/
│   ├── MergeSorter.java
│   ├── DatasetRepository.java
│   └── BenchmarkService.java
│
├── ui/
│   ├── MainFrame.java
│   └── GraphPanel.java
│
└── App.java
```

### Tanggung Jawab Komponen

| Komponen | Tanggung jawab |
|---|---|
| `Transaction.java` | Menyimpan data transaksi: `id`, `time`, `amount`, dan `fraudClass`. |
| `BenchmarkResult.java` | Menyimpan hasil pengukuran benchmark. |
| `MergeSorter.java` | Implementasi Merge Sort Iteratif dan Rekursif. |
| `DatasetRepository.java` | Memuat dataset CSV, membuat data simulasi, dan menyiapkan skenario pengujian. |
| `BenchmarkService.java` | Mengatur warm-up, menjalankan algoritma, dan mengukur waktu eksekusi. |
| `MainFrame.java` | Tampilan utama aplikasi berbasis Java Swing. |
| `GraphPanel.java` | Visualisasi grafik menggunakan Java2D. |
| `App.java` | Entry point aplikasi. |

---

## Analisis Algoritma

Kedua algoritma mengurutkan objek `Transaction` berdasarkan nilai `amount` menggunakan proses penggabungan dua bagian yang telah terurut.

### 1. Merge Sort Iteratif (Bottom-Up)

Algoritma iteratif memulai proses merge dari subarray berukuran satu elemen. Ukuran subarray kemudian dilipatgandakan pada setiap putaran:

\[
1, 2, 4, 8, \ldots
\]

Jumlah level penggabungan untuk \(n\) elemen adalah:

\[
\log_2 n
\]

Pada setiap level, seluruh elemen diproses melalui operasi merge. Dengan demikian, pekerjaan setiap level adalah linear terhadap jumlah elemen.

**Operasi dan kompleksitas waktu:**

\[
C(n) = \Theta(n\log n)
\]

\[
T(n) = \Theta(n\log n)
\]

**Kompleksitas ruang:**

- Auxiliary array: \(O(n)\)
- Recursion stack: \(O(1)\), karena tidak menggunakan rekursi.
- Total auxiliary space: \(O(n)\).

### 2. Merge Sort Rekursif (Top-Down)

Algoritma rekursif membagi array menjadi dua bagian sampai mencapai subarray berukuran satu elemen. Setelah itu, kedua bagian digabungkan kembali dalam keadaan terurut.

Recurrence waktu:

\[
T(n) = 2T\left(\frac{n}{2}\right) + cn
\]

Kondisi dasar:

\[
T(1) = d
\]

Dengan Master Theorem:

- \(a = 2\)
- \(b = 2\)
- \(f(n) = cn\)
- \(n^{\log_b a} = n^{\log_2 2} = n\)

Karena \(f(n) = \Theta(n^{\log_b a})\), maka:

\[
T(n) = \Theta(n\log n)
\]

**Operasi dan kompleksitas waktu:**

\[
C(n) = \Theta(n\log n)
\]

\[
T(n) = \Theta(n\log n)
\]

**Kompleksitas ruang:**

- Auxiliary array: \(O(n)\)
- Recursion stack: \(O(\log n)\)
- Total auxiliary space: \(O(n)\), karena \(O(n)\) mendominasi \(O(\log n)\).

### 3. Perbandingan Kompleksitas

| Aspek | Iteratif (Bottom-Up) | Rekursif (Top-Down) |
|---|---:|---:|
| Best-case time | \(\Theta(n\log n)\) | \(\Theta(n\log n)\) |
| Average-case time | \(\Theta(n\log n)\) | \(\Theta(n\log n)\) |
| Worst-case time | \(\Theta(n\log n)\) | \(\Theta(n\log n)\) |
| Auxiliary array | \(O(n)\) | \(O(n)\) |
| Recursion stack | \(O(1)\) | \(O(\log n)\) |
| Total auxiliary space | \(O(n)\) | \(O(n)\) |

**Catatan notasi:**

- \(O(f(n))\) adalah batas atas asimtotik.
- \(\Omega(f(n))\) adalah batas bawah asimtotik.
- \(\Theta(f(n))\) adalah batas ketat asimtotik.

Untuk Merge Sort standar, jumlah pekerjaan pada setiap level merge tetap linear dan jumlah levelnya logaritmik. Karena itu, best, average, dan worst case memiliki laju pertumbuhan waktu \(\Theta(n\log n)\). Dengan demikian, kompleksitasnya juga termasuk \(O(n\log n)\).

> Catatan: \(C(n)\) di atas menyatakan pertumbuhan jumlah operasi dasar secara asimtotik. Untuk kasus terburuk, jika \(n\) merupakan pangkat dua dan yang dihitung hanya perbandingan antarelemen, jumlah perbandingannya adalah \(n\log_2 n - n + 1\). Jumlah operasi aktual dapat berbeda bergantung pada data dan jumlah elemen.

---

## User Interface
### Tampilan Awal Aplikasi
Menampilkan antarmuka utama aplikasi saat pertama kali dibuka. Penggna dapat memuat file dataset, memilih kode algoritma (Iteratif/Rekursif/Keduanya), menentukan Skenario Kasus, serta memasukkan ukuran input (N) sebelum menjalankan pengujian.

![Tampilan Awal Aplikasi](src/screenshot/homepage.png)

### Hasil Pengujian dan Visualisasi Grafik
Menampilkan hasil perbandingan performa algoritma Merge Sort Iteratif (Bottom-Up) dan Rekursif (Top-Down) menggunakan dataset untuk ukuran input N = 1, 10, 100, 500, 1000, 10000 dalam bentuk table perbandingan dan grafik running time.

![Hasil Pengujian dan Visualisasi Grafik](src/screenshot/hasilpengujian.png)

## Menjalankan Aplikasi

### Windows

Jalankan:

```text
Build_and_Run.bat
```

Script tersebut digunakan untuk mengompilasi dan menjalankan `FraudMergeSortApp.jar`.

### macOS / Linux

Jalankan perintah berikut dari terminal:

```bash
chmod +x build_and_run.sh
./build_and_run.sh
```

---

## Catatan Benchmark

Benchmark menggunakan `System.nanoTime()` untuk mengukur durasi eksekusi. Array input disalin sebelum pengukuran agar kedua algoritma memperoleh data awal yang sama.

Untuk implementasi rekursif, auxiliary array (`temp`) disiapkan sebelum timer dimulai. Dengan demikian, pengukuran berfokus pada proses sorting, bukan pembuatan array sementara.

Hasil benchmark aktual dapat dipengaruhi oleh:

- JVM JIT compilation dan warm-up.
- Garbage collection.
- Alokasi dan kondisi memori.
- Beban proses lain pada komputer.
- Ukuran dan distribusi data.

Kompleksitas asimtotik menjelaskan pertumbuhan kebutuhan komputasi, sedangkan benchmark mengukur waktu aktual pada lingkungan pengujian tertentu.

## Teknologi

- Java
- Java Swing
- Java2D
- CSV dataset
- `System.nanoTime()`
