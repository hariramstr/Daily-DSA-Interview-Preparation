"""
Title: Find the Missing Seat Number in a Reserved Row

Problem Description:
You are given an array `seats` representing reserved seat numbers in a theater row.
The row should contain every seat number from `0` to `n`, but exactly one seat
number is missing from the reservations list. Your task is to return the missing
seat number.

The array has length `n`, which means there should be `n + 1` possible seat numbers
in total. All values in `seats` are distinct, and each value is guaranteed to be
in the range `[0, n]`.

This problem is useful in systems that validate numbered resources, such as seats,
lockers, tickets, or storage bins, where one expected identifier was skipped or lost.
You should solve it efficiently using the properties of the array values rather than
sorting unless necessary.

Constraints:
- 1 <= seats.length <= 10^5
- 0 <= seats[i] <= seats.length
- All values in `seats` are unique

Example 1:
Input: seats = [3, 0, 1]
Output: 2
Explanation: The full range should be [0, 1, 2, 3], so seat 2 is missing.

Example 2:
Input: seats = [0, 1]
Output: 2
Explanation: The full range should be [0, 1, 2], so seat 2 is missing.

Goal:
Return the single missing seat number.
"""

from typing import List


class Solution:
    def missing_seat_number(self, seats: List[int]) -> int:
        """
        Find the single missing seat number from the range [0, n].

        This method uses the arithmetic series sum formula. If the row should contain
        every number from 0 to n, then the expected total sum is:

            n * (n + 1) // 2

        Since exactly one number is missing, subtracting the actual sum of the given
        seat numbers from the expected sum reveals the missing value.

        Args:
            seats: A list of distinct reserved seat numbers of length n, where each
                value is in the range [0, n].

        Returns:
            The missing seat number.

        Time complexity:
            O(n), because we scan through the list once to compute the actual sum.

        Space complexity:
            O(1), because we use only a few extra variables regardless of input size.
        """
        # The length of the input list is n.
        # That means the complete set of valid seat numbers should be from 0 to n inclusive.
        # Example:
        #   seats = [3, 0, 1]
        #   len(seats) = 3
        #   so the full expected range is [0, 1, 2, 3]
        n: int = len(seats)

        # Compute the sum we EXPECT if no seat number were missing.
        #
        # Why this formula works:
        # The sum of all integers from 0 to n is:
        #   n * (n + 1) // 2
        #
        # Examples:
        #   If n = 3, expected sum = 3 * 4 // 2 = 6
        #   Full range is [0, 1, 2, 3], and 0 + 1 + 2 + 3 = 6
        #
        # We use integer division (//) because the result is always a whole number.
        expected_sum: int = n * (n + 1) // 2

        # Compute the ACTUAL sum of the seat numbers that were provided.
        #
        # Since exactly one number is missing, this total will be smaller than the
        # expected sum by exactly that missing number.
        actual_sum: int = 0

        # Go through each reserved seat number and add it to the running total.
        #
        # We use a simple loop here because it is beginner-friendly and makes the
        # process very clear step by step.
        for seat in seats:
            actual_sum += seat

        # The missing seat is the difference between:
        #   what the sum should have been
        # and
        #   what the sum actually is
        #
        # Example 1:
        #   seats = [3, 0, 1]
        #   n = 3
        #   expected_sum = 6
        #   actual_sum = 4
        #   missing = 6 - 4 = 2
        #
        # Example 2:
        #   seats = [0, 1]
        #   n = 2
        #   expected_sum = 3
        #   actual_sum = 1
        #   missing = 3 - 1 = 2
        missing: int = expected_sum - actual_sum

        # Return the missing seat number.
        return missing


if __name__ == "__main__":
    # Create an instance of the Solution class so we can call the method.
    solution = Solution()

    # Sample input 1 from the problem description.
    seats1: List[int] = [3, 0, 1]
    result1: int = solution.missing_seat_number(seats1)
    print(f"Input: {seats1}")
    print(f"Missing seat number: {result1}")
    print("Expected: 2")
    print()

    # Sample input 2 from the problem description.
    seats2: List[int] = [0, 1]
    result2: int = solution.missing_seat_number(seats2)
    print(f"Input: {seats2}")
    print(f"Missing seat number: {result2}")
    print("Expected: 2")
    print()

    # Additional beginner-friendly test cases to show edge behavior.

    # Missing 0
    seats3: List[int] = [1]
    result3: int = solution.missing_seat_number(seats3)
    print(f"Input: {seats3}")
    print(f"Missing seat number: {result3}")
    print("Expected: 0")
    print()

    # Missing the largest value n
    seats4: List[int] = [0, 2, 1, 4]
    result4: int = solution.missing_seat_number(seats4)
    print(f"Input: {seats4}")
    print(f"Missing seat number: {result4}")
    print("Expected: 3")