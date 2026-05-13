package inspection.model;

public class Edge {
    private String from;
    private String to;
    private int weight;

    public Edge(String from, String to, int weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public int getWeight() {
        return weight;
    }

    /**
     * Given one endpoint, return the other endpoint.
     */
    public String getNeighbor(String node) {
        if (node.equals(from)) {
            return to;
        }
        return from;
    }
}
