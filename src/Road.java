/** A two-way road between two locations, with its length in km. */
public class Road {
    public Location a, b;
    public double km;

    public Road(Location a, Location b, double km) {
        this.a = a;
        this.b = b;
        this.km = km;
    }
}
