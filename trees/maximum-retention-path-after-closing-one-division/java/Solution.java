import java.util.*;

/*
 * Maximum Retention Path After Closing One Division
 *
 * Problem Description:
 * You are given a rooted company hierarchy represented as a tree with nodes numbered from 0 to n - 1,
 * where node 0 is the CEO. Each node i has an integer value retention[i], which may be positive, zero,
 * or negative, representing the net employee retention impact contributed by that division.
 * A root-to-leaf chain represents one reporting path through the organization.
 *
 * Management is allowed to permanently close at most one division, meaning they may choose one node x
 * and remove the entire subtree rooted at x. The CEO cannot be closed. After this optional closure,
 * consider all remaining root-to-leaf paths in the resulting tree. Your task is to return the maximum
 * possible sum of retention values along any remaining root-to-leaf path.
 *
 * If no closure is beneficial, you may choose not to close any division. A path must still start at the
 * root and end at a leaf in the remaining tree. Note that removing a subtree can change which nodes
 * become leaves.
 *
 * Return the maximum achievable root-to-leaf retention sum after closing at most one subtree.
 *
 * Constraints:
 * - 2 <= n <= 2 * 10^5
 * - -10^9 <= retention[i] <= 10^9
 * - parents.length == n
 * - parents[0] == -1
 * - For i > 0, 0 <= parents[i] < n
 * - The input always forms a valid tree
 *
 * Key Insight:
 * We are not maximizing a path in the original tree after "ignoring" one subtree.
 * We are maximizing the best root-to-leaf path in the NEW tree after deleting at most one subtree.
 *
 * This means deleting a subtree can help in two different ways:
 * 1) It can remove a competing branch elsewhere, making some other path become the global maximum.
 * 2) More importantly, it can delete one child of a node on a path, causing that node itself to become
 *    a leaf if it had exactly one child left. This can shorten a path and avoid a very negative suffix.
 *
 * Example:
 * 0 -> 1 -> 2 -> 3 and 2 -> 4
 * If we delete subtree 2, then node 1 becomes a leaf, so path 0 -> 1 becomes valid.
 *
 * DP Strategy:
 *
 * Let down[u] = maximum root-to-leaf sum starting at u and going downward in the ORIGINAL tree.
 * Then:
 *   down[u] = retention[u] + max(down[child]) over children
 * and if u is a leaf:
 *   down[u] = retention[u]
 *
 * Now define:
 *   best0[u] = maximum sum of a path that starts at u and ends at a leaf in u's subtree,
 *              using NO deletion inside u's subtree.
 *   best1[u] = maximum sum of a path that starts at u and ends at a leaf in the resulting tree,
 *              using AT MOST ONE deletion somewhere inside u's subtree, with the restriction that
 *              u itself is not deleted.
 *
 * Then:
 *   best0[u] = down[u]
 *
 * For best1[u], there are several possibilities:
 *   A) Use no deletion at all inside u's subtree:
 *        candidate = retention[u] + max(best0[child])
 *
 *   B) Use the one deletion inside exactly one chosen child subtree, and continue through that child:
 *        candidate = retention[u] + max(best1[child])
 *
 *   C) Delete one child subtree of u itself, and because of that, u may become a leaf.
 *      This is possible exactly when u has at least one child to delete.
 *      After deleting one child:
 *        - if u originally had 1 child, then u becomes a leaf
 *        - if u originally had 2 children, deleting one leaves exactly one child, so u is NOT a leaf
 *        - if u originally had more than 2 children, deleting one still leaves children, so u is NOT a leaf
 *      Therefore, "u becomes a leaf after one deletion" is possible iff u has exactly 1 child.
 *      In that case:
 *        candidate = retention[u]
 *
 * So:
 *   if u is leaf:
 *       best1[u] = retention[u]   // no child exists, no deletion needed or possible below
 *   else:
 *       best1[u] = retention[u] + max( max(best0[child]), max(best1[child]) )
 *       and if childCount[u] == 1:
 *           best1[u] = max(best1[u], retention[u])
 *
 * Final answer:
 *   best1[0]
 * because the root cannot be deleted, but we may use at most one deletion in its subtree.
 *
 * This DP is linear.
 */
public class Solution {

