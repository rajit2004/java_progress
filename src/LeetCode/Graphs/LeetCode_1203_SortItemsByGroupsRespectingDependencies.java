package LeetCode.Graphs;

import java.util.*;

public class LeetCode_1203_SortItemsByGroupsRespectingDependencies {

    public static void main(String[] args) {
        int n = 8, m = 2;
        int[] group = {-1, -1, 1, 0, 0, 1, 0, -1};
        List<List<Integer>> beforeItems = List.of(
                List.of(), List.of(6), List.of(5), List.of(6),
                List.of(3, 6), List.of(), List.of(), List.of()
        );
        System.out.println(Arrays.toString(sortItemsKahn(n, m, group, beforeItems)));
        System.out.println(Arrays.toString(sortItemsDfs(n, m, group, beforeItems)));
    }

    /* Approach 1: Two-level Kahn's topological sort (optimal)
       Step 1 - reassign group: items with group[i] == -1 get their own unique
                group id (m, m+1, ...), so every item belongs to exactly one
                group.
       Step 2 - build two graphs:
                  itemGraph[before] -> after  (direct dependency edges)
                  groupGraph[gBefore] -> gAfter  (edge only when the groups
                    of a dependency pair differ; same-group edges are already
                    handled inside the item topo order).
       Step 3 - run Kahn's on groups to get a legal group order; if any group
                remains with indegree > 0, there is a cycle -> return [].
       Step 4 - run Kahn's on items to get a legal item order; same cycle
                check.
       Step 5 - emit items grouped by group order: for each group in the
                group topo order, append the items of that group in the order
                they appear in the item topo order.
       Example: n = 8, m = 2, group = [-1,-1,1,0,0,1,0,-1],
                beforeItems = [[],[6],[5],[6],[3,6],[],[],[]]
                -> [6,3,4,1,5,2,0,7] (a valid answer; several exist).
    */
    static int[] sortItemsKahn(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        int[] g = group.clone();

        // Reassign -1 items to unique group ids.
        int nextGroup = m;
        for (int i = 0; i < n; i++) {
            if (g[i] == -1) g[i] = nextGroup++;
        }
        int totalGroups = nextGroup;

        // Build graphs and indegrees.
        List<List<Integer>> itemGraph  = new ArrayList<>();
        List<List<Integer>> groupGraph = new ArrayList<>();
        for (int i = 0; i < n; i++)        itemGraph.add(new ArrayList<>());
        for (int i = 0; i < totalGroups; i++) groupGraph.add(new ArrayList<>());

        int[] itemIndeg  = new int[n];
        int[] groupIndeg = new int[totalGroups];

        for (int i = 0; i < n; i++) {
            for (int before : beforeItems.get(i)) {
                itemGraph.get(before).add(i);
                itemIndeg[i]++;

                if (g[before] != g[i]) {
                    groupGraph.get(g[before]).add(g[i]);
                    groupIndeg[g[i]]++;
                }
            }
        }

        // Kahn's on groups.
        int[] groupOrder = topoKahn(totalGroups, groupGraph, groupIndeg);
        if (groupOrder.length == 0) return new int[0];

        // Kahn's on items.
        int[] itemOrder = topoKahn(n, itemGraph, itemIndeg);
        if (itemOrder.length == 0) return new int[0];

        // Interleave: for each group in group order, emit its items in item order.
        Map<Integer, List<Integer>> itemsByGroup = new HashMap<>();
        for (int item : itemOrder) {
            itemsByGroup.computeIfAbsent(g[item], k -> new ArrayList<>()).add(item);
        }

        int[] result = new int[n];
        int idx = 0;
        for (int grp : groupOrder) {
            List<Integer> items = itemsByGroup.getOrDefault(grp, Collections.emptyList());
            for (int item : items) result[idx++] = item;
        }

        return result;
    }

    // Returns topological order, or empty array on cycle.
    static int[] topoKahn(int nodes, List<List<Integer>> graph, int[] indeg) {
        int[] indegCopy = indeg.clone();
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < nodes; i++) {
            if (indegCopy[i] == 0) q.offer(i);
        }

