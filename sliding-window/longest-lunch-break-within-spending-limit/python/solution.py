"""
Title: Longest Lunch Break Within Spending Limit

Problem Description:
You are given an array costs where costs[i] is the price of the i-th food item bought
during a workday, in the exact order the items were purchased. You are also given an
integer budget. A lunch break is defined as any contiguous segment of purchases.

Your task is to find the maximum number of consecutive purchases that can fit within
the given budget, meaning the sum of the chosen segment is less than or equal to budget.

Return the length of the longest such contiguous segment. If no single purchase can be
afforded, return 0.

This problem models a common interview pattern: maintaining a moving range while its
total cost stays valid. Since all costs are non-negative, an efficient sliding window
solution can expand the right end of the window and shrink the left end whenever the
running total exceeds the budget.

Constraints:
- 1 <= costs.length <= 100000
- 0 <= costs[i] <= 10000
- 0 <= budget <= 1000000000

Examples:
1) costs = [2, 1, 3, 2, 1], budget = 5
   Output: 2

2) costs = [4, 0, 1, 2, 1], budget = 3
   Correct Output: 3

Important note about Example 2:
The original prompt text contains a contradiction where it first says output 4, but then
its own explanation shows that length 4 is not valid because [0,1,2,1] sums to 4, which
exceeds the budget 3. The correct answer is 3, achieved by the segment [0,1,2].
"""

from typing import List


class Solution:
    def longest_lunch_break(self, costs: List[int], budget: int) -> int:
        """
        Find the maximum length of a contiguous subarray whose sum is at most budget.

        Args:
            costs: A list of non-negative integers representing purchase costs.
            budget: The maximum allowed total cost for a contiguous segment.

        Returns:
            The length of the longest contiguous segment with sum <= budget.

        Time Complexity:
            O(n), where n is the length of costs.
            Each element is added to the window once and removed at most once.

        Space Complexity:
            O(1), because only a few variables are used regardless of input size.
        """
        # We use the classic "sliding window" technique.
        #
        # Why sliding window works here:
        # - All values in costs are non-negative.
        # - That means when we expand the window to the right, the sum can only stay
        #   the same or increase.
        # - If the sum becomes too large, the only way to make it smaller is to move
        #   the left side of the window to the right.
        #
        # This property allows us to scan the array efficiently in linear time.

        # left:
        #   The starting index of the current window.
        left: int = 0

        # current_sum:
        #   The sum of the elements currently inside the window [left, right].
        current_sum: int = 0

        # best_length:
        #   The maximum valid window length found so far.
        best_length: int = 0

        # We move "right" from left to right across the array, expanding the window.
        for right in range(len(costs)):
            # Step 1: Include the new element at index "right" into the window.
            current_sum += costs[right]

            # Step 2: If the window is invalid (sum > budget), shrink it from the left
            # until it becomes valid again.
            #
            # We use a while loop instead of an if statement because removing one item
            # may not be enough. The sum might still be too large, so we keep shrinking.
            while current_sum > budget and left <= right:
                current_sum -= costs[left]
                left += 1

            # Step 3: At this point, the window [left, right] is guaranteed to be valid
            # (or empty in edge cases, though here it will still represent a valid range
            # after shrinking because costs are non-negative).
            #
            # We compute its length and update the best answer if this window is longer.
            current_length: int = right - left + 1
            if current_length > best_length:
                best_length = current_length

        # If no single item can be afforded, best_length naturally remains 0.
        return best_length

    def max_consecutive_purchases_within_budget(self, costs: List[int], budget: int) -> int:
        """
        Wrapper method that calls the main sliding window solution.

        Args:
            costs: A list of non-negative integers representing purchase costs.
            budget: The maximum allowed total cost for a contiguous segment.

        Returns:
            The length of the longest contiguous segment with sum <= budget.

        Time Complexity:
            O(n), where n is the length of costs.

        Space Complexity:
            O(1).
        """
        return self.longest_lunch_break(costs, budget)


if __name__ == "__main__":
    solution = Solution()

    # Sample input 1 from the prompt
    costs1: List[int] = [2, 1, 3, 2, 1]
    budget1: int = 5
    result1: int = solution.longest_lunch_break(costs1, budget1)
    print("Example 1:")
    print(f"costs = {costs1}")
    print(f"budget = {budget1}")
    print(f"Longest valid contiguous segment length = {result1}")
    print()

    # Sample input 2 from the prompt
    # The prompt's stated output says 4, but that is incorrect.
    # The correct answer is 3 because:
    # - [0,1,2] sums to 3 and has length 3
    # - [0,1,2,1] sums to 4, which exceeds the budget
    costs2: List[int] = [4, 0, 1, 2, 1]
    budget2: int = 3
    result2: int = solution.longest_lunch_break(costs2, budget2)
    print("Example 2:")
    print(f"costs = {costs2}")
    print(f"budget = {budget2}")
    print(f"Longest valid contiguous segment length = {result2}")
    print()

    # Additional edge case: no single purchase can be afforded
    costs3: List[int] = [5, 6, 7]
    budget3: int = 4
    result3: int = solution.longest_lunch_break(costs3, budget3)
    print("Edge Case:")
    print(f"costs = {costs3}")
    print(f"budget = {budget3}")
    print(f"Longest valid contiguous segment length = {result3}")