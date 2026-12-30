import java.util.*;

/*
 * Title: Find the Earliest Overloaded Ancestor
 * Difficulty: Medium
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a binary tree representing a hierarchy of processing units
 * in a distributed system. Each node stores an integer load value. For any node,
 * define its path sum as the sum of load values from the root down to that node, inclusive.
 *
 * A node is called overloaded if its path sum is strictly greater than a given threshold
 * limit. Your task is to return the value of the shallowest overloaded node in the tree.
 * If multiple overloaded nodes exist at the same minimum depth, return the leftmost one
 * according to normal binary tree order. If no node is overloaded, return -1.
 *
 * This problem is intended to test tree traversal, level-order processing, and careful
 * handling of cumulative state while exploring nodes. A correct solution should detect
 * the earliest overloaded node by depth, not merely any overloaded node. Because leftmost
 * order matters when depths are equal, traversal order is important.
 *
 * You may assume the tree is represented using the common binary tree node structure
 * with fields val, left, and right.
 *
 * Constraints:
 * - The number of nodes in the tree is in the range [1, 10^5].
 * - -10^4 <= Node.val <= 10^4
 * - -10^9 <= limit <= 10^9
 * - The tree is not necessarily balanced.
 *
 * Example 1:
 * Input: root = [5,3,8,2,4,null,10], limit = 10
 * Output: 8
 * Explanation: Path sums are 5, 8, 13, 10, 12, and 23. The overloaded nodes are 8, 4, and 10.
 * The shallowest overloaded node is 8.
 *
 * Example 2:
 * Input: root = [1,2,3,4,null,-2,5], limit = 6
 * Output: 4
 * Explanation: Path sums are 1, 3, 4, 7, 2, and 9. The overloaded nodes are 4 and 5.
 * Node 4 appears at a smaller depth than node 5, so the answer is 4.
 */

public class Solution {

    /**
     * Basic binary tree node definition used by the solution.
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
     * Helper state object used during breadth-first traversal.
     * It stores:
     * 1. the current tree node
     * 2. the path sum from the root to this node
     *
     * We keep the path sum together with the node so that when we visit children,
     * we can immediately compute each child's path sum.
     */
    private static class State {
        TreeNode node;
        long pathSum;

        State(TreeNode node, long pathSum) {
            this.node = node;
            this.pathSum = pathSum;
        }
    }

    /**
     * Finds the value of the shallowest overloaded node in the binary tree.
     *
     * The algorithm uses breadth-first search (level-order traversal), which is the
     * correct strategy because:
     * - BFS visits nodes level by level, so the first overloaded node found is guaranteed
     *   to be at the minimum depth.
     * - Within the same depth, BFS processes the left child before the right child,
     *   so the first overloaded node found at that depth is also the leftmost one.
     *
     * @param root the root of the binary tree
     * @param limit the overload threshold; a node is overloaded if its root-to-node path sum is strictly greater than this value
     * @return the value of the shallowest overloaded node, or -1 if no overloaded node exists
     *
     * Time complexity: O(n), where n is the number of nodes in the tree, because each node is visited once.
     * Space complexity: O(w), where w is the maximum width of the tree; in the worst case this can be O(n).
     */
    public int findEarliestOverloadedAncestor(TreeNode root, int limit) {
        // Even though the constraints say there is at least one node,
        // handling null makes the method safer and more reusable.
        if (root == null) {
            return -1;
        }

        // We use a queue for standard BFS / level-order traversal.
        Queue<State> queue = new ArrayDeque<>();

        // The root's path sum is simply its own value, because the path starts at the root.
        queue.offer(new State(root, root.val));

        // Process nodes in FIFO order:
        // - all nodes at depth 0
        // - then all nodes at depth 1
        // - then all nodes at depth 2
        // and so on.
        //
        // This ordering is exactly what we need to guarantee "shallowest first".
        while (!queue.isEmpty()) {
            State current = queue.poll();
            TreeNode node = current.node;
            long currentPathSum = current.pathSum;

            // VERY IMPORTANT:
            // The moment we encounter a node whose path sum is strictly greater than limit,
            // we can immediately return its value.
            //
            // Why is this correct?
            // 1. Because BFS ensures this node is at the smallest possible depth among all
            //    not-yet-visited nodes.
            // 2. Because we enqueue left child before right child, if multiple overloaded
            //    nodes exist at the same depth, the leftmost one is visited first.
            if (currentPathSum > limit) {
                return node.val;
            }

            // Explore the left child first.
            // This preserves normal left-to-right order within the same level.
            if (node.left != null) {
                long leftPathSum = currentPathSum + node.left.val;
                queue.offer(new State(node.left, leftPathSum));
            }

            // Then explore the right child.
            if (node.right != null) {
                long rightPathSum = currentPathSum + node.right.val;
                queue.offer(new State(node.right, rightPathSum));
            }
        }

        // If BFS finishes without finding any overloaded node,
        // then no root-to-node path sum exceeded the limit.
        return -1;
    }

