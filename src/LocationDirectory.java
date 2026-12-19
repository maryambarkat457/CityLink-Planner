/** Module 1: Location Directory (Hashing). */
public class LocationDirectory {

    public static void run(CityGraph g) {
        while (true) {
            System.out.println("\n--- MODULE 1: LOCATION DIRECTORY (Hashing) ---");
            System.out.println("  1. Search a location by name");
            System.out.println("  2. Add a new location");
            System.out.println("  3. Delete a location");
            System.out.println("  4. Display the hash table");
            System.out.println("  0. Back to main menu");
            int c = In.choice("Choose: ", 0, 4);
            if (c == 0) return;
            if (c == 1) search(g);
            else if (c == 2) add(g);
            else if (c == 3) delete(g);
            else g.table.display();
        }
    }

    private static void search(CityGraph g) {
        Location l = In.location(g, "Location to search");
        if (l == null) return;
        System.out.println("  Name   : " + l.name);
        System.out.println("  Type   : " + l.typeName());
        System.out.println("  Number : " + l.index + "   (hash bucket " + g.table.hash(l.name) + ")");
        java.util.ArrayList<CityGraph.Edge> edges = g.adj.get(l.index);
        if (edges.isEmpty()) {
            System.out.println("  Roads  : none (this location is not connected to any road)");
        } else {
            System.out.println("  Roads  : " + edges.size());
            for (CityGraph.Edge e : edges)
                System.out.printf("     %s <-> %s : %.1f km%n", l.name, g.at(e.to).name, e.km);
        }
    }

    private static void add(CityGraph g) {
        String name = In.clean(In.line("New location name (Enter = cancel): "));
        if (name.isEmpty()) return;
        if (g.find(name) != null) {
            System.out.println("  A location with this name already exists.");
            return;
        }
        String t;
        do {
            t = In.line("Type - H for hospital, N for normal: ").toUpperCase();
        } while (!t.equals("H") && !t.equals("N"));
        g.addLocation(name, t.charAt(0));
        System.out.println("  Added '" + name + "'. It has no roads yet - add them in Module 2.");
    }

    private static void delete(CityGraph g) {
        Location l = In.location(g, "Location to delete");
        if (l == null) return;
        if (!In.yes("  Delete " + l.name + " and all its roads?")) {
            System.out.println("  Cancelled.");
            return;
        }
        int removed = g.deleteLocation(l);
        System.out.println("  Deleted. " + removed + " road(s) that touched it were removed too.");
    }
}
