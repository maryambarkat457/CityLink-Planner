import java.io.File;
import java.io.IOException;

/**
 * CityLink - Smart City Network Planner
 * Data Structures Lab (CS 216L) mini project.
 * Run Main.java from the project folder so that data/city.txt can be found.
 */
public class Main {

    static final String PROJECT_NAME = "CityLink-Planner";

    public static void main(String[] args) {
        CityGraph city = new CityGraph();
        String[] places = {"data/city.txt", "city.txt"};
        boolean loaded = false;
        for (String p : places) {
            if (new File(p).exists()) {
                try {
                    city.load(p);
                    System.out.println("Loaded " + city.n() + " locations and " + city.m()
                            + " roads from " + p);
                    loaded = true;
                } catch (IOException e) {
                    System.out.println("Could not read " + p + ": " + e.getMessage());
                }
                break;
            }
        }
        if (!loaded) {
            System.out.println("city.txt was not found. Put it in the 'data' folder and run again.");
            return;
        }

        while (true) {
            System.out.println("\n==========================================");
            System.out.println("   " + PROJECT_NAME + " - Smart City Network Planner");
            System.out.println("==========================================");
            System.out.println("  1. Location Directory   (Hashing)");
            System.out.println("  2. City Map             (Graph)");
            System.out.println("  3. Network Check        (BFS / DFS)");
            System.out.println("  4. Fibre Network        (Kruskal / Prim)");
            System.out.println("  5. Emergency Dispatch   (Dijkstra)");
            System.out.println("  6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("  0. Exit");
            int c = In.choice("Choose a module: ", 0, 6);
            switch (c) {
                case 1: LocationDirectory.run(city); break;
                case 2: CityMap.run(city); break;
                case 3: NetworkCheck.run(city); break;
                case 4: FibrePlanner.run(city); break;
                case 5: EmergencyDispatch.run(city); break;
                case 6: FireStationPlanner.run(city); break;
                default:
                    System.out.println("Goodbye!");
                    return;
            }
        }
    }
}
