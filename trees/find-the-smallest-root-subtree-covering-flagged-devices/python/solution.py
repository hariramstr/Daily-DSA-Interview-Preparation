"""
Title: Find the Smallest Root Subtree Covering Flagged Devices

Problem Description:
You are given the root of a binary tree representing a network of devices. Each node has
a unique integer id, and some devices are marked as flagged because they require an urgent
firmware update. Your task is to return the id of the highest device that is still the
smallest subtree root containing all flagged devices.

In other words, among all nodes whose subtree contains every flagged node in the tree,
find the deepest such node. That node is the root of the smallest connected subtree that
covers all flagged devices. If exactly one device is flagged, return that device's id.
If no devices are flagged, return -1.

A subtree of a node consists of the node itself and all of its descendants. The tree is
not necessarily balanced.

You must design an algorithm that works efficiently for large trees.

Constraints:
- The number of nodes in the tree is in the range [1, 10^5].
- Node ids are unique integers in the range [1, 10^9].
- Each node has at most two children.
- The number of flagged devices is between 0 and n.
- The input guarantees that every flagged id appears in the tree.

Example 1:
Input:
root = [10,5,15,2,7,null,20]
flagged = [2,7]
Output:
5

Example 2:
Input:
root = [8,3,12,1,6,10,14,null,null,4,7]
flagged = [4,7,10]
Output:
8
"""

from __future__ import annotations

from collections import deque
from typing import Deque, List, Optional, Set, Tuple


class TreeNode:
    """Binary tree node used for the device network."""

    def __init__(
        self,
        val: int,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ) -> None:
        self.val: int = val
        self.left: Optional["TreeNode"] = left
        self.right: Optional["TreeNode"] = right


