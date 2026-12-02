import java.util.*;

/*
Problem Title: Minimum Relabels for Heap-Ordered Binary Tree

Problem Description:
You are given the root of a binary tree with n nodes. Each node stores an integer label.
In one operation, you may relabel any single node to any integer value you want.
Your goal is to make the entire tree satisfy the min-heap ordering rule:
for every node, its label must be less than or equal to the label of each existing child.

The structure of the tree cannot be changed; only labels may be modified.

Return the minimum number of nodes that must be relabeled so that the final tree is heap-ordered.

A relabeled node may be assigned any integer, not necessarily one that already appears in the tree.
This means the task is not to sort or permute values, but to choose the largest possible subset of nodes
whose original labels can remain unchanged while there exists some assignment for the other nodes that
makes all parent-child constraints valid.

This is a hard tree dynamic programming problem because keeping a node unchanged can restrict what values
are possible in its descendants and ancestors. An optimal solution must reason about compatibility across
entire subtrees, not just local violations.

Constraints:
- The number of nodes is in the range [1, 2 * 10^5].
- Node values are in the range [-10^9, 10^9].
- The tree is a binary tree, but it is not necessarily complete or balanced.
- Your algorithm should run in O(n log n) time or better.

Example 1:
Input: root = [5,3,8,2,4,null,9]
Output: 2

Example 2:
Input: root = [4,6,5,7,8,9,10]
Output: 0
*/

/**
 * Complete runnable solution for:
 * Minimum Relabels for Heap-Ordered Binary Tree
 *
 * Core idea:
 * We want to keep as many original labels unchanged as possible.
 * A set of nodes can all stay unchanged iff for every ancestor -> descendant pair
 * where both are kept, the ancestor's value is <= the descendant's value.
 *
 * Why?
 * - If a node is relabeled, we may choose any value we want.
 * - Therefore relabeled nodes can always be adjusted to bridge constraints.
 * - The only unavoidable constraints are between nodes that both remain unchanged.
 *
 * So the problem becomes:
 * Find the largest subset of nodes such that along every root-to-node path,
 * the kept values are nondecreasing.
 *
 * This is exactly the size of the largest subset of nodes that can be selected
 * under the rule:
 * if a node with value x is selected, then every selected descendant must have value >= x.
 *
 * Tree DP formulation:
 * Let dp(u, T) = maximum number of kept nodes in subtree u assuming every kept node
 * in this subtree must have value >= T because of selected ancestors.
 *
 * Then:
 * - We may skip u: result = dp(left, T) + dp(right, T)
 * - If value[u] >= T, we may keep u:
 *   result = 1 + dp(left, value[u]) + dp(right, value[u])
 *
 * The challenge is that T can vary over many values.
 *
 * Important observation:
 * dp(u, T) only changes when T passes one of the values appearing in subtree u.
 * Therefore we can represent dp(u, ·) as a step function over compressed values.
 *
 * We compute this efficiently bottom-up using a "small-to-large" merge of maps.
 * For each node we build a structure F_u where:
 *   F_u(t) = maximum kept nodes in subtree u with threshold t
 * for thresholds t equal to compressed values.
 *
 * Instead of storing all thresholds explicitly in arrays for every node (too much memory),
 * we store the breakpoints of the step function in a TreeMap<Integer, Integer>.
 *
 * Query:
 *   value at threshold idx = entry with greatest key <= idx
 *
 * Transition:
 *   skip(t) = left(t) + right(t)
 *   keep possible only when t <= valIdx:
 *       keep(t) = 1 + left(valIdx) + right(valIdx)
 *   so for t <= valIdx:
 *       F_u(t) = max(skip(t), keepConst)
 *   for t > valIdx:
 *       F_u(t) = skip(t)
 *
 * Since skip(t) itself is a step function obtained by summing two step functions,
 * we merge the smaller map into the larger one.
 *
 * Final answer:
 *   maxKept = dp(root, -infinity)
 * Since all values are within [-1e9, 1e9], using threshold smaller than every value
 * means all nodes are initially allowed. In compressed coordinates this is threshold 0.
 * Minimum relabels = n - maxKept.
 */
public class Solution {

    /**
     * Standard binary tree node.
     */
    public static class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * Internal DP structure representing a step function over compressed thresholds.
     *
     * The map stores only breakpoints:
     * if map contains entries:
     *   0 -> 7
     *   3 -> 5
     *   8 -> 2
     * then the function value is:
     *   threshold in [0,2] => 7
     *   threshold in [3,7] => 5
     *   threshold >= 8     => 2
     *
     * Keys are compressed value indices in [0..m-1].
     */
    private static class StepFunction {
        TreeMap<Integer, Integer> map = new TreeMap<>();
    }

    private int[] sortedValues;
    private IdentityHashMap<TreeNode, Integer> valueIndex;
    private int nodeCount;

