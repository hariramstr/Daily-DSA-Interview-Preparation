import java.util.*;

/*
 * Title: Maximum Encryption Drift Between Ancestor and Descendant Nodes
 * Difficulty: Hard
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a tree representing a key-derivation hierarchy used by a security system.
 * Each node stores an integer encryption value. For any node u, one of its descendants v may inherit
 * and transform u's key. The security team defines the encryption drift of the pair (u, v) as
 * |value[u] - value[v]|, where u must be an ancestor of v and u != v.
 *
 * Your task is to compute the maximum possible encryption drift over all valid ancestor-descendant
 * pairs in the tree.
 *
 * The tree is not necessarily binary. It is given using a parent array of length n, where parent[i]
 * is the parent of node i, and parent[root] = -1. You are also given an array value of length n,
 * where value[i] is the encryption value stored at node i.
 *
 * Return the maximum drift.
 *
 * A pair is valid only if one node lies strictly on the path from the root to the other. Sibling nodes
 * or nodes from different branches cannot form a pair unless one is an ancestor of the other.
 *
 * Constraints:
 * - 2 <= n <= 200000
 * - -10^9 <= value[i] <= 10^9
 * - Exactly one node has parent[i] = -1
 * - The input always forms a valid tree
 * - An O(n log n) or O(n) solution is expected
 *
 * Key Idea:
 * While traversing from the root to any node, the only values that matter for maximizing
 * |ancestorValue - currentValue| are:
 *   1) the minimum value seen so far on the current root-to-parent path
 *   2) the maximum value seen so far on the current root-to-parent path
 *
 * Why?
 * For a fixed current node value x, the maximum absolute difference with any ancestor is achieved
 * by either the smallest ancestor value or the largest ancestor value.
 *
 * Therefore, during traversal:
 * - For each node, compare its value with the path minimum and path maximum from its ancestors.
 * - Update the global answer.
 * - Then extend the path information for its children.
 *
 * To avoid recursion depth issues on very deep trees, this implementation uses an iterative DFS.
 */

public class Solution {

    /**
     * Small helper structure used by the iterative DFS.
     * It stores:
     * - the current node index
     * - the minimum value seen on the path from root to this node (inclusive)
     * - the maximum value seen on the path from root to this node (inclusive)
     */
    private static class State {
        int node;
        int pathMin;
        int pathMax;

        State(int node, int pathMin, int pathMax) {
            this.node = node;
            this.pathMin = pathMin;
            this.pathMax = pathMax;
        }
    }

    /**
     * Computes the maximum encryption drift between any ancestor-descendant pair in the tree.
     *
     * Detailed idea:
     * 1. Build the children adjacency list from the parent array.
     * 2. Find the root (the only node whose parent is -1).
     * 3. Perform an iterative DFS starting from the root.
     * 4. For each visited node:
     *    - The best ancestor comparison for this node is against the smallest or largest value
     *      seen on the path above it.
     *    - Update the answer using those extremes.
     *    - Compute the new path minimum and maximum including this node.
     *    - Push all children with the updated path information.
     *
     * Important correctness detail:
     * - The pair must be ancestor-descendant with u != v.
     * - So when processing a node, we compare it only against values from ancestors already on the path.
     * - The root has no ancestor, so it does not directly contribute a pair when first visited.
     *
     * @param parent the parent array representing the tree; parent[root] = -1
     * @param value the encryption value stored at each node
     * @return the maximum absolute difference between values of any valid ancestor-descendant pair
     * @throws IllegalArgumentException if the input arrays are null, have different lengths,
     *                                  or do not contain exactly one root
     * Time complexity: O(n), because each node and edge is processed a constant number of times.
     * Space complexity: O(n), for the adjacency list and iterative DFS stack.
     */
    public int maximumEncryptionDrift(int[] parent, int[] value) {
        validateInput(parent, value);

        int n = parent.length;

        // Build children lists and identify the root.
        List<List<Integer>> children = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            children.add(new ArrayList<>());
        }

        int root = -1;
        int rootCount = 0;

