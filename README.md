# CityLink-Planner - Smart City Network Planner

> Data Structures Lab (CS 216L) - Individual Mini Project
> **Name:** Maryam barkat|  **Roll No:** 28 |  **Language:** Java (Eclipse IDE)

## Description
CityLink-Planner is a console program for a City Development Authority. The city is a **weighted graph**:
locations (sectors, hospitals, markets, the university ...) are nodes and two-way roads with their
length in km are edges. The program helps the Authority to:

1. look up locations quickly (own **hash table**),
2. view and change the road map (**adjacency list + adjacency matrix**),
3. check that every part of the city is reachable (**BFS / DFS**),
4. lay internet cable at the lowest cost (**Kruskal + Union-Find**, **Prim + Min-Heap**),
5. send an ambulance by the shortest route (**Dijkstra**),
6. choose the best place for a new fire station (**Floyd-Warshall**).

The city is loaded from `data/city.txt` (18 locations, 30 roads).

## City graph
![City graph](docs/city_graph.png)

## How to run
**In Eclipse**
1. Download or clone this repository.
2. Eclipse: `File > Open Projects from File System...` > choose the project folder > `Finish`.
   (or create a new Java Project and copy `src/` and `data/` into it)
3. Right-click `src/Main.java` > `Run As > Java Application`.
4. Use the menu in the **Console** tab: type a number and press Enter.

> Run it from the project folder (Eclipse does this by default) so that `data/city.txt` is found.

**From the command line** (needs the JDK)
```
javac -d bin src/*.java
java -cp bin Main
```

## Input file format (`data/city.txt`)
```
<number of locations> <number of roads>
<location name> <H or N>        (one line per location, H = hospital, N = normal)
<from> <to> <distance in km>    (one line per road)
```

## Project structure
| File | What it does |
|------|--------------|
| `Main.java` | main menu with the six modules |
| `HashTable.java` | own hash table (separate chaining, own string hash function) |
| `CityGraph.java` | loads the file, adjacency list + matrix, add/remove locations and roads |
| `MinHeap.java` | own Min-Heap (used by Prim and Dijkstra) |
| `DisjointSet.java` | own Union-Find (used by Kruskal) |
| `LocationDirectory.java` | Module 1 |
| `CityMap.java` | Module 2 |
| `NetworkCheck.java` | Module 3 |
| `FibrePlanner.java` | Module 4 |
| `EmergencyDispatch.java` | Module 5 |
| `FireStationPlanner.java` | Module 6 |
| `Location.java`, `Road.java`, `In.java` | small helper classes |

## Screenshots
| Module | Screenshot |
|--------|-----------|
| 1. Location Directory | ![m1](screenshots/module1_directory.png) |
| 2. City Map | ![m2](screenshots/module2_city_map.png) |
| 3. Network Check | ![m3](screenshots/module3_network_check.png) |
| 4. Fibre Network | ![m4](screenshots/module4_fibre.png) |
| 5. Emergency Dispatch | ![m5](screenshots/module5_dispatch.png) |
| 6. Fire Station Planner | ![m6](screenshots/module6_fire_station.png) |

## Time complexity
V = number of locations, E = number of roads, n = entries in the hash table.

| Algorithm / operation | Time | Notes |
|-----------------------|------|-------|
| Hash table search / add / delete | O(1) average, O(n) worst | chaining; worst case = all names in one bucket |
| Display hash table | O(buckets + n) | |
| Build adjacency list / matrix | O(V + E) / O(V^2) | matrix uses O(V^2) memory |
| Add / remove a road | O(E) | lists are rebuilt after each change |
| BFS and DFS | O(V + E) | adjacency list |
| Connected areas | O(V + E) | BFS from every unvisited location |
| Fewest roads (BFS) | O(V + E) | |
| Kruskal | O(E log E) | sorting dominates; Union-Find is almost O(1) per step |
| Prim (binary Min-Heap) | O(E log V) | |
| Dijkstra (binary Min-Heap) | O(E log V) | nearest hospital: extra O(V) |
| Floyd-Warshall | O(V^3) time, O(V^2) space | three nested loops |
| Best fire station | O(V^2) | farthest distance of every location |
