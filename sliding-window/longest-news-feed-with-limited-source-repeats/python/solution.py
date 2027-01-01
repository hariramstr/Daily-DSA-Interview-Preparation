"""
Title: Longest News Feed With Limited Source Repeats
Difficulty: Medium
Topic: Sliding Window

Problem Description:
A mobile app stores a user's news feed as an array of source IDs, where each element
represents the publisher of one consecutive article in the order shown on screen.
Product designers want to highlight the longest contiguous portion of the feed such
that no single publisher appears too many times, otherwise that publisher dominates
the reading experience.

Given an integer array sources and an integer limit, return the length of the longest
contiguous subarray in which every distinct source ID appears at most limit times.

In other words, you must find the maximum window [l, r] such that for every source ID
x inside that window, the frequency of x is less than or equal to limit.

A valid solution should run efficiently for large inputs, so approaches that check
every subarray individually will be too slow.

Constraints:
- 1 <= sources.length <= 200000
- 1 <= sources[i] <= 1000000000
- 1 <= limit <= sources.length

Example 1:
Input: sources = [5, 1, 5, 2, 5, 1, 1], limit = 2
Output: 5
Explanation: The subarray [5, 1, 5, 2, 5] is invalid because source 5 appears 3 times.
One longest valid subarray is [1, 5, 2, 5, 1], where source 1 appears 2 times and
source 5 appears 2 times. Its length is 5.

Example 2:
Input: sources = [4, 4, 4, 3, 3, 2, 4], limit = 1
Output: 3
Explanation: Since each source may appear at most once, every valid window must contain
unique source IDs only. One longest valid subarray is [4, 3, 2], which has length 3.

Your task is to implement a function that returns only the maximum length, not the
subarray itself.
"""

from typing import Dict, List


class Solution:
    def max_subarray_length(self, sources: List[int], limit: int) -> int:
        """
        Return the length of the longest contiguous subarray where every distinct
        source ID appears at most `limit` times.

        Args:
            sources: List of source IDs representing the news feed.
            limit: Maximum allowed frequency for any single source ID inside a valid window.

        Returns:
            The maximum length of a contiguous valid subarray.

        Time complexity:
            O(n), where n is the length of `sources`.
            Each element is added to the sliding window once and removed at most once.

        Space complexity:
            O(k), where k is the number of distinct source IDs currently tracked
            in the window frequency map. In the worst case, this can be O(n).
        """
        # This dictionary stores how many times each source ID appears
        # inside the current sliding window.
        #
        # Example:
        # If the current window is [1, 5, 2, 5, 1], then:
        # counts = {1: 2, 5: 2, 2: 1}
        counts: Dict[int, int] = {}

        # `left` is the left boundary of our sliding window.
        # The right boundary will be controlled by the loop variable `right`.
        left: int = 0

        # This will store the best (maximum) valid window length found so far.
        best_length: int = 0

        # We expand the window one element at a time by moving `right` from left to right.
        for right, source_id in enumerate(sources):
            # Step 1: Include the new rightmost element in the window.
            #
            # We increase the frequency count for this source ID because it is now
            # part of the current window [left, right].
            counts[source_id] = counts.get(source_id, 0) + 1

            # Step 2: If adding this element caused its frequency to exceed `limit`,
            # the window is no longer valid.
            #
            # Important observation:
            # Before adding `source_id`, the window was valid.
            # After adding it, only `source_id` could possibly violate the rule,
            # because no other counts changed.
            #
            # Therefore, we only need to shrink the window until the count of
            # `source_id` becomes valid again.
            while counts[source_id] > limit:
                # The element at the left edge is about to leave the window.
                left_source_id: int = sources[left]

                # Decrease its frequency because we are removing it from the window.
                counts[left_source_id] -= 1

                # Move the left boundary one step to the right.
                left += 1

            # Step 3: At this point, the current window [left, right] is valid.
            # Every source ID appears at most `limit` times.
            current_length: int = right - left + 1

            # Step 4: Update the best answer if this valid window is larger.
            if current_length > best_length:
                best_length = current_length

        # After processing all positions, `best_length` is the answer.
        return best_length

    def maxSubarrayLength(self, sources: List[int], limit: int) -> int:
        """
        Compatibility wrapper using camelCase naming.

        Args:
            sources: List of source IDs representing the news feed.
            limit: Maximum allowed frequency for any single source ID inside a valid window.

        Returns:
            The maximum length of a contiguous valid subarray.

        Time complexity:
            O(n), where n is the length of `sources`.

        Space complexity:
            O(k), where k is the number of distinct source IDs in the tracked window.
        """
        return self.max_subarray_length(sources, limit)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    sources_1: List[int] = [5, 1, 5, 2, 5, 1, 1]
    limit_1: int = 2
    result_1: int = solution.max_subarray_length(sources_1, limit_1)
    print(result_1)  # Expected: 5

    # Example 2
    sources_2: List[int] = [4, 4, 4, 3, 3, 2, 4]
    limit_2: int = 1
    result_2: int = solution.max_subarray_length(sources_2, limit_2)
    print(result_2)  # Expected: 3

    # Additional quick checks
    sources_3: List[int] = [1, 2, 3, 4]
    limit_3: int = 1
    result_3: int = solution.max_subarray_length(sources_3, limit_3)
    print(result_3)  # Expected: 4

    sources_4: List[int] = [7, 7, 7, 7]
    limit_4: int = 2
    result_4: int = solution.max_subarray_length(sources_4, limit_4)
    print(result_4)  # Expected: 2