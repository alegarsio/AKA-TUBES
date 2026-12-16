
package logic;

import model.Transaction;

public class MergeSorter {

    public static void sortIterative(Transaction[] arr) {
        int n = arr.length;
        if (n <= 1) return;

        Transaction[] temp = new Transaction[n];

        for (int currSize = 1; currSize < n; currSize *= 2) {
            for (int leftStart = 0; leftStart < n - 1; leftStart += 2 * currSize) {
                int mid = Math.min(leftStart + currSize - 1, n - 1);
                int rightEnd = Math.min(leftStart + 2 * currSize - 1, n - 1);

                for (int i = leftStart; i <= rightEnd; i++) {
                    temp[i] = arr[i];
                }

                int i = leftStart;
                int j = mid + 1;
                int k = leftStart;

                while (i <= mid && j <= rightEnd) {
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
    }

    public static void sortRecursive(Transaction[] arr, Transaction[] temp, int left, int right) {
        if (left >= right) return;

        int mid = left + (right - left) / 2;

        sortRecursive(arr, temp, left, mid);
        sortRecursive(arr, temp, mid + 1, right);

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
