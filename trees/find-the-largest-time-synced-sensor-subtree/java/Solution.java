import java.util.*;

/*
Title: Find the Largest Time-Synced Sensor Subtree
Difficulty: Medium
Topic: Trees

Problem Description:
You are given the root of a binary tree representing a hierarchy of sensor hubs. Each node stores an integer timestamp indicating the last time that hub successfully synchronized with the network. A subtree is considered time-synced if, for every node inside that subtree, all timestamps in its left subtree are strictly smaller than the node's timestamp, and all timestamps in its right subtree are strictly greater than the node's timestamp. In other words, the subtree must satisfy the binary search tree property.

Your task is to return the size of the largest time-synced subtree in the given tree. The size of a subtree is the number of nodes it contains. A single node is always considered a time-synced subtree.

This problem is useful in systems that need to detect the largest valid ordered region inside partially corrupted hierarchical data. Note that the full tree itself may or may not be time-synced, and valid subtrees can appear anywhere in the tree.

Constraints:
- The number of nodes in the tree is in the range [1, 10^5].
- Node values are in the range [-10^9, 10^9].
- The tree is binary and may be highly unbalanced.
- An O(n) solution is expected.

Example 1:
Input: root = [10,5,15,1,8,null,7]
Output: 3
Explanation: The subtree rooted at 5 with nodes [5,1,8] is a valid time-synced subtree of size 3. The whole tree is not valid because 7 is in the right subtree of 10 but is smaller than 10.

Example 2:
Input: root = [25,18,50,19,20,35,60]
Output: 3
Explanation: The left subtree is not valid because 19 is greater than 18 but appears in its left child position. The right subtree rooted at 50 with children 35 and 60 is a valid time-synced subtree of size 3, which is the largest valid subtree.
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
     * Helper object returned from each post-order traversal step.
     *
     * It summarizes everything the parent needs to know about the current subtree:
     * 1. Whether the subtree is a valid BST
     * 2. The size of the subtree if it is a valid BST
     * 3. The minimum value inside the subtree
     * 4. The maximum value inside the subtree
     *
     * Why do we need min and max?
     * - To verify BST validity at the parent:
     *   left.max < parent.val < right.min
     */
    private static class SubtreeInfo {
        boolean isBST;
        int size;
        long minValue;
        long maxValue;

        /**
         * Creates a summary object for a subtree.
         *
         * @param isBST whether the subtree is a valid BST
         * @param size size of the subtree if valid, otherwise not used for parent validation
         * @param minValue minimum value in the subtree
         * @param maxValue maximum value in the subtree
         */
        SubtreeInfo(boolean isBST, int size, long minValue, long maxValue) {
            this.isBST = isBST;
            this.size = size;
            this.minValue = minValue;
            this.maxValue = maxValue;
        }
    }

    /**
     * Stores the size of the largest BST found anywhere in the tree during traversal.
     */
    private int largestBSTSize;

    /**
     * Returns the size of the largest subtree that satisfies the BST property.
     *
     * Core idea:
     * - We process the tree in post-order: left subtree, right subtree, then current node.
     * - This order is important because before deciding whether the current subtree is a BST,
     *   we must already know whether the left and right subtrees are BSTs and what their
     *   min/max values are.
     *
     * Detailed logic for each node:
     * - Recursively gather information from the left subtree.
     * - Recursively gather information from the right subtree.
     * - The current subtree is a BST if:
     *   1. left subtree is a BST
     *   2. right subtree is a BST
     *   3. left.maxValue < current node value
     *   4. current node value < right.minValue
     * - If valid:
     *   - size = left.size + right.size + 1
     *   - min = minimum of left.minValue and current value
     *   - max = maximum of right.maxValue and current value
     *   - update global answer
     * - If invalid:
     *   - mark this subtree as not a BST
     *   - parent must not treat this subtree as valid
     *
     * @param root the root of the binary tree
     * @return the number of nodes in the largest BST subtree
     *
     * Time complexity: O(n), because each node is visited exactly once.
     * Space complexity: O(h), where h is the tree height due to recursion stack;
     * in the worst case of a highly unbalanced tree, this can be O(n).
     */
    public int largestBSTSubtree(TreeNode root) {
        largestBSTSize = 0;
        postOrder(root);
        return largestBSTSize;
    }

    /**
     * Performs a post-order traversal and returns a summary of the subtree rooted at {@code node}.
     *
     * Very detailed reasoning:
     *
     * Base case for null:
     * - An empty subtree is considered a valid BST.
     * - Its size is 0.
     * - Its minimum is +infinity and maximum is -infinity.
     *   This is a very useful trick:
     *   - For a leaf node, the left child is null, so left.maxValue becomes -infinity,
     *     which always satisfies left.maxValue < node.val.
     *   - The right child is null, so right.minValue becomes +infinity,
     *     which always satisfies node.val < right.minValue.
     *
     * For a real node:
     * - First, recursively compute left subtree info.
     * - Then, recursively compute right subtree info.
     * - Now we have enough information to decide whether the current subtree is a BST.
     *
     * BST validity condition:
     * - left subtree must itself be a BST
     * - right subtree must itself be a BST
     * - the largest value in the left subtree must be strictly smaller than node.val
     * - the smallest value in the right subtree must be strictly greater than node.val
     *
     * If valid:
     * - current subtree size = left.size + right.size + 1
     * - current min value = min(left.minValue, node.val)
     * - current max value = max(right.maxValue, node.val)
     * - update the global largest BST size
     *
     * If invalid:
     * - return a marker saying "not a BST"
     * - min/max values do not matter anymore for correctness because parent will first check
     *   isBST before using them
     *
     * @param node the current subtree root being processed
     * @return a {@code SubtreeInfo} object describing whether this subtree is a BST,
     *         its size, and its min/max values
     *
     * Time complexity: O(1) work per node, leading to O(n) total over the full traversal.
     * Space complexity: O(h) recursion stack, where h is the height of the tree.
     */
    private SubtreeInfo postOrder(TreeNode node) {
        // Base case:
        // An empty subtree is a valid BST of size 0.
        // We use extreme min/max sentinels so comparisons at the parent become simple and safe.
        if (node == null) {
            return new SubtreeInfo(true, 0, Long.MAX_VALUE, Long.MIN_VALUE);
        }

        // Step 1: Recursively process the left subtree first.
        // Because we are doing post-order traversal, we must fully understand the left subtree
        // before deciding anything about the current node.
        SubtreeInfo leftInfo = postOrder(node.left);

        // Step 2: Recursively process the right subtree.
        // Again, we need complete information from the right side before validating the current subtree.
        SubtreeInfo rightInfo = postOrder(node.right);

        // Step 3: Check whether the current subtree is a valid BST.
        // The subtree rooted at 'node' is a BST only if:
        // - left subtree is a BST
        // - right subtree is a BST
        // - every value in left subtree is smaller than node.val
        //   -> equivalent to leftInfo.maxValue < node.val
        // - every value in right subtree is greater than node.val
        //   -> equivalent to node.val < rightInfo.minValue
        if (leftInfo.isBST
                && rightInfo.isBST
                && leftInfo.maxValue < node.val
                && node.val < rightInfo.minValue) {

            // Step 4: Since the current subtree is valid, compute its size.
            int currentSize = leftInfo.size + rightInfo.size + 1;

            // Step 5: Update the global answer.
            // This ensures we remember the largest BST seen anywhere in the tree.
            largestBSTSize = Math.max(largestBSTSize, currentSize);

            // Step 6: Compute the minimum value in this valid subtree.
            // If the left subtree is empty, leftInfo.minValue is +infinity,
            // so Math.min will correctly choose node.val.
            long currentMin = Math.min(leftInfo.minValue, node.val);

            // Step 7: Compute the maximum value in this valid subtree.
            // If the right subtree is empty, rightInfo.maxValue is -infinity,
            // so Math.max will correctly choose node.val.
            long currentMax = Math.max(rightInfo.maxValue, node.val);

            // Step 8: Return a valid summary upward to the parent.
            return new SubtreeInfo(true, currentSize, currentMin, currentMax);
        }

        // If we reach here, the current subtree is NOT a BST.
        // We return isBST = false.
        // The size/min/max values are not used by the parent when isBST is false,
        // so placeholder values are sufficient.
        return new SubtreeInfo(false, 0, 0, 0);
    }

    /**
     * Builds a binary tree from a level-order array representation where {@code null}
     * means the node is absent.
     *
     * Example:
     * [10, 5, 15, 1, 8, null, 7]
     *
     * Construction process:
     * - Create the root from the first element.
     * - Use a queue to assign children level by level.
     * - For each node removed from the queue:
     *   - read next array value as left child
     *   - read next array value as right child
     * - Skip null entries.
     *
     * @param values level-order representation of the tree
     * @return the root of the constructed binary tree
     *
     * Time complexity: O(n), where n is the number of array entries.
     * Space complexity: O(n), due to the queue and created nodes.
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
     * Verified expected outputs:
     * - Example 1: 3
     * - Example 2: 3
     *
     * @param args command-line arguments (not used)
     *
     * Time complexity: O(n) per demonstration tree for the algorithm itself.
     * Space complexity: O(h) for recursion during solving, plus O(n) for tree construction.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        Integer[] example1 = {10, 5, 15, 1, 8, null, 7};
        TreeNode root1 = buildTree(example1);
        int result1 = solution.largestBSTSubtree(root1);
        System.out.println("Example 1 Output: " + result1);

        Integer[] example2 = {25, 18, 50, 19, 20, 35, 60};
        TreeNode root2 = buildTree(example2);
        int result2 = solution.largestBSTSubtree(root2);
        System.out.println("Example 2 Output: " + result2);

        Integer[] extraExample = {2, 1, 3};
        TreeNode root3 = buildTree(extraExample);
        int result3 = solution.largestBSTSubtree(root3);
        System.out.println("Extra Example Output: " + result3);
    }
}