    /**
     * Computes the maximum achievable root-to-leaf retention sum after closing at most one subtree.
     *
     * The CEO (node 0) cannot be closed.
     *
     * @param parents the parent array describing the rooted tree; parents[0] == -1
     * @param retention the retention value for each node
     * @return the maximum possible root-to-leaf sum after deleting at most one non-root subtree
     *
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long maximumRetentionPath(int[] parents, int[] retention) {
        int n = parents.length;

        // Build children adjacency list using compact arrays.
        // This avoids the overhead of many ArrayList objects and is efficient for large n.
        int[] childCount = new int[n];
        for (int i = 1; i < n; i++) {
            childCount[parents[i]]++;
        }

        int[][] children = new int[n][];
        for (int i = 0; i < n; i++) {
            children[i] = new int[childCount[i]];
        }

        int[] fill = new int[n];
        for (int i = 1; i < n; i++) {
            int p = parents[i];
            children[p][fill[p]++] = i;
        }

        // We need a postorder traversal so that children are processed before parents.
        // Since recursion may overflow for n up to 2e5, we do it iteratively.
        int[] order = buildPreorder(children, n);

        long[] best0 = new long[n];
        long[] best1 = new long[n];

        // Process nodes in reverse preorder, which is effectively postorder for a rooted tree traversal.
        for (int idx = n - 1; idx >= 0; idx--) {
            int u = order[idx];

            // If u is a leaf in the original tree:
            // - Without deletion, the only path is just u itself.
            // - With at most one deletion inside its subtree, nothing below exists, so still just u.
            if (children[u].length == 0) {
                best0[u] = retention[u];
                best1[u] = retention[u];
                continue;
            }

            // We now compute:
            // best0[u] = retention[u] + max(best0[child])
            // best1[u] = max of several possibilities described in the block comment above.

            long maxBest0Child = Long.MIN_VALUE;
            long maxBest1Child = Long.MIN_VALUE;

            // Scan all children once and collect the best child contribution for both states.
            for (int v : children[u]) {
                if (best0[v] > maxBest0Child) {
                    maxBest0Child = best0[v];
                }
                if (best1[v] > maxBest1Child) {
                    maxBest1Child = best1[v];
                }
            }

            // No deletion inside u's subtree.
            best0[u] = (long) retention[u] + maxBest0Child;

            // Start best1[u] with the option of not using deletion at all.
            long answerWithAtMostOneDeletion = best0[u];

            // Option: use the one deletion somewhere inside one chosen child subtree,
            // and continue the path through that child.
            answerWithAtMostOneDeletion = Math.max(
                    answerWithAtMostOneDeletion,
                    (long) retention[u] + maxBest1Child
            );

            // Important structural case:
            // If u has exactly one child, then deleting that child's entire subtree makes u a leaf.
            // Therefore the path can stop at u with sum retention[u].
            if (children[u].length == 1) {
                answerWithAtMostOneDeletion = Math.max(answerWithAtMostOneDeletion, (long) retention[u]);
            }

            best1[u] = answerWithAtMostOneDeletion;
        }

        return best1[0];
    }

    /**
     * Builds an iterative preorder traversal of the rooted tree.
     *
     * We later process this order in reverse to obtain a valid postorder-like processing order,
     * ensuring every child is computed before its parent.
     *
     * @param children adjacency list of children for each node
     * @param n number of nodes
     * @return an array containing nodes in preorder
     *
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int[] buildPreorder(int[][] children, int n) {
        int[] order = new int[n];
        int[] stack = new int[n];
        int top = 0;
        int size = 0;

        stack[top++] = 0;

        while (top > 0) {
            int u = stack[--top];
            order[size++] = u;

            // Push children in reverse order so traversal is stable left-to-right,
            // though correctness does not depend on the exact order.
            for (int i = children[u].length - 1; i >= 0; i--) {
                stack[top++] = children[u][i];
            }
        }

        return order;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * @param args command-line arguments, unused
     *
     * Time complexity: O(total n across examples)
     * Space complexity: O(total n across examples)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] parents1 = {-1, 0, 0, 1, 1, 2};
        int[] retention1 = {5, -4, 3, 10, -100, 7};
        long result1 = solution.maximumRetentionPath(parents1, retention1);
        System.out.println(result1); // Expected: 15

        int[] parents2 = {-1, 0, 1, 2, 2, 0};
        int[] retention2 = {8, 5, -20, 30, -1, 4};
        long result2 = solution.maximumRetentionPath(parents2, retention2);
        System.out.println(result2); // Expected: 13
    }
}