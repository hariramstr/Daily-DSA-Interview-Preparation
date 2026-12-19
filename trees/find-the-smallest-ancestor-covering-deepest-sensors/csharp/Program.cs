/*
Title: Find the Smallest Ancestor Covering Deepest Sensors

Problem Description:
You are given the root of a binary tree representing a sensor network. Each node stores a unique sensor ID.
A sensor with no children is considered an endpoint sensor. Among all endpoint sensors, some may lie at the
maximum depth of the tree. Your task is to return the sensor ID of the smallest subtree that contains all
endpoint sensors at this maximum depth. In other words, find the lowest node in the tree such that every
deepest endpoint sensor appears somewhere in its subtree.

If there is only one deepest endpoint sensor, the answer is that sensor itself. If multiple deepest endpoint
sensors exist in different branches, the answer may be one of their ancestors. The returned node must be the
lowest possible such node.

This problem should be solved efficiently for large trees. A brute-force approach that repeatedly scans
subtrees is unlikely to pass.

Constraints:
- The number of nodes in the tree is in the range [1, 100000].
- Node values are unique integers in the range [1, 10^9].
- The tree is a binary tree and may be highly unbalanced.
- You must return the value of the answer node.

Example 1:
Input: root = [7,3,11,1,5,null,13,null,null,4,6]
Output: 5

Example 2:
Input: root = [10,6,15,3,8,null,20,null,4]
Output: 4

Approach Summary:
We solve this with one post-order depth-first traversal.
For each node, we compute:
1. The maximum depth of any leaf inside its subtree
2. The node that is the smallest subtree containing all leaves at that maximum depth

Core idea:
- If the deepest leaves in the left and right subtrees are at the same depth,
  then the current node is the lowest node that covers all of them.
- If one side has deeper leaves than the other, then the answer must come entirely
  from that deeper side.

This is the classic "lowest common ancestor of deepest leaves" idea, adapted to
the problem wording about endpoint sensors.

Correctness check on Example 1:
Tree:
        7
      /   \
     3     11
    / \      \
   1   5      13
      / \
     4   6

Deepest leaves are 4 and 6.
- At node 5, left depth == right depth, so answer for subtree rooted at 5 is node 5.
- At node 3, subtree through node 5 is deeper than node 1, so answer bubbles up as 5.
- At node 7, left side is deeper than right side, so final answer remains 5.
Output = 5, which matches the example.

Correctness check on Example 2:
Tree:
        10
       /  \
      6    15
     / \     \
    3   8     20
     \
      4

Deepest leaf is only 4.
- That deepest path is entirely in the left subtree.
- The answer keeps bubbling up from node 4.
Output = 4, which matches the example.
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
    private sealed class Result
    {
        public int DeepestLeafDepth;
        public TreeNode? AnswerNode;

        public Result(int deepestLeafDepth, TreeNode? answerNode)
        {
            DeepestLeafDepth = deepestLeafDepth;
            AnswerNode = answerNode;
        }
    }

    /*
    Time Complexity: O(n)
    - We visit each node exactly once.
    - At each node, we do only constant extra work after processing its children.

    Space Complexity: O(h)
    - h is the height of the tree due to recursion stack.
    - In the worst case of a highly unbalanced tree, h can be O(n).
    */
    public int SmallestSubtreeCoveringDeepestSensors(TreeNode root)
    {
        // We run a recursive helper that returns two pieces of information for each subtree:
        // 1. The depth of the deepest leaf found in that subtree
        // 2. The root node of the smallest subtree that contains all deepest leaves in that subtree
        //
        // After the helper finishes for the whole tree, the AnswerNode is exactly what we need.
        var result = Dfs(root, 0);

        // The problem guarantees at least one node, so AnswerNode will not be null here.
        return result.AnswerNode!.val;
    }

    private Result Dfs(TreeNode? node, int depth)
    {
        // Step 1: Handle the empty subtree case.
        //
        // What this does:
        // - If the current node is null, there is no real node here.
        //
        // Why this is necessary:
        // - Recursive tree algorithms need a base case.
        // - Returning a depth for null lets parent nodes compare left and right sides uniformly.
        //
        // Important design choice:
        // - We return depth - 1 for null.
        //   Why?
        //   Suppose a leaf exists at depth d.
        //   Its null children are conceptually "below" it, so returning d for the leaf itself
        //   becomes easy when we compare child results.
        // - This makes leaf handling elegant:
        //   both left and right null children return depth,
        //   so the leaf sees equal depths and becomes the answer for its subtree.
        if (node == null)
        {
            return new Result(depth - 1, null);
        }

        // Step 2: Recursively solve the left subtree.
        //
        // What this does:
        // - We ask the left child:
        //   "What is the deepest leaf depth in your subtree,
        //    and what is the smallest subtree covering all deepest leaves there?"
        //
        // Why this is necessary:
        // - The answer for the current node depends on the answers from its children.
        var leftResult = Dfs(node.left, depth + 1);

        // Step 3: Recursively solve the right subtree.
        //
        // What this does:
        // - Same idea as the left side, but for the right child.
        //
        // Why this is necessary:
        // - We must compare both sides to know where the deepest leaves are.
        var rightResult = Dfs(node.right, depth + 1);

        // Step 4: Compare the deepest leaf depths from the left and right subtrees.
        //
        // This is the key decision point of the algorithm.
        //
        // There are three cases:
        //
        // Case A: left deepest depth == right deepest depth
        // - This means the deepest leaves under the current node appear on both sides
        //   at the same maximum depth.
        // - Therefore, the current node is the lowest node that contains all of them.
        //
        // Case B: left deepest depth > right deepest depth
        // - This means all deepest leaves for this subtree are entirely in the left subtree.
        // - So the answer for the current subtree must be exactly the answer already found
        //   in the left subtree.
        //
        // Case C: right deepest depth > left deepest depth
        // - Symmetric to Case B.
        if (leftResult.DeepestLeafDepth == rightResult.DeepestLeafDepth)
        {
            // Step 4A: Both sides reach the same deepest level.
            //
            // What this means:
            // - The deepest leaves are split across both subtrees, or
            // - This node is itself a leaf (both children were null and returned equal depths).
            //
            // Why returning the current node is correct:
            // - If deepest leaves exist on both sides, any subtree lower than the current node
            //   would miss one side.
            // - Therefore, the current node is the smallest subtree covering them all.
            return new Result(leftResult.DeepestLeafDepth, node);
        }

        if (leftResult.DeepestLeafDepth > rightResult.DeepestLeafDepth)
        {
            // Step 4B: Left side is deeper.
            //
            // What this means:
            // - Every deepest leaf in the current subtree lies somewhere in the left subtree.
            //
            // Why we return the left answer:
            // - Since the right side is shallower, it cannot contain any deepest leaf for this subtree.
            // - So the smallest subtree covering all deepest leaves is exactly whatever the left
            //   subtree already determined.
            return new Result(leftResult.DeepestLeafDepth, leftResult.AnswerNode);
        }

        // Step 4C: Right side is deeper.
        //
        // This is the mirror image of the previous case.
        return new Result(rightResult.DeepestLeafDepth, rightResult.AnswerNode);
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

// Demo code for Example 1
var root1 = BuildTree(new int?[] { 7, 3, 11, 1, 5, null, 13, null, null, 4, 6 });
var solution = new Solution();
var answer1 = solution.SmallestSubtreeCoveringDeepestSensors(root1!);
Console.WriteLine(answer1); // Expected: 5

// Demo code for Example 2
var root2 = BuildTree(new int?[] { 10, 6, 15, 3, 8, null, 20, null, 4 });
var answer2 = solution.SmallestSubtreeCoveringDeepestSensors(root2!);
Console.WriteLine(answer2); // Expected: 4