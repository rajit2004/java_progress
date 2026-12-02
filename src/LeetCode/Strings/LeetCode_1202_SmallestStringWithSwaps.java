package LeetCode.Strings;

import java.util.*;

public class LeetCode_1202_SmallestStringWithSwaps {

    public static void main(String[] args) {
        String s = "dcab";
        List<List<Integer>> pairs = List.of(List.of(0, 3), List.of(1, 2));
        System.out.println(smallestStringBfs(s, pairs));
        System.out.println(smallestStringUnionFind(s, pairs));
        System.out.println(smallestStringUnionFindCounting(s, pairs));

        String s2 = "cba";
        List<List<Integer>> pairs2 = List.of(List.of(0, 1), List.of(1, 2));
        System.out.println(smallestStringBfs(s2, pairs2));
        System.out.println(smallestStringUnionFind(s2, pairs2));
        System.out.println(smallestStringUnionFindCounting(s2, pairs2));
    }

    /* Approach 1: BFS over the swap graph, sort each component
       Build an undirected graph from the pairs. Run BFS from each unvisited
       index; every node reached is in the same component. Collect its
       indices and characters, sort both ascending, then write the j-th
       smallest character back into the j-th smallest index. Since any
       permutation within a connected component is reachable via swaps, this
       gives the lexicographically smallest result.
       Example: s = "dcab", pairs = [[0,3],[1,2]]
                comp {0,3} chars {d,b} -> sorted {b,d} -> indices 0,3 -> "bcad"
                comp {1,2} chars {c,a} -> sorted {a,c} -> indices 1,2 -> "bacd"
                result "bacd".
    */
    static String smallestStringBfs(String s, List<List<Integer>> pairs) {
        int n = s.length();
        List<List<Integer>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());

        for (List<Integer> p : pairs) {
            int u = p.get(0), v = p.get(1);
            g.get(u).add(v);
            g.get(v).add(u);
        }

        boolean[] visited = new boolean[n];
        char[] result = s.toCharArray();

        for (int i = 0; i < n; i++) {
            if (visited[i]) continue;

            List<Integer> indices = new ArrayList<>();
            List<Character> chars = new ArrayList<>();
            Deque<Integer> q = new ArrayDeque<>();
            q.offer(i);
            visited[i] = true;

            while (!q.isEmpty()) {
                int cur = q.poll();
                indices.add(cur);
                chars.add(s.charAt(cur));

                for (int nb : g.get(cur)) {
                    if (!visited[nb]) {
                        visited[nb] = true;
                        q.offer(nb);
                    }
                }
            }

            Collections.sort(indices);
            Collections.sort(chars);

            for (int j = 0; j < indices.size(); j++) {
                result[indices.get(j)] = chars.get(j);
            }
        }

        return new String(result);
    }

    /* Approach 2: Union-Find components, then sort each component
       Instead of building a graph and doing BFS, union each pair directly
       with a disjoint-set. After processing all pairs, group every index by
       its root, sort each group's indices and characters ascending, and
       write the sorted characters back. Cleaner than BFS and no adjacency
       lists needed.
       Example: s = "dcab", pairs = [[0,3],[1,2]] -> "bacd" (same as
       Approach 1).
    */
    static String smallestStringUnionFind(String s, List<List<Integer>> pairs) {
        int n = s.length();
        UnionFind uf = new UnionFind(n);

        for (List<Integer> p : pairs) {
            uf.unite(p.get(0), p.get(1));
        }

        Map<Integer, List<Integer>> components = new HashMap<>();
        for (int i = 0; i < n; i++) {
            components.computeIfAbsent(uf.findset(i), k -> new ArrayList<>()).add(i);
        }

        char[] result = s.toCharArray();
        for (List<Integer> idx : components.values()) {
            List<Character> chars = new ArrayList<>();
            for (int i : idx) chars.add(s.charAt(i));

            Collections.sort(idx);
            Collections.sort(chars);

            for (int j = 0; j < idx.size(); j++) {
                result[idx.get(j)] = chars.get(j);
            }
        }

        return new String(result);
    }

    /* Approach 3: Union-Find + per-component counting sort (optimal)
       Same union-find as Approach 2, but each component is represented as
       a 26-int frequency array instead of a sorted list. Build the
       frequencies by walking every index once, then for each component
       write the characters back in ascending order using the frequency
       table. Replaces the O(L log L) sort per component with O(L + 26).
       Example: s = "dcab", pairs = [[0,3],[1,2]] -> "bacd" (same as
       Approaches 1 and 2).
    */
    static String smallestStringUnionFindCounting(String s, List<List<Integer>> pairs) {
        int n = s.length();
        UnionFind uf = new UnionFind(n);

        for (List<Integer> p : pairs) {
            uf.unite(p.get(0), p.get(1));
        }

        // componentId -> indices, in insertion order.
        Map<Integer, List<Integer>> components = new HashMap<>();
        // componentId -> 26-slot char frequency.
        Map<Integer, int[]> freq = new HashMap<>();

        for (int i = 0; i < n; i++) {
            int root = uf.findset(i);
            components.computeIfAbsent(root, k -> new ArrayList<>()).add(i);
            freq.computeIfAbsent(root, k -> new int[26])[s.charAt(i) - 'a']++;
        }

        char[] result = new char[n];

        for (int root : components.keySet()) {
            List<Integer> idx = components.get(root);
            int[] f = freq.get(root);

            int p = 0;
            for (int c = 0; c < 26; c++) {
                while (f[c]-- > 0) {
                    result[idx.get(p++)] = (char) ('a' + c);
                }
            }
        }

        return new String(result);
    }

    static class UnionFind {
        private final int[] parent;
        private final int[] size;

        UnionFind(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int findset(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]];
                x = parent[x];
            }
            return x;
        }

        void unite(int x, int y) {
            x = findset(x);
            y = findset(y);
            if (x == y) return;

            if (size[x] < size[y]) { int t = x; x = y; y = t; }
            parent[y] = x;
            size[x] += size[y];
        }
    }
}

/* Complexity Analysis
   Let n = s.length(), p = pairs.size(), and alpha(n) be the inverse-
   Ackermann function (effectively a small constant).

   Approach 1: BFS over the swap graph, sort each component
     Time : O(n + p + n log n)  - build graph O(n + p), BFS O(n + p),
            sorting each component: sum of L_i log L_i <= n log n.
     Space: O(n + p)  - adjacency lists, visited[], and per-component lists.
     Key Observation: any permutation of characters within a connected
            component is reachable by a sequence of swaps, so sorting the
            component's characters and writing them back at its sorted
            indices produces the lexicographically smallest arrangement.

   Approach 2: Union-Find components, then sort each component
     Time : O(p alpha(n) + n log n)  - p union operations, then sort per
            component.
     Space: O(n)  - union-find arrays plus per-component index lists; no
            adjacency lists.
     Key Observation: BFS and union-find compute the same equivalence classes;
            union-find avoids the adjacency-list build entirely and is
            therefore leaner and faster on dense pair sets.

   Approach 3: Union-Find + per-component counting sort (recommended)
     Time : O(p alpha(n) + n + 26 * k)  - p union operations, one pass to
            build component lists and frequencies, then a linear write per
            component (k = number of components).
     Space: O(n + 26 * k)  - union-find arrays plus index lists and a 26-int
            frequency table per component.
     Key Observation: since characters are limited to 'a'..'z', the per-
            component sort can be replaced with a counting sort, dropping the
            log factor and making the algorithm effectively linear in n.
*/

