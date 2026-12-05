/*
 * Title: Maximum Delay Between Ancestor and Descendant Checkpoints
 * Difficulty: Medium
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a tree representing a hierarchy of monitoring checkpoints
 * in a distributed system. Each node stores an integer timestamp indicating when that
 * checkpoint most recently reported status. A checkpoint A is considered an ancestor
 * of checkpoint B if A lies on the path from the root to B, and A and B may be the same node.
 *
 * Define the delay of a pair (A, B) as abs(A.timestamp - B.timestamp), where A is an
 * ancestor of B. Your task is to return the maximum possible delay among all valid
 * ancestor-descendant pairs in the tree.
 *
 * The tree is not necessarily balanced, and timestamps may be negative, repeated, or
 * very large. A correct solution should take advantage of the ancestor relationship
 * rather than comparing every pair of nodes.
 *
 * Implement a function that returns a single integer: the largest absolute difference
 * between the timestamp of any node and the timestamp of any of its ancestors.
 *
 * Constraints:
 * - The number of nodes in the tree is in the range [1, 100000].
 * - -10^9 <= timestamp <= 10^9.
 * - The tree can be binary or general depending on the language-specific node definition,
 *   but it will always be a valid rooted tree.
 * - An O(n) solution is expected.
 *
 * Example 1:
 * Input: root = [8,3,10,1,6,null,14,null,null,4,7,13]
 * Output: 7
 * Explanation: One optimal pair is ancestor 8 and descendant 1, giving |8 - 1| = 7.
 * No other ancestor-descendant pair has a larger delay.
 *
 * Example 2:
 * Input: root = [5,1,9,-4,3,7,12]
 * Output: 9
 * Explanation: The maximum delay is between ancestor 5 and descendant -4,
 * so the answer is |5 - (-4)| = 9.
 *
 * Note:
 * If the tree has only one node, the answer is 0 because the only valid pair is the node
 * with itself. A common interview approach is to carry the minimum and maximum timestamp
 * seen so far on the current root-to-node path and update the best answer at each step.
 */

import java.util.*;

public class Solution {

    /**
     * Definition for a binary tree node.
     * This problem statement allows a tree in general, but the provided examples
     * use the common binary-tree array format. Therefore, this beginner-friendly
     * runnable solution uses a standard binary tree node definition.
     */
    public static class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;

