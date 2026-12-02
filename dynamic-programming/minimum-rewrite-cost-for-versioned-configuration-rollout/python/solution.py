"""
Title: Minimum Rewrite Cost for Versioned Configuration Rollout

Problem Description:
A deployment platform stores a target configuration string `target` of length `n`,
where each character represents a required setting for one service in rollout order.
You must construct `target` from left to right using a catalog of reusable
configuration templates. Each template is a lowercase string `templates[i]` with an
associated non-negative cost `cost[i]`.

You may apply a template starting at any position `p` if it covers a contiguous block
of `target` beginning at `p`. However, the platform allows controlled rewrites: for
each use of a template, you may change up to `k` characters inside that template so
that it matches the corresponding substring of `target`. If a template of length `L`
is applied at position `p`, then it consumes `target[p ... p+L-1]`, and the rewrite
cost for this use is:

    cost[i] + penalty * (number of changed characters)

Your task is to compute the minimum total cost needed to build the entire `target`.
If it is impossible, return `-1`.

Two applications may not overlap, and every character of `target` must be covered by
exactly one applied template. A template may be reused any number of times.

Constraints:
- 1 <= n <= 10^4
- 1 <= templates.length <= 500
- 1 <= templates[i].length <= 100
- target and every template consist only of lowercase English letters
- 0 <= cost[i] <= 10^6
- 0 <= k <= 100
- 0 <= penalty <= 10^6
- Sum of all template lengths does not exceed 2 * 10^4

Examples:
1)
target = "abcaab"
templates = ["abc", "aab", "aca", "bb"]
cost = [4, 3, 2, 10]
k = 1
penalty = 5
Output: 7

2)
target = "aaaa"
templates = ["ab", "ba", "bbb"]
cost = [1, 1, 4]
k = 1
penalty = 2
Output: 6
"""

from typing import List


