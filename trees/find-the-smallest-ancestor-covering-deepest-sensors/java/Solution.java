import java.util.*;

/*
Problem Title: Find the Smallest Ancestor Covering Deepest Sensors

Problem Description:
You are given the root of a binary tree representing a sensor network. Each node stores a unique sensor ID.
A sensor with no children is considered an endpoint sensor. Among all endpoint sensors, some may lie at the
maximum depth of the tree. Your task is to return the sensor ID of the smallest subtree that contains all
endpoint sensors at this maximum depth. In other words, find the lowest node in the tree such that every
deepest endpoint sensor appears somewhere in its subtree.

If there is only one deepest endpoint sensor, the answer is that sensor itself. If multiple deepest endpoint
sensors exist in different branches, the answer may be one of their ancestors. The returned node must be the
lowest possible such node.

This problem should be solved efficiently for large trees. A brute-force approach that repeatedly scans
subtrees is unlikely to pass.

Constraints:
- The number of nodes in the tree is in the range [1, 100000].
- Node values are unique integers in the range [1, 10^9].
- The tree is a binary tree and may be highly unbalanced.
- You must return the value of the answer node.

Example 1:
Input: root = [7,3,11,1,5,null,13,null,null,4,6]
Output: 5
Explanation: The deepest endpoint sensors are 4 and 6, both at the same maximum depth. The smallest subtree
containing both is rooted at node 5, so the answer is 5.

Example 2:
Input: root = [10,6,15,3,8,null,20,null,4]
Output: 4
Explanation: Node 4 is the only endpoint sensor at the maximum depth, so the smallest subtree covering all
deepest endpoint sensors is the node 4 itself.

Approach:
We solve this in one post-order traversal.

For every node, we compute:
1. The maximum depth of any leaf inside its subtree.
2. The node that is the smallest subtree containing all leaves at that maximum depth.

Key idea:
- If the deepest leaves in the left subtree are deeper than those in the right subtree,
  then the answer for the current subtree must come entirely from the left subtree.
- If the deepest leaves in the right subtree are deeper, the answer comes from the right subtree.
- If both sides have deepest leaves at the same depth, then the current node is the lowest node
  that contains all of them, so the answer becomes the current node.

This is the classic "smallest subtree with all deepest nodes" logic, and because deepest nodes in a tree
are always leaves, it exactly matches this problem.

The algorithm runs in O(n) time because each node is processed once.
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
         * @param val the sensor ID stored in this node
         */
        TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * Helper object returned by the DFS.
     * It stores:
     * - depth: the maximum leaf depth reachable from the current node
     * - answer: the root of the smallest subtree containing all deepest leaves in this subtree
     */
    private static class Result {
        int depth;
        TreeNode answer;

        /**
         * Creates a result pair.
         *
         * @param depth maximum leaf depth in the current subtree
         * @param answer smallest subtree root containing all deepest leaves in the current subtree
         */
        Result(int depth, TreeNode answer) {
            this.depth = depth;
            this.answer = answer;
        }
    }

    /**
     * Returns the sensor ID of the smallest subtree that contains all deepest endpoint sensors.
     *
     * The method performs a single post-order traversal. For each node, it compares the deepest
     * leaf depth from the left and right subtrees:
     * - If left is deeper, the answer is inherited from the left subtree.
     * - If right is deeper, the answer is inherited from the right subtree.
     * - If both are equally deep, the current node becomes the answer because it is the lowest
     *   common ancestor of all deepest leaves in its subtree.
     *
     * @param root the root of the binary tree
     * @return the value of the lowest node whose subtree contains all deepest endpoint sensors
     * @implNote Time complexity: O(n), where n is the number of nodes in the tree
     * @implNote Space complexity: O(h) due to recursion stack, where h is the tree height;
     *           in the worst case of a skewed tree, this is O(n)
     */
    public int smallestSubtreeCoveringDeepestSensors(TreeNode root) {
        return dfs(root, 0).answer.val;
    }

    /**
     * Recursive post-order DFS that computes, for each subtree:
     * 1. The maximum depth of any leaf in that subtree.
     * 2. The smallest subtree root containing all leaves at that maximum depth.
     *
     * Very detailed reasoning:
     *
     * 1. We pass the current depth into the recursion.
     * 2. If the current node is a leaf, then:
     *    - The deepest leaf in this subtree is this node itself.
     *    - The smallest subtree containing all deepest leaves is also this node.
     * 3. Otherwise, we recursively solve the left and/or right subtree.
     * 4. After getting results from children:
     *    - If only one child exists, all deepest leaves must be in that child's subtree.
     *    - If both children exist:
     *         a) left deeper than right  -> answer comes from left
     *         b) right deeper than left  -> answer comes from right
     *         c) equal depth             -> deepest leaves exist on both sides,
     *                                      so current node is the smallest subtree covering all
     * 5. We return the computed pair upward.
     *
     * @param node the current node being processed
     * @param depth the depth of the current node from the root, where root depth is 0
     * @return a Result containing the deepest leaf depth and the smallest subtree root for this subtree
     * @implNote Time complexity: O(n), because each node is visited exactly once
     * @implNote Space complexity: O(h) recursion stack, where h is the height of the tree
     */
    private Result dfs(TreeNode node, int depth) {
        // Safety check. In this implementation we avoid calling dfs on null in most cases,
        // but keeping this branch makes the helper more robust and easier to understand.
        if (node == null) {
            // We use depth - 1 so that a missing child is considered "shallower" than any real node.
            return new Result(depth - 1, null);
        }

        // If this node has no children, it is an endpoint sensor (leaf).
        // Therefore:
        // - The deepest leaf in this subtree is this node itself at the current depth.
        // - The smallest subtree containing all deepest leaves is just this node.
        if (node.left == null && node.right == null) {
            return new Result(depth, node);
        }

        // Recursively process the left subtree if it exists.
        Result leftResult = null;
        if (node.left != null) {
            leftResult = dfs(node.left, depth + 1);
        }

        // Recursively process the right subtree if it exists.
        Result rightResult = null;
        if (node.right != null) {
            rightResult = dfs(node.right, depth + 1);
        }

        // Case 1: only right child exists.
        // Then every leaf in this subtree lies in the right subtree,
        // so the answer is exactly the right subtree's answer.
        if (leftResult == null) {
            return new Result(rightResult.depth, rightResult.answer);
        }

        // Case 2: only left child exists.
        // Then every leaf in this subtree lies in the left subtree,
        // so the answer is exactly the left subtree's answer.
        if (rightResult == null) {
            return new Result(leftResult.depth, leftResult.answer);
        }

        // Case 3: both children exist.
        // Compare the deepest leaf depths from both sides.
        if (leftResult.depth > rightResult.depth) {
            // The deepest leaves are strictly deeper on the left side.
            // Therefore, all globally deepest leaves for this subtree are in the left subtree,
            // and the smallest covering subtree is whatever the left subtree already computed.
            return new Result(leftResult.depth, leftResult.answer);
        } else if (rightResult.depth > leftResult.depth) {
            // Symmetric reasoning: deepest leaves are strictly deeper on the right side.
            return new Result(rightResult.depth, rightResult.answer);
        } else {
            // Both sides contain deepest leaves at the same maximum depth.
            // That means the current node is the first node that has all of them beneath it.
            // So the smallest subtree containing all deepest leaves in this subtree is the current node.
            return new Result(leftResult.depth, node);
        }
    }

    /**
     * Builds a binary tree from a level-order array representation where null means missing child.
     *
     * Example:
     * [7, 3, 11, 1, 5, null, 13, null, null, 4, 6]
     *
     * Construction rule:
     * - The first element is the root.
     * - For each node removed from the queue, consume the next array element as its left child,
     *   and the next one after that as its right child.
     *
     * @param values level-order representation of the tree, using null for absent nodes
     * @return the root of the constructed binary tree, or null if the input is empty or starts with null
     * @implNote Time complexity: O(n), where n is the number of array entries
     * @implNote Space complexity: O(n), due to the queue and created nodes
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
     * Expected outputs:
     * Example 1 -> 5
     * Example 2 -> 4
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * @implNote Time complexity: O(n) per demonstration tree build and solve
     * @implNote Space complexity: O(n) for tree construction plus recursion/queue usage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        Integer[] example1 = {7, 3, 11, 1, 5, null, 13, null, null, 4, 6};
        TreeNode root1 = solution.buildTree(example1);
        int answer1 = solution.smallestSubtreeCoveringDeepestSensors(root1);
        System.out.println(answer1); // Expected: 5

        Integer[] example2 = {10, 6, 15, 3, 8, null, 20, null, 4};
        TreeNode root2 = solution.buildTree(example2);
        int answer2 = solution.smallestSubtreeCoveringDeepestSensors(root2);
        System.out.println(answer2); // Expected: 4
    }
}