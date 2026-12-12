/*
Title: Minimum Beacon Flips to Synchronize Root Paths

Problem Description:
You are given a rooted tree with nodes labeled from 0 to n - 1, rooted at node 0.
Each node contains a beacon state represented by either 0 or 1.

Operation:
- Choose any node u
- Flip every beacon in the subtree of u
  (0 becomes 1, 1 becomes 0 for u and all descendants)

Goal:
Make the tree "synchronized", meaning:
For every depth that appears on multiple root-to-leaf paths, all nodes at that depth
must have the same final beacon state.

Equivalent interpretation:
At each depth d, every node that exists at depth d must end with one common value
shared by the whole tree at that depth.

Return the minimum number of subtree flips required.

Key insight:
A flip at node u affects the parity (toggled / not toggled) of every node in u's subtree.
If we let x[u] be whether we flip at node u (0/1), then the final value of a node v is:

final[v] = initial[v] XOR x[root] XOR x[parent of root child] XOR ... XOR x[v]

For synchronization, all nodes at the same depth must have the same final value.

This becomes a tree DP:
For each node, we compute the minimum cost to make its subtree consistent with a chosen
sequence of target values by depth relative to that node.

A crucial simplification:
For a node u, once we decide the desired final value of u itself, every child subtree
must be synchronized with the SAME suffix sequence for deeper levels.
Therefore, all children must be transformed into the same "pattern type" from depth +1 onward.

We represent a synchronized subtree shape by a binary trie-like signature:
- At each node, choose the node's final value (0 or 1)
- All children must share the same signature recursively
- Leaves end recursion

However, we do not need to enumerate all possible signatures explicitly.
Instead, we use bottom-up DP with memoization over subtree canonical forms.

More directly:
For each node u and each possible flip-parity p arriving from ancestors,
we compute the minimum cost to make all children produce identical synchronized forms.
This is solved by grouping children by achievable forms and choosing the best common form.

To keep the solution efficient, we canonicalize subtree forms with hashing / IDs.

This implementation uses:
1. Rooting the tree
2. Bottom-up processing
3. For each node, building the set of possible synchronized forms obtainable from that subtree,
   together with minimum cost
4. Merging children by requiring one common child form

Because each node only creates at most two forms from each chosen child form
(one for final node value 0, one for 1), and identical forms are merged by dictionary,
the total number of states remains linear.

The result is the minimum cost among all forms obtainable at the root.
*/

using System;
using System.Collections.Generic;
using System.Linq;

class Solution
{
    // We assign a unique integer ID to every canonical synchronized form.
    // A form is completely determined by:
    //   - the final value at this node (0 or 1)
    //   - the common child form ID used by all children
    // For leaves, child form ID is -1.
    //
    // Two subtrees that can be transformed into the same synchronized pattern
    // will share the same form ID.
    private readonly Dictionary<(int value, int childForm), int> _formToId = new();
    private int _nextFormId = 0;

    private int GetFormId(int value, int childForm)
    {
        var key = (value, childForm);
        if (!_formToId.TryGetValue(key, out int id))
        {
            id = _nextFormId++;
            _formToId[key] = id;
        }
        return id;
    }

