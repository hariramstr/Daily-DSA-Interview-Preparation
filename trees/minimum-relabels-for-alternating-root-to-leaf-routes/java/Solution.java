import java.util.*;

/*
 * Title: Minimum Relabels for Alternating Root-to-Leaf Routes
 * Difficulty: Hard
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a binary tree where each node stores a label, either 0 or 1.
 * A route is any path that starts at the root and ends at a leaf. The tree is considered
 * secure if every root-to-leaf route has alternating labels, meaning adjacent nodes on
 * the route must always have different labels.
 *
 * In one operation, you may relabel any single node by flipping its value from 0 to 1
 * or from 1 to 0. Your task is to compute the minimum number of relabel operations
 * required to make the entire tree secure.
 *
 * A relabel affects all root-to-leaf routes passing through that node, so a locally
 * optimal choice may be globally suboptimal. You must choose flips so that every
 * root-to-leaf path alternates from the root downward. The final root value is not
 * fixed in advance; your algorithm may choose whether the root ends up as 0 or 1 if
 * that leads to fewer operations.
 *
 * Return the minimum number of relabels needed.
 *
 * Constraints:
 * - The number of nodes in the tree is in the range [1, 2 * 10^5].
 * - Each node value is either 0 or 1.
 * - The tree is a binary tree; each node has at most two children.
 * - The solution must run in O(n) time.
 * - Recursive solutions must account for worst-case tree height.
 *
 * Example 1:
 * Input: root = [1,1,0,0,1,null,1]
 * Output: 2
 * Explanation:
 * If the root remains 1, its children must be 0, and their children must be 1, and so on.
 * Flipping the left child from 1 to 0 and the left-left child from 0 to 1 makes every
 * root-to-leaf route alternating. No solution uses fewer than 2 flips.
 *
 * Example 2:
 * Input: root = [0,0,1,1,null,0,0]
 * Output: 1
 * Explanation:
 * Choose the final root value to remain 0. Then its children must be 1, and grandchildren
 * must be 0. Flipping only the left child from 0 to 1 is enough to satisfy all root-to-leaf
 * routes.
 *
 * Key Insight:
 * Once we decide the final value of a node, the final value of each child is forced:
 * it must be the opposite value. Therefore, for every node we only need to know:
 *
 *   cost(node, expectedValue)
 *
 * which means:
 *   the minimum number of flips needed in the entire subtree rooted at node so that
 *   node ends up with expectedValue and every root-to-leaf path inside that subtree
 *   alternates correctly.
 *
 * Transition:
 *   cost(node, expectedValue) =
 *       flipCost(node, expectedValue)
 *       + cost(node.left, 1 - expectedValue)
 *       + cost(node.right, 1 - expectedValue)
 *
 * where:
 *   flipCost(node, expectedValue) = 0 if node.val == expectedValue else 1
 *
 * Since each node has only two possible expected values (0 or 1), we can compute both
 * values for every node in one postorder traversal.
 *
 * Important Implementation Detail:
 * To avoid stack overflow on a skewed tree of size up to 2 * 10^5, this solution uses
 * an iterative postorder traversal instead of recursion.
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
         * @param val the node label, either 0 or 1
         */
        TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * Helper record-like class used during iterative postorder traversal.
     * The visited flag tells us whether the node is being processed for the first time
     * or whether its children have already been handled.
     */
    private static class StackEntry {
        TreeNode node;
        boolean visited;

        StackEntry(TreeNode node, boolean visited) {
            this.node = node;
            this.visited = visited;
        }
    }

    /**
     * Computes the minimum number of relabel operations needed so that every root-to-leaf
     * path in the tree has alternating labels.
     *
     * Detailed idea:
     * 1. For each node, compute two DP values:
     *      - dp0: minimum flips needed if this node must end up as 0
     *      - dp1: minimum flips needed if this node must end up as 1
     * 2. If a node is forced to become 0, then each child is forced to become 1.
     *    If a node is forced to become 1, then each child is forced to become 0.
     * 3. We compute these values bottom-up using iterative postorder traversal.
     * 4. At the root, we are free to choose final value 0 or 1, so answer is min(dp0, dp1).
     *
     * @param root the root of the binary tree
     * @return the minimum number of flips required to make all root-to-leaf paths alternating
     * Time complexity: O(n), where n is the number of nodes, because each node is processed a constant number of times.
     * Space complexity: O(n), due to the explicit stack and DP map used for iterative traversal.
     */
    public int minimumRelabels(TreeNode root) {
        if (root == null) {
            return 0;
        }

        /*
         * We store for each node an int[2]:
         *   dp[0] = minimum flips if this node must become 0
         *   dp[1] = minimum flips if this node must become 1
         *
         * IdentityHashMap is a good fit here because tree nodes are unique objects and
         * we want object-identity-based lookup.
         */
        Map<TreeNode, int[]> dp = new IdentityHashMap<>();

        /*
         * We perform iterative postorder traversal:
         * - First time we see a node: push it back as visited=true, then push children.
         * - Second time we see it: children are already processed, so we can compute DP.
         */
        Deque<StackEntry> stack = new ArrayDeque<>();
        stack.push(new StackEntry(root, false));

        while (!stack.isEmpty()) {
            StackEntry current = stack.pop();
            TreeNode node = current.node;

            if (node == null) {
                continue;
            }

            if (!current.visited) {
                /*
                 * Postorder pattern:
                 * 1. Re-push current node marked as visited
                 * 2. Push right child
                 * 3. Push left child
                 *
                 * This ensures children are processed before the parent's DP is computed.
                 */
                stack.push(new StackEntry(node, true));
                stack.push(new StackEntry(node.right, false));
                stack.push(new StackEntry(node.left, false));
            } else {
                /*
                 * Children have already been processed, so their DP arrays are available.
                 * For a missing child, the cost contribution is 0 because there is no subtree.
                 */
                int[] leftDp = node.left == null ? null : dp.get(node.left);
                int[] rightDp = node.right == null ? null : dp.get(node.right);

                /*
                 * If this node must become 0:
                 * - cost to fix current node = 0 if already 0, else 1
                 * - each child must become 1
                 */
                int costIfZero = (node.val == 0 ? 0 : 1)
                        + (leftDp == null ? 0 : leftDp[1])
                        + (rightDp == null ? 0 : rightDp[1]);

                /*
                 * If this node must become 1:
                 * - cost to fix current node = 0 if already 1, else 1
                 * - each child must become 0
                 */
                int costIfOne = (node.val == 1 ? 0 : 1)
                        + (leftDp == null ? 0 : leftDp[0])
                        + (rightDp == null ? 0 : rightDp[0]);

                dp.put(node, new int[]{costIfZero, costIfOne});
            }
        }

        int[] rootDp = dp.get(root);

        /*
         * The final root value is not predetermined.
         * Therefore, we choose the cheaper of:
         * - making root end as 0
         * - making root end as 1
         */
        return Math.min(rootDp[0], rootDp[1]);
    }

    /**
     * Builds a binary tree from a level-order array representation where null means
     * "no node at this position".
     *
     * Example:
     *   [1, 1, 0, 0, 1, null, 1]
     *
     * This helper is used only for demonstration in main.
     *
     * @param values level-order node values, where each element is 0, 1, or null
     * @return the root of the constructed binary tree
     * Time complexity: O(n), where n is the number of array entries.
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
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) across the demonstrated examples.
     * Space complexity: O(n) across the demonstrated examples.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        /*
         * Example 1:
         * Input: [1,1,0,0,1,null,1]
         * Expected output: 2
         */
        Integer[] example1 = {1, 1, 0, 0, 1, null, 1};
        TreeNode root1 = solution.buildTree(example1);
        int answer1 = solution.minimumRelabels(root1);
        System.out.println("Example 1 Output: " + answer1);

        /*
         * Example 2:
         * Input: [0,0,1,1,null,0,0]
         * Expected output: 1
         */
        Integer[] example2 = {0, 0, 1, 1, null, 0, 0};
        TreeNode root2 = solution.buildTree(example2);
        int answer2 = solution.minimumRelabels(root2);
        System.out.println("Example 2 Output: " + answer2);

        /*
         * A few extra quick sanity checks:
         *
         * Single node [0]:
         * Already alternating by definition, so answer is 0.
         */
        Integer[] example3 = {0};
        TreeNode root3 = solution.buildTree(example3);
        System.out.println("Single Node Output: " + solution.minimumRelabels(root3));

        /*
         * Tree [1,1,1]:
         * If root stays 1, both children must be 0 => 2 flips.
         * If root becomes 0, both children must be 1 => 1 flip (flip root only).
         * So answer is 1.
         */
        Integer[] example4 = {1, 1, 1};
        TreeNode root4 = solution.buildTree(example4);
        System.out.println("Extra Example Output: " + solution.minimumRelabels(root4));
    }
}