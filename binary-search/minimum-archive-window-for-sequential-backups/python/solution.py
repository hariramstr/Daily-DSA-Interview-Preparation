"""
Title: Minimum Archive Window for Sequential Backups

Problem Description:
A storage system must archive n backup jobs in the given order. The i-th job has size
sizes[i] gigabytes. You have at most m archive windows available during the night.
In one archive window, you may process a contiguous block of jobs, and the total size
of all jobs assigned to that window cannot exceed a chosen capacity C. Jobs cannot be
reordered, split, or skipped, and every job must be archived in exactly one window.

Your task is to find the minimum possible capacity C such that all jobs can be archived
using at most m windows.

This is not asking for the partition itself, only the smallest feasible capacity.
A solution that linearly scans possible capacities will be too slow for the largest inputs.

Return the minimum integer C.

Key observations:
- Jobs must stay in order.
- Each archive window receives a contiguous block.
- We want to minimize the maximum window sum.
- Feasibility is monotonic:
  if a capacity C works, then any larger capacity also works.
- That monotonic property makes binary search the correct tool.
"""

from typing import List


class Solution:
    def can_archive_with_capacity(self, sizes: List[int], m: int, capacity: int) -> bool:
        """
        Check whether all jobs can be archived using at most m windows
        when each window has maximum allowed total size = capacity.

        Args:
            sizes: List of backup job sizes in fixed order.
            m: Maximum number of archive windows allowed.
            capacity: Candidate maximum sum allowed in any single window.

        Returns:
            True if the jobs can be partitioned into at most m contiguous windows
            such that each window sum is <= capacity, otherwise False.

        Time complexity:
            O(n), where n is the number of jobs.

        Space complexity:
            O(1), excluding input storage.
        """
        # We greedily build each window from left to right.
        #
        # Why greedy works here:
        # If we are testing a fixed capacity, the best way to minimize the number
        # of windows used is to pack as many consecutive jobs as possible into the
        # current window before starting a new one.
        #
        # This works because:
        # - Jobs must remain in order.
        # - Splitting earlier than necessary can only increase the number of windows.
        #
        # Therefore, this greedy simulation tells us the minimum number of windows
        # needed for the given capacity.
        windows_used: int = 1
        current_window_sum: int = 0

        for size in sizes:
            # If a single job is larger than the tested capacity, then this capacity
            # is immediately impossible because jobs cannot be split across windows.
            if size > capacity:
                return False

            # If adding this job would exceed the current window's capacity,
            # we must start a new window beginning with this job.
            if current_window_sum + size > capacity:
                windows_used += 1
                current_window_sum = size

                # Early exit optimization:
                # As soon as we exceed the allowed number of windows, we already know
                # this capacity is not feasible.
                if windows_used > m:
                    return False
            else:
                # Otherwise, safely place the job into the current window.
                current_window_sum += size

        # If we finish processing all jobs using at most m windows,
        # then the capacity is feasible.
        return True

    def minimum_archive_capacity(self, sizes: List[int], m: int) -> int:
        """
        Compute the minimum possible archive window capacity needed to process
        all jobs in order using at most m contiguous windows.

        Args:
            sizes: List of backup job sizes in fixed order.
            m: Maximum number of archive windows allowed.

        Returns:
            The smallest integer capacity C such that all jobs can be archived
            using at most m windows.

        Time complexity:
            O(n log S), where:
            - n is the number of jobs
            - S is the search range of capacities, approximately sum(sizes) - max(sizes)

        Space complexity:
            O(1), excluding input storage.
        """
        # Edge-case reasoning:
        #
        # Lower bound:
        # The capacity can never be smaller than the largest single job,
        # because every job must fit entirely inside one window.
        left: int = max(sizes)

        # Upper bound:
        # The capacity can always be the sum of all jobs, which means
        # we place everything into one single window.
        right: int = sum(sizes)

        # We now binary search the answer in the inclusive range [left, right].
        #
        # Why binary search is valid:
        # - If capacity C is feasible, then any capacity > C is also feasible.
        # - If capacity C is not feasible, then any capacity < C is also not feasible.
        #
        # This creates a monotonic True/False boundary:
        #   False False False ... True True True
        # and binary search finds the first True.
        while left < right:
            # Midpoint capacity to test.
            # Using this form avoids overflow in languages with fixed-width integers.
            # In Python overflow is not an issue, but this is still standard practice.
            mid: int = left + (right - left) // 2

            # Test whether this candidate capacity is enough.
            if self.can_archive_with_capacity(sizes, m, mid):
                # If mid works, then the answer is <= mid.
                # So we keep mid in the search space by moving the right boundary down.
                right = mid
            else:
                # If mid does not work, then the answer must be > mid.
                left = mid + 1

        # At loop end, left == right and points to the smallest feasible capacity.
        return left


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    sizes1: List[int] = [8, 2, 7, 4, 5, 6]
    m1: int = 3
    result1: int = solution.minimum_archive_capacity(sizes1, m1)
    print("Example 1:")
    print(f"sizes = {sizes1}, m = {m1}")
    print(f"Minimum archive capacity = {result1}")
    print("Expected = 13")
    print()

    # Example 2
    sizes2: List[int] = [10, 1, 1, 1, 10]
    m2: int = 2
    result2: int = solution.minimum_archive_capacity(sizes2, m2)
    print("Example 2:")
    print(f"sizes = {sizes2}, m = {m2}")
    print(f"Minimum archive capacity = {result2}")
    print("Expected = 13")
    print()

    # Additional sanity checks based on notes

    # If m = n, each job can be its own window, so answer is max(sizes).
    sizes3: List[int] = [3, 9, 2, 8]
    m3: int = 4
    result3: int = solution.minimum_archive_capacity(sizes3, m3)
    print("Sanity Check 1:")
    print(f"sizes = {sizes3}, m = {m3}")
    print(f"Minimum archive capacity = {result3}")
    print("Expected = 9")
    print()

    # If m = 1, all jobs must fit in one window, so answer is sum(sizes).
    sizes4: List[int] = [3, 9, 2, 8]
    m4: int = 1
    result4: int = solution.minimum_archive_capacity(sizes4, m4)
    print("Sanity Check 2:")
    print(f"sizes = {sizes4}, m = {m4}")
    print(f"Minimum archive capacity = {result4}")
    print("Expected = 22")