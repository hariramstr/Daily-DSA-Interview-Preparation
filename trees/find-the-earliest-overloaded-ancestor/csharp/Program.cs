/*
Title: Find the Earliest Overloaded Ancestor

Problem Description:
You are given the root of a binary tree representing a hierarchy of processing units in a distributed system.
Each node stores an integer load value.

For any node, define its path sum as the sum of load values from the root down to that node, inclusive.

A node is called overloaded if its path sum is strictly greater than a given threshold `limit`.

Your task is to return the value of the shallowest overloaded node in the tree.
If multiple overloaded nodes exist at the same minimum depth, return the leftmost one according to normal binary tree order.
If no node is overloaded, return `-1`.

This problem tests:
- Tree traversal
- Level-order processing (BFS)
- Carrying cumulative state while traversing
- Respecting both minimum depth and left-to-right order

Key idea:
A breadth-first search (level-order traversal) naturally visits nodes depth by depth.
That means the first overloaded node we encounter is guaranteed to be:
1. At the smallest possible depth
2. The leftmost among overloaded nodes at that depth, if we enqueue left child before right child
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
    - We may visit every node once in the worst case.

    Space Complexity: O(n)
    - The queue can hold up to an entire level of the tree.
    - In the worst case, that can be O(n).
    */
    public int FindEarliestOverloadedAncestor(TreeNode? root, long limit)
    {
        // If the tree is somehow empty, there cannot be any overloaded node.
        // The problem says there is at least 1 node, but handling this case
        // makes the method safer and more complete.
        if (root == null)
        {
            return -1;
        }

        // We use a queue for Breadth-First Search (BFS).
        //
        // Why BFS?
        // Because BFS processes the tree level by level:
        // - first depth 0
        // - then depth 1
        // - then depth 2
        // and so on
        //
        // This is exactly what we need when the problem asks for the
        // "shallowest" overloaded node.
        //
        // Also, if we always enqueue the left child before the right child,
        // then within the same depth, nodes are processed from left to right.
        // That matches the "leftmost" requirement.
        //
        // Each queue entry stores:
        // - the current node
        // - the path sum from the root to this node
        //
        // We use long for the path sum because sums can grow beyond int range
        // when many node values are added together.
        var queue = new Queue<(TreeNode node, long pathSum)>();

        // The root's path sum is simply its own value,
        // because the path from root to root contains only the root.
        queue.Enqueue((root, root.val));

        // Process nodes in BFS order.
        while (queue.Count > 0)
        {
            // Remove the next node from the front of the queue.
            // Because this is BFS, this node is the next node in level-order.
            var (currentNode, currentPathSum) = queue.Dequeue();

            // Check whether the current node is overloaded.
            //
            // A node is overloaded if its path sum is STRICTLY greater than limit.
            // If this condition is true, we can immediately return currentNode.val.
            //
            // Why is it safe to return immediately?
            // Because BFS guarantees:
            // - this is the first overloaded node encountered by increasing depth
            // - and among nodes at the same depth, it is the leftmost one
            if (currentPathSum > limit)
            {
                return currentNode.val;
            }

            // If the current node has a left child, compute that child's path sum
            // and enqueue it.
            //
            // The child's path sum is:
            // current path sum + child value
            //
            // We enqueue left before right so that nodes at the same depth
            // are processed in normal left-to-right tree order.
            if (currentNode.left != null)
            {
                long leftPathSum = currentPathSum + currentNode.left.val;
                queue.Enqueue((currentNode.left, leftPathSum));
            }

            // Do the same for the right child.
            if (currentNode.right != null)
            {
                long rightPathSum = currentPathSum + currentNode.right.val;
                queue.Enqueue((currentNode.right, rightPathSum));
            }
        }

        // If we finish the BFS without finding any overloaded node,
        // then no node in the tree has path sum > limit.
        return -1;
    }
}

// Demo code

var solution = new Solution();

// Example 1:
// Tree: [5,3,8,2,4,null,10]
// Structure:
//         5
//       /   \
//      3     8
//     / \     \
//    2   4     10
//
// Path sums:
// 5 -> 5
// 3 -> 5 + 3 = 8
// 8 -> 5 + 8 = 13   overloaded (> 10)
// 2 -> 5 + 3 + 2 = 10
// 4 -> 5 + 3 + 4 = 12
// 10 -> 5 + 8 + 10 = 23
//
// Shallowest overloaded node is 8.
var root1 = new TreeNode(5,
    new TreeNode(3,
        new TreeNode(2),
        new TreeNode(4)),
    new TreeNode(8,
        null,
        new TreeNode(10)));

long limit1 = 10;
int result1 = solution.FindEarliestOverloadedAncestor(root1, limit1);
Console.WriteLine(result1); // Expected: 8

// Example 2:
// Tree: [1,2,3,4,null,-2,5]
// Structure:
//         1
//       /   \
//      2     3
//     /     / \
//    4    -2   5
//
// Path sums:
// 1 -> 1
// 2 -> 1 + 2 = 3
// 3 -> 1 + 3 = 4
// 4 -> 1 + 2 + 4 = 7   overloaded (> 6)
// -2 -> 1 + 3 + (-2) = 2
// 5 -> 1 + 3 + 5 = 9   overloaded
//
// Node 4 is overloaded at depth 2.
// Node 5 is also overloaded at depth 2, but 4 is leftmost.
var root2 = new TreeNode(1,
    new TreeNode(2,
        new TreeNode(4),
        null),
    new TreeNode(3,
        new TreeNode(-2),
        new TreeNode(5)));

long limit2 = 6;
int result2 = solution.FindEarliestOverloadedAncestor(root2, limit2);
Console.WriteLine(result2); // Expected: 4

// Additional demo: no overloaded node
var root3 = new TreeNode(2,
    new TreeNode(1),
    new TreeNode(3));

long limit3 = 10;
int result3 = solution.FindEarliestOverloadedAncestor(root3, limit3);
Console.WriteLine(result3); // Expected: -1