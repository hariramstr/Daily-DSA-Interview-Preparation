import java.util.*;

/*
Problem Title: Maximum Locked Vaults Covered by One Security Hub

Problem Description:
A company stores sensitive assets in a hierarchical facility represented as a rooted tree
with nodes labeled from 0 to n - 1. Node 0 is the main entrance (the root). Each node is
either a regular room or a locked vault. You are given the parent-child structure of the
tree and a binary array locked where locked[i] = 1 means node i is a locked vault, and 0
means it is not.

The company wants to install exactly one high-security control hub at some node u. A hub
placed at u protects every locked vault x such that the unique path from u to x stays
entirely inside the subtree of u, and the distance from u to x is at most k. In other
words, the hub only protects locked vaults among u's descendants (including u itself)
within k edges.

Your task is to return the maximum number of locked vaults that can be protected by
choosing the best node for the hub.

This is not just a subtree-size query: for every possible hub location, you must count
how many locked nodes exist within depth limit k relative to that node, and find the
maximum over all nodes.

Constraints:
- 1 <= n <= 2 * 10^5
- 0 <= k <= n - 1
- parent.length == n
- parent[0] == -1
- For every i > 0, 0 <= parent[i] < n
- locked.length == n
- locked[i] is either 0 or 1
- The input always forms a valid rooted tree

Efficient Idea:
For a node u, we need the number of locked descendants whose depth is in:
[depth[u], depth[u] + k].

If we perform an Euler tour of the rooted tree, every subtree becomes one contiguous
interval [tin[u], tout[u]] in Euler order.

So the query for node u becomes:
"How many locked nodes x satisfy:
  1) x is inside Euler interval of u
  2) depth[x] <= depth[u] + k ?"

We process nodes grouped by depth threshold:
- Sort / bucket locked nodes by their depth.
- Sweep increasing allowed depth T.
- Maintain a Fenwick tree over Euler positions containing exactly the locked nodes with
  depth <= current threshold T.
- For each node u, when T = depth[u] + k, the answer for u is simply the Fenwick sum over
  u's subtree interval.

This yields O(n log n) time and O(n) space.
*/
public class Solution {

    /**
     * Fenwick Tree / Binary Indexed Tree supporting:
     * - point updates
     * - prefix sums
     * - range sum queries
     *
     * This is used over Euler tour indices so that each subtree query becomes
     * a contiguous range sum query.
     */
    static class FenwickTree {
        private final int n;
        private final int[] bit;

        /**
         * Constructs a Fenwick tree for indices 1..n.
         *
         * @param n size of the Fenwick tree
         * @return no return value
         * Time complexity: O(n) for allocation
         * Space complexity: O(n)
         */
        FenwickTree(int n) {
            this.n = n;
            this.bit = new int[n + 1];
        }

        /**
         * Adds delta to position index.
         *
         * @param index 1-based index to update
         * @param delta value to add
         * @return no return value
         * Time complexity: O(log n)
         * Space complexity: O(1)
         */
        void add(int index, int delta) {
            while (index <= n) {
                bit[index] += delta;
                index += index & -index;
            }
        }

        /**
         * Returns prefix sum from 1 to index.
         *
         * @param index 1-based inclusive index
         * @return prefix sum from 1..index
         * Time complexity: O(log n)
         * Space complexity: O(1)
         */
        int sumPrefix(int index) {
            int result = 0;
            while (index > 0) {
                result += bit[index];
                index -= index & -index;
            }
            return result;
        }

        /**
         * Returns sum over inclusive range [left, right].
         *
         * @param left 1-based left boundary
         * @param right 1-based right boundary
         * @return sum in the range [left, right]
         * Time complexity: O(log n)
         * Space complexity: O(1)
         */
        int rangeSum(int left, int right) {
            if (left > right) {
                return 0;
            }
            return sumPrefix(right) - sumPrefix(left - 1);
        }
    }

