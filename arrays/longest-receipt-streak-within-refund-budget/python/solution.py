"""
Title: Longest Receipt Streak Within Refund Budget

Problem Description:
You are given an integer array receipts where receipts[i] represents the net dollar
impact of the i-th transaction in a chronological checkout log. A positive value
means the store earned money from that transaction, while a negative value means
the store issued a refund or loss. You are also given an integer refundBudget.

Find the length of the longest contiguous streak of transactions such that the total
refund amount inside the streak does not exceed refundBudget. The refund amount of
a streak is defined as the sum of the absolute values of all negative numbers in
that subarray. Positive transactions do not consume any refund budget.

For example, for the streak [5, -2, 4, -3], the refund amount is 2 + 3 = 5.

Return the maximum possible length of such a contiguous streak.

This is an arrays problem focused on identifying a valid window under a running cost
constraint. An efficient solution should avoid checking every possible subarray.

Constraints:
- 1 <= receipts.length <= 100000
- -10000 <= receipts[i] <= 10000
- 0 <= refundBudget <= 1000000000

Example 1:
Input: receipts = [4, -2, 3, -1, 2, -3, 5], refundBudget = 3
Output: 5
Explanation: The longest valid streak is [4, -2, 3, -1, 2]. Its total refund amount
is 2 + 1 = 3, which matches the budget. Any longer streak includes the -3 refund
and exceeds the budget.

Example 2:
Input: receipts = [-4, 1, -2, 6, -1, 2], refundBudget = 4
Output: 4
Explanation: One optimal streak is [1, -2, 6, -1]. The total refund amount is 2 + 1 = 3.
The full array is invalid because its refund amount is 4 + 2 + 1 = 7.

Notes:
- A streak may contain only positive numbers, in which case its refund amount is 0.
- If every single negative transaction exceeds the budget and there are no positive-only
  longer windows, the answer may still be 1 if a single non-negative transaction exists.
"""

from typing import List


class Solution:
    def longest_receipt_streak(self, receipts: List[int], refundBudget: int) -> int:
        """
        Find the maximum length of a contiguous subarray whose total refund amount
        does not exceed the given budget.

        The refund amount of a window is the sum of absolute values of all negative
        numbers inside that window. Positive and zero values contribute nothing to
        the refund cost.

        Args:
            receipts: List of transaction values in chronological order.
            refundBudget: Maximum allowed total refund amount in a valid streak.

        Returns:
            The length of the longest valid contiguous streak.

        Time complexity:
            O(n), where n is the number of transactions. Each element is added to
            the sliding window once and removed at most once.

        Space complexity:
            O(1), excluding the input array, because only a few variables are used.
        """
        # We use the classic "sliding window" / "two pointers" technique.
        #
        # Why this works:
        # - The "cost" of a window is the sum of refund amounts from negative values.
        # - Every transaction contributes a non-negative amount to that cost:
        #     * positive number -> contributes 0
        #     * zero            -> contributes 0
        #     * negative number -> contributes abs(value)
        # - Because all contributions are non-negative, when we expand the right side
        #   of the window, the total cost can only stay the same or increase.
        # - If the cost becomes too large, we can move the left side forward until
        #   the window becomes valid again.
        #
        # This monotonic behavior is exactly what makes sliding window correct and efficient.

        # Left boundary of the current window.
        left: int = 0

        # Running refund cost of the current window [left, right].
        current_refund_cost: int = 0

        # Best answer found so far.
        max_length: int = 0

        # Iterate with "right" as the expanding end of the window.
        for right in range(len(receipts)):
            # Step 1: Add the new transaction at index "right" into the window.
            #
            # Only negative values consume refund budget.
            # If receipts[right] is negative, its refund contribution is abs(receipts[right]),
            # which is the same as -receipts[right].
            if receipts[right] < 0:
                current_refund_cost += -receipts[right]

            # Step 2: If the window is invalid (cost too high), shrink it from the left.
            #
            # We keep moving "left" forward until the refund cost is within budget again.
            while current_refund_cost > refundBudget:
                # Before removing receipts[left] from the window, if it is negative,
                # we must subtract its refund contribution from the running cost.
                if receipts[left] < 0:
                    current_refund_cost -= -receipts[left]

                # Move the left boundary rightward, effectively removing that element.
                left += 1

            # Step 3: At this point, the window [left, right] is guaranteed valid.
            # Compute its length and update the best answer if this window is longer.
            current_length: int = right - left + 1
            if current_length > max_length:
                max_length = current_length

        # After processing all possible right endpoints, max_length is the answer.
        return max_length


def run_examples() -> None:
    """
    Run sample test cases and print the results.

    Args:
        None

    Returns:
        None

    Time complexity:
        O(k * n) in total for k examples, where n is the size of each input array.

    Space complexity:
        O(1), excluding input storage.
    """
    solution = Solution()

    # Example 1 from the problem statement.
    receipts_1: List[int] = [4, -2, 3, -1, 2, -3, 5]
    refund_budget_1: int = 3
    result_1: int = solution.longest_receipt_streak(receipts_1, refund_budget_1)
    print("Example 1:")
    print(f"receipts = {receipts_1}")
    print(f"refundBudget = {refund_budget_1}")
    print(f"Output = {result_1}")
    print("Expected = 5")
    print()

    # Example 2 from the problem statement.
    receipts_2: List[int] = [-4, 1, -2, 6, -1, 2]
    refund_budget_2: int = 4
    result_2: int = solution.longest_receipt_streak(receipts_2, refund_budget_2)
    print("Example 2:")
    print(f"receipts = {receipts_2}")
    print(f"refundBudget = {refund_budget_2}")
    print(f"Output = {result_2}")
    print("Expected = 4")
    print()

    # Additional beginner-friendly checks.
    extra_cases: List[tuple[List[int], int]] = [
        ([1, 2, 3], 0),            # all non-negative, full array valid
        ([-5], 4),                 # single negative exceeds budget, no valid non-empty window longer than 0
        ([0, -1, 0, 2], 1),        # zeros and one small refund
        ([-2, -2, -2], 2),         # only one negative can fit
        ([5, -2, 4, -3], 5),       # entire array valid
    ]

    print("Additional Tests:")
    for receipts, budget in extra_cases:
        result = solution.longest_receipt_streak(receipts, budget)
        print(f"receipts = {receipts}, refundBudget = {budget}, longest streak = {result}")


if __name__ == "__main__":
    run_examples()