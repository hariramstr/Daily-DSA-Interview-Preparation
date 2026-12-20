/*
Title: Find the Smallest Root Subtree Covering Flagged Devices

Problem Description:
You are given the root of a binary tree representing a network of devices. Each node has a unique integer id, and some devices are marked as flagged because they require an urgent firmware update. Your task is to return the id of the highest device that is still the smallest subtree root containing all flagged devices.

In other words, among all nodes whose subtree contains every flagged node in the tree, find the deepest such node. That node is the root of the smallest connected subtree that covers all flagged devices. If exactly one device is flagged, return that device's id. If no devices are flagged, return -1.

A subtree of a node consists of the node itself and all of its descendants. The tree is not necessarily balanced.

You must design an algorithm that works efficiently for large trees.

Constraints:
- The number of nodes in the tree is in the range [1, 10^5].
- Node ids are unique integers in the range [1, 10^9].
- Each node has at most two children.
- The number of flagged devices is between 0 and n.
- The input guarantees that every flagged id appears in the tree.

Example 1:
Input:
root = [10,5,15,2,7,null,20]
flagged = [2,7]
Output:
5

Example 2:
Input:
root = [8,3,12,1,6,10,14,null,null,4,7]
flagged = [4,7,10]
Output:
8
*/

using System;
using System.Collections.Generic;

public class TreeNode
{
    public int id;
    public TreeNode? left;
    public TreeNode? right;

    public TreeNode(int id = 0, TreeNode? left = null, TreeNode? right = null)
    {
        this.id = id;
        this.left = left;
        this.right = right;
    }
}

