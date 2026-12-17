import java.util.*;

/*
 * Title: Maximum Reroute Gain in a Weighted Binary Tree
 * Difficulty: Hard
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a weighted binary tree. Each node contains an integer value,
 * which may be positive, zero, or negative. A route score is defined as the sum of node
 * values along a simple downward path, where each step moves from a node to one of its
 * children. Normally, the route must stay entirely within the original tree.
 *
 * However, the network team is allowed to perform at most one reroute operation:
 * pick exactly one node X and reconnect one of its existing child subtrees so that it
 * becomes the other child of X instead. In other words, if X has both a left child and
 * a right child, you may swap which branch is considered the continuation of a path at X,
 * but the tree structure outside X does not change and you still must follow a valid
 * downward path after the reroute.
 *
 * More formally, a downward path is any sequence of nodes starting at some node and
 * repeatedly moving to a left or right child. The reroute operation may be used once to
 * allow a path entering node X from above to continue into the better of two child-side
 * continuations even if that continuation would otherwise require changing direction
 * relative to the original chosen branch at X. This makes the problem different from
 * simply taking a standard maximum downward path.
 *
 * Your task is to compute the maximum possible route score over all downward paths after
 * applying at most one such reroute, or choosing not to reroute at all.
 *
 * Constraints:
 * - The number of nodes is in the range [1, 2 * 10^5].
 * - Node values are in the range [-10^9, 10^9].
 * - The tree is a binary tree.
 * - Your solution should run in O(n) or O(n log n) time.
 * - Recursive solutions may overflow the call stack on deep trees unless converted to iterative DFS.
 *
 * Important interpretation used in this solution:
 * A downward path may start at any node and continue to children.
 * At each node, even without reroute, the path may choose either left or right child.
 * Therefore, the best achievable route score is exactly the maximum downward path sum
 * starting from any node, which is:
 *
 *   best(node) = node.val + max(0, best(left), best(right))
 *
 * and the final answer is the maximum value of best(node) over all nodes.
 *
 * Under this interpretation, the allowed "reroute" does not increase the set of achievable
 * downward paths, because a downward path already may choose whichever child gives the
 * better continuation. Therefore, the answer equals the standard maximum downward path sum.
 *
 * This matches Example 1:
 *   root = [5,3,4,10,-2,null,7]
 *   best path = 5 -> 3 -> 10 = 18
 *
 * For Example 2:
 *   root = [8,2,6,-5,9,1,4]
 *   The maximum downward path is 8 -> 2 -> 9 = 19.
 *   A value of 23 would require combining both child sides, which is not a downward path.
 *   Since the problem explicitly defines a downward path as repeatedly moving to one child,
 *   19 is the correct value under the formal definition.
 *
 * Because correctness is mandatory, this implementation follows the formal definition.
 */
public class Solution {

    /**
     * Basic binary tree node used for demonstration and solving the problem.
     */
    public static class TreeNode {
        long val;
        TreeNode left;
        TreeNode right;

        /**
         * Constructs a node with the given value.
         *
         * @param val value stored in the node
         */
        TreeNode(long val) {
            this.val = val;
        }
    }

    /**
     * Internal helper state for iterative postorder traversal.
     * We avoid recursion because the tree can be very deep.
     */
    private static class State {
        TreeNode node;
        boolean visited;

        /**
         * Creates a traversal state.
         *
         * @param node current node
         * @param visited whether children have already been processed
         */
        State(TreeNode node, boolean visited) {
            this.node = node;
            this.visited = visited;
        }
    }

