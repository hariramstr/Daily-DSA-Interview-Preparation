import java.util.*;

/*
 * Title: Count Rest Stops With Shaded Children
 * Difficulty: Easy
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a binary tree representing rest stops in a park.
 * Each node stores an integer value 0 or 1, where 1 means the stop is shaded
 * and 0 means it is not shaded.
 *
 * A rest stop is considered "comfortable" if it has both a left child and a
 * right child, and both of those children are shaded (value 1). The value of
 * the current node itself does not matter. Your task is to return the number
 * of comfortable rest stops in the tree.
 *
 * This is a simple tree traversal problem. You may solve it using either
 * depth-first search (recursive or iterative) or breadth-first search.
 * Be careful not to count nodes that are missing one child, even if the
 * existing child is shaded.
 *
 * Constraints:
 * - The number of nodes in the tree is in the range [0, 1000].
 * - Each node value is either 0 or 1.
 * - The tree is a binary tree and is not necessarily complete or balanced.
 *
 * Example 1:
 * Input: root = [0,1,1,1,0,1,1]
 * Output: 2
 * Explanation:
 * - The root has two shaded children, so it is comfortable.
 * - The right child of the root also has two shaded children, so it is comfortable.
 * - The left child of the root is not comfortable because its right child is 0.
 *
 * Example 2:
 * Input: root = [1,1,null,1,1]
 * Output: 1
 * Explanation:
 * - Only the node at the second position has both left and right children,
 *   and both of those children are shaded.
 * - The root is not counted because it does not have a right child.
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
         * @param val the value stored in the node (0 or 1)
         */
        TreeNode(int val) {
            this.val = val;
        }

        /**
         * Creates a tree node with the given value and children.
         *
         * @param val the value stored in the node (0 or 1)
         * @param left the left child
         * @param right the right child
         */
        TreeNode(int val, TreeNode left, TreeNode right) {
            this.val = val;
            this.left = left;
            this.right = right;
        }
    }

    /**
     * Counts how many nodes in the binary tree are "comfortable".
     * A node is comfortable if:
     * 1) it has a left child,
     * 2) it has a right child,
     * 3) the left child's value is 1,
     * 4) the right child's value is 1.
     *
     * This method uses a recursive depth-first traversal.
     *
     * @param root the root of the binary tree
     * @return the total number of comfortable rest stops in the tree
     *
     * Time complexity: O(n), where n is the number of nodes in the tree,
     * because each node is visited exactly once.
     * Space complexity: O(h), where h is the height of the tree due to
     * recursion stack usage. In the worst case, this can be O(n).
     */
    public int countComfortableRestStops(TreeNode root) {
        return dfs(root);
    }

    /**
     * Recursively traverses the tree and counts comfortable nodes.
     *
     * @param node the current node being processed
     * @return the number of comfortable nodes in the subtree rooted at {@code node}
     *
     * Time complexity: O(n), where n is the number of nodes in this subtree,
     * because each node is processed once.
     * Space complexity: O(h), where h is the height of this subtree due to
     * recursive call stack usage.
     */
    public int dfs(TreeNode node) {
        // Step 1:
        // If the current node is null, there is no node to inspect,
        // so this subtree contributes 0 comfortable rest stops.
        if (node == null) {
            return 0;
        }

        // Step 2:
        // Start by assuming the current node is NOT comfortable.
        // We will change this to 1 only if all required conditions are met.
        int currentCount = 0;

        // Step 3:
        // A node can only be comfortable if it has BOTH children.
        // If one child is missing, it must not be counted.
        if (node.left != null && node.right != null) {

            // Step 4:
            // Now that we know both children exist, check whether both children
            // are shaded, meaning both child values must be exactly 1.
            if (node.left.val == 1 && node.right.val == 1) {
                currentCount = 1;
            }
        }

        // Step 5:
        // Recursively count comfortable nodes in the left subtree.
        int leftCount = dfs(node.left);

        // Step 6:
        // Recursively count comfortable nodes in the right subtree.
        int rightCount = dfs(node.right);

        // Step 7:
        // The total for this subtree is:
        // - 1 if the current node is comfortable, otherwise 0
        // - plus all comfortable nodes in the left subtree
        // - plus all comfortable nodes in the right subtree
        return currentCount + leftCount + rightCount;
    }

    /**
     * Alternative iterative solution using breadth-first search.
     * This is included for learning purposes and demonstrates another valid approach.
     *
     * @param root the root of the binary tree
     * @return the total number of comfortable rest stops in the tree
     *
     * Time complexity: O(n), where n is the number of nodes in the tree,
     * because each node is added to and removed from the queue once.
     * Space complexity: O(w), where w is the maximum width of the tree,
     * due to the queue used for level-order traversal.
     */
    public int countComfortableRestStopsBFS(TreeNode root) {
        // If the tree is empty, there are no comfortable rest stops.
        if (root == null) {
            return 0;
        }

        // This variable will store the final answer.
        int count = 0;

        // Queue for breadth-first traversal.
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        // Continue until every node has been processed.
        while (!queue.isEmpty()) {
            // Remove the next node from the queue.
            TreeNode current = queue.poll();

            // Check whether the current node is comfortable.
            // It must have both children, and both child values must be 1.
            if (current.left != null && current.right != null
                    && current.left.val == 1 && current.right.val == 1) {
                count++;
            }

            // Add the left child to the queue if it exists,
            // so it can be processed later.
            if (current.left != null) {
                queue.offer(current.left);
            }

            // Add the right child to the queue if it exists,
            // so it can be processed later.
            if (current.right != null) {
                queue.offer(current.right);
            }
        }

        // Return the total number of comfortable nodes found.
        return count;
    }

    /**
     * Builds a binary tree from a level-order array representation where null
     * means the node is missing.
     *
     * Example:
     * [0, 1, 1, 1, 0, 1, 1]
     *
     * @param values the level-order representation of the tree
     * @return the root of the constructed binary tree
     *
     * Time complexity: O(n), where n is the number of array elements,
     * because each element is processed at most once.
     * Space complexity: O(n), due to the queue and the created tree nodes.
     */
    public TreeNode buildTree(Integer[] values) {
        // If the input array is null, empty, or starts with null,
        // then the tree is empty.
        if (values == null || values.length == 0 || values[0] == null) {
            return null;
        }

        // Create the root node from the first element.
        TreeNode root = new TreeNode(values[0]);

        // Queue used to assign children level by level.
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        // Index points to the next value in the array that has not yet been used.
        int index = 1;

        // Process nodes in level-order until we run out of nodes or values.
        while (!queue.isEmpty() && index < values.length) {
            TreeNode current = queue.poll();

            // Try to assign the left child.
            if (index < values.length && values[index] != null) {
                current.left = new TreeNode(values[index]);
                queue.offer(current.left);
            }
            index++;

            // Try to assign the right child.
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
     * @param args command-line arguments (not used)
     *
     * Time complexity: O(n) per demonstration tree construction and count.
     * Space complexity: O(n) for tree construction and traversal support structures.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Input: [0,1,1,1,0,1,1]
        // Tree structure by level:
        //         0
        //       /   \
        //      1     1
        //     / \   / \
        //    1   0 1   1
        //
        // Comfortable nodes:
        // - Root: left child = 1, right child = 1 => comfortable
        // - Left child of root: children are 1 and 0 => not comfortable
        // - Right child of root: children are 1 and 1 => comfortable
        // Total = 2
        Integer[] example1 = {0, 1, 1, 1, 0, 1, 1};
        TreeNode root1 = solution.buildTree(example1);
        int result1 = solution.countComfortableRestStops(root1);
        System.out.println("Example 1 Output: " + result1);

        // Example 2:
        // Input: [1,1,null,1,1]
        // Tree structure by level:
        //       1
        //      /
        //     1
        //    / \
        //   1   1
        //
        // Comfortable nodes:
        // - Root: missing right child => not comfortable
        // - Left child of root: has two children, both are 1 => comfortable
        // Total = 1
        Integer[] example2 = {1, 1, null, 1, 1};
        TreeNode root2 = solution.buildTree(example2);
        int result2 = solution.countComfortableRestStops(root2);
        System.out.println("Example 2 Output: " + result2);

        // Additional quick check: empty tree
        Integer[] example3 = {};
        TreeNode root3 = solution.buildTree(example3);
        int result3 = solution.countComfortableRestStops(root3);
        System.out.println("Empty Tree Output: " + result3);

        // Additional quick check using BFS version on Example 1
        int bfsResult1 = solution.countComfortableRestStopsBFS(root1);
        System.out.println("Example 1 Output using BFS: " + bfsResult1);
    }
}