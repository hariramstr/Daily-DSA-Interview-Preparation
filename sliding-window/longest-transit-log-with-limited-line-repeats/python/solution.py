"""
Title: Longest Transit Log With Limited Line Repeats

Problem Description:
A city transit team stores a passenger's travel history as an array `lines`, where
`lines[i]` is the transit line ID used for the `i`-th ride in chronological order.
To detect suspicious pass sharing, the team wants to find the longest contiguous
block of rides that looks "diverse enough".

A block is considered valid if no single line ID appears more than `limit` times
inside that block.

Your task is to return the length of the longest contiguous subarray of `lines`
such that, for every distinct line ID in the chosen window, its frequency is at
most `limit`.

Return `0` if `lines` is empty.

Constraints:
- 0 <= lines.length <= 2 * 10^5
- 1 <= lines[i] <= 10^9
- 1 <= limit <= lines.length + 1
- The answer must be computed in better than O(n^2) time.

Examples:
1)
Input: lines = [5,1,5,2,5,1,2,2], limit = 2
Output: 5

2)
Input: lines = [7,7,7,8,8,9,7,8], limit = 1
Output: 3
"""

from typing import Dict, List


class Solution:
    def longest_valid_block(self, lines: List[int], limit: int) -> int:
        """
        Find the length of the longest contiguous subarray where every value
        appears at most `limit` times.

        Args:
            lines: List of transit line IDs in chronological order.
            limit: Maximum allowed frequency for any single line ID inside a valid window.

        Returns:
            The maximum length of a contiguous valid subarray.

        Time Complexity:
            O(n), where n is the length of `lines`.
            Each element is added to the sliding window once and removed at most once.

        Space Complexity:
            O(k), where k is the number of distinct line IDs currently tracked
            in the frequency dictionary. In the worst case, this can be O(n).
        """
        # If the input list is empty, there is no subarray to consider,
        # so the correct answer is immediately 0.
        if not lines:
            return 0

        # This dictionary stores how many times each line ID appears
        # in the current sliding window.
        #
        # Example:
        # If the current window is [5, 1, 5, 2], then:
        # counts = {5: 2, 1: 1, 2: 1}
        counts: Dict[int, int] = {}

        # `left` is the left boundary of the sliding window.
        # The current window will always be lines[left:right+1].
        left: int = 0

        # `best` stores the maximum valid window length found so far.
        best: int = 0

        # We expand the window by moving `right` from left to right
        # across the array one element at a time.
        for right, line_id in enumerate(lines):
            # Step 1: Include the new rightmost element in the window.
            #
            # We increase its frequency because it is now part of the
            # current window.
            counts[line_id] = counts.get(line_id, 0) + 1

            # Step 2: If adding this element caused its frequency to exceed
            # the allowed `limit`, then the window is invalid.
            #
            # Important observation:
            # Before adding `line_id`, the window was valid.
            # Therefore, the only possible reason the window became invalid
            # is that this newly added `line_id` now appears too many times.
            #
            # So we shrink the window from the left until the frequency of
            # `line_id` is back within the allowed limit.
            while counts[line_id] > limit:
                # The element at `left` is about to leave the window,
                # so we decrease its count.
                left_line_id: int = lines[left]
                counts[left_line_id] -= 1

                # Move the left boundary one step to the right,
                # effectively removing that element from the window.
                left += 1

            # Step 3: At this point, the window is valid again.
            #
            # Because we only stop shrinking once the problematic frequency
            # is fixed, every line ID in the window now appears at most `limit` times.
            current_length: int = right - left + 1

            # Update the best answer if this valid window is longer than
            # any valid window we have seen before.
            if current_length > best:
                best = current_length

        # After processing all positions, `best` contains the answer.
        return best


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    lines1: List[int] = [5, 1, 5, 2, 5, 1, 2, 2]
    limit1: int = 2
    result1: int = solution.longest_valid_block(lines1, limit1)
    print("Example 1:")
    print(f"lines = {lines1}")
    print(f"limit = {limit1}")
    print(f"Output = {result1}")
    print("Expected = 5")
    print()

    # Example 2
    lines2: List[int] = [7, 7, 7, 8, 8, 9, 7, 8]
    limit2: int = 1
    result2: int = solution.longest_valid_block(lines2, limit2)
    print("Example 2:")
    print(f"lines = {lines2}")
    print(f"limit = {limit2}")
    print(f"Output = {result2}")
    print("Expected = 3")
    print()

    # Additional edge case: empty input
    lines3: List[int] = []
    limit3: int = 1
    result3: int = solution.longest_valid_block(lines3, limit3)
    print("Edge Case:")
    print(f"lines = {lines3}")
    print(f"limit = {limit3}")
    print(f"Output = {result3}")
    print("Expected = 0")