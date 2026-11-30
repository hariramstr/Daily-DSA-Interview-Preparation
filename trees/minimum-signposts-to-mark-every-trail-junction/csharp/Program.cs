/*
Minimum Signposts to Mark Every Trail Junction

Problem Description:
A national park represents its hiking network as a binary tree. Each tree node is a trail junction,
and each junction may have a left child trail and a right child trail leading to other junctions.
Rangers can install a signpost at any junction. A signpost placed at a junction marks that junction,
its parent junction, and its immediate child junctions.

Your task is to return the minimum number of signposts needed so that every junction in the tree is marked.

You are given the root of the binary tree. A junction is considered marked if at least one signpost covers it.
You may place signposts on any nodes, including the root and leaves.

Design an algorithm that works efficiently for large trees.

Constraints:
- The number of nodes in the tree is in the range [1, 10^5].
- Node values are unique integers in the range [0, 10^9], but the values themselves do not affect the answer.
- The input tree is a valid binary tree.
- Your solution should run in O(n) time.
- Extra space should be O(h) for recursion stack or equivalent traversal state, where h is the height of the tree.

Key Idea:
We solve this greedily using a post-order traversal (process children before parent).
For each node, we classify its state into one of three categories:
1. HasSignpost   -> this node contains a signpost
2. Covered       -> this node does not contain a signpost, but is already marked by a nearby signpost
3. NeedsCoverage -> this node is not yet marked and asks its parent to cover it

Greedy rule:
- If any child NeedsCoverage, we must place a signpost at the current node.
- Else if any child HasSignpost, the current node is already Covered.
- Else both children are Covered without signposts on them, so the current node NeedsCoverage.

Finally, after processing the whole tree, if the root still NeedsCoverage, we place one more signpost at the root.
This produces the minimum number of signposts.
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
    // We use an enum to make the three possible states very readable.
    // This is much easier for beginners to understand than using magic numbers.
    private enum NodeState
    {
        // This node is not covered yet.
        // It does not have a signpost, and none of its children cover it.
        // It is asking its parent to place a signpost if needed.
        NeedsCoverage,

        // This node is covered by a nearby signpost,
        // but there is no signpost installed on this node itself.
        Covered,

        // This node has a signpost installed on it.
        HasSignpost
    }

    private int _signpostCount;

    /*
    Time Complexity: O(n)
    - We visit each node exactly once.

    Space Complexity: O(h)
    - h is the height of the tree due to the recursion stack.
    - In the worst case of a skewed tree, h can be O(n).
    */
    public int MinSignposts(TreeNode? root)
    {
        // Reset the answer counter before starting.
        // This is important in case the same Solution object is reused.
        _signpostCount = 0;

        // Perform a post-order style DFS that returns the state of the current node.
        // Post-order is necessary because the decision at a parent depends on the states of its children.
        NodeState rootState = Dfs(root);

        // After processing all children and the root itself,
        // there is one special final check:
        // if the root still needs coverage, there is no parent above it to help,
        // so we must place one final signpost at the root.
        if (rootState == NodeState.NeedsCoverage)
        {
            _signpostCount++;
        }

        return _signpostCount;
    }

    private NodeState Dfs(TreeNode? node)
    {
        // Base case:
        // A null node does not need a signpost and does not need coverage.
        //
        // Why return Covered for null?
        // Because null children should not force their parent to place a signpost.
        // Treating null as Covered is the standard trick that makes leaf handling elegant.
        if (node == null)
        {
            return NodeState.Covered;
        }

        // Step 1: Recursively determine the state of the left subtree.
        // We must know whether the left child:
        // - needs coverage,
        // - is already covered,
        // - or has a signpost.
        NodeState leftState = Dfs(node.left);

        // Step 2: Recursively determine the state of the right subtree.
        // Again, we need this information before deciding what to do at the current node.
        NodeState rightState = Dfs(node.right);

        // Step 3: If either child needs coverage, we are forced to place a signpost here.
        //
        // Why?
        // Because a signpost covers:
        // - itself
        // - its parent
        // - its immediate children
        //
        // So if a child says "I need coverage", the current node is exactly the best place
        // to cover that child while also potentially covering this node and the parent.
        //
        // This is the greedy heart of the algorithm:
        // place signposts as low as possible, only when a child requires it.
        if (leftState == NodeState.NeedsCoverage || rightState == NodeState.NeedsCoverage)
        {
            _signpostCount++;
            return NodeState.HasSignpost;
        }

        // Step 4: If no child needs coverage, but at least one child has a signpost,
        // then the current node is already covered.
        //
        // Why?
        // Because a child's signpost covers its parent, which is the current node.
        //
        // In this case, we do NOT place a signpost here because that would be unnecessary.
        if (leftState == NodeState.HasSignpost || rightState == NodeState.HasSignpost)
        {
            return NodeState.Covered;
        }

        // Step 5: If we reach here, then:
        // - neither child needs coverage
        // - neither child has a signpost
        //
        // That means both children are simply Covered.
        // So the current node is not covered by any child signpost,
        // and it does not have a signpost itself.
        //
        // Therefore, this node now needs its parent to cover it.
        return NodeState.NeedsCoverage;
    }
}

// -------------------------
// Demo code
// -------------------------

var solution = new Solution();

// Example 1:
// Input: [1,2,3,null,null,4,5]
//
// Tree shape:
//         1
//        / \
//       2   3
//          / \
//         4   5
//
// Expected answer: 2
//
// One optimal placement:
// - signpost at 2
// - signpost at 3
//
// Coverage:
// - 2 covers 2 and 1
// - 3 covers 3, 1, 4, 5
var example1 = new TreeNode(
    1,
    new TreeNode(2),
    new TreeNode(
        3,
        new TreeNode(4),
        new TreeNode(5)
    )
);

int result1 = solution.MinSignposts(example1);
Console.WriteLine($"Example 1 Result: {result1}"); // Expected: 2

// Example 2:
// Input: [1,2,null,3,null,4,null]
//
// Tree shape:
//     1
//    /
//   2
//  /
// 3
// /
//4
//
// Expected answer: 2
//
// One optimal placement:
// - signpost at 2
// - signpost at 4
//
// Coverage:
// - 4 covers 4 and 3
// - 2 covers 2, 1, and 3
var example2 = new TreeNode(
    1,
    new TreeNode(
        2,
        new TreeNode(
            3,
            new TreeNode(4),
            null
        ),
        null
    ),
    null
);

int result2 = solution.MinSignposts(example2);
Console.WriteLine($"Example 2 Result: {result2}"); // Expected: 2

// Additional small sanity test:
// Single node tree: [10]
// We need exactly 1 signpost at the root.
var example3 = new TreeNode(10);
int result3 = solution.MinSignposts(example3);
Console.WriteLine($"Single Node Result: {result3}"); // Expected: 1