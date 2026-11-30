"""
Title: Minimum Signposts to Mark Every Trail Junction

Problem Description:
A national park represents its hiking network as a binary tree. Each tree node is a
trail junction, and each junction may have a left child trail and a right child trail
leading to other junctions. Rangers can install a signpost at any junction. A signpost
placed at a junction marks that junction, its parent junction, and its immediate child
junctions.

Your task is to return the minimum number of signposts needed so that every junction in
the tree is marked.

You are given the root of the binary tree. A junction is considered marked if at least
one signpost covers it. You may place signposts on any nodes, including the root and
leaves.

Design an algorithm that works efficiently for large trees.

Constraints:
- The number of nodes in the tree is in the range [1, 10^5].
- Node values are unique integers in the range [0, 10^9], but the values themselves do
  not affect the answer.
- The input tree is a valid binary tree.
- Your solution should run in O(n) time.
- Extra space should be O(h) for recursion stack or equivalent traversal state, where h
  is the height of the tree.
"""

from __future__ import annotations

from collections import deque
from dataclasses import dataclass
from typing import Deque, List, Optional


@dataclass
class TreeNode:
    """
    Basic binary tree node.

    Attributes:
        val: Integer value stored in the node.
        left: Left child node.
        right: Right child node.
    """

    val: int
    left: Optional["TreeNode"] = None
    right: Optional["TreeNode"] = None


class Solution:
    """
    Solves the minimum signposts / cameras on binary tree problem.
    """

    # These three states are the key to the greedy solution.
    # We return one of them from DFS for each node.
    NOT_COVERED: int = 0
    HAS_SIGNPOST: int = 1
    COVERED: int = 2

    def minCameraCover(self, root: Optional[TreeNode]) -> int:
        """
        Compute the minimum number of signposts needed to mark every node.

        The algorithm performs a post-order traversal (left, right, node).
        This order is important because the decision for a parent depends on
        the states of its children.

        Greedy rule:
        - If any child is NOT_COVERED, we must place a signpost at the current node.
        - Else if any child HAS_SIGNPOST, the current node is already COVERED.
        - Else both children are COVERED but do not have signposts, so the current
          node becomes NOT_COVERED and asks its parent to handle it.

        Args:
            root: Root of the binary tree.

        Returns:
            Minimum number of signposts required to cover all nodes.

        Time complexity:
            O(n), because each node is visited exactly once.

        Space complexity:
            O(h), where h is the height of the tree due to recursion stack.
        """
        self.signposts: int = 0

        def dfs(node: Optional[TreeNode]) -> int:
            """
            Post-order DFS that returns the coverage state of the current node.

            State meanings:
            - NOT_COVERED: This node is not currently covered by any signpost.
            - HAS_SIGNPOST: A signpost is installed on this node.
            - COVERED: This node has no signpost, but is covered by a child's signpost.

            Important design choice:
            We treat a null child as COVERED. Why?
            Because a missing node does not need coverage, and this prevents us from
            placing unnecessary signposts on leaf nodes just because they have null
            children.

            Args:
                node: Current tree node being processed.

            Returns:
                Integer state representing the coverage status of this node.

            Time complexity:
                O(1) work per node, so O(n) overall across the tree.

            Space complexity:
                O(h) recursion depth.
            """
            # Base case:
            # A missing node does not need a signpost and should not force its parent
            # to place one. Therefore, we say it is already COVERED.
            if node is None:
                return self.COVERED

            # Recursively process the left subtree first.
            # We need the left child's state before deciding what to do at this node.
            left_state: int = dfs(node.left)

            # Recursively process the right subtree as well.
            # Again, the parent's decision depends on both children.
            right_state: int = dfs(node.right)

            # Case 1:
            # If either child is NOT_COVERED, then the current node must take action.
            # The best greedy choice is to place a signpost here.
            #
            # Why is this optimal?
            # Because a signpost at the current node covers:
            # - the current node itself
            # - its parent
            # - its immediate children
            #
            # So placing it here efficiently fixes uncovered children while also helping
            # upward toward the parent.
            if left_state == self.NOT_COVERED or right_state == self.NOT_COVERED:
                self.signposts += 1
                return self.HAS_SIGNPOST

            # Case 2:
            # If at least one child has a signpost, then this current node is already
            # covered by that child's signpost.
            #
            # We do NOT place another signpost here because that would be redundant.
            if left_state == self.HAS_SIGNPOST or right_state == self.HAS_SIGNPOST:
                return self.COVERED

            # Case 3:
            # If we reach here, both children are COVERED, but neither child has a
            # signpost.
            #
            # That means the current node is not covered by its children.
            # We intentionally do NOT place a signpost yet, because maybe the parent
            # can cover this node more efficiently.
            #
            # So we report upward: "I am NOT_COVERED."
            return self.NOT_COVERED

        # Start DFS from the root.
        root_state: int = dfs(root)

        # After processing the whole tree, the root has no parent to cover it.
        # So if the root is still NOT_COVERED, we must place one final signpost there.
        if root_state == self.NOT_COVERED:
            self.signposts += 1

        return self.signposts


