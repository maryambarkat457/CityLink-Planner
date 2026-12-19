import java.util.*;

/** Module 4: Fibre Network Planner (Kruskal and Prim). */
public class FibrePlanner {

    public static void run(CityGraph g) {
        while (true) {
            System.out.println("\n--- MODULE 4: FIBRE NETWORK PLANNER (Kruskal / Prim) ---");
            System.out.println("  1. Kruskal's algorithm");
            System.out.println("  2. Prim's algorithm");
            System.out.println("  3. Run both and compare totals");
            System.out.println("  0. Back to main menu");
            int c = In.choice("Choose: ", 0, 3);
            if (c == 0) return;
            if (g.n() == 0) { System.out.println("  The city is empty."); continue; }
            if (c == 1) kruskal(g);
            else if (c == 2) { Location s = askOffice(g); if (s != null) prim(g, s.index); }
            else both(g);
        }
    }

    private static Location askOffice(CityGraph g) {
        return In.location(g, "Central office (where the cable starts)");
    }

    private static void both(CityGraph g) {
        Location s = askOffice(g);
        if (s == null) return;
        double[] k = kruskal(g);
        double[] p = prim(g, s.index);
        System.out.println("\n  ===== COMPARISON =====");
        System.out.printf("  Kruskal total : %.1f km%n", k[0]);
        System.out.printf("  Prim total    : %.1f km%n", p[0]);
        boolean complete = (int) k[1] == g.n() - 1 && (int) p[1] == g.n();
        if (Math.abs(k[0] - p[0]) < 1e-9) {
            System.out.println("  The totals are the SAME" + (complete ? "." :
                    " (but the city is not fully connected, so these are partial networks)."));
        } else {
            System.out.println("  The totals are DIFFERENT. This happens only when the city is split into"
                    + "\n  areas, because Prim can only reach the area that holds the central office.");
        }
    }

    /** Kruskal: look at roads from shortest to longest, keep a road only if it does not make a loop. */
    static double[] kruskal(CityGraph g) {
        System.out.println("\n  ===== KRUSKAL (Union-Find) =====");
        ArrayList<Road> sorted = new ArrayList<>(g.roads);
        sorted.sort((x, y) -> Double.compare(x.km, y.km));
        DisjointSet ds = new DisjointSet(g.n());
        ArrayList<Road> chosen = new ArrayList<>();
        double total = 0;
        int step = 0;
        for (Road r : sorted) {
            step++;
            String label = String.format("  %2d. %-18s -- %-18s %5.1f km : ", step, r.a.name, r.b.name, r.km);
            if (ds.union(r.a.index, r.b.index)) {
                chosen.add(r);
                total += r.km;
                System.out.println(label + "ACCEPTED (joins two separate groups)");
            } else {
                System.out.println(label + "REJECTED (both ends are already connected - it would make a loop)");
            }
        }
        System.out.println("\n  Roads chosen by Kruskal:");
        for (Road r : chosen)
            System.out.printf("   %-18s -- %-18s %5.1f km%n", r.a.name, r.b.name, r.km);
        System.out.printf("  Total cable length: %.1f km%n", total);
        if (chosen.size() < g.n() - 1)
            System.out.println("  Note: the city is not fully connected, so this is a cable forest, not one network.");
        return new double[]{total, chosen.size()};
    }

    /** Prim: start at the central office and always add the cheapest road leaving the network. */
    static double[] prim(CityGraph g, int start) {
        System.out.println("\n  ===== PRIM (Min-Heap) - central office: " + g.at(start).name + " =====");
        int n = g.n();
        double[] key = new double[n];
        int[] parent = new int[n];
        boolean[] inTree = new boolean[n];
        Arrays.fill(key, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);
        MinHeap heap = new MinHeap(n);
        key[start] = 0;
        heap.insert(0, start);
        double total = 0;
        int reached = 0, step = 0;
        while (!heap.isEmpty()) {
            int u = heap.extractMin();
            if (inTree[u]) continue;           // old, outdated heap entry
            inTree[u] = true;
            reached++;
            if (parent[u] != -1) {
                step++;
                total += key[u];
                System.out.printf("   %2d. %-18s -- %-18s %5.1f km%n",
                        step, g.at(parent[u]).name, g.at(u).name, key[u]);
            }
            for (CityGraph.Edge e : g.adj.get(u)) {
                if (!inTree[e.to] && e.km < key[e.to]) {
                    key[e.to] = e.km;
                    parent[e.to] = u;
                    heap.insert(e.km, e.to);
                }
            }
        }
        System.out.printf("  Total cable length: %.1f km%n", total);
        if (reached < n)
            System.out.println("  Note: only " + reached + " of " + n
                    + " locations are reachable from the central office.");
        return new double[]{total, reached};
    }
}
