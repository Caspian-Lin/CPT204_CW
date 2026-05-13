package inspection.data;

import inspection.model.Location;

import java.util.ArrayList;
import java.util.Scanner;

public class DatasetReader {

    /**
     * Read a candidate CSV file and return a Location array.
     * Each call returns a fresh copy so sorting one does not affect others.
     */
    public static Location[] readDataset(String filePath) {
        ArrayList<Location> list = new ArrayList<Location>();
        try {
            Scanner scanner = new Scanner(new java.io.File(filePath));
            if (scanner.hasNextLine()) {
                scanner.nextLine(); // skip header
            }
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                String id = parts[0].trim();
                int score = Integer.parseInt(parts[1].trim());
                list.add(new Location(id, score));
            }
            scanner.close();
        } catch (Exception e) {
            System.out.println("Error reading file: " + filePath);
            e.printStackTrace();
        }
        return list.toArray(new Location[0]);
    }

    /**
     * Return a deep copy of the Location array.
     */
    public static Location[] copyArray(Location[] original) {
        Location[] copy = new Location[original.length];
        for (int i = 0; i < original.length; i++) {
            copy[i] = new Location(original[i].getLocationId(), original[i].getPriorityScore());
        }
        return copy;
    }
}