class Solution:
    def minimum_rewrite_cost(
        self,
        target: str,
        templates: List[str],
        cost: List[int],
        k: int,
        penalty: int,
    ) -> int:
        """
        Compute the minimum total cost to build the target string exactly from left to right.

        The algorithm uses dynamic programming over positions in the target:
        - dp[pos] = minimum cost to cover target[0:pos]
        For each reachable position, we try every template that fits.
        We count how many characters differ between the template and the target substring.
        If mismatches <= k, that template application is valid and we relax the DP state.

        To make mismatch counting fast enough, we preprocess for each template a
        "match prefix" array against the entire target:
        - match_prefix[j + 1] = number of matching characters between:
              template[0:j] and target[start?]
          More precisely, for a fixed template t of length L, we build an array over
          every possible alignment offset in the target by directly comparing characters.
        Since template lengths are at most 100 and the sum of template lengths is at most
        2 * 10^4, the total work remains practical.

        Args:
            target: The required final configuration string.
            templates: Reusable template strings.
            cost: Base cost for each template.
            k: Maximum allowed rewrites per template application.
            penalty: Extra cost per rewritten character.

        Returns:
            The minimum total cost, or -1 if it is impossible.

        Time complexity:
            O(n * total_template_length)
            More precisely, for each template of length L, we scan all valid start
            positions and compare L characters, giving O(sum((n - L + 1) * L)).
            With constraints L <= 100 and total template length <= 2 * 10^4, this is
            acceptable in Python.

        Space complexity:
            O(n + total_number_of_valid_transitions_by_processing_one_template_at_a_time)
            The main DP uses O(n). We also use one mismatch array of size O(n) per
            template while processing it.
        """
        n: int = len(target)
        inf: int = 10**30

        # ---------------------------------------------------------------------
        # dp[i] means:
        #   minimum cost required to cover exactly the first i characters
        #   of target, i.e. target[0:i].
        #
        # So:
        #   dp[0] = 0 because covering an empty prefix costs nothing.
        #   dp[n] will be our final answer if reachable.
        # ---------------------------------------------------------------------
        dp: List[int] = [inf] * (n + 1)
        dp[0] = 0

        # ---------------------------------------------------------------------
        # We process templates one by one to precompute, for every possible start
        # position in target, how many mismatches that template would have if
        # applied there.
        #
        # Why do this?
        # A naive DP transition would, for every dp position and every template,
        # compare characters one by one. That is still not terrible here, but we
        # can organize the work more cleanly:
        #
        #   mismatches[start] = number of positions j where
        #       template[j] != target[start + j]
        #
        # Then the transition from dp[start] to dp[start + len(template)] is:
        #   if mismatches[start] <= k:
        #       dp[start + L] = min(dp[start + L],
        #                           dp[start] + base_cost + penalty * mismatches[start])
        #
        # This keeps the DP logic simple and beginner-friendly.
        # ---------------------------------------------------------------------
        for idx, template in enumerate(templates):
            base_cost: int = cost[idx]
            length: int = len(template)

            # If the template is longer than the target, it can never be used.
            if length > n:
                continue

            # -----------------------------------------------------------------
            # mismatch_count[start] will store the number of differing characters
            # between:
            #   template[0:length]
            # and
            #   target[start:start + length]
            #
            # Valid start positions are 0 through n - length.
            # -----------------------------------------------------------------
            mismatch_count: List[int] = [0] * (n - length + 1)

            # -----------------------------------------------------------------
            # Compute mismatch counts for this template at every valid start.
            #
            # We do direct comparison because:
            # - each template length is at most 100
            # - total template length across all templates is bounded
            # This is efficient enough and very easy to reason about correctly.
            # -----------------------------------------------------------------
            for start in range(n - length + 1):
                mismatches: int = 0

                # Compare template against the target substring character by character.
                for j in range(length):
                    if template[j] != target[start + j]:
                        mismatches += 1

                        # Small optimization:
                        # If mismatches already exceed k, this placement can never
                        # be used. We can stop early for this start position.
                        if mismatches > k:
                            break

                mismatch_count[start] = mismatches

            # -----------------------------------------------------------------
            # Now apply DP transitions using the precomputed mismatch counts.
            #
            # Important detail:
            # We iterate start from left to right. This is safe because every
            # transition goes from start to start + length, i.e. strictly forward.
            # Therefore, standard forward DP works correctly.
            # -----------------------------------------------------------------
            for start in range(n - length + 1):
                # If we cannot reach this prefix at all, skip it.
                if dp[start] == inf:
                    continue

                mismatches = mismatch_count[start]

                # Only placements with at most k rewrites are allowed.
                if mismatches <= k:
                    next_pos: int = start + length
                    candidate: int = dp[start] + base_cost + penalty * mismatches

                    if candidate < dp[next_pos]:
                        dp[next_pos] = candidate

        return -1 if dp[n] == inf else dp[n]

    def solve(
        self,
        target: str,
        templates: List[str],
        cost: List[int],
        k: int,
        penalty: int,
    ) -> int:
        """
        Wrapper method for the main solution.

        Args:
            target: The target string to build.
            templates: Available reusable templates.
            cost: Base cost for each template.
            k: Maximum rewrites allowed per use.
            penalty: Cost per rewritten character.

        Returns:
            Minimum total cost, or -1 if impossible.

        Time complexity:
            O(n * total_template_length)

        Space complexity:
            O(n)
        """
        return self.minimum_rewrite_cost(target, templates, cost, k, penalty)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    target_1 = "abcaab"
    templates_1 = ["abc", "aab", "aca", "bb"]
    cost_1 = [4, 3, 2, 10]
    k_1 = 1
    penalty_1 = 5
    result_1 = solution.solve(target_1, templates_1, cost_1, k_1, penalty_1)
    print(result_1)  # Expected: 7

    # Example 2
    target_2 = "aaaa"
    templates_2 = ["ab", "ba", "bbb"]
    cost_2 = [1, 1, 4]
    k_2 = 1
    penalty_2 = 2
    result_2 = solution.solve(target_2, templates_2, cost_2, k_2, penalty_2)
    print(result_2)  # Expected: 6