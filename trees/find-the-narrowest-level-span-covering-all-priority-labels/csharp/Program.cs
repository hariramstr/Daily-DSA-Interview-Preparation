/*
Title: Find the Narrowest Level Span Covering All Priority Labels

Problem Description:
You are given the root of a binary tree where each node stores an integer priority label.
The tree represents tasks arranged by dependency depth, and nodes on the same depth belong
to the same review level.

Your goal is to find the smallest contiguous range of levels [L, R] such that every distinct
priority label that appears anywhere in the tree appears at least once in some node whose
depth is between L and R, inclusive.

Depth of the root is 0, its children have depth 1, and so on.

A level span [L, R] is valid if, after collecting all node values from every level between
L and R, the set of collected labels contains every distinct label present in the entire tree.

Return the length of the narrowest valid span, defined as:
    R - L + 1

If the tree is empty, return 0.

Common approach:
1. Perform a BFS traversal to group node values by depth / level.
2. Track all distinct values that appear in the entire tree.
3. Use a sliding window over the list of levels to find the shortest contiguous level range
   whose combined values cover all distinct labels.

Constraints:
- Number of nodes: [0, 100000]
- Node values: [-1000000000, 1000000000]
- Tree is a binary tree and may be unbalanced.

Example 1:
Input: root = [5,1,5,2,3,null,1]
Levels:
level 0 -> [5]
level 1 -> [1,5]
level 2 -> [2,3,1]
Distinct labels = {1,2,3,5}
Smallest valid span is [1,2], length = 2

Example 2:
Input: root = [7,7,4,7,null,4,9]
Levels:
level 0 -> [7]
level 1 -> [7,4]
level 2 -> [7,4,9]
Distinct labels = {7,4,9}
Smallest valid span is [1,2], length = 2
*/

using System;
using System.Collections.Generic;
using System.Linq;

public class TreeNode
{
    public int val;
    public TreeNode? left;
    public TreeNode? right;

    public TreeNode(int val = 0, TreeNode? left = null, TreeNode? right = null)
    {
        this.val = val;
        this.left = left;
        this.right = right;
    }
}

