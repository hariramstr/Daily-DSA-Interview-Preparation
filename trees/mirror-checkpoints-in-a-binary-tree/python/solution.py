"""
Title: Mirror Checkpoints in a Binary Tree

Problem Description:
You are given the root of a binary tree representing checkpoints in a facility.
A checkpoint is called a mirror checkpoint if it has both a left child and a
right child, and the values stored in those two children are equal.

Your task is to return the number of mirror checkpoints in the tree.

Important clarification:
- Only the immediate children of a node matter.
- We do not compare entire subtrees.
- We do not compare a node with siblings elsewhere in the tree.
- If a node has only one child or no children, it cannot be a mirror checkpoint.

Constraints:
- The number of nodes in the tree is in the range [0, 1000].
- Node values are integers in the range [-1000, 1000].
- The tree may be empty.

Examples:
1) root = [5,3,3,1,2,2,1]
   The root has children 3 and 3, so it counts.
   The left child has children 1 and 2, so it does not count.
   The right child has children 2 and 1, so it does not count.
   Total = 1

2) root = [4,7,7,6,6,null,6]
   The root has children 7 and 7, so it counts.
   The left child has children 6 and 6, so it counts.
   The right child has only one child, so it does not count.
   Total = 2
"""

from __future__ import annotations

from collections import deque
from typing import Deque, List, Optional


class TreeNode:
    """Binary tree node.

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

    def __init__(
        self,
        val: int = 0,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ) -> None:
        self.val: int = val
        self.left: Optional["TreeNode"] = left
        self.right: Optional["TreeNode"] = right


class Solution:
    def count_mirror_checkpoints(self, root: Optional[TreeNode]) -> int:
        """Count nodes whose immediate left and right children both exist and have equal values.

        Args:
            root: Root of the binary tree.

        Returns:
            The number of mirror checkpoints in the tree.

        Time complexity:
            O(n), where n is the number of nodes in the tree, because each node
            is visited exactly once.

        Space complexity:
            O(h) for the recursive call stack, where h is the height of the tree.
            In the worst case of a skewed tree, this can be O(n).
        """

        # If the tree is empty, there are no nodes to inspect,
        # so the answer must be 0 immediately.
        if root is None:
            return 0

        def dfs(node: Optional[TreeNode]) -> int:
            """Depth-first traversal that counts mirror checkpoints in the subtree.

            Args:
                node: Current node being processed.

            Returns:
                Number of mirror checkpoints in the subtree rooted at `node`.

            Time complexity:
                O(k), where k is the number of nodes in this subtree.

            Space complexity:
                O(h), where h is the height of this subtree due to recursion.
            """

            # Base case:
            # If the current node does not exist, there is nothing to count.
            if node is None:
                return 0

            # Start with 0 for the current node.
            # We will increase this by 1 only if:
            # 1) left child exists
            # 2) right child exists
            # 3) left child's value == right child's value
            current_count: int = 0

            # We check only the immediate children, exactly as the problem requires.
            # We do NOT compare deeper descendants or subtree structure.
            if node.left is not None and node.right is not None:
                # If both children exist and their values match,
                # then this node is a mirror checkpoint.
                if node.left.val == node.right.val:
                    current_count = 1

            # Recursively count valid nodes in the left subtree.
            left_count: int = dfs(node.left)

            # Recursively count valid nodes in the right subtree.
            right_count: int = dfs(node.right)

            # Total for this subtree is:
            # count at current node + count from left subtree + count from right subtree
            return current_count + left_count + right_count

        return dfs(root)


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """Build a binary tree from a level-order list representation.

    This helper interprets the input list like common coding platform tree input:
    - Each value represents a node in level-order.
    - `None` means that position has no node.

    Args:
        level_order: List of node values in level-order form.

    Returns:
        Root node of the constructed binary tree, or None if the list is empty
        or starts with None.

    Time complexity:
        O(n), where n is the length of the input list.

    Space complexity:
        O(n), due to the queue used during construction.
    """

    # If the input list is empty, there is no tree to build.
    if not level_order:
        return None

    # If the first value is None, the root does not exist.
    if level_order[0] is None:
        return None

    # Create the root node from the first value.
    root: TreeNode = TreeNode(level_order[0])

    # Queue stores nodes whose children we still need to assign.
    queue: Deque[TreeNode] = deque([root])

    # Index points to the next value in the level-order list to process.
    index: int = 1

    # Continue while there are parent nodes waiting in the queue
    # and there are still values left in the input list.
    while queue and index < len(level_order):
        # Take the next parent node from the front of the queue.
        current: TreeNode = queue.popleft()

        # Assign left child if there is a value available.
        if index < len(level_order):
            left_value: Optional[int] = level_order[index]
            index += 1

            # Only create a node if the value is not None.
            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Assign right child if there is a value available.
        if index < len(level_order):
            right_value: Optional[int] = level_order[index]
            index += 1

            # Only create a node if the value is not None.
            if right_value is not None:
                current.right = TreeNode(right_value)
                queue.append(current.right)

    return root


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the prompt:
    # Tree: [5,3,3,1,2,2,1]
    # Root has children 3 and 3 -> counts as 1
    # Left child has children 1 and 2 -> not equal
    # Right child has children 2 and 1 -> not equal
    # Total should be 1
    example_1: List[Optional[int]] = [5, 3, 3, 1, 2, 2, 1]
    root_1: Optional[TreeNode] = build_tree(example_1)
    result_1: int = solution.count_mirror_checkpoints(root_1)
    print("Example 1 result:", result_1)  # Expected: 1

    # Example 2 from the prompt:
    # Tree: [4,7,7,6,6,None,6]
    # Root has children 7 and 7 -> counts as 1
    # Left child has children 6 and 6 -> counts as 1
    # Right child has only one child -> does not count
    # Total should be 2
    example_2: List[Optional[int]] = [4, 7, 7, 6, 6, None, 6]
    root_2: Optional[TreeNode] = build_tree(example_2)
    result_2: int = solution.count_mirror_checkpoints(root_2)
    print("Example 2 result:", result_2)  # Expected: 2

    # Additional simple checks for beginners:
    empty_tree: List[Optional[int]] = []
    root_3: Optional[TreeNode] = build_tree(empty_tree)
    result_3: int = solution.count_mirror_checkpoints(root_3)
    print("Empty tree result:", result_3)  # Expected: 0

    single_node_tree: List[Optional[int]] = [10]
    root_4: Optional[TreeNode] = build_tree(single_node_tree)
    result_4: int = solution.count_mirror_checkpoints(root_4)
    print("Single node result:", result_4)  # Expected: 0