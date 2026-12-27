/*
Title: Maximum Locked Vaults Covered by One Security Hub

Problem Description:
A company stores sensitive assets in a hierarchical facility represented as a rooted tree with nodes labeled from 0 to n - 1.
Node 0 is the main entrance (the root). Each node is either a regular room or a locked vault.
You are given the parent-child structure of the tree and a binary array locked where locked[i] = 1 means node i is a locked vault, and 0 means it is not.

The company wants to install exactly one high-security control hub at some node u.
A hub placed at u protects every locked vault x such that:
1. x is inside the subtree of u (including u itself), and
2. the distance from u to x is at most k.

So for every node u, we must count how many locked nodes exist among descendants of u whose depth relative to u is <= k.
We must return the maximum such count over all possible hub locations.

Constraints:
- 1 <= n <= 2 * 10^5
- 0 <= k <= n - 1
- parent.length == n
- parent[0] == -1
- For every i > 0, 0 <= parent[i] < n
- locked.length == n
- locked[i] is either 0 or 1
- The input always forms a valid rooted tree

Key Idea:
For a node u, descendants within distance <= k are exactly the nodes in u's subtree whose absolute depth is in:
[ depth[u], depth[u] + k ].

If we perform an Euler tour on the rooted tree:
- every subtree becomes one contiguous interval [tin[u], tout[u]] in Euler order.

So the problem becomes:
For every node u, count how many locked nodes satisfy:
- Euler position inside subtree interval of u
- depth <= depth[u] + k

We can solve this efficiently offline:
1. Compute Euler tour tin/tout and depth for every node.
2. Sort nodes by depth.
3. Process nodes in increasing depth order using a Fenwick Tree over Euler positions.
   When a locked node x becomes "active" (because depth[x] <= current allowed depth),
   we add +1 at tin[x].
4. For each node u, after activating all locked nodes with depth <= depth[u] + k,
   query how many active locked nodes lie in Euler interval [tin[u], tout[u]].

This works because active nodes are exactly the locked nodes shallow enough to be within distance k from the current node's depth threshold,
and restricting to subtree interval ensures they are descendants of u.

This yields O(n log n), which is fast enough for n up to 2 * 10^5.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    - Building the tree: O(n)
    - Iterative DFS for Euler tour and depths: O(n)
    - Sorting nodes by depth: O(n log n)
    - Fenwick updates/queries for all nodes: O(n log n)
    Overall: O(n log n)

    Space Complexity:
    - Tree adjacency list: O(n)
    - Euler/depth/order arrays: O(n)
    - Fenwick tree: O(n)
    Overall: O(n)
    */
    public int MaxLockedVaultsCovered(int[] parent, int[] locked, int k)
    {
        int n = parent.Length;

        // -----------------------------
        // Step 1: Build the rooted tree
        // -----------------------------
        // We store children for each node because the input gives only parent pointers.
        // Since the tree is rooted at 0, every node i > 0 is a child of parent[i].
        var children = new List<int>[n];
        for (int i = 0; i < n; i++)
        {
            children[i] = new List<int>();
        }

        for (int i = 1; i < n; i++)
        {
            children[parent[i]].Add(i);
        }

        // ---------------------------------------------------------
        // Step 2: Compute depth, Euler entry time, and subtree range
        // ---------------------------------------------------------
        // We need:
        // - depth[u]: absolute depth from root
        // - tin[u]: Euler entry position of u
        // - tout[u]: last Euler position inside u's subtree
        //
        // Why Euler tour?
        // In a rooted tree, all nodes in the subtree of u appear contiguously in Euler order.
        // So subtree queries become interval queries on an array.
        //
        // We use an iterative DFS instead of recursion because n can be 2 * 10^5,
        // and deep recursion could overflow the call stack in C#.
        int[] depth = new int[n];
        int[] tin = new int[n];
        int[] tout = new int[n];

        int timer = 0;

        // Stack entries:
        // (node, nextChildIndex, enteredFlag)
        // enteredFlag = 0 means we are entering the node for the first time
        // enteredFlag = 1 means we are processing children / exiting
        var stack = new Stack<(int node, int nextChildIndex, int enteredFlag)>();
        stack.Push((0, 0, 0));

        while (stack.Count > 0)
        {
            var current = stack.Pop();
            int u = current.node;
            int nextChildIndex = current.nextChildIndex;
            int enteredFlag = current.enteredFlag;

            if (enteredFlag == 0)
            {
                // First time we see this node:
                // assign Euler entry time.
                tin[u] = timer++;
                
                // Push the same node back in "processing/exiting" mode.
                stack.Push((u, 0, 1));
            }
            else
            {
                // We are either about to process another child, or all children are done.
                if (nextChildIndex < children[u].Count)
                {
                    // There is still a child to process.
                    int v = children[u][nextChildIndex];

                    // Push current node back with incremented child index,
                    // so after child v is done, we continue with the next child.
                    stack.Push((u, nextChildIndex + 1, 1));

                    // Set child's depth before traversing it.
                    depth[v] = depth[u] + 1;

                    // Enter child.
                    stack.Push((v, 0, 0));
                }
                else
                {
                    // All children have been processed.
                    // Since Euler positions were assigned on entry,
                    // the subtree interval ends at timer - 1.
                    tout[u] = timer - 1;
                }
            }
        }

        // ---------------------------------------------------------
        // Step 3: Sort nodes by depth
        // ---------------------------------------------------------
        // We need to activate locked nodes in increasing depth order.
        // For a node u, the allowed maximum absolute depth is depth[u] + k.
        // So if we process nodes in increasing depth, we can maintain a pointer
        // over all nodes sorted by depth and activate every locked node whose depth
        // is <= current threshold.
        int[] nodesByDepth = new int[n];
        for (int i = 0; i < n; i++)
        {
            nodesByDepth[i] = i;
        }

        Array.Sort(nodesByDepth, (a, b) =>
        {
            int cmp = depth[a].CompareTo(depth[b]);
            if (cmp != 0) return cmp;
            return a.CompareTo(b);
        });

        // ---------------------------------------------------------
        // Step 4: Fenwick Tree over Euler positions
        // ---------------------------------------------------------
        // Fenwick Tree (Binary Indexed Tree) supports:
        // - point update: add +1 when a locked node becomes active
        // - range sum query: count active locked nodes in subtree interval
        //
        // We store values at position tin[x].
        // Then count in subtree of u = sum over [tin[u], tout[u]].
        var fenwick = new FenwickTree(n);

        int answer = 0;
        int activatePointer = 0;

        // ---------------------------------------------------------
        // Step 5: Process each node in increasing depth order
        // ---------------------------------------------------------
        // For current node u:
        // allowed absolute depth = depth[u] + k
        //
        // We activate every locked node x with depth[x] <= allowed depth.
        // Then querying subtree interval of u counts exactly those locked descendants
        // whose depth is not too large.
        //
        // Why does this match the distance condition?
        // For descendant x of u:
        // distance(u, x) = depth[x] - depth[u]
        // So distance <= k  <=>  depth[x] <= depth[u] + k
        //
        // Combined with subtree restriction, this is exactly the required set.
        for (int i = 0; i < n; i++)
        {
            int u = nodesByDepth[i];
            int allowedDepth = depth[u] + k;

            // Activate all nodes whose depth is <= allowedDepth.
            // We only add locked nodes because unlocked nodes do not contribute.
            while (activatePointer < n && depth[nodesByDepth[activatePointer]] <= allowedDepth)
            {
                int x = nodesByDepth[activatePointer];
                if (locked[x] == 1)
                {
                    fenwick.Add(tin[x], 1);
                }
                activatePointer++;
            }

            // Query active locked nodes inside subtree of u.
            int covered = fenwick.RangeSum(tin[u], tout[u]);

            if (covered > answer)
            {
                answer = covered;
            }
        }

        return answer;
    }

    private class FenwickTree
    {
        private readonly int[] bit;

        public FenwickTree(int size)
        {
            // Fenwick tree is usually implemented as 1-indexed internally.
            bit = new int[size + 1];
        }

        public void Add(int indexZeroBased, int delta)
        {
            int i = indexZeroBased + 1;
            while (i < bit.Length)
            {
                bit[i] += delta;
                i += i & -i;
            }
        }

        public int PrefixSum(int indexZeroBased)
        {
            int i = indexZeroBased + 1;
            int sum = 0;
            while (i > 0)
            {
                sum += bit[i];
                i -= i & -i;
            }
            return sum;
        }

        public int RangeSum(int leftZeroBased, int rightZeroBased)
        {
            if (leftZeroBased > rightZeroBased) return 0;
            return PrefixSum(rightZeroBased) - (leftZeroBased == 0 ? 0 : PrefixSum(leftZeroBased - 1));
        }
    }
}

