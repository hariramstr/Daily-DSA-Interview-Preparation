import java.util.*;

/*
 * Title: Minimum Relays to Balance Every Junction Load
 * Difficulty: Hard
 * Topic: Trees
 *
 * Problem Description:
 * You are given a tree with n junctions numbered from 0 to n - 1, rooted at node 0.
 * Each junction i has an integer load load[i], which may be positive, zero, or negative.
 * A positive value means the junction currently has surplus processing units, while a
 * negative value means it is missing units.
 *
 * In one operation, you may install a relay on an edge between a node and its parent and
 * transfer exactly 1 unit of load across that edge in either direction. Every transferred
 * unit counts as one relay use.
 *
 * Your goal is to redistribute load so that every junction ends with load 0.
 *
 * Return the minimum total number of relay uses required to make all node loads equal to 0,
 * or -1 if it is impossible.
 *
 * Because the network is a tree, every unit moved between two parts of the network must cross
 * the unique edge connecting those parts. This makes the choice of transfer amounts tightly
 * constrained by subtree totals.
 *
 * Input format:
 * - n: number of nodes
 * - edges: an array of n - 1 undirected edges, where edges[i] = [u, v]
 * - load: an integer array of length n
 *
 * Constraints:
 * - 1 <= n <= 2 * 10^5
 * - edges.length == n - 1
 * - 0 <= u, v < n
 * - -10^9 <= load[i] <= 10^9
 * - The given edges form a valid tree.
 *
 * It is impossible to balance the tree if the total sum of all loads is not 0.
 *
 * Key Insight:
 * For any subtree, after balancing everything inside that subtree, the only remaining amount
 * that must cross the edge to its parent is exactly the subtree's total sum.
 *
 * Therefore:
 * - Compute each subtree sum.
 * - For every non-root node, the amount crossing the edge to its parent is
 *   abs(subtreeSum[node]).
 * - The minimum answer is the sum of these absolute values over all non-root nodes.
 *
 * Since recursion depth can overflow for n up to 2 * 10^5, this implementation uses an
 * iterative DFS / tree-order construction followed by reverse processing.
 */
public class Solution {

