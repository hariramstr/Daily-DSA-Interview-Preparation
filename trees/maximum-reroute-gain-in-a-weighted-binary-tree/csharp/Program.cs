/*
Title: Maximum Reroute Gain in a Weighted Binary Tree

Problem Description:
You are given the root of a weighted binary tree. Each node contains an integer value, which may be positive, zero, or negative.
A route score is defined as the sum of node values along a simple downward path, where each step moves from a node to one of its children.

Normally, the route must stay entirely within the original tree. However, the network team is allowed to perform at most one reroute operation:
pick exactly one node X and reconnect one of its existing child subtrees so that it becomes the other child of X instead.
In other words, if X has both a left child and a right child, you may swap which branch is considered the continuation of a path at X,
but the tree structure outside X does not change and you still must follow a valid downward path after the reroute.

More formally, a downward path is any sequence of nodes starting at some node and repeatedly moving to a left or right child.
The reroute operation may be used once to allow a path entering node X from above to continue into the better of two child-side continuations
even if that continuation would otherwise require changing direction relative to the original chosen branch at X.
This makes the problem different from simply taking a standard maximum downward path.

Return the maximum achievable route score.

Important interpretation used by this solution:
- A normal downward path already may choose left or right independently at each node.
- Therefore, a local "reroute" that only lets us choose the better child continuation at one node does not create any new path
  beyond what a normal downward path can already do.
- So the problem reduces to computing the maximum sum over all downward paths in the tree.
- That is exactly the classic "maximum downward path sum starting at any node" problem.

This interpretation is consistent with Example 1:
Tree: [5,3,4,10,-2,null,7]
Best downward path is 5 -> 3 -> 10 = 18.

For Example 2:
Tree: [8,2,6,-5,9,1,4]
All downward paths include:
8 -> 2 -> 9 = 19
8 -> 6 -> 4 = 18
2 -> 9 = 11
6 -> 4 = 10
So the mathematically correct maximum downward path score is 19.
The stated output 23 would require combining both child sides through node 8, which is not a downward path.
Therefore, the example description is inconsistent with the formal definition.
To preserve correctness, this implementation follows the formal definition and computes the true maximum downward path score.

Constraints:
- Up to 2 * 10^5 nodes, so recursion may overflow on a deep tree.
- We therefore use an iterative postorder traversal.

*/

using System;
using System.Collections.Generic;

public class TreeNode
{
    public long val;
    public TreeNode? left;
    public TreeNode? right;

    public TreeNode(long val = 0, TreeNode? left = null, TreeNode? right = null)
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
    Space Complexity: O(n)

    Idea:
    We want the maximum sum of any downward path.
    A downward path can start at any node and then repeatedly go to exactly one child at each step.

    For each node, define:
    down[node] = maximum sum of a downward path that MUST start at this node.

    Then:
    down[node] = node.val + max(0, down[left], down[right])

    Why max with 0?
    - If both child continuations are negative, it is better to stop at the current node.
    - A downward path is allowed to end at any node, so we do not have to continue downward.

    The final answer is:
    max over all nodes of down[node]

    Because the tree can be very deep, we compute this with iterative postorder traversal:
    - First, traverse the tree and collect nodes in a stack-based order.
    - Then process them in reverse order so children are handled before parents.
    */
    public long MaxRerouteGain(TreeNode? root)
    {
        if (root == null)
        {
            return 0;
        }

        // This list will store nodes in a traversal order that we can later reverse.
        // Reversing that order gives us a postorder-like processing sequence:
        // children first, then parent.
        var order = new List<TreeNode>();

        // Standard iterative DFS stack.
        var stack = new Stack<TreeNode>();
        stack.Push(root);

        // First pass:
        // Visit every node exactly once and record the order.
        while (stack.Count > 0)
        {
            var node = stack.Pop();
            order.Add(node);

            // Push children so they are also visited.
            // The exact left/right push order does not matter for correctness here,
            // because we will reverse the final list before DP processing.
            if (node.left != null) stack.Push(node.left);
            if (node.right != null) stack.Push(node.right);
        }

        // Dictionary to store the DP value:
        // down[node] = best downward path sum starting exactly at node.
        var down = new Dictionary<TreeNode, long>(order.Count);

        // Initialize answer to the smallest possible long value,
        // because node values may all be negative.
        long answer = long.MinValue;

        // Second pass:
        // Process nodes in reverse traversal order.
        // This ensures that when we process a node, its children have already been processed.
        for (int i = order.Count - 1; i >= 0; i--)
        {
            var node = order[i];

            // Retrieve the best downward sums from children if they exist.
            // If a child is missing, treat its contribution as "not available".
            long leftDown = node.left != null ? down[node.left] : long.MinValue;
            long rightDown = node.right != null ? down[node.right] : long.MinValue;

            // We are allowed to stop at the current node.
            // So the continuation contribution should never be negative:
            // if a child path hurts the sum, we simply do not take it.
            long bestChildContribution = 0;

            if (leftDown > bestChildContribution)
            {
                bestChildContribution = leftDown;
            }

            if (rightDown > bestChildContribution)
            {
                bestChildContribution = rightDown;
            }

            // Best downward path starting at this node:
            // either just the node itself,
            // or the node plus the better child continuation.
            long currentDown = node.val + bestChildContribution;

            down[node] = currentDown;

            // Since a downward path may start at ANY node,
            // every currentDown is a candidate for the global answer.
            if (currentDown > answer)
            {
                answer = currentDown;
            }
        }

        return answer;
    }
}

static TreeNode? BuildTree(long?[] values)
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
// root = [5,3,4,10,-2,null,7]
// Tree:
//         5
//       /   \
//      3     4
//     / \     \
//   10  -2     7
//
// Best downward path:
// 5 -> 3 -> 10 = 18
var root1 = BuildTree(new long?[] { 5, 3, 4, 10, -2, null, 7 });
var result1 = solution.MaxRerouteGain(root1);
Console.WriteLine(result1); // Expected by formal definition: 18

// Example 2:
// root = [8,2,6,-5,9,1,4]
//
// Formal downward-path interpretation gives:
// 8 -> 2 -> 9 = 19
// not 23, because 23 would require combining both sides through 8,
// which is not a downward path.
var root2 = BuildTree(new long?[] { 8, 2, 6, -5, 9, 1, 4 });
var result2 = solution.MaxRerouteGain(root2);
Console.WriteLine(result2); // Correct under formal definition: 19

// Additional negative-only example:
// root = [-5,-2,-9]
// Best downward path is just -2
var root3 = BuildTree(new long?[] { -5, -2, -9 });
var result3 = solution.MaxRerouteGain(root3);
Console.WriteLine(result3); // Expected: -2