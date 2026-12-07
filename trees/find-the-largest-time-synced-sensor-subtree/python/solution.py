"""
Title: Find the Largest Time-Synced Sensor Subtree

Problem Description:
You are given the root of a binary tree representing a hierarchy of sensor hubs.
Each node stores an integer timestamp indicating the last time that hub successfully
synchronized with the network.

A subtree is considered time-synced if, for every node inside that subtree, all
timestamps in its left subtree are strictly smaller than the node's timestamp, and
all timestamps in its right subtree are strictly greater than the node's timestamp.
In other words, the subtree must satisfy the binary search tree (BST) property.

Your task is to return the size of the largest time-synced subtree in the given tree.
The size of a subtree is the number of nodes it contains. A single node is always
considered a time-synced subtree.

This problem is useful in systems that need to detect the largest valid ordered region
inside partially corrupted hierarchical data. Note that the full tree itself may or may
not be time-synced, and valid subtrees can appear anywhere in the tree.

Constraints:
- The number of nodes in the tree is in the range [1, 10^5].
- Node values are in the range [-10^9, 10^9].
- The tree is binary and may be highly unbalanced.
- An O(n) solution is expected.

Example 1:
Input: root = [10,5,15,1,8,null,7]
Output: 3

Explanation:
The subtree rooted at 5 with nodes [5,1,8] is a valid time-synced subtree of size 3.
The whole tree is not valid because 7 is in the right subtree of 10 but is smaller than 10.

Example 2:
Input: root = [25,18,50,19,20,35,60]
Output: 3

Explanation:
The left subtree is not valid because 19 is greater than 18 but appears in its left child
position. The right subtree rooted at 50 with children 35 and 60 is a valid time-synced
subtree of size 3, which is the largest valid subtree.
"""

from __future__ import annotations

from collections import deque
from dataclasses import dataclass
from typing import Deque, List, Optional, Tuple


class TreeNode:
    """Binary tree node used to represent a sensor hub."""

    def __init__(
        self,
        val: int = 0,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ) -> None:
        self.val: int = val
        self.left: Optional["TreeNode"] = left
        self.right: Optional["TreeNode"] = right


@dataclass
class SubtreeInfo:
    """
    Stores all information needed to decide whether a subtree is a valid BST.

    Fields:
        is_bst: Whether the subtree rooted at the current node is a valid BST.
        size: Number of nodes in the subtree if it is a BST; otherwise 0.
        min_val: Minimum value inside the subtree.
        max_val: Maximum value inside the subtree.
    """

    is_bst: bool
    size: int
    min_val: int
    max_val: int


