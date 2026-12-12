"""
Title: Minimum Beacon Flips to Synchronize Root Paths

Problem Description:
You are given a rooted tree with nodes labeled from 0 to n - 1, rooted at node 0.
Each node contains a beacon state represented by either 0 or 1.

You may perform the following operation any number of times:
- choose any node u
- flip every beacon in the subtree of u
  (changing 0 to 1 and 1 to 0 for u and all of its descendants)

A tree is considered synchronized if, for every leaf node, the sequence of beacon
states along the path from the root to that leaf is identical.

Equivalently:
- for every depth d,
- among all nodes that appear on some root-to-leaf path at depth d,
- all such nodes must have the same final beacon state.

Return the minimum number of subtree flips required to make the tree synchronized.

Constraints:
- 1 <= n <= 2 * 10^5
- edges.length == n - 1
- values[i] is 0 or 1
- The input graph is a valid tree
"""

from typing import List, Tuple
import sys


class Solution:
    def min_beacon_flips(self, n: int, edges: List[List[int]], values: List[int]) -> int:
        """
        Compute the minimum number of subtree flips needed so that all root-to-leaf
        paths have identical beacon values at every depth where nodes exist.

        Key idea:
        We process the rooted tree bottom-up with dynamic programming.

        For each node u, we compute:
        - the "shape signature" of its subtree, meaning the structure of depths below u
          ignoring beacon values
        - dp[u][p][b]:
            minimum flips needed inside subtree u so that:
            1) the subtree becomes synchronized
            2) the total number of flips chosen on the path from the root to the parent
               of u has parity p (0 = even, 1 = odd)
            3) the final value of node u becomes b

        Why this works:
        - A flip at an ancestor toggles every node below it, so only the parity of
          ancestor flips matters.
        - For synchronization, all children of a node must themselves become synchronized
          and, additionally, all children whose subtrees reach the same next depth must
          start with the same value at their roots.
        - Children with different subtree shapes can never be compared at deeper levels,
          so they can be optimized independently after matching the current depth.

        Args:
            n: Number of nodes.
            edges: Undirected tree edges.
            values: Initial beacon values for each node.

        Returns:
            Minimum number of subtree flips.

        Time complexity:
            O(n log n) in practice due to sorting child signatures for canonicalization.
            The DP itself is O(n).

        Space complexity:
            O(n)
        """
        if n == 1:
            return 0

        sys.setrecursionlimit(1_000_000)

        # ---------------------------------------------------------------------
        # Step 1: Build adjacency list for the undirected tree.
        #
        # We root the tree at node 0, so later we will run a DFS to determine:
        # - parent of each node
        # - children of each node
        #
        # Adjacency list is the standard memory-efficient representation for trees.
        # ---------------------------------------------------------------------
        graph: List[List[int]] = [[] for _ in range(n)]
        for a, b in edges:
            graph[a].append(b)
            graph[b].append(a)

        # ---------------------------------------------------------------------
        # Step 2: Root the tree at node 0 and produce a traversal order.
        #
        # We use an iterative DFS to avoid recursion depth issues while building
        # parent/children relationships.
        #
        # "order" will store nodes in DFS visitation order.
        # Later, processing reversed(order) gives a bottom-up traversal, which is
        # exactly what tree DP needs.
        # ---------------------------------------------------------------------
        parent: List[int] = [-1] * n
        children: List[List[int]] = [[] for _ in range(n)]
        order: List[int] = [0]
        parent[0] = 0

        for u in order:
            for v in graph[u]:
                if v == parent[u]:
                    continue
                parent[v] = u
                children[u].append(v)
                order.append(v)

        # ---------------------------------------------------------------------
        # Step 3: Prepare storage for subtree shape signatures and DP values.
        #
        # Signature:
        #   Two subtrees have the same signature if they have the same rooted shape.
        #   We assign a small integer ID to each distinct shape.
        #
        # Why shape matters:
        #   Synchronization compares values depth-by-depth only where nodes exist.
        #   Therefore, among children of a node, only children whose subtree shapes
        #   are identical must agree at all deeper levels in the same way.
        #
        # DP state:
        #   dp0[u][b] means dp[u][p=0][b]
        #   dp1[u][b] means dp[u][p=1][b]
        #
        # Each is a length-2 list indexed by final root value b in {0,1}.
        # ---------------------------------------------------------------------
        signature_of: List[int] = [0] * n
        dp0: List[List[int]] = [[0, 0] for _ in range(n)]
        dp1: List[List[int]] = [[0, 0] for _ in range(n)]

        # Map canonical child-signature tuple -> unique signature id.
        signature_id = {}
        next_signature = 0

        INF = 10**18

        # ---------------------------------------------------------------------
        # Step 4: Bottom-up DP.
        #
        # For every node u:
        #   A) compute its subtree shape signature
        #   B) compute the minimum cost to make its subtree synchronized under each
        #      incoming ancestor-flip parity and each desired final value at u
        #
        # Let's explain the DP carefully.
        #
        # Suppose the parity of flips above u is p.
        # Then before deciding whether to flip at u, the current visible value at u is:
        #   values[u] XOR p
        #
        # We have two choices:
        #   1) do not flip at u
        #      - cost +0
        #      - final value at u = values[u] XOR p
        #      - children receive parity p
        #
        #   2) flip at u
        #      - cost +1
        #      - final value at u = values[u] XOR p XOR 1
        #      - children receive parity p XOR 1
        #
        # Once the final value at u is fixed, all children must be transformed into
        # synchronized subtrees under the chosen outgoing parity.
        #
        # Additional requirement:
        #   At depth 1 below u, all children must have the same final root value,
        #   because all those child nodes lie at the same depth in root-to-leaf paths.
        #
        # But deeper comparisons only happen among children with the same subtree shape.
        # So for each group of children having the same shape signature, we can choose
        # independently whether that group's child-root value should be 0 or 1, and pay
        # the cheaper total cost for that group.
        #
        # For a leaf:
        #   There are no children, so the subtree is automatically synchronized.
        # ---------------------------------------------------------------------
        for u in reversed(order):
            # -------------------------------------------------------------
            # 4A. Compute canonical shape signature of subtree rooted at u.
            #
            # The shape of a leaf is represented by the empty tuple ().
            # The shape of an internal node is the sorted tuple of its children's
            # shape signatures.
            #
            # Sorting is necessary because child order in a tree is irrelevant.
            # -------------------------------------------------------------
            child_sigs = [signature_of[v] for v in children[u]]
            child_sigs.sort()
            key = tuple(child_sigs)
            if key not in signature_id:
                signature_id[key] = next_signature
                next_signature += 1
            signature_of[u] = signature_id[key]

            # -------------------------------------------------------------
            # 4B. Group children by subtree shape signature.
            #
            # For each group, all children in that group must end with the same
            # child-root value, because their deeper levels are comparable.
            #
            # Example:
            #   If two children have identical shapes, then at every depth below u
            #   where one has nodes, the other also has nodes. So synchronization
            #   requires them to match depth-by-depth.
            #
            #   If two children have different shapes, they may stop at different
            #   depths, so their deeper values are not globally constrained against
            #   each other beyond the current child-root depth.
            # -------------------------------------------------------------
            groups = {}
            for v in children[u]:
                sig = signature_of[v]
                groups.setdefault(sig, []).append(v)

            # -------------------------------------------------------------
            # 4C. Evaluate both possible incoming parities p = 0 and p = 1.
            #
            # For each p, we consider:
            #   - no flip at u
            #   - flip at u
            #
            # and compute the resulting cost for final root value 0 or 1.
            # -------------------------------------------------------------
            for p in (0, 1):
                current_value = values[u] ^ p

                # -------------------------
                # Option 1: do not flip at u
                # -------------------------
                out_parity_no_flip = p
                cost_children_no_flip = 0

                # For each shape-group of children:
                # choose whether all children in that group should end with root value 0
                # or root value 1, whichever is cheaper.
                for nodes in groups.values():
                    total_if_zero = 0
                    total_if_one = 0
                    for v in nodes:
                        if out_parity_no_flip == 0:
                            total_if_zero += dp0[v][0]
                            total_if_one += dp0[v][1]
                        else:
                            total_if_zero += dp1[v][0]
                            total_if_one += dp1[v][1]
                    cost_children_no_flip += min(total_if_zero, total_if_one)

                # The final value at u is exactly current_value if we do not flip.
                no_flip_result = [INF, INF]
                no_flip_result[current_value] = cost_children_no_flip

                # -------------------------
                # Option 2: flip at u
                # -------------------------
                out_parity_flip = p ^ 1
                cost_children_flip = 1  # pay 1 for flipping subtree rooted at u

                for nodes in groups.values():
                    total_if_zero = 0
                    total_if_one = 0
                    for v in nodes:
                        if out_parity_flip == 0:
                            total_if_zero += dp0[v][0]
                            total_if_one += dp0[v][1]
                        else:
                            total_if_zero += dp1[v][0]
                            total_if_one += dp1[v][1]
                    cost_children_flip += min(total_if_zero, total_if_one)

                flipped_value = current_value ^ 1
                flip_result = [INF, INF]
                flip_result[flipped_value] = cost_children_flip

                # ---------------------------------------------------------
                # Combine the two options.
                #
                # For each desired final value b at node u, keep the cheaper of:
                # - achieving b without flipping u
                # - achieving b by flipping u
                # ---------------------------------------------------------
                best_for_p = [
                    min(no_flip_result[0], flip_result[0]),
                    min(no_flip_result[1], flip_result[1]),
                ]

                if p == 0:
                    dp0[u] = best_for_p
                else:
                    dp1[u] = best_for_p

        # ---------------------------------------------------------------------
        # Step 5: Root has no ancestors, so incoming parity is 0.
        #
        # We do not care whether the final root value is 0 or 1; either is allowed.
        # We only need the minimum total number of flips.
        # ---------------------------------------------------------------------
        return min(dp0[0][0], dp0[0][1])


def run_example(n: int, edges: List[List[int]], values: List[int]) -> int:
    """
    Helper function to run one example.

    Args:
        n: Number of nodes.
        edges: Tree edges.
        values: Initial beacon values.

    Returns:
        Minimum number of flips for the example.

    Time complexity:
        Same as Solution.min_beacon_flips.

    Space complexity:
        Same as Solution.min_beacon_flips.
    """
    solver = Solution()
    return solver.min_beacon_flips(n, edges, values)


if __name__ == "__main__":
    # Example 1
    n1 = 5
    edges1 = [[0, 1], [0, 2], [1, 3], [1, 4]]
    values1 = [0, 1, 0, 1, 0]
    result1 = run_example(n1, edges1, values1)
    print(result1)  # Expected: 1

    # Example 2
    n2 = 7
    edges2 = [[0, 1], [0, 2], [1, 3], [1, 4], [2, 5], [2, 6]]
    values2 = [1, 0, 1, 0, 1, 1, 0]
    result2 = run_example(n2, edges2, values2)
    print(result2)  # Expected: 2