        for (int node = 0; node < n; node++) {
            if (parent[node] == -1) {
                root = node;
                rootCount++;
            } else {
                children.get(parent[node]).add(node);
            }
        }

        if (rootCount != 1) {
            throw new IllegalArgumentException("Input must contain exactly one root.");
        }

        long answer = 0L;

        // Iterative DFS stack.
        Deque<State> stack = new ArrayDeque<>();

        // Start from the root.
        // For the root, path min and max are simply its own value.
        stack.push(new State(root, value[root], value[root]));

        while (!stack.isEmpty()) {
            State current = stack.pop();
            int node = current.node;
            int currentValue = value[node];

            /*
             * Step 1: Update the answer for the current node.
             *
             * If this node is not the root, then current.pathMin and current.pathMax already represent
             * the min/max values on the path from root to this node inclusive.
             *
             * However, to ensure we compare the current node with ancestors only, we rely on the fact
             * that when a child is pushed, its pathMin/pathMax are computed from the parent path plus
             * the child itself. So for correctness, we update children using the current node's inclusive
             * path values, but the comparison for a child will still be valid because the child's value
             * is compared against the min/max from the path that includes ancestors and possibly itself.
             *
             * A simpler and fully correct way is:
             * - For each child, compare child value against the current node's pathMin/pathMax
             *   before including the child.
             *
             * To keep the code straightforward, we do exactly that below when pushing children.
             * Therefore, we do not update the answer here for the current node itself.
             */

            /*
             * Step 2: Explore children.
             *
             * For every child:
             * - The child's ancestors are exactly the nodes on the current path ending at 'node'.
             * - The minimum ancestor value available to the child is current.pathMin.
             * - The maximum ancestor value available to the child is current.pathMax.
             *
             * So the best possible drift involving this child as the descendant is:
             *   max(|childValue - current.pathMin|, |childValue - current.pathMax|)
             *
             * After that, we extend the path information to include the child itself:
             *   newMin = min(current.pathMin, childValue)
             *   newMax = max(current.pathMax, childValue)
             */
            for (int child : children.get(node)) {
                int childValue = value[child];

                long diffWithMin = Math.abs((long) childValue - current.pathMin);
                long diffWithMax = Math.abs((long) childValue - current.pathMax);

                answer = Math.max(answer, Math.max(diffWithMin, diffWithMax));

                int newMin = Math.min(current.pathMin, childValue);
                int newMax = Math.max(current.pathMax, childValue);

                stack.push(new State(child, newMin, newMax));
            }
        }

        return (int) answer;
    }

    /**
     * Validates the input arrays.
     *
     * @param parent the parent array
     * @param value the value array
     * @throws IllegalArgumentException if the input is invalid
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public void validateInput(int[] parent, int[] value) {
        if (parent == null || value == null) {
            throw new IllegalArgumentException("Input arrays must not be null.");
        }
        if (parent.length != value.length) {
            throw new IllegalArgumentException("Parent and value arrays must have the same length.");
        }
        if (parent.length < 2) {
            throw new IllegalArgumentException("Tree must contain at least 2 nodes.");
        }
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Expected outputs:
     * Example 1 -> 13
     * Example 2 -> 13
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per demonstration call
     * Space complexity: O(n) per demonstration call
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] parent1 = {-1, 0, 0, 1, 1, 3};
        int[] value1 = {8, 3, 10, 1, 6, 14};
        System.out.println(solution.maximumEncryptionDrift(parent1, value1)); // 13

        int[] parent2 = {-1, 0, 0, 2, 2, 4, 4};
        int[] value2 = {5, 9, -2, 7, -8, 6, -1};
        System.out.println(solution.maximumEncryptionDrift(parent2, value2)); // 13

        // Additional quick sanity check:
        // Chain: 4 -> 1 -> 9 -> -3
        // Best ancestor-descendant drift is |9 - (-3)| = 12 or |4 - (-3)| = 7, so answer is 12.
        int[] parent3 = {-1, 0, 1, 2};
        int[] value3 = {4, 1, 9, -3};
        System.out.println(solution.maximumEncryptionDrift(parent3, value3)); // 12
    }
}