import java.util.*;

/** Module 6: Fire Station Planner (Floyd-Warshall). */
public class FireStationPlanner {

    static final double INF = Double.POSITIVE_INFINITY;

    private static double[][] dist;
    private static int[][] next;     // next[i][j] = first stop on the shortest way from i to j

    /** Floyd-Warshall: try every location k as a "middle stop" for every pair (i, j). */
    private static void compute(CityGraph g) {
        int n = g.n();
        dist = new double[n][n];
        next = new int[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], INF);
            Arrays.fill(next[i], -1);
            dist[i][i] = 0;
            next[i][i] = i;
        }
        for (Road r : g.roads) {
            int u = r.a.index, v = r.b.index;
            dist[u][v] = dist[v][u] = r.km;
            next[u][v] = v;
            next[v][u] = u;
        }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        next[i][j] = next[i][k];
                    }
    }

    public static void run(CityGraph g) {
        while (true) {
            System.out.println("\n--- MODULE 6: FIRE STATION PLANNER (Floyd-Warshall) ---");
            System.out.println("  1. Shortest distance table (all pairs)");
            System.out.println("  2. Shortest path between two locations");
            System.out.println("  3. Recommend the best place for a fire station");
            System.out.println("  0. Back to main menu");
            int c = In.choice("Choose: ", 0, 3);
            if (c == 0) return;
            if (g.n() == 0) { System.out.println("  The city is empty."); continue; }
            compute(g);
            if (c == 1) table(g);
            else if (c == 2) path(g);
            else recommend(g);
        }
    }

    private static void table(CityGraph g) {
        System.out.println("  SHORTEST DISTANCES in km (INF = no route)");
        g.printLegend();
        System.out.print("\n      ");
        for (int j = 0; j < g.n(); j++) System.out.printf("%5d ", j);
        System.out.println();
        for (int i = 0; i < g.n(); i++) {
            System.out.printf("  %2d |", i);
            for (int j = 0; j < g.n(); j++) {
                if (dist[i][j] == INF) System.out.print("  INF ");
                else System.out.printf("%5.1f ", dist[i][j]);
            }
            System.out.println();
        }
    }

    private static void path(CityGraph g) {
        Location a = In.location(g, "From");
        if (a == null) return;
        Location b = In.location(g, "To");
        if (b == null) return;
        if (dist[a.index][b.index] == INF) {
            System.out.println("  No route exists between " + a.name + " and " + b.name + ".");
            return;
        }
        StringBuilder sb = new StringBuilder(a.name);
        for (int v = a.index; v != b.index; ) {
            v = next[v][b.index];
            sb.append(" -> ").append(g.at(v).name);
        }
        System.out.printf("  %s : %.1f km%n", sb, dist[a.index][b.index]);
    }

    private static void recommend(CityGraph g) {
        int n = g.n();
        double[] farthest = new double[n];
        int[] farName = new int[n];
        for (int i = 0; i < n; i++) {
            farthest[i] = 0;
            for (int j = 0; j < n; j++) {
                if (j != i && dist[i][j] > farthest[i]) { farthest[i] = dist[i][j]; farName[i] = j; }
            }
        }
        for (int i = 0; i < n; i++) {
            if (farthest[i] == INF) {
                System.out.println("  The city is NOT fully connected, so no location can reach every other one.");
                System.out.println("  Connect the separate areas first (see Module 3), then try again.");
                return;
            }
        }
        System.out.println("  Farthest distance from each location:");
        int best = 0;
        for (int i = 0; i < n; i++) {
            System.out.printf("   %-20s %5.1f km  (farthest: %s)%n", g.at(i).name, farthest[i],
                    n > 1 ? g.at(farName[i]).name : "-");
            if (farthest[i] < farthest[best]) best = i;
        }
        System.out.println("\n  RECOMMENDED fire station location: " + g.at(best).name);
        System.out.printf("  From there, every location is at most %.1f km away.%n", farthest[best]);
    }
}