class Solution:
    def largestBSTSubtree(self, root: Optional[TreeNode]) -> int:
        """
        Return the size of the largest subtree that satisfies the BST property.

        The algorithm performs a post-order traversal:
        - First solve the left subtree
        - Then solve the right subtree
        - Then decide whether the current node can be the root of a BST

        This order is important because whether the current subtree is a BST depends
        entirely on information from both children:
        - Is the left subtree a BST?
        - Is the right subtree a BST?
        - Is the largest value in the left subtree smaller than the current value?
        - Is the smallest value in the right subtree greater than the current value?

        Args:
            root: The root of the binary tree.

        Returns:
            The size of the largest BST subtree.

        Time complexity:
            O(n), where n is the number of nodes, because each node is processed once.

        Space complexity:
            O(h), where h is the height of the tree due to recursion stack.
            In the worst case of a highly unbalanced tree, this can be O(n).
        """
        # This variable stores the best answer found anywhere in the tree.
        # We update it whenever we discover a valid BST subtree.
        self.best_size: int = 0

        def dfs(node: Optional[TreeNode]) -> SubtreeInfo:
            """
            Perform post-order traversal and return BST-related information
            for the subtree rooted at the given node.

            Args:
                node: Current tree node being processed.

            Returns:
                A SubtreeInfo object describing whether the subtree is a BST,
                its size if valid, and its minimum/maximum values.

            Time complexity:
                O(1) work per node, so overall O(n) across the full traversal.

            Space complexity:
                O(h) recursion stack, where h is the tree height.
            """
            # Base case:
            # An empty subtree is considered a valid BST.
            #
            # Why?
            # Because it helps the parent node combine results cleanly.
            # For example, if a node has no left child, then there is no value on the left
            # that could violate the BST rule. So we treat the empty subtree as:
            # - a valid BST
            # - size 0
            # - min = +infinity
            # - max = -infinity
            #
            # These extreme values are chosen carefully:
            # - left.max_val < node.val will always be true when left is empty
            # - node.val < right.min_val will always be true when right is empty
            if node is None:
                return SubtreeInfo(
                    is_bst=True,
                    size=0,
                    min_val=float("inf"),
                    max_val=float("-inf"),
                )

            # Recursively gather information from the left subtree.
            left_info: SubtreeInfo = dfs(node.left)

            # Recursively gather information from the right subtree.
            right_info: SubtreeInfo = dfs(node.right)

            # Now determine whether the current node can form a valid BST
            # together with its left and right subtrees.
            #
            # The subtree rooted at 'node' is a BST if and only if:
            # 1. The left subtree itself is a BST
            # 2. The right subtree itself is a BST
            # 3. Every value in the left subtree is smaller than node.val
            #    We only need left_info.max_val for this because if the left subtree
            #    is a BST, its maximum value summarizes the strongest constraint.
            # 4. Every value in the right subtree is greater than node.val
            #    We only need right_info.min_val for the same reason.
            if (
                left_info.is_bst
                and right_info.is_bst
                and left_info.max_val < node.val < right_info.min_val
            ):
                # The current subtree is a valid BST.
                #
                # Its size is:
                # size(left BST) + size(right BST) + 1 for the current node.
                current_size: int = left_info.size + right_info.size + 1

                # Update the global best answer if this BST is the largest seen so far.
                self.best_size = max(self.best_size, current_size)

                # Compute the minimum value in the current subtree.
                #
                # If the left subtree exists, its minimum may be the subtree minimum.
                # Otherwise, the current node's value is the minimum.
                current_min: int = min(left_info.min_val, node.val)

                # Compute the maximum value in the current subtree.
                #
                # If the right subtree exists, its maximum may be the subtree maximum.
                # Otherwise, the current node's value is the maximum.
                current_max: int = max(right_info.max_val, node.val)

                return SubtreeInfo(
                    is_bst=True,
                    size=current_size,
                    min_val=current_min,
                    max_val=current_max,
                )

            # If we reach here, the current subtree is NOT a BST.
            #
            # Important design choice:
            # We return is_bst=False so that any ancestor trying to include this subtree
            # will immediately know it cannot form a larger BST through this node.
            #
            # The exact min/max values do not matter anymore because ancestors must reject
            # this subtree based on is_bst=False alone. Still, we return placeholder values.
            return SubtreeInfo(
                is_bst=False,
                size=0,
                min_val=0,
                max_val=0,
            )

        # Run the post-order traversal starting from the root.
        dfs(root)

        # After processing the entire tree, best_size holds the answer.
        return self.best_size


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list representation.

    The input format follows the common interview/LeetCode style:
    - Each list element represents a node value in breadth-first order
    - None means that the corresponding child is missing

    Example:
        [10, 5, 15, 1, 8, None, 7]

    Builds:
            10
           /  \
          5    15
         / \     \
        1   8     7

    Args:
        level_order: List of node values in level-order, using None for missing nodes.

    Returns:
        The root of the constructed binary tree, or None if the input is empty.

    Time complexity:
        O(n), where n is the number of list elements.

    Space complexity:
        O(n), for the queue and created nodes.
    """
    # If the input list is empty, there is no tree to build.
    if not level_order:
        return None

    # If the first value is None, the tree is empty by definition.
    if level_order[0] is None:
        return None

    # Create the root node from the first value.
    root: TreeNode = TreeNode(level_order[0])

    # Use a queue to assign children level by level.
    queue: Deque[TreeNode] = deque([root])

    # Index points to the next value in the level_order list that still needs processing.
    index: int = 1

    # Process nodes in BFS order until we run out of parents or input values.
    while queue and index < len(level_order):
        current: TreeNode = queue.popleft()

        # Assign left child if there is a remaining value.
        if index < len(level_order):
            left_value: Optional[int] = level_order[index]
            index += 1

            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Assign right child if there is a remaining value.
        if index < len(level_order):
            right_value: Optional[int] = level_order[index]
            index += 1

            if right_value is not None:
                current.right = TreeNode(right_value)
                queue.append(current.right)

    return root


def print_test_result(values: List[Optional[int]], expected: int) -> None:
    """
    Build a tree from the given list, run the solution, and print the result.

    Args:
        values: Level-order representation of the tree.
        expected: Expected answer for verification.

    Returns:
        None

    Time complexity:
        O(n), dominated by tree construction and traversal.

    Space complexity:
        O(n), for the tree and traversal structures.
    """
    root: Optional[TreeNode] = build_tree(values)
    solution: Solution = Solution()
    result: int = solution.largestBSTSubtree(root)
    print(f"Input: {values}")
    print(f"Output: {result}")
    print(f"Expected: {expected}")
    print(f"Match: {result == expected}")
    print("-" * 50)


if __name__ == "__main__":
    # Example 1 from the problem statement:
    #
    # Tree:
    #         10
    #        /  \
    #       5    15
    #      / \     \
    #     1   8     7
    #
    # Valid BST subtree:
    #       5
    #      / \
    #     1   8
    #
    # Size = 3
    example_1: List[Optional[int]] = [10, 5, 15, 1, 8, None, 7]
    print_test_result(example_1, 3)

    # Example 2 from the problem statement:
    #
    # Tree:
    #         25
    #        /  \
    #      18    50
    #     / \    / \
    #   19  20  35 60
    #
    # Left subtree rooted at 18 is invalid because 19 is on the left of 18
    # but is greater than 18.
    #
    # Right subtree rooted at 50:
    #       50
    #      /  \
    #     35  60
    #
    # This is a valid BST of size 3.
    example_2: List[Optional[int]] = [25, 18, 50, 19, 20, 35, 60]
    print_test_result(example_2, 3)

    # Additional beginner-friendly sanity checks.

    # Single node tree: always a BST of size 1.
    example_3: List[Optional[int]] = [42]
    print_test_result(example_3, 1)

    # Entire tree is already a BST.
    example_4: List[Optional[int]] = [4, 2, 6, 1, 3, 5, 7]
    print_test_result(example_4, 7)

    # Tree where the largest BST is a leaf or small subtree.
    example_5: List[Optional[int]] = [5, 4, 6, None, None, 3, 7]
    print_test_result(example_5, 3)