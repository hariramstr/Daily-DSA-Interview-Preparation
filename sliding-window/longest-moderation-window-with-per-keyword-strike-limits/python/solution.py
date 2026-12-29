"""
Title: Longest Moderation Window With Per-Keyword Strike Limits

Problem Description:
A content moderation system processes a stream of flagged posts in chronological order.
Each post is represented by a lowercase keyword string in the array `flags`, where
`flags[i]` is the primary violation keyword attached to the i-th flagged post.

The system also provides an integer `limit`, meaning that within any review batch,
no single keyword is allowed to appear more than `limit` times.

Your task is to find the length of the longest contiguous batch of posts that can be
reviewed together without violating this rule.

Formally, return the maximum length of a contiguous subarray `flags[l..r]` such that
for every distinct keyword in that subarray, its frequency is at most `limit`.

This is a hard sliding window problem because the input can be very large, and a valid
solution must efficiently maintain counts while expanding and shrinking a window.
Naive recomputation for each subarray will time out.

Constraints:
- 1 <= flags.length <= 2 * 10^5
- 1 <= flags[i].length <= 20
- flags[i] contains only lowercase English letters
- 1 <= limit <= flags.length

Example 1:
Input: flags = ["spam","abuse","spam","scam","abuse","spam"], limit = 2
Output: 5

Explanation:
The longest valid batch is ["spam","abuse","spam","scam","abuse"].
In this window:
- "spam" appears 2 times
- "abuse" appears 2 times
- "scam" appears 1 time

Extending the window to include the last "spam" would make "spam" appear 3 times,
which is not allowed.

Example 2:
Input: flags = ["phish","phish","phish","bot","bot","malware"], limit = 1
Output: 3

Explanation:
Any valid batch may contain each keyword at most once.
One longest valid batch is ["phish","bot","malware"] with length 3.
"""

from typing import Dict, List


class Solution:
    def longest_moderation_window(self, flags: List[str], limit: int) -> int:
        """
        Find the maximum length of a contiguous subarray where every keyword appears
        at most `limit` times.

        Args:
            flags: A list of lowercase keyword strings representing flagged posts.
            limit: The maximum allowed frequency of any single keyword in a valid window.

        Returns:
            The length of the longest valid contiguous subarray.

        Time complexity:
            O(n), where n is the length of `flags`.
            Each element is added to the sliding window once and removed at most once.

        Space complexity:
            O(k), where k is the number of distinct keywords currently tracked
            in the frequency dictionary. In the worst case, O(n).
        """
        # This dictionary stores how many times each keyword appears
        # in the current sliding window.
        #
        # Example:
        # If the current window is ["spam", "abuse", "spam"],
        # then counts will be:
        # {
        #     "spam": 2,
        #     "abuse": 1
        # }
        counts: Dict[str, int] = {}

        # `left` is the starting index of the current window.
        # The window will always be flags[left:right+1].
        left: int = 0

        # This variable stores the best (maximum) valid window length found so far.
        best: int = 0

        # We expand the window by moving `right` from left to right across the array.
        for right, keyword in enumerate(flags):
            # Step 1: Include the new keyword at position `right` into the window.
            #
            # We increase its count because it is now part of the current window.
            counts[keyword] = counts.get(keyword, 0) + 1

            # Step 2: If adding this keyword caused its frequency to exceed `limit`,
            # then the current window is invalid.
            #
            # Important observation:
            # Before adding flags[right], the window was valid.
            # After adding it, only the count of `keyword` changed.
            # Therefore, if the window becomes invalid, it is specifically because
            # `keyword` now appears too many times.
            #
            # So we shrink the window from the left until `keyword` is back within limit.
            while counts[keyword] > limit:
                # The element at the left boundary is about to leave the window.
                left_keyword: str = flags[left]

                # Decrease its frequency because we are removing it from the window.
                counts[left_keyword] -= 1

                # Move the left boundary one step to the right.
                left += 1

            # Step 3: At this point, the window is valid again.
            # Every keyword appears at most `limit` times.
            #
            # So we can safely compute the current window length.
            current_length: int = right - left + 1

            # Update the best answer if this valid window is larger than any seen before.
            if current_length > best:
                best = current_length

        # After processing all positions, `best` is the maximum valid window length.
        return best


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    flags1: List[str] = ["spam", "abuse", "spam", "scam", "abuse", "spam"]
    limit1: int = 2
    result1: int = solution.longest_moderation_window(flags1, limit1)
    print("Example 1 Result:", result1)  # Expected: 5

    # Example 2
    flags2: List[str] = ["phish", "phish", "phish", "bot", "bot", "malware"]
    limit2: int = 1
    result2: int = solution.longest_moderation_window(flags2, limit2)
    print("Example 2 Result:", result2)  # Expected: 3

    # Additional quick checks
    flags3: List[str] = ["a"]
    limit3: int = 1
    result3: int = solution.longest_moderation_window(flags3, limit3)
    print("Additional Check 1:", result3)  # Expected: 1

    flags4: List[str] = ["x", "y", "z", "x", "y", "z"]
    limit4: int = 2
    result4: int = solution.longest_moderation_window(flags4, limit4)
    print("Additional Check 2:", result4)  # Expected: 6