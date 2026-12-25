/*
Title: Find the Deepest Node Whose Subtree Fits a Height Budget

Problem Description:
You are given the root of a binary tree and an integer k. For any node, define the height of its subtree
as the number of edges on the longest path from that node down to any leaf in its own subtree.
A leaf therefore has subtree height 0.

Your task is to return the value of the deepest node whose subtree height is less than or equal to k.

If multiple nodes are at the same deepest level and all satisfy the condition, return the leftmost one among them.
The root is at depth 0, its children are at depth 1, and so on. If no node satisfies the condition, return -1.

This problem combines:
1. Downward information: subtree height of each node
2. Global selection rule: deepest valid node, and if tied, leftmost one

Constraints:
- Number of nodes: [1, 10^5]
- Node values: [-10^9, 10^9]
- 0 <= k <= 10^5

Key idea:
- First compute subtree heights for every node using postorder traversal.
- Then scan the tree level by level from top to bottom, left to right.
- The deepest level containing any valid node is the answer level.
- Because BFS visits nodes left to right within a level, the first valid node found on that deepest valid level
  is automatically the leftmost valid node on that level.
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
    Time Complexity:
    - O(n), where n is the number of nodes in the tree.
      We visit each node a constant number of times:
      1) once while computing subtree heights
      2) once during breadth-first search to choose the answer

    Space Complexity:
    - O(n)
      We store subtree heights in a dictionary and also use stacks/queue that can together hold up to O(n) nodes.

    Beginner-friendly explanation:
    We cannot decide whether a node is valid until we know the height of its subtree.
    But subtree height depends on children, so we must process children before parents.
    That is exactly what postorder traversal does.

    After we know which nodes are valid, we still need:
    - the deepest valid node
    - and among nodes at the same depth, the leftmost one

    A level-order traversal (BFS) naturally processes:
    - shallower levels before deeper levels
    - left nodes before right nodes within the same level

    So for each level:
    - remember the first valid node encountered on that level
    - if the level has any valid node, update the answer
    At the end, the answer will be the first valid node on the deepest valid level.
    */
    public int FindDeepestNodeWithinHeightBudget(TreeNode? root, int k)
    {
        // If the tree is empty, there is no node to return.
        // The problem constraints say at least 1 node exists, but this guard makes the method robust.
        if (root == null)
        {
            return -1;
        }

        // This dictionary stores:
        // key   -> a tree node
        // value -> height of that node's subtree
        //
        // Why use a dictionary?
        // Because after computing heights, we want O(1)-average lookup while doing BFS.
        // This keeps the second pass simple and efficient.
        var height = new Dictionary<TreeNode, int>();

        // We will compute subtree heights iteratively using a postorder traversal.
        //
        // Why iterative instead of recursive?
        // The tree can have up to 100,000 nodes.
        // A recursive DFS on a very deep tree could cause a stack overflow.
        // Using our own stack avoids that problem.
        //
        // Each stack entry contains:
        // - node: the current node
        // - visited: whether we have already expanded its children
        //
        // Standard iterative postorder pattern:
        // 1. Push (node, false)
        // 2. When popped the first time, push (node, true), then push children as (child, false)
        // 3. When popped with visited = true, children are already processed, so we can compute this node's height
        var stack = new Stack<(TreeNode node, bool visited)>();
        stack.Push((root, false));

        while (stack.Count > 0)
        {
            var (node, visited) = stack.Pop();

            if (!visited)
            {
                // First time we see this node.
                // We are not ready to compute its subtree height yet,
                // because subtree height depends on children's heights.
                //
                // So we:
                // 1. push this node back with visited = true
                // 2. push right child
                // 3. push left child
                //
                // The order of pushing children does not matter for correctness of height computation.
                // We only need children to be processed before the parent.
                stack.Push((node, true));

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
                // Second time we see this node.
                // That means both children (if they exist) have already had their heights computed.
                //
                // Height definition in edges:
                // - leaf height = 0
                // - otherwise height = 1 + max(leftHeight, rightHeight)
                //
                // To make the formula work uniformly, we treat a missing child as height -1.
                // Then:
                // - leaf: max(-1, -1) + 1 = 0
                int leftHeight = node.left != null ? height[node.left] : -1;
                int rightHeight = node.right != null ? height[node.right] : -1;

                height[node] = Math.Max(leftHeight, rightHeight) + 1;
            }
        }

        // Now every node knows its subtree height.
        // Next we must choose:
        // - deepest node with subtree height <= k
        // - if multiple at same depth, leftmost one
        //
        // Breadth-first search (level-order traversal) is perfect for this:
        // - it processes one depth level at a time
        // - within a level, nodes are visited from left to right if we enqueue left child before right child
        var queue = new Queue<TreeNode>();
        queue.Enqueue(root);

        // answer stores the value of the best node found so far.
        // Initialize to -1 in case no node satisfies the condition.
        int answer = -1;

        while (queue.Count > 0)
        {
            // All nodes currently in the queue belong to the same depth level.
            int levelSize = queue.Count;

            // This will store the first valid node found on the current level.
            // "First" is important because BFS left-to-right order makes it the leftmost valid node on this level.
            TreeNode? firstValidOnThisLevel = null;

            for (int i = 0; i < levelSize; i++)
            {
                TreeNode current = queue.Dequeue();

                // Check whether this node's subtree fits the height budget.
                // If yes, and if this is the first valid node on this level,
                // remember it as the leftmost valid node for this depth.
                if (height[current] <= k && firstValidOnThisLevel == null)
                {
                    firstValidOnThisLevel = current;
                }

                // Enqueue children in left-then-right order.
                // This preserves left-to-right processing on the next level.
                if (current.left != null)
                {
                    queue.Enqueue(current.left);
                }

                if (current.right != null)
                {
                    queue.Enqueue(current.right);
                }
            }

            // If this level had at least one valid node,
            // it becomes the best answer seen so far because BFS is moving from shallow to deep.
            //
            // If a deeper level later also has a valid node, it will overwrite this answer.
            // Therefore, after BFS finishes, answer corresponds to the deepest valid level.
            // And because we stored the first valid node on that level, it is also the leftmost one.
            if (firstValidOnThisLevel != null)
            {
                answer = firstValidOnThisLevel.val;
            }
        }

        return answer;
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
// root = [7,4,9,2,6,null,12,1,3], k = 1
// Expected output: 2
//
// Quick verification:
// - Leaves 1,3,6,12 have height 0
// - Node 2 has children 1 and 3, so height 1
// - Node 6 height 0, node 12 height 0
// Valid nodes (height <= 1): 1,3,6,12,2
// Deepest valid nodes are at depth 2: 2,6,12
// Leftmost among them is 2
var root1 = BuildTree(new int?[] { 7, 4, 9, 2, 6, null, 12, 1, 3 });
int k1 = 1;
Console.WriteLine(solution.FindDeepestNodeWithinHeightBudget(root1, k1));

// Example 2:
// root = [5,3,8,1,4,7,10,null,2], k = 0
// Expected output: 2
//
// Quick verification:
// Only leaves are valid because height must be 0.
// Leaves are 2,4,7,10
// Deepest leaf is 2 at depth 3
var root2 = BuildTree(new int?[] { 5, 3, 8, 1, 4, 7, 10, null, 2 });
int k2 = 0;
Console.WriteLine(solution.FindDeepestNodeWithinHeightBudget(root2, k2));

// Additional demo:
// Single-node tree, k = 0
// Root is a leaf, so answer is the root value itself.
var root3 = BuildTree(new int?[] { 42 });
int k3 = 0;
Console.WriteLine(solution.FindDeepestNodeWithinHeightBudget(root3, k3));