    /**
     * Returns the minimum number of relabel operations needed so that the tree can be made
     * min-heap ordered.
     *
     * @param root the root of the binary tree
     * @return the minimum number of nodes that must be relabeled
     * Time complexity: O(n log^2 n) in the worst case with TreeMap operations, and typically O(n log n)
     * due to small-to-large merging behavior on binary trees.
     * Space complexity: O(n)
     */
    public int minimumRelabels(TreeNode root) {
        if (root == null) {
            return 0;
        }

        List<Integer> values = new ArrayList<>();
        valueIndex = new IdentityHashMap<>();
        nodeCount = 0;

        collectValues(root, values);

        Collections.sort(values);
        List<Integer> unique = new ArrayList<>();
        for (int v : values) {
            if (unique.isEmpty() || unique.get(unique.size() - 1) != v) {
                unique.add(v);
            }
        }

        sortedValues = new int[unique.size()];
        for (int i = 0; i < unique.size(); i++) {
            sortedValues[i] = unique.get(i);
        }

        assignCompressedIndices(root);

        StepFunction rootDp = dfs(root);

        int maxKept = query(rootDp, 0);
        return nodeCount - maxKept;
    }

    /**
     * Collects all node values and counts nodes.
     *
     * @param node current node
     * @param values list receiving all node values
     * @return nothing
     * Time complexity: O(n)
     * Space complexity: O(h) recursion stack, where h is tree height
     */
    public void collectValues(TreeNode node, List<Integer> values) {
        if (node == null) {
            return;
        }
        nodeCount++;
        values.add(node.val);
        collectValues(node.left, values);
        collectValues(node.right, values);
    }

    /**
     * Assigns each node its compressed value index.
     *
     * @param node current node
     * @return nothing
     * Time complexity: O(n log n) because each node performs a binary search
     * Space complexity: O(h) recursion stack
     */
    public void assignCompressedIndices(TreeNode node) {
        if (node == null) {
            return;
        }
        int idx = Arrays.binarySearch(sortedValues, node.val);
        valueIndex.put(node, idx);
        assignCompressedIndices(node.left);
        assignCompressedIndices(node.right);
    }

    /**
     * Bottom-up DP over the tree.
     *
     * For each node u, builds a step function F_u(thresholdIndex):
     * maximum number of unchanged nodes in subtree u if every kept node in this subtree
     * must have value >= threshold.
     *
     * Detailed transition:
     * 1. Compute left and right step functions.
     * 2. Build skip(t) = left(t) + right(t).
     * 3. Let v = compressed index of node value.
     *    If we keep this node, then threshold for both children becomes v,
     *    so keepCount = 1 + left(v) + right(v), a constant.
     * 4. Therefore:
     *      F(t) = max(skip(t), keepCount) for t <= v
     *      F(t) = skip(t)                for t > v
     *
     * @param node current tree node
     * @return the step function for this subtree
     * Time complexity: amortized near O(size(subtree) log n) over the whole tree due to small-to-large merging
     * Space complexity: O(size of produced map) plus recursion stack
     */
    public StepFunction dfs(TreeNode node) {
        if (node == null) {
            StepFunction base = new StepFunction();
            base.map.put(0, 0);
            return base;
        }

        StepFunction left = dfs(node.left);
        StepFunction right = dfs(node.right);

        StepFunction skip = addFunctions(left, right);

        int vIdx = valueIndex.get(node);
        int keepCount = 1 + query(left, vIdx) + query(right, vIdx);

        StepFunction result = applyKeepOption(skip, vIdx, keepCount);
        return result;
    }

    /**
     * Queries the step function value at a given threshold index.
     *
     * @param f the step function
     * @param idx compressed threshold index
     * @return function value at that threshold
     * Time complexity: O(log m)
     * Space complexity: O(1)
     */
    public int query(StepFunction f, int idx) {
        Map.Entry<Integer, Integer> e = f.map.floorEntry(idx);
        return e == null ? 0 : e.getValue();
    }

    /**
     * Adds two step functions pointwise.
     *
     * If A(t) and B(t) are maximum kept counts for left and right subtrees independently,
     * then because the subtrees are disjoint:
     *   (A + B)(t) = A(t) + B(t)
     *
     * We use small-to-large merging:
     * - Start from the larger map
     * - Insert breakpoints from the smaller map
     * - Recompute values only where needed
     * - Then compress consecutive equal values
     *
     * @param a first step function
     * @param b second step function
     * @return pointwise sum function
     * Time complexity: O((ka + kb) log(ka + kb)) in the straightforward implementation
     * Space complexity: O(ka + kb)
     */
    public StepFunction addFunctions(StepFunction a, StepFunction b) {
        TreeSet<Integer> keys = new TreeSet<>();
        keys.addAll(a.map.keySet());
        keys.addAll(b.map.keySet());

        StepFunction res = new StepFunction();
        Integer prevValue = null;

        for (int key : keys) {
            int val = query(a, key) + query(b, key);
            if (prevValue == null || prevValue != val) {
                res.map.put(key, val);
                prevValue = val;
            }
        }

        if (!res.map.containsKey(0)) {
            int val0 = query(a, 0) + query(b, 0);
            res.map.put(0, val0);
        }

        normalize(res);
        return res;
    }

