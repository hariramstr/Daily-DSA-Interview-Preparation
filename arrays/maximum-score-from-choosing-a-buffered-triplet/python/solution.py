"""
Title: Maximum Score from Choosing a Buffered Triplet

Problem Description:
You are given an integer array nums representing quality scores of checkpoints along a route.
Your task is to choose three indices i, j, and k such that:

    i < j < k
    j - i >= 2
    k - j >= 2

This means there must be at least one unused checkpoint between every pair of chosen indices.

The score of a valid triplet is:

    nums[i] + nums[j] + nums[k]

Return the maximum possible score among all valid triplets.
If no valid triplet exists, return -1.

Constraints:
- 1 <= nums.length <= 200000
- -1000000000 <= nums[i] <= 1000000000

Examples:
1.
Input: nums = [5, 1, 9, 2, 7, 3, 8]
Output: 24

Explanation:
A valid best choice is indices (2, 4, 6):
- 2 < 4 < 6
- 4 - 2 = 2
- 6 - 4 = 2
Score = 9 + 7 + 8 = 24

2.
Input: nums = [4, 10, 6, 1]
Output: -1

Explanation:
The array is too short to choose three indices with the required spacing.
"""

from typing import List


class Solution:
    def maximum_buffered_triplet_score(self, nums: List[int]) -> int:
        """
        Compute the maximum score of a valid buffered triplet.

        A buffered triplet uses indices (i, j, k) such that:
        - i < j < k
        - j - i >= 2
        - k - j >= 2

        The score is nums[i] + nums[j] + nums[k].

        Args:
            nums: List of integer checkpoint scores.

        Returns:
            The maximum possible triplet score if a valid triplet exists, otherwise -1.

        Time complexity:
            O(n), where n is the length of nums.

        Space complexity:
            O(n), for prefix and suffix maximum arrays.
        """
        # Store the length once so we do not repeatedly call len(nums).
        n: int = len(nums)

        # The smallest valid index pattern is (0, 2, 4), which needs at least 5 elements.
        # If the array is shorter than 5, it is impossible to leave one unused element
        # between each chosen pair.
        if n < 5:
            return -1

        # ---------------------------------------------------------------------
        # STEP 1: Build a prefix maximum array.
        #
        # left_max[i] will store the maximum value among nums[0..i].
        #
        # Why do we need this?
        # For a chosen middle index j, the left index i must satisfy i <= j - 2.
        # So the best possible left contribution for this j is simply:
        #     max(nums[0], nums[1], ..., nums[j - 2])
        #
        # If we precompute prefix maxima, we can answer that in O(1) time.
        # ---------------------------------------------------------------------
        left_max: List[int] = [0] * n
        left_max[0] = nums[0]

        for i in range(1, n):
            # At each position, the best value seen so far is either:
            # - the previous best prefix maximum, or
            # - the current element itself
            left_max[i] = max(left_max[i - 1], nums[i])

        # ---------------------------------------------------------------------
        # STEP 2: Build a suffix maximum array.
        #
        # right_max[i] will store the maximum value among nums[i..n-1].
        #
        # Why do we need this?
        # For a chosen middle index j, the right index k must satisfy k >= j + 2.
        # So the best possible right contribution for this j is:
        #     max(nums[j + 2], nums[j + 3], ..., nums[n - 1])
        #
        # If we precompute suffix maxima, we can answer that in O(1) time.
        # ---------------------------------------------------------------------
        right_max: List[int] = [0] * n
        right_max[n - 1] = nums[n - 1]

        for i in range(n - 2, -1, -1):
            # At each position, the best value from this index to the end is either:
            # - the current element itself, or
            # - the best suffix maximum starting one step to the right
            right_max[i] = max(nums[i], right_max[i + 1])

        # ---------------------------------------------------------------------
        # STEP 3: Try every valid middle index j.
        #
        # Since we need one unused element on both sides:
        # - j must be at least 2, so that i can be at most j - 2
        # - j must be at most n - 3, so that k can be at least j + 2
        #
        # For each j:
        #   best_left  = left_max[j - 2]
        #   best_right = right_max[j + 2]
        #   score      = best_left + nums[j] + best_right
        #
        # Then we keep the maximum score over all possible middle positions.
        # ---------------------------------------------------------------------
        best_score: int = -10**30

        for j in range(2, n - 2):
            # Best possible left value that respects the spacing rule.
            best_left: int = left_max[j - 2]

            # Best possible right value that respects the spacing rule.
            best_right: int = right_max[j + 2]

            # Score using the current middle element nums[j].
            current_score: int = best_left + nums[j] + best_right

            # Update the global answer if this triplet is better.
            if current_score > best_score:
                best_score = current_score

        return best_score

    def maximumScore(self, nums: List[int]) -> int:
        """
        Wrapper method using a shorter interview-style name.

        Args:
            nums: List of integer checkpoint scores.

        Returns:
            The maximum buffered triplet score, or -1 if impossible.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        return self.maximum_buffered_triplet_score(nums)


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the problem statement.
    nums1: List[int] = [5, 1, 9, 2, 7, 3, 8]
    result1: int = solution.maximumScore(nums1)
    print(f"Input: {nums1}")
    print(f"Output: {result1}")
    print("Expected: 24")
    print()

    # Example 2 from the problem statement.
    nums2: List[int] = [4, 10, 6, 1]
    result2: int = solution.maximumScore(nums2)
    print(f"Input: {nums2}")
    print(f"Output: {result2}")
    print("Expected: -1")
    print()

    # Additional quick checks for beginners to see behavior.
    extra_tests: List[List[int]] = [
        [1, 2, 3, 4, 5],          # Only possible middle is index 2 -> 1 + 3 + 5 = 9
        [-5, -1, -3, -2, -4],     # Valid triplet exists, answer should be -12
        [10, 1, 20, 1, 30, 1, 40] # Best should be 20 + 30 + 40 = 90 using (2, 4, 6)
    ]

    for test in extra_tests:
        print(f"Input: {test}")
        print(f"Output: {solution.maximumScore(test)}")
        print()