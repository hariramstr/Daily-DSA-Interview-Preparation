import java.util.*;

/*
Problem Title: Find the Deepest Node Whose Subtree Fits a Height Budget

Problem Description:
You are given the root of a binary tree and an integer k. For any node, define the height
of its subtree as the number of edges on the longest path from that node down to any leaf
in its own subtree. A leaf therefore has subtree height 0.

Your task is to return the value of the deepest node whose subtree height is less than or
equal to k.

If multiple nodes are at the same deepest level and all satisfy the condition, return the
leftmost one among them. The root is at depth 0, its children are at depth 1, and so on.
If no node satisfies the condition, return -1.

This problem is useful in systems that need to find the lowest component in a hierarchy
whose internal complexity still stays within a fixed limit. The challenge is that the
answer depends on both downward information (subtree height) and global traversal order
(deepest, then leftmost tie-breaking).

Constraints:
- The number of nodes in the tree is in the range [1, 10^5].
- -10^9 <= Node.val <= 10^9
- 0 <= k <= 10^5
- The tree is a standard binary tree node structure with val, left, and right.

Example 1:
Input: root = [7,4,9,2,6,null,12,1,3], k = 1
Output: 2
Explanation: Nodes with subtree height <= 1 include leaves and nodes 2, 6, and 12.
The deepest valid nodes are at depth 2: node 2, node 6, and node 12. The leftmost among them is 2.

Example 2:
Input: root = [5,3,8,1,4,7,10,null,2], k = 0
Output: 2
Explanation: Only leaves have subtree height 0. The leaves are 2, 4, 7, and 10.
The deepest leaf is node 2 at depth 3, so the answer is 2.
*/

public class Solution {

    /**
     * Standard binary tree node definition.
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
     * Helper object used during the iterative post-order traversal.
     * It stores:
     * 1) the current node,
     * 2) its depth from the root,
     * 3) whether the node has already been expanded once.
     *
     * The "visited" flag lets us simulate recursion safely for very deep trees,
     * avoiding stack overflow for up to 100,000 nodes.
     */
    private static class State {
        TreeNode node;
        int depth;
        boolean visited;

        State(TreeNode node, int depth, boolean visited) {
            this.node = node;
            this.depth = depth;
            this.visited = visited;
        }
    }

