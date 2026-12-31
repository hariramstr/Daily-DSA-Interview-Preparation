"""
Title: Maximum Bonus from Splitting a Sales Timeline

Problem Description:
You are given an integer array sales of length n, where sales[i] is the revenue earned on day i.
A company wants to split the timeline into exactly three non-empty contiguous phases:
an early phase, a middle phase, and a late phase.

If the split points are chosen so that the phases are:
- sales[0..i]
- sales[i+1..j]
- sales[j+1..n-1]

then the total bonus is defined as:

bonus = minSum(early phase) + maxSum(middle phase) + minSum(late phase)

Where:
- minSum(segment) means the minimum possible sum of any non-empty contiguous subarray
  fully contained inside that segment.
- maxSum(segment) means the maximum possible sum of any non-empty contiguous subarray
  fully contained inside that segment.

Return the maximum bonus over all valid choices of i and j.

Important:
This is NOT the same as taking the whole phase sums.
For each phase, we may choose any non-empty contiguous subarray inside that phase
when computing its contribution. The three chosen subarrays are independent.

Constraints:
- 3 <= n <= 200000
- -10^9 <= sales[i] <= 10^9
- All calculations may require 64-bit signed integers.
"""

from typing import List


class Solution:
    def _build_prefix_min_subarray(self, sales: List[int]) -> List[int]:
        """
        Build an array where result[i] is the minimum subarray sum contained in sales[0..i].

        Args:
            sales: Input revenue array.

        Returns:
            A list prefix_min where prefix_min[i] is the minimum possible sum of any
            non-empty contiguous subarray fully inside the prefix ending at i.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(sales)
        prefix_min: List[int] = [0] * n

        # current_min_ending_here:
        # Minimum subarray sum among all subarrays that MUST end at the current index.
        #
        # This is the "minimum version" of Kadane's algorithm:
        # Either:
        #   1) start a new subarray at sales[i]
        #   2) extend the previous minimum-ending subarray by adding sales[i]
        current_min_ending_here: int = sales[0]

        # prefix_min[0] is simply sales[0], because the only non-empty subarray
        # inside sales[0..0] is [sales[0]] itself.
        prefix_min[0] = sales[0]

        for i in range(1, n):
            # Compute the minimum subarray sum that ends exactly at i.
            current_min_ending_here = min(sales[i], current_min_ending_here + sales[i])

            # The minimum subarray sum anywhere in sales[0..i] is either:
            # - the previous best in sales[0..i-1]
            # - or a subarray that ends at i
            prefix_min[i] = min(prefix_min[i - 1], current_min_ending_here)

        return prefix_min

    def _build_suffix_min_subarray(self, sales: List[int]) -> List[int]:
        """
        Build an array where result[i] is the minimum subarray sum contained in sales[i..n-1].

        Args:
            sales: Input revenue array.

        Returns:
            A list suffix_min where suffix_min[i] is the minimum possible sum of any
            non-empty contiguous subarray fully inside the suffix starting at i.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(sales)
        suffix_min: List[int] = [0] * n

        # current_min_starting_here:
        # Minimum subarray sum among all subarrays that MUST start at the current index.
        #
        # We compute this from right to left.
        # At index i, the best minimum subarray starting at i is either:
        #   1) [sales[i]]
        #   2) [sales[i]] + (minimum subarray starting at i+1)
        current_min_starting_here: int = sales[n - 1]
        suffix_min[n - 1] = sales[n - 1]

        for i in range(n - 2, -1, -1):
            current_min_starting_here = min(sales[i], sales[i] + current_min_starting_here)

            # The minimum subarray sum anywhere in sales[i..n-1] is either:
            # - a subarray starting exactly at i
            # - or the best one entirely inside sales[i+1..n-1]
            suffix_min[i] = min(current_min_starting_here, suffix_min[i + 1])

        return suffix_min

    def _build_prefix_max_subarray(self, sales: List[int]) -> List[int]:
        """
        Build an array where result[i] is the maximum subarray sum contained in sales[0..i].

        Args:
            sales: Input revenue array.

        Returns:
            A list prefix_max where prefix_max[i] is the maximum possible sum of any
            non-empty contiguous subarray fully inside the prefix ending at i.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(sales)
        prefix_max: List[int] = [0] * n

        # Standard Kadane state:
        # maximum subarray sum among all subarrays that end exactly at i.
        current_max_ending_here: int = sales[0]
        prefix_max[0] = sales[0]

        for i in range(1, n):
            current_max_ending_here = max(sales[i], current_max_ending_here + sales[i])
            prefix_max[i] = max(prefix_max[i - 1], current_max_ending_here)

        return prefix_max

    def maximum_bonus(self, sales: List[int]) -> int:
        """
        Compute the maximum bonus obtainable by splitting the array into exactly
        three non-empty contiguous phases.

        The bonus for a split is:
            minSum(early) + maxSum(middle) + minSum(late)

        Args:
            sales: Input revenue array.

        Returns:
            The maximum possible bonus as an integer.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(sales)

        # We need:
        # 1) For every possible early phase ending at i:
        #       minSum(sales[0..i])
        #    This can be precomputed as prefix_min[i].
        #
        # 2) For every possible late phase starting at k:
        #       minSum(sales[k..n-1])
        #    This can be precomputed as suffix_min[k].
        #
        # 3) For every possible middle segment sales[l..r]:
        #       maxSum(sales[l..r])
        #
        # The middle segment changes with both boundaries, so we need a clever way
        # to evaluate all choices efficiently.
        #
        # Key transformation:
        # For a fixed right boundary j of the middle phase, we want:
        #
        #   max over i in [0..j-1] of
        #       prefix_min[i] + maxSum(sales[i+1..j]) + suffix_min[j+1]
        #
        # Since suffix_min[j+1] depends only on j, we can focus on:
        #
        #   max over i of prefix_min[i] + maxSum(sales[i+1..j])
        #
        # Now, maxSum(sales[i+1..j]) is the maximum subarray sum fully inside
        # the middle segment. For any such chosen subarray ending at some t <= j
        # and starting at s >= i+1, we can rewrite:
        #
        #   prefix_min[i] + sum(sales[s..t])
        #
        # For a fixed chosen subarray [s..t], the best i must satisfy i < s,
        # and contributes:
        #
        #   max prefix_min[i] over i in [0..s-1]
        #
        # Therefore, if we define:
        #   best_before_start[s] = max(prefix_min[0], ..., prefix_min[s-1])
        #
        # then the best value for a middle subarray [s..t] is:
        #
        #   best_before_start[s] + sum(sales[s..t])
        #
        # For each j, we need the maximum such value over all subarrays [s..t]
        # with t <= j. This is equivalent to maintaining a Kadane-like DP over
        # "weighted starts":
        #
        #   best_end_at[t] = max(
        #       best_before_start[t] + sales[t],   # start new middle subarray at t
        #       best_end_at[t-1] + sales[t]        # extend previous middle subarray
        #   )
        #
        # and then:
        #   best_up_to[j] = max(best_up_to[j-1], best_end_at[j])
        #
        # Finally:
        #   answer = max over j in [1..n-2] of best_up_to[j] + suffix_min[j+1]
        #
        # This guarantees:
        # - early phase non-empty because start s of middle must satisfy s >= 1,
        #   so there exists at least one i < s.
        # - middle phase non-empty because the chosen subarray is non-empty.
        # - late phase non-empty because j <= n-2, so j+1 exists.

        prefix_min: List[int] = self._build_prefix_min_subarray(sales)
        suffix_min: List[int] = self._build_suffix_min_subarray(sales)

        # best_before_start[s] = maximum prefix_min[i] for i in [0..s-1]
        #
        # This means:
        # if we decide the chosen middle subarray starts at index s,
        # then the best possible early contribution is the best prefix minimum
        # from any valid split point before s.
        best_before_start: List[int] = [0] * n

        # s = 0 cannot be a valid middle start because early phase must be non-empty.
        # We still fill the array consistently; this value will never be used in a valid way.
        best_before_start[0] = prefix_min[0]

        for s in range(1, n):
            best_before_start[s] = max(best_before_start[s - 1], prefix_min[s - 1])

        # We now run a Kadane-style DP over the array to combine:
        #   best early contribution before the middle starts
        # with
        #   the sum of a chosen middle subarray.
        #
        # current_best_end:
        #   maximum value of (best_before_start[start] + sum(sales[start..t]))
        #   among all subarrays that end exactly at current index t.
        #
        # best_up_to:
        #   maximum such value among all subarrays ending anywhere up to current index.
        #
        # We initialize carefully. The earliest valid middle start is index 1,
        # because early phase must contain at least one element.
        current_best_end: int = best_before_start[1] + sales[1]
        best_up_to: int = current_best_end

        # We can form a complete split only when there is at least one element
        # after the middle phase for the late phase. Therefore, the middle phase
        # right boundary j must be at most n-2.
        #
        # We will evaluate candidate answers for each j in [1..n-2].
        answer: int = best_up_to + suffix_min[2]

        for j in range(2, n - 1):
            # Two choices for a best subarray ending at j:
            #
            # 1) Start a new chosen middle subarray at j.
            #    Then its value is:
            #       best_before_start[j] + sales[j]
            #
            # 2) Extend the previous best chosen middle subarray that ended at j-1.
            #    Then its value is:
            #       current_best_end + sales[j]
            current_best_end = max(best_before_start[j] + sales[j], current_best_end + sales[j])

            # Update the best value seen for any chosen middle subarray fully inside sales[1..j].
            best_up_to = max(best_up_to, current_best_end)

            # Complete the split by adding the best late-phase minimum subarray sum
            # in the suffix starting at j+1.
            answer = max(answer, best_up_to + suffix_min[j + 1])

        return answer


if __name__ == "__main__":
    solution = Solution()

    sample_1: List[int] = [3, -4, 2, 5, -1, -6, 4]
    sample_2: List[int] = [-2, -1, 8, -3, 4, -5, 6]

    result_1: int = solution.maximum_bonus(sample_1)
    result_2: int = solution.maximum_bonus(sample_2)

    print("Sample 1:", result_1)
    print("Sample 2:", result_2)