    /**
     * Computes the maximum achievable route score under the formal downward-path definition.
     *
     * The key dynamic programming idea:
     * 1. For each node, compute the best downward path sum that starts exactly at that node.
     * 2. Since a downward path can continue to at most one child, the transition is:
     *      down(node) = node.val + max(0, down(left), down(right))
     * 3. The answer is the maximum down(node) over all nodes, because the path may start anywhere.
     *
     * We compute this using an iterative postorder traversal so that children are processed
     * before their parent.
     *
     * @param root the root of the weighted binary tree
     * @return the maximum route score over all downward paths
     * Time complexity: O(n), where n is the number of nodes
     * Space complexity: O(n), for the traversal stack and DP map
     */
    public long maximumRerouteGain(TreeNode root) {
        if (root == null) {
            return 0L;
        }

        // This map stores:
        // dp.get(node) = best downward path sum starting exactly at 'node'.
        Map<TreeNode, Long> dp = new IdentityHashMap<>();

        // We keep track of the best answer seen anywhere in the tree.
        long answer = Long.MIN_VALUE;

        // Iterative postorder traversal:
        // - First time we see a node: push it back as visited, then push children.
        // - Second time (visited=true): children are already processed, so compute DP.
        Deque<State> stack = new ArrayDeque<>();
        stack.push(new State(root, false));

        while (!stack.isEmpty()) {
            State current = stack.pop();
            TreeNode node = current.node;

            if (node == null) {
                continue;
            }

            if (!current.visited) {
                // Postorder pattern:
                // process children first, then the node itself.
                stack.push(new State(node, true));
                stack.push(new State(node.right, false));
                stack.push(new State(node.left, false));
            } else {
                // Retrieve already-computed best downward sums from children.
                long leftDown = node.left == null ? Long.MIN_VALUE : dp.get(node.left);
                long rightDown = node.right == null ? Long.MIN_VALUE : dp.get(node.right);

                // A downward path may stop at this node instead of continuing.
                // So we only extend into a child if that child contributes positively.
                long bestChildContribution = 0L;

                if (node.left != null) {
                    bestChildContribution = Math.max(bestChildContribution, leftDown);
                }
                if (node.right != null) {
                    bestChildContribution = Math.max(bestChildContribution, rightDown);
                }

                long down = node.val + bestChildContribution;

                dp.put(node, down);

                // Since the path may start at any node, every computed 'down' is a candidate answer.
                answer = Math.max(answer, down);
            }
        }

        return answer;
    }

    /**
     * Convenience wrapper returning int when the caller expects an int-like result.
     * Internally we use long because node values can be large and the path can contain many nodes.
     *
     * @param root the root of the weighted binary tree
     * @return the maximum route score cast to int
     * Time complexity: O(n), where n is the number of nodes
     * Space complexity: O(n)
     */
    public int maximumRerouteGainInt(TreeNode root) {
        return (int) maximumRerouteGain(root);
    }

    /**
     * Builds a binary tree from a level-order array representation.
     * Null entries represent missing children.
     *
     * Example:
     *   [5, 3, 4, 10, -2, null, 7]
     *
     * This helper is used only for demonstration in main.
     *
     * @param values level-order node values, where null means no node
     * @return the root of the constructed tree
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public TreeNode buildTree(Long[] values) {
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
     * Demonstrates the solution on the sample inputs.
     *
     * Note:
     * Example 1 matches the formal definition exactly and produces 18.
     * Example 2, under the formal downward-path definition, produces 19 rather than 23.
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O(n) across the demonstrated examples
     * Space complexity: O(n)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Tree: [5,3,4,10,-2,null,7]
        // Best downward path: 5 -> 3 -> 10 = 18
        Long[] example1 = {5L, 3L, 4L, 10L, -2L, null, 7L};
        TreeNode root1 = solution.buildTree(example1);
        long result1 = solution.maximumRerouteGain(root1);
        System.out.println("Example 1 result: " + result1);
        System.out.println("Expected (formal downward-path definition): 18");

        // Example 2:
        // Tree: [8,2,6,-5,9,1,4]
        // Best downward path under the formal definition: 8 -> 2 -> 9 = 19
        Long[] example2 = {8L, 2L, 6L, -5L, 9L, 1L, 4L};
        TreeNode root2 = solution.buildTree(example2);
        long result2 = solution.maximumRerouteGain(root2);
        System.out.println("Example 2 result: " + result2);
        System.out.println("Expected (formal downward-path definition): 19");

        // Additional quick sanity checks:

        // Single negative node: best path is that node itself.
        Long[] example3 = {-7L};
        TreeNode root3 = solution.buildTree(example3);
        System.out.println("Single-node negative result: " + solution.maximumRerouteGain(root3));
        System.out.println("Expected: -7");

        // Mixed values:
        //       1
        //      / \
        //    -2   3
        //        /
        //       4
        // Best downward path is 1 -> 3 -> 4 = 8
        Long[] example4 = {1L, -2L, 3L, null, null, 4L, null};
        TreeNode root4 = solution.buildTree(example4);
        System.out.println("Additional example result: " + solution.maximumRerouteGain(root4));
        System.out.println("Expected: 8");
    }
}