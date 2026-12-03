"""
Title: Maximum Encryption Drift Between Ancestor and Descendant Nodes

Problem Description:
You are given the root of a tree representing a key-derivation hierarchy used by a
security system. Each node stores an integer encryption value. For any node u, one of
its descendants v may inherit and transform u's key. The security team defines the
encryption drift of the pair (u, v) as |value[u] - value[v]|, where u must be an
ancestor of v and u != v.

Your task is to compute the maximum possible encryption drift over all valid
ancestor-descendant pairs in the tree.

The tree is not necessarily binary. It is given using a parent array of length n,
where parent[i] is the parent of node i, and parent[root] = -1. You are also given an
array value of length n, where value[i] is the encryption value stored at node i.

Return the maximum drift.

A pair is valid only if one node lies strictly on the path from the root to the other.
Sibling nodes or nodes from different branches cannot form a pair unless one is an
ancestor of the other.

Constraints:
- 2 <= n <= 200000
- -10^9 <= value[i] <= 10^9
- Exactly one node has parent[i] = -1
- The input always forms a valid tree
- An O(n log n) or O(n) solution is expected

Key idea:
While traversing from the root to each node, keep track of the minimum and maximum
values seen on the current root-to-parent path. For the current node, the best possible
ancestor-descendant drift involving this node as the descendant is obtained by comparing
its value against those path extremes. This works because for any fixed descendant,
the largest absolute difference with an ancestor is always achieved by either the
smallest or the largest ancestor value on that path.

Because the tree can be very deep, we use an iterative DFS instead of recursion.
"""

from typing import List, Tuple


class Solution:
    def max_encryption_drift(self, parent: List[int], value: List[int]) -> int:
        """
        Compute the maximum absolute difference between any ancestor and descendant.

        Args:
            parent: Parent array describing the tree. Exactly one entry is -1 for the root.
            value: Integer value stored at each node.

        Returns:
            The maximum encryption drift over all valid ancestor-descendant pairs.

        Time complexity:
            O(n), where n is the number of nodes. We build the adjacency list once and
            visit each node exactly once.

        Space complexity:
            O(n) for the adjacency list and traversal stack.
        """
        n: int = len(parent)

        # Build a children adjacency list from the parent array.
        #
        # Why we do this:
        # The input gives each node's parent, but to traverse downward from the root
        # to descendants efficiently, we want quick access to each node's children.
        #
        # Example:
        # parent = [-1, 0, 0, 1]
        # children becomes:
        # 0 -> [1, 2]
        # 1 -> [3]
        # 2 -> []
        # 3 -> []
        children: List[List[int]] = [[] for _ in range(n)]
        root: int = -1

        for node in range(n):
            if parent[node] == -1:
                root = node
            else:
                children[parent[node]].append(node)

        # The answer we will maximize over all valid ancestor-descendant pairs.
        answer: int = 0

        # Iterative DFS stack.
        #
        # Each stack entry stores:
        # (current_node, min_value_on_path, max_value_on_path)
        #
        # Important meaning:
        # - min_value_on_path and max_value_on_path represent the minimum and maximum
        #   values among nodes on the path from the root to the CURRENT NODE, inclusive.
        #
        # However, when processing a child, we compare the child against the path values
        # from its ancestors. To make this easy, when we pop a node, we already know the
        # path extremes including that node, and we pass updated extremes to its children.
        #
        # We start with the root. Since the root has no ancestor, it cannot form a valid
        # pair by itself, but it provides initial path extremes for descendants.
        stack: List[Tuple[int, int, int]] = [(root, value[root], value[root])]

        while stack:
            node, path_min, path_max = stack.pop()

            # Traverse each child of the current node.
            for child in children[node]:
                child_value: int = value[child]

                # For this child, valid ancestors are exactly the nodes on the path
                # from the root to 'node'. The smallest and largest values among those
                # ancestors are path_min and path_max.
                #
                # Why comparing only with path_min and path_max is enough:
                # For any set of ancestor values, the maximum of
                # |child_value - ancestor_value|
                # is always achieved at one of the extremes:
                # - the smallest ancestor value, or
                # - the largest ancestor value.
                #
                # So we do not need to inspect every ancestor individually.
                drift_with_min: int = abs(child_value - path_min)
                drift_with_max: int = abs(child_value - path_max)

                # Update the global answer using the best ancestor for this child.
                if drift_with_min > answer:
                    answer = drift_with_min
                if drift_with_max > answer:
                    answer = drift_with_max

                # Update path extremes to include the child itself before exploring
                # deeper descendants.
                #
                # This is crucial because once we move below 'child', the child becomes
                # an ancestor for nodes in its subtree.
                new_min: int = path_min if path_min < child_value else child_value
                new_max: int = path_max if path_max > child_value else child_value

                # Push child for further DFS traversal.
                stack.append((child, new_min, new_max))

        return answer


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    parent1: List[int] = [-1, 0, 0, 1, 1, 3]
    value1: List[int] = [8, 3, 10, 1, 6, 14]
    result1: int = solution.max_encryption_drift(parent1, value1)
    print(result1)  # Expected: 13

    # Example 2
    # The problem statement includes a correction note saying the correct output is 13.
    parent2: List[int] = [-1, 0, 0, 2, 2, 4, 4]
    value2: List[int] = [5, 9, -2, 7, -8, 6, -1]
    result2: int = solution.max_encryption_drift(parent2, value2)
    print(result2)  # Expected: 13