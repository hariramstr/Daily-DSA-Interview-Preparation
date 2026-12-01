"""
Title: Count Campsite Pairs With Valid Firewood Difference

Problem Description:
You are given an integer array firewood where firewood[i] represents the number of
firewood bundles stored at the i-th campsite. You are also given two integers
lowDiff and highDiff. A pair of campsites (i, j) is considered valid if i < j and
the absolute difference between their firewood counts is between lowDiff and
highDiff, inclusive.

Return the total number of valid pairs.

Because the number of campsites can be large, a brute-force O(n^2) solution may be
too slow. The intended solution should take advantage of sorting and a two-pointers
style counting strategy.

Note that campsites with the same firewood count may still form a valid pair if 0
lies within the allowed difference range. Also note that the array is not guaranteed
to be sorted.

Constraints:
- 1 <= firewood.length <= 100000
- 0 <= firewood[i] <= 1000000000
- 0 <= lowDiff <= highDiff <= 1000000000
- The answer may not fit in a 32-bit integer, so use 64-bit arithmetic where needed.
"""

from typing import List


class Solution:
    def count_pairs_with_difference_at_most(self, firewood: List[int], limit: int) -> int:
        """
        Count how many pairs (i, j) with i < j have absolute difference <= limit.

        Since the array is sorted before this method is used, and for sorted values
        arr[i] <= arr[j] when i < j, the absolute difference becomes simply:
        arr[j] - arr[i].

        We use a classic two-pointers / sliding-window idea:
        - Expand the right pointer one step at a time.
        - Move the left pointer forward only when the difference becomes too large.
        - For each right pointer position, every index from left to right - 1 forms
          a valid pair with right.

        Args:
            firewood: Sorted list of campsite firewood counts.
            limit: Maximum allowed difference.

        Returns:
            Total number of pairs whose difference is at most limit.

        Time complexity:
            O(n), where n is the length of firewood.

        Space complexity:
            O(1) extra space, not counting the input list.
        """
        # If the limit is negative, no pair can ever satisfy "difference <= limit"
        # because absolute differences are always >= 0.
        if limit < 0:
            return 0

        n: int = len(firewood)

        # This will store the total number of valid pairs.
        total_pairs: int = 0

        # "left" marks the smallest index that can still pair with the current "right"
        # while keeping the difference <= limit.
        left: int = 0

        # We move "right" from left to right through the sorted array.
        for right in range(n):
            # While the current window violates the allowed maximum difference,
            # move "left" forward to shrink the window.
            #
            # Because the array is sorted:
            # firewood[right] - firewood[left] is the largest difference involving
            # the current right endpoint and the smallest value in the window.
            #
            # If even that is too large, then left cannot be part of any valid pair
            # with this right, so we advance left.
            while firewood[right] - firewood[left] > limit:
                left += 1

            # At this point, every index k in [left, right - 1] satisfies:
            # firewood[right] - firewood[k] <= limit
            #
            # Why?
            # Because the array is sorted, any k >= left has value >= firewood[left],
            # so its difference with firewood[right] is no larger than the difference
            # with firewood[left].
            #
            # Number of such valid partners for "right" is:
            # right - left
            total_pairs += right - left

        return total_pairs

    def countValidPairs(self, firewood: List[int], lowDiff: int, highDiff: int) -> int:
        """
        Return the number of pairs (i, j), i < j, whose absolute difference is within
        [lowDiff, highDiff], inclusive.

        Main idea:
        1. Sort the array so that for i < j, the absolute difference becomes
           firewood[j] - firewood[i].
        2. Count pairs with difference <= highDiff.
        3. Count pairs with difference <= lowDiff - 1.
        4. Subtract the second count from the first count to get pairs whose
           difference lies in [lowDiff, highDiff].

        This "count up to a threshold" trick is very common because it turns a
        bounded-range counting problem into two easier prefix-style counting problems.

        Args:
            firewood: List of firewood bundle counts at campsites.
            lowDiff: Minimum allowed absolute difference.
            highDiff: Maximum allowed absolute difference.

        Returns:
            Total number of valid pairs.

        Time complexity:
            O(n log n) due to sorting, plus O(n) for the two-pointer counting.

        Space complexity:
            O(1) extra space beyond sorting requirements. Python's sort may use
            implementation-dependent auxiliary space.
        """
        # Sorting is the key preprocessing step.
        #
        # Why sort?
        # In an unsorted array, absolute differences do not behave in a monotonic way,
        # which makes two-pointers difficult.
        #
        # After sorting:
        # - For any i < j, firewood[i] <= firewood[j]
        # - Therefore |firewood[j] - firewood[i]| = firewood[j] - firewood[i]
        # - This monotonic structure allows efficient counting.
        firewood.sort()

        # Count all pairs whose difference is at most the upper bound.
        pairs_up_to_high: int = self.count_pairs_with_difference_at_most(firewood, highDiff)

        # Count all pairs whose difference is strictly less than lowDiff,
        # which is the same as difference <= lowDiff - 1.
        pairs_below_low: int = self.count_pairs_with_difference_at_most(firewood, lowDiff - 1)

        # Subtract to keep only those pairs with:
        # lowDiff <= difference <= highDiff
        return pairs_up_to_high - pairs_below_low


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    firewood1: List[int] = [4, 1, 7, 3, 9]
    lowDiff1: int = 2
    highDiff1: int = 5
    result1: int = solution.countValidPairs(firewood1, lowDiff1, highDiff1)
    print("Example 1 Result:", result1)  # Expected: 7

    # Example 2
    firewood2: List[int] = [5, 5, 5, 8]
    lowDiff2: int = 0
    highDiff2: int = 3
    result2: int = solution.countValidPairs(firewood2, lowDiff2, highDiff2)
    print("Example 2 Result:", result2)  # Expected: 6

    # Additional quick sanity checks
    firewood3: List[int] = [1]
    lowDiff3: int = 0
    highDiff3: int = 10
    result3: int = solution.countValidPairs(firewood3, lowDiff3, highDiff3)
    print("Single Element Result:", result3)  # Expected: 0

    firewood4: List[int] = [1, 2, 3, 4]
    lowDiff4: int = 1
    highDiff4: int = 1
    result4: int = solution.countValidPairs(firewood4, lowDiff4, highDiff4)
    print("Exact Difference 1 Result:", result4)  # Expected: 3