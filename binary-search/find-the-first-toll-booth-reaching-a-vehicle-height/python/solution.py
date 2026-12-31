"""
Title: Find the First Toll Booth Reaching a Vehicle Height

Problem Description:
A highway operator stores the maximum clearance height of toll booths along a route
in a sorted array `clearances`, where `clearances[i]` is the clearance of the
`i`-th booth in non-decreasing order. For an incoming vehicle with height `h`,
you need to return the index of the first toll booth whose clearance is greater
than or equal to `h`. If no booth can fit the vehicle, return `-1`.

Your task is to implement a function that answers one such query efficiently.
Because the array is already sorted, a linear scan works, but the expected
interview solution uses binary search to achieve logarithmic time.

Return the smallest index `i` such that `clearances[i] >= h`.
If every value in `clearances` is smaller than `h`, return `-1`.

Constraints:
- 1 <= clearances.length <= 10^5
- 1 <= clearances[i] <= 10^9
- clearances is sorted in non-decreasing order
- 1 <= h <= 10^9

Example 1:
Input: clearances = [8, 9, 11, 11, 15], h = 10
Output: 2
Explanation: Booths at indices 0 and 1 are too short. The first booth with
clearance at least 10 is 11 at index 2.

Example 2:
Input: clearances = [4, 6, 6, 7], h = 8
Output: -1
Explanation: Every booth has clearance smaller than 8, so no valid booth exists.

This problem tests whether you can correctly apply binary search to find a
leftmost valid position rather than just checking whether a target value exists exactly.
"""

from typing import List


class Solution:
    def first_toll_booth(self, clearances: List[int], h: int) -> int:
        """
        Find the smallest index whose clearance is greater than or equal to h.

        Args:
            clearances: A sorted list of toll booth clearances in non-decreasing order.
            h: The vehicle height that must fit under a booth.

        Returns:
            The leftmost index i such that clearances[i] >= h, or -1 if no such index exists.

        Time complexity:
            O(log n), where n is the number of toll booths, because binary search
            cuts the search space roughly in half each step.

        Space complexity:
            O(1), because only a constant amount of extra memory is used.
        """
        # We will perform a classic "lower bound" binary search.
        #
        # Goal:
        #   Find the FIRST position where the value is >= h.
        #
        # Why binary search works:
        #   The array is sorted in non-decreasing order.
        #   That means once we find a booth with clearance >= h,
        #   every booth to its right is also >= h or at least not smaller in a way
        #   that breaks ordering. So the answer, if it exists, lies at that index
        #   or somewhere to the left.
        #
        # Search boundaries:
        #   left  = start of the array
        #   right = end of the array
        left: int = 0
        right: int = len(clearances) - 1

        # This variable stores the best valid answer found so far.
        # We initialize it to -1 to mean "no valid booth found yet".
        #
        # Whenever we see clearances[mid] >= h, that index is a valid candidate.
        # But it may not be the FIRST such index, so we save it and continue
        # searching on the left half.
        answer: int = -1

        # Continue searching while the current search interval is valid.
        #
        # The interval [left, right] is inclusive.
        while left <= right:
            # Compute the middle index safely.
            #
            # In Python, overflow is not a practical issue for integers,
            # but this form is still the standard and interview-friendly approach.
            mid: int = left + (right - left) // 2

            # Read the middle value once for clarity.
            current_clearance: int = clearances[mid]

            # Case 1:
            # If the middle booth can fit the vehicle, then mid is a valid answer.
            # However, we are not done, because there might be an earlier booth
            # that also works. Since we want the FIRST such booth, we move left.
            if current_clearance >= h:
                answer = mid
                right = mid - 1

            # Case 2:
            # If the middle booth is too short, then every booth at indices <= mid
            # is also too short or not better for finding the first valid booth,
            # because the array is sorted.
            #
            # Therefore, we must search strictly to the right.
            else:
                left = mid + 1

        # After the loop:
        # - If answer stayed -1, no booth had clearance >= h.
        # - Otherwise, answer is the leftmost valid index found.
        return answer


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the problem statement
    clearances_1: List[int] = [8, 9, 11, 11, 15]
    h_1: int = 10
    result_1: int = solution.first_toll_booth(clearances_1, h_1)
    print("Example 1:")
    print(f"clearances = {clearances_1}, h = {h_1}")
    print(f"Output: {result_1}")
    print("Expected: 2")
    print()

    # Example 2 from the problem statement
    clearances_2: List[int] = [4, 6, 6, 7]
    h_2: int = 8
    result_2: int = solution.first_toll_booth(clearances_2, h_2)
    print("Example 2:")
    print(f"clearances = {clearances_2}, h = {h_2}")
    print(f"Output: {result_2}")
    print("Expected: -1")
    print()

    # Additional beginner-friendly checks
    extra_cases: List[tuple[List[int], int]] = [
        ([5], 5),              # exact match at index 0
        ([5], 6),              # no valid booth
        ([3, 3, 3, 3], 3),     # first valid is index 0
        ([1, 2, 4, 6, 9], 7),  # first valid is index 4
        ([2, 5, 5, 5, 8], 5),  # first valid is the leftmost 5 at index 1
    ]

    print("Additional Tests:")
    for clearances, h in extra_cases:
        print(f"clearances = {clearances}, h = {h} -> {solution.first_toll_booth(clearances, h)}")