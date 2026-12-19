import java.util.*;

/** Module 3: Network Check (BFS and DFS). */
public class NetworkCheck {

    public static void run(CityGraph g) {
        while (true) {
            System.out.println("\n--- MODULE 3: NETWORK CHECK (BFS / DFS) ---");
            System.out.println("  1. BFS order from a location");
            System.out.println("  2. DFS order from a location");
            System.out.println("  3. Is the whole city connected? (list separate areas)");
            System.out.println("  4. Fewest roads between two locations");
            System.out.println("  0. Back to main menu");
            int c = In.choice("Choose: ", 0, 4);
            if (c == 0) return;
            if (g.n() == 0) { System.out.println("  The city is empty."); continue; }
            if (c == 1) showOrder(g, true);
            else if (c == 2) showOrder(g, false);
            else if (c == 3) checkConnected(g);
            else fewestRoads(g);
        }
    }

    // BFS: visit nearest locations first, using a queue.
    static ArrayList<Integer> bfs(CityGraph g, int start) {
        ArrayList<Integer> order = new ArrayList<>();
        boolean[] seen = new boolean[g.n()];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        seen[start] = true;
        queue.add(start);
        while (!queue.isEmpty()) {
            int u = queue.poll();
            order.add(u);
            for (CityGraph.Edge e : g.adj.get(u)) {
                if (!seen[e.to]) { seen[e.to] = true; queue.add(e.to); }
            }
        }
        return order;
    }

    // DFS: go as deep as possible, then come back (recursion).
    static ArrayList<Integer> dfs(CityGraph g, int start) {
        ArrayList<Integer> order = new ArrayList<>();
        dfsVisit(g, start, new boolean[g.n()], order);
        return order;
    }

    private static void dfsVisit(CityGraph g, int u, boolean[] seen, ArrayList<Integer> order) {
        seen[u] = true;
        order.add(u);
        for (CityGraph.Edge e : g.adj.get(u))
            if (!seen[e.to]) dfsVisit(g, e.to, seen, order);
    }

    private static String names(CityGraph g, ArrayList<Integer> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(g.at(list.get(i)).name);
        }
        return sb.toString();
    }

    private static void showOrder(CityGraph g, boolean isBfs) {
        Location s = In.location(g, "Start location");
        if (s == null) return;
        ArrayList<Integer> order = isBfs ? bfs(g, s.index) : dfs(g, s.index);
        System.out.println("  " + (isBfs ? "BFS" : "DFS") + " order: " + names(g, order));
        if (order.size() < g.n())
            System.out.println("  (Only " + order.size() + " of " + g.n()
                    + " locations can be reached from here.)");
    }

    /** Splits the city into separate areas (connected components). */
    static ArrayList<ArrayList<Integer>> areas(CityGraph g) {
        ArrayList<ArrayList<Integer>> result = new ArrayList<>();
        boolean[] done = new boolean[g.n()];
        for (int i = 0; i < g.n(); i++) {
            if (done[i]) continue;
            ArrayList<Integer> area = bfs(g, i);
            for (int v : area) done[v] = true;
            result.add(area);
        }
        return result;
    }

    private static void checkConnected(CityGraph g) {
        ArrayList<ArrayList<Integer>> list = areas(g);
        if (list.size() == 1) {
            System.out.println("  YES - every location can be reached from every other location.");
            return;
        }
        System.out.println("  NO - the city is split into " + list.size() + " separate areas:");
        for (int i = 0; i < list.size(); i++) {
            StringBuilder sb = new StringBuilder();
            for (int v : list.get(i)) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(g.at(v).name);
            }
            System.out.println("   Area " + (i + 1) + " (" + list.get(i).size() + " locations): " + sb);
        }
    }

    private static void fewestRoads(CityGraph g) {
        Location a = In.location(g, "From");
        if (a == null) return;
        Location b = In.location(g, "To");
        if (b == null) return;
        int n = g.n();
        int[] hops = new int[n], parent = new int[n];
        Arrays.fill(hops, -1);
        Arrays.fill(parent, -1);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        hops[a.index] = 0;
        queue.add(a.index);
        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (CityGraph.Edge e : g.adj.get(u)) {
                if (hops[e.to] == -1) {
                    hops[e.to] = hops[u] + 1;
                    parent[e.to] = u;
                    queue.add(e.to);
                }
            }
        }
        if (hops[b.index] == -1) {
            System.out.println("  No route exists between " + a.name + " and " + b.name + ".");
            return;
        }
        ArrayList<Integer> path = new ArrayList<>();
        for (int v = b.index; v != -1; v = parent[v]) path.add(0, v);
        System.out.println("  Fewest roads: " + hops[b.index]);
        System.out.println("  Route: " + names(g, path));
    }
}
