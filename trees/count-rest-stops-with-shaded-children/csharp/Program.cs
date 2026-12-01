/*
Title: Count Rest Stops With Shaded Children
Difficulty: Easy
Topic: Trees

Problem Description:
You are given the root of a binary tree representing rest stops in a park. Each node stores an integer value 0 or 1, where 1 means the stop is shaded and 0 means it is not shaded.

A rest stop is considered "comfortable" if it has both a left child and a right child, and both of those children are shaded (1). The value of the current node itself does not matter. Your task is to return the number of comfortable rest stops in the tree.

This is a simple tree traversal problem. You may solve it using either depth-first search (recursive or iterative) or breadth-first search. Be careful not to count nodes that are missing one child, even if the existing child is shaded.

Constraints:
- The number of nodes in the tree is in the range [0, 1000].
- Each node value is either 0 or 1.
- The tree is a binary tree and is not necessarily complete or balanced.

Example 1:
Input: root = [0,1,1,1,0,1,1]
Output: 2
Explanation:
- The root has two shaded children, so it is comfortable.
- The right child of the root also has two shaded children, so it is comfortable.
- The left child of the root is not comfortable because its right child is 0.

Example 2:
Input: root = [1,1,null,1,1]
Output: 1
Explanation:
- Only the node with value 1 at the second position has both left and right children, and both of those children are shaded.
- The root is not counted because it does not have a right child.

Goal:
Return the total number of comfortable rest stops.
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
    - We visit each node exactly one time during the tree traversal.
    - n is the total number of nodes in the tree.

    Space Complexity: O(h)
    - h is the height of the tree due to the recursion call stack.
    - In the worst case of a completely skewed tree, h can be n.
    - In a balanced tree, h is about log n.
    */
    public int CountComfortableRestStops(TreeNode? root)
    {
        // We use a recursive depth-first traversal.
        // Why DFS?
        // - Every node must be checked once.
        // - Recursion is a natural fit for tree problems because each node
        //   has the same structure: a value, a left child, and a right child.
        // - The code stays short, readable, and beginner-friendly.
        return Dfs(root);
    }

    private int Dfs(TreeNode? node)
    {
        // Step 1: Handle the base case.
        // If the current node is null, there is no rest stop here,
        // so it cannot possibly be comfortable.
        // We return 0 because this subtree contributes nothing to the answer.
        if (node == null)
        {
            return 0;
        }

        // Step 2: Start by assuming the current node is NOT comfortable.
        // We will change this to 1 only if the node satisfies all required conditions.
        int currentCount = 0;

        // Step 3: Check whether the current node has BOTH children.
        // This is necessary because the problem explicitly says a node must have
        // both a left child and a right child to be counted.
        // A node with only one child must never be counted, even if that child is shaded.
        if (node.left != null && node.right != null)
        {
            // Step 4: Now that we know both children exist, check their values.
            // The current node is comfortable only when:
            // - left child value is 1
            // - right child value is 1
            // The value of the current node itself does NOT matter.
            if (node.left.val == 1 && node.right.val == 1)
            {
                // Step 5: If both children are shaded, count this node as 1.
                currentCount = 1;
            }
        }

        // Step 6: Recursively process the left subtree.
        // This finds all comfortable nodes that appear anywhere below the left child.
        int leftCount = Dfs(node.left);

        // Step 7: Recursively process the right subtree.
        // This finds all comfortable nodes that appear anywhere below the right child.
        int rightCount = Dfs(node.right);

        // Step 8: Combine the results.
        // The total number of comfortable nodes in this subtree is:
        // - 1 or 0 for the current node
        // - plus all comfortable nodes in the left subtree
        // - plus all comfortable nodes in the right subtree
        return currentCount + leftCount + rightCount;
    }
}

// Demo code

// Example 1:
// Input: [0,1,1,1,0,1,1]
//
// Tree shape:
//         0
//       /   \
//      1     1
//     / \   / \
//    1   0 1   1
//
// Comfortable nodes:
// - Root (0): left child = 1, right child = 1 => counted
// - Left child (1): children are 1 and 0 => not counted
// - Right child (1): children are 1 and 1 => counted
// Total = 2
var example1 = new TreeNode(
    0,
    new TreeNode(
        1,
        new TreeNode(1),
        new TreeNode(0)
    ),
    new TreeNode(
        1,
        new TreeNode(1),
        new TreeNode(1)
    )
);

// Example 2:
// Input: [1,1,null,1,1]
//
// Tree shape:
//       1
//      /
//     1
//    / \
//   1   1
//
// Comfortable nodes:
// - Root (1): missing right child => not counted
// - Left child (1): has both children and both are 1 => counted
// Total = 1
var example2 = new TreeNode(
    1,
    new TreeNode(
        1,
        new TreeNode(1),
        new TreeNode(1)
    ),
    null
);

var solution = new Solution();

int result1 = solution.CountComfortableRestStops(example1);
int result2 = solution.CountComfortableRestStops(example2);

Console.WriteLine("Example 1 Output: " + result1);
Console.WriteLine("Expected: 2");
Console.WriteLine();

Console.WriteLine("Example 2 Output: " + result2);
Console.WriteLine("Expected: 1");
Console.WriteLine();

// Additional small sanity check:
// Empty tree should return 0 because there are no nodes to count.
TreeNode? emptyTree = null;
int result3 = solution.CountComfortableRestStops(emptyTree);
Console.WriteLine("Empty Tree Output: " + result3);
Console.WriteLine("Expected: 0");