/*
Problem Title: Mirror Checkpoints in a Binary Tree

Problem Description:
You are given the root of a binary tree representing checkpoints in a facility.
A checkpoint is called a mirror checkpoint if it has both a left child and a right child,
and the values stored in those two children are equal.

Your task is to return the number of mirror checkpoints in the tree.

Important clarification:
- Only the immediate left child and immediate right child of the SAME node are compared.
- We do NOT compare entire subtrees.
- We do NOT compare nodes across different parts of the tree.
- If a node has only one child or no children, it cannot be a mirror checkpoint.

Constraints:
- The number of nodes in the tree is in the range [0, 1000].
- Node values are integers in the range [-1000, 1000].
- The tree may be empty.

Examples:
1) root = [5,3,3,1,2,2,1]
   The root has children 3 and 3, so it counts.
   The left child has children 1 and 2, so it does not count.
   The right child has children 2 and 1, so it does not count.
   Total = 1

2) root = [4,7,7,6,6,null,6]
   The root has children 7 and 7, so it counts.
   The left child has children 6 and 6, so it counts.
   The right child has only one child, so it does not count.
   Total = 2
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
      checking whether both children exist and whether their values are equal.

    Space Complexity: O(h)
    - This recursive solution uses call stack space proportional to the height of the tree.
    - In the worst case of a skewed tree, h can be n.
    - In a balanced tree, h is about log n.
    */
    public int CountMirrorCheckpoints(TreeNode? root)
    {
        // We use a helper method so that the public method stays simple and easy to read.
        // The helper will recursively walk through the tree and return the total count.
        return Dfs(root);
    }

    private int Dfs(TreeNode? node)
    {
        // Step 1: Handle the base case.
        // If the current node is null, there is no checkpoint here to inspect.
        // Returning 0 is necessary because a null node contributes nothing to the count.
        if (node == null)
        {
            return 0;
        }

        // Step 2: Start with a local count of 0 for the current node.
        // We will increase this count to 1 if the current node itself is a mirror checkpoint.
        int currentNodeContribution = 0;

        // Step 3: Check whether the current node has BOTH children.
        // This is necessary because the problem says a node can only be a mirror checkpoint
        // if it has both a left child and a right child.
        if (node.left != null && node.right != null)
        {
            // Step 4: Compare the values of the immediate left and right children.
            // This is the exact condition from the problem statement.
            // We compare only these two child values, not deeper descendants.
            if (node.left.val == node.right.val)
            {
                // Step 5: If the two child values are equal, then the current node qualifies.
                // So we count this node as 1 mirror checkpoint.
                currentNodeContribution = 1;
            }
        }

        // Step 6: Recursively count mirror checkpoints in the left subtree.
        // This is necessary because mirror checkpoints can appear anywhere in the tree,
        // not just at the root.
        int leftCount = Dfs(node.left);

        // Step 7: Recursively count mirror checkpoints in the right subtree.
        // Again, we must inspect every node exactly once to ensure correctness.
        int rightCount = Dfs(node.right);

        // Step 8: Combine the results.
        // The total number of mirror checkpoints in the subtree rooted at "node" is:
        // - 1 or 0 from the current node itself
        // - plus however many are found in the left subtree
        // - plus however many are found in the right subtree
        return currentNodeContribution + leftCount + rightCount;
    }
}

static TreeNode? BuildTree(int?[] values)
{
    // This helper builds a binary tree from a level-order array representation.
    // Example:
    // [5,3,3,1,2,2,1]
    //
    // Index relationships in level-order array:
    // For a node at index i:
    // left child  -> 2*i + 1
    // right child -> 2*i + 2
    //
    // However, because null values may appear, a queue-based construction is easier
    // and more beginner-friendly for general level-order input.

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

// Demo code

Solution solution = new Solution();

// Example 1 from the prompt:
// root = [5,3,3,1,2,2,1]
// Root counts because 3 == 3
// Left child does not count because 1 != 2
// Right child does not count because 2 != 1
// Expected correct total: 1
TreeNode? example1 = BuildTree(new int?[] { 5, 3, 3, 1, 2, 2, 1 });
int result1 = solution.CountMirrorCheckpoints(example1);
Console.WriteLine($"Example 1 Result: {result1}");

// Example 2 from the prompt:
// root = [4,7,7,6,6,null,6]
// Root counts because 7 == 7
// Left child counts because 6 == 6
// Right child does not count because it has only one child
// Expected correct total: 2
TreeNode? example2 = BuildTree(new int?[] { 4, 7, 7, 6, 6, null, 6 });
int result2 = solution.CountMirrorCheckpoints(example2);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional demo: empty tree
TreeNode? example3 = BuildTree(Array.Empty<int?>());
int result3 = solution.CountMirrorCheckpoints(example3);
Console.WriteLine($"Empty Tree Result: {result3}");

// Additional demo: single node tree
TreeNode? example4 = BuildTree(new int?[] { 10 });
int result4 = solution.CountMirrorCheckpoints(example4);
Console.WriteLine($"Single Node Result: {result4}");

// Additional demo: a tree where multiple nodes count
//        8
//      /   \
//     4     4   -> root counts
//    / \   / \
//   9   9 1   1 -> left child counts, right child counts
TreeNode? example5 = BuildTree(new int?[] { 8, 4, 4, 9, 9, 1, 1 });
int result5 = solution.CountMirrorCheckpoints(example5);
Console.WriteLine($"Additional Example Result: {result5}");