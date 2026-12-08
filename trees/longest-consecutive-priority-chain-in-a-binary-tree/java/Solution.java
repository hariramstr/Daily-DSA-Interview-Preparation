import java.util.*;

/*
 * Title: Longest Consecutive Priority Chain in a Binary Tree
 * Difficulty: Medium
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a binary tree representing a hierarchy of tasks.
 * Each node contains an integer priority value.
 *
 * A valid priority chain is any path that moves only between parent and child nodes,
 * where the priority values change by exactly 1 at every step.
 *
 * The path may be:
 * - strictly increasing,
 * - strictly decreasing,
 * - or it may first increase and then decrease,
 * - or first decrease and then increase,
 * as long as every adjacent pair differs by exactly 1.
 *
 * The path does not need to start at the root, and it does not need to end at a leaf.
 * However, it must be a simple path, so you cannot visit the same node more than once.
 *
 * Return the length of the longest valid priority chain in the tree.
 *
 * Example 1:
 * Input: root = [5,4,6,3,null,null,7]
 * Output: 5
 * Explanation:
 * The path 3 -> 4 -> 5 -> 6 -> 7 is valid because each adjacent pair differs by exactly 1.
 * Its length is 5.
 *
 * Example 2:
 * Input: root = [8,7,9,6,8,null,10]
 * Output: 4
 * Explanation:
 * One longest valid path is 6 -> 7 -> 8 -> 9.
 * The maximum valid length is 4.
 *
 * Constraints:
 * - The number of nodes in the tree is in the range [1, 100000].
 * - Node values are in the range [-1000000000, 1000000000].
 * - The tree is a binary tree.
 * - Your solution should run in O(n) time.
 */

public class Solution {

    /**
     * Basic binary tree node definition.
     */
    public static class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;

        /**
         * Creates a node with the given value.
         *
         * @param val the integer value stored in the node
         */
        TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * Small helper object returned by DFS.
     *
     * inc = length of the longest downward consecutive path starting at this node
     *       where values increase by 1 at each step when moving away from this node.
     *       Example: node value 5, child 6, grandchild 7 => inc can be 3.
     *
     * dec = length of the longest downward consecutive path starting at this node
     *       where values decrease by 1 at each step when moving away from this node.
     *       Example: node value 5, child 4, grandchild 3 => dec can be 3.
     */
    private static class Result {
        int inc;
        int dec;

        Result(int inc, int dec) {
            this.inc = inc;
            this.dec = dec;
        }
    }

    /**
     * Stores the best answer found anywhere in the tree.
     */
    private int longest;

    /**
     * Computes the length of the longest valid priority chain in the binary tree.
     *
     * The key idea:
     * For every node, we compute two values:
     * 1) longest increasing-by-1 downward chain starting at this node
     * 2) longest decreasing-by-1 downward chain starting at this node
     *
     * Then, at this node, we can combine:
     * - one decreasing side from one child
     * - this node itself
     * - one increasing side from another child
     *
     * or the opposite orientation.
     *
     * In practice, the formula is:
     * longest path through current node = dec + inc - 1
     *
     * We subtract 1 because the current node is counted in both dec and inc.
     *
     * @param root the root of the binary tree
     * @return the length of the longest valid consecutive chain
     * Time complexity: O(n), because each node is processed exactly once.
     * Space complexity: O(h), where h is the tree height due to recursion stack.
     */
    public int longestConsecutive(TreeNode root) {
        longest = 0;
        dfs(root);
        return longest;
    }