        int[] order = new int[nodes];
        int idx = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            order[idx++] = u;
            for (int v : graph.get(u)) {
                if (--indegCopy[v] == 0) q.offer(v);
            }
        }

        return idx == nodes ? order : new int[0];
    }

    /* Approach 2: Two-level DFS topological sort
       Same graph construction as Approach 1 (reassign -1 groups, split edges
       into item-level and group-level). Replace Kahn's with DFS-based
       topological sort, detecting cycles via a per-node 3-state marker:
         0 = unvisited, 1 = on the current stack, 2 = fully processed.
       A back-edge (state 1) means a cycle -> return [].
       Items and groups each get their own DFS pass; then interleave as in
       Approach 1.
       Example: same input as Approach 1 -> [6,3,4,1,5,2,0,7].
    */
    static int[] sortItemsDfs(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        int[] g = group.clone();

        int nextGroup = m;
        for (int i = 0; i < n; i++) {
            if (g[i] == -1) g[i] = nextGroup++;
        }
        int totalGroups = nextGroup;

        List<List<Integer>> itemGraph  = new ArrayList<>();
        List<List<Integer>> groupGraph = new ArrayList<>();
        for (int i = 0; i < n; i++)          itemGraph.add(new ArrayList<>());
        for (int i = 0; i < totalGroups; i++) groupGraph.add(new ArrayList<>());

        for (int i = 0; i < n; i++) {
            for (int before : beforeItems.get(i)) {
                itemGraph.get(before).add(i);
                if (g[before] != g[i]) groupGraph.get(g[before]).add(g[i]);
            }
        }

        int[] groupOrder = topoDfs(totalGroups, groupGraph);
        if (groupOrder.length == 0) return new int[0];

        int[] itemOrder = topoDfs(n, itemGraph);
        if (itemOrder.length == 0) return new int[0];

        Map<Integer, List<Integer>> itemsByGroup = new HashMap<>();
        for (int item : itemOrder) {
            itemsByGroup.computeIfAbsent(g[item], k -> new ArrayList<>()).add(item);
        }

        int[] result = new int[n];
        int idx = 0;
        for (int grp : groupOrder) {
            List<Integer> items = itemsByGroup.getOrDefault(grp, Collections.emptyList());
            for (int item : items) result[idx++] = item;
        }

        return result;
    }

    // Returns topological order, or empty array on cycle.
    static int[] topoDfs(int nodes, List<List<Integer>> graph) {
        int[] state = new int[nodes];   // 0 unvisited, 1 visiting, 2 done
        int[] order = new int[nodes];
        int[] idx = {nodes - 1};

        for (int i = 0; i < nodes; i++) {
            if (state[i] == 0 && !dfsTopo(i, graph, state, order, idx)) return new int[0];
        }
        return order;
    }

    static boolean dfsTopo(int u, List<List<Integer>> graph, int[] state, int[] order, int[] idx) {
        if (state[u] == 1) return false;   // cycle
        if (state[u] == 2) return true;

        state[u] = 1;
        for (int v : graph.get(u)) {
            if (!dfsTopo(v, graph, state, order, idx)) return false;
        }
        state[u] = 2;
        order[idx[0]--] = u;
        return true;
    }
}

/* Complexity Analysis
   Let n = number of items, m = number of groups, and E = total dependencies
   across beforeItems.

   Approach 1: Two-level Kahn's topological sort (recommended)
     Time : O(n + m + E)  - one pass to reassign -1 groups, one pass to build
            graphs, then two Kahn passes each linear in nodes + edges, plus
            a linear interleave.
     Space: O(n + m + E)  - item graph, group graph, two indegree arrays,
            itemsByGroup map, and result arrays.
     Key Observation: group and item orderings are independent as long as we
            only add cross-group edges between the two graphs; any legal item
            topo order combined with any legal group topo order interleaves
            correctly because same-group dependencies are already handled by
            the item order, and cross-group ones by the group order.

   Approach 2: Two-level DFS topological sort
     Time : O(n + m + E)  - identical graph sizes; DFS is linear in nodes +
            edges across both graphs.
     Space: O(n + m + E)  - same graphs plus two state arrays and a shared
            order buffer; recursion depth bounded by n on the item pass.
     Key Observation: Kahn's is iterative and avoids the deep recursion that
            a very long chain could trigger; DFS is easier to read when cycle
            detection is the main goal (a single back-edge check per call),
            but both algorithms compute the same topological orders.
*/

