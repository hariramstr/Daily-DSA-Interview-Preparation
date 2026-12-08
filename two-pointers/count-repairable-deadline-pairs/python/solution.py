"""
Title: Count Repairable Deadline Pairs

Problem Description:
You are given an array deadlines of n integers where deadlines[i] represents the
scheduled completion time of the i-th job in minutes. Two jobs can be handled by
the same technician if the difference between their deadlines is at most d minutes,
since the technician can adjust both jobs within that tolerance window.

Your task is to count how many distinct pairs of jobs (i, j) with i < j are
repairable together, meaning |deadlines[i] - deadlines[j]| <= d.

The input array is not guaranteed to be sorted. Because n can be large, an O(n^2)
solution will be too slow. A more efficient approach is expected.

Return the total number of valid pairs.

Constraints:
- 1 <= n <= 200000
- 0 <= deadlines[i] <= 1000000000
- 0 <= d <= 1000000000
- The answer may be larger than 32-bit integer range, so use a 64-bit integer type
  where necessary.

Example 1:
Input: deadlines = [12, 5, 9, 13, 20], d = 4
Output: 4

Example 2:
Input: deadlines = [7, 7, 7, 10], d = 0
Output: 3
"""

from typing import List


class Solution:
    def count_repairable_pairs(self, deadlines: List[int], d: int) -> int:
        """
        Count how many distinct pairs of jobs have deadline difference at most d.

        The method sorts the deadlines first, then uses a sliding window with two
        pointers. For each right pointer position, it finds the leftmost index that
        still keeps the window valid. Every element between left and right - 1 can
        pair with the current right element.

        Args:
            deadlines: List of job deadlines in minutes.
            d: Maximum allowed difference between two deadlines.

        Returns:
            Total number of valid pairs.

        Time complexity:
            O(n log n) due to sorting, plus O(n) for the two-pointer scan.

        Space complexity:
            O(n) in Python in the practical sense because sorting may use additional
            memory internally. The two-pointer logic itself uses O(1) extra space.
        """
        # If there are fewer than 2 jobs, no pair can be formed.
        # This is not strictly necessary because the loop would naturally return 0,
        # but it makes the edge case explicit and beginner-friendly.
        if len(deadlines) < 2:
            return 0

        # Sorting is the key first step.
        #
        # Why sort?
        # ----------
        # The condition we care about is:
        #     |deadlines[i] - deadlines[j]| <= d
        #
        # After sorting, for any pair where i < j in the sorted array, we know:
        #     deadlines[j] >= deadlines[i]
        #
        # So the absolute value is no longer needed, because:
        #     |deadlines[j] - deadlines[i]| = deadlines[j] - deadlines[i]
        #
        # This turns the problem into:
        #     deadlines[right] - deadlines[left] <= d
        #
        # That structure is perfect for a sliding window / two-pointer approach.
        deadlines.sort()

        # 'left' marks the beginning of the current valid window.
        # 'right' will expand from left to right across the sorted array.
        left: int = 0

        # 'total_pairs' stores the final answer.
        # Python integers automatically grow large, so they safely handle values
        # beyond 32-bit range.
        total_pairs: int = 0

        # We move 'right' one step at a time.
        #
        # At each position:
        #   1. We ensure the window [left, right] is valid, meaning
        #      deadlines[right] - deadlines[left] <= d.
        #   2. If it is not valid, we move 'left' forward until it becomes valid.
        #   3. Once valid, every index from left to right - 1 can pair with right.
        #
        # Why is that true?
        # -----------------
        # Because the array is sorted. If deadlines[right] - deadlines[left] <= d,
        # then for any k where left <= k < right:
        #     deadlines[left] <= deadlines[k] <= deadlines[right]
        # so:
        #     deadlines[right] - deadlines[k] <= deadlines[right] - deadlines[left] <= d
        #
        # Therefore, the current 'right' element forms a valid pair with all
        # previous elements inside the window.
        for right in range(len(deadlines)):
            # Shrink the window from the left until the difference between the
            # current largest value (deadlines[right]) and the smallest value in
            # the window (deadlines[left]) is at most d.
            #
            # This loop only moves 'left' forward, never backward, which is why
            # the total two-pointer scan is O(n), not O(n^2).
            while deadlines[right] - deadlines[left] > d:
                left += 1

            # Now the window [left, right] is valid.
            #
            # The number of valid pairs that end at index 'right' is exactly the
            # number of earlier elements inside this valid window:
            #     right - left
            #
            # Example:
            #   If left = 2 and right = 5, then valid partners for index 5 are:
            #   indices 2, 3, 4  -> total = 3 = 5 - 2
            total_pairs += right - left

        return total_pairs


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    deadlines1: List[int] = [12, 5, 9, 13, 20]
    d1: int = 4
    result1: int = solution.count_repairable_pairs(deadlines1, d1)
    print("Example 1 Result:", result1)  # Expected: 4

    # Example 2
    deadlines2: List[int] = [7, 7, 7, 10]
    d2: int = 0
    result2: int = solution.count_repairable_pairs(deadlines2, d2)
    print("Example 2 Result:", result2)  # Expected: 3

    # Additional quick checks
    deadlines3: List[int] = [1]
    d3: int = 10
    result3: int = solution.count_repairable_pairs(deadlines3, d3)
    print("Single Element Result:", result3)  # Expected: 0

    deadlines4: List[int] = [1, 2, 3, 4]
    d4: int = 10
    result4: int = solution.count_repairable_pairs(deadlines4, d4)
    print("All Pairs Valid Result:", result4)  # Expected: 6

    deadlines5: List[int] = [1, 10, 20, 30]
    d5: int = 5
    result5: int = solution.count_repairable_pairs(deadlines5, d5)
    print("No Valid Pairs Result:", result5)  # Expected: 0