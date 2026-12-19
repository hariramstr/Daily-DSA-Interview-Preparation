"""
Title: Find the Smallest Ancestor Covering Deepest Sensors

Problem Description:
You are given the root of a binary tree representing a sensor network. Each node stores
a unique sensor ID. A sensor with no children is considered an endpoint sensor. Among all
endpoint sensors, some may lie at the maximum depth of the tree. Your task is to return
the sensor ID of the smallest subtree that contains all endpoint sensors at this maximum
depth. In other words, find the lowest node in the tree such that every deepest endpoint
sensor appears somewhere in its subtree.

If there is only one deepest endpoint sensor, the answer is that sensor itself. If multiple
deepest endpoint sensors exist in different branches, the answer may be one of their
ancestors. The returned node must be the lowest possible such node.

This problem should be solved efficiently for large trees. A brute-force approach that
repeatedly scans subtrees is unlikely to pass.

Constraints:
- The number of nodes in the tree is in the range [1, 100000].
- Node values are unique integers in the range [1, 10^9].
- The tree is a binary tree and may be highly unbalanced.
- You must return the value of the answer node.

Example 1:
Input: root = [7,3,11,1,5,null,13,null,null,4,6]
Output: 5

Example 2:
Input: root = [10,6,15,3,8,null,20,null,4]
Output: 4
"""

from __future__ import annotations

from collections import deque
from dataclasses import dataclass
from typing import Deque, List, Optional, Tuple


@dataclass
class TreeNode:
    """
    Basic binary tree node.

    Attributes:
        val: Unique integer value stored in the node.
        left: Left child.
        right: Right child.
    """

    val: int
    left: Optional["TreeNode"] = None
    right: Optional["TreeNode"] = None


