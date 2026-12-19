"""
Title: Longest Study Block With Limited Deadline Violations
Difficulty: Medium
Topic: Sliding Window

Problem Description:
You are given an array tasks where tasks[i] represents the time, in minutes, needed to
finish the i-th study task in order. You are also given an integer limit and an integer k.

A contiguous block of tasks is considered feasible if the total time of the block is at
most limit, except that you are allowed to ignore the time of at most k tasks inside that
block. In other words, for any chosen subarray, you may mark up to k elements as
"deadline violations" and exclude their values from the total sum. The remaining unmarked
task times must add up to at most limit.

Return the maximum length of a feasible contiguous block.

This models a realistic planning scenario where a student wants the longest uninterrupted
study block, while being allowed to skip or postpone a small number of especially
time-consuming tasks.

A task still counts toward the block length even if it is marked as a violation. The
chosen tasks must remain contiguous, and you may ignore fewer than k tasks if that gives
a valid window.

Constraints:
- 1 <= tasks.length <= 200000
- 1 <= tasks[i] <= 1000000000
- 0 <= k <= tasks.length
- 1 <= limit <= 100000000000000

Example 1:
Input: tasks = [4, 2, 8, 1, 3], limit = 7, k = 1
Output: 4

Explanation:
The block [4, 2, 8, 1] has length 4. Ignore the task with time 8, so the remaining sum is
4 + 2 + 1 = 7, which is valid. No block of length 5 is feasible.

Example 2:
Input: tasks = [6, 5, 4, 3, 2], limit = 9, k = 2
Output: 5

Explanation:
Consider the full block [6, 5, 4, 3, 2]. Ignore the two largest tasks, 6 and 5. The
remaining sum is 4 + 3 + 2 = 9, so the entire array is feasible.
"""

from __future__ import annotations

import heapq
from collections import defaultdict
from typing import DefaultDict, List


