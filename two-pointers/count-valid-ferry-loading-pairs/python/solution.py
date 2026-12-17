"""
Title: Count Valid Ferry Loading Pairs

Problem Description:
A ferry company has a line of vehicles waiting to board. Each vehicle has a length
given in meters. For safety reasons, the company wants to count how many pairs of
vehicles can be loaded together in the same lane, where the combined length of the
two vehicles is within a permitted inclusive range [minLength, maxLength].

You are given an integer array lengths where lengths[i] is the length of the i-th
vehicle. Count the number of index pairs (i, j) such that i < j and
minLength <= lengths[i] + lengths[j] <= maxLength.

The array is not guaranteed to be sorted. A correct and efficient solution is
expected for large inputs, so a brute-force O(n^2) approach will not pass all test
cases. Think carefully about how sorting and a two-pointer counting strategy can
help count valid pairs in bulk.

Return the total number of valid pairs.

Constraints:
- 2 <= lengths.length <= 200000
- 1 <= lengths[i] <= 1000000000
- 1 <= minLength <= maxLength <= 2000000000
- The answer may not fit in a 32-bit integer, so use 64-bit arithmetic where needed.

Examples:
1) lengths = [4, 7, 2, 9, 5], minLength = 10, maxLength = 12
   Correct output: 3
   Valid index pairs are:
   - (0, 1) => 4 + 7 = 11
   - (1, 4) => 7 + 5 = 12
   - (2, 3) => 2 + 9 = 11

2) lengths = [1, 3, 3, 6, 8], minLength = 6, maxLength = 9
   Correct output: 5
"""

from typing import List


class Solution:
    def _count_pairs_with_sum_at_most(self, lengths: List[int], limit: int) -> int:
        """
        Count how many index pairs (i, j), with i < j, have lengths[i] + lengths[j] <= limit.

        This helper assumes the input list is already sorted in non-decreasing order.
        It uses the classic two-pointer technique to count many valid pairs at once.

        Args:
            lengths: Sorted list of vehicle lengths.
            limit: Maximum allowed pair sum.

        Returns:
            The number of pairs whose sum is less than or equal to limit.

        Time complexity:
            O(n), where n is the length of lengths.

        Space complexity:
            O(1), ignoring the input storage.
        """
        # We place one pointer at the beginning (smallest value)
        # and one pointer at the end (largest value).
        left: int = 0
        right: int = len(lengths) - 1

        # This will store the total number of valid pairs found.
        count: int = 0

        # Continue while the two pointers refer to different elements.
        # We need left < right because a pair must use two distinct indices.
        while left < right:
            current_sum: int = lengths[left] + lengths[right]

            # If the current smallest + current largest is within the limit,
            # then something very powerful becomes true because the array is sorted:
            #
            # lengths[left] + lengths[right] <= limit
            #
            # Since lengths[left+1], lengths[left+2], ... are all >= lengths[left],
            # that does NOT help directly for this fixed right.
            #
            # But for the fixed left, every index k in [left+1, right] satisfies:
            # lengths[left] + lengths[k] <= lengths[left] + lengths[right] <= limit
            #
            # Why? Because lengths[k] <= lengths[right] for all k <= right.
            #
            # So if the pair (left, right) works, then ALL pairs:
            # (left, left+1), (left, left+2), ..., (left, right)
            # also work.
            #
            # That means we can count them all in one step:
            # number of such pairs = right - left
            if current_sum <= limit:
                count += right - left

                # After counting all pairs that start with 'left',
                # we move left forward to consider the next starting element.
                left += 1
            else:
                # If the sum is too large, then using the current 'right' with 'left'
                # is invalid. Because the array is sorted, pairing this same 'right'
                # with any index > left would only make the sum even larger.
                #
                # So the only way to reduce the sum is to move 'right' leftward.
                right -= 1

        return count

    def count_valid_pairs(self, lengths: List[int], minLength: int, maxLength: int) -> int:
        """
        Count the number of index pairs (i, j), with i < j, such that
        minLength <= lengths[i] + lengths[j] <= maxLength.

        The key idea is:
        1. Sort the array.
        2. Count pairs with sum <= maxLength.
        3. Count pairs with sum <= minLength - 1.
        4. Subtract the second count from the first.

        This works because:
        count(sum in [minLength, maxLength]) =
            count(sum <= maxLength) - count(sum <= minLength - 1)

        Args:
            lengths: List of vehicle lengths.
            minLength: Inclusive lower bound for valid pair sums.
            maxLength: Inclusive upper bound for valid pair sums.

        Returns:
            Total number of valid index pairs.

        Time complexity:
            O(n log n), due to sorting. The two-pointer counting passes are O(n).

        Space complexity:
            O(n) in Python in practice for sorting behavior / copied list,
            or O(1) extra if sorting in place is considered aside from implementation details.
        """
        # We sort the array because the two-pointer counting strategy relies on order.
        #
        # Why sorting helps:
        # - It lets us reason about how sums change when pointers move.
        # - It allows bulk counting instead of checking every pair individually.
        #
        # Without sorting, there is no efficient way to know how many pairs become valid
        # when one pointer moves.
        sorted_lengths: List[int] = sorted(lengths)

        # Count all pairs whose sum is at most the upper bound.
        pairs_at_most_max: int = self._count_pairs_with_sum_at_most(sorted_lengths, maxLength)

        # Count all pairs whose sum is strictly less than the lower bound.
        # "Strictly less than minLength" is the same as "<= minLength - 1"
        # because all values are integers.
        pairs_below_min: int = self._count_pairs_with_sum_at_most(sorted_lengths, minLength - 1)

        # Subtracting removes all pairs that are too small,
        # leaving exactly those in the inclusive target range.
        return pairs_at_most_max - pairs_below_min


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    lengths1: List[int] = [4, 7, 2, 9, 5]
    min_length1: int = 10
    max_length1: int = 12
    result1: int = solution.count_valid_pairs(lengths1, min_length1, max_length1)
    print("Example 1 Result:", result1)  # Expected: 3

    # Example 2
    lengths2: List[int] = [1, 3, 3, 6, 8]
    min_length2: int = 6
    max_length2: int = 9
    result2: int = solution.count_valid_pairs(lengths2, min_length2, max_length2)
    print("Example 2 Result:", result2)  # Expected: 5

    # Additional quick sanity checks
    lengths3: List[int] = [5, 5]
    min_length3: int = 10
    max_length3: int = 10
    result3: int = solution.count_valid_pairs(lengths3, min_length3, max_length3)
    print("Sanity Check 1 Result:", result3)  # Expected: 1

    lengths4: List[int] = [1, 2, 3, 4]
    min_length4: int = 100
    max_length4: int = 200
    result4: int = solution.count_valid_pairs(lengths4, min_length4, max_length4)
    print("Sanity Check 2 Result:", result4)  # Expected: 0