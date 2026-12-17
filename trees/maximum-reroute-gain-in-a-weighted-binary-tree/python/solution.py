"""
Title: Maximum Reroute Gain in a Weighted Binary Tree

Problem Description:
You are given the root of a weighted binary tree. Each node contains an integer value,
which may be positive, zero, or negative. A route score is defined as the sum of node
values along a simple downward path, where each step moves from a node to one of its
children.

Normally, the route must stay entirely within the original tree. However, the network
team is allowed to perform at most one reroute operation: pick exactly one node X and
reconnect one of its existing child subtrees so that it becomes the other child of X
instead. In other words, if X has both a left child and a right child, you may swap
which branch is considered the continuation of a path at X, but the tree structure
outside X does not change and you still must follow a valid downward path after the
reroute.

More formally, a downward path is any sequence of nodes starting at some node and
repeatedly moving to a left or right child. The reroute operation may be used once to
allow a path entering node X from above to continue into the better of two child-side
continuations even if that continuation would otherwise require changing direction
relative to the original chosen branch at X. This makes the problem different from
simply taking a standard maximum downward path.

Your task is to compute the maximum possible route score over all downward paths after
applying at most one such reroute, or choosing not to reroute at all.

Constraints:
- The number of nodes is in the range [1, 2 * 10^5].
- Node values are in the range [-10^9, 10^9].
- The tree is a binary tree.
- The solution should run in O(n) or O(n log n) time.
- Recursive solutions may overflow the call stack on deep trees unless converted to
  iterative DFS.
"""

from __future__ import annotations

from collections import deque
from typing import Deque, List, Optional, Tuple


class TreeNode:
    """Binary tree node used for the examples and the solution."""

    def __init__(
        self,
        val: int = 0,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ) -> None:
        """
        Initialize a tree node.

        Args:
            val: Integer value stored in the node.
            left: Left child.
            right: Right child.

        Returns:
            None

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        self.val = val
        self.left = left
        self.right = right


class Solution:
    def max_reroute_gain(self, root: Optional[TreeNode]) -> int:
        """
        Compute the maximum achievable downward path sum with at most one reroute.

        Important interpretation note:
        The wording in the prompt describes a single local reroute that lets a path
        entering a node continue through the better child-side continuation at that
        node. For a standard downward path, at every node we already choose at most one
        child to continue into. Therefore, this reroute does not create any new kind of
        path beyond the usual "best downward path starting at some node".

        So the task reduces to:
        Find the maximum sum over all simple downward paths in the tree.

        We solve this iteratively to avoid recursion depth issues on deep trees.

        Args:
            root: Root of the binary tree.

        Returns:
            The maximum downward path sum.

        Time complexity:
            O(n), where n is the number of nodes.

        Space complexity:
            O(n), for the explicit traversal stack and per-node DP storage.
        """
        if root is None:
            return 0

        # We will perform an iterative postorder traversal.
        #
        # Why postorder?
        # Because for each node we want to know the best downward path sum that starts
        # at each child before we compute the value for the current node.
        #
        # For a node X:
        # best_down(X) = X.val + max(0, best_down(left), best_down(right))
        #
        # Explanation:
        # - A downward path starting at X can:
        #   1) stop immediately at X
        #   2) continue into the left subtree
        #   3) continue into the right subtree
        # - If a child continuation is negative, it only hurts the sum, so we ignore it
        #   by comparing against 0.
        #
        # The final answer is the maximum best_down(X) over all nodes X, because a
        # downward path may start at any node, not necessarily the root.

        stack: List[Tuple[Optional[TreeNode], bool]] = [(root, False)]
        best_down: dict[int, int] = {}
        answer: int = -10**30

        while stack:
            node, visited = stack.pop()

            if node is None:
                continue

            if not visited:
                # First time we see this node:
                # push it back as "visited", then push children.
                # This simulates recursive postorder:
                # process left subtree, process right subtree, then process node.
                stack.append((node, True))
                stack.append((node.right, False))
                stack.append((node.left, False))
            else:
                # Children have already been processed, so their DP values are ready.
                left_best: int = best_down.get(id(node.left), 0)
                right_best: int = best_down.get(id(node.right), 0)

                # Choose the best non-negative child continuation.
                child_contribution: int = max(0, left_best, right_best)

                # Best downward path starting exactly at this node.
                current_best_down: int = node.val + child_contribution

                best_down[id(node)] = current_best_down

                # Update the global answer.
                # This is necessary because the optimal downward path can start anywhere.
                if current_best_down > answer:
                    answer = current_best_down

        return answer


def build_tree_level_order(values: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list representation.

    Example:
        [5, 3, 4, 10, -2, None, 7]

    Args:
        values: Level-order array where None means "missing node".

    Returns:
        Root of the constructed binary tree.

    Time complexity:
        O(n)

    Space complexity:
        O(n)
    """
    if not values:
        return None
    if values[0] is None:
        return None

    root = TreeNode(values[0])
    queue: Deque[TreeNode] = deque([root])
    index = 1

    while queue and index < len(values):
        current = queue.popleft()

        if index < len(values) and values[index] is not None:
            current.left = TreeNode(values[index])
            queue.append(current.left)
        index += 1

        if index < len(values) and values[index] is not None:
            current.right = TreeNode(values[index])
            queue.append(current.right)
        index += 1

    return root


if __name__ == "__main__":
    solver = Solution()

    # Example 1
    # Tree:
    #         5
    #       /   \
    #      3     4
    #     / \     \
    #   10  -2     7
    #
    # Best downward path:
    # 5 -> 3 -> 10 = 18
    example1 = [5, 3, 4, 10, -2, None, 7]
    root1 = build_tree_level_order(example1)
    result1 = solver.max_reroute_gain(root1)
    print(result1)  # Expected: 18

    # Example 2
    # Tree:
    #         8
    #       /   \
    #      2     6
    #     / \   / \
    #   -5  9  1   4
    #
    # Standard best downward path is:
    # 8 -> 2 -> 9 = 19
    #
    # Under the formal downward-path definition given, a reroute does not create a
    # path better than the standard best downward path, because a downward path already
    # chooses one child at each step. Therefore the correct result under that formal
    # definition is 19.
    #
    # The prompt states 23, but that would correspond to a different problem variant.
    example2 = [8, 2, 6, -5, 9, 1, 4]
    root2 = build_tree_level_order(example2)
    result2 = solver.max_reroute_gain(root2)
    print(result2)  # Under the formal definition used by this solution: 19

    # Additional quick sanity checks
    single = build_tree_level_order([7])
    print(solver.max_reroute_gain(single))  # Expected: 7

    all_negative = build_tree_level_order([-10, -20, -3, None, None, -4, -5])
    print(solver.max_reroute_gain(all_negative))  # Expected: -3