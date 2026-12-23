"""
Title: Minimum Relays to Balance Every Junction Load

Problem Description:
You are given a tree with n junctions numbered from 0 to n - 1, rooted at node 0.
Each junction i has an integer load load[i], which may be positive, zero, or negative.
A positive value means the junction currently has surplus processing units, while a
negative value means it is missing units.

In one operation, you may install a relay on an edge between a node and its parent and
transfer exactly 1 unit of load across that edge in either direction. Every transferred
unit counts as one relay use.

Your goal is to redistribute load so that every junction ends with load 0.

Return the minimum total number of relay uses required to make all node loads equal to 0,
or -1 if it is impossible.

Because the network is a tree, every unit moved between two parts of the network must cross
the unique edge connecting those parts. This makes the choice of transfer amounts tightly
constrained by subtree totals.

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

Key Insight:
For any subtree, after balancing everything inside that subtree, the only remaining amount
that must cross the edge to its parent is the subtree's total sum. Therefore, the minimum
cost contributed by that parent edge is exactly the absolute value of that subtree sum.
Summing this over all non-root nodes gives the minimum total number of relay uses.

If the total sum of all loads is not 0, balancing the whole tree is impossible.
"""

from typing import List, Tuple


class Solution:
    def minimum_relays(self, n: int, edges: List[List[int]], load: List[int]) -> int:
        """
        Compute the minimum total number of relay uses needed to make every node's load zero.

        The algorithm first checks whether balancing is possible at all by verifying that
        the total sum of all loads is zero. If not, it returns -1 immediately.

        Otherwise, it performs an iterative depth-first traversal to build a parent array
        and a traversal order. Then it processes nodes in reverse order (postorder), so
        each child subtree is fully resolved before its parent. For every non-root node,
        its final subtree sum must cross the edge to its parent, contributing
        abs(subtree_sum[node]) to the answer.

        Args:
            n: Number of nodes in the tree.
            edges: Undirected edges of the tree.
            load: Integer load at each node.

        Returns:
            The minimum total number of relay uses, or -1 if impossible.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        # If the total load is not zero, there is no way to redistribute values so that
        # every node ends at exactly zero. Redistribution only moves load around; it does
        # not create or destroy load. So this is the first and most important feasibility check.
        if sum(load) != 0:
            return -1

        # Build the adjacency list representation of the tree.
        #
        # Why adjacency list?
        # - The input is a tree, so there are exactly n - 1 edges.
        # - Adjacency lists are memory-efficient for sparse graphs like trees.
        # - They allow us to traverse neighbors of each node in total O(n) time.
        graph: List[List[int]] = [[] for _ in range(n)]
        for u, v in edges:
            graph[u].append(v)
            graph[v].append(u)

        # We need a rooted-tree view with root = 0.
        # To avoid recursion depth issues for n up to 2 * 10^5, we use an iterative DFS.
        #
        # parent[node] stores the parent of each node in the rooted tree.
        # For the root, we use -1 to indicate "no parent".
        parent: List[int] = [-1] * n

        # order will store nodes in the order they are visited by DFS.
        # Later, reversing this order gives us a valid postorder-like processing sequence:
        # children before parent.
        order: List[int] = []

        # Standard iterative DFS stack starting from the root.
        stack: List[int] = [0]
        parent[0] = -1

        while stack:
            node = stack.pop()
            order.append(node)

            # Visit all neighbors. Any neighbor that is not the parent becomes a child.
            for neighbor in graph[node]:
                if neighbor == parent[node]:
                    continue
                parent[neighbor] = node
                stack.append(neighbor)

        # subtree_sum starts as a copy of the original loads.
        #
        # Interpretation:
        # subtree_sum[node] will eventually become the total net load of the entire subtree
        # rooted at node after all child contributions have been merged upward.
        #
        # Positive value:
        #   This subtree has surplus units that must be sent to the parent.
        # Negative value:
        #   This subtree needs units from the parent.
        subtree_sum: List[int] = load[:]

        # This will accumulate the minimum total number of unit transfers across edges.
        answer: int = 0

        # Process nodes in reverse DFS order so that children are handled before parents.
        #
        # Why does this work?
        # - In a tree, once all descendants of a node are processed, subtree_sum[node]
        #   correctly represents the net amount that must cross the edge to its parent.
        # - The cost on that edge is forced: exactly abs(subtree_sum[node]).
        #
        # We skip the root because it has no parent edge. If total sum is zero, the root's
        # final subtree sum will also be zero automatically.
        for node in reversed(order):
            if node == 0:
                continue

            # The amount that must cross from this subtree to its parent is exactly the
            # subtree's net sum. Every unit crossing the parent edge costs 1 relay use.
            #
            # Therefore, the minimum cost contributed by this edge is the absolute value.
            answer += abs(subtree_sum[node])

            # After paying that cost conceptually, we merge this subtree's net amount into
            # the parent. This simulates sending surplus upward or requesting deficit upward.
            p: int = parent[node]
            subtree_sum[p] += subtree_sum[node]

        # Since total sum(load) == 0, subtree_sum[0] should now be 0.
        # The computed answer is the minimum possible because each edge's required flow is
        # uniquely determined by the subtree total on one side of that edge.
        return answer

    def minRelayUses(self, n: int, edges: List[List[int]], load: List[int]) -> int:
        """
        Wrapper method matching an alternative naming style.

        Args:
            n: Number of nodes in the tree.
            edges: Undirected edges of the tree.
            load: Integer load at each node.

        Returns:
            The minimum total number of relay uses, or -1 if impossible.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        return self.minimum_relays(n, edges, load)


def run_example(n: int, edges: List[List[int]], load: List[int]) -> Tuple[int, int]:
    """
    Run one example case and return both the computed result and the expected result if known.

    This helper exists only for the demonstration block below.

    Args:
        n: Number of nodes.
        edges: Tree edges.
        load: Node loads.

    Returns:
        A tuple containing:
        - computed result
        - placeholder expected value (-10 if not supplied externally)

    Time complexity:
        O(n)

    Space complexity:
        O(n)
    """
    solution = Solution()
    result = solution.minimum_relays(n, edges, load)
    return result, -10


if __name__ == "__main__":
    # Example 1 from the prompt.
    #
    # Tree:
    #         0(-5)
    #        /    \
    #     1(0)    2(2)
    #    /   \
    #  3(1)  4(2)
    #
    # Subtree sums:
    # - node 3 => 1, so edge (1,3) contributes 1
    # - node 4 => 2, so edge (1,4) contributes 2
    # - node 2 => 2, so edge (0,2) contributes 2
    # - node 1 => 0 + 1 + 2 = 3, so edge (0,1) contributes 3
    # Total = 1 + 2 + 2 + 3 = 8
    n1 = 5
    edges1 = [[0, 1], [0, 2], [1, 3], [1, 4]]
    load1 = [-5, 0, 2, 1, 2]
    expected1 = 8

    # Example 2 from the prompt.
    #
    # Total load = 4 + (-1) + (-1) = 2 != 0
    # Impossible to balance.
    n2 = 3
    edges2 = [[0, 1], [1, 2]]
    load2 = [4, -1, -1]
    expected2 = -1

    solver = Solution()

    result1 = solver.minimum_relays(n1, edges1, load1)
    result2 = solver.minimum_relays(n2, edges2, load2)

    print("Example 1 Result:", result1)
    print("Example 1 Expected:", expected1)
    print("Example 2 Result:", result2)
    print("Example 2 Expected:", expected2)