"""
Title: Maximum Circular Gap After Removing One Billboard

Problem Description:
A highway authority places billboards around a circular ring road of total length L.
The positions of the billboards are given in increasing clockwise order in an integer
array positions, where each value is in the range [0, L). You may remove exactly one
billboard. After removing it, consider the clockwise distances between every pair of
neighboring remaining billboards, including the wrap-around gap from the last billboard
back to the first across position 0.

Your task is to return the largest possible value of the minimum neighboring gap after
removing exactly one billboard.

In other words, for each possible billboard removal, form the new circular arrangement,
compute all adjacent clockwise gaps, take the minimum of those gaps, and then choose the
removal that maximizes this minimum.

Key observation:
Removing one billboard only changes the two gaps adjacent to that billboard:
- Those two old gaps disappear
- They are replaced by one merged gap equal to their sum
- Every other gap stays exactly the same

So for each removal, the new minimum gap is:
min(
    minimum gap among all unaffected gaps,
    merged gap
)

We must compute this efficiently for up to 200000 billboards.
"""

from typing import List


class Solution:
    def _build_gaps(self, length: int, positions: List[int]) -> List[int]:
        """
        Build the circular clockwise gap array.

        The i-th gap is the clockwise distance from positions[i] to positions[(i + 1) % n].

        Args:
            length: Total circumference of the circular road.
            positions: Sorted billboard positions around the circle.

        Returns:
            A list of circular gaps.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(positions)
        gaps: List[int] = [0] * n

        # For every consecutive pair inside the sorted array,
        # the gap is simply the difference of coordinates.
        for i in range(n - 1):
            gaps[i] = positions[i + 1] - positions[i]

        # The final circular gap wraps from the last billboard back to the first
        # by crossing position 0 on the ring.
        gaps[n - 1] = length - positions[n - 1] + positions[0]

        return gaps

    def _build_prefix_suffix_min(self, gaps: List[int]) -> tuple[List[int], List[int]]:
        """
        Build prefix-minimum and suffix-minimum arrays for the gap list.

        prefix_min[i] = minimum of gaps[0..i]
        suffix_min[i] = minimum of gaps[i..n-1]

        These arrays let us query the minimum gap outside a small excluded range
        in O(1) time, which is exactly what we need after removing one billboard.

        Args:
            gaps: Circular gap array.

        Returns:
            A tuple (prefix_min, suffix_min).

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(gaps)
        prefix_min: List[int] = [0] * n
        suffix_min: List[int] = [0] * n

        # Build prefix minima from left to right.
        prefix_min[0] = gaps[0]
        for i in range(1, n):
            prefix_min[i] = min(prefix_min[i - 1], gaps[i])

        # Build suffix minima from right to left.
        suffix_min[n - 1] = gaps[n - 1]
        for i in range(n - 2, -1, -1):
            suffix_min[i] = min(suffix_min[i + 1], gaps[i])

        return prefix_min, suffix_min

    def maximum_circular_gap_after_removing_one(self, length: int, positions: List[int]) -> int:
        """
        Compute the largest possible minimum neighboring circular gap after removing
        exactly one billboard.

        Main idea:
        - Convert billboard positions into a circular gap array.
        - If billboard i is removed, then:
            * gap (i - 1) and gap i disappear
            * they merge into one larger gap: gaps[i - 1] + gaps[i]
            * every other gap remains unchanged
        - Therefore the new minimum gap is:
            min( merged_gap, minimum among all gaps except the two removed ones )
        - We evaluate this for every i in O(1) each using prefix/suffix minima.

        Important indexing fact:
        - gap j is the distance from positions[j] to positions[(j + 1) % n]
        - removing positions[i] removes:
            * incoming gap: gap[(i - 1 + n) % n]
            * outgoing gap: gap[i]
        - the merged gap is their sum

        Args:
            length: Total circumference of the circular road.
            positions: Sorted distinct billboard positions.

        Returns:
            The maximum achievable minimum neighboring gap after removing one billboard.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(positions)

        # Step 1:
        # Build the circular gap array.
        #
        # Example:
        # positions = [2, 6, 11, 15], L = 20
        # gaps = [4, 5, 4, 7]
        #
        # Meaning:
        # 2 -> 6  = 4
        # 6 -> 11 = 5
        # 11 -> 15 = 4
        # 15 -> 2 across wrap = 7
        gaps: List[int] = self._build_gaps(length, positions)

        # Step 2:
        # Precompute prefix and suffix minima so we can quickly ask:
        # "What is the minimum gap among all gaps except a small excluded set?"
        #
        # Since removing one billboard excludes exactly two adjacent gaps,
        # these arrays are enough to answer each case in O(1).
        prefix_min, suffix_min = self._build_prefix_suffix_min(gaps)

        # This will store the best answer across all possible removals.
        best: int = 0

        # Step 3:
        # Try removing each billboard i.
        for i in range(n):
            # The two gaps touching billboard i:
            left_gap_index: int = (i - 1 + n) % n
            right_gap_index: int = i

            # After removing billboard i, these two gaps merge into one.
            merged_gap: int = gaps[left_gap_index] + gaps[right_gap_index]

            # We now need the minimum among all unaffected gaps.
            #
            # The excluded gap indices are exactly:
            #   left_gap_index and right_gap_index
            #
            # Because these two indices are adjacent on the circular gap array,
            # there are only two structural cases:
            #
            # Case A: left_gap_index < right_gap_index
            #         This happens for i != 0
            #         Excluded range is a normal contiguous block [left, right]
            #
            # Case B: left_gap_index > right_gap_index
            #         This happens for i == 0
            #         Exclusion wraps around the end of the array
            #
            # We compute the minimum of all remaining gaps carefully.

            unaffected_min: int

            if left_gap_index < right_gap_index:
                # Normal non-wrapping exclusion:
                # keep gaps in [0 .. left_gap_index-1] and [right_gap_index+1 .. n-1]
                candidates: List[int] = []

                # Left kept segment exists if there are elements before left_gap_index.
                if left_gap_index - 1 >= 0:
                    candidates.append(prefix_min[left_gap_index - 1])

                # Right kept segment exists if there are elements after right_gap_index.
                if right_gap_index + 1 < n:
                    candidates.append(suffix_min[right_gap_index + 1])

                # Since n >= 3, after removing one billboard there is always at least
                # one unaffected original gap remaining, so candidates will not be empty.
                unaffected_min = min(candidates)
            else:
                # Wrapping exclusion:
                # excluded are [left_gap_index .. n-1] and [0 .. right_gap_index]
                # so the kept middle segment is [right_gap_index+1 .. left_gap_index-1]
                #
                # For i == 0 specifically:
                # left_gap_index = n - 1, right_gap_index = 0
                # kept segment is [1 .. n-2]
                unaffected_min = suffix_min[right_gap_index + 1]
                if left_gap_index - 1 >= 0:
                    unaffected_min = min(unaffected_min, prefix_min[left_gap_index - 1])

                # The above combines:
                # min(gaps[right_gap_index+1 .. n-1], gaps[0 .. left_gap_index-1])
                # which effectively leaves only the middle valid segment because
                # the excluded endpoints are removed by the chosen boundaries.

                # However, the previous two-line formula includes excluded endpoints
                # in some wrap cases, so we replace it with the exact kept segment minimum.
                #
                # The exact kept segment is [right_gap_index + 1 .. left_gap_index - 1].
                # Since this segment is contiguous and non-empty for n >= 3:
                start: int = right_gap_index + 1
                end: int = left_gap_index - 1
                if start == end:
                    unaffected_min = gaps[start]
                else:
                    unaffected_min = min(suffix_min[start], prefix_min[end])

            # The new circular arrangement has:
            # - all unaffected gaps
            # - one merged gap
            #
            # Therefore its minimum gap is the smaller of:
            # - the smallest unaffected gap
            # - the merged gap
            current_min_gap: int = min(unaffected_min, merged_gap)

            # We want to maximize this value over all possible removals.
            if current_min_gap > best:
                best = current_min_gap

        return best


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    # Original gaps: [4, 5, 4, 7]
    # Correct answer under the actual circular-gap definition is 4.
    #
    # Removing 2  -> gaps [9, 4, 7], min = 4
    # Removing 6  -> gaps [9, 4, 7], min = 4
    # Removing 11 -> gaps [4, 9, 7], min = 4
    # Removing 15 -> gaps [4, 5, 11], min = 4
    #
    # So the best achievable minimum gap is 4.
    L1: int = 20
    positions1: List[int] = [2, 6, 11, 15]
    result1: int = solution.maximum_circular_gap_after_removing_one(L1, positions1)
    print(f"Example 1: {result1}")

    # Example 2
    # Original gaps: [4, 9, 6, 6, 5]
    # Removing 1 merges 5 and 4 into 9 -> [9, 9, 6, 6], min = 6
    # This is optimal.
    L2: int = 30
    positions2: List[int] = [1, 5, 14, 20, 26]
    result2: int = solution.maximum_circular_gap_after_removing_one(L2, positions2)
    print(f"Example 2: {result2}")

    # Additional quick sanity check
    L3: int = 12
    positions3: List[int] = [0, 3, 7]
    result3: int = solution.maximum_circular_gap_after_removing_one(L3, positions3)
    print(f"Additional Example: {result3}")