class Solution:
    def subtree_with_all_deepest_value(self, root: Optional[TreeNode]) -> int:
        """
        Return the value of the smallest subtree root that contains all deepest leaves.

        This method uses a single post-order traversal. For every node, we compute:
        1. The maximum depth of any leaf inside its subtree
        2. The answer node for that subtree

        The key idea:
        - If the deepest leaf depth on the left is greater than on the right, then the
          answer must live entirely in the left subtree.
        - If the deepest leaf depth on the right is greater than on the left, then the
          answer must live entirely in the right subtree.
        - If both sides have the same deepest leaf depth, then this current node is the
          lowest node whose subtree contains all deepest leaves from both sides.

        Args:
            root: Root of the binary tree.

        Returns:
            The integer value of the node that is the root of the smallest subtree
            containing all deepest leaves.

        Time complexity:
            O(n), where n is the number of nodes in the tree, because each node is visited once.

        Space complexity:
            O(h), where h is the height of the tree due to recursion stack.
            In the worst case of a highly unbalanced tree, this can be O(n).
        """
        if root is None:
            raise ValueError("The tree must contain at least one node.")

        answer_node, _ = self._dfs(root, 0)
        return answer_node.val

    def _dfs(self, node: Optional[TreeNode], depth: int) -> Tuple[TreeNode, int]:
        """
        Perform post-order DFS and return the subtree answer node and deepest leaf depth.

        For a given node, this helper returns a pair:
        - answer_node: the root of the smallest subtree containing all deepest leaves
          within this node's subtree
        - deepest_depth: the absolute depth of the deepest leaf found in this subtree

        Important reasoning:
        - We use absolute depth values instead of relative heights because it makes the
          comparison very direct and easy to understand.
        - A null child contributes depth -1 conceptually, but since we only call this
          helper on real nodes, we handle leaf nodes explicitly.

        Args:
            node: Current tree node being processed.
            depth: Absolute depth of the current node from the original root.

        Returns:
            A tuple (answer_node, deepest_depth).

        Time complexity:
            O(n), across the full recursion, because each node is processed once.

        Space complexity:
            O(h) recursion stack, where h is the tree height.
        """
        # This helper is designed to be called only with a real node.
        # We keep this guard for safety and clarity.
        if node is None:
            raise ValueError("Internal DFS should not be called with None.")

        # If the current node is a leaf, then:
        # - It is itself the only deepest leaf in its subtree.
        # - The deepest leaf depth in this subtree is exactly the current depth.
        if node.left is None and node.right is None:
            return node, depth

        # We now recursively process children.
        # We will compare the deepest leaf depths coming from the left and right subtrees.
        left_result: Optional[Tuple[TreeNode, int]] = None
        right_result: Optional[Tuple[TreeNode, int]] = None

        if node.left is not None:
            left_result = self._dfs(node.left, depth + 1)

        if node.right is not None:
            right_result = self._dfs(node.right, depth + 1)

        # If only one child exists, then every deepest leaf in this subtree must lie
        # inside that existing child subtree. Therefore, we simply return that child's result.
        if left_result is None:
            return right_result  # type: ignore[return-value]

        if right_result is None:
            return left_result

        left_node, left_deepest = left_result
        right_node, right_deepest = right_result

        # Compare the deepest leaf depths from both sides.
        #
        # Case 1: Left side has deeper leaves.
        # Then all globally deepest leaves inside this subtree are entirely on the left,
        # so the answer for this subtree is exactly the left subtree's answer.
        if left_deepest > right_deepest:
            return left_node, left_deepest

        # Case 2: Right side has deeper leaves.
        # Symmetric reasoning: the answer must be entirely in the right subtree.
        if right_deepest > left_deepest:
            return right_node, right_deepest

        # Case 3: Both sides have deepest leaves at the same depth.
        # This means the deepest leaves are split across both subtrees.
        # Therefore, the current node is the LOWEST node whose subtree contains all of them.
        return node, left_deepest


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list representation.

    The input format follows the common convention:
    - Each value represents a node.
    - None means the child is missing.
    - Children are assigned left-to-right while traversing the tree level by level.

    Example:
        [7, 3, 11, 1, 5, None, 13, None, None, 4, 6]

    Args:
        level_order: List of node values in level-order, using None for missing nodes.

    Returns:
        The root TreeNode of the constructed binary tree, or None if the input is empty.

    Time complexity:
        O(n), where n is the length of the input list.

    Space complexity:
        O(n), due to the queue and created nodes.
    """
    if not level_order:
        return None

    if level_order[0] is None:
        return None

    # Create the root node from the first value.
    root = TreeNode(level_order[0])

    # Queue stores nodes whose children we still need to assign.
    queue: Deque[TreeNode] = deque([root])

    # Index points to the next value in the level-order list to consume.
    index = 1

    # Process nodes in BFS order, assigning left and right children.
    while queue and index < len(level_order):
        current = queue.popleft()

        # Assign left child if there is still input remaining.
        if index < len(level_order):
            left_value = level_order[index]
            index += 1

            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Assign right child if there is still input remaining.
        if index < len(level_order):
            right_value = level_order[index]
            index += 1

            if right_value is not None:
                current.right = TreeNode(right_value)
                queue.append(current.right)

    return root


if __name__ == "__main__":
    # Example 1:
    # Tree: [7,3,11,1,5,null,13,null,null,4,6]
    #
    # Structure:
    #         7
    #       /   \
    #      3     11
    #     / \      \
    #    1   5      13
    #       / \
    #      4   6
    #
    # Deepest leaves are 4 and 6 at the same maximum depth.
    # Their smallest covering subtree is rooted at 5.
    example_1 = [7, 3, 11, 1, 5, None, 13, None, None, 4, 6]
    root_1 = build_tree(example_1)
    result_1 = Solution().subtree_with_all_deepest_value(root_1)
    print(result_1)  # Expected: 5

    # Example 2:
    # Tree: [10,6,15,3,8,null,20,null,4]
    #
    # Structure:
    #         10
    #        /  \
    #       6    15
    #      / \     \
    #     3   8     20
    #      \
    #       4
    #
    # The only deepest leaf is 4, so the answer is 4 itself.
    example_2 = [10, 6, 15, 3, 8, None, 20, None, 4]
    root_2 = build_tree(example_2)
    result_2 = Solution().subtree_with_all_deepest_value(root_2)
    print(result_2)  # Expected: 4

    # Additional simple sanity check:
    # Single-node tree. The root is also the only deepest leaf.
    example_3 = [42]
    root_3 = build_tree(example_3)
    result_3 = Solution().subtree_with_all_deepest_value(root_3)
    print(result_3)  # Expected: 42