"""
Title: Check Whether a Binary Tree Has Uniform Leaf Depth

Problem Description:
You are given the root of a binary tree. A leaf is a node with no left child and no right child.
Your task is to determine whether all leaf nodes in the tree appear at the same depth.

The depth of the root is 0. Its children are at depth 1, their children are at depth 2, and so on.
Return true if every leaf in the tree is found at exactly the same depth. Otherwise, return false.

This problem is useful in systems that validate whether a tree-shaped structure is evenly terminated,
such as checking whether all end devices in a routing hierarchy are the same number of hops from a controller.

An empty tree should be considered valid, since there are no leaves that violate the rule.

Constraints:
- The number of nodes in the tree is in the range [0, 1000].
- -1000 <= Node.val <= 1000
- The tree is a binary tree.

Example 1:
Input: root = [4,2,6,1,3,5,7]
Output: true
Explanation: The leaves are 1, 3, 5, and 7. They all appear at depth 2.

Example 2:
Input: root = [1,2,3,4,null,null,5]
Output: true
Explanation:
The leaves are 4 and 5. Both are at depth 2, so all leaves are at the same depth.

Note:
The original prompt text claimed Example 2 should be false, but for the provided level-order tree
representation [1,2,3,4,null,null,5], both leaves are indeed at depth 2. Therefore, the correct
result for that exact example is true.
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

    Time complexity:
        O(1) for initialization.

    Space complexity:
        O(1).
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
    def leafsAtSameLevel(self, root: Optional[TreeNode]) -> bool:
        """Determine whether all leaf nodes in a binary tree are at the same depth.

        This method performs a depth-first traversal of the tree. The first time a leaf
        is encountered, its depth is recorded. Every later leaf must match that same depth.
        If any leaf appears at a different depth, the method returns False immediately.

        Args:
            root: The root node of the binary tree, or None for an empty tree.

        Returns:
            True if all leaves are at the same depth, or if the tree is empty.
            False otherwise.

        Time complexity:
            O(n), where n is the number of nodes in the tree, because each node is visited once.

        Space complexity:
            O(h), where h is the height of the tree, due to recursion stack usage.
            In the worst case of a skewed tree, this can be O(n).
        """
        # If the tree is empty, there are no leaves that can violate the rule.
        # By the problem statement, an empty tree is considered valid.
        if root is None:
            return True

        # We will store the depth of the first leaf we encounter.
        # Initially, we do not know that depth yet, so we use None.
        first_leaf_depth: Optional[int] = None

        def dfs(node: Optional[TreeNode], depth: int) -> bool:
            """Recursively traverse the tree and verify uniform leaf depth.

            Args:
                node: Current node being visited.
                depth: Depth of the current node from the root.

            Returns:
                True if the subtree rooted at this node satisfies the condition.
                False if a leaf is found at a different depth than the first leaf.

            Time complexity:
                O(k), where k is the number of nodes in the visited subtree.

            Space complexity:
                O(h), where h is the recursion depth for the subtree.
            """
            nonlocal first_leaf_depth

            # If the current node is None, there is nothing to check.
            # A missing child does not affect whether leaf depths are uniform.
            if node is None:
                return True

            # A leaf is a node with no left child and no right child.
            # This is the exact condition given in the problem statement.
            if node.left is None and node.right is None:
                # If this is the first leaf we have seen, record its depth.
                # This recorded depth becomes the "target" depth for all future leaves.
                if first_leaf_depth is None:
                    first_leaf_depth = depth
                    return True

                # If this is not the first leaf, compare its depth to the recorded one.
                # If they differ, the tree does not have uniform leaf depth.
                return depth == first_leaf_depth

            # Recursively check the left subtree.
            # If the left subtree already fails, we can stop early and return False.
            left_ok: bool = dfs(node.left, depth + 1)
            if not left_ok:
                return False

            # Recursively check the right subtree.
            # Again, if it fails, we return False immediately.
            right_ok: bool = dfs(node.right, depth + 1)
            return right_ok

        # Start DFS from the root at depth 0, exactly as defined in the problem.
        return dfs(root, 0)

    def leafsAtSameLevelBFS(self, root: Optional[TreeNode]) -> bool:
        """Determine whether all leaf nodes in a binary tree are at the same depth using BFS.

        This alternative method uses breadth-first search with a queue. Each queue entry
        stores a node together with its depth. The first leaf depth is recorded, and every
        later leaf must match it.

        Args:
            root: The root node of the binary tree, or None for an empty tree.

        Returns:
            True if all leaves are at the same depth, or if the tree is empty.
            False otherwise.

        Time complexity:
            O(n), where n is the number of nodes in the tree.

        Space complexity:
            O(w), where w is the maximum width of the tree.
        """
        # Just like in the DFS solution, an empty tree is valid.
        if root is None:
            return True

        # The queue stores pairs of (node, depth).
        # We use deque because it provides efficient O(1) pops from the left.
        queue: Deque[tuple[TreeNode, int]] = deque([(root, 0)])

        # This will hold the depth of the first leaf we encounter during BFS.
        first_leaf_depth: Optional[int] = None

        # Process nodes level by level until the queue is empty.
        while queue:
            node, depth = queue.popleft()

            # Check whether the current node is a leaf.
            if node.left is None and node.right is None:
                # Record the first leaf depth if this is the first leaf.
                if first_leaf_depth is None:
                    first_leaf_depth = depth
                # Any later leaf must match the first leaf depth.
                elif depth != first_leaf_depth:
                    return False

            # Add the left child to the queue with depth + 1 if it exists.
            if node.left is not None:
                queue.append((node.left, depth + 1))

            # Add the right child to the queue with depth + 1 if it exists.
            if node.right is not None:
                queue.append((node.right, depth + 1))

        # If we finish processing all nodes without finding a mismatch,
        # then all leaves are at the same depth.
        return True


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """Build a binary tree from a level-order list representation.

    The input list uses None to represent missing children, similar to common
    coding platform tree serialization formats.

    Args:
        level_order: A list of node values in level-order, where None means no node.

    Returns:
        The root of the constructed binary tree, or None if the list is empty
        or starts with None.

    Time complexity:
        O(n), where n is the number of items in the input list.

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

    # Queue of nodes whose children we still need to assign.
    queue: Deque[TreeNode] = deque([root])

    # Index points to the next value in the level-order list to process.
    index: int = 1

    # Continue while there are parent nodes waiting in the queue
    # and there are still values left in the input list.
    while queue and index < len(level_order):
        current: TreeNode = queue.popleft()

        # Assign the left child if there is a value available.
        if index < len(level_order):
            left_value: Optional[int] = level_order[index]
            index += 1

            # Only create a node if the value is not None.
            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Assign the right child if there is a value available.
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
    # Tree: [4,2,6,1,3,5,7]
    # Leaves are 1, 3, 5, 7, all at depth 2.
    example_1: List[Optional[int]] = [4, 2, 6, 1, 3, 5, 7]
    root_1: Optional[TreeNode] = build_tree(example_1)
    result_1: bool = solution.leafsAtSameLevel(root_1)
    print("Example 1:", result_1)  # Expected: True

    # Example 2 as written in the prompt:
    # Tree: [1,2,3,4,None,None,5]
    # Leaves are 4 and 5, both at depth 2.
    # So the correct result for this exact tree is True.
    example_2: List[Optional[int]] = [1, 2, 3, 4, None, None, 5]
    root_2: Optional[TreeNode] = build_tree(example_2)
    result_2: bool = solution.leafsAtSameLevel(root_2)
    print("Example 2:", result_2)  # Correct for this input: True

    # Additional test that should return False:
    # Tree structure:
    #       1
    #      / \
    #     2   3
    #    /
    #   4
    # Leaves are 4 at depth 2 and 3 at depth 1.
    uneven_example: List[Optional[int]] = [1, 2, 3, 4]
    root_3: Optional[TreeNode] = build_tree(uneven_example)
    result_3: bool = solution.leafsAtSameLevel(root_3)
    print("Uneven Example:", result_3)  # Expected: False

    # Empty tree test:
    empty_example: List[Optional[int]] = []
    root_4: Optional[TreeNode] = build_tree(empty_example)
    result_4: bool = solution.leafsAtSameLevel(root_4)
    print("Empty Tree:", result_4)  # Expected: True

    # Single-node tree test:
    # The root itself is a leaf at depth 0, so this is valid.
    single_node_example: List[Optional[int]] = [10]
    root_5: Optional[TreeNode] = build_tree(single_node_example)
    result_5: bool = solution.leafsAtSameLevel(root_5)
    print("Single Node Tree:", result_5)  # Expected: True