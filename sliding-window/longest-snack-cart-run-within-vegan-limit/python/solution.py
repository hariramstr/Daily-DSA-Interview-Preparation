"""
Title: Longest Snack Cart Run Within Vegan Limit

Problem Description:
A stadium has a row of snack carts, and each cart is labeled with either 0 or 1.
A value of 1 means the cart offers at least one vegan option, while 0 means it does not.
You are given an integer array carts and an integer k. Your task is to find the length
of the longest contiguous segment of carts that contains at most k carts without vegan options.

In other words, you want the largest window of consecutive carts where the number of 0s
is no more than k. This is useful for planning a walking route for a fan who wants to stay
near mostly vegan-friendly carts while allowing a small number of exceptions.

Return the maximum possible length of such a segment.

A contiguous segment means the carts must appear next to each other in the original array.

Constraints:
- 1 <= carts.length <= 100000
- carts[i] is either 0 or 1
- 0 <= k <= carts.length

Example 1:
Input: carts = [1,1,0,1,0,1,1], k = 1
Output: 4
Explanation: The longest valid segment is [1,1,0,1] or [1,0,1,1]. Each contains only one
cart without vegan options.

Example 2:
Input: carts = [0,1,1,0,0,1,1,1], k = 2
Output: 6
Explanation: One longest valid segment is [1,1,0,0,1,1]. It contains exactly two carts
without vegan options, which is allowed.

Expected Approach:
A linear-time sliding window solution is expected.
"""

from typing import List


class Solution:
    def longest_snack_cart_run(self, carts: List[int], k: int) -> int:
        """
        Find the maximum length of a contiguous segment containing at most k zeroes.

        Args:
            carts: A list of integers where each value is either 0 or 1.
            k: The maximum number of 0s allowed inside the chosen contiguous segment.

        Returns:
            The length of the longest valid contiguous segment.

        Time complexity:
            O(n), where n is the length of carts, because each element is processed
            at most twice: once by the right pointer and once by the left pointer.

        Space complexity:
            O(1), because only a few variables are used regardless of input size.
        """
        # This variable marks the left boundary of our current sliding window.
        # The window will always represent a contiguous segment carts[left:right+1].
        left: int = 0

        # This counts how many carts without vegan options (0s) are currently
        # inside the window. We must keep this count <= k for the window to be valid.
        zero_count: int = 0

        # This stores the best (maximum) valid window length we have seen so far.
        max_length: int = 0

        # We expand the window one cart at a time by moving the right pointer
        # from the beginning of the array to the end.
        for right in range(len(carts)):
            # If the newly included cart is 0, then the number of non-vegan carts
            # inside the current window increases by 1.
            if carts[right] == 0:
                zero_count += 1

            # At this point, the window may have become invalid if zero_count > k.
            # While the window is invalid, we shrink it from the left side until
            # it becomes valid again.
            #
            # Why use a while loop instead of an if statement?
            # Because removing just one element may not be enough. If the window
            # still contains too many 0s after one removal, we must continue shrinking.
            while zero_count > k:
                # If the cart leaving the window is a 0, then we must decrease
                # the count of non-vegan carts currently inside the window.
                if carts[left] == 0:
                    zero_count -= 1

                # Move the left boundary to the right, effectively removing
                # carts[left] from the current window.
                left += 1

            # After the while loop finishes, the window is guaranteed to be valid:
            # it contains at most k zeroes.
            #
            # The current window length is:
            # right - left + 1
            current_length: int = right - left + 1

            # Update the best answer if this valid window is longer than any
            # valid window we have seen before.
            if current_length > max_length:
                max_length = current_length

        # After checking all possible windows in a single pass, max_length
        # contains the length of the longest valid contiguous segment.
        return max_length


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    carts1: List[int] = [1, 1, 0, 1, 0, 1, 1]
    k1: int = 1
    result1: int = solution.longest_snack_cart_run(carts1, k1)
    print("Example 1 Result:", result1)  # Expected: 4

    # Example 2
    carts2: List[int] = [0, 1, 1, 0, 0, 1, 1, 1]
    k2: int = 2
    result2: int = solution.longest_snack_cart_run(carts2, k2)
    print("Example 2 Result:", result2)  # Expected: 6

    # Additional sample tests for beginner-friendly verification
    carts3: List[int] = [1, 1, 1, 1]
    k3: int = 0
    result3: int = solution.longest_snack_cart_run(carts3, k3)
    print("Additional Test 1 Result:", result3)  # Expected: 4

    carts4: List[int] = [0, 0, 0, 0]
    k4: int = 2
    result4: int = solution.longest_snack_cart_run(carts4, k4)
    print("Additional Test 2 Result:", result4)  # Expected: 2

    carts5: List[int] = [1, 0, 1, 0, 1, 0, 1]
    k5: int = 2
    result5: int = solution.longest_snack_cart_run(carts5, k5)
    print("Additional Test 3 Result:", result5)  # Expected: 5