    /**
     * Computes the maximum number of locked vaults that can be covered by placing
     * one hub at the best possible node.
     *
     * Core transformation:
     * - A node x is counted for hub u iff x is in subtree(u) and depth[x] <= depth[u] + k.
     * - Using Euler tour, subtree(u) becomes a contiguous interval.
     * - Using a Fenwick tree, we maintain all locked nodes whose depth is <= current threshold.
     * - For each node u, threshold = depth[u] + k.
     * - Then answer(u) = number of active locked nodes inside subtree(u).
     *
     * @param parent parent array describing the rooted tree, with parent[0] = -1
     * @param locked binary array where locked[i] = 1 means node i is a locked vault
     * @param k maximum allowed descendant distance from the chosen hub
     * @return maximum number of locked vaults protected by one hub
     * Time complexity: O(n log n)
     * Space complexity: O(n)
     */
    public int maxLockedVaultsCovered(int[] parent, int[] locked, int k) {
        int n = parent.length;
        if (n == 0) {
            return 0;
        }

        // Build children adjacency list.
        // We use ArrayList for beginner-friendliness and clarity.
        List<Integer>[] children = buildChildren(parent);

        // We need:
        // 1) depth of every node
        // 2) Euler tour entry time tin[u]
        // 3) Euler tour exit time tout[u]
        //
        // We do this iteratively to avoid recursion depth issues on very deep trees,
        // because n can be as large as 200,000.
        int[] depth = new int[n];
        int[] tin = new int[n];
        int[] tout = new int[n];
        computeDepthAndEuler(children, depth, tin, tout);

        // Group locked nodes by their depth.
        //
        // Why?
        // During the sweep, when current allowed depth threshold increases,
        // we activate all locked nodes at that depth by adding +1 at their Euler position.
        //
        // Then subtree range sums immediately tell us how many active locked nodes
        // are inside any subtree.
        List<Integer>[] lockedByDepth = groupLockedNodesByDepth(locked, depth);

        // Group query nodes by threshold = depth[u] + k.
        //
        // For each node u, once we have activated all locked nodes with depth <= threshold,
        // the answer for u is exactly the number of active nodes in subtree(u).
        //
        // Thresholds larger than maximum possible depth can be capped at n - 1,
        // because no node can have depth larger than n - 1.
        List<Integer>[] nodesByThreshold = groupNodesByThreshold(depth, k, n);

        FenwickTree fenwick = new FenwickTree(n);

        int answer = 0;

        // Sweep thresholds from shallow to deep.
        //
        // At each depth d:
        // 1) Activate every locked node whose depth is exactly d.
        // 2) Answer every node u whose threshold is exactly d.
        //
        // Because all locked nodes with depth <= d are active at that moment,
        // subtree sum gives exactly the count of locked descendants within distance <= k.
        for (int d = 0; d < n; d++) {
            // Activate locked nodes at depth d.
            for (int node : lockedByDepth[d]) {
                fenwick.add(tin[node], 1);
            }

            // Answer all nodes whose threshold is d.
            for (int u : nodesByThreshold[d]) {
                int count = fenwick.rangeSum(tin[u], tout[u]);
                if (count > answer) {
                    answer = count;
                }
            }
        }

        return answer;
    }

