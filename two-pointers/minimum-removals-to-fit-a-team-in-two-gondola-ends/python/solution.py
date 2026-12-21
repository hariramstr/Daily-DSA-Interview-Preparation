"""
Title: Minimum Removals to Fit a Team in Two Gondola Ends

Problem Description:
A mountain resort uses a long gondola cabin with seats only at the two ends.
For safety, the difference between the heaviest and lightest rider remaining
in the cabin cannot exceed a given limit.

You are given an array `weights` where `weights[i]` is the weight of the `i`th
employee in a team outing. Before boarding, the resort may ask some employees
to skip the ride. After removing any number of employees, the remaining
employees can be arranged in any order, but all of them must ride together in
one cabin.

Your task is to return the minimum number of employees that must be removed so
that among the remaining group, the difference between the maximum and minimum
weight is at most `limit`.

In other words, find the largest subset of employees whose weights all lie
within a range of size `limit`, and return how many employees are outside that
best range.

Efficient approach:
- Sort the weights.
- Use two pointers to maintain the longest contiguous window in sorted order
  where max(window) - min(window) <= limit.
- The answer is total_count - longest_valid_window_size.
"""

from typing import List


class Solution:
    def minimum_removals(self, weights: List[int], limit: int) -> int:
        """
        Compute the minimum number of employees to remove so that the remaining
        employees all have weights within a range of size `limit`.

        Args:
            weights: List of employee weights.
            limit: Maximum allowed difference between the heaviest and lightest
                remaining employee.

        Returns:
            The minimum number of employees that must be removed.

        Time complexity:
            O(n log n), due to sorting. The two-pointer scan itself is O(n).

        Space complexity:
            O(n) in Python because `sorted(weights)` creates a new list.
            The two-pointer logic uses O(1) extra working space beyond that.
        """
        # First, sort the weights.
        #
        # Why sorting helps:
        # - Once the array is sorted, any valid group whose max and min differ
        #   by at most `limit` will appear as a contiguous segment.
        # - That means we do not need to check arbitrary subsets.
        # - Instead, we only need to find the longest contiguous window in the
        #   sorted list where:
        #       sorted_weights[right] - sorted_weights[left] <= limit
        #
        # This transforms the problem into a classic sliding window / two-pointer
        # problem.
        sorted_weights: List[int] = sorted(weights)

        # `left` marks the start of the current window.
        # `best_window_size` stores the largest valid window length found so far.
        left: int = 0
        best_window_size: int = 0

        # Move `right` from left to right across the sorted array.
        #
        # At each step:
        # 1. We include sorted_weights[right] in the current window.
        # 2. If the window becomes invalid (difference too large),
        #    we move `left` forward until the window becomes valid again.
        # 3. We update the best valid window size.
        #
        # Important observation:
        # - Because the array is sorted, the minimum in the current window is
        #   always sorted_weights[left].
        # - The maximum in the current window is always sorted_weights[right].
        # - So the window validity check is very cheap:
        #       sorted_weights[right] - sorted_weights[left] <= limit
        for right in range(len(sorted_weights)):
            # Shrink the window from the left while it violates the allowed range.
            #
            # We use a `while` loop instead of `if` because moving `left` once
            # may not be enough. We keep shrinking until the current window is
            # valid again.
            while sorted_weights[right] - sorted_weights[left] > limit:
                left += 1

            # Now the window [left, right] is valid.
            # Its size is:
            current_window_size: int = right - left + 1

            # If this valid window is larger than any previously seen valid
            # window, record it.
            if current_window_size > best_window_size:
                best_window_size = current_window_size

        # The largest valid group can stay.
        # Everyone else must be removed.
        #
        # Therefore:
        #   minimum removals = total employees - largest valid group size
        return len(weights) - best_window_size


if __name__ == "__main__":
    # Create an instance of the solution class.
    solution = Solution()

    # Example 1:
    # weights = [72, 81, 75, 90, 77], limit = 8
    #
    # Sorted: [72, 75, 77, 81, 90]
    # Valid windows with max-min <= 8:
    # - [72, 75, 77] => diff = 5, size = 3
    # - [75, 77, 81] => diff = 6, size = 3
    # - [72, 75, 77, 81] => diff = 9, invalid
    # - Any window including 90 with 81 gives diff = 9, invalid
    #
    # Best valid size = 3
    # Removals = 5 - 3 = 2
    weights1: List[int] = [72, 81, 75, 90, 77]
    limit1: int = 8
    result1: int = solution.minimum_removals(weights1, limit1)
    print(f"Example 1 result: {result1}")  # Expected: 2

    # Example 2:
    # weights = [60, 62, 63, 64, 68, 69], limit = 4
    #
    # Sorted: [60, 62, 63, 64, 68, 69]
    # Best valid window:
    # - [60, 62, 63, 64] => diff = 4, size = 4
    # - [62, 63, 64, 68] => diff = 6, invalid
    # - [64, 68] => diff = 4, valid but size = 2
    # - [68, 69] => diff = 1, valid but size = 2
    #
    # Best valid size = 4
    # Removals = 6 - 4 = 2
    weights2: List[int] = [60, 62, 63, 64, 68, 69]
    limit2: int = 4
    result2: int = solution.minimum_removals(weights2, limit2)
    print(f"Example 2 result: {result2}")  # Expected: 2

    # Additional small sanity check:
    # If all weights are already within the limit, answer should be 0.
    weights3: List[int] = [50, 52, 53]
    limit3: int = 3
    result3: int = solution.minimum_removals(weights3, limit3)
    print(f"Additional test result: {result3}")  # Expected: 0