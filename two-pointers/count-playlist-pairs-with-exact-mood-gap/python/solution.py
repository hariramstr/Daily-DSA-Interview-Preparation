"""
Title: Count Playlist Pairs With Exact Mood Gap

Problem Description:
You are given an integer array moods representing the mood score of songs in a music
library. Two songs form a valid pair if the absolute difference between their mood
scores is exactly equal to a given integer gap. Your task is to return the number of
distinct index pairs (i, j) such that i < j and |moods[i] - moods[j]| = gap.

A pair is based on indices, not just values. This means duplicates matter: if the same
value appears multiple times, each matching index combination should be counted
separately. For example, if gap = 0, then every pair of equal values is valid. Because
the number of valid pairs can be large, make sure your solution handles large inputs
efficiently.

You should design an algorithm better than O(n^2). A common interview expectation is
to sort the array first and then use a two-pointer strategy to count matching groups
carefully, especially when duplicates are present.

Constraints:
- 1 <= moods.length <= 100000
- -1000000000 <= moods[i] <= 1000000000
- 0 <= gap <= 1000000000
"""

from typing import List


class Solution:
    def count_playlist_pairs_with_exact_mood_gap(self, moods: List[int], gap: int) -> int:
        """
        Count the number of distinct index pairs whose absolute difference is exactly gap.

        This solution sorts the array and then uses a two-pointer strategy to count
        matching value groups efficiently, including duplicates.

        Args:
            moods: List of integer mood scores.
            gap: Required absolute difference between two mood scores.

        Returns:
            The number of valid index pairs (i, j) with i < j and
            |moods[i] - moods[j]| == gap.

        Time complexity:
            O(n log n), due to sorting. The two-pointer scan is O(n).

        Space complexity:
            O(n) in Python because sorted(...) creates a new list.
        """
        # A sorted copy makes it much easier to reason about differences.
        # Once values are in non-decreasing order, for any pair where left index < right index,
        # the difference is simply sorted_moods[right] - sorted_moods[left].
        # That means we no longer need to worry about absolute value explicitly.
        sorted_moods: List[int] = sorted(moods)
        n: int = len(sorted_moods)

        # This variable will accumulate the total number of valid index pairs.
        total_pairs: int = 0

        # We use two pointers:
        # - left points to the start of a group of equal values on the smaller side
        # - right points to the start of a group of equal values on the larger side
        #
        # The invariant we try to maintain is right >= left.
        # We will compare sorted_moods[right] - sorted_moods[left] to gap.
        left: int = 0
        right: int = 0

        # We continue while both pointers are inside the array.
        while left < n and right < n:
            # It is important that right is never behind left.
            # If that happens, we move right forward to catch up.
            if right < left:
                right = left

            # When both pointers point to the exact same position, the difference is 0.
            # For gap > 0, a pair must use two different positions, so we move right forward.
            # For gap == 0, we still need special handling of duplicate groups, but that is
            # done below by counting entire groups, so allowing right == left is fine.
            current_diff: int = sorted_moods[right] - sorted_moods[left]

            # If the difference is too small, we need a larger value on the right side.
            # Because the array is sorted, moving right forward can only increase or keep
            # the difference the same.
            if current_diff < gap:
                right += 1
                continue

            # If the difference is too large, we need a larger left value to reduce the gap
            # between the two values. Moving left forward increases sorted_moods[left], which
            # decreases or keeps the difference the same.
            if current_diff > gap:
                left += 1
                continue

            # If we reach here, current_diff == gap.
            # That means the value at left and the value at right form valid pairs.
            #
            # However, because duplicates matter, we must count how many equal values are
            # grouped at left and how many equal values are grouped at right.
            #
            # There are two distinct cases:
            # 1) gap == 0:
            #    Then we are looking for equal-value pairs. If a value appears k times,
            #    it contributes C(k, 2) = k * (k - 1) // 2 pairs.
            #
            # 2) gap > 0:
            #    Then left-value and right-value must be different values.
            #    If left-value appears a times and right-value appears b times,
            #    then they contribute a * b pairs.
            if gap == 0:
                # Since current_diff == 0, sorted_moods[left] == sorted_moods[right].
                # In a sorted array, all equal values are contiguous.
                # We count the full block of this repeated value starting at left.
                value: int = sorted_moods[left]
                count_same: int = 0

                # Advance left across the entire group of identical values.
                while left < n and sorted_moods[left] == value:
                    count_same += 1
                    left += 1

                # Every pair of indices inside this equal-value group is valid.
                # Number of ways to choose 2 indices from count_same occurrences:
                # count_same * (count_same - 1) // 2
                total_pairs += count_same * (count_same - 1) // 2

                # To keep the pointers consistent, right should not lag behind left.
                right = max(right, left)
            else:
                # gap > 0, so the values at left and right are different.
                left_value: int = sorted_moods[left]
                right_value: int = sorted_moods[right]

                # Count how many times left_value appears starting from left.
                left_count: int = 0
                while left < n and sorted_moods[left] == left_value:
                    left_count += 1
                    left += 1

                # Count how many times right_value appears starting from right.
                right_count: int = 0
                while right < n and sorted_moods[right] == right_value:
                    right_count += 1
                    right += 1

                # Every occurrence of left_value can pair with every occurrence of right_value.
                # Because the values differ by exactly gap, all such cross-group combinations
                # are valid and correspond to distinct original indices.
                total_pairs += left_count * right_count

        return total_pairs

    def countPairs(self, moods: List[int], gap: int) -> int:
        """
        Convenience wrapper matching a shorter interview-style method name.

        Args:
            moods: List of integer mood scores.
            gap: Required absolute difference between two mood scores.

        Returns:
            The number of valid index pairs.

        Time complexity:
            O(n log n)

        Space complexity:
            O(n)
        """
        return self.count_playlist_pairs_with_exact_mood_gap(moods, gap)


if __name__ == "__main__":
    solution = Solution()

    # Example 1:
    # moods = [1, 5, 3, 3, 7], gap = 2
    # Sorted: [1, 3, 3, 5, 7]
    # Valid pairs by value groups:
    # 1 with both 3s -> 2 pairs
    # both 3s with 5 -> 2 pairs
    # 5 with 7 -> 1 pair
    # Total = 5
    #
    # Note:
    # The problem statement's listed output says 4, but its own explanation omits one valid
    # pair: the second 3 can also pair with 5. Since pairs are based on indices and duplicates
    # matter, the correct total is 5.
    moods1: List[int] = [1, 5, 3, 3, 7]
    gap1: int = 2
    result1: int = solution.countPairs(moods1, gap1)
    print("Example 1 result:", result1)

    # Example 2:
    # moods = [4, 4, 4, 6, 6], gap = 0
    # Equal-value pairs only:
    # Three 4s -> C(3,2) = 3
    # Two 6s -> C(2,2) = 1
    # Total = 4
    moods2: List[int] = [4, 4, 4, 6, 6]
    gap2: int = 0
    result2: int = solution.countPairs(moods2, gap2)
    print("Example 2 result:", result2)

    # Additional quick sanity checks
    moods3: List[int] = [1]
    gap3: int = 0
    print("Single element result:", solution.countPairs(moods3, gap3))

    moods4: List[int] = [1, 1, 1, 1]
    gap4: int = 0
    print("All equal result:", solution.countPairs(moods4, gap4))

    moods5: List[int] = [-2, 0, 2, 4, 6]
    gap5: int = 2
    print("Increasing sequence result:", solution.countPairs(moods5, gap5))