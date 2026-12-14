package logic;

import model.Transaction;

public class MergeSorter {

    /**
     * Merge Sort Iteratif (Bottom-Up)
     * Mengurutkan transaksi berdasarkan nominal (amount) secara ascending.
     * Kompleksitas Waktu: Theta(n log n) untuk semua kasus.
     * Kompleksitas Ruang: O(n) auxiliary array (tanpa recursion stack).
     */
    public static void sortIterative(Transaction[] arr) {
        int n = arr.length;
        if (n <= 1) return;

        Transaction[] temp = new Transaction[n];

        for (int currSize = 1; currSize < n; currSize *= 2) {
            for (int leftStart = 0; leftStart < n - 1; leftStart += 2 * currSize) {
                int mid = Math.min(leftStart + currSize - 1, n - 1);
                int rightEnd = Math.min(leftStart + 2 * currSize - 1, n - 1);

                merge(arr, temp, leftStart, mid, rightEnd);
            }
        }
    }

    /**
     * Merge Sort Rekursif (Top-Down)
     * Mengurutkan transaksi berdasarkan nominal (amount) secara ascending.
     * Kompleksitas Waktu: T(n) = 2T(n/2) + O(n) -> Theta(n log n).
     * Kompleksitas Ruang: O(n) auxiliary array + O(log n) recursion stack.
     */
    public static void sortRecursive(Transaction[] arr) {
        int n = arr.length;
        if (n <= 1) return;

        Transaction[] temp = new Transaction[n];
        sortRecursiveHelper(arr, temp, 0, n - 1);
    }

    private static void sortRecursiveHelper(Transaction[] arr, Transaction[] temp, int left, int right) {
        if (left >= right) return;

        int mid = left + (right - left) / 2;
        sortRecursiveHelper(arr, temp, left, mid);
        sortRecursiveHelper(arr, temp, mid + 1, right);
        merge(arr, temp, left, mid, right);
    }

    private static void merge(Transaction[] arr, Transaction[] temp, int left, int mid, int right) {
        for (int i = left; i <= right; i++) {
            temp[i] = arr[i];
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (temp[i].getAmount() <= temp[j].getAmount()) {
                arr[k++] = temp[i++];
            } else {
                arr[k++] = temp[j++];
            }
        }

        while (i <= mid) {
            arr[k++] = temp[i++];
        }
    }
}
