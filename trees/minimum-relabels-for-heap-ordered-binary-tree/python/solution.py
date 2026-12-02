"""
Title: Minimum Relabels for Heap-Ordered Binary Tree

Problem Description:
You are given the root of a binary tree with n nodes. Each node stores an integer label.
In one operation, you may relabel any single node to any integer value you want.

Your goal is to make the entire tree satisfy the min-heap ordering rule:
for every node, its label must be less than or equal to the label of each existing child.

The structure of the tree cannot be changed; only labels may be modified.

Return the minimum number of nodes that must be relabeled so that the final tree is
heap-ordered.

A relabeled node may be assigned any integer, not necessarily one that already appears
in the tree. This means the task is not to sort or permute values, but to choose the
largest possible subset of nodes whose original labels can remain unchanged while there
exists some assignment for the other nodes that makes all parent-child constraints valid.

This is a hard tree dynamic programming problem because keeping a node unchanged can
restrict what values are possible in its descendants and ancestors. An optimal solution
must reason about compatibility across entire subtrees, not just local violations.

Constraints:
- The number of nodes is in the range [1, 2 * 10^5].
- Node values are in the range [-10^9, 10^9].
- The tree is a binary tree, but it is not necessarily complete or balanced.
- Your algorithm should run in O(n log n) time or better.
"""

from __future__ import annotations

from dataclasses import dataclass
from typing import Dict, List, Optional, Tuple
import sys


class TreeNode:
    """
    Basic binary tree node.

    Attributes:
        val: Integer label stored at this node.
        left: Left child.
        right: Right child.
    """

    def __init__(
        self,
        val: int = 0,
        left: Optional["TreeNode"] = None,
        right: Optional["TreeNode"] = None,
    ) -> None:
        self.val = val
        self.left = left
        self.right = right


@dataclass
class DPState:
    """
    Stores the dynamic programming summary for one subtree.

    We define:
    - keep_count:
        Maximum number of nodes that can remain unchanged inside this subtree
        under the condition that THIS ROOT NODE is also kept unchanged.
    - keep_root_value:
        The original value of the root. This is the threshold that descendants
        must respect if the root is kept.
    - free_count:
        Maximum number of nodes that can remain unchanged inside this subtree
        when the root is allowed to be relabeled arbitrarily.
        In this "free root" mode, the root can be assigned any value we want,
        so the only thing that matters is whether descendants can be made
        heap-compatible with some chosen root value.
    """

    keep_count: int
    keep_root_value: int
    free_count: int


