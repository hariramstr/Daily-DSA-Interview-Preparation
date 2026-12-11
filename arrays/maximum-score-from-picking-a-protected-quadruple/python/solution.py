"""
Title: Maximum Score From Picking a Protected Quadruple

Problem Description:
You are given an integer array nums of length n. You want to choose four indices
a, b, c, d such that 0 <= a < b < c < d < n.

The choice is called protected if there is at least one unused element between
every consecutive chosen index, meaning:
- b - a >= 2
- c - b >= 2
- d - c >= 2

The score of a protected quadruple is defined as:
    nums[a] - nums[b] + nums[c] - nums[d]

Return the maximum possible score among all protected quadruples.
If no protected quadruple exists, return -1.

Constraints:
- 1 <= n <= 200000
- -10^9 <= nums[i] <= 10^9
"""

from typing import List


class Solution:
    def max_protected_quadruple_score(self, nums: List[int]) -> int:
        """
        Compute the maximum score of a protected quadruple.

        We want:
            nums[a] - nums[b] + nums[c] - nums[d]
        with:
            a < b < c < d
            b - a >= 2
            c - b >= 2
            d - c >= 2

        The key idea is dynamic programming over the expression stages:

        Stage 1:
            best_a[i] = best value of nums[a] using indices a <= i

        Stage 2:
            best_ab[i] = best value of nums[a] - nums[b]
                         where b = i and a <= i - 2

        Stage 3:
            best_abc[i] = best value of nums[a] - nums[b] + nums[c]
                          where c = i and b <= i - 2

        Stage 4:
            best_abcd[i] = best value of nums[a] - nums[b] + nums[c] - nums[d]
                           where d = i and c <= i - 2

        We do not need full arrays for every stage if we maintain prefix maxima.
        This gives an O(n) time solution.

        Args:
            nums: List of integers.

        Returns:
            The maximum protected quadruple score, or -1 if no valid quadruple exists.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(nums)

        # A protected quadruple needs at least 7 positions:
        # Example smallest valid indices are 0, 2, 4, 6.
        # So if n < 7, it is impossible.
        if n < 7:
            return -1

        # We use a very small number as "negative infinity" so that invalid states
        # never accidentally become the answer.
        neg_inf: int = -10**30

        # ---------------------------------------------------------------------
        # Step 1: Build prefix best values for choosing only 'a'
        #
        # best_a_prefix[i] means:
        #   the maximum value of nums[a] for any a in [0..i]
        #
        # Why this helps:
        #   When we later choose b at index i, we need a <= i - 2.
        #   Then the best possible nums[a] is simply best_a_prefix[i - 2].
        # ---------------------------------------------------------------------
        best_a_prefix: List[int] = [0] * n
        best_a_prefix[0] = nums[0]

        for i in range(1, n):
            best_a_prefix[i] = max(best_a_prefix[i - 1], nums[i])

        # ---------------------------------------------------------------------
        # Step 2: Build prefix best values for choosing 'a' and 'b'
        #
        # For a fixed b = i, the best value is:
        #   best_a_prefix[i - 2] - nums[i]
        #
        # because a must be at most i - 2 to leave one unused element.
        #
        # Then we also keep a prefix maximum:
        #   best_ab_prefix[i] = best value of nums[a] - nums[b]
        #                       for any valid b in [0..i]
        #
        # Why prefix maximum matters:
        #   When we later choose c at index i, we need b <= i - 2.
        #   So the best previous (a, b) pair is best_ab_prefix[i - 2].
        # ---------------------------------------------------------------------
        best_ab_prefix: List[int] = [neg_inf] * n

        for i in range(n):
            current_value: int = neg_inf

            # We can only choose b = i if there exists some a <= i - 2.
            if i >= 2:
                current_value = best_a_prefix[i - 2] - nums[i]

            if i == 0:
                best_ab_prefix[i] = current_value
            else:
                best_ab_prefix[i] = max(best_ab_prefix[i - 1], current_value)

        # ---------------------------------------------------------------------
        # Step 3: Build prefix best values for choosing 'a', 'b', and 'c'
        #
        # For a fixed c = i, the best value is:
        #   best_ab_prefix[i - 2] + nums[i]
        #
        # because b must be at most i - 2.
        #
        # Again we keep a prefix maximum:
        #   best_abc_prefix[i] = best value of nums[a] - nums[b] + nums[c]
        #                        for any valid c in [0..i]
        #
        # Why prefix maximum matters:
        #   When we later choose d at index i, we need c <= i - 2.
        #   So the best previous (a, b, c) triple is best_abc_prefix[i - 2].
        # ---------------------------------------------------------------------
        best_abc_prefix: List[int] = [neg_inf] * n

        for i in range(n):
            current_value = neg_inf

            # We can only choose c = i if there exists a valid (a, b)
            # ending at some b <= i - 2.
            if i >= 2 and best_ab_prefix[i - 2] != neg_inf:
                current_value = best_ab_prefix[i - 2] + nums[i]

            if i == 0:
                best_abc_prefix[i] = current_value
            else:
                best_abc_prefix[i] = max(best_abc_prefix[i - 1], current_value)

        # ---------------------------------------------------------------------
        # Step 4: Try every possible d and compute the final answer
        #
        # For a fixed d = i, the best value is:
        #   best_abc_prefix[i - 2] - nums[i]
        #
        # because c must be at most i - 2.
        #
        # The maximum over all valid d is the answer.
        # ---------------------------------------------------------------------
        answer: int = neg_inf

        for i in range(n):
            if i >= 2 and best_abc_prefix[i - 2] != neg_inf:
                answer = max(answer, best_abc_prefix[i - 2] - nums[i])

        # Since n >= 7, a valid quadruple must exist, but we still keep this
        # safety check for completeness.
        return answer if answer != neg_inf else -1


if __name__ == "__main__":
    solution = Solution()

    # Example from the description where no protected quadruple exists.
    nums1: List[int] = [5, 4, 3, 2, 1]
    print(solution.max_protected_quadruple_score(nums1))  # Expected: -1

    # Correctly traceable valid example based on the description's corrected values.
    # Using indices 0, 2, 4, 6:
    # 8 - 7 + 9 - (-2) = 12
    nums2: List[int] = [8, -5, 7, -4, 9, -3, -2]
    print(solution.max_protected_quadruple_score(nums2))  # Expected: 12

    # Additional sanity checks.
    nums3: List[int] = [1, 0, 2, 0, 3, 0, 4]
    # Best valid quadruple is 0,2,4,6 => 1 - 2 + 3 - 4 = -2
    print(solution.max_protected_quadruple_score(nums3))  # Expected: -2

    nums4: List[int] = [10, -100, 20, -100, 30, -100, 40, -100, 50]
    print(solution.max_protected_quadruple_score(nums4))