    /**
     * Builds the children adjacency list from the parent array.
     *
     * @param parent parent array of the rooted tree
     * @return adjacency list where children[u] contains all direct children of u
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public List<Integer>[] buildChildren(int[] parent) {
        int n = parent.length;
        @SuppressWarnings("unchecked")
        List<Integer>[] children = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            children[i] = new ArrayList<>();
        }
        for (int i = 1; i < n; i++) {
            children[parent[i]].add(i);
        }
        return children;
    }

    /**
     * Computes depth, Euler entry time, and Euler exit time for every node using
     * an iterative DFS.
     *
     * Important property:
     * In Euler order, the subtree of any node u forms one contiguous interval
     * [tin[u], tout[u]].
     *
     * We use a manual stack to avoid recursion stack overflow on large trees.
     *
     * @param children adjacency list of the rooted tree
     * @param depth output array for node depths
     * @param tin output array for Euler entry times (1-based)
     * @param tout output array for Euler exit times (1-based)
     * @return no return value
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public void computeDepthAndEuler(List<Integer>[] children, int[] depth, int[] tin, int[] tout) {
        int n = children.length;

        // Stack arrays for iterative DFS.
        // nodeStack[top] = current node
        // nextChildIndex[top] = next child index to process for that node
        int[] nodeStack = new int[n];
        int[] nextChildIndex = new int[n];

        int top = 0;
        nodeStack[0] = 0;
        nextChildIndex[0] = 0;

        int timer = 0;
        tin[0] = ++timer;

        while (top >= 0) {
            int u = nodeStack[top];

            if (nextChildIndex[top] < children[u].size()) {
                // There is still an unprocessed child of u.
                int v = children[u].get(nextChildIndex[top]++);
                depth[v] = depth[u] + 1;

                // Enter child v in Euler tour.
                tin[v] = ++timer;

                // Push child onto stack.
                top++;
                nodeStack[top] = v;
                nextChildIndex[top] = 0;
            } else {
                // All children of u are processed, so we can assign tout[u]
                // and pop it from the stack.
                tout[u] = timer;
                top--;
            }
        }
    }

    /**
     * Groups locked nodes by their depth.
     *
     * lockedByDepth[d] will contain exactly the locked nodes whose depth is d.
     *
     * @param locked binary array indicating whether a node is locked
     * @param depth depth array of all nodes
     * @return array of lists indexed by depth
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public List<Integer>[] groupLockedNodesByDepth(int[] locked, int[] depth) {
        int n = locked.length;
        @SuppressWarnings("unchecked")
        List<Integer>[] lockedByDepth = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            lockedByDepth[i] = new ArrayList<>();
        }

        for (int node = 0; node < n; node++) {
            if (locked[node] == 1) {
                lockedByDepth[depth[node]].add(node);
            }
        }

        return lockedByDepth;
    }

    /**
     * Groups each node u by its threshold depth[u] + k.
     *
     * For node u, once all locked nodes up to this threshold are activated,
     * the subtree sum gives the exact answer for u.
     *
     * Threshold is capped at n - 1 because tree depth cannot exceed n - 1.
     *
     * @param depth depth array of all nodes
     * @param k maximum allowed distance from hub to descendant
     * @param n number of nodes
     * @return array of lists where nodesByThreshold[t] contains nodes whose threshold is t
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public List<Integer>[] groupNodesByThreshold(int[] depth, int k, int n) {
        @SuppressWarnings("unchecked")
        List<Integer>[] nodesByThreshold = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            nodesByThreshold[i] = new ArrayList<>();
        }

        for (int u = 0; u < n; u++) {
            int threshold = depth[u] + k;
            if (threshold >= n) {
                threshold = n - 1;
            }
            nodesByThreshold[threshold].add(u);
        }

        return nodesByThreshold;
    }

    /**
     * Demonstrates the solution on sample-style inputs and prints the results.
     *
     * Note:
     * The first sample description contains a mismatch:
     * - It states Output: 2
     * - But its own explanation counts 3 locked nodes for node 1.
     * The correct answer for that sample is 3.
     *
     * We print the computed results so they can be visually verified.
     *
     * @param args command-line arguments (unused)
     * @return no return value
     * Time complexity: O(total input size * log n) for the demonstrated examples
     * Space complexity: O(total input size)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] parent1 = {-1, 0, 0, 1, 1, 2, 2};
        int[] locked1 = {0, 1, 0, 1, 1, 1, 0};
        int k1 = 1;
        int result1 = solution.maxLockedVaultsCovered(parent1, locked1, k1);
        System.out.println(result1); // Correct result is 3

        int[] parent2 = {-1, 0, 0, 1, 1, 3, 3, 4};
        int[] locked2 = {1, 0, 1, 1, 0, 1, 0, 1};
        int k2 = 2;
        int result2 = solution.maxLockedVaultsCovered(parent2, locked2, k2);
        System.out.println(result2); // Correct result for this input is 3

        // Additional quick sanity checks.

        // Single node tree.
        int[] parent3 = {-1};
        int[] locked3 = {1};
        int k3 = 0;
        System.out.println(solution.maxLockedVaultsCovered(parent3, locked3, k3)); // 1

        // Chain: 0 -> 1 -> 2 -> 3, all locked, k = 2
        // Best hub at 1 covers nodes 1,2,3 => 3
        int[] parent4 = {-1, 0, 1, 2};
        int[] locked4 = {1, 1, 1, 1};
        int k4 = 2;
        System.out.println(solution.maxLockedVaultsCovered(parent4, locked4, k4)); // 3
    }
}