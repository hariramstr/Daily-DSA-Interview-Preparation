/*
Title: Find the Largest Time-Synced Sensor Subtree

Problem Description:
You are given the root of a binary tree representing a hierarchy of sensor hubs. Each node stores an integer timestamp indicating the last time that hub successfully synchronized with the network. A subtree is considered time-synced if, for every node inside that subtree, all timestamps in its left subtree are strictly smaller than the node's timestamp, and all timestamps in its right subtree are strictly greater than the node's timestamp. In other words, the subtree must satisfy the binary search tree property.

Your task is to return the size of the largest time-synced subtree in the given tree. The size of a subtree is the number of nodes it contains. A single node is always considered a time-synced subtree.

This problem is useful in systems that need to detect the largest valid ordered region inside partially corrupted hierarchical data. Note that the full tree itself may or may not be time-synced, and valid subtrees can appear anywhere in the tree.

Constraints:
- The number of nodes in the tree is in the range [1, 10^5].
- Node values are in the range [-10^9, 10^9].
- The tree is binary and may be highly unbalanced.
- An O(n) solution is expected.

Example 1:
Input: root = [10,5,15,1,8,null,7]
Output: 3
Explanation: The subtree rooted at 5 with nodes [5,1,8] is a valid time-synced subtree of size 3. The whole tree is not valid because 7 is in the right subtree of 10 but is smaller than 10.

Example 2:
Input: root = [25,18,50,19,20,35,60]
Output: 3
Explanation: The left subtree is not valid because 19 is greater than 18 but appears in its left child position. The right subtree rooted at 50 with children 35 and 60 is a valid time-synced subtree of size 3, which is the largest valid subtree.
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
    // Time Complexity: O(n)
    // We visit each node exactly once. At each node, we do only constant-time work
    // using information returned from its left and right children.
    //
    // Space Complexity: O(h)
    // The extra space comes from the recursion stack, where h is the height of the tree.
    // In the worst case of a highly unbalanced tree, h can be n.
    public int LargestBSTSubtree(TreeNode? root)
    {
        // This variable stores the best answer found anywhere in the tree.
        // We update it whenever we discover a valid BST subtree larger than the current best.
        int largestSizeFound = 0;

        // We perform a post-order traversal:
        // 1. Solve left subtree
        // 2. Solve right subtree
        // 3. Use those results to determine whether the current subtree is a BST
        //
        // This order is necessary because whether the current node forms a valid BST
        // depends on complete information from both children.
        SubtreeInfo Dfs(TreeNode? node)
        {
            // Base case: an empty subtree is considered a valid BST.
            //
            // Why?
            // Because empty subtrees should not break BST validation.
            // Also, using extreme min/max values makes comparisons easy:
            // - For an empty subtree, its minimum is +infinity
            // - For an empty subtree, its maximum is -infinity
            //
            // This way:
            // left.MaxValue < node.val is automatically true if left is empty
            // node.val < right.MinValue is automatically true if right is empty
            if (node == null)
            {
                return new SubtreeInfo(
                    isBst: true,
                    size: 0,
                    minValue: long.MaxValue,
                    maxValue: long.MinValue
                );
            }

            // Step 1: Recursively gather information from the left subtree.
            //
            // We need:
            // - whether the left subtree itself is a BST
            // - how many nodes it contains
            // - its minimum value
            // - its maximum value
            //
            // This information is enough to decide whether the current node can be
            // the root of a larger BST that includes the left subtree.
            SubtreeInfo leftInfo = Dfs(node.left);

            // Step 2: Recursively gather the same information from the right subtree.
            //
            // Again, we need the BST validity and value range of the right subtree
            // so we can verify the BST rule at the current node.
            SubtreeInfo rightInfo = Dfs(node.right);

            // Step 3: Check whether the current subtree is a valid BST.
            //
            // For the subtree rooted at "node" to be a BST, ALL of the following must be true:
            // 1. The left subtree must already be a BST
            // 2. The right subtree must already be a BST
            // 3. Every value in the left subtree must be strictly smaller than node.val
            //    Since leftInfo.MaxValue is the largest value in the left subtree,
            //    we only need to check leftInfo.MaxValue < node.val
            // 4. Every value in the right subtree must be strictly greater than node.val
            //    Since rightInfo.MinValue is the smallest value in the right subtree,
            //    we only need to check node.val < rightInfo.MinValue
            bool currentIsBst =
                leftInfo.IsBst &&
                rightInfo.IsBst &&
                leftInfo.MaxValue < node.val &&
                node.val < rightInfo.MinValue;

            // If the current subtree is a BST, we can compute its full information.
            if (currentIsBst)
            {
                // The size of this BST is:
                // size(left BST) + size(right BST) + 1 for the current node
                int currentSize = leftInfo.Size + rightInfo.Size + 1;

                // Update the global best answer.
                // This is necessary because the largest BST might appear anywhere,
                // not necessarily at the root of the whole tree.
                if (currentSize > largestSizeFound)
                {
                    largestSizeFound = currentSize;
                }

                // Compute the minimum value in the current subtree.
                //
                // If the left subtree exists, its minimum may be the subtree minimum.
                // If the left subtree is empty, the current node's value is the minimum.
                long currentMin = Math.Min(leftInfo.MinValue, node.val);

                // Compute the maximum value in the current subtree.
                //
                // If the right subtree exists, its maximum may be the subtree maximum.
                // If the right subtree is empty, the current node's value is the maximum.
                long currentMax = Math.Max(rightInfo.MaxValue, node.val);

                // Return a complete summary for this valid BST subtree.
                return new SubtreeInfo(
                    isBst: true,
                    size: currentSize,
                    minValue: currentMin,
                    maxValue: currentMax
                );
            }

            // If we reach here, the current subtree is NOT a BST.
            //
            // Important idea:
            // Even though this subtree is invalid as a whole, there may still be valid BSTs
            // inside its left or right children, and those have already been considered
            // when we updated largestSizeFound during recursion.
            //
            // For an invalid subtree, the exact size/min/max are not useful for building
            // a parent BST, because a parent cannot include an invalid child subtree
            // and still remain a BST.
            //
            // So we return:
            // - IsBst = false
            // - Size can be any value not used by parents for BST construction
            // - Min/Max placeholders that won't matter because IsBst is false
            return new SubtreeInfo(
                isBst: false,
                size: 0,
                minValue: 0,
                maxValue: 0
            );
        }

        // Start the post-order traversal from the root.
        Dfs(root);

        // After traversal finishes, largestSizeFound contains the size of the
        // largest valid BST subtree anywhere in the tree.
        return largestSizeFound;
    }

    private readonly record struct SubtreeInfo(bool IsBst, int Size, long MinValue, long MaxValue);
}

static TreeNode? BuildTree(params int?[] values)
{
    if (values.Length == 0 || values[0] == null)
    {
        return null;
    }

    TreeNode root = new TreeNode(values[0]!.Value);
    Queue<TreeNode> queue = new Queue<TreeNode>();
    queue.Enqueue(root);

    int index = 1;

    while (queue.Count > 0 && index < values.Length)
    {
        TreeNode current = queue.Dequeue();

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
// Tree: [10,5,15,1,8,null,7]
// Largest BST subtree is rooted at 5 => nodes [5,1,8], size = 3
TreeNode? root1 = BuildTree(10, 5, 15, 1, 8, null, 7);
int result1 = solution.LargestBSTSubtree(root1);
Console.WriteLine(result1); // Expected: 3

// Example 2:
// Tree: [25,18,50,19,20,35,60]
// Left subtree rooted at 18 is not a BST because 19 is on the left of 18 but greater than 18
// Right subtree rooted at 50 with children 35 and 60 is a BST of size 3
TreeNode? root2 = BuildTree(25, 18, 50, 19, 20, 35, 60);
int result2 = solution.LargestBSTSubtree(root2);
Console.WriteLine(result2); // Expected: 3

// Additional quick sanity check:
// Single node tree is always a BST of size 1
TreeNode? root3 = BuildTree(42);
int result3 = solution.LargestBSTSubtree(root3);
Console.WriteLine(result3); // Expected: 1