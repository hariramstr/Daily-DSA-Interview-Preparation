import java.util.*;

/*
 * Title: Find the Longest Consecutive Badge Path in a Binary Tree
 * Difficulty: Medium
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a binary tree representing badge checkpoints in a secure building.
 * Each node stores an integer badge number. A valid patrol chain is any downward path that
 * starts at some node and moves only to its children, where each next badge number is exactly
 * 1 greater than the previous badge number.
 *
 * Your task is to return the length of the longest valid patrol chain in the tree.
 *
 * A path does not need to start at the root, and it does not need to end at a leaf.
 * The path must always move from parent to child, and you may not change direction or skip nodes.
 * The length of a path is the number of nodes in that path.
 *
 * For example, if a node with value 7 has a child with value 8, and that child has a child
 * with value 9, then those three nodes form a valid chain of length 3. If a child has value
 * 10 instead of 8, the chain is broken.
 *
 * Constraints:
 * - The number of nodes in the tree is in the range [0, 100000].
 * - Node values are in the range [-1000000000, 1000000000].
 * - The tree is a binary tree.
 * - You should aim for an O(n) solution, where n is the number of nodes.
 *
 * Example 1:
 * Input: root = [5,6,4,7,null,null,5]
 * Output: 3
 * Explanation: The longest consecutive downward path is 5 -> 6 -> 7, so the answer is 3.
 *
 * Example 2:
 * Input: root = [10,11,9,12,10,null,null,13]
 * Output: 4
 * Explanation: The longest valid chain is 10 -> 11 -> 12 -> 13. The node with value 10 under 11
 * breaks that branch, so it is not part of the longest chain.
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
         * Creates a tree node with the given value.
         *
         * @param val the integer value stored in the node
         */
        TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * Stores the best answer found while traversing the tree.
     * We update this whenever we compute the longest valid chain starting at a node.
     */
    private int best;

    /**
     * Returns the length of the longest downward path where each child value is exactly
     * parent value + 1.
     *
     * The path may start at any node, so during traversal we compute the longest valid chain
     * starting from every node and keep the global maximum.
     *
     * @param root the root of the binary tree
     * @return the maximum number of nodes in any valid consecutive downward path
     *
     * Time complexity: O(n), because each node is visited exactly once.
     * Space complexity: O(h), where h is the height of the tree due to recursion stack.
     */
    public int longestConsecutive(TreeNode root) {
        best = 0;

        // Start a depth-first search that computes, for each node, the length of the
        // longest valid consecutive chain that starts exactly at that node.
        dfs(root);

        return best;
    }

    /**
     * Performs a post-order depth-first traversal.
     *
     * For each node, this method returns:
     * - the length of the longest valid consecutive downward chain that starts at this node
     *
     * Why post-order?
     * Because to know the best chain starting at the current node, we first need to know
     * the best chains starting at its children.
     *
     * Detailed idea:
     * 1. Recursively compute the best chain lengths for the left and right children.
     * 2. Start with length = 1, because the node itself forms a valid chain of length 1.
     * 3. If the left child exists and left child value == current value + 1,
     *    then current node can extend into the left child's chain.
     * 4. If the right child exists and right child value == current value + 1,
     *    then current node can extend into the right child's chain.
     * 5. Take the better of those possibilities.
     * 6. Update the global answer.
     *
     * @param node the current node being processed
     * @return the length of the longest valid consecutive chain starting at {@code node};
     *         returns 0 if {@code node} is null
     *
     * Time complexity: O(n), across the whole traversal, because each node is processed once.
     * Space complexity: O(h), where h is the tree height due to recursion stack.
     */
    public int dfs(TreeNode node) {
        // Base case:
        // An empty subtree contributes no chain length.
        if (node == null) {
            return 0;
        }

        // Recursively compute the best chain starting from the left child.
        int leftLength = dfs(node.left);

        // Recursively compute the best chain starting from the right child.
        int rightLength = dfs(node.right);

        // At minimum, the current node alone forms a valid chain of length 1.
        int currentBestStartingHere = 1;

        // Check whether the left child can continue a consecutive chain.
        // The rule is strict: child value must be exactly current value + 1.
        if (node.left != null && (long) node.left.val == (long) node.val + 1L) {
            // If valid, then a chain starting at this node can go:
            // current node -> left child -> best continuation from left child
            currentBestStartingHere = Math.max(currentBestStartingHere, 1 + leftLength);
        }

        // Check whether the right child can continue a consecutive chain.
        if (node.right != null && (long) node.right.val == (long) node.val + 1L) {
            currentBestStartingHere = Math.max(currentBestStartingHere, 1 + rightLength);
        }

        // Update the global best answer with the best chain that starts at this node.
        best = Math.max(best, currentBestStartingHere);

        // Return the best chain length starting at this node to the parent.
        return currentBestStartingHere;
    }

    /**
     * Builds a binary tree from a level-order array representation where null means
     * "no node at this position".
     *
     * Example:
     * [5, 6, 4, 7, null, null, 5]
     *
     * This helper is used only for demonstration in main.
     *
     * @param values level-order node values, where null represents a missing node
     * @return the root of the constructed binary tree, or null if the input is empty
     *
     * Time complexity: O(n), where n is the number of entries in the array.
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

            // Assign left child if present in the array.
            if (index < values.length && values[index] != null) {
                current.left = new TreeNode(values[index]);
                queue.offer(current.left);
            }
            index++;

            // Assign right child if present in the array.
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
     * It builds the trees, runs the algorithm, and prints the outputs.
     *
     * @param args command-line arguments (not used)
     *
     * @return nothing
     *
     * Time complexity: O(n) per demonstrated test case.
     * Space complexity: O(n) for tree construction plus O(h) recursion stack for solving.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Tree from level order: [5,6,4,7,null,null,5]
        //
        // Structure:
        //         5
        //        / \
        //       6   4
        //      /     \
        //     7       5
        //
        // Longest valid consecutive downward path:
        // 5 -> 6 -> 7
        // Length = 3
        Integer[] example1 = {5, 6, 4, 7, null, null, 5};
        TreeNode root1 = solution.buildTree(example1);
        int result1 = solution.longestConsecutive(root1);
        System.out.println("Example 1 Output: " + result1); // Expected: 3

        // Example 2:
        // Tree from level order: [10,11,9,12,10,null,null,13]
        //
        // Structure:
        //          10
        //         /  \
        //       11    9
        //      /  \
        //    12   10
        //   /
        // 13
        //
        // Longest valid consecutive downward path:
        // 10 -> 11 -> 12 -> 13
        // Length = 4
        //
        // The node 10 under 11 does not continue the chain because it is not 12.
        Integer[] example2 = {10, 11, 9, 12, 10, null, null, 13};
        TreeNode root2 = solution.buildTree(example2);
        int result2 = solution.longestConsecutive(root2);
        System.out.println("Example 2 Output: " + result2); // Expected: 4

        // Additional quick checks for beginners:

        // Empty tree -> no path, answer is 0.
        Integer[] example3 = {};
        TreeNode root3 = solution.buildTree(example3);
        int result3 = solution.longestConsecutive(root3);
        System.out.println("Empty Tree Output: " + result3); // Expected: 0

        // Single node tree -> longest path is the node itself, answer is 1.
        Integer[] example4 = {42};
        TreeNode root4 = solution.buildTree(example4);
        int result4 = solution.longestConsecutive(root4);
        System.out.println("Single Node Output: " + result4); // Expected: 1
    }
}