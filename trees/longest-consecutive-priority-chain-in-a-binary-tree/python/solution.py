"""
Title: Longest Consecutive Priority Chain in a Binary Tree
Difficulty: Medium
Topic: Trees

Problem Description:
You are given the root of a binary tree representing a hierarchy of tasks. Each node
contains an integer priority value. A valid priority chain is any path that moves only
between parent and child nodes, where the priority values change by exactly 1 at every
step. The path may be strictly increasing, strictly decreasing, or it may first increase
and then decrease (or first decrease and then increase) as long as every adjacent pair
differs by exactly 1. The path does not need to start at the root, and it does not need
to end at a leaf. However, it must be a simple path, so you cannot visit the same node
more than once.

Return the length of the longest valid priority chain in the tree.

Example 1:
Input: root = [5,4,6,3,null,null,7]
Output: 5
Explanation: The path 3 -> 4 -> 5 -> 6 -> 7 is valid because each adjacent pair differs
by exactly 1. Its length is 5.

Example 2:
Input: root = [8,7,9,6,8,null,10]
Output: 4
Explanation: One longest valid path is 6 -> 7 -> 8 -> 9. Although there is also a 10
connected to 9, the node with value 8 on the left and the node with value 10 on the right
cannot both be used in a single simple chain through the root unless every step remains
consecutive. The maximum valid length is 4.

Constraints:
- The number of nodes in the tree is in the range [1, 100000].
- Node values are in the range [-1000000000, 1000000000].
- The tree is a binary tree.
- Your solution should run in O(n) time.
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
        """
        Initialize a binary tree node.

        Args:
            val: Integer value stored in the node.
            left: Left child node.
            right: Right child node.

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
    def longest_consecutive_priority_chain(self, root: Optional[TreeNode]) -> int:
        """
        Compute the length of the longest valid consecutive path in a binary tree.

        A valid path can go from child to parent to child, as long as every adjacent
        pair differs by exactly 1. This means the best path may pass through a node
        by combining:
        - a decreasing chain from one side into the node, and
        - an increasing chain from the node out to the other side,
        or the reverse orientation when viewed from one endpoint to the other.

        The key idea:
        For every node, compute two values:
        1. inc: longest downward path starting at this node where values increase by 1
           at each step (node -> child where child.val == node.val + 1)
        2. dec: longest downward path starting at this node where values decrease by 1
           at each step (node -> child where child.val == node.val - 1)

        Then the best path passing through this node is:
            inc + dec - 1
        We subtract 1 because the current node is counted in both chains.

        Args:
            root: Root of the binary tree.

        Returns:
            Length of the longest valid consecutive priority chain.

        Time complexity:
            O(n), because each node is processed exactly once.

        Space complexity:
            O(h) for recursion stack, where h is the tree height.
            In the worst case of a skewed tree, this can be O(n).
        """
        # If the tree is empty, there is no path.
        if root is None:
            return 0

        # This variable stores the best answer found anywhere in the tree.
        # We update it while processing each node.
        self.best: int = 0

        def dfs(node: Optional[TreeNode]) -> Tuple[int, int]:
            """
            Depth-first search that returns the longest increasing and decreasing
            downward consecutive chains starting from the current node.

            Args:
                node: Current tree node.

            Returns:
                A tuple (inc, dec):
                - inc: longest downward chain starting at node where each next value
                  is exactly +1
                - dec: longest downward chain starting at node where each next value
                  is exactly -1

            Time complexity:
                O(size of subtree rooted at node), and overall O(n) across the tree.

            Space complexity:
                O(h) recursion stack, where h is the subtree height.
            """
            # Base case:
            # An empty node contributes no chain.
            if node is None:
                return 0, 0

            # Recursively solve left and right subtrees first.
            # This is post-order traversal: children are processed before parent.
            left_inc, left_dec = dfs(node.left)
            right_inc, right_dec = dfs(node.right)

            # Every node by itself forms a valid chain of length 1.
            # We will try to extend these values using children if possible.
            inc: int = 1
            dec: int = 1

            # -----------------------------
            # Process the left child
            # -----------------------------
            if node.left is not None:
                # If left child is exactly one greater than current node,
                # then current node can start an increasing chain through left child.
                #
                # Example:
                #   node = 5, left = 6
                #   Then 5 -> 6 is increasing by exactly 1.
                if node.left.val == node.val + 1:
                    inc = max(inc, 1 + left_inc)

                # If left child is exactly one smaller than current node,
                # then current node can start a decreasing chain through left child.
                #
                # Example:
                #   node = 5, left = 4
                #   Then 5 -> 4 is decreasing by exactly 1.
                if node.left.val == node.val - 1:
                    dec = max(dec, 1 + left_dec)

            # -----------------------------
            # Process the right child
            # -----------------------------
            if node.right is not None:
                # Same logic as above, but for the right child.
                if node.right.val == node.val + 1:
                    inc = max(inc, 1 + right_inc)

                if node.right.val == node.val - 1:
                    dec = max(dec, 1 + right_dec)

            # At this point:
            # - inc is the best increasing downward chain starting at this node
            # - dec is the best decreasing downward chain starting at this node
            #
            # Why can we combine them?
            # Because a valid simple path may come from one side into this node
            # and then leave through the other side.
            #
            # Example:
            #   3 -> 4 -> 5 -> 6 -> 7
            # At node 5:
            #   dec might represent 5 -> 4 -> 3
            #   inc might represent 5 -> 6 -> 7
            # Combined path length = dec + inc - 1
            #
            # We subtract 1 because node 5 is counted in both chains.
            self.best = max(self.best, inc + dec - 1)

            # Return the two chain lengths to the parent so the parent can decide
            # whether this node can extend its own increasing or decreasing chain.
            return inc, dec

        # Run DFS from the root to fill self.best.
        dfs(root)

        # Final answer is the best path found anywhere in the tree.
        return self.best


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list representation.

    The input format uses None for missing children, similar to common interview
    and platform representations.

    Example:
        [5, 4, 6, 3, None, None, 7]

    Builds:
            5
           / \
          4   6
         /     \
        3       7

    Args:
        level_order: List of node values in level-order, using None for missing nodes.

    Returns:
        Root of the constructed binary tree.

    Time complexity:
        O(n), where n is the number of list entries.

    Space complexity:
        O(n), due to the queue used during construction.
    """
    if not level_order:
        return None

    if level_order[0] is None:
        return None

    root = TreeNode(level_order[0])
    queue: Deque[TreeNode] = deque([root])
    index: int = 1

    while queue and index < len(level_order):
        current = queue.popleft()

        if index < len(level_order):
            left_value = level_order[index]
            index += 1
            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        if index < len(level_order):
            right_value = level_order[index]
            index += 1
            if right_value is not None:
                current.right = TreeNode(right_value)
                queue.append(current.right)

    return root


if __name__ == "__main__":
    solution = Solution()

    # Example 1:
    # Tree: [5,4,6,3,None,None,7]
    # Valid longest path: 3 -> 4 -> 5 -> 6 -> 7
    # Expected output: 5
    root1 = build_tree([5, 4, 6, 3, None, None, 7])
    result1 = solution.longest_consecutive_priority_chain(root1)
    print("Example 1 Output:", result1)

    # Example 2:
    # Tree: [8,7,9,6,8,None,10]
    # One longest valid path: 6 -> 7 -> 8 -> 9
    # Expected output: 4
    root2 = build_tree([8, 7, 9, 6, 8, None, 10])
    result2 = solution.longest_consecutive_priority_chain(root2)
    print("Example 2 Output:", result2)

    # Additional small sanity check:
    # Single node tree has longest chain length 1.
    root3 = build_tree([42])
    result3 = solution.longest_consecutive_priority_chain(root3)
    print("Single Node Output:", result3)