"""
Title: Longest Sensor Stream With At Most K Calibration Jumps

Problem Description:
You are given an array readings where readings[i] is the numeric output of a sensor at second i,
and an integer k. A contiguous time window is considered calibration-friendly if, after sorting
the values inside that window, the difference between every pair of adjacent sorted values is at
most k.

Return the length of the longest calibration-friendly contiguous subarray of readings.

A subarray is contiguous, meaning it consists of readings[l], readings[l+1], ..., readings[r]
for some 0 <= l <= r < n.

This is a hard sliding window problem because the validity of a window depends on the sorted order
of its elements, not their original positions. Efficient solutions typically maintain the current
window values in sorted form and detect whether any adjacent sorted pair differs by more than k
while expanding and shrinking the window.

Constraints:
- 1 <= readings.length <= 200000
- -1000000000 <= readings[i] <= 1000000000
- 0 <= k <= 1000000000

Example 1:
Input: readings = [5, 1, 3, 2, 4], k = 1
Output: 5

Explanation:
The full array sorts to [1, 2, 3, 4, 5], and every adjacent difference is 1, so the answer is 5.

Example 2:
Input: readings = [1, 10, 2, 11, 3], k = 3
Output: 2

Explanation:
Any window containing both a value near 1..3 and a value near 10..11 creates a sorted adjacent
gap larger than 3. The longest valid contiguous window has length 2.
"""

from __future__ import annotations

import random
from typing import Dict, List, Optional, Tuple


class TreapNode:
    """
    Node used by the randomized treap.

    Each node stores:
    - key: the sensor reading value
    - priority: random heap priority
    - count: how many times this exact value appears in the current window
    - left/right: child pointers

    We use a treap because it behaves like:
    - a binary search tree by key
    - a heap by random priority

    This gives expected O(log n) insertion, deletion, predecessor, and successor operations.
    """

    __slots__ = ("key", "priority", "count", "left", "right")

    def __init__(self, key: int) -> None:
        """
        Initialize a treap node.

        Args:
            key: Value stored in the node.

        Returns:
            None

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        self.key: int = key
        self.priority: int = random.randint(1, 1 << 30)
        self.count: int = 1
        self.left: Optional["TreapNode"] = None
        self.right: Optional["TreapNode"] = None


class OrderedMultisetTreap:
    """
    Ordered multiset implemented with a randomized treap.

    Important note for this problem:
    We need to maintain the current sliding window values in sorted order, while allowing duplicates.
    We also need to quickly find:
    - predecessor of a value
    - successor of a value
    - insert/remove a value

    Why duplicates matter:
    If a value appears multiple times, adjacent sorted differences involving equal values are 0,
    which is always valid when k >= 0. So we store multiplicity using `count`.
    """

    def __init__(self) -> None:
        """
        Create an empty ordered multiset treap.

        Args:
            None

        Returns:
            None

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        self.root: Optional[TreapNode] = None

    def _rotate_right(self, node: TreapNode) -> TreapNode:
        """
        Perform a right rotation.

        Args:
            node: Root of the subtree to rotate.

        Returns:
            New root of the rotated subtree.

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        new_root = node.left
        node.left = new_root.right
        new_root.right = node
        return new_root

    def _rotate_left(self, node: TreapNode) -> TreapNode:
        """
        Perform a left rotation.

        Args:
            node: Root of the subtree to rotate.

        Returns:
            New root of the rotated subtree.

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        new_root = node.right
        node.right = new_root.left
        new_root.left = node
        return new_root

    def _insert(self, node: Optional[TreapNode], key: int) -> TreapNode:
        """
        Recursively insert a key into the treap.

        Args:
            node: Current subtree root.
            key: Value to insert.

        Returns:
            Updated subtree root.

        Time complexity:
            Expected O(log n)

        Space complexity:
            Expected O(log n) due to recursion stack
        """
        if node is None:
            return TreapNode(key)

        if key == node.key:
            node.count += 1
            return node

        if key < node.key:
            node.left = self._insert(node.left, key)
            if node.left is not None and node.left.priority < node.priority:
                node = self._rotate_right(node)
        else:
            node.right = self._insert(node.right, key)
            if node.right is not None and node.right.priority < node.priority:
                node = self._rotate_left(node)

        return node

    def insert(self, key: int) -> None:
        """
        Insert one occurrence of key.

        Args:
            key: Value to insert.

        Returns:
            None

        Time complexity:
            Expected O(log n)

        Space complexity:
            Expected O(log n) due to recursion stack
        """
        self.root = self._insert(self.root, key)

    def _erase(self, node: Optional[TreapNode], key: int) -> Optional[TreapNode]:
        """
        Recursively remove one occurrence of key from the treap.

        If the node count is greater than 1, we only decrement the count.
        Otherwise, we physically remove the node and merge using rotations.

        Args:
            node: Current subtree root.
            key: Value to remove.

        Returns:
            Updated subtree root.

        Time complexity:
            Expected O(log n)

        Space complexity:
            Expected O(log n) due to recursion stack
        """
        if node is None:
            return None

        if key < node.key:
            node.left = self._erase(node.left, key)
            return node

        if key > node.key:
            node.right = self._erase(node.right, key)
            return node

        # We found the node with matching key.
        if node.count > 1:
            node.count -= 1
            return node

        # If one child is missing, removal is straightforward.
        if node.left is None:
            return node.right
        if node.right is None:
            return node.left

        # Both children exist.
        # Rotate the child with smaller priority upward, then continue deletion.
        if node.left.priority < node.right.priority:
            node = self._rotate_right(node)
            node.right = self._erase(node.right, key)
        else:
            node = self._rotate_left(node)
            node.left = self._erase(node.left, key)

        return node

    def erase(self, key: int) -> None:
        """
        Remove one occurrence of key.

        Args:
            key: Value to remove.

        Returns:
            None

        Time complexity:
            Expected O(log n)

        Space complexity:
            Expected O(log n) due to recursion stack
        """
        self.root = self._erase(self.root, key)

    def predecessor(self, key: int) -> Optional[int]:
        """
        Find the largest value strictly smaller than key.

        Args:
            key: Reference value.

        Returns:
            The predecessor value if it exists, otherwise None.

        Time complexity:
            Expected O(log n)

        Space complexity:
            O(1)
        """
        current = self.root
        answer: Optional[int] = None

        while current is not None:
            if key <= current.key:
                current = current.left
            else:
                answer = current.key
                current = current.right

        return answer

    def successor(self, key: int) -> Optional[int]:
        """
        Find the smallest value strictly greater than key.

        Args:
            key: Reference value.

        Returns:
            The successor value if it exists, otherwise None.

        Time complexity:
            Expected O(log n)

        Space complexity:
            O(1)
        """
        current = self.root
        answer: Optional[int] = None

        while current is not None:
            if key >= current.key:
                current = current.right
            else:
                answer = current.key
                current = current.left

        return answer


