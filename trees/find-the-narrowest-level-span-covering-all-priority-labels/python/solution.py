"""
Title: Find the Narrowest Level Span Covering All Priority Labels

Problem Description:
You are given the root of a binary tree where each node stores an integer priority label.
The tree represents tasks arranged by dependency depth, and nodes on the same depth belong
to the same review level.

Your goal is to find the smallest contiguous range of levels [L, R] such that every distinct
priority label that appears anywhere in the tree appears at least once in some node whose
depth is between L and R, inclusive.

Depth of the root is 0, its children have depth 1, and so on.

A level span [L, R] is valid if, after collecting all node values from every level between
L and R, the set of collected labels contains every distinct label present in the entire tree.

Return the length of the narrowest valid span, defined as:
    R - L + 1

If the tree is empty, return 0.

Constraints:
- The number of nodes in the tree is in the range [0, 100000].
- Node values are integers in the range [-1000000000, 1000000000].
- The tree is a binary tree and is not necessarily balanced.

Core idea:
1. Traverse the tree level by level using BFS.
2. For each depth, collect the distinct values that appear on that level.
3. Compute the set of all distinct values in the entire tree.
4. Use a sliding window over the list of levels:
   - Expand the right boundary until the window covers all distinct values.
   - Then shrink the left boundary as much as possible while still covering all values.
5. Track the minimum window length found.
"""

from __future__ import annotations

from collections import deque, defaultdict
from typing import Deque, DefaultDict, Dict, List, Optional, Set


