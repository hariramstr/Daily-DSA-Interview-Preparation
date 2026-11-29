"""
Title: Closest Fare Pair for a Round Trip

Problem Description:
You are planning a round trip using two separate lists of ticket prices. The first list,
`outbound`, contains prices for flights leaving your city, and the second list,
`returnFare`, contains prices for flights coming back. Both lists are sorted in
non-decreasing order. You are also given an integer `budget` representing the maximum
total amount you want to spend.

Choose exactly one price from `outbound` and exactly one price from `returnFare` such
that their sum is as close as possible to `budget` without exceeding it. Return the
total price of the best pair. If no valid pair exists, return `-1`.

If multiple pairs produce the same best total price, you only need to return that total,
not the actual pair.

The solution should be efficient for large inputs, so a brute-force O(n * m) approach
is not suitable. This problem is intended to test use of a two-pointer strategy on
sorted arrays.

Constraints:
- 1 <= outbound.length, returnFare.length <= 200000
- 1 <= outbound[i], returnFare[i] <= 1000000000
- 1 <= budget <= 2000000000
- `outbound` is sorted in non-decreasing order
- `returnFare` is sorted in non-decreasing order

Example 1:
Input: outbound = [90, 120, 140, 200], returnFare = [80, 110, 130], budget = 250
Output: 250
Explanation: The pair 120 + 130 = 250 exactly matches the budget, so it is the best
possible answer.

Example 2:
Input: outbound = [150, 180, 220], returnFare = [90, 100, 140], budget = 200
Output: -1
Explanation: Every possible pair exceeds the budget, so there is no valid round-trip
combination.
"""

from typing import List


class Solution:
    def closest_fare_pair(self, outbound: List[int], return_fare: List[int], budget: int) -> int:
        """
        Find the maximum possible sum of one outbound fare and one return fare
        that does not exceed the given budget.

        Args:
            outbound: Sorted list of outbound flight prices.
            return_fare: Sorted list of return flight prices.
            budget: Maximum allowed total price.

        Returns:
            The best total price not exceeding budget, or -1 if no valid pair exists.

        Time complexity:
            O(n + m), where n is len(outbound) and m is len(return_fare)

        Space complexity:
            O(1)
        """
        # We will use the classic two-pointer technique because:
        # 1. Both input lists are already sorted in non-decreasing order.
        # 2. We need an efficient alternative to checking every possible pair.
        # 3. Two pointers let us intelligently move through the arrays in linear time.

        # `i` starts at the beginning of the outbound list.
        # This means we begin with the smallest outbound fare.
        i: int = 0

        # `j` starts at the end of the return_fare list.
        # This means we begin with the largest return fare.
        j: int = len(return_fare) - 1

        # `best_total` stores the best valid sum found so far.
        # We initialize it to -1 to represent "no valid pair found yet".
        best_total: int = -1

        # Continue while both pointers are within valid bounds.
        #
        # At each step:
        # - We examine the pair (outbound[i], return_fare[j]).
        # - If the sum is too large, we must reduce it, so we move `j` left.
        # - If the sum is valid, we record it if it is better than previous answers,
        #   then move `i` right to try a larger outbound fare and possibly get closer
        #   to the budget.
        while i < len(outbound) and j >= 0:
            # Compute the current total for the selected pair.
            current_total: int = outbound[i] + return_fare[j]

            # Case 1: Current total is within budget.
            if current_total <= budget:
                # Since this pair is valid, compare it with the best answer seen so far.
                # We want the largest valid total, because that is the closest to budget
                # without going over.
                if current_total > best_total:
                    best_total = current_total

                # Important reasoning:
                # Because return_fare[j] is currently as large as possible for this `i`
                # without us having already ruled it out, this is the best valid pair
                # for the current outbound[i] among all return fares at indices <= j.
                #
                # To possibly get an even better total, we should try a larger outbound fare.
                # So we move `i` to the right.
                i += 1

            # Case 2: Current total exceeds budget.
            else:
                # The sum is too large, so we need a smaller total.
                #
                # Since the arrays are sorted:
                # - Moving `i` right would only increase or keep the outbound fare the same,
                #   which would not help reduce the total.
                # - Therefore, the only useful move is to decrease the return fare by
                #   moving `j` left.
                j -= 1

        # After the loop ends, `best_total` is either:
        # - the largest valid sum found, or
        # - still -1 if no valid pair exists.
        return best_total


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    outbound_1: List[int] = [90, 120, 140, 200]
    return_fare_1: List[int] = [80, 110, 130]
    budget_1: int = 250
    result_1: int = solution.closest_fare_pair(outbound_1, return_fare_1, budget_1)
    print(result_1)  # Expected: 250

    # Example 2
    outbound_2: List[int] = [150, 180, 220]
    return_fare_2: List[int] = [90, 100, 140]
    budget_2: int = 200
    result_2: int = solution.closest_fare_pair(outbound_2, return_fare_2, budget_2)
    print(result_2)  # Expected: -1