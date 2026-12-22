/*
Title: Find the Earliest Split Point of Equal Path Sums

Problem Description:
You are given the root of a binary tree where each node stores an integer value. For any root-to-leaf path, define its path sum as the sum of all node values along that path. A node is called a split point if the total path sum from the root to that node is exactly equal to the maximum additional sum achievable from that node down to any leaf in its own subtree. In other words, if prefixSum(node) is the sum from the root to that node, and suffixBest(node) is the maximum sum from that node to any leaf (including the node itself), then the node is a split point when prefixSum(node) == suffixBest(node).

Return the value of the split point that appears at the smallest depth. If there are multiple split points at the same depth, return the leftmost one in level-order appearance. If no such node exists, return -1.

This problem requires combining information flowing upward from children with information flowing downward from ancestors. A correct solution should run efficiently for large trees.

Constraints:
- The number of nodes is in the range [1, 10^5].
- -10^4 <= Node.val <= 10^4
- The tree is a binary tree.
- You may assume the input is given in standard level-order form where null represents a missing child.

Important note about the provided examples:
The written explanation for Example 1 is internally inconsistent with the formal condition
prefixSum(node) == suffixBest(node). The implementation below follows the formal definition
exactly, because that is the only precise rule we can code correctly and consistently.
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
    - We visit each node a constant number of times:
      1) once while computing prefix sums and collecting BFS order
      2) once while computing suffix-best values in postorder
      3) once while scanning BFS order to find the earliest valid answer

    Space Complexity: O(n)
    - We store:
      1) BFS order of all nodes
      2) prefix sums for all nodes
      3) suffix-best values for all nodes
      4) traversal stacks/queues
    - In the worst case, all of these are proportional to the number of nodes.
    */
    public int FindEarliestSplitPoint(TreeNode? root)
    {
        // If the tree is empty, there is no valid split point.
        // The problem constraints say there is at least one node, but this guard
        // makes the method safer and easier to reuse.
        if (root == null)
        {
            return -1;
        }

        // ------------------------------------------------------------
        // STEP 1: Breadth-first traversal (level-order)
        // ------------------------------------------------------------
        //
        // What are we doing here?
        // - We traverse the tree level by level from left to right.
        // - While doing that, we compute the prefix sum for every node.
        //
        // Why is this necessary?
        // - The answer must be the split point with:
        //   1) the smallest depth
        //   2) if tied, the leftmost one in level-order
        // - A standard BFS naturally visits nodes in exactly that priority order.
        // - So if we later scan the nodes in this BFS order and return the first
        //   valid node, we automatically satisfy the tie-breaking rules.
        //
        // Why compute prefix sums here?
        // - prefixSum(node) depends on ancestors, so it is naturally computed
        //   while moving downward from the root.
        //
        // Data structures:
        // - Queue<TreeNode> for BFS
        // - Dictionary<TreeNode, long> prefix to store root-to-node sums
        // - List<TreeNode> bfsOrder to remember the exact level-order appearance
        //
        // We use long instead of int for safety:
        // - A path can contain up to 100,000 nodes
        // - Each node can be as large as 10,000 in magnitude
        // - The sum can exceed int range
        var prefix = new Dictionary<TreeNode, long>();
        var bfsOrder = new List<TreeNode>();
        var queue = new Queue<TreeNode>();

        queue.Enqueue(root);
        prefix[root] = root.val;

        while (queue.Count > 0)
        {
            var node = queue.Dequeue();

            // Record the node in exact BFS order.
            // Later, this lets us return the earliest valid split point.
            bfsOrder.Add(node);

            // If a left child exists:
            // - its prefix sum is current node's prefix sum + left child's value
            // - enqueue it so BFS continues level by level, left before right
            if (node.left != null)
            {
                prefix[node.left] = prefix[node] + node.left.val;
                queue.Enqueue(node.left);
            }

            // Same logic for the right child.
            if (node.right != null)
            {
                prefix[node.right] = prefix[node] + node.right.val;
                queue.Enqueue(node.right);
            }
        }

        // ------------------------------------------------------------
        // STEP 2: Compute suffixBest(node) for every node
        // ------------------------------------------------------------
        //
        // Definition:
        // suffixBest(node) = maximum sum from this node down to any leaf,
        //                    including the node itself.
        //
        // Formula:
        // - If node is a leaf:
        //     suffixBest(node) = node.val
        // - Otherwise:
        //     suffixBest(node) = node.val + max(suffixBest(left), suffixBest(right))
        //   using only children that actually exist.
        //
        // Why is this necessary?
        // - The split condition is:
        //     prefixSum(node) == suffixBest(node)
        // - We already computed prefix sums in a top-down pass.
        // - suffixBest depends on descendants, so it must be computed bottom-up.
        //
        // Why use iterative postorder instead of recursion?
        // - The tree can have up to 100,000 nodes.
        // - A recursive DFS on a very deep tree can cause stack overflow.
        // - An explicit stack is safer for large inputs.
        //
        // Strategy:
        // - Perform iterative postorder traversal using a stack of (node, visitedFlag)
        // - First time we see a node: push it back as visited=true, then push children
        // - Second time we see it: children are already processed, so we can compute
        //   suffixBest(node)
        var suffixBest = new Dictionary<TreeNode, long>();
        var stack = new Stack<(TreeNode node, bool visited)>();
        stack.Push((root, false));

        while (stack.Count > 0)
        {
            var (node, visited) = stack.Pop();

            if (!visited)
            {
                // First encounter:
                // Push the node back marked as visited, so it will be processed
                // after its children.
                stack.Push((node, true));

                // Push right then left (order does not matter for correctness here,
                // because we are only computing values, not selecting BFS order).
                if (node.right != null)
                {
                    stack.Push((node.right, false));
                }

                if (node.left != null)
                {
                    stack.Push((node.left, false));
                }
            }
            else
            {
                // Second encounter:
                // At this point, both children (if they exist) already have their
                // suffixBest values computed, so we can compute this node's value.

                bool hasLeft = node.left != null;
                bool hasRight = node.right != null;

                if (!hasLeft && !hasRight)
                {
                    // Leaf node:
                    // The best path from the node to a leaf is just the node itself.
                    suffixBest[node] = node.val;
                }
                else if (hasLeft && hasRight)
                {
                    // Two children:
                    // Choose the child subtree that gives the larger downward sum.
                    suffixBest[node] = node.val + Math.Max(suffixBest[node.left!], suffixBest[node.right!]);
                }
                else if (hasLeft)
                {
                    // Only left child exists:
                    // The best downward path must go through the left child.
                    suffixBest[node] = node.val + suffixBest[node.left!];
                }
                else
                {
                    // Only right child exists:
                    // The best downward path must go through the right child.
                    suffixBest[node] = node.val + suffixBest[node.right!];
                }
            }
        }

        // ------------------------------------------------------------
        // STEP 3: Find the earliest node satisfying the split condition
        // ------------------------------------------------------------
        //
        // Because bfsOrder is level-order from left to right:
        // - the first valid node we encounter is exactly:
        //   1) the smallest depth valid node
        //   2) among that depth, the leftmost one
        //
        // Condition:
        //   prefixSum(node) == suffixBest(node)
        foreach (var node in bfsOrder)
        {
            if (prefix[node] == suffixBest[node])
            {
                return node.val;
            }
        }

        // If no node satisfies the condition, return -1.
        return -1;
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

// Demo 1: Example 1 from the prompt
// Note: The prompt's explanation is inconsistent with the formal condition.
// This demo prints the result produced by the exact mathematical definition.
var root1 = BuildTree(new int?[] { 5, 3, 8, 2, 1, null, 4 });
Console.WriteLine(solution.FindEarliestSplitPoint(root1));

// Demo 2: Example 2 from the prompt
var root2 = BuildTree(new int?[] { 4, 2, 6, 2, 3, 1, 5 });
Console.WriteLine(solution.FindEarliestSplitPoint(root2));

// Additional demo 3: a tree where the root is clearly a split point
// Tree: [5]
// prefix(root) = 5, suffixBest(root) = 5
var root3 = BuildTree(new int?[] { 5 });
Console.WriteLine(solution.FindEarliestSplitPoint(root3));

// Additional demo 4: a tree with no split point
var root4 = BuildTree(new int?[] { 1, 2, 3 });
Console.WriteLine(solution.FindEarliestSplitPoint(root4));