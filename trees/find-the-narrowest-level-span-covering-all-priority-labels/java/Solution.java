import java.util.*;

/*
 * Title: Find the Narrowest Level Span Covering All Priority Labels
 * Difficulty: Medium
 * Topic: Trees
 *
 * Problem Description:
 * You are given the root of a binary tree where each node stores an integer priority label.
 * The tree represents tasks arranged by dependency depth, and nodes on the same depth belong
 * to the same review level. Your goal is to find the smallest contiguous range of levels [L, R]
 * such that every distinct priority label that appears anywhere in the tree appears at least once
 * in some node whose depth is between L and R, inclusive.
 *
 * Depth of the root is 0, its children have depth 1, and so on. A level span [L, R] is valid if,
 * after collecting all node values from every level between L and R, the set of collected labels
 * contains every distinct label present in the entire tree. Return the length of the narrowest
 * valid span, defined as R - L + 1. If the tree is empty, return 0.
 *
 * This problem combines tree traversal with a level-based sliding window. A common approach is to
 * first perform a BFS to group labels by depth, then use a frequency map over levels to shrink and
 * expand a window.
 *
 * Constraints:
 * - The number of nodes in the tree is in the range [0, 100000].
 * - Node values are integers in the range [-1000000000, 1000000000].
 * - The tree is a binary tree and is not necessarily balanced.
 *
 * Example 1:
 * Input: root = [5,1,5,2,3,null,1]
 * Tree levels:
 * level 0 -> [5]
 * level 1 -> [1,5]
 * level 2 -> [2,3,1]
 * Output: 2
 * Explanation: The distinct labels in the whole tree are {1,2,3,5}. Level 2 contains {2,3,1},
 * but not 5. Levels [1,2] contain {1,5,2,3}, so the answer is 2.
 *
 * Example 2:
 * Input: root = [7,7,4,7,null,4,9]
 * Tree levels:
 * level 0 -> [7]
 * level 1 -> [7,4]
 * level 2 -> [7,4,9]
 * Output: 2
 * Explanation: The distinct labels are {7,4,9}. No single level contains all of them.
 * Levels [1,2] do, so the minimum span length is 2.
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

        /**
         * Creates a node with the given value and children.
         *
         * @param val the integer value stored in the node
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
     * Computes the length of the smallest contiguous level span [L, R] such that
     * the union of node values appearing on levels L through R contains every distinct
     * value that appears anywhere in the tree.
     *
     * Strategy:
     * 1. Perform a breadth-first traversal (BFS) level by level.
     * 2. For each level, store the set of distinct values that appear on that level.
     *    We store a set instead of a list because duplicates on the same level do not
     *    help the sliding window cover more distinct labels.
     * 3. Also collect the set of all distinct values in the entire tree.
     * 4. Use a sliding window over the list of levels:
     *    - Expand the right boundary until the window covers all distinct values.
     *    - Then shrink the left boundary as much as possible while still covering all values.
     *    - Track the minimum window length found.
     *
     * This directly matches the problem statement because the window is over contiguous levels.
     *
     * @param root the root of the binary tree; may be null
     * @return the minimum span length R - L + 1 that covers all distinct labels,
     *         or 0 if the tree is empty
     *
     * Time complexity: O(n), where n is the number of nodes in the tree.
     * Each node is visited once during BFS, and each distinct level-value pair is added/removed
     * at most once in the sliding window.
     *
     * Space complexity: O(n), for storing per-level distinct values, the BFS queue,
     * and the frequency maps/sets.
     */
    public int narrowestLevelSpan(TreeNode root) {
        // If the tree is empty, there are no levels and therefore no valid span.
        if (root == null) {
            return 0;
        }

        // This list will store, for each depth level, the set of DISTINCT values
        // that appear on that level.
        //
        // Example:
        // level 0 -> [5]
        // level 1 -> [1, 5]
        // level 2 -> [2, 3, 1]
        //
        // Then levelValues.get(0) = {5}
        //      levelValues.get(1) = {1, 5}
        //      levelValues.get(2) = {2, 3, 1}
        List<Set<Integer>> levelValues = new ArrayList<>();

        // This set stores every distinct value that appears anywhere in the tree.
        Set<Integer> allDistinctValues = new HashSet<>();

        // Standard BFS queue.
        Queue<TreeNode> queue = new ArrayDeque<>();
        queue.offer(root);

        // -----------------------------
        // STEP 1: BFS grouped by levels
        // -----------------------------
        //
        // We process the tree one level at a time.
        // For each level:
        // - determine how many nodes are currently in the queue
        // - process exactly that many nodes
        // - collect their values into a set for this level
        //
        // This guarantees correct depth grouping.
        while (!queue.isEmpty()) {
            int levelSize = queue.size();

            // Use a set so repeated values on the same level are counted only once.
            Set<Integer> currentLevelSet = new HashSet<>();

            for (int i = 0; i < levelSize; i++) {
                TreeNode node = queue.poll();

                // Record this node's value in:
                // 1) the set for the current level
                // 2) the global set of all distinct values
                currentLevelSet.add(node.val);
                allDistinctValues.add(node.val);

                // Standard BFS child expansion.
                if (node.left != null) {
                    queue.offer(node.left);
                }
                if (node.right != null) {
                    queue.offer(node.right);
                }
            }

            // Save the distinct values present on this level.
            levelValues.add(currentLevelSet);
        }

        // Total number of distinct labels that must be covered by a valid level span.
        int targetDistinctCount = allDistinctValues.size();

        // ------------------------------------------------------
        // STEP 2: Sliding window over the array/list of levels
        // ------------------------------------------------------
        //
        // We now treat each level as one "item" in an array.
        // Our goal is to find the shortest contiguous subarray of levels whose union
        // contains all distinct values in the tree.
        //
        // windowFrequency[value] = how many levels in the current window contain this value
        //
        // Important:
        // We are counting per-level presence, not per-node occurrence.
        // That is enough because the question only asks whether a value appears at least once
        // somewhere in the chosen level range.
        Map<Integer, Integer> windowFrequency = new HashMap<>();

        // Number of distinct values currently covered by the window.
        int coveredDistinctCount = 0;

        // Best answer found so far.
        int minSpanLength = Integer.MAX_VALUE;

        int left = 0;

        // Expand the right boundary one level at a time.
        for (int right = 0; right < levelValues.size(); right++) {
            // Add all distinct values from the new rightmost level into the window.
            for (int value : levelValues.get(right)) {
                int newCount = windowFrequency.getOrDefault(value, 0) + 1;
                windowFrequency.put(value, newCount);

                // If this value was not previously covered in the window,
                // then the window now covers one more distinct value.
                if (newCount == 1) {
                    coveredDistinctCount++;
                }
            }

            // While the current window covers ALL distinct values in the tree,
            // it is valid. Try to shrink it from the left to make it as small as possible.
            while (coveredDistinctCount == targetDistinctCount) {
                // Current window is [left, right], so its length is:
                int currentSpanLength = right - left + 1;
                minSpanLength = Math.min(minSpanLength, currentSpanLength);

                // Remove the leftmost level from the window and move left forward.
                for (int value : levelValues.get(left)) {
                    int newCount = windowFrequency.get(value) - 1;

                    if (newCount == 0) {
                        // This value is no longer covered by the window at all.
                        windowFrequency.remove(value);
                        coveredDistinctCount--;
                    } else {
                        windowFrequency.put(value, newCount);
                    }
                }

                left++;
            }
        }

        return minSpanLength;
    }

    /**
     * Builds a binary tree from a level-order array representation where null means
     * "no node at this position".
     *
     * Example:
     * [5, 1, 5, 2, 3, null, 1]
     *
     * corresponds to:
     *         5
     *       /   \
     *      1     5
     *     / \     \
     *    2   3     1
     *
     * This helper is used only for demonstration in main.
     *
     * @param values the level-order node values, where null indicates a missing node
     * @return the root of the constructed binary tree, or null if the input is empty
     *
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

            // Assign left child if present.
            if (index < values.length && values[index] != null) {
                current.left = new TreeNode(values[index]);
                queue.offer(current.left);
            }
            index++;

            // Assign right child if present.
            if (index < values.length && values[index] != null) {
                current.right = new TreeNode(values[index]);
                queue.offer(current.right);
            }
            index++;
        }

        return root;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement
     * and prints the results.
     *
     * Verified expected outputs:
     * Example 1 -> 2
     * Example 2 -> 2
     * Empty tree -> 0
     *
     * @param args command-line arguments (not used)
     *
     * Time complexity: O(n) overall for each demonstrated test case.
     * Space complexity: O(n) overall for each demonstrated test case.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // root = [5,1,5,2,3,null,1]
        // level 0 -> [5]
        // level 1 -> [1,5]
        // level 2 -> [2,3,1]
        // Distinct labels = {1,2,3,5}
        // Minimum valid span is [1,2], length = 2
        Integer[] example1 = {5, 1, 5, 2, 3, null, 1};
        TreeNode root1 = solution.buildTree(example1);
        int result1 = solution.narrowestLevelSpan(root1);
        System.out.println("Example 1 Output: " + result1); // Expected: 2

        // Example 2:
        // root = [7,7,4,7,null,4,9]
        // level 0 -> [7]
        // level 1 -> [7,4]
        // level 2 -> [7,4,9]
        // Distinct labels = {7,4,9}
        // Minimum valid span is [1,2], length = 2
        Integer[] example2 = {7, 7, 4, 7, null, 4, 9};
        TreeNode root2 = solution.buildTree(example2);
        int result2 = solution.narrowestLevelSpan(root2);
        System.out.println("Example 2 Output: " + result2); // Expected: 2

        // Additional demonstration: empty tree
        TreeNode root3 = null;
        int result3 = solution.narrowestLevelSpan(root3);
        System.out.println("Empty Tree Output: " + result3); // Expected: 0

        // Additional demonstration: single-node tree
        Integer[] example4 = {42};
        TreeNode root4 = solution.buildTree(example4);
        int result4 = solution.narrowestLevelSpan(root4);
        System.out.println("Single Node Output: " + result4); // Expected: 1
    }
}