    /**
     * Depth-first search that computes, for each node:
     * - inc: longest downward chain starting here with +1 steps
     * - dec: longest downward chain starting here with -1 steps
     *
     * Detailed logic:
     * 1) Recursively solve left subtree and right subtree.
     * 2) Start inc = 1 and dec = 1 because a single node is always a valid chain of length 1.
     * 3) If a child differs by exactly +1 from current node, that child can extend an increasing chain.
     * 4) If a child differs by exactly -1 from current node, that child can extend a decreasing chain.
     * 5) After considering both children, combine the best decreasing and increasing chains through
     *    the current node to update the global answer.
     *
     * Example:
     * If current node is 5,
     * - left side can provide 5 -> 4 -> 3, so dec = 3
     * - right side can provide 5 -> 6 -> 7, so inc = 3
     * Then a full path through 5 is 3 -> 4 -> 5 -> 6 -> 7, length = 3 + 3 - 1 = 5
     *
     * @param node the current node being processed
     * @return a Result object containing:
     *         - inc: longest increasing downward chain from this node
     *         - dec: longest decreasing downward chain from this node
     * Time complexity: O(1) work per node, so O(n) total across the tree.
     * Space complexity: O(h) recursion stack, where h is the tree height.
     */
    public Result dfs(TreeNode node) {
        // Base case:
        // An empty subtree contributes no chain.
        // Returning (0, 0) is safe because we only use child results when the child exists.
        if (node == null) {
            return new Result(0, 0);
        }

        // Recursively compute results for left and right children first.
        // This is post-order traversal because we need child information before processing the parent.
        Result leftResult = dfs(node.left);
        Result rightResult = dfs(node.right);

        // Every node alone forms a valid chain of length 1.
        int inc = 1;
        int dec = 1;

        // -------------------------
        // Process left child
        // -------------------------
        if (node.left != null) {
            // If left child value is exactly current value + 1,
            // then current -> left is an increasing consecutive step.
            // So we can extend an increasing chain starting at current node
            // by taking the left child's increasing chain.
            if (node.left.val == node.val + 1) {
                inc = Math.max(inc, 1 + leftResult.inc);
            }

            // If left child value is exactly current value - 1,
            // then current -> left is a decreasing consecutive step.
            // So we can extend a decreasing chain starting at current node
            // by taking the left child's decreasing chain.
            if (node.left.val == node.val - 1) {
                dec = Math.max(dec, 1 + leftResult.dec);
            }
        }

        // -------------------------
        // Process right child
        // -------------------------
        if (node.right != null) {
            // Same logic as for the left child.
            if (node.right.val == node.val + 1) {
                inc = Math.max(inc, 1 + rightResult.inc);
            }

            if (node.right.val == node.val - 1) {
                dec = Math.max(dec, 1 + rightResult.dec);
            }
        }

        // At this point:
        // - inc is the best increasing downward chain starting at this node
        // - dec is the best decreasing downward chain starting at this node
        //
        // Now we try to combine them through the current node.
        //
        // Why does dec + inc - 1 work?
        // Because:
        // - dec includes the current node
        // - inc also includes the current node
        // So the current node is counted twice, and we subtract 1 once.
        //
        // This combination correctly handles both:
        // - decreasing then increasing
        // - increasing then decreasing
        //
        // Since a path is undirected in the tree, both are represented by the same formula.
        longest = Math.max(longest, dec + inc - 1);

        // Return the best local information upward to the parent.
        return new Result(inc, dec);
    }

    /**
     * Builds a binary tree from a level-order array representation.
     *
     * The array uses Integer so that null can represent a missing node.
     * Example:
     * [5, 4, 6, 3, null, null, 7]
     *
     * means:
     *         5
     *       /   \
     *      4     6
     *     /       \
     *    3         7
     *
     * @param values the level-order representation of the tree, where null means no node
     * @return the root of the constructed binary tree
     * Time complexity: O(n), where n is the number of array entries.
     * Space complexity: O(n), for the queue used during construction.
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

            if (index < values.length && values[index] != null) {
                current.left = new TreeNode(values[index]);
                queue.offer(current.left);
            }
            index++;

            if (index < values.length && values[index] != null) {
                current.right = new TreeNode(values[index]);
                queue.offer(current.right);
            }
            index++;
        }

        return root;
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * It builds the trees, runs the algorithm, and prints the results.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per demonstrated test case.
     * Space complexity: O(n) for tree construction plus O(h) recursion stack.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Tree: [5,4,6,3,null,null,7]
        // Valid longest path: 3 -> 4 -> 5 -> 6 -> 7
        // Expected answer: 5
        Integer[] example1 = {5, 4, 6, 3, null, null, 7};
        TreeNode root1 = solution.buildTree(example1);
        int answer1 = solution.longestConsecutive(root1);
        System.out.println("Example 1 Output: " + answer1);

        // Example 2:
        // Tree: [8,7,9,6,8,null,10]
        // One longest valid path: 6 -> 7 -> 8 -> 9
        // Expected answer: 4
        Integer[] example2 = {8, 7, 9, 6, 8, null, 10};
        TreeNode root2 = solution.buildTree(example2);
        int answer2 = solution.longestConsecutive(root2);
        System.out.println("Example 2 Output: " + answer2);

        // Additional small sanity check:
        // Single node tree should return 1.
        Integer[] example3 = {42};
        TreeNode root3 = solution.buildTree(example3);
        int answer3 = solution.longestConsecutive(root3);
        System.out.println("Single Node Output: " + answer3);
    }
}