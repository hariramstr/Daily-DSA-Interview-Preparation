/*
Title: Maximum Delay Between Ancestor and Descendant Checkpoints

Problem Description:
You are given the root of a tree representing a hierarchy of monitoring checkpoints in a distributed system.
Each node stores an integer timestamp indicating when that checkpoint most recently reported status.

A checkpoint A is considered an ancestor of checkpoint B if A lies on the path from the root to B,
and A and B may be the same node.

Define the delay of a pair (A, B) as abs(A.timestamp - B.timestamp), where A is an ancestor of B.
Your task is to return the maximum possible delay among all valid ancestor-descendant pairs in the tree.

The tree is not necessarily balanced, and timestamps may be negative, repeated, or very large.
A correct solution should take advantage of the ancestor relationship rather than comparing every pair of nodes.

Implement a function that returns a single integer: the largest absolute difference between the timestamp
of any node and the timestamp of any of its ancestors.

Constraints:
- The number of nodes in the tree is in the range [1, 100000].
- -10^9 <= timestamp <= 10^9.
- The tree will always be a valid rooted tree.
- An O(n) solution is expected.

Examples:
1) root = [8,3,10,1,6,null,14,null,null,4,7,13]
   Output: 7
   Explanation: One optimal pair is ancestor 8 and descendant 1, giving |8 - 1| = 7.

2) root = [5,1,9,-4,3,7,12]
   Output: 9
   Explanation: The maximum delay is between ancestor 5 and descendant -4, so |5 - (-4)| = 9.

Important note:
If the tree has only one node, the answer is 0 because the only valid pair is the node with itself.

Key idea:
While walking from the root down to any node, the only ancestor values that matter for maximizing
absolute difference are:
- the minimum value seen on the current path
- the maximum value seen on the current path

For the current node value x:
- the largest possible difference with any ancestor on this path is max(|x - pathMin|, |x - pathMax|)

So we can do a DFS and carry pathMin and pathMax along the recursion.
This gives an O(n) solution.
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
    /*
    Time Complexity: O(n)
    - We visit each node exactly once.
    - At each node, we do only constant-time work:
      compare/update min and max, compute differences, and recurse.

    Space Complexity: O(h)
    - h is the height of the tree.
    - This is the recursion stack space.
    - In the worst case of a completely skewed tree, h can be n.
    */
    public int MaxAncestorDiff(TreeNode? root)
    {
        // Defensive check:
        // The problem guarantees at least one node, but handling null makes the method safer.
        if (root == null)
        {
            return 0;
        }

        // We start the depth-first search from the root.
        // At the beginning, the minimum and maximum values seen on the path
        // are both the root's value, because the path currently contains only the root.
        return Dfs(root, root.val, root.val);
    }

    private int Dfs(TreeNode? node, int pathMin, int pathMax)
    {
        // Base case:
        // If there is no node here, there is no additional ancestor-descendant pair to evaluate.
        // Returning 0 is correct because "no node" contributes no difference.
        if (node == null)
        {
            return 0;
        }

        // STEP 1: Compute the best possible difference involving the current node.
        //
        // Why this works:
        // The current node can pair with ANY ancestor on the current root-to-node path.
        // But to maximize absolute difference, we do not need to compare against every ancestor.
        // We only need:
        // - the smallest ancestor value seen so far
        // - the largest ancestor value seen so far
        //
        // Because for any current value x, the farthest ancestor value from x
        // must be one of the extremes on the path.
        int currentBest = Math.Max(
            Math.Abs(node.val - pathMin),
            Math.Abs(node.val - pathMax)
        );

        // STEP 2: Update the path extremes to include the current node.
        //
        // Why this is necessary:
        // When we move down to the children, the current node becomes an ancestor of those children.
        // So the path information passed to children must include this node's value.
        int newPathMin = Math.Min(pathMin, node.val);
        int newPathMax = Math.Max(pathMax, node.val);

        // STEP 3: Recurse into the left subtree.
        //
        // We pass the updated path minimum and maximum because every node in the left subtree
        // has the current node as an ancestor.
        int leftBest = Dfs(node.left, newPathMin, newPathMax);

        // STEP 4: Recurse into the right subtree.
        //
        // Same reasoning as the left subtree.
        int rightBest = Dfs(node.right, newPathMin, newPathMax);

        // STEP 5: Return the best answer found in:
        // - the pair involving the current node
        // - anywhere in the left subtree
        // - anywhere in the right subtree
        //
        // Why this is correct:
        // Every valid ancestor-descendant pair in this subtree falls into exactly one of these groups:
        // 1) descendant is the current node itself
        // 2) both nodes are somewhere in the left subtree path structure
        // 3) both nodes are somewhere in the right subtree path structure
        return Math.Max(currentBest, Math.Max(leftBest, rightBest));
    }
}

static TreeNode? BuildTreeFromLevelOrder(int?[] values)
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

// Demo code:
// Example 1:
// Input: [8,3,10,1,6,null,14,null,null,4,7,13]
// Expected output: 7
var example1 = BuildTreeFromLevelOrder(new int?[]
{
    8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13
});

// Demo code:
// Example 2:
// Input: [5,1,9,-4,3,7,12]
// Expected output: 9
var example2 = BuildTreeFromLevelOrder(new int?[]
{
    5, 1, 9, -4, 3, 7, 12
});

// Additional demo:
// Single-node tree should return 0.
var example3 = BuildTreeFromLevelOrder(new int?[]
{
    42
});

var solution = new Solution();

int result1 = solution.MaxAncestorDiff(example1);
int result2 = solution.MaxAncestorDiff(example2);
int result3 = solution.MaxAncestorDiff(example3);

Console.WriteLine($"Example 1 Result: {result1}");
Console.WriteLine($"Example 2 Result: {result2}");
Console.WriteLine($"Single Node Result: {result3}");