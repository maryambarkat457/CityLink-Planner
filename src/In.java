import java.util.Scanner;

/** Small helper for reading what the user types (with checking). */
public class In {
    private static final Scanner sc = new Scanner(System.in);

    public static String line(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) {          // input finished (e.g. Ctrl+D)
            System.out.println();
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    public static int choice(String prompt, int min, int max) {
        while (true) {
            String s = line(prompt);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException e) { /* ask again */ }
            System.out.println("  Please type a number from " + min + " to " + max + ".");
        }
    }

    public static double positive(String prompt) {
        while (true) {
            String s = line(prompt);
            try {
                double v = Double.parseDouble(s);
                if (v > 0) return v;
            } catch (NumberFormatException e) { /* ask again */ }
            System.out.println("  Please type a number bigger than 0 (example: 2.5).");
        }
    }

    public static boolean yes(String question) {
        return line(question + " (y/n): ").toLowerCase().startsWith("y");
    }

    /** Spaces become underscores, so "Main Market" works like "Main_Market". */
    public static String clean(String s) {
        return s.trim().replace(' ', '_');
    }

    /** Asks for a location name until it exists. Enter alone cancels (returns null). "?" lists all. */
    public static Location location(CityGraph g, String prompt) {
        while (true) {
            String s = line(prompt + " (? = list all, Enter = cancel): ");
            if (s.isEmpty()) return null;
            if (s.equals("?")) { g.printLocationList(); continue; }
            Location l = g.find(clean(s));
            if (l != null) return l;
            System.out.println("  '" + s + "' is not in the city. Check the spelling.");
        }
    }
}