    /**
     * Builds a binary tree from a level-order array representation.
     * Null values indicate missing children.
     *
     * Example:
     * [5, 3, 8, 2, 4, null, 10]
     *
     * corresponds to:
     *         5
     *       /   \
     *      3     8
     *     / \     \
     *    2   4     10
     *
     * @param values the level-order representation of the tree, where null means no node
     * @return the root of the constructed binary tree, or null if the input is empty or starts with null
     *
     * Time complexity: O(n), where n is the number of entries in the array.
     * Space complexity: O(n), due to the queue used during construction.
     */
    public TreeNode buildTree(Integer[] values) {
        if (values == null || values.length == 0 || values[0] == null) {
            return null;
        }

        TreeNode root = new TreeNode(values[0]);
        Queue<TreeNode> queue = new ArrayDeque<>();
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
     * @param args command-line arguments (not used)
     *
     * @return nothing
     *
     * Time complexity: O(n) per demonstration tree, due to tree construction and traversal.
     * Space complexity: O(n), due to the constructed tree and traversal queue.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Tree: [5,3,8,2,4,null,10], limit = 10
        //
        // Path sums:
        // 5 -> 5
        // 3 -> 5 + 3 = 8
        // 8 -> 5 + 8 = 13   overloaded
        // 2 -> 5 + 3 + 2 = 10
        // 4 -> 5 + 3 + 4 = 12 overloaded
        // 10 -> 5 + 8 + 10 = 23 overloaded
        //
        // The shallowest overloaded node is 8.
        Integer[] example1 = {5, 3, 8, 2, 4, null, 10};
        TreeNode root1 = solution.buildTree(example1);
        int result1 = solution.findEarliestOverloadedAncestor(root1, 10);
        System.out.println(result1); // Expected: 8

        // Example 2:
        // Tree: [1,2,3,4,null,-2,5], limit = 6
        //
        // Path sums:
        // 1 -> 1
        // 2 -> 1 + 2 = 3
        // 3 -> 1 + 3 = 4
        // 4 -> 1 + 2 + 4 = 7   overloaded
        // -2 -> 1 + 3 + (-2) = 2
        // 5 -> 1 + 3 + 5 = 9   overloaded
        //
        // Node 4 is overloaded at a smaller depth-order position than 5 among the earliest
        // overloaded nodes encountered by BFS, so the answer is 4.
        Integer[] example2 = {1, 2, 3, 4, null, -2, 5};
        TreeNode root2 = solution.buildTree(example2);
        int result2 = solution.findEarliestOverloadedAncestor(root2, 6);
        System.out.println(result2); // Expected: 4

        // Additional quick check:
        // No overloaded node.
        Integer[] example3 = {1, 1, 1};
        TreeNode root3 = solution.buildTree(example3);
        int result3 = solution.findEarliestOverloadedAncestor(root3, 10);
        System.out.println(result3); // Expected: -1
    }
}