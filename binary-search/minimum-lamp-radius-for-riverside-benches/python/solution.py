"""
Title: Minimum Lamp Radius for Riverside Benches

Problem Description:
A city is installing identical street lamps along a straight riverside walkway.
The positions of the benches that must be illuminated are given in an integer
array benches, and the positions of the installed lamp poles are given in
another integer array lamps. A lamp with radius r illuminates every bench whose
position is within distance r from that lamp.

Your task is to compute the minimum integer radius r such that every bench is
illuminated by at least one lamp.

All benches and lamps lie on the same 1D number line, and positions may be
negative or positive. The answer must be the smallest possible radius that
covers all benches.

A common efficient approach is:
1. Sort the lamp positions.
2. For each bench, use binary search to find the nearest lamp on the left or
   right.
3. Compute the distance from the bench to its nearest lamp.
4. The required radius is the maximum among these nearest-lamp distances.

Constraints:
- 1 <= benches.length <= 100000
- 1 <= lamps.length <= 100000
- -10^9 <= benches[i], lamps[i] <= 10^9
- The arrays may be unsorted
- The result fits in a 32-bit signed integer

Example 1:
Input: benches = [2, 8, 14], lamps = [5, 11]
Output: 3

Example 2:
Input: benches = [-7, -2, 4, 13], lamps = [-5, 10]
Output: 6
"""

from bisect import bisect_left
from typing import List


class Solution:
    def find_min_radius(self, benches: List[int], lamps: List[int]) -> int:
        """
        Compute the minimum lamp radius needed so every bench is illuminated.

        The method sorts lamp positions, then for each bench uses binary search
        to locate the insertion point in the sorted lamp list. That insertion
        point tells us the nearest candidate lamp on the right, and the lamp
        just before it is the nearest candidate on the left. The smaller of
        those two distances is the radius needed for that bench. The final
        answer is the maximum such distance across all benches.

        Args:
            benches: Positions of benches on the number line.
            lamps: Positions of lamps on the number line.

        Returns:
            The minimum integer radius required to illuminate every bench.

        Time Complexity:
            O(m log m + n log m)
            where n = len(benches), m = len(lamps)

        Space Complexity:
            O(m) in the worst case due to sorting creating a new list reference
            (Python's sort is in-place for the list object, but overall working
            memory discussion is commonly treated as O(m) depending on internals).
        """
        # We sort the lamp positions because binary search only works on sorted data.
        # Once sorted, for any bench position we can quickly find:
        # - the first lamp that is not smaller than the bench (right-side candidate)
        # - the lamp immediately before that position (left-side candidate)
        #
        # This is much faster than comparing every bench with every lamp.
        lamps.sort()

        # This variable will store the final answer.
        # For each bench, we compute the distance to its nearest lamp.
        # The required global radius must be large enough for the "worst" bench,
        # meaning the bench that is farthest from its nearest lamp.
        min_required_radius: int = 0

        # Process each bench independently.
        for bench in benches:
            # bisect_left returns the index where 'bench' should be inserted
            # to keep 'lamps' sorted.
            #
            # Interpretation:
            # - lamps[index] is the first lamp >= bench, if index is in range.
            # - lamps[index - 1] is the closest lamp < bench, if index > 0.
            #
            # These two lamps are the only possible nearest lamps:
            # any lamp farther left than index - 1 is even farther away,
            # and any lamp farther right than index is also farther away.
            insertion_index: int = bisect_left(lamps, bench)

            # Start with "infinite" distances so we can safely take min(...)
            # even when one side does not exist.
            left_distance: int = float("inf")
            right_distance: int = float("inf")

            # If there is a lamp on the left side, compute its distance.
            if insertion_index > 0:
                left_lamp_position: int = lamps[insertion_index - 1]
                left_distance = bench - left_lamp_position

            # If there is a lamp on the right side (or exactly at the bench),
            # compute its distance.
            if insertion_index < len(lamps):
                right_lamp_position: int = lamps[insertion_index]
                right_distance = right_lamp_position - bench

            # The nearest lamp for this bench is whichever side gives the
            # smaller distance.
            nearest_lamp_distance: int = min(left_distance, right_distance)

            # The overall radius must be large enough to cover this bench too.
            # Therefore we keep the maximum nearest-lamp distance seen so far.
            min_required_radius = max(min_required_radius, nearest_lamp_distance)

        return min_required_radius


if __name__ == "__main__":
    solution = Solution()

    benches_1: List[int] = [2, 8, 14]
    lamps_1: List[int] = [5, 11]
    result_1: int = solution.find_min_radius(benches_1, lamps_1)
    print("Example 1 Result:", result_1)  # Expected: 3

    benches_2: List[int] = [-7, -2, 4, 13]
    lamps_2: List[int] = [-5, 10]
    result_2: int = solution.find_min_radius(benches_2, lamps_2)
    print("Example 2 Result:", result_2)  # Expected: 6