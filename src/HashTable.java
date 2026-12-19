/**
 * Module 1: our own hash table (separate chaining).
 * Key = location name, value = Location object.
 * Names are compared ignoring upper/lower case, so "main_market" finds "Main_Market".
 */
public class HashTable {

    private static class Node {
        Location loc;
        Node next;
        Node(Location loc) { this.loc = loc; }
    }

    private Node[] buckets;
    private int count = 0;

    public HashTable(int capacity) {
        buckets = new Node[capacity];
    }

    /** Our own string hash function (polynomial hash with base 31). */
    public int hash(String key) {
        String k = key.toLowerCase();
        long h = 7;
        for (int i = 0; i < k.length(); i++) {
            h = (h * 31 + k.charAt(i)) % buckets.length;
        }
        return (int) h;
    }

    /** Adds a location. Returns false if the name already exists. */
    public boolean put(Location loc) {
        if (get(loc.name) != null) return false;
        int i = hash(loc.name);
        Node node = new Node(loc);
        if (buckets[i] == null) {
            buckets[i] = node;
        } else {                       // collision: add to the end of the chain
            Node cur = buckets[i];
            while (cur.next != null) cur = cur.next;
            cur.next = node;
        }
        count++;
        return true;
    }

    /** Returns the Location with this name, or null if not found. */
    public Location get(String name) {
        Node cur = buckets[hash(name)];
        while (cur != null) {
            if (cur.loc.name.equalsIgnoreCase(name)) return cur.loc;
            cur = cur.next;
        }
        return null;
    }

    /** Removes a location. Returns true if it was found. */
    public boolean remove(String name) {
        int i = hash(name);
        Node cur = buckets[i], prev = null;
        while (cur != null) {
            if (cur.loc.name.equalsIgnoreCase(name)) {
                if (prev == null) buckets[i] = cur.next;
                else prev.next = cur.next;
                count--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    public void clear() {
        for (int i = 0; i < buckets.length; i++) buckets[i] = null;
        count = 0;
    }

    /** Shows every bucket, the number of collisions and the load factor. */
    public void display() {
        int collisions = 0;
        for (int i = 0; i < buckets.length; i++) {
            System.out.printf("  [%2d] ", i);
            if (buckets[i] == null) {
                System.out.println("(empty)");
                continue;
            }
            StringBuilder sb = new StringBuilder();
            int len = 0;
            for (Node cur = buckets[i]; cur != null; cur = cur.next) {
                if (len > 0) sb.append(" -> ");
                sb.append(cur.loc.name);
                len++;
            }
            if (len > 1) collisions += len - 1;
            System.out.println(sb + (len > 1 ? "    <-- collision" : ""));
        }
        System.out.println("  --------------------------------------------");
        System.out.println("  Entries stored : " + count);
        System.out.println("  Buckets        : " + buckets.length);
        System.out.println("  Collisions     : " + collisions
                + "  (entries sharing a bucket with an earlier entry)");
        System.out.printf("  Load factor    : %d / %d = %.2f%n", count, buckets.length,
                (double) count / buckets.length);
    }
}
