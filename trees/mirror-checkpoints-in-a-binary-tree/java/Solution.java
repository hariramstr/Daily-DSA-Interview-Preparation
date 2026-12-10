import java.util.*;

/*
Problem Title: Mirror Checkpoints in a Binary Tree

Problem Description:
You are given the root of a binary tree representing checkpoints in a facility.
A checkpoint is called a mirror checkpoint if it has both a left child and a right child,
and the values stored in those two children are equal.

Your task is to return the number of mirror checkpoints in the tree.

Important details:
- Only the immediate children of a node matter.
- You do not compare entire subtrees.
- You do not compare a node with unrelated nodes elsewhere in the tree.
- If a node has only one child or no children, it cannot be a mirror checkpoint.

Constraints:
- The number of nodes in the tree is in the range [0, 1000].
- Node values are integers in the range [-1000, 1000].
- The tree may be empty.

Examples:
1) Input: root = [5,3,3,1,2,2,1]
   The root has children 3 and 3, so it counts.
   The left child has children 1 and 2, so it does not count.
   The right child has children 2 and 1, so it does not count.
   Answer: 1

2) Input: root = [4,7,7,6,6,null,6]
   The root has children 7 and 7, so it counts.
   The left child has children 6 and 6, so it counts.
   The right child has only one child, so it does not count.
   Answer: 2

Goal:
Traverse the tree once and count how many nodes have two children with equal values.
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
     * Counts how many nodes in the binary tree are mirror checkpoints.
     *
     * A node is counted if:
     * 1. It has a left child
     * 2. It has a right child
     * 3. The left child's value equals the right child's value
     *
     * This method uses a depth-first traversal and checks each node exactly once.
     *
     * @param root the root of the binary tree; may be null for an empty tree
     * @return the number of mirror checkpoints in the tree
     *
     * Time complexity: O(n), where n is the number of nodes in the tree,
     * because every node is visited once.
     *
     * Space complexity: O(h), where h is the height of the tree,
     * due to the recursion stack. In the worst case of a skewed tree, this is O(n).
     */
    public int countMirrorCheckpoints(TreeNode root) {
        return dfsCount(root);
    }

    /**
     * Recursively traverses the tree and returns the number of mirror checkpoints
     * found in the subtree rooted at the given node.
     *
     * @param node the current node being processed
     * @return the number of mirror checkpoints in this subtree
     *
     * Time complexity: O(n), where n is the number of nodes in the subtree,
     * because each node is processed once.
     *
     * Space complexity: O(h), where h is the height of the subtree,
     * due to recursive call stack usage.
     */
    public int dfsCount(TreeNode node) {
        // Base case:
        // If the current node is null, there is no checkpoint here,
        // and there are no nodes below it to inspect.
        // So the count contributed by this path is 0.
        if (node == null) {
            return 0;
        }

        // Start with 0 for the current node.
        int currentCount = 0;

        // A node can only be a mirror checkpoint if it has BOTH children.
        // If either child is missing, it does not qualify.
        if (node.left != null && node.right != null) {
            // Now compare the values of the immediate left and right children.
            // We do NOT compare subtrees.
            // We do NOT compare grandchildren.
            // We only compare node.left.val and node.right.val.
            if (node.left.val == node.right.val) {
                currentCount = 1;
            }
        }

        // Recursively count mirror checkpoints in the left subtree.
        int leftCount = dfsCount(node.left);

        // Recursively count mirror checkpoints in the right subtree.
        int rightCount = dfsCount(node.right);

        // Total count for this subtree is:
        // count from current node
        // + count from left subtree
        // + count from right subtree
        return currentCount + leftCount + rightCount;
    }

    /**
     * Builds a binary tree from a level-order array representation.
     *
     * The input list uses null values to represent missing nodes.
     * For example:
     * [5, 3, 3, 1, 2, 2, 1]
     * corresponds to a complete level-order construction.
     *
     * This helper is used only for demonstration in main.
     *
     * @param values the level-order node values, where null means no node
     * @return the root of the constructed binary tree, or null if the input is empty
     *
     * Time complexity: O(n), where n is the number of entries in the list,
     * because each value is processed at most once.
     *
     * Space complexity: O(n), due to the queue used for level-order construction.
     */
    public TreeNode buildTree(Integer[] values) {
        // If the array is null, empty, or starts with null,
        // then the tree is empty.
        if (values == null || values.length == 0 || values[0] == null) {
            return null;
        }

        // Create the root from the first value.
        TreeNode root = new TreeNode(values[0]);

        // Queue for processing nodes level by level.
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        // Index points to the next value in the array that we have not used yet.
        int index = 1;

        // Continue while there are parent nodes waiting in the queue
        // and there are still values left in the input array.
        while (!queue.isEmpty() && index < values.length) {
            // Get the next parent node whose children we want to assign.
            TreeNode current = queue.poll();

            // Assign left child if there is still an available value.
            if (index < values.length) {
                Integer leftValue = values[index];
                index++;

                // If the value is not null, create the left child node.
                if (leftValue != null) {
                    current.left = new TreeNode(leftValue);
                    queue.offer(current.left);
                }
            }

            // Assign right child if there is still an available value.
            if (index < values.length) {
                Integer rightValue = values[index];
                index++;

                // If the value is not null, create the right child node.
                if (rightValue != null) {
                    current.right = new TreeNode(rightValue);
                    queue.offer(current.right);
                }
            }
        }

        return root;
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * It builds the trees, runs the counting algorithm, and prints the results.
     *
     * @param args command-line arguments; not used
     * @return nothing
     *
     * Time complexity: O(n) per demonstration tree, because building and counting
     * each tree are both linear in the number of nodes.
     *
     * Space complexity: O(n), mainly from tree construction and traversal support.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Tree: [5,3,3,1,2,2,1]
        // Root has children 3 and 3 -> counts as 1
        // Left child has children 1 and 2 -> not equal
        // Right child has children 2 and 1 -> not equal
        // Total expected answer: 1
        Integer[] example1 = {5, 3, 3, 1, 2, 2, 1};
        TreeNode root1 = solution.buildTree(example1);
        int result1 = solution.countMirrorCheckpoints(root1);
        System.out.println("Example 1 result: " + result1);
        System.out.println("Expected: 1");

        // Example 2:
        // Tree: [4,7,7,6,6,null,6]
        // Root has children 7 and 7 -> counts as 1
        // Left child has children 6 and 6 -> counts as 1
        // Right child has only one child -> does not count
        // Total expected answer: 2
        Integer[] example2 = {4, 7, 7, 6, 6, null, 6};
        TreeNode root2 = solution.buildTree(example2);
        int result2 = solution.countMirrorCheckpoints(root2);
        System.out.println("Example 2 result: " + result2);
        System.out.println("Expected: 2");

        // Additional demonstration: empty tree
        Integer[] example3 = {};
        TreeNode root3 = solution.buildTree(example3);
        int result3 = solution.countMirrorCheckpoints(root3);
        System.out.println("Empty tree result: " + result3);
        System.out.println("Expected: 0");

        // Additional demonstration: single node tree
        Integer[] example4 = {10};
        TreeNode root4 = solution.buildTree(example4);
        int result4 = solution.countMirrorCheckpoints(root4);
        System.out.println("Single node tree result: " + result4);
        System.out.println("Expected: 0");
    }
}