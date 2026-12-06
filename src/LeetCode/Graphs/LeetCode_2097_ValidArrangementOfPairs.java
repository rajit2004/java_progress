package LeetCode.Graphs;

import java.util.*;

public class LeetCode_2097_ValidArrangementOfPairs {

    public static void main(String[] args) {
        int[][] pairs = {{5, 1}, {4, 5}, {11, 9}, {9, 4}};
        System.out.println(Arrays.deepToString(validArrangementRecursive(pairs.clone())));
        System.out.println(Arrays.deepToString(validArrangementIterative(pairs.clone())));
    }

    /* Approach 1: Hierholzer's algorithm, recursive
       Model each pair as a directed edge start -> end. A valid arrangement
       is exactly an Eulerian path in this multigraph. Hierholzer's algorithm
       finds such a path:
         - Track outDegree[start] and inDegree[end] over every pair.
         - The start node of the Eulerian path is the one with
             outDegree == inDegree + 1
           (if none, every node is balanced and we can start from any node
           that has an outgoing edge — the problem guarantees a path exists).
         - DFS from start: repeatedly pop an unused outgoing edge and recurse
           into its destination; when no outgoing edges remain, push the
           current node onto the result. This yields the path in reverse.
         - Reverse the node list, then zip consecutive nodes into pairs.
       Example: pairs = [[5,1],[4,5],[11,9],[9,4]]
                degrees -> 5: out 1, in 1; 4: out 1, in 1; 11: out 1, in 0;
                           9: out 1, in 1; 1: in 1
                start = 11 -> path [11,9,4,5,1]
                pairs = [[11,9],[9,4],[4,5],[5,1]].
    */
    static int[][] validArrangementRecursive(int[][] pairs) {
        Map<Integer, Deque<Integer>> graph = new HashMap<>();
        Map<Integer, Integer> inDegree  = new HashMap<>();
        Map<Integer, Integer> outDegree = new HashMap<>();

        for (int[] p : pairs) {
            int u = p[0], v = p[1];
            graph.computeIfAbsent(u, k -> new ArrayDeque<>()).add(v);
            outDegree.put(u, outDegree.getOrDefault(u, 0) + 1);
            inDegree.put(v,  inDegree.getOrDefault(v, 0) + 1);
        }

        // Start node = the unique node with outDegree == inDegree + 1, if any.
        int start = -1;
        for (int u : outDegree.keySet()) {
            if (outDegree.get(u) == inDegree.getOrDefault(u, 0) + 1) {
                start = u;
                break;
            }
        }
        if (start == -1) start = pairs[0][0];

        List<Integer> path = new ArrayList<>();
        dfsHierholzer(start, graph, path);
        Collections.reverse(path);

        int[][] result = new int[path.size() - 1][2];
        for (int i = 1; i < path.size(); i++) {
            result[i - 1][0] = path.get(i - 1);
            result[i - 1][1] = path.get(i);
        }
        return result;
    }

    static void dfsHierholzer(int node, Map<Integer, Deque<Integer>> graph, List<Integer> path) {
        Deque<Integer> neighbors = graph.get(node);
        while (neighbors != null && !neighbors.isEmpty()) {
            dfsHierholzer(neighbors.pollFirst(), graph, path);
        }
        path.add(node);
    }

    /* Approach 2: Hierholzer's algorithm, iterative (optimal, no deep recursion)
       Same graph construction and start-node selection as Approach 1. The
       DFS is rewritten with an explicit Stack<Integer>:
         - push start;
         - while the stack is not empty, look at the top node; if it still
           has an unused outgoing edge, pop the edge and push its destination;
         - otherwise pop the top and append it to the result.
       The result comes out in reverse topological order of the traversal, so
       it is reversed, then zipped into pairs, exactly as in Approach 1.
       Example: pairs = [[5,1],[4,5],[11,9],[9,4]] -> [[11,9],[9,4],[4,5],[5,1]]
                (same answer).
    */
    static int[][] validArrangementIterative(int[][] pairs) {
        Map<Integer, Deque<Integer>> graph = new HashMap<>();
        Map<Integer, Integer> inDegree  = new HashMap<>();
        Map<Integer, Integer> outDegree = new HashMap<>();

        for (int[] p : pairs) {
            int u = p[0], v = p[1];
            graph.computeIfAbsent(u, k -> new ArrayDeque<>()).add(v);
            outDegree.put(u, outDegree.getOrDefault(u, 0) + 1);
            inDegree.put(v,  inDegree.getOrDefault(v, 0) + 1);
        }

        int start = -1;
        for (int u : outDegree.keySet()) {
            if (outDegree.get(u) == inDegree.getOrDefault(u, 0) + 1) {
                start = u;
                break;
            }
        }
        if (start == -1) start = pairs[0][0];

        List<Integer> path = new ArrayList<>();
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(start);

        while (!stack.isEmpty()) {
            int node = stack.peek();
            Deque<Integer> neighbors = graph.get(node);
            if (neighbors != null && !neighbors.isEmpty()) {
                stack.push(neighbors.pollFirst());
            } else {
                path.add(node);
                stack.pop();
            }
        }

        Collections.reverse(path);

        int[][] result = new int[path.size() - 1][2];
        for (int i = 1; i < path.size(); i++) {
            result[i - 1][0] = path.get(i - 1);
            result[i - 1][1] = path.get(i);
        }
        return result;
    }
}

/* Complexity Analysis
   Let n = pairs.length and V = number of distinct vertices in the graph.

   Approach 1: Hierholzer's algorithm, recursive
     Time : O(n + V)  - each edge is visited (consumed) exactly once; each
            vertex is pushed once onto the path.
     Space: O(n + V)  - adjacency lists, degree maps, the path list, and up
            to O(n) recursion depth in the worst case (a chain of n edges).
     Key Observation: the arrangement is exactly an Eulerian path, and
            Hierholzer's algorithm builds it in linear time because every
            edge has to appear in the path exactly once — consuming the edges
            as we recurse guarantees termination in O(E) work.

   Approach 2: Hierholzer's algorithm, iterative (recommended)
     Time : O(n + V)  - identical edge/vertex accounting to Approach 1.
     Space: O(n + V)  - same graphs and path, plus an explicit stack, but
            no call stack risk.
     Key Observation: the only difference from Approach 1 is that the call
            stack is replaced by an explicit Deque. This is preferred when
            the edge count can reach tens of thousands, since a purely
            iterative Hierholzer does not risk StackOverflowError and gives
            the same Eulerian path.
*/