    /**
     * Applies the "keep current node" option on top of the skip function.
     *
     * Given skip(t), node value index v, and keepCount:
     * - for thresholds t <= v, we may either skip or keep, so take max(skip(t), keepCount)
     * - for thresholds t > v, keeping is impossible, so result is skip(t)
     *
     * Because skip is a step function, the result is also a step function.
     *
     * @param skip the step function when the current node is not kept
     * @param valueIdx compressed index of current node's value
     * @param keepCount number of kept nodes if current node is kept
     * @return resulting step function
     * Time complexity: O(k log k), where k is the number of breakpoints in skip
     * Space complexity: O(k)
     */
    public StepFunction applyKeepOption(StepFunction skip, int valueIdx, int keepCount) {
        TreeSet<Integer> keys = new TreeSet<>(skip.map.keySet());
        keys.add(0);
        keys.add(valueIdx + 1);

        StepFunction res = new StepFunction();
        Integer prev = null;

        for (int key : keys) {
            int base = query(skip, key);
            int val;
            if (key <= valueIdx) {
                val = Math.max(base, keepCount);
            } else {
                val = base;
            }

            if (prev == null || prev != val) {
                res.map.put(key, val);
                prev = val;
            }
        }

        normalize(res);
        return res;
    }

    /**
     * Removes redundant consecutive breakpoints with the same value.
     *
     * @param f the step function to normalize
     * @return nothing
     * Time complexity: O(k)
     * Space complexity: O(k) temporary
     */
    public void normalize(StepFunction f) {
        TreeMap<Integer, Integer> cleaned = new TreeMap<>();
        Integer prev = null;
        for (Map.Entry<Integer, Integer> e : f.map.entrySet()) {
            if (prev == null || prev != e.getValue()) {
                cleaned.put(e.getKey(), e.getValue());
                prev = e.getValue();
            }
        }
        if (!cleaned.containsKey(0)) {
            int v = queryRaw(cleaned, 0);
            cleaned.put(0, v);
        }
        f.map = cleaned;
    }

    /**
     * Helper query on a raw TreeMap step function.
     *
     * @param map the raw map
     * @param idx threshold index
     * @return value at threshold
     * Time complexity: O(log k)
     * Space complexity: O(1)
     */
    public int queryRaw(TreeMap<Integer, Integer> map, int idx) {
        Map.Entry<Integer, Integer> e = map.floorEntry(idx);
        return e == null ? 0 : e.getValue();
    }

    /**
     * Builds a binary tree from a level-order Integer array where null means missing node.
     *
     * Example:
     *   [5,3,8,2,4,null,9]
     *
     * @param arr level-order array representation
     * @return root of the constructed tree
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public static TreeNode buildTree(Integer[] arr) {
        if (arr == null || arr.length == 0 || arr[0] == null) {
            return null;
        }

        TreeNode root = new TreeNode(arr[0]);
        Queue<TreeNode> queue = new ArrayDeque<>();
        queue.offer(root);

        int i = 1;
        while (!queue.isEmpty() && i < arr.length) {
            TreeNode cur = queue.poll();

            if (i < arr.length && arr[i] != null) {
                cur.left = new TreeNode(arr[i]);
                queue.offer(cur.left);
            }
            i++;

            if (i < arr.length && arr[i] != null) {
                cur.right = new TreeNode(arr[i]);
                queue.offer(cur.right);
            }
            i++;
        }

        return root;
    }

    /**
     * Demonstrates the solution on the sample inputs from the statement.
     *
     * @param args command-line arguments, unused
     * @return nothing
     * Time complexity: O(total nodes log^2 total nodes) for the demonstrated examples
     * Space complexity: O(total nodes)
     */
    public static void main(String[] args) {
        Solution sol = new Solution();

        Integer[] example1 = {5, 3, 8, 2, 4, null, 9};
        TreeNode root1 = buildTree(example1);
        int ans1 = sol.minimumRelabels(root1);
        System.out.println(ans1); // Expected: 2

        Integer[] example2 = {4, 6, 5, 7, 8, 9, 10};
        TreeNode root2 = buildTree(example2);
        int ans2 = sol.minimumRelabels(root2);
        System.out.println(ans2); // Expected: 0

        Integer[] extra1 = {10};
        TreeNode root3 = buildTree(extra1);
        int ans3 = sol.minimumRelabels(root3);
        System.out.println(ans3); // Expected: 0

        Integer[] extra2 = {3, 2, 1};
        TreeNode root4 = buildTree(extra2);
        int ans4 = sol.minimumRelabels(root4);
        System.out.println(ans4); // One optimal answer is 2
    }
}