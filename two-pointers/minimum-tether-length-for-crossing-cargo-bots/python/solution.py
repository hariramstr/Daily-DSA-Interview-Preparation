"""
Title: Minimum Tether Length for Crossing Cargo Bots

Problem Description:
In an automated warehouse, two groups of cargo bots move along the same straight corridor
from opposite ends. The positions of bots in group A and group B are given as two
non-decreasing integer arrays `a` and `b`, representing their current distances from the
left end of the corridor.

A bot from group A may be paired with at most one bot from group B, and each bot from
group B may also be used at most once. A pair `(a[i], b[j])` is considered safe to connect
if the absolute difference between their positions is at most `L`, where `L` is the tether
length.

Your task is to find the minimum integer tether length `L` such that it is possible to
create at least `k` disjoint safe pairs.

You may choose any subset of bots from each group, but pairings must respect one-to-one
matching. The arrays can be large, so an efficient solution is required. A brute-force
matching approach will not pass.

Return the minimum possible `L`. If it is impossible to form `k` pairs even with
arbitrarily large `L`, return `-1`.

Constraints:
- 1 <= a.length, b.length <= 2 * 10^5
- 0 <= a[i], b[j] <= 10^9
- a and b are sorted in non-decreasing order
- 1 <= k <= 2 * 10^5
- Total input size should support an O((n + m) log V) style solution, where V is the
  coordinate range
"""

from typing import List


class Solution:
    def _can_make_k_pairs(self, a: List[int], b: List[int], k: int, limit: int) -> bool:
        """
        Check whether at least k disjoint pairs can be formed with maximum allowed distance `limit`.

        This method uses a greedy two-pointer strategy:
        - Walk through both sorted arrays from left to right.
        - If the current pair is valid (difference <= limit), take it immediately.
        - Otherwise, advance the pointer that is "too small" to ever match the current other value.

        This greedy strategy is correct for sorted arrays because matching the earliest possible
        valid elements preserves as many future options as possible.

        Args:
            a: Sorted positions of bots in group A.
            b: Sorted positions of bots in group B.
            k: Required number of disjoint pairs.
            limit: Candidate tether length L.

        Returns:
            True if at least k valid disjoint pairs can be formed, otherwise False.

        Time complexity:
            O(len(a) + len(b))

        Space complexity:
            O(1)
        """
        # `i` scans array `a`, `j` scans array `b`.
        i: int = 0
        j: int = 0

        # `pairs` counts how many disjoint valid pairs we have formed so far.
        pairs: int = 0

        # We continue while both arrays still have unused elements.
        while i < len(a) and j < len(b):
            # Compute the current positional difference.
            diff: int = a[i] - b[j]

            # Case 1:
            # If the absolute difference is within the allowed tether length,
            # then these two bots can safely be paired.
            #
            # Why do we greedily take this pair immediately?
            # Because both arrays are sorted. Using the earliest available valid pair
            # cannot hurt future possibilities:
            # - If we skip a valid pair, those elements remain unused,
            #   but later elements are not smaller, so we do not gain any advantage.
            # - Taking the pair frees us to search for more pairs among the remaining suffixes.
            if abs(diff) <= limit:
                pairs += 1

                # If we already reached the target number of pairs, we can stop early.
                if pairs >= k:
                    return True

                # Move both pointers because each bot can be used at most once.
                i += 1
                j += 1

            # Case 2:
            # a[i] is too small compared to b[j].
            #
            # Specifically, a[i] < b[j] - limit means even the current b[j] is too far right
            # for a[i]. Since b is sorted, every future b[j+1], b[j+2], ... is even larger,
            # so a[i] cannot match any future element either.
            #
            # Therefore, the only sensible action is to discard a[i] and move `i`.
            elif a[i] < b[j] - limit:
                i += 1

            # Case 3:
            # b[j] is too small compared to a[i].
            #
            # Specifically, b[j] < a[i] - limit means b[j] is too far left for a[i].
            # Since a is sorted, every future a[i+1], a[i+2], ... is even larger,
            # so b[j] cannot match any future element either.
            #
            # Therefore, discard b[j] and move `j`.
            else:
                j += 1

        # If we exit the loop, one array is exhausted.
        # No more pairs can be formed, so success depends on whether we already reached k.
        return pairs >= k

    def minimum_tether_length(self, a: List[int], b: List[int], k: int) -> int:
        """
        Find the minimum integer tether length L needed to form at least k disjoint safe pairs.

        The solution uses:
        1. A quick impossibility check: if k > min(len(a), len(b)), answer is -1.
        2. Binary search on the answer L.
        3. A greedy two-pointer feasibility test for each candidate L.

        Why binary search works:
        - If some tether length L is sufficient, then any larger tether length is also sufficient.
        - This creates a monotonic True/False feasibility pattern:
          False, False, ..., False, True, True, ...
        - Therefore, we can binary search for the first True value.

        Args:
            a: Sorted positions of bots in group A.
            b: Sorted positions of bots in group B.
            k: Required number of disjoint pairs.

        Returns:
            The minimum integer tether length L, or -1 if impossible.

        Time complexity:
            O((len(a) + len(b)) * log V), where V is the search range of coordinates.

        Space complexity:
            O(1)
        """
        # If we need more pairs than the number of available bots in either group,
        # then it is impossible regardless of tether length because matching is one-to-one.
        if k > min(len(a), len(b)):
            return -1

        # The maximum possible distance between any two positions lies within [0, 10^9].
        # More precisely, because coordinates are in [0, 10^9], the absolute difference
        # is also at most 10^9.
        #
        # We binary search on this answer range.
        left: int = 0
        right: int = 10**9

        # Standard binary search for the minimum feasible value.
        while left < right:
            mid: int = (left + right) // 2

            # If we can form at least k pairs with tether length `mid`,
            # then `mid` is feasible, and we try to find an even smaller answer.
            if self._can_make_k_pairs(a, b, k, mid):
                right = mid
            else:
                # Otherwise, `mid` is too small, so the answer must be larger.
                left = mid + 1

        # At loop end, left == right and points to the smallest feasible tether length.
        return left


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    a1: List[int] = [1, 4, 8, 10]
    b1: List[int] = [2, 6, 9]
    k1: int = 3
    result1: int = solution.minimum_tether_length(a1, b1, k1)
    print(result1)  # Expected: 2

    # Example 2
    a2: List[int] = [0, 5, 11]
    b2: List[int] = [3, 4]
    k2: int = 3
    result2: int = solution.minimum_tether_length(a2, b2, k2)
    print(result2)  # Expected: -1