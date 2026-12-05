"""
Title: Maximum Delay Between Ancestor and Descendant Checkpoints

Problem Description:
You are given the root of a tree representing a hierarchy of monitoring checkpoints
in a distributed system. Each node stores an integer timestamp indicating when that
checkpoint most recently reported status. A checkpoint A is considered an ancestor
of checkpoint B if A lies on the path from the root to B, and A and B may be the
same node.

Define the delay of a pair (A, B) as abs(A.timestamp - B.timestamp), where A is an
ancestor of B. Your task is to return the maximum possible delay among all valid
ancestor-descendant pairs in the tree.

The tree is not necessarily balanced, and timestamps may be negative, repeated, or
very large. A correct solution should take advantage of the ancestor relationship
rather than comparing every pair of nodes.

Implement a function that returns a single integer: the largest absolute difference
between the timestamp of any node and the timestamp of any of its ancestors.

Constraints:
- The number of nodes in the tree is in the range [1, 100000].
- -10^9 <= timestamp <= 10^9.
- The tree can be binary or general depending on the language-specific node
  definition, but it will always be a valid rooted tree.
- An O(n) solution is expected.

Example 1:
Input: root = [8,3,10,1,6,null,14,null,null,4,7,13]
Output: 7

Example 2:
Input: root = [5,1,9,-4,3,7,12]
Output: 9

Note:
If the tree has only one node, the answer is 0 because the only valid pair is the
node with itself. A common interview approach is to carry the minimum and maximum
timestamp seen so far on the current root-to-node path and update the best answer
at each step.
"""

from __future__ import annotations

from collections import deque
from typing import Deque, List, Optional, Tuple


class TreeNode:
    """Binary tree node used for the sample runnable program."""

    def __init__(
        self,
        val: int = 0,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ) -> None:
        """
        Initialize a tree node.

        Args:
            val: Integer timestamp stored at this node.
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
    def max_ancestor_diff(self, root: Optional[TreeNode]) -> int:
        """
        Return the maximum absolute difference between a node and any of its ancestors.

        The key idea is to walk from the root down to every node while carrying:
        1. The minimum value seen so far on the current root-to-node path
        2. The maximum value seen so far on the current root-to-node path

        For the current node, the best ancestor-based difference is always captured by
        comparing the node's value against those path extremes. This works because any
        ancestor value lies between the path minimum and path maximum, so the largest
        possible absolute difference must involve one of those extremes.

        Args:
            root: Root of the binary tree.

        Returns:
            The largest absolute difference between any node and any ancestor.

        Time complexity:
            O(n), where n is the number of nodes, because each node is processed once.

        Space complexity:
            O(h) for the recursion stack, where h is the tree height.
            In the worst case of a skewed tree, h can be O(n).
        """
        # Defensive handling for an empty tree.
        # The problem guarantees at least one node, but writing safe code is good practice.
        if root is None:
            return 0

        def dfs(node: Optional[TreeNode], path_min: int, path_max: int) -> int:
            """
            Depth-first search that computes the best answer inside a subtree.

            Args:
                node: Current node being processed.
                path_min: Minimum value seen from the root down to the parent/current path.
                path_max: Maximum value seen from the root down to the parent/current path.

            Returns:
                Maximum ancestor-descendant absolute difference found in this subtree.

            Time complexity:
                O(k), where k is the number of nodes in this subtree.

            Space complexity:
                O(h), where h is the height of this subtree due to recursion.
            """
            # Base case:
            # If there is no node, there is no pair to evaluate in this branch.
            if node is None:
                return 0

            # For the current node, any ancestor is represented by values already included
            # in path_min and path_max. Therefore, the largest difference involving this
            # node and one of its ancestors is simply the larger of:
            # - distance to the smallest ancestor value seen so far
            # - distance to the largest ancestor value seen so far
            current_best = max(abs(node.val - path_min), abs(node.val - path_max))

            # Update the path extremes so children know the full range of ancestor values
            # available on their root-to-child path.
            new_min = min(path_min, node.val)
            new_max = max(path_max, node.val)

            # Recurse into both children.
            # Each child receives the updated min/max that now include the current node,
            # because the current node becomes an ancestor of all nodes below it.
            left_best = dfs(node.left, new_min, new_max)
            right_best = dfs(node.right, new_min, new_max)

            # The answer for this subtree is the best among:
            # - a pair ending at the current node
            # - any best pair found in the left subtree
            # - any best pair found in the right subtree
            return max(current_best, left_best, right_best)

        # Start DFS with the root value as both the minimum and maximum on the path.
        # This correctly makes the root's own difference 0, since the root can pair with itself.
        return dfs(root, root.val, root.val)


def build_tree_from_level_order(values: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list representation.

    This helper is included so the file is fully runnable. It supports inputs like:
    [8, 3, 10, 1, 6, None, 14, None, None, 4, 7, 13]

    Args:
        values: Level-order list where None means "no node here".

    Returns:
        Root of the constructed binary tree, or None if the list is empty.

    Time complexity:
        O(n), where n is the number of list entries.

    Space complexity:
        O(n), due to the queue and created nodes.
    """
    # If the input list is empty, there is no tree to build.
    if not values:
        return None

    # If the first value is None, the tree is empty by definition.
    if values[0] is None:
        return None

    # Create the root node from the first value.
    root = TreeNode(values[0])

    # Queue stores nodes whose children we still need to assign.
    queue: Deque[TreeNode] = deque([root])

    # Index points to the next value in the level-order list.
    index = 1

    # Process nodes in breadth-first order.
    while queue and index < len(values):
        current = queue.popleft()

        # Assign left child if there is still input remaining.
        if index < len(values):
            left_value = values[index]
            index += 1

            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Assign right child if there is still input remaining.
        if index < len(values):
            right_value = values[index]
            index += 1

            if right_value is not None:
                current.right = TreeNode(right_value)
                queue.append(current.right)

    return root


if __name__ == "__main__":
    # Create a Solution instance once and reuse it for all examples.
    solution = Solution()

    # Example 1 from the problem statement:
    # Tree:
    #         8
    #       /   \
    #      3     10
    #     / \      \
    #    1   6      14
    #       / \     /
    #      4   7   13
    #
    # Expected answer: 7
    # One optimal pair is ancestor 8 and descendant 1 -> |8 - 1| = 7
    example_1 = [8, 3, 10, 1, 6, None, 14, None, None, 4, 7, 13]
    root_1 = build_tree_from_level_order(example_1)
    result_1 = solution.max_ancestor_diff(root_1)
    print("Example 1 result:", result_1)  # Expected: 7

    # Example 2 from the problem statement:
    # Tree:
    #         5
    #       /   \
    #      1     9
    #     / \   / \
    #   -4  3  7  12
    #
    # Expected answer: 9
    # One optimal pair is ancestor 5 and descendant -4 -> |5 - (-4)| = 9
    example_2 = [5, 1, 9, -4, 3, 7, 12]
    root_2 = build_tree_from_level_order(example_2)
    result_2 = solution.max_ancestor_diff(root_2)
    print("Example 2 result:", result_2)  # Expected: 9

    # Additional edge case:
    # Single-node tree. The only valid pair is the node with itself.
    # Expected answer: 0
    example_3 = [42]
    root_3 = build_tree_from_level_order(example_3)
    result_3 = solution.max_ancestor_diff(root_3)
    print("Single-node result:", result_3)  # Expected: 0