"""
Title: Longest Snack Cart Run Within Protein Range

Problem Description:
A campus cafeteria records the protein grams of each snack placed on a moving cart
throughout the day. You are given an integer array proteins where proteins[i] is the
protein content of the i-th snack in order. The nutrition team wants to analyze the
longest contiguous run of snacks such that the difference between the highest protein
value and the lowest protein value in that run is at most limit.

Return the length of the longest contiguous subarray satisfying this rule.

A contiguous run means you must choose snacks that appear next to each other in the
original array. The selected run can contain duplicate values. If the array has only
one element, the answer is 1.

Your solution should be efficient enough for large inputs, so approaches that check
every possible subarray will likely be too slow.

Constraints:
- 1 <= proteins.length <= 100000
- 0 <= proteins[i] <= 1000000000
- 0 <= limit <= 1000000000

Example 1:
Input: proteins = [8, 5, 6, 7, 9], limit = 3
Output: 4
Explanation: The subarray [5, 6, 7, 9] has max = 9 and min = 5, so its range is 4,
which is too large. But [8, 5, 6, 7] has max = 8 and min = 5, range = 3, so it is
valid with length 4. No longer valid subarray exists.

Example 2:
Input: proteins = [4, 4, 4, 10, 6, 7, 8], limit = 2
Output: 3
Explanation: The subarray [4, 4, 4] is valid with range 0 and length 3. Later,
[6, 7, 8] is also valid with range 2 and length 3. Any subarray of length 4 includes
values whose difference exceeds 2.
"""

from collections import deque
from typing import Deque, List


class Solution:
    def longest_subarray(self, proteins: List[int], limit: int) -> int:
        """
        Find the length of the longest contiguous subarray where
        max(subarray) - min(subarray) <= limit.

        Args:
            proteins: List of protein values in snack order.
            limit: Maximum allowed difference between highest and lowest value.

        Returns:
            The maximum length of a valid contiguous subarray.

        Time complexity:
            O(n), where n is the length of proteins.
            Each element is added to and removed from each deque at most once.

        Space complexity:
            O(n) in the worst case for the deques.
        """
        # We use the classic "sliding window" technique.
        #
        # Idea:
        # - Maintain a window [left, right] that always represents a contiguous subarray.
        # - Expand the window by moving "right" forward one step at a time.
        # - If the window becomes invalid (max - min > limit), shrink it from the left
        #   until it becomes valid again.
        #
        # The challenge:
        # - We need to know the current minimum and maximum of the window efficiently.
        # - Recomputing min/max every time would be too slow: O(n) per step.
        #
        # Solution:
        # - Use two monotonic deques:
        #   1) min_deque: stores values in increasing order
        #      -> front always holds the minimum value in the current window
        #   2) max_deque: stores values in decreasing order
        #      -> front always holds the maximum value in the current window
        #
        # Why deques work:
        # - When adding a new value:
        #   * For min_deque, remove larger values from the back because they can never
        #     become the minimum while the new smaller/equal value remains in the window.
        #   * For max_deque, remove smaller values from the back because they can never
        #     become the maximum while the new larger/equal value remains in the window.
        #
        # This guarantees:
        # - The front of min_deque is always the current minimum.
        # - The front of max_deque is always the current maximum.

        left: int = 0
        best_length: int = 0

        # These deques store actual values, not indices.
        # This is sufficient because when the left side moves forward,
        # we compare the outgoing value with the front of each deque.
        min_deque: Deque[int] = deque()
        max_deque: Deque[int] = deque()

        # Move the right boundary of the window from left to right across the array.
        for right, value in enumerate(proteins):
            # -----------------------------
            # Step 1: Insert current value into min_deque
            # -----------------------------
            # We want min_deque to remain increasing.
            # So while the last element is greater than the current value,
            # remove it because it is no longer useful.
            while min_deque and min_deque[-1] > value:
                min_deque.pop()
            min_deque.append(value)

            # -----------------------------
            # Step 2: Insert current value into max_deque
            # -----------------------------
            # We want max_deque to remain decreasing.
            # So while the last element is smaller than the current value,
            # remove it because it is no longer useful.
            while max_deque and max_deque[-1] < value:
                max_deque.pop()
            max_deque.append(value)

            # -----------------------------
            # Step 3: Shrink the window if it is invalid
            # -----------------------------
            # The current window is invalid if:
            # current_max - current_min > limit
            #
            # current_max is max_deque[0]
            # current_min is min_deque[0]
            #
            # While invalid, move "left" forward to make the window smaller.
            while max_deque[0] - min_deque[0] > limit:
                outgoing_value: int = proteins[left]

                # If the outgoing value is exactly the minimum currently tracked
                # at the front of min_deque, remove it from the deque because it
                # is leaving the window.
                if outgoing_value == min_deque[0]:
                    min_deque.popleft()

                # If the outgoing value is exactly the maximum currently tracked
                # at the front of max_deque, remove it from the deque because it
                # is leaving the window.
                if outgoing_value == max_deque[0]:
                    max_deque.popleft()

                # Finally, advance the left boundary of the window.
                left += 1

            # -----------------------------
            # Step 4: Update the best answer
            # -----------------------------
            # At this point, the window [left, right] is guaranteed valid.
            current_length: int = right - left + 1
            if current_length > best_length:
                best_length = current_length

        return best_length


def run_example(proteins: List[int], limit: int) -> int:
    """
    Helper function to run one example using the Solution class.

    Args:
        proteins: List of protein values.
        limit: Maximum allowed difference between max and min in a valid subarray.

    Returns:
        The computed longest valid subarray length.

    Time complexity:
        O(n), where n is the length of proteins.

    Space complexity:
        O(n) in the worst case.
    """
    solver = Solution()
    return solver.longest_subarray(proteins, limit)


if __name__ == "__main__":
    # Example 1 from the problem statement
    proteins_1: List[int] = [8, 5, 6, 7, 9]
    limit_1: int = 3
    result_1: int = run_example(proteins_1, limit_1)
    print("Example 1 Result:", result_1)  # Expected: 4

    # Example 2 from the problem statement
    proteins_2: List[int] = [4, 4, 4, 10, 6, 7, 8]
    limit_2: int = 2
    result_2: int = run_example(proteins_2, limit_2)
    print("Example 2 Result:", result_2)  # Expected: 3

    # Additional simple test: single element
    proteins_3: List[int] = [42]
    limit_3: int = 0
    result_3: int = run_example(proteins_3, limit_3)
    print("Single Element Result:", result_3)  # Expected: 1