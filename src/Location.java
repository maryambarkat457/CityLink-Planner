/** One place in the city (sector, hospital, market, university ...). */
public class Location {
    public String name;
    public char type;      // 'H' = hospital, 'N' = normal
    public int index;      // position in the graph (0, 1, 2, ...)

    public Location(String name, char type) {
        this.name = name;
        this.type = type;
    }

    public boolean isHospital() {
        return type == 'H';
    }

    public String typeName() {
        return isHospital() ? "Hospital" : "Normal";
    }

    @Override
    public String toString() {
        return name;
    }
}