def build_tree(level_order: List[Optional[int]]) -> Optional[TreeNode]:
    """
    Build a binary tree from a level-order list representation.

    Example:
        [1, 2, 3, None, None, 4, 5]

    means:
            1
           / \
          2   3
             / \
            4   5

    Args:
        level_order: List of node values in level-order where None means no node.

    Returns:
        Root of the constructed binary tree, or None if the list is empty.

    Time complexity:
        O(n), because each list element is processed at most once.

    Space complexity:
        O(n), due to the queue used during construction.
    """
    if not level_order:
        return None

    # If the first value is None, the tree is empty.
    if level_order[0] is None:
        return None

    # Create the root from the first value.
    root: TreeNode = TreeNode(level_order[0])

    # Queue stores nodes whose children we still need to assign.
    queue: Deque[TreeNode] = deque([root])

    # Index points to the next value in the level-order list to consume.
    index: int = 1

    # Process nodes level by level.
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
    solution = Solution()

    # Example 1:
    # Tree: [1,2,3,null,null,4,5]
    # Expected answer: 2
    #
    # Quick correctness trace:
    # - Nodes 4 and 5 are leaves -> both initially NOT_COVERED
    # - Node 3 sees uncovered children -> place signpost at 3
    # - Node 2 is a leaf -> NOT_COVERED
    # - Root 1 sees left child 2 uncovered -> place signpost at 1
    # Total = 2
    #
    # This matches the minimum count required by the problem statement.
    root1: Optional[TreeNode] = build_tree([1, 2, 3, None, None, 4, 5])
    result1: int = solution.minCameraCover(root1)
    print(result1)

    # Example 2:
    # Tree: [1,2,null,3,null,4,null]
    # Structure is a left-leaning chain:
    #     1
    #    /
    #   2
    #  /
    # 3
    #/
    #4
    #
    # Expected answer: 2
    #
    # Quick correctness trace:
    # - Node 4 is a leaf -> NOT_COVERED
    # - Node 3 sees child 4 uncovered -> place signpost at 3
    # - Node 2 is covered by child 3's signpost -> COVERED
    # - Node 1 sees child 2 covered but no signpost there -> NOT_COVERED
    # - Root still uncovered -> place signpost at 1
    # Total = 2
    #
    # This matches the expected output.
    solution = Solution()
    root2: Optional[TreeNode] = build_tree([1, 2, None, 3, None, 4, None])
    result2: int = solution.minCameraCover(root2)
    print(result2)

    # Additional small sanity check:
    # Single node tree requires exactly one signpost.
    solution = Solution()
    root3: Optional[TreeNode] = build_tree([1])
    result3: int = solution.minCameraCover(root3)
    print(result3)