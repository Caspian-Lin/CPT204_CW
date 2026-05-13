package inspection.algorithm;

import inspection.model.Location;

/**
 * Merge Sort implementation.
 * Time complexity: O(n log n) in all cases.
 * Space complexity: O(n) for auxiliary array.
 */
public class MergeSort implements Sorter {

    @Override
    public void sort(Location[] data) {
        if (data == null || data.length <= 1) {
            return;
        }
        Location[] aux = new Location[data.length];
        mergeSort(data, aux, 0, data.length - 1);
    }

    private void mergeSort(Location[] data, Location[] aux, int low, int high) {
        if (low < high) {
            int mid = low + (high - low) / 2;
            mergeSort(data, aux, low, mid);
            mergeSort(data, aux, mid + 1, high);
            merge(data, aux, low, mid, high);
        }
    }

    private void merge(Location[] data, Location[] aux, int low, int mid, int high) {
        for (int k = low; k <= high; k++) {
            aux[k] = data[k];
        }
        int i = low;
        int j = mid + 1;
        for (int k = low; k <= high; k++) {
            if (i > mid) {
                data[k] = aux[j++];
            } else if (j > high) {
                data[k] = aux[i++];
            } else if (aux[i].compareTo(aux[j]) <= 0) {
                data[k] = aux[i++];
            } else {
                data[k] = aux[j++];
            }
        }
    }

    @Override
    public String getName() {
        return "Merge Sort";
    }
}
