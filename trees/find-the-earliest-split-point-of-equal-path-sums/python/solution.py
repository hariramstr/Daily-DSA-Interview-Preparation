"""
Title: Find the Earliest Split Point of Equal Path Sums

Problem Description:
You are given the root of a binary tree where each node stores an integer value.
For any root-to-leaf path, define its path sum as the sum of all node values along
that path.

A node is called a split point if:
- prefixSum(node) is the sum from the root to that node, and
- suffixBest(node) is the maximum sum from that node down to any leaf
  (including the node itself),

and the node satisfies:
    prefixSum(node) == suffixBest(node)

Return the value of the split point that appears at the smallest depth.
If there are multiple split points at the same depth, return the leftmost one
in level-order appearance. If no such node exists, return -1.

The tree can contain up to 10^5 nodes, so the solution must be efficient.
"""

from __future__ import annotations

from collections import deque
from typing import Deque, List, Optional, Tuple


class TreeNode:
    """Binary tree node."""

    def __init__(
        self,
        val: int = 0,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ) -> None:
        self.val = val
        self.left = left
        self.right = right


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list where None means missing child.

    Args:
        level_order: List representation of the tree in level-order.

    Returns:
        Root node of the constructed binary tree.

    Time complexity:
        O(n)

    Space complexity:
        O(n)
    """
    if not level_order:
        return None

    if level_order[0] is None:
        return None

    root = TreeNode(level_order[0])
    queue: Deque[TreeNode] = deque([root])
    index = 1
    n = len(level_order)

    while queue and index < n:
        node = queue.popleft()

        if index < n and level_order[index] is not None:
            node.left = TreeNode(level_order[index])
            queue.append(node.left)
        index += 1

        if index < n and level_order[index] is not None:
            node.right = TreeNode(level_order[index])
            queue.append(node.right)
        index += 1

    return root


class Solution:
    def earliestSplitPoint(self, root: Optional[TreeNode]) -> int:
        """
        Find the earliest split point in the binary tree.

        A split point is a node where:
            prefixSum(node) == suffixBest(node)

        We must return the node value of the valid node with:
        1. Smallest depth
        2. If tied, the leftmost one in level-order

        Args:
            root: Root of the binary tree.

        Returns:
            The value of the earliest split point, or -1 if none exists.

        Time complexity:
            O(n), because each node is processed a constant number of times.

        Space complexity:
            O(n), for traversal storage and per-node computed data.
        """
        if root is None:
            return -1

        # ---------------------------------------------------------------------
        # STEP 1: Compute suffixBest(node) for every node.
        #
        # suffixBest(node) means:
        #   the maximum possible sum along a path that starts at this node
        #   and goes downward to any leaf in its subtree, including this node.
        #
        # This is naturally a bottom-up value:
        # - For a leaf, suffixBest = node.val
        # - For an internal node:
        #       suffixBest = node.val + max(suffixBest(left), suffixBest(right))
        #
        # Because the tree can be very deep (up to 10^5 nodes), using recursive
        # DFS may hit Python's recursion limit. So we use an iterative postorder
        # traversal instead.
        # ---------------------------------------------------------------------
        postorder_stack: List[Tuple[TreeNode, bool]] = [(root, False)]
        suffix_best_attr = "_suffix_best"

        while postorder_stack:
            node, visited = postorder_stack.pop()

            if not visited:
                # First time we see this node:
                # push it back as visited=True so that after children are handled,
                # we can compute its suffixBest.
                postorder_stack.append((node, True))

                # Push right child first, then left child.
                # For postorder computation order, either is fine because we only
                # need children processed before parent.
                if node.right is not None:
                    postorder_stack.append((node.right, False))
                if node.left is not None:
                    postorder_stack.append((node.left, False))
            else:
                # Children have already been processed, so their suffixBest values
                # are available. Now compute this node's suffixBest.
                if node.left is None and node.right is None:
                    # Leaf node: best downward path is just itself.
                    setattr(node, suffix_best_attr, node.val)
                elif node.left is None:
                    # Only right child exists.
                    right_best = getattr(node.right, suffix_best_attr)
                    setattr(node, suffix_best_attr, node.val + right_best)
                elif node.right is None:
                    # Only left child exists.
                    left_best = getattr(node.left, suffix_best_attr)
                    setattr(node, suffix_best_attr, node.val + left_best)
                else:
                    # Both children exist: choose the better downward path.
                    left_best = getattr(node.left, suffix_best_attr)
                    right_best = getattr(node.right, suffix_best_attr)
                    setattr(node, suffix_best_attr, node.val + max(left_best, right_best))

        # ---------------------------------------------------------------------
        # STEP 2: Perform a level-order traversal (BFS) while carrying prefix sums.
        #
        # Why BFS?
        # - We need the smallest depth first.
        # - If multiple nodes at the same depth are valid, we need the leftmost
        #   one in level-order appearance.
        #
        # BFS naturally visits nodes exactly in that required priority:
        # depth by depth, left to right.
        #
        # prefixSum(node) means:
        #   sum of values from root to this node, inclusive.
        #
        # During BFS:
        # - For the root, prefixSum = root.val
        # - For a child, prefixSum(child) = prefixSum(parent) + child.val
        #
        # The first node we encounter where:
        #   prefixSum == suffixBest
        # is the correct answer.
        # ---------------------------------------------------------------------
        bfs_queue: Deque[Tuple[TreeNode, int]] = deque([(root, root.val)])

        while bfs_queue:
            node, prefix_sum = bfs_queue.popleft()
            suffix_best = getattr(node, suffix_best_attr)

            # Check whether this node is a split point.
            if prefix_sum == suffix_best:
                return node.val

            # Push children in left-to-right order so BFS preserves the required
            # leftmost tie-breaking rule.
            if node.left is not None:
                bfs_queue.append((node.left, prefix_sum + node.left.val))
            if node.right is not None:
                bfs_queue.append((node.right, prefix_sum + node.right.val))

        # If we finish BFS without finding any valid node, no split point exists.
        return -1


if __name__ == "__main__":
    # -------------------------------------------------------------------------
    # Sample input 1 from the prompt
    # -------------------------------------------------------------------------
    root1 = build_tree([5, 3, 8, 2, 1, None, 4])
    result1 = Solution().earliestSplitPoint(root1)
    print(result1)

    # -------------------------------------------------------------------------
    # Sample input 2 from the prompt
    # -------------------------------------------------------------------------
    root2 = build_tree([4, 2, 6, 2, 3, 1, 5])
    result2 = Solution().earliestSplitPoint(root2)
    print(result2)

    # -------------------------------------------------------------------------
    # Additional sanity checks
    # -------------------------------------------------------------------------
    root3 = build_tree([1])
    print(Solution().earliestSplitPoint(root3))

    root4 = build_tree([1, 2, 3])
    print(Solution().earliestSplitPoint(root4))