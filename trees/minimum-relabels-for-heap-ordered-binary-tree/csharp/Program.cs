/*
Title: Minimum Relabels for Heap-Ordered Binary Tree

Problem Description:
You are given the root of a binary tree with n nodes. Each node stores an integer label.
In one operation, you may relabel any single node to any integer value you want.

Your goal is to make the entire tree satisfy the min-heap ordering rule:
for every node, its label must be less than or equal to the label of each existing child.

The tree structure cannot be changed; only labels may be modified.

Return the minimum number of nodes that must be relabeled so that the final tree is heap-ordered.

Important interpretation:
Because a relabeled node may be changed to ANY integer, the real objective is to keep as many
original labels unchanged as possible, while ensuring there exists some assignment for all changed
nodes that makes every parent-child edge satisfy parent <= child.

Key observation:
If we decide to keep some set of nodes unchanged, then along every ancestor -> descendant path,
the kept labels must be nondecreasing. Why? Because every edge on that path must satisfy heap order,
and changed nodes can always be assigned values that "bridge" between kept values if and only if
the kept values do not force a decrease from an ancestor to a descendant.

Therefore, the problem becomes:
Find the largest subset of nodes such that for every ancestor-descendant pair both kept unchanged,
ancestor.value <= descendant.value.
Then answer = total nodes - size of largest such subset.

This is exactly the maximum-size subset of nodes that forms a valid chain condition on every root-to-node path.
We solve it with a tree DP plus coordinate compression and a Fenwick tree (BIT) that maintains, for the
current DFS path, the best number of keepable unchanged nodes ending with each compressed value.

For each node with value v:
- Let best = 1 + maximum DP value among kept-path states with value <= v.
- This means: if we keep this node unchanged, the best valid kept subset ending at this node has size "best".
- We temporarily insert this state into the Fenwick tree while exploring descendants.
- Because the structure is a tree, we must rollback after leaving the subtree.

This computes the maximum number of unchanged nodes that can coexist while respecting all ancestor constraints.

Example 1:
Tree: [5,3,8,2,4,null,9]
A largest valid unchanged subset has size 5, for example {3? no with 5 above impossible simultaneously}
One optimal kept set is {5,8,9} plus maybe 4? Actually 5 <= 4 is false, so not that.
A maximum valid set size is 5? Let's compute carefully:
Keep {3,4,8,9,2}? invalid because 3 <= 2 false.
Keep {5,8,9,4,2}? invalid because 5 <= 4 and 5 <= 2 false.
Keep {3,4,8,9}? size 4 valid if 5 changed and 2 changed.
So minimum relabels = 7 - 5? No. Let's reason from constraints:
Need to change 5 and 3 in the sample explanation, leaving 2,4,8,9 unchanged => 5 unchanged nodes, 2 relabels.
This is valid because changed node 3 no longer constrains 2 and 4 with its original value.
The kept unchanged nodes are {2,4,8,9,? maybe none else}. Also root 5 changed.
Among unchanged nodes, the only ancestor-descendant pairs both unchanged are none violating.
So maximum keepable size is indeed 5: nodes 2,4,8,9 and maybe 3? no. Actually unchanged set can be {2,4,8,9,?}
There are 7 nodes total, 2 changed => 5 unchanged. The fifth unchanged node is the original 8's parent? root 5 changed, 3 changed, so unchanged are 2,4,8,9 plus null? Wait tree has nodes 5,3,8,2,4,9 = 6 nodes if array [5,3,8,2,4,null,9]. Correct, there are 6 nodes, not 7.
Thus 6 - 4 = 2 relabels, and maximum keepable size is 4: {2,4,8,9}. Correct.

Example 2:
[4,6,5,7,8,9,10] already heap-ordered, so all 7 nodes can remain unchanged, answer 0.
Our DP returns longest valid kept subset size 7, so 7 - 7 = 0.

Constraints:
- n up to 2 * 10^5
- Need O(n log n) or better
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
    Time Complexity: O(n log n)
    Space Complexity: O(n)

    Why:
    1. We visit every node a constant number of times.
    2. We coordinate-compress all values in O(n log n).
    3. For each node, we do:
       - one Fenwick prefix maximum query: O(log n)
       - one point update with rollback bookkeeping: O(log n)
       - one rollback of exactly the touched Fenwick cells: total O(log n)
    So total is O(n log n).
    */
    public int MinimumRelabels(TreeNode? root)
    {
        if (root == null) return 0;

        // ------------------------------------------------------------
        // STEP 1: Collect all nodes and all values.
        //
        // We need all values first so we can coordinate-compress them.
        // Compression maps possibly huge integers (up to +/-1e9) into
        // a dense range [1..m], which is perfect for Fenwick tree usage.
        // ------------------------------------------------------------
        var nodes = new List<TreeNode>();
        var values = new List<int>();

        var stackCollect = new Stack<TreeNode>();
        stackCollect.Push(root);

        while (stackCollect.Count > 0)
        {
            var node = stackCollect.Pop();
            nodes.Add(node);
            values.Add(node.val);

            if (node.left != null) stackCollect.Push(node.left);
            if (node.right != null) stackCollect.Push(node.right);
        }

        int n = nodes.Count;

        // ------------------------------------------------------------
        // STEP 2: Coordinate compression.
        //
        // Fenwick trees work over indices, not arbitrary integer values.
        // We sort distinct values and map each original value to its rank.
        //
        // Example:
        // values = [5,3,8,2,4,9]
        // sorted distinct = [2,3,4,5,8,9]
        // map: 2->1, 3->2, 4->3, 5->4, 8->5, 9->6
        // ------------------------------------------------------------
        values.Sort();
        var distinct = new List<int>();
        foreach (var v in values)
        {
            if (distinct.Count == 0 || distinct[^1] != v)
                distinct.Add(v);
        }

        int GetIndex(int value)
        {
            int lo = 0, hi = distinct.Count - 1;
            while (lo <= hi)
            {
                int mid = lo + ((hi - lo) >> 1);
                if (distinct[mid] == value) return mid + 1; // 1-based index for Fenwick tree
                if (distinct[mid] < value) lo = mid + 1;
                else hi = mid - 1;
            }
            return -1;
        }

        // ------------------------------------------------------------
        // STEP 3: Fenwick tree for prefix maximum.
        //
        // What DP are we computing?
        //
        // Let dp(node) = maximum number of unchanged nodes in a valid set
        // ending at this node, assuming this node itself is kept unchanged.
        //
        // Then:
        // dp(node) = 1 + max(dp(ancestor_kept)) over ancestors with value <= node.value
        //
        // Why only ancestors on the current root-to-node path?
        // Because only ancestor-descendant relationships matter.
        // Nodes in different branches do not constrain each other.
        //
        // So during DFS, we maintain data for the CURRENT PATH only.
        //
        // Fenwick tree stores:
        // For each compressed value index i, the best dp among current-path kept nodes
        // whose value rank contributes to prefix maxima.
        //
        // Query(idx) gives the best dp among current-path kept nodes with value <= current value.
        // ------------------------------------------------------------
        var bit = new FenwickMax(distinct.Count);

        int bestKeep = 0;

        // ------------------------------------------------------------
        // STEP 4: Iterative DFS with explicit enter/exit states.
        //
        // We avoid recursive DFS because n can be 200,000 and recursion depth
        // could overflow the call stack in a skewed tree.
        //
        // For each node on ENTER:
        //   1. Query best previous path state with value <= node.val
        //   2. Compute current dp = previousBest + 1
        //   3. Update global answer
        //   4. Insert current dp into Fenwick tree
        //   5. Remember exactly which Fenwick cells changed, so we can rollback on EXIT
        //
        // For each node on EXIT:
        //   Roll back the Fenwick changes made when entering this node.
        //
        // This ensures the Fenwick tree always represents exactly the current DFS path.
        // ------------------------------------------------------------
        var dfs = new Stack<Frame>();
        dfs.Push(new Frame(root, false, 0, null));

        while (dfs.Count > 0)
        {
            var frame = dfs.Pop();
            var node = frame.Node;

            if (!frame.IsExit)
            {
                int idx = GetIndex(node.val);

                // ----------------------------------------------------
                // Query the best valid kept-chain length among ancestors
                // on the current path whose values are <= current value.
                //
                // This enforces the nondecreasing condition for unchanged
                // labels along ancestor -> descendant relationships.
                // ----------------------------------------------------
                int prevBest = bit.Query(idx);

                // ----------------------------------------------------
                // If we keep this node unchanged, we extend that best chain.
                // ----------------------------------------------------
                int currentDp = prevBest + 1;

                if (currentDp > bestKeep)
                    bestKeep = currentDp;

                // ----------------------------------------------------
                // Update Fenwick tree with currentDp at this value index.
                //
                // Because Fenwick tree stores prefix maxima, a point update
                // may affect several internal cells. We must remember their
                // old values so we can restore them after finishing this subtree.
                // ----------------------------------------------------
                var changes = bit.UpdateWithRollback(idx, currentDp);

                // Schedule EXIT first, then children ENTER.
                dfs.Push(new Frame(node, true, 0, changes));

                if (node.right != null) dfs.Push(new Frame(node.right, false, 0, null));
                if (node.left != null) dfs.Push(new Frame(node.left, false, 0, null));
            }
            else
            {
                // ----------------------------------------------------
                // We are leaving this node's subtree.
                // Roll back exactly the Fenwick modifications introduced
                // when this node was entered.
                //
                // This is crucial because sibling subtrees should not see
                // each other's path states.
                // ----------------------------------------------------
                bit.Rollback(frame.Changes!);
            }
        }

        // ------------------------------------------------------------
        // bestKeep = maximum number of nodes whose original labels can stay.
        // Therefore minimum relabels = total nodes - bestKeep.
        // ------------------------------------------------------------
        return n - bestKeep;
    }

    private sealed class Frame
    {
        public TreeNode Node;
        public bool IsExit;
        public int Dp;
        public List<(int Index, int OldValue)>? Changes;

        public Frame(TreeNode node, bool isExit, int dp, List<(int Index, int OldValue)>? changes)
        {
            Node = node;
            IsExit = isExit;
            Dp = dp;
            Changes = changes;
        }
    }

    private sealed class FenwickMax
    {
        private readonly int[] _tree;

        public FenwickMax(int size)
        {
            _tree = new int[size + 2];
        }

        public int Query(int index)
        {
            int result = 0;
            while (index > 0)
            {
                if (_tree[index] > result)
                    result = _tree[index];
                index -= index & -index;
            }
            return result;
        }

        public List<(int Index, int OldValue)> UpdateWithRollback(int index, int value)
        {
            var changes = new List<(int Index, int OldValue)>();

            while (index < _tree.Length)
            {
                if (value > _tree[index])
                {
                    changes.Add((index, _tree[index]));
                    _tree[index] = value;
                }
                index += index & -index;
            }

            return changes;
        }

        public void Rollback(List<(int Index, int OldValue)> changes)
        {
            for (int i = changes.Count - 1; i >= 0; i--)
            {
                var (index, oldValue) = changes[i];
                _tree[index] = oldValue;
            }
        }
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

// Example 1:
// root = [5,3,8,2,4,null,9]
// Expected output: 2
var root1 = new TreeNode(5,
    new TreeNode(3,
        new TreeNode(2),
        new TreeNode(4)),
    new TreeNode(8,
        null,
        new TreeNode(9)));

var solution = new Solution();
Console.WriteLine(solution.MinimumRelabels(root1)); // 2

// Example 2:
// root = [4,6,5,7,8,9,10]
// Expected output: 0
var root2 = new TreeNode(4,
    new TreeNode(6,
        new TreeNode(7),
        new TreeNode(8)),
    new TreeNode(5,
        new TreeNode(9),
        new TreeNode(10)));

Console.WriteLine(solution.MinimumRelabels(root2)); // 0

// Additional quick sanity checks:

// Single node: already heap-ordered, no relabel needed.
var root3 = new TreeNode(42);
Console.WriteLine(solution.MinimumRelabels(root3)); // 0

// Strictly decreasing chain: 5 -> 4 -> 3 -> 2
// We can keep only one unchanged in such a chain, so answer = 4 - 1 = 3.
var root4 = new TreeNode(5,
    new TreeNode(4,
        new TreeNode(3,
            new TreeNode(2),
            null),
        null),
    null);

Console.WriteLine(solution.MinimumRelabels(root4)); // 3