"""
Title: Maximum Retention Path After Closing One Division

Problem Description:
You are given a rooted company hierarchy represented as a tree with nodes numbered
from 0 to n - 1, where node 0 is the CEO. Each node i has an integer value
retention[i], which may be positive, zero, or negative, representing the net
employee retention impact contributed by that division. A root-to-leaf chain
represents one reporting path through the organization.

Management is allowed to permanently close at most one division, meaning they may
choose one node x and remove the entire subtree rooted at x. The CEO cannot be
closed. After this optional closure, consider all remaining root-to-leaf paths in
the resulting tree. Your task is to return the maximum possible sum of retention
values along any remaining root-to-leaf path.

If no closure is beneficial, you may choose not to close any division. A path must
still start at the root and end at a leaf in the remaining tree. Note that removing
a subtree can change which nodes become leaves.

Return the maximum achievable root-to-leaf retention sum after closing at most one
subtree.

Constraints:
- 2 <= n <= 2 * 10^5
- -10^9 <= retention[i] <= 10^9
- parents.length == n
- parents[0] == -1
- For i > 0, 0 <= parents[i] < n
- The input always forms a valid tree
"""

from typing import List, Tuple
import sys


class Solution:
    def max_retention_path_after_closing_one_division(
        self, parents: List[int], retention: List[int]
    ) -> int:
        """
        Compute the maximum possible root-to-leaf retention sum after removing
        at most one non-root subtree.

        The key idea is to evaluate every possible "final leaf" in the remaining tree.

        A node u can be the final leaf in exactly two ways:
        1. u was already a leaf in the original tree, and we choose not to remove
           anything on the path below it.
        2. u was originally an internal node, but we remove exactly one of its child
           subtrees, and after that removal u has no remaining children. This is only
           possible when u originally had exactly one child.

        Therefore:
        - If a node has 0 children, it is always a valid final leaf with score
          prefix_sum[u].
        - If a node has 1 child and u is not the root, we may remove that only child
          subtree, making u a leaf with score prefix_sum[u].
        - If a node has 2 or more children, removing only one subtree cannot make
          u a leaf.

        Args:
            parents: Parent array describing the rooted tree.
            retention: Retention value for each node.

        Returns:
            Maximum achievable root-to-leaf path sum after closing at most one subtree.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(parents)

        # Increase recursion limit because the tree can be a long chain of length up to 2e5.
        # A recursive DFS would otherwise risk hitting Python's default recursion depth.
        sys.setrecursionlimit(max(1_000_000, n + 10))

        # Build the children adjacency list from the parent array.
        # children[u] will store every direct child of node u.
        children: List[List[int]] = [[] for _ in range(n)]
        for node in range(1, n):
            parent: int = parents[node]
            children[parent].append(node)

        # prefix_sum[u] = sum of retention values from root (0) to node u inclusive.
        prefix_sum: List[int] = [0] * n

        # We will perform an iterative DFS to avoid recursion depth issues.
        # Each stack entry is a node to process.
        stack: List[int] = [0]
        prefix_sum[0] = retention[0]

        # best_answer will track the best valid root-to-leaf sum after at most one removal.
        # Initialize with a very small number because retention values can be negative.
        best_answer: int = -10**30

        while stack:
            u: int = stack.pop()

            # Count children once because we use it multiple times.
            child_count: int = len(children[u])

            # Case 1:
            # If u is an original leaf, then without removing anything,
            # the path root -> ... -> u is a valid remaining root-to-leaf path.
            if child_count == 0:
                if prefix_sum[u] > best_answer:
                    best_answer = prefix_sum[u]

            # Case 2:
            # If u has exactly one child, then by removing that single child subtree,
            # u becomes a leaf in the remaining tree.
            #
            # Important restriction:
            # - The CEO/root cannot be closed, but removing a child of the root is allowed.
            # - We are removing the subtree rooted at the child, not u itself.
            # - Therefore this is valid for any node u, including the root, as long as
            #   the removed subtree root is not 0. Since the child is never 0, it is valid.
            #
            # After that removal, the path root -> ... -> u becomes a remaining root-to-leaf path.
            if child_count == 1:
                if prefix_sum[u] > best_answer:
                    best_answer = prefix_sum[u]

            # Continue DFS to children, computing their prefix sums.
            for v in children[u]:
                prefix_sum[v] = prefix_sum[u] + retention[v]
                stack.append(v)

        return best_answer

    def solve(self, parents: List[int], retention: List[int]) -> int:
        """
        Wrapper method matching a simple interview-style API.

        Args:
            parents: Parent array of the rooted tree.
            retention: Retention values for each node.

        Returns:
            Maximum achievable root-to-leaf retention sum after at most one subtree removal.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        return self.max_retention_path_after_closing_one_division(parents, retention)


def run_example(parents: List[int], retention: List[int]) -> Tuple[List[int], List[int], int]:
    """
    Run one example case and return the inputs together with the computed answer.

    Args:
        parents: Parent array.
        retention: Retention values.

    Returns:
        Tuple containing (parents, retention, answer).

    Time complexity:
        O(n)

    Space complexity:
        O(n)
    """
    solution = Solution()
    answer = solution.solve(parents, retention)
    return parents, retention, answer


if __name__ == "__main__":
    # Example 1 from the prompt.
    parents1 = [-1, 0, 0, 1, 1, 2]
    retention1 = [5, -4, 3, 10, -100, 7]
    _, _, result1 = run_example(parents1, retention1)
    print(result1)  # Expected: 15

    # Example 2 from the prompt.
    parents2 = [-1, 0, 1, 2, 2, 0]
    retention2 = [8, 5, -20, 30, -1, 4]
    _, _, result2 = run_example(parents2, retention2)
    print(result2)  # Expected: 13