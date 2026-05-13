package inspection.algorithm;

import inspection.model.Location;

import java.util.Random;

/**
 * Quick Sort implementation with randomized pivot selection.
 * Time complexity: O(n log n) average, O(n^2) worst.
 * Space complexity: O(log n) average for recursion stack.
 */
public class QuickSort implements Sorter {

    private Random random = new Random();

    @Override
    public void sort(Location[] data) {
        if (data == null || data.length <= 1) {
            return;
        }
        quickSort(data, 0, data.length - 1);
    }

    private void quickSort(Location[] data, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(data, low, high);
            quickSort(data, low, pivotIndex - 1);
            quickSort(data, pivotIndex + 1, high);
        }
    }

    private int partition(Location[] data, int low, int high) {
        int randomIndex = low + random.nextInt(high - low + 1);
        Location temp = data[randomIndex];
        data[randomIndex] = data[high];
        data[high] = temp;

        Location pivot = data[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (data[j].compareTo(pivot) <= 0) {
                i++;
                Location t = data[i];
                data[i] = data[j];
                data[j] = t;
            }
        }
        Location t = data[i + 1];
        data[i + 1] = data[high];
        data[high] = t;
        return i + 1;
    }

    @Override
    public String getName() {
        return "Quick Sort";
    }
}
