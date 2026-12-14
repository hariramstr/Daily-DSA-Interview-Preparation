"""
Title: Longest Restock Span Within Shelf Capacity

Problem Description:
A grocery warehouse receives a sequence of incoming restock pallets throughout the day.
The i-th pallet contains boxes[i] boxes, and pallets must be processed in the same order
they arrive. The warehouse wants to choose one contiguous block of pallets to unload onto
a temporary shelf before moving them deeper into storage. However, the temporary shelf can
hold at most capacity boxes in total.

Your task is to return the length of the longest contiguous subarray of boxes whose sum is
less than or equal to capacity.

If no pallet can fit on the shelf by itself, return 0.

This problem models finding the largest consecutive processing window that stays within a
fixed resource limit. An efficient solution is expected because the number of pallets can
be large.

Constraints:
- 1 <= boxes.length <= 100000
- 1 <= boxes[i] <= 10000
- 1 <= capacity <= 10^9
- All values are positive integers.

Example 1:
Input: boxes = [4, 2, 1, 7, 3, 2], capacity = 8
Output: 3
Explanation: The longest valid span is [4, 2, 1] with total 7. Any longer contiguous span
exceeds the shelf capacity.

Example 2:
Input: boxes = [9, 1, 2, 3, 1], capacity = 6
Output: 3
Explanation: Pallet 9 cannot fit, but the subarray [2, 3, 1] has sum 6, so the maximum
length is 3.

Return only the maximum number of consecutive pallets that can be selected.
"""

from typing import List


class Solution:
    def longest_restock_span(self, boxes: List[int], capacity: int) -> int:
        """
        Find the maximum length of a contiguous subarray whose sum is at most capacity.

        Because all values in boxes are positive integers, we can use the sliding window
        technique efficiently. We expand the right side of the window to include more
        pallets, and whenever the total exceeds capacity, we shrink the left side until
        the window becomes valid again.

        Args:
            boxes: A list of positive integers where boxes[i] is the number of boxes
                on the i-th pallet.
            capacity: The maximum total number of boxes the temporary shelf can hold.

        Returns:
            The length of the longest contiguous subarray with sum <= capacity.

        Time complexity:
            O(n), where n is the length of boxes, because each index is moved at most
            once by the left pointer and once by the right pointer.

        Space complexity:
            O(1), because only a few extra variables are used.
        """
        # This pointer marks the beginning of the current sliding window.
        # The window always represents a contiguous subarray boxes[left:right+1].
        left: int = 0

        # This variable stores the sum of all values currently inside the window.
        current_sum: int = 0

        # This variable stores the best (maximum) valid window length found so far.
        max_length: int = 0

        # We move the right pointer from left to right across the array exactly once.
        # At each step, we try to include boxes[right] into the current window.
        for right in range(len(boxes)):
            # Expand the window by adding the new rightmost pallet.
            current_sum += boxes[right]

            # If the window sum is too large, it violates the capacity rule.
            # Since all numbers are positive, the only way to reduce the sum is to
            # remove elements from the left side of the window.
            #
            # We keep shrinking until the window becomes valid again:
            # current_sum <= capacity
            while current_sum > capacity and left <= right:
                current_sum -= boxes[left]
                left += 1

            # After the shrinking loop, the current window is valid.
            # Its length is right - left + 1.
            #
            # If every single element seen so far is larger than capacity, then after
            # shrinking, left may become right + 1, which gives a window length of 0.
            # That is fine and correctly represents "no valid subarray ending here."
            window_length: int = right - left + 1

            # Update the best answer if this valid window is longer than any previous one.
            if window_length > max_length:
                max_length = window_length

        # The final answer is the longest valid contiguous span found.
        return max_length


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    boxes1: List[int] = [4, 2, 1, 7, 3, 2]
    capacity1: int = 8
    result1: int = solution.longest_restock_span(boxes1, capacity1)
    print(f"boxes = {boxes1}, capacity = {capacity1} -> {result1}")

    # Example 2
    boxes2: List[int] = [9, 1, 2, 3, 1]
    capacity2: int = 6
    result2: int = solution.longest_restock_span(boxes2, capacity2)
    print(f"boxes = {boxes2}, capacity = {capacity2} -> {result2}")

    # Additional quick checks
    boxes3: List[int] = [10, 11, 12]
    capacity3: int = 5
    result3: int = solution.longest_restock_span(boxes3, capacity3)
    print(f"boxes = {boxes3}, capacity = {capacity3} -> {result3}")

    boxes4: List[int] = [1, 1, 1, 1, 1]
    capacity4: int = 3
    result4: int = solution.longest_restock_span(boxes4, capacity4)
    print(f"boxes = {boxes4}, capacity = {capacity4} -> {result4}")