package inspection.model;

public class Location implements Comparable<Location> {
    private String locationId;
    private int priorityScore;

    public Location(String locationId, int priorityScore) {
        this.locationId = locationId;
        this.priorityScore = priorityScore;
    }

    public String getLocationId() {
        return locationId;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    /**
     * Sorting rule: priority_score descending, then location_id ascending.
     */
    @Override
    public int compareTo(Location other) {
        if (this.priorityScore != other.priorityScore) {
            return other.priorityScore - this.priorityScore;
        }
        return this.locationId.compareTo(other.locationId);
    }

    @Override
    public String toString() {
        return locationId + " (priority: " + priorityScore + ")";
    }
}