    /**
     * Computes the minimum total number of relay uses needed to make every node's load become 0.
     *
     * Algorithm:
     * 1. If the total sum of all loads is not 0, return -1 immediately because balancing is impossible.
     * 2. Build an adjacency list for the tree.
     * 3. Root the tree at node 0 using an iterative DFS:
     *    - Record each node's parent.
     *    - Record a traversal order.
     * 4. Process nodes in reverse traversal order so children are handled before parents.
     * 5. Let subtreeSum[node] start as load[node].
     *    After all children are processed, add each child's subtree sum into the parent.
     * 6. For every non-root node, the flow across the edge (parent[node], node) must be exactly
     *    subtreeSum[node], so it contributes abs(subtreeSum[node]) to the answer.
     *
     * Why this is minimal:
     * In a tree, each subtree is connected to the rest of the tree by exactly one edge.
     * So whatever net surplus/deficit remains in that subtree must cross that unique edge.
     * There is no alternative route. Hence the amount is forced, and summing these forced flows
     * gives the minimum total relay uses.
     *
     * @param n the number of nodes in the tree
     * @param edges the undirected edges of the tree, where each edge is [u, v]
     * @param load the load value at each node; positive means surplus, negative means deficit
     * @return the minimum total number of relay uses, or -1 if balancing is impossible
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long minimumRelays(int n, int[][] edges, int[] load) {
        // Step 1:
        // Compute the total sum of all loads.
        // If the total is not zero, then no redistribution can make every node end at zero,
        // because transfers only move load around; they do not create or destroy load.
        long total = 0L;
        for (int value : load) {
            total += value;
        }
        if (total != 0L) {
            return -1L;
        }

        // Special case:
        // If there is only one node and total sum is zero, it is already balanced.
        if (n == 1) {
            return 0L;
        }

        // Step 2:
        // Build the adjacency list representation of the tree.
        // We use ArrayList<Integer>[] because it is simple and beginner-friendly.
        List<Integer>[] graph = buildGraph(n, edges);

        // Step 3:
        // Root the tree at node 0 using iterative DFS.
        // We will compute:
        // - parent[node]: the parent of each node in the rooted tree
        // - order[]: the order in which nodes are visited
        //
        // Later, processing order in reverse ensures children are handled before parents.
        int[] parent = new int[n];
        Arrays.fill(parent, -2); // -2 means "unvisited"
        parent[0] = -1;          // root has no parent

        int[] order = new int[n];
        int orderSize = 0;

        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(0);

        while (!stack.isEmpty()) {
            int node = stack.pop();
            order[orderSize++] = node;

            for (int neighbor : graph[node]) {
                // Skip already visited nodes.
                if (parent[neighbor] != -2) {
                    continue;
                }

                // Set parent and continue DFS.
                parent[neighbor] = node;
                stack.push(neighbor);
            }
        }

        // Step 4:
        // subtreeSum[node] will eventually store the total load of the entire subtree rooted at node.
        // Start with the node's own load.
        long[] subtreeSum = new long[n];
        for (int i = 0; i < n; i++) {
            subtreeSum[i] = load[i];
        }

        long answer = 0L;

        // Step 5:
        // Process nodes in reverse DFS order.
        // This guarantees that when we process a node, all of its descendants have already been processed.
        //
        // For every non-root node:
        // - subtreeSum[node] is the net amount that must cross the edge to its parent.
        // - The number of relay uses on that edge is abs(subtreeSum[node]).
        // - Then we add subtreeSum[node] into its parent, because that net amount moves upward
        //   (conceptually; sign determines actual direction).
        for (int i = orderSize - 1; i >= 1; i--) {
            int node = order[i];
            int p = parent[node];

            // The unique edge between this subtree and the rest of the tree must carry exactly
            // the subtree's net sum. This amount is forced by conservation of load.
            answer += Math.abs(subtreeSum[node]);

            // Push the subtree's net balance into the parent.
            subtreeSum[p] += subtreeSum[node];
        }

        // At this point, because total sum was zero, subtreeSum[0] must also be zero.
        // The computed answer is the minimum possible.
        return answer;
    }

    /**
     * Builds an undirected adjacency list for the tree.
     *
     * @param n the number of nodes
     * @param edges the tree edges
     * @return adjacency list representation of the tree
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public List<Integer>[] buildGraph(int n, int[][] edges) {
        @SuppressWarnings("unchecked")
        List<Integer>[] graph = new ArrayList[n];

        for (int i = 0; i < n; i++) {
            graph[i] = new ArrayList<>();
        }

        for (int[] edge : edges) {
            int u = edge[0];
            int v = edge[1];
            graph[u].add(v);
            graph[v].add(u);
        }

        return graph;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Expected outputs:
     * - Example 1: 8
     * - Example 2: -1
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(1) for the fixed demo size, excluding the called method costs
     * Space complexity: O(1) for the fixed demo size, excluding the called method costs
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        // Tree:
        //         0(-5)
        //        /    \
        //     1(0)    2(2)
        //    /   \
        //  3(1)  4(2)
        //
        // Subtree sums:
        // - node 3: 1  -> contributes |1| = 1 on edge (1,3)
        // - node 4: 2  -> contributes |2| = 2 on edge (1,4)
        // - node 2: 2  -> contributes |2| = 2 on edge (0,2)
        // - node 1: 0 + 1 + 2 = 3 -> contributes |3| = 3 on edge (0,1)
        // Total = 1 + 2 + 2 + 3 = 8
        int n1 = 5;
        int[][] edges1 = {
            {0, 1},
            {0, 2},
            {1, 3},
            {1, 4}
        };
        int[] load1 = {-5, 0, 2, 1, 2};
        System.out.println(solution.minimumRelays(n1, edges1, load1)); // 8

        // Example 2
        // Total load = 4 + (-1) + (-1) = 2, not zero, so impossible.
        int n2 = 3;
        int[][] edges2 = {
            {0, 1},
            {1, 2}
        };
        int[] load2 = {4, -1, -1};
        System.out.println(solution.minimumRelays(n2, edges2, load2)); // -1

        // Additional quick sanity check:
        // Already balanced single node.
        int n3 = 1;
        int[][] edges3 = {};
        int[] load3 = {0};
        System.out.println(solution.minimumRelays(n3, edges3, load3)); // 0
    }
}