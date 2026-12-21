/*
Title: Find the Longest Consecutive Badge Path in a Binary Tree
Difficulty: Medium
Topic: Trees

Problem Description:
You are given the root of a binary tree representing badge checkpoints in a secure building.
Each node stores an integer badge number. A valid patrol chain is any downward path that
starts at some node and moves only to its children, where each next badge number is exactly
1 greater than the previous badge number.

Your task is to return the length of the longest valid patrol chain in the tree.

A path does not need to start at the root, and it does not need to end at a leaf.
The path must always move from parent to child, and you may not change direction or skip nodes.
The length of a path is the number of nodes in that path.

Example 1:
Input: root = [5,6,4,7,null,null,5]
Output: 3
Explanation: The longest consecutive downward path is 5 -> 6 -> 7, so the answer is 3.

Example 2:
Input: root = [10,11,9,12,10,null,null,13]
Output: 4
Explanation: The longest valid chain is 10 -> 11 -> 12 -> 13.
The node with value 10 under 11 breaks that branch, so it is not part of the longest chain.

Constraints:
- The number of nodes in the tree is in the range [0, 100000].
- Node values are in the range [-1000000000, 1000000000].
- The tree is a binary tree.
- You should aim for an O(n) solution, where n is the number of nodes.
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
    - At each node, we do only constant extra work.

    Space Complexity: O(h)
    - h is the height of the tree due to recursion stack.
    - In the worst case of a completely skewed tree, h can be n.
    - In a balanced tree, h is about log n.

    Beginner-friendly idea:
    We perform a depth-first search (DFS).
    For every node, we ask:
    "What is the longest consecutive increasing path that STARTS at this node and goes downward?"

    Why this works:
    - A valid path must move from parent to child.
    - So if we know the best path starting from each child,
      we can decide whether that child can extend the current node's path.
    - If child.val == node.val + 1, then the child continues the chain.
    - Otherwise, that branch cannot continue the chain from this node.

    We also keep a global answer:
    - Even though DFS returns the best path starting at the current node,
      the overall longest path could start anywhere in the tree.
    - So at every node, we update the global maximum.
    */
    public int LongestConsecutive(TreeNode? root)
    {
        // If the tree is empty, there are no nodes and therefore no valid path.
        // The problem defines path length as number of nodes, so empty tree => 0.
        if (root == null)
        {
            return 0;
        }

        // This variable stores the best answer seen anywhere in the tree.
        // We initialize it to 0, and DFS will update it as it explores nodes.
        int best = 0;

        // Start DFS from the root.
        // The helper returns the longest consecutive path starting at the current node.
        Dfs(root, ref best);

        // After DFS finishes, "best" contains the longest valid chain in the entire tree.
        return best;
    }

    private int Dfs(TreeNode? node, ref int best)
    {
        // Base case:
        // If there is no node, there is no path starting here.
        // Return 0 so parent logic can handle missing children cleanly.
        if (node == null)
        {
            return 0;
        }

        // Recursively compute the longest consecutive path that starts at the left child.
        // We do this first because the current node may be able to extend that child path.
        int leftLength = Dfs(node.left, ref best);

        // Recursively compute the same information for the right child.
        int rightLength = Dfs(node.right, ref best);

        // At minimum, the path starting at the current node has length 1:
        // the node by itself.
        // This is important because every single node is a valid path of length 1.
        int currentBestStartingHere = 1;

        // Check whether the left child can continue a consecutive chain.
        // The rule is strict: child value must be exactly parent value + 1.
        if (node.left != null && node.left.val == node.val + 1)
        {
            // If the left child continues the chain,
            // then a path starting at the current node can be:
            // 1 (for current node) + best path starting at left child.
            currentBestStartingHere = Math.Max(currentBestStartingHere, 1 + leftLength);
        }

        // Check whether the right child can continue a consecutive chain.
        // Same exact rule as above.
        if (node.right != null && node.right.val == node.val + 1)
        {
            // If the right child continues the chain,
            // compare it against the current best path starting here.
            currentBestStartingHere = Math.Max(currentBestStartingHere, 1 + rightLength);
        }

        // Now that we know the best consecutive path that starts at this node,
        // compare it with the global answer.
        //
        // Why this is necessary:
        // The longest path in the whole tree may start at this node,
        // or at some node in the left subtree, or at some node in the right subtree.
        // Since DFS visits every node, updating the global maximum here guarantees
        // we do not miss the overall best path.
        best = Math.Max(best, currentBestStartingHere);

        // Return the best path length that starts at this node.
        // The parent will use this result to decide whether this node can extend its own chain.
        return currentBestStartingHere;
    }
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

// Demo code:
// We create the sample trees from the problem statement,
// call the solution, and print the results.

// Example 1:
// Input: [5,6,4,7,null,null,5]
// Tree shape:
//         5
//       /   \
//      6     4
//     /       \
//    7         5
//
// Longest consecutive downward path:
// 5 -> 6 -> 7
// Length = 3
TreeNode? root1 = BuildTree(5, 6, 4, 7, null, null, 5);
Solution solution = new Solution();
int result1 = solution.LongestConsecutive(root1);
Console.WriteLine($"Example 1 Result: {result1}");

// Example 2:
// Input: [10,11,9,12,10,null,null,13]
// Tree shape:
//          10
//        /    \
//      11      9
//     /  \
//   12   10
//  /
// 13
//
// Longest consecutive downward path:
// 10 -> 11 -> 12 -> 13
// Length = 4
TreeNode? root2 = BuildTree(10, 11, 9, 12, 10, null, null, 13);
int result2 = solution.LongestConsecutive(root2);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional small demo: empty tree
TreeNode? root3 = BuildTree();
int result3 = solution.LongestConsecutive(root3);
Console.WriteLine($"Empty Tree Result: {result3}");

// Additional small demo: single node
TreeNode? root4 = BuildTree(42);
int result4 = solution.LongestConsecutive(root4);
Console.WriteLine($"Single Node Result: {result4}");