    /**
     * Finds the value of the deepest node whose subtree height is less than or equal to k.
     * If multiple valid nodes are at the same deepest depth, the leftmost one is returned.
     * If no node satisfies the condition, returns -1.
     *
     * Algorithm idea:
     * - We need subtree heights, which are naturally computed bottom-up.
     * - We also need the deepest valid node, with leftmost tie-breaking.
     * - To avoid recursion depth issues on large trees, we use an iterative post-order traversal.
     * - During post-order:
     *   1) compute left subtree height
     *   2) compute right subtree height
     *   3) compute current node's subtree height = max(left, right) + 1
     *      with leaf height = 0
     * - While processing each node, if its subtree height <= k, it is a valid candidate.
     * - We update the answer only when:
     *   1) this node is deeper than the current best, or
     *   2) same depth but encountered earlier in left-to-right order
     *
     * Important tie-breaking detail:
     * - We want the leftmost node among nodes at the same deepest level.
     * - Our traversal pushes right child before left child, so left subtree is processed first.
     * - Therefore, among nodes at the same depth, the leftmost valid node is encountered first.
     * - Because of that, when depths are equal, we do NOT replace the current answer.
     *
     * @param root the root of the binary tree
     * @param k the maximum allowed subtree height
     * @return the value of the deepest valid node, or -1 if none exists
     * Time complexity: O(n), where n is the number of nodes in the tree
     * Space complexity: O(n), due to the explicit stack and height map
     */
    public int findDeepestNodeWithinHeightBudget(TreeNode root, int k) {
        if (root == null) {
            return -1;
        }

        // This map stores the already-computed subtree height for each node.
        // We use IdentityHashMap semantics via regular HashMap because TreeNode
        // objects are unique references and do not override equals/hashCode.
        Map<TreeNode, Integer> heightMap = new HashMap<>();

        // Explicit stack for iterative post-order traversal.
        Deque<State> stack = new ArrayDeque<>();
        stack.push(new State(root, 0, false));

        // Track the best answer found so far.
        // bestDepth starts at -1 so any valid node at depth >= 0 can replace it.
        int bestDepth = -1;
        int bestValue = -1;

        while (!stack.isEmpty()) {
            State current = stack.pop();

            if (current.node == null) {
                continue;
            }

            if (!current.visited) {
                // First time we see this node:
                // We push it back as "visited = true", meaning:
                // "Process this node after its children have been processed."
                stack.push(new State(current.node, current.depth, true));

                // Push right child first, then left child.
                // Because stack is LIFO, left child will be processed before right child.
                // This preserves left-to-right order for tie-breaking.
                if (current.node.right != null) {
                    stack.push(new State(current.node.right, current.depth + 1, false));
                }
                if (current.node.left != null) {
                    stack.push(new State(current.node.left, current.depth + 1, false));
                }
            } else {
                // Second time we see this node:
                // At this point, both children (if any) have already had their subtree heights computed.

                // For a missing child, we use height -1.
                // Why -1?
                // Because for a leaf:
                //   max(-1, -1) + 1 = 0
                // which correctly gives leaf height = 0.
                int leftHeight = current.node.left == null ? -1 : heightMap.get(current.node.left);
                int rightHeight = current.node.right == null ? -1 : heightMap.get(current.node.right);

                // Compute this node's subtree height.
                int currentHeight = Math.max(leftHeight, rightHeight) + 1;

                // Store it so the parent can use it later.
                heightMap.put(current.node, currentHeight);

                // Check whether this node satisfies the height budget.
                if (currentHeight <= k) {
                    // If this node is deeper than the best one seen so far,
                    // it becomes the new answer.
                    if (current.depth > bestDepth) {
                        bestDepth = current.depth;
                        bestValue = current.node.val;
                    }
                    // If current.depth == bestDepth, we do nothing.
                    // That is intentional:
                    // the first valid node encountered at this depth is the leftmost one,
                    // due to our left-before-right processing order.
                }
            }
        }

        return bestValue;
    }

    /**
     * Builds a binary tree from a level-order array representation.
     * Null values represent missing children.
     *
     * Example:
     * [7, 4, 9, 2, 6, null, 12, 1, 3]
     *
     * This helper is used only for demonstration in main.
     *
     * @param values level-order node values, where null means no node
     * @return the root of the constructed binary tree
     * Time complexity: O(n), where n is the number of array entries
     * Space complexity: O(n), for the queue used during construction
     */
    public static TreeNode buildTree(Integer[] values) {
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
     * It also prints the expected outputs so the behavior is easy to verify.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per demonstration tree
     * Space complexity: O(n) per demonstration tree
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        // Tree: [7,4,9,2,6,null,12,1,3], k = 1
        // Correct answer: 2
        Integer[] example1 = {7, 4, 9, 2, 6, null, 12, 1, 3};
        TreeNode root1 = buildTree(example1);
        int result1 = solution.findDeepestNodeWithinHeightBudget(root1, 1);
        System.out.println("Example 1 Output: " + result1); // Expected: 2

        // Example 2
        // Tree: [5,3,8,1,4,7,10,null,2], k = 0
        // Correct answer: 2
        Integer[] example2 = {5, 3, 8, 1, 4, 7, 10, null, 2};
        TreeNode root2 = buildTree(example2);
        int result2 = solution.findDeepestNodeWithinHeightBudget(root2, 0);
        System.out.println("Example 2 Output: " + result2); // Expected: 2

        // Additional quick sanity check:
        // Single-node tree, k = 0
        // Root is a leaf, so answer should be the root itself.
        Integer[] example3 = {42};
        TreeNode root3 = buildTree(example3);
        int result3 = solution.findDeepestNodeWithinHeightBudget(root3, 0);
        System.out.println("Example 3 Output: " + result3); // Expected: 42
    }
}