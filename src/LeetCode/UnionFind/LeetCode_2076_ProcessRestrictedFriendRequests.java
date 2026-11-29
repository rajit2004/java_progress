package LeetCode.UnionFind;

import java.util.*;
import java.util.stream.*;

public class LeetCode_2076_ProcessRestrictedFriendRequests {

    public static void main(String[] args) {
        int n = 3;
        int[][] restrictions = {{0, 1}};
        int[][] requests = {{0, 2}, {2, 1}};
        System.out.println(Arrays.toString(friendRequestsBitSet(n, restrictions, requests)));
        System.out.println(Arrays.toString(friendRequestsScan(n, restrictions, requests)));

        int n2 = 5;
        int[][] restrictions2 = {{0, 1}, {1, 2}, {2, 3}};
        int[][] requests2 = {{0, 4}, {1, 2}, {3, 1}, {3, 4}};
        System.out.println(Arrays.toString(friendRequestsBitSet(n2, restrictions2, requests2)));
        System.out.println(Arrays.toString(friendRequestsScan(n2, restrictions2, requests2)));
    }

    /* Approach 1: Union-Find + BitSet per component (optimal)
       Each component root r carries two BitSets:
         friends[r] = all nodes currently in r's component
         banned[r]  = all nodes that any member of r's component is
                      restricted against
       For a request (a, b):
         - find the component roots u and v;
         - the merge is allowed iff friends[u] and banned[v] are disjoint
           AND friends[v] and banned[u] are disjoint (the second check is
           covered by the same intersect test after normalising which side
           is merged);
         - if allowed, merge v into u, OR the friends and banned sets.
       A request inside the same component trivially succeeds.
       Example: n = 3, restrictions = [[0,1]], requests = [[0,2],[2,1]]
                0-2: comps {0} vs {2}, banned sets disjoint -> allow
                2-1: comps {0,2} vs {1}, 0 is restricted with 1 -> deny
                -> [true, false].
    */
    static boolean[] friendRequestsBitSet(int n, int[][] restrictions, int[][] requests) {
        int[] parent = IntStream.range(0, n).toArray();

        BitSet[] friends = new BitSet[n];
        BitSet[] banned = new BitSet[n];
        for (int i = 0; i < n; i++) {
            friends[i] = new BitSet(n);
            friends[i].set(i);
            banned[i] = new BitSet(n);
        }
        for (int[] r : restrictions) {
            banned[r[0]].set(r[1]);
            banned[r[1]].set(r[0]);
        }

        boolean[] result = new boolean[requests.length];

        for (int j = 0; j < requests.length; j++) {
            int u = find(parent, requests[j][0]);
            int v = find(parent, requests[j][1]);

            boolean ok = !friends[u].intersects(banned[v])
                    && !friends[v].intersects(banned[u]);

            if (ok) {
                parent[v] = u;
                friends[u].or(friends[v]);
                banned[u].or(banned[v]);
            }
            result[j] = ok;
        }

        return result;
    }

    // Path-halving find.
    static int find(int[] parent, int i) {
        while (parent[i] != i) i = parent[i] = parent[parent[i]];
        return i;
    }

    /* Approach 2: Union-Find + full restriction scan per request
       Simpler: run a standard union-find. For each request (a, b), if the
       two nodes are already in the same component, accept immediately.
       Otherwise, scan every restriction (x, y) and check whether the two
       requested components are exactly the components of x and y (in either
       order). If a matching restriction is found, deny; otherwise accept and
       union the two components.
       Example: n = 3, restrictions = [[0,1]], requests = [[0,2],[2,1]]
                -> [true, false] (same as Approach 1).
    */
    static boolean[] friendRequestsScan(int n, int[][] restrictions, int[][] requests) {
        UnionFind uf = new UnionFind(n);
        boolean[] ans = new boolean[requests.length];

        for (int i = 0; i < requests.length; i++) {
            int[] req = requests[i];
            int x = uf.findset(req[0]);
            int y = uf.findset(req[1]);

            if (x == y) {
                ans[i] = true;
                continue;
            }

            boolean check = true;
            for (int[] res : restrictions) {
                int u = uf.findset(res[0]);
                int v = uf.findset(res[1]);
                if ((x == u && y == v) || (x == v && y == u)) {
                    check = false;
                    break;
                }
            }

            if (check) {
                ans[i] = true;
                uf.unite(x, y);
            } else {
                ans[i] = false;
            }
        }

        return ans;
    }

    static class UnionFind {
        int[] parent;
        int[] size;
        int n;
        int setCount;

        UnionFind(int n) {
            this.n = n;
            this.setCount = n;
            parent = new int[n];
            size = new int[n];
            Arrays.fill(size, 1);
            for (int i = 0; i < n; i++) parent[i] = i;
        }

        int findset(int x) {
            if (parent[x] != x) parent[x] = findset(parent[x]);
            return parent[x];
        }

        boolean unite(int x, int y) {
            x = findset(x);
            y = findset(y);
            if (x == y) return false;

            if (size[x] < size[y]) { int t = x; x = y; y = t; }
            parent[y] = x;
            size[x] += size[y];
            setCount--;
            return true;
        }
    }
}

/* Complexity Analysis
   Let n = number of people, R = restrictions.length, Q = requests.length,
   and w = number of machine words to hold n bits (n / 64).

   Approach 1: Union-Find + BitSet per component (recommended)
     Time : O((R + Q) * w + Q * alpha(n))  - BitSet set/or/intersects cost
            O(w) per request; the find calls are amortised inverse-Ackermann.
     Space: O(n * w)  - two BitSet arrays of length n, each of size w bits.
     Key Observation: each component keeps the set of its members and the set
            of nodes that any member is restricted against, so a merge is
            legal iff the friend set of one side is disjoint from the banned
            set of the other; intersection checks are O(n/64) instead of
            O(R).

   Approach 2: Union-Find + full restriction scan per request
     Time : O((R + Q) * alpha(n))  - each request scans up to R restrictions,
            each comparison costing two find calls.
     Space: O(n)  - parent and size arrays only.
     Key Observation: after checking "same component?", it is enough to scan
            every restriction and reject the merge only when the two requested
            components exactly match a restricted pair of components — no
            per-component sets required.
*/

