"""
Title: Maximum Score From Choosing a Buffered Quadruple

Problem Description:
You are given an integer array nums of length n. A trading system wants to choose four
indices a, b, c, and d such that a < b < c < d, and there is at least one unused element
between every consecutive chosen index. In other words:

    b - a >= 2
    c - b >= 2
    d - c >= 2

Such a selection is called a buffered quadruple.

The score of a buffered quadruple is defined as:

    nums[a] - nums[b] + nums[c] - nums[d]

Return the maximum possible score among all valid buffered quadruples.

If no buffered quadruple exists, return -1.

Constraints:
- 1 <= n <= 200000
- -10^9 <= nums[i] <= 10^9

Examples:
1)
Input: nums = [8, 1, 7, 2, 9, 3, 4]
Output: 11

2)
Input: nums = [5, -2, 4, -1, 6, -3, 2, -5]
Output: 18
"""

from typing import List


class Solution:
    def max_buffered_quadruple_score(self, nums: List[int]) -> int:
        """
        Compute the maximum score of a buffered quadruple.

        A buffered quadruple chooses indices (a, b, c, d) such that:
            a < b < c < d
            b - a >= 2
            c - b >= 2
            d - c >= 2

        The score is:
            nums[a] - nums[b] + nums[c] - nums[d]

        The key idea is dynamic programming with prefix-best states:
        - best_a[i]: best value of nums[a] for a <= i
        - best_ab[i]: best value of nums[a] - nums[b] with b <= i and valid gap to a
        - best_abc[i]: best value of nums[a] - nums[b] + nums[c] with c <= i and valid gaps
        - while scanning d, combine best_abc[d - 2] with -nums[d]

        Args:
            nums: List of integers.

        Returns:
            Maximum possible buffered quadruple score, or -1 if no valid quadruple exists.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(nums)

        # We need at least 4 chosen indices with a gap of at least 1 unused element
        # between consecutive chosen positions.
        #
        # The smallest valid pattern is:
        #   a, _, b, _, c, _, d
        # which uses 7 positions total.
        #
        # Therefore, if n < 7, no valid buffered quadruple can exist.
        if n < 7:
            return -1

        # A very negative sentinel value used to represent "impossible state".
        # We choose a number far below any achievable score.
        neg_inf: int = -10**30

        # ------------------------------------------------------------
        # Step 1: best_a[i]
        # ------------------------------------------------------------
        # best_a[i] = maximum value of nums[a] for any index a in [0..i]
        #
        # Why do we need this?
        # When we later choose b, we need the best possible earlier a such that
        # a <= b - 2. Since the gap must be at least 2, the best valid a for b
        # can be obtained from best_a[b - 2].
        #
        # This is just a prefix maximum array.
        best_a: List[int] = [0] * n
        best_a[0] = nums[0]
        for i in range(1, n):
            best_a[i] = max(best_a[i - 1], nums[i])

        # ------------------------------------------------------------
        # Step 2: best_ab[i]
        # ------------------------------------------------------------
        # best_ab[i] = maximum value of nums[a] - nums[b]
        #              over all valid pairs (a, b) with:
        #              b <= i and b - a >= 2
        #
        # Transition:
        # For a fixed b, the best valid a must satisfy a <= b - 2.
        # The best value for that a is best_a[b - 2].
        # So candidate pair value at position b is:
        #     best_a[b - 2] - nums[b]
        #
        # Then best_ab[i] is the prefix maximum over all b <= i.
        best_ab: List[int] = [neg_inf] * n
        for b in range(2, n):
            candidate_ab: int = best_a[b - 2] - nums[b]
            best_ab[b] = candidate_ab if b == 2 else max(best_ab[b - 1], candidate_ab)

        # For indices before 2, no valid b exists, so fill them carefully as impossible.
        if n > 1:
            best_ab[0] = neg_inf
            best_ab[1] = neg_inf

        # ------------------------------------------------------------
        # Step 3: best_abc[i]
        # ------------------------------------------------------------
        # best_abc[i] = maximum value of nums[a] - nums[b] + nums[c]
        #               over all valid triples (a, b, c) with:
        #               c <= i and required gaps satisfied
        #
        # Transition:
        # For a fixed c, the previous chosen index b must satisfy b <= c - 2.
        # Therefore the best valid (a, b) pair for this c is best_ab[c - 2].
        #
        # Candidate triple value:
        #     best_ab[c - 2] + nums[c]
        #
        # Then best_abc[i] is the prefix maximum over all c <= i.
        best_abc: List[int] = [neg_inf] * n
        for c in range(4, n):
            candidate_abc: int = best_ab[c - 2] + nums[c]
            best_abc[c] = candidate_abc if c == 4 else max(best_abc[c - 1], candidate_abc)

        # Indices before 4 cannot be valid c positions in a buffered triple.
        for i in range(min(4, n)):
            best_abc[i] = neg_inf

        # ------------------------------------------------------------
        # Step 4: scan d and finalize answer
        # ------------------------------------------------------------
        # For a fixed d, the previous chosen index c must satisfy c <= d - 2.
        # Therefore the best valid triple ending before d is best_abc[d - 2].
        #
        # Final score:
        #     (nums[a] - nums[b] + nums[c]) - nums[d]
        #   = best_abc[d - 2] - nums[d]
        #
        # We scan all possible d and keep the maximum.
        answer: int = neg_inf
        for d in range(6, n):
            candidate_score: int = best_abc[d - 2] - nums[d]
            answer = max(answer, candidate_score)

        return answer if answer != neg_inf else -1

    def maxScore(self, nums: List[int]) -> int:
        """
        Wrapper method using a shorter interview-style name.

        Args:
            nums: List of integers.

        Returns:
            Maximum possible buffered quadruple score, or -1 if impossible.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        return self.max_buffered_quadruple_score(nums)


if __name__ == "__main__":
    solution = Solution()

    sample_inputs: List[List[int]] = [
        [8, 1, 7, 2, 9, 3, 4],
        [5, -2, 4, -1, 6, -3, 2, -5],
    ]

    for arr in sample_inputs:
        result = solution.maxScore(arr)
        print(f"nums = {arr}")
        print(f"maximum buffered quadruple score = {result}")
        print()