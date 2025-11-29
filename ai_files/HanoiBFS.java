import java.util.*;

public class HanoiBFS {

    // ---------- State Representation ----------
    static class State {
        List<List<Integer>> pegs;

        State(List<List<Integer>> pegs) {
            List<List<Integer>> copy = new ArrayList<>();
            for (List<Integer> p : pegs)
                copy.add(Collections.unmodifiableList(new ArrayList<>(p)));
            this.pegs = Collections.unmodifiableList(copy);
        }

        static State initial(int n) {
            List<Integer> a = new ArrayList<>();
            for (int i = 1; i <= n; i++) a.add(i);
            List<List<Integer>> pegs = Arrays.asList(a, new ArrayList<>(), new ArrayList<>());
            return new State(pegs);
        }

        boolean isGoal(int n, int peg) {
            List<Integer> g = pegs.get(peg);
            if (g.size() != n) return false;
            for (int i = 0; i < n; i++)
                if (g.get(i) != i + 1) return false;
            return true;
        }

        boolean isValidMove(int from, int to) {
            if (pegs.get(from).isEmpty()) return false;
            if (from == to) return false;

            int disk = pegs.get(from).get(0);
            return pegs.get(to).isEmpty() || disk < pegs.get(to).get(0);
        }

        State move(int from, int to) {
            List<List<Integer>> copy = new ArrayList<>();
            for (List<Integer> p : pegs) copy.add(new ArrayList<>(p));
            int disk = copy.get(from).remove(0);
            copy.get(to).add(0, disk);
            return new State(copy);
        }

        @Override
        public String toString() {
            return "A=" + pegs.get(0) + "  B=" + pegs.get(1) + "  C=" + pegs.get(2);
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof State)) return false;
            return pegs.equals(((State) o).pegs);
        }

        @Override
        public int hashCode() {
            return pegs.hashCode();
        }
    }

    // Move record
    static class Move {
        int disk, from, to;
        Move(int d, int f, int t) { disk = d; from = f; to = t; }

        public String toString() {
            return "Move disk " + disk + " from " + pegName(from) + " to " + pegName(to);
        }

        private static String pegName(int p) {
            return p == 0 ? "A" : p == 1 ? "B" : "C";
        }
    }

    // Neighbor wrapper
    static class Neighbor {
        State state;
        Move move;
        Neighbor(State s, Move m) { state = s; move = m; }
    }

    static List<Neighbor> getNeighbors(State s) {
        List<Neighbor> result = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i != j && s.isValidMove(i, j)) {
                    int disk = s.pegs.get(i).get(0);
                    result.add(new Neighbor(s.move(i, j), new Move(disk, i, j)));
                }
            }
        }
        return result;
    }

    // ---------- BFS SEARCH ----------
    static List<Move> bfs(State start, int n, int goalPeg) {
        Queue<State> queue = new LinkedList<>();
        Map<State, List<Move>> path = new HashMap<>();
        Set<State> visited = new HashSet<>();

        queue.add(start);
        path.put(start, new ArrayList<>());
        visited.add(start);

        while (!queue.isEmpty()) {
            State cur = queue.poll();
            if (cur.isGoal(n, goalPeg)) return path.get(cur);

            for (Neighbor nb : getNeighbors(cur)) {
                if (!visited.contains(nb.state)) {
                    visited.add(nb.state);
                    List<Move> newPath = new ArrayList<>(path.get(cur));
                    newPath.add(nb.move);
                    path.put(nb.state, newPath);
                    queue.add(nb.state);
                }
            }
        }
        return null;
    }

    // Print path
    static void printSolution(State start, List<Move> moves) {
        State cur = start;
        System.out.println("Start: " + cur);
        int step = 1;

        for (Move m : moves) {
            cur = cur.move(m.from, m.to);
            System.out.println("Step " + step++ + ": " + m + " => " + cur);
        }
        System.out.println("Total moves: " + moves.size());
    }

    public static void main(String[] args) {
        int disks = 3;
        State start = State.initial(disks);

        List<Move> sol = bfs(start, disks, 2);

        System.out.println("=== BFS Solution (Optimal) ===");
        printSolution(start, sol);
    }
}