    /*
    Time Complexity:
    - O(n * alpha) expected, where alpha is the average number of distinct forms per node.
    - In this canonical DP construction, total distinct forms created is O(n),
      and each edge / child contribution is processed a constant number of times on average.
    - Therefore the total expected complexity is O(n).

    Space Complexity:
    - O(n) for the rooted tree, DP dictionaries, and canonical form storage.

    Beginner-friendly summary:
    - We process the tree from leaves upward.
    - For each node, we store all synchronized "shapes" its subtree can become,
      and the minimum number of flips needed for each shape.
    - At an internal node, all children must be converted to the same child shape.
    - Then the current node can choose whether its own final value is 0 or 1,
      which determines whether we flip this node depending on the incoming ancestor parity.
    */
    public int MinimumBeaconFlips(int n, int[][] edges, int[] values)
    {
        // -----------------------------
        // Step 1: Build the undirected adjacency list.
        // Why?
        // The input tree is undirected, but the problem says the tree is rooted at node 0.
        // We first store all neighbors, then later perform a DFS/BFS from root 0
        // to determine parent/children relationships.
        // -----------------------------
        var graph = new List<int>[n];
        for (int i = 0; i < n; i++) graph[i] = new List<int>();
        foreach (var e in edges)
        {
            int a = e[0], b = e[1];
            graph[a].Add(b);
            graph[b].Add(a);
        }

        // -----------------------------
        // Step 2: Root the tree at node 0.
        // We create:
        // - parent[u]: parent of u in the rooted tree
        // - children[u]: list of children of u
        // - order: traversal order, later reversed for bottom-up DP
        //
        // Why bottom-up?
        // Because the DP state of a node depends on the DP states of its children.
        // So children must be processed first.
        // -----------------------------
        int[] parent = Enumerable.Repeat(-1, n).ToArray();
        var children = new List<int>[n];
        for (int i = 0; i < n; i++) children[i] = new List<int>();

        var order = new List<int>(n);
        var stack = new Stack<int>();
        stack.Push(0);
        parent[0] = -2; // special marker for root

        while (stack.Count > 0)
        {
            int u = stack.Pop();
            order.Add(u);

            foreach (int v in graph[u])
            {
                if (parent[v] != -1) continue;
                parent[v] = u;
                children[u].Add(v);
                stack.Push(v);
            }
        }

        parent[0] = -1;

        // -----------------------------
        // Step 3: DP storage.
        //
        // For each node u, dp[u] is a dictionary:
        //   key   = form ID representing a synchronized final pattern for subtree u
        //   value = int[2] where:
        //           value[0] = minimum cost if incoming ancestor flip parity at u is 0
        //           value[1] = minimum cost if incoming ancestor flip parity at u is 1
        //
        // What is "incoming ancestor flip parity"?
        // It is the XOR of all flips chosen on strict ancestors of u.
        // If this parity is p, then before deciding whether to flip u itself,
        // the current visible value at u is values[u] XOR p.
        //
        // Why do we need both parities?
        // Because whether flipping u is necessary to achieve final value 0 or 1
        // depends on the parity inherited from ancestors.
        // -----------------------------
        var dp = new Dictionary<int, int[]>[n];

        // Process nodes in reverse order => leaves first, root last.
        for (int idx = order.Count - 1; idx >= 0; idx--)
        {
            int u = order[idx];
            var map = new Dictionary<int, int[]>();

            // -----------------------------
            // Case A: Leaf node
            //
            // A leaf has no children, so its synchronized form is simply:
            //   (finalValue, noChildForm)
            //
            // For each possible final value f in {0,1}, we compute:
            //   cost when incoming parity is p
            //
            // If current visible value is values[u] XOR p,
            // then to make final value f:
            // - do not flip u if visible == f
            // - flip u if visible != f
            //
            // Flipping u costs 1 and changes the node value and all descendants.
            // Since leaf has no descendants, this is straightforward.
            // -----------------------------
            if (children[u].Count == 0)
            {
                for (int finalValue = 0; finalValue <= 1; finalValue++)
                {
                    int formId = GetFormId(finalValue, -1);
                    int[] cost = new int[2];

                    for (int incomingParity = 0; incomingParity <= 1; incomingParity++)
                    {
                        int visible = values[u] ^ incomingParity;
                        cost[incomingParity] = (visible == finalValue) ? 0 : 1;
                    }

                    map[formId] = cost;
                }

                dp[u] = map;
                continue;
            }

            // -----------------------------
            // Case B: Internal node
            //
            // For synchronization:
            // - all children must be transformed into the SAME child form
            //   because all nodes at each deeper depth must match globally
            //
            // So we need to consider every child form ID that ALL children can achieve.
            //
            // For a fixed common child form C:
            //   each child v contributes its minimum cost to become form C
            //   under the parity after deciding whether to flip u
            //
            // Then for node u itself, we choose finalValue in {0,1}.
            //
            // Important:
            // If incoming parity at u is p and we choose x[u] (flip or not),
            // then children receive parity pChild = p XOR x[u].
            //
            // Also finalValue at u must equal values[u] XOR p XOR x[u].
            // Therefore x[u] is uniquely determined by desired finalValue and incoming parity:
            //   x[u] = values[u] XOR p XOR finalValue
            //
            // So for each desired finalValue and incoming parity:
            // - we know whether we flip u
            // - we know the parity passed to children
            // - we can sum child costs for the chosen common child form
            //
            // The resulting form for u is:
            //   (finalValue, commonChildForm)
            // -----------------------------

            // First, count for each child form ID how many children can realize it.
            // Only form IDs achievable by every child are valid common choices.
            var frequency = new Dictionary<int, int>();

            foreach (int v in children[u])
            {
                foreach (int formId in dp[v].Keys)
                {
                    frequency.TryGetValue(formId, out int cnt);
                    frequency[formId] = cnt + 1;
                }
            }

            foreach (var kvp in frequency)
            {
                int commonChildForm = kvp.Key;
                int countChildrenSupportingThisForm = kvp.Value;

                // If not every child can become this form, we cannot use it
                // as the common synchronized child pattern.
                if (countChildrenSupportingThisForm != children[u].Count)
                    continue;

                // For this common child form, precompute:
                // sumCostIfChildrenIncomingParity0
                // sumCostIfChildrenIncomingParity1
                //
                // Why?
                // Once we decide whether to flip u, all children receive the same parity.
                // So we can sum the corresponding costs from every child.
                int sumChildCostParity0 = 0;
                int sumChildCostParity1 = 0;

                bool possible = true;
                foreach (int v in children[u])
                {
                    if (!dp[v].TryGetValue(commonChildForm, out int[] childCost))
                    {
                        possible = false;
                        break;
                    }

                    sumChildCostParity0 += childCost[0];
                    sumChildCostParity1 += childCost[1];
                }

                if (!possible) continue;

                // Now create the two possible forms for u:
                // finalValue = 0 or 1
                for (int finalValue = 0; finalValue <= 1; finalValue++)
                {
                    int formId = GetFormId(finalValue, commonChildForm);
                    int[] cost = new int[2];

                    for (int incomingParity = 0; incomingParity <= 1; incomingParity++)
                    {
                        // Determine whether we must flip u to make its final value equal finalValue.
                        int flipU = values[u] ^ incomingParity ^ finalValue;

                        // If we flip u, cost +1 and children receive toggled parity.
                        // If not, cost +0 and children receive same parity.
                        int childIncomingParity = incomingParity ^ flipU;

                        int childCostSum = childIncomingParity == 0
                            ? sumChildCostParity0
                            : sumChildCostParity1;

                        cost[incomingParity] = flipU + childCostSum;
                    }

                    // If the same form can be produced in multiple ways,
                    // keep the minimum cost for each incoming parity.
                    if (map.TryGetValue(formId, out int[] existing))
                    {
                        existing[0] = Math.Min(existing[0], cost[0]);
                        existing[1] = Math.Min(existing[1], cost[1]);
                    }
                    else
                    {
                        map[formId] = cost;
                    }
                }
            }

            dp[u] = map;
        }

        // -----------------------------
        // Step 4: The root has no ancestors, so incoming parity is 0.
        // Among all synchronized forms achievable at the root,
        // choose the minimum cost.
        // -----------------------------
        int answer = int.MaxValue;
        foreach (var kvp in dp[0])
        {
            answer = Math.Min(answer, kvp.Value[0]);
        }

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
int[] values1 = { 0, 1, 0, 1, 0 };
int result1 = solution.MinimumBeaconFlips(n1, edges1, values1);
Console.WriteLine(result1); // Expected: 1

// Example 2
int n2 = 7;
int[][] edges2 =
{
    new[] { 0, 1 },
    new[] { 0, 2 },
    new[] { 1, 3 },
    new[] { 1, 4 },
    new[] { 2, 5 },
    new[] { 2, 6 }
};
int[] values2 = { 1, 0, 1, 0, 1, 1, 0 };
int result2 = solution.MinimumBeaconFlips(n2, edges2, values2);
Console.WriteLine(result2); // Expected: 2

// Additional small sanity check
int n3 = 1;
int[][] edges3 = Array.Empty<int[]>();
int[] values3 = { 1 };
int result3 = solution.MinimumBeaconFlips(n3, edges3, values3);
Console.WriteLine(result3); // Expected: 0