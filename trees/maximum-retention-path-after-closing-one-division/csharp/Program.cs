/*
Title: Maximum Retention Path After Closing One Division

Problem Description:
You are given a rooted company hierarchy represented as a tree with nodes numbered from 0 to n - 1, where node 0 is the CEO. Each node i has an integer value retention[i], which may be positive, zero, or negative, representing the net employee retention impact contributed by that division. A root-to-leaf chain represents one reporting path through the organization.

Management is allowed to permanently close at most one division, meaning they may choose one node x and remove the entire subtree rooted at x. The CEO cannot be closed. After this optional closure, consider all remaining root-to-leaf paths in the resulting tree. Your task is to return the maximum possible sum of retention values along any remaining root-to-leaf path.

If no closure is beneficial, you may choose not to close any division. A path must still start at the root and end at a leaf in the remaining tree. Note that removing a subtree can change which nodes become leaves.

Return the maximum achievable root-to-leaf retention sum after closing at most one subtree.

Constraints:
- 2 <= n <= 2 * 10^5
- -10^9 <= retention[i] <= 10^9
- parents.length == n
- parents[0] == -1
- For i > 0, 0 <= parents[i] < n
- The input always forms a valid tree

Examples:
1)
parents = [-1,0,0,1,1,2]
retention = [5,-4,3,10,-100,7]
Output: 15

2)
parents = [-1,0,1,2,2,0]
retention = [8,5,-20,30,-1,4]
Output: 13
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    High-level idea:
    We want the best root-to-leaf sum after removing at most one subtree.

    A very important observation:
    After removing one subtree rooted at x, every remaining root-to-leaf path must avoid x's subtree.
    So the answer for removing x is simply:
        "the maximum original root-to-leaf path sum among leaves that are NOT inside subtree(x)"
    plus one special case:
        if x is the only child of its parent (or more generally, if after removing x the parent loses all children),
        then some ancestor can become a new leaf. In particular, the parent of x may become a leaf if x was its last child.
        That means we must also consider newly-created leaf paths.

    A clean dynamic programming formulation:
    For each node u, compute:
      1) down[u] = best root-to-leaf sum inside u's current subtree, starting at u.
         This is the standard "best downward path to a leaf".
      2) bestClose[u] = best root-to-leaf sum achievable inside subtree(u), assuming we may close at most one subtree
         somewhere inside subtree(u), but we are NOT allowed to close u itself.
         This value is defined for the path segment starting at u.

    Then the final answer is bestClose[0], because the CEO/root cannot be closed.

    Transition details:
    - If u is a leaf:
        down[u] = retention[u]
        bestClose[u] = retention[u]
      because there is no child subtree to close.

    - If u has children:
        Without any closure, the best path is:
            down[u] = retention[u] + max(down[child])

        With at most one closure somewhere below u, there are two possibilities:
        A) We do not use the closure in the chosen child branch:
            retention[u] + max(down[child])
        B) We use the closure inside one chosen child subtree:
            retention[u] + max(bestClose[child])

        But there is one more crucial possibility:
        C) We close one entire child subtree of u itself.
           If after closing that child, u still has at least one remaining child,
           then the path continues through the best remaining child:
               retention[u] + max(down[otherChild])
           If the closed child was u's only child, then u becomes a leaf:
               retention[u]

        We can compute this efficiently if we know, among children of u:
           - the largest down[child]
           - the second largest down[child]
        Then for each child c, "best remaining child after removing c" is:
           - second largest if c had the largest
           - otherwise largest
        If no remaining child exists, the result is just retention[u].

    This gives a linear-time tree DP.
    */
    public long MaximumRetentionPathAfterClosingOneDivision(int[] parents, int[] retention)
    {
        int n = parents.Length;

        // Build adjacency list of children.
        // We store the rooted tree exactly as given by the parent array.
        var children = new List<int>[n];
        for (int i = 0; i < n; i++)
        {
            children[i] = new List<int>();
        }

        for (int i = 1; i < n; i++)
        {
            children[parents[i]].Add(i);
        }

        // We need a postorder traversal so that every child is processed before its parent.
        // Because n can be as large as 200,000, using recursive DFS is risky in C#
        // due to possible stack overflow. So we do an iterative DFS and then process
        // nodes in reverse visitation order.
        var order = new int[n];
        int orderCount = 0;

        var stack = new Stack<int>();
        stack.Push(0);

        while (stack.Count > 0)
        {
            int u = stack.Pop();
            order[orderCount++] = u;

            foreach (int v in children[u])
            {
                stack.Push(v);
            }
        }

        // DP arrays:
        // down[u]     = best sum from u down to some leaf in u's subtree, with no closure.
        // bestClose[u]= best sum from u down to some leaf in u's subtree, with at most one closure
        //               somewhere strictly below or among u's children, but not closing u itself.
        var down = new long[n];
        var bestClose = new long[n];

        // Process in reverse order => children first, then parent.
        for (int idx = n - 1; idx >= 0; idx--)
        {
            int u = order[idx];

            // If u has no children, it is already a leaf.
            // There is no subtree below it to close, so both values are just its own retention.
            if (children[u].Count == 0)
            {
                down[u] = retention[u];
                bestClose[u] = retention[u];
                continue;
            }

            // We will scan all children once and collect:
            // 1) best and second-best down[child] values
            //    These are needed to simulate "close one direct child subtree"
            //    and then continue through the best remaining child.
            // 2) best bestClose[child] value
            //    This is needed to simulate "use the one allowed closure somewhere inside one child subtree".
            long maxDown1 = long.MinValue;   // largest down among children
            long maxDown2 = long.MinValue;   // second largest down among children
            int childWithMaxDown1 = -1;

            long maxBestCloseChild = long.MinValue;

            foreach (int v in children[u])
            {
                // Update top two down values.
                if (down[v] > maxDown1)
                {
                    maxDown2 = maxDown1;
                    maxDown1 = down[v];
                    childWithMaxDown1 = v;
                }
                else if (down[v] > maxDown2)
                {
                    maxDown2 = down[v];
                }

                // Track the best child branch if the closure is used somewhere inside that child subtree.
                if (bestClose[v] > maxBestCloseChild)
                {
                    maxBestCloseChild = bestClose[v];
                }
            }

            // Case 1: no closure at all in u's chosen branch.
            down[u] = (long)retention[u] + maxDown1;

            // Start bestClose[u] with the possibility of not using any closure.
            long answerForU = down[u];

            // Case 2: use the closure somewhere inside one child subtree,
            // then continue along that child's best achievable path.
            answerForU = Math.Max(answerForU, (long)retention[u] + maxBestCloseChild);

            // Case 3: close one direct child subtree of u.
            // For each child c, after removing c:
            //   - if some other child remains, continue through the best remaining child
            //   - otherwise u itself becomes a leaf
            foreach (int c in children[u])
            {
                long bestRemainingChildDown;

                // If c was the child contributing the largest down value,
                // then after removing c we must fall back to the second largest.
                // Otherwise the largest still remains available.
                if (c == childWithMaxDown1)
                {
                    bestRemainingChildDown = maxDown2;
                }
                else
                {
                    bestRemainingChildDown = maxDown1;
                }

                long candidate;

                // If no child remains after removing c, then u becomes a leaf.
                if (bestRemainingChildDown == long.MinValue)
                {
                    candidate = retention[u];
                }
                else
                {
                    candidate = (long)retention[u] + bestRemainingChildDown;
                }

                if (candidate > answerForU)
                {
                    answerForU = candidate;
                }
            }

            bestClose[u] = answerForU;
        }

        return bestClose[0];
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] parents1 = { -1, 0, 0, 1, 1, 2 };
int[] retention1 = { 5, -4, 3, 10, -100, 7 };
long result1 = solution.MaximumRetentionPathAfterClosingOneDivision(parents1, retention1);
Console.WriteLine(result1); // Expected: 15

// Example 2
int[] parents2 = { -1, 0, 1, 2, 2, 0 };
int[] retention2 = { 8, 5, -20, 30, -1, 4 };
long result2 = solution.MaximumRetentionPathAfterClosingOneDivision(parents2, retention2);
Console.WriteLine(result2); // Expected: 13