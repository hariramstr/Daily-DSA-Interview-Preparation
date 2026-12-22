import java.util.*;

/*
 * Title: Find the Earliest Split Point of Equal Path Sums
 * Difficulty: Medium
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a binary tree where each node stores an integer value.
 * For any root-to-leaf path, define its path sum as the sum of all node values along that path.
 * A node is called a split point if the total path sum from the root to that node is exactly
 * equal to the maximum additional sum achievable from that node down to any leaf in its own subtree.
 *
 * More formally:
 * - prefixSum(node)  = sum of values from the root to this node, inclusive
 * - suffixBest(node) = maximum sum from this node down to any leaf, inclusive
 *
 * A node is a split point if:
 *      prefixSum(node) == suffixBest(node)
 *
 * Return the value of the split point that appears at the smallest depth.
 * If there are multiple split points at the same depth, return the leftmost one
 * in level-order appearance. If no such node exists, return -1.
 *
 * Constraints:
 * - Number of nodes is in the range [1, 10^5]
 * - -10^4 <= Node.val <= 10^4
 * - The tree is a binary tree
 * - Input is given in standard level-order form where null represents a missing child
 *
 * Notes:
 * This problem requires combining:
 * 1) downward information from ancestors to descendants (prefix sums), and
 * 2) upward information from descendants to ancestors (best suffix sums).
 *
 * Approach used in this solution:
 * 1) First pass (post-order DFS):
 *    Compute suffixBest(node) for every node.
 * 2) Second pass (BFS level-order):
 *    Compute prefix sums while traversing level by level.
 *    The first node encountered that satisfies:
 *         prefixSum(node) == suffixBest(node)
 *    is the required answer, because BFS guarantees:
 *    - smallest depth first
 *    - left-to-right order within the same depth
 *
 * Important correctness note:
 * The examples in the prompt contain inconsistent explanations.
 * This implementation follows the formal definition exactly:
 *      prefixSum(node) == suffixBest(node)
 * and returns the earliest such node in BFS order.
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
         * @param val node value
         */
        TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * Helper state used during BFS.
     * It stores a tree node together with its prefix sum from the root.
     */
    private static class NodeState {
        TreeNode node;
        long prefixSum;

        /**
         * Creates a BFS state.
         *
         * @param node current tree node
         * @param prefixSum sum from root to this node, inclusive
         */
        NodeState(TreeNode node, long prefixSum) {
            this.node = node;
            this.prefixSum = prefixSum;
        }
    }

    /**
     * Returns the value of the earliest split point in the tree.
     *
     * A split point is a node where:
     *      prefixSum(node) == suffixBest(node)
     *
     * We first compute suffixBest for every node using a post-order DFS.
     * Then we perform a BFS from the root to guarantee:
     * - the first valid node found is at the minimum depth
     * - ties at the same depth are resolved by left-to-right level-order position
     *
     * @param root the root of the binary tree
     * @return the value of the earliest split point, or -1 if none exists
     *
     * Time complexity: O(n), where n is the number of nodes
     * Space complexity: O(n), for the suffix map and traversal structures
     */
    public int earliestSplitPoint(TreeNode root) {
        if (root == null) {
            return -1;
        }

        // This map stores, for each node, the best possible sum from that node
        // down to any leaf in its own subtree, including the node itself.
        //
        // Example:
        // If a node has value 8 and its best child-to-leaf continuation contributes 4,
        // then suffixBest(node) = 8 + 4 = 12.
        Map<TreeNode, Long> suffixBestMap = new IdentityHashMap<>();

        // Step 1:
        // Compute suffixBest for every node.
        computeSuffixBest(root, suffixBestMap);

        // Step 2:
        // Traverse the tree in BFS order while carrying prefix sums.
        //
        // Why BFS?
        // Because the problem asks for:
        // 1) smallest depth
        // 2) leftmost among nodes at that depth
        //
        // BFS naturally visits nodes in exactly that order.
        Queue<NodeState> queue = new ArrayDeque<>();
        queue.offer(new NodeState(root, root.val));

        while (!queue.isEmpty()) {
            NodeState current = queue.poll();
            TreeNode node = current.node;
            long prefixSum = current.prefixSum;
            long suffixBest = suffixBestMap.get(node);

            // If the formal condition holds, this is the earliest valid answer.
            if (prefixSum == suffixBest) {
                return node.val;
            }

            // Push left child first so BFS preserves left-to-right order.
            if (node.left != null) {
                queue.offer(new NodeState(node.left, prefixSum + node.left.val));
            }

            if (node.right != null) {
                queue.offer(new NodeState(node.right, prefixSum + node.right.val));
            }
        }

        // No split point exists.
        return -1;
    }

    /**
     * Computes the maximum node-to-leaf sum for every node in the subtree rooted at {@code node}.
     *
     * Definition:
     * suffixBest(node) = node.val + max(suffixBest(left), suffixBest(right))
     * with the usual leaf base case:
     * suffixBest(leaf) = leaf.val
     *
     * This is a classic post-order computation because a node depends on its children.
     *
     * Very detailed logic:
     * 1) If the node is null, it does not represent a valid path.
     *    We return a very small number so it is never chosen over a real child.
     * 2) If the node is a leaf, the best path from it to a leaf is just itself.
     * 3) Otherwise:
     *    - compute the best suffix from the left child
     *    - compute the best suffix from the right child
     *    - choose the larger one
     *    - add the current node's value
     * 4) Store the result in the map for later O(1) lookup during BFS.
     *
     * @param node current node whose suffixBest is being computed
     * @param suffixBestMap map storing suffixBest for each visited node
     * @return the maximum sum from {@code node} down to any leaf, inclusive
     *
     * Time complexity: O(n), each node is processed once
     * Space complexity: O(h) recursion stack in addition to the map, where h is tree height
     */
    public long computeSuffixBest(TreeNode node, Map<TreeNode, Long> suffixBestMap) {
        if (node == null) {
            // Return a very negative value so null is never selected as a valid path.
            return Long.MIN_VALUE / 4;
        }

        // Leaf node:
        // The best path from this node to a leaf is simply the node itself.
        if (node.left == null && node.right == null) {
            long leafValue = node.val;
            suffixBestMap.put(node, leafValue);
            return leafValue;
        }

        // Recursively compute the best suffix sums from both children.
        long leftBest = computeSuffixBest(node.left, suffixBestMap);
        long rightBest = computeSuffixBest(node.right, suffixBestMap);

        // Choose the better child continuation.
        long bestChildPath = Math.max(leftBest, rightBest);

        // Include the current node's value.
        long result = node.val + bestChildPath;

        // Store for later use during BFS.
        suffixBestMap.put(node, result);

        return result;
    }

    /**
     * Builds a binary tree from a level-order array representation.
     *
     * The input format uses:
     * - Integer values for real nodes
     * - null for missing children
     *
     * Example:
     * [5, 3, 8, 2, 1, null, 4]
     *
     * means:
     *          5
     *        /   \
     *       3     8
     *      / \     \
     *     2   1     4
     *
     * Construction process:
     * 1) Create the root from the first element.
     * 2) Use a queue to assign children level by level.
     * 3) For each parent popped from the queue:
     *    - read next value as left child
     *    - read next value as right child
     *    - enqueue any non-null children
     *
     * @param values level-order representation of the tree
     * @return root of the constructed binary tree, or null if input is empty or starts with null
     *
     * Time complexity: O(n), where n is the number of array entries
     * Space complexity: O(n), due to the queue and created nodes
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

            // Assign left child if present in the array.
            if (index < values.length) {
                Integer leftValue = values[index++];
                if (leftValue != null) {
                    current.left = new TreeNode(leftValue);
                    queue.offer(current.left);
                }
            }

            // Assign right child if present in the array.
            if (index < values.length) {
                Integer rightValue = values[index++];
                if (rightValue != null) {
                    current.right = new TreeNode(rightValue);
                    queue.offer(current.right);
                }
            }
        }

        return root;
    }

    /**
     * Demonstrates the solution on sample inputs.
     *
     * Note:
     * The prompt examples contain contradictory explanations.
     * This main method prints the result produced by the formal definition:
     *      prefixSum(node) == suffixBest(node)
     *
     * @param args command-line arguments (unused)
     *
     * Time complexity: O(n) per demonstrated test case
     * Space complexity: O(n) per demonstrated test case
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        Integer[] sample1 = {5, 3, 8, 2, 1, null, 4};
        TreeNode root1 = solution.buildTree(sample1);
        System.out.println(solution.earliestSplitPoint(root1));

        Integer[] sample2 = {4, 2, 6, 2, 3, 1, 5};
        TreeNode root2 = solution.buildTree(sample2);
        System.out.println(solution.earliestSplitPoint(root2));

        Integer[] sample3 = {1};
        TreeNode root3 = solution.buildTree(sample3);
        System.out.println(solution.earliestSplitPoint(root3));

        Integer[] sample4 = {2, 1, 1};
        TreeNode root4 = solution.buildTree(sample4);
        System.out.println(solution.earliestSplitPoint(root4));
    }
}