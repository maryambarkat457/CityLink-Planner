import java.util.ArrayList;

/** Module 2: City Map (Graph Representation). */
public class CityMap {

    public static void run(CityGraph g) {
        while (true) {
            System.out.println("\n--- MODULE 2: CITY MAP (Graph) ---");
            System.out.println("  1. Show adjacency list");
            System.out.println("  2. Show adjacency matrix");
            System.out.println("  3. Add a road");
            System.out.println("  4. Remove a road");
            System.out.println("  5. City statistics");
            System.out.println("  0. Back to main menu");
            int c = In.choice("Choose: ", 0, 5);
            if (c == 0) return;
            if (c == 1) showList(g);
            else if (c == 2) showMatrix(g);
            else if (c == 3) addRoad(g);
            else if (c == 4) removeRoad(g);
            else stats(g);
        }
    }

    static void showList(CityGraph g) {
        System.out.println("  ADJACENCY LIST  (location -> neighbour(km), ...)");
        for (int i = 0; i < g.n(); i++) {
            StringBuilder sb = new StringBuilder();
            for (CityGraph.Edge e : g.adj.get(i)) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(g.at(e.to).name).append("(").append(e.km).append(")");
            }
            System.out.printf("  %2d %-20s -> %s%n", i, g.at(i).name, sb.length() == 0 ? "(no roads)" : sb);
        }
    }

    static void showMatrix(CityGraph g) {
        System.out.println("  ADJACENCY MATRIX  (km, '-' = no direct road)");
        g.printLegend();
        System.out.print("\n      ");
        for (int j = 0; j < g.n(); j++) System.out.printf("%5d ", j);
        System.out.println();
        for (int i = 0; i < g.n(); i++) {
            System.out.printf("  %2d |", i);
            for (int j = 0; j < g.n(); j++) {
                if (g.matrix[i][j] == 0) System.out.print("    - ");
                else System.out.printf("%5.1f ", g.matrix[i][j]);
            }
            System.out.println();
        }
    }

    private static void addRoad(CityGraph g) {
        Location a = In.location(g, "First location");
        if (a == null) return;
        Location b = In.location(g, "Second location");
        if (b == null) return;
        if (a == b) { System.out.println("  A road must join two different locations."); return; }
        if (g.roadBetween(a, b) != null) { System.out.println("  These two already have a road."); return; }
        double km = In.positive("Road length in km: ");
        g.addRoad(a, b, km);
        System.out.println("  Road added: " + a.name + " <-> " + b.name + " : " + km + " km");
    }

    private static void removeRoad(CityGraph g) {
        Location a = In.location(g, "First location");
        if (a == null) return;
        Location b = In.location(g, "Second location");
        if (b == null) return;
        if (g.removeRoad(a, b)) System.out.println("  Road removed: " + a.name + " <-> " + b.name);
        else System.out.println("  There is no road between these two locations.");
    }

    private static void stats(CityGraph g) {
        System.out.println("  Number of locations : " + g.n());
        System.out.println("  Number of roads     : " + g.m());
        if (g.n() == 0) return;
        int max = 0;
        for (int i = 0; i < g.n(); i++) max = Math.max(max, g.adj.get(i).size());
        ArrayList<String> busiest = new ArrayList<>();
        for (int i = 0; i < g.n(); i++)
            if (g.adj.get(i).size() == max) busiest.add(g.at(i).name);
        System.out.println("  Busiest junction    : " + String.join(", ", busiest)
                + "  (" + max + " roads" + (busiest.size() > 1 ? " each, a tie" : "") + ")");
    }
}
