"""
Title: Count Matching Ends in a Sorted Ribbon Row

Problem Description:
You are given a non-decreasing integer array ribbons representing ribbon lengths laid out
in sorted order. A pair of ribbons is considered a matching-end pair if one ribbon is
chosen from the left side of the array and one ribbon is chosen from the right side of
the array, and both selected ribbons have the same length.

Your task is to count how many index pairs (i, j) satisfy:
    i < j and ribbons[i] == ribbons[j]

Because the array is already sorted, equal values appear in consecutive groups. An
efficient solution should take advantage of this structure instead of checking every
possible pair.

Return the total number of matching-end pairs.

Constraints:
- 1 <= ribbons.length <= 100000
- 0 <= ribbons[i] <= 1000000000
- ribbons is sorted in non-decreasing order

Example 1:
Input: ribbons = [1,1,2,2,2,3]
Output: 4
Explanation: The valid pairs are (0,1), (2,3), (2,4), and (3,4).

Example 2:
Input: ribbons = [4,4,4,4]
Output: 6
Explanation: Every pair of indices forms a valid pair. There are 4 choose 2 = 6 such pairs.
"""

from typing import List


class Solution:
    def count_matching_end_pairs(self, ribbons: List[int]) -> int:
        """
        Count how many index pairs (i, j) satisfy i < j and ribbons[i] == ribbons[j].

        The array is sorted, so equal values appear in one continuous block. For each
        block of size k, the number of valid pairs contributed by that block is:
            k * (k - 1) // 2

        This method scans the array once, finds each block of equal values, computes
        its contribution, and adds it to the answer.

        Args:
            ribbons: A sorted list of non-decreasing integers.

        Returns:
            The total number of equal-value index pairs.

        Time complexity:
            O(n), where n is the length of ribbons, because each element is visited once.

        Space complexity:
            O(1), because only a few variables are used regardless of input size.
        """
        # This variable will store the final total number of valid pairs.
        total_pairs: int = 0

        # We use an index pointer to walk through the sorted array from left to right.
        # Since the array is sorted, all equal values are grouped together.
        # That means if we know the size of one group, we can directly compute how many
        # equal pairs that group contributes without checking every pair individually.
        n: int = len(ribbons)
        i: int = 0

        # Continue until we have processed every element in the array.
        while i < n:
            # The current value starts a new group of equal numbers.
            current_value: int = ribbons[i]

            # j will move forward to find the first index where the value changes.
            # So the group of current_value will be from i up to j - 1.
            j: int = i

            # Move j forward while it still points to the same value.
            # This counts how many times current_value appears consecutively.
            while j < n and ribbons[j] == current_value:
                j += 1

            # The size of the current equal-value block is the distance from i to j.
            group_size: int = j - i

            # If a value appears group_size times, then the number of ways to choose
            # 2 indices from that group is:
            #   C(group_size, 2) = group_size * (group_size - 1) // 2
            #
            # Why this works:
            # - Every pair of distinct positions inside this block has equal values.
            # - Because the positions are different and we choose two indices,
            #   the condition i < j is naturally satisfied by counting combinations.
            total_pairs += group_size * (group_size - 1) // 2

            # Move i to the start of the next group.
            i = j

        return total_pairs

    def solve_with_two_pointers(self, ribbons: List[int]) -> int:
        """
        Alternative method name that solves the same problem.

        Even though the problem mentions a two-pointer idea, the cleanest linear-time
        constant-space solution for counting all equal pairs in a sorted array is to
        process each consecutive block of equal values. This still uses pointer-style
        movement over the array and fully leverages the sorted property.

        Args:
            ribbons: A sorted list of non-decreasing integers.

        Returns:
            The total number of equal-value index pairs.

        Time complexity:
            O(n)

        Space complexity:
            O(1)
        """
        return self.count_matching_end_pairs(ribbons)


if __name__ == "__main__":
    solution = Solution()

    sample_1: List[int] = [1, 1, 2, 2, 2, 3]
    sample_2: List[int] = [4, 4, 4, 4]

    result_1: int = solution.count_matching_end_pairs(sample_1)
    result_2: int = solution.count_matching_end_pairs(sample_2)

    print(f"Input: {sample_1}")
    print(f"Output: {result_1}")
    print("Expected: 4")
    print()

    print(f"Input: {sample_2}")
    print(f"Output: {result_2}")
    print("Expected: 6")