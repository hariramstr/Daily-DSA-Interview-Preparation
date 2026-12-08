/*
Title: Longest Consecutive Priority Chain in a Binary Tree
Difficulty: Medium
Topic: Trees

Problem Description:
You are given the root of a binary tree representing a hierarchy of tasks. Each node contains an integer priority value. A valid priority chain is any path that moves only between parent and child nodes, where the priority values change by exactly 1 at every step. The path may be strictly increasing, strictly decreasing, or it may first increase and then decrease (or first decrease and then increase) as long as every adjacent pair differs by exactly 1. The path does not need to start at the root, and it does not need to end at a leaf. However, it must be a simple path, so you cannot visit the same node more than once.

Return the length of the longest valid priority chain in the tree.

Example 1:
Input: root = [5,4,6,3,null,null,7]
Output: 5
Explanation: The path 3 -> 4 -> 5 -> 6 -> 7 is valid because each adjacent pair differs by exactly 1. Its length is 5.

Example 2:
Input: root = [8,7,9,6,8,null,10]
Output: 4
Explanation: One longest valid path is 6 -> 7 -> 8 -> 9. Although there is also a 10 connected to 9, the node with value 8 on the left and the node with value 10 on the right cannot both be used in a single simple chain through the root unless every step remains consecutive. The maximum valid length is 4.

Constraints:
- The number of nodes in the tree is in the range [1, 100000].
- Node values are in the range [-1000000000, 1000000000].
- The tree is a binary tree.
- Your solution should run in O(n) time.
*/

using System;
using System.Collections.Generic;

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
    private int _best;

    // Time Complexity: O(n)
    // Space Complexity: O(h) for recursion stack, where h is the tree height.
    // In the worst case of a completely skewed tree, h can be n.
    public int LongestConsecutivePriorityChain(TreeNode? root)
    {
        // If the tree is empty, there is no path.
        // The problem guarantees at least 1 node, but this makes the method safe and reusable.
        if (root == null)
        {
            return 0;
        }

        // This variable stores the best answer found anywhere in the tree.
        // We update it while processing each node.
        _best = 0;

        // Start a depth-first search from the root.
        // The DFS will compute, for every node:
        // 1. The longest increasing-by-1 chain starting at that node and going downward.
        // 2. The longest decreasing-by-1 chain starting at that node and going downward.
        //
        // Then, at each node, we combine those two values to form a path that passes through
        // the current node as the "middle" point.
        Dfs(root);

        return _best;
    }

    private (int inc, int dec) Dfs(TreeNode? node)
    {
        // Base case:
        // If there is no node, there is no chain.
        // We return (0, 0) because an empty subtree contributes nothing.
        if (node == null)
        {
            return (0, 0);
        }

        // Recursively solve the left and right subtrees first.
        // This is post-order traversal:
        // process children first, then use their results to compute the current node's result.
        var left = Dfs(node.left);
        var right = Dfs(node.right);

        // Every node by itself forms a valid chain of length 1.
        //
        // inc = longest downward chain starting at current node where values increase by 1
        //       as we move away from the current node to child, grandchild, ...
        //       Example: 5 -> 6 -> 7 gives inc = 3 at node 5.
        //
        // dec = longest downward chain starting at current node where values decrease by 1
        //       as we move away from the current node.
        //       Example: 5 -> 4 -> 3 gives dec = 3 at node 5.
        int inc = 1;
        int dec = 1;

        // ----- Try to extend chains using the left child -----
        if (node.left != null)
        {
            // If left child is exactly current value + 1,
            // then current node can start an increasing chain through the left child.
            //
            // Example:
            // current = 5, left = 6
            // If left subtree already has inc = 2 for chain 6 -> 7,
            // then current can form 5 -> 6 -> 7, so inc becomes 3.
            if (node.left.val == node.val + 1)
            {
                inc = Math.Max(inc, 1 + left.inc);
            }

            // If left child is exactly current value - 1,
            // then current node can start a decreasing chain through the left child.
            //
            // Example:
            // current = 5, left = 4
            // If left subtree already has dec = 2 for chain 4 -> 3,
            // then current can form 5 -> 4 -> 3, so dec becomes 3.
            if (node.left.val == node.val - 1)
            {
                dec = Math.Max(dec, 1 + left.dec);
            }
        }

        // ----- Try to extend chains using the right child -----
        if (node.right != null)
        {
            // Same logic as the left child:
            // right child can extend an increasing chain if it is current + 1.
            if (node.right.val == node.val + 1)
            {
                inc = Math.Max(inc, 1 + right.inc);
            }

            // right child can extend a decreasing chain if it is current - 1.
            if (node.right.val == node.val - 1)
            {
                dec = Math.Max(dec, 1 + right.dec);
            }
        }

        // At this point:
        // - inc is the best increasing downward chain starting at current node.
        // - dec is the best decreasing downward chain starting at current node.
        //
        // Now we consider a path that passes THROUGH the current node.
        //
        // Why combine them?
        // Because the longest valid path in the whole tree might not be purely in one subtree.
        // It might come from one side, pass through the current node, and continue to the other side.
        //
        // Example:
        //     5
        //    / \
        //   4   6
        //  /     \
        // 3       7
        //
        // At node 5:
        // dec = 3 for path 5 -> 4 -> 3
        // inc = 3 for path 5 -> 6 -> 7
        //
        // Combined path length = dec + inc - 1
        // Why subtract 1?
        // Because the current node is counted in both chains, so we must avoid double-counting it.
        //
        // Combined path = 3 -> 4 -> 5 -> 6 -> 7, length 5.
        int throughCurrent = inc + dec - 1;

        // Update the global best answer if this node gives a better path.
        _best = Math.Max(_best, throughCurrent);

        // Return the two directional chain lengths to the parent.
        // The parent will decide whether this node can extend its own inc/dec chains.
        return (inc, dec);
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
// Tree: [5,4,6,3,null,null,7]
// Structure:
//       5
//      / \
//     4   6
//    /     \
//   3       7
//
// Longest valid chain: 3 -> 4 -> 5 -> 6 -> 7
// Expected output: 5
var root1 = BuildTree(new int?[] { 5, 4, 6, 3, null, null, 7 });
var result1 = solution.LongestConsecutivePriorityChain(root1);
Console.WriteLine(result1);

// Example 2:
// Tree: [8,7,9,6,8,null,10]
// Structure:
//       8
//      / \
//     7   9
//    / \   \
//   6   8   10
//
// One longest valid chain: 6 -> 7 -> 8 -> 9
// Expected output: 4
var root2 = BuildTree(new int?[] { 8, 7, 9, 6, 8, null, 10 });
var result2 = solution.LongestConsecutivePriorityChain(root2);
Console.WriteLine(result2);

// Additional demo:
// Single node tree
// Expected output: 1
var root3 = BuildTree(new int?[] { 42 });
var result3 = solution.LongestConsecutivePriorityChain(root3);
Console.WriteLine(result3);