class Solution:
    def minimumRelabels(self, root: Optional[TreeNode]) -> int:
        """
        Compute the minimum number of relabel operations needed to make the tree
        satisfy the min-heap ordering rule.

        Core idea:
        We maximize how many nodes can stay unchanged. Then:
            answer = total_nodes - maximum_unchanged_nodes

        The difficult part is deciding which unchanged nodes are compatible.
        A set of unchanged nodes is feasible exactly when along every ancestor-to-descendant
        path among kept nodes, values are nondecreasing.

        We solve this with tree DP:
        - If a node is kept unchanged with value x, then each child subtree must be
          made valid under the lower bound x.
        - If a node is relabeled, we may choose its new value freely, which lets us
          disconnect value constraints from ancestors and optimize the subtree more flexibly.

        To make this efficient, for each subtree we compute:
        1) best result if the subtree root is kept unchanged
        2) best result if the subtree root is free to relabel

        Args:
            root: Root of the binary tree.

        Returns:
            Minimum number of nodes that must be relabeled.

        Time complexity:
            O(n)

        Space complexity:
            O(h) for recursion stack, where h is tree height.
            In the worst case, O(n).
        """
        if root is None:
            return 0

        sys.setrecursionlimit(1_000_000)

        total_nodes, best_unchanged = self._solve(root)
        return total_nodes - best_unchanged

    def _solve(self, root: TreeNode) -> Tuple[int, int]:
        """
        Run the DP and return both:
        - total number of nodes
        - maximum number of nodes that can remain unchanged overall

        Args:
            root: Root of the tree.

        Returns:
            A tuple (total_nodes, max_unchanged).

        Time complexity:
            O(n)

        Space complexity:
            O(h)
        """

        def dfs(node: Optional[TreeNode]) -> Tuple[int, DPState]:
            """
            Postorder DP over the tree.

            For each node we compute:
            - subtree size
            - DPState summary

            Important reasoning:
            --------------------
            Suppose current node has original value v.

            A) keep current node unchanged:
               Then current node contributes +1 unchanged.
               For each child:
               - If child's original value >= v, we may choose either:
                 * keep child unchanged (if that gives more unchanged nodes), or
                 * relabel child root and optimize freely
               - If child's original value < v, then child root cannot stay unchanged,
                 because heap order would be violated at edge current -> child.
                 So that child must use its "free root" mode.

            B) current node is relabeled freely:
               Then we can choose its new value as small as needed so that it does not
               restrict either child at all.
               Therefore each child can independently use whichever of:
               - keep child unchanged
               - free child root
               gives the larger unchanged count.

            This works because when a node is relabeled, we are allowed to assign any
            integer. Since values are unbounded, we can always choose a sufficiently
            small value to satisfy parent <= child for both children simultaneously.

            Args:
                node: Current tree node.

            Returns:
                A tuple:
                - size of subtree rooted at node
                - DPState for this subtree

            Time complexity:
                O(1) work per node after recursive calls, so O(size_of_subtree)

            Space complexity:
                O(h) recursion depth
            """
            if node is None:
                # For null child:
                # - subtree size is 0
                # - keep_count is irrelevant, but set to 0
                # - free_count is 0
                # - keep_root_value is unused
                return 0, DPState(keep_count=0, keep_root_value=0, free_count=0)

            left_size, left_dp = dfs(node.left)
            right_size, right_dp = dfs(node.right)

            subtree_size = 1 + left_size + right_size
            v = node.val

            # ------------------------------------------------------------
            # Compute the best result when CURRENT NODE IS KEPT UNCHANGED.
            # ------------------------------------------------------------
            # Start with +1 because this node itself remains unchanged.
            keep_here = 1

            # Process left child.
            if node.left is not None:
                # If left child's original value is already >= current value,
                # then the edge current -> left can remain valid even if left
                # is kept unchanged. So we may choose the better of:
                # - keeping left root unchanged
                # - relabeling left root freely
                if node.left.val >= v:
                    keep_here += max(left_dp.keep_count, left_dp.free_count)
                else:
                    # Otherwise left root cannot stay unchanged under a kept current node,
                    # because current value would be greater than left value.
                    # So left root must be relabeled.
                    keep_here += left_dp.free_count

            # Process right child with the same logic.
            if node.right is not None:
                if node.right.val >= v:
                    keep_here += max(right_dp.keep_count, right_dp.free_count)
                else:
                    keep_here += right_dp.free_count

            # ------------------------------------------------------------
            # Compute the best result when CURRENT NODE IS RELABELED FREELY.
            # ------------------------------------------------------------
            # Since current node is relabeled, it does NOT count as unchanged.
            # But we can choose its new value arbitrarily small, so neither child
            # is restricted by the current node's value.
            free_here = 0

            if node.left is not None:
                free_here += max(left_dp.keep_count, left_dp.free_count)

            if node.right is not None:
                free_here += max(right_dp.keep_count, right_dp.free_count)

            state = DPState(
                keep_count=keep_here,
                keep_root_value=v,
                free_count=free_here,
            )
            return subtree_size, state

        total_nodes, root_dp = dfs(root)

        # At the overall root, there is no parent constraint.
        # So the best total unchanged nodes is simply the better of:
        # - keep root unchanged
        # - relabel root
        best_unchanged = max(root_dp.keep_count, root_dp.free_count)
        return total_nodes, best_unchanged

    def build_tree_from_level_order(self, values: List[Optional[int]]) -> Optional[TreeNode]:
        """
        Build a binary tree from a level-order list representation.

        Example:
            [5, 3, 8, 2, 4, None, 9]

        Args:
            values: Level-order array where None means missing node.

        Returns:
            Root of the constructed binary tree.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        if not values:
            return None
        if values[0] is None:
            return None

        nodes: List[Optional[TreeNode]] = [
            TreeNode(v) if v is not None else None for v in values
        ]

        child_index = 1
        for i in range(len(values)):
            if nodes[i] is None:
                continue

            if child_index < len(values):
                nodes[i].left = nodes[child_index]
                child_index += 1

            if child_index < len(values):
                nodes[i].right = nodes[child_index]
                child_index += 1

        return nodes[0]


if __name__ == "__main__":
    solution = Solution()

    # Example 1:
    # Tree: [5,3,8,2,4,null,9]
    # One optimal answer is 2.
    root1 = solution.build_tree_from_level_order([5, 3, 8, 2, 4, None, 9])
    print(solution.minimumRelabels(root1))  # Expected: 2

    # Example 2:
    # Tree: [4,6,5,7,8,9,10]
    # Already heap-ordered, so answer is 0.
    root2 = solution.build_tree_from_level_order([4, 6, 5, 7, 8, 9, 10])
    print(solution.minimumRelabels(root2))  # Expected: 0