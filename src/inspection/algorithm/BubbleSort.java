package inspection.algorithm;

import inspection.model.Location;

/**
 * Bubble Sort implementation.
 * Time complexity: O(n^2) worst/average, O(n) best (already sorted).
 * Space complexity: O(1).
 */
public class BubbleSort implements Sorter {

    @Override
    public void sort(Location[] data) {
        if (data == null || data.length <= 1) {
            return;
        }
        int n = data.length;
        boolean swapped;
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (data[j].compareTo(data[j + 1]) > 0) {
                    Location temp = data[j];
                    data[j] = data[j + 1];
                    data[j + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    @Override
    public String getName() {
        return "Bubble Sort";
    }
}
