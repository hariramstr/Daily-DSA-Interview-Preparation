"""
Title: Find the Longest Consecutive Badge Path in a Binary Tree

Problem Description:
You are given the root of a binary tree representing badge checkpoints in a secure building.
Each node stores an integer badge number. A valid patrol chain is any downward path that
starts at some node and moves only to its children, where each next badge number is exactly
1 greater than the previous badge number.

Your task is to return the length of the longest valid patrol chain in the tree.

A path does not need to start at the root, and it does not need to end at a leaf.
The path must always move from parent to child, and you may not change direction or skip nodes.
The length of a path is the number of nodes in that path.

For example, if a node with value 7 has a child with value 8, and that child has a child
with value 9, then those three nodes form a valid chain of length 3. If a child has value
10 instead of 8, the chain is broken.

Constraints:
- The number of nodes is in the range [0, 100000].
- Node values are in the range [-1000000000, 1000000000].
- The tree is a binary tree.
- Target time complexity: O(n)

Examples:
1) root = [5,6,4,7,null,null,5]
   Output: 3
   Explanation: The longest consecutive downward path is 5 -> 6 -> 7.

2) root = [10,11,9,12,10,null,null,13]
   Output: 4
   Explanation: The longest valid chain is 10 -> 11 -> 12 -> 13.
"""

from __future__ import annotations

from collections import deque
from dataclasses import dataclass
from typing import Deque, List, Optional


@dataclass
class TreeNode:
    """
    Binary tree node.

    Args:
        val: Integer value stored in the node.
        left: Left child.
        right: Right child.
    """
    val: int
    left: Optional["TreeNode"] = None
    right: Optional["TreeNode"] = None


class Solution:
    def longestConsecutive(self, root: Optional[TreeNode]) -> int:
        """
        Return the length of the longest downward path where each child value
        is exactly 1 greater than its parent value.

        The path may start at any node, but it must always move downward
        from parent to child.

        Args:
            root: Root of the binary tree.

        Returns:
            The maximum number of nodes in any valid consecutive downward path.

        Time complexity:
            O(n), where n is the number of nodes in the tree, because each node
            is visited exactly once.

        Space complexity:
            O(h) for the recursion stack, where h is the height of the tree.
            In the worst case of a skewed tree, this can be O(n).
        """
        # If the tree is empty, there are no paths at all.
        # Therefore, the longest valid chain length is 0.
        if root is None:
            return 0

        # This variable stores the best answer found anywhere in the tree.
        # We update it while traversing the tree.
        self.best_length: int = 0

        def dfs(node: Optional[TreeNode], parent_value: int, current_length: int) -> None:
            """
            Depth-first traversal that tracks the current consecutive chain length.

            Args:
                node: Current node being processed.
                parent_value: Value of the parent node, used to check whether
                    the current node continues the consecutive pattern.
                current_length: Length of the valid chain ending at the parent
                    before processing the current node.

            Returns:
                None. Updates self.best_length in place.

            Time complexity:
                O(n), because each node is processed once.

            Space complexity:
                O(h), due to recursion depth.
            """
            # Base case:
            # If there is no node here, there is nothing to process.
            if node is None:
                return

            # Check whether the current node continues the consecutive pattern.
            # A valid continuation means:
            # current node value == parent value + 1
            #
            # If true:
            #   extend the current chain by 1
            # If false:
            #   start a new chain from this node with length 1
            #
            # Why this works:
            # A valid path can start at any node, so when the pattern breaks,
            # the best chain ending at this node is simply the node itself.
            if node.val == parent_value + 1:
                new_length: int = current_length + 1
            else:
                new_length = 1

            # Update the global best answer using the chain ending at this node.
            # This is important because the longest path may end here and may not
            # necessarily continue into either child.
            if new_length > self.best_length:
                self.best_length = new_length

            # Recurse into the left child.
            # We pass:
            # - node.val as the new parent value
            # - new_length as the chain length ending at the current node
            dfs(node.left, node.val, new_length)

            # Recurse into the right child with the same logic.
            dfs(node.right, node.val, new_length)

        # We need an initial parent value for the root call.
        # Since the root can start a path by itself, we intentionally pass a value
        # that will not match "root.val == parent_value + 1" in a meaningful way.
        # The root will therefore begin a new chain of length 1.
        #
        # Using root.val - 2 guarantees the root does not accidentally appear to
        # continue a chain, because then parent_value + 1 == root.val - 1.
        dfs(root, root.val - 2, 0)

        return self.best_length


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list representation.

    The input format follows the common convention:
    - Each list element represents a node value or None.
    - Children are assigned from left to right level by level.

    Example:
        [5, 6, 4, 7, None, None, 5]

    Args:
        level_order: List of node values in level-order, where None means
            the node is missing.

    Returns:
        The root of the constructed binary tree, or None if the list is empty.

    Time complexity:
        O(n), where n is the number of elements in the input list.

    Space complexity:
        O(n), due to the queue used during construction.
    """
    # If the input list is empty, there is no tree to build.
    if not level_order:
        return None

    # If the first value is None, the tree is empty by definition.
    if level_order[0] is None:
        return None

    # Create the root node from the first value.
    root = TreeNode(level_order[0])

    # Queue for level-order construction.
    # We store nodes whose children still need to be assigned.
    queue: Deque[TreeNode] = deque([root])

    # Index points to the next value in the level-order list that has not yet
    # been used to create a child node.
    index: int = 1

    # Continue until we either run out of parent nodes or run out of input values.
    while queue and index < len(level_order):
        current = queue.popleft()

        # Assign left child if there is still input remaining.
        if index < len(level_order):
            left_value = level_order[index]
            index += 1

            # Only create a node if the value is not None.
            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Assign right child if there is still input remaining.
        if index < len(level_order):
            right_value = level_order[index]
            index += 1

            # Only create a node if the value is not None.
            if right_value is not None:
                current.right = TreeNode(right_value)
                queue.append(current.right)

    return root


if __name__ == "__main__":
    # Create an instance of the solution class.
    solution = Solution()

    # Example 1:
    # Tree from level-order: [5, 6, 4, 7, None, None, 5]
    #
    # Structure:
    #         5
    #        / \
    #       6   4
    #      /     \
    #     7       5
    #
    # Longest valid consecutive downward path:
    # 5 -> 6 -> 7
    # Length = 3
    example_1 = [5, 6, 4, 7, None, None, 5]
    root_1 = build_tree(example_1)
    result_1 = solution.longestConsecutive(root_1)
    print("Example 1 result:", result_1)  # Expected: 3

    # Example 2:
    # Tree from level-order: [10, 11, 9, 12, 10, None, None, 13]
    #
    # Structure:
    #          10
    #         /  \
    #       11    9
    #      /  \
    #    12   10
    #   /
    # 13
    #
    # Longest valid consecutive downward path:
    # 10 -> 11 -> 12 -> 13
    # Length = 4
    example_2 = [10, 11, 9, 12, 10, None, None, 13]
    root_2 = build_tree(example_2)
    result_2 = solution.longestConsecutive(root_2)
    print("Example 2 result:", result_2)  # Expected: 4

    # Additional quick sanity checks for beginners:
    # Empty tree -> answer should be 0
    empty_tree = build_tree([])
    print("Empty tree result:", solution.longestConsecutive(empty_tree))  # Expected: 0

    # Single node tree -> answer should be 1
    single_node_tree = build_tree([42])
    print("Single node result:", solution.longestConsecutive(single_node_tree))  # Expected: 1