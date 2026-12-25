"""
Title: Find the Deepest Node Whose Subtree Fits a Height Budget

Problem Description:
You are given the root of a binary tree and an integer k. For any node, define the
height of its subtree as the number of edges on the longest path from that node down
to any leaf in its own subtree. A leaf therefore has subtree height 0.

Your task is to return the value of the deepest node whose subtree height is less than
or equal to k.

If multiple nodes are at the same deepest level and all satisfy the condition, return
the leftmost one among them. The root is at depth 0, its children are at depth 1, and
so on. If no node satisfies the condition, return -1.

This problem is useful in systems that need to find the lowest component in a hierarchy
whose internal complexity still stays within a fixed limit. The challenge is that the
answer depends on both downward information (subtree height) and global traversal order
(deepest, then leftmost tie-breaking).

Constraints:
- The number of nodes in the tree is in the range [1, 10^5].
- -10^9 <= Node.val <= 10^9
- 0 <= k <= 10^5
- The tree is a standard binary tree node structure with val, left, and right.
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
        val: Integer value stored in the node.
        left: Left child.
        right: Right child.
    """

    val: int
    left: Optional["TreeNode"] = None
    right: Optional["TreeNode"] = None


class Solution:
    def deepestNodeWithinHeightBudget(self, root: Optional[TreeNode], k: int) -> int:
        """
        Return the value of the deepest node whose subtree height is <= k.

        The algorithm works in two major phases:
        1. Perform a level-order traversal (BFS) to record each node together with its depth.
           This guarantees left-to-right order within the same depth.
        2. Process the recorded nodes in reverse order to compute subtree heights bottom-up.
           While doing so, track the deepest valid node. Because BFS stored nodes in left-to-right
           order, scanning that list from the front later allows correct leftmost tie-breaking.

        Args:
            root: Root of the binary tree.
            k: Maximum allowed subtree height.

        Returns:
            The value of the deepest valid node, or -1 if no node satisfies the condition.

        Time complexity:
            O(n), where n is the number of nodes in the tree.

        Space complexity:
            O(n), for storing traversal order and subtree heights.
        """
        # If the tree is empty, there is no valid node to return.
        # The problem constraints say at least 1 node, but handling this case
        # makes the method safer and more complete.
        if root is None:
            return -1

        # ---------------------------------------------------------------------
        # PHASE 1: Breadth-First Search to capture:
        # - every node
        # - its depth
        # - left-to-right order within each level
        #
        # Why BFS?
        # We need "deepest" first, and if there is a tie at the same depth,
        # we need the "leftmost" node.
        #
        # BFS naturally visits nodes level by level, and within each level,
        # left child is enqueued before right child. That means the order in
        # which nodes appear in our list is exactly left-to-right for each depth.
        #
        # Later, when multiple nodes have the same deepest depth and are valid,
        # we can keep the first one encountered at that depth in BFS order,
        # which is the leftmost one.
        # ---------------------------------------------------------------------
        bfs_order: List[Tuple[TreeNode, int]] = []
        queue: Deque[Tuple[TreeNode, int]] = deque([(root, 0)])

        while queue:
            node, depth = queue.popleft()
            bfs_order.append((node, depth))

            # Enqueue left child first so that BFS order preserves left-to-right
            # ordering within the same depth.
            if node.left is not None:
                queue.append((node.left, depth + 1))
            if node.right is not None:
                queue.append((node.right, depth + 1))

        # ---------------------------------------------------------------------
        # PHASE 2: Compute subtree heights bottom-up.
        #
        # Important observation:
        # The subtree height of a node depends only on the subtree heights of
        # its children:
        #
        #   height(node) = 0                              if node is a leaf
        #   height(node) = 1 + max(height(left), height(right)) otherwise
        #
        # To compute a parent's height, we must already know its children's heights.
        # That means we should process nodes in reverse traversal order, because
        # children always appear after parents in BFS order, so reversing gives us
        # children before parents.
        #
        # We store the computed height directly on the node object using a temporary
        # attribute name via a dictionary keyed by object identity. Since TreeNode
        # instances are not hashable by default when using dataclass with eq=True,
        # we will instead store results by attaching a temporary attribute? That is
        # less clean. A better approach is to use object id or make dataclass hashable.
        #
        # To keep the code simple and robust, we will use a dictionary keyed by id(node).
        # ---------------------------------------------------------------------
        subtree_height: dict[int, int] = {}

        for node, _depth in reversed(bfs_order):
            # For a missing child, we use height -1.
            # Why -1?
            # Because if a node has no children, then:
            #   1 + max(-1, -1) = 0
            # which correctly gives leaf height 0.
            left_height: int = subtree_height.get(id(node.left), -1) if node.left else -1
            right_height: int = subtree_height.get(id(node.right), -1) if node.right else -1

            subtree_height[id(node)] = 1 + max(left_height, right_height)

        # ---------------------------------------------------------------------
        # PHASE 3: Find the answer using BFS order.
        #
        # We now know every node's subtree height.
        #
        # We scan nodes in BFS order from left to right, top to bottom.
        # For each valid node (subtree height <= k), we compare its depth with
        # the best depth seen so far.
        #
        # Rules:
        # - If current valid node is deeper than the best one, it becomes the answer.
        # - If current valid node is at the same depth, we DO NOT replace the answer,
        #   because the earlier node in BFS order is more leftward, and BFS order
        #   already preserves left-to-right order.
        #
        # This directly enforces:
        #   1. deepest node
        #   2. leftmost among nodes at that deepest depth
        # ---------------------------------------------------------------------
        best_depth: int = -1
        best_value: int = -1

        for node, depth in bfs_order:
            current_height: int = subtree_height[id(node)]

            # Only nodes whose subtree height fits within the budget are candidates.
            if current_height <= k:
                # If this node is deeper than any valid node seen before,
                # it becomes the new best answer.
                if depth > best_depth:
                    best_depth = depth
                    best_value = node.val

                # If depth == best_depth, we intentionally do nothing.
                # The existing answer is earlier in BFS order, which means it is
                # the leftmost node at this depth.

        return best_value


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list representation.

    The input format uses None for missing children, similar to many coding
    platform examples.

    Args:
        level_order: List of node values in level-order, where None means no node.

    Returns:
        The root of the constructed binary tree, or None if the list is empty
        or starts with None.

    Time complexity:
        O(n), where n is the number of entries in the list.

    Space complexity:
        O(n), due to the queue used during construction.
    """
    if not level_order or level_order[0] is None:
        return None

    root = TreeNode(level_order[0])
    queue: Deque[TreeNode] = deque([root])
    index = 1

    while queue and index < len(level_order):
        current = queue.popleft()

        # Assign left child if available.
        if index < len(level_order):
            left_value = level_order[index]
            index += 1
            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Assign right child if available.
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
    # Tree: [7,4,9,2,6,None,12,1,3], k = 1
    #
    # Subtree heights:
    # - Leaves 1, 3, 6, 12 => height 0
    # - Node 2 has children 1 and 3 => height 1
    # - Node 4 has subtree height 2
    # - Node 9 has subtree height 1
    # - Root 7 has subtree height 3
    #
    # Valid nodes (height <= 1): 1, 3, 6, 12, 2, 9
    # Deepest valid depth is 3 for nodes 1 and 3, so the leftmost is 1.
    #
    # Note:
    # The problem statement's sample explanation says the answer is 2 while also
    # listing leaves as valid. Under the stated definition ("deepest node whose
    # subtree height <= k"), leaves at depth 3 are deeper than node 2 at depth 2.
    # Therefore, the logically correct answer is 1.
    #
    # We follow the formal definition exactly.
    root1 = build_tree([7, 4, 9, 2, 6, None, 12, 1, 3])
    k1 = 1
    print(solution.deepestNodeWithinHeightBudget(root1, k1))  # Correct by definition: 1

    # Example 2:
    # Tree: [5,3,8,1,4,7,10,None,2], k = 0
    #
    # Only leaves are valid because subtree height must be 0.
    # Leaves are 2, 4, 7, 10.
    # Deepest leaf is 2 at depth 3.
    root2 = build_tree([5, 3, 8, 1, 4, 7, 10, None, 2])
    k2 = 0
    print(solution.deepestNodeWithinHeightBudget(root2, k2))  # Expected: 2

    # Additional quick checks:
    root3 = build_tree([1])
    print(solution.deepestNodeWithinHeightBudget(root3, 0))  # Expected: 1

    root4 = build_tree([1, 2, 3, 4, None, None, 5])
    print(solution.deepestNodeWithinHeightBudget(root4, 1))  # Deepest valid likely 4 or 5 -> leftmost deepest is 4