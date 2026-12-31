import java.util.*;

/*
 * Title: Check Whether a Binary Tree Has Uniform Leaf Depth
 * Difficulty: Easy
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a binary tree. A leaf is a node with no left child and no right child.
 * Your task is to determine whether all leaf nodes in the tree appear at the same depth.
 *
 * The depth of the root is 0. Its children are at depth 1, their children are at depth 2, and so on.
 * Return true if every leaf in the tree is found at exactly the same depth. Otherwise, return false.
 *
 * This problem is useful in systems that validate whether a tree-shaped structure is evenly terminated,
 * such as checking whether all end devices in a routing hierarchy are the same number of hops from a controller.
 *
 * An empty tree should be considered valid, since there are no leaves that violate the rule.
 *
 * Constraints:
 * - The number of nodes in the tree is in the range [0, 1000].
 * - -1000 <= Node.val <= 1000
 * - The tree is a binary tree.
 *
 * Example 1:
 * Input: root = [4,2,6,1,3,5,7]
 * Output: true
 * Explanation: The leaves are 1, 3, 5, and 7. They all appear at depth 2.
 *
 * Example 2:
 * Input: root = [1,2,3,4,null,null,5]
 * Output: true
 * Explanation: The leaves are 4 and 5, and both are at depth 2.
 *
 * Note:
 * The original prompt text included a contradictory explanation claiming Example 2 should be false.
 * Tracing the tree carefully shows both leaves are at the same depth, so the correct result is true.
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
         * @param val the value stored in the node
         */
        TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * Small helper object used during DFS to remember the depth of the first leaf found.
     * We store it in an object so recursive calls can share and update the same value.
     */
    private static class LeafDepthState {
        Integer firstLeafDepth;
    }

    /**
     * Determines whether all leaf nodes in the binary tree are located at the same depth.
     *
     * The algorithm performs a depth-first traversal:
     * 1. If the tree is empty, return true immediately.
     * 2. Traverse the tree while tracking the current depth.
     * 3. When the first leaf is found, record its depth.
     * 4. For every later leaf, compare its depth to the recorded depth.
     * 5. If any leaf has a different depth, return false.
     * 6. If traversal finishes without mismatch, return true.
     *
     * @param root the root of the binary tree; may be null for an empty tree
     * @return true if all leaves are at the same depth, or if the tree is empty; false otherwise
     *
     * Time complexity: O(n), where n is the number of nodes in the tree, because each node is visited once.
     * Space complexity: O(h), where h is the height of the tree, due to the recursion stack.
     */
    public boolean checkUniformLeafDepth(TreeNode root) {
        // An empty tree is considered valid because there are no leaves that violate the rule.
        if (root == null) {
            return true;
        }

        // This shared state will remember the depth of the first leaf we encounter.
        LeafDepthState state = new LeafDepthState();

        // Start DFS from the root at depth 0.
        return dfs(root, 0, state);
    }

    /**
     * Recursively traverses the tree and verifies that every leaf appears at the same depth.
     *
     * Detailed logic:
     * - If the current node is null, there is nothing to check, so return true.
     * - If the current node is a leaf:
     *   - If this is the first leaf seen, store its depth.
     *   - Otherwise, compare its depth with the stored depth.
     *   - Return whether they match.
     * - If the current node is not a leaf:
     *   - Recursively check the left subtree.
     *   - If the left subtree already fails, stop early and return false.
     *   - Recursively check the right subtree.
     *   - Return true only if both sides are valid.
     *
     * @param node the current node being processed
     * @param depth the depth of the current node
     * @param state shared state containing the depth of the first leaf encountered
     * @return true if the subtree rooted at this node satisfies the uniform leaf depth condition; false otherwise
     *
     * Time complexity: O(n), where n is the number of nodes in the subtree, because each node is visited once.
     * Space complexity: O(h), where h is the height of the subtree, due to recursive call stack usage.
     */
    public boolean dfs(TreeNode node, int depth, LeafDepthState state) {
        // Base case:
        // If the node is null, this path does not contribute any leaf mismatch.
        if (node == null) {
            return true;
        }

        // Check whether the current node is a leaf.
        // A leaf has no left child and no right child.
        if (node.left == null && node.right == null) {
            // If this is the first leaf we have seen during the traversal,
            // record its depth as the required depth for all other leaves.
            if (state.firstLeafDepth == null) {
                state.firstLeafDepth = depth;
                return true;
            }

            // For every later leaf, compare its depth with the first leaf's depth.
            // If they are equal, this leaf is valid.
            // If they differ, the tree does not have uniform leaf depth.
            return state.firstLeafDepth == depth;
        }

        // Recursively validate the left subtree.
        // We increase depth by 1 because children are one level deeper than the current node.
        boolean leftValid = dfs(node.left, depth + 1, state);

        // Early exit optimization:
        // If the left subtree already contains a mismatch, there is no need to continue.
        if (!leftValid) {
            return false;
        }

        // Recursively validate the right subtree.
        boolean rightValid = dfs(node.right, depth + 1, state);

        // The current subtree is valid only if both left and right subtrees are valid.
        return rightValid;
    }

    /**
     * Alternative breadth-first search solution.
     *
     * This method is included for educational purposes and also solves the problem correctly.
     * It processes nodes level by level while tracking each node's depth.
     *
     * @param root the root of the binary tree; may be null
     * @return true if all leaves are at the same depth, or if the tree is empty; false otherwise
     *
     * Time complexity: O(n), where n is the number of nodes in the tree.
     * Space complexity: O(w), where w is the maximum width of the tree, due to the queue.
     */
    public boolean checkUniformLeafDepthBFS(TreeNode root) {
        // Empty tree is valid by definition.
        if (root == null) {
            return true;
        }

        // Queue entries will store both a node and its depth.
        Queue<NodeDepthPair> queue = new LinkedList<>();
        queue.offer(new NodeDepthPair(root, 0));

        // This will store the depth of the first leaf encountered in BFS order.
        Integer firstLeafDepth = null;

        while (!queue.isEmpty()) {
            NodeDepthPair current = queue.poll();
            TreeNode node = current.node;
            int depth = current.depth;

            // If this node is a leaf, compare its depth.
            if (node.left == null && node.right == null) {
                if (firstLeafDepth == null) {
                    firstLeafDepth = depth;
                } else if (firstLeafDepth != depth) {
                    return false;
                }
            }

            // Add children with depth + 1.
            if (node.left != null) {
                queue.offer(new NodeDepthPair(node.left, depth + 1));
            }
            if (node.right != null) {
                queue.offer(new NodeDepthPair(node.right, depth + 1));
            }
        }

        return true;
    }

    /**
     * Helper pair class for BFS traversal.
     */
    private static class NodeDepthPair {
        TreeNode node;
        int depth;

        /**
         * Creates a pair of node and depth.
         *
         * @param node the tree node
         * @param depth the depth of the node
         */
        NodeDepthPair(TreeNode node, int depth) {
            this.node = node;
            this.depth = depth;
        }
    }

    /**
     * Builds a binary tree from a level-order array representation where null means "no node".
     *
     * Example:
     * [4, 2, 6, 1, 3, 5, 7]
     *
     * This helper is used only for demonstration in main.
     *
     * @param values the level-order representation of the tree
     * @return the root of the constructed tree, or null if the array is empty or starts with null
     *
     * Time complexity: O(n), where n is the number of array elements.
     * Space complexity: O(n), due to the queue used during construction.
     */
    public TreeNode buildTree(Integer[] values) {
        // If the input is empty or the first value is null, the tree is empty.
        if (values == null || values.length == 0 || values[0] == null) {
            return null;
        }

        // Create the root from the first element.
        TreeNode root = new TreeNode(values[0]);

        // Queue helps us attach children level by level.
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        // Index points to the next value in the array that should be processed.
        int index = 1;

        // Continue until we run out of nodes to expand or values to read.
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
     * Demonstrates the solution using sample and additional test cases.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Tree: [4,2,6,1,3,5,7]
        // Leaves: 1, 3, 5, 7
        // All are at depth 2, so expected result is true.
        TreeNode example1 = solution.buildTree(new Integer[]{4, 2, 6, 1, 3, 5, 7});
        System.out.println("Example 1 DFS: " + solution.checkUniformLeafDepth(example1));
        System.out.println("Example 1 BFS: " + solution.checkUniformLeafDepthBFS(example1));

        // Example 2 from the prompt structure:
        // Tree: [1,2,3,4,null,null,5]
        // Leaves: 4 and 5
        // Both are at depth 2, so the correct result is true.
        TreeNode example2 = solution.buildTree(new Integer[]{1, 2, 3, 4, null, null, 5});
        System.out.println("Example 2 DFS: " + solution.checkUniformLeafDepth(example2));
        System.out.println("Example 2 BFS: " + solution.checkUniformLeafDepthBFS(example2));

        // Additional test where leaves are NOT at the same depth:
        // Tree: [1,2,3,4,null,null,null,5]
        // Leaf 3 is at depth 1, leaf 5 is at depth 3, so expected result is false.
        TreeNode example3 = solution.buildTree(new Integer[]{1, 2, 3, 4, null, null, null, 5});
        System.out.println("Example 3 DFS: " + solution.checkUniformLeafDepth(example3));
        System.out.println("Example 3 BFS: " + solution.checkUniformLeafDepthBFS(example3));

        // Empty tree test: expected true.
        TreeNode example4 = solution.buildTree(new Integer[]{});
        System.out.println("Empty Tree DFS: " + solution.checkUniformLeafDepth(example4));
        System.out.println("Empty Tree BFS: " + solution.checkUniformLeafDepthBFS(example4));

        // Single-node tree test:
        // Root itself is a leaf at depth 0, so expected true.
        TreeNode example5 = solution.buildTree(new Integer[]{42});
        System.out.println("Single Node DFS: " + solution.checkUniformLeafDepth(example5));
        System.out.println("Single Node BFS: " + solution.checkUniformLeafDepthBFS(example5));
    }
}