// ---------------------------------------------------------
// Demo code
// ---------------------------------------------------------

var solution = new Solution();

// Example 1
int[] parent1 = { -1, 0, 0, 1, 1, 2, 2 };
int[] locked1 = { 0, 1, 0, 1, 1, 1, 0 };
int k1 = 1;
int result1 = solution.MaxLockedVaultsCovered(parent1, locked1, k1);
Console.WriteLine(result1); // Expected: 3

// Example 2
int[] parent2 = { -1, 0, 0, 1, 1, 3, 3, 4 };
int[] locked2 = { 1, 0, 1, 1, 0, 1, 0, 1 };
int k2 = 2;
int result2 = solution.MaxLockedVaultsCovered(parent2, locked2, k2);
Console.WriteLine(result2); // Based on the stated example text, expected: 4

// Additional small sanity checks

// Single node, locked, k = 0
int[] parent3 = { -1 };
int[] locked3 = { 1 };
int k3 = 0;
int result3 = solution.MaxLockedVaultsCovered(parent3, locked3, k3);
Console.WriteLine(result3); // Expected: 1

// Chain: 0 -> 1 -> 2 -> 3, all locked, k = 2
// Best hub at 1 covers 1,2,3 => 3
int[] parent4 = { -1, 0, 1, 2 };
int[] locked4 = { 1, 1, 1, 1 };
int k4 = 2;
int result4 = solution.MaxLockedVaultsCovered(parent4, locked4, k4);
Console.WriteLine(result4); // Expected: 3