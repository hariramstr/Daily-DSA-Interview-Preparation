import java.util.*;

/*
 * Title: Minimum Signposts to Mark Every Trail Junction
 * Difficulty: Medium
 * Topic: Trees
 *
 * Problem Description:
 * A national park represents its hiking network as a binary tree. Each tree node is a trail junction,
 * and each junction may have a left child trail and a right child trail leading to other junctions.
 * Rangers can install a signpost at any junction. A signpost placed at a junction marks that junction,
 * its parent junction, and its immediate child junctions.
 *
 * Your task is to return the minimum number of signposts needed so that every junction in the tree is marked.
 *
 * You are given the root of the binary tree. A junction is considered marked if at least one signpost covers it.
 * You may place signposts on any nodes, including the root and leaves.
 *
 * Design an algorithm that works efficiently for large trees.
 *
 * Constraints:
 * - The number of nodes in the tree is in the range [1, 10^5].
 * - Node values are unique integers in the range [0, 10^9], but the values themselves do not affect the answer.
 * - The input tree is a valid binary tree.
 * - Your solution should run in O(n) time.
 * - Extra space should be O(h) for recursion stack or equivalent traversal state, where h is the height of the tree.
 *
 * Example 1:
 * Input: root = [1,2,3,null,null,4,5]
 * Output: 2
 * Explanation: Place one signpost at junction 3 and one at junction 2. Junction 2 covers itself and 1.
 * Junction 3 covers itself, 4, and 5. All junctions become marked with 2 signposts.
 *
 * Example 2:
 * Input: root = [1,2,null,3,null,4,null]
 * Output: 2
 * Explanation: The tree is a chain leaning left. One optimal placement is at junctions 2 and 4.
 * Together they mark every junction in the trail network.
 */

public class Solution {

    /**
     * Simple binary tree node definition.
     */
    public static class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;

        /**
         * Creates a node with the given value.
         *
         * @param val value stored in the node
         */
        TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * State meaning:
     * NEEDS_COVERAGE = this node is currently not covered by any signpost from below,
     *                  so its parent should place a signpost if possible.
     * HAS_SIGNPOST   = this node has a signpost installed on it.
     * COVERED        = this node does not have a signpost, but it is already covered
     *                  by one of its children.
     */
    private static final int NEEDS_COVERAGE = 0;
    private static final int HAS_SIGNPOST = 1;
    private static final int COVERED = 2;

    private int signpostCount;

    /**
     * Returns the minimum number of signposts needed to mark every junction in the binary tree.
     *
     * The algorithm performs a post-order traversal:
     * 1. Solve left subtree
     * 2. Solve right subtree
     * 3. Decide the current node's state based on children
     *
     * Greedy rule:
     * - If any child needs coverage, place a signpost at the current node.
     * - Else if any child has a signpost, current node is covered.
     * - Else current node needs coverage.
     *
     * After traversal, if the root still needs coverage, place one final signpost at the root.
     *
     * @param root the root of the binary tree
     * @return the minimum number of signposts required to cover all nodes
     *
     * Time complexity: O(n), where n is the number of nodes in the tree, because each node is processed once.
     * Space complexity: O(h), where h is the height of the tree, due to recursion stack.
     */
    public int minSignposts(TreeNode root) {
        signpostCount = 0;

        // Run the post-order DFS to determine coverage states bottom-up.
        int rootState = dfs(root);

        // Very important final step:
        // If the root still needs coverage after processing all children,
        // there is no parent above it to place a signpost, so we must place one here.
        if (rootState == NEEDS_COVERAGE) {
            signpostCount++;
        }

        return signpostCount;
    }

    /**
     * Performs a post-order traversal and returns the coverage state of the current node.
     *
     * Detailed logic:
     * - A null node is treated as COVERED.
     *   Why? Because missing children do not need signposts, and this avoids placing unnecessary
     *   signposts on leaf nodes just because their children are absent.
     *
     * - After processing left and right children:
     *   1. If either child NEEDS_COVERAGE:
     *      We must place a signpost at the current node.
     *      This signpost covers:
     *      - current node
     *      - its parent
     *      - its immediate children
     *
     *   2. Else if either child HAS_SIGNPOST:
     *      Then the current node is already covered by that child.
     *
     *   3. Else:
     *      Both children are COVERED and neither has a signpost.
     *      That means the current node itself is not covered yet,
     *      so it returns NEEDS_COVERAGE to ask its parent for help.
     *
     * @param node the current node being processed
     * @return one of NEEDS_COVERAGE, HAS_SIGNPOST, or COVERED
     *
     * Time complexity: O(n), because each node is visited once across the full traversal.
     * Space complexity: O(h), where h is the tree height, due to recursion stack.
     */
    public int dfs(TreeNode node) {
        // Base case:
        // A null node does not exist, so it does not need coverage.
        // Treating null as COVERED is the standard trick that makes leaf handling elegant.
        if (node == null) {
            return COVERED;
        }

        // Step 1: Recursively process the left subtree first.
        int leftState = dfs(node.left);

        // Step 2: Recursively process the right subtree.
        int rightState = dfs(node.right);

        // Step 3: Decide what to do at the current node based on child states.

        // If at least one child is asking for coverage,
        // the best greedy action is to place a signpost here.
        // This is optimal because a signpost at the parent covers:
        // - the child that needs coverage
        // - the current node itself
        // - potentially the other child
        // - and also the parent of the current node
        if (leftState == NEEDS_COVERAGE || rightState == NEEDS_COVERAGE) {
            signpostCount++;
            return HAS_SIGNPOST;
        }

        // If no child needs coverage, but at least one child has a signpost,
        // then the current node is already covered by that child.
        if (leftState == HAS_SIGNPOST || rightState == HAS_SIGNPOST) {
            return COVERED;
        }

        // If we reach here, both children are COVERED,
        // and neither child has a signpost.
        // Therefore, the current node is not covered by any child.
        // We do not place a signpost immediately; instead, we ask the parent to cover us.
        return NEEDS_COVERAGE;
    }

    /**
     * Builds a binary tree from a level-order array representation where null means no node.
     *
     * Example:
     * [1, 2, 3, null, null, 4, 5]
     *
     * This helper is used only for demonstration in main.
     *
     * @param values level-order node values, where null represents a missing node
     * @return the root of the constructed binary tree
     *
     * Time complexity: O(n), where n is the number of array entries.
     * Space complexity: O(n), due to the queue used during construction.
     */
    public static TreeNode buildTree(Integer[] values) {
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
     *
     * Time complexity: O(n) across each demonstrated test case.
     * Space complexity: O(n) for tree construction in the demo helpers.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Tree: [1,2,3,null,null,4,5]
        // Expected answer: 2
        TreeNode root1 = buildTree(new Integer[]{1, 2, 3, null, null, 4, 5});
        int result1 = solution.minSignposts(root1);
        System.out.println("Example 1 Output: " + result1);

        // Example 2:
        // Tree: [1,2,null,3,null,4,null]
        // Expected answer: 2
        TreeNode root2 = buildTree(new Integer[]{1, 2, null, 3, null, 4, null});
        int result2 = solution.minSignposts(root2);
        System.out.println("Example 2 Output: " + result2);

        // Additional small sanity check:
        // Single node tree -> needs exactly 1 signpost
        TreeNode root3 = buildTree(new Integer[]{10});
        int result3 = solution.minSignposts(root3);
        System.out.println("Single Node Output: " + result3);
    }
}