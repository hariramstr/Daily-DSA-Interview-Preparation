"""
Title: Minimum Cost to Restore a Chord Progression with Key Changes
Difficulty: Hard
Topic: Dynamic Programming

Problem Description:
A music editing tool stores a song as a sequence of measures. For each measure i,
the tool knows the chord root value roots[i] (an integer from 0 to 11 representing
the 12 semitones) and a style label styles[i] (a lowercase letter).

During recovery, you must partition the song into contiguous sections.
Each section is assigned a musical key k from 0 to 11.

If measures l..r are assigned to key k, the restoration cost of that section is:
1) the sum over i in [l, r] of circularDistance(roots[i], k), where
   circularDistance(a, b) is the minimum number of semitone steps between a and b
   on a 12-note circle, and
2) a style inconsistency penalty P for every adjacent pair of measures inside the
   section whose style labels are different.

In addition, every time two consecutive sections use different keys, you pay a
key-change penalty S.

Your task is to compute the minimum total restoration cost for the entire song.

Formally, choose a partition of the array into one or more contiguous sections,
and choose one key for each section, minimizing the sum of all section costs plus
S for each boundary where the key changes between neighboring sections.

Constraints:
- 1 <= n <= 2000
- roots.length == n
- styles.length == n
- 0 <= roots[i] <= 11
- styles[i] is a lowercase English letter
- 0 <= P <= 10^6
- 0 <= S <= 10^6

Notes:
- circularDistance(0, 11) = 1.
- A section of length 1 never pays style inconsistency penalty.
- If two consecutive sections use the same key, no key-change penalty is paid at
  their boundary.
- You only need to return the minimum possible cost, not the partition itself.
"""

from typing import List


class Solution:
    def _circular_distance(self, a: int, b: int) -> int:
        """
        Compute the circular distance between two semitone values on a 12-note circle.

        Args:
            a: First semitone value in [0, 11].
            b: Second semitone value in [0, 11].

        Returns:
            The minimum clockwise/counterclockwise distance between a and b.

        Time complexity:
            O(1)

        Space complexity:
            O(1)
        """
        diff: int = abs(a - b)
        return min(diff, 12 - diff)

    def minimum_restoration_cost(self, roots: List[int], styles: str, p: int, s: int) -> int:
        """
        Compute the minimum total restoration cost for the full song.

        Dynamic programming idea:
        Let dp_prev[k] be the minimum cost to restore measures processed so far,
        with the last section ending at the current position and using key k.

        When we extend the song by one more measure i, for each possible current key k:
        - We may extend the previous section that already used key k.
        - Or we may start a new section at i after any previous key t.
          If t != k, we pay key-change penalty s; if t == k, no penalty.

        Important observation:
        The style inconsistency penalty for adjacent pair (i-1, i) is paid
        exactly when those two measures stay inside the same section and their
        styles differ. Therefore:
        - If we extend the current section from i-1 to i, add p when styles differ.
        - If we start a new section at i, do not add that style penalty because
          the pair is split across sections.

        Args:
            roots: List of chord root values.
            styles: String of style labels.
            p: Style inconsistency penalty inside a section.
            s: Key-change penalty between consecutive sections with different keys.

        Returns:
            The minimum possible total restoration cost.

        Time complexity:
            O(n * 12 * 12), which is effectively O(n) because 12 is constant.

        Space complexity:
            O(12)
        """
        n: int = len(roots)

        # Precompute the root-to-key distance cost for every measure and every possible key.
        # dist_cost[i][k] = circular distance from roots[i] to key k.
        # This avoids recomputing the same small formula many times inside the DP loops.
        dist_cost: List[List[int]] = [
            [self._circular_distance(roots[i], k) for k in range(12)]
            for i in range(n)
        ]

        # Base case for the first measure:
        # We must create exactly one section containing measure 0.
        # If that section uses key k, the cost is simply the root distance for measure 0.
        # There is no style penalty because a single-measure section has no adjacent pair inside it.
        # There is also no key-change penalty because there is no previous section.
        dp_prev: List[int] = [dist_cost[0][k] for k in range(12)]

        # Process measures from left to right.
        for i in range(1, n):
            # We will compute the best costs after including measure i.
            dp_curr: List[int] = [0] * 12

            # For each possible current key k of the section that ends at measure i:
            for k in range(12):
                # Option 1: Extend the previous section, which must already have key k.
                # We add the root cost of measure i under key k.
                # If styles[i-1] != styles[i], then this adjacent pair lies inside the same section,
                # so we must add the style inconsistency penalty p.
                extend_cost: int = dp_prev[k] + dist_cost[i][k]
                if styles[i - 1] != styles[i]:
                    extend_cost += p

                # Option 2: Start a new section at measure i with key k.
                # Then measure i forms the first measure of the new section, so:
                # - We add its root cost under key k.
                # - We do NOT add style penalty for pair (i-1, i), because they are in different sections.
                # - We may need a key-change penalty depending on the previous section's key.
                #
                # To compute this, we try all possible previous ending keys prev_key.
                # If prev_key == k, no key-change penalty.
                # Otherwise, add s.
                best_new_section_prefix: int = float("inf")
                for prev_key in range(12):
                    candidate_prefix: int = dp_prev[prev_key]
                    if prev_key != k:
                        candidate_prefix += s
                    if candidate_prefix < best_new_section_prefix:
                        best_new_section_prefix = candidate_prefix

                start_new_cost: int = best_new_section_prefix + dist_cost[i][k]

                # The best way to end at measure i with current key k is the cheaper of:
                # - extending the previous same-key section
                # - starting a new section here with key k
                dp_curr[k] = min(extend_cost, start_new_cost)

            # Move to the next position.
            dp_prev = dp_curr

        # The answer is the minimum cost among all possible keys of the final section.
        return min(dp_prev)

    def minCostRestoreChordProgression(self, roots: List[int], styles: str, P: int, S: int) -> int:
        """
        Public wrapper matching the problem statement naming style.

        Args:
            roots: List of chord root values.
            styles: String of style labels.
            P: Style inconsistency penalty.
            S: Key-change penalty.

        Returns:
            Minimum total restoration cost.

        Time complexity:
            O(n * 12 * 12)

        Space complexity:
            O(12)
        """
        return self.minimum_restoration_cost(roots, styles, P, S)


if __name__ == "__main__":
    solution = Solution()

    # Sample 1 from the prompt.
    roots1: List[int] = [0, 2, 1, 7]
    styles1: str = "aabb"
    P1: int = 4
    S1: int = 3
    result1: int = solution.minCostRestoreChordProgression(roots1, styles1, P1, S1)
    print("Example 1 Result:", result1)

    # Sample 2 from the prompt.
    roots2: List[int] = [11, 0, 1, 2]
    styles2: str = "abca"
    P2: int = 2
    S2: int = 10
    result2: int = solution.minCostRestoreChordProgression(roots2, styles2, P2, S2)
    print("Example 2 Result:", result2)

    # Additional small sanity checks.
    roots3: List[int] = [0]
    styles3: str = "a"
    P3: int = 5
    S3: int = 7
    result3: int = solution.minCostRestoreChordProgression(roots3, styles3, P3, S3)
    print("Single Measure Result:", result3)

    roots4: List[int] = [0, 0, 0]
    styles4: str = "abc"
    P4: int = 100
    S4: int = 1
    result4: int = solution.minCostRestoreChordProgression(roots4, styles4, P4, S4)
    print("High Style Penalty Result:", result4)