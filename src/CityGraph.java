import java.io.*;
import java.util.*;

/**
 * The city: locations (nodes) and roads (edges).
 * Stored as an adjacency list AND an adjacency matrix. Both are rebuilt from the
 * list of roads every time something changes, so they always agree.
 */
public class CityGraph {

    /** One entry of the adjacency list: "you can go to 'to', it is 'km' away". */
    public static class Edge {
        public int to;
        public double km;
        Edge(int to, double km) { this.to = to; this.km = km; }
    }

    public static final int TABLE_SIZE = 17;

    public ArrayList<Location> locations = new ArrayList<>();
    public ArrayList<Road> roads = new ArrayList<>();
    public HashTable table = new HashTable(TABLE_SIZE);
    public ArrayList<ArrayList<Edge>> adj = new ArrayList<>();   // adjacency list
    public double[][] matrix = new double[0][0];                 // adjacency matrix (0 = no road)

    public int n() { return locations.size(); }
    public int m() { return roads.size(); }
    public Location at(int i) { return locations.get(i); }

    /** Look up a location by name using the hash table (name -> Location with its index). */
    public Location find(String name) { return table.get(name); }

    // ---------------------------------------------------------------- loading
    public void load(String path) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(path));
        try {
            String[] first = nextLine(br).split("\\s+");
            int nLoc = Integer.parseInt(first[0]);
            int nRoad = Integer.parseInt(first[1]);

            for (int i = 0; i < nLoc; i++) {
                String[] t = nextLine(br).split("\\s+");
                if (!addLocation(t[0], Character.toUpperCase(t[1].charAt(0))))
                    throw new IOException("Location written twice: " + t[0]);
            }
            for (int i = 0; i < nRoad; i++) {
                String[] t = nextLine(br).split("\\s+");
                // The file uses names, so the hash table turns each name into a graph index.
                Location a = find(t[0]), b = find(t[1]);
                if (a == null || b == null)
                    throw new IOException("Road uses an unknown location: " + t[0] + " / " + t[1]);
                if (!addRoad(a, b, Double.parseDouble(t[2])))
                    throw new IOException("Bad or repeated road: " + t[0] + " - " + t[1]);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            throw new IOException("Format problem in the file (" + e.getMessage() + ")");
        } finally {
            br.close();
        }
    }

    private String nextLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) return line;
        }
        throw new IOException("The file ended too early.");
    }

    // ------------------------------------------------------------ locations
    public boolean addLocation(String name, char type) {
        if (table.get(name) != null) return false;
        Location l = new Location(name, type);
        l.index = locations.size();
        locations.add(l);
        table.put(l);
        rebuild();
        return true;
    }

    /** Deletes a location and every road that touches it. Returns how many roads were removed. */
    public int deleteLocation(Location l) {
        int removed = 0;
        for (int i = roads.size() - 1; i >= 0; i--) {
            Road r = roads.get(i);
            if (r.a == l || r.b == l) { roads.remove(i); removed++; }
        }
        locations.remove(l);
        table.clear();
        for (int i = 0; i < locations.size(); i++) {      // give new indices, refill the table
            locations.get(i).index = i;
            table.put(locations.get(i));
        }
        rebuild();
        return removed;
    }

    // ---------------------------------------------------------------- roads
    public Road roadBetween(Location a, Location b) {
        for (Road r : roads)
            if ((r.a == a && r.b == b) || (r.a == b && r.b == a)) return r;
        return null;
    }

    /** Adds a road. Returns false for a road to itself, a repeated road or a bad length. */
    public boolean addRoad(Location a, Location b, double km) {
        if (a == b || km <= 0 || roadBetween(a, b) != null) return false;
        roads.add(new Road(a, b, km));
        rebuild();
        return true;
    }

    public boolean removeRoad(Location a, Location b) {
        Road r = roadBetween(a, b);
        if (r == null) return false;
        roads.remove(r);
        rebuild();
        return true;
    }

    /** Rebuilds the adjacency list and the adjacency matrix from the road list. */
    public void rebuild() {
        int n = locations.size();
        adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        matrix = new double[n][n];
        for (Road r : roads) {
            int u = r.a.index, v = r.b.index;
            adj.get(u).add(new Edge(v, r.km));
            adj.get(v).add(new Edge(u, r.km));
            matrix[u][v] = r.km;
            matrix[v][u] = r.km;
        }
    }

    // -------------------------------------------------------------- helpers
    /** Prints "0=Name  1=Name ..." so the number tables are easy to read. */
    public void printLegend() {
        System.out.println("  Location numbers:");
        for (int i = 0; i < n(); i++) {
            System.out.printf("   %2d = %-20s", i, at(i).name);
            if (i % 3 == 2 || i == n() - 1) System.out.println();
        }
    }

    public void printLocationList() {
        System.out.println("  All locations:");
        for (int i = 0; i < n(); i++)
            System.out.printf("   %2d. %-20s (%s)%n", i, at(i).name, at(i).typeName());
    }
}
