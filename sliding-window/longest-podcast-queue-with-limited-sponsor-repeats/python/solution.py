"""
Title: Longest Podcast Queue With Limited Sponsor Repeats

Problem Description:
A podcast app is building an autoplay queue from a list of consecutive episodes.
Each episode belongs to exactly one sponsor category, represented by an integer
in the array `sponsors`, where `sponsors[i]` is the sponsor category of the
i-th episode.

To avoid listener fatigue, the app wants the longest contiguous block of episodes
such that no sponsor category appears more than `k` times within that block.

Your task is to return the length of the longest valid contiguous subarray of
`sponsors` that satisfies this rule.

A subarray is contiguous, meaning it consists of episodes with indices
l, l+1, ..., r for some 0 <= l <= r < n.

This problem should be solved efficiently for large inputs. A brute-force
solution that checks all subarrays will be too slow.

Constraints:
- 1 <= sponsors.length <= 200000
- 1 <= sponsors[i] <= 1000000000
- 1 <= k <= sponsors.length

Example 1:
Input: sponsors = [4, 1, 4, 2, 4, 1, 3], k = 2
Output: 5
Explanation: One longest valid queue is [1, 4, 2, 4, 1].

Example 2:
Input: sponsors = [7, 7, 8, 8, 7, 9, 8], k = 1
Output: 3
Explanation: A valid longest queue is [7, 9, 8].

We must return only the maximum length of such a contiguous block.
"""

from typing import Dict, List


class Solution:
    def max_subarray_length(self, sponsors: List[int], k: int) -> int:
        """
        Find the length of the longest contiguous subarray where no value appears
        more than k times.

        Args:
            sponsors: List of sponsor category IDs for consecutive episodes.
            k: Maximum allowed frequency of any sponsor category inside the window.

        Returns:
            The maximum length of a valid contiguous subarray.

        Time complexity:
            O(n), where n is the length of sponsors.
            Each element is added to the window once and removed at most once.

        Space complexity:
            O(m), where m is the number of distinct sponsor categories currently
            tracked in the frequency dictionary. In the worst case, O(n).
        """
        # This dictionary stores how many times each sponsor category appears
        # inside the CURRENT sliding window.
        #
        # Example:
        # If the current window is [4, 1, 4, 2], then counts would be:
        # {
        #     4: 2,
        #     1: 1,
        #     2: 1
        # }
        counts: Dict[int, int] = {}

        # `left` is the left boundary of our sliding window.
        # The window will always be sponsors[left:right+1].
        left: int = 0

        # This stores the best (maximum) valid window length we have seen so far.
        best_length: int = 0

        # We expand the window one element at a time by moving `right`.
        for right, sponsor in enumerate(sponsors):
            # Step 1: Include the new sponsor at index `right` into the window.
            #
            # We increase its frequency because it is now part of the current window.
            counts[sponsor] = counts.get(sponsor, 0) + 1

            # Step 2: If adding this sponsor caused its count to exceed `k`,
            # then the current window is invalid.
            #
            # Important observation:
            # Before adding sponsors[right], the window was valid.
            # After adding it, only the count of `sponsor` could have become invalid.
            # No other sponsor count changed.
            #
            # Therefore, we only need to shrink the window until this sponsor's
            # count becomes valid again.
            while counts[sponsor] > k:
                # The element at the left edge is leaving the window.
                left_sponsor: int = sponsors[left]

                # Decrease its count because it is no longer inside the window.
                counts[left_sponsor] -= 1

                # Move the left boundary rightward to shrink the window.
                left += 1

            # Step 3: At this point, the window sponsors[left:right+1] is valid.
            # Every sponsor appears at most k times.
            #
            # Compute its length:
            current_length: int = right - left + 1

            # Update the best answer if this valid window is larger than any
            # previously seen valid window.
            if current_length > best_length:
                best_length = current_length

        # After processing all positions, best_length is the answer.
        return best_length


if __name__ == "__main__":
    solution = Solution()

    sponsors1: List[int] = [4, 1, 4, 2, 4, 1, 3]
    k1: int = 2
    result1: int = solution.max_subarray_length(sponsors1, k1)
    print(result1)  # Expected: 5

    sponsors2: List[int] = [7, 7, 8, 8, 7, 9, 8]
    k2: int = 1
    result2: int = solution.max_subarray_length(sponsors2, k2)
    print(result2)  # Expected: 3