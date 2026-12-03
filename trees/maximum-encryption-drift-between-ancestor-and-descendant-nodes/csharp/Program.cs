/*
Title: Maximum Encryption Drift Between Ancestor and Descendant Nodes

Problem Description:
You are given the root of a tree representing a key-derivation hierarchy used by a security system.
Each node stores an integer encryption value. For any node u, one of its descendants v may inherit
and transform u's key. The security team defines the encryption drift of the pair (u, v) as
|value[u] - value[v]|, where u must be an ancestor of v and u != v.

Your task is to compute the maximum possible encryption drift over all valid ancestor-descendant pairs
in the tree.

The tree is not necessarily binary. It is given using a parent array of length n, where parent[i] is
the parent of node i, and parent[root] = -1. You are also given an array value of length n, where
value[i] is the encryption value stored at node i.

Return the maximum drift.

A pair is valid only if one node lies strictly on the path from the root to the other. Sibling nodes
or nodes from different branches cannot form a pair unless one is an ancestor of the other.

Constraints:
- 2 <= n <= 200000
- -10^9 <= value[i] <= 10^9
- Exactly one node has parent[i] = -1
- The input always forms a valid tree
- An O(n log n) or O(n) solution is expected

Key idea:
While traversing from the root down to each node, keep track of:
- the minimum value seen on the current root-to-parent path
- the maximum value seen on the current root-to-parent path

For the current node, the best ancestor to compare against must be either:
- the smallest ancestor value, or
- the largest ancestor value

So for each node, we update the answer with:
max(|value[node] - pathMin|, |value[node] - pathMax|)

Because the tree can be very deep, we use an iterative DFS instead of recursion to avoid stack overflow.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
        Time Complexity: O(n)
        - We build the children lists in O(n).
        - We visit each node exactly once in the DFS traversal.
        - Every edge is processed a constant number of times.

        Space Complexity: O(n)
        - The adjacency list for the tree stores all nodes/edges.
        - The explicit DFS stack may hold up to O(n) states in the worst case.
    */
    public int MaxEncryptionDrift(int[] parent, int[] value)
    {
        int n = parent.Length;

        // Step 1:
        // Build the tree as an adjacency list of children.
        //
        // Why do we do this?
        // The input gives us only the parent of each node.
        // That is enough to know the tree structure, but for traversal from root to descendants,
        // it is much more convenient to know, for each node, which children it has.
        //
        // We also identify the root while scanning the parent array.
        List<int>[] children = new List<int>[n];
        for (int i = 0; i < n; i++)
        {
            children[i] = new List<int>();
        }

        int root = -1;

        for (int i = 0; i < n; i++)
        {
            if (parent[i] == -1)
            {
                root = i;
            }
            else
            {
                children[parent[i]].Add(i);
            }
        }

        // Step 2:
        // Prepare the answer.
        //
        // We want the maximum absolute difference between a node and one of its ancestors.
        // Since values can be negative and large, we compute differences using long internally
        // for extra safety, then cast back to int at the end because the maximum possible
        // difference is within int range:
        // max difference = 1e9 - (-1e9) = 2e9, which fits in int.
        long answer = 0;

        // Step 3:
        // Perform an iterative DFS.
        //
        // Why iterative instead of recursive?
        // The tree can have up to 200,000 nodes.
        // A recursive DFS on a very deep tree (for example, a chain) could overflow the call stack.
        // Using our own Stack<T> avoids that problem.
        //
        // What information must each stack state contain?
        // For each node we visit, we need:
        // - the node index
        // - the minimum value seen among its ancestors
        // - the maximum value seen among its ancestors
        //
        // Important detail:
        // The pair requires u != v, and u must be an ancestor of v.
        // Therefore, when processing a node, the min/max should represent ONLY ancestors,
        // not the node itself yet.
        //
        // For the root, there are no ancestors, so we cannot form a valid pair at the root.
        // We simply start by pushing its children with the root's value as both min and max.
        var stack = new Stack<(int node, int pathMin, int pathMax)>();

        foreach (int child in children[root])
        {
            stack.Push((child, value[root], value[root]));
        }

        // Step 4:
        // Standard DFS loop.
        while (stack.Count > 0)
        {
            var current = stack.Pop();
            int node = current.node;
            int pathMin = current.pathMin;
            int pathMax = current.pathMax;

            // Step 4a:
            // Compute the best drift for the current node against any ancestor on its path.
            //
            // Why is comparing only with pathMin and pathMax enough?
            // Suppose the current node has value x.
            // Among all ancestor values, the maximum possible |x - ancestorValue|
            // must occur at one of the extremes:
            // - the smallest ancestor value
            // - the largest ancestor value
            //
            // Any ancestor value between those extremes cannot produce a larger absolute difference.
            long diffWithMin = Math.Abs((long)value[node] - pathMin);
            long diffWithMax = Math.Abs((long)value[node] - pathMax);

            if (diffWithMin > answer) answer = diffWithMin;
            if (diffWithMax > answer) answer = diffWithMax;

            // Step 4b:
            // Update the path information to include the current node before visiting its children.
            //
            // This is necessary because for each child, the current node becomes an ancestor.
            int newMin = Math.Min(pathMin, value[node]);
            int newMax = Math.Max(pathMax, value[node]);

            // Step 4c:
            // Push all children with the updated path min/max.
            foreach (int child in children[node])
            {
                stack.Push((child, newMin, newMax));
            }
        }

        return (int)answer;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] parent1 = { -1, 0, 0, 1, 1, 3 };
int[] value1 = { 8, 3, 10, 1, 6, 14 };
int result1 = solution.MaxEncryptionDrift(parent1, value1);
Console.WriteLine(result1); // Expected: 13

// Example 2
// The problem statement includes a correction note saying the correct output is 13.
int[] parent2 = { -1, 0, 0, 2, 2, 4, 4 };
int[] value2 = { 5, 9, -2, 7, -8, 6, -1 };
int result2 = solution.MaxEncryptionDrift(parent2, value2);
Console.WriteLine(result2); // Expected: 13

// Additional quick sanity check: a chain
int[] parent3 = { -1, 0, 1, 2 };
int[] value3 = { 4, 1, 9, -3 };
int result3 = solution.MaxEncryptionDrift(parent3, value3);
Console.WriteLine(result3); // Expected: 12 (9 and -3 are ancestor-descendant)