class TreeNode:
    """Binary tree node.

    Args:
        val: Integer value stored in the node.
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


class Solution:
    def _collect_levels_and_labels(self, root: Optional[TreeNode]) -> tuple[List[Set[int]], Set[int]]:
        """Traverse the tree by levels and collect labels per level.

        This helper performs a breadth-first search (BFS). For each depth level,
        it stores the set of distinct values appearing on that level. It also
        gathers the set of all distinct values appearing anywhere in the tree.

        Args:
            root: Root of the binary tree.

        Returns:
            A tuple:
            - levels: A list where levels[i] is the set of distinct values at depth i.
            - all_labels: The set of all distinct values in the entire tree.

        Time complexity:
            O(n), where n is the number of nodes in the tree.

        Space complexity:
            O(n), for the BFS queue and the stored level/value data.
        """
        if root is None:
            return [], set()

        # Standard BFS queue. Each iteration processes exactly one tree level.
        queue: Deque[TreeNode] = deque([root])

        # levels will store one set per depth.
        # Example:
        #   levels[0] = {values on root level}
        #   levels[1] = {values on depth 1}
        levels: List[Set[int]] = []

        # all_labels stores every distinct value seen anywhere in the tree.
        all_labels: Set[int] = set()

        while queue:
            # The current queue size tells us how many nodes belong to this level.
            level_size: int = len(queue)

            # We use a set because duplicates on the same level do not help the
            # sliding window more than once for that level.
            level_values: Set[int] = set()

            for _ in range(level_size):
                node: TreeNode = queue.popleft()

                # Record this node's value in:
                # 1) the current level set
                # 2) the global set of all labels
                level_values.add(node.val)
                all_labels.add(node.val)

                # Push children for the next level.
                if node.left is not None:
                    queue.append(node.left)
                if node.right is not None:
                    queue.append(node.right)

            # Save the distinct values for this depth.
            levels.append(level_values)

        return levels, all_labels

    def narrowest_level_span(self, root: Optional[TreeNode]) -> int:
        """Find the minimum number of contiguous levels covering all distinct labels.

        The algorithm works in two phases:
        1. BFS groups values by depth level and computes the set of all distinct labels.
        2. A sliding window over the levels finds the shortest contiguous level range
           whose union contains every distinct label.

        Args:
            root: Root of the binary tree.

        Returns:
            The minimum valid span length R - L + 1.
            Returns 0 if the tree is empty.

        Time complexity:
            O(n), where n is the number of nodes.
            - BFS visits each node once.
            - Sliding window processes each level and each distinct level-label entry
              a constant number of times overall.

        Space complexity:
            O(n), for storing per-level sets, the BFS queue, and frequency maps.
        """
        # Edge case: empty tree has no levels, so the answer is 0.
        if root is None:
            return 0

        # Phase 1: collect the distinct values present at each level,
        # and also collect the set of all distinct labels in the whole tree.
        levels, all_labels = self._collect_levels_and_labels(root)

        # If the tree is non-empty, there is at least one label.
        total_distinct_needed: int = len(all_labels)

        # Sliding window state:
        # window_count[value] = how many levels in the current window contribute this value.
        #
        # Important note:
        # Because each level stores a SET of values, adding/removing a level changes
        # each value's count by at most 1 for that level.
        window_count: DefaultDict[int, int] = defaultdict(int)

        # covered_distinct = how many distinct labels are currently covered by the window.
        # A label is "covered" if its count in window_count is > 0.
        covered_distinct: int = 0

        # Left boundary of the sliding window.
        left: int = 0

        # Initialize with the largest possible answer: using all levels.
        best_span: int = len(levels)

        # Expand the window by moving right from 0 to last level.
        for right in range(len(levels)):
            # Add all distinct values from the new rightmost level into the window.
            #
            # Why iterate over the set?
            # Because duplicates inside one level do not matter for coverage.
            for value in levels[right]:
                # If this value was absent before, adding it means we now cover
                # one more distinct label.
                if window_count[value] == 0:
                    covered_distinct += 1
                window_count[value] += 1

            # Once the current window covers all distinct labels in the tree,
            # try to shrink it from the left to make it as short as possible.
            while covered_distinct == total_distinct_needed and left <= right:
                # Current window is [left, right], so its length is:
                current_span: int = right - left + 1

                # Update the best answer if this window is smaller.
                if current_span < best_span:
                    best_span = current_span

                # Attempt to remove the leftmost level and still keep full coverage.
                for value in levels[left]:
                    window_count[value] -= 1

                    # If a value count drops to zero, the window no longer covers it.
                    if window_count[value] == 0:
                        covered_distinct -= 1

                # Move left boundary rightward to continue shrinking.
                left += 1

        return best_span


def build_tree_from_level_order(values: List[Optional[int]]) -> Optional[TreeNode]:
    """Build a binary tree from a level-order list representation.

    This helper interprets the input like common coding platform tree arrays:
    - values[0] is the root
    - For each node, the next two entries represent left and right children
    - None means the child is missing

    Args:
        values: Level-order representation of the tree.

    Returns:
        The root of the constructed binary tree, or None if the input is empty.

    Time complexity:
        O(n), where n is the number of entries in the list.

    Space complexity:
        O(n), for the queue used during construction.
    """
    if not values:
        return None

    if values[0] is None:
        return None

    root = TreeNode(values[0])
    queue: Deque[TreeNode] = deque([root])
    index: int = 1

    while queue and index < len(values):
        current = queue.popleft()

        # Build left child if available.
        if index < len(values):
            left_value = values[index]
            index += 1
            if left_value is not None:
                current.left = TreeNode(left_value)
                queue.append(current.left)

        # Build right child if available.
        if index < len(values):
            right_value = values[index]
            index += 1
            if right_value is not None:
                current.right = TreeNode(right_value)
                queue.append(current.right)

    return root


if __name__ == "__main__":
    solution = Solution()

    # Example 1:
    # Input: [5,1,5,2,3,None,1]
    # Levels:
    #   0 -> [5]
    #   1 -> [1,5]
    #   2 -> [2,3,1]
    # Distinct labels in whole tree: {1,2,3,5}
    # Smallest valid span is levels [1,2], length = 2
    root1 = build_tree_from_level_order([5, 1, 5, 2, 3, None, 1])
    result1 = solution.narrowest_level_span(root1)
    print(result1)  # Expected: 2

    # Example 2:
    # Input: [7,7,4,7,None,4,9]
    # Levels:
    #   0 -> [7]
    #   1 -> [7,4]
    #   2 -> [7,4,9]
    # Distinct labels: {7,4,9}
    # Smallest valid span is levels [1,2], length = 2
    root2 = build_tree_from_level_order([7, 7, 4, 7, None, 4, 9])
    result2 = solution.narrowest_level_span(root2)
    print(result2)  # Expected: 2

    # Additional sanity checks:
    root3 = build_tree_from_level_order([])
    print(solution.narrowest_level_span(root3))  # Expected: 0

    root4 = build_tree_from_level_order([42])
    print(solution.narrowest_level_span(root4))  # Expected: 1