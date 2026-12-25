"""
Title: Longest Snack Cart Run Within Caffeine Limit

Problem Description:
A campus snack cart records the caffeine content of each drink sold during a day in the
order the drinks were purchased. You are given an integer array drinks where drinks[i]
is the caffeine amount in milligrams of the i-th drink, and an integer limit representing
the maximum total caffeine allowed for a promotional bundle.

Your task is to find the length of the longest contiguous sequence of purchases that can
be grouped into one bundle such that the sum of caffeine values in that sequence is less
than or equal to limit.

In other words, return the maximum size of a contiguous subarray whose sum does not
exceed limit.

This problem models a common interview pattern: maintaining a valid moving range while
expanding and shrinking it efficiently. A brute-force solution that checks all subarrays
will be too slow for large inputs.

Constraints:
- 1 <= drinks.length <= 100000
- 0 <= drinks[i] <= 10000
- 0 <= limit <= 1000000000
- All caffeine values are non-negative

Example 1:
Input: drinks = [40, 30, 20, 50, 10], limit = 80
Output: 3
Explanation: The longest valid contiguous bundle is [40, 30, 20], which has total
caffeine 90? That is too large, so it is invalid. Valid length-3 bundles include
[20, 50, 10] with sum 80, so the answer is 3.

Example 2:
Input: drinks = [15, 15, 15, 15], limit = 30
Output: 2
Explanation: Any two consecutive drinks sum to 30, which is allowed. Any three
consecutive drinks sum to 45, which exceeds the limit, so the maximum length is 2.
"""

from typing import List


class Solution:
    def longest_bundle_within_limit(self, drinks: List[int], limit: int) -> int:
        """
        Find the maximum length of a contiguous subarray whose sum is less than or equal to limit.

        Args:
            drinks: A list of non-negative integers representing caffeine amounts.
            limit: The maximum allowed sum for a valid contiguous bundle.

        Returns:
            The length of the longest contiguous subarray with sum <= limit.

        Time complexity:
            O(n), where n is the length of drinks, because each element is added to the
            window once and removed from the window at most once.

        Space complexity:
            O(1), because only a few variables are used regardless of input size.
        """
        # We use the classic sliding window technique.
        #
        # Why sliding window works here:
        # - All values are non-negative.
        # - That means when we expand the window to the right, the sum can only stay the same
        #   or increase.
        # - If the sum becomes too large, we can move the left side forward to reduce it.
        #
        # This property is exactly what makes sliding window efficient for this problem.
        # If negative numbers were allowed, this approach would not be reliable.

        # left:
        #   The starting index of the current window.
        left: int = 0

        # current_sum:
        #   The sum of all values currently inside the window [left, right].
        current_sum: int = 0

        # best_length:
        #   The longest valid window length found so far.
        best_length: int = 0

        # We move the right pointer one step at a time, expanding the window.
        for right in range(len(drinks)):
            # Add the new rightmost drink into the current window sum.
            current_sum += drinks[right]

            # At this point, the window is [left, right].
            # It may or may not be valid.
            #
            # If the sum is too large, we must shrink from the left until the window
            # becomes valid again.
            while current_sum > limit and left <= right:
                # Remove the leftmost value from the sum because we are about to move
                # the left boundary one step to the right.
                current_sum -= drinks[left]
                left += 1

            # After the while-loop finishes, the window sum is guaranteed to be <= limit.
            # So the current window is valid, and we can measure its length.
            current_length: int = right - left + 1

            # Update the best answer if this valid window is longer than anything seen before.
            if current_length > best_length:
                best_length = current_length

        # After processing every possible right boundary, best_length holds the answer.
        return best_length

    def maxSubarrayLengthWithinLimit(self, drinks: List[int], limit: int) -> int:
        """
        Wrapper method that returns the longest valid contiguous bundle length.

        Args:
            drinks: A list of non-negative integers representing caffeine amounts.
            limit: The maximum allowed sum for a valid contiguous bundle.

        Returns:
            The maximum size of a contiguous subarray with sum <= limit.

        Time complexity:
            O(n), where n is the number of drinks.

        Space complexity:
            O(1).
        """
        return self.longest_bundle_within_limit(drinks, limit)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    drinks1: List[int] = [40, 30, 20, 50, 10]
    limit1: int = 80
    result1: int = solution.maxSubarrayLengthWithinLimit(drinks1, limit1)
    print("Example 1 Result:", result1)  # Expected: 3

    # Example 2
    drinks2: List[int] = [15, 15, 15, 15]
    limit2: int = 30
    result2: int = solution.maxSubarrayLengthWithinLimit(drinks2, limit2)
    print("Example 2 Result:", result2)  # Expected: 2

    # Additional beginner-friendly checks
    drinks3: List[int] = [0, 0, 0, 0]
    limit3: int = 0
    result3: int = solution.maxSubarrayLengthWithinLimit(drinks3, limit3)
    print("Additional Test 1 Result:", result3)  # Expected: 4

    drinks4: List[int] = [100]
    limit4: int = 50
    result4: int = solution.maxSubarrayLengthWithinLimit(drinks4, limit4)
    print("Additional Test 2 Result:", result4)  # Expected: 0

    drinks5: List[int] = [10, 20, 30]
    limit5: int = 60
    result5: int = solution.maxSubarrayLengthWithinLimit(drinks5, limit5)
    print("Additional Test 3 Result:", result5)  # Expected: 3