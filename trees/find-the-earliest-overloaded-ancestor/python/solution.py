"""
Title: Find the Earliest Overloaded Ancestor

Problem Description:
You are given the root of a binary tree representing a hierarchy of processing units
in a distributed system. Each node stores an integer load value. For any node, define
its path sum as the sum of load values from the root down to that node, inclusive.

A node is called overloaded if its path sum is strictly greater than a given threshold
`limit`. Your task is to return the value of the shallowest overloaded node in the tree.
If multiple overloaded nodes exist at the same minimum depth, return the leftmost one
according to normal binary tree order. If no node is overloaded, return `-1`.

This problem is intended to test tree traversal, level-order processing, and careful
handling of cumulative state while exploring nodes. A correct solution should detect
the earliest overloaded node by depth, not merely any overloaded node. Because leftmost
order matters when depths are equal, traversal order is important.

You may assume the tree is represented using the common binary tree node structure with
fields `val`, `left`, and `right`.

Constraints:
- The number of nodes in the tree is in the range [1, 10^5]
- -10^4 <= Node.val <= 10^4
- -10^9 <= limit <= 10^9
- The tree is not necessarily balanced.

Examples:
1)
Input: root = [5,3,8,2,4,null,10], limit = 10
Output: 8
Explanation:
Path sums are:
- 5
- 8
- 13
- 10
- 12
- 23
The overloaded nodes are 8, 4, and 10.
The shallowest overloaded node is 8.

2)
Input: root = [1,2,3,4,null,-2,5], limit = 6
Output: 4
Explanation:
Path sums are:
- 1
- 3
- 4
- 7
- 2
- 9
The overloaded nodes are 4 and 5.
Node 4 appears at a smaller depth than node 5, so the answer is 4.
"""

from __future__ import annotations