public class Solution
{
    /*
    Time Complexity:
    - BFS traversal visits each node once: O(n)
    - Sliding window processes each level and each value occurrence across levels in total: O(n)
    - Overall: O(n)

    Space Complexity:
    - Storing values grouped by level can hold all node values: O(n)
    - HashSet / Dictionary for distinct values and frequencies: O(k), where k is number of distinct labels
    - Queue for BFS: O(w), where w is the maximum width of the tree
    - Overall: O(n)

    Beginner-friendly idea:
    - First, collect which values appear on each level.
    - Then, imagine levels as an array:
          level 0, level 1, level 2, ...
      We want the shortest continuous segment of this array that contains all distinct values.
    - That is exactly a classic "sliding window" problem.
    */
    public int NarrowestLevelSpan(TreeNode? root)
    {
        // If the tree is empty, there are no levels and no labels to cover.
        // The problem explicitly says to return 0 in this case.
        if (root == null)
        {
            return 0;
        }

        // This list will store the values that appear on each level.
        // Example:
        // levels[0] = values on depth 0
        // levels[1] = values on depth 1
        // levels[2] = values on depth 2
        //
        // We use List<List<int>> because:
        // - We need to preserve level order.
        // - We later want to slide a window over levels by index.
        var levels = new List<List<int>>();

        // This set stores every distinct label that appears anywhere in the tree.
        // We need to know the complete target set so we can decide when a level span
        // covers "all labels".
        var allDistinctLabels = new HashSet<int>();

        // Standard BFS queue.
        // BFS is the natural choice here because BFS processes the tree level by level,
        // which matches the problem statement exactly.
        var queue = new Queue<TreeNode>();
        queue.Enqueue(root);

        // Perform level-order traversal.
        while (queue.Count > 0)
        {
            // The number of nodes currently in the queue is exactly the number of nodes
            // on the current level.
            int levelSize = queue.Count;

            // This list will hold all values found on the current level.
            var currentLevelValues = new List<int>(levelSize);

            // Process exactly one full level.
            for (int i = 0; i < levelSize; i++)
            {
                var node = queue.Dequeue();

                // Record this node's value in the current level.
                currentLevelValues.Add(node.val);

                // Also record it in the global set of distinct labels.
                allDistinctLabels.Add(node.val);

                // Add children for the next level of BFS.
                if (node.left != null)
                {
                    queue.Enqueue(node.left);
                }

                if (node.right != null)
                {
                    queue.Enqueue(node.right);
                }
            }

            // Store the completed level.
            levels.Add(currentLevelValues);
        }

        // This is how many distinct labels must be covered by a valid window.
        int totalDistinctNeeded = allDistinctLabels.Count;

        // Sliding window frequency map:
        // key   = label value
        // value = how many times this label appears in the current window of levels
        //
        // Why do we need counts instead of just a set?
        // Because when we move the left side of the window forward, we must know whether
        // removing a level causes a label to disappear completely from the window.
        var windowFrequency = new Dictionary<int, int>();

        // This counts how many distinct labels are currently covered by the window.
        // A label is considered covered if its frequency in the window is at least 1.
        int coveredDistinctCount = 0;

        // Left boundary of the sliding window.
        int left = 0;

        // Best answer found so far.
        // Initialize with the largest possible span: all levels.
        int bestSpanLength = levels.Count;

        // Expand the window by moving "right" from level 0 to the last level.
        for (int right = 0; right < levels.Count; right++)
        {
            // Add every value from the new rightmost level into the window.
            //
            // This step is necessary because the window [left, right] now includes
            // one more level, so all labels on that level should contribute to coverage.
            foreach (int value in levels[right])
            {
                // If the value is not in the dictionary yet, initialize its count to 0.
                if (!windowFrequency.ContainsKey(value))
                {
                    windowFrequency[value] = 0;
                }

                // Increase the count because this value now appears one more time
                // inside the current window.
                windowFrequency[value]++;

                // If the count became 1, that means this label was previously absent
                // from the window and is now newly covered.
                if (windowFrequency[value] == 1)
                {
                    coveredDistinctCount++;
                }
            }

            // Now that we expanded the window, try to shrink it from the left
            // as much as possible while still covering all distinct labels.
            //
            // Why do this?
            // Because once a window is valid, any extra levels on the left may be unnecessary.
            // Shrinking greedily helps us find the minimum-length valid span ending at "right".
            while (coveredDistinctCount == totalDistinctNeeded && left <= right)
            {
                // Current window [left, right] is valid, so compute its length.
                int currentSpanLength = right - left + 1;

                // Update the best answer if this valid window is smaller.
                if (currentSpanLength < bestSpanLength)
                {
                    bestSpanLength = currentSpanLength;
                }

                // We will now try removing the entire leftmost level from the window.
                //
                // This is safe to attempt because we already recorded the current valid answer.
                // If removing this level still keeps the window valid, we get an even smaller span.
                foreach (int value in levels[left])
                {
                    // Decrease the frequency because this occurrence is leaving the window.
                    windowFrequency[value]--;

                    // If the frequency becomes 0, this label is no longer covered by the window.
                    // Therefore, the window stops being valid after this removal.
                    if (windowFrequency[value] == 0)
                    {
                        coveredDistinctCount--;
                    }
                }

                // Move the left boundary rightward to complete the shrink step.
                left++;
            }
        }

        // Return the smallest valid span length found.
        return bestSpanLength;
    }
}

static TreeNode? BuildTree(int?[] values)
{
    if (values.Length == 0 || values[0] == null)
    {
        return null;
    }

    var root = new TreeNode(values[0]!.Value);
    var queue = new Queue<TreeNode>();
    queue.Enqueue(root);

    int index = 1;

    while (queue.Count > 0 && index < values.Length)
    {
        var current = queue.Dequeue();

        if (index < values.Length && values[index] != null)
        {
            current.left = new TreeNode(values[index]!.Value);
            queue.Enqueue(current.left);
        }
        index++;

        if (index < values.Length && values[index] != null)
        {
            current.right = new TreeNode(values[index]!.Value);
            queue.Enqueue(current.right);
        }
        index++;
    }

    return root;
}

var solution = new Solution();

// Example 1:
// root = [5,1,5,2,3,null,1]
// Levels:
// 0 -> [5]
// 1 -> [1,5]
// 2 -> [2,3,1]
// Distinct labels = {1,2,3,5}
// Minimum valid span = [1,2], length = 2
var root1 = BuildTree(new int?[] { 5, 1, 5, 2, 3, null, 1 });
Console.WriteLine(solution.NarrowestLevelSpan(root1)); // Expected: 2

// Example 2:
// root = [7,7,4,7,null,4,9]
// Levels:
// 0 -> [7]
// 1 -> [7,4]
// 2 -> [7,4,9]
// Distinct labels = {7,4,9}
// Minimum valid span = [1,2], length = 2
var root2 = BuildTree(new int?[] { 7, 7, 4, 7, null, 4, 9 });
Console.WriteLine(solution.NarrowestLevelSpan(root2)); // Expected: 2

// Extra demo 1: empty tree
TreeNode? root3 = null;
Console.WriteLine(solution.NarrowestLevelSpan(root3)); // Expected: 0

// Extra demo 2: single node tree
var root4 = BuildTree(new int?[] { 42 });
Console.WriteLine(solution.NarrowestLevelSpan(root4)); // Expected: 1