public class Solution
{
    /*
    Time Complexity: O(n)
    - We visit each node exactly once during the postorder traversal.

    Space Complexity: O(n)
    - We store the flagged ids in a HashSet for O(1) average lookup.
    - The explicit traversal stack and bookkeeping dictionary can together use O(n) space.
    - This iterative approach avoids deep recursion stack overflow on very tall trees.
    */
    public int SmallestSubtreeRootCoveringFlagged(TreeNode? root, IList<int> flagged)
    {
        // Step 1:
        // If there are no flagged devices at all, then there is no subtree that needs to cover anything.
        // The problem explicitly asks us to return -1 in this case.
        if (flagged == null || flagged.Count == 0)
        {
            return -1;
        }

        // Step 2:
        // Put all flagged ids into a HashSet.
        //
        // Why use a HashSet?
        // - We need to repeatedly ask: "Is this node flagged?"
        // - HashSet gives average O(1) lookup time.
        // - This is much faster than scanning a list every time, especially for large trees.
        var flaggedSet = new HashSet<int>(flagged);

        // Step 3:
        // We will perform an iterative postorder traversal.
        //
        // Why postorder?
        // - For each node, we need to know how many flagged nodes exist in its left subtree,
        //   how many exist in its right subtree, and whether the current node itself is flagged.
        // - That means children must be processed before the parent.
        //
        // Why iterative instead of recursive?
        // - The tree can contain up to 100,000 nodes.
        // - A recursive DFS on a very skewed tree could cause stack overflow.
        // - An explicit stack is safer for large inputs.
        //
        // The stack stores:
        // - node: the current tree node
        // - visited: false means "first time we see this node"
        //            true means "children are already handled, now compute this node's result"
        var stack = new Stack<(TreeNode node, bool visited)>();

        // Step 4:
        // For each node, we will compute:
        // countMap[node] = number of flagged nodes inside that node's subtree
        //
        // This lets the parent combine results from left and right children.
        var countMap = new Dictionary<TreeNode, int>();

        // Step 5:
        // This variable will store the answer node once we find the deepest node
        // whose subtree contains all flagged nodes.
        //
        // Important idea:
        // During postorder traversal, deeper nodes are processed before their ancestors.
        // So the FIRST node we encounter whose subtree count equals total flagged count
        // is exactly the deepest such node, which is the required answer.
        TreeNode? answer = null;

        // Total number of flagged nodes we must cover.
        int totalFlagged = flaggedSet.Count;

        // Start traversal if root exists.
        if (root != null)
        {
            stack.Push((root, false));
        }

        // Step 6:
        // Standard iterative postorder traversal.
        while (stack.Count > 0)
        {
            var (node, visited) = stack.Pop();

            if (!visited)
            {
                // First time seeing this node.
                //
                // We push it back as visited=true so that after its children are processed,
                // we can compute the subtree flagged count for this node.
                stack.Push((node, true));

                // Push right child and left child for later processing.
                // Order does not matter for correctness here because we only care that
                // both children are processed before the parent.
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
                // Second time seeing this node.
                //
                // At this moment, both children (if any) have already been processed,
                // so their subtree flagged counts are available in countMap.

                // Get flagged count from left subtree.
                // If there is no left child, the count is 0.
                int leftCount = 0;
                if (node.left != null)
                {
                    leftCount = countMap[node.left];
                }

                // Get flagged count from right subtree.
                // If there is no right child, the count is 0.
                int rightCount = 0;
                if (node.right != null)
                {
                    rightCount = countMap[node.right];
                }

                // Check whether the current node itself is flagged.
                // If yes, contribute 1 to this subtree's total flagged count.
                int selfCount = flaggedSet.Contains(node.id) ? 1 : 0;

                // Total flagged nodes inside this node's subtree:
                // left subtree + right subtree + current node if flagged.
                int subtreeFlaggedCount = leftCount + rightCount + selfCount;

                // Store the computed result so the parent can use it later.
                countMap[node] = subtreeFlaggedCount;

                // If this subtree contains ALL flagged nodes in the entire tree,
                // then this node is a candidate answer.
                //
                // Because we are in postorder:
                // - deeper nodes are processed first
                // - therefore the first such node we find is the deepest one
                //   whose subtree still contains every flagged node
                //
                // That is exactly the "smallest subtree root containing all flagged devices".
                if (answer == null && subtreeFlaggedCount == totalFlagged)
                {
                    answer = node;
                }
            }
        }

        // Step 7:
        // The problem guarantees every flagged id appears in the tree,
        // so if flagged is non-empty and root is valid, answer should be found.
        // Still, returning -1 is a safe fallback.
        return answer?.id ?? -1;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

// Example 1:
// root = [10,5,15,2,7,null,20]
// flagged = [2,7]
// Expected output: 5
var root1 = new TreeNode(10);
root1.left = new TreeNode(5);
root1.right = new TreeNode(15);
root1.left.left = new TreeNode(2);
root1.left.right = new TreeNode(7);
root1.right.right = new TreeNode(20);

var flagged1 = new List<int> { 2, 7 };

var solution = new Solution();
int result1 = solution.SmallestSubtreeRootCoveringFlagged(root1, flagged1);
Console.WriteLine(result1);

// Example 2:
// root = [8,3,12,1,6,10,14,null,null,4,7]
// flagged = [4,7,10]
// Expected output: 8
var root2 = new TreeNode(8);
root2.left = new TreeNode(3);
root2.right = new TreeNode(12);
root2.left.left = new TreeNode(1);
root2.left.right = new TreeNode(6);
root2.right.left = new TreeNode(10);
root2.right.right = new TreeNode(14);
root2.left.right.left = new TreeNode(4);
root2.left.right.right = new TreeNode(7);

var flagged2 = new List<int> { 4, 7, 10 };

int result2 = solution.SmallestSubtreeRootCoveringFlagged(root2, flagged2);
Console.WriteLine(result2);

// Additional demo: exactly one flagged device
// Expected output: 20
var flagged3 = new List<int> { 20 };
int result3 = solution.SmallestSubtreeRootCoveringFlagged(root1, flagged3);
Console.WriteLine(result3);

// Additional demo: no flagged devices
// Expected output: -1
var flagged4 = new List<int>();
int result4 = solution.SmallestSubtreeRootCoveringFlagged(root1, flagged4);
Console.WriteLine(result4);