class DualHeapTopK:
    """
    Maintain the sum of the largest k values in a multiset with lazy deletion.

    This helper data structure is the core of the solution.

    For any current sliding window, we need to know:
    - the total sum of all values in the window
    - the sum of the largest k values in the window

    Why the largest k values?
    Because if we are allowed to ignore up to k tasks, the best choice is always to ignore
    the most expensive tasks. That minimizes the remaining sum.

    We split the current window values into two groups:
    1. "large": exactly the current largest k active values (or fewer if the window has
       fewer than k elements)
    2. "small": all remaining active values

    Then:
        remaining_sum_after_ignoring_up_to_k = total_window_sum - sum(large)

    We need to support:
    - add a value
    - remove a value
    - query sum of largest k values

    Python's heapq is a min-heap, so:
    - "large" is a min-heap containing the chosen top-k values
      The smallest among the chosen top-k sits at the root.
      This makes it easy to compare a new value against the smallest chosen top-k value.
    - "small" is a max-heap simulated by pushing negative values

    Because heapq does not support deleting arbitrary elements efficiently, we use
    "lazy deletion":
    - when removing a value, we record it in a dictionary
    - later, when that value reaches the top of its heap, we physically discard it

    This is a standard and efficient technique for sliding window problems with heaps.
    """

    def __init__(self, k: int) -> None:
        """
        Initialize the data structure.

        Args:
            k: Maximum number of values to keep in the "largest values" group.

        Returns:
            None

        Time complexity:
            O(1)

        Space complexity:
            O(1) initially, grows with inserted elements
        """
        self.k: int = k

        # Min-heap of the currently selected largest k values.
        self.large: List[int] = []

        # Max-heap (stored as negatives) of the remaining values.
        self.small: List[int] = []

        # Lazy deletion maps:
        # delayed_large[x] means value x should be removed from large when encountered.
        # delayed_small[x] means value x should be removed from small when encountered.
        self.delayed_large: DefaultDict[int, int] = defaultdict(int)
        self.delayed_small: DefaultDict[int, int] = defaultdict(int)

        # Number of ACTIVE elements currently considered in each heap.
        # These counts exclude lazily deleted values.
        self.large_size: int = 0
        self.small_size: int = 0

        # Sum of ACTIVE elements in the "large" heap.
        # This is exactly the sum of the largest k values in the current multiset.
        self.large_sum: int = 0

    def _prune_large(self) -> None:
        """
        Remove invalid top elements from the large heap.

        This method repeatedly checks the heap top. If that value was previously marked
        for lazy deletion, we pop it and decrease the delayed counter. We stop once the
        top is a valid active element or the heap becomes empty.

        Args:
            None

        Returns:
            None

        Time complexity:
            Amortized O(log n) over operations

        Space complexity:
            O(1) extra
        """
        while self.large:
            value = self.large[0]
            if self.delayed_large[value] > 0:
                heapq.heappop(self.large)
                self.delayed_large[value] -= 1
                if self.delayed_large[value] == 0:
                    del self.delayed_large[value]
            else:
                break

    def _prune_small(self) -> None:
        """
        Remove invalid top elements from the small heap.

        Since small is a max-heap simulated with negatives, the actual value is -heap[0].

        Args:
            None

        Returns:
            None

        Time complexity:
            Amortized O(log n) over operations

        Space complexity:
            O(1) extra
        """
        while self.small:
            value = -self.small[0]
            if self.delayed_small[value] > 0:
                heapq.heappop(self.small)
                self.delayed_small[value] -= 1
                if self.delayed_small[value] == 0:
                    del self.delayed_small[value]
            else:
                break

    def _rebalance(self) -> None:
        """
        Restore the invariant that large contains exactly min(k, total_active_count) values.

        Invariant details:
        - large should contain the largest k active values
        - small should contain the rest
        - every active value in large should be >= every active value in small

        Rebalancing may need to:
        1. Move values from large to small if large has too many active elements
        2. Move values from small to large if large has too few active elements

        We always prune heap tops before using them to ensure we move valid values.

        Args:
            None

        Returns:
            None

        Time complexity:
            Amortized O(log n) per moved element

        Space complexity:
            O(1) extra
        """
        target_large_size = min(self.k, self.large_size + self.small_size)

        # If large has too many elements, move its smallest selected value into small.
        while self.large_size > target_large_size:
            self._prune_large()
            value = heapq.heappop(self.large)
            self.large_size -= 1
            self.large_sum -= value

            heapq.heappush(self.small, -value)
            self.small_size += 1

        # If large has too few elements, move the largest value from small into large.
        while self.large_size < target_large_size:
            self._prune_small()
            value = -heapq.heappop(self.small)
            self.small_size -= 1

            heapq.heappush(self.large, value)
            self.large_size += 1
            self.large_sum += value

        # Final prune keeps future top accesses clean.
        self._prune_large()
        self._prune_small()

    def add(self, value: int) -> None:
        """
        Add a value into the multiset.

        Strategy:
        - If k == 0, we never keep any ignored values, so everything goes to small.
        - Otherwise:
          * If large has room, put the value into large.
          * Else compare against the smallest value in large:
              - if the new value is larger, it deserves to be among the top-k
              - otherwise it belongs in small
        - Then rebalance to restore exact sizes.

        Args:
            value: The value to insert.

        Returns:
            None

        Time complexity:
            Amortized O(log n)

        Space complexity:
            O(1) extra beyond stored elements
        """
        if self.k == 0:
            heapq.heappush(self.small, -value)
            self.small_size += 1
            return

        self._prune_large()

        if self.large_size < self.k:
            heapq.heappush(self.large, value)
            self.large_size += 1
            self.large_sum += value
        else:
            # large[0] is the smallest among the currently selected top-k values.
            # If the new value is bigger, it should replace that boundary element.
            if self.large and value > self.large[0]:
                smallest_large = heapq.heappop(self.large)
                self.large_sum -= smallest_large
                self.large_size -= 1

                heapq.heappush(self.small, -smallest_large)
                self.small_size += 1

                heapq.heappush(self.large, value)
                self.large_size += 1
                self.large_sum += value
            else:
                heapq.heappush(self.small, -value)
                self.small_size += 1

        self._rebalance()

    def remove(self, value: int) -> None:
        """
        Remove one occurrence of a value from the multiset.

        Important detail:
        We must decide whether the value currently belongs to large or small.

        Since large contains the largest k values, a value belongs to large if it is at
        least the smallest active value in large. For duplicates, this rule still works
        correctly with lazy deletion and size accounting.

        Steps:
        - Clean the top of large so its boundary value is valid
        - If the value should be considered in large:
            * mark it for lazy deletion from large
            * decrease large_size and large_sum immediately
            * if it is already at the top, prune now
        - Else:
            * mark it for lazy deletion from small
            * decrease small_size immediately
            * if it is already at the top, prune now
        - Rebalance afterward

        Args:
            value: The value to remove.

        Returns:
            None

        Time complexity:
            Amortized O(log n)

        Space complexity:
            O(1) extra beyond stored elements
        """
        if self.k == 0:
            self.delayed_small[value] += 1
            self.small_size -= 1
            self._prune_small()
            return

        self._prune_large()

        if self.large and value >= self.large[0]:
            self.delayed_large[value] += 1
            self.large_size -= 1
            self.large_sum -= value

            if self.large and self.large[0] == value:
                self._prune_large()
        else:
            self.delayed_small[value] += 1
            self.small_size -= 1

            if self.small and -self.small[0] == value:
                self._prune_small()

        self._rebalance()

    def top_k_sum(self) -> int:
        """
        Return the sum of the largest k active values.

        Args:
            None

        Returns:
            Sum of the largest k values currently stored.

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        return self.large_sum


class Solution:
    def longest_feasible_block(self, tasks: List[int], limit: int, k: int) -> int:
        """
        Find the maximum length of a contiguous block whose sum becomes <= limit after
        ignoring up to k largest values inside that block.

        Core idea:
        For a fixed window, the best tasks to ignore are always the largest ones.
        Therefore, a window is feasible if:

            total_window_sum - sum_of_largest_k_values_in_window <= limit

        We use a sliding window:
        - Expand the right end one task at a time
        - Maintain:
            * total sum of the window
            * sum of the largest k values in the window
        - If the window becomes invalid, move the left end rightward until valid again
        - Track the maximum valid window length

        Why sliding window works:
        - All task times are positive
        - When we expand the window, the effective remaining sum cannot improve in a way
          that breaks the monotonic shrinking logic
        - Once a window is invalid, removing elements from the left is the correct way to
          restore validity while preserving contiguity

        Args:
            tasks: List of task times.
            limit: Maximum allowed sum after ignoring up to k tasks.
            k: Maximum number of tasks whose times may be ignored.

        Returns:
            The maximum feasible contiguous block length.

        Time complexity:
            O(n log n), where n is len(tasks)
            Each element is added once and removed once from heap-based structures.

        Space complexity:
            O(n) in the worst case for heaps and lazy deletion maps.
        """
        # This helper structure dynamically tracks the sum of the largest k values
        # inside the current sliding window.
        top_k_tracker = DualHeapTopK(k)

        # left marks the start of the current sliding window [left, right].
        left: int = 0

        # total_sum stores the sum of every value currently inside the window.
        total_sum: int = 0

        # best stores the maximum valid window length found so far.
        best: int = 0

        # We expand the window by moving right from 0 to n-1.
        for right, value in enumerate(tasks):
            # Step 1: include the new rightmost task in the window.
            total_sum += value
            top_k_tracker.add(value)

            # Step 2: while the current window is NOT feasible, shrink from the left.
            #
            # A window is feasible if:
            #   total_sum - sum_of_largest_k_values <= limit
            #
            # Explanation:
            # - total_sum counts all tasks
            # - sum_of_largest_k_values is the maximum total time we can "ignore"
            # - subtracting gives the minimum possible remaining sum
            while total_sum - top_k_tracker.top_k_sum() > limit:
                left_value = tasks[left]

                # Remove the leftmost task from both maintained structures.
                total_sum -= left_value
                top_k_tracker.remove(left_value)

                # Move the left boundary rightward.
                left += 1

            # Step 3: now the window is valid, so update the answer.
            current_length = right - left + 1
            if current_length > best:
                best = current_length

        return best


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    tasks_1 = [4, 2, 8, 1, 3]
    limit_1 = 7
    k_1 = 1
    result_1 = solution.longest_feasible_block(tasks_1, limit_1, k_1)
    print("Example 1 result:", result_1)  # Expected: 4

    # Example 2
    tasks_2 = [6, 5, 4, 3, 2]
    limit_2 = 9
    k_2 = 2
    result_2 = solution.longest_feasible_block(tasks_2, limit_2, k_2)
    print("Example 2 result:", result_2)  # Expected: 5

    # Additional quick checks
    tasks_3 = [5]
    limit_3 = 1
    k_3 = 1
    result_3 = solution.longest_feasible_block(tasks_3, limit_3, k_3)
    print("Additional check 1:", result_3)  # Expected: 1

    tasks_4 = [5, 1, 1]
    limit_4 = 2
    k_4 = 0
    result_4 = solution.longest_feasible_block(tasks_4, limit_4, k_4)
    print("Additional check 2:", result_4)  # Expected: 2