class Solution:
    def maximumLength(self, readings: List[int], k: int) -> int:
        """
        Find the length of the longest contiguous subarray such that after sorting the subarray,
        every adjacent sorted difference is at most k.

        Core idea:
        A window is valid if the maximum gap between adjacent distinct sorted values inside the
        window is <= k.

        We maintain:
        1. An ordered multiset of current window values (using a treap)
        2. A frequency map of values currently in the window
        3. A second frequency map of "bad gaps":
           for every adjacent pair of distinct values (a, b) in sorted order, if b - a > k,
           that gap is bad. The window is valid exactly when there are no bad gaps.

        Why this works:
        - When inserting a new distinct value x, only local adjacency relationships around x change:
          predecessor(x) and successor(x).
        - When removing the last occurrence of a value x, again only local adjacency around x changes.
        - Therefore we can update bad gaps in O(log n) expected time per add/remove.

        Args:
            readings: Sensor readings array.
            k: Maximum allowed adjacent difference in sorted order.

        Returns:
            Length of the longest valid contiguous subarray.

        Time complexity:
            Expected O(n log n)

        Space complexity:
            O(n)
        """
        # This ordered multiset stores all values currently inside the sliding window.
        ordered_values = OrderedMultisetTreap()

        # Frequency of each value currently in the window.
        # We need this because duplicates do not create new distinct-value boundaries.
        value_count: Dict[int, int] = {}

        # bad_gap_count[gap] = how many adjacent distinct pairs currently have this exact gap,
        # but only for gaps > k.
        #
        # We do not actually care which specific gap values exist; we only need to know whether
        # there is at least one bad gap. However, storing counts by gap makes local updates easy.
        bad_gap_count: Dict[int, int] = {}

        # Number of adjacent distinct pairs in the current sorted window whose difference is > k.
        # The window is valid if and only if bad_gap_total == 0.
        bad_gap_total = 0

        def add_bad_gap(gap: int) -> None:
            """
            Register one adjacent distinct pair with difference `gap`, but only if it is bad.

            Args:
                gap: Difference between two adjacent distinct sorted values.

            Returns:
                None

            Time complexity:
                O(1)

            Space complexity:
                O(1)
            """
            nonlocal bad_gap_total
            if gap > k:
                bad_gap_count[gap] = bad_gap_count.get(gap, 0) + 1
                bad_gap_total += 1

        def remove_bad_gap(gap: int) -> None:
            """
            Unregister one adjacent distinct pair with difference `gap`, but only if it is bad.

            Args:
                gap: Difference between two adjacent distinct sorted values.

            Returns:
                None

            Time complexity:
                O(1)

            Space complexity:
                O(1)
            """
            nonlocal bad_gap_total
            if gap > k:
                current = bad_gap_count[gap]
                if current == 1:
                    del bad_gap_count[gap]
                else:
                    bad_gap_count[gap] = current - 1
                bad_gap_total -= 1

        def add_value(x: int) -> None:
            """
            Add one occurrence of x into the current window and update the bad-gap structure.

            Important detail:
            Only when x is a NEW distinct value do sorted adjacencies change.
            If x already exists, we simply increase its multiplicity and nothing changes among
            distinct-value neighbors.

            Args:
                x: Value to add.

            Returns:
                None

            Time complexity:
                Expected O(log n)

            Space complexity:
                O(1) auxiliary, excluding treap storage
            """
            # If x already exists in the window, adding another copy does not change the sorted
            # order of distinct values. Therefore no adjacent distinct gap changes.
            if value_count.get(x, 0) > 0:
                value_count[x] += 1
                ordered_values.insert(x)
                return

            # x is a new distinct value.
            # Before inserting x, find its future predecessor and successor among existing values.
            pred = ordered_values.predecessor(x)
            succ = ordered_values.successor(x)

            # If both predecessor and successor exist, they are currently adjacent in the sorted
            # distinct-value order. After inserting x between them, that old adjacency disappears.
            if pred is not None and succ is not None:
                remove_bad_gap(succ - pred)

            # After insertion, x becomes adjacent to pred and/or succ.
            if pred is not None:
                add_bad_gap(x - pred)
            if succ is not None:
                add_bad_gap(succ - x)

            # Finally record x in both structures.
            value_count[x] = 1
            ordered_values.insert(x)

        def remove_value(x: int) -> None:
            """
            Remove one occurrence of x from the current window and update the bad-gap structure.

            Important detail:
            Only when we remove the LAST occurrence of x do sorted adjacencies among distinct values
            change. If duplicates remain, the distinct-value set is unchanged.

            Args:
                x: Value to remove.

            Returns:
                None

            Time complexity:
                Expected O(log n)

            Space complexity:
                O(1) auxiliary, excluding treap storage
            """
            current_count = value_count[x]

            # If more than one copy exists, removing one copy does not affect distinct-value
            # adjacency relationships.
            if current_count > 1:
                value_count[x] = current_count - 1
                ordered_values.erase(x)
                return

            # x is about to disappear completely from the window.
            # We must inspect its predecessor and successor while x is still present in the treap.
            pred = ordered_values.predecessor(x)
            succ = ordered_values.successor(x)

            # x currently contributes adjacency gaps with pred and succ.
            if pred is not None:
                remove_bad_gap(x - pred)
            if succ is not None:
                remove_bad_gap(succ - x)

            # Once x disappears, pred and succ become adjacent to each other.
            if pred is not None and succ is not None:
                add_bad_gap(succ - pred)

            # Remove x from both structures.
            del value_count[x]
            ordered_values.erase(x)

        # Standard sliding window:
        # - expand right pointer one step at a time
        # - while the window is invalid, shrink from the left
        # - track the maximum valid length
        left = 0
        best = 0

        for right, value in enumerate(readings):
            # Step 1: include readings[right] into the current window.
            add_value(value)

            # Step 2: if the window contains any bad adjacent sorted gap, it is invalid.
            # Shrink from the left until all bad gaps are gone.
            while bad_gap_total > 0:
                remove_value(readings[left])
                left += 1

            # Step 3: now the window [left, right] is valid.
            window_length = right - left + 1
            if window_length > best:
                best = window_length

        return best


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    readings1 = [5, 1, 3, 2, 4]
    k1 = 1
    result1 = solution.maximumLength(readings1, k1)
    print("Example 1 Result:", result1)  # Expected: 5

    # Example 2
    readings2 = [1, 10, 2, 11, 3]
    k2 = 3
    result2 = solution.maximumLength(readings2, k2)
    print("Example 2 Result:", result2)  # Expected: 2

    # Additional quick checks
    readings3 = [7]
    k3 = 0
    result3 = solution.maximumLength(readings3, k3)
    print("Single Element Result:", result3)  # Expected: 1

    readings4 = [2, 2, 2, 2]
    k4 = 0
    result4 = solution.maximumLength(readings4, k4)
    print("All Equal Result:", result4)  # Expected: 4

    readings5 = [1, 5, 9]
    k5 = 3
    result5 = solution.maximumLength(readings5, k5)
    print("Separated Values Result:", result5)  # Expected: 1