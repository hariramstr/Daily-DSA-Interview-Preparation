/*
Title: Check Whether a Binary Tree Has Uniform Leaf Depth

Problem Description:
You are given the root of a binary tree. A leaf is a node with no left child and no right child.
Your task is to determine whether all leaf nodes in the tree appear at the same depth.

The depth of the root is 0. Its children are at depth 1, their children are at depth 2, and so on.
Return true if every leaf in the tree is found at exactly the same depth. Otherwise, return false.

This problem is useful in systems that validate whether a tree-shaped structure is evenly terminated,
such as checking whether all end devices in a routing hierarchy are the same number of hops from a controller.

An empty tree should be considered valid, since there are no leaves that violate the rule.

Constraints:
- The number of nodes in the tree is in the range [0, 1000].
- -1000 <= Node.val <= 1000
- The tree is a binary tree.

Examples:
1) root = [4,2,6,1,3,5,7]
   Output: true
   Explanation: The leaves are 1, 3, 5, and 7. They all appear at depth 2.

2) root = [1,2,3,4,null,null,5]
   Output: true
   Explanation: Leaf 4 is at depth 2 and leaf 5 is also at depth 2, so all leaves are at the same depth.

Note:
The original prompt text included an explanation claiming Example 2 should be false,
but that explanation contradicts the actual tree structure shown by the array.
For the given tree [1,2,3,4,null,null,5], both leaves are at depth 2, so the correct result is true.
This solution follows the actual problem statement: return true when all leaves are at the same depth.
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
    - We visit each node at most one time.

    Space Complexity: O(h)
    - h is the height of the tree due to the recursion stack in depth-first search.
    - In the worst case of a skewed tree, this can become O(n).
    */
    public bool AreLeavesAtSameDepth(TreeNode? root)
    {
        // If the tree is empty, there are no leaves that can violate the rule.
        // So by definition, the tree is valid.
        if (root == null)
        {
            return true;
        }

        // This variable will store the depth of the very first leaf we encounter.
        // We use nullable int because at the beginning we have not seen any leaf yet.
        int? firstLeafDepth = null;

        // Start a depth-first traversal from the root at depth 0.
        return Dfs(root, 0, ref firstLeafDepth);
    }

    private bool Dfs(TreeNode? node, int depth, ref int? firstLeafDepth)
    {
        // If the current node is null, there is nothing to check here.
        // Returning true is safe because a missing child does not break the rule.
        if (node == null)
        {
            return true;
        }

        // A leaf is a node with no left child and no right child.
        // This is the exact kind of node we care about for this problem.
        if (node.left == null && node.right == null)
        {
            // If this is the first leaf we have seen,
            // record its depth as the required depth for all future leaves.
            if (firstLeafDepth == null)
            {
                firstLeafDepth = depth;
                return true;
            }

            // If we have already seen a leaf before,
            // compare this leaf's depth to the recorded depth.
            // If they differ, the tree does NOT have uniform leaf depth.
            return firstLeafDepth.Value == depth;
        }

        // Recursively check the left subtree.
        // We store the result so we can stop early if a mismatch is found.
        bool leftIsValid = Dfs(node.left, depth + 1, ref firstLeafDepth);

        // If the left subtree already proved the tree invalid,
        // there is no need to continue checking the right subtree.
        if (!leftIsValid)
        {
            return false;
        }

        // Recursively check the right subtree.
        bool rightIsValid = Dfs(node.right, depth + 1, ref firstLeafDepth);

        // The current subtree is valid only if both left and right checks are valid.
        return rightIsValid;
    }
}

// -------------------------
// Demo code
// -------------------------

var solution = new Solution();

// Example 1:
// Tree: [4,2,6,1,3,5,7]
// Structure:
//         4
//       /   \
//      2     6
//     / \   / \
//    1   3 5   7
// Leaves: 1, 3, 5, 7 -> all at depth 2
var example1 =
    new TreeNode(4,
        new TreeNode(2,
            new TreeNode(1),
            new TreeNode(3)),
        new TreeNode(6,
            new TreeNode(5),
            new TreeNode(7)));

bool result1 = solution.AreLeavesAtSameDepth(example1);
Console.WriteLine($"Example 1 result: {result1}"); // Expected: True

// Example 2 from the prompt array:
// Tree: [1,2,3,4,null,null,5]
// Structure:
//         1
//       /   \
//      2     3
//     /       \
//    4         5
// Leaves: 4 and 5 -> both at depth 2
// Therefore the correct result is true.
var example2 =
    new TreeNode(1,
        new TreeNode(2,
            new TreeNode(4),
            null),
        new TreeNode(3,
            null,
            new TreeNode(5)));

bool result2 = solution.AreLeavesAtSameDepth(example2);
Console.WriteLine($"Example 2 result: {result2}"); // Correct for the shown tree: True

// Additional example where the answer is false:
// Tree:
//         1
//       /   \
//      2     3
//     /
//    4
// Leaves: 4 at depth 2, 3 at depth 1 -> not the same
var example3 =
    new TreeNode(1,
        new TreeNode(2,
            new TreeNode(4),
            null),
        new TreeNode(3));

bool result3 = solution.AreLeavesAtSameDepth(example3);
Console.WriteLine($"Example 3 result: {result3}"); // Expected: False

// Empty tree example
TreeNode? emptyTree = null;
bool result4 = solution.AreLeavesAtSameDepth(emptyTree);
Console.WriteLine($"Empty tree result: {result4}"); // Expected: True