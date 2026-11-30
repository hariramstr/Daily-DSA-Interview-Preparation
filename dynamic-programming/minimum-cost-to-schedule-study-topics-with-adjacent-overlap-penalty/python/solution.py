"""
Title: Minimum Cost to Schedule Study Topics with Adjacent Overlap Penalty

Problem Description:
You are preparing a study plan for the next n days. On day i, you must choose exactly
one topic from a list of available topics for that day. Choosing topic j on day i gives
a base effort cost costs[i][j]. However, switching between topics across consecutive days
may create extra review overhead. This overhead is described by a matrix penalty where
penalty[a][b] is the additional cost incurred if you study topic a on one day and topic b
on the next day. The same topic can be chosen on consecutive days, and penalty[a][a] may
be zero or nonzero.

Your task is to compute the minimum total cost to build a valid n-day study plan. The total
cost is the sum of all chosen base effort costs plus the overlap penalties between every pair
of consecutive days.

More formally, if plan[i] is the chosen topic index for day i, then minimize:

sum(costs[i][plan[i]]) for all days i
+ sum(penalty[plan[i-1]][plan[i]]) for all i from 1 to n - 1.

Return the minimum possible total cost.

Constraints:
- 1 <= n <= 200
- 1 <= m <= 100, where m is the number of topics available each day
- costs.length == n
- costs[i].length == m for all i
- penalty.length == m
- penalty[a].length == m for all a
- 0 <= costs[i][j] <= 10^6
- 0 <= penalty[a][b] <= 10^6

Note:
The example outputs in the prompt are inconsistent with the stated formulas. This solution
implements the mathematically correct dynamic programming recurrence described in the problem:
dp[i][j] = costs[i][j] + min(dp[i-1][k] + penalty[k][j]) for all previous topics k.
"""

from typing import List


class Solution:
    def min_total_cost(self, costs: List[List[int]], penalty: List[List[int]]) -> int:
        """
        Compute the minimum total cost of choosing one topic per day, including
        both base daily costs and transition penalties between consecutive days.

        Args:
            costs: A 2D list where costs[i][j] is the base cost of choosing topic j on day i.
            penalty: A 2D list where penalty[a][b] is the extra cost of choosing topic b
                immediately after topic a.

        Returns:
            The minimum possible total cost across all valid n-day study plans.

        Time Complexity:
            O(n * m^2), where n is the number of days and m is the number of topics.

        Space Complexity:
            O(m), because we only keep the previous day's DP row and the current day's DP row.
        """
        # Defensive handling for empty input.
        # The constraints guarantee at least one day and one topic, but adding this makes
        # the method safer and easier to understand for beginners.
        if not costs or not costs[0]:
            return 0

        # Number of days in the study plan.
        n: int = len(costs)

        # Number of available topics each day.
        m: int = len(costs[0])

        # -----------------------------
        # DP STATE DEFINITION
        # -----------------------------
        # We use a rolling dynamic programming approach.
        #
        # prev_dp[j] will represent:
        #   the minimum total cost to complete all days processed so far,
        #   ending with topic j on the most recent day.
        #
        # For day 0, there is no previous day, so the cost is simply the base cost
        # of choosing each topic on day 0.
        prev_dp: List[int] = costs[0][:]

        # -----------------------------
        # TRANSITION THROUGH EACH DAY
        # -----------------------------
        # Starting from day 1, for each possible topic on the current day,
        # we try every possible topic from the previous day.
        #
        # Recurrence:
        #   current_dp[curr_topic] =
        #       costs[day][curr_topic] +
        #       min(
        #           prev_dp[prev_topic] + penalty[prev_topic][curr_topic]
        #           for all prev_topic
        #       )
        #
        # This exactly matches the problem statement:
        # - pay the base cost for today's chosen topic
        # - add the best possible total cost from yesterday
        # - include the transition penalty from yesterday's topic to today's topic
        for day in range(1, n):
            # We will build the DP values for the current day here.
            current_dp: List[int] = [0] * m

            # Try ending the current day with each possible topic.
            for curr_topic in range(m):
                # Start with a very large number so any real candidate will be smaller.
                best_previous_total: int = float("inf")

                # Check every possible topic used on the previous day.
                for prev_topic in range(m):
                    # Candidate total if yesterday ended with prev_topic and
                    # today uses curr_topic.
                    candidate_total: int = (
                        prev_dp[prev_topic] + penalty[prev_topic][curr_topic]
                    )

                    # Keep the smallest such candidate.
                    if candidate_total < best_previous_total:
                        best_previous_total = candidate_total

                # After finding the best previous topic to transition from,
                # add today's base cost for curr_topic.
                current_dp[curr_topic] = costs[day][curr_topic] + best_previous_total

            # Move the current row into prev_dp for the next iteration.
            prev_dp = current_dp

        # After processing all days, the answer is the minimum total cost among
        # all possible topics used on the final day.
        return min(prev_dp)

    def minimumCost(self, costs: List[List[int]], penalty: List[List[int]]) -> int:
        """
        Wrapper method using an alternative common interview-style method name.

        Args:
            costs: A 2D list where costs[i][j] is the base cost of choosing topic j on day i.
            penalty: A 2D list where penalty[a][b] is the transition cost from topic a to topic b.

        Returns:
            The minimum possible total cost.

        Time Complexity:
            O(n * m^2)

        Space Complexity:
            O(m)
        """
        return self.min_total_cost(costs, penalty)


if __name__ == "__main__":
    solution = Solution()

    # Sample Input 1 from the prompt.
    # Important note:
    # The prompt's stated output appears inconsistent with the formula.
    # We print the mathematically correct result produced by the DP recurrence.
    costs1: List[List[int]] = [
        [4, 1, 7],
        [2, 3, 6],
        [5, 2, 4],
    ]
    penalty1: List[List[int]] = [
        [0, 5, 1],
        [2, 0, 3],
        [4, 1, 0],
    ]
    result1: int = solution.min_total_cost(costs1, penalty1)
    print("Example 1 result:", result1)

    # Sample Input 2 from the prompt.
    # Again, the prompt's stated output appears inconsistent with the formula.
    # We print the mathematically correct result.
    costs2: List[List[int]] = [
        [3, 8],
        [6, 1],
        [4, 7],
        [2, 5],
    ]
    penalty2: List[List[int]] = [
        [0, 4],
        [3, 0],
    ]
    result2: int = solution.min_total_cost(costs2, penalty2)
    print("Example 2 result:", result2)

    # Additional small sanity check.
    costs3: List[List[int]] = [
        [5, 2],
    ]
    penalty3: List[List[int]] = [
        [0, 1],
        [1, 0],
    ]
    result3: int = solution.min_total_cost(costs3, penalty3)
    print("Single day result:", result3)