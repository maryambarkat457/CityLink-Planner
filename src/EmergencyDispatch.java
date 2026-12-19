import java.util.*;

/** Module 5: Emergency Dispatch (Dijkstra). */
public class EmergencyDispatch {

    static final double INF = Double.POSITIVE_INFINITY;

    static class Result {
        double[] dist;
        int[] parent;
    }

    public static void run(CityGraph g) {
        while (true) {
            System.out.println("\n--- MODULE 5: EMERGENCY DISPATCH (Dijkstra) ---");
            System.out.println("  1. Send an ambulance to an emergency");
            System.out.println("  0. Back to main menu");
            int c = In.choice("Choose: ", 0, 1);
            if (c == 0) return;
            dispatch(g);
        }
    }

    /** Dijkstra from src. closed[u][v] = true means that road is closed (null = none closed). */
    static Result dijkstra(CityGraph g, int src, boolean[][] closed) {
        int n = g.n();
        Result r = new Result();
        r.dist = new double[n];
        r.parent = new int[n];
        Arrays.fill(r.dist, INF);
        Arrays.fill(r.parent, -1);
        boolean[] done = new boolean[n];
        MinHeap heap = new MinHeap(n);
        r.dist[src] = 0;
        heap.insert(0, src);
        while (!heap.isEmpty()) {
            int u = heap.extractMin();
            if (done[u]) continue;
            done[u] = true;
            for (CityGraph.Edge e : g.adj.get(u)) {
                if (closed != null && closed[u][e.to]) continue;
                double nd = r.dist[u] + e.km;
                if (nd < r.dist[e.to]) {
                    r.dist[e.to] = nd;
                    r.parent[e.to] = u;
                    heap.insert(nd, e.to);
                }
            }
        }
        return r;
    }

    /** Index of the nearest reachable hospital, or -1. */
    private static int nearestHospital(CityGraph g, Result r) {
        int best = -1;
        for (int i = 0; i < g.n(); i++)
            if (g.at(i).isHospital() && r.dist[i] < INF && (best == -1 || r.dist[i] < r.dist[best]))
                best = i;
        return best;
    }

    /** Route from the hospital to the emergency, e.g. "A -> B -> C : 6.4 km". */
    private static String route(CityGraph g, Result r, int hospital) {
        StringBuilder sb = new StringBuilder();
        // The search started at the emergency, so following parents from the hospital leads to it.
        for (int v = hospital; v != -1; v = r.parent[v]) {
            if (sb.length() > 0) sb.append(" -> ");
            sb.append(g.at(v).name);
        }
        return sb + " : " + String.format("%.1f", r.dist[hospital]) + " km";
    }

    private static void dispatch(CityGraph g) {
        boolean hasHospital = false;
        for (Location l : g.locations) if (l.isHospital()) hasHospital = true;
        if (!hasHospital) { System.out.println("  There is no hospital in the city."); return; }

        Location em = In.location(g, "Emergency location");
        if (em == null) return;

        Result base = dijkstra(g, em.index, null);
        int h = nearestHospital(g, base);
        if (h == -1) {
            System.out.println("  No route: " + em.name + " cannot be reached from any hospital.");
            return;
        }
        System.out.println("  Nearest hospital: " + g.at(h).name);
        System.out.println("  Route: " + route(g, base, h));

        boolean[][] closed = new boolean[g.n()][g.n()];
        while (In.yes("\n  Close a road and check the new route?")) {
            Location a = In.location(g, "Road to close - first location");
            if (a == null) break;
            Location b = In.location(g, "Road to close - second location");
            if (b == null) break;
            if (g.roadBetween(a, b) == null) {
                System.out.println("  There is no road between these two locations.");
                continue;
            }
            closed[a.index][b.index] = closed[b.index][a.index] = true;
            System.out.println("  Road " + a.name + " <-> " + b.name + " is now CLOSED.");

            Result now = dijkstra(g, em.index, closed);
            int h2 = nearestHospital(g, now);
            if (h2 == -1) {
                System.out.println("  WARNING: with the closed road(s), " + em.name
                        + " cannot be reached from any hospital!");
                continue;
            }
            System.out.println("  New nearest hospital: " + g.at(h2).name);
            System.out.println("  New route: " + route(g, now, h2));
            double diff = now.dist[h2] - base.dist[h];
            if (diff > 1e-9) System.out.printf("  This is %.1f km longer than before.%n", diff);
            else System.out.println("  The route is not longer - the closed road was not needed.");
        }
        System.out.println("  (Roads were closed only for this test. The city map is unchanged.)");
    }
}