from collections import deque
from typing import Deque, List, Optional, Tuple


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
    def earliestOverloadedAncestor(self, root: Optional[TreeNode], limit: int) -> int:
        """Return the value of the shallowest overloaded node.

        A node is overloaded when the sum of values from the root to that node
        is strictly greater than `limit`. If multiple overloaded nodes exist at
        the same minimum depth, the leftmost one must be returned.

        We use breadth-first search (level-order traversal) because BFS naturally
        visits nodes depth by depth. This guarantees that the first overloaded node
        we encounter is at the minimum possible depth. Additionally, by always
        pushing the left child before the right child, BFS preserves left-to-right
        order within the same depth level.

        Args:
            root: Root node of the binary tree.
            limit: Threshold that path sums are compared against.

        Returns:
            The value of the earliest overloaded node, or -1 if none exists.

        Time complexity:
            O(n), where n is the number of nodes in the tree, because each node
            is processed at most once.

        Space complexity:
            O(n) in the worst case for the BFS queue.
        """
        # If the tree is empty, there is no node to inspect.
        # The problem constraints say there is at least 1 node, but handling
        # this case makes the method safer and more reusable.
        if root is None:
            return -1

        # We perform a breadth-first traversal using a queue.
        #
        # Each queue entry stores:
        #   1. The current node
        #   2. The path sum from the root to this node
        #
        # Why store the path sum in the queue?
        # Because each node's overloaded status depends on the cumulative sum
        # along its own root-to-node path. Carrying this sum forward avoids
        # recomputing it from scratch for every node.
        queue: Deque[Tuple[TreeNode, int]] = deque()
        queue.append((root, root.val))

        # BFS processes nodes level by level:
        # - First the root
        # - Then all nodes at depth 1
        # - Then all nodes at depth 2
        # - And so on
        #
        # This is exactly what we need because the problem asks for the
        # shallowest overloaded node.
        while queue:
            # Remove the next node from the front of the queue.
            # Because this is BFS, this node is the next node in level-order.
            node, path_sum = queue.popleft()

            # Check whether the current node is overloaded.
            #
            # The condition is "strictly greater than limit", not greater than
            # or equal to limit. So we must use > and not >=.
            #
            # Why can we return immediately?
            # Because BFS guarantees:
            #   1. We are visiting nodes in increasing depth order.
            #   2. Within the same depth, nodes are visited left to right
            #      because we enqueue left child before right child.
            #
            # Therefore, the first overloaded node we encounter is exactly:
            #   - the shallowest overloaded node
            #   - and the leftmost among overloaded nodes at that depth
            if path_sum > limit:
                return node.val

            # If a left child exists, compute its path sum and enqueue it.
            #
            # We add the child's own value to the current path sum because the
            # child's path includes the entire path to the current node plus
            # the child itself.
            #
            # Left child is enqueued before right child to preserve left-to-right
            # order within the same level.
            if node.left is not None:
                left_path_sum: int = path_sum + node.left.val
                queue.append((node.left, left_path_sum))

            # If a right child exists, compute its path sum and enqueue it.
            # This is done after the left child so that BFS visits left nodes
            # first when both are on the same level.
            if node.right is not None:
                right_path_sum: int = path_sum + node.right.val
                queue.append((node.right, right_path_sum))

        # If BFS finishes without finding any overloaded node, then no node
        # in the entire tree has a path sum greater than the limit.
        return -1


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """Build a binary tree from a level-order list representation.

    The input format follows the common convention used in coding problems:
    - Each element represents a node value in level-order.
    - `None` means that a node is missing at that position.

    Example:
        [5, 3, 8, 2, 4, None, 10]

    Args:
        level_order: List of node values in level-order form.

    Returns:
        The root of the constructed binary tree, or None if the list is empty.

    Time complexity:
        O(n), where n is the number of elements in the input list.

    Space complexity:
        O(n), due to the queue used during construction.
    """
    # An empty list means there is no tree to build.
    if not level_order:
        return None

    # If the first value is None, the root does not exist.
    if level_order[0] is None:
        return None

    # Create the root node from the first value.
    root: TreeNode = TreeNode(level_order[0])

    # Queue of nodes whose children we still need to assign.
    queue: Deque[TreeNode] = deque([root])

    # Index points to the next value in the level-order list that has not
    # yet been used to create a child node.
    index: int = 1

    # Process nodes in queue order, assigning left and right children.
    while queue and index < len(level_order):
        current: TreeNode = queue.popleft()

        # Assign left child if there is still input remaining.
        if index < len(level_order):
            left_value: Optional[int] = level_order[index]
            index += 1

            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Assign right child if there is still input remaining.
        if index < len(level_order):
            right_value: Optional[int] = level_order[index]
            index += 1

            if right_value is not None:
                current.right = TreeNode(right_value)
                queue.append(current.right)

    return root


if __name__ == "__main__":
    # Create an instance of the solution class.
    solution = Solution()

    # Example 1:
    # Tree: [5,3,8,2,4,null,10]
    # Path sums:
    #   5
    #   5+3 = 8
    #   5+8 = 13  -> overloaded (> 10)
    #   5+3+2 = 10
    #   5+3+4 = 12 -> overloaded
    #   5+8+10 = 23 -> overloaded
    # The shallowest overloaded node is 8.
    root1 = build_tree([5, 3, 8, 2, 4, None, 10])
    limit1 = 10
    result1 = solution.earliestOverloadedAncestor(root1, limit1)
    print(result1)  # Expected: 8

    # Example 2:
    # Tree: [1,2,3,4,null,-2,5]
    # Path sums:
    #   1
    #   1+2 = 3
    #   1+3 = 4
    #   1+2+4 = 7   -> overloaded (> 6)
    #   1+3+(-2) = 2
    #   1+3+5 = 9   -> overloaded
    # Node 4 is overloaded at a smaller depth position in BFS order than 5,
    # and both are at depth 2, so the leftmost overloaded node is 4.
    root2 = build_tree([1, 2, 3, 4, None, -2, 5])
    limit2 = 6
    result2 = solution.earliestOverloadedAncestor(root2, limit2)
    print(result2)  # Expected: 4

    # Additional example where no node is overloaded.
    root3 = build_tree([1, 2, 3])
    limit3 = 10
    result3 = solution.earliestOverloadedAncestor(root3, limit3)
    print(result3)  # Expected: -1