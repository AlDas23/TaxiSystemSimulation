package grp.AlexD.Extras;

import java.util.*;

public class CityMap {
    public final int width, height;
    private final List<Set<Integer>> roads = new ArrayList<>();

    public CityMap(int width, int height, int roadsToRemove, long seed) {
        this.width = width;
        this.height = height;
        for (int i = 0; i < size(); i++) roads.add(new HashSet<>());
        List<int[]> all = new ArrayList<>();
        for (int i = 0; i < size(); i++) {
            if (x(i) < width - 1) all.add(new int[]{i, i + 1});
            if (y(i) < height - 1) all.add(new int[]{i, i + width});
        }
        for (int[] r : all) connect(r[0], r[1]);

        // Remove some roads
        Collections.shuffle(all, new Random(seed));
        for (int[] r : all) {
            if (roadsToRemove == 0) break;
            roads.get(r[0]).remove(r[1]);
            roads.get(r[1]).remove(r[0]);
            if (path(r[0], r[1]) == null) connect(r[0], r[1]);
            else roadsToRemove--;
        }
    }

    private void connect(int a, int b) { roads.get(a).add(b); roads.get(b).add(a); }

    public int size() { return width * height; }
    public int x(int node) { return node % width; }
    public int y(int node) { return node / width; }
    public Set<Integer> neighbours(int node) { return roads.get(node); }

    public List<Integer> path(int from, int to) {
        int[] previous = new int[size()];
        Arrays.fill(previous, -1);
        previous[from] = from;
        Deque<Integer> queue = new ArrayDeque<>(List.of(from));
        while (!queue.isEmpty()) {
            int current = queue.poll();
            if (current == to) {
                LinkedList<Integer> result = new LinkedList<>();
                for (int n = to; n != from; n = previous[n]) result.addFirst(n);
                return result;
            }
            for (int next : roads.get(current)) {
                if (previous[next] == -1) {
                    previous[next] = current;
                    queue.add(next);
                }
            }
        }
        return null;
    }
}
