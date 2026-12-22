"""
Title: Minimize Unused Space in a Shared Storage Row

Problem Description:
A company is loading equipment cases into a long storage row. Each case has a positive
integer width, and the row has a fixed capacity limit. You are given an array widths
where widths[i] is the width of the i-th case in the current order, and an integer
capacity representing the maximum total width that can fit in the row at one time.

You may choose exactly one contiguous group of cases to place into the row. The total
width of the chosen group must be less than or equal to capacity. Your goal is to
maximize the used width, which is equivalent to minimizing the unused space left in
the row.

Return the minimum unused space after choosing the best contiguous group. If no single
case can fit, return capacity.

This problem is intended to be solved efficiently using the two pointers / sliding
window technique. Since all widths are positive, once a window exceeds capacity,
moving the left pointer forward is enough to restore validity.

Constraints:
- 1 <= widths.length <= 200000
- 1 <= widths[i] <= 1000000000
- 1 <= capacity <= 1000000000
- All values are integers

Example 1:
Input: widths = [4, 2, 7, 1, 3], capacity = 8
Output: 0
Explanation: The contiguous group [7, 1] uses exactly 8 units, so no space is wasted.

Example 2:
Input: widths = [5, 6, 2], capacity = 4
Output: 2
Explanation: The best valid group is [2], which uses 2 units, leaving 2 unused units.
"""

from typing import List


class Solution:
    def min_unused_space(self, widths: List[int], capacity: int) -> int:
        """
        Find the minimum unused space in the storage row by selecting the best
        contiguous subarray whose sum does not exceed capacity.

        Args:
            widths: A list of positive integers representing case widths.
            capacity: The maximum total width allowed for the chosen group.

        Returns:
            The minimum unused space, equal to capacity - best_valid_sum.

        Time complexity:
            O(n), where n is the length of widths, because each pointer moves
            across the array at most once.

        Space complexity:
            O(1), because only a constant amount of extra space is used.
        """
        # We use the classic sliding window / two pointers technique.
        #
        # Why this works:
        # - Every width is positive.
        # - That means when we expand the window by moving the right pointer,
        #   the sum can only stay the same or increase (in fact, it increases).
        # - If the sum becomes too large, the only way to make it valid again
        #   is to move the left pointer forward and remove items from the left.
        #
        # Because of positivity, we never need to move the left pointer backward,
        # which is exactly why this can be solved in linear time.

        # Left boundary of the current window.
        left: int = 0

        # Running sum of the current window widths[left:right+1].
        current_sum: int = 0

        # Best valid sum found so far.
        # This represents the maximum used width that does not exceed capacity.
        best_sum: int = 0

        # Iterate with the right pointer, expanding the window one case at a time.
        for right in range(len(widths)):
            # Add the new rightmost case into the current window.
            current_sum += widths[right]

            # If the window is too large, shrink it from the left until it becomes valid.
            #
            # We use a while loop instead of an if statement because adding one large
            # element may require removing multiple elements from the left before the
            # sum is back within capacity.
            while current_sum > capacity and left <= right:
                current_sum -= widths[left]
                left += 1

            # At this point, the window sum is guaranteed to be <= capacity,
            # so it is a valid candidate.
            #
            # We want the largest valid sum, because larger used width means
            # smaller unused space.
            if current_sum <= capacity:
                best_sum = max(best_sum, current_sum)

        # The answer is the unused space left after using the best valid window.
        return capacity - best_sum


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    widths_1: List[int] = [4, 2, 7, 1, 3]
    capacity_1: int = 8
    result_1: int = solution.min_unused_space(widths_1, capacity_1)
    print(result_1)  # Expected: 0

    # Example 2
    widths_2: List[int] = [5, 6, 2]
    capacity_2: int = 4
    result_2: int = solution.min_unused_space(widths_2, capacity_2)
    print(result_2)  # Expected: 2

    # Additional quick checks
    widths_3: List[int] = [10, 20, 30]
    capacity_3: int = 5
    result_3: int = solution.min_unused_space(widths_3, capacity_3)
    print(result_3)  # Expected: 5

    widths_4: List[int] = [1, 2, 3, 4]
    capacity_4: int = 6
    result_4: int = solution.min_unused_space(widths_4, capacity_4)
    print(result_4)  # Expected: 0