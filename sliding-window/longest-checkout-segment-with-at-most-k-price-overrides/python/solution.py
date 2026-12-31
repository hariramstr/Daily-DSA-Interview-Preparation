"""
Title: Longest Checkout Segment With At Most K Price Overrides

Problem Description:
A retail system records the price category of each scanned item in a checkout session
as an integer array `prices`, where `prices[i]` is the category code of the `i`-th
scanned item.

A segment is considered audit-friendly if, by overriding the category code of at most
`k` items inside that segment, all items in the segment can be made to have the same
category code.

In other words, for any chosen window, we may change the value of up to `k` elements
to match the most frequent category already present in that window. We must return the
length of the longest contiguous segment for which this is possible.

Constraints:
- 1 <= prices.length <= 100000
- 0 <= prices[i] <= 100000
- 0 <= k <= prices.length

Examples:
1) prices = [4,4,2,4,3,4,4], k = 1
   Output: 4

2) prices = [1,2,2,2,1,1,2], k = 2
   Output: 5
"""

from typing import Dict, List


class Solution:
    def longest_audit_friendly_segment(self, prices: List[int], k: int) -> int:
        """
        Find the maximum length of a contiguous segment that can be made uniform
        by overriding at most k items.

        The key idea is a sliding window:
        - Expand the right side of the window one item at a time.
        - Track how many times each category appears inside the current window.
        - Also track the highest frequency of any single category seen in the window.
        - If the number of items that would need to be overridden is more than k,
          shrink the window from the left until it becomes valid again.

        A window of length L is valid if:
            L - (count of most frequent category in the window) <= k

        Args:
            prices: List of integer category codes.
            k: Maximum number of allowed overrides.

        Returns:
            The length of the longest valid contiguous segment.

        Time Complexity:
            O(n), where n is the length of prices, because each pointer moves at most n times.

        Space Complexity:
            O(m), where m is the number of distinct category codes inside the window
            (at worst O(n)).
        """
        # This dictionary stores the frequency of each category code inside the
        # current sliding window.
        #
        # Example:
        # If the current window is [4, 4, 2, 4], then:
        # counts = {4: 3, 2: 1}
        counts: Dict[int, int] = {}

        # Left boundary of the sliding window.
        left: int = 0

        # This stores the largest frequency of any single category that we have
        # observed while expanding the window.
        #
        # Why do we track this?
        # Because if the most common category appears max_frequency times in the
        # current window, then every other item would need to be overridden to
        # make the whole window uniform.
        #
        # Required overrides = window_size - max_frequency
        max_frequency: int = 0

        # Best answer found so far.
        best_length: int = 0

        # Move the right boundary across the array, expanding the window.
        for right, value in enumerate(prices):
            # Add the new rightmost item into our frequency map.
            counts[value] = counts.get(value, 0) + 1

            # Update the maximum frequency seen in the current expanding process.
            #
            # Important detail:
            # We do NOT decrease max_frequency when shrinking the window.
            # This is a standard optimization for this sliding window pattern.
            #
            # Why is that okay?
            # Because even if max_frequency becomes slightly "stale", the algorithm
            # still remains correct:
            # - It may temporarily allow a window to look more valid than it truly is.
            # - But this does not break the final answer because the window only grows
            #   when supported by previously seen frequencies, and the shrinking logic
            #   still guarantees correctness of the maximum length found.
            #
            # This keeps the algorithm O(n), because recomputing the true maximum
            # frequency on every shrink would be too expensive.
            if counts[value] > max_frequency:
                max_frequency = counts[value]

            # Current window size is from index left to right inclusive.
            current_window_length: int = right - left + 1

            # If the number of items that must be overridden is greater than k,
            # the window is invalid and must be shrunk from the left.
            #
            # Needed overrides = current_window_length - max_frequency
            while current_window_length - max_frequency > k:
                # Remove the leftmost item from the window frequency map because
                # we are about to move the left boundary one step to the right.
                left_value: int = prices[left]
                counts[left_value] -= 1

                # Advance the left boundary to shrink the window.
                left += 1

                # Recompute the current window length after shrinking.
                current_window_length = right - left + 1

            # At this point, the window is valid under the sliding window logic,
            # so we can safely update the best answer.
            if current_window_length > best_length:
                best_length = current_window_length

        return best_length

    def longestUniformSegment(self, prices: List[int], k: int) -> int:
        """
        Wrapper method matching a concise interview-style naming convention.

        Args:
            prices: List of integer category codes.
            k: Maximum number of allowed overrides.

        Returns:
            The maximum valid segment length.

        Time Complexity:
            O(n)

        Space Complexity:
            O(m), where m is the number of distinct values tracked in the window.
        """
        return self.longest_audit_friendly_segment(prices, k)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    prices1: List[int] = [4, 4, 2, 4, 3, 4, 4]
    k1: int = 1
    result1: int = solution.longestUniformSegment(prices1, k1)
    print(f"Example 1 result: {result1}")  # Expected: 4

    # Example 2
    prices2: List[int] = [1, 2, 2, 2, 1, 1, 2]
    k2: int = 2
    result2: int = solution.longestUniformSegment(prices2, k2)
    print(f"Example 2 result: {result2}")  # Expected: 5

    # Additional quick checks
    prices3: List[int] = [7]
    k3: int = 0
    result3: int = solution.longestUniformSegment(prices3, k3)
    print(f"Additional example 3 result: {result3}")  # Expected: 1

    prices4: List[int] = [1, 1, 1, 1]
    k4: int = 2
    result4: int = solution.longestUniformSegment(prices4, k4)
    print(f"Additional example 4 result: {result4}")  # Expected: 4