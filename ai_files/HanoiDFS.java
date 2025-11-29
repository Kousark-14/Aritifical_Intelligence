import java.util.*;

public class HanoiDFS {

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
            List<List<Integer>> ps = Arrays.asList(a, new ArrayList<>(), new ArrayList<>());
            return new State(ps);
        }

        boolean isGoal(int n, int goalPeg) {
            List<Integer> g = pegs.get(goalPeg);
            if (g.size() != n) return false;
            for (int i = 0; i < n; i++)
