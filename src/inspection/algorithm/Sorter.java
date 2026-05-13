package inspection.algorithm;

import inspection.model.Location;

/**
 * Interface for sorting algorithms.
 * Demonstrates polymorphism: different algorithms share a common interface.
 */
public interface Sorter {

    /**
     * Sort the array of locations in-place using the algorithm's specific strategy.
     */
    void sort(Location[] data);

    /**
     * Return the name of this sorting algorithm.
     */
    String getName();
}