        /**
         * Creates a tree node with the given timestamp value.
         *
         * @param val the timestamp stored in this checkpoint node
         */
        TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * Returns the maximum absolute difference between any node and any of its ancestors.
     *
     * The key idea is:
     * while walking from the root down to a node, we keep track of:
     * 1) the minimum value seen so far on that path
     * 2) the maximum value seen so far on that path
     *
     * For the current node, the largest possible ancestor-related difference must be with
     * either the path minimum or the path maximum. So we update the answer using those.
     *
     * @param root the root of the tree
     * @return the maximum delay among all ancestor-descendant pairs
     *
     * Time complexity: O(n), where n is the number of nodes, because each node is visited once.
     * Space complexity: O(h), where h is the height of the tree due to recursion stack.
     */
    public int maxAncestorDiff(TreeNode root) {
        if (root == null) {
            return 0;
        }

        // Start DFS from the root.
        // At the beginning, both the minimum and maximum on the path are the root value itself.
        return dfs(root, root.val, root.val);
    }

    /**
     * Depth-first search helper that computes the best answer in the subtree rooted at {@code node},
     * given the minimum and maximum values seen on the path from the original root to this node.
     *
     * Step-by-step logic:
     * 1) The current path already contains some ancestor values summarized by pathMin and pathMax.
     * 2) For the current node, the maximum difference with any ancestor on this path is:
     *      max(abs(node.val - pathMin), abs(node.val - pathMax))
     *    Since pathMin <= node/ancestors <= pathMax in terms of extremes, checking these two
     *    extremes is enough.
     * 3) Then we update the path extremes to include the current node itself.
     * 4) Recurse into left and right children.
     * 5) Return the maximum answer found among:
     *      - the current node's best difference
     *      - the left subtree answer
     *      - the right subtree answer
     *
     * @param node the current node being processed
     * @param pathMin the minimum timestamp seen from root to this node's ancestors/current path
     * @param pathMax the maximum timestamp seen from root to this node's ancestors/current path
     * @return the maximum ancestor-descendant difference found in this subtree
     *
     * Time complexity: O(n), across the full traversal because each node is processed once.
     * Space complexity: O(h), where h is the recursion depth / tree height.
     */
    public int dfs(TreeNode node, int pathMin, int pathMax) {
        if (node == null) {
            // No node means no contribution to the answer.
            // We return the smallest possible integer so that parent max-comparisons ignore it.
            return Integer.MIN_VALUE;
        }

        // For the current node, the best ancestor difference is achieved by comparing
        // against the smallest or largest value seen on the path so far.
        int currentBest = Math.max(
                Math.abs(node.val - pathMin),
                Math.abs(node.val - pathMax)
        );

        // Now include the current node in the path summary before going deeper.
        int newMin = Math.min(pathMin, node.val);
        int newMax = Math.max(pathMax, node.val);

        // Recurse into children using the updated path extremes.
        int leftBest = dfs(node.left, newMin, newMax);
        int rightBest = dfs(node.right, newMin, newMax);

        // The answer for this subtree is the best among:
        // - current node's own best difference with its ancestors
        // - best found in left subtree
        // - best found in right subtree
        return Math.max(currentBest, Math.max(leftBest, rightBest));
    }

    /**
     * Builds a binary tree from a level-order array representation where null means no node.
     *
     * Example:
     * [8,3,10,1,6,null,14,null,null,4,7,13]
     *
     * This helper is only for demonstration in main().
     *
     * @param values the level-order node values, using null for missing children
     * @return the root of the constructed binary tree
     *
     * Time complexity: O(n), where n is the number of array entries.
     * Space complexity: O(n), due to the queue used during construction.
     */
    public TreeNode buildTree(Integer[] values) {
        if (values == null || values.length == 0 || values[0] == null) {
            return null;
        }

        TreeNode root = new TreeNode(values[0]);
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        int index = 1;

        while (!queue.isEmpty() && index < values.length) {
            TreeNode current = queue.poll();

            // Build left child if present.
            if (index < values.length && values[index] != null) {
                current.left = new TreeNode(values[index]);
                queue.offer(current.left);
            }
            index++;

            // Build right child if present.
            if (index < values.length && values[index] != null) {
                current.right = new TreeNode(values[index]);
                queue.offer(current.right);
            }
            index++;
        }

        return root;
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and a few extra sanity checks.
     *
     * @param args command-line arguments (not used)
     *
     * Time complexity: O(n) per demonstrated test case.
     * Space complexity: O(n) for tree construction plus O(h) recursion.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Tree: [8,3,10,1,6,null,14,null,null,4,7,13]
        // Expected output: 7
        Integer[] example1 = {8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13};
        TreeNode root1 = solution.buildTree(example1);
        int result1 = solution.maxAncestorDiff(root1);
        System.out.println(result1); // Expected: 7

        // Example 2:
        // Tree: [5,1,9,-4,3,7,12]
        // Expected output: 9
        Integer[] example2 = {5, 1, 9, -4, 3, 7, 12};
        TreeNode root2 = solution.buildTree(example2);
        int result2 = solution.maxAncestorDiff(root2);
        System.out.println(result2); // Expected: 9

        // Extra test: single node
        // Only valid pair is the node with itself, so answer is 0.
        Integer[] example3 = {42};
        TreeNode root3 = solution.buildTree(example3);
        int result3 = solution.maxAncestorDiff(root3);
        System.out.println(result3); // Expected: 0

        // Extra test: negative values
        Integer[] example4 = {-10, -20, -3, -25, null, null, 0};
        TreeNode root4 = solution.buildTree(example4);
        int result4 = solution.maxAncestorDiff(root4);
        System.out.println(result4); // One valid maximum is |-25 - (-10)| = 15 or |0 - (-10)| = 10, so expected: 15
    }
}