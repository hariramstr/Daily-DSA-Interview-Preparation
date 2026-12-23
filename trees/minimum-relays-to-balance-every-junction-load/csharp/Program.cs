/*
Title: Minimum Relays to Balance Every Junction Load
Difficulty: Hard
Topic: Trees

Problem Description:
You are given a tree with n junctions numbered from 0 to n - 1, rooted at node 0. Each junction i has an integer load load[i], which may be positive, zero, or negative. A positive value means the junction currently has surplus processing units, while a negative value means it is missing units. In one operation, you may install a relay on an edge between a node and its parent and transfer exactly 1 unit of load across that edge in either direction. Every transferred unit counts as one relay use. Your goal is to redistribute load so that every junction ends with load 0.

Return the minimum total number of relay uses required to make all node loads equal to 0, or -1 if it is impossible.

Because the network is a tree, every unit moved between two parts of the network must cross the unique edge connecting those parts. This makes the choice of transfer amounts tightly constrained by subtree totals.

Input format:
- n: number of nodes
- edges: an array of n - 1 undirected edges, where edges[i] = [u, v]
- load: an integer array of length n

Constraints:
- 1 <= n <= 2 * 10^5
- edges.length == n - 1
- 0 <= u, v < n
- -10^9 <= load[i] <= 10^9
- The given edges form a valid tree.

It is impossible to balance the tree if the total sum of all loads is not 0.

Example 1:
Input: n = 5, edges = [[0,1],[0,2],[1,3],[1,4]], load = [-5,0,2,1,2]
Output: 8

Explanation:
- Node 2 sends 2 units to node 0 across edge (0,2): cost 2
- Node 3 sends 1 unit to node 1 across edge (1,3): cost 1
- Node 4 sends 2 units to node 1 across edge (1,4): cost 2
- Then node 1 sends 3 units to node 0 across edge (0,1): cost 3
Total = 2 + 1 + 2 + 3 = 8

Example 2:
Input: n = 3, edges = [[0,1],[1,2]], load = [4,-1,-1]
Output: -1

Explanation:
The total load is 2, not 0, so balancing is impossible.

Key Insight:
For any subtree, after balancing everything inside that subtree, the only remaining net amount that must move is the subtree's total sum.
That amount must cross the single edge connecting the subtree to its parent.
Therefore, the minimum cost is the sum over all non-root nodes of:
    abs(subtreeSum[node])

This is both necessary and sufficient on a tree.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    - We build the adjacency list in O(n).
    - We traverse the tree a constant number of times in O(n).
    - Every edge and node is processed only a few times.

    Space Complexity: O(n)
    - Adjacency list stores 2 * (n - 1) neighbor entries.
    - Parent array, traversal order, and subtree sum array each use O(n).
    - We intentionally use an iterative traversal to avoid recursion depth issues on large trees.
    */
    public long MinimumRelayUses(int n, int[][] edges, int[] load)
    {
        // Step 1:
        // Before doing anything with the tree structure, check whether balancing is even possible.
        //
        // Why this is necessary:
        // Moving load along edges never creates or destroys load.
        // It only redistributes existing units.
        // Therefore, the total sum over all nodes must already be 0.
        //
        // If total sum != 0, no sequence of transfers can make every node end at 0.
        long total = 0;
        for (int i = 0; i < n; i++)
        {
            total += load[i];
        }

        if (total != 0)
        {
            return -1;
        }

        // Step 2:
        // Build an adjacency list for the tree.
        //
        // Why adjacency list:
        // - The input is a sparse graph (a tree has exactly n - 1 edges).
        // - Adjacency lists are memory-efficient for sparse graphs.
        // - They allow us to quickly iterate through each node's neighbors.
        //
        // Since the tree is undirected, every edge [u, v] is added in both directions.
        var graph = new List<int>[n];
        for (int i = 0; i < n; i++)
        {
            graph[i] = new List<int>();
        }

        for (int i = 0; i < edges.Length; i++)
        {
            int u = edges[i][0];
            int v = edges[i][1];
            graph[u].Add(v);
            graph[v].Add(u);
        }

        // Step 3:
        // Root the tree at node 0 and compute a traversal order.
        //
        // Why we do this:
        // The balancing formula depends on subtree sums.
        // To compute a node's subtree sum, we need all of its children's subtree sums first.
        // That means we want a postorder-style processing:
        // children first, parent later.
        //
        // We will avoid recursion because n can be as large as 200,000.
        // Deep recursion on such input can cause a stack overflow in C#.
        //
        // So instead:
        // - We perform an iterative DFS/BFS-like traversal to determine each node's parent.
        // - We store the visitation order.
        // - Then we process nodes in reverse order, which effectively gives us child-to-parent aggregation.
        int[] parent = new int[n];
        Array.Fill(parent, -2); // -2 means "unvisited"
        parent[0] = -1;         // root has no parent

        int[] order = new int[n];
        int orderCount = 0;

        var stack = new Stack<int>();
        stack.Push(0);

        while (stack.Count > 0)
        {
            int node = stack.Pop();
            order[orderCount++] = node;

            foreach (int neighbor in graph[node])
            {
                // If neighbor has already been assigned a parent, it has already been visited.
                if (parent[neighbor] != -2)
                {
                    continue;
                }

                // Record the tree parent relationship.
                parent[neighbor] = node;
                stack.Push(neighbor);
            }
        }

        // Step 4:
        // Prepare an array to hold subtree sums.
        //
        // Meaning of subtreeSum[x]:
        // The total net load inside the subtree rooted at x,
        // after combining x's own load with all descendants.
        //
        // Interpretation:
        // - Positive subtreeSum[x] means this subtree has surplus units and must send them upward.
        // - Negative subtreeSum[x] means this subtree needs units from above.
        //
        // For the root, if total sum is 0, its final subtree sum will also be 0.
        long[] subtreeSum = new long[n];
        for (int i = 0; i < n; i++)
        {
            subtreeSum[i] = load[i];
        }

        long answer = 0;

        // Step 5:
        // Process nodes in reverse traversal order.
        //
        // Why reverse order works:
        // In the original traversal, a parent is discovered before its descendants.
        // Therefore, reversing that order ensures descendants are processed before parents.
        // That is exactly what we need for subtree aggregation.
        //
        // For every non-root node:
        // - subtreeSum[node] is the exact amount that must cross the edge (parent[node], node)
        // - The cost contributed by that edge is abs(subtreeSum[node])
        // - Then we add subtreeSum[node] into its parent, because that net amount flows upward
        //
        // This is the core tree-flow idea:
        // Every subtree is connected to the rest of the tree by exactly one edge.
        // So whatever net imbalance remains in that subtree must cross that one edge.
        for (int i = n - 1; i >= 1; i--)
        {
            int node = order[i];
            int p = parent[node];

            // The absolute value is the number of unit transfers across the parent edge.
            // Example:
            // - If subtreeSum[node] = 3, then 3 units move from this subtree to the parent.
            // - If subtreeSum[node] = -3, then 3 units move from the parent into this subtree.
            // In both cases, the number of relay uses is 3.
            answer += Math.Abs(subtreeSum[node]);

            // Push this subtree's net balance into the parent.
            // This models the actual transfer conceptually.
            subtreeSum[p] += subtreeSum[node];
        }

        // Step 6:
        // At this point, because total sum was 0, subtreeSum[0] should also be 0.
        // That means the whole tree can be balanced completely.
        //
        // The accumulated answer is minimal because:
        // - Each subtree's net imbalance MUST cross its parent edge.
        // - There is no alternative route in a tree.
        // - So each edge's required flow is forced.
        // - Summing those forced absolute flows gives the unique minimum total cost.
        return answer;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int n1 = 5;
int[][] edges1 =
{
    new[] { 0, 1 },
    new[] { 0, 2 },
    new[] { 1, 3 },
    new[] { 1, 4 }
};
int[] load1 = { -5, 0, 2, 1, 2 };

long result1 = solution.MinimumRelayUses(n1, edges1, load1);
Console.WriteLine(result1); // Expected: 8

// Example 2
int n2 = 3;
int[][] edges2 =
{
    new[] { 0, 1 },
    new[] { 1, 2 }
};
int[] load2 = { 4, -1, -1 };

long result2 = solution.MinimumRelayUses(n2, edges2, load2);
Console.WriteLine(result2); // Expected: -1

// Additional small sanity check
int n3 = 1;
int[][] edges3 = Array.Empty<int[]>();
int[] load3 = { 0 };

long result3 = solution.MinimumRelayUses(n3, edges3, load3);
Console.WriteLine(result3); // Expected: 0