class Solution:
    def smallest_subtree_covering_flagged(
        self, root: Optional[TreeNode], flagged: List[int]
    ) -> int:
        """
        Return the id of the deepest node whose subtree contains all flagged nodes.

        This method performs an iterative postorder traversal. For every node, it computes
        how many flagged nodes exist inside that node's subtree. The first node encountered
        in postorder whose subtree count equals the total number of flagged nodes is the
        deepest node that contains them all, which is exactly the answer.

        Args:
            root: Root of the binary tree.
            flagged: List of flagged device ids.

        Returns:
            The id of the smallest subtree root containing all flagged devices,
            or -1 if no devices are flagged.

        Time complexity:
            O(n), where n is the number of nodes in the tree.

        Space complexity:
            O(n), due to the traversal stack and subtree count storage.
        """
        # If there are no flagged devices, the problem explicitly asks us to return -1.
        # We can answer immediately without traversing the tree.
        if not flagged:
            return -1

        # Converting the flagged list into a set gives O(1) average-time membership checks.
        # During traversal, we repeatedly ask:
        # "Is this node flagged?"
        # A set is the best simple structure for that purpose.
        flagged_set: Set[int] = set(flagged)

        # We will do an iterative postorder traversal instead of recursion.
        # Why iterative?
        # - The tree can have up to 100,000 nodes.
        # - A recursive DFS on a very deep tree can exceed Python's recursion limit.
        # - An explicit stack avoids that risk and is safer for large inputs.
        #
        # The stack stores pairs:
        #   (node, visited_children_flag)
        #
        # Meaning:
        # - If visited_children_flag is False:
        #     we are seeing the node for the first time, so we should schedule its children first.
        # - If visited_children_flag is True:
        #     both children have already been processed, so now we can compute this node's subtree result.
        stack: List[Tuple[Optional[TreeNode], bool]] = [(root, False)]

        # This dictionary will store:
        #   subtree_flag_count[node] = number of flagged nodes inside node's subtree
        #
        # We need child results before computing the parent result, which is why postorder is ideal.
        subtree_flag_count: dict[TreeNode, int] = {}

        # This variable will hold the answer node once found.
        # We intentionally wait until postorder processing to decide.
        answer_node: Optional[TreeNode] = None

        # Total number of flagged nodes we must cover.
        total_flagged: int = len(flagged_set)

        # Standard iterative postorder traversal.
        while stack:
            node, visited = stack.pop()

            # A null child contributes nothing and needs no work.
            if node is None:
                continue

            if not visited:
                # First time we see this node.
                # We push it back marked as "visited=True" so that after both children
                # are processed, we can compute its subtree information.
                stack.append((node, True))

                # Push right and left children for later processing.
                # The exact left/right order does not affect correctness here.
                # What matters is that children are processed before the parent.
                stack.append((node.right, False))
                stack.append((node.left, False))
            else:
                # At this point, both children have already been processed.
                # That means their subtree counts are already available in the dictionary.
                left_count: int = subtree_flag_count.get(node.left, 0)
                right_count: int = subtree_flag_count.get(node.right, 0)

                # This node contributes 1 if its own id is flagged, otherwise 0.
                self_count: int = 1 if node.val in flagged_set else 0

                # Total flagged nodes in this subtree =
                # flagged in left subtree + flagged in right subtree + flagged at this node.
                current_subtree_count: int = left_count + right_count + self_count
                subtree_flag_count[node] = current_subtree_count

                # Key idea:
                # The smallest subtree containing all flagged nodes is the deepest node
                # whose subtree count equals total_flagged.
                #
                # Because this is postorder, deeper nodes are processed before their ancestors.
                # Therefore, the FIRST node we encounter with count == total_flagged is exactly
                # the deepest valid node, which is the desired answer.
                if answer_node is None and current_subtree_count == total_flagged:
                    answer_node = node

        # The input guarantees all flagged ids appear in the tree, so if flagged is non-empty,
        # answer_node should always be found. We still keep a safe fallback.
        return answer_node.val if answer_node is not None else -1

    def build_tree_from_level_order(self, values: List[Optional[int]]) -> Optional[TreeNode]:
        """
        Build a binary tree from a level-order list representation.

        The input format matches common interview-style array tree notation:
        - values[i] is a node value or None
        - children are assigned from left to right level by level

        Args:
            values: Level-order representation of the tree.

        Returns:
            The root TreeNode, or None if the list is empty or starts with None.

        Time complexity:
            O(n), where n is the number of entries in the list.

        Space complexity:
            O(n), due to the queue used during construction.
        """
        # An empty list or a list whose first value is None represents an empty tree.
        if not values or values[0] is None:
            return None

        # Create the root from the first value.
        root: TreeNode = TreeNode(values[0])

        # Queue of nodes whose children we still need to assign.
        queue: Deque[TreeNode] = deque([root])

        # Index into the values list for reading child values.
        index: int = 1

        # Process nodes level by level.
        while queue and index < len(values):
            current: TreeNode = queue.popleft()

            # Assign left child if available.
            if index < len(values):
                left_value: Optional[int] = values[index]
                index += 1

                if left_value is not None:
                    current.left = TreeNode(left_value)
                    queue.append(current.left)

            # Assign right child if available.
            if index < len(values):
                right_value: Optional[int] = values[index]
                index += 1

                if right_value is not None:
                    current.right = TreeNode(right_value)
                    queue.append(current.right)

        return root


if __name__ == "__main__":
    solution = Solution()

    # Example 1:
    # Tree: [10,5,15,2,7,null,20]
    # Flagged: [2,7]
    # Expected answer: 5
    root1 = solution.build_tree_from_level_order([10, 5, 15, 2, 7, None, 20])
    flagged1 = [2, 7]
    result1 = solution.smallest_subtree_covering_flagged(root1, flagged1)
    print(result1)

    # Example 2:
    # Tree: [8,3,12,1,6,10,14,null,null,4,7]
    # Flagged: [4,7,10]
    # Expected answer: 8
    root2 = solution.build_tree_from_level_order([8, 3, 12, 1, 6, 10, 14, None, None, 4, 7])
    flagged2 = [4, 7, 10]
    result2 = solution.smallest_subtree_covering_flagged(root2, flagged2)
    print(result2)

    # Additional quick checks:
    # Single flagged node -> answer is that node itself.
    root3 = solution.build_tree_from_level_order([1, 2, 3, 4, 5])
    flagged3 = [5]
    result3 = solution.smallest_subtree_covering_flagged(root3, flagged3)
    print(result3)

    # No flagged nodes -> answer is -1.
    root4 = solution.build_tree_from_level_order([1, 2, 3])
    flagged4: List[int] = []
    result4 = solution.smallest_subtree_covering_flagged(root4, flagged4)
    print(result4)